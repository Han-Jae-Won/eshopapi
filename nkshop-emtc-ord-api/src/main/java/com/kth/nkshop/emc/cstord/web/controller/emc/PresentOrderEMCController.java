package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.DeliveryFeeService;
import com.kth.nkshop.emc.cstord.web.service.PresentOrderService;
import com.kth.nkshop.emc.cstord.web.service.impl.PromotionServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.*;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoSVO;
import com.kth.nkshop.emtc.domain.ord.present.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

@RestController("PresentOrderEMCController")
@RequestMapping(value = "/web/emc/present")
@Api(value = "/web/emc/present", description = "선물하기")
public class PresentOrderEMCController extends CustOrdDefaultEMCController {

	/* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(PresentOrderEMCController.class);
    
    @Autowired
    private StaticUrlManager staticUrlManager;
    
    @Autowired
    private PresentOrderService presentOrderService;
    
    @Autowired
    private DeliveryFeeService deliveryFeeService;
    
    @Autowired
    private PromotionServiceImpl promotionService;
    
    @Autowired
    private Aes256Cipher aes256Cipher;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${img.root.path[0]}")
    private String imageHost;
    
    @Value("${img.root.asis.domain}")
    private String asisImageHost;

	@Value("${gift.accept.mc.categoryid}")
	private String giftAcceptCtgrCdId;

    @ApiOperation(value = "선물조회", notes = "선물을 조회합니다.")
    @RequestMapping(value = "/main")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
    public RestResponse<?> getPresentOrderInfo(HttpServletRequest request, HttpServletResponse response) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());

    	// 선물조회 
    	PresentOrderInfoRVO ordRvo = null;
    	
    	try {
			// 카카오 PC 버전 사용 시 예외 처리
			String isPC = StringUtils.defaultString(request.getParameter("isPC"));
			if(StringUtils.isNotEmpty(isPC)) {
				mv.setViewName("error/800_ec");
				return new RestResponse<>(mv, "200", "success");
			}
			
    		String encryptOrdId = StringUtils.defaultString(request.getParameter("gf"));
    		String ordId = aes256Cipher.decrypt(encryptOrdId);
    		
    		LOG.info("ordId>>>>:{}", ordId);
    		
    		if (StringUtil.isEmpty(ordId)) {
    			// 에러페이지로 이동 
    			LOG.error("선물 주문 조회 오류 : ordId null");
    			throw new ViewException("선물 주문번호가 존재하지 않습니다.");
    		}
    		
    		PresentOrderSVO svo = new PresentOrderSVO();
    		svo.setOrdId(ordId);
    		
			ordRvo = presentOrderService.getPresentOrderInfo(svo);
			LOG.info(ordRvo.toString());

			// 점유 인증 추가
			String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
			// 선물받은 수신자 번호랑 점유인증 전화번호 같은지 체크
			if("Y".equals(smsAuthCheckYn) && ordRvo.getCngMblTelno().equals(SessionUtil.getSmsAuthPhone())){
				mv.addObject("smsAuthCheckYn", smsAuthCheckYn);
			}else{
				mv.addObject("smsAuthCheckYn", "N");
				return new RestResponse<>(mv, "200", "success");
			}
			
			
			if (StringUtil.isEmpty(ordRvo)) {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR,"선물주문정보가 존재하지 않습니다.");
			}
			
			// 선물 수락전 옵션 변경 버튼 노출/미노출 처리(전시api호출)
			if (CodeConstants.PRESENT_ORD_STS_CD_10.equals(ordRvo.getPresentStsCd())) { //수락전
				List<PresentPrdListRVO> giftList = null;
				List<PresentPrdListRVO> addComponentList = null;
				
				ProductSVO prdSVO = new ProductSVO();
				prdSVO.setClientMediaType(CodeConstants.EXPO_MDA_TP_CD_005);
				prdSVO.setOrdId(ordId);
				
				List<ProductWithRelevantInfoRVO> dspRvo = presentOrderService.getPresentPrdStatus(prdSVO);
				
				for (PresentPrdListRVO prdRVO : ordRvo.getPrdList()) {
					giftList = new ArrayList<PresentPrdListRVO>();
					addComponentList = new ArrayList<PresentPrdListRVO>();
					
					// 사은품과 추가구성품 분리 
					for (PresentPrdListRVO giftRVO : prdRVO.getGiftPrdList()) {
						if (CodeConstants.PRD_CLSF_CD_30.equals(giftRVO.getPrdClsfCd())) {
							addComponentList.add(giftRVO);
						} else if (CodeConstants.PRD_CLSF_CD_10.equals(giftRVO.getPrdClsfCd())) {
							giftList.add(giftRVO);
						}
					}
					
					prdRVO.setGiftPrdList(giftList);
					prdRVO.setAddComponentList(addComponentList);
					
					// 선물주문한 상품의 판매상태값 셋팅 
					for(Iterator<ProductWithRelevantInfoRVO> it = dspRvo.iterator(); it.hasNext();) {
						ProductWithRelevantInfoRVO prd = it.next();
						
						
						String prdId = prd.getPrdId();
	                     
	                    if (prdId.equals(prdRVO.getPrdId())) {
	                    	prdRVO.setSellable(prd.isSellable());
	 						prdRVO.setSaleStatus(prd.getSaleStatus());
	 						
	                        it.remove();
	                        break;
	                    }
	                 }
				}
			}
			
			// view에 내려줄때 ordId값은 암호화된상태로 전달 
	    	ordRvo.setOrdId(encryptOrdId);
	    	// 화면에 보여줄 주문Id
	    	ordRvo.setShowOrdId(ordId);
	    	
		} catch (RestException e) {
			// 에러페이지로 이동 
			LOG.error("선물주문조회 오류 : {}", e);
			throw new ViewException("선물 주문 정보 조회시 오류가 발생하였습니다.");
		}
    	
    	mv.addObject("orderInfo", ordRvo);
    	LOG.info("orderInfo>>>>:{}", ordRvo);

		// 이벤트 팝업 노출 KSHOPSR-4434
		mv.addObject("giftAcceptCtgrCdId", giftAcceptCtgrCdId);
    	
    	// 선물하기 상태값에 따른 view 페이지 분기
    	if (CodeConstants.PRESENT_ORD_STS_CD_10.equals(ordRvo.getPresentStsCd())) { //수락전
    		mv.setViewName("/mc/present/presentMain");
    	} else if (CodeConstants.PRESENT_ORD_STS_CD_20.equals(ordRvo.getPresentStsCd())) { // 선물수락 완료
    		if (ordRvo.isEcouponPrdYN()) {
    			mv.setViewName("/mc/present/presentEcouponAccept");
    		} else {
    			mv.setViewName("/mc/present/presentAccept");
    		}
        } else if (CodeConstants.PRESENT_ORD_STS_CD_90.equals(ordRvo.getPresentStsCd())
                || CodeConstants.PRESENT_ORD_STS_CD_91.equals(ordRvo.getPresentStsCd())
                || CodeConstants.PRESENT_ORD_STS_CD_92.equals(ordRvo.getPresentStsCd())) { // 선물 거절 or 주문자취소 or 자동취소
    		mv.setViewName("/mc/present/presentRefusal");
    	} else {
    		LOG.error("선물주문조회 오류 : 선물 상태값 미존재");
			throw new ViewException("선물 주문 정보 조회시 오류가 발생하였습니다.");
    	}
    	
    	return new RestResponse<>(mv, "200", "success");
    	
    }
    
    /**
     * 상품옵션정보 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "상품옵션정보 조회", notes = "상품옵션정보를 조회합니다.")
    @RequestMapping(value = "/productInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    public RestResponse<?> getProductInfo(PresentSVO presentSVO, HttpServletRequest request, HttpServletResponse response) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
		// 점유 인증 추가
		String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
		if("Y".equals(smsAuthCheckYn)){
			mv.addObject("smsAuthCheckYn", smsAuthCheckYn);
		}else{
			mv.addObject("smsAuthCheckYn", "N");
			return new RestResponse<>(mv, "200", "success");
		}

    	try {
    		String decordId = aes256Cipher.decrypt(presentSVO.getOrdId());

    		ProductSVO svo = new ProductSVO();
    		svo.setPrdId(presentSVO.getPrdId());
    		svo.setCstId(null);
    		svo.setClientMediaType(MC);
    		svo.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
    		svo.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
    		svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
    		svo.setOrderType(CommonConstants.ORDER_TYPE_PRESENT);
    		svo.setPreview(true);
    		
        	ProductWithRelevantInfoRVO productModel = presentOrderService.getProductInfo(svo);
        	
        	if (productModel == null) {
    			throw new ViewException(HttpStatus.BAD_REQUEST, "상품 정보가 없습니다.");
    		} else if (SaleStatus.YOU_SHALL_NOT_PASS.equals(productModel.getSaleStatus())) {
    			throw new ViewException(HttpStatus.BAD_REQUEST, "상품상세 진입불가 상품입니다.");
    		}
        	
        	final String dpPrdId = productModel.getDpPrdId();
    		mv.addObject("prdId", dpPrdId);
    		
    		// 로깅
    		if (!productModel.isSellable()) {
    			LOG.debug("product logging: sellable: {}", false);
    			LOG.debug("product logging: sale status: {}", productModel.getSaleStatus());
    			LOG.debug("product logging: sale status formal description: {}", productModel.getSaleStatus().getDescription());
    			LOG.debug("product logging: sale status actual description: {}", productModel.getSaleStatusDescription());
    		}
    		
    		// TODO 필요한지 확인 
    		// 바로구매바 텍스트 설정
    		if (productModel.getSaleStatus() == null) {
    			productModel.setSaleStatus(SaleStatus.NOT_FOR_SALE);
    		}
    		productModel.setSaleStatusDescription(productModel.getSaleStatus().getDescription());
    		
    		// 상품상세 구매정보  데이터 보정
    		decideManualComments(productModel);
    		LOG.info(">>>>>>>imageHost>>>>>:{}", imageHost);
    		for (ProductImageDetailRVO ele : productModel.getImageList()) {
    			if (ele.getImgPtNm().startsWith("/goods/")) {
    				ele.setHost(asisImageHost);
    			} else {
    				ele.setHost(imageHost);
    			}
    		}
    		for (ProductImageDetailRVO ele : productModel.getThumbnailList()) {
    			if (ele.getImgPtNm().startsWith("/goods/")) {
    				ele.setHost(asisImageHost);
    			} else {
    				ele.setHost(imageHost);
    			}
    		}
    		
    		mv.addObject("productModel", productModel);

    		// 일부 데이터만 JSON으로 변환
    		try {
				String rawJson = generateLimitedRawJson(productModel);
				mv.addObject("rawJson", rawJson);
			} catch (JsonProcessingException e) {
				throw new ViewException("선물 주문 정보 조회시 오류가 발생하였습니다.");
			}
    		
    		// 배송비 정책 조회
    		DeliveryFeeInfoSVO deliveryFeeSvo = new DeliveryFeeInfoSVO();
    		deliveryFeeSvo.setPrdId(presentSVO.getPrdId());
    		
    		DeliveryFeeInfoRVO deliveryFeeInfo = deliveryFeeService.findDeliveryFeeInfo(deliveryFeeSvo);
    		mv.addObject("deliveryFeeModel", deliveryFeeInfo);
    		
    		// 선물주문요약조회(사은품)
    		PresentOrderSVO orderSvo = new PresentOrderSVO();
    		orderSvo.setOrdId(decordId);
    		orderSvo.setOrdSeq(presentSVO.getOrdSeq());
    		
    		PresentOrderSummaryRVO orderModel = presentOrderService.getPresentOrderSummaryInfo(orderSvo);
    		
    		// view에 내릴때 ordId값은 암호화 값으로 전달
    		orderModel.setOrdId(presentSVO.getOrdId());
    		mv.addObject("orderModel", orderModel);
    		
        	mv.setViewName("/mc/present/presentDetail");
        } catch (RestException e) {
    		LOG.error("선물주문조회 오류 : {}", e);
			throw new ViewException("선물 주문 정보 조회시 오류가 발생하였습니다.");
    	}
    	
    	return new RestResponse<>(mv, "200", "success");
    }



	/**
	 * 점유인증시 선물 상태 및 수신자번호 조회
	 *
	 * @param
	 * @return
	 * @exception
	 */
    @ApiOperation(value = "점유인증시 선물 상태 및 수신자번호 조회", notes = "점유인증시 선물 상태 및 수신자번호 조회")
	@RequestMapping(value = "/certified")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
	public RestResponse<?> certified(HttpServletRequest request, HttpServletResponse response) throws ViewException {
		CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());

