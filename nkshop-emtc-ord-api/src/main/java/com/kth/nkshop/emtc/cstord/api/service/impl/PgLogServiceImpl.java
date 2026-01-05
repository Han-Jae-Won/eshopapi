package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgLogMapper;
import com.kth.nkshop.emtc.cstord.api.service.PgLogService;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayCancelRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccChangeTransRVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.order.PayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgLogVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayCancelsRVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransRVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


@Service
public class PgLogServiceImpl implements PgLogService {
    private static final Logger LOG = LoggerFactory.getLogger(PgLogServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.PgLogServiceImpl");


    @Autowired
    protected PgLogMapper pgLogMapper;

    @Autowired
	private Aes256Cipher cipher;


    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW) //주문오류시 롤백처리됨, PG로그는 롤백처리 제외
    public void insertPgLog(OrderPaySVO orderPaySVO, OrderMasterSVO orderMasterSVO) {
        PgLogVO pgLogVO = new PgLogVO();
        try {
            String wasIpAddr = "";
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            try {
                wasIpAddr = java.net.InetAddress.getLocalHost().getHostName();
            } catch (UnknownHostException e) {
                LOG.debug("get hostName faile",e);
            }

            pgLogVO.setCstId(orderPaySVO.getCstId());
            pgLogVO.setOrdId(orderPaySVO.getOrgOrdId());
            pgLogVO.setPayiNo(""); //TODO 입금번호 AS-IS는 시퀀스가 있었으나 TO-BE에는 없음.
            pgLogVO.setMid(orderPaySVO.getMid());
            pgLogVO.setPrdNm(orderMasterSVO.getOrderDeliveryList().get(0).getOrderProductList().get(0).getPrdNm());
            pgLogVO.setCrncyCdVal("WON");
            pgLogVO.setPayAmt(BigDecimal.valueOf(Long.parseLong(StringUtils.isBlank(orderPaySVO.getClaimAmt()) ? "0" : orderPaySVO.getClaimAmt())));
            pgLogVO.setPrchrNm(orderMasterSVO.getNonCstNm());
            pgLogVO.setPrchr1Telno(orderMasterSVO.getNonCstPhoneNo());
            pgLogVO.setPrchrEmailAddr(orderMasterSVO.getNonCstEmail());
            pgLogVO.setCrtfYnCdVal("");
            pgLogVO.setHmpgAddr("");
            pgLogVO.setIpAddr("");
            pgLogVO.setHngRslCdVal(orderPaySVO.getResultCd());
            pgLogVO.setRslCnn(orderPaySVO.getResultMsg());
            pgLogVO.setDealNo(orderPaySVO.getTrstIdVal());
            pgLogVO.setPayApvNo(orderPaySVO.getApvNo());
            if (orderPaySVO.getApvDtm() != null && !"".equals(orderPaySVO.getApvDtm()) && orderPaySVO.getApvDtm().length() == 14 && !orderPaySVO.getApvDtm().startsWith("20000000")) {
                pgLogVO.setPayApvDate(orderPaySVO.getApvDtm());
                pgLogVO.setPayApvHms(orderPaySVO.getApvDtm().substring(8, 14));
            }

            pgLogVO.setIdCardNo("");
            pgLogVO.setCngNm(orderMasterSVO.getOrderDeliveryList().get(0).getCngNm());
            pgLogVO.setCngTelno(orderMasterSVO.getOrderDeliveryList().get(0).getCngMblTelno());
            pgLogVO.setCngAddr(orderMasterSVO.getOrderDeliveryList().get(0).getCstDlvAddrId());
            pgLogVO.setCngZipNo(orderMasterSVO.getOrderDeliveryList().get(0).getLnmZipNo());
            pgLogVO.setAnsMsgCnn("");
            pgLogVO.setSplyAmt(BigDecimal.valueOf(0));
            pgLogVO.setVatAmt(BigDecimal.valueOf(0));
            pgLogVO.setSvcAmt(BigDecimal.valueOf(0));
            pgLogVO.setNonPayChkAmt(BigDecimal.valueOf(0));
            pgLogVO.setReApvAmt(BigDecimal.valueOf(0));
            pgLogVO.setLsPayAmt(BigDecimal.valueOf(0));
            pgLogVO.setParCnlAmt(BigDecimal.valueOf(0));
            pgLogVO.setParCnlReqsTms(0);
            pgLogVO.setWasIpAddr(wasIpAddr);
            pgLogVO.setInstprId(orderMasterSVO.getInstprId());
            pgLogVO.setMdfprId(orderMasterSVO.getMdfprId());

            if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("card");
                pgLogVO.setPayWayCdVal("Card");

                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("vbank");
                pgLogVO.setPayWayCdVal("VBank");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
                pgLogVO.setAcnNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setAcchNm(orderPaySVO.getOwnNm());
                if (orderPaySVO.getPayiArrDate() != null && !"".equals(orderPaySVO.getPayiArrDate()) && orderPaySVO.getPayiArrDate().length() == 14 && !orderPaySVO.getPayiArrDate().startsWith("20000000")) {
                    pgLogVO.setPayiArrDate(orderPaySVO.getPayiArrDate());
                    pgLogVO.setPayiArrHms(orderPaySVO.getPayiArrDate().substring(8, 14));
                }
            } else if (PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("hpp");
                pgLogVO.setPayWayCdVal("Hpp");

                //pgLogVO.setMblTelno(orderPaySVO.getPayMnsIdNo());
            } else if (PgConstants.PAY_MNS_CTL_ID_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("dbank");
                pgLogVO.setPayWayCdVal("DBank");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("samsungPay");
                pgLogVO.setPayWayCdVal("samsungPay");

                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
            } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("kakaoCard");
                pgLogVO.setPayWayCdVal("kakaoCard");
                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("kakaoCash");
                pgLogVO.setPayWayCdVal("kakaoCash");
            } else if(PgConstants.PAY_MNS_CTL_ID_TOSS.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("tossCard");
                pgLogVO.setPayWayCdVal("tossCard");
                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if(PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(orderPaySVO.getPayMnsCtlId())) {
                /*토스페이 계좌 결제*/
                pgLogVO.setReqsTypeVal("tossCash");
                pgLogVO.setPayWayCdVal("tossCash");
            } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("paycoCard");
                pgLogVO.setPayWayCdVal("paycoCard");
                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("paycoCash");
                pgLogVO.setPayWayCdVal("paycoCash");
            } else if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(orderPaySVO.getPayMnsCtlId())) { // 네이버페이 로그
            	 pgLogVO.setReqsTypeVal("naverPay");
                 pgLogVO.setPayWayCdVal("naverPay");
                 pgLogVO.setLsPayAmt(BigDecimal.valueOf(Long.parseLong(StringUtils.isBlank(orderPaySVO.getClaimAmt()) ? "0" : orderPaySVO.getClaimAmt()))); // 전체총결제금액
                 pgLogVO.setPayPointAmt(orderPaySVO.getPayPointAmt()); //네이버포인트사용금액
                 pgLogVO.setPayAmt(orderPaySVO.getNaverPayAmt()); //주 결제금액(총결제금액 - 네이버페이 포인트사용금액)

                 if ("CARD".equals(orderPaySVO.getNaverpayPrimaryPayMeans())) {
                	 pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                     pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                     pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                     pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                     pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());

                 } else if ("BANK".equals(orderPaySVO.getNaverpayPrimaryPayMeans())) {
                	 pgLogVO.setAcnNo(orderPaySVO.getPayMnsIdNo());
                	 pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                     pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
                 }
            } else if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("ALPHAPAY CARD");
                pgLogVO.setPayWayCdVal("ALPHAPAY CARD");

                pgLogVO.setCardNo(orderPaySVO.getPayMnsIdNo());
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("ALPHAPAY BANK");
                pgLogVO.setPayWayCdVal("ALPHAPAY BANK");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
            }

            if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
            	pgLogVO.setReqsTypeVal("APPCARD");
            	//KSHOPSR-17160 - 개월수 값이 비어있을 경우를 대비해 조건 처리
                pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());

            	pgLogMapper.insertAppCardTvhubLog(pgLogVO);
            } else {
                if (PgConstants.PAY_PG_INICIS.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertInicisLog(pgLogVO);
                }else if (PgConstants.PAY_PG_NEW_INICIS_AP.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertNewInicisLog(pgLogVO);
                }else if (PgConstants.PAY_PG_KICC.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertKiccLog(pgLogVO);
                }else if (PgConstants.PAY_PG_TOSS.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertTossLog(pgLogVO);
                } else if (PgConstants.PAY_PG_SMILEPAY.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertSmartroLog(pgLogVO);
                } else if (PgConstants.PAY_PG_KCP.equals(orderPaySVO.getPgCoId())) {
                    pgLogMapper.insertKcpLog(pgLogVO);
                } else if (PgConstants.PAY_PG_NAVERPAY.equals(orderPaySVO.getPgCoId())) {
                	// KSHOPSR-10923 네이버페이 수수료 이슈 대응
                    pgLogVO.setPayiNo(orderPaySVO.getPayId());
                	pgLogVO.setPgLogNo(orderPaySVO.getCardLogNo());
                	pgLogMapper.insertNaverPayLog(pgLogVO); // 네이버페이 로그
                }
            }
        }catch (Exception e){
            orderLog.error("insertPgLog Exception custId : {} , payId : {} , pgLogVO : {} ",orderPaySVO.getCstId(), orderPaySVO.getPayId(), pgLogVO.toString() , e);
            LOG.error(" custId : {} , payId : {}",orderPaySVO.getCstId(), orderPaySVO.getPayId(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW) //PG로그는 롤백처리 제외
    public void insertPgLog(MypageOrderPayRVO orderPaySVO, OrderPaySVO insertOrderPaySVO, PayCancelTransRVO payCancelTransRVO) {
        try {
            String wasIpAddr = "";
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            try {
                wasIpAddr = java.net.InetAddress.getLocalHost().getHostName();
            } catch (UnknownHostException e) {
                LOG.debug("get hostName faile",e);
            }

            PgLogVO pgLogVO = new PgLogVO();
            pgLogVO.setCstId(orderPaySVO.getCstId());
            pgLogVO.setOrdId(orderPaySVO.getOrgOrdId());
            pgLogVO.setPayiNo(""); //TODO 입금번호 AS-IS는 시퀀스가 있었으나 TO-BE에는 없음.
            pgLogVO.setMid(orderPaySVO.getMid());
            pgLogVO.setPrdNm("");
            pgLogVO.setCrncyCdVal("WON");
            pgLogVO.setPayAmt(orderPaySVO.getClaimAmt());
            pgLogVO.setParCnlAmt(orderPaySVO.getClaimAmt());
            pgLogVO.setParCnlYn(orderPaySVO.getBlanceAmt().compareTo(new BigDecimal(insertOrderPaySVO.getClaimAmt())) < 0 ? CodeConstants.YN_Y:CodeConstants.YN_N);//부분취소 여부
            pgLogVO.setPrchrNm(orderPaySVO.getCstNm());
            pgLogVO.setPrchr1Telno("");
            pgLogVO.setPrchrEmailAddr("");
            pgLogVO.setCrtfYnCdVal("");
            pgLogVO.setHmpgAddr("");
            pgLogVO.setIpAddr("");
            pgLogVO.setPayApvNo(orderPaySVO.getApvNo());

            pgLogVO.setIdCardNo("");
            pgLogVO.setCngNm("");
            pgLogVO.setCngTelno("");
            pgLogVO.setCngAddr("");
            pgLogVO.setCngZipNo("");
            pgLogVO.setAnsMsgCnn("");
            pgLogVO.setSplyAmt(BigDecimal.valueOf(0));
            pgLogVO.setVatAmt(BigDecimal.valueOf(0));
            pgLogVO.setSvcAmt(BigDecimal.valueOf(0));
            pgLogVO.setNonPayChkAmt(BigDecimal.valueOf(0));
            pgLogVO.setReApvAmt(BigDecimal.valueOf(0));
            pgLogVO.setLsPayAmt(BigDecimal.valueOf(0));
            pgLogVO.setParCnlAmt(BigDecimal.valueOf(0));
            pgLogVO.setParCnlReqsTms(0);
            pgLogVO.setWasIpAddr(wasIpAddr);
            pgLogVO.setInstprId(orderPaySVO.getInstprId());
            pgLogVO.setMdfprId(orderPaySVO.getMdfprId());

            if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("card");
                pgLogVO.setPayWayCdVal("Card");

                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("vbank");
                pgLogVO.setPayWayCdVal("VBank");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
                pgLogVO.setAcnNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setAcchNm(orderPaySVO.getOwnNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("hpp");
                pgLogVO.setPayWayCdVal("Hpp");

                //pgLogVO.setMblTelno(orderPaySVO.getPayMnsIdNo());
            } else if (PgConstants.PAY_MNS_CTL_ID_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("dbank");
                pgLogVO.setPayWayCdVal("DBank");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("samsungPay");

                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
            } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("kakaoCard");
                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("kakaoCash");
            } else if(PgConstants.PAY_MNS_CTL_ID_TOSS.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("tossCard");
                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if(PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("tossCash");
                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("paycoCard");
                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if(PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("paycoCash");
                pgLogVO.setAcnNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(orderPaySVO.getPayMnsCtlId())) {
	        	pgLogVO.setReqsTypeVal("cancel");
	        	pgLogVO.setPayWayCdVal("naverPay");

	        	NaverPayCancelBodyTransRVO naverPayCancelTransRVO = (NaverPayCancelBodyTransRVO) payCancelTransRVO;

	        	pgLogVO.setLsPayAmt(orderPaySVO.getClaimAmt()); // 전체총결제금액
                pgLogVO.setPayPointAmt(naverPayCancelTransRVO.getNpointCancelAmount()); //네이버포인트사용금액
                pgLogVO.setPayAmt(naverPayCancelTransRVO.getPrimaryPayCancelAmount()); //주 결제금액(총결제금액 - 네이버페이 포인트사용금액)

	        	if ("CARD".equals(naverPayCancelTransRVO.getPrimaryPayMeans())) {
               	 	pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                    pgLogVO.setInttMms(Integer.parseInt(StringUtils.isBlank(orderPaySVO.getInttMms()) ? "0" : orderPaySVO.getInttMms()));
                    pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                    pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                    pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());

                } else if ("BANK".equals(naverPayCancelTransRVO.getPrimaryPayMeans())) {
                	pgLogVO.setAcnNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
               	 	pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                    pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
                }

	        	pgLogVO.setHngRslCdVal(naverPayCancelTransRVO.getResultCode());
	        	pgLogVO.setRslCnn(naverPayCancelTransRVO.getPayMessage());
	        	pgLogVO.setDealNo(naverPayCancelTransRVO.getPaymentId());

	        } else if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("ALPHAPAY CARD");

                pgLogVO.setCardNo(cipher.encrypt(orderPaySVO.getPayMnsIdNo()));
                pgLogVO.setCardVldDurYy("");
                pgLogVO.setCardVldDurMm("");
                pgLogVO.setInttMms(Integer.parseInt(orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());
                pgLogVO.setCardCdVal(orderPaySVO.getPayMnsId());
                pgLogVO.setCardBnCdVal(orderPaySVO.getPayMnsIdNm());
            } else if (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(orderPaySVO.getPayMnsCtlId())) {
                pgLogVO.setReqsTypeVal("cancel");
                pgLogVO.setPayWayCdVal("ALPHAPAY BANK");

                pgLogVO.setBnCd(orderPaySVO.getPayMnsId());
                pgLogVO.setBnNm(orderPaySVO.getPayMnsIdNm());
            }

            if (PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(orderPaySVO.getPayMnsCtlId())) {
            	AppCardPayCancelRVO appCardPayCancelRVO = (AppCardPayCancelRVO) payCancelTransRVO;
            	pgLogVO.setReqsTypeVal("CANCEL");
                pgLogVO.setHngRslCdVal(appCardPayCancelRVO.getResultCode());
                pgLogVO.setRslCnn(appCardPayCancelRVO.getResultMessage());
                pgLogVO.setDealNo(appCardPayCancelRVO.getTid());
                pgLogVO.setInttMms(Integer.parseInt(orderPaySVO.getInttMms()));
                pgLogVO.setIntfYn(orderPaySVO.getIntfYn());

            	pgLogMapper.insertAppCardTvhubLog(pgLogVO);
            } else {
            	if (PgConstants.PAY_PG_INICIS.equals(orderPaySVO.getPgCoId())) {
                    LOG.info("PgLogServiceImpl insertPgLog PAY_PG_INICIS payCancelTransRVO >>>>>>>>>>>>>>> {}", payCancelTransRVO);
                    IniPayCancelTransRVO iniPayCancelTransRVO = (IniPayCancelTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(iniPayCancelTransRVO.getResultCode());
                    pgLogVO.setRslCnn(iniPayCancelTransRVO.getResultMsg());
                    pgLogVO.setDealNo(iniPayCancelTransRVO.getTid());
                    pgLogMapper.insertInicisLog(pgLogVO);
                } else if (PgConstants.PAY_PG_NEW_INICIS_AP.equals(orderPaySVO.getPgCoId())) {
                    LOG.info("PgLogServiceImpl insertPgLog PAY_PG_NEW_INICIS_AP payCancelTransRVO >>>>>>>>>>>>>>> {}", payCancelTransRVO);
                    InicisCancelTransRVO inicisCancelTransRVO = (InicisCancelTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(inicisCancelTransRVO.getResultCode());
                    pgLogVO.setRslCnn(inicisCancelTransRVO.getResultMsg());
                    pgLogVO.setDealNo(inicisCancelTransRVO.getTid());
                    pgLogMapper.insertInicisLog(pgLogVO);
                } else if (PgConstants.PAY_PG_KICC.equals(orderPaySVO.getPgCoId())) {
                    KiccChangeTransRVO kiccChangeTransRVO = (KiccChangeTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(kiccChangeTransRVO.getResCd());
                    pgLogVO.setRslCnn(kiccChangeTransRVO.getResMsg());
                    pgLogVO.setDealNo(kiccChangeTransRVO.getShopTransactionId());
                    pgLogMapper.insertKiccLog(pgLogVO);
                } else if (PgConstants.PAY_PG_TOSS.equals(orderPaySVO.getPgCoId())) {
                    // 토스는 취소 실패시 상태값 밚환 하지 않음
                    TossPayCancelsRVO tossPayCancelsRVO = (TossPayCancelsRVO) payCancelTransRVO;
                    pgLogVO.setDealNo(tossPayCancelsRVO.getTransactionKey());
                    pgLogMapper.insertTossLog(pgLogVO);
                }else if (PgConstants.PAY_PG_SMILEPAY.equals(orderPaySVO.getPgCoId())) {
                    SmilePayCancelTransRVO smilePayCancelTransRVO = (SmilePayCancelTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(smilePayCancelTransRVO.getResultCode());
                    pgLogVO.setRslCnn(smilePayCancelTransRVO.getResultMsg());
                    pgLogVO.setDealNo(smilePayCancelTransRVO.getTid());

                    pgLogMapper.insertSmartroLog(pgLogVO);
                } else if (PgConstants.PAY_PG_KCP.equals(orderPaySVO.getPgCoId())) {
                    KcpPayCancelTransRVO kcpPayCancelTransRVO = (KcpPayCancelTransRVO) payCancelTransRVO;
                    if(kcpPayCancelTransRVO != null) {
                        pgLogVO.setHngRslCdVal(kcpPayCancelTransRVO.getResCd());
                        pgLogVO.setRslCnn(kcpPayCancelTransRVO.getResMsg());
                    }
                    pgLogMapper.insertKcpLog(pgLogVO);
                }else if  (PgConstants.PAY_PG_MOBILIANS.equals(orderPaySVO.getPgCoId())) {
                    MobiliansPayCancelTransRVO mobiliansPayCancelTransRVO = (MobiliansPayCancelTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(mobiliansPayCancelTransRVO.getResultCd());
                    pgLogVO.setRslCnn(mobiliansPayCancelTransRVO.getResultMsg());
                    pgLogVO.setDealNo(mobiliansPayCancelTransRVO.getMobilId());
                    pgLogVO.setCommId(mobiliansPayCancelTransRVO.getCommId());

                    pgLogMapper.insertMobiliansLog(pgLogVO);
                }else if  (PgConstants.PAY_PG_TVHUB.equals(orderPaySVO.getPgCoId())) {
                    TvHubPayCancelTransRVO tvHubPayCancelTransRVO = (TvHubPayCancelTransRVO) payCancelTransRVO;
                    pgLogVO.setHngRslCdVal(tvHubPayCancelTransRVO.getResult());
                    pgLogVO.setRslCnn(tvHubPayCancelTransRVO.getResultMessage());
                    pgLogVO.setDealNo(tvHubPayCancelTransRVO.getTid());

                    pgLogMapper.insertTvhubLog(pgLogVO);
                } else if  (PgConstants.PAY_PG_NAVERPAY.equals(orderPaySVO.getPgCoId())) {
                	// KSHOPSR-10923 네이버페이 수수료 이슈 대응
                	pgLogVO.setPayiNo(insertOrderPaySVO.getPayId());
                	pgLogVO.setPgLogNo(insertOrderPaySVO.getCardLogNo());
                	pgLogMapper.insertNaverPayLog(pgLogVO);
    	        }
            }

        }catch (Exception e){
            orderLog.debug("insertPgLog Exception custId : {} , payId : {}",orderPaySVO.getCstId(), orderPaySVO.getPayId(), e);
            LOG.error(" custId : {} , payId : {}",orderPaySVO.getCstId(), orderPaySVO.getPayId(), e);
        }
    }

    @Override
    public void insertPgLog(RefundAccountSaveSVO svo, TossAccountCheckRVO tossAccountCheckRVO) {
        String wasIpAddr = "";
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault());
        SimpleDateFormat df2 = new SimpleDateFormat("HHmmss", Locale.getDefault());
        try {
            wasIpAddr = java.net.InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            LOG.debug("get hostName faile",e);
        }

        PgLogVO pgLogVO = new PgLogVO();
        pgLogVO.setReqsTypeVal("inquiry");
        pgLogVO.setMid("ktatey00va");
        pgLogVO.setPayWayCdVal("AccntName");
        pgLogVO.setPayAmt(BigDecimal.ZERO);
        pgLogVO.setInttMms(0);
        pgLogVO.setHngRslCdVal(tossAccountCheckRVO.getMSzResCode());
        pgLogVO.setRslCnn(tossAccountCheckRVO.getMSzResMsg());
        pgLogVO.setDealNo("ACCOUNT_NAME_INQUERY_RESULT");
        pgLogVO.setPayApvDate(df.format(new Date()));
        pgLogVO.setPayApvHms(df2.format(new Date()));
        pgLogVO.setBnCd(svo.getPgCoBnCdVal());
        pgLogVO.setAcnNo(cipher.encrypt(svo.getAcnNo()));
        pgLogVO.setAcchNm(svo.getAcchNm());
        pgLogVO.setWasIpAddr(wasIpAddr);
        pgLogVO.setSplyAmt(BigDecimal.ZERO);
        pgLogVO.setVatAmt(BigDecimal.ZERO);
        pgLogVO.setSvcAmt(BigDecimal.ZERO);
        pgLogVO.setCashRcpReqsKey(0);
        pgLogVO.setNonPayChkAmt(BigDecimal.ZERO);
        pgLogVO.setReApvAmt(BigDecimal.ZERO);
        pgLogVO.setLsPayAmt(BigDecimal.ZERO);
        pgLogVO.setParCnlAmt(BigDecimal.ZERO);
        pgLogVO.setParCnlReqsTms(0);
        pgLogVO.setInstprId(svo.getInstprId());
        pgLogVO.setMdfprId(svo.getInstprId());
        pgLogMapper.insertTossLog(pgLogVO);
    }
}
