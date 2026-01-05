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

import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_001;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_002;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_003;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_008;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_010;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_011;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_CLSF_CD_012;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_008;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_019;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_028;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_029;
import static com.kth.nkshop.emc.common.util.CodeConstants.CRN_ITM_EXPO_CLSF_CD_030;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.dsp.web.config.XRedisConfig.*;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.kth.nkshop.emc.datacache.web.cst.RecentProductMgmt;
import com.kth.nkshop.emc.dsp.web.service.RecentProductService;
import com.kth.nkshop.emtc.domain.common.DisplayTopDrawRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.FooterRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.CustomException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RecommendRestUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.datacache.web.dsp.BroadcastMgmt;
import com.kth.nkshop.emc.datacache.web.dsp.ProductMgmt;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emtc.domain.common.DaisyRecommendationResponse;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendationCtgrRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DaisyRecommendationRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupAllRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO;
import com.kth.nkshop.emtc.domain.dsp.display.MainBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.display.TimeDealRVO;
import com.kth.nkshop.emtc.domain.dsp.display.WishAndBasketProductRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecentProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SummaryRedisRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerBrandRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSpecialPlanRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import org.springframework.web.client.ResourceAccessException;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2018. 12. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 24.    JoHyunChul        최초작성
 *      </pre>
 */

@Service("DspDisplayServiceImpl")
@Slf4j
public class DisplayServiceImpl implements DisplayService {
    private static final Logger LOG = LoggerFactory.getLogger(DisplayServiceImpl.class);
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
	private MessageSource messageSource;    
    @Autowired
    private RestUtil restUtil;
    @Autowired
    private RecommendRestUtil recommendRestUtil; // 추천구좌용 타임아웃이 세팅된 RestUtil
    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;
    
    /* Daisy 상품 추천 호출 URL */
    @Value("${emtc.daisy.recommend.url}")
    private String daisyApiUrl;

	/* Api 호출 URL */
	@Value("${api.custord.url}")
	private String ordApiUrl;
    
    @Value("${redisdb.use.dsp}")
    private boolean isRedisDBUse;
    
    @Value("${redisdb.use.afterLogin}")
    private boolean isRedisDBUseAfterLogin;
    
    private String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
    
    @Autowired
    private ProductMgmt prodMgmt;

    @Autowired
    private DspData dspData;

