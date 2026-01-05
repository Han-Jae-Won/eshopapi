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

import com.inicis.std.util.SignatureUtil;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.BOCodeDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayPreTransRegRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayPreTransRegSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayProductCategoryRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayProductItemsSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderDeliveryPrdSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.19    choijinu        최초작성
 *      </pre>
 * @since 2019.03.19
 */
@Service
public class PgMidInfoServiceImpl implements PgMidInfoService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(PgMidInfoServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.PgMidInfoServiceImpl");
    /**
     * SMILE PAY
     */

    @Value("${smile.pay.MID}")
    private String smilePayMid;

    @Value("${smile.pay.merchantKey}")
    private String smilePayMerchantKey;

    @Value("${smile.pay.auth.url}")
    private String smilePayAuthUrl;

    @Value("${smile.pay.socketReturnURL.CARD}")
    private String smilePaySocketReturnUrlCard;

    @Value("${smile.pay.exchange.socketReturnURL.CARD}")
    private String smilePayExchangeSocketReturnUrlCard;

    @Value("${smile.pay.change.socketReturnURL.CARD}")
    private String smilePayChangeSocketReturnUrlCard;

    @Value("${smile.pay.socketReturnURL.BANK}")
    private String smilePaySocketReturnUrlBank;

    @Value("${smile.pay.exchange.socketReturnURL.BANK}")
    private String smilePayExchangeSocketReturnUrlBank;

    @Value("${smile.pay.change.socketReturnURL.BANK}")
    private String smilePayChangeSocketReturnUrlBank;

    @Value("${smile.pay.socketReturnURL.VBANK}")
    private String smilePaySocketReturnUrlVbank;

    @Value("${smile.pay.exchange.socketReturnURL.VBANK}")
    private String smilePayExchangeSocketReturnUrlVbank;

    @Value("${smile.pay.change.socketReturnURL.VBANK}")
    private String smilePayChangeSocketReturnUrlVbank;

    @Value("${smile.pay.socketReturnURL.CELLPHONE}")
    private String smilePaySocketReturnUrlCellphone;

    @Value("${smile.pay.exchange.socketReturnURL.CELLPHONE}")
    private String smilePayExchangeSocketReturnUrlCellphone;

    @Value("${smile.pay.change.socketReturnURL.CELLPHONE}")
    private String smilePayChangeSocketReturnUrlCellphone;

    @Value("${smile.pay.mc.auth.url}")
    private String smilePayMcAuthUrl;

    @Value("${smile.pay.mc.close.url}")
    private String smilePayMcCloseUrl;

    @Value("${smile.payChange.mc.close.url}")
    private String smilepayChangeMcCloseUrl;
    
    @Value("${smile.pay.mc.alliance.close.url}")
    private String smilePayMcAllianceCloseUrl;

    @Value("${smile.pay.mc.socketReturnURL.CARD}")
    private String smilePayMcSocketReturnUrlCard;

    @Value("${smile.pay.exchange.mc.socketReturnURL.CARD}")
    private String smilePayExchangeMcSocketReturnUrlCard;

    @Value("${smile.pay.change.mc.socketReturnURL.CARD}")
    private String smilePayChangeMcSocketReturnUrlCard;

    @Value("${smile.pay.mc.socketReturnURL.BANK}")
    private String smilePayMcSocketReturnUrlBank;

    @Value("${smile.pay.exchange.mc.socketReturnURL.BANK}")
    private String smilePayExchangeMcSocketReturnUrlBank;

    @Value("${smile.pay.change.mc.socketReturnURL.BANK}")
    private String smilePayChangeMcSocketReturnUrlBank;

    @Value("${smile.pay.mc.socketReturnURL.VBANK}")
    private String smilePayMcSocketReturnUrlVbank;

    @Value("${smile.pay.exchange.mc.socketReturnURL.VBANK}")
    private String smilePayExchangeMcSocketReturnUrlVbank;

    @Value("${smile.pay.change.mc.socketReturnURL.VBANK}")
    private String smilePayChangeMcSocketReturnUrlVbank;

    @Value("${smile.pay.mc.socketReturnURL.CELLPHONE}")
    private String smilePayMcSocketReturnUrlCellphone;

    @Value("${smile.pay.exchange.mc.socketReturnURL.CELLPHONE}")
    private String smilePayExchangeMcSocketReturnUrlCellphone;

    @Value("${smile.pay.change.mc.socketReturnURL.CELLPHONE}")
    private String smilePayChangeMcSocketReturnUrlCellphone;

    @Value("${smile.pay.wrbc.MID}")
    private String smilePayWrbcMid;

    @Value("${smile.pay.wrbc.merchantKey}")
    private String smilePayWrbcMerchantKey;

    @Value("${smile.pay.noInterest.MID}")
    private String smilePayNoInterestMid;

    @Value("${smile.pay.noInterest.merchantKey}")
    private String smilePayNoInterestMerchantKey;

    /**
     * INICIS  B2C
     */

    @Value("${inicis.pay.returnUrl}")
    private String inicisReturnUrl;

    @Value("${inicis.pay.mc.returnUrl}")
    private String inicisMcReturnUrl;

    @Value("${inicis.pay.closeUrl}")
    private String inicisCloseUrl;

    @Value("${inicis.pay.mc.closeUrl}")
    private String inicisMcCloseUrl;

    @Value("${inicis.pay.mc.notiUrl}")
    private String inicisMcNotiUrl;




    /**
     * INI PAY
     */
    @Value("${ini.pay.auth.url}")
    private String iniPayAuthUrl;

    @Value("${ini.pay.ec.card.mid}")
    private String iniPayEcCardMid;

    @Value("${ini.pay.ec.card.signKey}")
    private String iniPayEcCardSignKey;

    @Value("${ini.pay.ec.else.mid}")
    private String iniPayEcElseMid;

    @Value("${ini.pay.ec.else.signKey}")
    private String iniPayEcElseSignKey;

    @Value("${ini.pay.mc.mid}")
    private String iniPayMcMid;

    @Value("${ini.pay.mc.signKey}")
    private String iniPayMcSignKey;

    @Value("${ini.pay.wrbc.mid}")
    private String iniPayWrbcMid;

    @Value("${ini.pay.wrbc.signKey}")
    private String iniPayWrbcSignKey;

    @Value("${ini.pay.samsung.mid}")
    private String iniSamsungPayMid;

    @Value("${ini.pay.samsung.signKey}")
    private String iniPaySamsungSignKey;

    @Value("${ini.pay.kakao.mid}")
    private String iniPayKakaoMid;

    @Value("${ini.pay.kakao.signKey}")
    private String iniPayKakaoSignKey;

    @Value("${ini.pay.kbank.mid}")
    private String iniPayKbankMid;

    @Value("${ini.pay.kbank.signKey}")
    private String iniPayKbankSignKey;

    // toss 항목 추가 2021-11-24 by Andrew Kim
    @Value("${ini.pay.toss.mid}")
    private String iniPayTossMid;

    @Value("${ini.pay.toss.signKey}")
    private String iniPayTossSignKey;

    @Value("${ini.pay.returnUrl}")
    private String iniPayReturnUrl;

    @Value("${ini.pay.exchange.returnUrl}")
    private String iniPayExchangeReturnUrl;

    @Value("${ini.pay.change.returnUrl}")
    private String iniPayChangeReturnUrl;

    @Value("${ini.pay.closeUrl}")
    private String iniPayCloseUrl;

    @Value("${ini.pay.script.domain}")
    private String iniPayScriptDomain;

    @Value("${ini.pay.mc.actionUrl}")
    private String iniPayMcActionUrl;

    @Value("${ini.pay.mc.returnUrl}")
    private String iniPayMcReturnUrl;

    @Value("${ini.pay.mc.notiUrl}")
    private String iniPayMcNotiUrl;

    @Value("${ini.pay.exchange.mc.returnUrl}")
    private String iniPayExchangeMcReturnUrl;

    @Value("${ini.pay.change.mc.returnUrl}")
    private String iniPayChangeMcReturnUrl;

    // 이니시스 알파페이
    @Value("${ini.alphaPay.actionUrl}")
    private String alphaPayActionUrl;

    @Value("${ini.alphaPay.returnUrl}")
    private String alphaPayReturnUrl;

    @Value("${ini.alphaPay.mc.returnUrl}")
    private String alphaPayMcReturnUrl;


    /**
     * KCP PAY
     */

    @Value("${kcp.pay.script.domain}")
    private String kcpPayScriptDomain;


    @Value("${kcp.pay.gw.url}")
    private String kcpPayGwUrl;


    @Value("${kcp.pay.gw.port}")
    private String kcpPayGwPort;


    @Value("${kcp.pay.module.type}")
    private String kcpPayModuleType;


    @Value("${kcp.pay.log.home}")
    private String kcpPayLogHome;


    @Value("${kcp.pay.site.cd}")
    private String kcpPaySiteCd;


    @Value("${kcp.pay.site.name}")
    private String kcpPaySiteName;


    @Value("${kcp.pay.site.key}")
    private String kcpPaySiteKey;


    @Value("${kcp.pay.log.level}")
    private String kcpPayLogLevel;


    @Value("${kcp.pay.returnUrl}")
    private String kcpPayReturnUrl;


    @Value("${kcp.pay.exchange.returnUrl}")
    private String kcpPayExchangeReturnUrl;


    @Value("${kcp.pay.change.returnUrl}")
    private String kcpPayChangeReturnUrl;

    @Value("${kcp.pay.mc.returnUrl}")
    private String kcpPayMcReturnUrl;

    @Value("${kcp.pay.exchange.mc.returnUrl}")
    private String kcpPayExchangeMcReturnUrl;

    @Value("${kcp.pay.change.mc.returnUrl}")
    private String kcpPayChangeMcReturnUrl;


    @Value("${kcp.pay.wrbc.site.cd}")
    private String kcpPayWrbcSiteCd;


    @Value("${kcp.pay.wrbc.site.key}")
    private String kcpPayWrbcSiteKey;


    @Value("${kcp.pay.noInterest.site.cd}")
    private String kcpPayNoInterestSiteCd;


    @Value("${kcp.pay.wrbc.site.key}")
    private String kcpPayNoInterestSiteKey;

    @Value("${kcp.pay.payco.site.cd}")
    private String kcpPaycoSiteCd;

    @Value("${kcp.pay.payco.site.key}")
    private String kcpPaycoSiteKey;

    @Value("${naver.pay.clientId}")
    private String naverPayClientId;

    @Value("${naver.pay.returnUrl}")
    private String naverPayReturnUrl;

    @Value("${naver.pay.mc.returnUrl}")
    private String naverPayMcReturnUrl;
    
    // paybooc
    @Value("${paybooc.kicc.mid}")
    private String payboocKiccMid;
    
    @Value("${paybooc.toss.mid}")
    private String payboocTossMid;
    
    @Value("${paybooc.toss.clientKey}")
    private String payboocTossClientKey;
    
    @Value("${paybooc.toss.secretKey}")
    private String payboocTossSecretKey;
    
    @Value("${paybooc.smatro.mid}")
    private String payboocSmatroMid;

    @Value("${paybooc.smatro.merchantKey}")
    private String payboocSmatroMerchantKey;

    /* Spring Environment class */
    @Autowired
    private Environment env;

    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;

    @Autowired
    private KcpPayService kcpPayService;


    @Autowired
    protected OrderMapper orderMapper;

    @Autowired
    protected OrderPayMapper orderPayMapper;

    @Autowired
    protected NaverPayService naverPayService;

    @Autowired
    protected OrderPayGeneralServiceImpl orderPayService;

    @Autowired
    private PgMidInfoKiccService pgMidInfoKiccService;
    @Autowired
    private PgMidInfoTossService pgMidInfoTossService;

    @Autowired
    BOCodeDbMapper boCodeDbMapper;


    @Override
    public PgMidInfoRVO getPgMidInfo(TempOrderSaveSVO tempOrderSaveSVO) throws UnsupportedEncodingException, NoSuchAlgorithmException, RestException  {
        orderLog.debug("getPgMidInfo in custId : {}  cstIfyVal : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal());
        PgMidInfoSVO pgMidInfoSVO = tempOrderSaveSVO.getPgMidInfoSVO();
        boolean isTossQuick = false;

        if (pgMidInfoSVO == null) {
            throw new RestException(HttpStatus.NO_CONTENT, "결제정보가 존재하지 않습니다. ");
        }else {
            if(CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId()) && pgMidInfoSVO.getInttMms() > 12) {
                pgMidInfoSVO.setLngtrIntfYn("Y"); // 우리비씨 12개월이상일 경우 장기무이자 플래그 세팅.
            }else {
                pgMidInfoSVO.setLngtrIntfYn("N");
            }
        }
        PgMidInfoRVO pgMidInfoRVO = null;
        String pgCoId = null;

        if(CodeConstants.YN_Y.equals(pgMidInfoSVO.getTossQuickBankYn())) {
            isTossQuick = true;
            pgCoId = PgConstants.PAY_PG_TOSS;
        }

//        /* BRAND PAY PG_CO_ID 고정 */
//        if(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())||PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())){
//            pgCoId = PgConstants.PAY_PG_TOSS;
//        }

        if(StringUtils.isEmpty(pgCoId)){

            if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {       //기프티쇼 주문서는 아래 로직과 별개의 로직 b2c

                /**
                 * 기프티쇼 가능 PG사는 KICC ,  INICIS
                 * 전시 공통 코드의 KICC, INICIS PG장애 여부를 판단하여 우선 처리 한다.
                 *
                 * KICC, INICIS 둘다 장애가 아니라면 기프티쇼 상품 마스터(EMC_GFTS_PRD_M)를 기준으로 PG사를 적용 한다.
                 *
                 * KICC 장애시
                 *  - 기프티쇼 상품 마스터 KICC인 상품은 주문 불가
                 *  - 기프티쇼 상품 마스터 INICIS인 상품은 주문 가능
                 *
                 * INICIS 장애시
                 *  - 모든 기프티쇼 상품 KICC로 주문
                 *          + 기프티쇼 상품 마스터 KICC인 상품은 주문 가능
                 *          + 기프티쇼 상품 마스터 INICIS인 상품은 KICC로 주문 가능
                 *
                 *  둘다 장애시
                 *   - 기프티쇼 전체 상품 주문 불가
                 */

                //기프티쇼 대상 PG 장애 여부 조회
                Map<String, Object> param = new HashMap<String, Object>();
                param.put("clsCdId", CodeConstants.DP_CTL_CLS_CD_PLCY);
                param.put("cdGrpId", CodeConstants.DP_CTL_GRP_PLCY_GFTS_PG);
                param.put("infoStsCds", Arrays.asList(CodeConstants.YN_Y));

                boolean inicisPgValid = true;
                boolean kiccPgValid = true;
                List<DspCommCodeVO> commCode = boCodeDbMapper.selectDspCommInfoList(param);
                if(commCode != null && commCode.size() > 0){
                    for (DspCommCodeVO dspCommCodeVO : commCode) {

                        switch (dspCommCodeVO.getCdVal()) {
                            case CodeConstants.GFTS_PG_KICC_CD_VAL:
                                //KICC 장애
                                if(!CodeConstants.YN_Y.equals( dspCommCodeVO.getBscInfo1Val())) {
                                    kiccPgValid = false;
                                }
                                break;
                            case CodeConstants.GFTS_PG_INICIS_CD_VAL:
                                //이니시스 장애
                                if(!CodeConstants.YN_Y.equals( dspCommCodeVO.getBscInfo1Val())) {
                                    inicisPgValid = false;
                                }
                                break;

                            default:
                                orderLog.info("PgMidInfoService DP_CTL_GRP_PLCY_GFTS_PG 미등록 - 둘다 정상 처리");

                        }

                    }

                    LOG.info(">>>>>>>>>> GIFTISHOW PG 가용여부 판단");
                    LOG.info(">>>>>>>>>> KICC : {}, INICIS : {}",kiccPgValid, inicisPgValid);

                } else {
                    LOG.info(">>>>>>>>>> GIFTISHOW PG 가용여부 코드 미등록으로 정상 처리");
                    LOG.info(">>>>>>>>>> KICC : {}, INICIS : {}",kiccPgValid, inicisPgValid);
                }

                if(!kiccPgValid && !inicisPgValid) {
                    LOG.error(">>>>>>>>>> GIFTISHOW PG 장애로 처리 불가!!");
                    throw new RestException("결제가 일시적으로 지연되고 있습니다. 반복될 경우 고객센터로 문의해 주세요.");
                }

                // 전시 - 기프티쇼 상품관리 테이블 조회
                String giftiShowPgCoId = pgMidInfoMapper.getGiftiShowPgCoId(tempOrderSaveSVO.getTmpOrdSeq());

                if(StringUtils.isNotEmpty(giftiShowPgCoId)) {
                    pgCoId = giftiShowPgCoId;
                } else {
                    LOG.error(">>>>>>>>>> GIFTISHOW 가주문({})에 등록된 PG정보가 없습니다.!!", tempOrderSaveSVO.getTmpOrdSeq());
                    throw new RestException("결제가 일시적으로 지연되고 있습니다. 반복될 경우 고객센터로 문의해 주세요.");
                }

                if(kiccPgValid && !inicisPgValid) {             //KICC정상  이니시스 장애 - 모든 기프티쇼 상품 KICC로 주문
                    pgCoId = PgConstants.PAY_PG_KICC;
                } else if(!kiccPgValid && inicisPgValid) {      //KICC장애  이니시스 정상 - 이니시스 상품만 주문 가능
                    if(PgConstants.PAY_PG_KICC.equals(pgCoId)) {    //KICC 설정 - 주문 불가
                        LOG.error(">>>>>>>>>> GIFTISHOW 가주문({})에 등록된 PG-KICC 장애로 주문 불가.!!", tempOrderSaveSVO.getTmpOrdSeq());
                        throw new RestException("결제가 일시적으로 지연되고 있습니다. 반복될 경우 고객센터로 문의해 주세요.");
                    }
                }

                LOG.info("기프티쇼 상품 최종 결정된 PG사 : {}  order : {}",pgCoId, tempOrderSaveSVO);

            } else {

                if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(pgMidInfoSVO.getPayMnsCtlId())) { // 네이버 페이 고정
                    pgCoId = PgConstants.PAY_PG_NAVERPAY;
                } else if(PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pgMidInfoSVO.getPayMnsCtlId())) { // 토스페이 고정
                    pgCoId = PgConstants.PAY_PG_TOSS; // Toss Pay로 교체 2023-06-01 by mjseo
                } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pgMidInfoSVO.getPayMnsCtlId()) // 페이코,카카오,삼성 고정
                        || PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pgMidInfoSVO.getPayMnsCtlId())
                        || PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pgMidInfoSVO.getPayMnsCtlId()))
                {
                    pgCoId = PgConstants.PAY_PG_KICC; // KICC 로 교체 2023-06-01 by mjseo
                } else if(CommonConstants.ORDER_SHEET_TYPE_AP.equals(tempOrderSaveSVO.getOrderSheetType())) {
                    pgCoId = PgConstants.PAY_PG_NEW_INICIS_AP; // 포인트 충전 이니시스 taeyong
                } else if(Objects.isNull(pgCoId)) {
                    pgCoId = pgMidInfoMapper.getPgCoId(pgMidInfoSVO);
                }

            }

            if(!CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {       //기프티쇼 주문서일때 testPgCoId 막는다.
                if(tempOrderSaveSVO != null
                        && tempOrderSaveSVO.getPgMidInfoSVO() != null
                        && StringUtils.isNotEmpty(tempOrderSaveSVO.getPgMidInfoSVO().getTestPgCoId())
                        && !PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                ){
                    pgCoId = tempOrderSaveSVO.getPgMidInfoSVO().getTestPgCoId();
                }
            }

            orderLog.debug("getPgMidInfo pgCoId custId : {},  cstIfyVal : {}, pgCoId : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(),pgCoId);
        }
        
        // 페이북인경우 PG사코드 조회시 토스인경우 스마트로로 변경 필요(토스 오류가 있어서 사용안함)  -- 토스퀵계좌이체 여부 추가
        if (
                !CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())
                && StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn())
                && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())
                && PgConstants.PAY_PG_TOSS.equals(pgCoId)
                && !isTossQuick
        )
        {
        	pgCoId = PgConstants.PAY_PG_SMILEPAY;
        }
        
        if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
