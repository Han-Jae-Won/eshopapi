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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceMemberService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceNewCancelService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCsOrderSVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePaySelectGoodsSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.SpFulInvcStsCnlVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDsnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;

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
public class AllianceNewCancelServiceImpl implements AllianceNewCancelService {
    
    private static final Logger LOG = LoggerFactory.getLogger(AllianceNewCancelService.class);

    @Autowired
    private AllianceReturnMapper returnMapper;

    @Autowired
    private OrderPayMapper orderPayMapper;
    
    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;
    
    @Autowired
    private SimpleMypageServiceImpl simpleMypageService;
    
    @Autowired
    private Aes256Cipher cipher;
    
    @Autowired
    private MypagePayServiceImpl mypagePayService;
    
    @Autowired
    private AllianceMemberService memberService;
    
    @Autowired
    private AllianceCsService csService;
    
    @Autowired
    private MypageOrderMapper mypageOrderMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
	private DeliveryFeeMapper deliveryFeeMapper;
    
    @Autowired
    private AllianceOrderMapper allianceOrderMapper;
    
    @Autowired
    private MypageClaimMapper mypageClaimMapper;
    
    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceCancelRVO allianceCancel(String orderNo, String custNo, String ip, String wasName, 
            String serviceMode, String insertId, String cancelCode, String cancelMsg, String bankCode, String bankNum, String accountHolder, List<AlliancePaySelectGoodsSVO> goodsList, String gu, String allianceCancelNo, String alliance, HttpServletRequest req, String overseasCancelBeforeShipmentYN) throws RestException {
        MypageOrderClaimSVO svo = new MypageOrderClaimSVO();
        AllianceCancelRVO rvo = new AllianceCancelRVO();
        
        if (CommonUtil.nvl(orderNo).contentEquals("")
                || CommonUtil.nvl(custNo).contentEquals("")
                || CommonUtil.nvl(ip).contentEquals("")
                || CommonUtil.nvl(wasName).contentEquals("")
                || CommonUtil.nvl(serviceMode).contentEquals("")
                || CommonUtil.nvl(insertId).contentEquals("")) {
            LOG.info("ALLIANCE-CANCEL =================전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");
            
            return rvo;
        }
        LOG.info("ALLIANCE-CANCEL =======================cancel 1=============================");
        
        svo.setOrdId(orderNo);
        svo.setCstId(custNo);
        svo.setInstprId(insertId);
        
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap = allianceOrderMapper.getReceiverSeqInfo(custNo, orderNo);
        String cstDlvAddrId = resultMap.get("receiverSeq").toString();
        
        if(null != goodsList && goodsList.size() > 0) {
            List<MypageOrderClaimProductSVO> prdSvo = new ArrayList<MypageOrderClaimProductSVO>();
            for(AlliancePaySelectGoodsSVO vo : goodsList) {
                MypageOrderClaimProductSVO prdVo = new MypageOrderClaimProductSVO();
                prdVo.setOrdId(orderNo);
                prdVo.setOrdSeq(vo.getOrderGSeq());
                prdVo.setPrdId(vo.getGoodsCode());
                prdVo.setCnlQty(vo.getOrderQty());
                prdVo.setCsClsCdVal(CodeConstants.CODE_CANCELCODE);
                prdVo.setCstDlvAddrId(cstDlvAddrId);
                prdSvo.add(prdVo);
            }
            svo.setProductList(prdSvo);
        }
        
        MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
        dtlSvo.setOrdId(svo.getOrdId());
        dtlSvo.setCstId(svo.getCstId());
        dtlSvo.setPayStsCd("20");
        
        // 주문상세정보 조회
        //1-1 이곳에서 취소에 필요한 데이터를 전부 가져온다.
        MypageOrderRVO ordDetail = getOrderDetail(dtlSvo);

        // 처리시스템구분코드
        String hngSysTpCs = "";
        
        // 접수방법구분코드
        String acpWayTpCd = "";
        
        // 매출구분코드
        String slsTpCd = "";
        
        // 시스템ID set
        if ("005".equals(svo.getMdaTpCd())) {
            //CommonUtil.setMcSystemId(svo);
            //hngSysTpCs = "20";
            acpWayTpCd = "07";
            slsTpCd = "";
        } else {
            //CommonUtil.setEcSystemId(svo);
            //hngSysTpCs = "10";
            acpWayTpCd = "07";
            slsTpCd = "";
        }
        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);//JOIN
        
        // 주문 상품 목록
        List<MypageOrderProductRVO> ordPrdList = ordDetail.getProductList();
        // 주문 상품할인 목록
        List<MypageOrderDsnRVO> dsnList = ordDetail.getDsnList();
        // 주문 결제상세 목록
        List<MypageOrderPayRVO> payList = ordDetail.getPayList();
        // 결제취소 목록
        List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();
        // 주문 취소 목록
        List<MypageOrderClaimProductSVO> cnlPrdList = svo.getProductList();
        
        // 메일발송 - 주문 정보
        //MypageOrderRVO orderCancelInfo = new MypageOrderRVO();
        // 메일발송 - 상품 목록
        //List<MypageOrderProductRVO> orderCancelPrdList = new ArrayList<MypageOrderProductRVO>();
        // 메일발송 - 환불 정보
        //MypageOrderRefundRVO refundInfo = getOrderRefundAmt(svo);
        // 메일발송 - 결제 취소 목록
        List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();

        // 출고전취소 주문ID
        //String claimOrdId = "";

        // 주문금액
        BigDecimal ordAmt = BigDecimal.ZERO;
        // 차감금액
        BigDecimal cnlAmt = BigDecimal.ZERO;
        // 차감할인금액
        BigDecimal cnlDsnAmt = BigDecimal.ZERO;
        // 총잔여금액
        BigDecimal totalRmAmt = BigDecimal.ZERO;
        // 총취소금액
        BigDecimal totalCnlAmt = BigDecimal.ZERO;
        // 총취소할인금액
        BigDecimal totalCnlDsnAmt = BigDecimal.ZERO;
        // 취소수량
        BigDecimal cnlQty = BigDecimal.ZERO;
        // 잔여수량
        BigDecimal rmQty = BigDecimal.ZERO;
        // 반품배송비
        BigDecimal dlvfAmt = BigDecimal.ZERO;
        // 출고전취소 여부
        boolean dlvBgnCnlFlag = false;
        
        //취소 가능수량이 없을경우
        if(null == ordPrdList || ordPrdList.size() == 0) {
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("취소가능 수량이 없습니다.");
            
            return rvo;
        }

