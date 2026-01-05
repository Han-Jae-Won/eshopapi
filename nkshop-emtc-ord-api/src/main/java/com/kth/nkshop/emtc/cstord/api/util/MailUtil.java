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

package com.kth.nkshop.emtc.cstord.api.util;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.StockMapper;
import com.kth.nkshop.emtc.domain.cst.mail.InquiryVO;
import com.kth.nkshop.emtc.domain.cst.mail.JoinWithdrawalVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailGWSVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDsnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttSellerInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttPayInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderProductSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockFunCallSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2019. 1. 28.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 28.    pecman        최초작성
 *      </pre>
 */
@Component
public class MailUtil {
	private static final Logger LOG = LoggerFactory.getLogger(MailUtil.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    
	@Autowired
    protected StockMapper stockMapper;
	
	@Autowired
    protected OrderPayMapper orderPayMapper;
	
    private static final String RETURN_EMAIL = "kshop@kshop.co.kr";

    //private static final String id001 = "2068c4fec4d1d094faf27d8a350ee0c0";
    private static final String id001 = "3c01b11f3640cba9ff01b1fe61a988ee";     // 회원 가입
    //private static final String id002 = "045c7afdd499b56069e371921db7544f";     // 회원탈퇴 메일
    private static final String id002 = "0a0be368ad829f93b1a1ea1d0dd6ad13";     // 회원탈퇴 메일
    private static final String id003 = "4d126d33ca2f38c5dd499b8ae957df6f";     // 개인정보파기사전안내
    private static final String id004 = "71f3d83e2ba4ce404ba0ee5573e37a6c";     // 임직원 인증
    private static final String id005 = "a67bee2965444c8892406c328cb31c15";     // 임직원 복수계정 사용안내
    private static final String id006 = "91023a4bc5b31627580a9bc26c57bcd2";     // 임직원 복수인증 삭제안내
    private static final String id007 = "";
    //private static final String id008 = "29eb6b267a76da6df205586c20daaa61";		// 주문완료 메일
    //private static final String id008 = "93c512432228649c0ab7cd1538d367e6";		// 주문완료 메일
    private static final String id008 = "651356933b80e533a59284d8675ac9e6";		// 주문완료 메일
    //private static final String id011 = "7fa13ebf130555cf839462a9686b7251";		// 취소완료 메일
    private static final String id011 = "f20a6ef9b986324fcedda06f64dc3fe5";		// 취소완료 메일
    private static final String id013 = "0f3f06d05861a02604fb44e46930e758";		// 교환신청 접수 메일
    private static final String id014 = "65a0dbfd905d6131580b5e232e71a56b";		// 반품신청 접수 메일
    private static final String id016 = "43e5b424a63d66e5872fde0a17664dbe";
    private static final String id018 = "3947bcc0d4660efc2432bf314901317e";     // 개인정보이용내역통지 메일
    private static final String id019 = "dfd4118ea45315a82ae84427a7a3ecb4";     // 회원가입 E-mail 인증
    private static final String id020 = "dfd4118ea45315a82ae84427a7a3ecb4";     // 가입자 이메일 인증 중복 안내
   // private static final String id021 = "371620969194001fd7136f852fd8b179";     // 선물하기 주문접수
    private static final String id021 = "f78887e75c09ad843499e229ea74e081";     // 선물하기 주문접수
    private static final String id022 = "f67f0c983d6883346826edd2dbd0f4cd";     // 선물하기 교환접수
    private static final String id023 = "7bb59c2be05d9c94780cc7a3a911db7a";     // 선물하기 반품접수
    private static final String id024 = "027612551060290484b5b34329c050f3";     // 거래내역서
    private static final String id270 = "59966e2ec04e41ae5b2727a55ee24848";     // SNS 회원가입, 간편계정 연결 및 해제 시 개인 정보 수집 출처 안내
    
    //private static final String id004 = "f82a030c04c9cf083ef6e5add6571a4b";
    //private static final String id004 = "802e2656b2e6aacd7d4a34fa749fa7a5";
    
    // 브랜드 개편 시 사용될 메일 템플릿 아이디 추가 2022-05-20 by Andrew Kim
    private static final String idb001 = "f38ebf82e0b3c9db217bc397ee0d891a";     // 회원 가입
    private static final String idb001_1 = "69b9bd2f475f31a106f119e59988c3a2";    // 회원 가입 2
    private static final String idb002 = "4a1519eadbc46b863fc04a7a14f74969";     // 회원탈퇴 메일
    private static final String idb003 = "93a1a07540a0ea900d10a663ca3c123e";     // 개인정보 분리보관 사전안내 -> 파기인지 확인 필요
    private static final String idb004 = "b150e917cb899d069f833b3b8ce8afcd";     // 임직원 인증
    private static final String idb005 = "a2d4e9880c90d2cb72788130057407fb";     // 임직원 복수계정 사용안내
    private static final String idb006 = "c9d3bd8ca97cf6ba0e60bb8b5cd84586";     // 임직원 복수인증 삭제안내
    private static final String idb007 = "";
    //private static final String idb008 = "1b79efe817026f1b9e6d15b96a6a5094";        // 주문완료 메일
    //private static final String idb008 = "f6beefd4457608a5ed9be896a82e0cc5";        // 주문완료 메일
    private static final String idb008 = "651356933b80e533a59284d8675ac9e6";        // 주문완료 메일
    private static final String idb011 = "f435ea74e48451e7ee20ab15eb2927c1";        // 취소완료 메일
    private static final String idb013 = "ad95ed60dac7dda6acbd5e8f474a38dd";        // 교환신청 접수 메일
    private static final String idb014 = "d16c92034bbb850045dfef60055c3069";        // 반품신청 접수 메일
    private static final String idb016 = "e697e00ce4ddbc8d4c8c141485211882";    // 1:1 문의답변 (BO에서 처리되지만 혹시 몰라 세팅)
    private static final String idb018 = "537fd9ab64c08f518ef70e756bedb66b";     // 개인정보이용내역통지 메일
    private static final String idb019 = "1a96e9ce097e8a2bef646484861259bb";     // 회원가입 E-mail 인증
    private static final String idb020 = "8c057a753494e995fc18e6bb7b098d60";     // 가입자 이메일 인증 중복 안내
    private static final String idb021 = "3981a1c8c00e177420b66be9b581f801";     // 선물하기 주문접수
    private static final String idb022 = "8f88d6b89d3f7e4c7c289e5f6a60fbbd";     // 선물하기 교환접수
    private static final String idb023 = "e0efe3564b66379e24ccd8f9913bdb0c";     // 선물하기 반품접수
    private static final String idb024 = "bcc4644494a9bf92d9815632c3fd5b17";     // 거래내역서
    
    private static final String SNS_TP_NAVER = "01";
    private static final String SNS_TP_KAKAOTALK = "03";
    private static final String SNS_TP_APPLE = "04";
    private static final String SNS_TP_APPCRD = "05";
    
    @Autowired
    MessageSource messageSource;

    //@Autowired
    //StaticUrlManager staticUrlManager;

    @Autowired
    private Aes256Cipher cipher;


    /**
     * 메일 이미지 변경에 따른 처리 추가 
     * 특정 일자를 기준으로 이전이면 기존 메일 템플릿, 이후면 변경된 메일 템플릿 아이디 사용 
     * @param emailId
     * @return
     */
    public boolean getEmailYn() {
        boolean result = false;
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String today = sdf.format(new Date());
            
            Date now = sdf.parse(today);
            Date chk = sdf.parse("2022-05-01");
            
            if(now.before(chk)) {
                result = true;
            } else {
                result = false;
            }
            
        } catch(Exception e) {
            LOG.error("ERROR : " + e.toString());
        }

        LOG.info("result : " + result);
        
        return result;
    }

