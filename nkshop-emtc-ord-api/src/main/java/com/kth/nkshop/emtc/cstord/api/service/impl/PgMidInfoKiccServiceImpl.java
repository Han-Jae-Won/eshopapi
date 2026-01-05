package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayService;
import com.kth.nkshop.emtc.cstord.api.service.PgMidInfoKiccService;
import com.kth.nkshop.emtc.cstord.api.service.TossPayService;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCommonCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PgMidInfoKiccServiceImpl implements PgMidInfoKiccService {
    @Autowired
    private TempOrderMapper tempOrderMapper;
    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;
    @Autowired
    protected OrderPayMapper orderPayMapper;
    @Autowired
    protected OrderMapper orderMapper;
    @Autowired
    protected KiccPayService kiccPayService;
    @Autowired
    protected TossPayService tossPayService;
    @Autowired
    protected OrderPayGeneralServiceImpl orderPayService;
    @Value("${kicc.ec.auth.returnUrl}")
    private String kiccEcAuthReturnUrl;
    @Value("${kicc.mc.auth.returnUrl}")
    private String kiccMcAuthReturnUrl;
    @Value("${kicc.ec.exchange.returnUrl}")
    private String kiccEcExchangeReturnUrl;
    @Value("${kicc.mc.exchange.returnUrl}")
    private String kiccMcExchangeReturnUrl;
    @Value("${kicc.ec.payChange.returnUrl}")
    private String kiccEcPayChangeReturnUrl;
    @Value("${kicc.mc.payChange.returnUrl}")
    private String kiccMcPayChangeReturnUrl;
    @Value("${kicc.kakao.mid}")
    private String kiccKakaoMid;
    @Value("${kicc.samsung.mid}")
    private String kiccSamsungMid;
    @Value("${kicc.payco.mid}")
    private String kiccPaycoMid;
    @Value("${kicc.vbank.mid}")
    private String kiccVbankMid;
    @Value("${kicc.bank.mid}")
    private String kiccBankMid;
    @Value("${kicc.phone.mid}")
    private String kiccPhoneMid;
    @Value("${kicc.authUrl}")
    private String kiccAuthUrl;
    @Value("${kicc.mc.authUrl}")
    private String kiccMcAuthUrl;

    //KICC giftishow mid
    @Value("${kicc.ec.giftishow.bank.mid}")
    private String kiccEcGiftishowBankMid;
    @Value("${kicc.ec.giftishow.samsung.mid}")
    private String kiccEcGiftishowSamsungMid;
    @Value("${kicc.ec.giftishow.kakao.mid}")
    private String kiccEcGiftishowKakaoMid;
    @Value("${kicc.ec.giftishow.payco.mid}")
    private String kiccEcGiftishowPaycoMid;

    @Value("${kicc.mc.giftishow.bank.mid}")
    private String kiccMcGiftishowBankMid;
    @Value("${kicc.mc.giftishow.samsung.mid}")
    private String kiccMcGiftishowSamsungMid;
    @Value("${kicc.mc.giftishow.kakao.mid}")
    private String kiccMcGiftishowKakaoMid;
    @Value("${kicc.mc.giftishow.payco.mid}")
    private String kiccMcGiftishowPaycoMid;

    private static final Logger LOG = LoggerFactory.getLogger(PgMidInfoServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.PgMidInfoServiceImpl");

    /**
     * 카드 및 통합결제 제외 KICC
     */
    @Override
    public PgMidInfoRVO getPgMidInfo4Kicc(PgMidInfoSVO pgMidInfoSVO, TempOrderSaveSVO tempOrderSaveSVO) throws UnsupportedEncodingException, NoSuchAlgorithmException, RestException {
        // 상품명 가져오기
        String goodsName =this.getGoodsName(tempOrderSaveSVO);
        String authUrl=null;
        String returnUrl = null;
        PgMidInfoRVO pgMidInfoRVO = new PgMidInfoRVO();
        //EC
        if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
            if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //실시간 계좌이체
                authUrl = kiccAuthUrl + "webpay/acnt/DirectAcntCertReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_BANK_TYPE);
                pgMidInfoRVO.setMid(kiccBankMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccEcGiftishowBankMid);
                }

            } else if(PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //삼성페이 결제
                authUrl = kiccAuthUrl + "webpay/smpay/v2/DirectSmpCertReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_SAM_TYPE);
                pgMidInfoRVO.setMid(kiccSamsungMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccEcGiftishowSamsungMid);
                }
            } else if(PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //카카오 결제
                authUrl = kiccAuthUrl + "ep8/spay/kko/DirectKakaoPayReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_KAKA_TYPE);
                pgMidInfoRVO.setMid(kiccKakaoMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccEcGiftishowKakaoMid);
                }
            } else if (PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //페이코
                authUrl = kiccAuthUrl + "webpay/spay/payco/DirectPaycoReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_PAYCO_TYPE);
                pgMidInfoRVO.setMid(kiccPaycoMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccEcGiftishowPaycoMid);
                }
            }else return null;
        } else {
            //MC
            if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //실시간 계좌이체
                authUrl = kiccMcAuthUrl + "ep8/acnt/DirectAcntCertReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_BANK_TYPE);
                pgMidInfoRVO.setMid(kiccBankMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccMcGiftishowBankMid);
                }
            } else if(PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //삼성페이 결제
                authUrl = kiccMcAuthUrl + "ep8/spay/smp/v2/DirectSmpCertReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_SAM_TYPE);
                pgMidInfoRVO.setMid(kiccSamsungMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccMcGiftishowSamsungMid);
                }
            } else if(PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //카카오 결제
                authUrl = kiccMcAuthUrl + "ep8/spay/kko/DirectKakaoPayReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_KAKA_TYPE);
                pgMidInfoRVO.setMid(kiccKakaoMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccMcGiftishowKakaoMid);
                }
            } else if (PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                //페이코
                authUrl = kiccMcAuthUrl + "ep8/spay/payco/DirectPaycoReqAction.do";
                returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_PAYCO_TYPE);
                pgMidInfoRVO.setMid(kiccPaycoMid);
                //기프티쇼 주문서일경우 mid 바꿔준다.
                if(CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderSaveSVO.getOrderType())) {
                    pgMidInfoRVO.setMid(kiccMcGiftishowPaycoMid);
                }
            }else return null;
        }
        URLEncoder.encode(authUrl, String.valueOf(StandardCharsets.UTF_8));
        URLEncoder.encode(returnUrl, String.valueOf(StandardCharsets.UTF_8));
        pgMidInfoRVO.setReturnUrl(returnUrl);
        pgMidInfoRVO.setAuthUrl(authUrl);
        this.commonKiccSetVoProcess(pgMidInfoRVO,goodsName,tempOrderSaveSVO);
        return pgMidInfoRVO;
    }

    /**
     * KICC 통합결제 Process 가상계좌/휴대폰
     */
    @Override
    public PgMidInfoRVO getPgMidInfo4KiccComPay(PgMidInfoSVO pgMidInfoSVO,PgMidInfoRVO pgMidInfoRVO,TempOrderSaveSVO  tempOrderSaveSVO) throws RestException, UnsupportedEncodingException {
        // 상품명 가져오기
        String goodsName =this.getGoodsName(tempOrderSaveSVO);

        KiccCommonRegTransSVO kiccCommonRegTransSVO = new KiccCommonRegTransSVO();
        if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            kiccCommonRegTransSVO.setMallId(kiccVbankMid);
            kiccCommonRegTransSVO.setPayMethodTypeCode(KiccConstants.PAY_METHOD_TYPE_VBANK);
            kiccCommonRegTransSVO.setShopOrderNo(pgMidInfoRVO.getPayId()); // 가상계좌는 payId가 상점주문번호
        } else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            kiccCommonRegTransSVO.setMallId(kiccPhoneMid);
            kiccCommonRegTransSVO.setPayMethodTypeCode(KiccConstants.PAY_METHOD_TYPE_PHONE);
            kiccCommonRegTransSVO.setShopOrderNo(tempOrderSaveSVO.getOrdId()); // 상점주문번호
        }
        kiccCommonRegTransSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        kiccCommonRegTransSVO.setClientTypeCode("00"); //통합결제창 전용
        kiccCommonRegTransSVO.setAmount(tempOrderSaveSVO.getRlTotalOrdAmt().longValue()); //결제총금액

        StringBuilder returnUrlBuilder = new StringBuilder();
        /* pc mobile 에 따라 다르게 처리 */
        if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
        	if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        		if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccEcPayChangeReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_VITUAL_TYPE);
                    returnUrlBuilder.append("?orgOrderId=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getOrdId());
                } 
        	} else {
        		if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccEcAuthReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_VITUAL_TYPE);
                    returnUrlBuilder.append("?tmpOrdSeq=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getTmpOrdSeq());
                    returnUrlBuilder.append("&orgOrderId=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getOrdId());
                } else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccEcAuthReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_CELLPH_TYPE);
                    returnUrlBuilder.append("?tmpOrdSeq=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getTmpOrdSeq());
                }
        	}
            
            kiccCommonRegTransSVO.setDeviceTypeCode(KiccConstants.DEVICE_TYPE_PC);
        } else {
        	if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        		if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccMcPayChangeReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_VITUAL_TYPE);
                    returnUrlBuilder.append("?orgOrderId=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getOrdId());
                } 
        	} else {
        		if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccMcAuthReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_VITUAL_TYPE);
                    returnUrlBuilder.append("?tmpOrdSeq=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getTmpOrdSeq());
                    returnUrlBuilder.append("&orgOrderId=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getOrdId());
                } else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pgMidInfoSVO.getPayMnsCtlId())) {
                    returnUrlBuilder.append(kiccMcAuthReturnUrl);
                    returnUrlBuilder.append(KiccConstants.PAY_PG_KICC_CELLPH_TYPE);
                    returnUrlBuilder.append("?tmpOrdSeq=");
                    returnUrlBuilder.append(tempOrderSaveSVO.getTmpOrdSeq());
                }
        	}
            
            kiccCommonRegTransSVO.setDeviceTypeCode(KiccConstants.DEVICE_TYPE_MOBILE);
            kiccCommonRegTransSVO.setAppScheme("kshop://");
        }
        String returnUrl = returnUrlBuilder.toString();

        URLEncoder.encode(returnUrl, String.valueOf(StandardCharsets.UTF_8));
        kiccCommonRegTransSVO.setReturnUrl(returnUrl);

        OrderInfoSVO orderInfo = new OrderInfoSVO();
        orderInfo.setGoodsName(goodsName); // 제품명 사이즈 제한
        
    	String cstWebId = StringUtils.isEmpty(tempOrderSaveSVO.getCstWebId())?"":tempOrderSaveSVO.getCstWebId();
        if(cstWebId.length() >20) cstWebId = cstWebId.substring(0,20);
        CustomerInfoSVO customerInfoSVO= new CustomerInfoSVO();
        customerInfoSVO.setCustomerContactNo(tempOrderSaveSVO.getNonCstPhoneNo());
        customerInfoSVO.setCustomerName(tempOrderSaveSVO.getNonCstNm());
        customerInfoSVO.setCustomerId(cstWebId);
        customerInfoSVO.setCustomerMail(tempOrderSaveSVO.getNonCstEmail());
        orderInfo.setCustomerInfo(customerInfoSVO);
        
        kiccCommonRegTransSVO.setOrderInfo(orderInfo);

        String authUrl = ""; // 거래 등록 후 return 받은 authUrl
        if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            PayMethodInfoSVO payMethodInfo = new PayMethodInfoSVO();
            VirtualAccountMethodInfoSVO virtualAccountMethodInfo = new VirtualAccountMethodInfoSVO();
            
            int VbankExpDate = 0;
            if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
            	// 무통장입금 입금기한 설정(+3)
            	VbankExpDate = 3;
            	
            	//주문시에는 화면에 있는 최종결제금액을 pg로 연동해서 내려줄 필요없었지만, 결제변경인경우는 최종결제금액 내려줌 
                pgMidInfoRVO.setTotalPayAmount(tempOrderSaveSVO.getRlTotalOrdAmt());
            } else {
            	// 가상계좌
                VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
            }
            virtualAccountMethodInfo.setExpiryDate(LocalDateTime.now().plusDays(VbankExpDate).format(DateTimeFormatter.ofPattern("yyyyMMdd")));
            virtualAccountMethodInfo.setExpiryTime("235959");
            payMethodInfo.setVirtualAccountMethodInfo(virtualAccountMethodInfo);
            kiccCommonRegTransSVO.setPayMethodInfo(payMethodInfo);

            KiccCommonCertEcRVO kiccCommonCertEcRVO = kiccPayService.commonRegResultTrans(kiccCommonRegTransSVO);

            pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyyMMdd"));
            authUrl = kiccCommonCertEcRVO.getAuthPageUrl();
            pgMidInfoRVO.setMid(kiccVbankMid);
        } else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            KiccCommonCertEcRVO kiccCommonCertEcRVO = kiccPayService.commonRegResultTrans(kiccCommonRegTransSVO);
            authUrl = kiccCommonCertEcRVO.getAuthPageUrl();
            URLEncoder.encode(authUrl, String.valueOf(StandardCharsets.UTF_8));
            pgMidInfoRVO.setMid(kiccPhoneMid);
        }
        pgMidInfoRVO.setAuthUrl(authUrl);
        this.commonKiccSetVoProcess(pgMidInfoRVO,goodsName,tempOrderSaveSVO);
        return pgMidInfoRVO;
    }

    /**
     * KICC 카드결제 Process
     */
    @Override
    public PgMidInfoRVO getPgMidInfo4KiccCardPay(PgMidInfoSVO pgMidInfoSVO,PgMidInfoRVO pgMidInfoRVO,TempOrderSaveSVO  tempOrderSaveSVO) throws  UnsupportedEncodingException {
        // 상품명 가져오기
        String goodsName =this.getGoodsName(tempOrderSaveSVO);
        String authUrl ;
        String returnUrl ;
        if (PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
            //EC 카드
            authUrl = kiccAuthUrl + "webpay/card/DirectCardCertReqAction.do";
            returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_CARD_TYPE);
        } else {
            //MC 카드
        	// 페이북인경우 상용으로 호출 (stage)
        	String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
            if (activeProfile.contentEquals("stage") && StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())) {
            	authUrl = "https://sp.easypay.co.kr/ep8/card/DirectCardCertReqAction.do";
        	} else {
        		authUrl = kiccMcAuthUrl + "ep8/card/DirectCardCertReqAction.do";
        	}
            returnUrl = getReturnUrl(tempOrderSaveSVO, pgMidInfoSVO.getSysTpCd(), KiccConstants.PAY_PG_KICC_CARD_TYPE);
        }
        URLEncoder.encode(authUrl, String.valueOf(StandardCharsets.UTF_8));
        URLEncoder.encode(returnUrl, String.valueOf(StandardCharsets.UTF_8));
        pgMidInfoRVO.setReturnUrl(returnUrl);
        pgMidInfoRVO.setAuthUrl(authUrl);
        this.commonKiccSetVoProcess(pgMidInfoRVO,goodsName,tempOrderSaveSVO);
        return pgMidInfoRVO;
    }


    @Override
    public boolean isKiccCardMnsCtl(String mnsCtlId) {
        String[] kiccMnsCtlIdList = {
                 PgConstants.PAY_MNS_CTL_ID_CARD
        };
        if(Arrays.asList(kiccMnsCtlIdList).contains(mnsCtlId)) return true;
        return false;
    }
    @Override
    public boolean isKiccComMnsCtl(String mnsCtlId) {
        String[] kiccMnsCtlIdList = {
                 PgConstants.PAY_MNS_CTL_ID_VBANK
                , PgConstants.PAY_MNS_CTL_ID_CELLPHONE
        };
        if(Arrays.asList(kiccMnsCtlIdList).contains(mnsCtlId)) return true;
        return false;
    }
    @Override
    public boolean isKiccNormalMnsCtl(String mnsCtlId) {
        String[] kiccMnsCtlIdList = {
                 PgConstants.PAY_MNS_CTL_ID_BANK
                , PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK
                , PgConstants.PAY_MNS_CTL_ID_PAYCO
                , PgConstants.PAY_MNS_CTL_ID_SAMSUNG
                , PgConstants.PAY_MNS_CTL_ID_KAKAO
                , PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK
        };
        if(Arrays.asList(kiccMnsCtlIdList).contains(mnsCtlId)) return true;
        return false;
    }
    /**
     * KICC PgMidInfo 공통적인 Set Process
     */
    private void commonKiccSetVoProcess(PgMidInfoRVO pgMidInfoRVO,String goodsName,TempOrderSaveSVO tempOrderSaveSVO) throws UnsupportedEncodingException {
        String pgCoId = PgConstants.PAY_PG_KICC;
        pgMidInfoRVO.setPgCoId(pgCoId);
        pgMidInfoRVO.setGoodsName(goodsName);
        if(StringUtils.isNotEmpty(goodsName)) pgMidInfoRVO.setGoodsName(URLEncoder.encode(goodsName,"UTF-8"));
        pgMidInfoRVO.setGoodsPrice(tempOrderSaveSVO.getRlTotalOrdAmt().toString());
        pgMidInfoRVO.setProductName(tempOrderSaveSVO.getDlgPrdNm());
        pgMidInfoRVO.setProductCount(tempOrderSaveSVO.getTotalOrdQty());
        pgMidInfoRVO.setTotalPayAmount(tempOrderSaveSVO.getRlTotalOrdAmt());
        String inttMms = "00";
        if(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms()>0) {
            if(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms() < 10) {
                inttMms = "0" + String.valueOf(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms());
            } else {
                inttMms = String.valueOf(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms());
            }
        }
        pgMidInfoRVO.setCardQuota(inttMms); //할부
        pgMidInfoRVO.setCardInterest(tempOrderSaveSVO.getPgMidInfoSVO().getIntfYn()); // 무이자 여부
    }

    /**
     * 상품의 이름을 가져오고 KICC 맞춰서 재조정 로직
     */
    private String getGoodsName(TempOrderSaveSVO tempOrderSaveSVO){
        // 상품명 가져오기
        OrderSheetSVO sheetSVO = new OrderSheetSVO();
        BeanUtils.copyProperties(tempOrderSaveSVO,sheetSVO);
        List<OrderSheetProductRVO> orderSheetProductList = tempOrderMapper.selectTempOrderList(sheetSVO);
        //결제용 상품이름
        // 교환의 경우 상품이름 없음 예외처리
        String goodsName =tempOrderSaveSVO.getDlgPrdNm();
        if(Objects.nonNull(orderSheetProductList)&&!orderSheetProductList.isEmpty()){
            OrderSheetProductRVO orderSheetProductRVO = orderSheetProductList.get(0);

            String payPrdNm = orderSheetProductRVO.getPrdNm();
            // KICC 상품명 Byte 크기 체크 및 넣기
            goodsName = this.getKiccPrdNm(StringUtil.unEscapeString(payPrdNm),orderSheetProductList.size());
        }
        return goodsName;
    }
    /* EC, MC  주문서타입 G(일반주문서), EX(교환)의 return url 설정 */
    private String getReturnUrl(TempOrderSaveSVO tempOrderSaveSVO, String systemType, String payType) {
        StringBuilder returnUrlBuilder = new StringBuilder();
        String orderSheetType = tempOrderSaveSVO.getOrderSheetType();
        String tmpOrdSeq = String.valueOf(tempOrderSaveSVO.getTmpOrdSeq());

        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(orderSheetType)) {
            /* 일반 주문 시 */
            if(PgConstants.PAY_SYS_TP_CD_EC.equals(systemType)) {
                returnUrlBuilder.append(kiccEcAuthReturnUrl);
            } else {
                returnUrlBuilder.append(kiccMcAuthReturnUrl);
            }
        } else if (CommonConstants.ORDER_SHEET_TYPE_EX.equals(orderSheetType)) {
            /* 교환 시 */
            if(PgConstants.PAY_SYS_TP_CD_EC.equals(systemType)) {
                returnUrlBuilder.append(kiccEcExchangeReturnUrl);
            } else {
                returnUrlBuilder.append(kiccMcExchangeReturnUrl);
            }
        }else{ // E-쿠폰
            if(PgConstants.PAY_SYS_TP_CD_EC.equals(systemType)) {
                returnUrlBuilder.append(kiccEcAuthReturnUrl);
            } else {
                returnUrlBuilder.append(kiccMcAuthReturnUrl);
            }
        }
        returnUrlBuilder.append(payType); // 결제타입
        returnUrlBuilder.append("?tmpOrdSeq="); // 임시주문서 seq
        returnUrlBuilder.append(tmpOrdSeq);

        return returnUrlBuilder.toString();
    }
    private  String getKiccPrdNm(String goodsName,int prdListSize){
        String as = "";
        int limitByte = 34;
        if(prdListSize > 1) limitByte=27;
        if(goodsName.getBytes().length >limitByte) {
            for( char c : goodsName.toCharArray()){
                as+=String.valueOf(c);
                if(as.getBytes().length>limitByte){
                    as = as.substring(0,as.length()-1);
                    break;
                }
            }
            as = as+"...";
        }
        if(prdListSize > 1) as = String.format("%s 외 %s",as,(prdListSize-1));
        if(StringUtils.isEmpty(as)) as = goodsName;
        return as;
    }
}
