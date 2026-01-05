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

package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.JwtUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.CustomerCenterService;
import com.kth.nkshop.emc.cstord.web.service.GiftishowAlphaPointService;
import com.kth.nkshop.emtc.domain.common.EMCMemberRVO;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.AuthUser;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.TrendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;
import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;


/**
 * [class 설명]
 *
 * @author JoHyunChul
 * @since 2019. 3. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 11.    JoHyunChul        최초작성
 *      </pre>
 */

@Service
public class CustOrdDefaultServiceImpl implements CustOrdDefaultService {
    private static final Logger LOG = LoggerFactory.getLogger(CustOrdDefaultServiceImpl.class);
    
    @Autowired
    private CustomerServiceImpl customerService;
    
    @Autowired
    CustomerCenterService customerCenterService;
    
    @Autowired
    private RestUtil restUtil;

    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Value("${api.custord.url}")
    private String ordApiUrl;

    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
	private String tobeImageHost;

    @Value("${redisdb.use.dsp}")
    private boolean isRedisDBUse;

    private static final String STORE_CLSF_CTG = "001";
    
    private static final String MC_LAYER_BANNER_CTGR_CD_ID = "821";

    @Autowired
    private CstOrdData ordData;

    @Autowired
    private GiftishowAlphaPointService giftishowAlphaPointService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private CstOrdApi dspApi;

