/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.AllianceECouponReturnService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePaySelectGoodsSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.util.*;

/**
 * [class 설명]
 *
 * @author mk
 * @since 2025. 8. 10
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025. 8. 10.    mk        최초작성
 *      </pre>
 */
@Service
public class AllianceECouponReturnServiceImpl implements AllianceECouponReturnService {

	private static final Logger LOG = LoggerFactory.getLogger(AllianceECouponReturnService.class);

	@Autowired
	private AllianceReturnMapper returnMapper;

	@Autowired
	private Aes256Cipher cipher;

	@Autowired
	private MypageOrderMapper mypageOrderMapper;

	@Autowired
	private MypageClaimMapper mypageClaimMapper;

	@Autowired
	private OrderPayMapper orderPayMapper;

	@Autowired
	private OrderMapper orderMapper;

	@Autowired
	private PgMidInfoMapper pgMidInfoMapper;

	@Autowired
	private AllianceOrderMapper allianceOrderMapper;

	@Autowired
	private MypagePayServiceImpl mypagePayService;

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public AllianceCancelRVO eCouponReturn(String orderNo, String custNo
			, String ip, String wasName, String serviceMode, String insertId
			, List<AlliancePaySelectGoodsSVO> returnList, String gu
			, String returnType) throws RestException {

		MypageOrderClaimSVO svo = new MypageOrderClaimSVO();
		AllianceCancelRVO rvo = new AllianceCancelRVO();
		LOG.info("==============ALLIANCE-RETURN=============");

		if (CommonUtil.nvl(orderNo).contentEquals("")
				|| CommonUtil.nvl(custNo).contentEquals("")
				|| CommonUtil.nvl(ip).contentEquals("")
				|| CommonUtil.nvl(wasName).contentEquals("")
				|| CommonUtil.nvl(serviceMode).contentEquals("")
				|| CommonUtil.nvl(insertId).contentEquals("")) {
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			rvo.setCode("999");
			rvo.setResult("fail");
			rvo.setMessage("전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");

			return rvo;
		}

		// 기 반품/교환 접수 체크 ( 반품/교환 철회 된 건은 제외하고 조회)
		// orderGSeq 단위로 반품신청하는것이므로 반품이든 교환이든 철회되지 않은 신청건이 있으면 다시 신청 불가.
		for(int i=0; i < returnList.size(); i++) {
			int claimCnt = returnMapper.selectReturnAbleClaimCnt(orderNo, returnList.get(i).getOrderGSeq(), returnList.get(i).getGoodsCode(), null);
			if (0 < claimCnt) {
				TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
				rvo.setCode("409");
				rvo.setResult("fail");
				rvo.setMessage("이미 반품 또는 교환 접수된 주문입니다. - 주문번호 - " + orderNo + " 상품코드 : " + returnList.get(i).getGoodsCode() + " - 주문일련번호(orderGSeq) - " + returnList.get(i).getOrderGSeq());

				return rvo;
			}
		}
		LOG.info("==============ALLIANCE-RETURN  111111111111111111");

		svo.setOrdId(orderNo);
		svo.setCstId(custNo);
		svo.setInstprId(insertId);

		Map<String, Object> resultMap = new HashMap<String, Object>();
		resultMap = allianceOrderMapper.getReceiverSeqInfo(custNo, orderNo);
		String cstDlvAddrId = resultMap.get("receiverSeq").toString();

		MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
		dtlSvo.setOrdId(svo.getOrdId());
		dtlSvo.setCstId(svo.getCstId());
		svo.setCsTpCd("30");
		svo.setCstDlvAddrId(cstDlvAddrId);

		if(null != returnList && returnList.size() > 0) {
			List<MypageOrderClaimProductSVO> prdSvo = new ArrayList<MypageOrderClaimProductSVO>();
			for(AlliancePaySelectGoodsSVO vo : returnList) {
				MypageOrderClaimProductSVO prdVo = new MypageOrderClaimProductSVO();
				prdVo.setOrdId(orderNo);
				prdVo.setOrdSeq(vo.getOrderGSeq());
				prdVo.setPrdId(vo.getGoodsCode());
				prdVo.setCnlQty(vo.getOrderQty());
				//prdVo.setCsClsCdVal(CodeConstants.CODE_CANCELCODE);
				prdVo.setCstDlvAddrId(cstDlvAddrId);
				prdSvo.add(prdVo);
			}
			svo.setProductList(prdSvo);
		}

		// 제휴 반품 STEP 1 주문상세정보 조회 ### 이곳에서 k쇼핑 주문 데이터를 가져온다. ###
		MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

		// 접수방법구분코드
		String acpWayTpCd = "";

		// 매출구분코드
		//String slsTpCd = "";

		// 시스템ID set
		if ("005".equals(svo.getMdaTpCd())) {
			//CommonUtil.setMcSystemId(svo);
			acpWayTpCd = "07";//제휴
			//slsTpCd = "03";
		} else {
			//CommonUtil.setEcSystemId(svo);
			acpWayTpCd = "07";//제휴
			//slsTpCd = "03";
		}
		svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);//JOIN

