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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.NumberUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.util.TimeoutRestUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasCstShtfRequest;
import com.kth.nkshop.emtc.domain.dsp.gdas.GdasRmdRequest;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.CategoryWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ChoiceOnlyGiftPartition;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.CornerItemWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentReportSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ImageSelectionType;
import com.kth.nkshop.emtc.domain.dsp.product.NftfProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PriceBestForGiftWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductDetailNewBannerSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductFaultregistrationReportSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductListBadgeSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductManualDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionGiftSupport;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductRmRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSafetyCertificationSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSearchwordDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryByRecommendCateRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithBroadcastScheduleRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RecommendproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.RvwSpecialplanCtntWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.product.SimpleProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SpecialplanWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.SuperProduct;
import com.kth.nkshop.emtc.domain.dsp.product.TimeDealWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftProductRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GiftPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.stock.StkoDlvArrDateSVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.ProductDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.ProductEtcDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.FCCMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.ProductMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.PromotionMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.dsp.api.service.CodeService;
import com.kth.nkshop.emtc.dsp.api.service.CommInfoService;
import com.kth.nkshop.emtc.dsp.api.service.DisplayService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;
import com.kth.nkshop.emtc.dsp.api.service.UnitProductService;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.util.StringUtils;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.kth.nkshop.emc.common.util.CodeConstants.EC;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_CHNL_TP_CD_30;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_CHNL_TP_CD_40;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_CHNL_TP_CD_50;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MMR_CLSF_CD_001;
import static com.kth.nkshop.emc.common.util.CodeConstants.GF_PAYM_TP_CD_10;
import static com.kth.nkshop.emc.common.util.CodeConstants.GF_PAYM_TP_CD_20;
import static com.kth.nkshop.emc.common.util.CodeConstants.MNL_ARC_CLSF_CD_01;
import static com.kth.nkshop.emc.common.util.CodeConstants.MNL_CLSF_CD_20;
import static com.kth.nkshop.emc.common.util.CodeConstants.MNL_CLSF_CD_21;
import static com.kth.nkshop.emc.common.util.CodeConstants.MNL_CLSF_CD_22;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_01;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_61;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_65;
import static com.kth.nkshop.emc.common.util.CodeConstants.SL_MDA_TP_CD_70;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType.APP;
import static com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType.MC;

/**
 * 상품 API 서비스
 *
 * @author JoHyunChul
 * @since 2018. 12. 11.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 11.    JoHyunChul     최초작성
 * 2019. 1. 11.     removealot     메서드 추가
 *      </pre>
 */
@Service
public class ProductServiceImpl implements ProductService {
	private static final Logger LOG = LoggerFactory.getLogger(ProductServiceImpl.class);

	private static final String PRD_INQY_SR_LCLS_ID = "13"; // 상품문의 SR대분류
	private static final String PRD_INQY_SR_MCLS_ID = "02"; // 상품문의 SR중분류
	private static final String MNL_ARC_CD_068 = "068";	// KSHOPSR-8151 농수산물 원산지 추가; 정보고시 농수산물 원산지
	private static final String MNL_ARC_CD_058 = "058"; // KSHOPSR-8151 농수산물 원산지 추가; 정보고시 원재료및 함량

	final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd");			// 짧은 날짜 포맷
	final DateTimeFormatter SHORT_DATE_DOT_FORMATTER = DateTimeFormatter.ofPattern("uuuu.MM.dd");			// 점으로 구분된 짧은 날짜 포맷
	final DateTimeFormatter DELIVERY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM.dd.(E)").withLocale(Locale.KOREA);		// 배송예정일 날짜 포맷
	final int FALLBACK_DELIVERY_DAY = 3;		// 데이터가 존재 하지 않는 경우 디폴트 3일 처리
	final String[] EC_VOD_SELECTION_ORDER = {"MLH", "E01", "E03"};	// EC 에서 VOD 선택하는 순서
	final String[] MC_VOD_SELECTION_ORDER = {"MLV", "E02", "E04"};	// MC 에서 VOD 선택하는 순서
	
	// ProductMeta 관련 상수
	private static final String ORD_MDA_TP_CD_EC = "61";
	private static final String VOD_MDA_CD_E01 = "E01";
	private static final String VOD_MDA_CD_E02 = "E02";
	private static final String IMAGE_CLASSIFICATION_BASE = "BASE";
	private static final String VCAST_FLAG = "Y";
	private static final int BASE_IMAGE_COUNT = 2;

	@Value("${api.daisy.url}")
    private String daisyUrl;

	@Value("${dsp.common.info.rm.cls.cd.id}")
	private String clsCdId;
	@Value("${dsp.common.info.rm.cd.grp.id}")
	private String cdGrpId;
	@Value("${dsp.common.info.rm.cd.val}")
	private String cdVal;

    @Value("${dsp.category.giftshow.root.ctgrCdId}")
    private String giftshowRootCtgrCdId;

    @Autowired
    private TimeoutRestUtil restUtil;

	@Autowired
	private UnitProductService unitProductService;
	@Autowired
	private PromotionService promotionService;
	@Autowired
	private DisplayService displayService;
    @Autowired
    private CodeService codeService;
	@Autowired
	private ProductEtcDspDbMapper productEtcDspDbMapper;
//	@Autowired
//	private ProductEtcMainDbMapper productEtcMainDbMapper;
	@Autowired
	private ProductDspDbMapper productDspDbMapper;
	@Autowired
	private ProductMainDbMapper productMainDbMapper;
    @Autowired
    private FCCMapper fccMapper;
    @Autowired
    PromotionMainDbMapper promotionMainDbMapper;
	@Autowired
	private CommInfoService commInfoService;

	private boolean isBlank(String str) {
		return org.apache.commons.lang3.StringUtils.isBlank(str);
	}

	@SuppressWarnings("unused")
	private boolean isNotBlank(String str) {
		return org.apache.commons.lang3.StringUtils.isNotBlank(str);
	}

	@Override
	public String getDisplayProductId(String prdId) {
		return productDspDbMapper.selectDisplayProductId(prdId);
	}

	@Override
	public ProductMasterRVO getDisplayProductIdInfo(String prdId) {
		return productDspDbMapper.selectDisplayProductIdInfo(prdId);
	}

	@Override
	public String[] getDisplayProductIds(String[] prdIds) {
		return productDspDbMapper.selectDisplayProductIds(prdIds);
	}

	@Override
	public ProductMasterRVO getProductMaster(String prdId) {
		return productDspDbMapper.selectProductMaster(prdId);
	}