    @Autowired
    private JwtUtil jwtUtil;
    
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @SuppressWarnings("unchecked")
    List<DisplayCategoryRVO> getDisplayCategory1Depth(DisplayCategorySVO displayCategorySVO) throws ViewException {

        // DspData 적용
        List<DisplayCategoryRVO> resultList = new ArrayList<>();
        try {
            List<DisplayCategoryRVO> displayCategoryRVOList = dspApi.getAllDisplayCategory(StringUtils.isEmpty(displayCategorySVO.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : displayCategorySVO.getExpoMmrClsfCd());
            DisplayCategoryRVO firstDepthRvo = new DisplayCategoryRVO();
            DisplayCategoryRVO secondDepthRvo = new DisplayCategoryRVO();
            DisplayCategoryRVO thirdDepthRvo = new DisplayCategoryRVO();
            int firstCnt = 0;
            if(displayCategoryRVOList != null) {
                for(int i=0; i<displayCategoryRVOList.size(); i++) {
                    DisplayCategoryRVO displayCategoryRVO = objectMapper.convertValue(displayCategoryRVOList.get(i), DisplayCategoryRVO.class);
                    if(displayCategoryRVO.getUpperCtgrCdId().equals("70000002") || displayCategoryRVO.getUpperCtgrCdId().equals("0")) {
                        if(firstCnt > 0) {
                            resultList.add(firstDepthRvo);
                        }
                        firstDepthRvo = displayCategoryRVO;
                        firstCnt++;
                    } else if(displayCategoryRVO.getUpperCtgrCdId().equals(firstDepthRvo.getCtgrCdId())) {
                        secondDepthRvo = displayCategoryRVO;
                        firstDepthRvo.getChildList().add(secondDepthRvo);
                    } else if(displayCategoryRVO.getUpperCtgrCdId().equals(secondDepthRvo.getCtgrCdId())) {
                        thirdDepthRvo = displayCategoryRVO;
                        secondDepthRvo.getChildList().add(thirdDepthRvo);
                    }
                }
            }
            // 마지막 1Depth 카테고리를 추가한다.
            resultList.add(firstDepthRvo);
        } catch (Exception e) {
            LOG.error("error while getDisplayCategory1Depth", e);
            throw new ViewException(e.getMessage());
        }
        return resultList;
    }

    /**
     * 회원 기본정보 조회
     * @param client
     * return memberRVO 회원 기본정보
     */
    public EMCMemberRVO getMemberBasicInfo(boolean authChange) throws RestException {
        EMCMemberRVO memberRVO = new EMCMemberRVO();
        HttpServletRequest  request         = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        try {
            String refreshToken = "";
            String cstidRt = "";
            String webidRt = "";
            String ummrYnRt = "";
            int basketCntOrign = getBasketCount().getSelling();
            if(!isEmpty(SessionUtil.getCstId())) {
                refreshToken = !StringUtils.isEmpty(jwtUtil.getRecentToken(request, "nkrt")) ? jwtUtil.getRecentToken(request, "nkrt") : request.getHeader("nkrt");
                cstidRt = jwtUtil.getUserId(refreshToken);
                webidRt = jwtUtil.getWebMmrId(refreshToken);
                ummrYnRt = jwtUtil.getIntegrationYn(refreshToken);

                if(cstidRt != null && !SessionUtil.getCstId().equals(cstidRt)) {
                    LOG.info("[memberInfo] 토큰정보와 세션 불일치 ::: S_CSTID ::: {}, A_CSTID ::: {}", SessionUtil.getCstId(), cstidRt);
                    SessionUtil.setCstId(cstidRt);
                    memberRVO.setCstId(cstidRt);
                } else {
                    memberRVO.setCstId(SessionUtil.getCstId());
                }
            }
            // DB조회가 필요한 경우 (세션과 토큰의 통합여부가 불일치), 조회 후 세션초기화
            if(isEmpty(SessionUtil.getUmmryn()) || SessionUtil.getUmmryn().equals(YN_N)) {
                if(ummrYnRt != null && ummrYnRt.equals(YN_Y)) {
                    LOG.info("[memberInfo] 세션 재조회 ::: cstID ::: {}", SessionUtil.getCstId());
                    SessionUtil.setSession(userInfoService.getUserInfo(webidRt));
                }
            }
            memberRVO.setCstId(SessionUtil.getCstId());
            memberRVO.setCstNm(SessionUtil.getCstNm());
            memberRVO.setCstEmail(SessionUtil.getCstEmail());
            String basketCnt = basketCntOrign > 99 ? "99+" : Integer.toString(basketCntOrign);
            memberRVO.setBasketCnt(basketCnt);
            memberRVO.setCurMonth(String.valueOf(LocalDate.now().getMonthValue()));
            memberRVO.setUmmrYn(SessionUtil.getUmmryn());
            memberRVO.setKtmYn(SessionUtil.getKtmYn());
            memberRVO.setBirthday(SessionUtil.getBirthdate()); // 고객 생년월일
            memberRVO.setCrtfTelNo(SessionUtil.getCrtftelno()); // 인증 휴대전화번호
            memberRVO.setLofoTpCd(SessionUtil.getLofotpcd());
            memberRVO.setSmsRcvYn(SessionUtil.getSmsRcvYn());
            memberRVO.setNghtSmsRcvYn(SessionUtil.getNghtSmsRcvYn());
            memberRVO.setRmdPrdRcvYn(SessionUtil.getRmdPrdRcvYn()); //맞춤형 상품 및 혜택 안내 수신 동의 여부
            memberRVO.setCstWebId(SessionUtil.getCstWebId()); //고객 WEBID
            memberRVO.setSaid(SessionUtil.getSaId()); //셋탑 아이디
            memberRVO.setLoginNoYn(SessionUtil.getLoginNoYn()); //로그인번호 사용여부
            memberRVO.setCstPhone(SessionUtil.getCstPhone()); //고객 핸드폰번호
            memberRVO.setEmailRcvYn(SessionUtil.getEmailRcvYn()); //이메일 수신동의여부
            memberRVO.setPushEmailYn(SessionUtil.getPushEmailYn()); // 이메일 인증여부
            memberRVO.setTelRcvYn(SessionUtil.getTelRcvYn()); // 광고전화수신여부
            memberRVO.setCngArTelno(SessionUtil.getCngArTelno()); // 수취인지역전화번호
            memberRVO.setCngTelofTelno(SessionUtil.getCngTelofTelno()); // 수취인국전화번호
            memberRVO.setCngEchTelno(SessionUtil.getCngEchTelno()); // 수취인개별전화번호
            memberRVO.setIpinCiYn(SessionUtil.getIpinCiYn()); // IPIN_CI번호 존재여부
            memberRVO.setAdltCrtfYn(SessionUtil.getAdltCrtfYn());   // 성인인증 여부
            memberRVO.setAdltCrtfDtm(SessionUtil.getAdltCrtfDtm()); // 성인인증 날짜
            memberRVO.setAdltCrtfFlag(SessionUtil.getAdltCrtfFlag());   // 성인인증 기간 체크
            memberRVO.setSnsJoinYn(SessionUtil.getSnsJoinYn()); // SNS 가입여부 ( 웹회원ID 미존재여부 )
            memberRVO.setSnsAuthYn("N");    // SNS 인증 여부 Default
            memberRVO.setPwAuthYn("N");    // PW 인증 여부 Default
            memberRVO.setEmYn(SessionUtil.getEmYn()); //임직원여부
            memberRVO.setCstGender(SessionUtil.getGnrTpCd());
            memberRVO.setCstJnDate(SessionUtil.getJnDate());    //최초가입일자
            memberRVO.setCstInstMda(SessionUtil.getInstMda());  // 가입매체
            memberRVO.setRcntCnncDtm(SessionUtil.getRcntCnncDtm()); // 최근로그인일자
            memberRVO.setAgrde(SessionUtil.getAgrde()); // 연령대
            memberRVO.setFirstSignup(SessionUtil.getFirstSignup()); // 최초가입수단
            LOG.info("[memberInfo] memberRVO ::: {}", memberRVO);

            // SNS 로그인으로 들어온 경우만 SNS 유형코드 저장 (연동은 X)
            if(SessionUtil.getSnsTpcd() != null && SessionUtil.getSnsLoginYn() != null && SessionUtil.getSnsLoginYn().equals(YN_Y)) {
                String snsTpNm = "";
                memberRVO.setSnsTpCd(SessionUtil.getSnsTpcd());

                switch(SessionUtil.getSnsTpcd()) {
                    case "01": snsTpNm = "naver"; break;
                    case "03": snsTpNm = "kakao"; break;
                    case "04": snsTpNm = "apple"; break;
                    case "05": snsTpNm = "appcard"; break;
                    case "06": snsTpNm = "paybooc"; break;
                }

                memberRVO.setSnsTpNm(snsTpNm);
                LOG.info("[memberInfo] SNS 유형확인 cstId ::: {}, snsTpNm ::: {}", SessionUtil.getCstId(), snsTpNm);
            }

            // SNS 로그인 인증 후, 사용한 화면에서 초기화 요청 시 세션에서 삭제
            if(authChange) {
                LOG.info("[memberInfo] 2차 인증정보 초기화 cstId ::: {}", SessionUtil.getCstId());
                SessionUtil.removeSnsLoginAuthYn();
                SessionUtil.removePwLoginAuthYn();
            }
            
            // SNS 로그인 인증 시, 인증 성공여부를 Y로 설정
            if(SessionUtil.getSnsLoginAuthYn() != null && SessionUtil.getSnsLoginAuthYn().equals("Y")) {
                LOG.info("[memberInfo] 고객 SNS 인증성공 cstId ::: {}", SessionUtil.getCstId());
                memberRVO.setSnsAuthYn("Y");
            }

            // PW 로그인 인증 시, 인증 성공여부를 Y로 설정
            if(SessionUtil.getPwLoginAuthYN() != null && SessionUtil.getPwLoginAuthYN().equals("Y")) {
                LOG.info("[memberInfo] 고객 PW 인증성공 cstId ::: {}", SessionUtil.getCstId());
                memberRVO.setPwAuthYn("Y");
            }
            

            if(SessionUtil.getCstId() != null) {
                LOG.info("[memberInfo] 고객등급 및 포인트 확인 cstId ::: {}", SessionUtil.getCstId());
                SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
                SavePointSummarySVO.setCustId(SessionUtil.getCstId());
                int pointAmt = Integer.parseInt(CommonUtil.nvl(getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt(), "0"));
                DecimalFormat formatter = new DecimalFormat("###,###");

                memberRVO.setUsePssPnAmt(formatter.format(pointAmt));
                memberRVO.setCpnCnt(Integer.toString(getCouponCount()));
                memberRVO.setOrderCnt(getOrderCount());

                //2025.05.20 고객등급제
                //고객등급구분코드  200 : VVIP    210 : VIP    220 : 골드    230 : 실버    240 : WELCOME
                if (SessionUtil.getCstGdTpCd() != null) {
                    String cstGdTpCdNm = "WELCOME";
                    switch (SessionUtil.getCstGdTpCd()) {
                        case "200":
                            cstGdTpCdNm = "VVIP";
                            break;
                        case "210":
                            cstGdTpCdNm = "VIP";
                            break;
                        case "220":
                            cstGdTpCdNm = "GOLD";
                            break;
                        case "230":
                            cstGdTpCdNm = "SILVER";
                            break;
                        case "240":
                            cstGdTpCdNm = "WELCOME";
                            break;
                        default:
                            break;
                    }
                    memberRVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
                    memberRVO.setCstGdTpCdNm(cstGdTpCdNm);

                    memberRVO.setAllBzetNm(SessionUtil.getAllBzetNm());
                    memberRVO.setBzetLvYn(SessionUtil.getBzetLvYn());
                    memberRVO.setBzetLvClDtmYn(SessionUtil.getBzetLvClDtmYn());
                    memberRVO.setCstGdApDate(SessionUtil.getCstGdApDate());
                    LOG.info("[memberInfo] 고객등급 ::: {}", cstGdTpCdNm);

                }
                /* 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동 */
                CustomerSVO FrcCustSvo = new CustomerSVO();
                FrcCustSvo.setCstId(SessionUtil.getCstId());

                CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
                if(FrcCustRvo != null) {
                    memberRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
                    memberRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
                    memberRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt():BigDecimal.ZERO);
                    memberRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
                }

                String alphaPoint = "";
                if(SessionUtil.getUmmryn() != null && SessionUtil.getUmmryn().equals("Y")) {
                    LOG.info("[memberInfo] 알파포인트 통합");
                    alphaPoint = giftishowAlphaPointService.getUsePssAlphaPnAmt(SessionUtil.getCstId());
                } else {
                    LOG.info("[memberInfo] 알파포인트 미통합");
                    AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
                    alphaPointSummarySVO.setCstId(SessionUtil.getCstId());
                    int alphaPointInt = Integer.parseInt(CommonUtil.nvl(getSummaryAlphaPoint(alphaPointSummarySVO).getUsePssApnAmt(), "0"));
                    alphaPoint = formatter.format(alphaPointInt);
                }
                memberRVO.setUsePssApnAmt(alphaPoint);
            }
            LOG.info("[memberInfo] >>>>> cst_id ({}) , CstGdTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstGdTpCd());

        }catch(Exception e) {
            LOG.error("[memberInfo] Error ::: ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        memberRVO.setState("OK");
        return memberRVO;
    }

    /**
     * 비회원 기본정보 조회
     * return memberRVO 비회원 기본정보
     */
    @Override
    public EMCMemberRVO getNonMemberBasicInfo() throws RestException {
        EMCMemberRVO memberRVO = new EMCMemberRVO();
        try {
            memberRVO.setCstId(SessionUtil.getCstId());                 // 고객 id
            memberRVO.setCstPstnTpCd(SessionUtil.getCstPstnTpCd());     // 고객지위구분코드
            // 비회원 세션 사용 시 필요한 값을 여기에 대입(SessionUtil에 있는 정보 중)
            LOG.info(">>>>> cst_id ({}) , CstPstnTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstPstnTpCd());
        }catch(Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "오류발생");
        }
        return memberRVO;
    }

     /**
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService#getMCBasicInfo()
     */
    @Override
    public McBasicRVO getMCBasicInfo() throws ViewException{
        McBasicRVO mcBasicRVO = new McBasicRVO();

        try {
            getMemberBasicInfo(false);
//            HttpServletRequest request = CommonUtil.getHttpServletRequest();
            
//            boolean isTmplB = false;
//            try {
//                String _ga = CommonUtil.getCookie(request, "_ga");
//                char lastChar = _ga.charAt(_ga.length() - 1);
//                if( lastChar % 2 == 0) {
//                	LOG.info("display _ga, lastChar A/B = [{}, {}, B(even)]", _ga, lastChar);
//                	isTmplB = true;
//                } else {
//                	LOG.info("display _ga, lastChar A/B = [{}, {}, A(odd)]", _ga, lastChar);
//                }
//            } catch (NullPointerException e) {
//            	LOG.warn("_ga is not displayed");
//            }

//            // NKSHOPSR-11431 (EMC) 대표자, 개인정보관리책임자 관리 개선
//            try {
//                mcBasicRVO.setFooterInfo(dspApi.getFooterInfo());
//            } catch (Exception e) {
//                LOG.error("대표자, 개인정보관리책임자 조회 오류", e);
//                mcBasicRVO.setFooterInfo(new FooterRVO());
//            }
            
//            List<DisplayCategoryRVO> notDisplayCategoryList = null; // getNotDisplayCategoryList(displayCategorySVO);
//            try{
//                /*
//                DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
//                displayCategorySVO.setStoreClsfCd("002");          // 비정형매장
//                displayCategorySVO.setExpoMdaTpCd("005");          // MC
//                displayCategorySVO.setGnbExpoYn("Y");
//                displayCategorySVO.setLwstCtgrYn("Y");
//                */
//                notDisplayCategoryList = dspApi.getGnbMenuList("005");
//            }catch (Exception e){
//                LOG.error("notDisplayCategoryList 조회 중 오류", e);
//            }
            
//            if(isTmplB) { // templateB 로 보낸다면
//            	for (DisplayCategoryRVO displayCategory : notDisplayCategoryList) {
//            		String sbstTmplNo = displayCategory.getSbstTmplNo();
//            		String sbstPrntClsfCd = displayCategory.getSbstPrntClsfCd();
//            		if(StringUtils.isNoneEmpty(sbstTmplNo) && StringUtils.isNoneEmpty(sbstPrntClsfCd)) {
//            			LOG.debug("category[id, name][{}, {}] set tmplB[tmplNo, prntClsfCd][{}, {}] -> [sbstTmplNo, sbstPrntClsfCd][{}, {}]"
//            					, displayCategory.getCtgrCdId(), displayCategory.getCtgrNm(), displayCategory.getTmplNo(), displayCategory.getPrntClsfCd(), sbstTmplNo, sbstPrntClsfCd);
//            			displayCategory.setTmplNo(sbstTmplNo);
//            			displayCategory.setSbstPrntClsfCd(sbstPrntClsfCd);
//            		}
//            	}
//            }

//            mcBasicRVO.setMcMenuList(notDisplayCategoryList);

//            if(!DeviceUtil.getDevice(request).equals("APP")) {
//                DisplayCategorySVO svo = new DisplayCategorySVO();
//                svo.setStoreClsfCd(STORE_CLSF_CTG);
//                svo.setDpYn("Y");
//                svo.setExpoMdaTpCd("");
//                svo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
//                svo.setUseYn("Y");
//                //svo.setCtgrDepthDg(1);
//
//                mcBasicRVO.setDisplayCategory1DepthList(getDisplayCategory1Depth(svo));
//            }
//            mcBasicRVO.setCstNm(SessionUtil.getCstNm());
//            mcBasicRVO.setCstEmail(SessionUtil.getCstEmail());
//            String basketCnt = getBasketCount().getSelling()>99 ? "99+" : Integer.toString(getBasketCount().getSelling());
//            mcBasicRVO.setBasketCnt(basketCnt);
//
//            if(SessionUtil.getCstId() != null) {
//            	SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
//                SavePointSummarySVO.setCustId(SessionUtil.getCstId());
//                int pointAmt = Integer.parseInt(CommonUtil.nvl(getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt(), "0"));
//                DecimalFormat formatter = new DecimalFormat("###,###");
//
//                mcBasicRVO.setUsePssPnAmt(formatter.format(pointAmt));
//                mcBasicRVO.setCpnCnt(Integer.toString(getCouponCount()));
//            	mcBasicRVO.setOrderCnt(getOrderCount());
//            	mcBasicRVO.setBroadcastNtfcCount(Integer.toString(getBroadcastNtfcCount("005")));
//
//            	//2021.04.14 고객등급제
//                //고객등급구분코드  100 : 플래티넘    110 : 다이아몬드    120 : 골드    130 : 실버    140 : 일반    150 : N/A
//            	//고객등급구분코드  111 : GOLD    121 : SILVER    131 : FAMILY
//                if (SessionUtil.getCstGdTpCd() != null) {
//					/*
//					 * String cstGdTpCdNm = "일반"; switch (SessionUtil.getCstGdTpCd()) { case "100":
//					 * cstGdTpCdNm = "플래티넘"; break; case "110": cstGdTpCdNm = "다이아몬드"; break; case
//					 * "120": cstGdTpCdNm = "골드"; break; case "130": cstGdTpCdNm = "실버"; break; case
//					 * "140": cstGdTpCdNm = "일반"; break; case "150": cstGdTpCdNm = "N/A"; break;
//					 * default: break; }
//					 */
//                	String cstGdTpCdNm = "FAMILY";
//    	            switch (SessionUtil.getCstGdTpCd()) {
//    		            case "111":
//    		            	cstGdTpCdNm = "GOLD";
//    		                break;
//    		            case "121":
//    		            	cstGdTpCdNm = "SILVER";
//    		                break;
//    		            case "131":
//    		            	cstGdTpCdNm = "FAMILY";
//    		                break;
//    					default:
//    						break;
//    				}
//    	            mcBasicRVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
//    	            mcBasicRVO.setCstGdTpCdNm(cstGdTpCdNm);

//    	            mcBasicRVO.setAllBzetNm(SessionUtil.getAllBzetNm());
//    	            mcBasicRVO.setBzetLvYn(SessionUtil.getBzetLvYn());
//    	            mcBasicRVO.setBzetLvClDtmYn(SessionUtil.getBzetLvClDtmYn());
//    	            mcBasicRVO.setCstGdApDate(SessionUtil.getCstGdApDate());

//                }
//                /* 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동 */
//                CustomerSVO FrcCustSvo = new CustomerSVO();
//                FrcCustSvo.setCstId(SessionUtil.getCstId());

//        		CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
//        		if(FrcCustRvo != null) {
//	        		mcBasicRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
//	        		mcBasicRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
//	        		mcBasicRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt():BigDecimal.ZERO);
//	        		mcBasicRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
//        		}

//                //KSHOPSR-3008 알파포인트 추가
//                AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
//                alphaPointSummarySVO.setCstId(SessionUtil.getCstId());
//                int alphaPoint = Integer.parseInt(CommonUtil.nvl(getSummaryAlphaPoint(alphaPointSummarySVO).getUsePssApnAmt(), "0"));
//                DecimalFormat formatter = new DecimalFormat("###,###");

//                mcBasicRVO.setUsePssApnAmt(formatter.format(alphaPoint));
//            }
//            LOG.info(">>>>> cst_id ({}) , CstGdTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstGdTpCd());
//            //HttpServletRequest request = CommonUtil.getHttpServletRequest();
//            //mcBasicRVO.setDevice(DeviceUtil.getDevice(request));

//            //비정형매장 > 레이어메뉴 이미지배너 조회
//            DisplayCornerContentListWIthoutTemplateSVO cornerContentsSvo = new DisplayCornerContentListWIthoutTemplateSVO();
//            cornerContentsSvo.setCtgrCdId(MC_LAYER_BANNER_CTGR_CD_ID);
//            cornerContentsSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);

//    		DisplayCornerRVO layerBannerRvo = getLayerBanner(cornerContentsSvo);
//    		if (layerBannerRvo != null && layerBannerRvo.getDisplayCornerTargetList() != null && layerBannerRvo.getDisplayCornerTargetList().size() > 0) {
//    			if (layerBannerRvo.getDisplayCornerTargetList().get(0).getContents() != null
//    					&& layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().size() > 0) {
//    				if (!StringUtils.isEmpty(layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0).getMcLnkUrlAddr())) {
//    					layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0)
//    						.setMcLnkUrlAddr(StringUtil.unEscapeString(layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0).getMcLnkUrlAddr()));
//    				}
//    			}
//    		}
//    		mcBasicRVO.setLayerBanner(layerBannerRvo);
//    		mcBasicRVO.setTobeImageHost(tobeImageHost);

//    		Map<String, Object> mlNow = ordData.mlNow();

//    	    // 모바일 라이브 현재 실시간 여부
//    	    mcBasicRVO.setMlOnYn(MapUtils.getString(mlNow, "mlOnYn"));
//    	    // 모바일 라이브 선택된 brdSchdId
//    	    mcBasicRVO.setMlOnBrdSchdId(MapUtils.getString(mlNow, "mlOnBrdSchdId"));
//    	    // 모바일 라이브 선택된 영상 재생 URL 주소
//    	    mcBasicRVO.setMlOnPlayUrlAddr(MapUtils.getString(mlNow, "mlOnPlayUrlAddr"));

//    	    // 앱카드 노출여부 (티비허브 장애 대응 앱카드결제 노출여부)
//    	    CustomerRVO rvo = customerService.searchAppCrdErrYN(new CustomerSVO());
//    	    mcBasicRVO.setAppCrdErrYN(rvo.getAppCrdErrYN());
//
//    	    LOG.info("############ AppCrdErrYN ({})" , rvo.getAppCrdErrYN());
//
        }catch(Exception e) {
            LOG.error("[getMCBasicInfo][memberInfo] Error ::: {}", e);
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "오류발생");
        }


        return mcBasicRVO;
    }
    
    @Override
    public EcBasicRVO getECBasicInfo() throws ViewException{
        EcBasicRVO ecBasicRVO = new EcBasicRVO();

        //svo.setCtgrDepthDg(1);

        LOG.info("test SessionUtil.getCstClsfCd()======================" + SessionUtil.getCstClsfCd());
        try {
            // 1뎁스 카테고리
            DisplayCategorySVO svo = new DisplayCategorySVO();
            svo.setStoreClsfCd(STORE_CLSF_CTG);
            svo.setDpYn("Y");
            svo.setExpoMdaTpCd("");
            svo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
            svo.setUseYn("Y");
            ecBasicRVO.setDisplayCategory1DepthList(getDisplayCategory1Depth(svo));

            // MC용 GNB 메뉴 불러오기
            /*
            DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
            displayCategorySVO.setStoreClsfCd("002");          // 비정형매장
            displayCategorySVO.setExpoMdaTpCd("004");          // EC
            displayCategorySVO.setGnbExpoYn("Y");
            displayCategorySVO.setLwstCtgrYn("Y");
            */
            ecBasicRVO.setMcMenuList(dspApi.getGnbMenuList("004"));    // getNotDisplayCategoryList(displayCategorySVO)

            // NKSHOPSR-11431 (EMC) 대표자, 개인정보관리책임자 관리 개선
            try {
                ecBasicRVO.setFooterInfo(dspApi.getFooterInfo());
            } catch (Exception e) {
                LOG.error("대표자, 개인정보관리책임자 조회 오류", e);
                ecBasicRVO.setFooterInfo(new FooterRVO());
            }

            ecBasicRVO.setCstNm(SessionUtil.getCstNm());
            //ecBasicRVO.setBasketCnt(Integer.toString(getBasketCount().getSelling()));
            ecBasicRVO.setCstEmail(SessionUtil.getCstEmail());

            if(SessionUtil.getCstId() != null) {
            	SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
                SavePointSummarySVO.setCustId(SessionUtil.getCstId());
                int pointAmt = Integer.parseInt(CommonUtil.nvl(getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt(), "0"));
                DecimalFormat formatter = new DecimalFormat("###,###");

                ecBasicRVO.setUsePssPnAmt(formatter.format(pointAmt));
                ecBasicRVO.setCpnCnt(Integer.toString(getCouponCount()));
            	ecBasicRVO.setOrderCnt(getOrderCount());
            	ecBasicRVO.setBroadcastNtfcCount(Integer.toString(getBroadcastNtfcCount("004")));

            	//2021.04.14 고객등급제
                //고객등급구분코드  100 : 플래티넘    110 : 다이아몬드    120 : 골드    130 : 실버    140 : 일반    150 : N/A
            	//고객등급구분코드  111 : GOLD    121 : SILVER    131 : FAMILY   
                if (SessionUtil.getCstGdTpCd() != null) {
					/*
					 * String cstGdTpCdNm = "일반"; switch (SessionUtil.getCstGdTpCd()) { case "100":
					 * cstGdTpCdNm = "플래티넘"; break; case "110": cstGdTpCdNm = "다이아몬드"; break; case
					 * "120": cstGdTpCdNm = "골드"; break; case "130": cstGdTpCdNm = "실버"; break; case
					 * "140": cstGdTpCdNm = "일반"; break; case "150": cstGdTpCdNm = "N/A"; break;
					 * default: break; }
					 */
                	String cstGdTpCdNm = "FAMILY";
    	            switch (SessionUtil.getCstGdTpCd()) {
    		            case "111":
    		            	cstGdTpCdNm = "GOLD";
    		                break;
    		            case "121":
    		            	cstGdTpCdNm = "SILVER";
    		                break;
    		            case "131":
    		            	cstGdTpCdNm = "FAMILY";
    		                break;
    					default:
    						break;
    				}
    	            ecBasicRVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
    	            ecBasicRVO.setCstGdTpCdNm(cstGdTpCdNm);
    	            
    	            ecBasicRVO.setAllBzetNm(SessionUtil.getAllBzetNm());
    	            ecBasicRVO.setBzetLvYn(SessionUtil.getBzetLvYn());
    	            ecBasicRVO.setBzetLvClDtmYn(SessionUtil.getBzetLvClDtmYn());
    	            ecBasicRVO.setCstGdApDate(SessionUtil.getCstGdApDate());
                }
                /* 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동 */
                CustomerSVO FrcCustSvo = new CustomerSVO();
                FrcCustSvo.setCstId(SessionUtil.getCstId());
        	
        		CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
        		if(FrcCustRvo != null) {
        			ecBasicRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
        			ecBasicRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
        			ecBasicRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt():BigDecimal.ZERO);
        			ecBasicRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
        		}
                
                //KSHOPSR-3008 알파포인트 추가
                AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
                alphaPointSummarySVO.setCstId(SessionUtil.getCstId());
                int alphaPoint = Integer.parseInt(CommonUtil.nvl(getSummaryAlphaPoint(alphaPointSummarySVO).getUsePssApnAmt(), "0"));
//                DecimalFormat formatter = new DecimalFormat("###,###");

                ecBasicRVO.setUsePssApnAmt(formatter.format(alphaPoint));
            }
            LOG.info(">>>>> cst_id ({}) , CstGdTpCd ({})", SessionUtil.getCstId() , SessionUtil.getCstGdTpCd());

        	/* KSHOPSR-13892 버즈니 검색 (ip-짝수:버즈니,홀수:기존) */
        	// 버즈니 사용여부 기타코드 조회
        	CommCodeVO searchCodeVO = new CommCodeVO();
        	searchCodeVO.setCodeGrpId("SRCH_SVC_TP");
        	List<CommCodeVO> searchCodeRVO = customerCenterService.getBOCodeList(searchCodeVO);
        	
        	String searchType = "A";
        	if(searchCodeRVO != null && searchCodeRVO.size() > 0) {
        		searchType = searchCodeRVO.get(0).getUsrDfnt1Val();
        	}
        	
        	String chkSrchSvcTp = "N";
        	if("W".equals(searchType)) { // 와이즈넛
        		chkSrchSvcTp = "N";
        	}else if("B".equals(searchType)) { //버즈니
        		chkSrchSvcTp = "Y";
        	}else if("A".equals(searchType)) {
        		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        		HttpServletRequest request = servletRequestAttributes == null ? null : servletRequestAttributes.getRequest();
        		HttpServletResponse response = servletRequestAttributes == null ? null : servletRequestAttributes.getResponse();
        		
        		String srchSvcTp = request == null ? "" : request.getParameter("srchSvcTp");
        		String cSrchSvcTp = request == null ? "" : CommonUtil.getCookie(request, "srchSvcTp");
        		
        		if(!StringUtils.isEmpty(srchSvcTp) && response != null) {
        			CommonUtil.setCookie(response, "srchSvcTp", srchSvcTp, 24*60*60);
        		}
        		
        		if(StringUtils.isEmpty(srchSvcTp) && StringUtils.isEmpty(cSrchSvcTp)) {
        			String clientIp = DeviceUtil.getClntIp(request);
        			String[] parts = clientIp.split("\\.");
        			String lastStr = parts[parts.length-1];
        			
        			int lastNum = Integer.parseInt(lastStr.substring(lastStr.length()-1));
        			if(lastNum % 2 == 0) {
        				cSrchSvcTp = "Y";
        			}else {
        				cSrchSvcTp = "N";
        			}
        			CommonUtil.setCookie(response, "srchSvcTp", cSrchSvcTp, 24*60*60);
        		}
        		
        		chkSrchSvcTp = !StringUtils.isEmpty(srchSvcTp) ? srchSvcTp : cSrchSvcTp;
        		ecBasicRVO.setChkSrchSvcTp(chkSrchSvcTp);
        	}
        	
            if("Y".equals(chkSrchSvcTp)) {
            	//인기검색어목록
            	RestResponse<PopularKeywordRVO> popularResponse = getPopularKeywordList();
            	PopularKeywordRVO popularKeyword = null;
            	if(popularResponse != null && popularResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            		popularKeyword = objectMapper.convertValue(popularResponse.getData(), PopularKeywordRVO.class);
            	}
            	ecBasicRVO.setBuzzniPopularKeywordList(popularKeyword.getResults());
            	ecBasicRVO.setBuzzniPopularKeywordDate(popularKeyword.getCreatedAt());
            	
            	//최근검색어목록
            	RecentKeywordSVO recentSVO = new RecentKeywordSVO();
            	
            	RestResponse<KeywordListRVO> recentResRponse = getRecentKeywordList(recentSVO);
            	KeywordListRVO recentKeywordList = null;
            	if(recentResRponse != null && recentResRponse.getResultCode().equals(HttpStatus.OK.toString())) {
            		recentKeywordList = objectMapper.convertValue(recentResRponse.getData(), KeywordListRVO.class);
            	}
            	ecBasicRVO.setBuzzniRecentKeywordList(recentKeywordList.getResults());
            	
            	ecBasicRVO.setSrchSvcTp("Y");
            }else {
            	List<TrendKeywordRVO> trendKeywordList = getTrendKeywordList();
            	ecBasicRVO.setTrendKeywordList(trendKeywordList);
            	
            	// 검색바 텍스트
            	SearchRVO barText = getBarText();
            	if ("U".equals(barText.getActionType()) && StringUtils.isNotEmpty(barText.getActionValue())) {
            		barText.setActionValue(StringUtil.unEscapeString(barText.getActionValue()));
            	}
            	if (StringUtils.isNotEmpty(barText.getAnchorText())) {
            		barText.setAnchorText(StringUtil.unEscapeString(barText.getAnchorText()));
            	}
            	ecBasicRVO.setBarText(barText);
            }

            List<DisplayCornerContentRVO> todayKeywordList = getEcHomeTextBanner();

            if (todayKeywordList != null) {
            	// 특수문자(ISO-8859-1) 변환
            	for (DisplayCornerContentRVO item : todayKeywordList) {
            		if (StringUtils.isNotEmpty(item.getEcLnkUrlAddr())) {
            			item.setEcLnkUrlAddr(StringUtil.unEscapeString(item.getEcLnkUrlAddr()));
            		}
            		if (StringUtils.isNotEmpty(item.getMcLnkUrlAddr())) {
            			item.setMcLnkUrlAddr(StringUtil.unEscapeString(item.getMcLnkUrlAddr()));
            		}
            	}
                
                ecBasicRVO.setTodayKeyword(todayKeywordList);
            }
        }catch(Exception e) {
            LOG.error("error", e);
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "오류발생");
        }

		ecBasicRVO.setTobeImageHost(tobeImageHost);

        return ecBasicRVO;
    }

