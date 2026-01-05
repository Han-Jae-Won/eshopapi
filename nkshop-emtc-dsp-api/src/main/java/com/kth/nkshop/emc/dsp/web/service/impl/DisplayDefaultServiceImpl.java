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

package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.MC;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.dsp.web.service.BuzzniSearchService;
import com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.SearchService;
import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import com.kth.nkshop.emtc.domain.common.EcBasicRVO;
import com.kth.nkshop.emtc.domain.common.McBasicRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.search.KeywordListRVO;
import com.kth.nkshop.emtc.domain.dsp.search.PopularKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.search.RecentKeywordSVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchRVO;
import com.kth.nkshop.emtc.domain.dsp.search.SearchSVO;
import com.kth.nkshop.emtc.domain.dsp.search.TrendKeywordRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketCountSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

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

@Service("DspDisplayDefaultServiceImpl")
public class DisplayDefaultServiceImpl implements DisplayDefaultService {
    private static final Logger LOG = LoggerFactory.getLogger(DisplayDefaultServiceImpl.class);
    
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
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Autowired
    private DisplayService displayService;
    
    @Autowired
    private SearchService searchService;
    
    @Autowired
    private DspData dspData;

    @Autowired
    private DspApi dspApi;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private BuzzniSearchService buzzniSearchService;
    
    private static final String STORE_CLSF_CTG = "001";
    
    private static final String MC_LAYER_BANNER_CTGR_CD_ID = "821";

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService#getDisplayCategory1Depth(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCategoryRVO> getDisplayCategory1Depth(DisplayCategorySVO displayCategorySVO) throws RestException {

        /*  고정?
        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setStoreClsfCd(STORE_CLSF_CTG);
        displayCategorySVO.setDpYn("Y");
        displayCategorySVO.setExpoMdaTpCd("");
        displayCategorySVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        displayCategorySVO.setUseYn("Y");
         */