		// 선물조회
		PresentOrderInfoRVO ordRvo = null;

		try {
			String encryptOrdId = StringUtils.defaultString(request.getParameter("gf"));
			String ordId = aes256Cipher.decrypt(encryptOrdId);

			LOG.info("ordId>>>>:{}", ordId);

			if (StringUtil.isEmpty(ordId)) {
				// 에러페이지로 이동
				LOG.error("선물 주문 조회 오류 : ordId null");
				throw new ViewException("선물 주문번호가 존재하지 않습니다.");
			}

			PresentOrderSVO svo = new PresentOrderSVO();
			svo.setOrdId(ordId);

			ordRvo = presentOrderService.getAuthPhoneNumber(svo);
			LOG.info(ordRvo.toString());

			mv.addObject("cngMblTelno", ordRvo.getCngMblTelno());
			mv.addObject("orderNm", ordRvo.getOrderNm());
		} catch (RestException e) {
			// 에러페이지로 이동
			LOG.error("점유인증 조회 오류 : {}", e);
			throw new ViewException("점유인증 조회시 오류가 발생하였습니다.");
		}

		return new RestResponse<>(mv, "200", "success");
	}



   /**
	 * 매뉴얼 목록 코멘트 HTML 내용 변환
	 * 
	 * @author mega
	 * @since 2019. 10. 1.
	 * @param rvo
	 */
	private static void decideManualComments(ProductWithRelevantInfoRVO rvo) {
		if (rvo.getManualList() == null || CollectionUtils.isEmpty(rvo.getManualList()) || rvo.getManualList().get(0) == null) {
			return;
		}
		for (ProductManualDetailRVO manual : rvo.getManualList()) {
			if (!MNL_ARC_CLSF_CD_02.equals(manual.getMnlArcClsfCd())) {
				continue;
			}
			if (MNL_ARC_CD_999.equals(manual.getMnlArcCd()) || MNL_ARC_CD_998.equals(manual.getMnlArcCd())) {
				manual.setMnlArcCmmt(htmlToString(manual.getMnlArcCmmt()));
			}
		}
	}
	
	private static String htmlToString(String mnlArcCmmt) {
		if (StringUtils.isEmpty(mnlArcCmmt)) {
			return mnlArcCmmt;
		}
		return mnlArcCmmt.replaceAll("&amp;", "&")
				.replaceAll("&lt;", "<")
				.replaceAll("&gt;", ">")
				.replaceAll("&quot;", "\"")
				.replaceAll("&#39;", "\'");
	}
	
	/**
	 * 상품의 일부 정보를 JSON 문자열로 반환
	 * 
	 * @param origin
	 * @return JSON object
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 4. 24.
	 */
	private String generateLimitedRawJson(ProductWithRelevantInfoRVO origin) throws JsonProcessingException {
		ProductWithRelevantInfoRVO clone = cloneLimitedRVO(origin);
		return objectMapper.writeValueAsString(clone);
	}


	/**
	 * 상품의 일부 정보만 담은 새 객체 생성
	 * 
	 * @param origin
	 * @return
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	private static ProductWithRelevantInfoRVO cloneLimitedRVO(ProductWithRelevantInfoRVO origin) {
		// 자바스크립트에서 사용할 JSON 만들기
		ProductWithRelevantInfoRVO clone = new ProductWithRelevantInfoRVO();
		clone.setPrdId(origin.getPrdId());
		clone.setDpPrdId(origin.getDpPrdId());
		clone.setPrdNm(origin.getPrdNm());
		clone.setSellable(origin.isSellable());
		clone.setSaleStatus(origin.getSaleStatus());
		clone.setOriginalPrice(origin.getOriginalPrice());
		clone.setLowestPrice(origin.getLowestPrice());
		clone.setUnitList(origin.getUnitList());
		clone.setMinOrdQty(origin.getMinOrdQty());
		clone.setMaxOrdQty(origin.getMaxOrdQty());
		clone.setOrdLmtPrdYn(origin.getOrdLmtPrdYn());
		clone.setOrdLmtDur(origin.getOrdLmtDur());
		clone.setOrdLmtQty(origin.getOrdLmtQty());
		clone.setVodList(origin.getVodList());
		clone.setPkprdId(origin.getPkprdId());
		clone.setThumbnailList(origin.getThumbnailList());
		clone.setBroadcastBrotherList(origin.getBroadcastBrotherList());
		clone.setSaleStatusDescription(origin.getSaleStatusDescription());
		clone.setCartDisable(origin.isCartDisable());
		clone.setCounsel(origin.isCounsel());
		clone.setFoodlike(origin.isFoodlike());
		clone.setVodList(origin.getVodList());
		clone.setDelegated(origin.isDelegated());
		clone.setIntgEventIds(origin.getIntgEventIds());
		clone.setActualGift(origin.getActualGift());
		clone.setAddComponents(origin.getAddComponents());
		clone.setNotMmrPrchImpssYn(origin.getNotMmrPrchImpssYn());
		clone.setRecentProductSale(origin.isRecentProductSale());
		clone.setSingleOptionYN(origin.getSingleOptionYN());
		return clone;
	}
}