//        		|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
//        		|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())
        		|| PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                || PgConstants.PAY_PG_SMILEPAY.equals(pgCoId)
                || PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId)
        	) {
        	// 페이북 MID 
        	pgMidInfoSVO.setPayboocKiccMid(payboocKiccMid);
        	pgMidInfoSVO.setPayboocTossMid(payboocTossMid);
        	pgMidInfoSVO.setPayboocSmatroMid(payboocSmatroMid);
        	pgMidInfoSVO.setPayboocTossClientKey(payboocTossClientKey);
            pgMidInfoSVO.setPayboocTossSecretKey(payboocTossSecretKey);

        	// 페이북 머니 인경우 MID 설정 
        	if (StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())
        			&& StringUtil.isNotEmpty(pgMidInfoSVO.getPayboocMoneyPayYn()) && CodeConstants.YN_Y.equals(pgMidInfoSVO.getPayboocMoneyPayYn())) {
    			pgMidInfoRVO =  new PgMidInfoRVO(); 
    			pgMidInfoRVO.setPgCoId(pgCoId);
    			pgMidInfoRVO.setCrcCtlId(CodeConstants.CARD_CODE_BC); //BC카드로 설정 
    			
    			if (PgConstants.PAY_PG_SMILEPAY.equals(pgCoId)) {
    				pgMidInfoRVO.setMid(payboocSmatroMid);
    				pgMidInfoRVO.setShopKey(payboocSmatroMerchantKey);
    			} else if (PgConstants.PAY_PG_TOSS.equals(pgCoId)) {
    				pgMidInfoRVO.setMid(payboocTossMid);
    				pgMidInfoRVO.setShopKey(payboocTossClientKey);
    			} else if (PgConstants.PAY_PG_KICC.equals(pgCoId)) {
    				pgMidInfoRVO.setMid(payboocKiccMid);
    			}
    		} else {
        		pgMidInfoRVO = pgMidInfoMapper.getPgMid(pgMidInfoSVO, pgCoId, tempOrderSaveSVO.getOrdMdaTpCd(), tempOrderSaveSVO.getOrderSheetType());
        	}
        	
            if(pgMidInfoRVO != null && (PgConstants.PAY_PG_INICIS.equals(pgCoId))){
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(pgMidInfoRVO.getShopKey(), "SHA-256"));
            }

            if(pgMidInfoRVO != null && PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId)){        //신규 모듈로 변경
                try {
                    String inicisShopKeyNApiKey = pgMidInfoRVO.getShopKey();        //shopkey:apikey 로 구성 되어 있음
                    String[] inicisKeyArr = inicisShopKeyNApiKey.split(":");
                    String inicisShopKey = inicisKeyArr[0];
                    pgMidInfoRVO.setSignKey(inicisShopKey);
                    pgMidInfoRVO.setShopKey(SignatureUtil.hash(inicisShopKey, "SHA-256"));  //b2c 이니시스 신모듈에서는 mkey
                } catch(Exception e) {
                    throw new RestException(e.getMessage());
                }
            }

            if(!CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType()) ) {
                if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
                    if (activeProfile.contentEquals("local")
                        //|| activeProfile.contentEquals("tb")
                    ) {
                        pgMidInfoRVO = null;
                    }
                }

            }
            orderLog.debug("getPgMidInfo pgMidInfoRVO custId : {},  cstIfyVal : {},  pgMidInfoRVO : {}",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), pgMidInfoRVO ==  null ? "null":pgMidInfoRVO.toString());
        }

        // 네이버페이
        //+ b2c 추가 기프티쇼 주문서는 네이버 페이 현재 사용 불가. 추후 네이버 페이 결제수단이 활성화 시 해당 로직 지워야 함..
        if(!CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
            if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO = new PgMidInfoRVO();
                pgMidInfoRVO.setPgCoId(PgConstants.PAY_PG_NAVERPAY);
                pgMidInfoRVO.setPayMnsCtlId(pgMidInfoSVO.getPayMnsCtlId());
                setPgParamSetting(pgMidInfoRVO, tempOrderSaveSVO, PgConstants.PAY_PG_NAVERPAY);
            }
        }

        // 토스 전체
        if(PgConstants.PAY_PG_TOSS.equals(pgCoId)) {
            if(pgMidInfoTossService.isTossMnsCtl(pgMidInfoSVO.getPayMnsCtlId()))pgMidInfoRVO = pgMidInfoTossService.getPgMidInfo4Toss(pgMidInfoSVO, tempOrderSaveSVO);
            else pgCoId = null;
        }

        // KICC Card
        if(PgConstants.PAY_PG_KICC.equals(pgCoId)&&pgMidInfoKiccService.isKiccCardMnsCtl(pgMidInfoSVO.getPayMnsCtlId())) {
            if(Objects.nonNull(pgMidInfoRVO))pgMidInfoRVO = pgMidInfoKiccService.getPgMidInfo4KiccCardPay(pgMidInfoSVO, pgMidInfoRVO, tempOrderSaveSVO);
            else pgCoId = null;
        }

        // KICC Direct  + b2c mid 변경 로직
        if(PgConstants.PAY_PG_KICC.equals(pgCoId)&&pgMidInfoKiccService.isKiccNormalMnsCtl(pgMidInfoSVO.getPayMnsCtlId())) {
            pgMidInfoRVO = pgMidInfoKiccService.getPgMidInfo4Kicc(pgMidInfoSVO, tempOrderSaveSVO);
            if(Objects.isNull(pgMidInfoRVO)) pgCoId = null;
        }


        if (Objects.isNull(pgMidInfoRVO)) { // 2023-06-15 스마트로 Default 처리
            if(PgConstants.PAY_PG_KICC.equals(pgCoId)&&!pgMidInfoKiccService.isKiccComMnsCtl(pgMidInfoSVO.getPayMnsCtlId()))pgCoId = null;
            if(StringUtils.isEmpty(pgCoId))pgCoId = PgConstants.PAY_PG_SMILEPAY;
            try {
                pgMidInfoRVO = getDefaultPgMid(pgMidInfoSVO, pgCoId);
            } catch(Exception e) {
                throw new RestException(e.getMessage());
            }
        }
        
        //무통장일 경우 PAY_ID를 먼저 채번하여 PG인증시 ORD_ID로 이용한다. BO에서 무통장일때는 PAY_ID를 사용한다고 함.
        if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            pgMidInfoRVO.setPayId(orderPayMapper.selectPayId());
        }
        
        // KICC 통합  + b2c 기프티쇼 주문서는  가상계좌/휴대폰 결제 없음. 아래에는 mid 변경 부분 없음
        if(PgConstants.PAY_PG_KICC.equals(pgCoId)&&pgMidInfoKiccService.isKiccComMnsCtl(pgMidInfoSVO.getPayMnsCtlId())) {
            pgMidInfoRVO = pgMidInfoKiccService.getPgMidInfo4KiccComPay(pgMidInfoSVO, pgMidInfoRVO, tempOrderSaveSVO);
        }
        
        // 앱카드 결제는 비율에 따라 선택된 PG(이니시스, KCP, 스마트로)사의  mid 정보만 필요함
        if (!PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            if(PgConstants.PAY_PG_KCP.equals(pgCoId)||
                    PgConstants.PAY_PG_INICIS.equals(pgCoId)||
                    PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId)||
                    PgConstants.PAY_PG_SMILEPAY.equals(pgCoId) // KICC, TOSS 를 위해 KCP, INI, SMILE 분기 추가
            ) {
                setPgParamSetting(pgMidInfoRVO, tempOrderSaveSVO, pgCoId);
            }
        }

        pgMidInfoRVO.setPayMnsCtlId(pgMidInfoSVO.getPayMnsCtlId());
        pgMidInfoRVO.setCrcCtlId(pgMidInfoSVO.getCrcCtlId());
        pgMidInfoRVO.setBnId(pgMidInfoSVO.getBnId());
        if(StringUtils.isEmpty(pgMidInfoRVO.getOrdId()))pgMidInfoRVO.setOrdId(tempOrderSaveSVO.getOrdId());
        pgMidInfoRVO.setShopNm(kcpPaySiteName);

        // 카드코드가 우리비씨이면 비씨로 치환.
        // KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
        // KSHOPSR-7657 PG사에 전달시에는 우리카드코드로 전달
    	//if(CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId()) || CodeConstants.CARD_CODE_WR.equals(pgMidInfoSVO.getCrcCtlId())){
        if(CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId())){
    		pgMidInfoRVO.setCrcCtlId(CodeConstants.CARD_CODE_BC);
    	}

        // 페이북인경우 BC카드로 셋팅 (교환X)
        if (!CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType()) && StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())) {
        	pgMidInfoRVO.setCrcCtlId(CodeConstants.CARD_CODE_BC);
        }
        
        if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
            ) {
            if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setCardCode(pgMidInfoSVO.getTvhubCardCode());
                //pgMidInfoRVO.setCardCode(orderMapper.selectTvHubCardCode(pgMidInfoRVO));
            } else {
            	pgMidInfoRVO.setCardCode(orderMapper.selectPgCardCode(pgMidInfoRVO));//카드 코드 가져 오기
//                  pgMidInfoRVO.setCardCode(OrderUtil.getPgCardCode(pgMidInfoRVO.getPgCoId(),pgMidInfoRVO.getCrcCtlId()));//카드 코드 가져 오기
            }
        } else if ( PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            pgMidInfoRVO.setBnId(pgMidInfoSVO.getCrcCtlId());
            pgMidInfoRVO.setCardCode(orderMapper.selectPgBankdCode(pgMidInfoRVO));//카드 코드 가져 오기
        }

        // KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
        // KSHOPSR-7657 PG사에 전달시에는 우리카드코드로 전달
        /*if(CodeConstants.CARD_CODE_WR.equals(pgMidInfoSVO.getCrcCtlId())){
    		pgMidInfoRVO.setCrcCtlId(CodeConstants.CARD_CODE_WR);
    	}*/
        orderLog.debug("getPgMidInfo Out custId : {}  cstIfyVal : {}, pgMidInfoRVO : {} ",tempOrderSaveSVO.getCstId(), tempOrderSaveSVO.getCstIfyVal(), pgMidInfoRVO ==  null ? "null":pgMidInfoRVO.toString());
        return pgMidInfoRVO;
    }


    private PgMidInfoRVO getDefaultPgMid(PgMidInfoSVO pgMidInfoSVO, String pgCoId) throws Exception {
        PgMidInfoRVO pgMidInfoRVO = new PgMidInfoRVO();
        pgMidInfoRVO.setPgCoId(pgCoId);

        /** KCP */
        if (PgConstants.PAY_PG_KCP.equals(pgCoId)) {
            if ((PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) && "Y".equals(pgMidInfoSVO.getIntfYn()) && pgMidInfoSVO.getInttMms() > 0) {
                if (CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId())) {//우리비씨
                    pgMidInfoRVO.setMid(kcpPayWrbcSiteCd);
                    pgMidInfoRVO.setShopKey(kcpPayWrbcSiteKey);
                } else {
                    pgMidInfoRVO.setMid(kcpPayNoInterestSiteCd);
                    pgMidInfoRVO.setShopKey(kcpPayNoInterestSiteKey);
                }

            } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(kcpPaycoSiteCd);
                pgMidInfoRVO.setShopKey(kcpPaycoSiteKey);
            } else {// 일반
                pgMidInfoRVO.setMid(kcpPaySiteCd);
                pgMidInfoRVO.setShopKey(kcpPaySiteKey);
            }
        }
        else if(PgConstants.PAY_PG_INICIS.equals(pgCoId) ) {  //이니시스
            if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) && CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId())) {//우리비씨
                pgMidInfoRVO.setMid(iniPayWrbcMid);
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayWrbcSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniPayKakaoMid);
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayKakaoSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniSamsungPayMid);
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPaySamsungSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_KPAY.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniPayKbankMid);
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayKbankSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniPayTossMid);
                pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayTossSignKey, "SHA-256"));
            } else {
                //EC
                if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                    if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                        pgMidInfoRVO.setMid(iniPayEcCardMid);
                        pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayEcCardSignKey, "SHA-256"));
                    } else {
                        pgMidInfoRVO.setMid(iniPayEcElseMid);
                        pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayEcElseSignKey, "SHA-256"));
                    }
                } else {
                    pgMidInfoRVO.setMid(iniPayMcMid);
                    pgMidInfoRVO.setShopKey(IniPayUtil.hash(iniPayMcSignKey, "SHA-256"));
                }
            }
        }
        else if(PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId) ) {//이니시스 : b2c 이니시스 pg 모듈 변경
            if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) && CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId())) {//우리비씨
                pgMidInfoRVO.setMid(iniPayWrbcMid);
                pgMidInfoRVO.setSignKey(iniPayWrbcSignKey);
                pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPayWrbcSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniSamsungPayMid);
                pgMidInfoRVO.setSignKey(iniPaySamsungSignKey);
                pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPaySamsungSignKey, "SHA-256"));
            } else if (PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                pgMidInfoRVO.setMid(iniPayTossMid);
                pgMidInfoRVO.setSignKey(iniPayTossSignKey);
                pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPayTossSignKey, "SHA-256"));
            } else {
                //EC
                if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                    if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                        pgMidInfoRVO.setMid(iniPayEcCardMid);
                        pgMidInfoRVO.setSignKey(iniPayEcCardSignKey);
                        pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPayEcCardSignKey, "SHA-256"));
                    } else {
                        pgMidInfoRVO.setMid(iniPayEcElseMid);
                        pgMidInfoRVO.setSignKey(iniPayEcElseSignKey);
                        pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPayEcElseSignKey, "SHA-256"));
                    }
                } else {
                    pgMidInfoRVO.setMid(iniPayMcMid);
                    pgMidInfoRVO.setSignKey(iniPayMcSignKey);
                    pgMidInfoRVO.setShopKey(SignatureUtil.hash(iniPayMcSignKey, "SHA-256"));
                }
            }
        }
        else if(PgConstants.PAY_PG_SMILEPAY.equals(pgCoId)) {
            if ((PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())) && "Y".equals(pgMidInfoSVO.getIntfYn()) && pgMidInfoSVO.getInttMms() > 0) {
                if (CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId())) {//우리비씨
                    pgMidInfoRVO.setMid(smilePayWrbcMid);
                    pgMidInfoRVO.setShopKey(smilePayWrbcMerchantKey);
                } else {
                    pgMidInfoRVO.setMid(smilePayNoInterestMid);
                    pgMidInfoRVO.setShopKey(smilePayNoInterestMerchantKey);
                }

            } else {
            	pgMidInfoRVO.setMid(smilePayMid);
                pgMidInfoRVO.setShopKey(smilePayMerchantKey);
            }
        }
        return pgMidInfoRVO;
    }

    private String changePayMnsCtlId(String payMnsCtlId) {
        StringBuffer result = new StringBuffer();

        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(payMnsCtlId)) {
            result.append("CARD");
        }else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(payMnsCtlId)) {
            result.append("CARD");    // payco도 결제수단을 카드로 설정 2021-12-16 by Andrew Kim
        }else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(payMnsCtlId)) {
            result.append("BANK");
        }else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payMnsCtlId)) {
            result.append("VCNT");
        }else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(payMnsCtlId)) {
            result.append("MOBX");
        }

        return result.toString();
    }

    private void setPgParamSetting(PgMidInfoRVO pgMidInfoRVO, TempOrderSaveSVO tempOrderSaveSVO, String pgCoId) throws UnsupportedEncodingException, NoSuchAlgorithmException, RestException{

        LOG.info("============================= setPgParamSetting start =============================");
        LOG.info("pgCoId : {}", pgCoId);
        LOG.info("parameter : {}", tempOrderSaveSVO);
        LOG.info("tempOrderSaveSVO.getPgMidInfoSVO() : {}",tempOrderSaveSVO.getPgMidInfoSVO());

        PgMidInfoSVO pgMidInfoSVO = tempOrderSaveSVO.getPgMidInfoSVO();

        String stKcpPayReturnUrl = kcpPayReturnUrl;
        String stKcpPayMcReturnUrl = kcpPayMcReturnUrl;
        String stSmilePaySocketReturnUrlBank = smilePaySocketReturnUrlBank;
        String stSmilePaySocketReturnUrlCellphone = smilePaySocketReturnUrlCellphone;
        String stSmilePaySocketReturnUrlVbank = smilePaySocketReturnUrlVbank;
        String stSmilePaySocketReturnUrlCard = smilePaySocketReturnUrlCard;
        String stSmilePayMcSocketReturnUrlBank = smilePayMcSocketReturnUrlBank;
        String stSmilePayMcSocketReturnUrlCellphone = smilePayMcSocketReturnUrlCellphone;
        String stSmilePayMcSocketReturnUrlVbank = smilePayMcSocketReturnUrlVbank;
        String stSmilePayMcSocketReturnUrlCard = smilePayMcSocketReturnUrlCard;
        String stIniPayReturnUrl = iniPayReturnUrl;
        String stIniPayMcReturnUrl = iniPayMcReturnUrl;
        String stInicisReturnUrl = inicisReturnUrl;
        String stInicisMcReturnUrl = inicisMcReturnUrl;
        String stInicisMcNotiUrl = inicisMcNotiUrl;
        String stIniPayMcNotiUrl = iniPayMcNotiUrl;
        String stNaverPayReturnUrl = naverPayReturnUrl;
        String stNaverPayMcReturnUrl = naverPayMcReturnUrl;

        String stAlphaPayReturnUrl = alphaPayReturnUrl;
        String stAlphaPayMcReturnUrl = alphaPayMcReturnUrl;

        if(CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())){
            stKcpPayReturnUrl = kcpPayChangeReturnUrl;
            stKcpPayMcReturnUrl = kcpPayChangeMcReturnUrl;
            stSmilePaySocketReturnUrlBank = smilePayChangeSocketReturnUrlBank;
            stSmilePaySocketReturnUrlCellphone = smilePayChangeSocketReturnUrlCellphone;
            stSmilePaySocketReturnUrlVbank = smilePayChangeSocketReturnUrlVbank;
            stSmilePaySocketReturnUrlCard = smilePayChangeSocketReturnUrlCard;
            stSmilePayMcSocketReturnUrlBank = smilePayChangeMcSocketReturnUrlBank;
            stSmilePayMcSocketReturnUrlCellphone = smilePayChangeMcSocketReturnUrlCellphone;
            stSmilePayMcSocketReturnUrlVbank = smilePayChangeMcSocketReturnUrlVbank;
            stSmilePayMcSocketReturnUrlCard = smilePayChangeMcSocketReturnUrlCard;
            stIniPayReturnUrl = iniPayChangeReturnUrl;
            stIniPayMcReturnUrl = iniPayChangeMcReturnUrl;

        }else if (CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType())){
            stKcpPayReturnUrl = kcpPayExchangeReturnUrl;
            stKcpPayMcReturnUrl = kcpPayExchangeMcReturnUrl;
            stSmilePaySocketReturnUrlBank = smilePayExchangeSocketReturnUrlBank;
            stSmilePaySocketReturnUrlCellphone = smilePayExchangeSocketReturnUrlCellphone;
            stSmilePaySocketReturnUrlVbank = smilePayExchangeSocketReturnUrlVbank;
            stSmilePaySocketReturnUrlCard = smilePayExchangeSocketReturnUrlCard;
            stSmilePayMcSocketReturnUrlBank = smilePayExchangeMcSocketReturnUrlBank;
            stSmilePayMcSocketReturnUrlCellphone = smilePayExchangeMcSocketReturnUrlCellphone;
            stSmilePayMcSocketReturnUrlVbank = smilePayExchangeMcSocketReturnUrlVbank;
            stSmilePayMcSocketReturnUrlCard = smilePayExchangeMcSocketReturnUrlCard;
            stIniPayReturnUrl = iniPayExchangeReturnUrl;
            stIniPayMcReturnUrl = iniPayExchangeMcReturnUrl;
        }


        /** KCP */
        if (PgConstants.PAY_PG_KCP.equals(pgCoId)) {
            if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                pgMidInfoRVO.setReturnUrl(stKcpPayReturnUrl);
                pgMidInfoRVO.setVbankExpDate(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));

            } else {
                pgMidInfoRVO.setReturnUrl(stKcpPayMcReturnUrl);
                pgMidInfoRVO.setAppUrl(getAppSchemeURL(pgCoId, stKcpPayMcReturnUrl, tempOrderSaveSVO));

                //KCP 사전등록.(거래등록 후 인증 키를 받아온다)
                KcpPayPreTransRegRVO kcpPayPreTransRegRVO = null;
                KcpPayPreTransRegSVO kcpPayPreTransRegSVO = new KcpPayPreTransRegSVO();
                kcpPayPreTransRegSVO.setSiteCode(pgMidInfoRVO.getMid());
                kcpPayPreTransRegSVO.setPaymentAmount(tempOrderSaveSVO.getRlTotalOrdAmt().toString());
                if(null != tempOrderSaveSVO.getPrdNm() && !"".equals(tempOrderSaveSVO.getPrdNm())) {
                    kcpPayPreTransRegSVO.setProductName(tempOrderSaveSVO.getPrdNm());
                } else {
                    kcpPayPreTransRegSVO.setProductName(tempOrderSaveSVO.getDlgPrdNm());
                }

                // E쿠폰 상품의 경우 상품명이 없는 경우가 있으므로 상품명이 없다면 별도로 조회해서 세팅해야 함. 2021-12-22 by Andrew Kim
                if(null != kcpPayPreTransRegSVO.getProductName() && !"".equals(kcpPayPreTransRegSVO.getProductName())) {

                } else {
                    // kcp 사전 등록에 필요한 상품명이 없을 경우 임시주문정보 테이블과 상품 마스터를 join하여 상품명을 가져와 세팅
                    List<Map<String, Object>> prdNmList = new ArrayList<Map<String, Object>>();

                    try {
                        prdNmList = orderPayMapper.getPrdNmInfoList(tempOrderSaveSVO.getTmpOrdSeq());

                        if(null != prdNmList && 0 < prdNmList.size()) {
                            if(1 < prdNmList.size()) {
                                kcpPayPreTransRegSVO.setProductName(prdNmList.get(0).get("PRD_NM") + " 외");
                            } else {
                                kcpPayPreTransRegSVO.setProductName(String.valueOf(prdNmList.get(0).get("PRD_NM")));
                            }
                        }
                    } catch(Exception e) {
                        LOG.error("ERROR : " + e.toString());
                    }
                }

                if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    kcpPayPreTransRegSVO.setOrderID(pgMidInfoRVO.getPayId());
                }else {
                    kcpPayPreTransRegSVO.setOrderID(tempOrderSaveSVO.getOrdId());
                }
                kcpPayPreTransRegSVO.setPaymentMethod(changePayMnsCtlId(pgMidInfoSVO.getPayMnsCtlId()));
                kcpPayPreTransRegSVO.setRetUrl(stKcpPayMcReturnUrl);
                kcpPayPreTransRegSVO.setEscrow("N");
                kcpPayPreTransRegSVO.setResponseType("TEXT");
                LOG.debug("## TEST : {}", kcpPayPreTransRegSVO.toString());
                kcpPayPreTransRegRVO = kcpPayService.preTransReg(kcpPayPreTransRegSVO);

                pgMidInfoRVO.setAuthUrl(kcpPayPreTransRegRVO.getPayUrl());
                pgMidInfoRVO.setApproval(kcpPayPreTransRegRVO.getApproval());
                pgMidInfoRVO.setPaymentMethod(kcpPayPreTransRegSVO.getPaymentMethod());
                pgMidInfoRVO.setPayModuleType(kcpPayModuleType);

                int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
                pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyyMMdd"));
            }