        // DspData 적용
        List<DisplayCategoryRVO> resultList = new ArrayList<>();
        try {
            List<DisplayCategoryRVO> displayCategoryRVOList = dspData.getAllDisplayCategory(displayCategorySVO);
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
            throw new RestException(e.getMessage());
        }
        return resultList;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService#searchIntegration(com.kth.nkshop.emtc.domain.dsp.search.SearchSVO)
     */
    @Override
    public String searchIntegration(SearchSVO svo) throws ViewException {
        // TODO Auto-generated method stub
        return null;
    }
    
//    private AtomicInteger atomic = new AtomicInteger();

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayDefaultService#getMCBasicInfo()
     */
    @Override
    public McBasicRVO getMCBasicInfo() throws RestException{
        McBasicRVO mcBasicRVO = new McBasicRVO();

        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setStoreClsfCd(STORE_CLSF_CTG);
        displayCategorySVO.setDpYn("Y");
        displayCategorySVO.setExpoMdaTpCd("");
        displayCategorySVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        displayCategorySVO.setUseYn("Y");
        //displayCategorySVO.setCtgrDepthDg(1);

        // NKSHOPSR-11431 (EMC) 대표자, 개인정보관리책임자 관리 개선
        mcBasicRVO.setFooterInfo(displayService.getFooterInfo());

            DisplayCategorySVO displayMenuCategorySVO = new DisplayCategorySVO();
            displayMenuCategorySVO.setStoreClsfCd("002");          // 비정형매장
            displayMenuCategorySVO.setExpoMdaTpCd("005");          // MC
            displayMenuCategorySVO.setGnbExpoYn("Y");
            displayMenuCategorySVO.setLwstCtgrYn("Y");
            
            HttpServletRequest request = null;
            HttpServletResponse response = null;
            if (RequestContextHolder.getRequestAttributes() == null) {
                request = CommonUtil.getHttpServletRequest();
                response = CommonUtil.getHttpServletResponse();
            }
            
            boolean isTmplB = false;
            try {
            	String _ga = CommonUtil.getCookie(request, "_ga");
                char lastChar = _ga.charAt(_ga.length() - 1);
                if( lastChar % 2 == 0) {
                	LOG.info("display _ga, lastChar A/B = [{}, {}, B(even)]", _ga, lastChar);
                	isTmplB = true;
                } else {
                	LOG.info("display _ga, lastChar A/B = [{}, {}, A(odd)]", _ga, lastChar);
                }
            } catch (NullPointerException e) {
            	LOG.warn("_ga is not displayed");
            }
            /*try {
            	int test = atomic.get();
                if( test % 2 == 0) {
                	LOG.info("display _ga, A/B = [{}, B(even)]", test);
                	isTmplB = true;
                } else {
                	LOG.info("display _ga, A/B = [{}, A(odd)]", test);
                }
                atomic.set(++test);
            } catch (NullPointerException e) {
            	LOG.warn("_ga is not displayed");
            }*/
            
            List<DisplayCategoryRVO> notDisplayCategoryList = displayService.getNotDisplayCategoryList(displayMenuCategorySVO);
            
            LOG.debug("================================================================================================");
            for( DisplayCategoryRVO p : notDisplayCategoryList) {
            	LOG.debug("tmplNO, prntClsfCd, categoryCd [{}, {}, {}]================sbstTmplNO, sbstPrntClsfCd [{}, {}]", p.getTmplNo(), p.getPrntClsfCd(), p.getCtgrCdId(), p.getSbstTmplNo(), p.getSbstPrntClsfCd());
            }
            
            if(isTmplB) { // templateB 로 보낸다면
            	for (DisplayCategoryRVO displayCategory : notDisplayCategoryList) {
            		String sbstTmplNo = displayCategory.getSbstTmplNo();
            		String sbstPrntClsfCd = displayCategory.getSbstPrntClsfCd();
            		if(StringUtils.isNoneEmpty(sbstTmplNo) && StringUtils.isNoneEmpty(sbstPrntClsfCd)) {
            			LOG.debug("category[id, name][{}, {}] set tmplB[tmplNo, prntClsfCd][{}, {}] -> [sbstTmplNo, sbstPrntClsfCd][{}, {}]"
            					, displayCategory.getCtgrCdId(), displayCategory.getCtgrNm(), displayCategory.getTmplNo(), displayCategory.getPrntClsfCd(), sbstTmplNo, sbstPrntClsfCd);
            			displayCategory.setTmplNo(sbstTmplNo);
            			displayCategory.setSbstPrntClsfCd(sbstPrntClsfCd);
            		}
            	}
            }
            
            for( DisplayCategoryRVO p : notDisplayCategoryList) {
            	LOG.debug("tmplNO, prntClsfCd, categoryCd [{}, {}, {}]", p.getTmplNo(), p.getPrntClsfCd(), p.getCtgrCdId());
            }
            LOG.debug("================================================================================================");

            mcBasicRVO.setDisplayCategory1DepthList(getDisplayCategory1Depth(displayCategorySVO));
            mcBasicRVO.setMcMenuList(notDisplayCategoryList); 
            mcBasicRVO.setCstNm(SessionUtil.getCstNm());
            mcBasicRVO.setCstEmail(SessionUtil.getCstEmail());
	        
            String basketCnt = CommonUtil.getCookie(request, "basketCnt");
            if(basketCnt == null) {
            	LOG.debug("쿠키에 장바구니 카운트 존재하지 않음");
            	int basketCntInt = getBasketCount().getSelling();
		        basketCnt = basketCntInt >99 ? "99+" : Integer.toString(basketCntInt);
		        try {
					CommonUtil.setCookie(response, "basketCnt", basketCnt, 5);
				} catch (UnsupportedEncodingException e) {
					LOG.error("장바구니 카운트 쿠키 저장 에러", e);
				}
            }else {
            	LOG.debug("쿠키에 장바구니 카운트 존재 | basketCnt : "+basketCnt);
            }
            //int basketCntInt = getBasketCount().getSelling();
	        //String basketCnt = basketCntInt >99 ? "99+" : Integer.toString(basketCntInt); // DB 조회 부분
            mcBasicRVO.setBasketCnt(basketCnt);
            
            
            if(SessionUtil.getCstId() != null) {
                SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
                SavePointSummarySVO.setCustId(SessionUtil.getCstId());
                
                String pointAmtString = CommonUtil.getCookie(request, "pointAmt");
                if(pointAmtString == null) {
                	LOG.debug("쿠키에 포인트 정보 존재하지 않음");
                	pointAmtString = CommonUtil.nvl(getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt(), "0");
    		        try {
    					CommonUtil.setCookie(response, "pointAmt", pointAmtString, 5);
    				} catch (UnsupportedEncodingException e) {
    					LOG.error("포인트 정보 쿠키 저장 에러", e);
    				}
                }else {
                	LOG.debug("쿠키에 포인트 정보 존재 | pointAmt : "+pointAmtString);
                }  
                int pointAmt = Integer.parseInt(pointAmtString);
                DecimalFormat formatter = new DecimalFormat("###,###");
                
                mcBasicRVO.setUsePssPnAmt(formatter.format(pointAmt));
                
                String couponCount = CommonUtil.getCookie(request, "couponCount");
                if(couponCount == null) {
                	LOG.debug("쿠키에 쿠폰 카운트 존재하지 않음");
                	couponCount = Integer.toString(getCouponCount());
    		        try {
    					CommonUtil.setCookie(response, "couponCount", couponCount, 5);
    				} catch (UnsupportedEncodingException e) {
    					LOG.error("쿠폰 카운트 쿠키 저장 에러", e);
    				}
                }else {
                	LOG.debug("쿠키에 쿠폰 카운트 존재 | couponCount : "+couponCount);
                }
                mcBasicRVO.setCpnCnt(couponCount);
                
                String orderCount = CommonUtil.getCookie(request, "orderCount");
                if(orderCount == null) {
                	LOG.debug("쿠키에 주문 카운트 존재하지 않음");
                	orderCount = getOrderCount();
    		        try {
    					CommonUtil.setCookie(response, "orderCount", orderCount, 5);
    				} catch (UnsupportedEncodingException e) {
    					LOG.error("주문 카운트 쿠키 저장 에러", e);
    				}
                }else {
                	LOG.debug("쿠키에 주문 카운트 존재 | orderCount : "+orderCount);
                }
                mcBasicRVO.setOrderCnt(orderCount);
                
                String broadcastNtfcCount = CommonUtil.getCookie(request, "broadcastNtfcCount");
                if(broadcastNtfcCount == null) {
                	LOG.debug("쿠키에 방송 알림 카운트 존재하지 않음");
                	broadcastNtfcCount = Integer.toString(getBroadcastNtfcCount("005"));
    		        try {
    					CommonUtil.setCookie(response, "broadcastNtfcCount", broadcastNtfcCount, 5);
    				} catch (UnsupportedEncodingException e) {
    					LOG.error("방송 알림 카운트 쿠키 저장 에러", e);
    				}
                }else {
                	LOG.debug("쿠키에 방송 알림 카운트 존재 | broadcastNtfcCount : "+broadcastNtfcCount);
                }
                mcBasicRVO.setBroadcastNtfcCount(broadcastNtfcCount);
                
                String orderCountForRecommned = CommonUtil.getCookie(request, "orderCountForRecommned");
                if(orderCountForRecommned == null) {
                	LOG.debug("쿠키에 추천용 주문 카운트 존재하지 않음");
                	orderCountForRecommned = getOrderCountForRecommend();
    		        try {
    					CommonUtil.setCookie(response, "orderCountForRecommned", orderCountForRecommned, 5);
    				} catch (UnsupportedEncodingException e) {
    					LOG.error("추천용 주문 카운트 쿠키 저장 에러", e);
    				}
                }else {
                	LOG.debug("쿠키에 추천용 주문 카운트 존재 | orderCountForRecommned : "+orderCountForRecommned);
                }
                mcBasicRVO.setOrderCntForRecommend(orderCountForRecommned);
                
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
    	            
    	            LOG.info(">>>>>  basicInfo  cstId ({}_) CstGdTpCd ({})" , SessionUtil.getCstId(),  SessionUtil.getCstGdTpCd());
    	            mcBasicRVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
    	            mcBasicRVO.setCstGdTpCdNm(cstGdTpCdNm);
                }
                /* 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동 */
                CustomerSVO FrcCustSvo = new CustomerSVO();
                FrcCustSvo.setCstId(SessionUtil.getCstId());
        	
        		CustomerRVO FrcCustRvo = searchFrcCstLevel(FrcCustSvo);
        		if(FrcCustRvo != null) {
	        		mcBasicRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
	        		mcBasicRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
	        		mcBasicRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt():BigDecimal.ZERO);
	        		mcBasicRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
        		}
                