	Date getToday0000(){
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	@Override
	public ProductMetaRVO getProductMeta(ProductMetaSVO metaSVO) {
		String[] imgSzClsfCds = ProductCommonBusiness.chooseImageSizeClassificationCodes(
				metaSVO.getClientMediaType(), ImageSelectionType.FULL);
		String ordMdaTpCd = metaSVO.getOrdMdaTpCd();
		String slMdaTpCd = metaSVO.getSlMdaTpCd();

		// 상품 기본 정보 조회
		ProductWithRelevantInfoRVO productInfo = productDspDbMapper.selectProduct(
				metaSVO.getDpPrdId(), ordMdaTpCd, slMdaTpCd, imgSzClsfCds, null, YN_N, metaSVO.isPack() ? YN_Y : YN_N);

		if (productInfo == null) {
			return null;
		}

		int chkNum = 0;

		if (!YN_Y.equals(productInfo.getWhlOrdMdaYn()) && !ordMdaTpCd.equals(productInfo.getOrdMdaTpCd())) {
			chkNum++;
		}
		if (!YN_Y.equals(productInfo.getWhlSlMdaYn()) && !slMdaTpCd.equals(productInfo.getSlMdaTpCd())) {
			chkNum++;
		}
		if (chkNum == 2) {
			return null;
		}
		if (chkNum == 1) {
			productInfo.setSellable(false);
			productInfo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			productInfo.setSaleStatusDescription("주문 불가: 판매매체 유효하지 않음.");
		}

		// VOD 필터링
		List<ProductVodRVO> filteredVods = filterAndSelectVods(productInfo, ordMdaTpCd);
		
		// 이미지 처리
		List<ProductImageDetailRVO> processedImages = processVodImages(
				filteredVods, productInfo.getImageList(), imgSzClsfCds);
		
		// 나머지 이미지 추가 (영상 관련 이미지 제외)
		addRemainingImages(processedImages, productInfo.getImageList());

		ProductCommonBusiness.decideShapeType(productInfo);
		// 사이즈에 따라 큰 이미지, 썸네일 분리
		ProductCommonBusiness.separateImages(productInfo);
		// 상품명 설정
		ProductCommonBusiness.overrideProductName(productInfo);

		ProductMetaRVO result = new ProductMetaRVO();
		result.setPrdId(productInfo.getPrdId());
		result.setDpPrdId(productInfo.getDpPrdId());
		result.setPrdNm(productInfo.getPrdNm());
		result.setVodList(filteredVods);
		result.setImageList(productInfo.getImageList());
		result.setThumbnailList(productInfo.getThumbnailList());
		result.setSaleStatus(productInfo.getSaleStatus());
		result.setAdltPrdYn(productInfo.getAdltPrdYn());
		result.setCounsel(productInfo.isCounsel());
		result.setEcoupon(productInfo.isEcoupon());

		return result;
	}

	@Override
	public ProductWithRelevantInfoRVO getProduct(String prdId, String[] untPrdIds, ClientMediaType clientMediaType,
			LocalDateTime now, ProductQueryType productQueryType, ProductSVO svo) throws RestException {
		
		String cstId = svo.getCstId(); 
		String sessionCstClsfCd = svo.getSessionCstClsfCd();
		String allCoId = svo.getAllCoId();
		String deviceType = svo.getDeviceType();
		
		StopWatch watch = new StopWatch("ProductService.getProduct()");

		watch.start("이미지사이즈유형코드, 주문매체유형 결정");
		String[] imgSzClsfCds = ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType,
				ImageSelectionType.FULL);
		
		String ordMdaTpCd = StringUtils.isEmpty(svo.getOrdMdaTpCd())?ProductCommonBusiness.chooseOrderMediaTypeCode(clientMediaType):svo.getOrdMdaTpCd();
		String slMdaTpCd = StringUtils.isEmpty(svo.getSlMdaTpCd())?ProductCommonBusiness.chooseSaleMediaTypeCode(clientMediaType):svo.getSlMdaTpCd();
		String mdaCd = svo.getMdaCd();
		String previewYN = svo.isPreview() ? YN_Y : YN_N;

		// KSHOPSR-7876 폐기/판매종료 상품 노출 처리
		String packPrdYN = ProductQueryType.PACKCOMPONENT.equals(productQueryType) ? YN_Y : YN_N;
		
		watch.stop();

		watch.start("상품 조회 쿼리");
		// 상품 기본 정보 조회
		ProductWithRelevantInfoRVO rvo = productDspDbMapper.selectProduct(prdId, ordMdaTpCd, slMdaTpCd, imgSzClsfCds, untPrdIds, previewYN, packPrdYN);
		watch.stop();

		// 조회된 상품이 없으면
		if (rvo == null) {
			LOG.debug(watch.prettyPrint());
			return rvo;
		}

		/*
		* KSHOPSR-8161 :: 예약상품의 발송예정일 처리
		* 예약상품여부 : BKG_PSS_YN, 예약상품의 발송예정일 : DST_ARR_DATE
		* 발송시작일이 당일 이후인 경우 배송예정일 표시
		* 발송시작일이 아직 도래하지 않은 경우 배송시작일(dstArrDateValue) 를 표시
		* */
		Date dstArrDate = rvo.getDstArrDate();
		if (rvo.getBkgPssYn() == null || "N".equals(rvo.getBkgPssYn()) || (dstArrDate != null && !dstArrDate.after(getToday0000())) ){
			LOG.debug("배송시작일 표시 제거 - prdId = " + prdId + ", bkgPssYn = " + rvo.getBkgPssYn() + ", dstArrDate = " + dstArrDate + ", today = " + getToday0000());
			dstArrDate = null;
		}

		// 문자열로 변환한 버전 (web 모듈에서 표시 편의)
		if (dstArrDate != null){
			rvo.setDstArrDateValue( dstArrDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().format(SHORT_DATE_DOT_FORMATTER) );
		}

		// KSHOPSR-2205 선물하기 화면에서 상품상세 조회시 불필요한 정보는 조회하지 않는다. (프로모션정보,편성정보등)
		String presentViewYN = StringUtil.isNotEmpty(svo.getOrderType()) && CommonConstants.ORDER_TYPE_PRESENT.equals(svo.getOrderType()) ? YN_Y : YN_N;
		boolean isPresentView = YN_Y.equals(presentViewYN);
		rvo.setPresentViewYN(presentViewYN);

		/*
		* vod 정렬 우선순위
		* EC : "E01", "E03", "MLH", "APH"
		* MC : "E04", "E02", "MLH", "APH"
		* */

		// 같은 sortNum 끼리 묶어서 test 에 저장 : sortNum vs vod(s)
		Map<Integer, List<ProductVodRVO>> groupedVods = makeVodGroupBySortNum(rvo);

		// 선택된 VOD 부터
		List<ProductVodRVO> tempVodList = new ArrayList<>();
		groupedVods.forEach((key, value)->{
			if (value.size() == 1) {
				tempVodList.add(value.get(0));
			}
			else if (value.size() > 1) {
				// 해당 정렬 순서에 여러 유형의 VOD 가 있으면 지정된 순서의 VOD 먼저 찾아서 한개만 사용
				for ( String mda : (ordMdaTpCd.equals("61") ? EC_VOD_SELECTION_ORDER : MC_VOD_SELECTION_ORDER) ) {
					for (int i = 0; i < value.size(); i ++) {
						if( value.get(i).getMdaCd().equals(mda) ) tempVodList.add(value.get(i));
					}
				}
			}
		});	
		
		// 이미지 셋팅
		List<ProductImageDetailRVO> tempImgList = new ArrayList<>();
		// 최종 vod 리스트
		List<ProductVodRVO> productVodList = new ArrayList<>();
		for(ProductVodRVO vod: tempVodList) {

			if("E01".equals(vod.getMdaCd()) || "E02".equals(vod.getMdaCd())){
				// 20분 영상인 경우(EC : E01, MC : E02)
				if(rvo.getImageList() != null && rvo.getImageList().size() >= 2) {
					// 20분 영상에 사용할 VOD 썸네일
					tempImgList.add(rvo.getImageList().get(0));
					tempImgList.add(rvo.getImageList().get(1));
				} else {
					// 이미지 리스트가 없을 경우를 대비
					ProductImageDetailRVO tempImg = new ProductImageDetailRVO();
					tempImg.setImgClsfCd("BASE");
					tempImg.setImgSzClsfCd(imgSzClsfCds[0]);
					tempImgList.add(tempImg);

					ProductImageDetailRVO tempImg2 = new ProductImageDetailRVO();
					tempImg2.setImgClsfCd("BASE");
					tempImg2.setImgSzClsfCd(imgSzClsfCds[1]);
					tempImgList.add(tempImg2);
				}
			} else {
				if (StringUtil.isNotEmpty(vod.getImgPtNm())) {
					// KSHOPSR-9199 :: 모바일라이브 VOD 썸네일 사용
					ProductImageDetailRVO temp = new ProductImageDetailRVO();
					temp.setImgPtNm(vod.getImgPtNm());
					temp.setImgFlNm(vod.getImgFlNm());
					temp.setVcast("Y");
					tempImgList.add(temp);
				}
			}
			productVodList.add(vod);
		}
		rvo.setVodList(productVodList);
		
		// 이미지 리스트 나머지 부분 추가( 영상관련 이미지 제외 )
		// BASE 는 정렬되어 상위에 큰이미지, 썸네일 이미지로 있기에 상위 두개를 넘기고 나머지 이미지를 담는 작업
		int otherImgStart = 2;
		if(tempImgList.size() > 0) {
			if(rvo.getImageList() != null && rvo.getImageList().size() >= otherImgStart) {
				for ( int i = otherImgStart; i < rvo.getImageList().size(); i++ ) {
					tempImgList.add(rvo.getImageList().get(i));
				}
			}
			rvo.setImageList(tempImgList);
		}
		

		// 매체구분코드 유효성 검증
		int chkNum = 0;
		boolean isRecentProductSale = true;
		
		// KSHOPSR-2205 선물하기 화면에서 매체코드 검증 필요없음. 
		if (!isPresentView) {
			if (!YN_Y.equals(rvo.getWhlOrdMdaYn()) && !ordMdaTpCd.equals(rvo.getOrdMdaTpCd())) {
				chkNum++;
				isRecentProductSale = false;
				LOG.debug("rvo.getWhlOrdMdaYn() : " + rvo.getWhlOrdMdaYn() + "\nordMdaTpCd : " + ordMdaTpCd + "\nrvo.getOrdMdaTpCd() : " + rvo.getOrdMdaTpCd() + "\nprdId : " + prdId);
			}
			if (!YN_Y.equals(rvo.getWhlSlMdaYn()) && !slMdaTpCd.equals(rvo.getSlMdaTpCd())) {
				chkNum++;
				isRecentProductSale = false;
				LOG.debug("rvo.getWhlSlMdaYn() : " + rvo.getWhlSlMdaYn() + "\nslMdaTpCd : " + slMdaTpCd + "\nrvo.getSlMdaTpCd() : " + rvo.getSlMdaTpCd() + "\nprdId : " + prdId);
			}
			LOG.debug("chkNum : " + chkNum + "\nprdId : " + prdId);
			if (chkNum == 2) {
				return null;
			}
			if (chkNum == 1) {
				rvo.setSellable(false);
				rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
				rvo.setSaleStatusDescription("주문 불가: 판매매체 유효하지 않음.");
			}
		}
		rvo.setRecentProductSale(isRecentProductSale);
		
		// 상품 형태 판단
		ProductCommonBusiness.decideShapeType(rvo);

		// '팩상품의 상품' 조회가 아닐 때만. 
		if (!ProductQueryType.PRODUCT_OF_PACKPRODUCT.equals(productQueryType)) {
			watch.start("옵션, 재고 조회 쿼리");

			// 옵션+재고 조회
			if (isPresentView) {
				rvo.setPrdId(svo.getPrdId());
				rvo.setUnitList(getUnitListWithPrdId(svo.getPrdId(), untPrdIds));
			} else {
				rvo.setUnitList(getUnitList(rvo.getPrdId(), untPrdIds));
			}

			watch.stop();

			watch.start("프로모션 조회 쿼리, 후 처리");
			
			// KSHOPSR-2205 선물하기 화면에서 상품상세 조회시 불필요한 정보는 조회하지 않는다. 
			if (!isPresentView) {
				String cstGdTpCd = svo.getCstGdTpCd();
				// 판매가격, 할인금액, 무이자 설정
				loadPromotion(rvo, clientMediaType, productQueryType, false, sessionCstClsfCd, cstId, allCoId, ordMdaTpCd, slMdaTpCd, deviceType, mdaCd, cstGdTpCd, svo.getPayboocYn(), svo.getServiceChannel(), svo.getAppKind());
				watch.stop();

				watch.start("사은품 설정, 구매 상태 설정, 상품 데이터 보정");
				// 사은품 설정
				loadActualGift(rvo);
			}
			
			// 구매 상태 설정
			ProductCommonBusiness.decideSaleStatus(rvo, now, productQueryType); 			
			// 상품 데이터 보정
			ProductCommonBusiness.adjustProduct(rvo);
			watch.stop();

			//2020.05.28 NKSHOPEMC-3 단일옵션이 아닌경우 옵션 노출되도록 수정
			String singleYN = unitProductService.getSingleOptionYN(rvo.getPrdId());
			rvo.setSingleOptionYN(singleYN);
		}
		
		watch.start("방송정보 설정, 스케줄 등 조회 쿼리");
		// 팩상품 조회가 아니면
		if (!ProductQueryType.PACKCOMPONENT.equals(productQueryType)) {
			// 방송 정보와 그에 따른 판매상태 설정
			loadBroadcastSchedule(rvo, clientMediaType, now, sessionCstClsfCd, cstId);

			if (cstId != null) {
				// 방송 알림 설정 조회
				rvo.setBrdNtfcCtlSeq(productMainDbMapper.selectBroadcastNotificationControlSequence(cstId, prdId));
				List<ProductWithRelevantInfoRVO> broadcastBrotherList = rvo.getBroadcastBrotherList();
				if (CollectionUtils.isNotEmpty(broadcastBrotherList)) {
					for (ProductWithRelevantInfoRVO ele : broadcastBrotherList) {
						ele.setBrdNtfcCtlSeq(productMainDbMapper.selectBroadcastNotificationControlSequence(cstId, ele.getPrdId()));
					}
				}
			}
			
			// KSHOPSR-2205 선물하기 화면에서 상품상세 조회시 불필요한 정보는 조회하지 않는다. 
			if (!isPresentView) {
				// 카테고리 정보 설정
				setCategoryInfo(rvo);
			}
		}
		watch.stop();

		watch.start("이미지, 상품명, 상태 등 설정");
		// 사이즈에 따라 큰 이미지, 썸네일 분리
		ProductCommonBusiness.separateImages(rvo);
		// 상품명 설정
		ProductCommonBusiness.overrideProductName(rvo);
		// 장바구니 담기 가능한지 판단
		ProductCommonBusiness.decideCartAvailability(rvo);
		watch.stop();

		watch.start("상품기술서 조회 쿼리");
		// 상품기술서 목록 조회
		List<ProductManualDetailRVO> manualList = getProductManualList(prdId, clientMediaType);
		rvo.setManualList(manualList);
		// 팩상품의 상품 조회가 아니고 상품기술서 목록이 있으면
		if (!ProductQueryType.PRODUCT_OF_PACKPRODUCT.equals(productQueryType) && CollectionUtils.isNotEmpty(manualList)) {
			// 식품 등 원산지/원재료 고지 카테고리 상품일 때 원산지/원재료 표시
			switch (manualList.get(0).getMnlClsfCd()) {
				case MNL_CLSF_CD_20:
				case MNL_CLSF_CD_21:
				case MNL_CLSF_CD_22:
					for (ProductManualDetailRVO manual : manualList) {
						if (MNL_ARC_CLSF_CD_01.equals(manual.getMnlArcClsfCd()) && (MNL_ARC_CD_068.equals(manual.getMnlArcCd()) || MNL_ARC_CD_058.equals(manual.getMnlArcCd()))) {
							rvo.setCountryOfRawMaterial(manual.getMnlArcCmmt());
						}
					}
					break;
				default:
			}
		}
		watch.stop();

		watch.start("안전인증정보 조회 쿼리");
		setProductSafetyInfo(rvo);
		watch.stop();

		// KSHOPSPR-1255 배송예정일 계산 변경
		deliveryDay(rvo);
		// KSHOPSR-12295 설치배송 주문완료 알림톡 문구 변경
		if (StringUtil.isNotEmpty(rvo.getInslDlvYn()) && "Y".equals(rvo.getInslDlvYn())) {
			StkoDlvArrDateSVO stkoSVO = new StkoDlvArrDateSVO();
			stkoSVO.setStdDay(DateUtil.getToday());
			stkoSVO.setPrdId(prdId);
			stkoSVO.setDlrId(rvo.getDlrId());
			String dlvArrDd = productMainDbMapper.checkFulPrdMaxStkoDd3040(stkoSVO);
			if (StringUtil.isEmpty(dlvArrDd)) {
				dlvArrDd = productMainDbMapper.checkFulPrdMaxStkoDd1020(stkoSVO);
			}
			if (StringUtil.isEmpty(dlvArrDd)) dlvArrDd = "2";
			rvo.setDeliveryDay(dlvArrDd);
		}
		
		// KSHOPSR-2205 선물하기 화면에서 상품상세 호출시 불필요한값은 null로 처리 
		if (YN_Y.equals(rvo.getPresentViewYN())) {
			rvo.setBroadcastScheduleList(null);
			rvo.setPromotion(null);
		} else {
			if (rvo.isEcoupon()) {
				setBannerInfo("IMGS", "IMGS_GFTS_PRD", "imgPrdComGdnc", rvo::setImgPrdComGdnc);
			} else if (YN_Y.equals(rvo.getOssDrctPrchYn())) {
				setBannerInfo("IMGS", "IMGS_DSP", "imgPrdOssDlvGdnc", rvo::setImgPrdOssDlvGdnc);
			} else {
				setBannerInfo("IMGS", "IMGS_DSP", "imgPrdHoliDlvGdnc", rvo::setImgPrdHoliDlvGdnc);
			}
		}

		// KSHOPSR-2920 사용자IP 별 상품기술서 Proxy 확대 적용
        if (!StringUtils.isEmpty(svo.getUserIp())) {
            CommCodeVO commCodeVO = new CommCodeVO();
            commCodeVO.setCodeGrpId("I001");
            List<CommCodeVO> commCodeRVO = codeService.getBOCodeInfo(commCodeVO);

            for (CommCodeVO vo : commCodeRVO) {
                if (NumberUtil.isBetweenIpRange(svo.getUserIp(), vo.getCodeNm())) {
                    rvo.setUseExtendedProxy(true);
                    break;
                }
            }
        }

		try {
			String clientMdTp = svo.getDeviceType();
			ProductDetailNewBannerSVO newBannerSVO = new ProductDetailNewBannerSVO(prdId, slMdaTpCd, ordMdaTpCd, setExpoChnlTpCds(clientMdTp), setMdaCds(clientMdTp, allCoId), allCoId, null);
			// 상품상세 배너 조회
			List<ProductDetailNewBannerRVO> newBannerList = productMainDbMapper.getProductDetailNewBanner(newBannerSVO);
			rvo.setNewBannerList(newBannerList);
			// 뱃지
			ProductDetailNewBannerRVO newBadge = newBannerList.stream()
				.filter(Objects::nonNull)
				.filter(banner -> banner.getBdgImgFlNm() != null && !banner.getBdgImgFlNm().trim().isEmpty())
				.findFirst()
				.orElse(null);
			rvo.setNewBadge(newBadge);
		} catch (Exception e) {
			LOG.error("getProductDetailNewBanner error: {}", e.getMessage());
		}

        if (YN_N.equals(packPrdYN)) {
        	String spdpIds = StringUtil.defaultString(productEtcDspDbMapper.getProductSpecialPlanIds(prdId),"");
        	rvo.setSpdpIds(spdpIds);
        }

		if (!isPresentView) {
			boolean isWhlPayMns = YN_Y.equals(rvo.getWhlPayMnsYn());
			boolean isPointUsable = isWhlPayMns || productMainDbMapper.isPointUsable(prdId);

			rvo.setPointUsable(isPointUsable);
		}
        
		return rvo;
	}

	private void setBannerInfo(String clsCd, String cdGrpId, String cdVal, Consumer<List<CommInfoAddInfoRVO>> setter) {
		try {
			CommInfoRVO banner = commInfoService.commInfoDetail(clsCd, cdGrpId, cdVal);
			if (banner != null && banner.getAddInfoList() != null && !banner.getAddInfoList().isEmpty()) {
				setter.accept(banner.getAddInfoList());
			}
		} catch (Exception e) {
			LOG.error("setBannerInfo: {}", e.getMessage());
		}
	}

	/**
	 * 같은 정렬순서를 가진 VOD 끼리 묶은 맵을 만든다
	 * @param rvo 상품조회결과
	 * @return Map
	 */
	private Map<Integer, List<ProductVodRVO>> makeVodGroupBySortNum(ProductWithRelevantInfoRVO rvo) {
		if (rvo.getVodList() == null || rvo.getVodList().isEmpty()) {
			return new HashMap<>();
		}
		return rvo.getVodList().stream()
				.collect(Collectors.groupingBy(ProductVodRVO::getSortOrdr));
	}

	/**
	 * VOD를 필터링하고 선택한다
	 * VOD 정렬 우선순위: EC(E01, E03, MLH, APH) / MC(E04, E02, MLH, APH)
	 * @param productInfo 상품 정보
	 * @param ordMdaTpCd 주문 미디어 타입 코드
	 * @return 필터링된 VOD 리스트
	 */
	private List<ProductVodRVO> filterAndSelectVods(ProductWithRelevantInfoRVO productInfo, String ordMdaTpCd) {
		Map<Integer, List<ProductVodRVO>> groupedVods = makeVodGroupBySortNum(productInfo);
		String[] vodSelectionOrder = ORD_MDA_TP_CD_EC.equals(ordMdaTpCd) 
				? EC_VOD_SELECTION_ORDER 
				: MC_VOD_SELECTION_ORDER;

		List<ProductVodRVO> selectedVods = new ArrayList<>();
		
		groupedVods.forEach((sortNum, vods) -> {
			if (vods.size() == 1) {
				selectedVods.add(vods.get(0));
			} else {
				// 여러 유형의 VOD가 있으면 우선순위에 따라 첫 번째만 선택
				selectVodByPriority(vods, vodSelectionOrder).ifPresent(selectedVods::add);
			}
		});

		return selectedVods;
	}

	/**
	 * 우선순위에 따라 VOD를 선택한다
	 * @param vods VOD 리스트
	 * @param selectionOrder 선택 우선순위
	 * @return 선택된 VOD (Optional)
	 */
	private java.util.Optional<ProductVodRVO> selectVodByPriority(List<ProductVodRVO> vods, String[] selectionOrder) {
		for (String mdaCd : selectionOrder) {
			java.util.Optional<ProductVodRVO> found = vods.stream()
					.filter(vod -> vod.getMdaCd().equals(mdaCd))
					.findFirst();
			if (found.isPresent()) {
				return found;
			}
		}
		return java.util.Optional.empty();
	}

	/**
	 * VOD 타입에 따라 이미지를 처리한다
	 * @param vods VOD 리스트
	 * @param masterImages 원본 이미지 리스트
	 * @param imgSzClsfCds 이미지 크기 분류 코드
	 * @return 처리된 이미지 리스트
	 */
	private List<ProductImageDetailRVO> processVodImages(List<ProductVodRVO> vods, 
			List<ProductImageDetailRVO> masterImages, String[] imgSzClsfCds) {
		List<ProductImageDetailRVO> processedImages = new ArrayList<>();

		for (ProductVodRVO vod : vods) {
			if (is20MinuteVod(vod.getMdaCd())) {
				// 20분 영상인 경우 (EC: E01, MC: E02)
				addBaseImages(processedImages, masterImages, imgSzClsfCds);
			} else if (StringUtil.isNotEmpty(vod.getImgPtNm())) {
				// KSHOPSR-9199: 모바일라이브 VOD 썸네일 사용
				addVodThumbnailImage(processedImages, vod);
			}
		}

		return processedImages;
	}

	/**
	 * 20분 영상 여부 확인
	 * @param mdaCd 미디어 코드
	 * @return 20분 영상 여부
	 */
	private boolean is20MinuteVod(String mdaCd) {
		return VOD_MDA_CD_E01.equals(mdaCd) || VOD_MDA_CD_E02.equals(mdaCd);
	}

	/**
	 * BASE 이미지를 추가한다
	 * @param targetList 대상 이미지 리스트
	 * @param masterImages 원본 이미지 리스트
	 * @param imgSzClsfCds 이미지 크기 분류 코드
	 */
	private void addBaseImages(List<ProductImageDetailRVO> targetList, 
			List<ProductImageDetailRVO> masterImages, String[] imgSzClsfCds) {
		if (masterImages != null && masterImages.size() >= BASE_IMAGE_COUNT) {
			// 원본 이미지에서 상위 2개 추가
			targetList.add(masterImages.get(0));
			targetList.add(masterImages.get(1));
		} else {
			// 이미지가 없을 경우 기본 이미지 생성
			for (int i = 0; i < BASE_IMAGE_COUNT && i < imgSzClsfCds.length; i++) {
				targetList.add(createDefaultImage(imgSzClsfCds[i]));
			}
		}
	}

	/**
	 * 기본 이미지를 생성한다
	 * @param imgSzClsfCd 이미지 크기 분류 코드
	 * @return 기본 이미지
	 */
	private ProductImageDetailRVO createDefaultImage(String imgSzClsfCd) {
		ProductImageDetailRVO defaultImage = new ProductImageDetailRVO();
		defaultImage.setImgClsfCd(IMAGE_CLASSIFICATION_BASE);
		defaultImage.setImgSzClsfCd(imgSzClsfCd);
		return defaultImage;
	}