/*

                KcpPayConfigRVO kcpPayConfigRVO = new KcpPayConfigRVO();
                //공통
                kcpPayConfigRVO.setPayMethod(kcpPayConfigSVO.getPayMethod());
                kcpPayConfigRVO.setKcpPaySiteCd(kcpPaySiteCd);
                kcpPayConfigRVO.setKcpPaySiteName(kcpPaySiteName);
                kcpPayConfigRVO.setKcpPayModuleType(kcpPayModuleType);
                kcpPayConfigRVO.setOrdrIdxx("Moid_" + ediDate);
                kcpPayConfigRVO.setKcpPayReturnUrl(kcpPayReturnUrl);

*/

            /**  SMILEPAY */
        } else if (PgConstants.PAY_PG_SMILEPAY.equals(pgCoId)) {
        	if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                //ReturnUrl
                switch (pgMidInfoSVO.getPayMnsCtlId()) {
                    case PgConstants.PAY_MNS_CTL_ID_BANK:
                        pgMidInfoRVO.setReturnUrl(stSmilePaySocketReturnUrlBank);
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                        pgMidInfoRVO.setReturnUrl(stSmilePaySocketReturnUrlCellphone);
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_VBANK:
                        pgMidInfoRVO.setReturnUrl(stSmilePaySocketReturnUrlVbank);
                        break;
                    default:
                        pgMidInfoRVO.setReturnUrl(stSmilePaySocketReturnUrlCard);
                        break;
                }
                pgMidInfoRVO.setAuthUrl(smilePayAuthUrl);
            } else {
                //ReturnUrl
                switch (pgMidInfoSVO.getPayMnsCtlId()) {
                    case PgConstants.PAY_MNS_CTL_ID_BANK:
                        pgMidInfoRVO.setReturnUrl(stSmilePayMcSocketReturnUrlBank);
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                        pgMidInfoRVO.setReturnUrl(stSmilePayMcSocketReturnUrlCellphone);
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_VBANK:
                        pgMidInfoRVO.setReturnUrl(stSmilePayMcSocketReturnUrlVbank);
                        break;
                    default:
                        pgMidInfoRVO.setReturnUrl(stSmilePayMcSocketReturnUrlCard);
                        break;
                }
                
                // 페이북인경우 상용으로 호출되도록 수정(STAGE) 
                String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
                if (activeProfile.contentEquals("stage") && StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())) {
                	pgMidInfoRVO.setAuthUrl("https://smpay.smilepay.co.kr/pay/interfaceURL");
                } else {
                	pgMidInfoRVO.setAuthUrl(smilePayMcAuthUrl);
                }
                
                pgMidInfoRVO.setAppUrl(getAppSchemeURL(pgCoId, pgMidInfoRVO.getReturnUrl(), tempOrderSaveSVO));
                
                if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
                	pgMidInfoRVO.setCloseUrl(smilepayChangeMcCloseUrl + "?orderId=" + tempOrderSaveSVO.getOrdId());
                } else {
                	if (StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())) {
                		if (CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType())) {
                			pgMidInfoRVO.setCloseUrl(smilePayMcAllianceCloseUrl + "?deviceInfo=" + DeviceUtil.isAPP(CommonUtil.getHttpServletRequest()));
                		} else {
                			pgMidInfoRVO.setCloseUrl(smilePayMcAllianceCloseUrl + "?tmpOrdSeq=" + tempOrderSaveSVO.getTmpOrdSeq() + "&deviceInfo=" + DeviceUtil.isAPP(CommonUtil.getHttpServletRequest()));
                		}
                	} else {
                		pgMidInfoRVO.setCloseUrl(smilePayMcCloseUrl + "?tmpOrdSeq=" + tempOrderSaveSVO.getTmpOrdSeq() + "&deviceInfo=" + DeviceUtil.isAPP(CommonUtil.getHttpServletRequest()));
                	}
                }
            }
        	
        	// 결제변경 
        	if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        		// 무통장입금 입금기한 설정(+3)
            	StringBuilder expDateBuild = new StringBuilder();
                expDateBuild.append(LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                pgMidInfoRVO.setVbankExpDate(expDateBuild.toString());
                
                //주문시에는 화면에 있는 최종결제금액을 pg로 연동해서 내려줄 필요없었지만, 결제변경인경우는 최종결제금액 내려줌 
                pgMidInfoRVO.setTotalPayAmount(tempOrderSaveSVO.getRlTotalOrdAmt());
                pgMidInfoRVO.setGoodsName(tempOrderSaveSVO.getDlgPrdNm());
                
                // returnUrl에 주문번호 전달
                pgMidInfoRVO.setReturnUrl(pgMidInfoRVO.getReturnUrl() + "?ordId=" + tempOrderSaveSVO.getOrdId());
            } else {
        		// 무통장입금 입금기한 설정
                int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
                pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyyMMdd"));
                
                // returnUrl에 임시번호 전달
                pgMidInfoRVO.setReturnUrl(pgMidInfoRVO.getReturnUrl() + "?tmpOrdSeq=" + tempOrderSaveSVO.getTmpOrdSeq());
        	}
        	
            String ediDate = DateUtil.getToday("yyyyMMddHHmmss");
            pgMidInfoRVO.setEdiDate(ediDate);
            pgMidInfoRVO.setEncryptData(new String(Base64.encodeBase64(DigestUtils.md5Hex(ediDate + pgMidInfoRVO.getMid() + tempOrderSaveSVO.getRlTotalOrdAmt() + pgMidInfoRVO.getShopKey()).getBytes())));
        } else if (PgConstants.PAY_PG_NAVERPAY.equals(pgCoId)) { //네이버페이
            String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));

            LOG.info(">>>>activProfile>>>:{}", activeProfile);
            String mode = "production";
            if (activeProfile.contentEquals("local") || activeProfile.contentEquals("dev") || activeProfile.contentEquals("tb") || activeProfile.contentEquals("stage") || activeProfile.contentEquals("stage2")) {
                mode = "development";
            }

            List<NaverPayProductItemsSVO> productItems = new ArrayList<>();
            int sameTotalQty = 0;

            /**
             * 복수배송지시 배송지별 모든 상품이 셋팅 되기 때문에 상품이 중복되 수량이 맞지 않아 아래에서 exception 에러.
             * 중복 상품이 문제기 때문에 첫 배송지에서만 가져와서 셋팅하여 중복 해결
             *
             */
            //for(TempOrderDeliverySVO tempOrderDeliverySVO : tempOrderSaveSVO.getDeliveryList()) {
            for (TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderSaveSVO.getDeliveryList().get(0).getNaverpaySameProductList()) {
                //for(TempOrderDeliveryPrdSVO tempOrderDeliveryPrdSVO : tempOrderDeliverySVO.getNaverpaySameProductList()) {
                sameTotalQty += tempOrderDeliveryPrdSVO.getOrdQty();
                NaverPayProductCategoryRVO ct = naverPayService.getNaverPayPrdCatetory(tempOrderDeliveryPrdSVO.getPrdLclsId(), tempOrderDeliveryPrdSVO.getPrdMclsId(), tempOrderDeliveryPrdSVO.getPrdSclsId(), tempOrderDeliveryPrdSVO.getPrdDclsId());

                NaverPayProductItemsSVO item = new NaverPayProductItemsSVO();
                item.setCategoryType(ct.getCategoryType());
                item.setCategoryId(ct.getCategoryId());
                item.setUid(tempOrderDeliveryPrdSVO.getPrdId()); //상품코드
                item.setName(tempOrderDeliveryPrdSVO.getPrdNm());
                item.setCount(tempOrderDeliveryPrdSVO.getOrdQty());
                productItems.add(item);
            }
            //}

            int productSize = orderPayMapper.selectNaverPayOrderCnt(tempOrderSaveSVO.getTmpOrdSeq());

            // 클라이언트에서 입력한 수량과 서버에서 조회한 수량이 일치하는지 확인 - 네이버페이 검수
            if ((productSize != sameTotalQty) || (productSize != tempOrderSaveSVO.getTotalOrdQty())) {
                LOG.error("네이버페이 인증 요청 오류(상품수량오류) - 클라이언트에서 입력한 수량1 : {}, 클라이언트에서 입력한 수량1 : {}, 서버에서 조회한 수량:{}", sameTotalQty, tempOrderSaveSVO.getTotalOrdQty(), productSize);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제가 실패되었습니다.\n 수량오류입니다.");
            }

            // 과세/면세 금액 처리
            BigDecimal taxScopeAmount = BigDecimal.valueOf(0); // 과세대상금액
            BigDecimal taxExScopeAmount = BigDecimal.valueOf(0); // 면세대상 액
            int taxCount = 0;
            int taxExCount = 0;
            int ordQty = 0;

            List<OrderDeliverySVO> orderDeliveryList = orderPayMapper.selectOrderDeliveryList(tempOrderSaveSVO.getTmpOrdSeq());

            for (OrderDeliverySVO delivery : orderDeliveryList) {
                delivery.setOrderProductList(orderPayService.changeRowData(delivery.getOrderProductList()));

                if (delivery.getOrderProductList() != null && delivery.getOrderProductList().size() > 0) {
                    for (OrderProductSVO product : delivery.getOrderProductList()) {
                        if (!"Y".equals(product.getGfYn())) {
                            product.setOrdAmt(product.getSlPc().multiply(BigDecimal.valueOf(product.getOrdQty())));//주문금액
                            BigDecimal dsnAmt = BigDecimal.valueOf(0); // 할인금액
                            BigDecimal couponAmt = BigDecimal.valueOf(0); //쿠폰 할인금액
                            if (product.getOrderDiscountList() != null && product.getOrderDiscountList().size() > 0) {
                                List<OrderDiscountSVO> removeCouponList = new ArrayList<OrderDiscountSVO>();
                                for (OrderDiscountSVO discount : product.getOrderDiscountList()) {
                                    // 적립금 부여는 할인금액에서 제외한다.
                                    if (!CodeConstants.OFR_CLS_CLSF_CD_20.equals(discount.getOfrClsClsfCd())) {
                                        if (CodeConstants.OFR_CLS_CLSF_CD_50.equals(discount.getOfrClsClsfCd())) {
                                            removeCouponList.add(discount);
                                            couponAmt = couponAmt.add(discount.getDsnAmt());
                                        } else {
                                            dsnAmt = dsnAmt.add(discount.getDsnAmt());
                                        }
                                    }
                                }

                                //적용된 쿠폰은 삭제한다.(쿠폰은 하나의 상품에만 적용됨.)
                                for (OrderDiscountSVO discount : removeCouponList) {
                                    product.getOrderDiscountList().remove(discount);
                                }
                            }

                            // 실 결제금액
                            product.setDsnAmt(dsnAmt);
                            product.setCouponAmt(couponAmt);

                            BigDecimal rlOrdAmt = product.getSlPc().subtract(dsnAmt).multiply(BigDecimal.valueOf(product.getOrdQty())).subtract(couponAmt);
                            product.setRlOrdAmt(rlOrdAmt);

                            LOG.info("주문번호:{}, 과세구분코드:{}, 상품코드:{}, 실결제금액:{}", tempOrderSaveSVO.getOrdId(), product.getTxtnClsfCd(), product.getDpPrdId(), rlOrdAmt.intValue());

                            // 과세/면세 대상금액
                            if ("1".equals(product.getTxtnClsfCd())) {
                                //taxScopeAmount = taxScopeAmount.add(rlOrdAmt);
                                taxCount += product.getOrdQty();
                            } else {
                                //taxExScopeAmount = taxExScopeAmount.add(rlOrdAmt);
                                taxExCount += product.getOrdQty();
                            }

                            ordQty += product.getOrdQty();

                        }
                    }
                }
            }


            // 면세상품이 속해있는지 체크
            LOG.info("네이버페이 과/면세 상품 조회 - 상품갯수 : {}, 과세 상품 갯수 :{}, 면세상품갯수:{}", ordQty, taxCount, taxExCount);
            if (ordQty != taxCount) {
                LOG.error("네이버페이 과/면세 상품 오류 - 상품갯수 : {}, 과세 상품 갯수 :{}, 면세상품갯수:{}", ordQty, taxCount, taxExCount);
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제가 실패되었습니다.\n 면세 상품 주문입니다.");
            }

            // 과세상품만 네이버페이 적용  (적립금,배송비 처리)
            // 네이버페이 과, 면세 금액을 따로 계산해야 하는데 현재 정책상 과세상품만 대상으로 결제 가능하여 해당 로직 불필요
            //taxScopeAmount = taxScopeAmount.subtract(tempOrderSaveSVO.getUsePssPnAmt()).add(tempOrderSaveSVO.getRlTotalDlvfAmt());
            taxScopeAmount = tempOrderSaveSVO.getRlTotalOrdAmt();

            //LOG.info("네이버페이 인증 요청 (과세대상/면세대상 금액) - 주문번호:{}, 배송비:{}, 적립금:{}, 과세대상금액 : {}, 면세대상금액:{}, 총결제금액{}", tempOrderSaveSVO.getOrdId(), tempOrderSaveSVO.getRlTotalDlvfAmt(),tempOrderSaveSVO.getUsePssPnAmt(), taxScopeAmount, taxExScopeAmount, tempOrderSaveSVO.getRlTotalOrdAmt());

