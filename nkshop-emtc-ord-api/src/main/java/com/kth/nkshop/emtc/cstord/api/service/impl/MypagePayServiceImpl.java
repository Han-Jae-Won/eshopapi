/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.encrypt.Sha256KiccEncrypt;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.IntegrationOrderPayRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccChangeTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccChangeTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.RefundInfoSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelRefundTransSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayCancelsRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayPaymentsRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayCancelsSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayRefundReceiveAccountSVO;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.KtVoucherMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgLogMapper;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelRVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransSVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * @since 2019.03.21.
 */
@Service
public class MypagePayServiceImpl implements MypagePayService {

    private static final Logger LOG = LoggerFactory.getLogger(MypagePayServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.MypagePayServiceImpl");

    @Value("${kicc.sha.secret}")
    private String kiccShaKey;
    @Autowired
    private KiccPayService kiccPayService;
    @Autowired
    private TossPayService tossPayService;
    @Autowired
    private IniPayService iniPayService;
    @Autowired
    private InicisService inicisService;

    @Autowired
    private KcpPayService kcpPayService;

    @Autowired
    private SmilePayService smilePayService;

    @Autowired
    private TvHubPayService tvHubPayService;

    @Autowired
    private MobiliansPayService mobiliansPayService;

    @Autowired
    private OrderPayMapper orderPayMapper;
    
    @Autowired
    private MypageOrderMapper mypageOrderMapper;

    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    private PgLogService pgLogService;

    @Autowired
    protected OrderMapper orderMapper;
    
    @Autowired
    private PgLogMapper pgLogMapper;

    @Autowired
    private Aes256Cipher cipher;

    @Value("${kcp.pay.site.cd}")
    private String kcpPaySiteCd;

    @Value("${kcp.pay.site.key}")
    private String kcpPaySiteKey;

    @Value("${kcp.pay.wrbc.site.cd}")
    private String kcpPayWrbcSiteCd;

    @Value("${kcp.pay.wrbc.site.key}")
    private String kcpPayWrbcSiteKey;

    @Value("${kcp.pay.noInterest.site.cd}")
    private String kcpPayNoInterestSiteCd;

    @Value("${kcp.pay.noInterest.site.key}")
    private String kcpPayNoInterestSiteKey;

    @Value("${kcp.pay.payco.site.cd}")
    private String kcpPaycoSiteCd;

    @Value("${kcp.pay.payco.site.key}")
    private String kcpPaycoSiteKey;
    
    @Autowired
    private NaverPayService naverPayService;
    
    @Autowired
    private KtVoucherMapper ktVoucherMapper;
    
	@Autowired
	private AppCardPayService appCardPayService;

    @Autowired
    private GiftishowAlphaPointApiService giftishowAlphaPointApiService;

    @Autowired
    private CustomerService customerService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    /**
     * 결재취소
     *
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypagePayService#setPayCancel(List<MypageOrderPayRVO>)
     */
    @Override
    public List<OrderPaySVO> setPayCancel(List<MypageOrderPayRVO> payList, MypageOrderRefundSVO mypageOrderRefundSVO) throws RestException {

        int stateCnt = 0;

        // 포인트 차감 취소 여부 (포인트 차감 취소 이후 포인트 외 결제수단 취소 오류시 포인트 차감을 해야 하기 위한 판단값)
        boolean isPointCanceled = false;

        List<OrderPaySVO> payCancelList = new ArrayList<>();

        LOG.info(">>>>>>>>>>>>>setPayCancel payList :{}", payList);
         
        for (MypageOrderPayRVO pay : payList) {
            LOG.info(">>>>>>>>>>>>>setPayCancel pay :{}", pay);

        	pay.setOrgPayId(pay.getPayId());
            
            BigDecimal balanceAmt = pay.getBlanceAmt(); // 취소금액
            BigDecimal rfnPssAmt = pay.getRfnPssAmt().subtract(balanceAmt); // 환불 가능 금액 - 잔여 금액

            OrderPaySVO insertOrderPaySVO = new OrderPaySVO();
            insertOrderPaySVO.setOrgPayId(pay.getPayId());
            insertOrderPaySVO.setCstId(pay.getCstId());//고객ID
            //교환 취소 여부
            if("Y".equals(pay.getExchangeCancelYn())){
                insertOrderPaySVO.setOrgOrdId(pay.getOrgOrdId());//원주문ID
            }else{
                insertOrderPaySVO.setOrgOrdId(pay.getOrdId());//원주문ID
            }
            insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_90);//결제상태코드
            insertOrderPaySVO.setPgCoId(pay.getPgCoId());//PG사ID

            insertOrderPaySVO.setMid(pay.getMid());
            insertOrderPaySVO.setTrstIdVal(pay.getTrstIdVal());

            insertOrderPaySVO.setPayMnsId(pay.getPayMnsId());//결제수단ID
            insertOrderPaySVO.setPayMnsIdNm(pay.getPayMnsIdNm());//결제수단ID명
            insertOrderPaySVO.setPayMnsIdNo(aes256Cipher.encrypt(pay.getPayMnsIdNo()));//결제수단ID번호
            insertOrderPaySVO.setOwnNm(pay.getOwnNm());//주문자

            insertOrderPaySVO.setIntfYn(pay.getIntfYn());//무이자여부
            insertOrderPaySVO.setClaimAmt(String.valueOf(balanceAmt));//청구금액
            insertOrderPaySVO.setRfnPssAmt("0");//환불가능금액
            insertOrderPaySVO.setParCnlPssYn(pay.getParCnlPssYn());//부분취소가능여부
            insertOrderPaySVO.setOldDataYn("N");//기존데이터여부
            insertOrderPaySVO.setHngSysTpCd(pay.getHngSysTpCd());//처리시스템구분코드
            insertOrderPaySVO.setInstprId(pay.getInstprId());
            insertOrderPaySVO.setMdfprId(pay.getMdfprId());
            insertOrderPaySVO.setOrgPayStsCd(pay.getPayStsCd()); // KSHOPSR-9518 무통장입금(입금전/입금후 상태에 따라 알림톡 템플릿 코드 변경)
            
            // 부분 취소 시에도 승인번호와 승인일시 입력되도록 수정 2022-06-20 by Andrew Kim
            if(null != pay.getApvNo() && !"".equals(pay.getApvNo()) && 0 < pay.getApvNo().length()) {
                insertOrderPaySVO.setApvNo(pay.getApvNo());
            }
            insertOrderPaySVO.setApvDtm(DateUtil.getToday("yyyyMMddHHmmss"));    // 승인일시는 현재일시로 입력되도록 처리 2022-06-20 by Andrew Kim

            // E-쿠폰 반품에 의한 결제 취소인 경우 결제취소 사유 코드 300 세팅 처리 추가 2021-11-09 by Andrew Kim
            if(null != pay.getEcouponYn() && !"".equals(pay.getEcouponYn())) {
                if(!"Y".equals(pay.getEcouponYn())) {
                    insertOrderPaySVO.setPayCnlRsnCd("100");
                } else {
                    insertOrderPaySVO.setPayCnlRsnCd("300");
                }
            } else {
                insertOrderPaySVO.setPayCnlRsnCd("100");
            }

            insertOrderPaySVO.setCncrId(pay.getCncrId());
            
            insertOrderPaySVO.setTvPayTrstIdVal(pay.getTvPayTrstIdVal());
            insertOrderPaySVO.setTvPayMid(pay.getTvPayMid());

            // PAY_ID 채번.
            insertOrderPaySVO.setPayId(orderPayMapper.selectPayId());
            //결제수단명 - 선물하기 알림톡 전송시 필요 
            insertOrderPaySVO.setPayMnsNm(pay.getPayMnsNm());

            // 결제 취소 시 청구할인율을 무조건 0 으로 넣고 있는 부분 수정 2022-06-15 by Andrew Kim
            if(Integer.parseInt(pay.getClaimDsnRt()) > 0) {
                insertOrderPaySVO.setClaimDsnRt(pay.getClaimDsnRt());
            }
            insertOrderPaySVO.setInttMms(pay.getInttMms());
            
            OrderPaySVO updateOrderPaySVO = new OrderPaySVO();
            updateOrderPaySVO.setPayId(pay.getPayId());
            updateOrderPaySVO.setRfnPssAmt(rfnPssAmt.toString());

            // E-쿠폰 반품에 의한 결제 취소인 경우 결제취소 사유 코드 300 세팅 처리 추가 2021-11-09 by Andrew Kim
            if(null != pay.getEcouponYn() && !"".equals(pay.getEcouponYn())) {
                if(!"Y".equals(pay.getEcouponYn())) {
                    updateOrderPaySVO.setPayCnlRsnCd("100");
                } else {
                    updateOrderPaySVO.setPayCnlRsnCd("300");
                }
            } else {
                updateOrderPaySVO.setPayCnlRsnCd("100");
            }

            // E-쿠폰 반품인 경우 승인번호는 원주문의 승인번호, 승인일시는 현재일시로 입력 처리 2021-11-12 by Andrew Kim
            if(null != pay.getEcouponYn() && !"".equals(pay.getEcouponYn())) {
                if(!"Y".equals((pay.getEcouponYn()))) {

                } else {
                    insertOrderPaySVO.setApvDtm(DateUtil.getToday("yyyyMMddHHmmss"));

                    // 승인번호가 없는 경우에는 세팅하지 않음 (적립금 결제의 경우)
                    if(null != pay.getApvNo() && !"".equals(pay.getApvNo())) {
                        insertOrderPaySVO.setApvNo(pay.getApvNo());
                    }
                }
            }

            LOG.info(">>>>>>>>>>>>>setPayCancel insertOrderPaySVO :{}", insertOrderPaySVO);

            updateOrderPaySVO.setMdfprId(pay.getMdfprId());
            updateOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_22);//결제상태코드

            PayCancelTransRVO payCancelTransRVO = null;
            
        	switch (pay.getPayMnsCtlId()) {

            case PgConstants.PAY_MNS_CTL_ID_POINTMONEY:/*적립금*/
            	//적립금 사용취소처리
                OrderPointUseRVO orderPointUseRVO = new OrderPointUseRVO();
                orderPointUseRVO.setCstId(pay.getCstId());
                orderPointUseRVO.setPnHngClsfCd(CodeConstants.PN_HNG_CLSF_CD_210);// 사용취소 210
                orderPointUseRVO.setPnIadTpCd(CodeConstants.PN_IAD_TP_CD_100);//증가
                orderPointUseRVO.setOrgPayId(pay.getPayId());
                orderPointUseRVO.setUseAmt(balanceAmt);
                orderPointUseRVO.setOrdId(pay.getOrdId());
                orderPointUseRVO.setPayId(insertOrderPaySVO.getPayId());
                orderPointUseRVO.setInstprId(pay.getInstprId());
                orderPointUseRVO.setMdfprId(pay.getMdfprId());
                orderPayMapper.insertOrderCstPointUse(orderPointUseRVO);
                
                //적립금 마스터 테이블 업데이트
                orderPointUseRVO.setUseAmt(balanceAmt.multiply(new BigDecimal(-1)));
                orderPayMapper.updateOrderCstPointUseM(orderPointUseRVO);
                
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_POINTMONEY);
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
                 stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                /*환불 관련 추가 2019-11-26*/
                if(!DateUtil.format(new Date(),"yyyyMM").equals(DateUtil.format(pay.getApvDtm(),"yyyyMM"))){
                    pay.setCancelRefundYn("Y");
                    pay.setRfnAcnNo(cipher.decrypt(mypageOrderRefundSVO.getRfnAcnNo()));
                    pay.setAcchNm(mypageOrderRefundSVO.getAcchNm());
                    pay.setPgBankCode(this.getPgBankCode(pay.getPgCoId(),mypageOrderRefundSVO.getBnId()));

                    //환불시 스마트로에서 사용할 값
                    pay.setBuyerEmail(mypageOrderRefundSVO.getBuyerEmail());
                    pay.setBuyerTel(mypageOrderRefundSVO.getBuyerTel());
                    pay.setGoodsName(mypageOrderRefundSVO.getGoodsName());
                    pay.setGoodsCnt(mypageOrderRefundSVO.getGoodsCnt());
                    
                    // KSHOPSR-8263 무통장 결제 취소시 환불계좌정보 처리 개선 (환불계좌번호 입력) 
                    insertOrderPaySVO.setPayMnsIdNo(mypageOrderRefundSVO.getRfnAcnNo());
                    insertOrderPaySVO.setPayMnsId(mypageOrderRefundSVO.getBnId());
                    insertOrderPaySVO.setPayMnsIdNm(mypageOrderRefundSVO.getBnNm());
                }
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                /*환불 관련 추가 2019-11-26*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                if("90".equals(pay.getPayStsCd())){
                    pay.setCancelRefundYn("Y");
                    pay.setRfnAcnNo(cipher.decrypt(mypageOrderRefundSVO.getRfnAcnNo()));
                    pay.setAcchNm(mypageOrderRefundSVO.getAcchNm());
                    pay.setPgBankCode(this.getPgBankCode(pay.getPgCoId(),mypageOrderRefundSVO.getBnId()));

                    //환불시 스마트로에서 사용할 값
                    pay.setBuyerEmail(mypageOrderRefundSVO.getBuyerEmail());
                    pay.setBuyerTel(mypageOrderRefundSVO.getBuyerTel());
                    pay.setGoodsName(mypageOrderRefundSVO.getGoodsName());
                    pay.setGoodsCnt(mypageOrderRefundSVO.getGoodsCnt());
                    
                    // KSHOPSR-8263 무통장 결제 취소시 환불계좌정보 처리 개선 (환불계좌번호 입력) 
                    insertOrderPaySVO.setPayMnsIdNo(mypageOrderRefundSVO.getRfnAcnNo());
                    insertOrderPaySVO.setPayMnsId(mypageOrderRefundSVO.getBnId());
                    insertOrderPaySVO.setPayMnsIdNm(mypageOrderRefundSVO.getBnNm());
                }
                
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO:/*카카오*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK:/*카카오*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO_BANK);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_SAMSUNG:/*삼성페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_SAMSUNG);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_KPAY:/*K페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KPAY);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS: /*토스 추가 2021-12-14 by Andrew Kim*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS);
            	payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
            	break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS_POINT: /*토스 추가 2021-12-14 by Andrew Kim*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS_POINT);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO: /*페이코 추가 2021-12-14 by Andrew Kim*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO);
            	payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
            	break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK: /*페이코 추가 2021-12-14 by Andrew Kim*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO_BANK);
                payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_TV:/*TV소액결제환불 무조건 모빌리언스*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TV);
                payCancelTransRVO = mobiliansPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALLIANCE:/*제휴 외상매출*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALLIANCE);
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_NAVERPAY:
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_NAVERPAY);
                payCancelTransRVO = naverPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
            	break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT: /* 알파포인트 */
                /*
                // 기존 (구) 알파포인트 로직
                KtVoucherSVO alphaSvo = new KtVoucherSVO();
                alphaSvo.setCstId(pay.getCstId());
                alphaSvo.setApnHngClsfCd("210"); // 알파포인트 사용 취소
                alphaSvo.setUsePssAlphaPnAmt(balanceAmt);
                alphaSvo.setOrdId(pay.getOrdId());
                alphaSvo.setOrgPayId(pay.getPayId());
                alphaSvo.setPayId(insertOrderPaySVO.getPayId());
                alphaSvo.setInstprId(pay.getInstprId());
                alphaSvo.setMdfprId(pay.getMdfprId());

                ktVoucherMapper.insertOrdCstApnUseX(alphaSvo);
                ktVoucherMapper.execSP_ORD_CST_APN_USE_STT_DIV(alphaSvo);

                String resultCode = StringUtils.defaultString(alphaSvo.getOutResultCode(), "9999");
                if (!"0000".equals(resultCode)) { // 0000 이 아니면 실패 
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 사용배부 프로시저 호출 오류 코드:" + resultCode +", 오류메시지:" + alphaSvo.getOutResultMessage()) ;
                }
                */
                isPointCanceled = this.pointUseCancel(pay, insertOrderPaySVO);

                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPOINT);
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
                stateCnt++;
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD : // 알파페이 카드
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK : // 알파페이 계좌 
            	payCancelTransRVO = sendPayCancelTransRVO(pay, insertOrderPaySVO, updateOrderPaySVO);
                stateCnt++;
                break;	
            case PgConstants.PAY_MNS_CTL_ID_APP_CARD : //앱카드 결제
            	payCancelTransRVO = appCardPayCancel(pay,insertOrderPaySVO, updateOrderPaySVO);
            	stateCnt++;
            	break;
            default:
                orderLog.debug("setPayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        	}	
        	
        	if(!PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(pay.getPayMnsCtlId())
                    && !PgConstants.PAY_MNS_CTL_ID_ALLIANCE.equals(pay.getPayMnsCtlId())) {
            	pgLogService.insertPgLog(pay, insertOrderPaySVO, payCancelTransRVO);
            }
            
            
            payCancelList.add(insertOrderPaySVO);
        }
        