	@Autowired
	private RecentProductService recentProductService;
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayCategoryWithChild(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public DisplayCategoryRVO getDisplayCategoryWithChild(DisplayCategorySVO svo) {
        DisplayCategoryRVO category = new DisplayCategoryRVO();
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(dspApiUrl).append("/display/getDpCtgrWithChild");
            RestResponse<DisplayCategoryRVO> restResponse = (RestResponse<DisplayCategoryRVO>) restUtil.sendPOSTRestFul(sb.toString(), svo, RestResponse.class, restUtil.getHeader()).getBody();
            category = objectMapper.convertValue(restResponse.getData(), DisplayCategoryRVO.class);
        } catch(RestException e) {
            LOG.debug(e.getMessage());
            return category;
        }
        
        return category;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getChildDisplayCategory(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCategoryRVO> getChildDisplayCategory(DisplayCategorySVO svo) {
        List<DisplayCategoryRVO> categoryList = new ArrayList<>();
        
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(dspApiUrl).append("/display/getChildDpCtgr");
            RestResponse<List<DisplayCategoryRVO>> restResponse = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(sb.toString(), svo, RestResponse.class, restUtil.getHeader()).getBody();
            categoryList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<DisplayCategoryRVO>>() {});
        } catch(RestException e) {
            LOG.debug(e.getMessage());
            return categoryList;
        }
        
        return categoryList;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getCategoryTemplate(DisplayTemplateSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public DisplayTemplateRVO getCategoryTemplate(DisplayTemplateSVO templateSvo) {
        DisplayTemplateRVO templateRvo = null;//new DisplayTemplateRVO();

        // DspData 적용
		LOG.debug("카테고리-템플릿 데이터 요청 - " + templateSvo);

		try {
            templateRvo = dspData.getCategoryTemplate(templateSvo);
        } catch (Exception e) {
            LOG.warn("카테고리 템플릿 데이터 요청 중 오류", e);
            return templateRvo;
        }

        if(templateRvo != null) {
	        for(DisplayCornerRVO corner : templateRvo.getDisplayCornerList()) {
	        	LOG.info("getDpCrnNm===========> "+corner.getDpCrnNm());
	        	LOG.info("dpCrnRelmId===========> "+corner.getDpCrnRelmId());
	            for(DisplayCornerTargetRVO item : corner.getDisplayCornerTargetList()) {
	            	long dpCnt = item.getItmDpCunt();
	            	if(item != null && item.getCrnItmClsfCd() != null) {
	            		String crnItmClsfCd = item.getCrnItmExpoClsfCd();
		            	switch (item.getCrnItmClsfCd()) {
						case CRN_ITM_CLSF_CD_001: // 상품
							if(item.getProducts() != null) {
								item.setProducts(DisplayCommonPresentation.displayPrdListMediaCheck(templateSvo.getExpoMdaTpCd(), item.getProducts()));
								// 021, 022, 024, 025 (설명형, 테마형) 에 대해서 이미지 체크가 필요한가?
								//직사각형이미지
								if(crnItmClsfCd.equals(CRN_ITM_EXPO_CLSF_CD_005) || crnItmClsfCd.equals(CRN_ITM_EXPO_CLSF_CD_008) || crnItmClsfCd.equals(CRN_ITM_EXPO_CLSF_CD_019)) {
									item.setProducts(DisplayCommonPresentation.displayPrdListRectImgCheck(item.getProducts(), dpCnt));
								}else {
									item.setProducts(DisplayCommonPresentation.dpCntCheck(item, dpCnt));
								}
								
								// 구좌4_테마형(홈) 상품 뱃지노출 조건 설정
								if(crnItmClsfCd.equals(CRN_ITM_EXPO_CLSF_CD_030)) {
									int dpBadgeCnt = 1; // 구좌4_테마형(홈) 은 뱃지노출 최대1개
									item.setProducts(DisplayCommonPresentation.dpBadgeCheck(item, dpBadgeCnt));
								}
								// 구좌5_대형일반(홈) 상품 뱃지노출 조건 설정
								if(crnItmClsfCd.equals(CRN_ITM_EXPO_CLSF_CD_005)) {
									int dpBadgeCnt = 5; // 구좌5_대형일반(홈) 은 뱃지노출 최대5개
									item.setProducts(DisplayCommonPresentation.dpBadgeCheck(item, dpBadgeCnt));
								}
								
			            	}
							
							
							break;
						case CRN_ITM_CLSF_CD_002: // 기획전
							if(item.getSpecialPlans() != null) {
			            		for(SpecialplanListWithProductRVO ele: item.getSpecialPlans()) {
			            			ele.setBnrMainTpcNm(StringUtil.unEscapeString(ele.getBnrMainTpcNm()));
			            			ele.setBnrSubTpcNm(StringUtil.unEscapeString(ele.getBnrSubTpcNm()));
			            			if(ele.getProductList() != null && ele.getProductList().size() > 0) {
			            				ele.setProductList(DisplayCommonPresentation.displayPrdListMediaCheck(templateSvo.getExpoMdaTpCd(), ele.getProductList()));
			            			}
			            		}
			            	}
							break;
						case CRN_ITM_CLSF_CD_005: // HTML
							if(item.getContents() != null) {
			            		for(DisplayCornerContentRVO ele : item.getContents()) {
		                			ele.setEcCtntHtmlCnn(StringUtil.unEscapeString(ele.getEcCtntHtmlCnn()));
		                			ele.setMcCtntHtmlCnn(StringUtil.unEscapeString(ele.getMcCtntHtmlCnn()));
		                    	}
			            	}
							break;
						case CRN_ITM_CLSF_CD_003: // 이미지배너
						case CRN_ITM_CLSF_CD_004: // 텍스트배너
							if(item.getContents() != null) {
			            		for(DisplayCornerContentRVO ele : item.getContents()) {
		                			ele.setEcLnkUrlAddr(StringUtil.unEscapeString(ele.getEcLnkUrlAddr()));
		                			ele.setMcLnkUrlAddr(StringUtil.unEscapeString(ele.getMcLnkUrlAddr()));
		                			ele.setCtntTpcNm(StringUtil.unEscapeString(ele.getCtntTpcNm()));
		                    	}
			            	}
							break;
						case CRN_ITM_CLSF_CD_006: // 베스트
							if(item.getProducts() != null && !templateSvo.getExpoMdaTpCd().equals(EXPO_MDA_TP_CD_004)) {
								item.setProducts(DisplayCommonPresentation.displayPrdListMediaCheck(templateSvo.getExpoMdaTpCd(), item.getProducts()));
//								item.setProducts(DisplayCommonPresentation.displayPrdListRectImgCheck(item.getProducts()));
								item.setProducts(DisplayCommonPresentation.dpCntCheck(item, dpCnt));
							}else {
								item.setProducts(DisplayCommonPresentation.dpCntCheck(item, dpCnt));
							}
							break;
						case CRN_ITM_CLSF_CD_008: // 테마
							//TODO 아이템 및 컨텐츠 검증 해야 할수도 있음.
							break;
						case CRN_ITM_CLSF_CD_010: // TV 쇼핑
							//TODO 아이템 및 컨텐츠 검증 해야 할수도 있음.
							break;
						case CRN_ITM_CLSF_CD_011: // 추천
						    // DspData 에서 처리하는 것은 break
							// KSHOPSR-15687 Daisy API 연동 제거 요청
							break;
						case CRN_ITM_CLSF_CD_012:
                            // DspData 에서 처리하는 것은 break
                            if (StringUtils.equals(item.getCrnItmClsfCd(), CRN_ITM_CLSF_CD_012)) {
                                break;
                            }
							// 재고여부 실시간 체크
							if(item.getTimeDeal() != null) {
								TimeDealRVO timeDealRvo = item.getTimeDeal();
								if(timeDealRvo.getProductList() != null) {
									//timeDealRvo.setProductList(DisplayCommonPresentation.dpPrdListStockCheck(timeDealRvo.getProductList()));
									
									List<ProductSummaryRVO> tempList = new ArrayList<ProductSummaryRVO>();
									for(ProductSummaryRVO product : timeDealRvo.getProductList()) {

									    // 디폴트 재고 있음
										Integer stockQty = dspData.getProductOrdPssQty(product.getDpPrdId(), 1);
										
										LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_CD_012 / 재고 확인  prdId : "+product.getDpPrdId()+ " stockQty : "+stockQty );
										
										if(stockQty > 0) {
											LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_CD_012 / "+product.getDpPrdId()+ " 재고 있음" );
											product.setStockQty(BigDecimal.ONE);
										}else {
											LOG.debug("[getCategoryTemplate] CRN_ITM_CLSF_CD_012 / "+product.getDpPrdId()+ " 재고 있음" );
											product.setStockQty(BigDecimal.ZERO);
										}
										
										tempList.add(product);
									}
									
									if(tempList != null) {
										// 뱃지 갯수 제한
										item.setProducts(tempList);
				                        int dpBadgeCnt = 3;
				                        tempList = DisplayCommonPresentation.dpBadgeCheck(item, dpBadgeCnt);
			                		}
									
									timeDealRvo.setProductList(tempList);
									item.setTimeDeal(timeDealRvo);
								}
							}
							break;
						default:
							break;
						}
	            	}
	            }
	        }
        }
        return templateRvo;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public DisplayTemplateRVO getCategoryTemplateMysql(DisplayTemplateSVO templateSvo) {
        DisplayTemplateRVO templateRvo = null;//new DisplayTemplateRVO();
        

		LOG.debug("call display API (getCategoryTemplate)");
		try {
	        StringBuilder sb = new StringBuilder();
	        sb.append(dspApiUrl).append("/display/getCategoryTemplate");
	        RestResponse<DisplayTemplateRVO> restResponse = (RestResponse<DisplayTemplateRVO>) restUtil.sendPOSTRestFul(sb.toString(), templateSvo, RestResponse.class, restUtil.getHeader()).getBody();
	        templateRvo = objectMapper.convertValue(restResponse.getData(), DisplayTemplateRVO.class);
	    } catch(RestException e) {
	        LOG.debug(e.getMessage());
	        return templateRvo;
	    }
        
        return templateRvo;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCategoryRVO> getSpdpCategoryMysql(DisplayCategorySVO displayCategorySVO) throws CustomException {
    	List<DisplayCategoryRVO> DisplayCategoryRVOList = null;//new ArrayList<DisplayCategoryRVO>();
    	
    	if(DisplayCategoryRVOList == null || DisplayCategoryRVOList.size() == 0) {
	        try {
	            RestResponse<List<DisplayCategoryRVO>> response = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getCategoryRelatedContent", displayCategorySVO, RestResponse.class, restUtil.getHeader()).getBody();
	            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
	            	DisplayCategoryRVOList = objectMapper.convertValue(response.getData(), new TypeReference<List<DisplayCategoryRVO>>() {});
	            }
	        } catch(RestException e) {
                LOG.warn(e.getMessage(), e);
	        }
    	}
        return DisplayCategoryRVOList;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getCategoryCorner(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public DisplayCornerRVO getCategoryCorner(DisplayCornerSVO cornerSvo) {
        DisplayCornerRVO cornerRvo = new DisplayCornerRVO();
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(dspApiUrl).append("/display/getCategoryCorner");
            RestResponse<DisplayCornerRVO> restResponse = (RestResponse<DisplayCornerRVO>) restUtil.sendPOSTRestFul(sb.toString(), cornerSvo, RestResponse.class, restUtil.getHeader()).getBody();
            cornerRvo = objectMapper.convertValue(restResponse.getData(), DisplayCornerRVO.class);
        } catch(RestException e) {
            LOG.debug(e.getMessage());
            return cornerRvo;
        }
        return cornerRvo;
    }
    
    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayTemplate(com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<DisplayTemplateRVO> getDisplayTemplate(DisplayTemplateSVO svo) throws ViewException  {
        RestResponse<DisplayTemplateRVO> response = null;
        
        try {
            response = (RestResponse<DisplayTemplateRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDpTmpl", svo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }

    /** 
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayCorner(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO)
    */
    @SuppressWarnings("unchecked")
    @Override
    public DisplayCornerRVO getDisplayCorner(DisplayCornerSVO svo) throws RestException  {
        DisplayCornerRVO rvo = new DisplayCornerRVO();
        
        try {
            rvo
                = ((ResponseEntity<DisplayCornerRVO>)restUtil.sendPOSTRestFul(dspApiUrl+"/display/getDpCrn", svo, DisplayCornerRVO.class, restUtil.getHeader())).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return rvo;
    }

    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 5. 30.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<DisplayCornerRVO> getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo) {
    	RestResponse<DisplayCornerRVO> resp = null;
		try {
			resp = (RestResponse<DisplayCornerRVO>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/display/getDisplayCornerContentListWIthoutTemplate", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return resp;
	}
    
    /**
     * {@inheritDoc}
     *
     * @author removealot
     * @since 2019. 5. 30.
     * @param svo
     * @return
     * @throws RestException
     */
    @SuppressWarnings("unchecked")
    @Override
	public RestResponse<List<DisplayCornerContentRVO>> getDisplayCornerContentList(DisplayCornerContentSVO svo) throws RestException {
    	RestResponse<List<DisplayCornerContentRVO>> resp = null;
		try {
			resp = (RestResponse<List<DisplayCornerContentRVO>>) restUtil
					.sendPOSTRestFul(dspApiUrl + "/display/getDpCtnt", svo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return resp;
	}

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayCornerSpecialPlanList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCornerSpecialPlanRVO> getDisplayCornerSpecialPlanList(DisplayCornerContentSVO svo) {
        List<DisplayCornerSpecialPlanRVO> rvoList = new ArrayList<DisplayCornerSpecialPlanRVO>();
        
        try {
            rvoList
                = ((ResponseEntity<List<DisplayCornerSpecialPlanRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/display/getDpSpdp", svo, ArrayList.class, restUtil.getHeader())).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return rvoList;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDIsplayCornerBrandList(com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCornerBrandRVO> getDIsplayCornerBrandList(DisplayCornerContentSVO svo) {
        List<DisplayCornerBrandRVO> rvoList = new ArrayList<DisplayCornerBrandRVO>();
        
        try {
            rvoList
                = ((ResponseEntity<List<DisplayCornerBrandRVO>>)restUtil.sendPOSTRestFul(dspApiUrl+"/display/getDpBrnd", svo, ArrayList.class, restUtil.getHeader())).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return rvoList;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayCategoryProductList(DisplayCategoryProductSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public PagingVO<ProductSummaryRVO> getDisplayCategoryProductList(DisplayCategoryProductSVO svo) {
        PagingVO<ProductSummaryRVO> pageRvo = null;
        
        try {
            RestResponse<PagingVO<ProductSummaryRVO>> response = (RestResponse<PagingVO<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDpCtgrPrd", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<ProductSummaryRVO>>() {});
            }
        } catch(RestException e) {
            LOG.debug(e.getMessage());
            return pageRvo;
        }
        return pageRvo;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayCategoryProductList(com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public PagingVO<ProductSummaryRVO> getDisplayCategoryTvProductList(DisplayCategoryProductSVO svo) {
        PagingVO<ProductSummaryRVO> pageRvo = null;
        
        try {
            RestResponse<PagingVO<ProductSummaryRVO>> response = (RestResponse<PagingVO<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDpCtgrTvPrd", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
                objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                pageRvo = objectMapper.convertValue(response.getData(), new TypeReference<PagingVO<ProductSummaryRVO>>() {});
            }
        } catch(RestException e) {
            LOG.debug(e.getMessage());
            return pageRvo;
        }
        return pageRvo;
    }

    @Override
    public List<DisplayCategoryRVO> getNotDisplayCategoryList(DisplayCategorySVO categorySvo) throws RestException{

        // DspData 적용
        List<DisplayCategoryRVO> displayCategoryRVOList = dspData.getGnbMenuList(categorySvo);
        if(displayCategoryRVOList != null && displayCategoryRVOList.size() > 0) {
            for(DisplayCategoryRVO ele : displayCategoryRVOList) {
                ele.setCtgrNm(StringUtil.unEscapeString(ele.getCtgrNm()));
                ele.setLnkUrlAddr(StringUtil.unEscapeString(ele.getLnkUrlAddr()));
            }
        }
        return displayCategoryRVOList;
    }

	@Override
	public FooterRVO getFooterInfo() {
		try {
			return dspData.getFooterInfo();
		} catch (Exception e) {
			log.error("대표자, 개인정보관리책임자 조회 오류", e);
			return new FooterRVO();
		}
	}

    @SuppressWarnings("unchecked")
	@Override
	public RestResponse<ShortUrlRVO> getShortUrl(ShortUrlSVO svo) {
        RestResponse<ShortUrlRVO> response = null;
        try {
            response = (RestResponse<ShortUrlRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/getShortUrl", svo, RestResponse.class, restUtil.getHeader())
                    .getBody();
        } catch (Exception e) {
            return null;
        }
        return response;
    }
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
     */
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_MISC
			, condition    = CACHE_ON_CONDITION
			, cacheNames   = KEY_MISC_DISPLAY_POPUP
			, key          = "{ #popupSvo.expoMdaTpCds, #popupSvo.allCoId, #popupSvo.displayDate }")
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<DisplayPopupAllRVO>> getDisplayPopupList(DisplayPopupSVO popupSvo) {
        RestResponse<List<DisplayPopupAllRVO>> response = null;
        try {
            response = (RestResponse<List<DisplayPopupAllRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDisplayPopupList", popupSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getCombineDisplayPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
     */
	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_MISC
			, condition    = CACHE_ON_CONDITION
			, cacheNames   = KEY_B2C_MISC_COMBINE_DISPLAY_POPUP
			, key          = "{ #popupSvo.expoMdaTpCds, #popupSvo.cstGdTpCd, #popupSvo.emYn, #popupSvo.ktmYn, #popupSvo.paybookYn, #popupSvo.allCoId, #popupSvo.displayDate }")
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<DisplayPopupAllRVO>> getCombineDisplayPopupList(DisplayPopupSVO popupSvo) {
        RestResponse<List<DisplayPopupAllRVO>> response = null;
        try {
            response = (RestResponse<List<DisplayPopupAllRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getCombineDisplayPopupList", popupSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }
	/** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.dsp.web.service.DisplayService#getDisplayPreviewPopupList(com.kth.nkshop.emtc.domain.dsp.display.DisplayPopupSVO)
     */
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<DisplayPopupAllRVO> getDisplayPreviewPopupList(DisplayPopupSVO popupSvo) {
        RestResponse<DisplayPopupAllRVO> response = null;
        try {
            response = (RestResponse<DisplayPopupAllRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDisplayPreviewPopupList", popupSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<List<DisplayCornerContentRVO>> getCornerItemContent(DisplayCornerContentSVO contentsSvo) {
    	RestResponse<List<DisplayCornerContentRVO>> response = null;
        try {
            response = (RestResponse<List<DisplayCornerContentRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getCornerItemContent", contentsSvo, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<DisplayCategoryRVO> getCategoryRelatedContent(DisplayCategorySVO displayCategorySVO) {
    	List<DisplayCategoryRVO> DisplayCategoryRVOList = null;//new ArrayList<DisplayCategoryRVO>();
    	
        try {
            RestResponse<List<DisplayCategoryRVO>> response = (RestResponse<List<DisplayCategoryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getCategoryRelatedContent", displayCategorySVO, RestResponse.class, restUtil.getHeader()).getBody();
            if(HttpStatus.OK.toString().equals(response.getResultCode())) {
            	DisplayCategoryRVOList = objectMapper.convertValue(response.getData(), new TypeReference<List<DisplayCategoryRVO>>() {});
            }
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
    	
        return DisplayCategoryRVOList;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public List<ProductSummaryRVO> getDealprdByCategory(DisplayCategoryProductSVO categorySvo) {
    	List<ProductSummaryRVO> productList = new ArrayList<ProductSummaryRVO>();
        try {
        	RestResponse<List<ProductSummaryRVO>> response = (RestResponse<List<ProductSummaryRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getDealprdByCategory", categorySvo, RestResponse.class, restUtil.getHeader()).getBody();
        	if(HttpStatus.OK.toString().equals(response.getResultCode())) {
        		productList = objectMapper.convertValue(response.getData(), new TypeReference<List<ProductSummaryRVO>>() {});
            }
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return productList;
    }

	@Cacheable(cacheManager = XREDIS_CACHE_MANAGER_MISC
			, condition    = CACHE_ON_CONDITION
			, cacheNames   = KEY_MISC_MAIN_BANNER
			, key          = "{ 'BASE'}")
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<MainBannerRVO> getMainBanner() {
        RestResponse<MainBannerRVO> response = null;
        try {
            response = (RestResponse<MainBannerRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getMainBanner", null, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
        	log.error("메인 배너 요청 중 오류", e);
        }
        return response;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public RestResponse<DisplayCategoryRVO> getCategoryByName(DisplayCategorySVO displayCategorySVO) {
        RestResponse<DisplayCategoryRVO> response = null;
        try {
            response = (RestResponse<DisplayCategoryRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getCategoryByName", displayCategorySVO, RestResponse.class, restUtil.getHeader()).getBody();
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        return response;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getAgreePopExpireDay() throws RestException {
        RestResponse<DisplayCategoryRVO> response = null;
        
        String agreePopExpireDay = "";
        try {
            response = (RestResponse<DisplayCategoryRVO>) restUtil.sendPOSTRestFul(dspApiUrl + "/display/getAgreePopExpireDay", null, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
                agreePopExpireDay = objectMapper.convertValue(response.getData(), new TypeReference<String>() {});
            }
        } catch(RestException e) {
            LOG.warn(e.getMessage(), e);
        }
        
        if(StringUtils.isEmpty(agreePopExpireDay)) {
            return "7";
        }
        
        return agreePopExpireDay;
    }

	/**
	 * 알파기 프로모션 URL
	 *
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@Cacheable(value="dataCache:display:event:alphagi", cacheManager="redisDataCacheManager")
	public String getAlphagiUrl() {
		String alphagiUrl = null;

		try {
			CommCodeVO commCodeVO = new CommCodeVO();
			commCodeVO.setCodeGrpId("EMC_EVENT_URL");

			RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", commCodeVO, RestResponse.class, restUtil.getHeader())).getBody();

			if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {

				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				List<CommCodeVO> codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {});

				if(!codeList.isEmpty()) {
					alphagiUrl = codeList.get(0).getUsrDfnt1Val();
					alphagiUrl = alphagiUrl.replaceAll("&amp;", "&");
				}

				LOG.info("알파기 프로모션 URL: {}", alphagiUrl);
			}

		} catch (Exception e) {
			LOG.error("알파기 프로모션 조회 중 오류 발생", e);
		}

		return !"".equals(alphagiUrl) ? alphagiUrl : null;
	}

    /**
     * 모바일라이브 툴팁 메시지 조회
     */
	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="getMlTooltip", key="'getMlTooltip'", cacheManager="ehcacheManager")
	public List<String> getMlTooltip() {
		
		List<String> tooltipList = new ArrayList<String>();
    	
    	try {
    		
    		CommCodeVO commCodeVO = new CommCodeVO();
            commCodeVO.setCodeGrpId("EMC_ML_TOOLTIP");
    		
            RestResponse<List<CommCodeVO>> restResponse = ((ResponseEntity<RestResponse<List<CommCodeVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getBOCode", commCodeVO, RestResponse.class, restUtil.getHeader())).getBody();
             
    		if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	 
    			objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                List<CommCodeVO> codeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<CommCodeVO>>() {});
                
                if(!codeList.isEmpty()) {
                	
                	for (CommCodeVO codeVO : codeList) {
                		
                		addMlTooltip(codeVO.getUsrDfnt1Val(), tooltipList);
                		addMlTooltip(codeVO.getUsrDfnt2Val(), tooltipList);
                		addMlTooltip(codeVO.getUsrDfnt3Val(), tooltipList);
                		addMlTooltip(codeVO.getUsrDfnt4Val(), tooltipList);
                		
					}
                	
                	LOG.info("모바일라이브 툴팁 메시지 {}", tooltipList);
                	
                }
                
            }
    		
		} catch (Exception e) {
			LOG.error("모바일라이브 툴팁 메시지 조회 오류 발생", e);
		}
    	
    	return tooltipList;
    	
	}
	
	/**
	 * 모바일라이브 툴팁 메시지 add
	 * 
	 * @param msg
	 * @param tooltipList
	 */
	private void addMlTooltip(String msg, List<String> tooltipList) {
		
		try {
			
			if (StringUtils.isNotEmpty(msg)) {
				
				msg = msg.replaceAll("&amp;", "&")
						.replaceAll("&lt;", "<")
				        .replaceAll("&gt;", ">")
				        .replaceAll("&quot;", "\"")
				        .replaceAll("&#39;", "\'");

				tooltipList.add(msg.trim());
				
			}
			
		} catch (Exception e) {
			LOG.error("모바일라이브 툴팁 메시지 치환 중 오류 발생", e);
		}
	    
	}

	@SuppressWarnings("unchecked")
	@Override
	@Cacheable(value="getTopDrawInfo", key="'getTopDrawInfo'", cacheManager="ehcacheManager")
	public DisplayTopDrawRVO getTopDrawInfo() {

		DisplayTopDrawRVO rvo = null;

		try {

			RestResponse<DisplayTopDrawRVO> restResponse = ((ResponseEntity<RestResponse<DisplayTopDrawRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/code/getTopDrawInfo", null, RestResponse.class, restUtil.getHeader())).getBody();

			if(HttpStatus.OK.toString().equals(restResponse.getResultCode())) {

				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<DisplayTopDrawRVO>() {});

			}

		} catch (Exception e) {
			LOG.error("헤더 GNB 색상 정보 조회", e);
		}

		return rvo;

	}

}