                //KSHOPSR-3008 알파포인트 추가
                AlphaPointSummarySVO alphaPointSummarySVO = new AlphaPointSummarySVO();
                alphaPointSummarySVO.setCstId(SessionUtil.getCstId());
                int alphaPoint = Integer.parseInt(CommonUtil.nvl(getSummaryAlphaPoint(alphaPointSummarySVO).getUsePssApnAmt(), "0"));
//                DecimalFormat formatter = new DecimalFormat("###,###");

                mcBasicRVO.setUsePssApnAmt(formatter.format(alphaPoint));
            }
            
            //비정형매장 > 레이어메뉴 이미지배너 조회
            DisplayCornerContentListWIthoutTemplateSVO svo = new DisplayCornerContentListWIthoutTemplateSVO();
    		svo.setCtgrCdId(MC_LAYER_BANNER_CTGR_CD_ID);
    		svo.setExpoMdaTpCd(EXPO_MDA_TP_CD_006);

    		RestResponse<DisplayCornerRVO> layerBannerResponse;
    		layerBannerResponse = displayService.getDisplayCornerContentListWIthoutTemplate(svo);
    		if (layerBannerResponse.getResultCode().equals(HttpStatus.OK.toString())) {
    			DisplayCornerRVO layerBannerRvo = objectMapper.convertValue(layerBannerResponse.getData(), new TypeReference<DisplayCornerRVO>() {});
    			
        		if (layerBannerRvo != null && layerBannerRvo.getDisplayCornerTargetList() != null && layerBannerRvo.getDisplayCornerTargetList().size() > 0) {
        			if (layerBannerRvo.getDisplayCornerTargetList().get(0).getContents() != null
        					&& layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().size() > 0) {
        				if (!StringUtils.isEmpty(layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0).getMcLnkUrlAddr())) {
        					layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0)
        						.setMcLnkUrlAddr(StringUtil.unEscapeString(layerBannerRvo.getDisplayCornerTargetList().get(0).getContents().get(0).getMcLnkUrlAddr()));
        				}
        			}
        		}
    			
    			mcBasicRVO.setLayerBanner(layerBannerRvo);
    			mcBasicRVO.setTobeImageHost(tobeImageHost);
    		}
    		
	    // 비디오 재생 가능 여부
	    /* KSHOPSR-9560 MC/APP 오토플레이 기능 제외 */