	/**
	 * VOD 썸네일 이미지를 추가한다
	 * @param targetList 대상 이미지 리스트
	 * @param vod VOD 정보
	 */
	private void addVodThumbnailImage(List<ProductImageDetailRVO> targetList, ProductVodRVO vod) {
		ProductImageDetailRVO thumbnail = new ProductImageDetailRVO();
		thumbnail.setImgPtNm(vod.getImgPtNm());
		thumbnail.setImgFlNm(vod.getImgFlNm());
		thumbnail.setVcast(VCAST_FLAG);
		targetList.add(thumbnail);
	}

	/**
	 * 나머지 이미지를 추가한다 (영상 관련 이미지 제외)
	 * BASE는 정렬되어 상위에 큰 이미지, 썸네일 이미지로 있기에 상위 2개를 제외하고 나머지 이미지를 추가
	 * @param targetList 대상 이미지 리스트
	 * @param masterImages 원본 이미지 리스트
	 */
	private void addRemainingImages(List<ProductImageDetailRVO> targetList, 
			List<ProductImageDetailRVO> masterImages) {
		if (targetList.isEmpty() || masterImages == null || masterImages.size() <= BASE_IMAGE_COUNT) {
			return;
		}

		for (int i = BASE_IMAGE_COUNT; i < masterImages.size(); i++) {
			targetList.add(masterImages.get(i));
		}
	}

	/**
	 * 오아시스 새벽 배송 상품인지 조회
	 * @param prdId 상품ID
	 * @return Y,N
	 */
	private String getOasisEmdlvPrdYn(String prdId) {
		String oasisPrdYn = CodeConstants.YN_N;
		CommCodeVO codeVO = new CommCodeVO();
		codeVO.setCodeGrpId("OASIS_EMDLV_PRD");

		List<CommCodeVO> oasisPrdList = codeService.getBOCodeInfo(codeVO);
		if (oasisPrdList != null && oasisPrdList.size() > 0) {
			for (CommCodeVO oasisPrd : oasisPrdList) {
				if (oasisPrd.getCode().equals(prdId)) {
					oasisPrdYn = CodeConstants.YN_Y;
					break;
				}
			}
		}
		return oasisPrdYn;
	}

	private void setCategoryInfo(ProductWithRelevantInfoRVO rvo) {
		if (StringUtils.isEmpty(rvo.getCtgrCdId())) {
			return;
		}
		DisplayCategorySVO categorySvo = new DisplayCategorySVO();
		categorySvo.setCtgrCdId(rvo.getCtgrCdId());
		categorySvo.setStoreClsfCd("001");
		DisplayCategoryRVO category = displayService.getDisplayCategoryWithChild(categorySvo);
		
		if (category == null || StringUtils.isEmpty(category.getUpperCtgrCdId())) {
			return;
		}
		categorySvo.setCtgrCdId(category.getUpperCtgrCdId());
		DisplayCategoryRVO categoryM = displayService.getDisplayCategoryWithChild(categorySvo);
		
		if (categoryM == null) {
			return;
		}
		rvo.setCategory(category);
		rvo.setCategoryM(categoryM);
		
	}

	/**
	 * 사은품 설정: promotion에 있는걸 그대로 쓰기는 좀 거시기하기 때문에 약간 변형한다.
	 * 이 정보는 화면에서만 쓰는거니 dsp-web 프로젝트에 있는게 맞지만 재고와 옵션을 조회해야해서 불가피하게 여기에 작성함.
	 * 
	 * @param rvo
	 * @author removealot
	 * @since 2019. 5. 16.
	 */
	private void loadActualGift(ProductWithRelevantInfoRVO rvo) {
		if (rvo.getPromotion() == null) {
			return;
		}
		// 사은품이 있는지
		List<GiftPromotionRVO> giftPromotionRvoList = rvo.getPromotion().getGiftPromotionList();
		if (CollectionUtils.isNotEmpty(giftPromotionRvoList)) {
			ProductPromotionGiftSupport actualGift = new ProductPromotionGiftSupport();
			
			setActualGift(giftPromotionRvoList, actualGift);
			rvo.setActualGift(actualGift);
		}
		// 추가구성품이 있는지
		List<GiftPromotionRVO> addComponentsRvoList = rvo.getPromotion().getAddComponentsList();
		if (CollectionUtils.isNotEmpty(addComponentsRvoList)) {
			ProductPromotionGiftSupport addComponent = new ProductPromotionGiftSupport();
			
			setActualGift(addComponentsRvoList, addComponent);
			rvo.setAddComponents(addComponent);
		}
	}

	private void setActualGift(List<GiftPromotionRVO> giftPromotionRvoList, ProductPromotionGiftSupport actualGift) {
		List<SimpleProductRVO> allGiveawayGifts = new LinkedList<>(); // 전체 지급 사은품 목록
		actualGift.setAllGiveawayGifts(allGiveawayGifts);

		List<ChoiceOnlyGiftPartition> choiceOnlyGifts = new LinkedList<>(); // 선택 지급 사은품 파티션 목록
		actualGift.setChoiceOnlyGifts(choiceOnlyGifts);
		
		for (GiftPromotionRVO promotion : giftPromotionRvoList) {
			switch (promotion.getGfPaymTpCd()) {
				case GF_PAYM_TP_CD_10: // 전체 지급 사은품
					// 이건 그냥 리스트 하나에 다 담으면 됨
					loadEachGiftProduct(promotion, allGiveawayGifts);
					break;
				case GF_PAYM_TP_CD_20: // 선택 지급 사은품
					/*
					 * 선택 지급은 프로모션 하나당 하나의 사은품만 선택할 수 있다.
					 * 예를 들어 선택 지급 프로모션이 A, B가 있고 A의 사은품은 5개, B의 사은품은 10개가 있다고 하면:
					 * 이 경우 구매자가 받을 수 있는 사은품의 총 수는 2개이며 A의 다섯 개 중 하나, B의 10개 중 하나를 선택하는 식으로 구현한다.
					 * 따라서 매 프로모션마다 새 파티션, 새 상품 목록을 생성해야 함.
					 */
					List<SimpleProductRVO> productList = new LinkedList<>(); // 선택 지급 사은품 상품 목록
					loadEachGiftProduct(promotion, productList);
					ChoiceOnlyGiftPartition partition = new ChoiceOnlyGiftPartition();
					partition.setProductList(productList);
					choiceOnlyGifts.add(partition);
					break;
				default:
					break;
			}
		}
	}

	/**
	 * 각 사은품별 상품정보 설정
	 * 
	 * @param promotion 프로모션에 있는 사은품 정보
	 * @param container 사은품에 해당하는 상품정보를 담을 리스트
	 * @author removealot
	 * @since 2019. 6. 10.
	 */
	private void loadEachGiftProduct(GiftPromotionRVO promotion, List<SimpleProductRVO> container) {
		for (GiftProductRVO product : promotion.getGiftProductList()) {
			SimpleProductRVO newOne = new SimpleProductRVO();
			ProductMasterRVO oldMaster = getProductMaster(product.getPrdId()); // 상품마스터 정보만 딸랑 조회한다.
			BeanUtils.copyProperties(oldMaster, newOne); // newOne에는 상품아이디, 상품명, 판매상태 정도밖에 음슴
			newOne.setUnitList(getUnitList(product.getPrdId(), null)); // 옵션 조회해서 할당
			newOne.setPrdNm(product.getPrdNm());
			newOne.setIntgEventId(promotion.getIntgEventId()); // 통합행사 번호 할당(주문할 때 필요)
			container.add(newOne);
		}
	}

	@Override
	public List<UnitProductWithStockRVO> getUnitList(String prdId, String[] untPrdIds) {
		
		UnitProductListSVO svo = new UnitProductListSVO();
		svo.setPrdId(prdId);
		svo.setPackproduct(false);
		svo.setUntSeqs(untPrdIds);
		
		List<UnitProductWithStockParentRVO> stockList
				= unitProductService.getUnitProductListWithStock(svo);

		if (CollectionUtils.isNotEmpty(stockList)) {
			return stockList.get(0).getUnitList();
		}
		return new ArrayList<UnitProductWithStockRVO>();
	}
	
	@Override
	public void loadPromotion(SuperProduct rvo, ClientMediaType clientMediaType, ProductQueryType productQueryType,
			boolean pricesOnly, String sessionCstClsfCd, String cstId) throws RestException {
		loadPromotion(rvo, clientMediaType, productQueryType, pricesOnly, sessionCstClsfCd, cstId, null, null, null, null, null, null, null, null, null);
	}

	@Override
	public void loadPromotion(SuperProduct rvo, ClientMediaType clientMediaType, ProductQueryType productQueryType,
			boolean pricesOnly, String sessionCstClsfCd, String cstId, String allCoId, String ordMdaTpCd, String slMdaTpCd, String deviceType, String mdaCd, String cstGdTpCd, String payboocYn, String serviceChannel, String appKind) throws RestException {
		PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
		promotionTargetSVO.setPrdId(rvo.getPrdId());
		promotionTargetSVO.setCstId(cstId);
		promotionTargetSVO.setAllCoId(allCoId);
		promotionTargetSVO.setSlMdaTpCd(StringUtils.isEmpty(slMdaTpCd)?ProductCommonBusiness.chooseSaleMediaTypeCode(clientMediaType):slMdaTpCd);
		promotionTargetSVO.setOrdMdaTpCd(ordMdaTpCd);
		promotionTargetSVO.setDeviceType(deviceType);
		promotionTargetSVO.setMdaCd(mdaCd);
		promotionTargetSVO.setCstGdTpCd(cstGdTpCd);
		promotionTargetSVO.setPayboocYn(payboocYn);
		promotionTargetSVO.setServiceChannel(serviceChannel);
		promotionTargetSVO.setAppKind(appKind);
		
		try {
			PromotionResponse promotion = promotionService.getApplyPromotionList(promotionTargetSVO);
			if (promotion != null) {
				ProductCommonBusiness.loadPromotion(rvo, promotion, productQueryType, pricesOnly,
						ProductCommonBusiness.chooseEventApplyCustomerTypeCode(sessionCstClsfCd));
			} else {
				throw new RestException("프로모션 조회 실패");
			}
		} catch (RestException re) {
			LOG.error(re.getMessage(), re);
			executePromotionFallback(rvo);
		}
	}
	
	public void loadPrice(SuperProduct rvo, ClientMediaType clientMediaType, String sessionCstClsfCd) throws RestException {
        ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setPrdId(rvo.getPrdId());
        productSvo.setExpoMmrClsfCd(isBlank(sessionCstClsfCd) ? EXPO_MMR_CLSF_CD_001 : sessionCstClsfCd);
        
        try {
            List<ProductPriceSummaryRVO> productPriceSummaryList = productEtcDspDbMapper.getProductPriceSummaryList(productSvo);
            ProductPriceSummaryRVO productPriceSummaryRVO = null;
            if(null != productPriceSummaryList && productPriceSummaryList.size() > 0) {
                productPriceSummaryRVO = productPriceSummaryList.get(0);
            }
            
            if(productPriceSummaryRVO != null) {
                if(ClientMediaType.EC == clientMediaType) {
                    rvo.setOriginalPrice(productPriceSummaryRVO.getEcSlPc());
                    rvo.setLowestPrice(productPriceSummaryRVO.getEcLsDsnPc());
					rvo.setMktSlPc(productPriceSummaryRVO.getEcMktSlPc());
                } else {
                    rvo.setOriginalPrice(productPriceSummaryRVO.getMcSlPc());
                    rvo.setLowestPrice(productPriceSummaryRVO.getMcLsDsnPc());
                    rvo.setDiscountRate(productPriceSummaryRVO.getMcDsnRt().intValue());
					rvo.setMktSlPc(productPriceSummaryRVO.getMcMktSlPc());
				}
            } else {
                throw new RestException("상품가격이 존재하지 않습니다.");
            }
        } catch (RestException re) {
            LOG.error(re.getMessage(), re);
            executePromotionFallback(rvo);
        }
    }

	/**
	 * 프로모션 데이터 자체가 없거나 쿼리 실행 에러 발생 시의 대비책
	 * 
	 * @param rvo
	 * @author removealot
	 * @since 2019. 4. 10.
	 */
	private void executePromotionFallback(SuperProduct rvo) {
		// 그냥 빵원으로 만듦
		rvo.setOriginalPrice(BigDecimal.ZERO);
		rvo.setLowestPrice(BigDecimal.ZERO);
		rvo.setDiscountRate(0);
		PromotionResponse promotionResp = new PromotionResponse();
		promotionResp.setTargetRvo(new PromotionTargetRVO());
		rvo.setPromotion(promotionResp);
	}

	@Override
	public List<ProductWithRelevantInfoRVO> getProductMinimalList(List<String> prdIdList, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException {
		return getProductMinimalList(prdIdList.toArray(new String[prdIdList.size()]), clientMediaType, imageSelectionType, now,
				sessionCstClsfCd, cstId);
	}

	@Override
	public List<ProductWithRelevantInfoRVO> getProductMinimalList(String[] prdIdList, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException {
		// 상품 최소정보 조회
		List<ProductWithRelevantInfoRVO> productList = productDspDbMapper.selectProductMinimalList(prdIdList,
				ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, imageSelectionType), null);
		// 조회한 상품의 기본 가격, 재고, 판매 상태 설정
		for (ProductWithRelevantInfoRVO ele : productList) {
			// 사이즈에 따라 큰 이미지, 썸네일 분리
			ProductCommonBusiness.separateImages(ele);
			// 옵션+재고 조회
			ele.setUnitList(getUnitList(ele.getPrdId(), null));
			// 판매가격, 할인금액, 무이자 설정
			loadPromotion(ele, clientMediaType, ProductQueryType.UNKNOWN, true, sessionCstClsfCd, cstId);
			// 구매 상태 설정
			ProductCommonBusiness.decideSaleStatus(ele, now, null);
			// 상품명 설정
			ProductCommonBusiness.overrideProductName(ele);
			// 상품 형태 판단
			ProductCommonBusiness.decideShapeType(ele);
		}
		return productList;
	}
	
	public List<ProductWithRelevantInfoRVO> getProductNoPromoMinimalList(List<String> prdIdList, ClientMediaType clientMediaType,
            ImageSelectionType imageSelectionType, LocalDateTime now, String sessionCstClsfCd, String cstId, String orderBy) throws RestException {
        // 상품 최소정보 조회
        List<ProductWithRelevantInfoRVO> productList = productDspDbMapper.selectProductMinimalList(prdIdList.toArray(new String[prdIdList.size()]),
                ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, imageSelectionType), orderBy);
        // 조회한 상품의 기본 가격, 재고, 판매 상태 설정
        for (ProductWithRelevantInfoRVO ele : productList) {
            // 사이즈에 따라 큰 이미지, 썸네일 분리
            ProductCommonBusiness.separateImages(ele);
            // 옵션+재고 조회
            ele.setUnitList(getUnitList(ele.getPrdId(), null));
            // 판매가격, 할인금액
            loadPrice(ele, clientMediaType, sessionCstClsfCd);
            // 구매 상태 설정
            ProductCommonBusiness.decideSaleStatus(ele, now, null);
            // 상품명 설정
            ProductCommonBusiness.overrideProductName(ele);
            // 상품 형태 판단
            ProductCommonBusiness.decideShapeType(ele);
        }
        return productList;
    }

