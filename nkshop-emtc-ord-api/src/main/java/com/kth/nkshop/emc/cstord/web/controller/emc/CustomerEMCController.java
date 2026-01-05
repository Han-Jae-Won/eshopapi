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
package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.auth.TokenService;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.EmployessService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emc.cstord.web.util.CaptchaUtil;
import com.kth.nkshop.emc.cstord.web.util.KMCUtil;
import com.kth.nkshop.emtc.domain.common.EMCMemberRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.KMCAuthInfoRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdInfoYnSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DspCommCodeVO;
import org.apache.commons.codec.EncoderException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;


/**
 * [class 설명]
 *
 * @author jungmo
 * @since 2025.05.19
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.05.19    jungmo        최초작성
 *      </pre>
 */
@RestController("CstCustomerEMCController")
@RequestMapping(value = "/web/emc/customer")
@Api(value = "/web/emc/customer", description = "회원")
public class CustomerEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerEMCController.class);

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    CustomerService customerService;

    @Autowired
    EmployessService employessService;
    
    @Autowired
    private TokenService tokenService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MessageSource messageSource;

    @Value("${web.custord.url}")
    private String urlCustord;

    @Value("${kmc.ec.cp_id}")
    private String kmcCpId;

    @Value("${kmc.cert_met}")
    private String kmcCertMet;

    @Value("${kmc.ec.http.url_code}")
    private String kmcUrlCodeHttp;

    @Value("${kmc.ec.https.url_code}")
    private String kmcUrlCodeHttps;

    @Value("${kmc.ec.http.result_url}")
    private String kmcResultUrlHttp;

    @Value("${kmc.ec.https.result_url}")
    private String kmcResultUrlHttps;

    @Value("${kmc.action_url}")
    private String kmcActionUrl;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private CustOrdDefaultService custOrdDefaultService;


    @ApiOperation(value = "회원 기본정보 조회", notes = "회원 기본정보를 조회합니다.", response = EMCMemberRVO.class)
    @RequestMapping(value = "/auth/memberInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "회원 기본정보 조회 결과", response = EMCMemberRVO.class)})
    public RestResponse<EMCMemberRVO> getMemberInfo(
            @RequestParam(value = "authChange", required = false, defaultValue = "false") boolean authChange) {
        EMCMemberRVO rvo = null;
        try {
            rvo = custOrdDefaultService.getMemberBasicInfo(authChange);
        } catch (RestException e) {
            throw new RuntimeException(e);
        }
        return new RestResponse<EMCMemberRVO>(rvo,"SUCCESS","SUCCESS");
    }

    @ApiOperation(value = "비회원 기본정보 조회", notes = "비회원 기본정보를 조회합니다.", response = EMCMemberRVO.class)
    @RequestMapping(value = "/nonMemberInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "비회원 기본정보 조회결과", response = EMCMemberRVO.class)})
    public RestResponse<EMCMemberRVO> getNonMemberInfo() {
        EMCMemberRVO rvo = null;
        try {
            rvo = custOrdDefaultService.getNonMemberBasicInfo();
        } catch (RestException e) {
            throw new RuntimeException(e);
        }
        return new RestResponse<EMCMemberRVO>(rvo,"SUCCESS","SUCCESS");
    }

    /*회원가입 분기 페이지*/
    @ApiOperation(value = "회원가입 분기 페이지", notes = "회원가입 분기 페이지")
    @RequestMapping(value = "/joinMain")
    @ApiResponses({@ApiResponse(code = 200, message = "회원가입 분기 페이지")})
    public ModelAndView joinMain(HttpServletRequest request,HttpServletResponse res, CustomerSnsLinkRVO  snsRvo,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(name = "bzet_code", required = false) String bzetCode) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        /* 테스트 코드 */
        /*
        try {
            CustomerSnsLinkRVO  rvo = new CustomerSnsLinkRVO();
            rvo.setCstId("201906245281");
            rvo.setSnsTpCd("01");
            snsAuthService.createLoginInfo(res, rvo);
            // 회원 장바구니 동기화
            snsAuthService.modifySwitchMembers();
        } catch (UnsupportedEncodingException e) {
            // TODO Auto-generated catch block
        } catch (RestException e) {
            // TODO Auto-generated catch block
        }
         */
        
        LOG.info(">>>>> joinMain redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> joinMain bzet_code ({})",  bzetCode);
        
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("bzetCode",    bzetCode);
        
        mav.setViewName("ec/customer/joinMain");

        return mav;
    }

    /*회원가입*/
    @ApiOperation(value = "회원가입 시 이용약관 및 개인정보수집 안내 조회", notes = "회원가입 시 이용약관 및 개인정보수집 안내를 조회합니다.")
    @RequestMapping(value = "/join")
    @ApiResponses({@ApiResponse(code = 200, message = "조회 결과")})
    public RestResponse<HashMap<String, Object>> join(@RequestParam(value="joinType",   required=false) String joinType) throws RestException {
        checkLogin();
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<CommInfoRVO> commInfoList = new ArrayList<>();
        try {
            // KT 알파 이용 약관 (필수)
            result.put("apUseTerms",customerService.getClauseListByTerms("201", "99"));

            // 기프티쇼 이용 약관 (필수)
            result.put("gsUseTerms",customerService.getClauseListByTerms("301", "99"));

            DspCommCodeVO svo = new DspCommCodeVO();
            svo.setClsCdId("TEXT");
            svo.setCdGrpId("TEXT_TERM");

            try {
                // 개인정보 수집ㆍ이용 안내 (필수)
                svo.setCdVal("piColGdncReq");
                commInfoList.add(customerService.getCommInfoWithHtml(svo.getClsCdId(),svo.getCdGrpId(),svo.getCdVal()));

                // 개인정보 수집ㆍ이용 안내 (선택)
                svo.setCdVal("piColGdncOpt");
                commInfoList.add(customerService.getCommInfoWithHtml(svo.getClsCdId(),svo.getCdGrpId(),svo.getCdVal()));

                // 맞춤형 상품ㆍ혜택 안내 (선택)
                svo.setCdVal("rmdPrdGdncOpt");
                commInfoList.add(customerService.getCommInfoWithHtml(svo.getClsCdId(),svo.getCdGrpId(),svo.getCdVal()));

                LOG.info("getCommInfoWithHtml ::: {}",commInfoList);
                result.put("commTerms",commInfoList);
            } catch(Exception e) {
                LOG.error("join getCommInfo ::: {}", e.getMessage());
            }
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        return new RestResponse<HashMap<String, Object>>(result,"SUCCESS","SUCCESS");
    }

    /*naver 회원가입*/
    @ApiOperation(value = "네이버로 회원가입", notes = "네이버로 회원가입을 합니다.")
    @RequestMapping(value = "/naverJoin")
    @ApiResponses({@ApiResponse(code = 200, message = "네이버 회원가입 결과")})
    public ModelAndView naverJoin(HttpServletRequest request, CustomerSnsLinkRVO  snsRvo,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(name = "bzetCode", required = false) String bzetCode) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        // redirectUrl에는 bzetCode를 포함 하지만, bzetCode에는 값이 null일때 방어 코드
        if(StringUtils.isEmpty(bzetCode) && !StringUtils.isEmpty(redirectUrl)) {
            if(redirectUrl.indexOf("bzet_code=") > -1) {
                int sIndx = redirectUrl.indexOf("bzet_code=") + "bzet_code=".length();
                int eIndx = sIndx + 6;
                bzetCode = redirectUrl.substring(sIndx, eIndx);
                LOG.info(">>>>> login join redirectUrl(bzetCode 추출) ({})",  bzetCode);
            }
        }
        
        LOG.info(">>>>> naverJoin redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> naverJoin bzetCode ({})",  bzetCode);
        
        try {
            mav.addObject("termHTML", customerService.getClauseListByTerms());
            mav.addObject("infoHTML", customerService.getClauseListByInfo());
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("snsRvo", snsRvo);
        mav.addObject("bzetCode",    bzetCode);
        mav.setViewName("ec/customer/naverJoin");

        return mav;
    }

    /*kakao 회원가입*/
    @ApiOperation(value = "카카오로 회원가입", notes = "카카오로 회원가입을 합니다.")
    @RequestMapping(value = "/kakaoJoin")
    @ApiResponses({@ApiResponse(code = 200, message = "카카오 회원가입 결과")})
    public ModelAndView kakaoJoin(HttpServletRequest requudpateEmYnest, CustomerSnsLinkRVO  snsRvo,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(name = "bzetCode", required = false) String bzetCode) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        // redirectUrl에는 bzetCode를 포함 하지만, bzetCode에는 값이 null일때 방어 코드
        if(StringUtils.isEmpty(bzetCode) && !StringUtils.isEmpty(redirectUrl)) {
            if(redirectUrl.indexOf("bzet_code=") > -1) {
                int sIndx = redirectUrl.indexOf("bzet_code=") + "bzet_code=".length();
                int eIndx = sIndx + 6;
                bzetCode = redirectUrl.substring(sIndx, eIndx);
                LOG.info(">>>>> login join redirectUrl(bzetCode 추출) ({})",  bzetCode);
            }
        }
        
        LOG.info(">>>>> kakaoJoin redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> kakaoJoin bzetCode ({})",  bzetCode);
        LOG.info(">>>>> kakaoSyncJoin snsRvo : {}", snsRvo);
        try {
            mav.addObject("termHTML", customerService.getClauseListByTerms());
            mav.addObject("infoHTML", customerService.getClauseListByInfo());
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("bzetCode",    bzetCode);
        mav.addObject("snsRvo", snsRvo);
        mav.setViewName("ec/customer/kakaoJoin");

        return mav;
    }

    /*회원 가입 완료 페이지*/
    @ApiOperation(value = "회원 가입 완료 페이지", notes = "회원 가입 완료 페이지")
    @RequestMapping(value = "/joinSuccess")
    @ApiResponses({@ApiResponse(code = 200, message = "회원가입 완료 페이지")})
    public ModelAndView joinSuccess(HttpServletRequest request,
            @RequestParam(value="custNm",  required=false, defaultValue="") String custNm,
            @RequestParam(value="phoneNo",  required=false, defaultValue="") String phoneNo,
            @RequestParam(value="snsJoinYn",  required=false, defaultValue="") String snsJoinYn,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(value="chngPrvcyFlag",  required=false, defaultValue="N") String chngPrvcyFlag,
            @RequestParam(value="bzetCode",  required=false, defaultValue="") String bzetCode
            ) throws ViewException, NoSuchAlgorithmException, CipherException, EncoderException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        // KT 그룹 제3자 정보 동의 상세
        CustomerKtGrp3rdInfAgRVO ktG3rdRvo = null;
        
        // sns 회원가입 대비로 세션에 주문서가 있다면, 여기에 셋팅함
        if(!StringUtils.isEmpty(SessionUtil.getSnsRedirectUrl())) {
            if(SessionUtil.getSnsRedirectUrl().indexOf("orderSheet") > -1) {
                redirectUrl = SessionUtil.getSnsRedirectUrl();
                LOG.info(">>>>> joinSuccess in session redirectUrl ({})",  redirectUrl);
                SessionUtil.removeSnsRedirectUrl();
            }
        }
        
        if(StringUtils.isEmpty(custNm)) {
            custNm = SessionUtil.getCstNm();
        }
        
        if(StringUtils.isEmpty(phoneNo)) {
            phoneNo = SessionUtil.getCstPhone();
        }
        
        LOG.info(">>>>> joinSuccess custNm ({}) ", custNm);
        LOG.info(">>>>> joinSuccess redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> joinSuccess phoneNo ({})",  phoneNo);
        LOG.info(">>>>> joinSuccess bzetCode ({})",  bzetCode);
        
        mav.addObject("strName",    custNm);
        String pNo = CipherUtil.encrypt(phoneNo);        
        mav.addObject("strPhoneNo", pNo);
        mav.addObject("snsJoinYn",  snsJoinYn);
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        LOG.info(">>>>> joinSuccess redirectUrl ({})",  redirectUrl);
        
        // 주문서에서 진입인지 체크 - G(회원가입) , S(주문서), B(제휴 등급)
        String referType = "G";
        
       if(!StringUtils.isEmpty(redirectUrl)) {
           if(redirectUrl.indexOf("orderSheet") > -1) {
               referType = "S";
           }
       }
       
       if(!StringUtils.isEmpty(bzetCode)) {
           referType = "B";
       }
       
       LOG.info(">>>>> joinSuccess referType ({}) ", referType);
       mav.addObject("referType",    referType);

       // KT 그룹 제3자 정보 동의 상세 정보 조회
       LOG.info(">>>>> joinSucess webId = {} , cstid = {} , chngPrvcyFlag = {} ", SessionUtil.getCstWebId(), SessionUtil.getCstId(), chngPrvcyFlag);
       
       CustomerRVO  rvo = null;
       
       String   webId   = SessionUtil.getCstWebId();
           
       try {
       
           if (webId.equals(SessionUtil.getCstId())) {
               rvo = customerService.searchCustomerByCstId(SessionUtil.getCstId());
           } else {
               rvo = customerService.searchCustomer(webId);
           }
           
           // KT 그룹 제3자 정보 동의 상세 정보 조회
           if(!StringUtils.isEmpty(rvo.getIpinCiNo())) {
               ktG3rdRvo  = customerService.searchKtGrp3rdInfAg(rvo.getIpinCiNo());
           }
           
       } catch (IOException e) {
           // TODO Auto-generated catch block
           throw new ViewException(e.getMessage());
       }
       
       mav.addObject("custInfo",       rvo);
       mav.addObject("ktG3rdRvo",        ktG3rdRvo);
       mav.addObject("chngPrvcyFlag",       chngPrvcyFlag);
       mav.addObject("chngPrvcyFromPage",       "joinSuccess");
       
        mav.setViewName("ec/customer/joinSuccess");

        return mav;
    }

    /*통합 확인 회원 가입*/
    @ApiOperation(value = "통합 확인 회원 가입", notes = "통합 확인 회원 가입")
    @RequestMapping(value = "/combineJoin")
    @ApiResponses({@ApiResponse(code = 200, message = "통합 확인 회원 가입")})
    public ModelAndView combineJoin(CustomerJoinSVO customerJoinSVO) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        mav.addObject("customerJoinSVO", customerJoinSVO);

        mav.setViewName("ec/customer/combineJoin");

        return mav;
    }

    /*회원가입*/
    @ApiOperation(value = "로그인 처리", notes = "로그인을 처리합니다.")
    @RequestMapping(value = "/login")
    @ApiResponses({@ApiResponse(code = 200, message = "로그인 처리 결과")})
    public ModelAndView login(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(value="adultYn",  required=false, defaultValue="") String adultYn,
            @RequestParam(value="referUrl",  required=false, defaultValue="") String referUrl,
            CustomerSnsLinkRVO  rvo) throws ViewException, UnsupportedEncodingException  {

        // 로그인 페이지 진입 시, 만료시간 30분짜리 랜덤쿠키 생성
        String guid = CommonUtil.guid();
        String rndTkn = jwtUtil.mkRndTkn(guid);
        LOG.info("############ loginPage call guid ({}) rndTkn ({})", guid, rndTkn);
        
        tokenService.writeRndTkn(guid, rndTkn); // 랜덤 토큰 redis 저장
        CommonUtil.setCookie(response, "rndTkn", rndTkn, -1); // 랜덤 토큰 쿠키 저장
        
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        String accessToken = CommonUtil.getCookie(request, "nkat");

        boolean validToken = jwtUtil.isValidToken(accessToken);

        LOG.info(">>>>> login  redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> login  referUrl ({})",  referUrl);
        LOG.info(">>>>> login  refere ({})",  request.getHeader("Referer"));
        
        if (validToken) {
            String referer = CommonUtil.nvl(request.getHeader("Referer"));
            try {
                response.sendRedirect(referer.replaceAll("[\\r\\n]",""));
            } catch (IOException e) {
                // TODO Auto-generated catch block
                throw new ViewException("리다이렉트 오류");
            }
        }

        mav.addObject("adultYn",        adultYn);
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("referUrl",       referUrl);

        // KSHOPSR-8739 비밀번호 변경 프로모션
        PromotionPasswordCmpnRVO pwdCmpnRVO = null;
        try {
            pwdCmpnRVO = customerService.getPromotionPasswordCmpnInfo();
            mav.addObject("pwdCmpnRVO", pwdCmpnRVO);
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
        }

        if ("Y".equals(adultYn)){
            mav.setViewName("ec/customer/loginAdult");
        } else {

            // redirectUrl에는 bzetCode를 포함 하지만, bzetCode에는 값이 null일때 방어 코드
            if(!StringUtils.isEmpty(redirectUrl)) {
                // EC에서 rediect url 앞에 https://www-s.kshop.co.kr/custord/ec/customer/login? 붙어서.. 방어코드 넣는다.
                if(redirectUrl.indexOf("bzet_code") > -1 && redirectUrl.indexOf("ec/customer/login") > -1) {
                    int sIndx = redirectUrl.indexOf("redirectUrl=") + "redirectUrl=".length();
                    redirectUrl = redirectUrl.substring(sIndx);
                    LOG.info(">>>>> login  redirectUrl 방어 코드 작동 ({})",  redirectUrl);
                    redirectUrl = URLDecoder.decode(redirectUrl, "UTF-8");
                    LOG.info(">>>>> login  redirectUrl decode 방어 코드 작동 ({})",  redirectUrl);

                    mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
                }
                if(redirectUrl.indexOf("bzet_code=") > -1) {
                    int sIndx = redirectUrl.indexOf("bzet_code=") + "bzet_code=".length();
                    int eIndx = sIndx + 6;
                    String bzetCode = redirectUrl.substring(sIndx, eIndx);
                    LOG.info(">>>>> login  redirectUrl(bzetCode 추출) ({})",  bzetCode);
                    mav.addObject("bzetCode",        bzetCode);
                }
            }

            mav.setViewName("ec/customer/login");
        }

        return mav;
    }

    @ApiOperation(value = "성인 인증 페이지", notes = "성인 인증을 처리합니다.")
    @RequestMapping(value = "/auth/adultAuth")
    @ApiResponses({@ApiResponse(code = 200, message = "성인인증결과")})
    public ModelAndView adultAuth(HttpServletRequest request, HttpServletResponse response,
        @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
        @RequestParam(value="referUrl",  required=false, defaultValue="") String referUrl
            ) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("referUrl",       referUrl);

        mav.setViewName("ec/customer/adultAuth");

        return mav;
    }


    /*아이디 찾기*/
    @ApiOperation(value = "아이디 찾기", notes = "아이디를 찾습니다")
    @RequestMapping(value = "/findId")
    @ApiResponses({@ApiResponse(code = 200, message = "아이디 찾기")})
    public ModelAndView findId(HttpServletRequest request) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        mav.setViewName("ec/customer/findId");

        return mav;
    }

    /* 비밀번호 재설정 */
    @ApiOperation(value = "비밀번호 재설정", notes = "비밀번호를 재설정합니다.")
    @RequestMapping(value = "/findPw")
    @ApiResponses({@ApiResponse(code = 200, message = "비밀번호 재설정 결과")})
    public RestResponse<EMCMemberRVO> findPw(HttpServletRequest request) {
        RestResponse<EMCMemberRVO> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 조회되었습니다.");
        EMCMemberRVO rvo = new EMCMemberRVO();
        if(SessionUtil.getSelfCertificationYn() != null && SessionUtil.getSelfCertificationYn().equals("Y") && SessionUtil.getCstWebId() != null) {
            rvo.setCstNm(SessionUtil.getCstNm());
            rvo.setCstPhone(SessionUtil.getCrtftelno());
            rvo.setCstGender(SessionUtil.getGnrTpCd());
            rvo.setBirthday(SessionUtil.getBirthdate());
            rvo.setCstWebId(SessionUtil.getCstWebId());
        } else {
            res.setResultCode(HttpStatus.NOT_FOUND.toString());
            res.setResultMessage("조회 된 데이터가 없습니다.");
        }
        res.setData(rvo);

        return res;
    }

    /*캡차 생성*/
    @ApiOperation(value = "캡차 이미지 생성", notes = "캡차 이미지를 생성합니다.")
    @RequestMapping(value = "/captcahImg")
    @ApiResponses({@ApiResponse(code = 200, message = "캡차 이미지")})
    public void captcahImg(HttpServletRequest request, HttpServletResponse response, @RequestParam Map<String, String> params) {
        new CaptchaUtil().captchaImg(request, response, params);
    }
    
    /*캡차 음성*/
    @ApiOperation(value = "캡차 음성 생성", notes = "캡차 음성을 생성합니다.")
    @RequestMapping(value = "/captchaSound")
    @ApiResponses({@ApiResponse(code = 200, message = "캡차 음성")})
    public void captchaSound(HttpServletRequest request, HttpServletResponse response) {
    	new CaptchaUtil().captchaSound(request, response);
    }

    /*회원 탈퇴*/
    @ApiOperation(value = "회원 탈퇴", notes = "회원 탈퇴를 처리합니다.")
    @RequestMapping(value = "/auth/withdrawal")
    @ApiResponses({@ApiResponse(code = 200, message = "회원탈퇴")})
    public ModelAndView withdrawal(HttpServletRequest request, HttpServletResponse response) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        mav.setViewName("ec/customer/withdrawal");

        return mav;
    }

    /*회원 탈퇴 완료*/
    @ApiOperation(value = "회원탈퇴완료", notes = "회원 탈퇴 완료를 처리합니다.")
    @RequestMapping(value = "/withdrawalEnd")
    @ApiResponses({@ApiResponse(code = 200, message = "회원 탈퇴 완료")})
    public ModelAndView withdrawalEnd(HttpServletRequest request, HttpServletResponse response) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());

        mav.setViewName("ec/customer/withdrawalEnd");

        return mav;
    }

    /*회원 아이디 찾기*/
    @ApiOperation(value = "회원 아이디 찾기", notes = "회원 아이디를 찾습니다.")
    @RequestMapping(value = "/findCustomerId")
    @ApiResponses({@ApiResponse(code = 200, message = "회원 아이디 찾기")})
    public ModelAndView findCustomerId(@RequestBody CustomerFindSVO customerFindSVO) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        try {

            if (SessionUtil.getCheckSmsAuth(customerFindSVO.getPhoneNo(), customerFindSVO.getAuthNum())){

            	List<CustomerFindRVO> listResult = customerService.findCustomerId(customerFindSVO);
	            List<CustomerFindRVO> resultWebCst = new ArrayList<>();	// 웹회원
	    		List<CustomerFindRVO> resultSnsCst = new ArrayList<>(); // SNS 회원(연동정보 및 asis이전 가입 및 SNS 가입)
	    		//sns 중복 노출 제거를 위한 처리
        		String snsTps = "";
        		
	    		if (listResult != null && listResult.size() > 0) {
	            	for (int i=0 ; i < listResult.size() ; i++) {
	            		if(!"Y".equals(listResult.get(i).getWtwYn())) {
	            			// 일반 회원
		        			if (!StringUtils.isEmpty(listResult.get(i).getWebMmrId()) && !"Y".equals(listResult.get(i).getAsIsSnsJoinYn())) {
		        				if(!resultWebCst.isEmpty()) {
    	        					int count = 0;
    	        					for(CustomerFindRVO webData : resultWebCst) {
    	        						if(!webData.getWebMmrId().equals(listResult.get(i).getWebMmrId())) {
    	        							count++;
    	        						}
    	        					}
    	        					if(resultWebCst.size() == count) {
    	        						resultWebCst.add(listResult.get(i));
    	        					}
    	        				} else {
    	        					resultWebCst.add(listResult.get(i));
    	        				}
    	        				
    	        				// 연동한 SNS가 존재할때는 여기서 처리 해야함
    	        				if(!StringUtils.isEmpty(listResult.get(i).getSnsTpCd()) && !"02".equals(listResult.get(i).getSnsTpCd())) {
    	        					if("".equals(snsTps)) {
    	        						snsTps += listResult.get(i).getSnsTpCd();
    	        						resultSnsCst.add(listResult.get(i));
    	        					} else {
    	        						if(snsTps.indexOf(listResult.get(i).getSnsTpCd()) < 0) {
    	        							snsTps += listResult.get(i).getSnsTpCd();
        	        						resultSnsCst.add(listResult.get(i));
    	        						}
    	        					}
    	        				}
		        			}
		        			// sns 가입 회원
		        			if ((StringUtils.isEmpty(listResult.get(i).getWebMmrId()) || "Y".equals(listResult.get(i).getAsIsSnsJoinYn()))
		        					&& ("N".equals(StringUtils.defaultString(listResult.get(i).getLoginNoYn(), "N")) || !"Y".equals(listResult.get(i).getAsIsSnsJoinYn()))) {
		        				if (!StringUtils.isEmpty(listResult.get(i).getSnsTpCd()) && !"02".equals(listResult.get(i).getSnsTpCd())) {
		        					//snsIndex = i;
		        					if("".equals(snsTps)) {
    	        						snsTps += listResult.get(i).getSnsTpCd();
    	        						resultSnsCst.add(listResult.get(i));
    	        					} else {
    	        						if(snsTps.indexOf(listResult.get(i).getSnsTpCd()) < 0) {
    	        							snsTps += listResult.get(i).getSnsTpCd();
        	        						resultSnsCst.add(listResult.get(i));
    	        						}
    	        					}
		        				}
		        			}
	            		}
	            	}
	            	
	            	if (resultWebCst.size() > 0) {
	        			mav.addObject("cstNm", resultWebCst.get(0).getCustNm());
	                    mav.addObject("cstEngNm", resultWebCst.get(0).getCustEngNm());
	                    mav.addObject("resultWebCst", resultWebCst);
	                    mav.addObject("webMmrId", resultWebCst.get(0).getWebMmrId());
	        		} else {
	        			mav.addObject("resultWebCst", "");
	        		}
	        		
	        		if (resultSnsCst.size() > 0) {
						//mav.addObject("resultTpCd", "sns");
	        			String snsTpNms = "";
	        			int index = 0;
	        			mav.addObject("cstNm",      resultSnsCst.get(0).getCustNm());
                        mav.addObject("cstEngNm",   resultSnsCst.get(0).getCustEngNm());
						mav.addObject("resultSnsCst", resultSnsCst);
						
						for(CustomerFindRVO snsData : resultSnsCst) {
							if(index != 0) snsTpNms += ", ";
							if("01".equals(snsData.getSnsTpCd())) {
								snsTpNms += "네이버";
							} else if("03".equals(snsData.getSnsTpCd())) {
								snsTpNms += "카카오";
							} else if("04".equals(snsData.getSnsTpCd())) {
								snsTpNms += "APPLE";
							} else if("05".equals(snsData.getSnsTpCd())) {
								snsTpNms += "앱카드";
							}
							
							index++;
						}
						
						mav.addObject("snsTpNms", snsTpNms);
	        		} else {
	        			mav.addObject("resultSnsCst", "");
	        		}
	        		
	        		if(!resultWebCst.isEmpty() || !resultSnsCst.isEmpty()) {
	        			mav.addObject("hasResult", "Y");
	        		} else {
	        			mav.addObject("hasResult", "N");
	        		}
	    		} else {
	    			mav.addObject("hasResult", "N");
	    		}
            }
            mav.setViewName("ec/customer/popup/findIdResult");
            
            // 회원가입시 고객 가입이력 찾은 결과 페이지
            if(StringUtil.isNotEmpty(customerFindSVO.getSearchType()) && "join".equals(customerFindSVO.getSearchType())) {
            	mav.setViewName("ec/customer/popup/existCustomerIdResult");
            }
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }



        return mav;
    }

    /*회원 패스워드 찾기*/
    @ApiOperation(value = "회원 패스워드 찾기", notes = "회원 패스워드를 찾습니다.")
    @RequestMapping(value = "/findCustomerPw")
    @ApiResponses({@ApiResponse(code = 200, message = "회원 패스워드")})
    public ModelAndView findCustomerPw(@RequestBody CustomerFindSVO customerFindSVO) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        List<CustomerFindRVO> listResult;
        try {
            if (SessionUtil.getCheckSmsAuth(customerFindSVO.getPhoneNo(), customerFindSVO.getAuthNum())){
                listResult = customerService.findCustomerId(customerFindSVO);

            	// sns 테이블도 조회하도록 수정했기 때문에 중복 데이터 삭제 처리
            	List<CustomerFindRVO> result = new ArrayList<>();
            	String cstId = "";

            	for (CustomerFindRVO rvo : listResult) {
            		if (!cstId.equals(rvo.getCustId())) {
            			// 일반 회원
            			if (!StringUtils.isEmpty(rvo.getWebMmrId()) && !"Y".equals(rvo.getAsIsSnsJoinYn())) {
            				result.add(rvo);
            			}
            			cstId = rvo.getCustId();
            		}
            	}

                if (result != null && result.size() >0) {

                    mav.addObject("cstId",      result.get(0).getCustId());
                    mav.addObject("phoneNo",      customerFindSVO.getPhoneNo());
                    mav.addObject("cstNm",   result.get(0).getCustNm());

                    if (customerService.checkWtw(result)) {
                        mav.addObject("wtwYn",      "Y");
                    } else {
                        mav.addObject("webMmrId",   result.get(0).getWebMmrId());
                        mav.addObject("wtwYn",      "N");
                    }

                } else {
                    mav.addObject("listResult", "");
                }
            } else {
                mav.addObject("listResult", "");
            }
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }



        mav.setViewName("ec/customer/popup/findPwResult");

        return mav;
    }

    /*로그인 성공이후 리다이렉트*/
    @ApiOperation(value = "로그인 성공이후 페이지 이동", notes = "로그인 성공 이후 페이지를 이동합니다.")
    @RequestMapping(value = "/auth/loginProcess")
    @ApiResponses({@ApiResponse(code = 200, message = "페이지 이동")})
    public void loginProcess(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl) throws IOException {

        String                  strRedirectUrl  = "";
        StringBuffer            sb              = new StringBuffer();


        if (StringUtils.isNotEmpty(redirectUrl)) {
            strRedirectUrl  = URLDecoder.decode(redirectUrl, "UTF-8");
        }
        if (strRedirectUrl.contains("updatePassword")) {
            sb.append(urlCustord).append("/ec/customer/auth/updatePassword");

            response.sendRedirect(sb.toString());
        } else {
            response.sendRedirect(UrlValidator.validateRedirectUrl(strRedirectUrl));
        }
    }

    /*비밀번호 변경*/
    @ApiOperation(value = "비밀번호 변경", notes = "비밀번호를 변경합니다.")
    @RequestMapping(value = "/auth/updatePassword")
    @ApiResponses({@ApiResponse(code = 200, message = "비밀번호 변경 결과")})