//	    mcBasicRVO.setVideoPssYn(dspData.videoPlayable(request) ? "Y" : "N");
	    
//	    Map<String, Object> mlNow = dspData.mlNow();
//	    // 모바일 라이브 현재 실시간 여부
//	    mcBasicRVO.setMlOnYn(MapUtils.getString(mlNow, "mlOnYn"));
//	    // 모바일 라이브 선택된 brdSchdId
//	    mcBasicRVO.setMlOnBrdSchdId(MapUtils.getString(mlNow, "mlOnBrdSchdId"));
//	    // 모바일 라이브 선택된 영상 재생 URL 주소
//	    mcBasicRVO.setMlOnPlayUrlAddr(MapUtils.getString(mlNow, "mlOnPlayUrlAddr"));

//	    String now = DateUtil.getFormattedDate(new Date(), "yyyyMMddHHmm");
//	    
//		/* 알파기 프로모션 진행 여부 20210901 종료 */
//	    mcBasicRVO.setAlphagiYn(("202109010000".compareTo(now) > 0) ? "Y" : "N");
        
        /* KSHOPSR-13675 상단 헤더 및  GNB 색상 변경 */
        DisplayTopDrawRVO topDrawInfo = displayService.getTopDrawInfo();
        mcBasicRVO.setTopDrawInfo(topDrawInfo);
        
        /* KSHOPSR-14289 onAir 방송정보 조회 */
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        
        TvshoppingScheduleSVO tvshoppingSvo = new TvshoppingScheduleSVO();
        
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            tvshoppingSvo.setCstId(SessionUtil.getCstId());
        }
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            tvshoppingSvo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        }
        tvshoppingSvo.setClientMediaType(MC);
        
        tvshoppingSvo.setSearchDate(sdf.format(new Date()));
        tvshoppingSvo.setCount(1);
        TvshoppingScheduleWithProductRVO liveTvShoppingCurrent = new TvshoppingScheduleWithProductRVO();
        
        try{
        	liveTvShoppingCurrent = dspData.getCurrentBroadcastProduct(tvshoppingSvo);
        } catch(Exception e) {
        	LOG.error("onAir 방송정보 조회 오류", e);
        }
        mcBasicRVO.setLiveTvShoppingCurrent(liveTvShoppingCurrent);
        
        return mcBasicRVO;
    }
    
    @Override
    public EcBasicRVO getECBasicInfo() throws ViewException{
        EcBasicRVO ecBasicRVO = new EcBasicRVO();
             
        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setStoreClsfCd(STORE_CLSF_CTG);
        displayCategorySVO.setDpYn("Y");
        displayCategorySVO.setExpoMdaTpCd("");
        displayCategorySVO.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        displayCategorySVO.setUseYn("Y");
        //displayCategorySVO.setCtgrDepthDg(1);

        // NKSHOPSR-11431 (EMC) 대표자, 개인정보관리책임자 관리 개선
        ecBasicRVO.setFooterInfo(displayService.getFooterInfo());

        try {
            
            DisplayCategorySVO displayMenuCategorySVO = new DisplayCategorySVO();
            displayMenuCategorySVO.setStoreClsfCd("002");          // 비정형매장
            displayMenuCategorySVO.setExpoMdaTpCd("004");          // 004:EC
            displayMenuCategorySVO.setGnbExpoYn("Y");
            displayMenuCategorySVO.setLwstCtgrYn("Y");
            
            ecBasicRVO.setMcMenuList(displayService.getNotDisplayCategoryList(displayMenuCategorySVO));
            
            ecBasicRVO.setDisplayCategory1DepthList(getDisplayCategory1Depth(displayCategorySVO));
            ecBasicRVO.setCstNm(SessionUtil.getCstNm());

        }catch(Exception e) {
        	LOG.error("전시 카테고리 정보 조회 오류 발생", e);
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "전시 카테고리 정보 조회");
        }
        
        ecBasicRVO.setCstEmail(SessionUtil.getCstEmail());

        try {
            if(SessionUtil.getCstId() != null) {
                SavePointSummarySVO SavePointSummarySVO = new SavePointSummarySVO();
                SavePointSummarySVO.setCustId(SessionUtil.getCstId());
                int pointAmt = Integer.parseInt(CommonUtil.nvl(getSummarySavePoint(SavePointSummarySVO).getUsePssPnAmt(), "0"));
                DecimalFormat formatter = new DecimalFormat("###,###");

                ecBasicRVO.setUsePssPnAmt(formatter.format(pointAmt));
                ecBasicRVO.setCpnCnt(Integer.toString(getCouponCount()));
                //ecBasicRVO.setOrderCnt(getOrderCount());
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
                }
                /* 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동 */
                CustomerSVO FrcCustSvo = new CustomerSVO();
                FrcCustSvo.setCstId(SessionUtil.getCstId());
        	
        		CustomerRVO FrcCustRvo = searchFrcCstLevel(FrcCustSvo);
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
        }catch(Exception e) {
        	LOG.error("회원 등급 조회시 오류발생", e);
        	throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "회원 등급 조회");
        }

        try {
        	/* KSHOPSR-13892 버즈니 검색 (ip-짝수:버즈니,홀수:기존) */
        	// 버즈니 사용여부 기타코드 조회
        	CommCodeVO searchCodeVO = new CommCodeVO();
        	searchCodeVO.setCodeGrpId("SRCH_SVC_TP");
        	List<CommCodeVO> searchCodeRVO = productService.getBOCodeList(searchCodeVO);
        	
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
        		HttpServletRequest request = CommonUtil.getHttpServletRequest();
        		HttpServletResponse response = CommonUtil.getHttpServletResponse();
        		
        		String srchSvcTp = request == null ? "" : CommonUtil.nvl(request.getParameter("srchSvcTp"));
        		String cSrchSvcTp = request == null ? "" : CommonUtil.getCookie(request, "srchSvcTp");
        		
        		if(!StringUtils.isEmpty(srchSvcTp)) {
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
            	RestResponse<PopularKeywordRVO> popularResponse = buzzniSearchService.getPopularKeywordList();
            	PopularKeywordRVO popularKeyword = null;
            	if(popularResponse != null && popularResponse.getResultCode().equals(HttpStatus.OK.toString())) {
            		popularKeyword = objectMapper.convertValue(popularResponse.getData(), PopularKeywordRVO.class);
            	}
            	ecBasicRVO.setBuzzniPopularKeywordList(popularKeyword.getResults());
            	ecBasicRVO.setBuzzniPopularKeywordDate(popularKeyword.getCreatedAt());
            	
            	//최근검색어목록
            	RecentKeywordSVO recentSVO = new RecentKeywordSVO();
            	
            	RestResponse<KeywordListRVO> recentResRponse = buzzniSearchService.getRecentKeywordList(recentSVO);
            	KeywordListRVO recentKeywordList = null;
            	if(recentResRponse != null && recentResRponse.getResultCode().equals(HttpStatus.OK.toString())) {
            		recentKeywordList = objectMapper.convertValue(recentResRponse.getData(), KeywordListRVO.class);
            	}
            	ecBasicRVO.setBuzzniRecentKeywordList(recentKeywordList.getResults());
            	
            	ecBasicRVO.setSrchSvcTp("Y");
            }else {
            	List<TrendKeywordRVO> trendKeywordList = searchService.getTrendKeywordList();
            	ecBasicRVO.setTrendKeywordList(trendKeywordList);
            	// 검색바 텍스트
            	SearchRVO barText = searchService.getBarText();
            	if ("U".equals(barText.getActionType()) && StringUtils.isNotEmpty(barText.getActionValue())) {
            		barText.setActionValue(StringUtil.unEscapeString(barText.getActionValue()));
            	}
            	if (StringUtils.isNotEmpty(barText.getAnchorText())) {
            		barText.setAnchorText(StringUtil.unEscapeString(barText.getAnchorText()));
            	}
            	ecBasicRVO.setBarText(barText);
            	ecBasicRVO.setSrchSvcTp("N");
            }

            	// 오늘의 키워드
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
            LOG.warn(e.getMessage(), e);
            throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR, "키워드 조회");
        }
        
		ecBasicRVO.setTobeImageHost(tobeImageHost);
        
        return ecBasicRVO;
    }
    private List<DisplayCornerContentRVO> getEcHomeTextBanner() throws RestException{
        DisplayCornerContentSVO contentsSvo = new DisplayCornerContentSVO();
        contentsSvo.setTmplNo("14");
        contentsSvo.setDpCrnNo("343");
        contentsSvo.setDpCrnItmNo("1");
        contentsSvo.setCrnItmClsfCd("004");		//텍스트배너
        contentsSvo.setCtgrCdId("589");			//홈
        contentsSvo.setItmDpCunt(20);			//limit
        contentsSvo.setExpoMdaTpCd(EXPO_MDA_TP_CD_004);  // EC:004, MC:005

        DisplayCornerTargetRVO displayCornerTargetRVO = null;

        return dspApi.getCornerItemContent(contentsSvo);
        /*
        if(isRedisDBUse) {
            try {
                displayCornerTargetRVO = dpTemplateMgmt.getDisplayCornerItemDetail(contentsSvo);
            }catch(Exception e) {
                LOG.error("redis 조회 실패, mysql로 전환", e);
            }
        }

        List<DisplayCornerContentRVO> todayKeywordList = null;

        if(displayCornerTargetRVO == null || displayCornerTargetRVO.getContents().size() == 0) {
            LOG.debug("mysql에 데이터 호출");
            RestResponse<List<DisplayCornerContentRVO>> contents = displayService.getCornerItemContent(contentsSvo);
            todayKeywordList = objectMapper.convertValue(contents.getData(), new TypeReference<List<DisplayCornerContentRVO>>() {});
            //ecBasicRVO.setTodayKeyword(contents.getData());
        }else {
            todayKeywordList = displayCornerTargetRVO.getContents();
            //ecBasicRVO.setTodayKeyword(displayCornerTargetRVO.getContents());
        }
        return todayKeywordList;
         */
    }
    /**
     * 
     * @return
     * @throws RestException
     */
    @Override
	@SuppressWarnings("unchecked")
    public BasketCountRVO getBasketCount() throws RestException {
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
    
    /**
     * 
     * @param savePointSummarySVO
     * @return
     * @throws RestException
     */
    @Override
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
    private List<CouponListRVO> getHaveCouponList(String sort) throws RestException {
        CouponListSVO couponListSVO     = new CouponListSVO();
        String        sortCol           = "";
        
        sortCol     = (sort.equals("vldClDt")) ? "vldClDt" : "instDt";
        
        couponListSVO.setCstId(SessionUtil.getCstId());
        couponListSVO.setTabDiv("100");
        couponListSVO.setSortCol(sortCol);
        
        return getCouponList(couponListSVO);
    }
    */
    @Override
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
    
    @Override
	@SuppressWarnings("unchecked")
    public RestResponse<PagingVO<WishProductRVO>> wishProductList(WishProductSVO wishProductSVO) throws RestException {
        try {
            RestResponse<PagingVO<WishProductRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<WishProductRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/searchWishProductList", wishProductSVO, RestResponse.class, restUtil.getHeader())).getBody();
            if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            } else if(HttpStatus.NOT_FOUND.toString().equals(restResponse.getResultCode())) {
                return restResponse;
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "찜한상품 조회가 실패하였습니다.");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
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
    @SuppressWarnings("unchecked")
    public String getOrderCountForRecommend() throws RestException {
    	String orderCount = "0";
    	
    	MypageOrderStatusRVO statusRvo = null;
    	
        Date now = new Date();
        Calendar mon = Calendar.getInstance();
        mon.add(Calendar.MONTH , -3); // 현재일 기준 직전 3개월까지
        
        MypageOrderStatusSVO svo = new MypageOrderStatusSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        svo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        
		try {
			RestResponse<MypageOrderStatusRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderStatusRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/searchOrderCount", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				statusRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderStatusRVO>(){});
				LOG.debug(objectMapper.writeValueAsString(statusRvo));
				orderCount = statusRvo.getTotalCnt();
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

        return orderCount;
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
    
    public CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo) throws RestException{
    	CustomerNickNameRVO rvo = new CustomerNickNameRVO();
        
        try {
            @SuppressWarnings("unchecked")
            RestResponse<CustomerNickNameRVO> restResponse = ((ResponseEntity<RestResponse<CustomerNickNameRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/getCustomerNickName", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), CustomerNickNameRVO.class);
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
        return rvo;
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
   
   /**
    * 인사이더 마케팅 2차 개발KSHOPSR-13100 고객 멤버십 등급 데이터 추가 연동
    * @param svo
    * @return
    */
   @Override
   public CustomerRVO searchFrcCstLevel(CustomerSVO svo) throws RestException {
       CustomerRVO rvo = new CustomerRVO();
       List<CustomerRVO> list = null;

       try {

           RestResponse<List<CustomerRVO>> restResponse = ((ResponseEntity<RestResponse<List<CustomerRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/searchFrcCstLevel/", svo, RestResponse.class, restUtil.getHeader())).getBody();

           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               list = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CustomerRVO>>(){});
               
               for(int i=0; i<list.size(); i++) {
                   if(list.get(i).getNxtYymmYn().equalsIgnoreCase("Y")){ // 익월 등급만 
                       rvo.setFrcStdYymm(list.get(i).getFrcStdYymm());
                       rvo.setFrcCustLevelTpCd(list.get(i).getFrcCustLevelTpCd());
                       rvo.setFrcDdlBgnYymm(list.get(i).getFrcDdlBgnYymm());
                       rvo.setFrcDdlClYymm(list.get(i).getFrcDdlClYymm());
                       rvo.setNordAmt(list.get(i).getNordAmt());
                       rvo.setNordQty( list.get(i).getNordQty() < 0 ? 0 : list.get(i).getNordQty() );
                       rvo.setNxtYymmYn(list.get(i).getNxtYymmYn());
                       
                       if(rvo.getNordAmt() != null && rvo.getNordAmt().compareTo(new BigDecimal(0)) == -1 ) { // 음수가 나오면. 0으로 처리
                           rvo.setNordAmt(new BigDecimal(0));
                       }
                   }                                
               }
               LOG.info(">>>>> FrcStdYymm({}) FrcCustLevelTpCd({}) tFrcDdlBgnYymm({}) FrcDdlClYymm({}) NordAmt({}) NordQty({}) NxtYymmYn({})", 
               rvo.getFrcStdYymm(), rvo.getFrcCustLevelTpCd(), rvo.getFrcDdlBgnYymm(), rvo.getFrcDdlClYymm(), rvo.getNordAmt(), rvo.getNordQty(), rvo.getNxtYymmYn() );
               
               String frcCstLvSts = ""; /* 1: 패밀리,  2: 실버, 3: 골드  ex) {최신등급}{예상등급} 형식 13, 22 */
               
               // 세션에 최신등급 정보가 없다면, 조회 함
               if (CommonUtil.nvl(SessionUtil.getCstGdTpCd()).contentEquals("")) {
                   CustomerRVO tmpRvo = null;
                   tmpRvo = productService.searchCstLevel(svo);
                   SessionUtil.setCstGdTpCd(tmpRvo.getCustLevelTpCd());
               }
               
               /* 
                * 조회 된 예상 순주문 금액(건수)를 이용해서 예상 고객 등급 코드와 이름을 설정
               * 골드(최근 6개월 2회 * 10만원 이상) , 실버(최근 6개월 1회 * 5만원 이상) , 패밀리 (최근 6개월 5만원미만 & 구매이력 X)
               * BigDecimal 비교 - 같을경우 0 , 피 비교대상이 클경우 -1, 작을경우 1
               */
               if( rvo.getNordQty() > 1 &&  rvo.getNordAmt().compareTo(new BigDecimal(100000))  >=  0 ) {
                   rvo.setFrcCustLevelTpCd("111");
                   rvo.setFrcCustLevelTpNm("GOLD");
               }else if(rvo.getNordQty() > 0 &&  rvo.getNordAmt().compareTo(new BigDecimal(50000))  >=  0) {
                   rvo.setFrcCustLevelTpCd("121");
                   rvo.setFrcCustLevelTpNm("SILVER");
               }else {
                   rvo.setFrcCustLevelTpCd("131");
                   rvo.setFrcCustLevelTpNm("FAMILY");
               }
               
               // 예상 등급 판별에 따른 msg  : 세션에 들어있는 최신등급을 사용(당월등급X)
               frcCstLvSts = CommonUtil.getCstLvSts(SessionUtil.getCstGdTpCd()); // 최신 등급 추가
               frcCstLvSts = frcCstLvSts + CommonUtil.getCstLvSts(rvo.getFrcCustLevelTpCd());
               rvo.setFrcCstLvSts(frcCstLvSts);
               
               LOG.info(">>>>> 예상 등급 판별에 따른 msg : frcCstLvSts({})" , frcCstLvSts);
               
               /* 
                * 예상 등급 달성을 위해서 필요한 주문금액과 주문 건수 만들기
                * 예상 문구 케이스
                *   12 : 실버 달성
                *   11 : 실버 미달성  (n건, n원)
                *   13/23/33 : 골드달성(현 등급과 상관없이 예상 등급이 3) 
                *   21/22/31/32 : 골드 미달성 (n건, n원)
                *   BigDecimal 비교 - 같을경우 0 , 피 비교대상이 클경우 -1, 작을경우 1
              */
               
               switch(frcCstLvSts) {
               
               case "11": // 실버 미달성 (최근 6개월 1회 * 5만원 이상)  (n건, n원)
                   if(rvo.getNordQty() < 1) {
                       rvo.setFrcReqNordQty(1);
                   }
                   if(rvo.getNordAmt().compareTo(new BigDecimal(50000)) == -1) {
                       rvo.setFrcReqNordAmt( new BigDecimal(50000).subtract(rvo.getNordAmt())) ;
                   }
                   break;
                   
               case "12": // 실버 달성
                   break;
                   
               case "13": case "23": case "33": // 골드달성
                   break;
                   
               case "21": case "22": case "31": case "32": // 골드 미달성 (최근 6개월 2회 * 10만원 이상)   (n건, n원)
                   if(rvo.getNordQty() < 2) {
                       rvo.setFrcReqNordQty(2-rvo.getNordQty());
                   }
                   if(rvo.getNordAmt().compareTo(new BigDecimal(100000)) == -1) {
                       rvo.setFrcReqNordAmt( new BigDecimal(100000).subtract(rvo.getNordAmt())) ;
                   }
                   break;
                   
                   default:
                       LOG.info(">>>>> 예상 등급 판별에 따른 msg : none");
               }
               
               LOG.info(">>>>> 예상 등급 달성에 필요 FrcReqNordAmt({})  FrcReqNordQty({})" ,  rvo.getFrcReqNordAmt(), rvo.getFrcReqNordQty() );
               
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
       return rvo;
   }
}