    /**
     * 회원가입 메일 세팅 : 001
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeJoin(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title = messageSource.getMessage("api.mail.title.001", null, Locale.getDefault());//"[K쇼핑]회원가입을 환영합니다.";
        String text = "회원가입";


        JoinWithdrawalVO joinwithdrawalVO = new JoinWithdrawalVO();
        joinwithdrawalVO = objectMapper.convertValue(mailSVO.getData(), JoinWithdrawalVO.class);

        mailGWSVO.setMailId(idb001);
        title = title.replace("K쇼핑", "KT알파 쇼핑");

        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$accessionDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$name]Ð" + mailSVO.getCustName()
                + mailSVO.getStaticInfo()
                + "æ[$title]Ð" + title
                + "æ[$birthDate]Ð" + mailSVO.getBirthDate()
                );
/*        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$contents]Ð" + text + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$title]Ð" + title + "æ[$insertDate]Ð" + joinwithdrawalVO.getDate() +
                "æ[$memId]Ð" + mailSVO.getWebMmrId() + "æ[$custNo]Ð" + mailSVO.getCustId());*/
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }


    /**
     * 회원탈퇴 메일 세팅 : 002
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeWithdrawal(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.002", null, Locale.getDefault());//"[K쇼핑]회원탈퇴가 완료되었습니다.
        String text             = "회원탈퇴";


        //mailGWSVO.setMailId(getEmailId(id002));
        mailGWSVO.setMailId(idb002);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
         
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$accessionDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$name]Ð" + mailSVO.getCustName()
        + mailSVO.getStaticInfo()
        + "æ[$title]Ð" + title
        + "æ[$chkWtwRsn]Ð" + (String) mailSVO.getData()
        );
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }

    /**
     * 개인정보파기사전안내 메일 세팅 : 003
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeDropPersonalInfo(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.003", null, Locale.getDefault());//"[K쇼핑]회원탈퇴가 완료되었습니다.
        String text             = "개인정보파기사전안내";


        //mailGWSVO.setMailId(getEmailId(id003));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id003);
        } else {
            mailGWSVO.setMailId(idb003);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");

        try {
            mailGWSVO.setDetail("[$dateDstrc]Ð" + DateUtil.getStringToDate((String)mailSVO.getData(), "yyyy년 MM월 dd일") + "æ[$name]Ð" + mailSVO.getCustName()
            + mailSVO.getStaticInfo()
            + "æ[$title]Ð" + title
            );
        } catch (ParseException e) {
            LOG.warn(e.getMessage(), e);
        }
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }


    /**
     * 임직원 인증 메일 세팅 : 004
     * @param customerRVO
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeCertEmployee(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.004", null, Locale.getDefault());//"[K쇼핑]임직원 인증을 진행해주세요.
        String text             = "임직원 인증";
        String encodeCustId     = URLEncoder.encode(cipher.encrypt(mailSVO.getCustId()));
        String encodeCustMail   = URLEncoder.encode(cipher.encrypt(mailSVO.getCustEmail()));


        //mailGWSVO.setMailId(getEmailId(id004));
        mailGWSVO.setMailId(idb004);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$custEncode]Ð" + encodeCustId + "æ[$type]Ð" + encodeCustMail
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$title]Ð" + title  + "æ[$custNo]Ð" + mailSVO.getCustId()
        + mailSVO.getStaticInfo()
        );
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }


    /**
     * 임직원 복수계정 사용안내 메일 세팅 : 005
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeInformDupEmployee(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.005", null, Locale.getDefault());//"[K쇼핑]임직원 인증을 진행해주세요.
        String text             = "임직원 복수계정 사용안내";
        String encodeCustId     = URLEncoder.encode(cipher.encrypt(mailSVO.getCustId()));
        String encodeCustMail   = URLEncoder.encode(cipher.encrypt(mailSVO.getCustEmail()));


        //mailGWSVO.setMailId(getEmailId(id005));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id005);
        } else {
            mailGWSVO.setMailId(idb005);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$custEncode]Ð" + encodeCustId + "æ[$type]Ð" + encodeCustMail
        + "æ[$mode]Ð" + "employessAuth" + "æ[$content]Ð" + (String) mailSVO.getData()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$title]Ð" + title  + "æ[$custNo]Ð" + mailSVO.getCustId()
        + mailSVO.getStaticInfo()
        );
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }

    /**
     * 임직원 복수인증 삭제 안내 메일 세팅 : 006
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeInformDeleteDupEmployee(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();

        String title            = messageSource.getMessage("api.mail.title.006", null, Locale.getDefault());//"[K쇼핑] 임직원 인증 삭제 메일이 발송되었습니다
        String text             = "임직원 인증 삭제";

        //mailGWSVO.setMailId(getEmailId(id006));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id006);
        } else {
            mailGWSVO.setMailId(idb006);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");

        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일")
        + "æ[$title]Ð" + title
        );

        return mailGWSVO;
    }

    /**
     * 개인정보변경안내 메일 세팅 : 007
     * @param mailCustomerSVO
     * @return
     */

    public MailGWSVO makeInformChangePersonalInfo(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.007", null, Locale.getDefault());//"[K쇼핑] 개인정보 변경안내 메일입니다.
        String text             = "개인정보변경안내";


        //mailGWSVO.setMailId(getEmailId(id007));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id007);
        } else {
            mailGWSVO.setMailId(idb007);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");

        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName()
        + mailSVO.getStaticInfo()
        + "æ[$title]Ð" + title
        );

        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }

    private List<OrderProductSVO> orderSheetProductHierarchical(List<OrderProductSVO> orderProductSVOS) {
        List<OrderProductSVO> returnRvo = new ArrayList<>();
        Map<String, OrderProductSVO> prdMap = new HashMap<>();
        OrderProductSVO generalPrd = null;
        for (OrderProductSVO prdVO : orderProductSVOS) {

            if (!"Y".equals(prdVO.getGfYn())) {
                prdMap.put(String.valueOf(prdVO.getTmpOrdDtlSeq()), prdVO);//yongho seq + upperSeq 를 사용한다. 우선 pkprdId + pkprdUntPrdId
                returnRvo.add(prdVO);
            } else {
                generalPrd = prdMap.get(String.valueOf(prdVO.getUpperTmpOrdDtlSeq()));//yongho seq + upperSeq 를 사용한다. 우선 pkprdId + pkprdUntPrdId
                generalPrd.getSubPrdList().add(prdVO);
            }
        }
        return returnRvo;
    }

    private String getOrdMdaTpNm(String ordMdaTpCd) {
    	String ordMdaNm = "";

    	if(CodeConstants.ORD_MDA_CD_MOB.equals(ordMdaTpCd)) {
    		ordMdaNm = "모바일";
    	}else if(CodeConstants.ORD_MDA_CD_WEB.equals(ordMdaTpCd)) {
    		ordMdaNm = "PC";
    	}

    	return ordMdaNm;
    }

    private String getPayMethod(OrderMasterSVO orderMasterSVO) {
    	StringBuffer payMethod = new StringBuffer();
    	String inttMms = "";

    	if(orderMasterSVO.getOrderPaySVO() != null) {
	    	if("0".equals(orderMasterSVO.getOrderPaySVO().getInttMms())) {
	    		inttMms = " 일시불";
	    	}else {
	    		inttMms = " "+orderMasterSVO.getOrderPaySVO().getInttMms() + "개월";
	    	}

	    	if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("신용카드 ").append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
	    		payMethod.append("<br>").append("<span style=\"color: #2ebbb9; font-size: 14px;\">(청구할인은 카드사의 청구일에서 확인 가능합니다.)</span>");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("무통장입금 ").append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo()));
	    	}else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("휴대폰결제 ");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("실시간계좌이체");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("카카오페이");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("삼성페이").append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
	    	}else if(PgConstants.PAY_MNS_CTL_ID_KPAY.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("K뱅크페이");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("네이버페이");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("알파페이(카드)").append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
	    		payMethod.append("<br>").append("<span style=\"color: #2ebbb9; font-size: 14px;\">(청구할인은 카드사의 청구일에서 확인 가능합니다.)</span>");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("알파페이(계좌)");
	    	}else if(PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
	    		payMethod.append("앱카드 ").append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
	    	}else if(CodeConstants.YN_Y.equals(orderMasterSVO.getPayTransVO().getOnlyPointYN())) {
	    		String pointNm = "";
	    		if(orderMasterSVO.getPayTransVO().getUsePssPnAmt().compareTo(BigDecimal.ZERO) > 0) {
	    			pointNm = "적립금";
		    	}
	    		
	    		if(orderMasterSVO.getPayTransVO().getUseAlphaPnAmt().compareTo(BigDecimal.ZERO) > 0) {
	    			pointNm += !pointNm.isEmpty() ? ", 알파포인트" : "알파포인트";
		    	}
	    		
	    		payMethod.append(pointNm);
	    	}
    	}

    	return payMethod.toString();
    }
    
    // b2c에서 사용할 결제수단 노출 (기존에 사용한 getPayMethod는 선물하기에서 사용하여 수정을 할수가 없어서 따로 추가함) 
    private String getPayListMethod(OrderMasterSVO orderMasterSVO, String type) {
    	StringBuffer payMethod = new StringBuffer();
    	String inttMms = "";
    	
    	if(orderMasterSVO.getOrderPaySVO() != null) {
    		// 결제정보 조회 
        	if ("info".equals(type)) {
        		OrderPaySVO payMnsNmVO = orderPayMapper.selectPayMnsNm(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId());
        		
        		if (StringUtil.isNotEmpty(payMnsNmVO) && StringUtil.isNotEmpty(payMnsNmVO.getPayMnsNm())) {
        			payMethod.append(payMnsNmVO.getPayMnsNm());
        		} else {
        			if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("신용카드 "); //.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("무통장입금 "); //.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo()));
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("휴대폰결제 ");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("실시간계좌이체");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("카카오페이");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("삼성페이"); //.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_KPAY.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("K뱅크페이");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("네이버페이");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_TOSS.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("토스페이");
        	    	}else if(PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        	    		payMethod.append("앱카드 "); //.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())).append(inttMms);
        	    	}
        		}
        	} else { // 결제상세 조회(카드번호, 일시불여부)
        		if("0".equals(orderMasterSVO.getOrderPaySVO().getInttMms()) || "00".equals(orderMasterSVO.getOrderPaySVO().getInttMms())) {
    	    		inttMms = " 일시불";
    	    	}else {
    	    		inttMms = " "+orderMasterSVO.getOrderPaySVO().getInttMms() + "개월";
    	    	}

        		if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())
        			|| PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())
        			|| PgConstants.PAY_MNS_CTL_ID_TOSS.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())
        			|| PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())
        			|| PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())
        			) {
        			payMethod.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(" ").append(StringUtil.getMaskingCardNum(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo()))).append(" ").append(inttMms);
        		} else if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        			payMethod.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm()).append(" ").append(StringUtil.getMaskingAccNum(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo())));
        		} else if (PgConstants.PAY_MNS_CTL_ID_BANK.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        			payMethod.append(orderMasterSVO.getOrderPaySVO().getPayMnsIdNm());
        		} else if (PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(orderMasterSVO.getOrderPaySVO().getPayMnsCtlId())) {
        			payMethod.append("휴대폰번호").append(" (").append(StringUtil.getMaskingCPNum(cipher.decrypt(orderMasterSVO.getOrderPaySVO().getPayMnsIdNo()))).append(")");
        		}
        	}
        	
        	
    	}
    	return payMethod.toString();
    }

    /**
     * 주문내역 메일 세팅 : 008
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeOrderList(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        OrderMasterSVO orderMasterSVO = new OrderMasterSVO();
        String title            = messageSource.getMessage("api.mail.title.008", null, Locale.getDefault());//"[K쇼핑] 주문해 주셔서 감사합니다.
        String text             = "주문완료";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer dlvListTemplate = new StringBuffer();
        StringBuffer payListTemplate = new StringBuffer();
        BigDecimal allPrdAmt = BigDecimal.valueOf(0);
        BigDecimal dsnAmt = BigDecimal.valueOf(0);
        BigDecimal dsnRt = BigDecimal.valueOf(0);
        BigDecimal payAmt = BigDecimal.valueOf(0);
        BigDecimal dlvFeeAmt = BigDecimal.valueOf(0);
        BigDecimal usePssPnAmt = BigDecimal.valueOf(0);
        BigDecimal useAlphaPnAmt = BigDecimal.valueOf(0);
        BigDecimal pnAlwnAmt = BigDecimal.valueOf(0);
        List<OrderProductSVO> prdList = new ArrayList<>();

        orderMasterSVO = objectMapper.convertValue(mailSVO.getData(), OrderMasterSVO.class);
    	
        dlvListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(OrderDeliverySVO ordDlvVO : orderMasterSVO.getOrderDeliveryList()) {
        	dlvListTemplate.append("<tr><td style=\"padding: 20px 0 4px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
        	dlvListTemplate.append(ordDlvVO.getCngNm() +" (" + ordDlvVO.getCngMblTelno() + ")");
        	dlvListTemplate.append("</td></tr>");
        	
        	if (StringUtil.isNotEmpty(ordDlvVO.getRnmBscAddr())) {
        		dlvListTemplate.append("<tr><td style=\"padding-bottom: 12px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
            	dlvListTemplate.append("(" + ordDlvVO.getRnmZipNo() + ") " + ordDlvVO.getRnmBscAddr() + " " + StringUtil.defaultString(ordDlvVO.getRnmDtlAddr(),""));
            	dlvListTemplate.append("</td></tr>");
        	}
        	
        	if (StringUtil.isNotEmpty(ordDlvVO.getDlvMsgCnn()) && !ordDlvVO.getDlvMsgCnn().contains("배송 메시지 선택")) {
        		dlvListTemplate.append("<tr><td style=\"padding: 12px 16px;color: #101010;font-size: 13px;font-weight: 400;line-height: 19px;background-color: #F9F9F9;\"> 배송메시지 : ");
        		dlvListTemplate.append(ordDlvVO.getDlvMsgCnn());
        		dlvListTemplate.append("</td></tr>");
        	}
        	
        	// b2c 메일 템플릿에는 배송시작일 노출 없음 -> 문의 필요 
        	/*
        	// KSHOPSR-11663 예약상품인경우 배송시작일 노출
        	// 만약 메시지 발송일자가 예약 상품 발송일보다 이전이면 발송 예정일로 세팅, 이후면 기존 배송 예정일로 세팅(알림톡 전송과 동일로직)
        	// 이메일은 예약상품을 포함한 복수주문(장바구니 주문)일 경우에는, 별도 배송시작일 표기없는 일반 주문완료 이메일 기준으로 발송
        	boolean generalPrdYn = false; //일반상품 포함여부 
        	
        	for(OrderProductSVO prdVO : ordDlvVO.getOrderProductList()) {
        		if (!CodeConstants.YN_Y.equals(prdVO.getGfYn()) && (StringUtil.isEmpty(prdVO.getBkgPssYn()) || CodeConstants.YN_N.equals(prdVO.getBkgPssYn()))) {
        			generalPrdYn = true;
        			break;
        		}
        	}
        	
        	if (!generalPrdYn) {
        		for(OrderProductSVO prdVO : ordDlvVO.getOrderProductList()) {
            		if (!CodeConstants.YN_Y.equals(prdVO.getGfYn()) && StringUtil.isNotEmpty(prdVO.getBkgPssYn()) && StringUtil.isNotEmpty(prdVO.getDstArrDate()) && CodeConstants.YN_Y.equals(prdVO.getBkgPssYn())) {
            			String bkgDate = null;
            			
            			// 한번더 예약상품 인지 function을 통해 확인 
            			// KSHOPSR-11663 예약상품조회는 재고조회함수호출에서 나온결과값으로 사용
        		    	StockFunCallSVO fnCallSVO = new StockFunCallSVO();
        		    	fnCallSVO.setUntPrdId(prdVO.getUntPrdId());
        		    	StockRVO fnCallRVO = stockMapper.getStockFunCallInfo(fnCallSVO);
        		    	
        		    	// KSHOPSR-11663 예약상품조회는 재고조회함수호출에서 나온결과값으로 사용
        		    	String bkgPssYn = "N";
        				if (fnCallRVO != null) {
        					bkgPssYn = StringUtil.defaultString(fnCallRVO.getBkgYn(), "N");
        				}
            			
        				if (CodeConstants.YN_Y.equals(bkgPssYn)) {
        					try {
        						Date today = new Date();
        						Date sendDate = DateUtil.getDate(prdVO.getDstArrDate().replaceAll("-", "").replaceAll(":", ""), "yyyyMMddHHmmss");
        						
        						// 배송 시작일이 오늘 날짜와 비교하여 이후이면 아직 배송 시작일이 도래하지 않았으므로 배송시작일 표시, 이전이면 이미 예약 배송 시작일이 지난 상태이므로 배송시작일 미표시
        						if(today.before(sendDate)) {
        							bkgDate = DateUtil.getStringToDate(prdVO.getDstArrDate().replaceAll("-", "").replaceAll(":", ""), "yyyy년 MM월 dd일");
        						}
        					} catch (Exception e) {
        		    			LOG.error("배송 예정일 변환 실패 : {}",e.toString());
        		    		}
        					
        					if (StringUtil.isNotEmpty(bkgDate)) {
        						/*dlvListTemplate.append("<tr>");
        	                	dlvListTemplate.append("<th scope=\"row\" style=\"height:26px;padding:6px 0 6px 24px;text-align:left;font-size:14px;vertical-align:top;line-height:1.5;font-family:'돋움', Dotum, Arial, sans-serif;\">배송시작일</th>");
        	                	dlvListTemplate.append("<td style=\"padding:6px 0 6px 0;font-size: 14px;vertical-align:top;line-height:1.5;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(bkgDate).append("부터 순차배송").append("</td>");
        	                	dlvListTemplate.append("</tr>");
        					}
        					
                			break;
        				}
    					
            		}
            	}
        	}*/
        	
        	//이미지 경로 변경 TODO 이미지경로를 mailSVO.getStaticInfo()에 있는 정보로 변경.
        	OrderUtil.decideImageHost(ordDlvVO.getOrderProductList(), mailSVO.getTobeImgDomain(), mailSVO.getAsisImgDomain());

        	prdList.addAll(orderSheetProductHierarchical(ordDlvVO.getOrderProductList()));

        	for(OrderDeliveryFeeSVO dlvFeeVO : ordDlvVO.getOrderDeliveryFeeList()) {
        		dlvFeeAmt = dlvFeeAmt.add(BigDecimal.valueOf(Long.valueOf(StringUtil.defaultString(dlvFeeVO.getDlvfAmt(),"0"))));
        	}
        }
        dlvListTemplate.append("</table>");
        
        // 상품정보 
        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(OrderProductSVO prdVO : prdList) {
        	prdListTemplate.append("<tr>");
    		prdListTemplate.append("<td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\"><img src=\""+ prdVO.getImgPt() +"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\"></td>");
    		prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\">");
    		prdListTemplate.append("<div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">").append(prdVO.getPrdNm()).append("</div>");
    		prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
    		if(StringUtil.isNotEmpty(prdVO.getUntPrdId()) && StringUtil.isNotEmpty(prdVO.getUntPrdNm())) {
    			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getUntPrdNm()).append("</span>");
    			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">").append("|").append("</span>");
    		}
    		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getOrdQty()).append("개 </span>");
    		prdListTemplate.append("</div>");
    		
    		if (prdVO.getOrdAmt() != null && prdVO.getOrdAmt().compareTo(BigDecimal.ZERO) > 0) {
    			prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">").append(StringUtil.setComma(prdVO.getOrdAmt().toString())).append("원</div>");
    		} else {
    			prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">").append("상담상품").append("</div>");
    		}
    		
    		prdListTemplate.append("</td></tr>");
    	
        	allPrdAmt = allPrdAmt.add(prdVO.getOrdAmt());
    		dsnAmt = dsnAmt.add(prdVO.getDsnAmt());
    		payAmt = payAmt.add(prdVO.getRlOrdAmt());
    		pnAlwnAmt = pnAlwnAmt.add(BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(prdVO.getPnAlwnAmt(), "0"))*prdVO.getOrdQty()));
    	}
        prdListTemplate.append("</table>");
        
        // 적립금/알파포인트
      	if(orderMasterSVO.getPayTransVO() != null) {
      		usePssPnAmt = BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(orderMasterSVO.getPayTransVO().getUsePssPnAmt(),"0")));
      		useAlphaPnAmt = BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(orderMasterSVO.getPayTransVO().getUseAlphaPnAmt(),"0")));
      	}
      	
      	// 결제수단 
      	if(orderMasterSVO.getOrderPaySVO() != null) {
      		payListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
      		// 배송비 
      		if (dlvFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
      			payListTemplate.append("<tr><td style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">배송비</td>");
      			payListTemplate.append("<td align=\"right\" style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(dlvFeeAmt.toString())).append("원");
      			payListTemplate.append("</td></tr>");
      		}
      		
      		// 결제수단 
      		payListTemplate.append("<tr><td style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
      		payListTemplate.append(getPayListMethod(orderMasterSVO,"info"));
      		payListTemplate.append("</td>");
      		payListTemplate.append("<td align=\"right\" style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
      		payListTemplate.append(StringUtil.setComma(orderMasterSVO.getOrderPaySVO().getRfnPssAmt()));
      		payListTemplate.append("원</td></tr>");
      		
      		// 결제수단 상세(카드/무통장/앱카드인경우 카드번호 노출)
      		String payInfoDetail = getPayListMethod(orderMasterSVO,"detail");
      		if (StringUtil.isNotEmpty(payInfoDetail)) {
      			payListTemplate.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\">");
          		payListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
          		payListTemplate.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
          		payListTemplate.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
          		payListTemplate.append(payInfoDetail);
          		payListTemplate.append("</td></tr></table></td></tr>"); 
      		} 
      	
      		// 적립금
  			if (usePssPnAmt.compareTo(BigDecimal.ZERO) > 0) {
  				payListTemplate.append("<tr><td style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">적립금</td>");
  				payListTemplate.append("<td align=\"right\" style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(usePssPnAmt.toString())).append("원</td></tr>");
  			}
  		
  			// 알파포인트 
  			if (useAlphaPnAmt.compareTo(BigDecimal.ZERO) > 0) {
  				payListTemplate.append("<tr><td style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">알파포인트</td>");
  				payListTemplate.append("<td align=\"right\" style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(useAlphaPnAmt.toString())).append("원</td></tr>");
  				
  			}
      		payListTemplate.append("<tr><td colspan=\"2\" style=\"height: 38px;\"></td></tr>");
      		payListTemplate.append("</table>");
      	}
      	
        if(!BigDecimal.valueOf(0).equals(allPrdAmt)) {
        	dsnRt = dsnAmt.add(usePssPnAmt).add(useAlphaPnAmt).multiply(BigDecimal.valueOf(100)).divide(allPrdAmt.add(dlvFeeAmt),2,BigDecimal.ROUND_HALF_UP);
        }

        //mailGWSVO.setMailId(getEmailId(id008));
        mailGWSVO.setMailId(idb008);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderMasterSVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title
        + "æ[$allPrdAmt]Ð" +  StringUtil.setComma((payAmt.add(dlvFeeAmt)).toString()) + "æ[$payAmt]Ð" + StringUtil.setComma((payAmt.add(dlvFeeAmt)).toString())
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$dlvListTemplate]Ð" + dlvListTemplate.toString()
        + "æ[$payListTemplate]Ð" + payListTemplate.toString()
        + mailSVO.getStaticInfo()
        );
        
        return mailGWSVO;
    }

    /**
     * E-쿠폰 주문완료 메일 세팅 : 009
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeOrderECoupon(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        return mailGWSVO;
    }

    /**
     * 발송완료 메일 세팅 : 010
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeCompleteSend(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        return mailGWSVO;
    }

    /**
     * 취소완료 메일 세팅 : 011
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeCompleteCancel(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.011", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 취소가 완료되었습니다.
        String text             = "취소";
        String refundName		= "환불금액";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer cancelPayListTemplate = new StringBuffer();

        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        MypageOrderRefundRVO refundDetail = orderClaimRVO.getRefundInfo();

        List<OrderPaySVO> payList = orderClaimRVO.getPayCancelList();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";

        if ("03".equals(orderClaimRVO.getOrdType())) {
    		text = "상담취소";
    		refundName = "취소금액";
    	}else {
    		if (payList == null || payList.size() == 0) {
    			text = "출고전취소 접수";
    			refundName = "환불예정금액";
    	    }
    	}
        
        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
      	for(MypageOrderProductRVO prdVO : prdList) {
      		prdListTemplate.append("<tr><td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\">");
      		if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
      		prdListTemplate.append("<img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\"></td>");
      		
      		prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\"><div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
      		prdListTemplate.append(prdVO.getPrdNm()).append("</div>");

      		prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
      		if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">");
      			prdListTemplate.append(prdVO.getUntDtlNm()).append("</span>");
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">|</span>");
      		}
      		if ("03".equals(orderClaimRVO.getOrdType())) {
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append("상담상품").append("</span></div>");
      		} else {
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getCnlQty()).append("개</span></div>");
      		}
      		prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">").append(StringUtil.setComma(prdVO.getDspAmt().toString())).append("원");
      		prdListTemplate.append("</div></td></tr>");
      	}
      	
      	prdListTemplate.append("</table>");
      
        if (!"03".equals(orderClaimRVO.getOrdType()) && payList != null && payList.size() > 0) {
        	cancelPayListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        	cancelPayListTemplate.append(getRefundPayMethod(payList));
        	cancelPayListTemplate.append("</table>");
    	}

    	//mailGWSVO.setMailId(getEmailId(id011));
    	mailGWSVO.setMailId(idb011);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title 
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString() 
        + "æ[$cancelAmt]Ð" + StringUtil.setComma(refundDetail.getTotalRmAmt().toString()) + "æ[$cancelPayListTemplate]Ð" + cancelPayListTemplate
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }

    private String getRefundPayMethod(List<OrderPaySVO> payList) {
    	StringBuffer payMethod = new StringBuffer();
     	
    	for (OrderPaySVO pay : payList) {
	    	if (!PgConstants.RFN_FLAG_VAL_POINTMONEY.equals(pay.getPayMnsCtlId()) && !PgConstants.RFN_FLAG_VAL_ALPHAPOINT.equals(pay.getPayMnsCtlId())) {
    			payMethod.append("<tr><td style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
        		payMethod.append(pay.getPayMnsNm()).append("</td>");
        		payMethod.append("<td align=\"right\" style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
        		payMethod.append(StringUtil.setComma(pay.getClaimAmt().toString())).append("원</td></tr>");
        	}
    		
    		// 카드/앱카드/현금
    		if(PgConstants.RFN_FLAG_VAL_CARD.equals(pay.getPayMnsCtlId())
    			|| PgConstants.RFN_FLAG_VAL_APP_CARD.equals(pay.getPayMnsCtlId())
    			|| PgConstants.RFN_FLAG_VAL_TOSS.equals(pay.getPayMnsCtlId())
    			|| PgConstants.RFN_FLAG_VAL_PAYCO.equals(pay.getPayMnsCtlId())
    			|| PgConstants.RFN_FLAG_VAL_SAMSUNG.equals(pay.getPayMnsCtlId())
    			) {
    			payMethod.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\"><table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
    			String inttMms = "";
				
				if("0".equals(pay.getInttMms()) || "00".equals(pay.getInttMms())) {
		    		inttMms = " 일시불";
		    	}else {
		    		inttMms = " "+pay.getInttMms() + "개월";
		    	}
				
				payMethod.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
				payMethod.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
				payMethod.append(pay.getPayMnsIdNm()).append(" (").append(StringUtil.getMaskingCardNum(cipher.decrypt(pay.getPayMnsIdNo()))).append(") ").append(inttMms).append("</td></tr>");
				payMethod.append("</table></td></tr>");
    			
    		} else if (PgConstants.RFN_FLAG_VAL_VBANK.equals(pay.getPayMnsCtlId())) {
    			payMethod.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\"><table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
    			payMethod.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
    			payMethod.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
				payMethod.append(pay.getPayMnsIdNm()).append(" (").append(StringUtil.getMaskingAccNum(cipher.decrypt(pay.getPayMnsIdNo()))).append(")").append("</td></tr>");
				payMethod.append("</table></td></tr>");
    		} else if (PgConstants.RFN_FLAG_VAL_BANK.equals(pay.getPayMnsCtlId())) {
    			payMethod.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\"><table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
    			payMethod.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
    			payMethod.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
				payMethod.append(pay.getPayMnsIdNm()).append("</td></tr>");
				payMethod.append("</table></td></tr>");
    		} else if (PgConstants.RFN_FLAG_VAL_CELLPHONE.equals(pay.getPayMnsCtlId())) {
    			payMethod.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\"><table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
    			payMethod.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
    			payMethod.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
				payMethod.append("휴대폰번호").append(" (").append(StringUtil.getMaskingCPNum(cipher.decrypt(pay.getPayMnsIdNo()))).append(")").append("</td></tr>");
				payMethod.append("</table></td></tr>");
    		} 
    		
    		if (PgConstants.RFN_FLAG_VAL_POINTMONEY.equals(pay.getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_ALPHAPOINT.equals(pay.getPayMnsCtlId())) {
    			payMethod.append("<tr><td style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
    			payMethod.append(pay.getPayMnsNm()).append("</td>");
    			payMethod.append("<td align=\"right\" style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
    			payMethod.append(StringUtil.setComma(pay.getClaimAmt().toString())).append("원</td></tr>");
    		}
    	}
    	payMethod.append("<tr><td colspan=\"2\" style=\"height: 8px;\"></td></tr>");
    	
    	return payMethod.toString();
    }

    /**
     * E-쿠폰 구매취소 메일 세팅 : 012
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeCompleteCancelECoupon(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.012", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 반품이 완료되었습니다.
        String text             = "반품처리";
        String refundName		= "환불금액";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer cancelPayListTemplate = new StringBuffer();
        
        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        MypageOrderRefundRVO refundDetail = orderClaimRVO.getRefundInfo();

        List<OrderPaySVO> payList = orderClaimRVO.getPayCancelList();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";

        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
      	for(MypageOrderProductRVO prdVO : prdList) {
      		prdListTemplate.append("<tr><td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\">");
      		if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
      		prdListTemplate.append("<img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\"></td>");
      		prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\"><div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
      		prdListTemplate.append(prdVO.getPrdNm()).append("</div>");
      		
      		prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
      		if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">");
      			prdListTemplate.append(prdVO.getUntDtlNm()).append("</span>");
      			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">|</span>");
      		}
      		
      		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getCnlQty()).append("개</span></div>");
      		prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">").append(StringUtil.setComma(prdVO.getDspAmt().toString())).append("원");
      		prdListTemplate.append("</div></td></tr>");
      	}
      	
      	prdListTemplate.append("</table>");
      
        if (payList != null && payList.size() > 0) {
        	cancelPayListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        	cancelPayListTemplate.append(getRefundPayMethod(payList));
        	cancelPayListTemplate.append("</table>");
    	}

        //mailGWSVO.setMailId(getEmailId(id011));
        mailGWSVO.setMailId(idb011);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title 
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$cancelAmt]Ð" + StringUtil.setComma(refundDetail.getTotalRmAmt().toString()) + "æ[$cancelPayListTemplate]Ð" + cancelPayListTemplate
        + mailSVO.getStaticInfo()
        );
         return mailGWSVO;
    }

    /**
     * 교환신청 접수 메일 세팅 : 013
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeRequestedExchange(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.013", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 교환신청이 접수되었습니다.
        String text             = "교환신청";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer rtnDlvTemplate = new StringBuffer();
        StringBuffer exnDlvTemplate = new StringBuffer();
        
        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        List<MypageOrderDlvRVO> dlvList = orderClaimRVO.getClaimDlvList();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";
        
        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(MypageOrderProductRVO prdVO : prdList) {
        	if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
        	
        	prdListTemplate.append("<tr><td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\">");
        	prdListTemplate.append("<img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\">").append("</td>");
        	prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\"><div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">").append(prdVO.getPrdNm()).append("</div>");
        	
        	prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
        	if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
        		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">");
        		prdListTemplate.append(prdVO.getUntDtlNm()).append("</span>");
        		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">|</span>");
        	}
        	
        	prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getOrdQty()).append("개</span></div>");
    		prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">");
    		prdListTemplate.append(StringUtil.setComma(prdVO.getDspAmt().toString())).append("원");
    		prdListTemplate.append("</div></td></tr>");
        	
    		//회수지
    		for(MypageOrderDlvRVO dlvVO : dlvList) {
    			if (rtnDlvTemplate.length() == 0) {
    				if (prdVO.getRtnCstDlvAddrId().equals(dlvVO.getCstDlvAddrId())) {
	            		
	            		rtnDlvTemplate.append("<tr><td style=\"padding: 20px 0 4px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
	            		rtnDlvTemplate.append(dlvVO.getCngNm()).append(" (").append(dlvVO.getCngMblTelno()).append(")");
	            		rtnDlvTemplate.append("</td></tr>");
	            		
	            		if (StringUtil.isNotEmpty(dlvVO.getRnmBscAddr())) {
	            			rtnDlvTemplate.append("<tr><td style=\"padding-bottom: 12px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
		            		rtnDlvTemplate.append("(").append(dlvVO.getRnmZipNo()).append(") ").append(dlvVO.getRnmBscAddr()).append(" ").append(dlvVO.getRnmDtlAddr());
		            		rtnDlvTemplate.append("</td></tr>");
	            		}
	            		
	            		
	            		if (StringUtil.isNotEmpty(dlvVO.getDlvMsgCnn()) && !dlvVO.getDlvMsgCnn().contains("배송 메시지 선택")) {
	            			rtnDlvTemplate.append("<tr><td style=\"padding: 12px 16px;color: #101010;font-size: 13px;font-weight: 400;line-height: 19px;background-color: #F9F9F9;\"> 배송메시지 : ");
	            			rtnDlvTemplate.append(dlvVO.getDlvMsgCnn());
	            			rtnDlvTemplate.append("</td></tr>");
	                	}
	            	}
    			}
    			
    			if (exnDlvTemplate.length() == 0) {
	            	//배송지
	     			if (prdVO.getCstDlvAddrId().equals(dlvVO.getCstDlvAddrId())) {
	    				exnDlvTemplate.append("<tr><td style=\"padding: 20px 0 4px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
	    				exnDlvTemplate.append(dlvVO.getCngNm()).append(" (").append(dlvVO.getCngMblTelno()).append(")");
	    				exnDlvTemplate.append("</td></tr>");
	    				
	    				if (StringUtil.isNotEmpty(dlvVO.getRnmBscAddr())) {
	    					exnDlvTemplate.append("<tr><td style=\"padding-bottom: 12px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
		    				exnDlvTemplate.append("(").append(dlvVO.getRnmZipNo()).append(") ").append(dlvVO.getRnmBscAddr()).append(" ").append(dlvVO.getRnmDtlAddr());
		    				exnDlvTemplate.append("</td></tr>");
		            	}
	    				
	    				if (StringUtil.isNotEmpty(dlvVO.getDlvMsgCnn()) && !dlvVO.getDlvMsgCnn().contains("배송 메시지 선택")) {
	    					exnDlvTemplate.append("<tr><td style=\"padding: 12px 16px;color: #101010;font-size: 13px;font-weight: 400;line-height: 19px;background-color: #F9F9F9;\"> 배송메시지 : ");
	            			exnDlvTemplate.append(dlvVO.getDlvMsgCnn());
	            			exnDlvTemplate.append("</td></tr>");
	                	}
	            	}
    			}
            }
        }
        prdListTemplate.append("</table>");
        
        
        if (StringUtil.isNotEmpty(rtnDlvTemplate)) {
        	rtnDlvTemplate.insert(0, "<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");  
        	rtnDlvTemplate.append("</table>");
        }
        
        if (StringUtil.isNotEmpty(exnDlvTemplate)) {
        	exnDlvTemplate.insert(0, "<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");  
        	exnDlvTemplate.append("</table>");
        }
        
        //mailGWSVO.setMailId(getEmailId(id013));
        mailGWSVO.setMailId(idb013);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$rtnDlvTemplate]Ð" + rtnDlvTemplate.toString()
        + "æ[$exnDlvTemplate]Ð" + exnDlvTemplate.toString()
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }

    /**
     * 반품신청 접수 메일 세팅 : 014
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeRequestedRefund(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.014", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 반품신청이 접수되었습니다.
        String text             = "반품신청";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer dlvListTemplate = new StringBuffer();
        
        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        List<MypageOrderDlvRVO> dlvList = orderClaimRVO.getClaimDlvList();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";
        
        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(MypageOrderProductRVO prdVO : prdList) {
        	if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
        	
        	prdListTemplate.append("<tr><td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\">");
        	prdListTemplate.append("<img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\">").append("</td>");
        	prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\"><div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">").append(prdVO.getPrdNm()).append("</div>");
        	
        	prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
        			
        	if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
        		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">");
        		prdListTemplate.append(prdVO.getUntDtlNm()).append("</span>");
        		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">|</span>");
        	}
        	
        	prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getCnlQty()).append("개</span>");
        	prdListTemplate.append("</div>");       	
        	
    		prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">");
    		prdListTemplate.append(StringUtil.setComma(prdVO.getDspAmt().toString())).append("원");
    		prdListTemplate.append("</div></td></tr>");
        }
        prdListTemplate.append("</table>");
        
        dlvListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(MypageOrderDlvRVO dlvVO : dlvList) {
        	dlvListTemplate.append("<tr><td style=\"padding: 20px 0 4px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
        	dlvListTemplate.append(dlvVO.getCngNm()).append(" (").append(dlvVO.getCngMblTelno()).append(")");
        	dlvListTemplate.append("</td></tr>");
        	
        	if (StringUtil.isNotEmpty(dlvVO.getRnmBscAddr())) {
        		dlvListTemplate.append("<tr><td style=\"padding-bottom: 12px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
            	dlvListTemplate.append("(").append(dlvVO.getRnmZipNo()).append(") ").append(dlvVO.getRnmBscAddr()).append(" ").append(dlvVO.getRnmDtlAddr());
            	dlvListTemplate.append("</td></tr>");
        	}
        	
    		if (StringUtil.isNotEmpty(dlvVO.getDlvMsgCnn())) {
    			dlvListTemplate.append("<tr><td style=\"padding: 12px 16px;color: #101010;font-size: 13px;font-weight: 400;line-height: 19px;background-color: #F9F9F9;\"> 배송메시지 : ");
    			dlvListTemplate.append(dlvVO.getDlvMsgCnn());
    			dlvListTemplate.append("</td></tr>");
        	}
    	}
        dlvListTemplate.append("</table>");
        
        //mailGWSVO.setMailId(getEmailId(id014));
        mailGWSVO.setMailId(idb014);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$dlvListTemplate]Ð" + dlvListTemplate.toString()
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }

    /**
     * 환불완료 메일 세팅 : 015
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeCompleteRefund(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        return mailGWSVO;
    }

    /**
     * 1:1 문의 답변 메일 세팅 : 016
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeResponseUserQuestion(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        InquiryVO inquiryVO = new InquiryVO();

        inquiryVO = objectMapper.convertValue(mailSVO.getData(), InquiryVO.class);
        String title = messageSource.getMessage("api.mail.title.016", null, Locale.getDefault());//"[K쇼핑]고객님께서 문의하신 내용에 대한 답변입니다.";
        String text = "상품상담메일";

        //mailGWSVO.setMailId(getEmailId(id016));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id016);
        } else {
            mailGWSVO.setMailId(idb016);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$content]Ð" + text + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$title]Ð" + title +
                "æ[$counselTitle]Ð"+inquiryVO.getTitle()+"æ[$question]Ð"+inquiryVO.getQuestion()+"æ[$procDate]Ð"+inquiryVO.getInquryDate()+"æ[$answer]Ð"+inquiryVO.getAnswer()+"æ[$custNo]Ð" + mailSVO.getCustId());

        return mailGWSVO;
    }

    /**
     * 상품문의 답변 메일 세팅 : 017
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeResponseUserGoodsQuestion(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        return mailGWSVO;
    }

    /**
     * 개인정보 이용내역 통지 메일 : 018
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makePersonalInformationUsageNotification(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.018", null, Locale.getDefault());//"[K쇼핑] 개인정보 이용내역 통지 안내 메일입니다.
        String text             = "개인정보 이용내역 통지 안내";


        //mailGWSVO.setMailId(getEmailId(id018));
        mailGWSVO.setMailId(idb018);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");

        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName()
        + mailSVO.getStaticInfo()
        + "æ[$title]Ð" + title
        );

        return mailGWSVO;
    }

    /**
     * 회원가입 E-mail 인증 : 019
     * @param customerRVO
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeJoinEmailAuth(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.019", null, Locale.getDefault());
        String text             = "회원가입 E-mail 인증";
        String encodeCustId     = URLEncoder.encode(cipher.encrypt(mailSVO.getCustId()));
        String encodeCustMail   = URLEncoder.encode(cipher.encrypt(mailSVO.getCustEmail()));
        String encodeEmailAuthCode 	= mailSVO.getEmailAuthCode();

        //mailGWSVO.setMailId(getEmailId(id019));
        mailGWSVO.setMailId(idb019);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");

        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$custEncode]Ð" + encodeCustId + "æ[$type]Ð" + encodeCustMail
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일") + "æ[$title]Ð" + title  + "æ[$custNo]Ð" + mailSVO.getCustId()
        + "æ[$authCode]Ð" + encodeEmailAuthCode + "æ[$authType]Ð" + mailSVO.getEmailAuthType() + "æ[$email]Ð" + mailSVO.getCustEmail() + mailSVO.getStaticInfo()
        );
        //mailGWSVO.setNowDate(DateUtil.toDateString("yyyy년 MM월 dd일"));
        return mailGWSVO;
    }
    
    /**
     * 선물하기 주문내역 메일 세팅 : 020 
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makePresentOrderList(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        OrderMasterSVO orderMasterSVO = new OrderMasterSVO();
        String title            = messageSource.getMessage("api.mail.title.008", null, Locale.getDefault());//"[K쇼핑] 주문해 주셔서 감사합니다.
        String text             = "주문완료";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer dlvListTemplate = new StringBuffer();
        StringBuffer payListTemplate = new StringBuffer();
        BigDecimal allPrdAmt = BigDecimal.valueOf(0);
        BigDecimal dsnAmt = BigDecimal.valueOf(0);
        BigDecimal dsnRt = BigDecimal.valueOf(0);
        BigDecimal payAmt = BigDecimal.valueOf(0);
        BigDecimal dlvFeeAmt = BigDecimal.valueOf(0);
        BigDecimal usePssPnAmt = BigDecimal.valueOf(0);
        BigDecimal useAlphaPnAmt = BigDecimal.valueOf(0);
        BigDecimal pnAlwnAmt = BigDecimal.valueOf(0);
        List<OrderProductSVO> prdList = new ArrayList<>();

        orderMasterSVO = objectMapper.convertValue(mailSVO.getData(), OrderMasterSVO.class);

        dlvListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        
        for(OrderDeliverySVO ordDlvVO : orderMasterSVO.getOrderDeliveryList()) {
        	dlvListTemplate.append("<tr><td style=\"padding: 20px 0 4px;color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">");
        	dlvListTemplate.append(ordDlvVO.getCngNm() +" (" + ordDlvVO.getCngMblTelno() + ")");
        	dlvListTemplate.append("</td></tr>");
        	
        	//이미지 경로 변경 TODO 이미지경로를 mailSVO.getStaticInfo()에 있는 정보로 변경.
        	OrderUtil.decideImageHost(ordDlvVO.getOrderProductList(), mailSVO.getTobeImgDomain(), mailSVO.getAsisImgDomain());

        	prdList.addAll(orderSheetProductHierarchical(ordDlvVO.getOrderProductList()));

        	for(OrderDeliveryFeeSVO dlvFeeVO : ordDlvVO.getOrderDeliveryFeeList()) {
        		dlvFeeAmt = dlvFeeAmt.add(BigDecimal.valueOf(Long.valueOf(StringUtil.defaultString(dlvFeeVO.getDlvfAmt(),"0"))));
        	}
        }
        dlvListTemplate.append("</table>");
        
        prdListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
        for(OrderProductSVO prdVO : prdList) {
        	prdListTemplate.append("<tr>");
    		prdListTemplate.append("<td valign=\"top\" style=\"width: 76px;padding-bottom: 12px;\"><img src=\""+ prdVO.getImgPt() +"\" alt=\""+prdVO.getPrdNm()+"\" style=\"width: 64px;height: 64px;border-radius: 4px;\"></td>");
    		prdListTemplate.append("<td valign=\"top\" style=\"padding-bottom: 12px;\">");
    		prdListTemplate.append("<div style=\"color: #101010;font-size: 14px;font-weight: 500;line-height: 20px;\">").append(prdVO.getPrdNm()).append("</div>");
    		prdListTemplate.append("<div style=\"color: #767676;font-size: 12px;font-weight: 500;line-height: 18px;\">");
    		if(StringUtil.isNotEmpty(prdVO.getUntPrdId()) && StringUtil.isNotEmpty(prdVO.getUntPrdNm())) {
    			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getUntPrdNm()).append("</span>");
    			prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;padding: 0 2px;color: #eaeaea;font-size: 8px;\">").append("|").append("</span>");
    		}
    		prdListTemplate.append("<span style=\"display: inline-block;vertical-align: middle;\">").append(prdVO.getOrdQty()).append("개 </span>");
    		prdListTemplate.append("</div>");
    		
    		prdListTemplate.append("<div style=\"color: #101010;font-size: 15px;font-weight: 600;line-height: 21px;\">").append(StringUtil.setComma(prdVO.getOrdAmt().toString())).append("원</div>");
    		prdListTemplate.append("</td></tr>");
    	
        	allPrdAmt = allPrdAmt.add(prdVO.getOrdAmt());
    		dsnAmt = dsnAmt.add(prdVO.getDsnAmt());
    		payAmt = payAmt.add(prdVO.getRlOrdAmt());
    		pnAlwnAmt = pnAlwnAmt.add(BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(prdVO.getPnAlwnAmt(), "0"))*prdVO.getOrdQty()));
    	}

        prdListTemplate.append("</table>");

        if(orderMasterSVO.getPayTransVO() != null) {
        	usePssPnAmt = BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(orderMasterSVO.getPayTransVO().getUsePssPnAmt(),"0")));
        	useAlphaPnAmt = BigDecimal.valueOf(Long.parseLong(StringUtil.defaultString(orderMasterSVO.getPayTransVO().getUseAlphaPnAmt(),"0")));
        }
        
        // 결제수단 
      	if(orderMasterSVO.getOrderPaySVO() != null) {
      		payListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
      		// 배송비 
      		if (dlvFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
      			payListTemplate.append("<tr><td style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">배송비</td>");
      			payListTemplate.append("<td align=\"right\" style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(dlvFeeAmt.toString())).append("원");
      			payListTemplate.append("</td></tr>");
      		}
      		
      		String rfnPssAmtStr = orderMasterSVO.getOrderPaySVO().getRfnPssAmt();
      		BigDecimal rfnPssAmt = BigDecimal.ZERO;

      		if (rfnPssAmtStr != null && !rfnPssAmtStr.isEmpty()) {
      			rfnPssAmt = new BigDecimal(orderMasterSVO.getOrderPaySVO().getRfnPssAmt()).subtract(dlvFeeAmt);
      		}
      		
      		// 결제수단 
      		payListTemplate.append("<tr><td style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
      		payListTemplate.append(getPayListMethod(orderMasterSVO,"info"));
      		payListTemplate.append("</td>");
      		payListTemplate.append("<td align=\"right\" style=\"padding: 8px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">");
      		payListTemplate.append(StringUtil.setComma(rfnPssAmt.toString()));
      		payListTemplate.append("원</td></tr>");
      		
      		// 결제수단 상세(카드/무통장/앱카드인경우 카드번호 노출)
      		String payInfoDetail = getPayListMethod(orderMasterSVO,"detail");
      		if (StringUtil.isNotEmpty(payInfoDetail)) {
      			payListTemplate.append("<tr><td colspan=\"2\" style=\"padding: 10px 16px;background-color: #F9F9F9;border-bottom: 14px solid #fff;\">");
          		payListTemplate.append("<table cellspacing=\"0\" cellpadding=\"0\" border=\"0\" style=\"width: 100%;\">");
          		payListTemplate.append("<tr><td style=\"width: 32px;\"><img src=\"https://imgs.kshop.co.kr/d2/emc/ems/card.png\" alt=\"\" style=\"width: 24px;height: 24px;vertical-align: middle;\"></td>");
          		payListTemplate.append("<td style=\"color: #606060;font-size: 13px;font-weight: 400;line-height: 19px;\">");
          		payListTemplate.append(payInfoDetail);
          		payListTemplate.append("</td></tr></table></td></tr>"); 
      		} 
      	
      		// 적립금
  			if (usePssPnAmt.compareTo(BigDecimal.ZERO) > 0) {
  				payListTemplate.append("<tr><td style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">적립금</td>");
  				payListTemplate.append("<td align=\"right\" style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(usePssPnAmt.toString())).append("원</td></tr>");
  			}
  		
  			// 알파포인트 
  			if (useAlphaPnAmt.compareTo(BigDecimal.ZERO) > 0) {
  				payListTemplate.append("<tr><td style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">알파포인트</td>");
  				payListTemplate.append("<td align=\"right\" style=\"padding: 2px 0;color: #606060;font-weight: 400;font-size: 14px;line-height: 20px;\">").append(StringUtil.setComma(useAlphaPnAmt.toString())).append("원</td></tr>");
  				
  			}
      		payListTemplate.append("<tr><td colspan=\"2\" style=\"height: 38px;\"></td></tr>");
      		payListTemplate.append("</table>");
      	}

        //mailGWSVO.setMailId(getEmailId(id021));
        mailGWSVO.setMailId(idb008);
        title = title.replace("K쇼핑", "KT알파 쇼핑");
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        LOG.info(">>>선물하기 이름 :{}", mailSVO.getCustName());
        
        mailGWSVO.setDetail("[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderMasterSVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title 
        + "æ[$allPrdAmt]Ð" + StringUtil.setComma((payAmt.add(dlvFeeAmt)).toString()) + "æ[$payAmt]Ð" + StringUtil.setComma((payAmt.add(dlvFeeAmt)).toString()) 
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$dlvListTemplate]Ð" + dlvListTemplate.toString()
        + "æ[$payListTemplate]Ð" + payListTemplate.toString()
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }
    
    /**
     * 선물하기 교환접수(022) - 사용안함(일반주문 템플릿으로 같이 사용) 
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeRequestedPresentExchange(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.013", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 교환신청이 접수되었습니다.
        String text             = "교환신청";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer rtnDlvTemplate = new StringBuffer();
        StringBuffer exnDlvTemplate = new StringBuffer();
        StringBuffer payTemplate = new StringBuffer();

        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        List<MypageOrderDlvRVO> dlvList = orderClaimRVO.getClaimDlvList();

        OrderPaySVO pay = orderClaimRVO.getOrderPaySVO();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";

        prdListTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0; width: 100%;\">");
        prdListTemplate.append("<colgroup><col style=\"width: 75%;\" /><col style=\"width: 25%;\" /></colgroup>");
        prdListTemplate.append("<thead><tr>");
        prdListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"col\" style=\"font-size:16px; line-height: 18px; text-align:center; background:#fcfafa; padding:14px 0;font-family:'돋움', Dotum, Arial, sans-serif;\">상품명/선택사항</th>");
        prdListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"col\" style=\"font-size:16px; line-height: 18px; text-align:center; background:#fcfafa; padding:14px 0;font-family:'돋움', Dotum, Arial, sans-serif;\">진행상태</th>");
        prdListTemplate.append("</tr></thead>");
        prdListTemplate.append("<tbody>");
        for(MypageOrderProductRVO prdVO : prdList) {
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width:100%;height:1px;padding:0;margin:0;background:#dedada;border-collapse:collapse;border-spacing:0;\"></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width: 100%; height: 24px;\"></td></tr>");
        	prdListTemplate.append("<tr><td><table style=\"margin: 0; padding: 0; border-spacing: 0\"><tbody><tr>");
        	prdListTemplate.append("<td style=\"font-size: 0; line-height: 0; width : 24px; vertical-align: middle;\"> &nbsp;</td>");
        	if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
    		prdListTemplate.append("<td><img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"border:0;width: 100px; height: 100px;\"></td>");
    		prdListTemplate.append("<td style=\"font-size: 0; line-height: 0; width : 20px\"> &nbsp;</td>");
    		prdListTemplate.append("<td style=\"font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">");
    		prdListTemplate.append("<span style=\"color: #333333; line-height: 32px;\">").append(prdVO.getPrdNm()).append("</span><br>");
    		prdListTemplate.append("<span style=\"font-size: 14px;\">").append(prdVO.getOrdQty()).append("개</span>");
    		if(StringUtil.isNotEmpty(prdVO.getRtnUntDtlNm())) {
    			prdListTemplate.append("<img src=\""+mailSVO.getStaticUrlImg()+"/sprite/stick.png\" alt=\"\" style=\"border:0;width: 16px; height: 12px;\">");
    			prdListTemplate.append("<span style=\"color: #2ebbb9; line-height: 24px; font-size: 14px;\">").append(prdVO.getRtnUntDtlNm()).append("</span><br>");
    		}else {
    			prdListTemplate.append("<br>");
    		}
    		if(prdVO.getGfList() != null && prdVO.getGfList().size() > 0) {
    			for(MypageOrderProductRVO subPrdVO : prdVO.getGfList()) {
    				prdListTemplate.append("<img src=\""+mailSVO.getStaticUrlImg()+"/email/sub.png\" style=\"border:0;width: 15px; height: 9px;\">");
    				prdListTemplate.append("<span style=\"font-size: 14px; line-height: 24px; color: #666666;\">사은품 : ").append(subPrdVO.getPrdNm()).append("</span><br>");
    			}
    		}
    		prdListTemplate.append("<span style=\"display: inline-block; width: 55px; text-align: center; line-height: 23px; color: #fff; vertical-align: middle; margin-right: 5px; background-color: #fb5d5a; font-size: 14px;\">교환</span><span style=\"font-size: 14px;\">").append(prdVO.getOrdQty()).append("개</span>");
    		if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
    			prdListTemplate.append("<img src=\""+mailSVO.getStaticUrlImg()+"/sprite/stick.png\" alt=\"\" style=\"border:0;width: 16px; height: 12px;\">");
				prdListTemplate.append("<span style=\"color: #2ebbb9; line-height: 24px; font-size: 14px;\">").append(prdVO.getUntDtlNm()).append("</span>");
    		}
        	prdListTemplate.append("</td></tr></tbody></table></td>");
        	prdListTemplate.append("<td style=\"text-align:center;font-size:14px;font-family:'돋움', Dotum, Arial, sans-serif;line-height:1.5;\"><span style=\"color:#fb5d5a;font-weight:bold;font-size:16px;\">").append(prdVO.getOrdStsCdNm()).append("</span><br>").append(DateUtil.toDateString("yyyy.MM.dd")).append("</td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"font-size: 14px; height: 23px; width : 100%; padding: 10px 23px 0; vertical-align: middle;\">");
        	prdListTemplate.append("<span style=\" display: block; width: 100%; padding: 10px; background-color: #f9f9f9; color: #666;\">&middot; 교환사유 : ").append(prdVO.getRtnExnRsnValNm()).append("-").append(prdVO.getRtnExnRsnDtlCnn()).append("</span></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width: 100%; height: 23px;\"></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width:100%;height:1px;padding:0;margin:0;background:#dedada;border-collapse:collapse;border-spacing:0;\"></td></tr>");

        	if (rtnDlvTemplate.length() == 0) {
        		//회수지
        		rtnDlvTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0\"><colgroup><col style=\"width: 200px;\"><col style=\"width: 600px;\"></colgroup>");
        		for(MypageOrderDlvRVO dlvVO : dlvList) {
                	if (prdVO.getRtnCstDlvAddrId().equals(dlvVO.getCstDlvAddrId()) && "45".equals(dlvVO.getOrdClsfCd())) {
                		rtnDlvTemplate.append("<tbody><tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">받으시는 분</th>");
                		rtnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngNm()).append("</td></tr>");
                		rtnDlvTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">휴대폰번호</th>");
                		rtnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngMblIfyTelno()).append("-").append(dlvVO.getCngMblTelofTelNo()).append("-").append(dlvVO.getCngMblEchTelNo()).append("</td></tr>");
                		if (dlvVO.getCngEchTelno() != null) {
                			rtnDlvTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">전화번호</th>");
                			rtnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngArTelno()).append("-").append(dlvVO.getCngTelofTelno()).append("-").append(dlvVO.getCngEchTelno()).append("</td></tr>");
                		}
                		rtnDlvTemplate.append("</tbody>");
                	}
                }
        		rtnDlvTemplate.append("</table>");

        		//배송지
        		exnDlvTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0\"><colgroup><col style=\"width: 200px;\"><col style=\"width: 600px;\"></colgroup>");
        		for(MypageOrderDlvRVO dlvVO : dlvList) {
        			if (prdVO.getCstDlvAddrId().equals(dlvVO.getCstDlvAddrId()) && "40".equals(dlvVO.getOrdClsfCd())) {
        				exnDlvTemplate.append("<tbody><tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">받으시는 분</th>");
        				exnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngNm()).append("</td></tr>");
        				exnDlvTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">휴대폰번호</th>");
        				exnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngMblIfyTelno()).append("-").append(dlvVO.getCngMblTelofTelNo()).append("-").append(dlvVO.getCngMblEchTelNo()).append("</td></tr>");
                		if (dlvVO.getCngEchTelno() != null) {
                			exnDlvTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">전화번호</th>");
                			exnDlvTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngArTelno()).append("-").append(dlvVO.getCngTelofTelno()).append("-").append(dlvVO.getCngEchTelno()).append("</td></tr>");
                		}
                		
                		exnDlvTemplate.append("</tbody>");
                	}
                }
        		exnDlvTemplate.append("</table>");
        	}
        }
        prdListTemplate.append("</tbody></table>");

        String payMnsCtlIdNm = "";
        String payTypeNm = "";
        String payStsNm = "";

        if (pay != null) {
	        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(pay.getPayMnsCtlId())) {
	        	payMnsCtlIdNm = "신용카드 ";
	        	payTypeNm = "카드명";
	        	payStsNm = "승인일자";
	    	}else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(pay.getPayMnsCtlId())) {
	    		payMnsCtlIdNm = "실시간계좌이체 ";
	    		payTypeNm = "은행명";
	    		payStsNm = "입금일자";
	    	}

	        payTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0\"><colgroup><col style=\"width: 200px;\"><col style=\"width: 600px;\"></colgroup>");
	        payTemplate.append("<tbody><tr><td style=\"height: 10px; line-height: 10px;\"></td></tr><tr><td colspan=\"2\" style=\"width:100%;height:2px;padding:0;margin:0;background:#ccc7c7;border-collapse:collapse;border-spacing:0;\"></td></tr><tr><td style=\"height: 10px; line-height: 10px;\"></td></tr>");
	        payTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top; font-weight: normal; color: #666;font-family:'돋움', Dotum, Arial, sans-serif;\">결제수단</th>");
	        payTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(payMnsCtlIdNm).append("</td></tr>");
	        payTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top; font-weight: normal; color: #666;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(payTypeNm).append("</th>");
	        payTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(pay.getPayMnsIdNm()).append("</td></tr>");
	        payTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top; font-weight: normal; color: #666;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(payStsNm).append("</th>");
	        payTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(DateUtil.format(DateUtil.getDate(pay.getPayiDtm(), "yyyyMMddHHmmss"), "yyyy-MM-dd HH:mm:ss")).append("</td></tr></tbody></table>");
        }else {
        	pay = new OrderPaySVO();
        	pay.setClaimAmt("0");
        }

        //mailGWSVO.setMailId(getEmailId(id022));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id022);
        } else {
            mailGWSVO.setMailId(idb022);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$orderName]Ð" + text + "æ[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title + "æ[$cnt]Ð" + prdList.size()
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$rtnDlvTemplate]Ð" + rtnDlvTemplate.toString()
        + "æ[$exnDlvTemplate]Ð" + exnDlvTemplate.toString()
        + "æ[$payAmt]Ð" + StringUtil.setComma(pay.getClaimAmt().toString())
        + "æ[$payTemplate]Ð" + payTemplate.toString()
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }

    /**
     * 선물하기 반품접수(023)- 사용안함(일반주문 템플릿으로 같이 사용)
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makeRequestedPresentRefund(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = messageSource.getMessage("api.mail.title.014", null, Locale.getDefault());//"[K쇼핑] 구매하신 상품의 반품신청이 접수되었습니다.
        String text             = "반품신청";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer dlvListTemplate = new StringBuffer();
        StringBuffer dsnListTemplate = new StringBuffer();
        StringBuffer payListTemplate = new StringBuffer();

        MypageOrderRVO orderClaimRVO = new MypageOrderRVO();
        orderClaimRVO = objectMapper.convertValue(mailSVO.getData(), MypageOrderRVO.class);

        List<MypageOrderProductRVO> prdList = orderClaimRVO.getProductList();

        List<MypageOrderDlvRVO> dlvList = orderClaimRVO.getClaimDlvList();

        MypageOrderRefundRVO refundDetail = orderClaimRVO.getRefundInfo();

        List<MypageOrderDsnRVO> dsnList = refundDetail.getDsnList();

        List<MypageOrderPayRVO> payList = refundDetail.getPayList();

        String tobeImageHost = mailSVO.getTobeImgDomain();
        String asisImageHost = mailSVO.getAsisImgDomain();
        String imageUrl = "";

        prdListTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0; width: 100%;\">");
        prdListTemplate.append("<colgroup><col style=\"width: 75%;\" /><col style=\"width: 25%;\" /></colgroup>");
        prdListTemplate.append("<thead><tr>");
        prdListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"col\" style=\"font-size:16px; line-height: 18px; text-align:center; background:#fcfafa; padding:14px 0;font-family:'돋움', Dotum, Arial, sans-serif;\">상품명/선택사항</th>");
        prdListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"col\" style=\"font-size:16px; line-height: 18px; text-align:center; background:#fcfafa; padding:14px 0;font-family:'돋움', Dotum, Arial, sans-serif;\">진행상태</th>");
        prdListTemplate.append("</tr></thead>");
        prdListTemplate.append("<tbody>");
        for(MypageOrderProductRVO prdVO : prdList) {
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width:100%;height:1px;padding:0;margin:0;background:#dedada;border-collapse:collapse;border-spacing:0;\"></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width: 100%; height: 24px;\"></td></tr>");
        	prdListTemplate.append("<tr><td><table style=\"margin: 0; padding: 0; border-spacing: 0\"><tbody><tr>");
        	prdListTemplate.append("<td style=\"font-size: 0; line-height: 0; width : 24px; vertical-align: middle;\"> &nbsp;</td>");
        	if (prdVO.getImgPtNm() != null && prdVO.getImgPtNm().startsWith("/goods/")) {
        		imageUrl = asisImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}else {
        		imageUrl = tobeImageHost+prdVO.getImgPtNm()+prdVO.getImgFlNm();
        	}
    		prdListTemplate.append("<td><img src=\""+imageUrl+"\" alt=\""+prdVO.getPrdNm()+"\" style=\"border:0;width: 100px; height: 100px;\"></td>");
    		prdListTemplate.append("<td style=\"font-size: 0; line-height: 0; width : 20px\"> &nbsp;</td>");
    		prdListTemplate.append("<td style=\"font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">");
    		prdListTemplate.append("<span style=\"color: #333333; line-height: 32px;\">").append(prdVO.getPrdNm()).append("</span><br>");
    		prdListTemplate.append("<span style=\"font-size: 14px;\">").append(prdVO.getCnlQty()).append("개</span>");
    		if(StringUtil.isNotEmpty(prdVO.getUntDtlNm())) {
    			prdListTemplate.append("<img src=\""+mailSVO.getStaticUrlImg()+"/sprite/stick.png\" style=\"border:0;width: 16px; height: 12px;\">");
    			prdListTemplate.append("<span style=\"color: #2ebbb9; line-height: 24px; font-size: 14px;\">").append(prdVO.getUntDtlNm()).append("</span><br>");
    		}else {
    			prdListTemplate.append("<br>");
    		}
    		if(prdVO.getGfList() != null && prdVO.getGfList().size() > 0) {
    			for(MypageOrderProductRVO subPrdVO : prdVO.getGfList()) {
    				prdListTemplate.append("<img src=\""+mailSVO.getStaticUrlImg()+"/email/sub.png\" style=\"border:0;width: 15px; height: 9px;\">");
    				prdListTemplate.append("<span style=\"font-size: 14px; line-height: 24px; color: #666666;\">사은품 : ").append(subPrdVO.getPrdNm()).append("</span><br>");
    			}
    		}
        	prdListTemplate.append("<span style=\"font-size: 16px; font-weight: bold;\">").append(StringUtil.setComma(prdVO.getDspAmt().toString())).append("</span>원");
        	prdListTemplate.append("</td></tr></tbody></table></td>");
        	prdListTemplate.append("<td style=\"text-align:center;font-size:14px;font-family:'돋움', Dotum, Arial, sans-serif;line-height:1.5;\"><span style=\"color:#fb5d5a;font-weight:bold;font-size:16px;\">").append(prdVO.getOrdStsCdNm()).append("</span><br>").append(DateUtil.toDateString("yyyy.MM.dd")).append("</td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"font-size: 14px; height: 23px; width : 100%; padding: 10px 23px 0; vertical-align: middle;\">");
        	prdListTemplate.append("<span style=\" display: block; width: 100%; padding: 10px; background-color: #f9f9f9; color: #666;\">&middot; 반품사유 : ").append(prdVO.getCsClsCdVal()).append("</span></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width: 100%; height: 23px;\"></td></tr>");
        	prdListTemplate.append("<tr><td colspan=\"4\" style=\"width:100%;height:1px;padding:0;margin:0;background:#dedada;border-collapse:collapse;border-spacing:0;\"></td></tr>");
        }
        prdListTemplate.append("</tbody></table>");

        dlvListTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0\"><colgroup><col style=\"width: 200px;\"><col style=\"width: 600px;\"></colgroup><tbody>");
        for(MypageOrderDlvRVO dlvVO : dlvList) {
        	dlvListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">받으시는 분</th>");
            dlvListTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngNm()).append("</td></tr>");
            dlvListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">휴대폰번호</th>");
            dlvListTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngMblIfyTelno()).append("-").append(dlvVO.getCngMblTelofTelNo()).append("-").append(dlvVO.getCngMblEchTelNo()).append("</td></tr>");
            if (dlvVO.getCngEchTelno() != null) {
            	dlvListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">전화번호</th>");
            	dlvListTemplate.append("<td style=\"line-height: 26px; padding: 6px 0 6px 0; font-size: 14px; vertical-align: top;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dlvVO.getCngArTelno()).append("-").append(dlvVO.getCngTelofTelno()).append("-").append(dlvVO.getCngEchTelno()).append("</td></tr>");
            }
        }
        dlvListTemplate.append("</tbody></table>");

        if (dsnList != null && dsnList.size() > 0) {
        	BigDecimal dsnAmt = (refundDetail.getDsnAmt().multiply(new BigDecimal(-1))).add(refundDetail.getTotalDlvfAmt()).add(refundDetail.getRtnDlvfAmt());

        	dsnListTemplate.append("<table style=\"margin: 0; padding: 0; border-spacing: 0\">");
        	dsnListTemplate.append("<colgroup><col style=\"width: 200px;\"><col style=\"width: 600px;\"></colgroup>");
        	dsnListTemplate.append("<tbody><tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">반품금액</th>");
        	dsnListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; text-align: right\"><span style=\"font-size: 14px; font-weight: bold;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(StringUtil.setComma(refundDetail.getOrdAmt().toString())).append("</span>원</td></tr>");

        	dsnListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">차감금액</th>");
        	dsnListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; text-align: right;font-family:'돋움', Dotum, Arial, sans-serif;\"><span style=\"font-weight: bold;\">").append(StringUtil.setComma(dsnAmt.toString())).append("</span>원</td></tr>");
        	dsnListTemplate.append("<tr><td style=\"height: 10px; line-height: 10px;\"></td></tr>");
        	dsnListTemplate.append("<tr><td colspan=\"2\" style=\"width: 100%;height: 0;border-top: 1px solid #dedada;\"></td></tr>");
        	for(MypageOrderDsnRVO dsnVO : dsnList) {
	        	dsnListTemplate.append("<tr>");
	        	dsnListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top; color: #666; font-weight: normal;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(dsnVO.getIntgEventNm()).append("</th>");
	        	dsnListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; color: #666; text-align: right;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(StringUtil.setComma(dsnVO.getDsnAmt().multiply(new BigDecimal(-1)).toString())).append("원</td>");
	        	dsnListTemplate.append("</tr>");
        	}
        	if(refundDetail.getRtnDlvfAmt().compareTo(BigDecimal.ZERO) != 0) {
        		dsnListTemplate.append("<tr>");
	        	dsnListTemplate.append("<th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: top; color: #666; font-weight: normal;font-family:'돋움', Dotum, Arial, sans-serif;\">반품배송비</th>");
	        	dsnListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; color: #666; text-align: right;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(StringUtil.setComma(refundDetail.getRtnDlvfAmt().toString())).append("원</td>");
	        	dsnListTemplate.append("</tr>");
        	}
        	dsnListTemplate.append("<tr><td colspan=\"2\" style=\"width: 100%;height: 0;border-top: 1px solid #dedada;\"></td></tr>");
        	dsnListTemplate.append("<tr><td style=\"height: 16px; line-height: 16px;\"></td></tr>");

        	dsnListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">환불예정금액</th>");
        	dsnListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; text-align: right; color: #fb5d5a;\"><span style=\"font-size: 18px; font-weight: bold;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(StringUtil.setComma(refundDetail.getTotalRmAmt().toString())).append("</span> 원</td></tr>");
        	dsnListTemplate.append("<tr><td style=\"height: 10px; line-height: 10px;\"></td></tr>");
        	dsnListTemplate.append("<tr><td colspan=\"2\" style=\"width: 100%;height: 0;border-top: 1px solid #dedada;\"></td></tr>");
        	dsnListTemplate.append("<tr><td style=\"height: 10px; line-height: 10px;\"></td></tr>");
        }

        for(MypageOrderPayRVO payVO : payList) {
        	String refundName = "";
        	if (payListTemplate.length() == 0) {
        		payListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\">환불수단</th>");
        	}else {
        		payListTemplate.append("<tr><th colspan=\"1\" rowspan=\"1\" scope=\"row\" style=\"line-height: 26px; padding: 6px 0 6px 24px; text-align: left; font-size: 14px; vertical-align: middle;font-family:'돋움', Dotum, Arial, sans-serif;\"></th>");
        	}
        	if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(payVO.getPayMnsCtlId())) {
        		refundName = payVO.getPayMnsIdNm();
        	}else if (PgConstants.PAY_MNS_CTL_ID_VBANK.equals(payVO.getPayMnsCtlId())) {
        		refundName = "계좌입금";
        	}else if (PgConstants.PAY_MNS_CTL_ID_POINTMONEY.equals(payVO.getPayMnsCtlId())) {
        		refundName = "적립금";
        	}else {
        		refundName = payVO.getPayMnsNm();
        	}
        	payListTemplate.append("<td style=\"line-height: 26px; padding: 6px 24px 6px 0; font-size: 14px; vertical-align: top; text-align: right\"><span style=\"font-size: 14px; font-weight: bold;font-family:'돋움', Dotum, Arial, sans-serif;\">").append(refundName).append("</span></td></tr>");
        }

        dsnListTemplate.append(payListTemplate.toString());
        dsnListTemplate.append("</tbody></table>");

        //mailGWSVO.setMailId(getEmailId(id023));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id023);
        } else {
            mailGWSVO.setMailId(idb023);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());
        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$orderName]Ð" + text + "æ[$name]Ð" + mailSVO.getCustName() + "æ[$orderId]Ð" + orderClaimRVO.getOrdId()
        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분") + "æ[$title]Ð" + title + "æ[$cnt]Ð" + prdList.size()
        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString()
        + "æ[$dlvListTemplate]Ð" + dlvListTemplate.toString()
        + "æ[$dsnListTemplate]Ð" + dsnListTemplate.toString()
        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }

    /**
     * 거래내역서 메일 세팅 : 024
     * @param mailSVO
     * @return
     */
    public MailGWSVO makeDealStt(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        DealSttOrdBscInfoRVO dealInfo = new DealSttOrdBscInfoRVO();
        String title            = messageSource.getMessage("api.mail.title.020", null, Locale.getDefault());//"[K쇼핑] 고객님의 거래내역서를 발송드립니다.
        String text             = "거래내역서";
        StringBuffer prdListTemplate = new StringBuffer();
        StringBuffer payListTemplate = new StringBuffer();
        
        dealInfo = objectMapper.convertValue(mailSVO.getData(), DealSttOrdBscInfoRVO.class);
        
        // 거래내역 prdListTemplate
        for(DealSttSellerInfoRVO seller : dealInfo.getDealSttSellerInfoList()) {
        	prdListTemplate.append("<tr><td style=\"height: 60px; line-height: 60px;\"></td></tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td style=\"text-align:left;font-size:18px;vertical-align:bottom;font-weight:bold;color:#333;font-family:'돋움', Dotum, Arial, sans-serif;\">판매/공급자 정보</td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td style=\"height:15px;line-height:1;\"></td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td>");
        	prdListTemplate.append("<table style=\"width: 100%; border-top: 2px solid #ccc7c7; border-bottom: 1px solid #e3e3e3; table-layout: fixed; border-collapse: collapse;\">");
        	prdListTemplate.append("<colgroup>");
        	prdListTemplate.append("<col style=\"width: 145px;\">");
        	prdListTemplate.append("<col>");
        	prdListTemplate.append("<col style=\"width: 145px;\">");
        	prdListTemplate.append("<col>");
        	prdListTemplate.append("</colgroup>");
        	prdListTemplate.append("<tbody>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<th scope=\"row\" style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">사업자 번호</th>");
        	prdListTemplate.append("<td style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; color: #333;\">").append(seller.getBrno()).append("</td>");
        	prdListTemplate.append("<th scope=\"row\" style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">상호</th>");
        	prdListTemplate.append("<td style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; color: #333;\">").append(seller.getDlrNm()).append("</td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<th scope=\"row\" style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">사업장 주소</th>");
        	prdListTemplate.append("<td style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; color: #333;\">").append(seller.getDlrAddr()).append("</td>");
        	prdListTemplate.append("<th scope=\"row\" style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">대표자</th>");
        	prdListTemplate.append("<td style=\"padding: 16px 22px; border-top: 1px solid #e3e3e3; text-align: left; font-size: 16px; color: #333;\">").append(seller.getDlgtNm()).append("</td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("</tbody>");
        	prdListTemplate.append("</table>");
        	prdListTemplate.append("</td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td style=\"height:60px;\"></td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td style=\"width:400px;text-align:left;font-size:18px;vertical-align:middle;font-weight:bold;color:#333;font-family:'돋움', Dotum, Arial, sans-serif;\">거래내역</td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td style=\"height:15px;line-height:1;\"></td>");
        	prdListTemplate.append("</tr>");
        	prdListTemplate.append("<tr>");
        	prdListTemplate.append("<td>");
	        prdListTemplate.append("<table style=\"width: 100%; border-top: 2px solid #ccc7c7; border-bottom: 1px solid #e3e3e3; table-layout: fixed; border-collapse: collapse;\">");
	        prdListTemplate.append("<colgroup>");
	        prdListTemplate.append("<col style=\"width: 14.8%;\" />");
	        prdListTemplate.append("<col style=\"width: 7%;\" />");
	        prdListTemplate.append("<col />");
	        prdListTemplate.append("<col style=\"width: 7%;\" />");
	        prdListTemplate.append("<col style=\"width: 12%;\" />");
	        prdListTemplate.append("<col style=\"width: 12%;\" />");
	        prdListTemplate.append("<col style=\"width: 12%;\" />");
	        prdListTemplate.append("<col style=\"width: 12%;\" />");
	        prdListTemplate.append("</colgroup>");
	        prdListTemplate.append("<thead class=\"border-all\">");
	        prdListTemplate.append("<tr>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">No</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">면세</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">상품명 / 옵션</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">수량</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">주문상태</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">판매금액</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">할인금액</th>");
	        prdListTemplate.append("<th scope=\"col\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">결제금액</th>");
	        prdListTemplate.append("</tr>");
	        prdListTemplate.append("</thead>");
	        prdListTemplate.append("");
	        prdListTemplate.append("<tbody class=\"border-all\">");
	        for(DealSttOrdInfoRVO ord : dealInfo.getDealSttOrdInfoList()){
	        	if(seller.getDlrId().equals(ord.getDlrId())) {
		        	prdListTemplate.append("<tr>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(DateUtil.toDateString("yyyy-MM-dd", ord.getOrdDtm())).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(ord.getTaxFreeGb()).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(ord.getPrdNm()).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(ord.getOrdQty()).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(ord.getOrdStsNm()).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(StringUtil.setComma(ord.getOrdAmt().toString())).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(StringUtil.setComma(ord.getDsnAmt().multiply(new BigDecimal("-1")).toString())).append("</td>");
		        	prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(StringUtil.setComma(ord.getRlOrdAmt().toString())).append("</td>");
		        	prdListTemplate.append("</tr>");
	        	}
	        }
	        prdListTemplate.append("</tbody>");
	        prdListTemplate.append("<tfoot class=\"border-all\">");
	        prdListTemplate.append("<tr>");
	        prdListTemplate.append("<td colspan=\"3\" style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #efffff\">총계</td>");
	        prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; color: #333; background: #efffff\"></td>");
	        prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; color: #333; background: #efffff\"></td>");
	        prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; color: #333; background: #efffff\">").append(StringUtil.setComma(seller.getTotalOrdAmt().toString())).append("</td>");
	        prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; color: #333; background: #efffff\">").append(StringUtil.setComma(seller.getTotalDsnAmt().toString())).append("</td>");
	        prdListTemplate.append("<td style=\"padding: 16px 5px; border: 1px solid #e3e3e3; border-bottom: 2px solid #e3e3e3; text-align: center; font-size: 16px; color: #333; background: #efffff\">").append(StringUtil.setComma(seller.getTotalRlOrdAmt().toString())).append("</td>");
	        prdListTemplate.append("</tr>");
	        prdListTemplate.append("</tfoot>");
	        prdListTemplate.append("</table>");
	        prdListTemplate.append("</td>");
	        prdListTemplate.append("</tr>");
        }

        // 결재내역 payListTemplate
        payListTemplate.append("<table style=\"width: 100%; border-top: 2px solid #ccc7c7; border-bottom: 1px solid #e3e3e3; table-layout: fixed; border-collapse: collapse;\">");
        payListTemplate.append("<colgroup>");
        payListTemplate.append("<col style=\"width: 22%;\" />");
        payListTemplate.append("<col />");
        payListTemplate.append("<col />");
        payListTemplate.append("<col style=\"width: 22%;\" />");
        payListTemplate.append("</colgroup>");
        payListTemplate.append("<thead class=\"border-all\">");
        payListTemplate.append("<tr>");
        payListTemplate.append("<th scope=\"col\" style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">주문결제일</th>");
        payListTemplate.append("<th scope=\"col\" style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">결제수단 및 할인내역</th>");
        payListTemplate.append("<th scope=\"col\" style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">결제상태</th>");
        payListTemplate.append("<th scope=\"col\" style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; font-weight: bold; color: #333; background: #fcfafa;\">결제/환불금액</th>");
        payListTemplate.append("</tr>");
        payListTemplate.append("</thead>");
        payListTemplate.append("<tbody class=\"border-all\">");
        for(DealSttPayInfoRVO pay : dealInfo.getDealSttPayInfoList()){
			payListTemplate.append("<tr><td style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(DateUtil.toDateString("yyyy.MM.dd", pay.getApvDtm())).append("</td>");
			payListTemplate.append("<td style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(pay.getPayMnsNm()).append("</td>");
			payListTemplate.append("<td style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(pay.getPayStsCdNm()).append("</td>");
			payListTemplate.append("<td style=\"padding: 16px 22px; border: 1px solid #e3e3e3; text-align: center; font-size: 16px; color: #333;\">").append(StringUtil.setComma(pay.getClaimAmt().toString())).append("</td></tr>");
        }
        payListTemplate.append("</tbody>");
        payListTemplate.append("</table>");

        
        String name = dealInfo.getOrdCstNm(); // mailSVO.getCustName()
        String ordId = dealInfo.getOrgOrdId();
        String ordDtm = DateUtil.toDateString("yyyy년 MM월 dd일", dealInfo.getOrdDtm());
        String payCmpDtm = DateUtil.toDateString("yyyy년 MM월 dd일", dealInfo.getPrntDtm());
        String totOrdCnt = Integer.toString(dealInfo.getDealSttOrdInfoList().size());
        String totOrdAmt = StringUtil.setComma(dealInfo.getTotalOrdAmt().toString());
        String totPayAmt = StringUtil.setComma(dealInfo.getDealSttPayInfoList().get(0).getSumClaimAmt().toString());


        //mailGWSVO.setMailId(getEmailId(id024));
        if(getEmailYn()) {
            mailGWSVO.setMailId(id024);
        } else {
            mailGWSVO.setMailId(idb024);
            title = title.replace("K쇼핑", "KT알파 쇼핑");
        }
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        mailGWSVO.setDetail("[$name]Ð" + name 
	        + "æ[$ordId]Ð" + ordId
	        + "æ[$nowDate]Ð" + DateUtil.toDateString("yyyy년 MM월 dd일 HH시 mm분")
	        + "æ[$title]Ð" + title 
	        + "æ[$ordDtm]Ð" + ordDtm 
	        + "æ[$payCmpDtm]Ð" + payCmpDtm 
	        + "æ[$prdListTemplate]Ð" + prdListTemplate.toString() 
	        + "æ[$payListTemplate]Ð" + payListTemplate.toString() 
	        + "æ[$totOrdCnt]Ð" + totOrdCnt 
	        + "æ[$totOrdAmt]Ð" + totOrdAmt 
	        + "æ[$totPayAmt]Ð" + totPayAmt
	        + mailSVO.getStaticInfo()
        );

        return mailGWSVO;
    }
    
    /**
     * 개인정보 수집 출처 안내 메일 세팅 : 270
     * @param mailCustomerSVO
     * @return
     */
    public MailGWSVO makePersnlInfoCllctNoty(MailSVO<?> mailSVO) {
        MailGWSVO mailGWSVO = new MailGWSVO();
        String title            = "KT알파 쇼핑";
        String text             = "개인정보 수집 출처 안내";
        
        mailGWSVO.setMailId(id270);
        
        mailGWSVO.setTitle(title);
        mailGWSVO.setContent(text);
        mailGWSVO.setReceiverName(mailSVO.getCustName());
        mailGWSVO.setReceiverEmail(mailSVO.getCustEmail());
        mailGWSVO.setCustId(mailSVO.getCustId());

        mailGWSVO.setReturnEmail(RETURN_EMAIL);
        mailGWSVO.setReserveTime("");
        
        mailGWSVO.setDetail("[$etc2]Ð" + getSnsTpCdNm(mailSVO.getSnsTpCd()));
        
        return mailGWSVO;        
    }
    
    private String getSnsTpCdNm(String snsTpCd) {
        
        String snsTpCdNm = "";
        
        if(SNS_TP_NAVER.equals(snsTpCd)) {
            snsTpCdNm = "네이버";
        }else if(SNS_TP_KAKAOTALK.equals(snsTpCd)) {
            snsTpCdNm = "카카오";
        }else if(SNS_TP_APPLE.equals(snsTpCd)) {
            snsTpCdNm = "Apple";
        }else if(SNS_TP_APPCRD.equals(snsTpCd)) {
            snsTpCdNm = "㈜핏콜라보";
        }
        return snsTpCdNm;
    }
    
}
