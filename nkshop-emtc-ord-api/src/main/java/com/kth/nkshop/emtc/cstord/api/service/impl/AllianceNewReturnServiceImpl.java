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

import java.math.BigDecimal;
import java.util.*;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceReturnMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DeliveryFeeMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageClaimMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceNewReturnService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePaySelectGoodsSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDsnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Service
public class AllianceNewReturnServiceImpl implements AllianceNewReturnService {
    
    private static final Logger LOG = LoggerFactory.getLogger(AllianceNewReturnService.class);
    
    @Autowired
    private AllianceReturnMapper returnMapper;
    
    @Autowired
    private Aes256Cipher cipher;
    
    @Autowired
    private MypageOrderMapper mypageOrderMapper;
    
    @Autowired
    private MypageMapper mypageMapper;
    
    @Autowired
    private TempOrderMapper tempOrderMapper;
    
    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;
    
    @Autowired
    private MypageClaimMapper mypageClaimMapper;
    
    @Autowired
    private OrderPayMapper orderPayMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
	private DeliveryFeeMapper deliveryFeeMapper;
    
    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;
    
    @Autowired
    private AllianceOrderMapper allianceOrderMapper;
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceCancelRVO allianceReturn(String orderNo, String custNo, String receiverSeq
                                            , String ip, String wasName, String serviceMode, String insertId
                                            , List<AlliancePaySelectGoodsSVO> returnList, String gu
                                            , String returnType, String allianceCancelNo) throws RestException {

        MypageOrderClaimSVO svo = new MypageOrderClaimSVO();
        AllianceCancelRVO rvo = new AllianceCancelRVO();
        LOG.info("==============ALLIANCE-RETURN=============");
        
        if (CommonUtil.nvl(orderNo).contentEquals("") 
                || CommonUtil.nvl(custNo).contentEquals("")
                || CommonUtil.nvl(receiverSeq).contentEquals("") 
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
            int claimCnt = returnMapper.selectReturnAbleClaimCnt(orderNo, returnList.get(i).getOrderGSeq(), returnList.get(i).getGoodsCode(), allianceCancelNo);
            if (0 < claimCnt) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("409");
                rvo.setResult("fail");
                rvo.setMessage("이미 반품 또는 교환 접수된 주문입니다. - 주문번호 - " + orderNo + " 상품코드 : " + returnList.get(i).getGoodsCode() + " - 주문일련번호(orderGSeq) - " + returnList.get(i).getOrderGSeq());
                
                return rvo;
            }
        }
        LOG.info("==============ALLIANCE-RETURN  111111111111111111");
        String receiverCustAreaGb = returnMapper.selectReturnReceiver(custNo, receiverSeq);
        if (CommonUtil.nvl(receiverCustAreaGb).contentEquals("")) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("408");
            rvo.setResult("fail");
            rvo.setMessage("회수지 주소를 찾을 수 없습니다.");
            