	private List<DisplayCornerContentRVO> getEcHomeTextBanner() {
        DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO();
        contentsSvo.setTmplNo("14");
        contentsSvo.setDpCrnNo("343");
        contentsSvo.setDpCrnItmNo("1");
        contentsSvo.setCrnItmClsfCd("004");		//텍스트배너
        contentsSvo.setCtgrCdId("589");			//홈
        contentsSvo.setItmDpCunt(20);			//limit
        contentsSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);       // 004:EC

        try {
            List<DisplayCornerContentRVO> result = dspApi.getCornerItemContent(contentsSvo);
            return result;
        }
        catch (Exception e){
            return null;
        }

        /*
        DisplayCornerTargetRVO displayCornerTargetRVO = null;

        if(isRedisDBUse) {
            try {
                displayCornerTargetRVO = dpTemplateMgmt.getDisplayCornerItemDetail(contentsSvo);
            }catch(Exception e) {
                LOG.error("레디스 조회 실패, mysql로 전환", e);
            }
        }

        List<DisplayCornerContentRVO> todayKeywordList = null;

        if(displayCornerTargetRVO == null || displayCornerTargetRVO.getContents().size() == 0) {
            RestResponse<List<DisplayCornerContentRVO>> itemeResponse = getCornerItemContent(contentsSvo);
            if(HttpStatus.OK.toString().equals(itemeResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                List<DisplayCornerContentRVO> itemList =
                        objectMapper.convertValue(itemeResponse.getData(), new TypeReference<List<DisplayCornerContentRVO>>() {});
                todayKeywordList = itemList;
                //ecBasicRVO.setTodayKeyword(itemList);
            }
        }else {
            todayKeywordList = displayCornerTargetRVO.getContents();
            //ecBasicRVO.setTodayKeyword(displayCornerTargetRVO.getContents());
        }
        return todayKeywordList;
         */
    }
    @SuppressWarnings("unchecked")
    private BasketCountRVO getBasketCount() throws RestException {
        BasketCountRVO basketCountRVO = new BasketCountRVO();
        BasketCountSVO basketCountSVO = new BasketCountSVO();

        basketCountSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
        basketCountSVO.setCstId(SessionUtil.getCstId());

        try {
            RestResponse<BasketCountRVO> restResponse = ((ResponseEntity<RestResponse<BasketCountRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/basket/findBasketCount", basketCountSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                basketCountRVO = objectMapper.convertValue(restResponse.getData(), BasketCountRVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return basketCountRVO;
    }

    @SuppressWarnings("unchecked")
    public int getCouponCount() throws RestException {
        CouponListSVO couponListSVO     = new CouponListSVO();

        couponListSVO.setCstId(SessionUtil.getCstId());
        couponListSVO.setTabDiv("100");

        String cpnCnt = "";
        try {
            RestResponse<String> restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCouponListCnt", couponListSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	cpnCnt = objectMapper.convertValue(restResponse.getData(), new TypeReference<String>() {});
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        
        if(StringUtils.isEmpty(cpnCnt)) {
            return 0;
        }
        
        return Integer.parseInt(cpnCnt);
    }

    /**
     *
     * @param savePointSummarySVO
     * @return
     * @throws RestException
     */
    public SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO) throws RestException {

        SavePointSummaryRVO savePointSummaryRVO = new SavePointSummaryRVO();

        try {
            @SuppressWarnings("unchecked")
            RestResponse<SavePointSummaryRVO> restResponse = ((ResponseEntity<RestResponse<SavePointSummaryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getSummarySavePoint", savePointSummarySVO, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                savePointSummaryRVO = objectMapper.convertValue(restResponse.getData(), SavePointSummaryRVO.class);
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return savePointSummaryRVO;
    }
    /*
    @SuppressWarnings("unchecked")
    List<DisplayCategoryRVO> getNotDisplayCategoryList(DisplayCategorySVO categorySvo) throws RestException{
        List<DisplayCategoryRVO> DisplayCategoryRVOList = null;//new ArrayList<DisplayCategoryRVO>();
        
        if(isRedisDBUse) {
	        try {
	        	DisplayCategoryRVOList = dpCategoryMgmt.getDisplayCategory(categorySvo);
	        }catch(Exception e) {
	        	LOG.error("redis 조회 실패, mysql로 쿼리 전환", e);
	        }
        }
        
        if(DisplayCategoryRVOList == null || DisplayCategoryRVOList.size() == 0) {
	        try {
	            RestResponse<List<DisplayCategoryRVO>> response = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getNotDisplayCategory", categorySvo, RestResponse.class, restUtil.getHeader()).getBody();
	            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
	            	DisplayCategoryRVOList = objectMapper.convertValue(response.getData(), new TypeReference<List<DisplayCategoryRVO>>() {});
	            }
	        } catch(Exception e) {
	        	LOG.error("api 조회 실패, /display/getNotDisplayCategory", e);
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.toString());
	        }
        }
        return DisplayCategoryRVOList;
    }*/

    @SuppressWarnings("unchecked")
    public List<TrendKeywordRVO> getTrendKeywordList() throws ViewException {
        List<TrendKeywordRVO> trendKeywordList = new ArrayList<>();
        try {
            RestResponse<List<TrendKeywordRVO>> restResponse = (RestResponse<List<TrendKeywordRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/search/trendKeyword", null, RestResponse.class, restUtil.getHeader()).getBody();
            trendKeywordList = objectMapper.convertValue(restResponse.getData(), ArrayList.class);

            LOG.debug("trendKeywordList : {}", trendKeywordList);
        } catch (Exception e) {
            return trendKeywordList;
        }
        return trendKeywordList;
    }
    
    @SuppressWarnings("unchecked")
    public SearchRVO getBarText() throws ViewException {
        SearchRVO rvo = new SearchRVO();
        try {
            RestResponse<SearchRVO> response = (RestResponse<SearchRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/search/searchBarText", null, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
                rvo = objectMapper.convertValue(response.getData(), SearchRVO.class);
            }
        } catch(Exception e) {
            LOG.debug(e.getMessage());
            return rvo;
        }
        return rvo;
    }
    
    @SuppressWarnings("unchecked")
    public DisplayCornerRVO getLayerBanner(DisplayCornerContentListWIthoutTemplateSVO svo) throws RestException {
        DisplayCornerRVO layerBannerRvo = new DisplayCornerRVO();
        try {
            RestResponse<DisplayCornerRVO> restResponse = (RestResponse<DisplayCornerRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDisplayCornerContentListWIthoutTemplate", svo, RestResponse.class, restUtil.getHeader()).getBody();
            layerBannerRvo = objectMapper.convertValue(restResponse.getData(), DisplayCornerRVO.class);

            LOG.debug("layerBannerRvo : {}", layerBannerRvo);
        } catch (Exception e) {
            return layerBannerRvo;
        }
        return layerBannerRvo;
    }
    
    
    /**
     *
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    public String getOrderCount() throws RestException {
    	String orderCountStr = "0";
    	int orderCount = 0;

    	MypageOrderStatusRVO statusRvo = null;

        Date now = new Date();
        Calendar mon = Calendar.getInstance();
        mon.add(Calendar.MONTH , -1);

        MypageOrderStatusSVO svo = new MypageOrderStatusSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        svo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));

		try {
			RestResponse<MypageOrderStatusRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderStatusRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/searchOrderCount", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				statusRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderStatusRVO>(){});
				orderCount = Integer.parseInt(statusRvo.getStsCnt1())+Integer.parseInt(statusRvo.getStsCnt2())+Integer.parseInt(statusRvo.getStsCnt3())+Integer.parseInt(statusRvo.getStsCnt4());
				if (orderCount > 99) {
					orderCountStr = "99+";
				}else {
					orderCountStr = Integer.toString(orderCount);
				}
			}
		} catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return orderCountStr;
    }

    /**
     *
     * @return
     * @throws RestException
     */
    public int getBroadcastNtfcCount(String mdaTpCd) throws RestException {
    	int broadcastNtfcCount = 0;

        PagingVO<BroadcastNotificationRVO> pageRvo = null;

        BroadcastNotificationSVO broadcastNtfcSvo = new BroadcastNotificationSVO();
        broadcastNtfcSvo.setCstId(SessionUtil.getCstId());
        broadcastNtfcSvo.setMdaTpCd(mdaTpCd);
        broadcastNtfcSvo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        broadcastNtfcSvo.setCurrentPage(1);
        broadcastNtfcSvo.setRowsPerList(1);
        broadcastNtfcSvo.setRowsPerPage(1);
        try {
            @SuppressWarnings("unchecked")
            RestResponse<PagingVO<BroadcastNotificationRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<BroadcastNotificationRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/broadcastNotification/findBroadcastNtfcList", broadcastNtfcSvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<PagingVO<BroadcastNotificationRVO>>() {});
                broadcastNtfcCount = pageRvo.getTotalCnt();
            }
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return broadcastNtfcCount;
    }
    
    /**
    *
    * @param alphaPointSummarySVO
    * @return
    * @throws RestException
    */
   public AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) throws RestException {

	   AlphaPointSummaryRVO alphaPointSummaryRVO = new AlphaPointSummaryRVO();

       try {
           @SuppressWarnings("unchecked")
           RestResponse<AlphaPointSummaryRVO> restResponse = ((ResponseEntity<RestResponse<AlphaPointSummaryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/alpha/getSummaryAlphaPoint", alphaPointSummarySVO, RestResponse.class, restUtil.getHeader())).getBody();
           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
        	   alphaPointSummaryRVO = objectMapper.convertValue(restResponse.getData(), AlphaPointSummaryRVO.class);
           }
       } catch (ResourceAccessException e) {
           if (e.getCause() instanceof RestException) {
               throw (RestException) e.getCause();
           } else {
               throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
           }
       } catch (Exception e) {
           throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
       }
       return alphaPointSummaryRVO;
   }
   
   @SuppressWarnings("unchecked")
   private RestResponse<PopularKeywordRVO> getPopularKeywordList() {
		RestResponse<PopularKeywordRVO> response = null;
		
		try {
			response = (RestResponse<PopularKeywordRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getPopularKeywordList", null, RestResponse.class).getBody();
		} catch (Exception e) {
			return response;
		}
		
		return response;
	}

	@SuppressWarnings("unchecked")
	private RestResponse<KeywordListRVO> getRecentKeywordList(RecentKeywordSVO recentSVO) {
		RestResponse<KeywordListRVO> response = null;
		
		try {
			response = (RestResponse<KeywordListRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/buzzniSearch/getRecentKeywordList", recentSVO, RestResponse.class).getBody();
		} catch (Exception e) {
			return response;
		}
		
		return response;
	}
}