		// 주문 상품 목록
		List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
		// 클레임 상품 목록
		List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();

		List<MypageOrderDsnRVO> dsnList = new ArrayList<>();

		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();

		// 주문 결제상세 목록
		List<MypageOrderPayRVO> payList = ordDetail.getPayList();

		// 배송지변경 목록
		List<ChangeDeliveryDetailSVO> cstDlvAddrList = svo.getCstDlvAddrList();

		// 총취소금액
		BigDecimal totalCnlAmt = BigDecimal.ZERO;

		// 반품신청 주문ID
		String claimOrdId = "";

		// 반품신청 주문일련번호
		String claimOrdSeq = "";

		String hngSysTpCs = "";

		// 반품신청 고객배송주소ID
		String claimCstDlvAddrId = "";

		// 반품수량
		BigDecimal cnlQty = BigDecimal.ZERO;

		// 잔여수량
		BigDecimal rmQty = BigDecimal.ZERO;

		// 주문금액
		BigDecimal ordAmt = BigDecimal.ZERO;

		// 차감금액
		BigDecimal dsnAmt = BigDecimal.ZERO;

		// 총잔여금액
		BigDecimal totalRmAmt = BigDecimal.ZERO;

		// 취소금액
		BigDecimal cnlAmt = BigDecimal.ZERO;

		// 반품배송비
		BigDecimal dlvfAmt = BigDecimal.ZERO;


