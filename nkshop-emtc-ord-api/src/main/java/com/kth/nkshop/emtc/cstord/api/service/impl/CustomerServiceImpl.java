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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.common.encrypt.PayboocAes256Cipher;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SnsAuthMainDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MemberIntegrationMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageAlphaPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PromotionMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageMapper;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.SimpleOrderStatusRVO;
import com.kth.nkshop.emtc.domain.cust.alliance.PayboocWithdrawalSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.*;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowIntegrationUser;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserIntegrationTargetUserSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserJoinOutRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowUserMappingSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

import static com.kth.nkshop.emc.common.util.CodeConstants.BZET_VIP_CD;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */

@Service
public class CustomerServiceImpl implements CustomerService{
	/* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private PromotionMapper promotionMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private GiftiShowMapper giftishowMapper;

    @Autowired
    private MypageMapper mypageMapper;

    @Autowired
    private SnsAuthMainDbMapper snsAuthMainDbMapper;

    @Autowired
    private MemberIntegrationMapper memberIntegrationMapper;

    @Autowired
    private AddressServiceImpl addressService;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private MypageAlphaPayMapper mypageAlphaPayMapper;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    @Autowired
    private CodeService codeService;

    @Autowired
    private AlphaPayService alphaPayService;

    @Autowired
    private MemberIntegrationService memberIntegrationService;
    
    @Autowired
    private PayboocAes256Cipher payboocAes256Cipher;

    @Autowired
    private RestTemplate restTemplate;

    // GW url 주소
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    // KT 3자 정보 제공 동의 URL
    @Value("${api.kt.grp.3rd.inf.ag.url}")
    private String ktGrp3RdInfAgUrl;

    @Autowired
    private RestUtil restUtil;

    @Value("${itgt.bzet}")
    private String itgtBzet;

    // 알파 회원
    private static final String DM_TP_CD_AP = "10";

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 기쇼로그관련
    private final String LINK_CLSF_VAL = "INTG"; // 연동 유형 값 (통합)
    private final String API_CD_VAL = "G1009 "; // API 코드
    private final String API_EXE_TP_VAL = "FO_INTG";    // API 실행 구분 값 (FO 통합)

    // 로그인 인증 구분 ( 웹, SNS )
    private static final String WEB = "00";
    private static final String SNS = "01";

    // APP 인증 이력 최대 개수
    private static final int APP_UUID_MAX_CNT = 3;

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public CustomerRVO searchCustomer(CustomerSVO customerSVO) {
        return customerMapper.searchCustomer(customerSVO);
    }

    /**
     * @param svo
     * @return
     */
    @Override
    public CustomerRVO searchCustomerByCstId(@Valid CustomerFindCstIdSVO svo) {
        return customerMapper.searchCustomerByCstId(svo);
    }