//        	// 과세대상 + 면세대상 = 총결제금액 맞는지 확인
//            if (tempOrderSaveSVO.getRlTotalOrdAmt().compareTo(taxScopeAmount.add(taxExScopeAmount)) != 0 ) {
//            	LOG.error("네이버페이 인증 요청 오류 (과세대상/면세대상 금액 오류) - 과세대상금액 : {}, 면세대상금액:{}, 총배송비 :{}, 총결제금액{}", taxScopeAmount, taxExScopeAmount, tempOrderSaveSVO.getRlTotalDlvfAmt(), tempOrderSaveSVO.getRlTotalOrdAmt());
//            	throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제가 실패되었습니다.\n 결제금액 오류입니다.");
//            }

            pgMidInfoRVO.setMode(mode);
            pgMidInfoRVO.setClientId(naverPayClientId);
            pgMidInfoRVO.setMerchantPayKey(tempOrderSaveSVO.getOrdId());
            pgMidInfoRVO.setMerchantUserKey(tempOrderSaveSVO.getCstId());
            pgMidInfoRVO.setProductName(tempOrderSaveSVO.getDlgPrdNm());
            pgMidInfoRVO.setProductCount(tempOrderSaveSVO.getTotalOrdQty());
            pgMidInfoRVO.setTotalPayAmount(tempOrderSaveSVO.getRlTotalOrdAmt());
            pgMidInfoRVO.setTaxScopeAmount(taxScopeAmount);
            pgMidInfoRVO.setTaxExScopeAmount(taxExScopeAmount);
            pgMidInfoRVO.setUseNaverAppLogin(true);

            LOG.info(">>>>>>>>>>>>>>>>>EC/MC:{}" + pgMidInfoSVO.getSysTpCd());

            if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                pgMidInfoRVO.setReturnUrl(stNaverPayReturnUrl);
                pgMidInfoRVO.setOpenType("popup");
            } else {
                pgMidInfoRVO.setReturnUrl(stNaverPayMcReturnUrl);
                pgMidInfoRVO.setOpenType("page");
                pgMidInfoRVO.setAppUrl(getAppSchemeURL(pgCoId, stNaverPayMcReturnUrl, tempOrderSaveSVO)); // APP URL
            }

            pgMidInfoRVO.setProductItems(productItems);
        } else if (PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId)) { //이니시스 b2c  : 참조하는 이니시스 jar 파일 변경 됨

            //가상계좌
            int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
            pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyyMMdd"));

            if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                pgMidInfoRVO.setCloseUrl(inicisCloseUrl);
                pgMidInfoRVO.setReturnUrl(stInicisReturnUrl);
            } else {
                pgMidInfoRVO.setCloseUrl(inicisMcCloseUrl);

                //ReturnUrl : iniPayMcActionUrl 기존과 동일해서 우선 사용
                switch (pgMidInfoSVO.getPayMnsCtlId()) {
                    case PgConstants.PAY_MNS_CTL_ID_BANK:
                        pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "bank/");
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                        pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "mobile/");
                        break;
                    case PgConstants.PAY_MNS_CTL_ID_VBANK:
                        pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "vbank/");
                        break;
                    default:
                        pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "wcard/");
                        break;
                }
                pgMidInfoRVO.setReturnUrl(stInicisMcReturnUrl);
                pgMidInfoRVO.setNotiUrl(stInicisMcNotiUrl);
                pgMidInfoRVO.setAppUrl(getAppSchemeURL(pgCoId, stInicisMcReturnUrl, tempOrderSaveSVO)); // APP URL

            }

            String timestamp = SignatureUtil.getTimestamp();
            pgMidInfoRVO.setTimestamp(timestamp);

            Map<String, String> signParam = new HashMap<String, String>();
            if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                signParam.put("oid", pgMidInfoRVO.getPayId());
            }else {
                signParam.put("oid", tempOrderSaveSVO.getOrdId());
            }
            signParam.put("price", String.valueOf(tempOrderSaveSVO.getRlTotalOrdAmt()));
            signParam.put("timestamp", timestamp);
            try {
                pgMidInfoRVO.setSignature(SignatureUtil.makeSignature(signParam));// signature 대상: oid, price, timestamp (알파벳 순으로 정렬후 NVP 방식으로 나열해 hash)
            } catch(Exception e) {
                throw new RestException(e.getMessage());
            }

            signParam.put("signKey", pgMidInfoRVO.getSignKey());
            try {
                pgMidInfoRVO.setVerification(SignatureUtil.makeSignature(signParam));		// verification 대상 : oid, price, signkey, timestamp (알파벳 순으로 정렬후 NVP 방식으로 나열해 hash)
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        } else {//이니시스
        	if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
        			|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) { // 알파페이
        		pgMidInfoRVO.setAuthUrl(alphaPayActionUrl);

        		if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
        			pgMidInfoRVO.setReturnUrl(stAlphaPayReturnUrl + "?tmpOrdSeq=" + tempOrderSaveSVO.getTmpOrdSeq());
        		} else {
        			pgMidInfoRVO.setReturnUrl(stAlphaPayMcReturnUrl + "?tmpOrdSeq=" + tempOrderSaveSVO.getTmpOrdSeq());
        		}
        	} else {
        		//가상계좌
                int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
                pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyyMMdd"));

                if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
                    //ReturnUrl
                    pgMidInfoRVO.setAuthUrl(iniPayAuthUrl);
                    pgMidInfoRVO.setCloseUrl(iniPayCloseUrl);
                    pgMidInfoRVO.setReturnUrl(stIniPayReturnUrl);
                } else {
                    //ReturnUrl
                    switch (pgMidInfoSVO.getPayMnsCtlId()) {
                        case PgConstants.PAY_MNS_CTL_ID_KPAY:
                        case PgConstants.PAY_MNS_CTL_ID_BANK:
                            pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "bank/");
                            break;
                        case PgConstants.PAY_MNS_CTL_ID_CELLPHONE:
                            pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "mobile/");
                            break;
                        case PgConstants.PAY_MNS_CTL_ID_VBANK:
                            pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "vbank/");
                            break;
                        default:
                            pgMidInfoRVO.setAuthUrl(iniPayMcActionUrl+ "wcard/");
                            break;
                    }
                    pgMidInfoRVO.setReturnUrl(stIniPayMcReturnUrl);
                    pgMidInfoRVO.setNotiUrl(stIniPayMcNotiUrl);
                    pgMidInfoRVO.setAppUrl(getAppSchemeURL(pgCoId, stIniPayMcReturnUrl, tempOrderSaveSVO)); // APP URL
                }

                String timestamp = IniPayUtil.getTimestamp();
                pgMidInfoRVO.setTimestamp(timestamp);

                Map<String, String> signParam = new HashMap<String, String>();
                if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    signParam.put("oid", pgMidInfoRVO.getPayId());
                }else {
                    signParam.put("oid", tempOrderSaveSVO.getOrdId());
                }
                signParam.put("price", String.valueOf(tempOrderSaveSVO.getRlTotalOrdAmt()));
                signParam.put("timestamp", timestamp);
                pgMidInfoRVO.setSignature(IniPayUtil.makeSignature(signParam));
        	}

        }

        LOG.info("pgMidInfoRVO : {}", pgMidInfoRVO);
        LOG.info("============================= setPgParamSetting end =============================");
    }

    private String getAppSchemeURL(String pgCoId, String returnUrl, TempOrderSaveSVO tempOrderSaveSVO) {

        String ktMembersYn = tempOrderSaveSVO.getPgMidInfoSVO().getKtmembersYn() == null ? "N" : tempOrderSaveSVO.getPgMidInfoSVO().getKtmembersYn();

        HttpServletRequest request = CommonUtil.getHttpServletRequest();
        String userAgent = CommonUtil.nvl(request.getHeader("User-Agent"));
        String appScheme = "";

        if(CodeConstants.YN_Y.equals(ktMembersYn)) {
            appScheme =  "ktmembershipsns://";
        } else if(userAgent.matches(".*(kshopapp).*")) {
            appScheme = "kshop://";
        }else if (userAgent.matches("(?i).*(giftshow|giftishow).*")) {
            appScheme = "giftishow://";
        }else if(CodeConstants.PG_CO_ID_INICIS.equals(pgCoId) && userAgent.indexOf("KAKAOTALK") > 0) {
            appScheme = "kakaotalk://";
        }else if(CodeConstants.PG_CO_ID_INICIS.equals(pgCoId) && userAgent.indexOf("NAVER") > 0) {
            appScheme = "naversearchapp://";
        }else if(CodeConstants.PG_CO_ID_INICIS.equals(pgCoId) && userAgent.indexOf("DaumApps") > 0) {
            appScheme = "daumapps://open";
        }else if(CodeConstants.PG_CO_ID_INICIS.equals(pgCoId) && (userAgent.indexOf("CriOS") > 0 || userAgent.indexOf("Chrome") > 0)) {
            appScheme = "googlechromes://";
        }else if(PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId) && userAgent.indexOf("KAKAOTALK") > 0) {
            appScheme = "kakaotalk://";
        }else if(PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId) && userAgent.indexOf("NAVER") > 0) {
            appScheme = "naversearchapp://";
        }else if(PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId) && userAgent.indexOf("DaumApps") > 0) {
            appScheme = "daumapps://open";
        }else if(PgConstants.PAY_PG_NEW_INICIS_AP.equals(pgCoId) && (userAgent.indexOf("CriOS") > 0 || userAgent.indexOf("Chrome") > 0)) {
            appScheme = "googlechromes://";
        }else if(CodeConstants.PG_CO_ID_SMARTRO.equals(pgCoId) && userAgent.indexOf("KAKAOTALK") > 0) {
            appScheme = "kakaotalk://"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_SMARTRO.equals(pgCoId) && userAgent.indexOf("NAVER") > 0) {
            appScheme = "naversearchapp://"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_SMARTRO.equals(pgCoId) && userAgent.indexOf("DaumApps") > 0) {
            appScheme = "daumapps://open"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_SMARTRO.equals(pgCoId) && (userAgent.indexOf("CriOS") > 0 || userAgent.indexOf("Chrome") > 0)) {
        	// KSHOPSR-10080 모바일 크롬 웹 스마트로 실시간계좌이체 수정 
            //appScheme = "googlechromes://"+returnUrl;
        	appScheme = "";
        }else if(CodeConstants.PG_CO_ID_KCP.equals(pgCoId) && userAgent.indexOf("KAKAOTALK") > 0) {
            appScheme = "kakaotalk://"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_KCP.equals(pgCoId) && userAgent.indexOf("NAVER") > 0) {
            appScheme = "naversearchapp://"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_KCP.equals(pgCoId) && userAgent.indexOf("DaumApps") > 0) {
            appScheme = "daumapps://open"+returnUrl;
        }else if(CodeConstants.PG_CO_ID_KCP.equals(pgCoId) && (userAgent.indexOf("CriOS") > 0 || userAgent.indexOf("Chrome") > 0)) {
            appScheme = "googlechromes://"+returnUrl;
        }
        LOG.info("## getAppSchemeURL : {} {}, {}, {}", tempOrderSaveSVO.getOrdId(), pgCoId, userAgent, appScheme);

        return appScheme;
    }
}