		for (MypageOrderProductRVO ordPrd : ordPrdList) {

			for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {

				if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq())) {

					cnlPrd.setAcpWayTpCd(acpWayTpCd);
//                    cnlPrd.setAllCoOrdId(allianceCancelNo);
					cnlPrd.setAllCoOrdId(null);

					// 반품신청 가능상태인지 확인
					if (!"40".equals(ordPrd.getOrdStsCd()) && !"80".equals(ordPrd.getOrdStsCd())) {
						TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
						rvo.setCode("999");
						rvo.setResult("fail");
						rvo.setMessage("반품신청 불가 상태");

						return rvo;
					}

					//사은품 포함시 SR처리
					if ("Y".equals(ordPrd.getGfInclYn())) {
						TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

						rvo.setCode("700");
						rvo.setResult("success");
						rvo.setMessage("사은품 포함시 SR 등록 처리");

						return rvo;
					}

					totalRmAmt = ordPrd.getTotalRmAmt();
					cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
					rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
					dsnAmt = BigDecimal.ZERO;

					ordAmt = (ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), 4, BigDecimal.ROUND_FLOOR).multiply(cnlQty)).setScale(0, BigDecimal.ROUND_UP);

					// 할인정보리스트
					for (MypageOrderDsnRVO ordDsn : ordDetail.getDsnList()) {
						if (cnlPrd.getOrdSeq().equals(ordDsn.getOrdSeq()) && ("30".equals(ordDsn.getOfrClsClsfCd())
								|| "40".equals(ordDsn.getOfrClsClsfCd()) || "50".equals(ordDsn.getOfrClsClsfCd())
								|| "70".equals(ordDsn.getOfrClsClsfCd()) || "80".equals(ordDsn.getOfrClsClsfCd()))) {
							if ("50".equals(ordDsn.getOfrClsClsfCd())) {
								if (rmQty.compareTo(cnlQty) == 0) {
									dsnAmt = dsnAmt.add(ordDsn.getDsnAmt());
									ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt());

									dsnList.add(ordDsn);
								}
							}else {
								dsnAmt = dsnAmt.add(ordDsn.getDsnAmt().multiply(cnlQty));
								ordDsn.setTotalDsnAmt(ordDsn.getDsnAmt().multiply(cnlQty));

								dsnList.add(ordDsn);
							}
						}
					}

					cnlAmt = ordAmt.subtract(dsnAmt);

					// 제휴 반품 STEP 4 반품 마스터 테이블 저장 및 ORD_ID 신규 생성(ORD_ID추출 : PG_SQ_ORD_KEY.FN_ORD_ID(), 마스터 테이블 저장 ORD_ORD_BSC_M)
					if ("".equals(claimOrdId)) {
						claimOrdId = mypageOrderMapper.selectCliamOrdId(); //여기서 주문번호 키값 뽑아옴 (PG_SQ_ORD_KEY.FN_ORD_ID())
						svo.setClaimOrdId(claimOrdId);

						mypageOrderMapper.insertOrderClaimMaster(svo); // 마스터 테이블에 뽑은 키값 저장 (ORD_ORD_BSC_M)
					}

					// 배송지역구분코드 구하기
					DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

					List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

					DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
					dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());

					productSVOList.add(dlvfPrdSVO);

					dlvfSVO.setCstDlvAddrId(cnlPrd.getCstDlvAddrId());
					dlvfSVO.setProductSVOList(productSVOList);

					cnlPrd.setDlvArTpCd("10");