	@Override
	public List<ProductImageDetailRVO> getProductImageList(String prdId, ClientMediaType clientMediaType,
			ImageSelectionType imageSelectionType) {
		return productDspDbMapper.selectProductImageList(prdId,
				ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, imageSelectionType));
	}

	/**
	 * 방송 관련 정보 설정
	 * 
	 * @author removealot
	 * @param rvo
	 * @param clientMediaType
	 * @param now
	 * @return 방송중이면 true
	 * @throws RestException
	 * @since 2019. 2. 13.
	 */
	@Override
	public void loadBroadcastSchedule(ProductWithRelevantInfoRVO rvo, ClientMediaType clientMediaType, LocalDateTime now,
			String sessionCstClsfCd, String cstId) throws RestException {
		String prdId = rvo.getPrdId();
		// 방송시간
		List<ProductWithBroadcastScheduleRVO> scheduleList = new ArrayList<ProductWithBroadcastScheduleRVO>(); 
		scheduleList = productDspDbMapper.selectBroadcastScheduleList(prdId, null);
		if(scheduleList != null && scheduleList.size() > 0) {
			rvo.setBroadcastScheduleList(scheduleList);
		} else {
			scheduleList = productDspDbMapper.selectNtftBroadcastScheduleList(prdId);
			rvo.setBroadcastScheduleList(scheduleList);
		}

		// 스케줄 하나 고름
		ProductWithBroadcastScheduleRVO chosenOne = chooseScheduleOne(rvo, now);
		if (chosenOne != null) {
			scheduleList = new ArrayList<ProductWithBroadcastScheduleRVO>(1);
			scheduleList.add(chosenOne);
			rvo.setBroadcastScheduleList(scheduleList);
		}

		// 상품속성에 따라 방송중이 아니면 판매불가 처리
		// 아직 판매중 상태이고, 방송중판매여부가 'Y': 방송 중에만 판매 가능한 상품인데 방송중이 아니면
//		if (rvo.isSellable() && YES.equals(rvo.getOnairSlYn()) && isBlank(brdSchdId)) {
//		if (YN_Y.equals(rvo.getOnairSlYn()) && CollectionUtils.isNotEmpty(scheduleList) && !rvo.isOnairOtherType()) {
		// KSHOPSR-11806 방송중판매상품 판매가능 여부 판매종료시간 or 방송종료 +1시간 기준으로 변경
		if (YN_Y.equals(rvo.getOnairSlYn()) && !rvo.isOnairOtherType()) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.FOR_SALE_BUT_OFF_AIR);
		}

		// KSHOPSR-2205 선물하기는 편성정보는 필요없음,  방송중 판매가능한 상품여부만 확인 
		if ((StringUtil.isEmpty(rvo.getPresentViewYN()) || YN_N.equals(rvo.getPresentViewYN()))) {
			// 소케줄이 있으면
			if (chosenOne != null) {
				rvo.setBrdSchdId(chosenOne.getBrdSchdId());
				// 해당 방송 스케줄로 다른 상품이 있는지 조회
				List<ProductWithBroadcastScheduleRVO> scheduleListBySchdId
						= productDspDbMapper.selectBroadcastScheduleList(null, chosenOne.getBrdSchdId());
				List<String> prdIdList = new LinkedList<>();
				for (ProductWithBroadcastScheduleRVO schedule : scheduleListBySchdId) {
					if (!schedule.getPrdId().equals(prdId)) {
						prdIdList.add(schedule.getPrdId());
					}
				}
				//함께 방송하는 상품(비대면)이 있는지 조회
				List<String> ntftScheduleListBySchdId = productDspDbMapper.getNftfBrdProductIdList(chosenOne.getBrdSchdId());
				if(ntftScheduleListBySchdId != null && ntftScheduleListBySchdId.size() > 0) {
					for (String prd : ntftScheduleListBySchdId) {
						if (!prd.equals(prdId)) {
							prdIdList.add(prd);
						}
					}
				}
			
				// 함께 방송중인 상품이 한 건이라도 있으면
				if (CollectionUtils.isNotEmpty(prdIdList)) {
					List<ProductWithRelevantInfoRVO> brotherList 
					        = getProductNoPromoMinimalList(prdIdList, clientMediaType, ImageSelectionType.FULL, now, sessionCstClsfCd, cstId, "PRDIDS");
					for (int i = 0; i < brotherList.size(); i++) {
						ProductWithRelevantInfoRVO ele = brotherList.get(i);
						// 판매중이 아니면 목록에서 제거
						if (!ele.isSellable()) {
							brotherList.remove(ele);
							i--;
						}
						// 이미지 처리 편성표 이미지와 마찬가지로 550 이미지 처리
						else {
							// 이미지가 1개 이상인 경우
							if(brotherList.get(i).getImageList() != null && brotherList.get(i).getImageList().size() > 0) {
								List<ProductImageDetailRVO> imgList = new ArrayList<ProductImageDetailRVO>();
								for(ProductImageDetailRVO imgDet:brotherList.get(i).getImageList()) {
									if(CodeConstants.IMG_CLSF_CD_BASE.equals(imgDet.getImgClsfCd()) && CodeConstants.IMG_SZ_CLSF_CD_550.equals(imgDet.getImgSzClsfCd())) {
										imgList.add(imgDet);
									}
								}
								if(imgList.size() > 0) {
									brotherList.get(i).setThumbnailList(imgList);
								}
							}
						}
					}
					if (brotherList != null && CollectionUtils.isNotEmpty(brotherList)) {
						rvo.setBroadcastBrotherList(brotherList);
					}
				}
			}
//			KSHOPSPR-1255 배송예정일 계산 수정
//			// 방송중, 아닐때( 일반상품 , 방송중이 아닌상태 )
//			String wrkTp = rvo.isOnairOtherType() ? "CNT" : "SPL";
//			String deliveryDay = "";
//			if ( rvo.isOnairOtherType() ) {
//				deliveryDay = productMainDbMapper.selectDeliveryDay(DateUtil.format(rvo.getOnairDate(), "yyyyMMdd"), rvo.getPrdId(), wrkTp);
//				
//				if ( deliveryDay != null ) {
//					rvo.setDeliveryDay(Integer.toString(deliveryDay.equals("1") ? Integer.parseInt(deliveryDay) + 2 : Integer.parseInt(deliveryDay) + 1));
//				}
//			}
//			else {
//				deliveryDay = productMainDbMapper.selectDeliveryDay(null, rvo.getPrdId(), wrkTp);
//				if ( deliveryDay != null ) {
//					rvo.setDeliveryDay(Integer.toString(Integer.parseInt(deliveryDay) + 1));
//				}
//			}
		}
			
	}

	/**
	 * 상품의 방송스케줄 중 우선순위에 따라 하나만 선택하고 나머지는 삭제
	 * 
	 * 우선순위(높은 순): - 현재 방송 - 예정 방송 중 가장 빠른 것 - 예정 방송 - 지난 방송 중 가장 최근 것 - 지난 방송
	 * 
	 * @param scheduleList 방송 스케줄 목록. 이 목록은 <b>반드시</b> 방송시작시간(BRD_BGN_DTM) 기준 오름차순 되어 있어야 한다.
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	private ProductWithBroadcastScheduleRVO chooseScheduleOne(ProductWithRelevantInfoRVO rvo, LocalDateTime now) {
	    ProductWithBroadcastScheduleRVO chosenOne = null;
	    List<ProductWithBroadcastScheduleRVO> scheduleList = rvo.getBroadcastScheduleList();

	    if (CollectionUtils.isNotEmpty(scheduleList)) {
	       List<ProductWithBroadcastScheduleRVO> pastList = new LinkedList<>();
	       List<ProductWithBroadcastScheduleRVO> futureList = new LinkedList<>();

	       for (int i = 0; i < scheduleList.size(); ++i) {
	          ProductWithBroadcastScheduleRVO ele = scheduleList.get(i);
	          LocalDateTime beginTime = convertToLocalDateTimeViaInstant(ele.getBrdBgnDtm());
	          LocalDateTime closeTime = convertToLocalDateTimeViaInstant(ele.getBrdClDtm());
	          LocalDateTime applyCloseTime = convertToLocalDateTimeViaInstant(ele.getSlClDtm());

	          if (now.isAfter(beginTime) && now.isBefore(applyCloseTime)) {
	             rvo.setOnairOtherType(true);
	             rvo.setOnairDate(ele.getBrdStdDate());

	             if (now.isAfter(beginTime) && now.isBefore(closeTime)) {
	                rvo.setOnair(true);
	                return ele;
	             }
	          }

	          // 지난 방송일 때
	          if (chosenOne == null && now.isAfter(closeTime)) {
	             pastList.add(ele);
	          }

	          // 예정 방송일 때
	          if (chosenOne == null && now.isBefore(beginTime)) {
	             futureList.add(ele);
	          }
	       }

	       // 지난 방송과 예정 방송이 존재 하는 경우 간격 체크
	       if(chosenOne == null && !futureList.isEmpty() && !pastList.isEmpty()) {
	          long beginTime = futureList.get(0).getBrdBgnDtm().getTime();
	          long closeTime = pastList.get(pastList.size() - 1).getBrdClDtm().getTime();
	          long nowTime = new Date().getTime();

	          // 방송 간격이 가까운 편성 정보 선택 (미래 방송 시간이 과거 방송시간보다 가까운 경우)
	          if(beginTime-nowTime < nowTime-closeTime) {
	             chosenOne = futureList.get(0);
	             rvo.setBroadcastScheduleDescription("방송예정");
	          } else {
	             chosenOne = pastList.get(pastList.size() - 1);
	             rvo.setBroadcastScheduleDescription("지난방송");
	          }

	       } else {
	          // 선택된 스케줄이 없으면 예정 방송 목록 탐색
	          if (chosenOne == null && !futureList.isEmpty()) {
	             // 가장 가까운 시간에 방송하는 스케줄 선택
	             chosenOne = futureList.get(0);
	             rvo.setBroadcastScheduleDescription("방송예정");
	          }
	          // 아직 선택된 스케줄이 없으면 지난 방송 목록 탐색
	          if (chosenOne == null && !pastList.isEmpty()) {
	             // 가장 마지막으로 방송했던 스케줄 선택
	             chosenOne = pastList.get(pastList.size() - 1);
	             rvo.setBroadcastScheduleDescription("지난방송");
	          }
	       }
	    }

	    return chosenOne;
	}

	/**
	 * java.util.Date -> java.time.LocalDateTime
	 * 
	 * @author removealot
	 * @since 2019. 1. 11.
	 * @param dateToConvert 변경할 날짜
	 * @return
	 */
	private static LocalDateTime convertToLocalDateTimeViaInstant(Date dateToConvert) {
		if (dateToConvert == null) {
			return null;
		}
		return dateToConvert.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
	
	/**
	 * 안전인증정보 세팅
	 * 
	 * @author mega
	 * @since 2019. 10. 25.
	 * @param rvo
	 */
	private void setProductSafetyInfo(ProductWithRelevantInfoRVO rvo) {
		List<String> prdIdList = new ArrayList<>();
		prdIdList.add(rvo.getPrdId());
		if (rvo.getPromotion() != null) {
			// 사은품이 있는지
			List<GiftPromotionRVO> giftPromotionRvoList = rvo.getPromotion().getGiftPromotionList();
			if (CollectionUtils.isNotEmpty(giftPromotionRvoList)) {
				for (GiftPromotionRVO promotion : giftPromotionRvoList) {
					for (GiftProductRVO product : promotion.getGiftProductList()) {
						prdIdList.add(product.getPrdId());
					}
				}
			}
			// 추가구성품이 있는지
			List<GiftPromotionRVO> addComponentsRvoList = rvo.getPromotion().getAddComponentsList();
			if (CollectionUtils.isNotEmpty(addComponentsRvoList)) {
				for (GiftPromotionRVO promotion : addComponentsRvoList) {
					for (GiftProductRVO product : promotion.getGiftProductList()) {
						prdIdList.add(product.getPrdId());
					}
				}
			}
		}
		ProductSafetyCertificationSVO svo = new ProductSafetyCertificationSVO();
		svo.setPrdIdList(prdIdList);
		rvo.setSafetyCertificationList(getProductSafetyInfo(svo));
	}
	
    @Override
    public List<ProductManualDetailRVO> getProductManualList(String prdId, ClientMediaType clientMediaType) {
        return productDspDbMapper.selectProductManualList(prdId, ProductCommonBusiness.chooseManualArticleCode(clientMediaType));
    }

	@Override
	public ProductManualDetailRVO getProductManual(String prdId, ClientMediaType clientMediaType) {
		ProductManualDetailRVO rvo
				= productDspDbMapper.selectProductManual(prdId, ProductCommonBusiness.chooseManualArticleCode(clientMediaType));
		return rvo;
	}

	@Override
	public boolean isResisteredWishlist(String prdId, String cstId) {
		return productMainDbMapper.selectWishlistCount(prdId, cstId) > 0;
	}

	@Override
	public List<ProductSearchwordDetailRVO> getProductSearchwordList(String prdId, String[] prdIds) {
		return productDspDbMapper.selectProductSearchwordList(prdId, prdIds);
	}
	
	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getGoodsAssessmentList(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO)
	 */
	@Override
	public PagingVO<GoodsAssessmentRVO> getGoodsAssessmentList(GoodsAssessmentListSVO svo) {
		PagingVO<GoodsAssessmentRVO> pagingVO = new PagingVO<>(svo, productMainDbMapper.getGoodsAssessmentListTotalCnt(svo));
		List<GoodsAssessmentRVO> rvo = productMainDbMapper.getGoodsAssessmentList(svo);

		for (GoodsAssessmentRVO prd : rvo) {
		    if("Y".equals(prd.getImgAttYn())) {
		        List<GoodsAssessmentImageDetailRVO> gdasImgList = productMainDbMapper.getGoodsAssessmentImageList(prd);
		        prd.setGoodsAssessmentImageDetailList(gdasImgList);
		    }
            if ("Y".equals(prd.getGfInclYn())) {
                prd.setGfList(productDspDbMapper.selectGfProductList(prd));
            }
        }
        pagingVO.setList(rvo);
		return pagingVO;
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getGoodsAssessment(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO)
	 */
	@Override
	public GoodsAssessmentRVO getGoodsAssessment(GoodsAssessmentSVO svo) {
		GoodsAssessmentRVO rvo = productMainDbMapper.getGoodsAssessment(svo);
		if (null != rvo) {
			productMainDbMapper.increaseInquiryCount(svo);
			if ("Y".equals(rvo.getGfInclYn())) {
				rvo.setGfList(productDspDbMapper.selectGfProductList(rvo));
			}
		}
		return rvo;
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductEvaluationScore(com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO)
	 */
	@Override
	public ProductEvaluationScoreRVO getProductEvaluationScore(ProductEvaluationScoreSVO svo) {
		return productMainDbMapper.getProductEvaluationScore(svo);
	}
	
	/**
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductEvaluationRatioScoreList(com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO)
	 * @author YSA
	 * @param svo
	 * @return 상품평 평점율 목록 조회
	 * @throws RestException
	 * @since 2022. 8. 2.
	 */
	@Override
	public List<ProductEvaluationScoreRVO> getProductEvaluationRatioScoreList(ProductEvaluationScoreSVO svo) {
		return productMainDbMapper.getProductEvaluationRatioScoreList(svo);
	}
	
	/**
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getMaxEvaluationRatioScoreCnt(com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO)
	 * @author YSA
	 * @param svo
	 * @return 상품평 최대 평점율의 평점 개수 조회
	 * @throws RestException
	 * @since 2022. 8. 2.
	 */
	@Override
	public ProductEvaluationScoreRVO getMaxEvaluationRatioScoreCnt(ProductEvaluationScoreSVO svo) {
		return productMainDbMapper.getMaxEvaluationRatioScoreCnt(svo);
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#saveGoodsAssessment(com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO)
	 */
	@Override
	public boolean saveGoodsAssessment(GoodsAssessmentSaveSVO svo) {
		LOG.info("saveGoodsAssessment svo: " + svo);
		
		svo.setGdasWrtgPntmTpCd(isNotBlank(svo.getGdasWrtgPntmTpCd()) ? svo.getGdasWrtgPntmTpCd() : "10");
		
		String gdasNo = null;
		ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo = new ProductEvaluationScoreSaveSVO();
		
		//KSHOPSR-4981 전시상품ID 조회
		String dpPrdId = productDspDbMapper.selectDisplayProductId(svo.getPrdId());
		boolean dpPrdYn = true; //대표상품 여부
		if(StringUtil.isNotEmpty(dpPrdId) && !svo.getPrdId().equals(dpPrdId)) {
			dpPrdYn = false;
		}

		//시스템ID set
        if ("001".equals(svo.getInstMdaTpCd())) {
            CommonUtil.setEcSystemId(svo);
        }else {
            CommonUtil.setMcSystemId(svo);
        }

		if (svo.getGoodsAssessmentImageDetailList() != null && svo.getGoodsAssessmentImageDetailList().size() > 0) {
			svo.setImgAttYn(YN_Y);
		} else {
			svo.setImgAttYn(YN_N);
		}

		if (isBlank(svo.getGdasNo())) {
			LOG.info(">>>saveGoodsAssessment addGoodsAssessment");
			// init gdas data
			svo.setBestGdasYn(YN_N);
			svo.setSpclDpYn(YN_N);
			svo.setInqCunt(0);
			svo.setRmdCunt(0);

			productMainDbMapper.addGoodsAssessment(svo);

			if(svo.getGdasScr() >= 0) {
			    // init prdEvalScr data
			    prdEvalScrSaveSvo.setPrdId(svo.getPrdId());
			    prdEvalScrSaveSvo.setGdasCunt(1);
			    prdEvalScrSaveSvo.setGdasSumScr(svo.getGdasScr());
		    	prdEvalScrSaveSvo.setDlvGdasCunt(svo.getDlvGdasScr() > 0 ? 1 : 0);
			    prdEvalScrSaveSvo.setDlvGdasSumScr(svo.getDlvGdasScr());
			    prdEvalScrSaveSvo.setInstprId(svo.getInstprId());
			    prdEvalScrSaveSvo.setMdfprId(svo.getMdfprId());
			    
			    productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
			    
			    // 등록 상품평이 전시상품코드로 상품평점 추가 업데이트
			    if(!dpPrdYn) {
			    	prdEvalScrSaveSvo.setPrdId(dpPrdId);
			    	
			    	productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
			    }
			}

			if(svo.getProductEvaluationItemList() != null && svo.getProductEvaluationItemList().size() > 0) {
				for(int i=0; i<svo.getProductEvaluationItemList().size(); i++) {
					ProductEvaluationItemSVO prdEvalItemSvo = new ProductEvaluationItemSVO();
					
					prdEvalItemSvo = svo.getProductEvaluationItemList().get(i);
					prdEvalItemSvo.setPrdId(svo.getPrdId());
					prdEvalItemSvo.setGdasNo(svo.getGdasNo());
					prdEvalItemSvo.setCstId(svo.getCstId());
					prdEvalItemSvo.setOrdId(svo.getOrdId());
					prdEvalItemSvo.setOrdSeq(svo.getOrdSeq());
					prdEvalItemSvo.setInstprId(svo.getInstprId());
					prdEvalItemSvo.setMdfprId(svo.getMdfprId());
					
					// KSHOPSR-7349 상품평가내역 저장 (상품평별 평가항목 정보 저장)
					productMainDbMapper.insertProductEvaluationItemInfo(prdEvalItemSvo);
					
					// KSHOPSR-7349 상품평가항목점수집계 저장 (평가항목별 합계 건수 저장)
					productMainDbMapper.saveProductEvaluationItemSummary(prdEvalItemSvo);
				}
			}
			
		} else { /** 상품평 수정(상품상세에서 상품평 수정시) */
			LOG.info(">>>>saveGoodsAssessment modifyGoodsAssessment");
			GoodsAssessmentModifySVO modifySvo = new GoodsAssessmentModifySVO();
			modifySvo.setGdasNo(svo.getGdasNo());
			modifySvo.setGdasCnn(svo.getGdasCnn());
			modifySvo.setGdasScr(svo.getGdasScr());
			modifySvo.setDlvGdasScr(svo.getDlvGdasScr());
			modifySvo.setDelYn(svo.getDelYn());
			productMainDbMapper.modifyGoodsAssessment(modifySvo);
			
	        if(svo.getGdasScr() >= 0) {
	            
	            prdEvalScrSaveSvo.setPrdId(svo.getPrdId());
	            prdEvalScrSaveSvo.setGdasCunt(0);
//	            prdEvalScrSaveSvo.setGdasSumScr(svo.getGdasScr()-svo.getPreGdasScr());
	            prdEvalScrSaveSvo.setDlvGdasCunt(0);
//			    prdEvalScrSaveSvo.setDlvGdasSumScr(svo.getDlvGdasScr()-svo.getPreDlvGdasScr());
	            prdEvalScrSaveSvo.setInstprId(svo.getInstprId());
	            prdEvalScrSaveSvo.setMdfprId(svo.getMdfprId());
	            productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
	            
	            // 등록 상품평이 전시상품코드로 상품평점 추가 업데이트
			    if(!dpPrdYn) {
			    	prdEvalScrSaveSvo.setPrdId(dpPrdId);
			    	
			    	productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
			    }
	        }
			
			if(svo.getProductEvaluationItemList() != null && svo.getProductEvaluationItemList().size() > 0) {
				for(int i=0; i<svo.getProductEvaluationItemList().size(); i++) {
					ProductEvaluationItemSVO prdEvalItemSvo = new ProductEvaluationItemSVO();
					
					prdEvalItemSvo = svo.getProductEvaluationItemList().get(i);
					prdEvalItemSvo.setPrdId(svo.getPrdId());
					prdEvalItemSvo.setGdasNo(svo.getGdasNo());
					prdEvalItemSvo.setCstId(svo.getCstId());
					prdEvalItemSvo.setOrdId(svo.getOrdId());
					prdEvalItemSvo.setOrdSeq(svo.getOrdSeq());
					prdEvalItemSvo.setInstprId(svo.getInstprId());
					prdEvalItemSvo.setMdfprId(svo.getMdfprId());
					
					if(prdEvalItemSvo.getOrgPrdEvalArcDtlSeq() == 0) {
						// 평가항목이 등록시에는 존재하지 않다가 수정시에 존재하는 경우 신규 등록
						productMainDbMapper.insertProductEvaluationItemInfo(prdEvalItemSvo);
					} else {
						productMainDbMapper.updateProductEvaluationItemInfo(prdEvalItemSvo);	
					}
					
					// KSHOPSR-7349 상품평가항목점수집계 저장 (평가항목별 합계 건수 저장)
					productMainDbMapper.saveProductEvaluationItemSummary(prdEvalItemSvo);
					
					// KSHOPSR-7349 변경 전의 상품평가항목점수집계 저장 (평가항목별 합계 건수 저장)
					if(prdEvalItemSvo.getOrgPrdEvalArcDtlSeq() != 0 && prdEvalItemSvo.getPrdEvalArcDtlSeq() != prdEvalItemSvo.getOrgPrdEvalArcDtlSeq()) {
						ProductEvaluationItemSVO orgPrdEvalItemSvo = new ProductEvaluationItemSVO();
						
						orgPrdEvalItemSvo = svo.getProductEvaluationItemList().get(i);
						orgPrdEvalItemSvo.setPrdId(svo.getPrdId());
						orgPrdEvalItemSvo.setGdasNo(svo.getGdasNo());
						orgPrdEvalItemSvo.setInstprId(svo.getInstprId());
						orgPrdEvalItemSvo.setMdfprId(svo.getMdfprId());
						orgPrdEvalItemSvo.setPrdEvalArcSeq(svo.getProductEvaluationItemList().get(i).getPrdEvalArcSeq());
						orgPrdEvalItemSvo.setPrdEvalArcDtlSeq(svo.getProductEvaluationItemList().get(i).getOrgPrdEvalArcDtlSeq());
						
						productMainDbMapper.saveProductEvaluationItemSummary(orgPrdEvalItemSvo);
					}
				}
			}
		}

		// KSHOPSR-7349 유용한 점수 정산(컨텐츠 수 + 이미지 갯수 등의 기준으로 상품평별 점수 산정)
		productMainDbMapper.setProductEvaluationRmdScore(svo);
		
		gdasNo = svo.getGdasNo();

		if (svo.getGoodsAssessmentImageDetailList() != null && svo.getGoodsAssessmentImageDetailList().size() > 0) {
			int index = 1;

			for (GoodsAssessmentImageDetailSaveSVO imgSvo : svo.getGoodsAssessmentImageDetailList()) {
				imgSvo.setGdasNo(gdasNo);
				imgSvo.setGdasImgNo(String.valueOf(index));
				imgSvo.setPrdId(svo.getPrdId());
				imgSvo.setDpPrfrRn(index);
				imgSvo.setInstprId(svo.getInstprId());
				imgSvo.setMdfprId(svo.getMdfprId());

				productMainDbMapper.saveGoodsAssessmentImageDetail(imgSvo);
				index++;
			}
		}
		
		// KSHOPSR-7349 한달 사용평인 경우 적립되지 않도록 처리 
		if(!svo.getGdasWrtgPntmTpCd().equals("20")) {
			EntryCustomerSaveSVO gdasSvo = new EntryCustomerSaveSVO();
			gdasSvo.setCstId(svo.getCstId());
			gdasSvo.setOrdId(svo.getOrdId());
			gdasSvo.setPrdId(svo.getPrdId());
			gdasSvo.setDpPrdId(dpPrdId);
			gdasSvo.setUntSeq(svo.getUntSeq());
			gdasSvo.setPrdCont(1);
			gdasSvo.setPrdPc(new BigDecimal(StringUtils.isEmpty(svo.getPrdPc())?"0":svo.getPrdPc()));
			gdasSvo.setInstprId(svo.getInstprId());
			gdasSvo.setMdfprId(svo.getMdfprId());
			gdasSvo.setInstMdaTpCd(svo.getInstMdaTpCd());
			gdasSvo.setImgAttYn(svo.getImgAttYn());
			gdasSvo.setOrdSeq(svo.getOrdSeq());    // 상품평 응모 데이터 입력 시 주문 일련번호 추가  2020-03-19 by Andrew Kim
			gdasSvo.setSrcngMdaTpCd(svo.getSrcngMdaTpCd());
			gdasSvo.setOrdDtm(svo.getOrdDtm());
			
			promotionService.insertGdasPromotion(gdasSvo);
		}

		return true;
	}

	@Override
	public boolean modifyGoodsAssessment(GoodsAssessmentModifySVO svo) {
		svo.setGdasWrtgPntmTpCd(isNotBlank(svo.getGdasWrtgPntmTpCd()) ? svo.getGdasWrtgPntmTpCd() : "10");
		
		//KSHOPSR-4981 전시상품ID 조회
		String dpPrdId = productDspDbMapper.selectDisplayProductId(svo.getPrdId());
		boolean dpPrdYn = true; //대표상품 여부
		if(StringUtil.isNotEmpty(dpPrdId) && !svo.getPrdId().equals(dpPrdId)) {
			dpPrdYn = false;
		}
		
	    //시스템ID set
        if ("001".equals(svo.getInstMdaTpCd())) {
            CommonUtil.setEcSystemId(svo);
        }else {
            CommonUtil.setMcSystemId(svo);
        }
        
        // 상품평 수정시 기존에 이미지가 등록된경우 이미지 수정없이 상품평내용만 변경했을때 getGoodsAssessmentImageDetailList 값은 null, 이미지가 없다라고 판단하여 'imgAttYn='N'으로 update침 
        // 웹에서 호출당시 imgAttYn값을 전달해주므로 해당값도 같이 보도록 수정 
        if ((svo.getGoodsAssessmentImageDetailList() != null && svo.getGoodsAssessmentImageDetailList().size() > 0) || YN_Y.equals(svo.getImgAttYn())) {
			svo.setImgAttYn(YN_Y);
		} else {
			svo.setImgAttYn(YN_N);
		}
        
        productMainDbMapper.modifyGoodsAssessment(svo);
        
        if(svo.getGdasScr() >= 0) {
            ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo = new ProductEvaluationScoreSaveSVO();
            
            prdEvalScrSaveSvo.setPrdId(svo.getPrdId());
//            prdEvalScrSaveSvo.setGdasCunt(0);
//            prdEvalScrSaveSvo.setGdasSumScr(svo.getGdasScr()-svo.getPreGdasScr());
//            prdEvalScrSaveSvo.setDlvGdasCunt(0);
//		    prdEvalScrSaveSvo.setDlvGdasSumScr(svo.getDlvGdasScr()-svo.getPreDlvGdasScr());
            prdEvalScrSaveSvo.setInstprId(svo.getInstprId());
            prdEvalScrSaveSvo.setMdfprId(svo.getMdfprId());
            productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
            
            // 등록 상품평이 전시상품코드로 상품평점 추가 업데이트
		    if(!dpPrdYn) {
		    	prdEvalScrSaveSvo.setPrdId(dpPrdId);
		    	
		    	productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
		    }
        }
        
        if(svo.getProductEvaluationItemList() != null && svo.getProductEvaluationItemList().size() > 0) {
			for(int i=0; i<svo.getProductEvaluationItemList().size(); i++) {
				ProductEvaluationItemSVO prdEvalItemSvo = new ProductEvaluationItemSVO();
				
				prdEvalItemSvo = svo.getProductEvaluationItemList().get(i);
				prdEvalItemSvo.setPrdId(svo.getPrdId());
				prdEvalItemSvo.setGdasNo(svo.getGdasNo());
				prdEvalItemSvo.setCstId(svo.getCstId());
				prdEvalItemSvo.setOrdId(svo.getOrdId());
				prdEvalItemSvo.setOrdSeq(svo.getOrdSeq());
				prdEvalItemSvo.setInstprId(svo.getInstprId());
				prdEvalItemSvo.setMdfprId(svo.getMdfprId());
				
				
				// KSHOPSR-7349 상품평가내역 저장 (상품평별 평가항목 정보 저장)
				if(prdEvalItemSvo.getOrgPrdEvalArcDtlSeq() == 0) {
					// 평가항목이 등록시에는 존재하지 않다가 수정시에 존재하는 경우 신규 등록
					productMainDbMapper.insertProductEvaluationItemInfo(prdEvalItemSvo);
				} else {
					productMainDbMapper.updateProductEvaluationItemInfo(prdEvalItemSvo);	
				}
				
				// KSHOPSR-7349 상품평가항목점수집계 저장 (평가항목별 합계 건수 저장)
				productMainDbMapper.saveProductEvaluationItemSummary(prdEvalItemSvo);
				
				// KSHOPSR-7349 변경 전의 상품평가항목점수집계 저장 (평가항목별 합계 건수 저장)
				if(prdEvalItemSvo.getOrgPrdEvalArcDtlSeq() != 0 && prdEvalItemSvo.getPrdEvalArcDtlSeq() != prdEvalItemSvo.getOrgPrdEvalArcDtlSeq()) {
					ProductEvaluationItemSVO orgPrdEvalItemSvo = new ProductEvaluationItemSVO();
					
					orgPrdEvalItemSvo = svo.getProductEvaluationItemList().get(i);  
					orgPrdEvalItemSvo.setPrdId(svo.getPrdId());
					orgPrdEvalItemSvo.setGdasNo(svo.getGdasNo());
					orgPrdEvalItemSvo.setInstprId(svo.getInstprId());
					orgPrdEvalItemSvo.setMdfprId(svo.getMdfprId());
					orgPrdEvalItemSvo.setPrdEvalArcSeq(svo.getProductEvaluationItemList().get(i).getPrdEvalArcSeq());
					orgPrdEvalItemSvo.setPrdEvalArcDtlSeq(svo.getProductEvaluationItemList().get(i).getOrgPrdEvalArcDtlSeq());
					
					productMainDbMapper.saveProductEvaluationItemSummary(orgPrdEvalItemSvo);
				}
			}
		}
        
        if (svo.getDeleteGdasImageList() != null && svo.getDeleteGdasImageList().size() > 0) {
            int i = 0;
            
            for (GoodsAssessmentImageDetailSaveSVO imgSvo : svo.getDeleteGdasImageList()) {
                imgSvo.setGdasNo(svo.getGdasNo());
                imgSvo.setPrdId(svo.getPrdId());
                imgSvo.setGdasImgNo(svo.getDeleteGdasImageList().get(i).getGdasImgNo());
                
                productMainDbMapper.deleteGoodsAssessmentImage(imgSvo);

                i++;
            }
        }
        
        if (svo.getGoodsAssessmentImageDetailList() != null && svo.getGoodsAssessmentImageDetailList().size() > 0) {
            int gdasImgNo = productDspDbMapper.findGoodsAssessmentImageNo(svo);
            
            for (GoodsAssessmentImageDetailSaveSVO imgSvo : svo.getGoodsAssessmentImageDetailList()) {
                imgSvo.setGdasNo(svo.getGdasNo());
                imgSvo.setGdasImgNo(String.valueOf(++gdasImgNo));
                imgSvo.setPrdId(svo.getPrdId());
                imgSvo.setDpPrfrRn(gdasImgNo);
                imgSvo.setInstprId(svo.getInstprId());
                imgSvo.setMdfprId(svo.getMdfprId());
                
                productMainDbMapper.saveGoodsAssessmentImageDetail(imgSvo);
            }
        }
        
        GoodsAssessmentSaveSVO rmdSvo = new GoodsAssessmentSaveSVO();
	    rmdSvo.setCstId(svo.getCstId());
	    rmdSvo.setPrdId(svo.getPrdId());
	    rmdSvo.setGdasNo(svo.getGdasNo());
	    
		// KSHOPSR-7349 유용한 점수 정산(컨텐츠 수 + 이미지 갯수 등의 기준으로 상품평별 점수 산정)
		productMainDbMapper.setProductEvaluationRmdScore(rmdSvo);
		
		// KSHOPSR-7349 한달 사용평인 경우 적립되지 않도록 처리 
		if(!svo.getGdasWrtgPntmTpCd().equals("20")) {
			EntryCustomerSaveSVO gdasSvo = new EntryCustomerSaveSVO();
			gdasSvo.setCstId(svo.getCstId());
			gdasSvo.setOrdId(svo.getOrdId());
			gdasSvo.setPrdId(svo.getPrdId());
			gdasSvo.setDpPrdId(dpPrdId);
			gdasSvo.setUntSeq(svo.getUntSeq());
			gdasSvo.setPrdCont(1);
			gdasSvo.setPrdPc(new BigDecimal(StringUtils.isEmpty(svo.getPrdPc())?"0":svo.getPrdPc()));
			gdasSvo.setInstprId(svo.getInstprId());
			gdasSvo.setMdfprId(svo.getMdfprId());
			gdasSvo.setInstMdaTpCd(svo.getInstMdaTpCd());
			gdasSvo.setImgAttYn(svo.getImgAttYn());
			gdasSvo.setOrdSeq(svo.getOrdSeq());    // 상품평 응모 데이터 입력 시 주문 일련번호 추가  2020-03-19 by Andrew Kim
			gdasSvo.setSrcngMdaTpCd(svo.getSrcngMdaTpCd());
			gdasSvo.setOrdDtm(svo.getOrdDtm());
			
			promotionService.insertGdasPromotion(gdasSvo);
		}
        
		return true;
	}

	@Override
	public Integer getGoodsAssessmentCount(GoodsAssessmentListSVO svo) {
		return productMainDbMapper.getGoodsAssessmentListTotalCnt(svo);
	}
	
    @Override
    public boolean removeGoodsAssessment(GoodsAssessmentRemoveSVO svo) {
    	//KSHOPSR-4981 전시상품ID 조회
    	String dpPrdId = productDspDbMapper.selectDisplayProductId(svo.getPrdId());
		boolean dpPrdYn = true; //대표상품 여부
		if(StringUtil.isNotEmpty(dpPrdId) && !svo.getPrdId().equals(dpPrdId)) {
			dpPrdYn = false;
		}
    	
        //시스템ID set
        if ("001".equals(svo.getInstMdaTpCd())) {
            CommonUtil.setEcSystemId(svo);
        }else {
            CommonUtil.setMcSystemId(svo);
        }
        
        ProductEvaluationItemSVO evalSvo = new ProductEvaluationItemSVO();
        
        evalSvo.setPrdId(svo.getPrdId());
        evalSvo.setGdasNo(svo.getGdasNo());
        evalSvo.setCstId(svo.getCstId());
        evalSvo.setMdfprId(svo.getMdfprId());
        
        List<ProductEvaluationItemSummaryRVO> evalSvoList = productMainDbMapper.getGdasProductEvaluationItemList(evalSvo);
        
        int targetCnt = productMainDbMapper.removeGoodsAssessment(svo);
        
        if(targetCnt > 0) {
        	if(evalSvoList.size() > 0) {
            	for(int i=0; i<evalSvoList.size(); i++) {
                	evalSvo.setPrdEvalArcSeq(evalSvoList.get(i).getPrdEvalArcSeq());
                	evalSvo.setPrdEvalArcDtlSeq(evalSvoList.get(i).getPrdEvalArcDtlSeq());
                	
                	// KSHOPSR-7349 상품평가항목점수집계 변경
                	productMainDbMapper.saveProductEvaluationItemSummary(evalSvo);
                }
            }
            ProductEvaluationScoreSaveSVO prdEvalScrSaveSvo = new ProductEvaluationScoreSaveSVO();
            
            prdEvalScrSaveSvo.setPrdId(svo.getPrdId());
//            prdEvalScrSaveSvo.setGdasCunt(1);
//            prdEvalScrSaveSvo.setGdasSumScr(svo.getGdasScr());
//            prdEvalScrSaveSvo.setDlvGdasCunt(svo.getDlvGdasScr() == 0 ? 0 : 1);
//            prdEvalScrSaveSvo.setDlvGdasSumScr(svo.getDlvGdasScr());
            prdEvalScrSaveSvo.setInstprId(svo.getInstprId());
            prdEvalScrSaveSvo.setMdfprId(svo.getMdfprId());
            
            // 상품평가점수집계 삭제
            productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
            
            // 등록 상품평이 전시상품코드로 상품평점 제거
    	    if(!dpPrdYn) {
    	    	prdEvalScrSaveSvo.setPrdId(dpPrdId);
    	    	
    	    	// 상품평가점수집계 삭제
    	    	productMainDbMapper.saveProductEvaluationScore2(prdEvalScrSaveSvo);
    	    }
    	    
    	    GoodsAssessmentSaveSVO rmdSvo = new GoodsAssessmentSaveSVO();
    	    rmdSvo.setCstId(svo.getCstId());
    	    rmdSvo.setPrdId(svo.getPrdId());
    	    rmdSvo.setGdasNo(svo.getGdasNo());
    	    
    		// KSHOPSR-7349 유용한 점수 정산(컨텐츠 수 + 이미지 갯수 등의 기준으로 상품평별 점수 산정)
    		productMainDbMapper.setProductEvaluationRmdScore(rmdSvo);
    		
    		return true;
        } else {
        	return false;
        }
    }

    /**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductInquiryList(com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO)
	 */
	@Override
	public PagingVO<ProductInquiryRVO> getProductInquiryList(ProductInquirySVO svo) {
		// 상품문의 SR분류 세팅
		svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
		svo.setSrMclsId(PRD_INQY_SR_MCLS_ID);
		// 답변조회를 위한 SR처리상태코드 세팅
		// svo.setSrPgsStsCd(SR_HNG_STS_COMPLETE);
		// 삭제여부 조건값이 없으면 'N' 으로 세팅
		if (isBlank(svo.getDelYn())) {
			svo.setDelYn(YN_N);
		}

		PagingVO<ProductInquiryRVO> pagingVO = new PagingVO<>(svo, productMainDbMapper.getProductInquiryListTotalCnt(svo));
		List<ProductInquiryRVO> inquiryList = productMainDbMapper.getProductInquiryList(svo);
		for (ProductInquiryRVO ele : inquiryList) {
		    if ("900".equals(ele.getSrPgsStsCd()) && ele.getSrHngSttCnnAnswer() != null) {
		        ele.setSrHngSttCnnAnswer(
		            ele.getSrHngSttCnnAnswer().replaceAll("(\\r\\n|\\r|\\n|\\n\\r)", "<br>")
		        );
		    }
		}
        pagingVO.setList(inquiryList);

		return pagingVO;
	}

	@Override
	public int getProductInquiryCnt(ProductInquirySVO svo) {
		// 상품문의 SR분류 세팅
		svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
		svo.setSrMclsId(PRD_INQY_SR_MCLS_ID);
		// 삭제여부 조건값이 없으면 'N' 으로 세팅
		if (isBlank(svo.getDelYn())) {
			svo.setDelYn(YN_N);
		}
		int prdInqyCnt = productMainDbMapper.getProductInquiryListTotalCnt(svo);
		return prdInqyCnt;
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductPrice(java.lang.String, java.lang.String)
	 */
	@Override
	public String getApplySaleMediaType(String prdId, String slMdaTpCd) {
		List<String> slMdaTpCdList = productDspDbMapper.getSaleMediaType(prdId);

		if (slMdaTpCdList.contains(slMdaTpCd)) {
			return slMdaTpCd;
		} else {
			switch (slMdaTpCd) {
				case SL_MDA_TP_CD_61:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_65)) {
						return SL_MDA_TP_CD_65;
					} else if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
				case SL_MDA_TP_CD_65:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_61)) {
						return SL_MDA_TP_CD_61;
					} else if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
				default:
					if (slMdaTpCdList.contains(SL_MDA_TP_CD_01)) {
						return SL_MDA_TP_CD_01;
					} else {
						return SL_MDA_TP_CD_70;
					}
			}
		}
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductSummaryInfo(java.lang.Object)
	 */
	@Override
	public List<ProductSummaryRVO> getProductSummaryList(ProductSummarySVO productSvo) {
		
		List<ProductSummaryRVO>		result 		= new ArrayList<ProductSummaryRVO>();
		
		productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
		
		if (!StringUtils.isEmpty(productSvo.getBrdSchdId()) || !StringUtils.isEmpty(productSvo.getBrdSchdIds()) || !StringUtils.isEmpty(productSvo.getPrdId()) || productSvo.getPrdIds().size() > 0) {
			
			result 	= productEtcDspDbMapper.getProductSummaryList(productSvo);
			
		}
		
		return result;
	}
	
	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductSummaryListByPrdIds(ProductSummarySVO)
	 */
	@Override
	public List<ProductSummaryRVO> getProductSummaryListByPrdIds(ProductSummarySVO productSvo) {
		
		List<ProductSummaryRVO> result = new ArrayList<ProductSummaryRVO>();
		
		productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
		
		if (productSvo.getPrdIds().size() > 0) {
			result 	= productEtcDspDbMapper.getProductSummaryListByPrdIds(productSvo);
		}
		return result;
	}

    /**
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     * 
     * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductSummaryInfoList(java.lang.Object)
     */
    @Override
    public List<ProductSummaryRVO> getProductSummaryInfoList(ProductSummarySVO productSvo) {
        
        List<ProductSummaryRVO>     result      = new ArrayList<ProductSummaryRVO>();
        
        productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
        
        if (!StringUtils.isEmpty(productSvo.getBrdSchdId()) || !StringUtils.isEmpty(productSvo.getPrdId()) || productSvo.getPrdIds().size() > 0) {
            
            result  = productEtcDspDbMapper.getProductSummaryInfoList(productSvo);
            
            //KSHOPSR-2887 청구할인 혜택 표기 시 기준가 적용
            for(ProductSummaryRVO productSummary : result) {
                BigDecimal mcLsDsnPc = productSummary.getPriceSummary().getMcLsDsnPc();
                BigDecimal iosLsDsnPc = productSummary.getPriceSummary().getIosLsDsnPc();
                BigDecimal andrdLsDsnPc = productSummary.getPriceSummary().getAndrdLsDsnPc();
                
                String mcAllCardEventTpCd = productSummary.getPromotionSummary().getMcAllCardEventTpCd();
                String iosAllCardEventTpCd = productSummary.getPromotionSummary().getIosAllCardEventTpCd();
                String andrdAllCardEventTpCd = productSummary.getPromotionSummary().getAndrdAllCardEventTpCd();
                
                if("30".equals(mcAllCardEventTpCd) || "30".equals(iosAllCardEventTpCd) || "30".equals(andrdAllCardEventTpCd)) {
                    if(mcLsDsnPc.compareTo(new BigDecimal(50000)) < 1) {
                        productSummary.getPromotionSummary().setMcAllCardEventTpCd("");
                    }
                    if(iosLsDsnPc.compareTo(new BigDecimal(50000)) < 1) {
                        productSummary.getPromotionSummary().setIosAllCardEventTpCd("");
                    }
                    if(andrdLsDsnPc.compareTo(new BigDecimal(50000)) < 1) {
                        productSummary.getPromotionSummary().setAndrdAllCardEventTpCd("");
                    }
                }
            }
        }
        
        return result;
    }

    /**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getRecommendProductList()
	 */
	@Override
	public List<ProductSummaryRVO> getRecommendProductList() {
		List<String> prdIds = productEtcDspDbMapper.getRecommendProductIds();

		ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setPrdIds(prdIds);

		return this.getProductSummaryList(productSvo);
	}

	@Override
	public void adjustBroadcastNotificationContorllerSequence(String cstId, ProductWithRelevantInfoRVO product) {
		// 방송 알림 설정 조회
		product.setBrdNtfcCtlSeq(productDspDbMapper.selectBroadcastNotificationControlSequence(cstId, product.getPrdId()));
	}

	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getBestProductList()
	 */
	@Override
	public PagingVO<ProductWithRelevantInfoRVO> getBestProductList(BestProductSVO svo) throws RestException {
	    PagingVO<ProductWithRelevantInfoRVO> pagingVO= null;
	    List<String> prdIds = null;
	    if(StringUtil.isEmpty(svo.getCtgrCdId())) {
	        int totalCount = productEtcDspDbMapper.getBestProductTotalCount(svo);
	        pagingVO = new PagingVO<>(svo, (totalCount > 100 ? 100 : totalCount));
	        prdIds = productEtcDspDbMapper.getBestProductPrdIds(svo);
	    } else {
	        int totalCount = productDspDbMapper.getCategoryBestProductTotalCount();
            pagingVO = new PagingVO<>(svo, (totalCount > 100 ? 100 : totalCount));
            prdIds = productDspDbMapper.getCategoryBestProductPrdIds(svo);
	    }
	    LocalDateTime now = LocalDateTime.now();
	    List<ProductWithRelevantInfoRVO> list = null;
	    if(null != prdIds && prdIds.size() > 0) {
	        list = this.getProductMinimalList(prdIds, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), ImageSelectionType.THUMBNAIL_ONLY, now, svo.getSessionCstClsfCd(), svo.getCstId());
	        pagingVO.setList(list);
	    }
	    
		return pagingVO;
	}
	
	@Override
	public PagingVO<ProductSummaryRVO> getBestProductSummaryList(BestProductSVO svo) throws RestException {
//	    정렬변경
		PagingVO<ProductSummaryRVO> pagingVO = null;
        CategoryWithProductSVO productSvo = new CategoryWithProductSVO();
        
        // set paging value
        productSvo.setCurrentPage(svo.getCurrentPage());
        productSvo.setRowsPerList(svo.getRowsPerList());
        productSvo.setRowsPerPage(svo.getRowsPerPage());
        // set parameter value
        productSvo.setCstId(svo.getCstId());
        productSvo.setCtgrCdId(svo.getCtgrCdId());
        productSvo.setBroadcast(svo.isBroadcast());
        productSvo.setExpoMmrClsfCd(org.apache.commons.lang3.StringUtils.defaultIfEmpty(svo.getExpoMmrClsfCd(), EXPO_MMR_CLSF_CD_001));
		productSvo.setGradeExpoMmrClsfCd(GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), svo.getExpoMmrClsfCd()).getCode());
		productSvo.setExpoMdaTpCd(svo.getExpoMdaTpCd());
		productSvo.setMinPrice(svo.getMinPrice());
		productSvo.setMaxPrice(svo.getMaxPrice());

        if(StringUtil.isEmpty(svo.getCtgrCdId()) || "01".equals(svo.getCtgrCdId()) || "61".equals(svo.getCtgrCdId())) {
            int totalCount = productEtcDspDbMapper.getBestProductTotalCount(svo);
            pagingVO = new PagingVO<>(svo, (totalCount > 100 ? 100 : totalCount));
            productSvo.setPrdListType("bestWithoutCategory");
            List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(productSvo);
            pagingVO.setList(productList);
        } else {
            int totalCount = productEtcDspDbMapper.getCategoryBestProductTotalCount(svo);
            pagingVO = new PagingVO<>(svo, (totalCount > 100 ? 100 : totalCount));
            productSvo.setPrdListType("bestWithCategory");
            List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(productSvo);
            pagingVO.setList(productList);
        }
        
        return pagingVO;
	}
	
	@Override 
	public PagingVO<ProductSummaryRVO> getBestProductSummaryListForSix(CategoryWithProductSVO svo) throws RestException {
		PagingVO<ProductSummaryRVO> pagingVO = null;
        if(svo.getCtgrCdIds() == null || svo.getCtgrCdIds().size() < 1) {
        	return pagingVO;
        }
        // set parameter value
        svo.setBroadcast(svo.isBroadcast());
        svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
        
        pagingVO = new PagingVO<>(svo, 6);
        svo.setPrdListType("bestWithCategoryForSix");
        List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
        pagingVO.setList(productList);
        
        return pagingVO;
	}
	
	@Override 
	public List<ProductWithRelevantInfoRVO> getInquiryPrdRmdList(RecommendproductSVO svo) throws RestException {
		List<String> prdIds = productDspDbMapper.getInquiryPrdRmdList(svo);
		List<ProductWithRelevantInfoRVO> rvo = new ArrayList<ProductWithRelevantInfoRVO>();

		if(prdIds != null && prdIds.size() > 0) {
			LocalDateTime now = LocalDateTime.now();
			ImageSelectionType imageSelectionType = svo.getClientMediaType().equals(EC) ? ImageSelectionType.FULL : ImageSelectionType.THUMBNAIL_ONLY;
			rvo = getProductMinimalList(prdIds, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), imageSelectionType, now, svo.getSessionCstClsfCd(), svo.getCstId());
		}
		return rvo;
	}
	
	@Override
	public List<ProductWithRelevantInfoRVO> getPurchasePrdRmdList(RecommendproductSVO svo) throws RestException {
		List<String> prdIds = productDspDbMapper.getPurchasePrdRmdList(svo);
		List<ProductWithRelevantInfoRVO> rvo = new ArrayList<ProductWithRelevantInfoRVO>();

		if(prdIds != null && prdIds.size() > 0) {
			LocalDateTime now = LocalDateTime.now();
			ImageSelectionType imageSelectionType = svo.getClientMediaType().equals(EC) ? ImageSelectionType.FULL : ImageSelectionType.THUMBNAIL_ONLY;
			rvo = getProductMinimalList(prdIds, ClientMediaType.valueOfIAESafe(svo.getClientMediaType()), imageSelectionType, now, svo.getSessionCstClsfCd(), svo.getCstId());
		}
		return rvo;
	}
	
	@Override
	public List<ProductSummaryRVO> getCategoryProductSummaryList(CategoryWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		return productList;
	}
	
	@Override
	public List<ProductSummaryRVO> getCornerItemProductSummaryList(CornerItemWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		
		productList.stream().forEach(prd ->{
    		/* KSHOPSR-6403 상품명 특수문자 치환 */
    		prd.setPrdNm(StringUtil.unEscapeString(prd.getPrdNm()));
    		prd.setMobPrdNm(StringUtil.unEscapeString(prd.getMobPrdNm()));
    	});
		
		return productList;
	}
	
	@Override
	public List<ProductSummaryRVO> getTimeDealProductSummaryList(TimeDealWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		return productList;
	}
	
	@Override
	public List<ProductSummaryRVO> getPriceBestForGiftProductSummaryList(PriceBestForGiftWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		return productList;
	}
	
	@Override
	public List<ProductSummaryRVO> getSpecialplanProductSummaryList(SpecialplanWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		return productList;
	}

	@Override
	public boolean addFaultRegistrationReport(ProductFaultregistrationReportSVO svo) {
		return productMainDbMapper.insertProductFaultRegistrationReportMaster(svo) > 0;
	}
	
	@Override
	public List<ProductSafetyCertificationRVO> getProductSafetyInfo(ProductSafetyCertificationSVO svo) {
		return productDspDbMapper.getProductSafetyInfo(svo);
	}
	
	/**
	 * 상품 주문 건수 조회
	 */
	@Override
    public List<ProductSummaryRVO> getOrderCountList(ProductSummarySVO svo) {
        return productMainDbMapper.getOrderCountList(svo);
    }

	@Override
	public int getGoodsAssessmentCnt(GoodsAssessmentSaveSVO svo) {
		return productMainDbMapper.getGoodsAssessmentCnt(svo);
	}
	
	public void deliveryDay(ProductWithRelevantInfoRVO rvo) {
		LocalDate deliveryDay = null;

		// 단품seq 조회
		if(rvo.getUnitList() != null && rvo.getUnitList().size() > 0) {
			String untSeq = "";
			String firstUntSeq = "";
			for(UnitProductWithStockRVO unit:rvo.getUnitList()) {
				if(StringUtil.isEmpty(firstUntSeq) && StringUtil.isNotEmpty(unit.getUntSeq()))
					firstUntSeq = unit.getUntSeq();
				if(StringUtil.isNotEmpty(untSeq))
					break;

				if(unit.getMaxOrdPssQty() > 0) {
					if(StringUtil.isEmpty(unit.getUntSeq()) && unit.getChildren() != null && unit.getChildren().size() > 0) {
						// 2Depth 단품 구성
						for(UnitProductWithStockRVO unit2:unit.getChildren()) {
							if(StringUtil.isEmpty(firstUntSeq) && StringUtil.isNotEmpty(unit2.getUntSeq()))firstUntSeq = unit2.getUntSeq();
							if(StringUtil.isNotEmpty(untSeq)) {
								break;
							}
							if(unit2.getMaxOrdPssQty() > 0) {
								if(StringUtil.isEmpty(unit2.getUntSeq()) && unit2.getChildren() != null && unit2.getChildren().size() > 0) {
									// 3Depth 단품 구성
									for(UnitProductWithStockRVO unit3:unit2.getChildren()) {
										if(StringUtil.isEmpty(firstUntSeq) && StringUtil.isNotEmpty(unit3.getUntSeq()))firstUntSeq = unit3.getUntSeq();
										if(StringUtil.isNotEmpty(untSeq)) {
											break;
										}
										if(unit3.getMaxOrdPssQty() > 0) {
											if(StringUtil.isEmpty(unit3.getUntSeq()) && unit3.getChildren() != null && unit3.getChildren().size() > 0) {
												// 4Depth 단품 구성
												for(UnitProductWithStockRVO unit4:unit3.getChildren()) {
													if(StringUtil.isEmpty(firstUntSeq) && StringUtil.isNotEmpty(unit4.getUntSeq()))firstUntSeq = unit4.getUntSeq();
													if(unit4.getMaxOrdPssQty() > 0) {
														untSeq = unit4.getUntSeq();
														break;
													}
												}
											} else {
												untSeq = unit3.getUntSeq();
												break;
											}
										}
									}
								} else {
									untSeq = unit2.getUntSeq();
									break;
								}
							}			
						}
					} else {
						untSeq = unit.getUntSeq();
						break;
					}
				}
			}
			LOG.info("배송예정일A :: 상품ID = " + rvo.getPrdId() + ", untSeq = "+untSeq + ", untSeq soldOut = "+firstUntSeq);
			if(StringUtil.isNotEmpty(firstUntSeq))
				deliveryDay = selectOrdDlvArrDay(rvo.getPrdId()+(StringUtil.isNotEmpty(untSeq)?untSeq:firstUntSeq));
		}
		if(deliveryDay == null){
			// 판매중인 단위상품이 없는 경우 :: 첫번째 단위상품으로 조회
			String untPrdId = unitProductService.getFirstUnitProduct(rvo.getPrdId());
			LOG.info("배송예정일B :: 대체 단위상품ID = " + untPrdId);
			deliveryDay = selectOrdDlvArrDay(untPrdId);
		}

		// 배송일 정보를 찾을 수 없는 경우 기본값 설정
		if(deliveryDay == null){
			LOG.info("배송예정일C :: 상품ID = " + rvo.getPrdId() + ", 배송일 정보가 없어 fall-back");
			LocalDate now = LocalDate.now();
			deliveryDay = now.plusDays(FALLBACK_DELIVERY_DAY);
		}
		// KSHOPSR-7773 :: 배송일 표시 형태 변경 :: X일 -> yyyy-MM-dd

		rvo.setDeliveryDay( deliveryDay.format(DELIVERY_DATE_FORMATTER) );
	}

	// 배송예정일 조회
	LocalDate selectOrdDlvArrDay(String untPrdId){
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("UNT_PRD_ID", untPrdId);
		paramMap.put("ORD_QTY", 1);
		paramMap.put("IN_DLV_YN", "X");	// KSHOPSR-7773 :: 배송 예정일을 출고 예정일 + 2 로 조회

		productMainDbMapper.selectSpFulOrdDlvArrDay(paramMap);
		final String returnDtm = (String) paramMap.get("RETURN_DTM");
		LOG.info("배송예정일 프로시저 호출 :: PRD_ID = {} -> {}  RESULT={}/{}", untPrdId, returnDtm, paramMap.get("RESULT_CODE"), paramMap.get("RESULT_ARGUMENTS"));
		try{
			if(!StringUtils.isEmpty(returnDtm))
				return LocalDate.parse(returnDtm, SHORT_DATE_FORMATTER);
		}catch (Exception e){
			LOG.error("배송예정일 변환 중 오류. RETURN_DTM = " + returnDtm, e);
		}
		return null;
	}

    /**
     * 비대면 상품 목록 조회
     */
    @Override
    public List<ProductSummaryRVO> getNftfProductList(String prdId, String[] untPrdIds, ClientMediaType clientMediaType,
            LocalDateTime now, ProductQueryType productQueryType, NftfProductListSVO svo) throws RestException {
        String cstId = svo.getCstId(); 
        String sessionCstClsfCd = svo.getSessionCstClsfCd();
        
        List<String> prdIds = new ArrayList<String>();
        List<String> dedupPrdIds = new ArrayList<String>();
        
        //KSHOPSR-2269 방송 연관상품 편성표 반영
        if(StringUtil.isNotEmpty(svo.getBrdSchdId())) {
        	prdIds = productDspDbMapper.getBrdSchIdByNftfProductIdList(svo.getBrdSchdId());
        } else {
        	prdIds = productDspDbMapper.getNftfProductIdList(prdId);
        }
        
        if(prdIds != null && prdIds.size() > 0) {
        	for(String prd:prdIds) {
        		if(!svo.getPrdId().equals(prd)) {
        			dedupPrdIds.add(prd);
        		}
        	}
        }

		ProductSummarySVO productSvo = new ProductSummarySVO();
        productSvo.setPrdIds(dedupPrdIds);
        productSvo.setExpoMmrClsfCd(sessionCstClsfCd);
        productSvo.setCstId(cstId);
        productSvo.setOrderBy("PRDIDS");	// prdIds 순서대로 정렬
        
        List<ProductSummaryRVO> prdList =  this.getProductSummaryList(productSvo);
        // 비대면 상품 리스트 결과
        List<ProductSummaryRVO> nftfPrdList =  new ArrayList<ProductSummaryRVO>();
        		
        // 판매중단 및 매진 제외 처리
        if(prdList != null && prdList.size() > 0) {
        	for(ProductSummaryRVO prdRvo: prdList) {
        		if("00".equals(prdRvo.getSlStsCd()) && "1".equals(prdRvo.getStockQty().toString())) {
        			nftfPrdList.add(prdRvo);
        		}
        	}
        }
        
        return nftfPrdList;
    }

	@Override
	public ProductSummaryRVO getOrderCount(ProductSummarySVO svo) {
		return productMainDbMapper.getOrderCount(svo);
	}

	@Override
	public ProductSummaryRVO getPackOrderCount(ProductSummarySVO svo) {
		return productMainDbMapper.getPackOrderCount(svo);
	}
	
	@Override
    public List<ProductWithRelevantInfoRVO> getPresentPrdStatus(ProductSVO svo, LocalDateTime now) throws RestException {
    	List<ProductWithRelevantInfoRVO> rvoList = new ArrayList<>();
    	
		// 상품 기본 정보 조회
		rvoList = productMainDbMapper.selectProductStatus(svo);
		
		if (rvoList == null || rvoList.size() < 1) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "선물 주문의 상품을 조회할수 없습니다.");
			
		}
		
		// 방송중 판매상태 정보 조회
		for (ProductWithRelevantInfoRVO rvo : rvoList) {
			// 사은품이 아닌경우 
			if (!CodeConstants.PRD_CLSF_CD_10.equals(rvo.getPrdClsfCd())) {
				List<ProductWithBroadcastScheduleRVO> scheduleList = productDspDbMapper.selectBroadcastScheduleList(rvo.getPrdId(), null);
				rvo.setBroadcastScheduleList(scheduleList);

				// 스케줄 하나 고름
				ProductWithBroadcastScheduleRVO chosenOne = chooseScheduleOne(rvo, now);
				if (chosenOne != null) {
					scheduleList = new ArrayList<ProductWithBroadcastScheduleRVO>(1);
					scheduleList.add(chosenOne);
					rvo.setBroadcastScheduleList(scheduleList);
				}
			}
			
			// 옵션+재고 조회
			rvo.setUnitList(getUnitList(rvo.getPrdId(), null));
			
			// 상품 상태값 check
			ProductCommonBusiness.getPresentPrdStatusInfo(rvo, now);
		}

		return rvoList;
    }
	
	@Override
	public List<UnitProductWithStockRVO> getUnitListWithPrdId(String prdId, String[] untPrdIds) {
		
		UnitProductListSVO svo = new UnitProductListSVO();
		svo.setPrdId(prdId);
		svo.setPackproduct(false);
		svo.setUntSeqs(untPrdIds);
		svo.setDpPrdIdYn("N");
		
		List<UnitProductWithStockParentRVO> stockList
				= unitProductService.getUnitProductListWithStock(svo);

		if (CollectionUtils.isNotEmpty(stockList)) {
			return stockList.get(0).getUnitList();
		}
		return new ArrayList<UnitProductWithStockRVO>();
	}

	/**
	 * 전시 공통 정보 호출
	 * */
	private String getGdasRptCnt() {
		try {
            return commInfoService.commInfoDetail("PLCY", "PLCY_SVC", "gdasRptCnt").getUsrDfnt1Val();
		} catch (Exception e) {
			LOG.error("getGdasRptCnt: {}", e.getMessage());
			return "1";
		}
	}

	@Override
	public boolean addGdasReport(@Valid GoodsAssessmentReportSVO svo) {
		productMainDbMapper.addGdasReport(svo);
		
		int gdasRptCnt = productMainDbMapper.getGdasReportCnt(svo);
		String gdasRptCntConfig = getGdasRptCnt();

		if(gdasRptCnt >= Integer.parseInt(gdasRptCntConfig)) {
			GoodsAssessmentSVO gdasSvo = new GoodsAssessmentSVO();
			gdasSvo.setPrdId(svo.getPrdId());
			gdasSvo.setGdasNo(svo.getGdasNo());

			GoodsAssessmentModifySVO modifySvo = new GoodsAssessmentModifySVO();
			modifySvo.setPrdId(svo.getPrdId());
			modifySvo.setGdasNo(svo.getGdasNo());
			modifySvo.setDpYn(YN_N);
			modifySvo.setAtNonExpoHngYn(YN_Y);
			modifySvo.setInstprId(svo.getInstprId());
			modifySvo.setMdfprId(svo.getMdfprId());
			
			productMainDbMapper.modifyGoodsAssessment(modifySvo);

			ProductEvaluationScoreSaveSVO scrSvo = new ProductEvaluationScoreSaveSVO();

			scrSvo.setPrdId(svo.getPrdId());
			scrSvo.setMdfprId(svo.getMdfprId());

			// 상품평가점수집계 삭제
			productMainDbMapper.saveProductEvaluationScore2(scrSvo);

			try {
				productMainDbMapper.addGdasStsChgH(modifySvo);
			}catch(Exception e) {
				LOG.error(e.getMessage(), e);
			}
		}
		
		return true;
	}

	@Override
	public boolean removeGdasReport(@Valid GoodsAssessmentReportSVO svo) {
		productMainDbMapper.removeGdasReport(svo);
		
		int gdasRptCnt = productMainDbMapper.getGdasReportCnt(svo);
		String gdasRptCntConfig = getGdasRptCnt();

		if(gdasRptCnt < Integer.parseInt(gdasRptCntConfig)) {
			GoodsAssessmentSVO gdasSvo = new GoodsAssessmentSVO();
			gdasSvo.setPrdId(svo.getPrdId());
			gdasSvo.setGdasNo(svo.getGdasNo());

			GoodsAssessmentRVO gdasOrginInfo = productMainDbMapper.getGoodsAssessment(gdasSvo);

			GoodsAssessmentModifySVO modifySvo = new GoodsAssessmentModifySVO();
			modifySvo.setPrdId(svo.getPrdId());
			modifySvo.setGdasNo(svo.getGdasNo());
			modifySvo.setDpYn(YN_Y);
			modifySvo.setAtNonExpoHngYn(YN_N);
			modifySvo.setMdfprId(svo.getMdfprId());
			
			productMainDbMapper.modifyGoodsAssessment(modifySvo);

			ProductEvaluationScoreSaveSVO scrSvo = new ProductEvaluationScoreSaveSVO();

			scrSvo.setPrdId(gdasOrginInfo.getPrdId());
			scrSvo.setInstprId(gdasOrginInfo.getInstprId());
			scrSvo.setMdfprId(svo.getMdfprId());

			productMainDbMapper.saveProductEvaluationScore2(scrSvo);
		}
		return true;
	}
	
	public boolean addGdasCstShtf(GdasCstShtfRequest req) {
		
		// 이미 등록된 건지..
		boolean exists = productMainDbMapper.selectGdasCstShtf(req) > 0;
		if(!exists) {
			// 등록!
			return productMainDbMapper.insertGdasCstShtf(req) > 0;
		}		
		return true;
	}
	
	public boolean removeGdasCstShtf(GdasCstShtfRequest req) {
		productMainDbMapper.deleteGdasCstShtf(req);
		return true;
	}

	public boolean addGdasRmd(GdasRmdRequest req) {
		boolean exists = productMainDbMapper.selectGdaRmdCnt(req) > 0;
		if(!exists) {
			// 등록!
			GoodsAssessmentRVO rmdInfo = productMainDbMapper.selectGdaRmdOrginScr(req);
			long scr = rmdCuntScr(rmdInfo.getRmdCunt(), rmdInfo.getRmdCunt()+1, rmdInfo.getGdasRmdScr());
			req.setGdasRmdScr(scr);
			productMainDbMapper.insertGdaRmd(req);
			productMainDbMapper.updateRmdCunt(req);
		}
		return true;
	}
	public boolean removeGdasRmd(GdasRmdRequest req) {
		int delCnt = productMainDbMapper.deleteGdaRmd(req);
		//이미 도움이 됐어요 취소를 했을 경우가 생길 수 있으므로
		//delete 내용이 있을 경우에만 EMC_GDAS_S.RMD_CUNT 집계 Update
		if(delCnt > 0){
			GoodsAssessmentRVO rmdInfo = productMainDbMapper.selectGdaRmdOrginScr(req);
			long scr = rmdCuntScr(rmdInfo.getRmdCunt(), rmdInfo.getRmdCunt()-1, rmdInfo.getGdasRmdScr());
			req.setGdasRmdScr(scr);
			productMainDbMapper.updateRmdCunt(req);
		}
		return true;
	}
	private long rmdCuntScr(long orgCunt, long newCunt, long src){
		int rmdOrginScr = rmdCuntConvertScr(orgCunt);
		int rmdNewScr = rmdCuntConvertScr(newCunt);
    	long returnScr = 0;

		if( rmdOrginScr != rmdNewScr){
			returnScr = src - rmdOrginScr + rmdNewScr;
		}else{
			returnScr = src;
		}

		return returnScr;
	}

	private int rmdCuntConvertScr(long cunt){
    	int scr = 0;
    	if(1<= cunt && cunt <=10){
    		scr = 1;
		}else if(11<= cunt && cunt <=20){
			scr = 2;
		} else if(21<= cunt && cunt <=30){
			scr = 3;
		} else if(31<= cunt && cunt <=40){
			scr = 4;
		} else if(41<= cunt){
			scr = 5;
		} else{
    		scr = 0;
		}
    	return scr;
	}

	public List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO req){
    	List<ProductEvaluationItemMasterRVO> prdEvalItemList = productMainDbMapper.getProductEvaluationItemList(req);
    	boolean bItemFlag = false;
		List<ProductEvaluationItemMasterRVO>  rtnPrdEvalItemList = new ArrayList<ProductEvaluationItemMasterRVO>();
		if(prdEvalItemList != null && prdEvalItemList.size() > 0){
			List<ProductEvaluationItemDetailRVO> prdEvalItemDetailList = productMainDbMapper.getProductEvaluationItemDetailList(req);
			if(prdEvalItemDetailList != null && prdEvalItemDetailList.size()>0){
				for(ProductEvaluationItemMasterRVO eval : prdEvalItemList){
					List<ProductEvaluationItemDetailRVO> dList = prdEvalItemDetailList.stream().filter(p->p.getPrdEvalArcSeq()== eval.getPrdEvalArcSeq()).collect(Collectors.toList());
					if(dList != null && dList.size()>0){

						long zeroCunt = dList.stream().filter(p->p.getPrdEvalRatio()== 0).count();

						if(zeroCunt != dList.size()) {
							eval.setProductEvalItemDetailList(dList);
							rtnPrdEvalItemList.add(eval);
							bItemFlag = true;
						}
					}
				}
			}
		}
    	if(!bItemFlag){
			rtnPrdEvalItemList = null;
		}
		return rtnPrdEvalItemList;
	}

	public int getGdasIntegratedCunt(String prdId){
    	return productMainDbMapper.getGdasIntegratedCunt(prdId);
	}

	/**
	 * 노출매체 Setting, deviceType 추가
	 *
	 */
	private List<String> setMdaCds(String deviceType, String allCoId) {
		switch(deviceType) {
			case CodeConstants.EC:
				if (allCoId != null) {
					return Collections.singletonList("EC98");
				}
				return Arrays.asList(
						"EC01", // EC
						"EC04"  // 기쇼EC
				);
			case CodeConstants.MC:
				if (allCoId != null) {
					return Collections.singletonList("MC97");
				}
				else {
					return Arrays.asList(
							"MC01", // 모바일웹
							"MC17"  // 기쇼모바일웹
					);
				}
			case CodeConstants.IOS:
				if (allCoId != null) {
					return Collections.singletonList("MC99");
				}
				return Arrays.asList(
						"MC06", // iOS앱
						"MC15"  // 기쇼IOS
				);
			case CodeConstants.ANDROID:
				if (allCoId != null) {
					return Collections.singletonList("MC98");
				}
				else {
					return Arrays.asList(
							"MC04", // 안드로이드앱
							"MC16"  // 기쇼AOS
					);
				}
			default:
				return Arrays.asList(
						"MC01", // 모바일웹
						"MC17"  // 기쇼모바일웹
				);
		}
	}

	// EC, MC, APP 으로 expoChnlTpCd List 조합하기
	private List<String> setExpoChnlTpCds(String deviceTp) {
		List<String> codes = new ArrayList<>();
		codes.add(CodeConstants.EXPO_CHNL_TP_CD_00); // 채널 전체는 항상 포함

		if (deviceTp == null) {
			return codes;
		}

		switch (deviceTp) {
			case CodeConstants.EC:
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_30); // PC Web
				break;
			case CodeConstants.MC:
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_10); // Web 전체
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_40); // Mobile Web
				break;
			case CodeConstants.APP:
			case CodeConstants.IOS:
			case CodeConstants.ANDROID:
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_20); // MC
				codes.add(CodeConstants.EXPO_CHNL_TP_CD_50); // APP
				break;
			default:
				break;
		}

		return codes;
	}
	
	/**
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emtc.dsp.api.service.ProductService#getProductSummaryInfo(java.lang.Object)
	 */
	@Override
	public List<ProductSummaryRVO> getProductSummaryListUseLimit(ProductSummarySVO productSvo, String dspCnt) {
		
		List<ProductSummaryRVO>		result 		= new ArrayList<ProductSummaryRVO>();
		
		productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
		
		if (!StringUtils.isEmpty(productSvo.getBrdSchdId()) || !StringUtils.isEmpty(productSvo.getPrdId()) || productSvo.getPrdIds().size() > 0) {
			
			result 	= productEtcDspDbMapper.getProductSummaryListUseLimit(productSvo, Integer.parseInt(dspCnt));
			
		}
		
		return result;
	}

	@Override
	public List<ProductCategoryRVO> getProductCategoryInfo(ProductSummarySVO productSvo) {
		// TODO Auto-generated method stub
		return productMainDbMapper.getProductCategoryInfo(productSvo.getPrdIds());
	}
	
	@Override
	public List<ProductSummaryRVO> getRecommendProductSummaryList(ProductSummarySVO productSvo) {
		
		List<ProductSummaryRVO>		result 		= new ArrayList<ProductSummaryRVO>();
		
		productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
		
		if (productSvo.getPrdIds().size() > 0) {
			if(StringUtil.isNotEmpty(productSvo.getFrom()) && CodeConstants.CRN_ITM_EXPO_CLSF_CD_028.equals(productSvo.getFrom())) {
				productSvo.setOrderBy("PRDIDS");
				if("bestPrdRmdList".equals(productSvo.getDivId())) {
					result = this.getProductSummaryListUseLimit(productSvo, "100");
				} else	if("productAiPrdRmdList".equals(productSvo.getDivId()) || "mypagePrdRmdList".equals(productSvo.getDivId())) {
					result = this.getProductSummaryListUseLimit(productSvo, "30");
				} else {
					result = this.getProductSummaryListUseLimit(productSvo, "20");
				}
			} else {
				if("recentPrdRmdList".equals(productSvo.getDivId()) || "myRecentPrdRmdList".equals(productSvo.getDivId()) || 
		    			"productRecentPrdRmdList".equals(productSvo.getDivId()) || "myWishPrdRmdList".equals(productSvo.getDivId())) {
					List<String> prdIdList = productSvo.getPrdIds();
					String prdId = prdIdList.get(0);
					prdIdList.remove(prdId);
					productSvo.setPrdIds(prdIdList);
					
					if(prdIdList != null && prdIdList.size() > 0) result 	= productEtcDspDbMapper.getRecommendProductSummaryList(productSvo);
					productSvo.setPrdId(prdId);
					ProductSummaryRVO rvo = productEtcDspDbMapper.getRecommendProductSummary(productSvo);
					if(result.size() > 0) {
						result.add(0, rvo);
					} else {
						result.add(rvo);
					}
				} else {
					result 	= productEtcDspDbMapper.getRecommendProductSummaryList(productSvo);
				}
			}
		}

		//뱃지 노출을 위한 조건문
		//상품 세로 1단, 상품 가로 대 일 경우에만
		if(DspCrnEnum.PRD_VRT_ONE_COL.equals(DspCrnEnum.lookup(productSvo.getDpCrnNo()))
				|| DspCrnEnum.PRD_WDTH_BIG.equals(DspCrnEnum.lookup(productSvo.getDpCrnNo()))
		) {

			List<String> prdIds = result.stream()
					.map(ProductSummaryRVO::getDpPrdId)
					.collect(Collectors.toList());

			if (!prdIds.isEmpty()) {
				// 배지 조회
				Map<String, ProductDetailNewBannerRVO> badgeMap = getProductListBadgeAsMap(prdIds, productSvo.getClientMediaType(), productSvo.getAllCoId());

				// result에 매핑
				result.forEach(r -> r.setBadge(badgeMap.get(r.getDpPrdId())));
			}
		}

		return result;
	}

	/**
	 * 상품 뱃지 리스트 조회
	 * @param prdIds
	 * @param clientMediaType
	 * @return
	 */
	private List<ProductDetailNewBannerRVO> getProductBadgeList(List<String> prdIds, ClientMediaType clientMediaType, String allCoId) {
		String ordMdaTpCd = ProductCommonBusiness.chooseOrderMediaTypeCode(clientMediaType);
		String slMdaTpCd = ProductCommonBusiness.chooseSaleMediaTypeCode(clientMediaType);
		String clientMediaTypeName = clientMediaType == null ? "" : clientMediaType.name();
		ProductDetailNewBannerSVO newBannerSVO = new ProductDetailNewBannerSVO(null,
				slMdaTpCd, ordMdaTpCd, setExpoChnlTpCds(clientMediaTypeName), setMdaCds(clientMediaTypeName, allCoId), allCoId, prdIds);

		return productMainDbMapper.getProductBadgeList(newBannerSVO);
	}

	/**
	 * 상품 목록의 뱃지 조회
     */
	@Override
	public Map<String, ProductDetailNewBannerRVO> getProductListBadge(ProductListBadgeSVO svo) {
		ClientMediaType clientMediaType = getClientMediaType(svo.getExpoChnlTpCd());
		String allCoId = svo.getAllCoId();

		return getProductListBadgeAsMap(svo.getPrdIds(), clientMediaType, allCoId);
	}

	/**
	 * 상품 목록의 뱃지 조회 List -> Map
	 */
	public Map<String, ProductDetailNewBannerRVO> getProductListBadgeAsMap(List<String> prdIds, ClientMediaType clientMediaType, String allCoId) {
		// 쿼리에서 이미지 없을 경우 제외, 순서 정렬해서 상품별 하나씩 배너 조회
		List<ProductDetailNewBannerRVO> badgeList = getProductBadgeList(prdIds, clientMediaType, allCoId);

		Map<String, ProductDetailNewBannerRVO> map = new HashMap<>();
		for (ProductDetailNewBannerRVO badge : badgeList) {
			map.put(badge.getPrdId(), badge);
		}
		return map;
	}

	private ClientMediaType getClientMediaType(String expoChnlTpCd) {
		switch (expoChnlTpCd) {
			case EXPO_CHNL_TP_CD_30:
				return ClientMediaType.EC;
			case EXPO_CHNL_TP_CD_40:
				return MC;
			case EXPO_CHNL_TP_CD_50:
				return APP;
			default: return ClientMediaType.EC;
		}
	}


	@Override
	public List<ProductSummaryByRecommendCateRVO> getRecommendCateProductSummaryList(ProductSummarySVO productSvo) {
		List<ProductSummaryByRecommendCateRVO> recList = productEtcDspDbMapper.getRecommendCateProductSummaryList(productSvo);
		List<ProductSummaryByRecommendCateRVO> returnList = new ArrayList<ProductSummaryByRecommendCateRVO>();
		if(recList != null && recList.size() > 0) {
			for(ProductSummaryByRecommendCateRVO prd:recList) {
				LOG.info("cateRecommendPrd : "+prd.toString());
				if(prd.getProductList() != null && prd.getProductList().size() > 2) returnList.add(prd);
			}
		}
		
		return returnList;
	}

	/**
     * 요약테이블 상품 조회(리뷰기획전 추천상품 연결상품)
     * @author 
     * @since 2025.02.06.
     * @param svo
     * @return
     */
	@Override
	public List<ProductSummaryRVO> getRvwSpecialplanProductSummaryList(RvwSpecialplanCtntWithProductSVO svo) {
		svo.setExpoMmrClsfCd(isBlank(svo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : svo.getExpoMmrClsfCd());
		List<ProductSummaryRVO> productList = productEtcDspDbMapper.getCategoryProductSummaryList(svo);
		return productList;
	}

	@Override
	public ProductRmRVO getRmProductInfo(String prdId) {
		return productMainDbMapper.getRmProductInfo(prdId, clsCdId, cdGrpId, cdVal);
	}
	
	@Override
	public List<ProductSummaryRVO> getBuzzniRecommendProductSummaryList(ProductSummarySVO productSvo) {
		
		List<ProductSummaryRVO> result = new ArrayList<ProductSummaryRVO>();

		productSvo.setExpoMmrClsfCd(isBlank(productSvo.getExpoMmrClsfCd()) ? EXPO_MMR_CLSF_CD_001 : productSvo.getExpoMmrClsfCd());
		if (productSvo.getPrdIds().size() > 0) {
			List<String> prdIdList = productSvo.getPrdIds();
			productSvo.setPrdIds(prdIdList);
			LOG.info("getBuzzniRecommendProductSummaryList productSvo.getExempPrdYn( : {} ", productSvo.getExempPrdYn());
			LOG.info("getBuzzniRecommendProductSummaryList prdIdList : {}", prdIdList);
			if(!prdIdList.isEmpty()) result = productEtcDspDbMapper.getBuzzniRecommendProductSummaryList(productSvo);
			LOG.info("getBuzzniRecommendProductSummaryList result : {}", result);

		}
		return result;
	}
}