            return rvo;
        }
        LOG.info("==============ALLIANCE-RETURN 22222222222222222");
        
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
        // 제휴 반품 STEP 1 주문상세정보 조회 ### 이곳에서 k쇼핑 주문 데이터를 가져온다. ###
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
        
        // 메일발송 - 주문 정보
        //MypageOrderRVO orderReturnInfo = new MypageOrderRVO();
        // 메일발송 - 상품 목록
        //List<MypageOrderProductRVO> orderReturnPrdList = new ArrayList<MypageOrderProductRVO>();
        // 메일발송 - 환불 정보
        //MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);
        
        // 배송지변경 목록
        List<ChangeDeliveryDetailSVO> cstDlvAddrList = svo.getCstDlvAddrList();

        // 반품신청 주문ID
        String claimOrdId = "";
        
        // 반품신청 주문일련번호
        String claimOrdSeq = "";
        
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
        
        // 배송지 변경 처리
        if (cstDlvAddrList != null) {
            for (ChangeDeliveryDetailSVO cstDlvAddr : cstDlvAddrList) {
                // 시스템ID set
                cstDlvAddr.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);//JOIN
                cstDlvAddr.setMdfprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);//JOIN
                cstDlvAddr.setCstId(svo.getCstId());
                cstDlvAddr.setOrdId(svo.getOrdId());
                
                if(StringUtils.isEmpty(cstDlvAddr.getNewCstDlvAddrId())){
                    if("Y".equals(cstDlvAddr.getBscAddrYn())) {
                    	
                    	// 제휴 반품 STEP 2 기존 주소 정보 미사용 처리 (ORD_CST_DLV_ADDR_D)
                    	Map<String, Object> insertAddrMap = new HashMap<String, Object>();
                        insertAddrMap.put("cstId", cstDlvAddr.getCstId());
                        insertAddrMap.put("mdfprId", cstDlvAddr.getMdfprId());
                        orderPayMapper.updateCstDlvBscAddrYn(insertAddrMap);
                    }

                    // 제휴 반품 STEP 3 반품 배송지 입력 (ORD_CST_DLV_ADDR_D)
                    if(mypageMapper.insertCstDlvAddrInfo(cstDlvAddr) > 0) { //배송정보 등록
                        cstDlvAddr.setNewCstDlvAddrId(cstDlvAddr.getCstId() + "" + cstDlvAddr.getDlvAddrSeq()); //변경할 고객배송아이디
                        
                        for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                            cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());
                            
                            claimCstDlvAddrId = cstDlvAddr.getNewCstDlvAddrId();
                        }
                    }
                }else {
                    for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                        cnlPrd.setCstDlvAddrId(cstDlvAddr.getNewCstDlvAddrId());
                        
                        claimCstDlvAddrId = cstDlvAddr.getNewCstDlvAddrId();
                    }
                }
            }
        }

        for (MypageOrderProductRVO ordPrd : ordPrdList) {

            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {

                if (cnlPrd.getOrdId().equals(ordPrd.getOrdId()) && cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq())) {
                    
                    cnlPrd.setAcpWayTpCd(acpWayTpCd);
                    cnlPrd.setAllCoOrdId(allianceCancelNo);
                    //반품가능여부체크
                    if(!"Y".equals(ordPrd.getRtnPssYn())) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("반품가능 불가 상태");
                        
                        return rvo;
                    }
                    
                    //잔여수량보다 반품수량이 더 큰경우
                    if(ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        rvo.setCode("202");
                        rvo.setResult("fail");
                        rvo.setMessage("반품수량이 반품가능수량보다 많습니다.");
                        
                        return rvo;
                    }
                    
                    if ("Y".equals(ordPrd.getOrdMkgYn()) || "Y".equals(ordPrd.getInslDlvYn())) {
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        rvo.setCode("400"); // 제작/설치 상품은 반품이 불가능 합니다 일 경우만 code 400 으로 리턴 
                        rvo.setResult("fail");
                        rvo.setMessage("제작/설치 상품은 반품이 불가능 합니다.");
                        
                        return rvo;
                        
                    }
                    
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
					
					cnlPrd.setDlvArTpCd(deliveryFeeMapper.selectDlvArTpCd(dlvfSVO));
                    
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
                    cnlPrd.setInstprId(svo.getInstprId());
                    cnlPrd.setCstId(svo.getCstId());
//                    cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));
					/** emc 소스 참고 2021.04.15
                     * 반품 등록할때 수량별로 나눠 등록하다보니 반품배송비에 반품수량을 곱하면 2개이상 반품시 반품배송비가 문제가 됨
                     * ex) 3개 반품시 각 로우에 반품 비용이 5000원이 아닌 15000원의 반품배송비가 들어가게됨
                     * cnlPrd.setDlvfAmt(dlvfAmt.multiply(cnlQty));
                     */
                    cnlPrd.setDlvfAmt(dlvfAmt);
					//cnlPrd.setDlrId(ordPrd.getDlrId());
					// 매입 유형이 직매입이거나 배송 유형이 직배송/센터배송인 경우 kth 코드로 세팅 추가 2021.05.11 MOBDXDEV-188
					List<Map<String, Object>> dlrInfo = new ArrayList<Map<String, Object>>();
					String prsClsfCd = "";    // 상품의 매입유형코드 - 00 : 직매입
					String dlvMtdTpCd = "";    // 상품의 배송방식코드 - 2 : 직배송 / 3 : 센터배송
					
					// 상품의 매입유형코드와 배송방식 구분코드값이 확인되지 않을 경우는 무조건 업체의 협력사 코드 입력
					// 매입유형코드와 배송방식 구분코드가 있을 경우 직매입 또는 직배송/센터배송인 경우에만 kth 코드 입력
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
                    
                    // 적립금 부여 목록 조회
                    //List<MypageOrderPnRVO> pnList = mypageOrderMapper.selectOrderPnList(cnlPrd);
                    
                    // 적립금 부여취소 update
                    /*if (pnList != null && pnList.size() > 0) {
                        for (MypageOrderPnRVO pn : pnList) {
                            // 100 : 부여, 110 : 부여취소
                            if ("100".equals(pn.getPnHngClsfCd())) {
                                BigDecimal pnAmt = BigDecimal.ZERO;
                                
                                pn.setPnExhsTpCd("9");
                                pn.setInstprId(svo.getInstprId());
                                
                                if("N".equals(pn.getHngYn())) {
                                    // 1.ORD_CST_PN_ALWN_X 원부여취소 update
                                    if (rmQty.compareTo(cnlQty) != 0) {
                                        pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);
                                        
                                        pn.setPnExhsTpCd("0");
                                        pn.setCnlPnAmt(pnAmt);
                                    }else {
                                        pn.setCnlPnAmt(pn.getPnAlwnRmAmt());
                                    }
                                    
                                    mypageOrderMapper.updateOrderPnCancel(pn);
                                }else {
                                    pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);
                                    
                                    pn.setCnlUsePssPnAmt(pnAmt);
                                }
                                
                                // 2.ORD_CST_PN_M 업데이트
                                mypageOrderMapper.updateOrdeCstPnMaster(pn);
                            }
                        }
                    }*/

                    String allianceMdaCd = returnMapper.selectAllianceMdaCd(cnlPrd);
                    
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
                       
                        /* 해외몰 반올림에 대한 예외처리 시작 (예 : 2개 가격이 31원인경우 반품처리된경우 반올림에 의해 16원 + 16원 = 32원이 됨 */
                        /* 부분수량에 대해서는 예외처리가 되지 않기에 추후 해외몰 부분수량 반품이 되는경우 추가 예외처리 진행 필요 */
                    	if(i > 0 /* 수량이 1개 이상일경우 (i는 0부터시작) */
                    		&& (allianceMdaCd.equals("GL01")||allianceMdaCd.equals("GL02")||allianceMdaCd.equals("GL03")||allianceMdaCd.equals("GL04")||allianceMdaCd.equals("GL05")||allianceMdaCd.equals("GL06")) // 티몰, 쇼피, 라자다 인경우 */
                    		&& ordPrd.getRmQty() == i+1 									// 마지막 반품 로우에 대해서 처리 (i는 0부터시작) */
                    		&& ("00".equals(prsClsfCd) || "20".equals(prsClsfCd)) 			// 직매입 이나 위수탁인경우 */
                    		) {
                    		// 제휴 반품 STEP 7 반품 상세 테이블 저장 (ORD_ORD_BSC_D)
                    		mypageOrderMapper.insertOrderClaimLastQtyDetail(cnlPrd); // 반품 정보 저장 (ORD_ORD_BSC_D)
                    	}else {
                    		// 제휴 반품 STEP 7 반품 상세 테이블 저장 (ORD_ORD_BSC_D)
                    		mypageOrderMapper.insertOrderClaimDetail(cnlPrd); // 반품 정보 저장 (ORD_ORD_BSC_D)
                    	}
                        
                        if (dlvfAmt.compareTo(BigDecimal.ZERO) > 0) {
                            cnlPrd.setDlvfOtkClsfCd("30");

                        	LOG.info("ALLIANCE-RETURN 반품 1-3 >>주문번호 : {}, 반품 배송비 : {}",orderNo, cnlPrd.getDlvfAmt());
                        	
                        	// 제휴 반품 STEP 8 반품 배송비 저장 (ORD_ORD_DLVF_D)
                            mypageOrderMapper.insertOrderDlvfDetail(cnlPrd);
                        }
                        
                        // 적립금 부여취소 insert
                        /*if (pnList != null && pnList.size() > 0) {
                            for (MypageOrderPnRVO pn : pnList) {
                                // 100 : 부여, 110 : 부여취소
                                if ("100".equals(pn.getPnHngClsfCd())) {
                                    BigDecimal pnAmt = BigDecimal.ZERO;
                                    
                                    // 3.ORD_CST_PN_ALWN_X 부여취소 insert
                                    pn.setNewPnAlwnSttSeq(mypageOrderMapper.getPnAlwnSttSeq());
                                    pn.setClaimOrdId(claimOrdId);
                                    pn.setClaimOrdSeq(claimOrdSeq);
                                    pn.setPnHngClsfCd("110");
                                    pn.setPnIadTpCd("200");
                                    pn.setPnClsfCd("04");
                                    pn.setPnAlwnTpCd("208");
                                    pn.setPnExhsTpCd("9");
                                    pn.setInstprId(svo.getInstprId());
                                    
                                    pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP);
                                    
                                    pn.setCnlPnAmt(pnAmt);
                                    pn.setCnlPnAlwnRmAmt(BigDecimal.ZERO);
                                    
                                    if ("Y".equals(pn.getHngYn())) {
                                        pn.setPnExhsTpCd("0");
                                        pn.setCnlPnAlwnRmAmt(pnAmt);
                                    }
                                    
                                    mypageOrderMapper.insertOrderPnCancel(pn);
                                }
                            }
                        }  */                     
                        
                        // 사은품포함여부 (주문 상세에서 가져옴)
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
                                
                                // 고객별 주문실적 집계 프로시져 호출
//                              try {
//                                  SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//                                  vo.setCstId(svo.getCstId());
//                                  vo.setOrdId(svo.getOrdId());
//                                  vo.setOrdSeq(gfCnlPrd.getOrdSeq());
//                                  vo.setOrdTyp("3");
//                                  vo.setSlsTpCd(slsTpCd);
//                                  vo.setUserId(svo.getInstprId());
//                                  
//                                  mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//                                  
//                                  if (vo.getRCode() != 0) {
//                                      LOG.info("반품접수(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//                                  }
//                              }catch(Exception e) {
//                                  LOG.error("반품접수(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//                              }
                            }

                            // 제휴 반품 STEP 11 사은품 반품 수량 변경 (ORD_ORD_BSC_D, STEP 10과 테이블 다름)
                            mypageOrderMapper.updateGiftCancel(cnlPrd);
                        }
                    }

                    cnlPrd.setCnlQty(cnlQty.intValue());

                    // ORD_ORD_BSC_D[주문기본상세] 원주문 주문기본상세 update
                    // 제휴 반품 STEP 12 원주문 데이터에 반품 수량 입력 (ORD_ORD_BSC_D)
                    mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

                    // ORD_ORD_PRD_D[주문상품상세] 반품접수수량 update
                    // 제휴 반품 STEP 13 원주문 데이터에 반품 수량 입력 (ORD_ORD_PRD_D, STEP 12과 테이블 다름)
                    mypageOrderMapper.updateOrderProductDetail(cnlPrd);

                    // TODO JINU : 반품신청 재고 관리 여부 확인
                    // ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert ??
                    // mypageOrderMapper.insertOrderStockDetail(cnlPrd);
                    
                    // TODO JINU : 환불정보 관리 여부 확인
                    
                    // 고객별 주문실적 집계 프로시져 호출