    /**
     * @param cstId
     * @return
     */
    @Override
    public String searchDlgCstIdByCstId(String cstId) {
        CustomerRVO customerRVO =  customerMapper.searchDlgCstIdByCstId(cstId);

        if(customerRVO != null) {
            if(customerRVO.getDlgCstId() != null) {
                return customerRVO.getDlgCstId();
            }else{
                LOG.info("searchDlgCstIdByCstId  customerRVO.getDlgCstId() null!!!!!!!!!!!!!!");
                return cstId;
            }
        }else{
            LOG.info("searchDlgCstIdByCstId customerRVO null!!!!!!!!!!!!!!");
            return cstId;
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public CustomerReceptionRVO searchCustomerReception(CustomerReceptionSVO customerSVO) {
        return customerMapper.searchCustomerReception(customerSVO);
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public CustomerRVO searchCustomer(String webId) {

        CustomerSVO customerSVO = new CustomerSVO();


        if (CommonUtil.nvl(webId).contentEquals("")) {
            return null;
        }
        else {

            customerSVO.setWebMmrId(webId);

            return customerMapper.searchCustomer(customerSVO);
        }
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public List<CustomerRVO> searchCustomerList(String webId) {

    	CustomerSVO 		customerSVO = new CustomerSVO();
    	List<CustomerRVO>	listResult	= new ArrayList<>();


    	if (CommonUtil.nvl(webId).contentEquals("")) {
    		return null;
    	}
    	else {

    		customerSVO.setWebMmrId(webId);

    		listResult = customerMapper.searchCustomerList(customerSVO);
    	}

    	return listResult;
    }

    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomerListByWebId(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public List<CustomerRVO> searchCustomerListByWebId(String webId) {

        CustomerSVO         customerSVO = new CustomerSVO();
        List<CustomerRVO>   listResult  = new ArrayList<>();


        if (CommonUtil.nvl(webId).contentEquals("")) {
            return null;
        }
        else {

            customerSVO.setWebMmrId(webId);

            listResult = customerMapper.searchCustomerListByWebId(customerSVO);
        }

        return listResult;
    }


    /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
     */
    @Override
    public List<CustomerRVO> searchCustomerEmailList(String email) {

    	CustomerSVO 		customerSVO = new CustomerSVO();
    	List<CustomerRVO>	listResult	= new ArrayList<>();


    	if (CommonUtil.nvl(email).contentEquals("")) {
    		return null;
    	} else {

    		customerSVO.setWebMmrId(email);

    		listResult = customerMapper.searchCustomerEmailList(customerSVO);
    	}

    	return listResult;
    }



    /**
     * @param customerFindSVO
     * @return
     */
    @Override
	public List<CustomerFindRVO> findCustomerId(@Valid CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerId(customerFindSVO);
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerIdForWithdrawal(@Valid CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerIdForWithdrawal(customerFindSVO);
    }

    /**
     * 통합회원 정보 조회 By CI
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerByCiForWithdrawal(CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerByCiForWithdrawal(customerFindSVO);
    }

    /**
     * 통합회원 정보 조회 By CI
     * @param customerFindSVO
     * @return
     */
    @Override
    public CustomerFindRVO findCustomerByCi(CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerByCi(customerFindSVO);
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerTvMemDormantCheck(@Valid CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerTvMemDormantCheck(customerFindSVO);
    }

    /**
     * @param customerFindSVO
     * @return
     */
    @Override
    public List<CustomerFindRVO> findCustomerIdForWithdrawalForSns(@Valid CustomerFindSVO customerFindSVO) {
        return customerMapper.findCustomerIdForWithdrawalForSns(customerFindSVO);
    }

    /**
     * @param customerFindSVO
     * @return
     */
    public List<CustomerFindRVO> findPhoneNo(@Valid String phoneNo) {
    	return customerMapper.findPhoneNo(phoneNo);
    }


     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#updateCustomerToken(com.kth.nkshop.emtc.domain.cst.customer.CustomerTokenSVO)
     */
    @Override
    public int updateCustomerToken(CustomerTokenSaveSVO customerTokenSaveSVO) {
        return customerMapper.updateCustomerToken(customerTokenSaveSVO);
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomerToken(com.kth.nkshop.emtc.domain.cst.customer.CustomerTokenSVO)
     */
    @Override
    public CustomerTokenRVO searchCustomerToken(CustomerTokenSVO customerTokenSVO) {
        return customerMapper.searchCustomerToken(customerTokenSVO);
    }

    /**
     * @param customerJoinSVO
     * @return
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean combineJoin(@Valid CustomerJoinSVO customerJoinSVO) throws RestException {

        customerJoinSVO.setTvMmrJnYn("N");
        if( !StringUtils.isEmpty( customerJoinSVO.getSaid())) {
            customerJoinSVO.setTvMmrJnYn("Y");
            if( customerJoinSVO.getSaid().indexOf("\"") > -1) {
                customerJoinSVO.setSaid(  StringUtils.replace( customerJoinSVO.getSaid(), "\"", ""));
            }

            if(null != customerJoinSVO.getSaid() && !"".equals(customerJoinSVO.getSaid()) && 40 < customerJoinSVO.getSaid().length()) {
                LOG.warn("ERROR : SAID 값이 잘못되었습니다. - " + customerJoinSVO.getSaid());
                return false;
            }
        }

        customerMapper.updateJoinCustomerMtr(customerJoinSVO);

        if (!StringUtils.isEmpty(customerJoinSVO.getPassword())) {
            customerJoinSVO.setPassword(passwordEncoder.encode(customerJoinSVO.getPassword()));
        }

        customerMapper.updateJoinCustomerDtl(customerJoinSVO);

        // 셋탑 박스를 통해 회원가입하는 경우 셋탑ID insert
        insertSettopBoxId(customerJoinSVO);

        // sns 간편 로그인 등록
        if (!StringUtils.isEmpty(customerJoinSVO.getSnsUsrId())) {
            socailLogin(customerJoinSVO);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean joinCustomer(CustomerJoinSVO customerJoinSVO) throws RestException {
    	
    	// 이미 회원가입되어 있는지 확인
    	CustomerFindSVO findSVO = new CustomerFindSVO();
        // 세션에 저장 한 CI 등록
        if(SessionUtil.getApCi() != null) {
            findSVO.setCi(SessionUtil.getApCi());

            /**
             * 회원통합에서 신규가입할 때는 통합 프로모션 및 통합 로직 실행 X
             */
            if(isEmpty(customerJoinSVO.getJoinType())) {
                GiftiShowUserIntegrationTargetUserSVO gsSvo = new GiftiShowUserIntegrationTargetUserSVO();
                gsSvo.setUserMdn(customerJoinSVO.getPhoneNo());
                gsSvo.setUserAuthCi(findSVO.getCi());

                // 기쇼 계정이 없을 경우 가입 가능여부 조회
                RestResponse<GiftiShowUserJoinOutRVO> gsJoinRvoRes =  memberIntegrationService.giftiShowUserJoinOut(gsSvo);

                // 기쇼 계정 가입 불가능인 경우
                if(gsJoinRvoRes.getResultCode().equals(HttpStatus.GONE.toString())) {
                    throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "기프티쇼 탈퇴 후 90일이 경과하지 않았습니다.");
                }
            }
        } else {
            // 페이북이 아니면 오류 발생
            if(customerJoinSVO.getSnsTpCd() == null || !customerJoinSVO.getSnsTpCd().equals("06")) {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST.toString(), "CI가 존재하지 않습니다.");
            }
        }
        /**
         * 회원통합에서 신규가입할 때는 통합 프로모션 및 통합 로직 실행 X
         */
        if(isEmpty(customerJoinSVO.getJoinType())) {
            if(customerMapper.findCustomerByCiForWithdrawal(findSVO).size() > 0) {
                throw new RestUnwatchedException(HttpStatus.BAD_REQUEST, "이미 가입된 회원 정보 입니다.");
            }
        }

        // 페이북은 고유회원여부 N으로 설정
        if(customerJoinSVO.getSnsTpCd() == null || !customerJoinSVO.getSnsTpCd().equals("06")) {
            customerJoinSVO.setUmmrYn("Y");
        } else {
            customerJoinSVO.setUmmrYn("N");
        }
    	
        CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();

        // 회원 가입시 Default 설정값 설정
        defaultSetJoinInfo(customerJoinSVO);

        customerJoinSVO.setTvMmrJnYn("N");

        if( !StringUtils.isEmpty( customerJoinSVO.getSaid())) {
            customerJoinSVO.setTvMmrJnYn("Y");
            if( customerJoinSVO.getSaid().indexOf("\"") > -1) {
                customerJoinSVO.setSaid(  StringUtils.replace( customerJoinSVO.getSaid(), "\"", ""));
            }

            if(40 < customerJoinSVO.getSaid().length()) {
                LOG.error("ERROR : SAID 값이 잘못되었습니다. - " + customerJoinSVO.getSaid());
                return false;
            }
        }

        customerMapper.insertJoinCustomerMtr(customerJoinSVO);

        if (StringUtils.isEmpty(customerJoinSVO.getWebMmrInflxPtTpCd())) {
        	if ("EC".equals(customerJoinSVO.getInstprId())) {
        		customerJoinSVO.setWebMmrInflxPtTpCd("EC");
        	}else{
        		customerJoinSVO.setWebMmrInflxPtTpCd("MC");
        	}
        }

        customerMapper.insertJoinCustomerDtl(customerJoinSVO);

        if ("MC".equals(customerJoinSVO.getInstprId())) {
        	customerJoinSVO.setAcpWayTpCd("03"); // 모바일
        } else {
        	customerJoinSVO.setAcpWayTpCd("04"); // 인터넷
        }

        customerMapper.insertJoinCustomerEtcDtl(customerJoinSVO);

        // 본인인증 CI 추가 ( 통합 이후 CI 필수 ) : 페이북은 예외
        if(customerJoinSVO.getSnsTpCd() == null || !customerJoinSVO.getSnsTpCd().equals("06")) {
            if(!StringUtil.isEmpty(findSVO.getCi())) {
                CustomerSVO ciSVO = new CustomerSVO();
                ciSVO.setCstId(customerJoinSVO.getCustId());
                ciSVO.setIpinCiNo(findSVO.getCi());
                ciSVO.setInstprId(customerJoinSVO.getInstprId());
                ciSVO.setMdfprId(customerJoinSVO.getMdfprId());
                customerMapper.updateIpinCiNo(ciSVO);
            } else {
                throw new RestException(HttpStatus.BAD_REQUEST, "회원정보를 찾을 수 없습니다.");
            }
        }

        BeanUtils.copyProperties(customerJoinSVO, custTelSVO);

        // 고객 연락처 저장
        insertCustomerTelno(custTelSVO);

        // Garbage 배송지 등록
        insertGarbageAddress(customerJoinSVO);

        // 셋탑 박스를 통해 회원가입하는 경우 셋탑ID insert
        insertSettopBoxId(customerJoinSVO);

        // 주문집계테이블 데이터 생성
        CustomerLoginHistorySVO customerLoginHistorySVO = new CustomerLoginHistorySVO();

        customerLoginHistorySVO.setInstprId(customerJoinSVO.getInstprId());
        customerLoginHistorySVO.setMdfprId(customerJoinSVO.getMdfprId());
        customerLoginHistorySVO.setCstId(customerJoinSVO.getCustId());
        customerLoginHistorySVO.setCnncMdaTpCd(customerJoinSVO.getInstprId().equals("EC") ? "61" : "62");

        customerMapper.updateCustomerRcntCnnc(customerLoginHistorySVO);

        String cstGdTpCd = "240";

        // 페이북은 해당 X
        if(customerJoinSVO.getSnsTpCd() == null || !customerJoinSVO.getSnsTpCd().equals("06")) {
            // -------------------------------------------
            // 회원등급 VIP 갱신
            // -------------------------------------------
            Map<String, Object> ocmMap = new HashMap<String, Object>();
            ocmMap.put("ALL_BZET_ID", itgtBzet);
            CustomerBzetInfo bzetInfo = memberIntegrationMapper.selectOrdCstLinkBzetCdM(ocmMap);

            cstGdTpCd = customerJoinSVO.getCstGdTpCd();

            /**
             * 회원통합에서 신규가입할 때는 통합 프로모션 및 통합 로직 실행 X
             */
            if(isEmpty(customerJoinSVO.getJoinType())) {
                if(!isEmpty(bzetInfo)) {
                    // 제휴업체 정보가 있을 경우, 통합전환 제휴등급 부여
                    Map<String, Object> bzetMap = new HashMap<String, Object>();
                    bzetMap.put("cstId", customerJoinSVO.getCustId());
                    bzetMap.put("bzetCode", itgtBzet);
                    bzetMap.put("cstGdTpCd", BZET_VIP_CD);
                    bzetMap.put("endDate", "20260228235959");
                    bzetMap.put("instprId", customerJoinSVO.getInstprId());
                    bzetMap.put("mdfprId", customerJoinSVO.getMdfprId());
                    int cnt = memberIntegrationMapper.insertBzetCstInfo(bzetMap);

                    if(cnt > 0) cstGdTpCd = BZET_VIP_CD;
                }

                // 통합전환 프로모션 지급 (흡수에서도 호출되지만 이미 받았을 경우 무시됨)
                CustomerSVO pSvo = new CustomerSVO();
                pSvo.setCstId(customerJoinSVO.getCustId());
                CustomerRVO pRvo = customerMapper.searchCurrentCstGrade(pSvo);

                CustomerFindSVO customerFindSVO = new CustomerFindSVO();
                customerFindSVO.setCi(findSVO.getCi());
                CustomerFindRVO rvo = customerMapper.findCustomerByCi(customerFindSVO);

                ProvideCouponSVO pcSvo = new ProvideCouponSVO();
                pcSvo.setIseCstId(rvo.getCustId());
                pcSvo.setEmYn(rvo.getEmYn());
                pcSvo.setCstGdTpCd(pRvo.getCstGdTpCd());
                pcSvo.setCstPstnClsCd(rvo.getCstPstnClsCd());
                CommonUtil.setSystemId(pcSvo);

                promotionService.provideGradeCoupon(pcSvo);
            }
        }

        // 프로모션 리워드 지급여부판단(쿠폰, 적립금)
        EventValidationSVO eventSVO = new EventValidationSVO();
        eventSVO.setInstprId(customerJoinSVO.getInstprId());
        eventSVO.setMdfprId(customerJoinSVO.getMdfprId());
        eventSVO.setCstId(customerJoinSVO.getCustId());
        eventSVO.setCstPstnClsCd("30");
        eventSVO.setBhvrTpDtlCd("11");
        eventSVO.setCstGdTpCd(cstGdTpCd);
        eventSVO.setServiceChannel(customerJoinSVO.getServiceChannel());
        eventSVO.setAppKind(customerJoinSVO.getAppKind());
        eventSVO.setDeviceType(customerJoinSVO.getDeviceType());
        promotionService.provideReward(eventSVO);

        // sns 간편 로그인 등록
        if (!StringUtils.isEmpty(customerJoinSVO.getSnsUsrId())) {
            customerJoinSVO.setJoinTryYn("Y");
            socailLogin(customerJoinSVO);
        }

        /**
         * 회원통합에서 신규가입할 때는 통합 프로모션 및 통합 로직 실행 X
         */
        if(isEmpty(customerJoinSVO.getJoinType())) {
            // 고유회원통합 이력저장 (대표계정의 정보)
            Map<String, Object> ocmMap 		= new HashMap<String, Object>();
            ocmMap.put("CST_INTG_YN", "Y");
            ocmMap.put("DLG_CST_ID", customerJoinSVO.getCustId());
            ocmMap.put("CST_ID", customerJoinSVO.getCustId());
            ocmMap.put("INSTPR_ID", customerJoinSVO.getInstprId());
            ocmMap.put("MDFPR_ID", customerJoinSVO.getMdfprId());

            memberIntegrationMapper.insertOrdCstUmmrIntgH(ocmMap);

            // 기프티쇼 연동 로그 적재
            GiftiShowLogSVO logSVO = new GiftiShowLogSVO();

            try {
                String gftsLogNo = giftishowMapper.selectLogNo();

                logSVO.setGftsLogNo(gftsLogNo);							        // 기프티쇼 로그 번호
                logSVO.setLinkClsfVal(LINK_CLSF_VAL);   // 연동유형값
                logSVO.setApiCdVal(API_CD_VAL);									// API 코드값
                logSVO.setApiExeTpVal(API_EXE_TP_VAL);	// API 실행구분값
                logSVO.setCstId(customerJoinSVO.getCustId());					            // 고객ID
                CommonUtil.setSystemId(logSVO);
            } catch(Exception e) {
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼 통합 연동 중 오류가 발생했습니다.");
            }

            // 기프티쇼 통합 작업 시작
            try {
                // 기프티쇼에 통합 전환 정보 연동
                GiftiShowUserMappingSVO mpIfSvo = new GiftiShowUserMappingSVO();
                mpIfSvo.setIntgUserNo(customerJoinSVO.getCustId());
                mpIfSvo.setUserName(customerJoinSVO.getCustNm());
                mpIfSvo.setUserAuthCi(findSVO.getCi());
                mpIfSvo.setUserSex(customerJoinSVO.getGnrTpCd().equals("1") ? "M" : "W");
                mpIfSvo.setUserBirthday(customerJoinSVO.getBirDate());
                mpIfSvo.setUserMdn(customerJoinSVO.getPhoneNo());

                // 알파 흡수 & 통합 정보 추가
                List<GiftiShowIntegrationUser> userList = new ArrayList<>();
                GiftiShowIntegrationUser user = new GiftiShowIntegrationUser();
                user.setUserNo(customerJoinSVO.getCustId());
                user.setDmTpCd(DM_TP_CD_AP);
                user.setDlgYn("Y");
                userList.add(user);

                mpIfSvo.setUserList(userList);

                logSVO.setReqsTrnsMsgCnn(objectMapper.writeValueAsString(mpIfSvo));

                RestResponse<Void> rvo = memberIntegrationService.giftiShowUserMappingInfo(mpIfSvo);

                logSVO.setAnsCdVal(rvo.getResultCode());
                logSVO.setAnsMsgCnn(rvo.getResultMessage());
                // 기프티쇼 연동 로그 저장
                giftishowMapper.insertGiftiShowL(logSVO);

                if(rvo == null || !rvo.getResultCode().equals("0000")) {
                    throw new RestException("기프티쇼 통합 연동 중 오류가 발생했습니다.");
                }
            } catch(Exception e) {
                logSVO.setAnsCdVal("9999");
                logSVO.setAnsMsgCnn(e.getMessage());
                giftishowMapper.insertGiftiShowL(logSVO);
                throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼 통합 연동 중 오류가 발생했습니다.");
            }
        }

        return true;
    }

    public void insertSettopBoxId(CustomerJoinSVO customerJoinSVO) {

    	// 셋탑 아이디가 있고 모바일이라면
    	if (!StringUtils.isEmpty(customerJoinSVO.getSaid()) && "MC".equals(customerJoinSVO.getInstprId())) {
            customerJoinSVO.setSapw(passwordEncoder.encode(customerJoinSVO.getSapw()));

        	if( customerJoinSVO.getSaid().indexOf("\"") > -1) {
        		customerJoinSVO.setSaid(  StringUtils.replace( customerJoinSVO.getSaid(), "\"", ""));
        	}

            if( customerJoinSVO.getSaid().indexOf("\"") > -1) {
            	customerJoinSVO.setSaid(  StringUtils.replace( customerJoinSVO.getSaid(), "\"", ""));
            }

    		customerMapper.insertSettopBoxId(customerJoinSVO);
    	}

    }

    /**
     * @param customerJoinSVO
     * @throws RestException
     */
    public void socailLogin(CustomerJoinSVO customerJoinSVO) throws RestException {
        SocialLoginSVO svo  = new SocialLoginSVO();

        svo.setCstId(customerJoinSVO.getCustId());
        svo.setSnsUsrId(customerJoinSVO.getSnsUsrId());
        svo.setDsyUsrNm(customerJoinSVO.getDsyUsrNm());
        svo.setPrflAddrVal(customerJoinSVO.getPrflAddrVal());
        svo.setImgAddrVal(customerJoinSVO.getImgAddrVal());
        svo.setAccsTokenVal(customerJoinSVO.getAccsTokenVal());
        svo.setUpdTokenVal(customerJoinSVO.getUpdTokenVal());
        svo.setAccsTokenExprTimeVal(customerJoinSVO.getAccsTokenExprTimeVal());
        svo.setScrtCdVal(customerJoinSVO.getScrtCdVal());
        svo.setSnsTpCd(customerJoinSVO.getSnsTpCd());
        svo.setInstprId(customerJoinSVO.getInstprId());
        svo.setMdfprId(customerJoinSVO.getMdfprId());

        // 앱카드 추가
        svo.setTransNo(customerJoinSVO.getTransNo());
        svo.setToken(customerJoinSVO.getToken());
        svo.setAuthToken(customerJoinSVO.getAuthToken());
        svo.setCi(customerJoinSVO.getCi());
        svo.setDi(customerJoinSVO.getDi());
        //svo.setPhoneNo(customerJoinSVO.getPhoneNo());
        //svo.setNation(customerJoinSVO.getNation());
        //svo.setEmail(customerJoinSVO.getEmail() == null ? customerJoinSVO.getCustEmail() : customerJoinSVO.getEmail());
        svo.setBirthday(customerJoinSVO.getBirDate());
        //svo.setGender(customerJoinSVO.getGender());

        // 회원가입시도여부가 Y이면 SNS 가입여부를 Y로 설정해준다.
        if(customerJoinSVO.getJoinTryYn().equals("Y")) {
            svo.setSnsMmrJnYn("Y");
            svo.setLnkTpCd("JOIN");
        } else {
            svo.setSnsMmrJnYn("N");
            svo.setLnkTpCd("LINK");
        }

        snsAuthService.mergeSocialLoginInfo(svo);
    }

    /**
     * @param custTelSVO
     */
    @Override
    public void insertCustomerTelno(CustomerTelNoSVO custTelSVO) {
        customerMapper.insertJoinCustomerTelno(custTelSVO);
    }
/*
    @Override
    public void insertCustomerTelno(String custId, String webMmrId, String phoneNo) {

        CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();

        custTelSVO.setCustId(custId);
        custTelSVO.setWebMmrId(webMmrId);
        custTelSVO.setPhoneNo(phoneNo);

        customerMapper.insertJoinCustomerTelno(custTelSVO);
    }
*/
    @Override
    public void deleteCustomerTelno(String custId) {

        CustomerTelNoSVO        custTelSVO      = new CustomerTelNoSVO();

        custTelSVO.setCustId(custId);

        customerMapper.deleteCustomerTelno(custTelSVO);
    }

    /**
     * [메소드 설명] 회원 가입시 Default 가바지 배송지 데이터를 넣는다.
     */
    public void insertGarbageAddress(CustomerJoinSVO customerJoinSVO) {

        CustomerDeliveryAddressDetailAddSVO custAddrSVO = new CustomerDeliveryAddressDetailAddSVO();
        String phoneNo      = customerJoinSVO.getPhoneNo();

        // KSHOPSR-9546 핏콜 서비스 도입 : 앱카드 회원가입 주소 추가
        // TOBE에서는 앱카드 기본 배송지 정보 처리 화면이 없음으로 주석처리
//        if(StringUtil.isNotEmpty(customerJoinSVO.getSnsTpCd()) && customerJoinSVO.getSnsTpCd().equals("05") && customerJoinSVO.getBscAddrYn().equals("Y")) {
//            custAddrSVO.setBscAddrYn(customerJoinSVO.getBscAddrYn());
//            custAddrSVO.setAddrChcClsfCd(customerJoinSVO.getAddrChcClsfCd());
//            custAddrSVO.setInputZipNo(customerJoinSVO.getInputZipNo());
//            custAddrSVO.setInputBscAddr(customerJoinSVO.getInputBscAddr());
//            custAddrSVO.setInputDtlAddr(customerJoinSVO.getInputDtlAddr());
//            custAddrSVO.setRnmZipNo(customerJoinSVO.getRnmZipNo());
//            custAddrSVO.setRnmBscAddr(customerJoinSVO.getRnmBscAddr());
//            custAddrSVO.setRnmDtlAddr(customerJoinSVO.getRnmDtlAddr());
//            custAddrSVO.setLnmZipNo(customerJoinSVO.getLnmZipNo());
//            custAddrSVO.setLnmBscAddr(customerJoinSVO.getLnmBscAddr());
//            custAddrSVO.setLnmDtlAddr(customerJoinSVO.getLnmDtlAddr());
//            custAddrSVO.setZipNo(customerJoinSVO.getZipNo());
//            custAddrSVO.setDlvBscAddr(customerJoinSVO.getDlvBscAddr());
//            custAddrSVO.setDlvDtlAddr(customerJoinSVO.getDlvDtlAddr());
//            custAddrSVO.setWhlAddr(customerJoinSVO.getWhlAddr());
//        } else {
//        	custAddrSVO.setInputZipNo("999998");
//            custAddrSVO.setBscAddrYn("Y");
//            custAddrSVO.setAddrChcClsfCd("1");
//        }
        custAddrSVO.setInputZipNo("999998");
        custAddrSVO.setBscAddrYn("Y");
        custAddrSVO.setAddrChcClsfCd("1");

        custAddrSVO.setCstId(customerJoinSVO.getCustId());
        custAddrSVO.setUseYn("Y");
        custAddrSVO.setDlvAddrTpCd("100");
        custAddrSVO.setCngMblTelno(customerJoinSVO.getPhoneNo());
        custAddrSVO.setInstprId(customerJoinSVO.getInstprId());
        custAddrSVO.setMdfprId(customerJoinSVO.getMdfprId());
        custAddrSVO.setSafetyHdlvAddrYn("N");
        custAddrSVO.setSafetyHdlvUseYn("N");
        
        if (phoneNo.length() == 10) { // 전체 10자리 휴대폰 번호일 경우
            custAddrSVO.setCngMblIfyTelno(phoneNo.substring(0, 3));
            custAddrSVO.setCngMblTelofTelNo(phoneNo.substring(3, 6));
            custAddrSVO.setCngMblEchTelNo(phoneNo.substring(6, 10));
        }
        else { // 전체 11자리 휴대폰 번호일 경우
            custAddrSVO.setCngMblIfyTelno(phoneNo.substring(0, 3));
            custAddrSVO.setCngMblTelofTelNo(phoneNo.substring(3, 7));
            custAddrSVO.setCngMblEchTelNo(phoneNo.substring(7, 11));
        }

        if (CommonUtil.nvl(customerJoinSVO.getCustNm()).contentEquals("")) {
            custAddrSVO.setCngNm(customerJoinSVO.getCustEngNm());
        } else {
            custAddrSVO.setCngNm(customerJoinSVO.getCustNm());
        }

        addressService.addDeliveryAddresstDetail(custAddrSVO);
    }

    /**
    * [메소드 설명] 회원 가입시 Default 설정값을 넣어준다.
    */
    public void defaultSetJoinInfo(CustomerJoinSVO customerJoinSVO) {

        /*생일구분코드 default*/

        if (!CommonUtil.nvl(customerJoinSVO.getBryTpCd()).contentEquals("")) {
            customerJoinSVO.setBryTpCd("1");
        }

        /*국가코드 default 작업 NAT_TP_CD 0082*/
        if (CommonUtil.nvl(customerJoinSVO.getNptTpCd()).contentEquals("")) {
            customerJoinSVO.setNptTpCd("0082");
        }

        /* 현재 달이 홀수면 1 짝수달이면 2로 SQ_ORD_CST_M_01 / SQ_ORD_CST_M_02 시쿼스명*/
        customerJoinSVO.setCalendarSq((DateUtil.getNowMonth() % 2 == 0) ? "2" : "1");

        // 기쇼 신규 생성 케이스는 암호화 패스
        if(customerJoinSVO.getJoinType() == null || customerJoinSVO.getJoinType().equals("00")) {
            /*패스워드 암호화*/
            if (!StringUtils.isEmpty(customerJoinSVO.getPassword())) {
                customerJoinSVO.setPassword(passwordEncoder.encode(customerJoinSVO.getPassword()));
            }
        }

        // 고객가입동의여부 및 정보동의여부
        customerJoinSVO.setCustJoinAgreementYn("Y");
        // customerJoinSVO.setInfoAgreementYn("Y");
    }

    /**
     * @param customerPasswordSVO
     * @return
     */
    @Override
	public boolean verifyPassword(CustomerPasswordSVO customerPasswordSVO) {

        CustomerRVO customerRVO = new CustomerRVO();
        boolean     bResult     = false;
        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(customerPasswordSVO.getWebMmrId());
        customerSVO.setUmmrYn(customerPasswordSVO.getUmmrYn());

        if(!isEmpty(customerPasswordSVO.getWtwYn())) {
            customerSVO.setWtwYn(customerPasswordSVO.getWtwYn());
        }

        customerRVO = searchCustomer(customerSVO);
        
        if(customerRVO != null && StringUtil.isNotEmpty(customerRVO.getPassword())) {
	        String encodedPassword = customerRVO.getPassword();
	
	        if(encodedPassword.length() != 128) {
	            encodedPassword = encodedPassword.trim().toUpperCase();
	        }
	
	        if (!CommonUtil.nvl(customerRVO).contentEquals("")) {
	            bResult     = passwordEncoder.matches(customerPasswordSVO.getPassword(), encodedPassword);
	        }
        }
        return bResult;
    }

    /**
     * @TODO 패스워드를 검증하고 ERROR COUNT 를 증가 혹은 초기화 시키고 에러 카운트를 반환한다.
     * @param customerPasswordSVO
     * @return
     */
    @Override
    public int checkPassword(CustomerPasswordSVO customerPasswordSVO) {

        CustomerRVO         customerRVO         = new CustomerRVO();
        CustomerPwdErrSVO   customerPwdErrSVO   = new CustomerPwdErrSVO();
        boolean             bResult             = false;
        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(customerPasswordSVO.getWebMmrId());

        if (!CommonUtil.nvl(customerPasswordSVO.getPrInfoSprnYn()).contentEquals("") && customerPasswordSVO.getPrInfoSprnYn().equalsIgnoreCase("Y")) {
            customerSVO.setPrInfoSprnYn("Y");
            customerPwdErrSVO.setPrInfoSprnYn("Y");

        }else {
            customerSVO.setUmmrYn(customerPasswordSVO.getUmmrYn());
        }

        customerRVO = searchCustomer(customerSVO);

        if (!CommonUtil.nvl(customerRVO).contentEquals("")) {
            bResult     = passwordEncoder.matches(customerPasswordSVO.getPassword(), customerRVO.getPassword());
        }

        BeanUtils.copyProperties(customerPasswordSVO, customerPwdErrSVO);

        if (bResult) {
            customerPwdErrSVO.setInitYn("Y");
        } else {
            customerPwdErrSVO.setInitYn("N");
        }

        return updatePasswordErrCnt(customerPwdErrSVO);
    }



    /**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    @Override
	public boolean changePassword(CustomerPasswordChangeSVO customerPCSVO){

        CustomerPasswordSVO customerPasswordSVO     = new CustomerPasswordSVO();
        boolean             bResult                 = false;

        customerPasswordSVO.setWebMmrId(customerPCSVO.getWebMmrId());
        customerPasswordSVO.setPassword(customerPCSVO.getPassword());

        // 패스워드 검증
        if (verifyPassword(customerPasswordSVO)) {
            // 패스워드 업데이트
            customerPCSVO.setNewPassword(passwordEncoder.encode(customerPCSVO.getNewPassword()));
            customerMapper.updatePassword(customerPCSVO);

            bResult     = true;
        }

        return bResult;
    }

    /**
     * 비밀번호 변경일자 최신화
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public boolean updatePasswordModifyDtm(CustomerSVO svo) {
        return customerMapper.updatePasswordModifyDtm(svo) > 0;
    }

    /**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    @Override
	public boolean changeSaPassword(CustomerSettopPasswordSVO customerSPSVO) throws RestException {
        boolean             bResult                 = false;

        // 패스워드 검증
        if (verifySaPassword(customerSPSVO)) {
            // 패스워드 업데이트
        	customerSPSVO.setSapw(passwordEncoder.encode(customerSPSVO.getSapw()));
        	customerSPSVO.setNowSapw(passwordEncoder.encode(customerSPSVO.getNowSapw()));
            customerMapper.updateSaPassword(customerSPSVO);

            bResult     = true;
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "TV 비밀번호가 다릅니다.");
        }

        return bResult;
    }

    /**
     * @param customerPasswordSVO
     * @return
     */
	public boolean verifySaPassword(CustomerSettopPasswordSVO customerSPSVO) {

        CustomerRVO customerRVO = new CustomerRVO();
        boolean     bResult     = false;

        customerRVO = customerMapper.selectSettopInfo(customerSPSVO);

        if (!CommonUtil.nvl(customerRVO).contentEquals("")) {
        	bResult = passwordEncoder.matches(customerSPSVO.getNowSapw(), customerRVO.getSapw());
        }

        return bResult;
    }

    /**
     * @설명 custNm 또는 custEngNm 두개 중 하나 필수값 체크
     * @return
     */
    public void chkCustNmValid(String cstNm, String cstEngNm) throws RestException {

        if (CommonUtil.nvl(cstNm).contentEquals("")
                && CommonUtil.nvl(cstEngNm).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "custNm 또는 custEngNm 둘중 하나의 값을 필수값입니다.");
        }
    }

    /**
     * @설명 14세 이하 회원의 가입여부 체크
     * @return
     */
    public void chkBirthValid(String birth) throws RestException {
        // 생년월일 파싱
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate birthDate = LocalDate.parse(birth, formatter);

        // 오늘 날짜
        LocalDate today = LocalDate.now();

        // 나이 계산
        int age = Period.between(birthDate, today).getYears();

        // 14세 이하인지 반환
        if(age <= 14) {
            throw new RestException(HttpStatus.BAD_REQUEST, "14세 이하는 가입할 수 없습니다.");
        }
    }

    /**
     * @param svo
     * @return
     */
    @Override
    public int updatePasswordErrCnt(@Valid CustomerPwdErrSVO svo) {

        customerMapper.updateErrCnt(svo);

        CustomerRVO customerRVO         = new CustomerRVO();
        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(svo.getWebMmrId());

        if (!CommonUtil.nvl(svo.getPrInfoSprnYn()).contentEquals("") && svo.getPrInfoSprnYn().equalsIgnoreCase("Y")) {
            customerSVO.setPrInfoSprnYn("Y");
        }else {
            customerSVO.setUmmrYn(svo.getUmmrYn());
        }

        customerRVO = searchCustomer(customerSVO);

        int             nErrCnt         = 0;

        if(customerRVO != null) {
            nErrCnt     = customerRVO.getPwdErrCnt();
        }

        return nErrCnt;
    }

    /**
     * @param svo
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Boolean deleteCustomerInfo(@Valid CustomerDeleteSVO svo) throws RestException {

        SocialLogoutSVO     snsSvo      = new SocialLogoutSVO();
        boolean bResult     = false;
        int     nOrderCount = 0; /* 주문 진행 건 */
        int     nCounselCount = 0; /* 상담 진행 건 */
        int     nCstSCount = 0; /* CS 진행 건 */

        svo.setWtwYn("Y");

        nOrderCount     = customerMapper.getOrderCount(svo);
        nCounselCount   = customerMapper.getCounselCount(svo);
        nCstSCount   = customerMapper.getCstSCount(svo);

        LOG.info("deleteCustomerInfo - nOrderCount : {} ,  nCounselCount : {},  nCstSCount : {}", nOrderCount, nCounselCount, nCstSCount);

        /*이용중인 서비스 조회 후 내역이 존재하는 경우 예외처리*/
        if (nOrderCount <= 0 && nCounselCount <= 0 && nCstSCount <=0) {
            
            /* 통합 고객인지 체크 - 대표 고객 아이디로 조회 시 1건 이상의 정보가 있는 고객 */
            List<CustomerRVO>   listResult  = new ArrayList<>();
            listResult = customerMapper.searchDLGCustomerList(svo.getCustId());

            LOG.info("deleteCustomerInfo >>> searchDLGCustomerList - listResult size : {}", listResult == null ? 0 : listResult.size());

            if(listResult != null && listResult.size() > 1) { /* 통합 회원 */

                for(int i=0; i < listResult.size(); i++) {

                    String cst_id = listResult.get(i).getCustId();
                    LOG.info("searchDLGCustomerList - cst_id : {}", cst_id);

                    svo.setCustId(cst_id);
                    bResult = customerMapper.deleteCustomerInfo(svo) > 0;
                    LOG.info("deleteCustomerInfo - bResult : {}", bResult);

                    // 소셜 계정 삭제
                    /*snsSvo.setCstId(cst_id);
                    snsAuthService.socialLogout(snsSvo); 요청에 의해 회원탈퇴시 SNS 정보 삭제 안함 */
                }

            }else { /* 기존 로직 - 일반 , 일반(다수 계정연결), SNS */
                bResult = customerMapper.deleteCustomerInfo(svo) > 0;

                // 소셜 계정 삭제
                /*snsSvo.setCstId(svo.getCustId());
                snsAuthService.socialLogout(snsSvo);요청에 의해 회원탈퇴시 SNS 정보 삭제 안함 */

            }

            // 알파페이 회원인 경우 회원 탈퇴처리
            if(bResult) {
                try {
                    String cstId = svo.getCustId();
                    AlphaPayCstCtlVO alphaPayCstCtlSVO = new AlphaPayCstCtlVO();
                    alphaPayCstCtlSVO.setCstId(cstId);
                    AlphaPayCstCtlVO alphaPayCstCtlRVO = alphaPayService.getBrandPayCtl(alphaPayCstCtlSVO);

                    if(alphaPayCstCtlRVO != null) {
                        String wtwYn = alphaPayCstCtlRVO.getWtwYn();

                        if("N".equalsIgnoreCase(wtwYn)) {
                            AlphaPayCommonSVO alphaPayCommonSVO = new AlphaPayCommonSVO();
                            alphaPayCommonSVO.setCustomerKey(cstId);
                            AlphaPayWithdrawRVO alphaPayWithdrawRVO = alphaPayService.customerRemove(alphaPayCommonSVO);

                            LOG.info("알파페이 회원 탈퇴 완료 | {}", alphaPayWithdrawRVO);
                        }
                    }
                } catch (RestException re) {
                    StackTraceElement[] stes = re.getStackTrace();
                    LOG.error("알파페이 회원 탈퇴처리 오류 | RestException");
                    for(StackTraceElement str : stes) {
                        LOG.error(com.kth.nkshop.emc.common.util.StringUtil.defaultString(str));
                    };

                    bResult = false;
                    return bResult;
                }

            	/*AlphaPayCustomerInfoRVO payCtlRvo = mypageAlphaPayMapper.getAlphaPayCtl(svo.getCustId());
            	// 알파페이 회원이면서 미탈퇴인 경우
            	if(payCtlRvo != null && StringUtil.isNotEmpty(payCtlRvo.getWpayCstKey()) && CodeConstants.YN_N.equals(payCtlRvo.getWtwYn())){
        			AlphaPaySchMemSVO alphaPaySchMemSVO = new AlphaPaySchMemSVO();
    				alphaPaySchMemSVO.setUserId(payCtlRvo.getCstId());
    				alphaPaySchMemSVO.setWpayUserKey(payCtlRvo.getWpayCstKey());
    				alphaPaySchMemSVO.setCi(StringUtil.defaultString(payCtlRvo.getWpayCiNo(),""));
    				try {
						// 알파페이 탈퇴 호출
    					RestResponse<AlphaPaySchMemRVO> restResponse = (RestResponse<AlphaPaySchMemRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/memunreg", alphaPaySchMemSVO, RestResponse.class, restUtil.getHeader()).getBody();
    					// 탈퇴 저장 로직 추가 2022-06-16
    					AlphaPaySchMemRVO rvo = objectMapper.convertValue(restResponse.getData(), AlphaPaySchMemRVO.class);

    			    	if(rvo != null) {
    			    		if(!CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(rvo.getResultCode())) {
    			    			throw new RestException(HttpStatus.BAD_REQUEST, rvo.getResultMsg());
    			    		} else {
    			    			// 탈퇴 여부 저장
    			    			AlphaPayCtlSVO ctlSvo = new AlphaPayCtlSVO();
    			    			ctlSvo.setCstId(svo.getCustId());
    			    			ctlSvo.setWtwYn(CodeConstants.YN_Y);
    			    			ctlSvo.setMdfprId(svo.getMdfprId());
    			    			bResult = mypageAlphaPayMapper.updateAlphaPayCtl(ctlSvo) > 0;
    			    			LOG.info("updateAlphaPayCtl - bResult : {}", bResult);
    			    		}
    			    	}
    				} catch (RestException e) {
						// TODO Auto-generated catch block
    					bResult = false;
    					return bResult;
					}
            	}*/
                
                // 제휴 서비스 해제 (페이북)
                if(StringUtil.isNotEmpty(svo.getAllianceYn()) && CodeConstants.YN_Y.equals(svo.getAllianceYn())) {
                	LOG.info("페이북 !!!!! 탈퇴");
                	try {
    	            	// 페이북
    	            	if("06".equals(svo.getSnsTpCd())) {
    	            		// 페이북 연동 해제 처리
    	            		Map<String, String> paramMap = new HashMap<String, String>();
    	            		paramMap.put("pybcCdhdNo", svo.getSnsUsrId());
    	            		paramMap.put("timestamp", DateUtil.getLocalDateTime("yyyyMMddHHmmss"));
    	            		JSONObject jsonObject = new JSONObject(paramMap);
    	            		LOG.info("encData="+jsonObject.toString());
    	            		String payboocEncrypt = payboocAes256Cipher.encrypt(jsonObject.toString());
    	            		
    	            		PayboocWithdrawalSVO payboocSVO = new PayboocWithdrawalSVO();
    	            		payboocSVO.setEncData(payboocEncrypt);
    	            		LOG.info("encData="+payboocEncrypt);
    	            		RestResponse<?> payboocWithdrawal = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/cust/alliance/paybooc/withdrawal", payboocSVO, RestResponse.class, restUtil.getHeader()).getBody();
    	            		if(!"200".equals(payboocWithdrawal.getResultCode())) {
    	            			throw new RestException(HttpStatus.BAD_REQUEST, "페이북 서비스 해제에 실패 하였습니다.");
    	                    }
    	            	}
                	} catch (RestException re) {
                        StackTraceElement[] stes = re.getStackTrace();
                        LOG.error("제휴사 회원 탈퇴처리 오류 | RestException");
                        for(StackTraceElement str : stes) {
                            LOG.error(com.kth.nkshop.emc.common.util.StringUtil.defaultString(str));
                        };

                        bResult = false;
                        return bResult;
                    }
                }
            }
        }

        return bResult;
    }

    /**
     * @param customerRMRKSVO
     * @return
     */
    @Override
    public List<CustomerRMRKRVO> searchCustomerRMRK(@Valid CustomerRMRKSVO customerRMRKSVO) {
        return customerMapper.searchCustomerRMRK(customerRMRKSVO);
    }

    /**
     * @param customerSVO
     * @return
     */
    @Override
    public boolean noChangePassword(@Valid CustomerSVO customerSVO) {
        return customerMapper.noChangePassword(customerSVO) > 0;
    }

    /**
     * @param svo
     * @return
     */
    @Override
    public boolean resetPassword(@Valid CustomerPasswordResetSVO svo) {

        svo.setNewPassword(passwordEncoder.encode(svo.getNewPassword()));

        // block 고객 비밀번호 업데이트 시 block 해제
        CustomerSVO customerSVO = new CustomerSVO();
        customerSVO.setWebMmrId(svo.getWebMmrId());

        int count = customerMapper.searchBlockCustomer(customerSVO);

        if (count > 0) {
        	customerMapper.updateBlockCustomer(customerSVO);
        }

        boolean result = customerMapper.updatePassword(svo) > 0;

        // KSHOPSR-8946 비밀번호 초기화 시 SNS계정 (삭제) 초기화 오류 (초기화의 경우 session에 고객id가 존재 하지 않아 비밀번호 변경 성공시 계정 삭제 처리)
        if(result) {
	        SocialLogoutSVO logoutSVO = new SocialLogoutSVO();
	        logoutSVO.setCstId(svo.getCstId());
	        logoutSVO.setSnsTpCd("");
	        snsAuthService.socialLogout(logoutSVO);
        }

        return result;
    }

    /**
     * @return
     */
    public List<CustomerGradeRVO> searchCustomerGrade(GradeBenefitSVO svo) {
        List<CustomerGradeRVO> gradeList = customerMapper.searchCustomerGrade();
        for(CustomerGradeRVO grade : gradeList) {
            svo.setCstGdTpCd(grade.getCstGdTpCd());

            svo.setCpnTpCd("10");   // 일반쿠폰
            List<CouponRVO> cpnRvo = promotionService.getGradeBenefitCouponList(svo);
            if(cpnRvo != null && cpnRvo.size() > 1) {
            	for(int i=0; i<cpnRvo.size(); i++) {
                	for(int j=i+1; j<cpnRvo.size(); j++) {
                		if(cpnRvo.get(i).getCpnId().equals(cpnRvo.get(j).getCpnId())) {
                			cpnRvo.remove(j);
                			cpnRvo.get(i).setMultipleCount(cpnRvo.get(i).getMultipleCount() + 1);
                		}
                	}
                }
            }
//          grade.setCouponList(promotionService.getGradeBenefitCouponList(svo));
            grade.setCouponList(cpnRvo);
            svo.setCpnTpCd("20");   // 중복쿠폰
            List<CouponRVO> dupCpnRvo = promotionService.getGradeBenefitCouponList(svo);
            for(int i=0; i<dupCpnRvo.size(); i++) {
            	for(int j=i+1; j<dupCpnRvo.size(); j++) {
            		if(dupCpnRvo.get(i).getCpnId().equals(dupCpnRvo.get(j).getCpnId())) {
            			dupCpnRvo.remove(j);
            			dupCpnRvo.get(i).setMultipleCount(dupCpnRvo.get(i).getMultipleCount() + 1);
            		}
            	}
            }
//          grade.setDuplicateCouponList(promotionService.getGradeBenefitCouponList(svo));
            grade.setDuplicateCouponList(dupCpnRvo);
        }
        return gradeList;
    }

    /**
     * @param svo
     * @return
     */
    public CustomerGradeStandardRVO searchGradeStandard(GradeBenefitSVO svo) {
        // 다음 고객등급반영일 조회
        CustomerGradeStandardRVO gradeStandardRvo = customerMapper.searchGradeStandard(svo);
        if(null == gradeStandardRvo) {
            gradeStandardRvo = customerMapper.searchGradeStandardAll();
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        Calendar cal = Calendar.getInstance();

        // 다음등급 반영일
        cal.setTime(gradeStandardRvo.getCstGdApDate());
        cal.add(Calendar.MONTH, 3);

        Date nextCstGdApDate = cal.getTime();
        gradeStandardRvo.setNextCstGdApDate(nextCstGdApDate);

        // 등급산정기준일
        cal.setTime(nextCstGdApDate);
        cal.set(Calendar.DATE, 15);

        cal.add(Calendar.MONTH, -1);
        Date stdClDtm = cal.getTime();
        gradeStandardRvo.setStdClDtm(stdClDtm);

        cal.add(Calendar.MONTH, -6);
        Date stdBgnDtm = cal.getTime();
        gradeStandardRvo.setStdBgnDtm(stdBgnDtm);

        // 산정기간 내 주문건수 및 주문금액 조회
        MypageOrderStatusSVO orderSvo = new MypageOrderStatusSVO();
        orderSvo.setCstId(svo.getCstId());
        orderSvo.setSchSttDt(sdf.format(stdBgnDtm));
        orderSvo.setSchEndDt(sdf.format(stdClDtm));
        SimpleOrderStatusRVO orderRvo = mypageOrderService.getOrderStatusForUpgrade(orderSvo);

        if(null != orderRvo) {
            int overOrdCnt = gradeStandardRvo.getOrdCnt() - orderRvo.getTotalCnt();
            gradeStandardRvo.setOverOrdCnt(overOrdCnt > 0 ? overOrdCnt : 0);

            BigDecimal overOrdAmt = gradeStandardRvo.getOrdAmt().subtract(orderRvo.getTotalAmt());
            gradeStandardRvo.setOverOrdAmt(overOrdAmt.compareTo(new BigDecimal(0)) == 1 ? overOrdAmt : new BigDecimal(0));
        } else {
            gradeStandardRvo.setOverOrdCnt(gradeStandardRvo.getOrdCnt());
            gradeStandardRvo.setOverOrdAmt(gradeStandardRvo.getOrdAmt());
        }

        return gradeStandardRvo;
    }

    /**
     * @param customerChnageNameSVO
     * @return
     */
    @Override
    public boolean updateCstName(CustomerInfoUpdateSVO customerChnageNameSVO) {
//        if(crtfCnt == 0) {
//            CustomerSVO customerSVO = new CustomerSVO();
//            customerSVO.setCstId(customerChnageNameSVO.getCstId());
//            customerSVO.setInstprId(customerChnageNameSVO.getInstprId());
//            customerSVO.setMdfprId(customerChnageNameSVO.getMdfprId());
//            customerSVO.setIpinCiNo(SessionUtil.getApCi());
//
////         고객인증상세 IPIN_CI번호 다르면 간편 로그인 연결 삭제 START
//            SocialLoginSVO ciSvo = new SocialLoginSVO();
//            ciSvo.setSessionApCi(SessionUtil.getApCi());
//            ciSvo.setCstId(customerChnageNameSVO.getCstId()); // 또는 SessionUtil.getCstId();
//            if (snsAuthMainDbMapper.getCrtfCnt(ciSvo) == 0) {
//                SessionUtil.setKtmYn("N"); // CI가 다르면 KT멤버스회원여부 N 처리
//
//                SocialLogoutSVO socialLogoutSVO = new SocialLogoutSVO();
//                socialLogoutSVO.setCstId(customerChnageNameSVO.getCstId());// 또는 SessionUtil.getCstId();
//                socialLogoutSVO.setDelType("ALL");
//
//                CustomerSnsLinkSVO customerSnsLinkSVO = new CustomerSnsLinkSVO();
//                customerSnsLinkSVO.setCstId(customerChnageNameSVO.getCstId());
//                List<CustomerSnsLinkRVO> customerSnsLinkList = snsAuthMainDbMapper.getListCustomerSnsLink(customerSnsLinkSVO);
//
//                // 앱카드로 최초가입했는지 여부 판단
//                boolean appCrdExists = customerSnsLinkList.stream().anyMatch(link -> "Y".equals(link.getSnsMmrJnYn()) && "05".equals(link.getSnsTpCd()));
//
//                snsAuthMainDbMapper.deleteCustomerSnsLink(socialLogoutSVO);
//
//                // 앱카드로 최초가입 안 했을 경우만 삭제
//                if (!appCrdExists) {
//                    snsAuthMainDbMapper.clsCstAppCrdLnk(socialLogoutSVO); // 앱카드 계정 연결 해지
//                }
//            }
//            // 고객인증상세 IPIN_CI번호 다르면 간편 로그인 연결 삭제 END
//
//            // 고객 CI 등록
//            customerMapper.updateIpinCiNo(customerSVO);
//        }

        //회원정보 수정에서 이름 변경시 기본배송지 주소 핸드폰 번호 업데이트
        // 미통합회원
        if(!"Y".equals(SessionUtil.getUmmryn())){
            CustomerDeliveryAddressDetailRVO defaultBasicAddr = new CustomerDeliveryAddressDetailRVO();

            CustomerDeliveryAddressSVO basicSVO = new CustomerDeliveryAddressSVO();
            basicSVO.setCstId(customerChnageNameSVO.getCstId());
            basicSVO.setGabegeYn("Y");
            defaultBasicAddr = addressService.findBasicDeliveryAddressDetail(basicSVO);

            customerChnageNameSVO.setCstDlvAddrId(defaultBasicAddr.getCstDlvAddrId());
            mypageMapper.updateDlvAddrBscAddrDel(customerChnageNameSVO);

            CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO = new CustomerDeliveryAddressDetailAddSVO();
            customerDeliveryAddressDetailAddSVO.setCngMblTelno(customerChnageNameSVO.getCngMblTelno());
            customerDeliveryAddressDetailAddSVO.setCngMblIfyTelno(customerChnageNameSVO.getCngMblIfyTelno());
            customerDeliveryAddressDetailAddSVO.setCngMblTelofTelNo(customerChnageNameSVO.getCngMblTelofTelNo());
            customerDeliveryAddressDetailAddSVO.setCngMblEchTelNo(customerChnageNameSVO.getCngMblEchTelNo());
            customerDeliveryAddressDetailAddSVO.setMdfprId(customerChnageNameSVO.getMdfprId());
            customerDeliveryAddressDetailAddSVO.setInstprId(customerChnageNameSVO.getMdfprId());
            customerDeliveryAddressDetailAddSVO.setCstId(customerChnageNameSVO.getCstId());
            customerDeliveryAddressDetailAddSVO.setBfrDlvAddrId(defaultBasicAddr.getCstDlvAddrId());

            mypageMapper.selectInsertDeliveryAddresstDetail(customerDeliveryAddressDetailAddSVO);

            if(!StringUtil.isEmpty(SessionUtil.getCrtftelno())){
                mypageMapper.updateCrtfTelno(customerChnageNameSVO);
            }
        }else{ //통합회원
            // 회원 휴대폰번호 수정
            mypageMapper.updateCrtfTelno(customerChnageNameSVO);
        }

        mypageMapper.updateCustomerMblTelno(customerChnageNameSVO);

        return customerMapper.updateCstName(customerChnageNameSVO) > 0;
    }

    /**
     * @param CustomerSVO
     * @return
     */
    @Override
    public boolean updateIpinCiNo(CustomerSVO customerSVO) {
        return customerMapper.updateIpinCiNo(customerSVO) > 0;
    }

    @Override
    public boolean isRestoreCustomer(CustomerRestoreSVO cstRestoreSVO) {
        return customerMapper.srcSelectOrdCstM(cstRestoreSVO) > 0;
    }



     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.CustomerService#restoreCustomerInfo(com.kth.nkshop.emtc.cstord.api.service.CustomerRestoreSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean restoreCustomerInfo(CustomerRestoreSVO cstRestoreSVO) {
    	/*

        // 2. 고객인증 복원
        if (customerMapper.updateOrdCstCrtfD(cstRestoreSVO) > 0) {
            // 2-1. 고객인증 분리보관 삭제
            customerMapper.deleteOrdCstCrtfDB(cstRestoreSVO);
        }

        // 3. 고객 카드정보 복원
        if (customerMapper.updateOrdCstCrcDB(cstRestoreSVO) > 0) {
            // 3-1. 고객 카드정보 분리보관 삭제
            customerMapper.deleteOrdCstCrcDB(cstRestoreSVO);
        }

        // 4. 고객 계좌정보 복원
        if (customerMapper.updateOrdCstRfnAcnD(cstRestoreSVO) > 0) {
            // 4-1. 고객 계좌정보 분리보관 삭제
            customerMapper.deleteOrdCstRfnAcnDB(cstRestoreSVO);
        }


        // 5. 고객 전화번호 복원
        if (customerMapper.updateOrdCstTelnoH(cstRestoreSVO) > 0) {
            // 5-1. 고객 전화번호 분리보관 삭제
            customerMapper.deleteOrdCstTelnoHB(cstRestoreSVO);
        }

		*/
    	/* 통합 고객인지 체크 - 대표 고객 아이디로 조회 시 1건 이상의 정보가 있는 고객 */
        List<CustomerRVO>   listResult  = new ArrayList<>();
        listResult = customerMapper.searchDLGCustomerList(cstRestoreSVO.getCstId());

        LOG.info("restoreCustomerInfo >>> searchDLGCustomerList - listResult size : {}", listResult == null ? 0 : listResult.size());

        if(listResult != null && listResult.size() > 0) {

            if(listResult.size() > 1) { /* 통합 회원 */

                for(int i=0; i < listResult.size(); i++) {

                    String cst_id = listResult.get(i).getCustId();
                    LOG.info("searchDLGCustomerList - cst_id : {}", cst_id);

                    cstRestoreSVO.setCstId(cst_id);

                    // 5. 고객 전화번호 복원 - 기본 배송지 전화번호를 업데이트 또는 insert / 백업 데이터 삭제는 아래 배송지 부분에서 해줌
                    if(customerMapper.updateOrdCstTelnoH(cstRestoreSVO) > 0) {
                        LOG.debug("updateOrdCstTelnoH - OK");
                    }

                    // 6. 고객 배송지 복원 , 2020.12.18일 이후 분리 보관 고객
                    if (customerMapper.updateOrdCstDlvAddrD(cstRestoreSVO) > 0) {
                        // 6-1. 고객 배송지 분리보관 삭제
                        customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                    }else { // 2020.12.18 이전 분리 보관 고객
                        if(cstRestoreSVO.getManyBscAddrY().equalsIgnoreCase("Y")) { // 기본 배송지가 여러개인 경우
                            if (customerMapper.updateOrdCstDlvAddrD_2(cstRestoreSVO) > 0) {
                                // 6-1. 고객 배송지 분리보관 삭제
                                customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                            }
                        }else {
                            if (customerMapper.updateOrdCstDlvAddrD_1(cstRestoreSVO) > 0) {
                                // 6-1. 고객 배송지 분리보관 삭제
                                customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                            }
                        }
                    }

                    // 7. 고객 기타 상세 복원
                    if (customerMapper.updateOrdCstEtcD(cstRestoreSVO) > 0) {
                        // 7-1. 고객 기타 상세 분리보관 삭제
                        customerMapper.deleteOrdCstEtcDB(cstRestoreSVO);
                    }

                    // 8. 고객 상세 복원
                    if (customerMapper.updateOrdCstD(cstRestoreSVO) > 0) {
                        // 8-1. 고객 상세 분리보관 삭제
                        customerMapper.deleteOrdCstDB(cstRestoreSVO);
                    }

                    // 9. 고객 정보 복원
                    if (customerMapper.updateOrdCstM(cstRestoreSVO) > 0) {
                        // 9-1. 고객 정보 분리보관 삭제
                        customerMapper.deleteOrdCstMB(cstRestoreSVO);
                    }

                    // SNS 휴면고객 대상 복원 시 2차 비밀번호 안내 받고(Y), 사용 안함 설정(0) , 패스워드(null)
                    if(customerMapper.initSnsSecPwdForDormant(cstRestoreSVO) > 0) {
                        LOG.debug("initSnsSecPwdForDormant - OK");
                    }

                    // 1. 고객 주문현황집계 복원
                    if (customerMapper.updateOrdCstOrdPrstS(cstRestoreSVO) > 0) {
                        // 1-1. 고객 주문현황집계 분리보관 삭제
                        customerMapper.deleteOrdCstOrdPrstSB(cstRestoreSVO);
                    }

                    // E쿠폰 고객 정보 복원
                    if (customerMapper.updateOrdEcpnOrdD(cstRestoreSVO) > 0) {
                        // E쿠폰 고객 정보 분리보관 삭제
                        customerMapper.deleteOrdEcpnOrdD(cstRestoreSVO);
                    }

                }

            }else { /* 비 통합 회원 */

                // 5. 고객 전화번호 복원 - 기본 배송지 전화번호를 업데이트 또는 insert / 백업 데이터 삭제는 아래 배송지 부분에서 해줌
                if(customerMapper.updateOrdCstTelnoH(cstRestoreSVO) > 0) {
                    LOG.debug("updateOrdCstTelnoH - OK");
                }

                // 6. 고객 배송지 복원 , 2020.12.18일 이후 분리 보관 고객
                if (customerMapper.updateOrdCstDlvAddrD(cstRestoreSVO) > 0) {
                    // 6-1. 고객 배송지 분리보관 삭제
                    customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                }else { // 2020.12.18 이전 분리 보관 고객
                    if(cstRestoreSVO.getManyBscAddrY().equalsIgnoreCase("Y")) { // 기본 배송지가 여러개인 경우
                        if (customerMapper.updateOrdCstDlvAddrD_2(cstRestoreSVO) > 0) {
                            // 6-1. 고객 배송지 분리보관 삭제
                            customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                        }
                    }else {
                        if (customerMapper.updateOrdCstDlvAddrD_1(cstRestoreSVO) > 0) {
                            // 6-1. 고객 배송지 분리보관 삭제
                            customerMapper.deleteOrdCstDlvAddrDB(cstRestoreSVO);
                        }
                    }
                }

                // 7. 고객 기타 상세 복원
                if (customerMapper.updateOrdCstEtcD(cstRestoreSVO) > 0) {
                    // 7-1. 고객 기타 상세 분리보관 삭제
                    customerMapper.deleteOrdCstEtcDB(cstRestoreSVO);
                }

                // 8. 고객 상세 복원
                if (customerMapper.updateOrdCstD(cstRestoreSVO) > 0) {
                    // 8-1. 고객 상세 분리보관 삭제
                    customerMapper.deleteOrdCstDB(cstRestoreSVO);
                }

                // 9. 고객 정보 복원
                if (customerMapper.updateOrdCstM(cstRestoreSVO) > 0) {
                    // 9-1. 고객 정보 분리보관 삭제
                    customerMapper.deleteOrdCstMB(cstRestoreSVO);
                }

                // SNS 휴면고객 대상 복원 시 2차 비밀번호 안내 받고(Y), 사용 안함 설정(0) , 패스워드(null)
                if(customerMapper.initSnsSecPwdForDormant(cstRestoreSVO) > 0) {
                    LOG.debug("initSnsSecPwdForDormant - OK");
                }

                // 1. 고객 주문현황집계 복원
                if (customerMapper.updateOrdCstOrdPrstS(cstRestoreSVO) > 0) {
                    // 1-1. 고객 주문현황집계 분리보관 삭제
                    customerMapper.deleteOrdCstOrdPrstSB(cstRestoreSVO);
                }

                // E쿠폰 고객 정보 복원
                if (customerMapper.updateOrdEcpnOrdD(cstRestoreSVO) > 0) {
                    // E쿠폰 고객 정보 분리보관 삭제
                    customerMapper.deleteOrdEcpnOrdD(cstRestoreSVO);
                }

            }
        }

        // 10. TV회원 고객  복원
        // cst_id와 saidbox가 일치하는  고객의 최근 비밀번호 조회
        String saidIdNum = cstRestoreSVO.getSaidId();
        if(saidIdNum != null ||  saidIdNum == "") {
        	LOG.info("rowCheckTvM count ========> : --------------------------------------");
            int rowCheck = customerMapper.rowCheckTvM(cstRestoreSVO);
            LOG.info("rowCheckTvM count ========> : " + rowCheck);
            LOG.info("rowCheckTvM getSaidId ========> : " + cstRestoreSVO.getSaidId());
            String latest_pwd = customerMapper.latestTvPwdCstM(cstRestoreSVO);

            	// 비밀번호 OR NULL

            if(rowCheck > 0 ) {
            	//update
            	customerMapper.updateTvCstM(cstRestoreSVO);
            }else {
            	//insert
            	LOG.info("latest_pwd =============> : " + latest_pwd);
            	cstRestoreSVO.setLatest_pwd(latest_pwd);
                CommonUtil.setEcSystemId(cstRestoreSVO);
            	customerMapper.insertStboxEnr(cstRestoreSVO);
            }

        }

        // 11. 분리보관 복원테이블 등록
        CustomerRestoreHistorySVO customerRestoreHistorySVO = new CustomerRestoreHistorySVO();
        customerRestoreHistorySVO.setCstId(cstRestoreSVO.getCstId());
        customerRestoreHistorySVO.setRestrTpCd("10");
        customerRestoreHistorySVO.setInstprId(cstRestoreSVO.getInstprId());
        customerRestoreHistorySVO.setMdfprId(cstRestoreSVO.getMdfprId());

        customerMapper.insertRestoreCustomerHistory(customerRestoreHistorySVO);

        return true;
    }

    /**
     * @param customerFindCstIdSVO
     * @return
     */
    @Override
    public boolean updateAdultYn(@Valid CustomerFindCstIdSVO customerFindCstIdSVO) {
        // TODO Auto-generated method stub
        return customerMapper.updateAdultYn(customerFindCstIdSVO) > 0;
    }

    @Override
	public boolean mergeSaid(@Valid SaidUpdateSVO svo) {
        String              strSaidPwd  = customerMapper.getSaidPwd(svo);
    	String				strSaid = "";
    	// 고객 said 정보 List 조회
    	List<SaidUpdateRVO>	saList  = customerMapper.getSaidList(svo);
        CustomerJoinSVO     joinSVO     = new CustomerJoinSVO();

        // 암호화되어 들어오는 STBOX_ID 값 복호화 처리 - update/insert시 암호화된 값으로 인한 오류 방지 목적 2022-07-07 by Andrew kim
        if(null != svo && null != svo.getSaid() && !"".equals(svo.getSaid()) && svo.getSaid().length() > 40) {
            LOG.warn("ERROR : SAID 값이 잘못되었습니다. - " + svo.getSaid());
            return false;
        } else {
            if(null == svo) {
                LOG.warn("ERROR : 데이터 처리에 필요한 필수값이 없습니다.");
                return false;
            }

            if(null != svo && StringUtil.isEmpty(svo.getSaid())) {
                LOG.warn("ERROR : SAID값이 없습니다.");
                return false;
            }
        }

        // said update
        customerMapper.updateSaid(svo);

        SaidUpdateRVO saidRVo = null;
        // 조회된 said 정보가 있으면
        if (saList != null && saList.size() > 0) {
        	saidRVo = new SaidUpdateRVO();
        	// 셋탑 아이디 중 들어온 것과 일치하는 값 찾기
            for (SaidUpdateRVO saInfo : saList) {
                if (saInfo.getSaid().equals(svo.getSaid())) {
                	strSaid = saInfo.getSaid();
                	saidRVo.setSaid(strSaid);
                	saidRVo.setWtwYn(saInfo.getWtwYn());
                }
            }
        }

        if (StringUtils.isEmpty(strSaid)) {
            if (!StringUtils.isEmpty(strSaidPwd)){
                // said insert
                BeanUtils.copyProperties(svo, joinSVO);
                joinSVO.setCustId(svo.getCstId());
                joinSVO.setSapw(strSaidPwd);

                customerMapper.insertSettopBoxId(joinSVO);
            } else {
                // said insert
                BeanUtils.copyProperties(svo, joinSVO);
                joinSVO.setCustId(svo.getCstId());
                joinSVO.setSapw(passwordEncoder.encode(svo.getSapw()));

                customerMapper.insertSettopBoxId(joinSVO);

                return true;
            }
        }else if(!StringUtils.isEmpty(saidRVo) && "Y".equals(saidRVo.getWtwYn())) {
        	customerMapper.updateSaWtwYn(svo); // NKSHOPEMC-56 , 셋탑 ID 해지된 경우 해지 철회
        }

		return true;
	}

    @Override
	public CustomerRVO findCustomer(@Valid CustomerFindCstIdSVO svo) {
    	return customerMapper.findCustomer(svo);
	}

    @Override
    public boolean insertCustomerLoginHistory(CustomerLoginHistorySVO svo) {

        /* 테스트
        int result = 0;
        for(int i=0; i < 5; i++) {
            result = customerMapper.insertCustomerLoginHistory(svo);
            LOG.info(">>>>> insertCustomerLoginHistory result({}) , result ({}) : ", i , result);
        }*/
        int result = customerMapper.insertCustomerLoginHistory(svo);

    	if (result > 0) {
    	    updateCustomerRcntCnnc(svo);
    		 return true;
    	}
    	return false;
    }

    /**
     * 비밀번호 강제업데이트 회원 조회
     * @author soom1021
     * @since 2019. 11. 27.
     * @param customerSVO
     * @return
     */
    @Override
	public String searchBlockCustomer(CustomerSVO customerSVO) {
		if (customerMapper.searchBlockCustomer(customerSVO) > 0) {
			return "Y";
		} else {
			return "N";
		}
	}

    /**
     * 비밀번호 강제업데이트 완료
     * @author soom1021
     * @since 2019. 11. 27.
     * @param customerSVO
     * @return
     */
    @Override
	public boolean updateBlockCustomer(CustomerSVO customerSVO) {
		int result = customerMapper.updateBlockCustomer(customerSVO);
    	if (result > 0) {
    		return true;
    	}
    	return false;
	}

    /**
     * 비밀번호 에러 횟수 조회
     * @author soom1021
     * @since 2019. 11. 29.
     * @param customerSVO
     * @return
     */
    @Override
    public int searchCustomerPwdErrCnt(CustomerSVO customerSVO) {

        Integer result = customerMapper.searchCustomerPwdErrCnt(customerSVO);

    	if (result != null) {
    		return result;
    	} else {
    		return 0;
    	}
    }

    /**
  	 * 고객 최종 접속 이력 저장
  	 * @author soulers
  	 * @since 2020. 03. 03.
  	 * @param customerLoginHistorySVO
  	 * @return
  	 */
    @Override
    public boolean updateCustomerRcntCnnc(CustomerLoginHistorySVO svo) {
        if (customerMapper.updateCustomerRcntCnnc(svo) > 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 닉네임 등록 수정
     * @author heomh
     * @since 2020.03.10
     * @param customerSVO
     * @return
     */
    @Override
    public CustomerNickNameRVO insertCustomerNickName(CustomerNickNameSVO customerNickNameSVO) {
    	// 닉네임 유효성 체크
    	CustomerNickNameRVO rvo = checkNickName(customerNickNameSVO);

    	if(rvo == null) {
    		// 닉네임 등록/수정
	    	Integer result = customerMapper.insertCustomerNickName(customerNickNameSVO);

	    	rvo = new CustomerNickNameRVO();
	    	if (result > 0) {
	    		rvo.setResultCode("200");
	    		rvo.setResultMessage("정상 처리 되었습니다.");
	    	} else {
	    		rvo.setResultCode("400");
	    		rvo.setResultMessage("처리에 실패 하였습니다.");
	    	}
    	}
    	return rvo;
    }

    /**
     * 닉네임 체크
     * @author heomh
     * @since 2020.03.10
     * @param customerSVO
     * @return
     */
    @Override
    public CustomerNickNameRVO checkNickName(CustomerNickNameSVO customerNickNameSVO) {
    	String nickname = customerNickNameSVO.getNcknmNm().toLowerCase();
    	String swearWord = "단어|개새끼|개쌔끼|개때끼|개세끼|개색끼|개색히|개쉑히|개쉐리|개쉐이|개쉑|개새꺄|개쌔꺄|개때꺄|개색꺄|개새|개쉐|십새끼|십쌔끼|십때끼|십세끼|십색끼|십색히|십쉑히|십쉐리|십쉐이|십쉑|십새꺄|십쌔꺄|십때꺄|십색꺄|십새|십쉐|씹새끼|씹쌔끼|씹때끼|씹세끼|씹색끼|씹색히|씹쉑히|씹쉐리|씹쉐이|씹쉑|씹새꺄|씹쌔꺄|씹때꺄|씹색꺄|씹새|씹쉐|바보새끼|병신새끼|새끼|쌔끼|때끼|세끼|색끼|색히|쉑히|쉐리|쉑|새꺄|쌔꺄|때꺄|색꺄|좆나게|좃나게|존나게|젖나게|젓나게|전나게|졸라게|절라게|좆나|좃나|존나|젖나|젓나|전나|졸라|절라|좆만한|좃만한|존만한|젖만한|젓만한|좆마난|좃마난|존마난|젖마난|젓마난|좆같은|좃같은|젖같은|젓같은|좆가튼|좃가튼|젖가튼|젓가튼|조까튼|저까튼|좆빠지게|좃빠지게|젖빠지게|젓빠지게|조빠지게|저빠지게|좆밥|좃밥|좁밥|젖밥|젓밥|접밥|조빱|저빱|좆까|좃까|젖까|젓까|조까|저까|좆도|좃도|젖도|조또|씨댕|씨뎅|시댕|시뎅|씨방새|씨방쉐|씨방세|시방새|시방쉐|시방세|씹탱|씹창|씨발|씨벌|씨불|씨방|씨바|씨붕|씨부|씨밸|씨팔|씨펄|씨풀|씨빡|씨이발|씨이벌|씨이불|씨이방|씨이바|씨이붕|씨이부|씨이밸|씨이팔|씨이펄|씨이풀|씨이빡|씹할|씹팔|씹펄|씹풀|씹빡|띠발|띠벌|띠불|띠방|띠바|띠붕|띠밸|띠팔|띠펄|띠풀|띠이발|띠이벌|띠이불|띠이방|띠이바|띠이붕|띠이밸|띠이팔|띠이펄|띠이풀|시벌|시팔|시이발|시이벌|시이불|시이방|시이바|시이붕|시이부|시이밸|시이팔|시이펄"
    			+ "|시이풀|시이빡|쒸발|쒸벌|쒸불|쒸방|쒸바|쒸붕|쒸부|쒸밸|쒸팔|쒸펄|쒸풀|쒸빡|쒸이발|쒸이벌|쒸이불|쒸이방|쒸이바|쒸이붕|쒸이부|쒸이밸|쒸이팔|쒸이펄|쒸이풀|쒸이빡|쉬발|쉬벌|쉬불|쉬방|쉬바|쉬붕|쉬부|쉬밸|쉬팔|쉬펄|쉬풀|쉬빡|쉬이발|쉬이벌|쉬이불|쉬이방|쉬이바|쉬이붕|쉬이부|쉬이밸|쉬이팔|쉬이펄|쉬이풀|쉬이빡|쓰발|쓰벌|쓰불|쓰방|쓰바|쓰붕|쓰부|쓰밸|쓰팔|쓰펄|쓰풀|쓰빡|쓰이발|쓰이벌|쓰이불|쓰이방|쓰이바|쓰이붕|쓰이부|쓰이밸|쓰이팔|쓰이펄|쓰이풀|쓰이빡|까대|까댄|니미럴|니미랄|니미롤|니미룰|니미를|제기럴|제기랄|제기롤|제기룰|니기미|닝기미|니주가리|니미|쌍년|썅년|쌍넌|썅넌|쌍뇬|썅뇬|개년|개넌|개뇬|쌍놈|썅놈|쌍넘|썅넘|개놈|개넘|썅|지랄|지럴|지롤|쥐랄|쥐럴|쥐롤|병신|븅신|빙신|등신|벼엉신|뷰웅신|비잉신|드응신|빙시|미친놈|미친넘|미췬놈|미췬넘|미친년|미친뇬|미친넌|미췬년|미췬뇬|미췬넌|개자식|싸가지|싹아지|염병|옘병|니애미|니에미|c팔|개같은년|c8|개같은놈|씝할|새끠|세끠|쉐끼|새뤼|쇄끼|쇅끼|씨키|세키|ㅅㅐ끼|ㅅㅐㄲㅣ|ㅅㅐㄱㄱㅣ|새ㄱㄱㅣ|새ㄲㅣ|시발|싀발|스발|스벌|쓰으방|쉬빨|쉬팍|ㅅㅅㅣ팔|ㅆㅣ팔|씁알|씝알|씹알|씝탱|뵹신|붕신|븅싄|뵹싄|병싄|존니|죶나|죨라|죶니|죤니|죤나|죶마난|죶같은|죶가튼|죶빠지게|즤랄|질알|미친|애자|ㅇㅐ자|ㅇㅐㅈㅏ|니엠|엠창|믜친|뮈친|ㅁl친|섹히|색기|병쉰|뱅신|뱅싄|뱅쉰|븽신|애쟈|또라이|떠라이|ㅆl팔|ㅆl발"
    			+ "|ㄴㅣㅁㅣ|ㄴlㅁl|늬미|니믜|쓰팍|씌팔|씌발|싀팔|ㅆ1팔|ㅆ1발|씹8|샹년|상년|씹년|씹뇬|챵녀|챵년|창뇬|챵뇬|잡뇬|잡년|계같은뇬|개같은뇬|개섹|죳나|니앰|앰창|애미|씹땡|씹넘|씝년|ㄱH뇬|샹놈|샹늠|개색|개자슥|게세끼|씨입년|씨입뇬|씌벌|싀방|싀봉|씌방|ㅆI발|ㅅ1발|ㄴ1ㅇH미|ㅈl랄|뷩신|세꺄|미칀|호로자슥|젠장|제길|젱장|우라질|제긜|젝일|바부|듕신|새키|씨벨|시벵|시펄|씹쌔|등쉬|늬귀미|조낸|씨밝|개세|개샛끼|개쉬끼|개쓰렉기|쉬키|색갸|세캬|식키|시키|새캬|듕시나|똘아이|똘추|ㅁ1친|ㅁ1친년|뮈췬|뮈친년|미췐|미췐년|미튄|및친|벵신|병시나|병시|찐따|뷩시|새뀌|색귀|셥새|쉽년|쉽새|시바라|쉽팔|시밝|시벨|십샹|ㅆ│발|쒸뱅|씌파|씌빨|씌밸|씌바|쒸박|씨뱅|c발|g랄|zl랄|凸|뉘미|뉘귀미|^^ㅣ발|ㄱㅐ|ㄱH|ㅅㅔㄲㅣ|ㅅHㄲI|ㅅH끼|ㅅㅔㄲㅑ|ㅅ1팔|ㅆㅣ불|ㅆㅂ|ㅅㅂ|씹발|개`|개쇄|씨`발|새'꺄|새'끼|섀캬|샹뇬|쇄키|싯팔|개씹|섀끼|쌔기|ㅁㅣ친|망할|씨박|씨'발|씨벵|씨빨|씨파|씨브랄|씨팍|씹빨|씹세|씹쌍|ㅈ1랄|ㅆㅣ발|ㅆㅣ방|ㅆㅣ벌|ㅆ!발|쒸벨|등쉰|똘츄|ㄴㅣ미|ㄴㅣㄱㅣ|ㄴ1ㄱ1|ㄴ1ㅁ1|ㄴ1미|ㄴ1ㅇㅐ|ㄴ1애|니M창|니OH미|뷩쉰|븅쉰|빙쉰|시팍|시빨|시파|시밸|쉽뇬|개련|ㅆ1밸|ㅆ1벨|호구|씌벨|애좌|씻팔|ㅆ1바|개샛히|색휘|싯끼|섹키|쓉년|쓉창|호로자식|씌뱅|씨팰|씌댕|씌뎅|씹쒜|엠병|앰병|후레자식|후레자슥|호로년|후레년|씹빠|뻑큐|빠큐|ㅃr큐|개섀끼|개샹련|니뮈럴"
    			+ "|늬기미|쓰박|씨부랄|씹샹|연병|시밟|뒤져|짜져|꺼져|집어쳐|당근이지|말밥이지|말밥|직딩|고딩어|고딩|중딩|초딩|뻘쭘|뽀작|아작|재수없어|밥맛이야|대가리|눈깔|아가리|후까시|깐죽|구라|잡놈|아햏햏|뒤질래|디질래|아갈|닥쳐|허접|흐접|허좁|흐좁|호좁|호로|찌질이|낙태아|다방년|호모|뷁|섋|긔지|엿먹어|개자지|개보지|애비자지|애미보지|자지|잠지|보지|섹스|공알|좆|좇|좃|젖|빨통|딸딸이|딸따리|빠구리|빠굴이|빠굴|빠순이|빠수니|사까시|불알|부랄|번섹|번쌕|번쎅|떡치기|후장|색스|쎅스|쌕스|쉑스|섹쓰|색쓰|쎅쓰|쌕쓰|쉑쓰|창녀|창년|갈보|개싑창|죷|죳|좇나|욧나|쟈지|죠또|죵나|자쥣|죠빠|쫓까|죡쳐|보쥐|쟘쥐|꼬추|꼬츄|강간|걸레년|곧휴|쟘지|ㅈㅏㅈㅣ|ㅈㅏ지|자쥐|잠쥐|보'지|섹'스|유두|유방|차앙년|창ㄴㅕ|촹년|촹뇬|폰섹|ㅃㅏ구리|ㅃr굴|고츄|붕알|폰색|죠까|sex|fuck|fuk|porno|dildo|pussy|shit|bitch|anal|fetish|gay|lesbien|bastard|cunt|damn|asshole|귀두|뽕알|캐시스파이더|목자르는동영상|캐쉬스파이더|ogrish.com|ogrish|오그리시|오그리쉬|오그리쉬닷컴|김선일동영상|참수|beheading|007섹스샵|007섹스티브이|007섹스티비|009sex|016섹스닷컴|1004성인용품|100boG|100bozy|10sextv|10섹스티브이|114성인용품|18sex|18sexTV|18x|21섹스넷|24에로라이브|25라이브섹스|33sexymall|365섹스웹|365포르노"
    			+ "|365포르노테잎|386섹시매거진|3sextv|4SEX|4changamolca섹스코리아|4kkasi|588|588show|588섹스코리아|588섹스코리아성인방송|588섹스티비|588포르노|5sexshop|69Time|69XY성인디렉토리|69n69성인몰|69sex|69timepornsex|69섹스코리아|69클럽TV|섹스코리아|ADULTMANA|AVmolca|AV갤러리|AV재팬|AdultSearch|AdultSexshop|Adulthumor|Adultzone|Bojyty|Bozicam|GO588TV|GO섹시클럽|HOTWEB|HOTZONE|HardcorePorno|IJSEX|IJ라이브|IJ생방송|IJ에로쇼|IJ특별코너|KRTV|Korea포르노|MANABOZI|MolcaPornoTV|MolcaTV|Molcanara|Molcaparty|Molca테이프|Molca포르노섹스코리아|Molca포르노소라가이드|Molka섹스코리아|Molka코리아섹스|Mulyosex|NEVER-SEX|OIO성인용품|OK성인용품|OK섹스SHOW|PJ|PORNOBOZI|PORNO애니|PleyboG|Pleyboy|Porno바다|SEXBBS|SEXEROS|SEXJAPAN|SEXMOLCA|SEXPDS|SEXWAREZ|SEXYMAP|SEXYX|SEXY화상채팅|SEX로리타|SEX섹스코리아|SOSSEX|SexGoods|SexPorno|Sexpia|Sexwal|Sexyadong|TV플레이보이|X등급|YASATV|Yahanbozi|adult|adultlife|adultvideo|adultzon|av섹스코리아|awoodong|backbojytv|bbagury|bestbozi|binya|byuntaesex"
    			+ "|carporno|carsex|clubero|condom|cosex|cosex.net|damoimsex|enterchannel|ero2030|ero69|eroasia|erocine|erosasia|erosian|erostyle|fetish7|fetishwoman|gabozi|gagasexy|goadult|gocinepia|gojasex|hidden-korea|hiddencam|hotbojy|hotsex|hotsexkorea|ilovesex|joungyang|jungyang|kgirlmolca|kingsex|ksex|ksex.net|kukikorea|live10tv|molca|molca365|molca588|molcaCD|molcaav|molcasex|molcasexnipon|molca섹스|molca섹스코리아|molca포르노|mrcondom|new소라가이드|noode|nopants|nudcouple|nude|nudlnude|oiotv|olotv섹스nipon|oralsextv|playboy|porno-tape|pornomana|pornoplayboy|pornsex|runsex|sex-sayclub|sex123|sex18|sex1818|sex4969|sexTV|sexboard|sexbuin|sexcorea|sexhangame|sexjj|sexkorea|sexkorea.com|sexkorea.net|sexkorea21|sexkoreasexkorea|sexmaxx|sexmolka|sexmovie|sexmusa|sexnipon|sexsexy|sexwal.com|sexwall|sexwall.com|sexxmolcatv|sexy|sexyclik|sexyjapan|sexynmall|sexysoul|sora'sguide|soraguide"
    			+ "|sorasguide|sorasguide.com|sunginsite|togoero|tvbozi|tv섹스코리아|twistkim|twistkim.com|videokiller|vip24|viva포르노|warez섹스|whoissex|wonjosex|worldsex|www.porno-tape.com|www.sex123.co.kr|www.sexkorea.net|www.sexwal.com|www.sorasguide.com|www.twistkim.com|xxx|yadong|yadongclub|yadongmolca|yadong섹스코리아|yagood|yahanbamtv|yahannom|yasine|yesmolca|yessex|youngsex|zotte|zungyang|스|스코리아|시넷|콜닷컴|클럽|가가가가섹스샵|가가가섹스WAREZ|가가성인섹스샵|가가성인용품|가가성인용품샵|가가섹스|가가섹스포르노|가가섹스하러다가라|가고파성인용품|가나성인용품전문쇼핑몰|가람섹스성인용품|가마성인쇼핑몰|가면성인용품쇼핑몰|가보자성인용품|가시나무성인용품|가이드성인쇼핑몰|가이드섹스|가인코리아성인용품|가자Molca섹스코리아|가자러브샵|가자미아리|가자성인용품|가자섹스|가자섹스몰|가자섹스자료실|가자섹스코리아|가정섹스전문점|가지와오이성인용품|가지와오이섹스샵|강남카페섹스비디오테이프|강쇠닷컴|강한성인영화|걸섹스코리아갤러리|경고섹스포르노|경마장가는길성인용품|경아닷컴|고69섹슈얼|고공섹스|고려섹시인포디렉토리|고섹스588|고섹스PORNO|고에로TV|고우섹스|고우섹스성인용품점|고자섹스|고추짱|고투에로|고패티쉬"
    			+ "|고혈압야동|공짜만화|과부촌|국제성인마트|굿걸TV|굿나잇TV|굿나잇티브이|굿섹스클럽|그룹섹스|근친상간|글래머샵|김마담성인쇼핑몰|꼬추닷컴|나고야섹스미드머니|나나성인용품|나우누리어른만화방|나이스69|나이스성인샵|나조아성인몰|나체|남녀섹시속옷|남녀자위기구|남성단련용품|남성자위기구|네버섹스|네비로스섹스샵|노노티브이|노브라|노브라TV|노팬티브이|논스톱러브성인유머|누나몰카|누두|누드|누드112|누드119|누드25시|누드molcaTV|누드갤러리|누드다이어리|누드모델|누드모아|누드몰카TV|누드뮤직|누드사진|누드섹스|누드쇼|누드스케치|누드집|누드천사|누드커플|누드코리아|누드클럽|누드필름|누드화보|누들누드|뉴스트립|다보자성인영화관|다음섹스|다이섹스|대박성인토탈몰|더티섹스|도쿄섹스|도쿄섹스nipon|동양최고성고전|두두섹스|뒷치기|드림페티쉬|등급보류성인영화관|디지털섹스조선|떡걸|라노비아섹스샵|라이브10TV|라이브스트립|러브박사성인용품|러브베드|러브섹시클럽|러브장|러브젤|러브하자성인용품|러브호텔|럭키성인몰|레드섹스tv|레이싱걸|로리타|로리타.|롤리타|류미오|리얼섹스플레이|리얼에로|마나보지|마니아섹스|만화보지|망가|망가짱|모노섹스|모두모아성인용품|모모TV|몰래보기|몰래카메라|몰래캠코더|몰카|몰카365|몰카588|몰카tv|무료망가|무료몰카|무료성인|무료성인동영상|무료성인만화|무료성인방송|무료성인사이트|무료성인싸이트|무료성인엽기|무료성인영화|무료성인정보|무료섹스|무료섹스동영상|무료섹스사이트"
    			+ "|무료야동|무료야설|무료포르노|무료포르노동영상|무료헨타이|무전망가|미국뽀르노|미국포르노|미니스커트|미란다성인섹스샵|미소걸성인용품|미소녀|미소녀게임|미소녀섹스가이드|미스누드|미스터콘돔|미스토픽닷컴|미스토픽성인용품점|미시촌|미쎄스터|미아리|미아리2000|미아리588|미아리tv|미아리섹스하리|미아리쇼|미아리텍사스|바나나TV|바나나티비|바이엔에로|밝은세상성인용품|벗기는고스톱|베스트성인용품|베이비아웃성인용품|변태|보스성인클럽|보조기구|보지나라|보지마TV|보지보지|보지털|부부나라|부부섹스|비너스성인용품|빈야|빈야성인|빈야성인와레즈|빨간티브이섹스|뽀르노|삐리넷|사라성인용품점|사랑의침실테크닉|사이버섹스|사창가|색스코리아|샴푸의성인정보|서양동영상|서양뽀르노|성게시판|성고민상담|성과섹스|성기|성보조기구|성상담|성인|성인18번지|성인25시|성인CD|성인IJ|성인갤러리|성인게시판|성인게임|성인그리고섹스|성인극장|성인나라|성인놀이문화|성인누드|성인뉴스|성인대화|성인대화방|성인동영상|성인드라마|성인만화|성인만화나라|성인만화천국|성인망가|성인무료|성인무료동영상|성인무료사이트|성인무료영화|성인무비|성인물|성인미스랭크|성인미팅방|성인방송|성인방송국|성인방송안내|성인배우|성인별곡|성인비됴|성인비디오|성인사이트|성인사이트소개|성인사진|성인상품|성인생방송|성인샵|성인서적|성인성교육스쿨|성인섹스민국|성인섹스코리아|성인소녀경|성인소라가이드|성인소설|성인쇼|성인쇼핑|성인쇼핑몰|성인시트콤"
    			+ "|성인싸이트|성인애니|성인애니메이션|성인야설|성인야화|성인에로무비|성인에로영화|성인엽기|성인엽기damoim|성인영상|성인영화|성인영화관|성인영화나라|성인영화방|성인영화세상|성인영화천국|성인와레즈|성인용CD|성인용품|성인용품도매센터|성인용품에로존|성인용품할인매장|성인유머|성인이미지|성인인증&x=23|성인인터넷방송|성인일본|성인자료|성인자료실|성인전용|성인전용관|성인전용정보|성인정보|성인채팅|성인챗|성인천국|성인체위|성인카툰|성인컨텐츠|성인클럽|성인플래쉬|성인플래시|성인화상|성인화상채팅|성일플래쉬|성잉영화|성체위|성클리닉|성테크닉|성폭행|성행위|세븐누드닷컴|세븐섹시|세희야동|섹|섹걸|섹걸닷컴|섹골닷컴|섹마|섹쉬|섹쉬뱅크|섹쉬썸머타임|섹쉬엽기|섹스19|섹스25시|섹스2TV|섹스588섹스|섹스6mm|섹스700|섹스89|섹스DC|섹스Koreana|섹스Molca섹스코리아|섹스SHOW|섹스TV|섹스and포르노|섹스damoim|섹스daum|섹스molca|섹스molcaTV|섹스molca코리아|섹스molca코리아TV|섹스molca포르노|섹스molka|섹스sayclub|섹스warez|섹스yadong|섹스가이드|섹스갤러리|섹스게시판|섹스고고|섹스굿|섹스나라|섹스나라69|섹스노예|섹스다음|섹스다크|섹스닷컴|섹스데이타100|섹스도우미|섹스동|섹스동영상|섹스드라마|섹스라이브|섹스라이브TV|섹스로봇|섹스리아|섹스리얼|섹스링크|섹스마스터|섹스만화|섹스매거진|섹스모델|섹스모아TV|섹스몰|섹스몰카|섹스무비|섹스무사|섹스뮤직"
    			+ "|섹스믹스|섹스바부제펜|섹스벨리|섹스보드|섹스보조기구|섹스보조용품|섹스부인|섹스브라|섹스비디오|섹스비안|섹스사랑|섹스사이트|섹스사진|섹스살롱|섹스샘플|섹스샵|섹스샵2080|섹스샵21|섹스서치|섹스선데이|섹스성인만화|섹스셀카|섹스소나타|섹스소라가이드|섹스소리|섹스시네|섹스심리|섹스씬|섹스아이디|섹스알리바바|섹스애니마나|섹스앤샵|섹스야다이즈|섹스야동|섹스야시네|섹스야호|섹스에니메이션|섹스에로|섹스에로스TV|섹스에로시안|섹스엔바이|섹스엔샵|섹스엠티비닷컴|섹스영상|섹스영화|섹스와레즈|섹스왈|섹스용품|섹스월|섹스월드|섹스웰|섹스인형|섹스일기|섹스자료실|섹스자세|섹스자진|섹스잡지|섹스재팬만화|섹스정보|섹스제이제이|섹스제팬|섹스제펜|섹스조선|섹스조아|섹스조인|섹스지존|섹스짱|섹스찌찌닷콤|섹스채널|섹스챗79|섹스천사|섹스천하|섹스체위|섹스촌|섹스캠프|섹스코러스|섹스코리아21|섹스코리아79|섹스코리아DAMOIM|섹스코리아MOLCA|섹스코리아OK|섹스코리아TV|섹스코리아jp|섹스코리아warez|섹스코리아걸|섹스코리아넷|섹스코리아라이브|섹스코리아무비|섹스코리아성인엽기|섹스코리아섹스섹스코리아|섹스코리아소라가이드|섹스코리아소라의가이드|섹스코리아앤드섹스코리아|섹스코리아엑스섹스코리아|섹스코리아조선|섹스코리아포르노|섹스코리아하우스|섹스코치|섹스크림|섹스클럽|섹스킴|섹스타임|섹스타임69|섹스테잎|섹스테크닉|섹스토이샵|섹스토이코리아|섹스투데이|섹스트립|섹스파일|섹스파크|섹스포르노"
    			+ "|섹스포르노molca|섹스포르노샵|섹스포르노트위스트김|섹스포섹스티비|섹스포유|섹스포인트|섹스포탈|섹스프리덤|섹스피아|섹스하까|섹스하네|섹스하리|섹스한국|섹스해죠|섹스헨타이|섹스호빠|섹스홀|섹시|섹시TV|섹시wave|섹시갤러리|섹시걸|섹시게이트|섹시나라|섹시나이트|섹시누드|섹시뉴스|섹시맵|섹시무비|섹시사진|섹시샵|섹시성인용품|섹시섹스코리아|섹시스타|섹시신문|섹시씨엔엔|섹시아이제이|섹시에로닷컴|섹시엔TV|섹시엔몰|섹시연예인|섹시재팬|섹시제팬|섹시제펜|섹시조선|섹시존|섹시짱|섹시촌|섹시코디|섹시코리아|섹시클럽|섹시클릭|섹시팅하자|섹시팬티|셀카|셀프카메라|소라가이드|소라가이드-에로천국|소라가이드TO|소라가이드앤소라가이드|소라가이드천사|소라스가이드|소라의MissTopic|소라의가이드|소라의섹스코리아가이드|소라의야설공작소|소라의프로포즈|소라즈가이드|쇼걸클럽|쇼우망가|쇼킹동영상|쇼킹섹스|쇼킹섹스코리아|쇼킹에로|숙모보지|스와핑|스타킹포유|신마담|실리콘하우스성인용품|심야TV|심한포르노|싸죠|싹쓰리닷컴|쌕쌕이티비|쌩molca|쌩몰카|쌩보지|쌩보지쑈|쌩쇼|쌩쑈|쌩포르노|씨누드21|씹|아마걸포르노|아색기가|아이러브섹스|아이러브에로스쿨|아이섹스스타|아이제이섹스|아일러브섹스티비|알몸|애로|애로영화|애마부인|애자매|야게임|야게임즈닷넷|야겜|야동|야동게시판|야사|야설|야설공작소|야설신화|야설의문|야시|야시25TV|야시MTV|야시molca|야시걸|야시꾸리|야시네|야시녀|야시랭크|야시룸"
    			+ "|야시시|야시캠|야시코리아|야애니|야오이|야하네|야하다|야한|야한거|야한걸|야한것|야한게임|야한그림|야한놈|야한놈SEX|야한누드|야한동영상|야한만화|야한밤|야한밤TV|야한밤티브이|야한사이트|야한사진|야한소설|야한쇼닷컴|야한영화|야한이야기|야한클럽|야해|야해요|어덜트10000|어덜트TV|어덜트라이프|어덜트랜드|어덜트섹시성인영화관|어덜트존|어덜트천사TV|어덜트코믹플러스|어덜트탑10|어덜트피아|에로|에로2002|에로2030|에로69|에로69TV|에로79|에로걸즈|에로게이트|에로게임|에로관|에로극장|에로니폰|에로닷컴|에로당|에로데이|에로동|에로동영상|에로디비|에로무비|에로물|에로뮤직비디오|에로바다|에로방티브|에로배우|에로비|에로비디오|에로비안나이트|에로샵|에로세일|에로섹스TV|에로소라가이드|에로쇼|에로스|에로스TV|에로스데이|에로스아시아|에로스재팬|에로스코리아|에로스쿨|에로스타|에로스타일|에로스페셜|에로스포유|에로시네마|에로시안닷컴|에로시티|에로씨네|에로아시아|에로앤섹스|에로야|에로에스|에로엔조이|에로영화|에로영화관|에로올|에로와이프|에로이브|에로존|에로주|에로촬영현장|에로카|에로클릭|에로투유|에로틱코리아|에로파크|에로패티시|에로팬티|에로플래쉬|에로필름|엑스노브라|엑스모텔|엑스투어덜트|엔터채널|여성성인용품|여성자위기구|여자보지|연인사이성인샵|엽기에로|엽기적인섹스|오나니|오럴섹스|오렌지야동|오르가즘|오마담|오마이에로|오마이포르노|오빠아파|오빠아파닷컴|오빠아퍼"
    			+ "|오사카섹스|오성인|오섹스|오섹스야|오섹스테레비|오예성인영화|오이섹스|오케이섹스|오케이섹스TV|오케이섹스molca포르노|오케이섹스티비|옷벗기기|옷벗기기게임|와우섹스|왕가스|용주골|우라본섹스코리아|울트라섹스제팬|원조교제|월드섹스|웹섹스코리아|유호필름|은빛갤러리|음모|이반성인용품몰|이섹스|이승희|인섹스69|인터넷성인방송|일본동영상|일본망가|일본미소녀|일본뽀르노|일본성인만화|일본성인방송|일본섹스|일본포르노|자위|자위기구|자위씬|자위용품|자위코리아|자위행위|재팬마나|재팬만화|재팬팬티|정력강화용품|정력팬티|정력포탈|정사씬모음|정사채널|정세희|정양|정우성인용품전문점|제이제이일본성인만화|졸라야한닷컴|좆물|좋은생활성인용품|진도희|진주희|찌찌|채널레드TV|체위|체위동영상|카섹스|칼라섹스|코리아성인가이드|코리아섹스|코리아섹스샵|코리아스트립닷컴|코리아엑스파일|코리아포로노|코리안걸스|코섹스|콘돔|콘돔나라|콘돔닥터|콘돔몰|콘돔예스|콘돔피아|쿠키걸|쿨에로|크림걸|클럽AV스타|클럽에로|킬링티비|타부코리아|토탈에로|투앤투동거클럽|트위스트김|트위스트김섹스코리아|트위스트김소라가이드|트위스트킴|특수콘돔|패션앤섹스|패티쉬|패티쉬우먼|팬티캔디|페로몬|페티걸|페티쉬|페티쉬러브|페티쉬매거진|페티쉬우먼|페티쉬즘|페티쉬코리아|페티시|펜트하우스|포로노|포르노|포르노24시|포르노CINEMA|포르노CNN|포르노TV|포르노bozi|포르노molca티비|포르노porno섹스코리아|포르노worldcup|포르노yadong"
    			+ "|포르노yadong섹스코리아|포르노그라피|포르노로|포르노마나|포르노만화|포르노바다|포르노사진|포르노세상|포르노섹스|포르노섹스TV|포르노섹스마나|포르노섹스소라가이드|포르노섹스코리아|포르노섹스코리아소라가이드|포르노섹스트위스트김|포르노업|포르노오팔팔|포르노월드|포르노집닷컴|포르노천국|포르노천사|포르노테이프|포르노테입|포르노테잎|포르노티비2580|포르노파티|포르노플레이보이|포르로|포카리섹스|프리섹스샵|프리섹스성인용품|프리섹스코리아|플래이보이|플레이보이|플레이보이2030|플레이보이소라가이드|플레이보이온라인|플레이보조개|플레이보지|플레이섹스|피임기구|피임용품|핑크누드샵|핑크섹스샵|핑크코리아|하드코어|하리수누드|하이텔성인CLUB+19|한글섹스사이트|한글섹스코리아|한스테이성인|핫도그TV|핫성인용품|핫섹스|핫섹스재팬|핫섹스코리아|핫포르노|핫포르노섹스|항문섹스|해적|해피데이21성인용품|해피투섹스|향기콘돔|헤라러브샵|헨타이|헨타이망가|헬로우콘돔|헬프섹스|홈섹스TV|화이트섹스라인|후이즈섹스|훔쳐보기|히든포르노|세희네|seheene|세희네쩜넷|무비왕|av배우|잠지만화|야설소라의가이드|섹시녀사진|uh-oh.com|여성자위시대|www.uh-oh.com|bubunara|공짜성인싸이트|빈야와레즈|코섹스넷|강추야동|케이섹스|옷벗기기게임자신있는|x386|k양비디오|tprtm|옆기성인동영상|잠지털게임|성인사이트메로나|K양|메로나섹스|live10tv.com|옷벗기기게임잡지|도쿄마나|www.sex2848.com"
    			+ "|게시판섹스|소라의|섹스존|산소와레즈|야한거벌끈벌끈|섹시포유|한국야동|두두와레즈|섹스망가|야겜usa|포노|야한게임만남의장소|조쟁이.잠지.키스|잠지hentai|여자옷벗기기게임|센스디스|센스디스무비|하소연|성현아누드|성현아누드집|에로키위|은주조갯살|빨간궁뎅이|바부와레즈|당근와레즈|게임와레즈|누드모델가능해|성인메로나|우기와레즈|성현아누드사진|꽃게와레즈|클릭와레즈|메로나|야쿠르트와레즈|오아시스걸|스카이와레즈|신마담와레즈|럭키와레즈|성인방송69채널|야한놈엽기|와레즈코리아|우기의최강와레즈|세희넷|와레즈용|와레즈79|앙마와레즈|스누피야동|누드크로키|59time|공주야동|와래즈$디아블로|에로스토토|블루와레즈|www.live10tv.com|키위와레즈|영화와레즈|www.sex012.com|2040love|성현아누두집|심마담|게시판아동|광년이보지|어두움와레즈|샤먼와레즈|섹시동영상성생활|만두와레즈|ya-han|대박와레즈|신마담pds|69tv|구멍야동|worldsex.com|최강와레즈|게시판성현아|sexy588|몰카넷|와레즈탑|성현아누드갤러리|야동자료실|여고야동|유민누드사진|황수정야동|게시판sex|동거사이트|게시판와레즈|가시나와레즈|어둠와레즈|와레즈사이트|와레즈게임|해적와레즈|퓨전와레즈|유틸와레즈|파랑새와레즈|우기의와레즈|꼬께와레즈|미소녀사진|확끈이와레즈|쿨와레즈|돼지와레즈|브라운와레즈|럭키월드와레즈|무료와레즈|참치와레즈|와레즈타운|메로나.co.kr|ㄴㄷㅌ|원조tv|빡촌|울트라쏘세지|울트라소세지"
    			+ "|목욕탕몰카|은주조개살|봉숙이|live69tv|오현경비디오|애무|와레즈|warez|오레즈|오레즈와레즈|졸라맨똥피하기게임다운로드|짱와레즈|짱와레즈닷컴|h양비디오|h양|따무라|무료포르노사이트|야해요야동|야시꾸리닷컴|h양섹스비디오|누드겔러리|야덩|미야리야동|성인폰팅|성인미팅|성인번개|성인만남|성인전화|성인벙개|성인킹카|성인퀸카|졸라섹스|재벌딸포르노|재벌포르노|딸포르노|재벌딸동영상|맛있는섹스|맛있는섹스그리고사랑|미씨촌|권민중누드|권민중누드집|이브의욕망|동거|폰섹스|전화방|번개팅|폰팅|교제알선|클리토리스|포르노사이트|성인정보검색|성인전용서비스|따무라야동|노팬티|딜도|마스터베이션|망까|머니헌터|멜섭|몰래|바구리|밤일|번색|본디지|빠걸|빠꾸리|빠라|빠라줘|빨간마후라|빨강마후라|빨기|빨어|빽보지|뽀로노|사까치|색골|성감대|성생활|세엑|섹골|섹녀|섹도우즈|섹무비|섹보지|섹소리|섹티즌|섹할|쇼킹|수타킹|스트립쑈|스쿨걸|에니탑|야껨|야똥|야섹|영계|오랄|유흥|육봉|재랄|저년|정사|조루|?|크리토리스|페니스|패티시|페팅|펜티|펨돔|펨섭|포르느|핸타이|헴타이|호빠|혼음|bdsm|bo지|bozi|c2joy|haduri|hardcore|hentai|IJ|jaji|jgirls|kgirls|nallari|playbog|porn|1090tv|2c8|99bb|민셩야설|보짓|빨아|뻐킹|수간|쌕쉬|쎄끈|와래즈|애널|오럴|육갑|윤간|음욕|음탕|쪼가리|컴섹|호스트빠|gangbang|jfantasy|jasal|playbozi|prno|구멍|난교|도촬"
    			+ "|바이브레이터|불륜|뻐르너|뻐르노|뻘노|뽀르너|뽀지|뽈노|삽입|섹쑤|수음|스너프|스왑|애액|엑스터시|야근병동|음란|음부|이반|최음제|치마속|패니스|팬티|퍼르노|포경|포르너|폰|히로뽕|asiangirl|ecstasy|hidden|oral|penis|penthouse|porner|suck|swaping|18|넣어줘|무삭제원판|색녀|좃물|퇴폐이발소|보짓물|무료성인소설|씹물|스와핑모임|부부교환섹스|섹스나이트|섹스경험담|sora's|봉숙이야동|보지빨기|여자옷벗기기|캠빨|김완선누드|김완선누드집|이혜영누드|이혜영누드집|이주현누드|이주현누드집|이주현nude|김완선nude|이혜영nude|이지현누드|이지현누드집|지현누드집|이지현누드사진|이지현누드샘플|화상폰팅|티켓다방|여자따먹기|보지먹기|보지따기|포르노키위|포르노배우|성인포르노|공짜포르노|포르노스타|한국포르노|포르노비디오|백지영포르노|포르노자키|슬림페티쉬|무료페티쉬|스타킹페티쉬|무료성인게시판|자위방법|여자자위|화장실몰카|몰카동영상|여고생몰카|몰카리스트|스와핑몰카|이발소몰카|몰카사진|몰카사이트|백지영몰카|변태사진|변태게임|변태만화|변태이야기|변태섹스|변태사이트|아줌마보지|아줌마섹스|아줌마페티쉬|아줌마야동|자지털|보지자지|자지빨기|헤어누드|남자누드|연예인누드|세미누드|고소영누드|셀프누드|무료누드|이효리누드|이혜영누드사진|누드동영상|이헤영누드|여자누드|남성누드|야설게시판|소라야설|무료성인야설|소라의야설|야설록|공짜야설|소라가이드야설|소라의야설가이드"
    			+ "|소라야설공작소|야한미소녀|미아리야동|빠구리야동|무료섹스페티쉬|함소원누드|함소원|함소원누드집|함소원nude|소원누드|소원누드집|함소원헤어누드|함소원누드사진|함소원누두|함소원누드보기|자살|음독|청산가리|청산가루|테마샵|테마몰|테마가게|테마상점|모바일몰|모바일샵|브랜드샵|스타샵|선물상점|음반상점|음악상점|카페상점|까페상점|카패상점|음반가게|음반샵|음반몰|신고센터|뮤직샵|뮤직몰|음악샵|음악가게|음악몰|우수고객|도우미|고객센터|고객센타|고객샌터|고객샌타|할인쿠폰|카페몰|카페샵|까페몰|까페샵|카패몰|까패몰|까패샵|캐릭터몰|캐릭터샵|케릭터몰|케릭터샵|게임머니|가게주인|기프트샵|기프트몰|아이템샵|아이템몰|아바타샵|아바타몰|쾌스천맨|쾌스천걸|퀘스천맨|퀘스천걸|선물가게|선물몰|선물샵|아바타|주인장|블로거|블로깅|불로거|불로깅|볼로거|볼로깅|볼르거|볼르깅|불르거|불르깅|블로그|블르그|불로그|불르그|볼로그|볼르그|네이버|내이버|운영자|관리자|어드민|마스터|엔에치엔|엔에치앤|엔애치앤|엔애치엔|앤에치엔|앤에치앤|앤애치앤|앤애치엔|엔에취엔|엔에취앤|엔애취엔|앤에취엔|앤에취앤|앤애취앤|앤애취엔|페이퍼|지식인|쥬니버|미즈클럽|토크광장|포토앨범|마이홈|엔메거진|앤메거진|엔매거진|앤매거진|미즈네|키워드샵|엔토이|폴에버|폴애버|한게임|한개임|앤토이|블로그씨|매니저|메니저|매니져|메니져|스탭|스텝|개삽년|개세이|개지랄|까자|레즈비언|멜섹|문섹|부부교환|빡우리|빡울|새끈|새끈남|새끈녀|색남|색폰"
    			+ "|성인용|성인잡지|십팔금|쌔|쌔깐|쌔끈|쌕폰|씌팍|씨발넘|씨발년|씨발놈|씨발뇬|씨버럴|씨보랄|씨보럴|씨부럴|씨부리|씹보지|씹색|씹세이|씹쌔기|씹자지|씹탱구리|야캠|원조|원조교재|정품게임|젖꼭지|젖탱|젖탱이|젼나|좆같|좆꼴리|좆빠|좇같|좇꼴려|좇꼴리|좇빠|지미랄|체모|캠색|캠섹|컴색|폰쌕|호로새끼|호스테스바|호스트바|화상색|화상섹";
    	String[] keyWords = swearWord.split("\\|");

    	CustomerNickNameRVO rvo = null;
    	// 닉네임 길이 30byte 체크
    	if(nickname.getBytes().length > 30) {
    		rvo = new CustomerNickNameRVO();
    		rvo.setResultCode("816");
    		rvo.setResultMessage("닉네임 길이는 30byte입니다.");
    		return rvo;
    	}

    	// 글자수 체크 및 한글/숫자/영문 체크
    	if(!Pattern.matches("^[0-9a-zA-Zㄱ-ㅎㅏ-ㅣ가-힣]*$", nickname)) {
    		rvo = new CustomerNickNameRVO();
    		rvo.setResultCode("817");
    		rvo.setResultMessage("닉네임에 특수문자가 포함되어있습니다.");
    		return rvo;
    	}

       	// 금칙어 체크
    	for(String word:keyWords) {
    		if(nickname.length() >= word.length()) {
    			if(nickname.indexOf(word) > -1) {
	    			LOG.info("욕설 : "+ word);
	    			rvo = new CustomerNickNameRVO();
	    			rvo.setResultCode("818");
	        		rvo.setResultMessage("닉네임에 욕설이 포함되어 있습니다.");
	        		return rvo;
	    		}
    		}
    	}

    	// 닉네임 중복 체크
    	Integer cnt = customerMapper.searchCustomerNickName(customerNickNameSVO);
    	if(cnt > 0) {
    		rvo = new CustomerNickNameRVO();
    		rvo.setResultCode("815");
    		rvo.setResultMessage("중복된 닉네임입니다.");
    		return rvo;
    	}

    	return rvo;
    }

    /**
     * 사용 제한 체크
     * @author heomh
     * @since 2020. 03. 13.
     * @param customerUseLmtSVO
     * @return
     */
    @Override
    public CustomerUseLmtRVO customerUseLmtCheck(CustomerUseLmtSVO customerUseLmtSVO){
		String useLmtYn = "";
		String type = "";
        int limitCount = 6;
        int limitTime = 60000;
		long limitSecond = 0; // 남은제한시간
        // 01: EMC 이용권등록, 07: 보안 인증 , 06: 점유 인증, 05: 본인 인증, 12: 고객번호 인증(KSHOPSR-19147 - 신규추가)
		if(!"01".equals(customerUseLmtSVO.getUseLmtTpCd()) && !"05".equals(customerUseLmtSVO.getUseLmtTpCd()) && !"06".equals(customerUseLmtSVO.getUseLmtTpCd())
				&& !"07".equals(customerUseLmtSVO.getUseLmtTpCd()) && !"12".equals(customerUseLmtSVO.getUseLmtTpCd())
				) {
			customerUseLmtSVO.setUseLmtTpCd("99");	// sms 발송 차단의 경우 모든 페이지에서 동일하게 적용 되도록 처리하기 위해 코드 99로 변환
		}

        // 점유 인증의 경우 카운터를 5회 제한, 그 외는 4회 (본인인증)
        //KSHOPSR-19147 - 신규 점유인증 추가로 시간제한을 10분으로 변경하기 위해서 추가
        if("06".equals(customerUseLmtSVO.getUseLmtTpCd()) || "12".equals(customerUseLmtSVO.getUseLmtTpCd())) {
            limitTime = 600000;
        }


		CustomerUseLmtRVO customerUseLmtRVO = customerMapper.getCustomerUseLmtCtl(customerUseLmtSVO);
		// 고객사용제한관리 데이터가 있는 경우
		if(customerUseLmtRVO != null) {
			useLmtYn = customerUseLmtRVO.getUseLmtYn();
			type = "sms";
			Date nowDate = customerUseLmtRVO.getNowDate();			// DB현재시간
			Date accessBdate = customerUseLmtRVO.getAccessDate();		// 접근시작일시
			long longNowDate = nowDate.getTime();
			long longAccessDate = accessBdate.getTime();

//				logger.debug("longNowDate-longAccessDate = "+Long.toString(longNowDate-longAccessDate));

			// 제한여부가 제한인 경우
			if("1".equals(useLmtYn)) {
				Date limitBdate = customerUseLmtRVO.getUseLmtBgnDtm();	// 제한시작일시
				Date limitEdate = customerUseLmtRVO.getUseLmtClDtm();	// 제한종료일시
				long longLimitBdate = limitBdate.getTime();
				long longLimitEdate = limitEdate.getTime();
				limitSecond = longLimitEdate-longNowDate;														// 제한종료시간 - 현재시간

//					logger.debug("limitSecond = "+Long.toString(limitSecond));

				// 제한 시간이 지난 경우 (제한 종료 시간이 DB현재 시간보다 작은 경우)
				if(longLimitEdate < longNowDate) {
					// 초기화 및 접근 횟수 1회로 업데이트
					customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
					useLmtYn = "0";
				// 제한 시간이 지나지 않은 경우
				} else {
					int accessCount = customerUseLmtRVO.getCnncCnt() + 1;
					// 접근시작 1분 이내 (DB현재시간 - 접근시작시간)
					if(longNowDate-longAccessDate < 60000) {
						// 횟수가 59회 미만인 경우
						if(accessCount < 59) {
							// sms 1분 발신 제한 인 경우 시도 횟수 업데이트
							customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
						// 횟수가 59회 이상 인 경우
						} else {
							// 제한 시간이 1분 인 경우
							if(longLimitEdate - longLimitBdate == 60000) {
								// 제한시간 2시간으로 변경
								type = "ip";
								customerUseLmtSVO.setType("ip");
								customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
								limitSecond = 7200000;							// 최초 ip차단 문구 7200000초로 알럿 나오는 이슈로 인하여 초기갑 초기값 60000으로 셋팅
							}
						}
					}
					// ip차단
					if(longLimitEdate-longLimitBdate > 60000) {
						type = "ip";
					}
				}
			// 제한여부가 허용인 경우
			} else {
				int accessCount = customerUseLmtRVO.getCnncCnt() + 1;
                customerUseLmtRVO.setCnncCnt(accessCount);
                
                // 보안 인증 요청은 다르게 처리
                if("07".equals(customerUseLmtSVO.getUseLmtTpCd())) {
                    // 횟수가 5회 미만인 경우
                    if(accessCount < 5) {
                        // 접근시작 2분 이내
                        if(longNowDate-longAccessDate < 120000) {
                            // 접근 횟수 업데이트
                            customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
                            // 접근시작 2분 이후
                        } else {
                            // 초기화 및 접근 횟수 1회로 업데이트
                            customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
                        }
                        // 횟수가 5회 이상인 경우
                    } else {
                        // 제한시간 5분 및 횟수 업데이트
                        useLmtYn = "1";
                        customerUseLmtSVO.setType("alpha");
                        customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
                        limitSecond = 300000;
                    }
                } else {
                    // 횟수가 ${limitCount}회 미만인 경우
                    if(accessCount < limitCount) {
                        // 접근시작 ${limitTime}분 이내
                        if(longNowDate-longAccessDate < limitTime) {
                            // 접근 횟수 업데이트
                            customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
                            // 접근시작 ${limitTime}분 이후
                        } else {
                            // 초기화 및 접근 횟수 1회로 업데이트
                            customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
                        }
                        // 횟수가 {limitCount}회 이상인 경우
                    } else {
                        // 제한시간 1분 및 횟수 업데이트
                        useLmtYn = "1";
                        if(!"05".equals(customerUseLmtSVO.getUseLmtTpCd())) {
                            customerUseLmtSVO.setType("jyAuth");
                        } else {
                            customerUseLmtSVO.setType(type);
                        }
                        customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
                        limitSecond = limitTime;
                    }
                }
			}
		// 고객사용제한관리 데이터가 없는 경우
		} else {
			// 고객사용제한관리 데이터 인서트
			customerUseLmtRVO = new CustomerUseLmtRVO();
			customerMapper.insertCustomerUseLmtCtl(customerUseLmtSVO);
			useLmtYn = "0";
		}

		// 허용 인 경우
		if("0".equals(useLmtYn)) {
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		// 제한 인 경우
		} else {
			String msg = "";
			String msgBeg = "최대 문자 발송";
			if("01".equals(customerUseLmtSVO.getUseLmtTpCd())) msgBeg = "이용권 등록";

			if("sms".equals(type)) {
				msg = "최대 문자 발송 회수가 초과되어 "+Long.toString(limitSecond/1000)+"초 이후에 시도해주세요.";
				msg = msgBeg+" 회수가 초과되어 "+Long.toString(limitSecond/1000)+"초 이후에 시도해주세요.";
			} else {
				msg = "최대 문자 발송 회수가 초과되어 "+Long.toString(limitSecond/60000)+"분 이후에 시도해주세요.";
				msg = msgBeg+" 회수가 초과되어 "+Long.toString(limitSecond/60000)+"분 이후에 시도해주세요.";
			}
            customerUseLmtRVO.setRemainTime(limitSecond/1000);
			customerUseLmtRVO.setMessage(msg);
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		}

		return customerUseLmtRVO;
	}

    @Override
	public boolean checkNewCustomer(EventValidationSVO customerSVO) {

    	if(StringUtil.isNotEmpty(customerSVO.getIntgEventId())) {
    		CouponRVO rvo = promotionMapper.getEventInfo(customerSVO);
    		if(rvo != null) {
    			customerSVO.setIntgEventBgnDtm(rvo.getIntgEventBgnDtm());
    			customerSVO.setIntgEventClDtm(rvo.getIntgEventClDtm());
    		} else {
    			return false;
    		}
    	}

		String result = customerMapper.selectNewCustomer(customerSVO);
    	if (StringUtil.isNotEmpty(result)) {
    		return true;
    	}
    	return false;
	}

    public boolean updateCustomerMktAgree(CustomerMktAgreeSVO svo) {
        int result = customerMapper.updateCustomerMktAgree(svo);
        if (result > 0) {
            return true;
        }
        return false;
    }

    /**
     * 이메일 중복 체크
     * @author 김형태
     * @since 2020. 07. 08.
     * @param customerUseLmtSVO
     * @return
     */
    @Override
	public CustomerRVO searchCustomerEmail(@Valid String email) {
    	return customerMapper.getCustomerEmail(email);
	}

    /**
     * 이메일 인증 정보 조회
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerSVO
     * @return
     */
    @Override
    public CustomerAuthEmailRVO searchEmailAuthCustomer(CustomerAuthEmailSVO customerAuthEmailSVO) {
   		return customerMapper.searchEmailAuthCustomer(customerAuthEmailSVO);
    }

    /**
     * 이메일 인증 저장
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
    public boolean insertCustomerMailAuth(CustomerAuthEmailSVO svo) {
    	int result = customerMapper.insertCustomerMailAuth(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
    }

    /**
     * Customer 이메일 인증 완료
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
    public boolean updateCustEmailAuthYn(CustomerAuthEmailSVO svo) {
    	int result = customerMapper.updateCustEmailAuthYn(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
    }

    /**
     * email 사용 인증 완료
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
    public boolean updateUseEmailAuthYn(CustomerAuthEmailSVO svo) {
    	int result = customerMapper.updateUseEmailAuthYn(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
    }

    /**
     * Customer 이메일 인증 완료 - ID 변경
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
    public boolean updateCustIDChange(CustomerAuthEmailSVO svo) {
    	int result = customerMapper.updateCustIDChange(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
    }

    /**
     * Customer 이메일 인증 완료  - 이메일 변경
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
    public boolean updateCustEmailChange(CustomerAuthEmailSVO svo) {
    	int result = customerMapper.updateCustEmailChange(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
    }

	public boolean deleteCustAuthCode(CustomerAuthEmailSVO svo) {
		int result = customerMapper.deleteCustAuthCode(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
	}

	public CustomerNickNameRVO updateNickName(@Valid CustomerNickNameSVO customerNickNameSVO) {
		// 닉네임 유효성 체크
    	CustomerNickNameRVO rvo = checkNickName(customerNickNameSVO);

    	if(rvo == null) {
    		// 닉네임 등록/수정
    		Integer result = 0;
    		if("Y".equals(customerNickNameSVO.getChgNcknmNm())) {
		    	if(!StringUtils.isEmpty( customerNickNameSVO.getNcknmNm() )) {
		    		result = customerMapper.insertCustomerNickName(customerNickNameSVO);
		    	}
    		}

	    	rvo = new CustomerNickNameRVO();
	    	if (result > 0) {
	    		rvo.setResultCode("200");
	    		rvo.setResultMessage("정상 처리 되었습니다.");
	    	} else {
	    		rvo.setResultCode("400");
	    		rvo.setResultMessage("처리에 실패 하였습니다.");
	    	}
    	}
    	return rvo;
	}

	public CustomerNickNameRVO deleteNickName(@Valid CustomerNickNameSVO customerNickNameSVO) {
		// 닉네임 유효성 체크
    	CustomerNickNameRVO rvo = new CustomerNickNameRVO();

		// 닉네임 등록/수정
		Integer result = 0;

	    if(!StringUtils.isEmpty( customerNickNameSVO.getNcknmNm() )) {
	    	result = customerMapper.deleteCustomerNickName(customerNickNameSVO);
		}

    	if (result > 0) {
    		rvo.setResultCode("200");
    		rvo.setResultMessage("삭제 처리 되었습니다.");
    	} else {
    		rvo.setResultCode("400");
    		rvo.setResultMessage("사용중인 계정의 닉네임이 없습니다.");
    	}
    	return rvo;
	}

	/**
     * Customer 이메일  - 이메일 변경
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
	public boolean updateEmailAddr(CustomerChangeEmailSVO svo) {
		int result = customerMapper.updateEmailAddr(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
	}

    /**
     * Customer 이메일인증이력 처리여부 조회
     * @author taeyong
     * @since 2025. 07. 11.
     * @param svo
     * @return
     */
    public String searchPushEmailYn(CustomerChangeEmailSVO svo) {
        if (customerMapper.searchPushEmailYn(svo) > 0) {
            return "Y";
        } else {
            return "N";
        }
    }

	/**
     * Customer 맞춤형 광고 변경
     * @author 김형태
     * @since 2020. 07. 09.
     * @param customerUseLmtSVO
     * @return
     */
	public boolean updateCustomAdConfirm(CustomerAuthEmailSVO svo) {
		int result = customerMapper.updateCustomAdConfirm(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
	}

    /**
     * Customer KT 그룹 마케팅 동의 적용
     * @author 김창규
     * @since 2021. 01
     * @return boolean
     */
    public boolean updateKTgroupAdConfirm(CustomerAuthEmailSVO svo) {
        int result = customerMapper.updateKTgroupAdConfirm(svo);
        if (result > 0) {


            try{

                /** get phoneNo*/
                CustomerReceptionSVO customerSVO = new CustomerReceptionSVO();
                customerSVO.setCstId(svo.getCustId());
                CustomerReceptionRVO customerRVO = customerMapper.getCustomerReceptionForMessage(customerSVO);


                /** send SMS */
                SMSSendSVO smsvo = new SMSSendSVO();
                smsvo.setCustId(svo.getCustId());
                smsvo.setCustPhoneNum(customerRVO.getPhoneNo());
                smsvo.setSmsKnd("update_ktgroupad");
                smsvo.setData(svo.getKtGroupAdRcvYn());
                smsvo.setInstprId(svo.getInstprId());
                smsvo.setMdfprId(svo.getMdfprId());


                /** sms 발송*/
                messageService.sendSms(smsvo);

            }catch(Exception e) {
                LOG.error("SEND SMS ERROR : {}", e.getMessage());
            }

            return true;
        }
        return false;
    }

    /**
     * Customer 맞춤형 상품 및 혜택 안내
     * @author
     * @since
     * @return boolean
     */
    public boolean updateRmdPrdRcvConfirm(CustomerAuthEmailSVO svo) {
    	//String webId = svo.getWebMmrId();
        String webId = svo.getCustId();
    	int result = 0;
    	LOG.info("=============updateRmdPrdRcvConfirm >>>>>>>>>>>>> webId : " + webId);
    	if (webId != null) {
    		//회원정보 수정일 경우
    		result = customerMapper.updateRmdPrdRcvConfirm(svo);
    	}
        //webId = null 일 경우는 회원가입 일경우
        if (result > 0 || webId == null) {
            try{
                /** get phoneNo*/
                CustomerReceptionSVO customerSVO = new CustomerReceptionSVO();
                customerSVO.setCstId(svo.getCustId());
                CustomerReceptionRVO customerRVO = customerMapper.getCustomerReceptionForMessage(customerSVO);

                /** send SMS */
                SMSSendSVO smsvo = new SMSSendSVO();
                smsvo.setCustId(svo.getCustId());
                smsvo.setCustPhoneNum(customerRVO.getPhoneNo());
                smsvo.setSmsKnd("update_rmdPrdRcv");
                smsvo.setData(svo.getRmdPrdRcvYn());
                smsvo.setInstprId(svo.getInstprId());
                smsvo.setMdfprId(svo.getMdfprId());

                /** sms 발송*/
                messageService.sendSms(smsvo);
                //return true;
            }catch(Exception e) {
                LOG.error("SEND SMS ERROR : {}", e.getMessage());
            }
            return true;
    	}
        return false;
    }

	/**
     * 이메일 중복 체크
     * @author 김형태
     * @since 2020. 07. 08.
     * @param customerUseLmtSVO
     * @return
     */
    @Override
	public CustomerRVO getEmailAuthInfo(CustomerAuthEmailSVO svo) {
    	return customerMapper.getEmailAuthInfo(svo);
	}

    /**
     * Customer 휴면방지기간 설정
     * @author jhn
     * @since 2020. 11. 02.
     * @param CustomerSVO
     * @return
     */
    @Override
	public boolean updateChangeDormandy(CustomerSVO customerSVO) {
		int result = customerMapper.updateChangeDormandy(customerSVO);
        if (result > 0) {
            return true;
        }
        return false;
	}

    /**
     * Customer 개인통관고유부호 변경 설정
     * @author jhn
     * @since 2020. 12
     * @param CustomerSVO
     * @return
     */
	public boolean upadteChangeUniPassNum(@Valid CustomerSVO customerSVO) {
		int result = customerMapper.upadteChangeUniPassNum(customerSVO);
		LOG.info("updateChangeUniPassNum result ============> : " + result);
		LOG.info("updateChangeUniPassNum 개인통관고유번호 ============> : " + customerSVO.getIndvIhrtCuclMark());
        if (result > 0) {
            return true;
        }
        return false;
	}

	/**
     * Customer 개인통관고유부호 변경 설정
     * @author jhn
     * @since 2020. 12
     * @param CustomerSVO
     * @return
     */
	public boolean deleteChangeUniPassNum(@Valid CustomerSVO customerSVO) {
		int result = customerMapper.deleteChangeUniPassNum(customerSVO);
		LOG.info("updateChangeUniPassNum result ============> : " + result);
		LOG.info("updateChangeUniPassNum 개인통관고유번호 ============> : " + customerSVO.getIndvIhrtCuclMark());
        if (result > 0) {
            return true;
        }
        return false;
	}

	/**
     * 개인통관고유부호 유효성 체크
     * @author jhn
     * @since 2020. 12
     * @param CustomerSVO
     * @return
     * @throws Exception
     */
    @Override
    public CustomerRVO uniPassNumCheck(CustomerSVO customerSVO) throws RestException {
    	CustomerRVO customerRvo = new CustomerRVO();

        String uniPassNum = customerSVO.getIndvIhrtCuclMark();
        String uniPassName = customerSVO.getCustNm().trim();
        String uniPassPhone = customerSVO.getCustPhone().trim();
        String cstId = customerSVO.getCstId();

        LOG.info("개인통관고유부호 유효성 체크 (통관번호) uniPassNum / uniPassName / 크기==========================>  "
        + uniPassNum + "/" + uniPassName + "/" + uniPassNum.getBytes().length);
        LOG.info("=====unipassinfo : " + uniPassNum + "/" + uniPassName + "/" + uniPassPhone + "/" + cstId);

        // 고객번호가 있으면서 전화번호가 숫자로만 되어 있지 않은 경우 고객번호로 전화번호 조회하여 세팅
        if(!CommonUtil.isNumberString(uniPassPhone) && (null != cstId && !"".equals(cstId))) {
            // 전화번호가 숫자로만 되어 있지 않은 경우 고객 번호로 전화번호 확인하여 세팅 필요 2022-04-07 by Andrew Kim
            String phoneNo = "";
            phoneNo = customerMapper.getCstPhone(cstId);

            if(null != phoneNo && !"".equals(phoneNo) && 0 < phoneNo.length()) {
                uniPassPhone = phoneNo;
            }
        }
        LOG.info("=====unipassphone : " + uniPassPhone);
        UnipassModelSVO svo = new UnipassModelSVO();
        svo.setPersEcm(uniPassNum);
        svo.setPltxNm(uniPassName);
        svo.setCralTelno(uniPassPhone);

        UnipassModelRVO rvo = new UnipassModelRVO();
        RestResponse<UnipassModelRVO> restResponse = new RestResponse<UnipassModelRVO>();

        try {
        	if(uniPassNum.getBytes().length == 13) {
        		restResponse = (RestResponse<UnipassModelRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/unipass/retrievePersEcm", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
                rvo = objectMapper.convertValue(restResponse.getData(), UnipassModelRVO.class);
                LOG.info(">>>>> 개인통관고유부호 sucess : ====> " + rvo.isSuccess());
                LOG.info(">>>>> 개인통관고유부호 getTCnt : ====> " + rvo.getTCnt());
                LOG.info(">>>>> 개인통관고유부호 getNtceInfo : ====> " + rvo.getNtceInfo());

                String rvoCount = rvo.getTCnt();
                if(rvo.isSuccess()) {	//연결
                	if(rvoCount.equals("1")) {
                    	//개인통관고유부호 유효성 일치
                		customerRvo.setResultCode("01");
                		customerRvo.setResultMessage("success");
                    }else if(rvoCount.equals("0")){
                    	//개인통관고유부호 유효성 불일치
                    	customerRvo.setResultCode("02");
                		customerRvo.setResultMessage("false");
                    }else {
                    	customerRvo.setResultCode("-1");
                		customerRvo.setResultMessage("시스템 장애");
                    }
                }else {
                	customerRvo.setResultCode("-1");
            		customerRvo.setResultMessage("연결 실패");
                }
        	}
        } catch (Exception e) {
            LOG.error("개인통관고유부호 에러  : {}", e);
            throw e;
        }

        return customerRvo;

    }

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerRestoreSVO)
    */
   @Override
   public List<CustomerRestoreRVO> searchDuplSnsUsridList(CustomerRestoreSVO cstRestoreSVO) {
       return customerMapper.searchDuplSnsUsridList(cstRestoreSVO);
   }

   /**
    * 기본 배송지 갯수 조회
    * @author soom1021
    * @since 2019. 11. 29.
    * @param customerSVO
    * @return
    */
   @Override
   public int searchBscAddrYCnt(CustomerRestoreSVO cstRestoreSVO) {

       Integer result = customerMapper.searchBscAddrYCnt(cstRestoreSVO);

       if (result != null) {
           return result;
       } else {
           return 0;
       }
   }

   /**
   * [메소드 설명]
   * [params 설명]
   * [return 설명]
   * [throws 설명]
   * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerRestoreSVO)
   */
  @Override
  public CustomerRestoreRVO maxDlvAddrId(CustomerRestoreSVO cstRestoreSVO) {
      return customerMapper.maxDlvAddrId(cstRestoreSVO);
  }

  /**
   * 파기 회원 조회
   * @author soom1021
   * @since 2019. 11. 29.
   * @param customerSVO
   * @return
   */
  @Override
  public int destroyCstInfoCnt(CustomerRestoreSVO cstRestoreSVO) {

      Integer result = customerMapper.destroyCstInfoCnt(cstRestoreSVO);

      if (result != null) {
          return result;
      } else {
          return 0;
      }
  }

  public boolean updateTvMobilePassword(@Valid CustomerSettopPasswordSVO customerSPSVO) {
		// TODO Auto-generated method stub
	  int result = 0;
	  int result2 = 0;
	  int result3 = 0;

	  if (!StringUtils.isEmpty(customerSPSVO.getSaid()) && "MC".equals(customerSPSVO.getInstprId())) {
		  	String rSapw = "";
			String spNowSapw = "";
		  	customerSPSVO.setSapw(passwordEncoder.encode(customerSPSVO.getSapw()));
			customerSPSVO.setNowSapw(passwordEncoder.encode(customerSPSVO.getNowSapw()));

			if( customerSPSVO.getSaid().indexOf("\"") > -1) {
				customerSPSVO.setSaid(  StringUtils.replace( customerSPSVO.getSaid(), "\"", ""));
	      	}

			if(null != customerSPSVO.getSaid() && !"".equals(customerSPSVO.getSaid()) && 40 < customerSPSVO.getSaid().length()) {
			    LOG.error("ERROR : SAID값이 잘못되었습니다. - " + customerSPSVO.getSaid());
			    return false;
            }

	       //현재 비밀번호 조회
	       CustomerRVO customerRvo = new CustomerRVO();
	       customerRvo = customerMapper.findTvMobilePassword(customerSPSVO);
	       if(CommonUtil.nvl(customerRvo).contentEquals("") || !(customerRvo.getSapw().equals(customerSPSVO.getNowSapw()))) {
	    	   LOG.info("기존 비밀번호가 존재 하지 않을 경우 (said가 동일할 경우 비밀번호 update, said가 없을 경우 새로 생성)");
	    	  // LOG.info("customerRvo.getSapw() : " + customerRvo.getSapw());
	    	  // LOG.info("customerSPSVO.getNowSapw() : " + customerSPSVO.getNowSapw());
	    	   //비밀번호가 null 경우 : 1. said가 동일할 경우 update , 2. said가 없을경우 insert
	    	   result = customerMapper.updateTvMobileStboxId(customerSPSVO);
	    	   result2 = customerMapper.updateTvPwd(customerSPSVO);	//전체 비밀번호 update
	    	   result3 = customerMapper.updateTvMobilePassword(customerSPSVO);

	    	   LOG.info("result : " + result + "result3 : " + result3);

	    	   if(result >0 && result3 >0) {
	    		   LOG.info("업데이트 성공");
	    			return true;
	    		}
	       }else {
	    	   rSapw = customerRvo.getSapw();
	    	   spNowSapw = customerSPSVO.getNowSapw();
	    	   if(rSapw.equals(spNowSapw)) {
	    		   LOG.info("기존 비밀번호가 존재할 경우 (said가 동일할 경우 비밀번호 update, said가 없을 경우 새로 생성)");
	    		   //비밀번호가  null 아닐 경우 : 1. said가 같고 동일한 비밀번호가 존재할 경우 alert 노출
	    		   return false;
	    		}
	    	   /*else {
	 	    	   //비밀번호가 null 아닐 경우 : 1. 비밀번호가 서로 다를 경우
	    		   result = customerMapper.updateTvMobileStboxId(customerSPSVO);
	 	    	   result2 = customerMapper.updateTvMobilePassword(customerSPSVO);
	 	    	   if(result >0 && result2 >0) {
	 	    			return true;
	 	    		}
	    		}*/
	       }

	  }
	  LOG.info("업데이트 실패");
	  return false;

  }

  /**
   * @param customerFindSVO
   * @return
   */
  @Override
  public List<CustomerRVO> searchCustomerTv(@Valid CustomerTvSVO  customerTvSVO) {
      return customerMapper.searchCustomerTv(customerTvSVO);
  }

  /**
   * TV 비밀번호 설정 유무
   * @author soom1021
   * @since 2019. 11. 29.
   * @param customerSVO
   * @return
   */
  @Override
  public int searchTvPwCnt(CustomerTvSVO customerTvSVO) {

      Integer result = customerMapper.searchTvPwCnt(customerTvSVO);

      if (result != null) {
          return result;
      } else {
          return 0;
      }
  }

  /**
  * [메소드 설명]
  * [params 설명]
  * [return 설명]
  * [throws 설명]
  * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
  */
 @Override
 public CustomerRVO searchInvldCustomer(CustomerSVO customerSVO) {
     return customerMapper.searchInvldCustomer(customerSVO);
 }

    /**
     * 15세 여부 체크
     * @param cstId
     */
    public boolean chkAge15(String cstId) {

        /** 생년월일이 없는경우 15세이하로 처리*/
        if(cstId==null)
            return false;

        String cstBirth = customerMapper.selectBirDate(cstId);
        if(cstBirth==null || "0000-00-00".equals(cstBirth) ){
            return false;
        }

        LocalDate now = LocalDate.now();
        LocalDate parsedBirthDate = LocalDate.parse(cstBirth, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        int age = now.minusYears(parsedBirthDate.getYear()).getYear();

        if (parsedBirthDate.plusYears(age).isAfter(now)) {
            age--;
        }

        return age > 14;
    }


	/**
	 * OTT VOD 시청여부 조회
	 * @author heomh
	 * @since 2021. 02. 24.
	 * @param EventValidationSVO
	 * @return
	 */
	public boolean ottVodPlayYn(EventValidationSVO customerSVO) {
		int result = customerMapper.selectOttVodPlay(customerSVO);
		if (result > 0) {
			return true;
		}
		return false;
	}

    /**
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cst.api.service.CustomerService#searchCustomer(com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO)
    */
   @Override
   public CustomerRVO checkIdentiDormantCustomer(CustomerRestoreSVO cstRestoreSVO) {
       return customerMapper.checkIdentiDormantCustomer(cstRestoreSVO);
   }

   @Override
   public boolean checkFirstBuy(EventValidationSVO customerSVO) {
 	  if(StringUtil.isNotEmpty(customerSVO.getIntgEventId())) {
 		  CouponRVO rvo = promotionMapper.getEventInfo(customerSVO);
 		  if(rvo != null) {
 		  	  customerSVO.setIntgEventBgnDtm(rvo.getIntgEventBgnDtm());
 			  customerSVO.setIntgEventClDtm(rvo.getIntgEventClDtm());
 		  } else {
 			  return false;
 	      }
 	  }

 	  int result = customerMapper.getCustOrderCount(customerSVO);
 	  if( result == 0 ) {
 		  int count = customerMapper.selectFirstBuy(customerSVO);
 		  if( count > 0 ) return true;
 	  }
 	  return false;
   }

   @Override
   public boolean checkSmsAgree(EventValidationSVO customerSVO) {
 	  if(StringUtil.isNotEmpty(customerSVO.getIntgEventId())) {
 		  CouponRVO rvo = promotionMapper.getEventInfo(customerSVO);
 		  if(rvo != null) {
 		  	  //customerSVO.setIntgEventBgnDtm(rvo.getIntgEventBgnDtm());
 			  customerSVO.setIntgEventClDtm(rvo.getIntgEventClDtm());
 		  } else {
 			  return false;
 	      }
 	  }


 	  String result = customerMapper.selectSmsReciveAgree(customerSVO);
 	  if (StringUtil.isNotEmpty(result)) {
 		  return true;
 	  }

 	  return false;
   }

   @Override
   public CustomerRVO searchCstLevel(CustomerSVO customerSVO) {
       return customerMapper.searchCstLevel(customerSVO);
   }

   @Override
   public  List<CustomerRVO> searchFrcCstLevel(CustomerSVO customerSVO) {
       return customerMapper.searchFrcCstLevel(customerSVO);
   }

    /**
     * 임직원여부체크
     * @author 20110002
     * @since 2021. 07. 05.
     */
    @Override
    public boolean checkEmployee(String cstId) {

       Map<String, Object> map = new HashMap<>();
       map.put("cstId",cstId);

       return promotionMapper.getEmYn(map) > 0;
    }

    /**
     * KT 그룹 제3자 정보 동의 등록 및 수정
     * @param svo
     * @return
     * @throws RestException
     */
    public boolean mdyKtGrp3rdInfAg(CustomerSVO svo)  throws RestException {

        boolean     bResult     = false;
        Map<String, Object> paramMap = new HashMap<String, Object>();

        paramMap.put("RCV_CHN_ID", "KA01"); // 접수 채널
        paramMap.put("CUST_CI", svo.getIpinCiNo()); // 고객 CI 정보
        paramMap.put("CUST_ID", svo.getCstId());
        paramMap.put("AD_RCV_AGRMENT_YN", CommonUtil.nvl(svo.getAdRcvYn()).equalsIgnoreCase("") ? "N" : svo.getAdRcvYn()); // 광고수신동의여부
        paramMap.put("AD_RCV_MEDIA_CD", "MED001|MED002|MED003|MED004"); // 광고수신매체코드

        paramMap.put("REG_ID", svo.getWebMmrId()); // 등록ID

        // 고객동의 정보 셋팅
        Map<String, Object> param1 = new HashMap<String, Object>(); // KT
        Map<String, Object> param2 = new HashMap<String, Object>(); // BC
        Map<String, Object> param3 = new HashMap<String, Object>(); // K뱅크

        ArrayList<Map<String, Object>> list = new ArrayList<Map<String, Object>>();

        param1.put("PRVDR_GRP_CHN_ID", "KAG1");
        param1.put("RCVR_GRP_CHN_ID", "KTG1");
        param1.put("AGRMENT_YN", svo.getRcvrGrpKtAgrYn());

        param2.put("PRVDR_GRP_CHN_ID", "KAG1");
        param2.put("RCVR_GRP_CHN_ID", "BCG1");
        param2.put("AGRMENT_YN", svo.getRcvrGrpBcAgrYn());

        /*param3.put("PRVDR_GRP_CHN_ID", "KAG1");
        param3.put("RCVR_GRP_CHN_ID", "KBG1");
        param3.put("AGRMENT_YN", svo.getRcvrGrpKbAgrYn());
        */
        list.add(param1);
        list.add(param2);
        //list.add(param3);

        paramMap.put("CUST_AGRMENT_INFO", list);

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Accept", "application/json");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity(paramMap, headers);
            Map<String, Object> result = (Map<String, Object>) restTemplate.postForObject(ktGrp3RdInfAgUrl + "/api/agrs/v1/cust/add", request, Map.class);

            if(result != null && result.get("RESULT_CODE").toString().equalsIgnoreCase("200")) {
                bResult = true;
            }

        } catch (Exception  e) {
            LOG.error("KT 그룹 제3자 정보 동의 등록 및 수정 오류: {}", e);
        }

        return bResult;
    }

    /**
     * 회원 CI 정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    public String searchCi(CustomerSVO svo)  throws RestException {
        return customerMapper.searchUserCi(svo.getCstId());
    }

    /**
     * @param svo
     * @return
     */
    public CustomerKtGrp3rdInfAgRVO searchKtGrp3rdInfAg(String ipinCiNo) throws RestException {

        CustomerKtGrp3rdInfAgRVO rvo = null;

        Map<String, Object> paramMap = new HashMap<String, Object>();
        paramMap.put("CUST_CI", ipinCiNo); // 고객 CI 정보
        paramMap.put("RCV_CHN_ID", "KA01");    // 제3자 정보제공 동의 관련 항목 추가 2022-08-08 by Andrew Kim

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Accept", "application/json");

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity(paramMap, headers);
            Map<String, Object> result = (Map<String, Object>) restTemplate.postForObject(ktGrp3RdInfAgUrl + "/api/agrs/v1/cust/detail", request, Map.class);
            LOG.info(">>>>>>1");
            if(result != null) {

                LOG.info(">>>>>>2");
                if(result.get("RESULT_CODE") != null && result.get("RESULT_CODE").toString().equalsIgnoreCase("200")) {
                    rvo = new CustomerKtGrp3rdInfAgRVO();
                    LOG.info(">>>>>>3");
                    rvo.setRESULT_CODE(result.get("RESULT_CODE").toString());
                    rvo.setRESULT_MSG(result.get("RESULT_MSG").toString());
                    LOG.info(">>>>>>4");
                    Map<String, Object> data = null;
                    data = result.get("DATA") != null ? (Map) result.get("DATA") : null;

                    if(data != null) {
                        LOG.info(">>>>>>5 = {}", data.get("CUST_CI").toString());
                        rvo.setCUST_CI(data.get("CUST_CI") != null ? data.get("CUST_CI").toString() : null);
                        LOG.info(">>>>>>5-1");
                        rvo.setAD_RCV_AGRMENT_YN(data.get("AD_RCV_AGRMENT_YN") != null ? data.get("AD_RCV_AGRMENT_YN").toString() : null);
                        LOG.info(">>>>>>5-2");
                        rvo.setRCV_CHN_ID(data.get("RCV_CHN_ID") != null ? data.get("RCV_CHN_ID").toString() : null);
                        LOG.info(">>>>>>6");
                        List<Map<String, Object>> custAgrmInfoList = null;
                        custAgrmInfoList = data.get("CUST_AGRMENT_INFO") != null ? (List<Map<String, Object>>)data.get("CUST_AGRMENT_INFO") : null;
                        LOG.info(">>>>>>7");
                        List<CustomerAgInfRVO> CUST_AGRMENT_INFO = new ArrayList<CustomerAgInfRVO>();
                        LOG.info(">>>>>>8");

                        if(custAgrmInfoList != null){
                            LOG.info(">>>>>>9");
                            boolean checkFlag = true;

                            for(int i=0; i<custAgrmInfoList.size(); i++) {
                                LOG.info(">>>>>>10");
                                CustomerAgInfRVO item = new CustomerAgInfRVO();
                                item.setAGRMENT_YN(custAgrmInfoList.get(i).get("AGRMENT_YN") != null ? custAgrmInfoList.get(i).get("AGRMENT_YN").toString() : null);
                                item.setPRVDR_GRP_CHN_ID(custAgrmInfoList.get(i).get("PRVDR_GRP_CHN_ID") !=null ? custAgrmInfoList.get(i).get("PRVDR_GRP_CHN_ID").toString() : null);
                                item.setRCVR_GRP_CHN_ID(custAgrmInfoList.get(i).get("RCVR_GRP_CHN_ID") != null ? custAgrmInfoList.get(i).get("RCVR_GRP_CHN_ID").toString() : null);

                                CUST_AGRMENT_INFO.add(item);
                                LOG.info(">>>>>>11");
                                if(item.getAGRMENT_YN() != null && !item.getAGRMENT_YN().equalsIgnoreCase("Y")) {
                                    checkFlag = false;
                                    LOG.info(">>>>>>12");
                                }

                                LOG.info(">>>>> CustomerAgInfRVO getAGRMENT_YN = {}", item.getAGRMENT_YN());
                                LOG.info(">>>>> CustomerAgInfRVO getPRVDR_GRP_CHN_ID = {}", item.getPRVDR_GRP_CHN_ID());
                                LOG.info(">>>>> CustomerAgInfRVO getRCVR_GRP_CHN_ID = {}", item.getRCVR_GRP_CHN_ID());

                                // KTG1
                                if(item.getRCVR_GRP_CHN_ID() != null && item.getRCVR_GRP_CHN_ID().equalsIgnoreCase("KTG1")) {
                                    rvo.setRcvrGrpKtAgrYn(item.getAGRMENT_YN());
                                    LOG.info(">>>>>>13");
                                }

                                // BCG1
                                if(item.getRCVR_GRP_CHN_ID() != null && item.getRCVR_GRP_CHN_ID().equalsIgnoreCase("BCG1")) {
                                    rvo.setRcvrGrpBcAgrYn(item.getAGRMENT_YN());
                                    LOG.info(">>>>>>14");
                                }

                                /* KBG1
                                if(item.getRCVR_GRP_CHN_ID() != null && item.getRCVR_GRP_CHN_ID().equalsIgnoreCase("KBG1")) {
                                    rvo.setRcvrGrpKbAgrYn(item.getAGRMENT_YN());
                                    LOG.info(">>>>>>15");
                                }*/
                            }
                            LOG.info(">>>>>>16");
                            rvo.setCUST_AGRMENT_INFO(CUST_AGRMENT_INFO);

                            // 전체동의 - KT 그룹 혜택 제공
                            if(checkFlag) {
                                rvo.setSubAllCheck("Y");
                            }

                            // 모두 동의
                            if(checkFlag && rvo.getAD_RCV_AGRMENT_YN() != null && rvo.getAD_RCV_AGRMENT_YN().equalsIgnoreCase("Y")) {
                                rvo.setAllCheck("Y");
                            }
                            LOG.info(">>>>>>17");
                        }
                    }
                }

            }

        } catch (ResourceAccessException e) {
            LOG.info(">>>>>>1");
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return rvo;
    }

    @Override
    public boolean updateEmailUnsubscribe(@Valid CustomerAuthEmailSVO svo) {
        return customerMapper.updateEmailUnsubscribe(svo) > 0;
    }

	@Override
	public boolean orderHistoryCheck(@Valid CustomerWithProductSVO svo) {
		return customerMapper.customerOrderCnt(svo) > 0;
	}

    @Override
    public CustomerRVO searchBzetCstLvl(CustomerSVO customerSVO) {
        return customerMapper.searchBzetCstLvl(customerSVO);
    }

    @Override
    public boolean insertBzetCstGdD(CustomerSVO svo) {
        return customerMapper.insertBzetCstGdD(svo) > 0;
    }

	@Override
	public boolean updateUseEmailAuthFailCnt(CustomerAuthEmailSVO svo) {
		int result = customerMapper.updateUseEmailAuthFailCnt(svo);
    	if (result > 0) {
    		return true;
    	}
    	return false;
	}

	 @Override
	 public CustomerRVO searchAppCrdErrYN(CustomerSVO customerSVO) {

	     CustomerRVO rvo = new CustomerRVO();

	     String showYN = "Y";

         List<CommCodeVO> configCodeList = orderMapper.selectConfigCode("APPCARD_SHOW_YN");
         if (configCodeList != null && configCodeList.size() > 0) {
             showYN = configCodeList.get(0).getCode();
             rvo.setAppCrdErrYN(showYN);
         }

	     return rvo;
	 }

    @Override
    public PromotionPasswordCmpnRVO getPromotionPasswordCmpnInfo() {
        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("EMC_EVENT_PWD_INFO");
        List<CommCodeVO> codeList = null;

        PromotionPasswordCmpnRVO rvo = new PromotionPasswordCmpnRVO();

        try {
            codeList = codeService.selectBOCodeInfo(commCodeVO);

            String useYn = "";
            String intgEventId = "";
            String cpnId = "";
            Date dpBgnDtm = null;
            Date dpClDtm = null;
            String ecPopupSeq = "";
            String ecPopupImgPt = "";
            String ecBannerImgPt = "";
            String ecBannerLink = "";
            String ecBnftPopupImgPt = "";
            String ecBnftPopupLink = "";
            String mcPopupSeq = "";
            String mcPopupImgPt = "";
            String mcBannerImgPt = "";
            String mcBannerLink = "";
            String mcBnftPopupImgPt = "";
            String mcBnftPopupLink = "";

            if(codeList != null) {
                for(CommCodeVO vo : codeList) {
                    if("USE_YN".equals(vo.getCode())) useYn = vo.getUsrDfnt1Val();
                    if("INTG_EVENT_ID".equals(vo.getCode())) intgEventId = vo.getUsrDfnt1Val();
                    if("CPN_ID".equals(vo.getCode())) cpnId = vo.getUsrDfnt1Val();
                    if("DP_BGN_DTM".equals(vo.getCode())) dpBgnDtm = DateUtil.parse(vo.getUsrDfnt1Val(), "yyyyMMddHHmmss");
                    if("DP_CL_DTM".equals(vo.getCode())) dpClDtm = DateUtil.parse(vo.getUsrDfnt1Val(), "yyyyMMddHHmmss");
                    if("POPUP_INFO_EC".equals(vo.getCode())) {
                        ecPopupImgPt = vo.getUsrDfnt1Val();
                        ecPopupSeq = vo.getUsrDfnt2Val();
                    }
                    if("BANNER_INFO_EC".equals(vo.getCode())) {
                        ecBannerImgPt = vo.getUsrDfnt1Val();
                        ecBannerLink = vo.getUsrDfnt2Val();
                    }
                    if("BNFT_POPUP_INFO_EC".equals(vo.getCode())) {
                        ecBnftPopupImgPt = vo.getUsrDfnt1Val();
                        ecBnftPopupLink = vo.getUsrDfnt2Val();
                    }
                    if("POPUP_INFO_MC".equals(vo.getCode())) {
                        mcPopupImgPt = vo.getUsrDfnt1Val();
                        mcPopupSeq = vo.getUsrDfnt2Val();
                    }
                    if("BANNER_INFO_MC".equals(vo.getCode())) {
                        mcBannerImgPt = vo.getUsrDfnt1Val();
                        mcBannerLink = vo.getUsrDfnt2Val();
                    }
                    if("BNFT_POPUP_INFO_MC".equals(vo.getCode())) {
                        mcBnftPopupImgPt = vo.getUsrDfnt1Val();
                        mcBnftPopupLink = vo.getUsrDfnt2Val();
                    }
                }
            }

            Date now = new Date();
            if("Y".equalsIgnoreCase((useYn))
                    && now.after(dpBgnDtm) && now.before(dpClDtm)) {
                rvo.setUseYn("Y");
                rvo.setIntgEventId(intgEventId);
                rvo.setCpnId(cpnId);
                rvo.setEcPopupSeq(ecPopupSeq);
                rvo.setEcPopupImgPt(ecPopupImgPt);
                rvo.setEcBannerImgPt(ecBannerImgPt);
                rvo.setEcBannerLink(ecBannerLink);
                rvo.setEcBnftPopupImgPt(ecBnftPopupImgPt);
                rvo.setEcBnftPopupLink(ecBnftPopupLink);
                rvo.setMcPopupSeq(mcPopupSeq);
                rvo.setMcPopupImgPt(mcPopupImgPt);
                rvo.setMcBannerImgPt(mcBannerImgPt);
                rvo.setMcBannerLink(mcBannerLink);
                rvo.setMcBnftPopupImgPt(mcBnftPopupImgPt);
                rvo.setMcBnftPopupLink(mcBnftPopupLink);
            } else {
                rvo.setUseYn("N");
            }
        } catch(Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
        }

        return rvo;
    }

    @Override
    public boolean isChangePassword(String cstId) {
        int result = customerMapper.isChangePassword(cstId);
        if (result > 0) {
            return true;
        }
        return false;
    }

    @Override
    public boolean provideCouponPasswordCmpn(ProvideCouponSVO svo) {
        boolean result = false;
        try {
            PromotionPasswordCmpnRVO promotionPasswordCmpnRVO = this.getPromotionPasswordCmpnInfo();

            if("Y".equals(promotionPasswordCmpnRVO.getUseYn())) {
                svo.setIntgEventId(promotionPasswordCmpnRVO.getIntgEventId());
                svo.setCpnId(promotionPasswordCmpnRVO.getCpnId());

                try {
                    CouponRVO couponRVO = promotionService.provideCoupon(svo);
                    result = true;
                } catch(Exception e) {
                    LOG.info("{} : " + e.toString(), svo.getIseCstId());
                }
            }
        } catch(Exception e) {
            LOG.error(e.toString(), e.fillInStackTrace());
        }

        return result;
    }

    @Override
	public List<CustomerRVO> searchDLGCustomerList(CustomerSVO customerSVO) {
		// TODO Auto-generated method stub
		return customerMapper.searchDLGCustomerList(customerSVO.getCstId());
	}

	@Override
	public boolean updateBirthDay(CustomerChangeBirthDaySVO customerCBSVO) {
		return customerMapper.updateBirthDay(customerCBSVO) > 0;
	}
	
	/**
     * @param customerPCSVO
     * @return
     * @throws RestException
     */
    @Override
	public boolean changeWebMmrId(CustomerChangeWebMmrIdSVO customerWMISVO){

    	CustomerFindCstIdSVO customerFindCstIdSvo     = new CustomerFindCstIdSVO();
        boolean             bResult                 = false;

        customerFindCstIdSvo.setCstId(customerWMISVO.getCstId());

        // 패스워드 검증
        if (customerMapper.searchCustomerByCstId(customerFindCstIdSvo) != null) {
            customerMapper.updateWebMmrId(customerWMISVO);

            bResult     = true;
        }

        return bResult;
    }
    
    @Override
    public boolean checkRecommandPrdBnfAgree(EventValidationSVO customerSVO) {
  	  if(StringUtil.isNotEmpty(customerSVO.getIntgEventId())) {
  		  CouponRVO rvo = promotionMapper.getEventInfo(customerSVO);
  		  if(rvo != null) {
  		  	  //customerSVO.setIntgEventBgnDtm(rvo.getIntgEventBgnDtm());
  			  customerSVO.setIntgEventClDtm(rvo.getIntgEventClDtm());
  		  } else {
  			  return false;
  	      }
  	  }


  	  String result = customerMapper.selectRmdPrdRcvConfirm(customerSVO);
  	  if (StringUtil.isNotEmpty(result)) {
  		  return true;
  	  }

  	  return false;
    }

	@Override
	public boolean checkOrderLimitCustomer(CustomerSVO svo) {
		CustomerRVO customer = customerMapper.searchCustomerByCstIdForOrderLimitChk(svo);
		boolean status = false;
		
		LOG.info("checkOrderLimitCustomer cstTpCd : " + customer.getCstTpCd());
		
		if("3003".equals(customer.getCstTpCd())) {
			status = true;
		}
		
		return status;
	}

    @Override
    public List<String> searchSnsLinkList(String cstId) {
        return customerMapper.searchSnsLinkList(cstId);
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public void updatePersonalInfo(CustomerSVO svo) throws RestException {
        boolean result = true;
        CommonUtil.setSystemId(svo);

        if(customerMapper.updatePersonalInfo(svo) <= 0) {
            result = false;
        }
        if(customerMapper.updateAddrPhoneNo(svo) <= 0) {
            result = false;
        }
        if(!result) {
            throw new RestException("개인정보 수정 중 오류가 발생했습니다.");
        }
    }

    /**
     * 최근 3개월 주문실적 조회
     *
     * @author jungmo
     * @version 1.0
     * @see <pre>
     * << 개정이력(Modification Information) >>
     *
     * 수정일         수정자       수정내용
     * ----------     --------     -------------------
     * 25. 9. 12.        jungmo      최초 생성
     * </pre>
     * @since 25. 9. 12.
     */
    @Override
    public List<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(String cstId) throws RestException {
        return customerMapper.getRecentOrderPerformance(cstId);
    }

    /**
     * APP 환경 로그인 시 UUID 검증 로직
     *
     * @author minseo
     * @version 1.0
     * @see <pre>
     * << 개정이력(Modification Information) >>
     *
     * 수정일         수정자       수정내용
     * ----------     --------     -------------------
     * 25. 10. 21.        minseo      최초 생성
     * </pre>
     * @since 25. 10. 21.
     */
    @Override
    public boolean checkRequireAuthByAppUUID(AppUUIDAuthSVO svo) throws RestException{
        boolean result = false;
        try {
            String cstId = null;
            if (WEB.equals(svo.getAuthType())) {
                // 웹회원 고객ID
                cstId = svo.getCstId();
            } else if (SNS.equals(svo.getAuthType())) {
                // SNS 로그인 정보로 고객ID 조회
                cstId = customerMapper.findCstIdByAppLoginedSnsUserId(svo);
            } else {
                throw new RestException("인증 구분 값이 누락되었습니다.");
            }
            if (isEmpty(cstId)) {
                LOG.error("[조회된 회원 정보가 없습니다.");
                throw new RestException("조회된 회원 정보가 없습니다");
            } else {
                svo.setCstId(cstId);
            }
            String APP_UUID_AUTH_STATUS = customerMapper.getAppUUIDAuthStatus(svo);

            if ("CST_UUID_MATCH".equals(APP_UUID_AUTH_STATUS)) {
                LOG.info("[{}] UUID 인증 정보가 일치합니다", APP_UUID_AUTH_STATUS);
                result = true;
            } else if ("FIRST_LOGIN".equals(APP_UUID_AUTH_STATUS)) {
                LOG.info("[{}] 최초 로그인으로 APP UUID 인증 정보를 신규 저장합니다.", APP_UUID_AUTH_STATUS);
//                customerMapper.insertAppUUIDAuthInfo(svo);
//                result = true;
                result = false;
            } else if ("REQUIRE_AUTH".equals(APP_UUID_AUTH_STATUS)) {
                LOG.info("[{}] 새로운 기기에서 로그인하였습니다. 추가 인증이 필요합니다.", APP_UUID_AUTH_STATUS);
                result = false;
            }
        } catch (Exception e) {
            LOG.error("[고객 APP 인증 이력 조회 중 오류 발생 ] === {}", e.getMessage());
            throw new RestException("고객 APP 인증 이력 정보 조회 중 오류가 발생했습니다.");
        }
        return result;
    }

    /**
     * 새로운 환경에서 APP 로그인 수행 후 추가 인증(Akamai)을 완료한 고객의 App 인증 이력 저장
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public int insertNewAppUUIDAuth(AppUUIDAuthSVO svo) throws RestException {
        LOG.info("추가 인증이 완료되어 고객 APP 인증 이력을 저장합니다.");
        try {
            String cstId = null;
            if (WEB.equals(svo.getAuthType())) {
                // 웹회원 고객ID
                cstId = svo.getCstId();
            } else if (SNS.equals(svo.getAuthType())) {
                // SNS 로그인 정보로 고객ID 조회
                cstId = customerMapper.findCstIdByAppLoginedSnsUserId(svo);
            } else {
                throw new RestException("인증 유형이 올바르지 않습니다. 인증 유형은 WEB 회원 또는 SNS 회원입니다.");
            }
            if (isEmpty(cstId)) {
                LOG.error("[조회된 회원 정보가 없습니다.");
                throw new RestException("조회된 회원 정보가 없습니다");
            } else {
                svo.setCstId(cstId);
            }

            // 추가 인증 정보가 서버에 존재하는지 교차 검증
            String APP_UUID_AUTH_STATUS = customerMapper.getAppUUIDAuthStatus(svo);
            LOG.info("추가 인증 완료된 APP 인증 정보 서버 상태 조회 결과 === {}", APP_UUID_AUTH_STATUS);

            // APP 인증이력에 일치하는 값이 없을 경우에만 DELETE/INSERT
            if (!"CST_UUID_MATCH".equals(APP_UUID_AUTH_STATUS)) {
                LOG.info(APP_UUID_AUTH_STATUS);
                // 로그인 고객 정보 조회 완료, 인증 이력이 최대 인증 이력 개수보다 작은 지 확인 :: APP_UUID_MAX_CNT = 3
                if (APP_UUID_MAX_CNT > customerMapper.getAppUUIDCntByCstId(svo.getCstId())) {
                    // 최대 인증 이력 개수 미만, UUID 저장 가능
                    return customerMapper.insertAppUUIDAuthInfo(svo);
                } else {
                    // 인증 이력이 3개 이상인 상태, 가장 오래된 이력 삭제 후 신규 UUID 저장
                    if (customerMapper.deleteOldestAppUUIDByCstId(cstId) == 0) {
                        LOG.error("로그인 사용자의 기존 APP인증 이력이 3개 이상으로 가장 오래된 인증 이력 삭제 중 오류 발생");
                        // 삭제 실패 시 예외 처리
                        throw new RestException("로그인 사용자의 기존 APP인증 이력이 3개 이상으로 가장 오래된 인증 이력 삭제 중 오류 발생"); // APP 인증 이력 3개 제한
                    } else {
                        // 가장 오래된 인증 이력 삭제 성공 시 신규 인증 정보 저장
                        return customerMapper.insertAppUUIDAuthInfo(svo);
                    }
                }
            } else {
                LOG.info(APP_UUID_AUTH_STATUS);
                return 1;
            }


        } catch (Exception e) {
            LOG.error("[고객 APP 인증 이력 저장 중 오류 발생 ] === {}", e.getMessage());
            throw new RestException("고객 APP 인증 이력 저장 중 오류가 발생했습니다.");
        }
    }

    @Override
    public int getCrtfCnt(SocialLoginSVO ciSvo) throws RestException {
        return snsAuthMainDbMapper.getCrtfCnt(ciSvo);
    }

    /**
     * 기프티쇼 이용약관 동의 대상 조회
     *
     * @author taeyong
     * @version 1.0
     * @see <pre>
     * << 개정이력(Modification Information) >>
     *
     * 수정일         수정자       수정내용
     * ----------     --------     -------------------
     * 25. 11. 24.    taeyong      최초 생성
     * </pre>
     * @since 25. 11. 24.
     */
    @Override
    public String giftiShowTermsTarget(String cstId) throws RestException {
        return customerMapper.giftiShowTermsTarget(cstId);
    }

    @Override
    public boolean giftiShowTermsAgree(CustomerSVO svo) {

        int result = customerMapper.giftiShowTermsAgree(svo);

        if (result > 0) {
            return true;
        }

        return false;
    }
}