//					cnlPrd.setDlvArTpCd(deliveryFeeMapper.selectDlvArTpCd(dlvfSVO));

					//귀책대상(제휴추가 로직)
					if("1".equals(returnType)) {//판매자
						cnlPrd.setCsClsCdVal("912602");
						dlvfAmt = BigDecimal.ZERO;
						LOG.info("ALLIANCE-RETURN 반품 1-1 >>판매자 귀책 주문번호: {},반품 배송비 : {}",orderNo, dlvfAmt);
					} else if("2".equals(returnType)) {//구매자
						cnlPrd.setCsClsCdVal("912601");
						dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd); // 제휴 반품 STEP 5 반품 배송비 조회
						LOG.info("ALLIANCE-RETURN 반품 1-2 >>구매자 귀책 주문번호:{}, 반품 배송비 : {}",orderNo, dlvfAmt);
					} else if("3".equals(returnType)) {// 쇼피 티몰 해외배송 refund 판매자 귀책의 경우
						cnlPrd.setCsClsCdVal("303001");
						dlvfAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd); // 제휴 반품 STEP 5 반품 배송비 조회
						LOG.info("ALLIANCE-RETURN 반품 1-1-1 >>쇼피 티몰 refund 판매자 귀책 주문번호:{}, 반품 배송비 : {}",orderNo, dlvfAmt);
					}

					// 반품신청 주문기본상세 신규 생성
					cnlPrd.setClaimOrdId(claimOrdId);
					cnlPrd.setOrdClsfCd("30"); // 주문유형코드 "30:반품"
					cnlPrd.setOrdStsCd("10"); // 주문상태코드 "10:접수"
					cnlPrd.setRfnTpCd("1");
					cnlPrd.setInstprId(svo.getInstprId());
					cnlPrd.setCstId(svo.getCstId());
					cnlPrd.setDlvfAmt(dlvfAmt);
					List<Map<String, Object>> dlrInfo = new ArrayList<Map<String, Object>>();
					String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
					String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송


					if(null != ordPrd.getPrdId() && !"".equals(ordPrd.getPrdId())) {
						dlrInfo = mypageOrderMapper.getDlrInfo(ordPrd.getPrdId());

						if(null != dlrInfo && 0 < dlrInfo.size()) {
							prsClsfCd = dlrInfo.get(0).get("PRS_CLSF_CD").toString();
							dlvMtdTpCd = dlrInfo.get(0).get("DLV_MTD_TP_CD").toString();

							if("00".equals(prsClsfCd)) {
								cnlPrd.setDlrId("100001");
							} else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
								cnlPrd.setDlrId("100001");
							} else {
								cnlPrd.setDlrId(ordPrd.getDlrId());
							}
						} else {
							cnlPrd.setDlrId(ordPrd.getDlrId());
						}

					} else {
						cnlPrd.setDlrId(ordPrd.getDlrId());
					}

					cnlPrd.setDlvPnpTpCd(ordPrd.getDlvPnpTpCd());

					for (int i = 0; i < cnlQty.intValue(); i++) {
						// 제휴 반품 STEP 6 반품 SEQ생성 (ORD_ORD_BSC_D, 반품 수량만큼 생성되기에 ORD_SEQ MAX+1로 설정)
						claimOrdSeq = mypageOrderMapper.selectClaimOrdSeq(claimOrdId); //ORD_SEQ값 추출 (ORD_ORD_BSC_D)에서 MAX값으로 가져옴

						cnlPrd.setClaimOrdSeq(claimOrdSeq);

						// ORD_ORD_BSC_D[주문기본상세] 반품신청 주문기본상세 insert
						if (cnlPrd.getCstDlvAddrId() == null) {
							cnlPrd.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
							cnlPrd.setDlvMsgTpCd(ordPrd.getDlvMsgTpCd());
							cnlPrd.setDlvMsgCnn(ordPrd.getDlvMsgCnn());

							claimCstDlvAddrId = ordPrd.getCstDlvAddrId();
						}else {
							claimCstDlvAddrId = cnlPrd.getCstDlvAddrId();
						}

						// 제휴 반품 STEP 7 반품 상세 테이블 저장 (ORD_ORD_BSC_D)
						mypageOrderMapper.insertEcpnOrderClaimDetail(cnlPrd); // 반품 정보 저장 (ORD_ORD_BSC_D)

						// 사은품포함여부 (주문 상세에서 가져옴)
						/*
						if ("Y".equals(ordPrd.getGfInclYn())) { //NVL(GF_YN, 'N')으로 구분 (ORD_ORD_BSC_D)
							List<MypageOrderProductRVO> gfList = ordPrd.getGfList();

							MypageOrderClaimProductSVO gfCnlPrd = null;

							for (MypageOrderProductRVO gf : gfList) {
								// 사은품 반품신청 주문기본상세 신규 생성
								gf.setClaimOrdId(cnlPrd.getClaimOrdId());
								gf.setClaimOrdSeq(cnlPrd.getClaimOrdSeq());
								gf.setCnlQty(1);
								gf.setInstprId(svo.getInstprId());
								gf.setOrdClsfCd(cnlPrd.getOrdClsfCd()); // 주문유형코드
								gf.setOrdStsCd(cnlPrd.getOrdStsCd()); // 주문상태코드
								gf.setCsClsCdVal(cnlPrd.getCsClsCdVal());
								gf.setCnlRsnDtlCnn(cnlPrd.getCnlRsnDtlCnn());
								gf.setAcpWayTpCd(acpWayTpCd);

								// 제휴 반품 STEP 9 반품 사은품 정보 저장 (ORD_ORD_BSC_D)
								mypageOrderMapper.insertGiftCancel(gf); //반품정보 주문쪽에 저장 (ORD_ORD_BSC_D)

								// ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
								gfCnlPrd = new MypageOrderClaimProductSVO();
								gfCnlPrd.setOrdId(gf.getOrdId());
								gfCnlPrd.setOrdSeq(gf.getOrdSeq());
								gfCnlPrd.setOrdClsfCd(cnlPrd.getOrdClsfCd());
								gfCnlPrd.setCnlQty(gf.getCnlQty());
								gfCnlPrd.setInstprId(svo.getInstprId());

								// 제휴 반품 STEP 10 사은품 반품 접수 수량 변경 (ORD_ORD_PRD_D)
								mypageOrderMapper.updateOrderProductDetail(gfCnlPrd);

							}

							// 제휴 반품 STEP 11 사은품 반품 수량 변경 (ORD_ORD_BSC_D, STEP 10과 테이블 다름)
							mypageOrderMapper.updateGiftCancel(cnlPrd);
						}*/

						// ORD_ECPN_ORD_D[E쿠폰주문상세] 반품신청 insert
						cnlPrd.setOrdStsCd("60");
						mypageOrderMapper.insertEcpnOrderDetail(cnlPrd);

						// ORD_ECPN_ORD_D[E쿠폰주문상세] 원주문 상태 update
						mypageOrderMapper.updateEcpnOrderDetail(cnlPrd);
					}

					cnlPrd.setCnlQty(cnlQty.intValue());

					// ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
					// 제휴 반품 STEP 12 원주문 데이터에 반품 수량 입력 (ORD_ORD_BSC_D)
					mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

					// ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
					mypageOrderMapper.updateEcouponOrderProductDetail(cnlPrd);

					/* 이쿠폰의 아래 쿼리 실행은 orderPayMapper.exceEcouponInvcStatus 프로시져에서 실행하기 때문에 충복 처리 가 됨.
					mypageOrderMapper.updateOrderProductDetail(cnlPrd);
					*/
					cnlPrd.setOrdStockHngTpCd("130");

					// ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
					mypageOrderMapper.insertOrderStockDetail(cnlPrd);


					// KSHOPSR-1514 E쿠폰 물류데이터 입력 오류 수정
					Map<String, Object> paramMap = new HashMap<String, Object>();
					paramMap.put("ORD_CLSF_CD", com.kth.nkshop.emc.common.util.CodeConstants.ORD_CLSF_30);
					paramMap.put("USR_ID", cnlPrd.getInstprId());
					paramMap.put("ORD_ID", claimOrdId);

					orderPayMapper.exceEcouponInvcStatus(paramMap);

					int successCnt = Integer.parseInt(StringUtil.defaultString(paramMap.get("SUCCES_CNT"), "0"));
					if (StringUtil.isEmpty(paramMap.get("RESULT_CODE")) || !"00000".equals(paramMap.get("RESULT_CODE")) || successCnt <= 0) {
						LOG.error(">>>물류데이터결과코드:{}, 결과메시지:{}, 결과성공횟수:{}", paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"), paramMap.get("SUCCES_CNT"));
						throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "E쿠폰 반품 신청이 실패하였습니다.");
					}

				}
				totalCnlAmt = totalCnlAmt.add(ordPrd.getTotalRmAmt());
			}
		}

		// 결제취소
		for (MypageOrderPayRVO pay : payList) {
			if (pay.getPayMnsIdNo() != null) {
				pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
			}

			if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
				if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
					pay.setBlanceAmt(pay.getRfnPssAmt());
					totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
				} else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
					pay.setBlanceAmt(totalCnlAmt);
					totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
				}
			}

			if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) != 0) {
				pay.setCncrId(svo.getCstId());
				pay.setInstprId(svo.getInstprId());
				pay.setMdfprId(svo.getInstprId());
				pay.setHngSysTpCd(hngSysTpCs);
				pay.setEcouponYn("Y");    // E-쿠폰 반품에 의한 결제 취소 시 결제취소 사유코드 구분 처리를 위해 추가 2021-11-09 by Andrew Kim / 취소 대상 금액이 있을 경우에만 세팅
				cnlPayList.add(pay);
			}
		}

		if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
			MypageOrderRefundSVO mypageOrderRefundSVO = null;
			if (!"".equals(svo.getAcnNo()) && !"".equals(svo.getBnId())) {
				mypageOrderRefundSVO = new MypageOrderRefundSVO();
				mypageOrderRefundSVO.setCstId(svo.getCstId());
				mypageOrderRefundSVO.setOrgOrdId(svo.getOrdId());
				mypageOrderRefundSVO.setPayMnsCtlId("52");
				mypageOrderRefundSVO.setCsClsCdVal(svo.getProductList().get(0).getCsClsCdVal());
				mypageOrderRefundSVO.setBnId(svo.getBnId());
				mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
				mypageOrderRefundSVO.setInstprId(svo.getInstprId());
				mypageOrderRefundSVO.setMdfprId(svo.getInstprId());
			}

			List<OrderPaySVO> payCancelList = mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);
			LOG.info("ECOUPON RETURN PAY CANCEL LIST =============> {}", payCancelList);
		}

		//리턴 시퀀스
		String orderWSeqs = claimOrdId; //반품 주문번호를 사용함

		rvo.setCode("200");
		rvo.setResult("success");
		rvo.setMessage("반품 처리에 성공하였습니다.");
		rvo.setOrderWSeq(orderWSeqs);

		return rvo;
	}

	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addCnlGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdCnlSeq().equals(rvo.getOrdCnlSeq()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}

	/**
	 * 상세주문내역 조회
	 */
	public MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException {
		// 주문 정보
		MypageOrderRVO rvo = mypageOrderMapper.selectOrderDetail(svo);

		if (rvo.getClaimOrdCnt() > 0) {
			rvo.setClaimOrdList(mypageOrderMapper.selectClaimDetailList(svo));
		}

		svo.setSchOrdType(rvo.getOrdType());

		// 상품 정보
		List<MypageOrderProductRVO> prdList = mypageOrderMapper.selectOrderProduct(svo);

		// 상품 정보 계층형 구조로 변경
		List<MypageOrderProductRVO> hierarchical = new ArrayList<>();

		int ordQty = 0;

		for (MypageOrderProductRVO prd : prdList) {
			ordQty = ordQty + prd.getRmQty();
			if (!"Y".equals(prd.getGfYn())) {
				prd.setGfList(new ArrayList<>());
				hierarchical.add(prd);
			} else {
				addGiftList(prd, hierarchical);
			}
		}

		rvo.setProductList(new ArrayList<>());

		for (MypageOrderProductRVO prd : hierarchical) {
			if (rvo.getOrdId().equals(prd.getOrdId())) {
				rvo.getProductList().add(prd);

				if (prd.getOrdCnlQty() > 0) {
					for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
						if (claimOrd.getOrdId().equals(prd.getOrdId())) {
							MypageClaimListRVO mypageClaimListRVO = new MypageClaimListRVO();
							mypageClaimListRVO.setOrdId(claimOrd.getOrdId());

							List<MypageOrderProductRVO> cnlPrdList = mypageClaimMapper.selectCancelProductList(mypageClaimListRVO);

							List<MypageOrderProductRVO> cnlHierarchical = new ArrayList<>(); // 계층형 구조로 변경

							for (MypageOrderProductRVO cnlPrd : cnlPrdList) {
								if (!"Y".equals(cnlPrd.getGfYn())) {
									cnlHierarchical.add(cnlPrd);
								} else {
									addCnlGiftList(cnlPrd, cnlHierarchical);
								}
							}

							claimOrd.setProductList(cnlHierarchical);
						}
					}
				}
			} else {
				for (MypageOrderRVO claimOrd : rvo.getClaimOrdList()) {
					if (claimOrd.getOrdId().equals(prd.getOrdId())) {
						if (claimOrd.getProductList() == null) {
							claimOrd.setProductList(new ArrayList<>());
						}
						claimOrd.getProductList().add(prd);
					}
				}
			}
		}

		// 상품평 등록 위한 단일(ordSeq) 상품 정보
		if (svo.getOrdSeq() != null) {
			MypageOrderProductRVO prdRvo = new MypageOrderProductRVO();
			for (MypageOrderProductRVO prd : hierarchical) {
				if (svo.getOrdSeq().equals(prd.getOrdSeq()) && svo.getOrdId().equals(prd.getOrdId())) {
					prdRvo = prd;
				}
			}

			hierarchical = new ArrayList<>();
			hierarchical.add(prdRvo);

			// 출고전취소 처리
			if ("30".equals(prdRvo.getOrdStsCd())) {
				rvo.setPartCnlPssYn("N");
				rvo.setDlvBgnYn("Y");
			}

			rvo.setProductList(hierarchical);
		}else {
			for (MypageOrderProductRVO prd : hierarchical) {
				// 출고전취소 처리
				if ("30".equals(prd.getOrdStsCd())) {
					rvo.setPartCnlPssYn("N");
					rvo.setDlvBgnYn("Y");
				}
			}
		}

		// 배송지 정보
		List<MypageOrderDlvRVO> dlvList = new ArrayList<MypageOrderDlvRVO>();
		// 할인 정보
		List<MypageOrderDsnRVO> dsnList = new ArrayList<MypageOrderDsnRVO>();
		// 결재 정보
		List<MypageOrderPayRVO> payList = new ArrayList<MypageOrderPayRVO>();

		rvo.setDlvList(new ArrayList<MypageOrderDlvRVO>());
		rvo.setDsnList(new ArrayList<MypageOrderDsnRVO>());
		rvo.setPayList(new ArrayList<MypageOrderPayRVO>());

		if ("01".equals(rvo.getOrdType())) {
			dlvList = mypageOrderMapper.selectOrderDlv(svo);

			if (rvo.getClaimOrdCnt() > 0) {
				rvo.setClaimDlvList(mypageOrderMapper.selectOrderDetailDlv(svo));
			}

			rvo.setAreaCode(orderMapper.selectCommCode("AREA_CODE"));//일반전화번호 국번
			rvo.setMobilePrefix(orderMapper.selectCommCode("MOBILE_PREFIX"));//핸드폰 전화번호 국번
			rvo.setDlvMsgCd(orderMapper.selectCommCode("DLV_MSG_TP_CD"));//배송메시지 선택
		}

		// 할인 정보
		dsnList = mypageOrderMapper.selectOrderDsn(rvo.getOrdId());

		// 결재 정보
		payList = mypageOrderMapper.selectOrderPay(svo);
