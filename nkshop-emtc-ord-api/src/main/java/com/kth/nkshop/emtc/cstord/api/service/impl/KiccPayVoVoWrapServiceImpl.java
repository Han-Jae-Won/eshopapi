package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayVoWrapService;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.approve.KiccCommonAprvTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.*;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

@Service
public class KiccPayVoVoWrapServiceImpl implements KiccPayVoWrapService {
    @Autowired
    protected Aes256Cipher aes256Cipher;
    @Autowired
    private TempOrderMapper tempOrderMapper;
    @Value("${kicc.samsung.mid}")
    private String kiccSamsungMid;
    @Value("${kicc.vbank.mid}")
    private String kiccVBankMid;
    @Value("${kicc.kakao.mid}")
    private String kiccKakaoMid;
    @Value("${kicc.payco.mid}")
    private String kiccPaycoMid;
    @Value("${kicc.phone.mid}")
    private String kiccPhoneMid;
    @Value("${kicc.bank.mid}")
    private String kiccBankMid;

    private static final Logger LOG = LoggerFactory.getLogger(KiccPayVoVoWrapServiceImpl.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public KiccCardTransSVO objectToCardTransSVO(Object param) throws RestException {
        KiccCardEcCertRVO kiccCardEcCertRVO = objectMapper.convertValue(param, KiccCardEcCertRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccCardEcCertRVO.getEpOrderNo());

        KiccCardTransSVO kiccCardTransSVO = new KiccCardTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectCardInfoSVO directCardInfoSVO = new DirectCardInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccCardTransSVO);
        kiccCardTransSVO.setCstIfyVal(kiccCardEcCertRVO.getCstIfyVal());
        kiccCardTransSVO.setCstId(kiccCardEcCertRVO.getCstId());
        kiccCardTransSVO.setInstprId(kiccCardEcCertRVO.getInstprId());
        kiccCardTransSVO.setMdfprId(kiccCardEcCertRVO.getMdfprId());

        directCommonInfoSVO.setMallId(kiccCardTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccCardEcCertRVO.getEpCardAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccCardEcCertRVO.getEpCno());
        directCommonInfoSVO.setClientVersion(kiccCardEcCertRVO.getEpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCardTransSVO.getOrdId());
        directOrderInfoSVO.setShopOrderNo(kiccCardTransSVO.getOrdId());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccCardEcCertRVO.getEpCardAmt()));
        directOrderInfoSVO.setCustomerName(kiccCardEcCertRVO.getCstNm());
        directOrderInfoSVO.setCustomerMail(kiccCardEcCertRVO.getCstEmail());
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccCardEcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directCardInfoSVO.setCardTxtype("20"); //처리종류 - 20:승인
        directCardInfoSVO.setReqType(kiccCardEcCertRVO.getEpReqType());
        // 국민카드인경우 certType=1로 셋팅(kmotion인경우 필수값임)
        if("016".equals(kiccCardEcCertRVO.getEpCardCd())) {
            directCardInfoSVO.setCertType("1");
        }
        directCardInfoSVO.setCardAmount(kiccCardEcCertRVO.getEpCardAmt());
        directCardInfoSVO.setCardCd(kiccCardEcCertRVO.getEpCardCd());
        directCardInfoSVO.setFreeInstallmentTypeCode(kiccCardEcCertRVO.getEpNoint());
        directCardInfoSVO.setInstallmentMonth(kiccCardEcCertRVO.getEpInstallPeriod());
        directCardInfoSVO.setCardNo(kiccCardEcCertRVO.getEpCardNo());
        directCardInfoSVO.setExpiryDate(kiccCardEcCertRVO.getEpExpireDate());
        directCardInfoSVO.setCavv(kiccCardEcCertRVO.getEpCavv());
        directCardInfoSVO.setXid(kiccCardEcCertRVO.getEpXid());
        directCardInfoSVO.setEci(kiccCardEcCertRVO.getEpEci());
        directCardInfoSVO.setRetSaveUsed(kiccCardEcCertRVO.getEpRetSaveUsed());
        directCardInfoSVO.setRetSaveKind(kiccCardEcCertRVO.getEpRetSaveKind());
        directCardInfoSVO.setSetCardPoint(kiccCardEcCertRVO.getEpPointUseyn());
        directCardInfoSVO.setKvpPgid(kiccCardEcCertRVO.getEpKvpPgid());
        directCardInfoSVO.setKvpCardcode(kiccCardEcCertRVO.getEpKvpCardcode());
        directCardInfoSVO.setKvpSessionkey(kiccCardEcCertRVO.getEpKvpSessionkey());
        directCardInfoSVO.setKvpEncdata(kiccCardEcCertRVO.getEpKvpEncdata());
        directCardInfoSVO.setKvpQuota(kiccCardEcCertRVO.getEpKvpQuota());
        directCardInfoSVO.setKvpNoint(kiccCardEcCertRVO.getEpKvpNoint());
        directCardInfoSVO.setKvpPaysetFlag(kiccCardEcCertRVO.getEpKvpPaysetFlag());
        directCardInfoSVO.setKvpUsingPoint(kiccCardEcCertRVO.getEpKvpUsingPoint());
        directCardInfoSVO.setKvpRetSaveUsed(kiccCardEcCertRVO.getEpRetSaveUsed());
        directCardInfoSVO.setKmotionUsed(kiccCardEcCertRVO.getEpKmotionUseyn());

        kiccCardTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccCardTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccCardTransSVO.setDirectCardInfo(directCardInfoSVO);
        kiccCardTransSVO.setPayId(kiccCardEcCertRVO.getEpOrderNo());
        kiccCardTransSVO.setMailStaticVO(kiccCardEcCertRVO.getMailStaticVO());
        kiccCardTransSVO.setCstEmail(kiccCardEcCertRVO.getCstEmail());
        kiccCardTransSVO.setCstNm(kiccCardEcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccCardTransSVO, directCommonInfoSVO.getAmount());
        
        return kiccCardTransSVO;
    }

    public KiccCardTransSVO objectToSamsungpayTransSVO(Object param) throws RestException {
        KiccSamPayEcCertRVO kiccSamPayEcCertRVO = objectMapper.convertValue(param, KiccSamPayEcCertRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccSamPayEcCertRVO.getEpOrderNo());
        KiccCardTransSVO kiccSamsungpayTransSVO = new KiccCardTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectCardInfoSVO directCardInfoSVO = new DirectCardInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccSamsungpayTransSVO);
        kiccSamsungpayTransSVO.setCstIfyVal(kiccSamPayEcCertRVO.getCstIfyVal());
        kiccSamsungpayTransSVO.setCstId(kiccSamPayEcCertRVO.getCstId());
        kiccSamsungpayTransSVO.setInstprId(kiccSamPayEcCertRVO.getInstprId());
        kiccSamsungpayTransSVO.setMdfprId(kiccSamPayEcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccSamsungMid);
        directCommonInfoSVO.setMallId(kiccSamsungpayTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccSamPayEcCertRVO.getEpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccSamPayEcCertRVO.getEpCno());
        directCommonInfoSVO.setClientVersion(kiccSamPayEcCertRVO.getEpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccSamPayEcCertRVO.getEpOrderNo());
        directCommonInfoSVO.setServiceGubun("SAM"); // 서비스구분 - 삼성페이
        directCommonInfoSVO.setCpCustKey(kiccSamPayEcCertRVO.getPayUserId());
        directCommonInfoSVO.setCpPayKey(kiccSamPayEcCertRVO.getPayMethodId());
        directCommonInfoSVO.setCpPayCd(kiccSamPayEcCertRVO.getIssuerCode());
        directOrderInfoSVO.setShopOrderNo(kiccSamPayEcCertRVO.getEpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccSamPayEcCertRVO.getEpProductAmt()));
        directOrderInfoSVO.setCustomerName(kiccSamPayEcCertRVO.getCstNm());
        directOrderInfoSVO.setCustomerMail(kiccSamPayEcCertRVO.getCstEmail());
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccSamPayEcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directCardInfoSVO.setCardTxtype("20");
        directCardInfoSVO.setReqType(kiccSamPayEcCertRVO.getEpReqType());
        directCardInfoSVO.setCertType(kiccSamPayEcCertRVO.getEpCertType());
        directCardInfoSVO.setCardAmount(kiccSamPayEcCertRVO.getEpProductAmt());
        if("A0".equals(kiccSamPayEcCertRVO.getMonInstallment())) {
            directCardInfoSVO.setInstallmentMonth(("00")); // 사용자가 선택한 할부 응답정보 00: 일시불
        } else {
            directCardInfoSVO.setInstallmentMonth(kiccSamPayEcCertRVO.getMonInstallment().substring(2));   // 할부개월
        }
        if("0".equals(kiccSamPayEcCertRVO.getEpReqType())) {
            // 0 : 국민카드 , 1: ISP , 2 : MPI
            directCardInfoSVO.setCardNo(kiccSamPayEcCertRVO.getOtc());
        } else {
            directCardInfoSVO.setCardNo(kiccSamPayEcCertRVO.getCardno());
        }
        directCardInfoSVO.setExpiryDate("8911"); // 년(2)+월(2), Kmotion:'8911' - MPI,KMOTION 필수
        directCardInfoSVO.setKvpCardcode(kiccSamPayEcCertRVO.getBcKvpcardcode());
        directCardInfoSVO.setKvpSessionkey(kiccSamPayEcCertRVO.getBcSessionKey());
        directCardInfoSVO.setKvpEncdata(kiccSamPayEcCertRVO.getBcEncdata());
        directCardInfoSVO.setCavv(kiccSamPayEcCertRVO.getCavv());
        directCardInfoSVO.setXid(kiccSamPayEcCertRVO.getXid());
        directCardInfoSVO.setEci(kiccSamPayEcCertRVO.getEci());
        directCardInfoSVO.setRetSaveUsed(kiccSamPayEcCertRVO.getEpRetSaveUsed());
        directCardInfoSVO.setRetSaveKind(kiccSamPayEcCertRVO.getEpRetSaveKind());
        directCardInfoSVO.setSetCardPoint(kiccSamPayEcCertRVO.getEpPointUseyn());
        directCardInfoSVO.setKvpPgid(kiccSamPayEcCertRVO.getEpKvpPgid());
        directCardInfoSVO.setKvpQuota(kiccSamPayEcCertRVO.getEpKvpQuota());
        directCardInfoSVO.setKvpNoint(kiccSamPayEcCertRVO.getEpKvpNoint());
        directCardInfoSVO.setKvpPaysetFlag(kiccSamPayEcCertRVO.getEpKvpPaysetFlag());
        directCardInfoSVO.setKvpUsingPoint(kiccSamPayEcCertRVO.getEpKvpUsingPoint());
        directCardInfoSVO.setKvpRetSaveUsed(kiccSamPayEcCertRVO.getEpRetSaveUsed());
        directCardInfoSVO.setKmotionUsed(kiccSamPayEcCertRVO.getEpKmotionUseyn());
        kiccSamsungpayTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccSamsungpayTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccSamsungpayTransSVO.setDirectCardInfo(directCardInfoSVO);
        kiccSamsungpayTransSVO.setMailStaticVO(kiccSamPayEcCertRVO.getMailStaticVO());
        kiccSamsungpayTransSVO.setCstEmail(kiccSamPayEcCertRVO.getCstEmail());
        kiccSamsungpayTransSVO.setCstNm(kiccSamPayEcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccSamsungpayTransSVO, directCommonInfoSVO.getAmount());
        
        return kiccSamsungpayTransSVO;
    }

    @Override
    public KiccSPayTransSVO objectToKakaopayTransSVO(Object param) throws RestException {
        KiccKkoPayEcCertRVO kiccKkoPayEcCertRVO = objectMapper.convertValue(param, KiccKkoPayEcCertRVO.class);
        Map<String, String> merchantData = getMerchanData(kiccKkoPayEcCertRVO.getOrderNo());

        KiccSPayTransSVO kakaoPayTransSVO = new KiccSPayTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectSpayInfoSVO directSpayInfoSVO = new DirectSpayInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();

        OrderUtil.setMerchantData(merchantData, kakaoPayTransSVO);

        kakaoPayTransSVO.setCstIfyVal(kiccKkoPayEcCertRVO.getCstIfyVal());
        kakaoPayTransSVO.setCstId(kiccKkoPayEcCertRVO.getCstId());
        kakaoPayTransSVO.setInstprId(kiccKkoPayEcCertRVO.getInstprId());
        kakaoPayTransSVO.setMdfprId(kiccKkoPayEcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccKakaoMid);
        directCommonInfoSVO.setMallId(kakaoPayTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccKkoPayEcCertRVO.getProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccKkoPayEcCertRVO.getCno());
        directCommonInfoSVO.setClientVersion("N8"); // 클라이언트 버전 - N8: 다이렉트 PC / D8: 다이렉트 모바일
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccKkoPayEcCertRVO.getOrderNo());

        directOrderInfoSVO.setShopOrderNo(kiccKkoPayEcCertRVO.getOrderNo());
        directOrderInfoSVO.setCustomerType(null == kiccKkoPayEcCertRVO.getCstId() ? "2" : "1"); //사용자 구분 1:일반, 2: 회원
        directOrderInfoSVO.setCustomerNo(kiccKkoPayEcCertRVO.getCstId()); // 가맹점 고객 일련번호
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccKkoPayEcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directOrderInfoSVO.setCustomerName(kiccKkoPayEcCertRVO.getCstNm()); // 가맹점 고객명
        directOrderInfoSVO.setCustomerMail(kiccKkoPayEcCertRVO.getCstEmail()); // 가맹점 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setGoodsTypeCode(CommonConstants.ORDER_SHEET_TYPE_C.equals(kakaoPayTransSVO.getOrderSheetType()) ? "1" : "0"); // 상품정보 구분 0:실물, 1:컨텐츠
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccKkoPayEcCertRVO.getProductAmt()));

        directSpayInfoSVO.setSpayTxtype("10"); // 처리종류 - 10: 승인
        directSpayInfoSVO.setCpCode("KKO"); // 결제사코드 - KKO: 카카오
        directSpayInfoSVO.setSpayAmount(Long.parseLong(kiccKkoPayEcCertRVO.getProductAmt()));
        directSpayInfoSVO.setCertNo(kiccKkoPayEcCertRVO.getCertNo());
        directSpayInfoSVO.setCertValue(kiccKkoPayEcCertRVO.getCertValue());

        kakaoPayTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kakaoPayTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kakaoPayTransSVO.setDirectSpayInfo(directSpayInfoSVO);
        kakaoPayTransSVO.setMailStaticVO(kiccKkoPayEcCertRVO.getMailStaticVO());
        kakaoPayTransSVO.setCstEmail(kiccKkoPayEcCertRVO.getCstEmail());
        kakaoPayTransSVO.setCstNm(kiccKkoPayEcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kakaoPayTransSVO, directCommonInfoSVO.getAmount());

        return kakaoPayTransSVO;
    }

    @Override
    public KiccSPayTransSVO objectToPaycoTransSVO(Object param) throws RestException {
        KiccPcoPayEcCertRVO kiccPcoEcCertRVO = objectMapper.convertValue(param, KiccPcoPayEcCertRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccPcoEcCertRVO.getEpOrderNo());

        KiccSPayTransSVO paycoTransSVO = new KiccSPayTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectSpayInfoSVO directSpayInfoSVO = new DirectSpayInfoSVO();

        OrderUtil.setMerchantData(merchantData, paycoTransSVO);
        paycoTransSVO.setCstIfyVal(kiccPcoEcCertRVO.getCstIfyVal());
        paycoTransSVO.setCstId(kiccPcoEcCertRVO.getCstId());
        paycoTransSVO.setInstprId(kiccPcoEcCertRVO.getInstprId());
        paycoTransSVO.setMdfprId(kiccPcoEcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccPaycoMid);
        directCommonInfoSVO.setMallId(paycoTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccPcoEcCertRVO.getEpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccPcoEcCertRVO.getEpCno());
        directCommonInfoSVO.setClientVersion(kiccPcoEcCertRVO.getEpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccPcoEcCertRVO.getEpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccPcoEcCertRVO.getEpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccPcoEcCertRVO.getEpProductAmt()));
        directOrderInfoSVO.setCustomerName(kiccPcoEcCertRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccPcoEcCertRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccPcoEcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directSpayInfoSVO.setSpayTxtype("10"); // 처리종류 - 10: 승인
        directSpayInfoSVO.setCpCode("PCO"); // 결제사코드 - PCO: 페이코
        directSpayInfoSVO.setSpayAmount(Long.parseLong(kiccPcoEcCertRVO.getEpProductAmt()));
        directSpayInfoSVO.setCertNo(kiccPcoEcCertRVO.getEpCertNo());
        directSpayInfoSVO.setCertValue(kiccPcoEcCertRVO.getEpCertValue());
        directSpayInfoSVO.setCardAmount(kiccPcoEcCertRVO.getEpCardAmt());
        directSpayInfoSVO.setCouponAmount(kiccPcoEcCertRVO.getEpCouponAmt());
        directSpayInfoSVO.setPointAmount(kiccPcoEcCertRVO.getEpPointAmt());
        directSpayInfoSVO.setCardBin(kiccPcoEcCertRVO.getEpCardPrefix());
        directSpayInfoSVO.setCardCd(kiccPcoEcCertRVO.getEpCardCd());
        directSpayInfoSVO.setInstallmentMonth(kiccPcoEcCertRVO.getEpInstallPeriod());
        directSpayInfoSVO.setFreeInstallmentTypeCode(kiccPcoEcCertRVO.getEpNoint());
        directSpayInfoSVO.setCardBin(kiccPcoEcCertRVO.getEpCardPrefix());

        paycoTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        paycoTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        paycoTransSVO.setDirectSpayInfo(directSpayInfoSVO);
        paycoTransSVO.setMailStaticVO(kiccPcoEcCertRVO.getMailStaticVO());
        paycoTransSVO.setCstEmail(kiccPcoEcCertRVO.getCstEmail());
        paycoTransSVO.setCstNm(kiccPcoEcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(paycoTransSVO, directCommonInfoSVO.getAmount());

        return paycoTransSVO;
    }

    @Override
    public KiccAcntTransSVO objectToAcntTransSVO(Object param) throws RestException {
        KiccAcntEcRVO kiccAcntEcRVO = objectMapper.convertValue(param, KiccAcntEcRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccAcntEcRVO.getEpOrderNo());

        KiccAcntTransSVO kiccAcntTransSVO = new KiccAcntTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectAcntInfoSVO directAcntInfoSVO = new DirectAcntInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccAcntTransSVO);
        kiccAcntTransSVO.setCstIfyVal(kiccAcntEcRVO.getCstIfyVal());
        kiccAcntTransSVO.setCstId(kiccAcntEcRVO.getCstId());
        kiccAcntTransSVO.setInstprId(kiccAcntEcRVO.getInstprId());
        kiccAcntTransSVO.setMdfprId(kiccAcntEcRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccBankMid);
        directCommonInfoSVO.setMallId(kiccAcntTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccAcntEcRVO.getEpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccAcntEcRVO.getEpCno());
        directCommonInfoSVO.setClientVersion(kiccAcntEcRVO.getEpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccAcntEcRVO.getEpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccAcntEcRVO.getEpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccAcntEcRVO.getEpProductAmt()));
        directOrderInfoSVO.setCustomerName(kiccAcntEcRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccAcntEcRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccAcntEcRVO.getCstWebId())); // 가맹점 고객 ID
        directAcntInfoSVO.setAcntTxtype(kiccAcntEcRVO.getEpAcntTxtype());
        directAcntInfoSVO.setCpCode("KFT"); //결제사코드 금결원:KFT
        directAcntInfoSVO.setKftcSerialNo(kiccAcntEcRVO.getHdSerialNo());
        directAcntInfoSVO.setAcntAmount(kiccAcntEcRVO.getEpProductAmt());

        kiccAcntTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccAcntTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccAcntTransSVO.setDirectAcntInfo(directAcntInfoSVO);
        kiccAcntTransSVO.setMailStaticVO(kiccAcntEcRVO.getMailStaticVO());
        kiccAcntTransSVO.setCstEmail(kiccAcntEcRVO.getCstEmail());
        kiccAcntTransSVO.setCstNm(kiccAcntEcRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccAcntTransSVO, directCommonInfoSVO.getAmount());

        return kiccAcntTransSVO;
    }

    @Override
    public KiccCommonAprvTransSVO objectToCommonTransSVO(Object param) throws RestException {
        KiccCommonCertEcRVO kiccCommonCertEcRVO = objectMapper.convertValue(param, KiccCommonCertEcRVO.class);
        LOG.debug("#### param : {} " , param);
        Map<String, String> merchantData = null; // 이전에 넣어둔 orgOrderId로 조회
        if(kiccCommonCertEcRVO.getIsVirtual()) {
            merchantData = getMerchanData(kiccCommonCertEcRVO.getOrgOrderId());
        }else merchantData = getMerchanData(kiccCommonCertEcRVO.getShopOrderNo());


        KiccCommonAprvTransSVO kiccCommonAprvTransSVO = new KiccCommonAprvTransSVO();

        OrderUtil.setMerchantData(merchantData, kiccCommonAprvTransSVO);
        kiccCommonAprvTransSVO.setCstIfyVal(kiccCommonCertEcRVO.getCstIfyVal());
        kiccCommonAprvTransSVO.setCstId(kiccCommonCertEcRVO.getCstId());
        kiccCommonAprvTransSVO.setInstprId(kiccCommonCertEcRVO.getInstprId());
        kiccCommonAprvTransSVO.setMdfprId(kiccCommonCertEcRVO.getMdfprId());

        kiccCommonAprvTransSVO.setMallId(kiccVBankMid);
        kiccCommonAprvTransSVO.setShopOrderNo(kiccCommonCertEcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCommonCertEcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setAuthorizationId(kiccCommonCertEcRVO.getAuthorizationId());
        kiccCommonAprvTransSVO.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        if(kiccCommonCertEcRVO.getIsVirtual()){
            kiccCommonAprvTransSVO.setOrdId(kiccCommonCertEcRVO.getOrgOrderId()); // orgOrderId 를 옮겨 담는다.
        }else kiccCommonAprvTransSVO.setOrdId(kiccCommonCertEcRVO.getShopOrderNo()); // orgOrderId 를 옮겨 담는다.
        
        kiccCommonAprvTransSVO.setMailStaticVO(kiccCommonCertEcRVO.getMailStaticVO());
        kiccCommonAprvTransSVO.setCstEmail(kiccCommonCertEcRVO.getCstEmail());
        kiccCommonAprvTransSVO.setCstNm(kiccCommonCertEcRVO.getCstNm());
        // kiccCommonAprvTransSVO.setMailStaticVO(kiccCommonCertEcRVO.getMailStaticVO());

        return kiccCommonAprvTransSVO;
    }

    @Override
    public KiccCommonAprvTransSVO objectToMobTransSVO(Object param) throws RestException {
        /*KiccMobPayEcCertRVO kiccMobPayEcCertRVO = objectMapper.convertValue(param, KiccMobPayEcCertRVO.class);
        LOG.debug("#### kiccMobPayEcCertRVO : {} " , kiccMobPayEcCertRVO);
        Map<String, String> merchantData = getMerchanData(kiccMobPayEcCertRVO.getEpOrderNo());

        KiccMobTransSVO kiccMobTransSVO = new KiccMobTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectMobInfoSVO directMobInfoSVO = new DirectMobInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccMobTransSVO);
        kiccMobTransSVO.setCstIfyVal(kiccMobPayEcCertRVO.getCstIfyVal());
        kiccMobTransSVO.setCstId(kiccMobPayEcCertRVO.getCstId());
        kiccMobTransSVO.setInstprId(kiccMobPayEcCertRVO.getInstprId());
        kiccMobTransSVO.setMdfprId(kiccMobPayEcCertRVO.getMdfprId());

        directCommonInfoSVO.setMallId(kiccPhoneMid);
        directCommonInfoSVO.setAmount(Long.parseLong(kiccMobPayEcCertRVO.getEpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccMobPayEcCertRVO.getEpCno());
        directCommonInfoSVO.setClientVersion(kiccMobPayEcCertRVO.getEpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccMobPayEcCertRVO.getEpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccMobPayEcCertRVO.getOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccMobPayEcCertRVO.getEpProductAmt()));
        directMobInfoSVO.setMobTxtype("30"); // 계좌이체 처리종류 - 30: 승인
        directMobInfoSVO.setMobilcCd(kiccMobPayEcCertRVO.getEpMobileCd());
        directMobInfoSVO.setMobileNo(kiccMobPayEcCertRVO.getEpMobileNo());
        directMobInfoSVO.setPgCno(kiccMobPayEcCertRVO.getEpCno());
        directMobInfoSVO.setAuthId(kiccMobPayEcCertRVO.getEpAuthId());

        kiccMobTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccMobTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccMobTransSVO.setDirectMobInfo(directMobInfoSVO);*/
        LOG.debug("#### param : {} " , param);
        KiccCommonCertEcRVO kiccCommonCertEcRVO = objectMapper.convertValue(param, KiccCommonCertEcRVO.class);
        Map<String, String> merchantData = getMerchanData(kiccCommonCertEcRVO.getShopOrderNo());

        KiccCommonAprvTransSVO kiccCommonAprvTransSVO = new KiccCommonAprvTransSVO();

        OrderUtil.setMerchantData(merchantData, kiccCommonAprvTransSVO);
        kiccCommonAprvTransSVO.setCstIfyVal(kiccCommonCertEcRVO.getCstIfyVal());
        kiccCommonAprvTransSVO.setCstId(kiccCommonCertEcRVO.getCstId());
        kiccCommonAprvTransSVO.setInstprId(kiccCommonCertEcRVO.getInstprId());
        kiccCommonAprvTransSVO.setMdfprId(kiccCommonCertEcRVO.getMdfprId());
        kiccCommonAprvTransSVO.setMallId(kiccPhoneMid);
        kiccCommonAprvTransSVO.setShopOrderNo(kiccCommonCertEcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCommonCertEcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setAuthorizationId(kiccCommonCertEcRVO.getAuthorizationId());
        kiccCommonAprvTransSVO.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        kiccCommonAprvTransSVO.setMailStaticVO(kiccCommonCertEcRVO.getMailStaticVO());
        kiccCommonAprvTransSVO.setCstEmail(kiccCommonCertEcRVO.getCstEmail());
        kiccCommonAprvTransSVO.setCstNm(kiccCommonCertEcRVO.getCstNm());
        LOG.debug("#### kiccCommonAprvTransSVO : {} " , kiccCommonAprvTransSVO);
        return kiccCommonAprvTransSVO;
    }

    @Override
    public KiccCardTransSVO objectToCardMcTransSVO(Object param) throws RestException {
        KiccCardMcCertRVO kiccCardMcCertRVO = objectMapper.convertValue(param, KiccCardMcCertRVO.class);
        LOG.info("Object param : {},kiccCardMcCertRVO :{}",param,kiccCardMcCertRVO);
        Map<String, String> merchantData = getMerchanData(kiccCardMcCertRVO.getSpOrderNo());

        KiccCardTransSVO kiccCardTransSVO = new KiccCardTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectCardInfoSVO directCardInfoSVO = new DirectCardInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccCardTransSVO);
        kiccCardTransSVO.setCstIfyVal(kiccCardMcCertRVO.getCstIfyVal());
        kiccCardTransSVO.setCstId(kiccCardMcCertRVO.getCstId());
        kiccCardTransSVO.setInstprId(kiccCardMcCertRVO.getInstprId());
        kiccCardTransSVO.setMdfprId(kiccCardMcCertRVO.getMdfprId());

        directCommonInfoSVO.setMallId(kiccCardTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccCardMcCertRVO.getSpCardAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccCardMcCertRVO.getSpCno());
        directCommonInfoSVO.setClientVersion(kiccCardMcCertRVO.getSpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCardTransSVO.getOrdId());
        directOrderInfoSVO.setShopOrderNo(kiccCardTransSVO.getOrdId());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccCardMcCertRVO.getSpCardAmt()));
        directOrderInfoSVO.setCustomerName(kiccCardMcCertRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccCardMcCertRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccCardMcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directCardInfoSVO.setCardTxtype("20"); //처리종류 - 20:승인
        directCardInfoSVO.setReqType(kiccCardMcCertRVO.getSpReqType());
        // 국민카드인경우 certType=1로 셋팅(kmotion인경우 필수값임)
        if("016".equals(kiccCardMcCertRVO.getSpCardCd())) {
        	directCardInfoSVO.setCertType("1");
        }
        directCardInfoSVO.setCardAmount(kiccCardMcCertRVO.getSpCardAmt());
        directCardInfoSVO.setCardCd(kiccCardMcCertRVO.getSpCardCd());
        directCardInfoSVO.setFreeInstallmentTypeCode(kiccCardMcCertRVO.getSpNoint());
        directCardInfoSVO.setInstallmentMonth(kiccCardMcCertRVO.getSpInstallPeriod());
        directCardInfoSVO.setCardNo(kiccCardMcCertRVO.getSpCardNo());
        directCardInfoSVO.setExpiryDate(kiccCardMcCertRVO.getSpExpireDate());
        directCardInfoSVO.setCavv(kiccCardMcCertRVO.getSpCavv());
        directCardInfoSVO.setXid(kiccCardMcCertRVO.getSpXid());
        directCardInfoSVO.setEci(kiccCardMcCertRVO.getSpEci());
        directCardInfoSVO.setRetSaveUsed(kiccCardMcCertRVO.getSpRetSaveUsed());
        directCardInfoSVO.setRetSaveKind(kiccCardMcCertRVO.getSpRetSaveKind());
        directCardInfoSVO.setSetCardPoint(kiccCardMcCertRVO.getSpPointUseyn());
        directCardInfoSVO.setKvpCardcode(kiccCardMcCertRVO.getSpKvpCardcode());
        directCardInfoSVO.setKvpEncdata(kiccCardMcCertRVO.getSpKvpEncdata());
        directCardInfoSVO.setKvpPaysetFlag(kiccCardMcCertRVO.getSpKvpPaysetFlag());
        directCardInfoSVO.setKvpUsingPoint(kiccCardMcCertRVO.getSpKvpUsingPoint());
        directCardInfoSVO.setKvpRetSaveUsed(kiccCardMcCertRVO.getSpRetSaveUsed());
        directCardInfoSVO.setKvpSessionkey(kiccCardMcCertRVO.getSpKvpSessionkey());
        boolean noint = "02".equals(kiccCardMcCertRVO.getSpNoint());
        directCardInfoSVO.setKvpQuota(kiccCardMcCertRVO.getSpInstallPeriod());
        directCardInfoSVO.setKvpNoint(noint?"1":"0");
        directCardInfoSVO.setKvpPgid("A0042");
        directCardInfoSVO.setXid(kiccCardMcCertRVO.getSpXid());


        kiccCardTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccCardTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccCardTransSVO.setDirectCardInfo(directCardInfoSVO);
        kiccCardTransSVO.setPayId(kiccCardMcCertRVO.getSpOrderNo());
        kiccCardTransSVO.setPayboocYn(kiccCardMcCertRVO.getPayboocYn());
        kiccCardTransSVO.setMailStaticVO(kiccCardMcCertRVO.getMailStaticVO());
        kiccCardTransSVO.setCstEmail(kiccCardMcCertRVO.getCstEmail());
        kiccCardTransSVO.setCstNm(kiccCardMcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccCardTransSVO, directCommonInfoSVO.getAmount());

        return kiccCardTransSVO;
    }

    @Override
    public KiccCardTransSVO objectToSamsungpayMcTransSVO(Object param) throws RestException {
        KiccSamPayMcCertRVO kiccSamPayMcCertRVO = objectMapper.convertValue(param, KiccSamPayMcCertRVO.class);

        KiccCardTransSVO kiccSamsungpayTransSVO = new KiccCardTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectCardInfoSVO directCardInfoSVO = new DirectCardInfoSVO();

        Map<String, String> merchantData = getMerchanData(kiccSamPayMcCertRVO.getSpOrderNo());
        OrderUtil.setMerchantData(merchantData, kiccSamsungpayTransSVO);
        kiccSamsungpayTransSVO.setCstIfyVal(kiccSamPayMcCertRVO.getCstIfyVal());
        kiccSamsungpayTransSVO.setCstId(kiccSamPayMcCertRVO.getCstId());
        kiccSamsungpayTransSVO.setInstprId(kiccSamPayMcCertRVO.getInstprId());
        kiccSamsungpayTransSVO.setMdfprId(kiccSamPayMcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccSamsungMid);
        directCommonInfoSVO.setMallId(kiccSamsungpayTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccSamPayMcCertRVO.getSpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccSamPayMcCertRVO.getSpCno());
        directCommonInfoSVO.setClientVersion(kiccSamPayMcCertRVO.getSpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccSamPayMcCertRVO.getSpOrderNo());
        directCommonInfoSVO.setServiceGubun("SAM"); // 서비스구분 - 삼성페이
        directCommonInfoSVO.setCpCustKey(kiccSamPayMcCertRVO.getPayUserId());
        directCommonInfoSVO.setCpPayKey(kiccSamPayMcCertRVO.getPayMethodId());
        directCommonInfoSVO.setCpPayCd(kiccSamPayMcCertRVO.getIssuerCode());
        directCommonInfoSVO.setClientVersion(kiccSamPayMcCertRVO.getSpClientVersion());

        directOrderInfoSVO.setShopOrderNo(kiccSamPayMcCertRVO.getSpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccSamPayMcCertRVO.getSpProductAmt()));
        directOrderInfoSVO.setCustomerName(kiccSamPayMcCertRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccSamPayMcCertRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccSamPayMcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directOrderInfoSVO.setValue1(kiccSamPayMcCertRVO.getSpMobilereserved1());
        directOrderInfoSVO.setValue2(kiccSamPayMcCertRVO.getSpMobilereserved2());
        directOrderInfoSVO.setValue3(kiccSamPayMcCertRVO.getSpReserved1());

        directCardInfoSVO.setCardTxtype("20");
        directCardInfoSVO.setReqType(kiccSamPayMcCertRVO.getSpReqType());
        directCardInfoSVO.setCertType(kiccSamPayMcCertRVO.getSpCertType());
        directCardInfoSVO.setCardAmount(kiccSamPayMcCertRVO.getSpProductAmt());


        if("A0".equals(kiccSamPayMcCertRVO.getMonInstallment())) {
            directCardInfoSVO.setInstallmentMonth(("00"));
        } else {
            directCardInfoSVO.setInstallmentMonth(kiccSamPayMcCertRVO.getMonInstallment().substring(2));   // 할부개월
        }

        if("0".equals(kiccSamPayMcCertRVO.getSpReqType())) {
            // 0 : 국민카드 , 1: ISP , 2 : MPI
            directCardInfoSVO.setCardNo(kiccSamPayMcCertRVO.getOtc());
        }else {
            directCardInfoSVO.setCardNo(kiccSamPayMcCertRVO.getCardno());
        }

        directCardInfoSVO.setKvpSessionkey(kiccSamPayMcCertRVO.getBcSessionkey()); // 삼성페이(BC) 세션키
        directCardInfoSVO.setKvpCardcode(kiccSamPayMcCertRVO.getBcKvpcardcode());// 삼성페이(BC) KVP CardCode
        directCardInfoSVO.setKvpEncdata(kiccSamPayMcCertRVO.getBcEncdata()); //  삼성페이(BC) 암호화된 거래데이터

        directCardInfoSVO.setExpiryDate("8911"); // 년(2)+월(2), Kmotion:'8911' - MPI,KMOTION 필수
        directCardInfoSVO.setCavv(kiccSamPayMcCertRVO.getCavv());
        directCardInfoSVO.setXid(kiccSamPayMcCertRVO.getXid());
        directCardInfoSVO.setEci(kiccSamPayMcCertRVO.getEci());
        directCardInfoSVO.setSetCardPoint(kiccSamPayMcCertRVO.getCardPoint());

        kiccSamsungpayTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccSamsungpayTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccSamsungpayTransSVO.setDirectCardInfo(directCardInfoSVO);
        kiccSamsungpayTransSVO.setMailStaticVO(kiccSamPayMcCertRVO.getMailStaticVO());
        kiccSamsungpayTransSVO.setCstEmail(kiccSamPayMcCertRVO.getCstEmail());
        kiccSamsungpayTransSVO.setCstNm(kiccSamPayMcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccSamsungpayTransSVO, directCommonInfoSVO.getAmount());
        
        return kiccSamsungpayTransSVO;
    }


    @Override
    public KiccCommonAprvTransSVO objectToCommonMcTransSVO(Object param) throws RestException {
        KiccCommonCertMcRVO kiccCommonCertMcRVO = objectMapper.convertValue(param, KiccCommonCertMcRVO.class);
        LOG.debug("#### param : {} " , param);
        Map<String, String> merchantData = null;
        if(kiccCommonCertMcRVO.getIsVirtual()) {
            merchantData = getMerchanData(kiccCommonCertMcRVO.getOrgOrderId());
        }else merchantData = getMerchanData(kiccCommonCertMcRVO.getShopOrderNo());
        KiccCommonAprvTransSVO kiccCommonAprvTransSVO = new KiccCommonAprvTransSVO();

        OrderUtil.setMerchantData(merchantData, kiccCommonAprvTransSVO);
        kiccCommonAprvTransSVO.setCstIfyVal(kiccCommonCertMcRVO.getCstIfyVal());
        kiccCommonAprvTransSVO.setCstId(kiccCommonCertMcRVO.getCstId());
        kiccCommonAprvTransSVO.setInstprId(kiccCommonCertMcRVO.getInstprId());
        kiccCommonAprvTransSVO.setMdfprId(kiccCommonCertMcRVO.getMdfprId());

        kiccCommonAprvTransSVO.setMallId(kiccVBankMid);
        kiccCommonAprvTransSVO.setShopOrderNo(kiccCommonCertMcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCommonCertMcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setAuthorizationId(kiccCommonCertMcRVO.getAuthorizationId());
        kiccCommonAprvTransSVO.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        if(kiccCommonCertMcRVO.getIsVirtual()){
            kiccCommonAprvTransSVO.setOrdId(kiccCommonCertMcRVO.getOrgOrderId()); // orgOrderId 를 옮겨 담는다.
        }else kiccCommonAprvTransSVO.setOrdId(kiccCommonCertMcRVO.getShopOrderNo()); // orgOrderId 를 옮겨 담는다.
        
        kiccCommonAprvTransSVO.setMailStaticVO(kiccCommonCertMcRVO.getMailStaticVO());
        kiccCommonAprvTransSVO.setCstEmail(kiccCommonCertMcRVO.getCstEmail());
        kiccCommonAprvTransSVO.setCstNm(kiccCommonCertMcRVO.getCstNm());
        return kiccCommonAprvTransSVO;
    }


    @Override
    public KiccSPayTransSVO objectToKakaopayMcTransSVO(Object param) throws RestException {
        KiccKkoPayMcCertRVO kiccKkoPayMcCertRVO = objectMapper.convertValue(param, KiccKkoPayMcCertRVO.class);
        Map<String, String> merchantData = getMerchanData(kiccKkoPayMcCertRVO.getOrderNo());

        KiccSPayTransSVO kakaoPayTransSVO = new KiccSPayTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectSpayInfoSVO directSpayInfoSVO = new DirectSpayInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();

        OrderUtil.setMerchantData(merchantData, kakaoPayTransSVO);

        kakaoPayTransSVO.setCstIfyVal(kiccKkoPayMcCertRVO.getCstIfyVal());
        kakaoPayTransSVO.setCstId(kiccKkoPayMcCertRVO.getCstId());
        kakaoPayTransSVO.setInstprId(kiccKkoPayMcCertRVO.getInstprId());
        kakaoPayTransSVO.setMdfprId(kiccKkoPayMcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccKakaoMid);
        directCommonInfoSVO.setMallId(kakaoPayTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccKkoPayMcCertRVO.getProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccKkoPayMcCertRVO.getCno());
        directCommonInfoSVO.setClientVersion("N8"); // 클라이언트 버전 - N8: 다이렉트 PC / D8: 다이렉트 모바일
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccKkoPayMcCertRVO.getOrderNo());

        directOrderInfoSVO.setShopOrderNo(kiccKkoPayMcCertRVO.getOrderNo());
        directOrderInfoSVO.setCustomerType(null == kiccKkoPayMcCertRVO.getCstId() ? "2" : "1"); //사용자 구분 1:일반, 2: 회원
        directOrderInfoSVO.setCustomerNo(kiccKkoPayMcCertRVO.getCstId()); // 가맹점 고객 일련번호
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccKkoPayMcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directOrderInfoSVO.setCustomerName(kiccKkoPayMcCertRVO.getCstNm()); // 가맹점 고객명
        directOrderInfoSVO.setCustomerMail(kiccKkoPayMcCertRVO.getCstEmail()); // 가맹점 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setGoodsTypeCode(CommonConstants.ORDER_SHEET_TYPE_C.equals(kakaoPayTransSVO.getOrderSheetType()) ? "1" : "0"); // 상품정보 구분 0:실물, 1:컨텐츠
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccKkoPayMcCertRVO.getProductAmt()));

        directSpayInfoSVO.setSpayTxtype("10"); // 처리종류 - 10: 승인
        directSpayInfoSVO.setCpCode("KKO"); // 결제사코드 - KKO: 카카오
        directSpayInfoSVO.setSpayAmount(Long.parseLong(kiccKkoPayMcCertRVO.getProductAmt()));
        directSpayInfoSVO.setCertNo(kiccKkoPayMcCertRVO.getCertNo());
        directSpayInfoSVO.setCertValue(kiccKkoPayMcCertRVO.getCertValue());

        kakaoPayTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kakaoPayTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kakaoPayTransSVO.setDirectSpayInfo(directSpayInfoSVO);
        
        kakaoPayTransSVO.setMailStaticVO(kiccKkoPayMcCertRVO.getMailStaticVO());
        kakaoPayTransSVO.setCstEmail(kiccKkoPayMcCertRVO.getCstEmail());
        kakaoPayTransSVO.setCstNm(kiccKkoPayMcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kakaoPayTransSVO, directCommonInfoSVO.getAmount());

        return kakaoPayTransSVO;
    }

    @Override
    public KiccCommonAprvTransSVO objectToMobMcTransSVO(Object param) throws RestException {
        /*KiccMobPayMcCertRVO kiccMobPayMcCertRVO = objectMapper.convertValue(param, KiccMobPayMcCertRVO.class);
        LOG.debug("#### kiccMobPayMcCertRVO : {} " , kiccMobPayMcCertRVO);
        Map<String, String> merchantData = getMerchanData(kiccMobPayMcCertRVO.getSpOrderNo());

        KiccMobTransSVO kiccMobTransSVO = new KiccMobTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectMobInfoSVO directMobInfoSVO = new DirectMobInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccMobTransSVO);
        kiccMobTransSVO.setCstIfyVal(kiccMobPayMcCertRVO.getCstIfyVal());
        kiccMobTransSVO.setCstId(kiccMobPayMcCertRVO.getCstId());
        kiccMobTransSVO.setInstprId(kiccMobPayMcCertRVO.getInstprId());
        kiccMobTransSVO.setMdfprId(kiccMobPayMcCertRVO.getMdfprId());

        directCommonInfoSVO.setMallId(kiccPhoneMid);
        directCommonInfoSVO.setAmount(Long.parseLong(kiccMobPayMcCertRVO.getSpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccMobPayMcCertRVO.getSpCno());
        directCommonInfoSVO.setClientVersion(kiccMobPayMcCertRVO.getSpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccMobPayMcCertRVO.getSpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccMobPayMcCertRVO.getOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccMobPayMcCertRVO.getSpProductAmt()));
        directMobInfoSVO.setMobTxtype("30"); // 계좌이체 처리종류 - 30: 승인
        directMobInfoSVO.setMobilcCd(kiccMobPayMcCertRVO.getSpMobileCd());
        directMobInfoSVO.setMobileNo(kiccMobPayMcCertRVO.getSpMobileNo());
        directMobInfoSVO.setPgCno(kiccMobPayMcCertRVO.getSpCno());
        directMobInfoSVO.setAuthId(kiccMobPayMcCertRVO.getSpAuthId());

        kiccMobTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccMobTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccMobTransSVO.setDirectMobInfo(directMobInfoSVO);
        LOG.debug("#### kiccMobMcTransSVO : {} " , kiccMobTransSVO);
        return kiccMobTransSVO;*/

        LOG.debug("#### objectToMobMcTransSVO param : {} " , param);
        KiccCommonCertMcRVO kiccCommonCertMcRVO = objectMapper.convertValue(param, KiccCommonCertMcRVO.class);
        Map<String, String> merchantData = getMerchanData(kiccCommonCertMcRVO.getShopOrderNo());

        KiccCommonAprvTransSVO kiccCommonAprvTransSVO = new KiccCommonAprvTransSVO();

        OrderUtil.setMerchantData(merchantData, kiccCommonAprvTransSVO);
        kiccCommonAprvTransSVO.setCstIfyVal(kiccCommonCertMcRVO.getCstIfyVal());
        kiccCommonAprvTransSVO.setCstId(kiccCommonCertMcRVO.getCstId());
        kiccCommonAprvTransSVO.setInstprId(kiccCommonCertMcRVO.getInstprId());
        kiccCommonAprvTransSVO.setMdfprId(kiccCommonCertMcRVO.getMdfprId());

        kiccCommonAprvTransSVO.setMallId(kiccPhoneMid);
        kiccCommonAprvTransSVO.setShopOrderNo(kiccCommonCertMcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccCommonCertMcRVO.getShopOrderNo());
        kiccCommonAprvTransSVO.setAuthorizationId(kiccCommonCertMcRVO.getAuthorizationId());
        kiccCommonAprvTransSVO.setApprovalReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        kiccCommonAprvTransSVO.setMailStaticVO(kiccCommonCertMcRVO.getMailStaticVO());
        kiccCommonAprvTransSVO.setCstEmail(kiccCommonCertMcRVO.getCstEmail());
        kiccCommonAprvTransSVO.setCstNm(kiccCommonCertMcRVO.getCstNm());
        LOG.debug("#### kiccCommonAprvTransSVO : {} " , kiccCommonAprvTransSVO);
        return kiccCommonAprvTransSVO;
    }

    /**
     * 실시간 계좌이체
    * */
    @Override
    public KiccAcntTransSVO objectToAcntMcTransSVO(Object param) throws RestException {
        KiccAcntMcRVO kiccAcntMcRVO = objectMapper.convertValue(param, KiccAcntMcRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccAcntMcRVO.getSpOrderNo());

        KiccAcntTransSVO kiccAcntTransSVO = new KiccAcntTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectAcntInfoSVO directAcntInfoSVO = new DirectAcntInfoSVO();

        OrderUtil.setMerchantData(merchantData, kiccAcntTransSVO);
        kiccAcntTransSVO.setCstIfyVal(kiccAcntMcRVO.getCstIfyVal());
        kiccAcntTransSVO.setCstId(kiccAcntMcRVO.getCstId());
        kiccAcntTransSVO.setInstprId(kiccAcntMcRVO.getInstprId());
        kiccAcntTransSVO.setMdfprId(kiccAcntMcRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccBankMid);
        directCommonInfoSVO.setMallId(kiccAcntTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccAcntMcRVO.getSpAcntAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccAcntMcRVO.getSpCno());
        directCommonInfoSVO.setClientVersion(kiccAcntMcRVO.getSpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccAcntMcRVO.getSpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccAcntMcRVO.getSpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccAcntMcRVO.getSpAcntAmt()));
        directOrderInfoSVO.setCustomerName(kiccAcntMcRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccAcntMcRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccAcntMcRVO.getCstWebId())); // 가맹점 고객 ID
        directAcntInfoSVO.setAcntTxtype(kiccAcntMcRVO.getSpAcntTxtype());
        directAcntInfoSVO.setCpCode("KFT"); //결제사코드 금결원:KFT
        directAcntInfoSVO.setKftcSerialNo(kiccAcntMcRVO.getSpKftcSerialno());
        directAcntInfoSVO.setAcntAmount(kiccAcntMcRVO.getSpAcntAmt());

        kiccAcntTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        kiccAcntTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        kiccAcntTransSVO.setDirectAcntInfo(directAcntInfoSVO);
        kiccAcntTransSVO.setMailStaticVO(kiccAcntMcRVO.getMailStaticVO());
        kiccAcntTransSVO.setCstEmail(kiccAcntMcRVO.getCstEmail());
        kiccAcntTransSVO.setCstNm(kiccAcntMcRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(kiccAcntTransSVO, directCommonInfoSVO.getAmount());

        return kiccAcntTransSVO;
    }

    @Override
    public KiccSPayTransSVO objectToPaycoMcTransSVO(Object param) throws RestException {
        KiccPcoPayMcCertRVO kiccPcoMcCertRVO = objectMapper.convertValue(param, KiccPcoPayMcCertRVO.class);

        Map<String, String> merchantData = getMerchanData(kiccPcoMcCertRVO.getSpOrderNo());

        KiccSPayTransSVO paycoTransSVO = new KiccSPayTransSVO();
        DirectCommonInfoSVO directCommonInfoSVO = new DirectCommonInfoSVO();
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();
        DirectSpayInfoSVO directSpayInfoSVO = new DirectSpayInfoSVO();

        OrderUtil.setMerchantData(merchantData, paycoTransSVO);
        paycoTransSVO.setCstIfyVal(kiccPcoMcCertRVO.getCstIfyVal());
        paycoTransSVO.setCstId(kiccPcoMcCertRVO.getCstId());
        paycoTransSVO.setInstprId(kiccPcoMcCertRVO.getInstprId());
        paycoTransSVO.setMdfprId(kiccPcoMcCertRVO.getMdfprId());

//        directCommonInfoSVO.setMallId(kiccPaycoMid);
        directCommonInfoSVO.setMallId(paycoTransSVO.getMid());
        directCommonInfoSVO.setAmount(Long.parseLong(kiccPcoMcCertRVO.getSpProductAmt()));
        directCommonInfoSVO.setCurrency(KiccConstants.PAY_KICC_CURRENCY);
        directCommonInfoSVO.setPgCno(kiccPcoMcCertRVO.getSpCno());
        directCommonInfoSVO.setClientVersion(kiccPcoMcCertRVO.getSpClientVersion());
        directCommonInfoSVO.setShopReqDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
        directCommonInfoSVO.setShopTransactionId(DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmmss") + kiccPcoMcCertRVO.getSpOrderNo());
        directOrderInfoSVO.setShopOrderNo(kiccPcoMcCertRVO.getSpOrderNo());
        directOrderInfoSVO.setGoodsAmount(Long.parseLong(kiccPcoMcCertRVO.getSpProductAmt()));
        directOrderInfoSVO.setCustomerName(kiccPcoMcCertRVO.getCstNm()); // 고객명
        directOrderInfoSVO.setCustomerMail(kiccPcoMcCertRVO.getCstEmail()); // 고객 이메일
        directOrderInfoSVO.setCustomerContactNo1(merchantData.get("nonCstPhoneNo")); // 고객연락처1
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(kiccPcoMcCertRVO.getCstWebId())); // 가맹점 고객 ID
        directSpayInfoSVO.setSpayTxtype("10"); // 처리종류 - 10: 승인
        directSpayInfoSVO.setCpCode("PCO"); // 결제사코드 - PCO: 페이코
        directSpayInfoSVO.setSpayAmount(Long.parseLong(kiccPcoMcCertRVO.getSpProductAmt()));
        directSpayInfoSVO.setCertNo(kiccPcoMcCertRVO.getSpCertNo());
        directSpayInfoSVO.setCertValue(kiccPcoMcCertRVO.getSpCertValue());
        directSpayInfoSVO.setCardAmount(kiccPcoMcCertRVO.getSpCardAmt());
        directSpayInfoSVO.setCouponAmount(kiccPcoMcCertRVO.getSpCouponAmt());
        directSpayInfoSVO.setPointAmount(kiccPcoMcCertRVO.getSpPointAmt());
        directSpayInfoSVO.setCardBin(kiccPcoMcCertRVO.getSpCardPrefix());

        paycoTransSVO.setDirectCommonInfo(directCommonInfoSVO);
        paycoTransSVO.setDirectOrderInfo(directOrderInfoSVO);
        paycoTransSVO.setDirectSpayInfo(directSpayInfoSVO);
        paycoTransSVO.setMailStaticVO(kiccPcoMcCertRVO.getMailStaticVO());
        paycoTransSVO.setCstEmail(kiccPcoMcCertRVO.getCstEmail());
        paycoTransSVO.setCstNm(kiccPcoMcCertRVO.getCstNm());
        
        // KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
        setPgTotalOrdAmt(paycoTransSVO, directCommonInfoSVO.getAmount());

        return paycoTransSVO;
    }

    private Map<String, String> getMerchanData(String orderNo) {
        AlphaPayTransRVO merchantVo = tempOrderMapper.selectAlphaPayReqAuthByOrdId(orderNo);
        LOG.debug("####  merchantVo : {} ", merchantVo.getWpayLinkCnn());
        Map<String, String> merchantData = OrderUtil.getMerchantDataEncrypt(merchantVo.getWpayLinkCnn());

        return merchantData;
    }

    private DirectOrderInfoSVO setDirectOrderInfo(KiccCertEcRVO certVo, PayTransVO pVo) {
        DirectOrderInfoSVO directOrderInfoSVO = new DirectOrderInfoSVO();

        directOrderInfoSVO.setShopOrderNo(certVo.getOrderNo());
        directOrderInfoSVO.setCustomerType(null == certVo.getCstId() ? "2" : "1"); //사용자 구분 1:일반, 2: 회원
        directOrderInfoSVO.setCustomerNo(certVo.getCstId()); // 가맹점 고객 일련번호
        directOrderInfoSVO.setCustomerId(this.getFixLengthWebId(certVo.getCstWebId())); // 가맹점 고객 ID
        directOrderInfoSVO.setCustomerNo(certVo.getCstNm()); // 가맹점 고객명
        directOrderInfoSVO.setCustomerMail(certVo.getCstEmail()); // 가맹점 이메일
        directOrderInfoSVO.setCustomerContactNo1(pVo.getNonCstPhoneNo()); // 고객연락처1
        directOrderInfoSVO.setGoodsTypeCode(CommonConstants.ORDER_SHEET_TYPE_C.equals(pVo.getOrderSheetType()) ? "1" : "0"); // 상품정보 구분 0:실물, 1:컨텐츠
        directOrderInfoSVO.setGoodsAmount(pVo.getRlTotalOrdAmt().longValue());

        return directOrderInfoSVO;
    }

    /**
     * CustomerId 글자수 제한 20자 자르기
     */
    private String getFixLengthWebId(String cstWebId){
        if(StringUtils.isEmpty(cstWebId)) return cstWebId;
        String result = new String(cstWebId);
        if(result.length()>20) result=result.substring(0,20);
        return result;
    }
    
    private void setPgTotalOrdAmt(PayTransVO pay, Long pgAmt) {
    	// KSHOPSR-10464 결제위변조 체크 PG에서 들어온 가격 셋팅
    	if (pgAmt > 0) {
    		pay.setPgTotalOrdAmt(new BigDecimal(pgAmt));
        }
    }
}