//    @RequestMapping(value = "/updatePassword")
    public ModelAndView updatePassword(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
            @RequestParam(name = "bzet_code", required = false) String bzetCode) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        LOG.info(">>>>> login updatePassword refere ({})",  request.getHeader("Referer"));
        LOG.info(">>>>> login updatePassword redirectUrl ({})",  redirectUrl);
        LOG.info(">>>>> login updatePassword bzetCode ({})",  bzetCode);
        
        // redirectUrl에는 bzetCode를 포함 하지만, bzetCode에는 값이 null일때 방어 코드
        if(StringUtils.isEmpty(bzetCode) && !StringUtils.isEmpty(redirectUrl)) {
            if(redirectUrl.indexOf("bzet_code=") > -1) {
                int sIndx = redirectUrl.indexOf("bzet_code=") + "bzet_code=".length();
                int eIndx = sIndx + 6;
                bzetCode = redirectUrl.substring(sIndx, eIndx);
                LOG.info(">>>>> login updatePassword redirectUrl(bzetCode 추출) ({})",  bzetCode);
            }
        }
        
        
        // web.xml 설정에서 & 같은 특수 문자를 &amp;로 치환해주는 설정 있나 ... 훔, 임시 방편
        // sns 회원가입 대비로 세션에 주문서가 있다면, 여기에 셋팅함
        if(!StringUtils.isEmpty(redirectUrl)) {
            if(redirectUrl.indexOf("&") > -1) {
                redirectUrl = redirectUrl.substring(0, redirectUrl.indexOf("&"));
                LOG.info(">>>>> login updatePassword redirectUrl(remove &) ({})",  redirectUrl);
            }
        }

        // KSHOPSR-8739 비밀번호 변경 프로모션
        PromotionPasswordCmpnRVO pwdCmpnRVO = null;
        try {
            pwdCmpnRVO = customerService.getPromotionPasswordCmpnInfo();
            mav.addObject("pwdCmpnRVO", pwdCmpnRVO);
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
        }
        
        mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        mav.addObject("bzetCode",    bzetCode);
        mav.setViewName("ec/customer/updatePassword");

        return mav;
    }

    /*휴면 계정  해제*/
    @ApiOperation(value = "휴면 계정 해제", notes = "휴면 계정을 해제합니다.")
    @RequestMapping(value = "/dormantAccount")
    @ApiResponses({@ApiResponse(code = 200, message = "휴먼 계정 해제 결과")})
    public ModelAndView dormantAccount(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="dormantId",  required=false, defaultValue="") String dormantId,
            @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        CustomerRVO         rvo;
        String              hiddenId = "";

        try {
        	rvo = customerService.searchCustomer2(dormantId);
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }

        if (rvo != null) {

        	if (dormantId.length() > 3) {
        		//hiddenId   = dormantId.substring(0, (dormantId.length() - 3)) + "***";
        	    hiddenId   = dormantId;
        	}

            mav.addObject("userId",     hiddenId);
            mav.addObject("cstWebId",   dormantId);
            mav.addObject("cstId",      rvo.getCustId());

            mav.addObject("cstNm", rvo.getCustNm());
            mav.addObject("insDtm", DateUtil.getFormattedDate(rvo.getInstDtm(), "yyyy.MM.dd"));
            
            LOG.info(">>>>> login dormantAccount redirectUrl ({})",  redirectUrl);
            mav.addObject("redirectUrl",    UrlValidator.validateRedirectUrl(redirectUrl));
        }

        mav.setViewName("ec/customer/dormantAccount");

        return mav;
    }
    
    /*분리보관 n개일 경우 고객센터 문의 필요할 경우, 유효계정2개 이상일 경우 고객센터 문의 필요할 경우*/
    @ApiOperation(value = "loginNoNumGideAccess", notes = "분리보관 n개일 경우 고객센터 문의 필요할 경우, 유효계정2개 이상일 경우 고객센터 문의 필요할 경우")
    @RequestMapping(value = "/loginNoNumGideAccess")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public ModelAndView loginNoNumGideAccess(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="dormantId",  required=false, defaultValue="") String dormantId, 
    		@RequestParam(value="errorCode",  required=false, defaultValue="") String errorCode) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        CustomerRVO         rvo;
        String              hiddenId = "";
 
        mav.addObject("userId",     dormantId);
        mav.addObject("errorCode", errorCode);
        mav.setViewName("ec/customer/loginNoNumGideAccess");

        return mav;
    }

    
    /*휴면 계정  해제 - SNS */
    @ApiOperation(value = "SNS 휴면 계정 해제", notes = "SNS 휴면 계정을 해제 처리합니다.")
    @RequestMapping(value = "/dormantAccountSns")
    @ApiResponses({@ApiResponse(code = 200, message = "SNS 휴면 계정 해제")})
    public ModelAndView dormantAccountSns(HttpServletRequest request, HttpServletResponse response,
            @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl,
            CustomerSnsLinkRVO snsRvo) throws ViewException {
        
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        LOG.debug(">>>>> dormantAccountSns snsTpCd - {} prinfoSprnStorYn - {}", snsRvo.getSnsTpCd(), snsRvo.getPrinfoSprnStorYn());
        
        if (snsRvo != null) {
            mav.addObject("redirectUrl",     UrlValidator.validateRedirectUrl(redirectUrl));
            mav.addObject("snsTpCd",   snsRvo.getSnsTpCd());
            mav.addObject("prinfoSprnStorYn",      snsRvo.getPrinfoSprnStorYn());
            
            /* session에 고객 분리보관 유무를 넣는다, 복원 완료시 세션에서 해당 값 제거 */
            SessionUtil.setPrinfoSprnYn("Y");
            LOG.debug(">>>>> dormantAccountSns setPrinfoSprnYn - {}", SessionUtil.getPrinfoSprnYn());
        }

        mav.setViewName("ec/customer/dormantAccountSns");

        return mav;
    }
    
    /*sns 2차 비밀번호 안내*/
    @ApiOperation(value = "sns 2차 비밀번호 안내", notes = "sns 2차 비밀번호를 안내합니다.")
    @RequestMapping(value = "/secPwdGuide")
    @ApiResponses({@ApiResponse(code = 200, message = "sns 2차 비밀번호")})
    public ModelAndView secPwdGuide(HttpServletRequest request, HttpServletResponse response,
        @RequestParam(value="snsTpCd",  required=false, defaultValue="") String snsTpCd,
        @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
        @RequestParam(value="reqCstId",  required=false, defaultValue="") String reqCstId
        ) throws ViewException {

        CustomModelAndView      mav 	= new CustomModelAndView(staticUrlManager, getECBasicInfo());
        SnsSecPwdInfoYnSVO      svo     = new SnsSecPwdInfoYnSVO();
        String 					cstId	= SessionUtil.getCstId();

        if (StringUtils.isEmpty(cstId) && !StringUtils.isEmpty(reqCstId)) {
        	cstId = reqCstId;
        }

        try {
        	if (!StringUtils.isEmpty(cstId)) {

        		svo.setCstId(cstId);
        		svo.setSecPwdInfoYn("Y");

        		snsAuthService.setSnsSecPwdInfoYn(svo);
        	}

			mav.addObject("snsTpCd", snsTpCd);
			mav.addObject("redirectUrl", UrlValidator.validateRedirectUrl(redirectUrl));
			mav.setViewName("ec/customer/secPwdLoginEnd");
		} catch (Exception e) {
			throw new ViewException(e.getMessage());
		}

    	return mav;
    }

    /*sns 2차 비밀번호 임시 인증*/
    @ApiOperation(value = "sns 2차 비밀번호 임시 인증", notes = "sns 2차 비밀번호를 임시 인증합니다.")
    @RequestMapping(value = "/snsSecondPwLoginPopup")
    @ApiResponses({@ApiResponse(code = 200, message = "sns 2차 비밀번호 임시 인증")})
    public ModelAndView snsSecondPwLoginPopup(HttpServletRequest request, HttpServletResponse response,
        @RequestParam(value="snsTpCd",  required=false, defaultValue="") String snsTpCd
        ) throws ViewException {
        CustomModelAndView      mav = new CustomModelAndView(staticUrlManager, getECBasicInfo());

        try {            
        	mav.addObject("cstId",       SessionUtil.getCstId());
        	mav.addObject("snsTpCd",     "01");
        	mav.setViewName("ec/customer/popup/snsSecondPwLoginPopup");
		} catch (Exception e) {
			throw new ViewException(e.getMessage());
		}

    	return mav;
    }

    /*본인 인증 서비스 요청*/
    @ApiOperation(value = "본인 인증 서비스 요청", notes = "본인 인증 서비스를 요청합니다.")
    @RequestMapping(value = "/kmc-certification")
    @ApiResponses({@ApiResponse(code = 200, message = "본인 인증 서비스")})
    public ModelAndView cellCheckController(HttpServletRequest request, HttpServletResponse response) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        //CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        boolean bSecure = request.isSecure();

        try {
			// KMC 암호화 모듈을 이용해서 암호화를 진행한다.
        	String pageFlag = CipherUtil.encrypt(request.getParameter("pageFlag"));
        	String cstId = CipherUtil.encrypt(request.getParameter("cstId"));
        	String custInfo = request.getParameter("custInfo");

        	if(!StringUtil.isEmpty(custInfo)) {
        		custInfo = CipherUtil.encrypt(custInfo);
        	}
			StringBuilder sb = new StringBuilder();
			sb.append(kmcCpId).append("/");
			sb.append(kmcUrlCodeHttps).append("/");
			sb.append(KMCUtil.certNumGen()).append("/");
			sb.append(DateUtil.getLocalDateTime("yyyyMMddHHmmss")).append("/");
			sb.append(kmcCertMet).append("/");
			sb.append("/").append("/").append("/").append("/");
			sb.append("/").append("/");
			//sb.append(pageFlag+", "+cstId+", "+custInfo).append("/"); //.append(plusInfo)
			// sb.append(pageFlag+", "+cstId); //.append(plusInfo)
			sb.append(pageFlag).append(", ").append(cstId); //.append(plusInfo)

			if(!StringUtil.isEmpty(custInfo)) {
				// sb.append(", "+custInfo);
			    sb.append(", ").append(custInfo);
			}

			sb.append("/");

			sb.append(KMCUtil.EXTEND_VAR);

			LOG.info("sb = " + sb.toString());

			/*mav.addObject("sample", sb.toString());*/

			String certEncode = KMCUtil.encrypt(sb.toString());

			mav.addObject("cert", certEncode);
			mav.addObject("tr_url", kmcResultUrlHttps);
			mav.addObject("url", kmcActionUrl);

			mav.setViewName("ec/customer/kmcRedirect");
		} catch (Exception e) {
			throw new ViewException(e.getMessage());
		}


        return mav;
    }

    /*본인 인증 서비스 요청*/
    @ApiOperation(value = "본인 인증 서비스 요청", notes = "본인 인증 서비스를 요청합니다.")
    @RequestMapping(value = "/kmc-certification-result")
    @ApiResponses({@ApiResponse(code = 200, message = "본인 인증 서비스")})
    public ModelAndView certificationResult(HttpServletRequest request, HttpServletResponse response) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        //CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);

        String  mediaType   = "WEB";
        String  keyVal     = CommonUtil.nvl(request.getParameter("certNum")).trim();
        String  certVal    = CommonUtil.nvl(request.getParameter("rec_cert")).trim();

        // 암호화값이 없는 경우에는 에러 페이지로 이동 시킨다.
        if (StringUtils.isEmpty(keyVal)) {
            mav.addObject("popupCloseYn", "Y");
            mav.addObject("popupMsg", "본인 인증값이 없습니다.");
        }

        try {
            KMCAuthInfoRVO authInfo = KMCUtil.decrypt(keyVal, certVal);

            LOG.info("authInfo = " + authInfo.toString());

            // KMC 본인 인증 결과가 N/F 인경우 에러 발생.
            if (!"Y".equalsIgnoreCase(authInfo.getResult())) {
                if ("N".equalsIgnoreCase(authInfo.getResult())) {
                    mav.addObject("popupCloseYn", "Y");
                    mav.addObject("popupMsg", "잠시 후 다시 시도 해주세요.");
                } else {
                    mav.addObject("popupCloseYn", "Y");
                    mav.addObject("popupMsg", "입력하신 본인인증번호가 일치하지 않습니다.");
                }
            }

            String pageFlag     = CipherUtil.decrypt(authInfo.getPageFlag());
            String authCstId    = CipherUtil.decrypt(authInfo.getCstId());
            String custInfo     = authInfo.getCustInfo();

            LOG.info("custInfo = " + custInfo);

            if (!StringUtil.isEmpty(custInfo)){
                LOG.info("custInfo decode= " + custInfo);
                custInfo    = CipherUtil.decrypt(custInfo);
            }

            LOG.info("custInfo 디코딩= " + custInfo);

            LOG.info("pageFlag = " + pageFlag);
            mav.addObject("parentControll", pageFlag);

            //HttpHeaders resultHeaders = null;

            if(authInfo != null && "Y".equals(authInfo.getResult())) {

                // 1. 인증된 정보로 기존 회원이 맞는지 확인
                CustomerRVO custRVO = null;

                switch (pageFlag) {
                    case "modifyCustInfo":
                        custRVO = customerService.searchCustomer(SessionUtil.getCstWebId());

                        // 핸드폰 번호 성별 생년월일
                        if (authInfo.getName().equals(custRVO.getCustNm()) ||
                                authInfo.getName().equals(custRVO.getCustEngNm())) {
                            mav.addObject("authSuccessYn", "N");
                            mav.addObject("sameName", "Y");
                        } else if (authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                                && authInfo.getBirthDay().equals(custRVO.getBirDate())
                                && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                            mav.addObject("authSuccessYn", "Y"); // 기존고객과 일치여부
                            mav.addObject("authCstName", authInfo.getName());
                        } else {
                            mav.addObject("authSuccessYn", "N");
                        }

                        break;
                    case "modifyCustInfo2":  /* KT 그룹 제3자 정보 제공동의 전 본인 인증 */

                        // 1. 인증된 정보로 기존 회원이 맞는지 확인
                        custRVO = customerService.searchCustomer(SessionUtil.getCstWebId());
                        
                        if ((authInfo.getName().equals(custRVO.getCustNm()) ||
                            authInfo.getName().equals(custRVO.getCustEngNm()))
                            && authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                            && authInfo.getBirthDay().equals(custRVO.getBirDate())
                            && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                            mav.addObject("authSuccessYn", "Y"); // 기존고객과 일치여부
                            mav.addObject("ipinCiNo", authInfo.getCiscrHash()); // 고객 CI 번호
                        } else {
                            mav.addObject("authSuccessYn", "N");
                        }
                        
                        break;
                    case "joinSuccess":  /* KT 그룹 제3자 정보 제공동의 전 본인 인증 */

                        // 1. 인증된 정보로 기존 회원이 맞는지 확인
                        custRVO = customerService.searchCustomer(SessionUtil.getCstWebId());
                        
                        if ((authInfo.getName().equals(custRVO.getCustNm()) ||
                            authInfo.getName().equals(custRVO.getCustEngNm()))
                            && authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                            && authInfo.getBirthDay().equals(custRVO.getBirDate())
                            && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                            mav.addObject("authSuccessYn", "Y"); // 기존고객과 일치여부
                            mav.addObject("ipinCiNo", authInfo.getCiscrHash()); // 고객 CI 번호
                            mav.addObject("phoneNo", authInfo.getPhoneNo());
                        } else {
                            mav.addObject("authSuccessYn", "N");
                            mav.addObject("phoneNo", custRVO.getPhoneNo()); // joinSuccess로 다시 가면 폰 번호 없어서 에러나서 넣어줌
                        }
                        
                        break;
                    case "employessAuth" :
                        custRVO = customerService.searchCustomer(SessionUtil.getCstWebId());

                        if ((authInfo.getName().equals(custRVO.getCustNm()) ||
                            authInfo.getName().equals(custRVO.getCustEngNm()))
                            && authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                            && authInfo.getBirthDay().equals(custRVO.getBirDate())
                            && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                            mav.addObject("authSuccessYn", "Y"); // 기존고객과 일치여부


                        } else {
                            mav.addObject("authSuccessYn", "N");
                        }
                        break;
                    case "combineJoin" :

                    	CustomerFindCstIdSVO svo = new CustomerFindCstIdSVO();

                    	svo.setCstId(authCstId);

                        custRVO = customerService.findCustomer(svo);

                        if ((authInfo.getName().equals(custRVO.getCustNm()) ||
                            authInfo.getName().equals(custRVO.getCustEngNm()))
                            && authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                            && authInfo.getBirthDay().equals(custRVO.getBirDate())
                            && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                            mav.addObject("authSuccessYn", "Y"); // 기존고객과 일치여부


                        } else {
                            mav.addObject("authSuccessYn", "N");
                        }
                        break;
                    case "adultAuth" :
                        custRVO = customerService.searchCustomerByCstId(authCstId);

                        String  strAge      = authInfo.getBirthDay();
                        int     birthYear   = Integer.parseInt(strAge.substring(0,4)) ;
                        int     birthMonth  = Integer.parseInt(strAge.substring(4,6));
                        int     birthDay    = Integer.parseInt(strAge.substring(6,8));
                        int     age         = DateUtil.getAge(birthYear, birthMonth, birthDay);

                        if ((authInfo.getName().equals(custRVO.getCustNm()) ||
                            authInfo.getName().equals(custRVO.getCustEngNm()))
                            && authInfo.getPhoneNo().equals(custRVO.getPhoneNo())
                            && authInfo.getBirthDay().equals(custRVO.getBirDate())
                            && (authInfo.getGender() == Integer.parseInt(custRVO.getGnrTpCd()))) {

                                if(age >= 19){
                                    // 성인 인증 여부 갱신
                                    customerService.updateAdultYn(SessionUtil.getCstId());

                                    mav.addObject("authSuccessYn", "Y");
                                } else {
                                    mav.addObject("authSuccessYn", "N");
                                }
                        } else {
                            mav.addObject("authSuccessYn", "NotMatch");
                        }

                        break;

                    default:
                        break;
                }
            } else {
                mav.addObject("popupCloseYn", "Y");
                mav.addObject("popupMsg", "잠시 후 다시 시도 해주세요.");
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
        	//LOG.error(e.getMessage());
            throw new ViewException(e.getMessage());
        }

       mav.setViewName("ec/customer/authProcessEnd");

       return mav;
    }
    
    /**
     * K쇼핑 이메일 수신거부 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "K쇼핑 이메일 수신거부", notes = "K쇼핑의 이메일을 수신 거부 처리합니다.", response = CustomerEmailUnsubscribeRVO.class)
    @RequestMapping(value = "/emailUnsubscribe", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "이메일 수신거부 처리결과")})
    public RestResponse<CustomerEmailUnsubscribeRVO> emailUnsubscribe(HttpServletRequest request, HttpServletResponse response,
                                                              @RequestParam(value = "cstId", required = true) String cstId
    ) throws RestException {
        RestResponse<CustomerEmailUnsubscribeRVO> restResponse = new RestResponse<>();
        CustomerEmailUnsubscribeRVO emailUnsubscribeRVO = new CustomerEmailUnsubscribeRVO();

        try {
            // 고객id로 정보 조회
            CustomerRVO custRVO = customerService.searchCustomerByCstId(cstId);
            // 조회 결과가 없는 경우
            if (custRVO == null) {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
                restResponse.setResultMessage("고객 정보가 존재하지 않습니다.");

                return restResponse;
            }

            // 조회 결과는 있지만 이메일이 존재하지 않는 경우
            if (custRVO.getCustEmail() == null) {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResultMessage("이메일이 등록되지 않았습니다.");
            } else {
                emailUnsubscribeRVO.setCustEmail(custRVO.getCustEmail());
                emailUnsubscribeRVO.setCstId(cstId);
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상 처리되었습니다");
                restResponse.setData(emailUnsubscribeRVO);
            }
        } catch (Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            restResponse.setResultMessage("고객 정보 조회 중 오류가 발생했습니다: " + e.getMessage());
        }
        return restResponse;
    }
    
    /* 비정상 접근 페이지 */
    @ApiOperation(value = "비정상 접근 페이지", notes = "비정상 접근 시 비정상 접근 페이지로 이동")
    @RequestMapping(value = "/unusualAccess")
    @ApiResponses({@ApiResponse(code = 200, message = "비정상접근페이지")})
    public ModelAndView unusualAccess(HttpServletRequest request, HttpServletResponse response) throws ViewException {
        
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        
        mav.setViewName("ec/customer/unusualAccess");
        return mav;
    }

    @ApiOperation(value = "랜덤 토큰 발급", notes = "랜덤 토큰을 발급합니다.")
    @RequestMapping(value = "/generateRndTkn", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "랜덤 토큰")})
    @ResponseBody
    public RestResponse<Map<String, String>> generateRandomToken(HttpServletRequest request, HttpServletResponse httpServletResponse) {

        RestResponse<Map<String, String>> restResponse = new RestResponse<>();
        Map<String, String> tokenData = new HashMap<>();

        try {
            String guid = CommonUtil.guid();
            String rndTkn = jwtUtil.mkRndTkn(guid);
            tokenService.writeRndTkn(guid, rndTkn);

            CommonUtil.setCookie(httpServletResponse, "rndTkn", rndTkn, -1);

            tokenData.put("randomToken", rndTkn);

            restResponse.setData(tokenData);
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResult(HttpStatus.OK, messageSource); 
            restResponse.setResultMessage("랜덤 토큰이 성공적으로 생성되었습니다.");

        } catch (Exception e) {
            LOG.error("랜덤 토큰 생성 중 오류 발생", e);
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            restResponse.setResultMessage("랜덤 토큰 생성 중 오류가 발생했습니다: " + e.getMessage());
        }
        return restResponse;
    }

    @ApiOperation(value = "쿠키 조회", notes = "쿠키를 조회합니다.")
    @RequestMapping(value = "/getCookie", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "쿠키 조회 결과")})
    @ResponseBody
    public RestResponse<Map<String, String>> getCookie(HttpServletRequest request, HttpServletResponse httpServletResponse) {

        RestResponse<Map<String, String>> restResponse = new RestResponse<>();

        try {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResult(HttpStatus.OK, messageSource);
            restResponse.setResultMessage("쿠키 조회가 성공적으로 생성되었습니다.");

        } catch (Exception e) {
            LOG.error("쿠키 조회 중 오류 발생", e);
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            restResponse.setResultMessage("쿠키 조회 중 오류 발생: " + e.getMessage());
        }
        return restResponse;
    }

    @ApiOperation(value = "점유인증", notes = "점유인증을 진행합니다.", response = Boolean.class)
    @RequestMapping(value = "/occupancyCheck", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "점유인증결과")})
    @ResponseBody
    public RestResponse<Boolean> occupancyCheck(HttpServletRequest request, HttpServletResponse httpServletResponse) {

        RestResponse<Boolean> res = new RestResponse<>();

        try {
            if(SessionUtil.getSmsAuthCheckYn() != null && SessionUtil.getSmsAuthCheckYn().equals("Y")) {
                res.setData(true);
            } else {
                res.setData(false);
            }

        } catch (Exception e) {
            LOG.error("점유인증 여부 조회 중 오류 발생", e);
            res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            res.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
            res.setResultMessage("점유인증 여부 조회 중 오류 발생: " + e.getMessage());
        }
        return res;
    }

    /**
     * 임시 로그인 처리 ( 미통합 회원 본인인증 후 로그인 시도 처리 )
     *
     * @author jungmo.sung
     * @since 2025. 9. 16.
     * @param response
     * @return
     * @throws Exception
     */
    @ApiOperation(value = "임시 로그인 처리", notes = "미통합회원 본인인증 후 / 회원통합 후 / TV 로그인 후 일회성 로그인을 처리합니다.", response = RestResponse.class)
    @RequestMapping(value = "/tmpLoginProcess", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "임시 로그인 처리")})
    @ResponseBody
    public RestResponse<Void> tmpLoginProcess(HttpServletResponse response
            , @RequestBody CustomerSnsLinkRVO snsLinkVO)  throws RestException {
        RestResponse<Void> res = new RestResponse<>();
        res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
        res.setResultMessage("임시 로그인 중 오류가 발생했습니다.");

        String sessionCstId = isEmpty(SessionUtil.getCstId()) ? SessionUtil.getDlgCstId() : SessionUtil.getCstId();

        if(isEmpty(snsLinkVO.getCstId()) || isEmpty(sessionCstId) || !sessionCstId.equals(snsLinkVO.getCstId())) {
            LOG.error("임시 로그인 처리 > 유효하지 않은 로그인 요청 CST_ID ::: {}, SESSION_CST_ID ::: {}",snsLinkVO.getCstId(), sessionCstId);
            throw new RestException("올바르지 않은 로그인 요청입니다.");
        }

        try {
            // SNS 로그인으로 통합 연동을 진행했을 경우, SNS 로그인으로 처리
            if(snsLinkVO.getSnsTpCd() != null) {
                SessionUtil.setSnsLoginYn("Y");
                SessionUtil.setSnsLoginType(snsLinkVO.getSnsTpCd());
                SessionUtil.setSnsTpcd(snsLinkVO.getSnsTpCd());
            }

            snsAuthService.createLoginInfo(response, snsLinkVO);
            snsAuthService.modifySwitchMembers();
            if(snsLinkVO.getRedirectURL() != null && snsLinkVO.getRedirectURL().contains("deliveryAddress") ) { // 배송지 일때, 인증없이 배송지 목록 이동 위해 넣음
                SessionUtil.setModifyCustYn("Y");
            }
            res.setResultCode(HttpStatus.OK.toString());
            res.setResultMessage("정상적으로 처리되었습니다.");
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        LOG.info("####################################################################################");
        LOG.info("####################################################################################");
        LOG.info(">>>>> integrationLoginProcess >>> SessionUtil.getCstId() : " + SessionUtil.getCstId());
        LOG.info("####################################################################################");
        LOG.info("####################################################################################");

        return res;

    }
}