/*

		for (MypageOrderPayRVO pay : payList) {
			if (pay.getPayMnsIdNo() != null) {
				pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
			}

			if ("02".equals(pay.getPayMnsCtlId()) && "10".equals(pay.getPayStsCd())) {
				rvo.setPartCnlPssYn("N");
			}

			if (ordQty > 1 && Integer.parseInt(pay.getPayMnsCtlId()) < 51 && "N".equals(pay.getParCnlPssYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
				rvo.setPartCnlPssYn("N");
			}
		}
*/

		rvo.setDlvList(dlvList);
		rvo.setDsnList(dsnList);
		rvo.setPayList(payList);

		rvo.setVbankExpDate(getVbankExpDate());

		if (!"".equals(svo.getOrderPayCtlType())) {
			rvo.setCardCodeList(orderMapper.selectCardCdInfo());// 카드 리스트

			if ("payChange".equals(svo.getOrderPayCtlType())) {
				rvo.setProductPaymentPSS(mypageOrderMapper.selectProductPssPayment(svo));// 결제 가능 수단 리스트
				// 최소 청구 할인 가져 오기
//              List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(hierarchical);
				rvo.setMinimBillingDiscountList(new ArrayList<CardRVO>());
			}
		}

		BigDecimal usePssPnAmt = BigDecimal.ZERO;

		rvo.setUsePssPnAmt(usePssPnAmt);

		return rvo;
	}

	private String getVbankExpDate() {
		int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
		return DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyy.MM.dd");
	}

	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}
}