//                  try {
//                      SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
//                      vo.setCstId(svo.getCstId());
//                      vo.setOrdId(svo.getOrdId());
//                      vo.setOrdSeq(cnlPrd.getOrdSeq());
//                      vo.setOrdTyp("3");
//                      vo.setSlsTpCd(slsTpCd);
//                      vo.setUserId(svo.getInstprId());
//                      
//                      mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
//                      
//                      if (vo.getRCode() != 0) {
//                          LOG.info("반품접수-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
//                      }
//                  }catch(Exception e) {
//                      LOG.error("반품접수-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
//                  }
                    
                    // 배송비조회하기 위해 set
                    ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
                    ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));
                    
                    StringBuffer csClsCdVal = new StringBuffer();
                    csClsCdVal = csClsCdVal.append(cnlPrd.getCsClsCdValNm());
                    if (StringUtils.isNotEmpty(cnlPrd.getCnlRsnDtlCnn())) {
                        csClsCdVal = csClsCdVal.append(" - ").append(cnlPrd.getCnlRsnDtlCnn());
                    }
                    ordPrd.setCsClsCdVal(csClsCdVal.toString());
                    ordPrd.setOrdStsCdNm("반품신청");
                    //orderReturnPrdList.add(ordPrd);
                }
            }
        }
        
        // 배송비 조회 목록
        List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            if (ordPrd.getRmQty() > 0) {
                // 배송비조회 취소상품목록
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(ordPrd.getPrdId());
                deliveryFeeProductSVO.setUntSeq(ordPrd.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(ordPrd.getRmQty());
                deliveryFeeProductSVO.setOrdAmt(ordPrd.getTotalRmAmt());

                // 배송비조회 배송지정보
                boolean flag = true;
                for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                    if (deliveryFeeSVO.getCstDlvAddrId().equals(svo.getCstDlvAddrId())) {
                        List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
                        temp.add(deliveryFeeProductSVO);
                        deliveryFeeSVO.setProductSVOList(temp);

                        flag = false;
                        break;
                    }
                }
                if (flag) {
                    DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
                    deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(svo.getCstDlvAddrId()));
                    List<DeliveryFeeProductSVO> temp = new ArrayList<>();
                    temp.add(deliveryFeeProductSVO);
                    deliveryFeeSVO.setProductSVOList(temp);
                    deliveryFeeSVOS.add(deliveryFeeSVO);
                }
            }
        }

        // 배송비
        BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비
        
        List<MypageOrderClaimProductSVO> orgDeliveryFeeSVOS = new ArrayList<>();
        
        MypageOrderClaimProductSVO deliveryFee = new MypageOrderClaimProductSVO();
        
        for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
            List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                    afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    LOG.info("ALLIANCE-RETURN 반품 1-4 >>주문번호 : {}, 배송비 : {}",orderNo, afTotalDlvf);
                    deliveryFee = new MypageOrderClaimProductSVO();
                    deliveryFee.setClaimOrdId(svo.getOrdId());
                    deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
                    deliveryFee.setDlvfOtkClsfCd("30"); //2021.02.15 김형주 차장 요청에 의해 반품 값인 30으로 저장하도록 변경
                    deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
                    deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                    deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf());
                    deliveryFee.setInstprId(svo.getInstprId());
                    deliveryFee.setPrdId(deliveryFeeRVO.getPrdId());
                   
                    orgDeliveryFeeSVOS.add(deliveryFee);
                }
            }
        }

        LOG.info("ALLIANCE-RETURN 반품 1-5 >>주문번호 : {}, 원주문 배송비 : {}",orderNo, ordDetail.getTotalDlvfAmt());
        LOG.info("ALLIANCE-RETURN 반품 1-6 >>주문번호 : {}, 비교 배송비 : {}",orderNo, afTotalDlvf);
        // 원주문 배송비와 비교
        if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
            for (MypageOrderClaimProductSVO mypageOrderClaimProductSVO : orgDeliveryFeeSVOS) {
                // ORD_ORD_DLVF_D[주문배송비상세] 원주문 배송비  insert
            	
            	// 배송비 협력업체 코드 수정 처리 - 직매입 (PRS_CLSF_CD가 00) 이거나 직배송 또는 센터배송 (DLV_MTD_TP_CD가 2 또는 3) 인 경우 배송비 협력업체 코드에 kth코드(100001) 세팅 처리    2020-10-27 by Andrew Kim
                List<Map<String, Object>> dlvList = new ArrayList<Map<String, Object>>();
                Map<String, Object> dlvMap = new HashMap<String, Object>();
                
                try {
                    dlvList = allianceOrderMapper.selectDlvInfoList(mypageOrderClaimProductSVO.getPrdId().toString());
                } catch(Exception e) {
                	LOG.error("ERROR : " + e.toString());
                	throw new RestException("제휴 주문 입력 시 배송비 협력업체 코드 수정 과정에서 오류가 발생 되었습니다.");
                }
                
                if(null != dlvList && 0 < dlvList.size()) {
                	dlvMap = dlvList.get(0);
                	
                	if(null != dlvMap && 0 < dlvMap.size()) {
                		String prsClsfCd = dlvMap.get("PRS_CLSF_CD").toString();
                		String dlvMtdTpCd = dlvMap.get("DLV_MTD_TP_CD").toString();
                		String entpCode = "";
                		
                		if("00".equals(prsClsfCd)) {
                			entpCode = "100001";    // 매입유형코드가 직매입(00)인 경우 협력업체코드에 kth코드(100001) 세팅 2020-10-27 by Andrew Kim
                		} else if("2".equals(dlvMtdTpCd) || "3".equals(dlvMtdTpCd)) {
                			entpCode = "100001";    // 배송방식 유형코드가 직배송(2) 또는 센터배송(3)인 경우 kth코드(100001) 세팅 2020-10-27 by Andrew Kim
                		} else {
                			entpCode = mypageOrderClaimProductSVO.getDlrId();    // 매입유형코드가 직매입이 아니고 배송방식 유형코드가 직배송이나 센터배송이 아닌 경우에는 협력업체 코드 세팅 2020-10-27 by Andrew Kim
                		}
                		
                		mypageOrderClaimProductSVO.setDlrId(entpCode);
                	}
                }

                LOG.info("ALLIANCE-RETURN 반품 1-7 >>주문번호 : {}, 저장 배송비 : {}",orderNo, mypageOrderClaimProductSVO.getDlvfAmt());
                /**
                 *  https://jira.kthcorp.com/browse/MOBDXDEV-140
                 *  2021.04.23 강치성
                 *  총 배송비 계산시 후 결제 배송비에 대해서는 계산에서 제외를 하기 때문에 무조건 후 결제로 인입되는 제휴의 경우 항상 배송비가 발생함
                 *  관련 쿼리 (com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper.selectOrderDetail)
                 *  이에 제휴의 경우 후 결제까지 포함하는 쿼리를 작성 했으나(관련 쿼리 : selectAllianceTotalDlvfAmt) 
                 *  반품의 경우 아예 insert를 않는게 맞다고 하여(방송개발팀 정희진) insert 로직에 주석처리를 함 (어차피 반품 배송비테이블(ORD_ORD_DLVF_D)에 insert 할때 배송비 + 반품 배송비로 insert 함 )
                 *  
                 *  ***********************추후 이슈 발생시 아래 항목 참고******************************
                 *  제휴의 경우 특별하게 귀책사유에 따라 반품 배송비를 0원으로 설정하는 부분이 있어 차후 반품 배송비가 이슈가 되면 판매자 귀책일때도 반품 배송비를 입력하도록 해야 함
                 *  
                 *  642라인부터 로직이 필요가 없을것 같지만 로그를 위해 남겨놓기로 함
                 */
                
//                mypageOrderMapper.insertOrderDlvfDetail(mypageOrderClaimProductSVO);
            }
        }
        
        //리턴 시퀀스