        //1-2 주문 유효성 검사 시작
        for (MypageOrderProductRVO ordPrd : ordPrdList) {
            
            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdList) {
                
                if (cnlPrd.getOrdSeq().equals(ordPrd.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrd.getOrdId())) {
                    LOG.info("ALLIANCE-CANCEL 취소 상품ID >> {}, ordPrd >> {}" , ordPrd.getPrdId(), ConvertUtil.objectToJson(ordPrd));
                    
                    //상품번호가 같지 않을경우
                    if(!cnlPrd.getPrdId().equals(ordPrd.getPrdId())) {
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("상품번호가 다릅니다.(k쇼핑상품번호(k쇼핑) - " + ordPrd.getPrdId() + ", k쇼핑상품번호(제휴요청) - " + cnlPrd.getPrdId() + ")");
                        
                        return rvo;
                    }
                    
                    //잔여수량보다 취소수량이 더 큰경우
                    if(ordPrd.getRmQty() < cnlPrd.getCnlQty()) {
                        rvo.setCode("202");
                        rvo.setResult("fail");
                        rvo.setMessage("취소수량이 취소가능수량보다 많습니다.");
                        
                        return rvo;
                    }
                    
                    // 취소 가능상태인지 확인
                    if (!"10".equals(ordPrd.getOrdStsCd()) && !"20".equals(ordPrd.getOrdStsCd())
                            && !"25".equals(ordPrd.getOrdStsCd()) && !"30".equals(ordPrd.getOrdStsCd())) {
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("취소 불가 상태");
                        
                        return rvo;
                    }
                    
                    cnlPrd.setAcpWayTpCd(acpWayTpCd);

                    // 출고전취소(SR등록 20191010)
                    if ("30".equals(ordPrd.getOrdStsCd())) {

                        // 해외 출고전 취소
                        if (StringUtils.equals(overseasCancelBeforeShipmentYN, "1")) {

                            // 반품 마스터 테이블 저장 및 ORD_ID 신규 생성(ORD_ID추출 : PG_SQ_ORD_KEY.FN_ORD_ID(), 마스터 테이블 저장 ORD_ORD_BSC_M)
                            String claimOrdId = mypageOrderMapper.selectCliamOrdId(); //여기서 주문번호 키값 뽑아옴 (PG_SQ_ORD_KEY.FN_ORD_ID())
                            svo.setClaimOrdId(claimOrdId);

                            mypageOrderMapper.insertOrderClaimMaster(svo); // 마스터 테이블에 뽑은 키값 저장 (ORD_ORD_BSC_M)

                            cnlPrd.setClaimOrdId(claimOrdId);
                            cnlPrd.setOrdClsfCd("70"); // 주문유형코드 "70:출고전취소"
                            cnlPrd.setOrdStsCd("70"); // 주문상태코드 "70:출고전취소접수"
                            cnlPrd.setInstprId(svo.getInstprId());
                            cnlPrd.setCstId(svo.getCstId());

                            String claimOrdSeq = "";

                            for (int i = 0; i < cnlPrd.getCnlQty(); i++) {

                                claimOrdSeq = mypageOrderMapper.selectClaimOrdSeq(claimOrdId); //ORD_SEQ값 추출 (ORD_ORD_BSC_D)에서 MAX값으로 가져옴

                                cnlPrd.setClaimOrdSeq(claimOrdSeq);

                                if (cnlPrd.getCstDlvAddrId() == null) {
                                    cnlPrd.setCstDlvAddrId(ordPrd.getCstDlvAddrId());
                                    cnlPrd.setDlvMsgTpCd(ordPrd.getDlvMsgTpCd());
                                    cnlPrd.setDlvMsgCnn(ordPrd.getDlvMsgCnn());
                                }

                                String allianceMdaCd = returnMapper.selectAllianceMdaCd(cnlPrd);

                                /* 해외몰 반올림에 대한 예외처리 시작 (예 : 2개 가격이 31원인경우 취소처리된경우 반올림에 의해 16원 + 16원 = 32원이 됨 */
                                /* 부분수량에 대해서는 예외처리가 되지 않기에 추후 해외몰 부분수량 취소가 되는경우 추가 예외처리 진행 필요 */
                                if(i > 0 /* 수량이 1개 이상일경우 (i는 0부터시작) */
                                        && (allianceMdaCd.equals("GL01")||allianceMdaCd.equals("GL02")||allianceMdaCd.equals("GL03")||allianceMdaCd.equals("GL04")||allianceMdaCd.equals("GL05")||allianceMdaCd.equals("GL06")) // 티몰, 쇼피, 라자다 인경우 */
                                        && ordPrd.getRmQty() == i+1									// 마지막 취소 로우에 대해서 처리 (i는 0부터시작) */
                                ) {
                                    // 제휴 취소 상세 테이블 저장 (ORD_ORD_BSC_D)
                                    mypageOrderMapper.insertOrderCancelClaimLastQtyDetail(cnlPrd); // 취소 정보 저장 (ORD_ORD_BSC_D)
                                }else {
                                    // 제휴 취소 상세 테이블 저장 (ORD_ORD_BSC_D)
                                    mypageOrderMapper.insertOrderCancelClaimDetail(cnlPrd); // 취소 정보 저장 (ORD_ORD_BSC_D)
                                }
                            }

                            // FUL_INVC_M[운송장마스터] 출고전취소여부 "Y" update
                            mypageOrderMapper.updateFulInvcMaster(cnlPrd);

                            // 출고전 취소 tru
                            dlvBgnCnlFlag = true;
                        } else {
                            // CS 입력
                            AllianceSaveCsSVO changeRequest = new AllianceSaveCsSVO();
//                      logger.info("==============================custNo : " + custNo);
                            Map<String, Object> custHpMap = memberService.getReceiverHp(custNo);
                            if(null != custHpMap && 0 < custHpMap.size()) {
                                String phoneNo1 = String.valueOf(custHpMap.get("RECEIVER_HP1"));
                                String phoneNo2 = String.valueOf(custHpMap.get("RECEIVER_HP2"));
                                String phoneNo3 = String.valueOf(custHpMap.get("RECEIVER_HP3"));
                                changeRequest.setPhoneNo1(phoneNo1);
                                changeRequest.setPhoneNo2(phoneNo2);
                                changeRequest.setPhoneNo3(phoneNo3);
                            }

                            StringBuilder goodsInfoSb = new StringBuilder();
                            goodsInfoSb.append("[응대 불필요]");
                            goodsInfoSb.append("[K쇼핑 주문번호] : ").append(orderNo);

                            goodsInfoSb.append("출고전취소 주문입니다.");

                            changeRequest.setChangeContent(goodsInfoSb.toString());

                            String srGu = "";
                            if(alliance.equals("GMARKET")){
                                srGu = "94";
                            }else if(alliance.equals("11ST")){
                                srGu = "194";
                            }else if(alliance.equals("AUCTION")){
                                srGu = "294";
                            }else if(alliance.equals("COUPANG")){
                                srGu = "395";
                            }else if(alliance.equals("WMP")){
                                srGu = "495";
                            }else if(alliance.equals("LOTTEON")){
                                srGu = "594";	// 출고전반품
                            }else if(alliance.equals("CAFE24")){
                                srGu = "694";
                            }else if(alliance.equals("INTERPARK")){
                                srGu = "794";
                            }else if(alliance.equals("KDEAL")){
                                srGu = "1196";  //출고전반품
                            }else if(alliance.equals("TMON")){
                                srGu = "834";   //출고전반품
                            }else if(alliance.equals("SSG")){
                                srGu = "994";   //출고전반품
                            }else if(alliance.equals("QUEENIT_API")){//QUEENIT_API : 퀸잇 직접연동 추가
                                srGu = "1092";   //출고전반품
                            }else if(alliance.equals("FSPLUS")){
                            	srGu = "1292"; //출고전반품
                            } else if(alliance.equals("HALFCLUB")){
                            	srGu = "1392"; //출고전반품
                            }else if(alliance.equals("NAVER_DIR")){
                            	srGu = "1492"; //출고전반품
                            }else if(alliance.equals("MADLAN")){
                                srGu = "1596";  //출고전반품
                            }
                            

                            rvo.setCode("800");
                            rvo.setResult("fail");
                            rvo.setMessage("이미 출고되었습니다 - 출고전취소 - CS등록");

                            List<AllianceCsOrderSVO> orderList = new ArrayList<AllianceCsOrderSVO>();
                            for(AlliancePaySelectGoodsSVO vo : goodsList) {
                                AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                                csOrderSVO.setGoodsCode(vo.getGoodsCode());
                                csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                                orderList.add(csOrderSVO);
                            }
                            int shipCnlCnt = 0;

                            shipCnlCnt = allianceOrderMapper.selectCancelBeforeShipment(alliance, orderNo);//출고전취소 접수중인지 체크

                            if(shipCnlCnt < 1) {
                                csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                            }else {
                                rvo.setMessage("출고전취소 SR등록 중복 요청되었습니다.");
                            }

                            return rvo;
                        }
                    } else {
                        
                        //업체지시시 운송장 상태 변경 프로시저 호출
                        if ("25".equals(ordPrd.getOrdStsCd())) {
                            SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
                            vo.setOrdId(cnlPrd.getOrdId());
                            vo.setOrdSeq(cnlPrd.getOrdSeq());
                            vo.setOrdCnlQty(cnlPrd.getCnlQty());
                            vo.setUserId(svo.getInstprId());
                            
                            mypageOrderMapper.callSpFulInvcStsCnl(vo);
                            
                            if (!"00000".equals(vo.getOutResultCode())) {
                                throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
                            }
                        }
                        
                        // 주문취소
                        cnlPrd.setOrdClsfCd("10");
                        
                        // 전체취소
                        if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
                            // 주문상태코드 "90"
                            cnlPrd.setOrdStsCd("90");

                            // 쿠폰
                            /*List<MypageOrderCouponRVO> couponList = mypageOrderMapper
                                    .selectOrderProductCouponList(cnlPrd);

                            if (couponList != null && couponList.size() > 0) {
                                for (MypageOrderCouponRVO coupon : couponList) {
                                    coupon.setInstprId(svo.getInstprId());
                                    // 쿠폰 취소
                                    mypageOrderMapper.updateOrderCouponCancel(coupon);
                                    // 쿠폰 신규 생성
                                    mypageOrderMapper.insertOrderCouponCancel(coupon);
                                }
                            }*/
                        }
                        
                        // 할인정보리스트
                        cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
                        rmQty = BigDecimal.valueOf(ordPrd.getRmQty());
                        totalRmAmt = ordPrd.getTotalRmAmt();
                        cnlDsnAmt = BigDecimal.ZERO;
                            
                        // 적립금 부여취소 처리
                        /*List<MypageOrderPnRVO> pnList = mypageOrderMapper.selectOrderPnList(cnlPrd);

                        if (pnList != null && pnList.size() > 0) {
                            for (MypageOrderPnRVO pn : pnList) {
                                // 100 : 부여, 110 : 부여취소
                                if ("100".equals(pn.getPnHngClsfCd())) {
                                    BigDecimal pnAmt = BigDecimal.ZERO;
                                    
                                    // 1.ORD_CST_PN_ALWN_X 부여취소 insert
                                    pn.setNewPnAlwnSttSeq(mypageOrderMapper.getPnAlwnSttSeq());
                                    pn.setPnClsfCd(null);
                                    pn.setPnAlwnTpCd(null);
                                    pn.setPnExhsTpCd("9");
                                    pn.setPnHngClsfCd("110");
                                    pn.setPnIadTpCd("200");                                 
                                    pn.setCnlPnAlwnRmAmt(BigDecimal.ZERO);
                                    pn.setInstprId(svo.getInstprId());
                                    
                                    if (rmQty.compareTo(cnlQty) != 0) {
                                        pnAmt = pn.getPnAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), BigDecimal.ROUND_UP).multiply(cnlQty);
                                        pn.setCnlPnAmt(pnAmt);
                                    }else {
                                        pn.setCnlPnAmt(pn.getPnAmt());
                                    }

                                    mypageOrderMapper.insertOrderPnCancel(pn);
                                    
                                    // 2.ORD_CST_PN_ALWN_X 원부여취소 update
                                    if (rmQty.compareTo(cnlQty) != 0) {
                                        pn.setPnExhsTpCd("0");
                                    }
                                    mypageOrderMapper.updateOrderPnCancel(pn);

                                    // 3.ORD_CST_PN_M 업데이트
                                    mypageOrderMapper.updateOrdeCstPnMaster(pn);

                                    // 4.ORD_ORD_BSC_D 전체취소 - 적립금대상구분코드 90:비대상 update
                                    if (cnlPrd.getCnlQty() == ordPrd.getRmQty()) {
                                        mypageOrderMapper.updateOrdBscPnCancel(pn);
                                    }
                                }
                            }
                        }*/

                        ordAmt = (ordPrd.getOrdAmt().divide(BigDecimal.valueOf(ordPrd.getOrdQty()), 4, BigDecimal.ROUND_FLOOR).multiply(cnlQty)).setScale(0, BigDecimal.ROUND_UP);

                        LOG.info("ALLIANCE-CANCEL ordAmt : ordPrd.getOrdAmt()(1) : {}", ordPrd.getOrdAmt());
                        LOG.info("ALLIANCE-CANCEL ordAmt :cnlQty(1) : {}", cnlQty);
                        LOG.info("ALLIANCE-CANCEL ordAmt : (ordPrd.getOrdQty() : {}", (ordPrd.getOrdQty()));
                        for (MypageOrderDsnRVO dsn : dsnList) {
                            if (cnlPrd.getOrdSeq().equals(dsn.getOrdSeq()) && ("30".equals(dsn.getOfrClsClsfCd())
                                    || "40".equals(dsn.getOfrClsClsfCd()) || "50".equals(dsn.getOfrClsClsfCd())
                                    || "70".equals(dsn.getOfrClsClsfCd()) || "80".equals(dsn.getOfrClsClsfCd()))) {
                                if ("50".equals(dsn.getOfrClsClsfCd()) && rmQty.compareTo(cnlQty) == 0) {
                                    cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt());
                                    LOG.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);
                                    LOG.info("ALLIANCE-CANCEL ordAmt : dsn.getDsnAmt()(1) : {}", dsn.getDsnAmt());
                                }else {
                                    cnlDsnAmt = cnlDsnAmt.add(dsn.getDsnAmt().multiply(cnlQty));
                                    LOG.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);
                                    LOG.info("ALLIANCE-CANCEL ordAmt : dsn.getDsnAmt()(1) : {}", dsn.getDsnAmt());
                                    LOG.info("ALLIANCE-CANCEL ordAmt : dsn.cnlQty()(1) : {}", cnlQty);
                                }
                            }
                        }

                        cnlAmt = ordAmt.subtract(cnlDsnAmt);
                        LOG.info("ALLIANCE-CANCEL ordAmt : ordAmt(1) : {}", ordAmt);
                        LOG.info("ALLIANCE-CANCEL ordAmt : cnlDsnAmt(1) : {}", cnlDsnAmt);

                        cnlPrd.setCnlAmt(cnlAmt);
                        cnlPrd.setCnlDsnAmt(cnlDsnAmt);
                        cnlPrd.setCstId(svo.getCstId());
                        cnlPrd.setInstprId(svo.getInstprId());

                        totalCnlAmt = totalCnlAmt.add(cnlAmt);
                        LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(1) : {}", totalCnlAmt);
                        totalCnlDsnAmt = totalCnlDsnAmt.add(cnlDsnAmt);

                        // 배송비조회하기 위해 set
                        ordPrd.setRmQty(ordPrd.getRmQty() - cnlPrd.getCnlQty());
                        ordPrd.setTotalRmAmt(totalRmAmt.subtract(cnlAmt));
                        
                        cnlPrd.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(cnlPrd));

                        // ORD_ORD_CNL_H[주문취소이력] insert
                        mypageOrderMapper.insertOrderCancelHistory(cnlPrd);
                        
                        // 고객별 주문실적 집계 프로시져 호출
                        /*try {
                            SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
                            vo.setCstId(svo.getCstId());
                            vo.setOrdId(svo.getOrdId());
                            vo.setOrdSeq(cnlPrd.getOrdSeq());
                            vo.setOrdCnlSeq(cnlPrd.getOrdCnlSeq());
                            vo.setOrdTyp("2");
                            vo.setSlsTpCd(slsTpCd);
                            vo.setUserId(svo.getInstprId());
                            
                            mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
                            
                            if (vo.getRCode() != 0) {
                                log.info("주문취소-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
                            }
                        }catch(Exception e) {
                            log.error("주문취소-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
                        }*/
                        
                        // ORD_ORD_BSC_D[주문기본상세] update
                        mypageOrderMapper.updateOrderBaseDetail(cnlPrd);

                        // 사은품포함여부
                        if ("Y".equals(ordPrd.getGfInclYn())) {
                            List<MypageOrderProductRVO> gfList = ordPrd.getGfList();
                            MypageOrderClaimProductSVO gfCnlSvo = null;
                            for (MypageOrderProductRVO gf : gfList) {
                                // 사은품 출고전취소 주문기본상세 신규 생성
                                gfCnlSvo = new MypageOrderClaimProductSVO();
                                gfCnlSvo.setOrdId(gf.getOrdId());
                                gfCnlSvo.setOrdSeq(gf.getOrdSeq());
                                gfCnlSvo.setOrdClsfCd(cnlPrd.getOrdClsfCd());
                                gfCnlSvo.setCnlQty(cnlPrd.getCnlQty());
                                gfCnlSvo.setCnlAmt(BigDecimal.ZERO);
                                gfCnlSvo.setCnlDsnAmt(BigDecimal.ZERO);
                                gfCnlSvo.setCsClsCdVal(cnlPrd.getCsClsCdVal());
                                gfCnlSvo.setAcpWayTpCd(acpWayTpCd);
                                gfCnlSvo.setInstprId(svo.getInstprId());
                                
                                gfCnlSvo.setOrdCnlSeq(mypageOrderMapper.selectOrdCnlSeq(gfCnlSvo));
                                
                                //업체지시시 운송장 상태 변경 프로시저 호출
                                if ("25".equals(ordPrd.getOrdStsCd())) {
                                    SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
                                    vo.setOrdId(gf.getOrdId());
                                    vo.setOrdSeq(gf.getOrdSeq());
                                    vo.setOrdCnlQty(cnlPrd.getCnlQty());
                                    vo.setUserId(svo.getInstprId());
                                    
                                    mypageOrderMapper.callSpFulInvcStsCnl(vo);
                                    
                                    if (!"00000".equals(vo.getOutResultCode())) {
                                        throw new RestException(HttpStatus.BAD_REQUEST, "사은품 운송장 상태 변경 프로시저 오류");
                                    }
                                }
                                
                                // ORD_ORD_CNL_H[주문취소이력] 사은품취소 insert
                                mypageOrderMapper.insertOrderCancelHistory(gfCnlSvo);
                                
                                // 고객별 주문실적 집계 프로시져 호출
                                /*try {
                                    SpOrdCstOrdPrstSVO vo = new SpOrdCstOrdPrstSVO();
                                    vo.setCstId(svo.getCstId());
                                    vo.setOrdId(svo.getOrdId());
                                    vo.setOrdSeq(gfCnlSvo.getOrdSeq());
                                    vo.setOrdCnlSeq(gfCnlSvo.getOrdCnlSeq());
                                    vo.setOrdTyp("2");
                                    vo.setSlsTpCd(slsTpCd);
                                    vo.setUserId(svo.getInstprId());
                                    
                                    mypageOrderMapper.callSpOrdCstOrdPrstS(vo);
                                    
                                    if (vo.getRCode() != 0) {
                                        log.info("주문취소(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", vo.toString());
                                    }
                                }catch(Exception e) {
                                    log.error("주문취소(사은품)-고객별 주문실적 집계 프로시져 오류 : {}", e.getMessage());
                                }*/
                                
                                // ORD_ORD_PRD_D[주문상품상세] 취소수량 update
                                mypageOrderMapper.updateOrderProductDetail(gfCnlSvo);
                                
                                gfCnlSvo.setInvcId(gf.getInvcId());
                                gfCnlSvo.setOrdStockHngTpCd("130");

                                // ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
                                mypageOrderMapper.insertOrderStockDetail(gfCnlSvo);
                            }

                            // ORD_ORD_BSC_D[주문기본상세] 사은품취소 update
                            mypageOrderMapper.updateGiftCancel(cnlPrd);
                        }

                        // ORD_ORD_PRD_D[주문상품상세] 취소수량 update
                        mypageOrderMapper.updateOrderProductDetail(cnlPrd);

                        cnlPrd.setInvcId(ordPrd.getInvcId());
                        cnlPrd.setOrdStockHngTpCd("130");

                        // ORD_ORD_STOCK_D[주문재고상세] 취소수량 insert
                        mypageOrderMapper.insertOrderStockDetail(cnlPrd);
                    }
                    
                    //무조건 false로 넘어옴(왜 만든건지 모르겠음)
                    if (dlvBgnCnlFlag) {
                        ordPrd.setOrdStsCdNm("주문취소중");
                    }else {
                        ordPrd.setOrdStsCdNm("주문취소");
                    }
                    
                    //orderCancelPrdList.add(ordPrd);
                }
            }
        }

        //출고전취소일때 배송비/결제 처리 안함
        //무조건 false로 넘어옴( 왜 만든건지 모르겠음)
        if (!dlvBgnCnlFlag) {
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
                    // deliveryFeeSVOS 데이터가 없기 때문에 무조건 true로 넘어감( 왜 만든건지 모르겠음)
                    boolean flag = true;
                    for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                        if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrd.getCstDlvAddrId())) {
                            List<DeliveryFeeProductSVO> temp = deliveryFeeSVO.getProductSVOList();
                            temp.add(deliveryFeeProductSVO);
                            deliveryFeeSVO.setProductSVOList(temp);
    
                            flag = false;
                            break;
                        }
                    }
                    

                    // deliveryFeeSVOS 데이터가 없기 때문에 무조건 true로 넘어감( 왜 만든건지 모르겠음)
                    if (flag) {
                        DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); // 배송 주소 세팅
                        deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(ordPrd.getCstDlvAddrId()));
                        List<DeliveryFeeProductSVO> temp = new ArrayList<>();
                        temp.add(deliveryFeeProductSVO);
                        deliveryFeeSVO.setProductSVOList(temp);
                        deliveryFeeSVOS.add(deliveryFeeSVO);
                    }
                }
            }
    
            // 배송비 조회
            BigDecimal afTotalDlvf = BigDecimal.ZERO; // 변경된 전체 배송비
            
            List<OrderDeliveryFeeSVO> orgDeliveryFeeSVOS = mypageOrderMapper.selectOrderDeliveryFeeList(svo);
            
            List<OrderDeliveryFeeSVO> afDeliveryFeeSVOS = new ArrayList<>();
    
            if (deliveryFeeSVOS.size() == 0) {
                if (ordDetail.getTotalDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
                    afTotalDlvf = ordDetail.getTotalDlvfAmt();
                    
                    // 전체 취소일 경우 배송비 취소
                    totalCnlAmt = totalCnlAmt.add(afTotalDlvf);
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(2) : {}", totalCnlAmt);
                    for (OrderDeliveryFeeSVO orgDeliveryFeeSVO : orgDeliveryFeeSVOS) {
                        orgDeliveryFeeSVO.setInstprId(svo.getInstprId());
                        // ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
                        mypageOrderMapper.insertOrderDeliveryFeeCancel(orgDeliveryFeeSVO);
                    }
                }
                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
            } else {
            	LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                OrderDeliveryFeeSVO deliveryFee = new OrderDeliveryFeeSVO();
                SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");
                for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                	deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetail.getOrdDtm())); //원주문일시의 배송비데이터로 조회
                	deliveryFeeSVO.setOrdId(ordDetail.getOrdId());  //원주문번호로 배송비일련번호 조회
                    List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
                    for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                        if ((deliveryFeeRVO.getRowspan() < 2 || deliveryFeeRVO.getRowspan() == deliveryFeeRVO.getRowRn()) && deliveryFeeRVO.getSubSumDlvf().compareTo(BigDecimal.ZERO) > 0) {
                            afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
    
                            deliveryFee = new OrderDeliveryFeeSVO();
                            deliveryFee.setOrdId(svo.getOrdId());
                            deliveryFee.setCstDlvAddrId(deliveryFeeSVO.getCstDlvAddrId());
                            deliveryFee.setDlrId(deliveryFeeRVO.getDlrId());
                            deliveryFee.setDlvPnpTpCd(deliveryFeeRVO.getDlvPnpTpCd());
                            deliveryFee.setDlvfAmt(deliveryFeeRVO.getSubSumDlvf().toString());
                            deliveryFee.setInstprId(svo.getInstprId());
                            deliveryFee.setMdfprId(svo.getInstprId());
                            afDeliveryFeeSVOS.add(deliveryFee);
                            LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        }
                        LOG.info("ALLIANCE-CANCEL cancel : deliveryFeeRVO : {}", deliveryFeeRVO.toString());
                        LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    }
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                }

                LOG.info("ALLIANCE-CANCEL cancel : {} / {}", ordDetail.getTotalDlvfAmt(), afTotalDlvf);
                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                if (ordDetail.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
                	LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    
                    List<OrderDeliveryFeeSVO> newDlvfList = new ArrayList<>();
                    List<OrderDeliveryFeeSVO> cnlDlvfList = new ArrayList<>();
                    boolean isCheck = true;
                    
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    //신규부여 배송비
                    for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
                        isCheck = true;
                        
                        LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
                            if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
                                && orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
                                && orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
                                isCheck = false;
                                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                            }
                        }
                        
                        LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        if (isCheck) {
                            newDlvfList.add(afDlvfSVO);
                            LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        }
                    }
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    
                    //취소 배송비
                    for (OrderDeliveryFeeSVO orgDlvfSVO : orgDeliveryFeeSVOS) {
                        isCheck = true;
                        LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                        
                        for (OrderDeliveryFeeSVO afDlvfSVO : afDeliveryFeeSVOS) {
                            if (orgDlvfSVO.getCstDlvAddrId().equals(afDlvfSVO.getCstDlvAddrId())
                                && orgDlvfSVO.getDlrId().equals(afDlvfSVO.getDlrId())
                                && orgDlvfSVO.getDlvfAmt().compareTo(afDlvfSVO.getDlvfAmt()) == 0) {
                                isCheck = false;
                            }
                        }
                        
                        if (isCheck) {
                            cnlDlvfList.add(orgDlvfSVO);
                        }
                    }
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    
                    for (OrderDeliveryFeeSVO cnlDlvfSVO : cnlDlvfList) {
                        cnlDlvfSVO.setInstprId(svo.getInstprId());
                        // ORD_ORD_DLVF_D[주문배송비상세] 배송비 취소 insert
                        mypageOrderMapper.insertOrderDeliveryFeeCancel(cnlDlvfSVO);
                    }
                    
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    for (OrderDeliveryFeeSVO newDlvfSVO : newDlvfList) {
                        // ORD_ORD_DLVF_D[주문배송비상세] 배송비  insert
                        orderPayMapper.insertOrderDeliveryFee(newDlvfSVO);
                    }
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                    
                    totalCnlAmt = totalCnlAmt.subtract(afTotalDlvf.subtract(ordDetail.getTotalDlvfAmt()));
                    LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(3) : {}", totalCnlAmt);
                }
            }
    
            payList = ordDetail.getPayList();
            
            // 결제상세 정렬
            Collections.sort(payList, new Comparator<MypageOrderPayRVO>() {
                @Override
                public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
                    if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
                        return 1;
                    } else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
                        return -1;
                    } else {
                        return 0;
                    }
                }
            });
            
            // 현금영수증 취소 여부
            boolean isCashReceipts = false;
    
         // 결제취소
            for (MypageOrderPayRVO pay : payList) {
                
                if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
                
                if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
                    if ("02".equals(pay.getPayMnsCtlId())) {
                        if ("10".equals(pay.getPayStsCd())) {
                            if (pay.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
                                pay.setBlanceAmt(pay.getClaimAmt());
                                pay.setRfnPssAmt(pay.getClaimAmt());
                                totalCnlAmt = totalCnlAmt.subtract(pay.getClaimAmt());
                                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(4) : {}", totalCnlAmt);
                            }else {
                                throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
                            }
                        }else {
                            if (StringUtils.isEmpty(svo.getAcnNo()) || StringUtils.isEmpty(svo.getBnId())) {
                                throw new RestException(HttpStatus.BAD_REQUEST, "환불계좌정보 누락 오류");
                            }
                            
                            if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                                pay.setBlanceAmt(pay.getRfnPssAmt());
                                totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
                                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(5) : {}", totalCnlAmt);
                            } else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
                                pay.setBlanceAmt(totalCnlAmt);
                                totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                                LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(6) : {}", totalCnlAmt);
                            }
                        }
                    }else {
                        if (pay.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                            pay.setBlanceAmt(pay.getRfnPssAmt());
                            totalCnlAmt = totalCnlAmt.subtract(pay.getRfnPssAmt());
                            LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(7) : {}", totalCnlAmt);
                        } else if (pay.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(pay.getParCnlPssYn())) {
                            pay.setBlanceAmt(totalCnlAmt);
                            totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                            LOG.info("ALLIANCE-CANCEL cancel : totalCnlAmt(8) : {}", totalCnlAmt);
                        }
                    }
                }
    
                if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
                    if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_BANK.equals(pay.getPayMnsCtlId())) {
                        isCashReceipts = true;
                    }
                    pay.setCncrId(svo.getCstId());
                    pay.setInstprId(svo.getInstprId());
                    pay.setMdfprId(svo.getInstprId());
                    pay.setHngSysTpCd(hngSysTpCs);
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
                    mypageOrderRefundSVO.setCsClsCdVal(cnlPrdList.get(0).getCsClsCdVal());
                    mypageOrderRefundSVO.setBnId(svo.getBnId());
                    mypageOrderRefundSVO.setBnNm(svo.getBnNm());
                    mypageOrderRefundSVO.setRfnAcnNo(cipher.encrypt(svo.getAcnNo()));
                    mypageOrderRefundSVO.setAcchNm(svo.getAcchNm());
                    mypageOrderRefundSVO.setInstprId(svo.getInstprId());
                    mypageOrderRefundSVO.setMdfprId(svo.getInstprId());
                }
                payCancelList = mypagePayService.setPayCancel(cnlPayList, mypageOrderRefundSVO);//취소환불처리
            } else {
                LOG.info("ALLIANCE-CANCEL "+orderNo + " totalCnlAmt >>> " + totalCnlAmt);
                throw new RestException(HttpStatus.BAD_REQUEST, "환불 금액이  올바르지 않습니다.");
            }
            //기존 발급 받은 현금영수증 취소 처리
            /*if (isCashReceipts) {
                cancelCashReceipts(svo.getOrdId(), svo.getCstId(), svo.getInstprId(), "4", "1");
                
                if (deliveryFeeSVOS.size() > 0) {   //부분취소
                    // 잔여금액에 대해서 영수증 발급 처리
                    LOG.info("잔여금액에 대해서 영수증 발급 처리 : {}", svo.toString());
                }
            }*/
        }
        
        List<String> list = allianceOrderMapper.selectCanceldtOrderWSeq(orderNo);
        String orderWSeqs = "";
        
        for(String orderWSeq : list) {
            if("".equals(orderWSeqs)){
                orderWSeqs = orderWSeq;
            }else{
                orderWSeqs = orderWSeqs + "|" + orderWSeq;
            }
        }
        
        rvo.setCode("200");
        rvo.setResult("success");
        rvo.setMessage("결제 취소에 성공하였습니다.");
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
    @Override
    public MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws RestException {
        // 주문 정보
        MypageOrderRVO rvo = mypageOrderMapper.selectOrderDetail(svo);
        
        MypageOrderRVO allianceTotalDlvfAmt = mypageOrderMapper.selectAllianceTotalDlvfAmt(svo);
        
        //주문정보에서 조회하는 배송비는 공통쿼리라서 손댈수 없고 제휴사에서 사용하는 배송비를 따로 추출한다.
        //제휴사 배송비는 선결제가 아니기 때문에 무조건 빠질수밖에 없어 따로 가져온다.
        if(allianceTotalDlvfAmt != null) {
        	rvo.setTotalDlvfAmt(allianceTotalDlvfAmt.getTotalDlvfAmt());
        }
        
        if (rvo.getClaimOrdCnt() > 0) {
            rvo.setClaimOrdList(mypageOrderMapper.selectClaimDetailList(svo));
        }

        svo.setSchOrdType(rvo.getOrdType());

        // 상품 정보
        List<MypageOrderProductRVO> prdList = mypageOrderMapper.selectOrderDetialProduct(svo);
        
        // 상품 정보 계층형 구조로 변경
        List<MypageOrderProductRVO> hierarchical = new ArrayList<>();

        for (MypageOrderProductRVO prd : prdList) {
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
    
    /**
     * 취소/반품 환불금액 조회
     * 
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageOrderService#getOrderRefundAmt(com.kth.nkshop.emtc.domain.cst.mypage.MypageOrderClaimSVO)
     */
    @Override
    public MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException {
        MypageOrderRefundRVO rvo = new MypageOrderRefundRVO();

        MypageOrderDetailSVO dtlSvo = new MypageOrderDetailSVO();
        dtlSvo.setOrdId(svo.getOrdId());
        dtlSvo.setCstId(svo.getCstId());

        // 주문상세정보 조회
        MypageOrderRVO ordDetailInfo = getOrderDetail(dtlSvo);

        // 주문 상품 목록
        List<MypageOrderProductRVO> ordPrdInfoList = ordDetailInfo.getProductList();
        // 주문 상품할인 목록
        List<MypageOrderDsnRVO> ordDsnInfoList = ordDetailInfo.getDsnList();
        // 주문 결제상세 목록
        List<MypageOrderPayRVO> payInfoList = ordDetailInfo.getPayList();
        // 클레임 상품 목록
        List<MypageOrderClaimProductSVO> cnlPrdInfoList = svo.getProductList();
        // 결제취소 목록
        List<MypageOrderPayRVO> cnlPayInfoList = new ArrayList<MypageOrderPayRVO>();
        // 할인상세 목록
        List<MypageOrderDsnRVO> dsnInfoList = new ArrayList<MypageOrderDsnRVO>();

        // 주문금액
        BigDecimal ordAmt = BigDecimal.ZERO;
        // 차감금액
        BigDecimal dsnAmt = BigDecimal.ZERO;
        // 취소금액
        BigDecimal cnlAmt = BigDecimal.ZERO;
        // 반품배송비
        BigDecimal rtnDlvfAmt = BigDecimal.ZERO;
        // 총잔여금액
        BigDecimal totalRmAmt = BigDecimal.ZERO;
        // 총취소금액
        BigDecimal totalCnlAmt = BigDecimal.ZERO;
        // 주문수량
        BigDecimal ordQty = BigDecimal.ZERO;
        // 잔여수량
        BigDecimal rmQty = BigDecimal.ZERO;
        // 취소수량
        BigDecimal cnlQty = BigDecimal.ZERO;

        for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {
            
            ordPrdInfo.setCnlAmt(BigDecimal.ZERO);

            for (MypageOrderClaimProductSVO cnlPrd : cnlPrdInfoList) {

                if (cnlPrd.getOrdSeq().equals(ordPrdInfo.getOrdSeq()) && cnlPrd.getOrdId().equals(ordPrdInfo.getOrdId())) {
                    ordQty = BigDecimal.valueOf(ordPrdInfo.getOrdQty());
                    rmQty = BigDecimal.valueOf(ordPrdInfo.getRmQty());
                    cnlQty = BigDecimal.valueOf(cnlPrd.getCnlQty());
                    totalRmAmt = ordPrdInfo.getTotalRmAmt();

                    ordAmt = ordAmt.add(ordPrdInfo.getOrdAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

                    // 할인정보리스트
                    for (MypageOrderDsnRVO ordDsnInfo : ordDsnInfoList) {
                        if (cnlPrd.getOrdSeq().equals(ordDsnInfo.getOrdSeq()) && ("30".equals(ordDsnInfo.getOfrClsClsfCd())
                                || "40".equals(ordDsnInfo.getOfrClsClsfCd()) || "50".equals(ordDsnInfo.getOfrClsClsfCd())
                                || "70".equals(ordDsnInfo.getOfrClsClsfCd()) || "80".equals(ordDsnInfo.getOfrClsClsfCd()))) {
                            if ("50".equals(ordDsnInfo.getOfrClsClsfCd()) && rmQty.compareTo(cnlQty) == 0) {
                                dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt());
                                ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt());
                            }else {
                                dsnAmt = dsnAmt.add(ordDsnInfo.getDsnAmt().multiply(cnlQty));
                                ordDsnInfo.setTotalDsnAmt(ordDsnInfo.getDsnAmt().multiply(cnlQty));
                            }
                            dsnInfoList.add(ordDsnInfo);
                        }
                    }
                    
                    if(totalRmAmt != BigDecimal.ZERO) {
                        cnlAmt = totalRmAmt.divide(rmQty, BigDecimal.ROUND_UP).multiply(cnlQty).subtract(dsnAmt);
                    }

                    // 배송비조회하기 위해 set
                    ordPrdInfo.setCnlQty(cnlPrd.getCnlQty());
                    ordPrdInfo.setCnlAmt(cnlAmt);
                    ordPrdInfo.setDspAmt(ordPrdInfo.getDspAmt().divide(ordQty, BigDecimal.ROUND_UP).multiply(cnlQty));

                    // 반품배송비
                    if ("30".equals(svo.getCsTpCd()) || "25".equals(svo.getCsTpCd())) {
                    	// 배송지역구분코드 구하기 
						DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();
						
						List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();
						
						DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
						dlvfPrdSVO.setPrdId(cnlPrd.getPrdId());
						
						productSVOList.add(dlvfPrdSVO);
						
						dlvfSVO.setProductSVOList(productSVOList);
						
						// 반품 배송비 계산(제주/도서산산 포함)
						if (!StringUtils.isEmpty(svo.getNewZipNo())) {
							dlvfSVO.setZipNo(svo.getNewZipNo());
							dlvfSVO.setDlvBscAddr(svo.getNewLnmBscAddr());
						}else if (!StringUtils.isEmpty(svo.getNewCstDlvAddrId())) {
							dlvfSVO.setCstDlvAddrId(svo.getNewCstDlvAddrId());
						}else {
							dlvfSVO.setCstDlvAddrId(ordPrdInfo.getCstDlvAddrId());
						}
						
						cnlPrd.setDlvArTpCd(deliveryFeeMapper.selectDlvArTpCd(dlvfSVO));
                        
                        BigDecimal rtnDeliveryAmt = mypageOrderMapper.selectRtnDeliveryAmt(cnlPrd);
                        
                        if (rtnDeliveryAmt != null) {
                            rtnDlvfAmt = rtnDlvfAmt.add(rtnDeliveryAmt.multiply(cnlQty).multiply(BigDecimal.valueOf(-1)));
                        }
                    }
                }
            }
        }

        // 배송비 조회 목록
        List<DeliveryFeeSVO> deliveryFeeSVOS = new ArrayList<>();

        for (MypageOrderProductRVO ordPrdInfo : ordPrdInfoList) {
            if (ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty() > 0) {
                // 배송비조회 취소상품목록
                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                deliveryFeeProductSVO.setPrdId(ordPrdInfo.getPrdId());
                deliveryFeeProductSVO.setUntSeq(ordPrdInfo.getUntSeq());
                deliveryFeeProductSVO.setOrdQty(ordPrdInfo.getRmQty()-ordPrdInfo.getCnlQty());
                deliveryFeeProductSVO.setOrdAmt(ordPrdInfo.getTotalRmAmt().subtract(ordPrdInfo.getCnlAmt()));

                // 배송비조회 배송지정보
                boolean flag = true;
                for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
                    if (deliveryFeeSVO.getCstDlvAddrId().equals(ordPrdInfo.getCstDlvAddrId())) {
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
        SimpleDateFormat fm = new SimpleDateFormat("yyyyMMddHHmmss");

        if (deliveryFeeSVOS.size() != 0) {
            for (DeliveryFeeSVO deliveryFeeSVO : deliveryFeeSVOS) {
            	deliveryFeeSVO.setOrgOrdDtm(fm.format(ordDetailInfo.getOrdDtm())); //원주문일시의 배송비데이터로 조회
            	deliveryFeeSVO.setOrdId(ordDetailInfo.getOrdId());  //원주문번호로 배송비일련번호 조회
                List<DeliveryFeeRVO> deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); // 배송비 조회
                for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                    if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()) {
                        afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    }
                    if (deliveryFeeRVO.getRowspan() <= 1) {
                        afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                    }
                }
            }
        }

        // 원주문 배송비와 비교
        if (ordDetailInfo.getTotalDlvfAmt().compareTo(afTotalDlvf) != 0) {
            rvo.setTotalDlvfAmt(ordDetailInfo.getTotalDlvfAmt().subtract(afTotalDlvf));
        } else {
            rvo.setTotalDlvfAmt(BigDecimal.ZERO);
        }

        // 반품배송비
        if ("30".equals(svo.getCsTpCd())) {
            rvo.setRtnDlvfAmt(rtnDlvfAmt);
        }else if ("25".equals(svo.getCsTpCd())) {
            rvo.setTotalDlvfAmt(BigDecimal.ZERO);
            rvo.setRtnDlvfAmt(rtnDlvfAmt);
        }else {
            rvo.setRtnDlvfAmt(BigDecimal.ZERO);
        }
        
        // 결제상세 정렬
        Collections.sort(payInfoList, new Comparator<MypageOrderPayRVO>() {
            @Override
            public int compare(MypageOrderPayRVO o1, MypageOrderPayRVO o2) {
                if (Integer.parseInt(o1.getPayMnsCtlId()) > Integer.parseInt(o2.getPayMnsCtlId())) {
                    return 1;
                } else if (Integer.parseInt(o1.getPayMnsCtlId()) < Integer.parseInt(o2.getPayMnsCtlId())) {
                    return -1;
                } else {
                    return 0;
                }
            }
        });
        
        totalCnlAmt = ordAmt.subtract(dsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt);

        // 환불정보
        for (MypageOrderPayRVO payInfo : payInfoList) {
            
            if (totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
            
            if ("N".equals(payInfo.getCnlYn()) && payInfo.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
                if ("02".equals(payInfo.getPayMnsCtlId())) {
                    if ("10".equals(payInfo.getPayStsCd())) {
                        if (payInfo.getClaimAmt().compareTo(totalCnlAmt) <= 0) {
                            payInfo.setBlanceAmt(payInfo.getClaimAmt());
                            payInfo.setRfnPssAmt(payInfo.getClaimAmt());
                            totalCnlAmt = totalCnlAmt.subtract(payInfo.getClaimAmt());
                        }else {
                            throw new RestException(HttpStatus.BAD_REQUEST, "부분취소 불가 오류");
                        }
                    }else {
                        if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                            payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
                            totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
                        } else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0) {
                            payInfo.setBlanceAmt(totalCnlAmt);
                            totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                        }
                    }
                }else {
                    if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) <= 0) {
                        payInfo.setBlanceAmt(payInfo.getRfnPssAmt());
                        totalCnlAmt = totalCnlAmt.subtract(payInfo.getRfnPssAmt());
                    } else if (payInfo.getRfnPssAmt().compareTo(totalCnlAmt) > 0 && "Y".equals(payInfo.getParCnlPssYn())) {
                        payInfo.setBlanceAmt(totalCnlAmt);
                        totalCnlAmt = totalCnlAmt.subtract(totalCnlAmt);
                    }
                }
            }

            if (payInfo.getBlanceAmt() != null && payInfo.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
                payInfo.setCncrId(svo.getCstId());
                payInfo.setInstprId(svo.getInstprId());
                payInfo.setMdfprId(svo.getInstprId());
                cnlPayInfoList.add(payInfo);
            }
        }

        // 환불계좌정보 필요 여부 : 무통장입금, 핸드폰익월결제
        boolean flag = false;
        for (MypageOrderPayRVO cnlPayInfo : cnlPayInfoList) {
            if ("02".equals(cnlPayInfo.getPayMnsCtlId())) {
                flag = true;
                break;
            }
            if ("10".equals(cnlPayInfo.getPayMnsCtlId())) {
                if (DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(cnlPayInfo.getApvDtm(),"yyyyMM"))){
                    flag = true;
                    break;
                }
            }
        }
        
        if (flag) {
            // 환불계좌정보 조회
            RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
            refundAccountSVO.setCstId(ordDetailInfo.getCstId());
            refundAccountSVO.setCurrentPage(1);
            refundAccountSVO.setRowsPerPage(1);
            refundAccountSVO.setRowsPerList(1);

            PagingVO<RefundAccountRVO> pagingVO = simpleMypageService.findRefundAccount(refundAccountSVO);

            if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
                rvo.setRefundAccount(pagingVO.getList().get(0));
            }
        }

        rvo.setOrdType(ordDetailInfo.getOrdType());
        rvo.setOrdAmt(ordAmt);
        rvo.setDsnAmt(dsnAmt);
        rvo.setTotalRmAmt(ordAmt.subtract(dsnAmt).add(rvo.getTotalDlvfAmt()).add(rtnDlvfAmt));
        rvo.setDsnList(dsnInfoList);
        rvo.setPayList(cnlPayInfoList);
        
        return rvo;
    }
    
}