        if (payList.size() != stateCnt) {
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "결제 취소 오류");
        }
        
        return payCancelList;
    }

    private PayCancelTransRVO sendPayCancelTransRVO(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
    	PayCancelTransRVO payCancelTransRVO;
        switch (pay.getPgCoId()) {
            case PgConstants.PAY_PG_NEW_INICIS_AP:
                payCancelTransRVO = inicisCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_INICIS:
                payCancelTransRVO = iniPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_KCP:
                payCancelTransRVO = kcpPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_SMILEPAY:
                payCancelTransRVO = smilePayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_TVHUB:
                payCancelTransRVO = tvhubPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_KICC:
                payCancelTransRVO = kiccPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            case PgConstants.PAY_PG_TOSS:
                payCancelTransRVO = tossPayCancel(pay, insertOrderPaySVO, updateOrderPaySVO);
                break;
            default:
                orderLog.debug("setPayCancel  custId : {},  결제 PG가 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 PG가 없네요.");
        }
        return payCancelTransRVO;
    }

    public IniPayCancelTransRVO iniPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        IniPayCancelTransSVO iniPayCancelTransSVO = new IniPayCancelTransSVO();
        iniPayCancelTransSVO.setMid(pay.getMid());
        iniPayCancelTransSVO.setOldtid(pay.getTrstIdVal());
        iniPayCancelTransSVO.setCurrency("WON");
        iniPayCancelTransSVO.setPrice(pay.getBlanceAmt().toString());
        iniPayCancelTransSVO.setConfirmPrice(updateOrderPaySVO.getRfnPssAmt());
        if(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0){
            iniPayCancelTransSVO.setIsRepay(CodeConstants.YN_N);
        }else{
            iniPayCancelTransSVO.setIsRepay(CodeConstants.YN_Y);
        }
        
        iniPayCancelTransSVO.setPayMnsCtlId(pay.getPayMnsCtlId());
        
        /*환불 관련 추가 2019-11-26*/
        IniPayCancelTransRVO iniPayCancelTransRVO = null;
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){
            iniPayCancelTransSVO.setBankCode(pay.getPgBankCode());
            iniPayCancelTransSVO.setNoAcct(pay.getRfnAcnNo());
            iniPayCancelTransSVO.setNmAcct(pay.getAcchNm());

            orderLog.info("iniPayCancel Refund iniPayCancelTransSVO : {}",iniPayCancelTransSVO.toString());

            if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId())) {
                iniPayCancelTransRVO = iniPayService.cancelRefundResultTrans(iniPayCancelTransSVO);
            }else{
                iniPayCancelTransRVO = iniPayService.cancelHppRefundResultTrans(iniPayCancelTransSVO);
            }
        }else {
            iniPayCancelTransRVO = iniPayService.cancelResultTrans(iniPayCancelTransSVO);
        }

        // 결제 취소 시 PG사의 취소 TID를 입력하도록 수정 2022-08-18 by Andrew Kim
        LOG.info(">>>>>>>>>>원주문 TID:{}, 부분취소TID:{}", iniPayCancelTransRVO.getTid() , iniPayCancelTransRVO.getPrtcTid());
        if(StringUtil.isNotEmpty(iniPayCancelTransRVO.getPrtcTid()) && !iniPayCancelTransRVO.getTid().equals(iniPayCancelTransRVO.getPrtcTid())) {
            insertOrderPaySVO.setTrstIdVal(iniPayCancelTransRVO.getPrtcTid());
        }

        switch (pay.getPayMnsCtlId()){
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO:/*카카오*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO);
                break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS: /*토스 추가 2021-12-14 by Andrew Kim*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS);
            	break;
            case PgConstants.PAY_MNS_CTL_ID_SAMSUNG:/*삼성페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_SAMSUNG);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KPAY:/*K페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KPAY);
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD:/*알파페이-카드*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD);
            	break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK:/*알파페이-계좌*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_BANK);
            	break;
            default:
                orderLog.debug("iniPayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }
        
        //iniPayCancelTransRVO.setResultCode("Fail");
        //iniPayCancelTransRVO.setResultMsg("은행점검시간입니다.");
        
        if ("00".equals(iniPayCancelTransRVO.getResultCode())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

            /*환불 관련 추가 2019-11-26*/
            if ("10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
            }else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
            }

            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
            orderLog.info("이니시스 결제 취소 실패 : {}", iniPayCancelTransRVO.toString());
            LOG.info("이니시스 결제 취소 실패 : {}", iniPayCancelTransRVO.toString());
            
            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
            	insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
            	StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(iniPayCancelTransRVO.getResultMsg());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            }
            
        }
        return iniPayCancelTransRVO;
    }

    public KcpPayCancelTransRVO kcpPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        KcpPayCancelTransSVO kcpPayCancelTransSVO = new KcpPayCancelTransSVO();
        kcpPayCancelTransSVO.setTno(pay.getTrstIdVal());
        try {
            InetAddress inetAddress = InetAddress.getLocalHost();

            kcpPayCancelTransSVO.setRemoteAddr(inetAddress.getHostAddress());
        } catch (UnknownHostException e) {
            LOG.info("InetAddress.getLocalHost() Error : ", e);
        }
        kcpPayCancelTransSVO.setModMny(pay.getBlanceAmt().toString());
        kcpPayCancelTransSVO.setRemMny(pay.getRfnPssAmt().toString());
        kcpPayCancelTransSVO.setClaimAmt(pay.getClaimAmt().toString());
        kcpPayCancelTransSVO.setMid(pay.getMid());
        LOG.info("KCP REMMNY : " + kcpPayCancelTransSVO.getRemMny());

        String shopKey = pgMidInfoMapper.selectShopKey(pay);

        if(shopKey == null || StringUtils.isEmpty(shopKey)){
            if(kcpPaySiteCd.equals(pay.getMid())){
                shopKey = kcpPaySiteKey;

            }else if(kcpPayWrbcSiteCd.equals(pay.getMid())){
                shopKey = kcpPayWrbcSiteKey;

            }else if(kcpPayNoInterestSiteCd.equals(pay.getMid())){
                shopKey = kcpPayNoInterestSiteKey;
            }else if(kcpPaycoSiteCd.equals(pay.getMid())) {
                shopKey = kcpPaycoSiteKey;
            }
        }

        kcpPayCancelTransSVO.setShopKey(shopKey);


        //todo key 값 처리 해야 함.
        KcpPayCancelTransRVO kcpPayCancelTransRVO = null;
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())) {
            kcpPayCancelTransSVO.setBankCode(pay.getPgBankCode());//todo 여기 수정
            kcpPayCancelTransSVO.setNoAcct(pay.getRfnAcnNo());
            kcpPayCancelTransSVO.setNmAcct(pay.getAcchNm());

            orderLog.info("kcpPayCancel Refund kcpPayCancelTransSVO : {}",kcpPayCancelTransSVO.toString());
            kcpPayCancelTransRVO = kcpPayService.cancelRefundResultTrans(kcpPayCancelTransSVO);

        }else {
            kcpPayCancelTransRVO = kcpPayService.cancelResultTrans(kcpPayCancelTransSVO);
        }

        // 결제 취소 시 수신받은 TID 값을 입력하도록 수정 2022-08-18 by Andrew Kim
        if(null != kcpPayCancelTransRVO.getTid() && !"".equals(kcpPayCancelTransRVO.getTid())) {
            if(!insertOrderPaySVO.getTrstIdVal().equals(kcpPayCancelTransRVO.getTid())) {
                insertOrderPaySVO.setTrstIdVal(kcpPayCancelTransRVO.getTid());
            }
        }

        switch (pay.getPayMnsCtlId()){
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO: /*페이코 추가 2021-12-14 by Andrew Kim*/
            	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO);
            	break;
            default:
                orderLog.debug("kcpPayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }
        
        //kcpPayCancelTransRVO.setResCd("Fail");
        //kcpPayCancelTransRVO.setResMsg("은행점검시간입니다.");
        
        if ("0000".equals(kcpPayCancelTransRVO.getResCd())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

            /*환불 관련 추가 2019-11-26*/
            if ("10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
            }else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
            }

            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
        	orderLog.info("KCP 결제 취소 실패 : {}", kcpPayCancelTransRVO.toString());
        	LOG.info("KCP 결제 취소 실패 : {}", kcpPayCancelTransRVO.toString());

        	/* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
        	if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
        		insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
        	} else {
        		StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(kcpPayCancelTransRVO.getResMsg());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
        	}
        }
        return kcpPayCancelTransRVO;
    }

    public SmilePayCancelTransRVO smilePayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        SmilePayCancelTransSVO smilePayCancelTransSVO = new SmilePayCancelTransSVO();
        switch (pay.getPayMnsCtlId()) {
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                smilePayCancelTransSVO.setPayMethod("CARD");
                break;
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                smilePayCancelTransSVO.setPayMethod("VBANK");
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                smilePayCancelTransSVO.setPayMethod("CELLPHONE");
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                smilePayCancelTransSVO.setPayMethod("BANK");
                break;
            default:
                orderLog.debug("smilePayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }
        smilePayCancelTransSVO.setMid(pay.getMid());
        smilePayCancelTransSVO.setTid(pay.getTrstIdVal());
        smilePayCancelTransSVO.setCancelAmt(pay.getBlanceAmt().toString());
        smilePayCancelTransSVO.setCancelMsg("주문취소");
        smilePayCancelTransSVO.setPartialCancelCode(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0 ? "0" : "1");
        
        LOG.info(">>>>>>>>>>>>>>>>>>>>>주문취소 payboocYn:{}", pay.getPayboocYn());
        smilePayCancelTransSVO.setPayboocYn(pay.getPayboocYn());
        
        SmilePayCancelTransRVO smilePayCancelTransRVO = null;

        /*환불 관련 추가 2019-11-26*/
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())) {
            SmilePayCancelRefundTransSVO smilePayCancelRefundTransSVO = new SmilePayCancelRefundTransSVO();

            try {
                BeanUtils.copyProperties(smilePayCancelRefundTransSVO, smilePayCancelTransSVO);
            }catch (Exception e){
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 취소 오류");
            }
            smilePayCancelRefundTransSVO.setBankCode(pay.getPgBankCode());
            smilePayCancelRefundTransSVO.setNoAcct(pay.getRfnAcnNo());
            smilePayCancelRefundTransSVO.setNmAcct(pay.getAcchNm());

            smilePayCancelRefundTransSVO.setBuyerName(pay.getCstNm());
            smilePayCancelRefundTransSVO.setBuyerEmail(pay.getBuyerEmail());
            smilePayCancelRefundTransSVO.setBuyerTel(pay.getBuyerTel());
            smilePayCancelRefundTransSVO.setGoodsName(pay.getGoodsName());
            smilePayCancelRefundTransSVO.setGoodsCnt(pay.getGoodsCnt());

            orderLog.info("smilePayCancel Refund smilePayCancelRefundTransSVO : {}",smilePayCancelRefundTransSVO.toString());
            smilePayCancelTransRVO = smilePayService.cancelRefundResultTrans(smilePayCancelRefundTransSVO);
            
            //smilePayCancelTransRVO.setResultCode("Fail");
            //smilePayCancelTransRVO.setResultMsg("은행점검시간입니다.");

            // 결제 취소 시 수신된 TID를 사용하도록 변경 2022-08-18 by Andrew Kim
            // KSHOPSR-9776 취소 TID  
            if(StringUtil.isNotEmpty(smilePayCancelTransRVO.getPartialTID())) {
                insertOrderPaySVO.setTrstIdVal(smilePayCancelTransRVO.getPartialTID());
            }
            
            // cancelType:rePayError - 결제변경시 재결제건은 성공하였으나 원결제 취소시 오류가 난경우 재결제건 취소처리 
            // 위케이스인경우는 ord_ord_pay_d 테이블 데이터 제외처리 
            if ("4311".equals(smilePayCancelTransRVO.getResultCode()) && StringUtil.isEmpty(pay.getCancelType())) {
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

                if ("10".equals(pay.getPayStsCd())) {
                    updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
                }else {
                    orderPayMapper.insertOrderPay(insertOrderPaySVO);
                }

                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
            	orderLog.info("스마트로 결제 환불 실패 : {}", smilePayCancelTransRVO.toString());
            	LOG.info("스마트로 결제 환불 실패 : {}", smilePayCancelTransRVO.toString());
            	
            	/* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            	if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN()) && StringUtil.isEmpty(pay.getCancelType())) {
            		insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                    updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                    insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                    orderPayMapper.insertOrderPay(insertOrderPaySVO);
                    orderPayMapper.updateOrderPay(updateOrderPaySVO);
            	} else {
            		StringBuilder errMessage = new StringBuilder();
                    errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(smilePayCancelTransRVO.getResultMsg());
                    throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            	}
            }
        }else{
            smilePayCancelTransRVO = smilePayService.cancelResultTrans(smilePayCancelTransSVO);
            
            //smilePayCancelTransRVO.setResultCode("Fail");
            //smilePayCancelTransRVO.setResultMsg("은행점검시간입니다.");

            // 결제 취소 시 수신된 TID를 사용하도록 변경 2022-08-18 by Andrew Kim
            // KSHOPSR-9776 취소 TID  
            if(null != smilePayCancelTransRVO) {
                if(StringUtil.isNotEmpty(smilePayCancelTransRVO.getPartialTID())) {
                    insertOrderPaySVO.setTrstIdVal(smilePayCancelTransRVO.getPartialTID());
                }
            }
            else {
                smilePayCancelTransRVO = new SmilePayCancelTransRVO();
            }
            
            // cancelType:rePayError - 결제변경시 재결제건은 성공하였으나 원결제 취소시 오류가 난경우 재결제건 취소처리 
            // 위케이스인경우는 ord_ord_pay_d 테이블 데이터 제외처리 
            if (("2001".equals(smilePayCancelTransRVO.getResultCode()) || "2211".equals(smilePayCancelTransRVO.getResultCode())) && StringUtil.isEmpty(pay.getCancelType())) {    // KSHOPSR-4388 smartro 결제 취소 시 기존 취소 성공 코드인 2001 이외에 환불 처리에 해당하는 2211 추가 2021-07-08 by Andrew Kim
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

                if ("10".equals(pay.getPayStsCd())) {
                    updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
                }else {
                    orderPayMapper.insertOrderPay(insertOrderPaySVO);
                }

                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
            	orderLog.info("스마트로 결제 취소 실패 : {}", smilePayCancelTransRVO.toString());
            	LOG.info("스마트로 결제 취소 실패 : {}", smilePayCancelTransRVO.toString());

            	/* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
                if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN()) && StringUtil.isEmpty(pay.getCancelType())) {
                	insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                    updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                    insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                    orderPayMapper.insertOrderPay(insertOrderPaySVO);
                    orderPayMapper.updateOrderPay(updateOrderPaySVO);
                } else {
                	StringBuilder errMessage = new StringBuilder();
                    errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(smilePayCancelTransRVO.getResultMsg());
                    throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
                }
                
            }
        }
        return smilePayCancelTransRVO;
    }

    public TvHubPayCancelTransRVO tvhubPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        TvHubPayCancelTransSVO tvHubPayCancelTransSVO = new TvHubPayCancelTransSVO();
        tvHubPayCancelTransSVO.setTid(pay.getTrstIdVal());
        tvHubPayCancelTransSVO.setAmount(pay.getBlanceAmt().toString());
        tvHubPayCancelTransSVO.setType(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0 ? "0" : "1");
        
        TvHubPayCancelTransRVO tvHubPayCancelTransRVO = null;
        
        // NKSHOPEMC-500 TVHUB 무통장 입금 결제에 대한 결제 취소 인터페이스 추가 개발
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())) {
        	tvHubPayCancelTransSVO.setBankCode(pay.getPgBankCode());
        	tvHubPayCancelTransSVO.setAccount(pay.getRfnAcnNo());
        	tvHubPayCancelTransSVO.setDepositor(pay.getAcchNm());
        	tvHubPayCancelTransSVO.setDesc("KT알파 쇼핑 환불");
            
            tvHubPayCancelTransRVO = tvHubPayService.returnResultTrans(tvHubPayCancelTransSVO);
        } else {
        	tvHubPayCancelTransSVO.setApprovalNo(pay.getApvNo()); 
        	tvHubPayCancelTransSVO.setApprovalDate(DateUtil.getFormattedDate(pay.getApvDtm(),"yyyyMMdd"));
    		
    		tvHubPayCancelTransRVO = tvHubPayService.cancelResultTrans(tvHubPayCancelTransSVO);
        }

        // 결제 취소 시 수신받은 TID를 사용하도록 변경 2022-08-18 by Andrew Kim
        if(null != tvHubPayCancelTransRVO) {
        	if (StringUtil.isNotEmpty(tvHubPayCancelTransRVO.getTid())) {
        		insertOrderPaySVO.setTrstIdVal(tvHubPayCancelTransRVO.getTid());
        	}
        	
        	if (StringUtil.isNotEmpty(tvHubPayCancelTransRVO.getPgTno())) {
        		insertOrderPaySVO.setTvPayTrstIdVal(tvHubPayCancelTransRVO.getPgTno());
        	}
        }
        else {
            tvHubPayCancelTransRVO = new TvHubPayCancelTransRVO();
        }
        
        if ("0".equals(tvHubPayCancelTransRVO.getResult()) || "0000".equals(tvHubPayCancelTransRVO.getResult())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

            // TV 무통장 주문/결제건 중 아직 미입금 상태(접수 상태)인 경우에는 새로운 취소 데이터를 입력하지 않고 기존 데이터를 취소 승인 상태로 변경하도록 수정 2022-04-13 by Andrew Kim
            if(null != pay.getPayStsCd() && !"".equals(pay.getPayStsCd()) && "10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_22);
                updateOrderPaySVO.setCnlYn("Y");
                updateOrderPaySVO.setPayCnlRsnCd("100");
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            }
        } else {
        	orderLog.info("TVHUB 결제 취소 실패 : {}", tvHubPayCancelTransRVO.toString());
        	LOG.info("TVHUB 결제 취소 실패 : {}", tvHubPayCancelTransRVO.toString());

        	/* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
            	insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
            	StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(tvHubPayCancelTransRVO.getResultMessage());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            }
            
        }
        return tvHubPayCancelTransRVO;
    }

    public MobiliansPayCancelTransRVO mobiliansPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        MobiliansPayCancelTransSVO mobiliansPayCancelTransSVO = new MobiliansPayCancelTransSVO();
        mobiliansPayCancelTransSVO.setTermId(pay.getTvPayTrstIdVal());
        mobiliansPayCancelTransSVO.setMobilId(pay.getTrstIdVal());
        mobiliansPayCancelTransSVO.setOrderNo(pay.getOrdId());
        mobiliansPayCancelTransSVO.setFnsAmt(pay.getBlanceAmt().toString());
        mobiliansPayCancelTransSVO.setMdaCd(pay.getMdaCd());

        MobiliansPayCancelTransRVO mobiliansPayCancelTransRVO = mobiliansPayService.cancelResultTrans(mobiliansPayCancelTransSVO);

        if ("0000".equals(mobiliansPayCancelTransRVO.getResultCd())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            orderPayMapper.insertOrderPay(insertOrderPaySVO);
            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
        	orderLog.info("스마트로 결제 취소 실패 : {}", mobiliansPayCancelTransRVO.toString());
            LOG.info("스마트로 결제 취소 실패 : {}", mobiliansPayCancelTransRVO.toString());
            
            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
        	if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
        		insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
        	} else {
        		StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(mobiliansPayCancelTransRVO.getResultMsg());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
        	}
        }
        return mobiliansPayCancelTransRVO;
    }
    
    public NaverPayCancelBodyTransRVO naverPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
    	NaverPayCancelTransSVO naverPayCancelTransSVO = new NaverPayCancelTransSVO();
        
    	// 과세/면세 금액 
    	// 네이버페이는 과세상품만 결제하는것으로 결정되어 과/면세 금액 계산로직 불필요 
        //BigDecimal taxScopeAmount = BigDecimal.valueOf(0); // 과세대상금액
        //BigDecimal taxExScopeAmount = BigDecimal.valueOf(0); // 면세대상 액
        
        /*if (pay.getNaverPayCancelPrdList() != null) {
        	for (MypageOrderClaimProductSVO cancelPrd : pay.getNaverPayCancelPrdList()) {
        	      
            	LOG.info(">>네이버페이  취소 결제 주문번호:{}, 사용적립금:{}, 상품가격 :{}, 배송비:{}", pay.getOrdId(), pay.getTotalUsePnAmt(), cancelPrd.getCnlAmt(), pay.getTotalDlvfAmt());
            	
            	if ("1".equals(cancelPrd.getTxtnClsfCd())) {
                	taxScopeAmount = taxScopeAmount.add(cancelPrd.getCnlAmt());
                } 
            }
        } else {
        	LOG.error("네이버페이 취소 상품 조회 null");
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 취소가 실패되었습니다.");
        }
        
        // 과세 금액 처리(적립금, 배송비)
        taxScopeAmount = taxScopeAmount.subtract(pay.getTotalUsePnAmt()).add(pay.getTotalDlvfAmt());
        LOG.info(">>네이버페이 취소 주문번호:{}, 전체취소금액:{}, 과세금액:{}, 면세금액:{}, 네이버페이 과세대상+면세대상:{}", pay.getOrdId(), pay.getBlanceAmt() , taxScopeAmount, taxExScopeAmount, taxScopeAmount.add(taxExScopeAmount));
        
        if (pay.getBlanceAmt().compareTo(taxScopeAmount.add(taxExScopeAmount)) != 0) {
        	LOG.error("네이버페이 취소 금액 오류 : 주문번호:{}, 전체취소금액-{}, 과세대상금액-{}, 면세대상금액-{}", pay.getOrdId(), pay.getBlanceAmt(), taxScopeAmount, taxExScopeAmount);
        	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 취소금액 맞지 않습니다.");
        }*/

        naverPayCancelTransSVO.setPaymentId(pay.getTrstIdVal());
        naverPayCancelTransSVO.setCancelAmount(pay.getBlanceAmt());
        naverPayCancelTransSVO.setCancelReason("주문취소");
        naverPayCancelTransSVO.setCancelRequester("1");
        naverPayCancelTransSVO.setTaxScopeAmount(pay.getBlanceAmt()); //과세대상금액
        naverPayCancelTransSVO.setTaxExScopeAmount(BigDecimal.valueOf(0)); //면세대상금액
        naverPayCancelTransSVO.setMerchantPayKey(pay.getOrdId()); // 주문번호
        
        //naverPayCancelTransSVO.setDoCompareRest(0);
        //naverPayCancelTransSVO.expectedRestAmount(); //가맹점의 예상금액 전달 
        
        NaverPayCancelBodyTransRVO naverPayCancelTransRVO = Optional.ofNullable(naverPayService.cancelResultTrans(naverPayCancelTransSVO)).orElse(new NaverPayCancelBodyTransRVO());
        
        LOG.info("네이버 취소 응답값>>>>:{}", naverPayCancelTransRVO.toString());
        
        //naverPayCancelTransRVO.setResultCode("Fail");
        //naverPayCancelTransRVO.setPayMessage("은행점검시간입니다.");
        
        // KSHOPSR-10388 네이버페이 전체/부분 취소 TID 적용(payHistId)
        if (StringUtil.isNotEmpty(naverPayCancelTransRVO.getPayHistId())) {
            insertOrderPaySVO.setTrstIdVal(naverPayCancelTransRVO.getPayHistId());
        }
        
        // KSHOPSR-10923 네이버페이 수수료 이슈 대응 -> ORD_NAVERPAY_L.PG_LOG_NO 먼저 채번하여 ORD_ORD_PAY_D.CARD_LOG_NO 저장
        insertOrderPaySVO.setCardLogNo(pgLogMapper.selectNaverPgLogNo());
        
        // KSHOPSR-12518 네이버페이 결제 취소 요청 시 "CancelNotComplete" 응답인 경우 정상 취소로 판단하여 당사 주문 데이터 취소 되도록 처리
        if ("Success".equals(naverPayCancelTransRVO.getResultCode()) || "CancelNotComplete".equals(naverPayCancelTransRVO.getResultCode())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            
            orderPayMapper.insertOrderPay(insertOrderPaySVO);
            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
        	orderLog.info("네이버페이 결제 취소 실패 : {}", naverPayCancelTransRVO.toString());
            LOG.info("네이버페이 결제 취소 실패 : {}", naverPayCancelTransRVO.toString());
            
            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
        	if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
        		insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
        	} else {
        		StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(naverPayCancelTransRVO.getPayMessage());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
        	}
        }
        
        return naverPayCancelTransRVO;
    }
    
    public AppCardPayCancelRVO appCardPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
    	AppCardPayCancelSVO appCardPayCancelSVO = new AppCardPayCancelSVO();
    	appCardPayCancelSVO.setTid(pay.getTvPayTrstIdVal());
    	appCardPayCancelSVO.setOrderNo(pay.getOrdId());
    	appCardPayCancelSVO.setApprovalNo(pay.getApvNo());
    	appCardPayCancelSVO.setAmount(pay.getBlanceAmt().toString());
    	appCardPayCancelSVO.setType(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0 ? "0" : "1");
    	insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_APP_CARD);
    	
        //todo key 값 처리 해야 함.
    	AppCardPayCancelRVO appCardPayCancelRVO = appCardPayService.appCardPayCancel(appCardPayCancelSVO);
        
        if (HttpStatus.OK.toString().equals(appCardPayCancelRVO.getResultCode())) {
        	insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            
            // KSHOPSR-9776 취소 TID 
            if (StringUtil.isNotEmpty(appCardPayCancelRVO.getTid())) {
            	insertOrderPaySVO.setTvPayTrstIdVal(appCardPayCancelRVO.getTid());
            }
            
            if (StringUtil.isNotEmpty(appCardPayCancelRVO.getPgTno())) {
            	insertOrderPaySVO.setTrstIdVal(appCardPayCancelRVO.getPgTno());
            }
            
            /*환불 관련 추가 2019-11-26*/
            if ("10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
            }else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
            }

            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
        	orderLog.info("앱카드 결제 취소 실패 : {}", appCardPayCancelRVO.toString());
        	LOG.info("앱카드  결제 취소 실패 : {}", appCardPayCancelRVO.toString());

        	/* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
        	if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
        		insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
        	} else {
        		StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(appCardPayCancelRVO.getResultMessage());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
        	}
        }
      
        return appCardPayCancelRVO;
    }
    public KiccChangeTransRVO kiccPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException{
        KiccChangeTransSVO kiccChangeTransSVO = new KiccChangeTransSVO();
        String today = DateUtil.getToday("yyyyMMddHHmmss");
        
        // 결제변경후 원주문 취소시 오류가 발생한경우 재결제된건 취소할때 재결제 shopTransactionId와 재결제건 취소 shopTransactionId 동일id로 됨(초까지 같은경우)
        // 하여 재결제건 취소는 밀리세컨드까지 보는걸로 변경 
        if (!StringUtil.isEmpty(pay.getCancelType()) && "rePayError".equals(pay.getCancelType())) {
        	today = DateUtil.getToday("yyyyMMddHHmmssSSS");
        }
        		
        kiccChangeTransSVO.setAmount(pay.getBlanceAmt().longValue()); // 취소금액
        kiccChangeTransSVO.setRemainAmount(pay.getRfnPssAmt().longValue()); // 취소가능 금액
        kiccChangeTransSVO.setClientId(insertOrderPaySVO.getCstId()); // 고객 아이디
        kiccChangeTransSVO.setCancelReqDate(DateUtil.getToday("yyyyMMdd"));
        kiccChangeTransSVO.setMallId(pay.getMid());
        kiccChangeTransSVO.setShopTransactionId(today+pay.getPayId()); // 트랜잭션 ID
        
        // 페이북 stage에선 상용pg호출을 해야하므로 강제로 상용 처리 
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        if (activeProfile.equalsIgnoreCase("stage") && StringUtil.isNotEmpty(pay.getPayboocYn()) && CodeConstants.YN_Y.equals(pay.getPayboocYn())) {
        	kiccChangeTransSVO.setMsgAuthValue(Sha256KiccEncrypt.encode(pay.getTrstIdVal()+"|"+today+pay.getPayId(),"easypay!MUgXWHfK")); // message auth
        } else {
        	kiccChangeTransSVO.setMsgAuthValue(Sha256KiccEncrypt.encode(pay.getTrstIdVal()+"|"+today+pay.getPayId(),this.kiccShaKey)); // message auth
        	
        }
        kiccChangeTransSVO.setPgCno(pay.getTrstIdVal()); // 취소 하려는 거래 번호
        kiccChangeTransSVO.setPayMnsCtlId(pay.getPayMnsCtlId()); // 결제 수단
        kiccChangeTransSVO.setClientId(pay.getCstId()); // 고객 아이디
        if(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0){
            kiccChangeTransSVO.setIsRepay(CodeConstants.YN_N);
        }else{
            kiccChangeTransSVO.setIsRepay(CodeConstants.YN_Y);
        }
        try{
            InetAddress inetAddress = InetAddress.getLocalHost();
            kiccChangeTransSVO.setClientIp(inetAddress.getHostAddress());
        }catch (UnknownHostException e) {
            LOG.info("InetAddress.getLocalHost() Error : ", e);
        }
        
        kiccChangeTransSVO.setPayboocYn(pay.getPayboocYn());
        
        // 환불 계좌 정보 추가
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){
            kiccChangeTransSVO.setRefundInfo(new RefundInfoSVO());
            kiccChangeTransSVO.getRefundInfo().setRefundBankCode(pay.getPgBankCode());
            kiccChangeTransSVO.getRefundInfo().setRefundAccountNo(pay.getRfnAcnNo());
            kiccChangeTransSVO.getRefundInfo().setRefundDepositName(pay.getAcchNm());
            orderLog.info("kiccPayCancel Refund kiccChangeTransSVO : {}",kiccChangeTransSVO.toString());
        }
        switch (pay.getPayMnsCtlId()){
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){ // 환불 여부
                    kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_V_BANK:KiccConstants.PAY_REVISE_PIECE_V_BANK);
                    kiccChangeTransSVO.setReviseSubTypeCode(KiccConstants.PAY_REVISE_V_BANK_SUB);
                }else kiccChangeTransSVO.setReviseTypeCode(KiccConstants.PAY_REVISE_ALL_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){ // 익월
                    kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_V_BANK:KiccConstants.PAY_REVISE_PIECE_V_BANK);
                    kiccChangeTransSVO.setReviseSubTypeCode(KiccConstants.PAY_REVISE_V_BANK_SUB);
                }else kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO:/*카카오*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK:/*카카오 충전식 (현금성 금액 우선 취소)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO_BANK);
                insertOrderPaySVO.setNotCashClsfPointAmt(BigDecimal.ZERO);
                if(pay.getBlanceAmt().compareTo(pay.getRfnPssAmt().subtract(pay.getNotCashClsfPointAmt()))>0) insertOrderPaySVO.setNotCashClsfPointAmt(pay.getNotCashClsfPointAmt().subtract(pay.getBlanceAmt().subtract(pay.getRfnPssAmt())));
                insertOrderPaySVO.setCashRcpAmt(BigDecimal.ZERO);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_SAMSUNG:/*삼성페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_SAMSUNG);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO:/*페이코*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO);
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK:/*페이코 충전식 (쿠폰 금액 우선 취소) */
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO_BANK);
                // 부분 취소 불가로 로직 변경
                insertOrderPaySVO.setNotCashClsfPointAmt(BigDecimal.ZERO); // 취소금액만큼
                kiccChangeTransSVO.setReviseTypeCode(CodeConstants.YN_N.equals(kiccChangeTransSVO.getIsRepay())?KiccConstants.PAY_REVISE_ALL_CARD:KiccConstants.PAY_REVISE_PIECE_CARD);
                break;
            default:
                orderLog.debug("kiccPayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }

        KiccChangeTransRVO kiccChangeTransRVO = kiccPayService.changeResultTrans(kiccChangeTransSVO);
        LOG.info(">>>>>>>>>kiccChangeTransRVO:{}", kiccChangeTransRVO.toString());
        
        if(Objects.nonNull(kiccChangeTransRVO.getReviseInfo())&&Objects.nonNull(kiccChangeTransRVO.getReviseInfo().getCashReceiptInfo())) { // Payco 현금성 포인트 취소금액 Set
            if(StringUtils.isNotEmpty(kiccChangeTransRVO.getReviseInfo().getCashReceiptInfo().getCashAmount())) {
                insertOrderPaySVO.setCashRcpAmt(new BigDecimal(kiccChangeTransRVO.getReviseInfo().getCashReceiptInfo().getCashAmount()));
            }
        }
        insertOrderPaySVO.setTrstIdVal(kiccChangeTransRVO.getOriPgCno());
        if(StringUtils.isNotEmpty(kiccChangeTransRVO.getCancelPgCno())) insertOrderPaySVO.setTrstIdVal(kiccChangeTransRVO.getCancelPgCno());

        // cancelType:rePayError - 결제변경시 재결제건은 성공하였으나 원결제 취소시 오류가 난경우 재결제건 취소처리 
        // 위케이스인경우는 ord_ord_pay_d 테이블 데이터 제외처리 
        if ("0000".equals(kiccChangeTransRVO.getResCd()) && StringUtil.isEmpty(pay.getCancelType())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

            /*환불 관련 추가 2019-11-26*/
            if ("10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
            }else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
            }

            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
            orderLog.info("KICC 결제 취소 실패 : {}", kiccChangeTransRVO.toString());
            LOG.info("KICC 결제 취소 실패 : {}", kiccChangeTransRVO.toString());

            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN()) && StringUtil.isEmpty(pay.getCancelType())) {
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
            	StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(kiccChangeTransRVO.getResMsg());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            }

        }
        return kiccChangeTransRVO;
    }
    public TossPayCancelsRVO tossPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException{
        String tossShopKey = pgMidInfoMapper.selectShopKey(pay);
        // intfYn 조건으로 null인 경우가 발생 null일 경우 intfYn조건 제외 후 다시 조회
        if(tossShopKey == null){
            tossShopKey = pgMidInfoMapper.selectShopKeyNoIntfYn(pay);
        }
        String[] tossShopKeyArr = tossShopKey.split(":");
        String secret="";
        if(tossShopKeyArr.length>1) secret = tossShopKeyArr[1]+":";

        TossPayCancelsSVO tossPayCancelsSVO = new TossPayCancelsSVO();
        tossPayCancelsSVO.setSecretKey(secret); // MID 대신 시크릿 키
        tossPayCancelsSVO.setPaymentKey(pay.getTrstIdVal());
        tossPayCancelsSVO.setCancelAmount(pay.getBlanceAmt());// 취소금액
        tossPayCancelsSVO.setCancelReason(insertOrderPaySVO.getPayCnlRsnCd());//사유 코드
        tossPayCancelsSVO.setRefundableAmount(pay.getRfnPssAmt()); //취소가능 금액 (청구금액)

        // 환불 계좌 정보 추가
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){
            tossPayCancelsSVO.setRefundReceiveAccount(new TossPayRefundReceiveAccountSVO());
            tossPayCancelsSVO.getRefundReceiveAccount().setAccountNumber(pay.getRfnAcnNo());
            tossPayCancelsSVO.getRefundReceiveAccount().setBank(pay.getPgBankCode());
            tossPayCancelsSVO.getRefundReceiveAccount().setHolderName(pay.getAcchNm());
            orderLog.info("tossPayCancel Refund tossPayCancelsSVO : {}",tossPayCancelsSVO.toString());
        }
        switch (pay.getPayMnsCtlId()){
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS: // 토스페이 카드 (포인트 우선 차감)
                // 부분 취소 불가로 로직 변경
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS);
                insertOrderPaySVO.setCashRcpAmt(BigDecimal.ZERO);
                break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS_POINT: // 토스페이 충전식 (포인트 우선 차감)
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS_POINT);
                insertOrderPaySVO.setCashRcpAmt(BigDecimal.ZERO);
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD:/*알파 카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_BANK);
                break;
            default:
                orderLog.debug("tossPayCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }

        TossPayPaymentsRVO tossPayPaymentsRVO = tossPayService.cancelPayment(tossPayCancelsSVO);
        TossPayCancelsRVO cancelVO = null;
        tossPayPaymentsRVO.setPayState(false);
        if("0000".equals(tossPayPaymentsRVO.getCode())){
            tossPayPaymentsRVO.setPayState(true);
            cancelVO = tossPayPaymentsRVO.getCancels().stream().filter(vo -> vo.getTransactionKey().equals(tossPayPaymentsRVO.getLastTransactionKey())).findFirst().orElse(null);
            if(Objects.nonNull(cancelVO.getEasyPayDiscountAmount())) insertOrderPaySVO.setNotCashClsfPointAmt(new BigDecimal(cancelVO.getEasyPayDiscountAmount().toString()));
            if(null != cancelVO) {
                if(StringUtils.isNotEmpty(cancelVO.getTransactionKey())) {
                    insertOrderPaySVO.setTrstIdVal(cancelVO.getTransactionKey());
                }
            }
            // cancelType:rePayError - 결제변경시 재결제건은 성공하였으나 원결제 취소시 오류가 난경우 재결제건 취소처리 
            // 위케이스인경우는 ord_ord_pay_d 테이블 데이터 제외처리 
            if (tossPayPaymentsRVO.isPayState() && StringUtil.isEmpty(pay.getCancelType())) {
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

                /*환불 관련 추가 2019-11-26*/
                if ("10".equals(pay.getPayStsCd())) {
                    updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
                }else {
                    orderPayMapper.insertOrderPay(insertOrderPaySVO);
                }

                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            }
        }else {
            orderLog.info("TOSS 결제 취소 실패 : {}", tossPayPaymentsRVO.toString());
            LOG.info("TOSS 결제 취소 실패 : {}", tossPayPaymentsRVO.toString());

            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN()) && StringUtil.isEmpty(pay.getCancelType())) {
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
                StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^");
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            }

        }
        return cancelVO;
    }
    private String getPgBankCode(String pgCoid, String payMnsCtlId){
    	String bankCode = null;
    	
        PgBankCodeSVO pgBankCodeSVO = new PgBankCodeSVO();
        pgBankCodeSVO.setPgCoid(pgCoid);
        pgBankCodeSVO.setBnId(payMnsCtlId);
        
        // NKSHOPEMC-500 TVHUB 무통장 입금 결제에 대한 결제 취소 인터페이스 추가 개발
        if (PgConstants.PAY_PG_TVHUB.equals(pgCoid)) {
        	bankCode = orderMapper.selectTvHubBankCode(pgBankCodeSVO);
        } else {
        	bankCode = orderMapper.selectPgBankCode(pgBankCodeSVO);
        }
        
        return bankCode;
    }


    /**
     * 포인트 차감 취소 (G3006 : 포인트 전체 취소, G3015: 포인트 부분 취소)
     * 청구금액과 취소금액을 비교 하여 포인트 전체취소 또는 포인트 부분 취소 처리 한다.
     * pay.getApvNo() 값이 없을 경우 (구)알파포인트로 판단 (구)알파포인트 처리 한다.
     *
     * (구) 알파포인트 사용취소 처리
     * -> (구)알파포인트 사용취소 -> (구)알파포인트 소멸처리 -> (신)알파포인트 적립 throws 유지
     * @param pay : MypageOrderPayRVO
     * @throws RestException
     */
    public boolean pointUseCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO) throws RestException {
        BigDecimal balanceAmt = pay.getBlanceAmt(); // 취소금액

        // 청구금액(ClaimAmt)과 취소금액(balanceAmt)이 같으면 전체취소 다르면 부분취소로 판단
        if(pay.getClaimAmt().compareTo(balanceAmt) == 0){
            // LOG_IDX값이 없을 경우 (구)알파포인트 처리 필요
            if(StringUtils.isEmpty(pay.getApvNo())){
                // (구)알파포인트 사용취소
                this.oldPointUseCancel(pay, insertOrderPaySVO);

                // (구)알파포인트 전환
                KtVoucherSVO ktVoucherSVO = this.oldPointExpire(pay, insertOrderPaySVO);
                LOG.info("(구)알파포인트 전환 ktVoucherSVO: {} ", ktVoucherSVO.toString());

                String apnUseSttSeq = ktVoucherSVO.getApnUseSttSeq();
                // (구)알파포인트 유효종료일자 조회
                String maxVldClDate = ktVoucherMapper.selectVldClDate(apnUseSttSeq);
                LOG.info("(구)알파포인트 유효종료일자 maxVldClDate: {} ", maxVldClDate);

                // (신)알파포인트 적립
                this.convertOldPointsToNew(pay, maxVldClDate);

                return false;

            } else{
                // 포인트 차감 취소 param 객체 생성
                GiftiShowPointSVO.PointUseCancelParam pointUseCancelParam = new GiftiShowPointSVO.PointUseCancelParam();
                // 포인트 차감 취소 response 객체
                RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
                GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

                // 대표 고객 아이디 조회
                String dlgCstId = customerService.searchDlgCstIdByCstId(pay.getCstId());
                int ecpnPrdCnt = orderPayMapper.selectEcpnPrdCnt(pay.getOrdId());
                
                pointUseCancelParam.setUser_id(dlgCstId);
                pointUseCancelParam.setCancel_amount(String.valueOf(balanceAmt));
                pointUseCancelParam.setLog_idx(pay.getApvNo());
                pointUseCancelParam.setPay_id(pay.getOrdId());
                // 로그용
                pointUseCancelParam.setLoggingOrdId(pay.getOrdId());
                pointUseCancelParam.setLoggingInstprId(pay.getInstprId());
                pointUseCancelParam.setLoggingApiExeTpVal("FO_CLAIM");              //포인트결제  	FO_ORDER,FO_CLAIM,BO_ORDER,BO_CLAIM
                pointUseCancelParam.setLoggingLinkClsfVal("POINT");                 //연동유형값  	POINT,POS,MBS,PRI (결제내역연동)
                pointUseCancelParam.setRequest_info2(ecpnPrdCnt > 0? "G":"K");

                // 포인트 전체 취소 (포인트 차감 취소) G3006 API 호출
                restResponse = giftishowAlphaPointApiService.pointUseCancel(pointUseCancelParam);
                giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

                if (!"0000".equals(giftiShowPointRVO.getResCode())) { // 0000 이 아니면 실패
                    throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "포인트 전체 취소 호출 오류 코드:" + giftiShowPointRVO.getResCode() + ", 오류메시지:" + giftiShowPointRVO.getResMsg());
                }
            }

            return true;
        } else {            // 포인트 부분 취소
            // LOG_IDX값이 없을 경우 (구)알파포인트 처리 필요
            if(StringUtils.isEmpty(pay.getApvNo())) {
                // (구)알파포인트 사용취소
                this.oldPointUseCancel(pay, insertOrderPaySVO);

                // (구)알파포인트 전환
                KtVoucherSVO ktVoucherSVO = this.oldPointExpire(pay, insertOrderPaySVO);
                LOG.info("(구)알파포인트 전환 ktVoucherSVO: {} ", ktVoucherSVO.toString());

                String apnUseSttSeq = ktVoucherSVO.getApnUseSttSeq();
                // (구)알파포인트 유효종료일자 조회
                String maxVldClDate = ktVoucherMapper.selectVldClDate(apnUseSttSeq);
                LOG.info("(구)알파포인트 유효종료일자 maxVldClDate: {} ", maxVldClDate);

                // (신)알파포인트 적립
                this.convertOldPointsToNew(pay, maxVldClDate);

                return false;
            }

            // 포인트 차감 취소 param 객체 생성
            GiftiShowPointSVO.PointUsePartCancelParam pointUsePartCancelParam = new GiftiShowPointSVO.PointUsePartCancelParam();
            // 포인트 차감 취소 response 객체
            RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
            GiftiShowPointRVO giftiShowPointRVO = new GiftiShowPointRVO();

            // 대표 고객 아이디 조회
            String dlgCstId = customerService.searchDlgCstIdByCstId(pay.getCstId());
            int ecpnPrdCnt = orderPayMapper.selectEcpnPrdCnt(pay.getOrdId());
            
            pointUsePartCancelParam.setUser_id(dlgCstId);
            pointUsePartCancelParam.setCancel_amount(String.valueOf(balanceAmt));
            pointUsePartCancelParam.setLog_idx(pay.getApvNo());
            pointUsePartCancelParam.setPay_id(pay.getOrdId());
            // 로그용
            pointUsePartCancelParam.setLoggingOrdId(pay.getOrdId());
            pointUsePartCancelParam.setLoggingInstprId(pay.getInstprId());
            pointUsePartCancelParam.setLoggingApiExeTpVal("FO_CLAIM");              //포인트결제  	FO_ORDER,FO_CLAIM,BO_ORDER,BO_CLAIM
            pointUsePartCancelParam.setLoggingLinkClsfVal("POINT");                 //연동유형값  	POINT,POS,MBS,PRI (결제내역연동)
            pointUsePartCancelParam.setRequest_info2(ecpnPrdCnt > 0? "G":"K");

            // 포인트 부분 취소 (포인트 차감 취소) G3015 API 호출
            restResponse = giftishowAlphaPointApiService.pointUsePartCancel(pointUsePartCancelParam);
            giftiShowPointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            if (!"0000".equals(giftiShowPointRVO.getResCode())) { // 0000 이 아니면 실패
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "포인트 부분 취소 호출 오류 코드:" + giftiShowPointRVO.getResCode() + ", 오류메시지:" + giftiShowPointRVO.getResMsg());
            }

            return true;
        }
    }


    /**
     * 이니시스 취소
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @return
     * @throws RestException
     */
    public InicisCancelTransRVO inicisCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException {
        String inicisShopKey = pgMidInfoMapper.selectShopKey(pay);
        String[] inicisShopKeyArr = inicisShopKey.split(":");
        String secret="";
        String iv = "";
        if(inicisShopKeyArr.length>1) secret = inicisShopKeyArr[1];
        if(inicisShopKeyArr.length>2) iv = inicisShopKeyArr[2];

        InicisCancelTransSVO inicisCancelTransSVO = new InicisCancelTransSVO();
        // inicis에 추가된 필드
        inicisCancelTransSVO.setApiKey(secret);
        inicisCancelTransSVO.setApiIV(iv);

        inicisCancelTransSVO.setMid(pay.getMid());
        inicisCancelTransSVO.setOldtid(pay.getTrstIdVal());
        inicisCancelTransSVO.setCurrency("WON");
        inicisCancelTransSVO.setPrice(pay.getBlanceAmt().toString());
        inicisCancelTransSVO.setConfirmPrice(updateOrderPaySVO.getRfnPssAmt());

        // inicis에 추가된 필드
        inicisCancelTransSVO.setCancelMsg("주문취소");

        if(pay.getBlanceAmt().compareTo(pay.getClaimAmt()) == 0){
            inicisCancelTransSVO.setIsRepay(CodeConstants.YN_N);
        }else{
            inicisCancelTransSVO.setIsRepay(CodeConstants.YN_Y);
        }

        inicisCancelTransSVO.setPayMnsCtlId(pay.getPayMnsCtlId());
        
        // 클라이언트 IP 추가
        try{
            InetAddress inetAddress = InetAddress.getLocalHost();
            inicisCancelTransSVO.setClientIp(inetAddress.getHostAddress());
        }catch (UnknownHostException e) {
            LOG.info("InetAddress.getLocalHost() Error : ", e);
        }
        
        /*환불 관련 추가 2019-11-26*/
        InicisCancelTransRVO inicisCancelTransRVO = null;
        if(CodeConstants.YN_Y.equals(pay.getCancelRefundYn())){
            inicisCancelTransSVO.setBankCode(pay.getPgBankCode());
            inicisCancelTransSVO.setNoAcct(pay.getRfnAcnNo());
            inicisCancelTransSVO.setNmAcct(pay.getAcchNm());

            // inicis에 추가된 필드
            inicisCancelTransSVO.setRefundBankCode(pay.getPgBankCode());
            inicisCancelTransSVO.setRefundAcctNum(pay.getRfnAcnNo());
            inicisCancelTransSVO.setRefundAcctName(pay.getAcchNm());

            orderLog.info("inicisCancel Refund inicisCancelTransSVO : {}",inicisCancelTransSVO.toString());

            inicisCancelTransRVO = inicisService.cancelHppRefundResultTrans(inicisCancelTransSVO);
        }else {
            inicisCancelTransRVO = inicisService.cancelResultTrans(inicisCancelTransSVO);
        }

        orderLog.info("inicisCancel final inicisCancelTransSVO : {}",inicisCancelTransSVO.toString());

        // 결제 취소 시 PG사의 취소 TID를 입력하도록 수정 2022-08-18 by Andrew Kim
        LOG.info(">>>>>>>>>>원주문 TID:{}, 부분취소TID:{}", inicisCancelTransRVO.getTid() , inicisCancelTransRVO.getPrtcTid());
        if(null != inicisCancelTransRVO) {
            if(StringUtil.isNotEmpty(inicisCancelTransRVO.getPrtcTid()) && !inicisCancelTransRVO.getTid().equals(inicisCancelTransRVO.getPrtcTid())) {
                insertOrderPaySVO.setTrstIdVal(inicisCancelTransRVO.getPrtcTid());
            }
        }

        switch (pay.getPayMnsCtlId()){
            case PgConstants.PAY_MNS_CTL_ID_VBANK:/*현금(무통장)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_VBANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CARD:/*카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_BANK:/*실시간이체*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:/*휴대폰*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_CELLPHONE);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KAKAO:/*카카오*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KAKAO);
                break;
            case PgConstants.PAY_MNS_CTL_ID_TOSS: /*토스 추가 2021-12-14 by Andrew Kim*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_TOSS);
                break;
            case PgConstants.PAY_MNS_CTL_ID_SAMSUNG:/*삼성페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_SAMSUNG);
                break;
            case PgConstants.PAY_MNS_CTL_ID_KPAY:/*K페이*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_KPAY);
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD:/*알파페이-카드*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_CARD);
                break;
            case PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK:/*알파페이-계좌*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_ALPHAPAY_BANK);
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO:/*페이코페이(카드)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO);
                break;
            case PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK:/*페이코페이(계좌)*/
                insertOrderPaySVO.setPayMnsCtlId(PgConstants.RFN_FLAG_VAL_PAYCO_BANK);
                break;
            default:
                orderLog.debug("inicisCancel  custId : {},  결제 수단이 없네요.",pay.getCstId());
                throw new RestException(HttpStatus.NOT_FOUND.toString(), "결제 수단이 없네요.");
        }

        //inicisCancelTransRVO.setResultCode("Fail");
        //inicisCancelTransRVO.setResultMsg("은행점검시간입니다.");

        if ("00".equals(inicisCancelTransRVO.getResultCode())) {
            insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
            updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));

            /*환불 관련 추가 2019-11-26*/
            if ("10".equals(pay.getPayStsCd())) {
                updateOrderPaySVO.setCnlYn(CodeConstants.YN_Y);
            }else {
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
            }

            orderPayMapper.updateOrderPay(updateOrderPaySVO);
        } else {
            orderLog.info("이니시스 결제 취소 실패 : {}", inicisCancelTransRVO.toString());
            LOG.info("이니시스 결제 취소 실패 : {}", inicisCancelTransRVO.toString());

            /* KSHOPSR-3327 선물수락일 취소는 '60'환불오류로 처리 그외는 rollback처리후 오류페이지로 이동 */
            if (StringUtil.isNotEmpty(pay.getPresentOrderYN()) && "Y".equals(pay.getPresentOrderYN())) {
                insertOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                updateOrderPaySVO.setCnlDtm(DateUtil.getToday("yyyyMMddHHmmss"));
                insertOrderPaySVO.setPayStsCd(CodeConstants.PAY_STS_CD_60);
                orderPayMapper.insertOrderPay(insertOrderPaySVO);
                orderPayMapper.updateOrderPay(updateOrderPaySVO);
            } else {
                StringBuilder errMessage = new StringBuilder();
                errMessage.append(insertOrderPaySVO.getOrgOrdId()).append("^").append(insertOrderPaySVO.getCstId()).append("^").append(inicisCancelTransRVO.getResultMsg());
                throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, errMessage.toString());
            }

        }
        return inicisCancelTransRVO;
    }


    /**
     * (구) 알파포인트 사용 취소 처리
     */
    public void oldPointUseCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO) throws RestException{
        KtVoucherSVO alphaSvo = new KtVoucherSVO();
        alphaSvo.setCstId(pay.getCstId());
        alphaSvo.setApnHngClsfCd("210"); // 알파포인트 사용 취소
        alphaSvo.setUsePssAlphaPnAmt(pay.getBlanceAmt());
        alphaSvo.setOrdId(pay.getOrdId());
        alphaSvo.setOrgPayId(pay.getPayId());
        alphaSvo.setPayId(insertOrderPaySVO.getPayId());
        alphaSvo.setInstprId(pay.getInstprId());
        alphaSvo.setMdfprId(pay.getMdfprId());

        ktVoucherMapper.insertOrdCstApnUseX(alphaSvo);
        ktVoucherMapper.execSP_ORD_CST_APN_USE_STT_DIV(alphaSvo);

        String resultCode = StringUtils.defaultString(alphaSvo.getOutResultCode(), "9999");
        if (!"0000".equals(resultCode)) { // 0000 이 아니면 실패
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 사용배부 프로시저 호출 오류 코드:" + resultCode +", 오류메시지:" + alphaSvo.getOutResultMessage()) ;
        }
    }

    /**
     * (구) 알파포인트 소멸 처리
     */
    public KtVoucherSVO oldPointExpire(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO) throws RestException{
        KtVoucherSVO alphaSvo = new KtVoucherSVO();
        alphaSvo.setCstId(pay.getCstId());
        alphaSvo.setApnHngClsfCd("300"); // 알파포인트 소멸 처리
        alphaSvo.setUsePssAlphaPnAmt(pay.getBlanceAmt());
        alphaSvo.setOrdId(pay.getOrdId());
        alphaSvo.setOrgPayId(pay.getPayId());
        alphaSvo.setPayId(insertOrderPaySVO.getPayId());
        alphaSvo.setInstprId(pay.getInstprId());
        alphaSvo.setMdfprId(pay.getMdfprId());

        ktVoucherMapper.insertOrdCstApnUseX(alphaSvo);
        ktVoucherMapper.execSP_ORD_CST_APN_TNR_STT_DIV(alphaSvo);

        String resultCode = StringUtils.defaultString(alphaSvo.getOutResultCode(), "9999");
        if (!"0000".equals(resultCode)) { // 0000 이 아니면 실패
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 사용배부 프로시저 호출 오류 코드:" + resultCode +", 오류메시지:" + alphaSvo.getOutResultMessage()) ;
        }

        return alphaSvo;
    }

    /**
     * (신) 알파포인트 적립
     */
    public boolean convertOldPointsToNew(MypageOrderPayRVO pay, String maxVldClDate) throws RestException {
        // 포인트 적립 param 객체 생성
        GiftiShowPointSVO.PointAddParam pointAddParam = new GiftiShowPointSVO.PointAddParam();
        // 대표 고객 아이디 조회
        String dlgCstId = customerService.searchDlgCstIdByCstId(pay.getCstId());

        pointAddParam.setUser_id(dlgCstId);				                            //(필수)회원아이디
        pointAddParam.setLoggingApiExeTpVal("FO_CLAIM");
        pointAddParam.setCharge_amount(String.valueOf(pay.getBlanceAmt()));		    //(필수)적립금액
        pointAddParam.setOrdId(pay.getOrdId());                                     //주문ID
        pointAddParam.setRequest_info1(pay.getOrdId());                             //요청정보(ex. 주문번호, 쿠폰번호등)
        pointAddParam.setRequest_info2("");		                                    //요청정보(ex. 주문번호, 쿠폰번호등)
        pointAddParam.setMemo("구알파포인트전환");				                        //적립사유
        pointAddParam.setPoint_type("1");			                                //(필수)포인트유형
        pointAddParam.setLimit_end_dt(maxVldClDate);		                        //(필수)포인트 유효기간
        pointAddParam.setRecharge_type_cd("9");	                                    //(필수)충전수단코드
//                pointAddParam.setPg_type_cd("");			//PG코드(PG로 충전한 경우 필수 )
//                pointAddParam.setPg_pay_type_cd("");		//PG 결재 유형(PG로 충전한 경우 필수 )  01:휴대폰 , 02:신용카드, 03:계좌이체
//                pointAddParam.setPay_sprton_cd("");		//결제구분 (PG로 충전한 경우 필수 )  02:충전
//                pointAddParam.setPay_status_cd("");		//결제상태(01:결제, 02:취소)
        pointAddParam.setAction_type("01");			                                //실행유형(01:적립, 02:차감)
        pointAddParam.setAction_type_detail("21");	                                // 알파쇼핑 포인트 이관 적립

        LOG.info("(신) 알파포인트 적립 pointAddParam : {}", pointAddParam.toString());
        return giftishowAlphaPointApiService.convertOldPointsToNew(pointAddParam);
    }

    /**
     * (신) 알파포인트 적립
     */
    public boolean convertOldPointsToNew(IntegrationOrderPayRVO pay, String maxVldClDate) throws RestException {
        // 포인트 적립 param 객체 생성
        GiftiShowPointSVO.PointAddParam pointAddParam = new GiftiShowPointSVO.PointAddParam();
        // 대표 고객 아이디 조회
        String dlgCstId = customerService.searchDlgCstIdByCstId(pay.getCstId());

        pointAddParam.setUser_id(dlgCstId);				                            //(필수)회원아이디
        pointAddParam.setLoggingApiExeTpVal("FO_INTG");
        pointAddParam.setCharge_amount(String.valueOf(pay.getBlanceAmt()));		    //(필수)적립금액
        pointAddParam.setOrdId("");                                                 //주문ID
        pointAddParam.setRequest_info1("");                                         //요청정보(ex. 주문번호, 쿠폰번호등)
        pointAddParam.setRequest_info2("K");		                                //요청정보(ex. 주문번호, 쿠폰번호등)
        pointAddParam.setMemo("구알파포인트전환");				                        //적립사유
        pointAddParam.setPoint_type("1");			                                //(필수)포인트유형
        pointAddParam.setLimit_end_dt(maxVldClDate);		                        //(필수)포인트 유효기간
        pointAddParam.setRecharge_type_cd("9");	                                    //(필수)충전수단코드
        pointAddParam.setAction_type("01");			                                //실행유형(01:적립, 02:차감)
        pointAddParam.setAction_type_detail("21");	                                // 알파쇼핑 포인트 이관 적립

        LOG.info("(신) 알파포인트 적립 pointAddParam : {}", pointAddParam.toString());
        return giftishowAlphaPointApiService.convertOldPointsToNew(pointAddParam);
    }
}