//        List<String> list = allianceOrderMapper.selectReturnClaimdtOrderWSeqNew(orderNo);
        String orderWSeqs = claimOrdId; //반품 주문번호를 사용함
        
        /* to-bo에서는 반품이 새로 생성되면 주문번호가 새로 생성되기에 seq값을 가져오는건 무의미함
         * for(String orderWSeq : list) { if("".equals(orderWSeqs)){ orderWSeqs =
         * orderWSeq; }else{ orderWSeqs = orderWSeqs + "|" + orderWSeq; } }
         */
        
        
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

        //주문정보에서 조회하는 배송비는 공통쿼리라서 손댈수 없고 제휴사에서 사용하는 배송비를 따로 추출한다.
//        MypageOrderRVO allianceTotalDlvfAmt = mypageOrderMapper.selectAllianceTotalDlvfAmt(svo);
        
        //제휴사 배송비는 선결제가 아니기 때문에 무조건 빠질수밖에 없어 따로 가져온다.
//        if(allianceTotalDlvfAmt != null) {
//        	rvo.setTotalDlvfAmt(allianceTotalDlvfAmt.getTotalDlvfAmt());
//        }
        
        svo.setSchOrdType(rvo.getOrdType());

        // 상품 정보
        List<MypageOrderProductRVO> prdList = mypageOrderMapper.selectOrderDetialProduct(svo);
        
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
        
        BigDecimal usePssPnAmt = tempOrderMapper.selectUsePssPnAmt(svo.getCstId());

        if(usePssPnAmt == null || usePssPnAmt.compareTo(BigDecimal.ZERO) < 0){
            usePssPnAmt = BigDecimal.ZERO;
        }
        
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
