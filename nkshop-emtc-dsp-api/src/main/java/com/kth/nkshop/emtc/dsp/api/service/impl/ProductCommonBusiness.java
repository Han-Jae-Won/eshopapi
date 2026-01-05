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

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.product.ChoiceOnlyGiftPartition;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ImageSelectionType;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterWithComponentsRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImage;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPromotionGiftSupport;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.product.SimpleProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SuperProduct;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.SuperPromotion;

/**
 * 상품 API 공용 메서드. <br>
 * 타 업무에서도 사용할 수 있는 메서드만 여기에... <br>
 * 사실 DB 조회가 없는거 빼곤 서비스와 성격은 같음.
 *
 * @author removealot
 * @since 2019. 2. 11.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 2. 11.   removealot  최초 생성
 * 2019. 4. 26.      removealot   nkshop-emc-common 프로젝트로 이동
 * 2019. 5. 3.      removealot   nkshop-emc-dsp-api 프로젝트로 이동
 *      </pre>
 */
public class ProductCommonBusiness {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(ProductCommonBusiness.class);

	/**
	 * 인스턴스 생성 방지
	 */
	private ProductCommonBusiness() {}

	/**
	 * 행사적용고객구분코드 선택
	 * 
	 * @param sessionCstClsfCd 생략 가능. 세션에서 가져온 회원유형코드. 코드 테이블의 그 코드가 아님.
	 *            {@link com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper#searchCustomer} 참고
	 * @return sessionCstClsfCd 값이 없으면 일반 회원을 반환함.
	 * @author removealot
	 * @since 2019. 4. 5.
	 */
	public static String chooseEventApplyCustomerTypeCode(String sessionCstClsfCd) {
		if (sessionCstClsfCd == null) {
			return EVENT_AP_CST_TP_CD_20;
		}
		switch (sessionCstClsfCd) {
			case "001": // 일반
				return EVENT_AP_CST_TP_CD_20;
			case "002": // 임직원
				return EVENT_AP_CST_TP_CD_30;
			case "003": // 15요금제
				return EVENT_AP_CST_TP_CD_10;
			default:
				return "";
		}
	}

	/**
	 * 판매매체구분코드 선택
	 * 
	 * @param clientMediaType
	 * @return
	 * @author removealot
	 * @since 2019. 4. 5.
	 */
	public static String chooseSaleMediaTypeCode(ClientMediaType clientMediaType) {
		if (clientMediaType == null) {
			return "";
		}
		switch (clientMediaType) {
			case EC:
				return SL_MDA_TP_CD_61;
			case MC:
			case APP:
				return SL_MDA_TP_CD_65;
			default:
				return "";
		}
	}

	/**
	 * 주문매체구분코드 선택
	 * 
	 * @author removealot
	 * @since 2019. 2. 21.
	 * @param clientMediaType 클라이언트 기기 매체
	 * @return
	 */
	public static String chooseOrderMediaTypeCode(ClientMediaType clientMediaType) {
		if (clientMediaType == null) {
			return "";
		}
		switch (clientMediaType) {
			case EC:
				return ORD_MDA_CD_WEB;
			case MC:
			case APP:
				return ORD_MDA_CD_MOB;
			default:
				return "";
		}
	}

	/**
	 * 상품기술서의 기술서항목코드 설정.
	 * 
	 * @author removealot
	 * @since 2019. 2. 13.
	 * @param clientMediaType 클라이언트 기기 매체
	 * @return
	 */
	public static String chooseManualArticleCode(ClientMediaType clientMediaType) {
		if (clientMediaType == null) {
			return "";
		}
		switch (clientMediaType) {
			case EC:
				return MNL_ARC_CD_999;
			case MC:
			case APP:
				return MNL_ARC_CD_998;
			default:
				return "";
		}
	}

	/**
	 * 이미지사이즈유형코드 설정.
	 * 
	 * @param clientMediaType 클라이언트 매체 구분
	 * @param imageSelectionType 이미지 선택 유형
	 * @return
	 * @author removealot
	 * @since 2019. 5. 9.
	 */
	public static String[] chooseImageSizeClassificationCodes(ClientMediaType clientMediaType, ImageSelectionType imageSelectionType) {
		if (clientMediaType == null || imageSelectionType == null) {
			return new String[0];
		}
		switch (imageSelectionType) {
			case FULL:
				switch (clientMediaType) {
					case EC:
						return new String[] { IMG_SZ_CLSF_CD_280, IMG_SZ_CLSF_CD_550 };
					case MC:
					case APP:
						return new String[] { IMG_SZ_CLSF_CD_199, IMG_SZ_CLSF_CD_550 };
					default:
						return new String[0];
				}
			case THUMBNAIL_ONLY:
				switch (clientMediaType) {
					case EC:
						return new String[] { IMG_SZ_CLSF_CD_280 };
					case MC:
					case APP:
						return new String[] { IMG_SZ_CLSF_CD_199 };
					default:
						return new String[0];
				}
			default:
				return new String[0];
		}
	}

	/**
	 * 재고 확인
	 * 
	 * @author removealot
	 * @since 2019. 3. 14.
	 * @param unitList 옵션 목록
	 * @return 재고가 하나라도 있으면 true
	 */
	public static boolean checkAvailableStock(List<UnitProductWithStockRVO> unitList) {
		boolean stockGreaterThanZero = false;
		if (CollectionUtils.isNotEmpty(unitList)) {
			for (UnitProductWithStockRVO ele : unitList) {
				Integer stock = ele.getMaxOrdPssQty();
				if (stock == null) {
					ele.setMaxOrdPssQty(0);
				}
				if (!stockGreaterThanZero && stock >= 1) {
					stockGreaterThanZero = true;
				}
			}
		}
		return stockGreaterThanZero;
	}

	/**
	 * <p>구매 가능/불가능 판단. 불가능일 경우 사유도 문자열로 설정한다.</p>
	 * <p>판단 결과는 rvo.sellable, rvo.saleStatus에 저장</p>
	 * 
	 * <p>1) 상품 상품판매상태코드: PRD_SL_STS_CD --> 판매상태코드 SL_STS_CD = { 00: 진행, 11: 판매중단, 19: 폐기/판매종료 } 판매시작일시: SL_BGN_DTM 판매종료일시: SL_CL_DTM 방송중판매여부:
	 * ONAIR_SL_YN --> 상품유형이 일반이면서, 판매상태가 진행, 현재일시가 판매시작일시와 판매종료일시 사이에 있어야함. 방송중판매여부가 Y인 경우 방송편성정보를 확인하여 현재 방송인 경우에 판매 가능</p>
	 * 
	 * <p>2) 옵션 (속성상품) 판매상태코드: SL_STS_CD = { 00: 진행, 11: 판매중단, 19: 폐기/판매종료 } 판매상태가 진행이면서, 주문가능수량이 1 이상이어야 판매가능 옵션은 DB조회할 때 부터 진행중인 옵션만 가져옴.</p>
	 * 
	 * {@link ProductCommonBusiness#decideShapeType(ProductWithRelevantInfoRVO)} 메서드는 이 메서드 전에 실행되어야 함.
	 * 
	 * @author removealot
	 * @since 2019. 1. 11.
	 * @param rvo 상품 rvo
	 * @param now 현재 시각
	 * @param productQueryType 상품 조회 유형(일반 상품인지, 팩상품인지 등)
	 */
	public static void decideSaleStatus(SuperProduct rvo, LocalDateTime now, ProductQueryType productQueryType) {
		
		if (!rvo.isSellable() && (SaleStatus.NOT_FOR_SALE.equals(rvo.getSaleStatus())
				|| SaleStatus.FOR_SALE_BUT_OFF_AIR.equals(rvo.getSaleStatus()))) {
			return;
		}
		// 가격정보가 없거나 1보다 작으면, 단 상담상품 제외, KSHOPSR-2205 선물하기에서 상품상세 호출한경우도 제외 
		if (!rvo.isCounsel()
				&& (rvo.getOriginalPrice() == null || BigDecimal.ONE.compareTo(rvo.getOriginalPrice()) == 1 || rvo.getLowestPrice() == null
				|| BigDecimal.ONE.compareTo(rvo.getLowestPrice()) == 1)
				&& (StringUtil.isEmpty(rvo.getPresentViewYN()) || YN_N.equals(rvo.getPresentViewYN()))) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 가격정보가 없음.");
			return;
		}
		
		/* KSHOPSR-12515 판매준비중 케이스 추가 */
		LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(rvo.getSlBgnDtm());
		LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(rvo.getSlClDtm());
		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
		if (saleCloseTime == null) {
			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
		}
		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.READY_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 판매 기간 아님.");
			return;
		}
		// 판매상태가 판매중단
		if (SL_STS_CD_11.equals(rvo.getSlStsCd())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.READY_FOR_SALE);
			rvo.setSaleStatusDescription("판매 중단: 상품 상태가 판매 중단.");
			return;
		}
		
		// 재고 확인
		boolean unitStockGreaterThanZero = ProductCommonBusiness.checkAvailableStock(rvo.getUnitList());
		// 모든 옵션의 재고가 하나도 없으면
		if (!unitStockGreaterThanZero) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.SOLD_OUT);
			rvo.setSaleStatusDescription("매진: 모든 옵션의 재고 없음.");
			return;
		}
		
		// 구매 가능한 옵션이 없으면
		if (CollectionUtils.isEmpty(rvo.getUnitList())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 옵션 목록이 없음.");
			return;
		}
		
		// 판매매체 체크
		if (YN_N.equals(rvo.getWhlSlMdaYn()) && StringUtils.isEmpty(rvo.getSlMdaTpCd())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 판매매체 유효하지 않음.");
			return;
		}

		// FIXME 최대 구매수량 0 혹은 0보다 작거나 최소 구매수량보다 작으면... 판매 불가 처리해야 하나?
//		if (rvo.getMaxOrdQty() == null || rvo.getMaxOrdQty() <= 0 || rvo.getMaxOrdQty() < rvo.getMinOrdQty()) {
//			rvo.setSellable(false);
//			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
//			rvo.setSaleStatusDescription("주문 불가: 최대 구매수량 데이터 오류.");
//			return;
//		}

		// 여기까지 왔으면 데이터는 정상으로 간주한다.

		// 사용여부가 Y가 아니거나 전시노출여부가 Y가 아니면
		// TODO removealot: 아래 코멘트 풀어야 함
//		if (!YN_Y.equals(rvo.getUseYn()) || !YN_Y.equals(rvo.getDpExpoYn())) {
//			rvo.setSellable(false);
//			rvo.setSaleStatus(SaleStatus.YOU_SHALL_NOT_PASS);
//			rvo.setSaleStatusDescription("상품상세 진입 거부");
//			return;
//		}
		
		// 판매상태가 폐기/판매종료
		if (SL_STS_CD_19.equals(rvo.getSlStsCd())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.YOU_SHALL_NOT_PASS);
			rvo.setSaleStatusDescription("폐기: 상품 상태가 폐기.");
			return;
		}
		// productQueryType이 null이거나 일반상품 조회이면서 조회하려는 상품이 팩전용상품이면
		if ((productQueryType == null || productQueryType == ProductQueryType.PRODUCT) && YN_Y.equals(rvo.getPackExcsPrdYn())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.VIA_PACKPRODUCT_ONLY);
			rvo.setSaleStatusDescription("주문 불가: 팩 전용 상품.");
			return;
		}
		// TV전용 상품이면
//		if (YN_Y.equals(rvo.getTvapExcsPrdYn())) {
		if (SRCNG_MDA_TP_CD_70.equals(rvo.getSrcngMdaTpCd())) {
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: TV앱 전용 상품.");
			return;
		}
	
		// KSHOPSR-2205 선물하기는 사은품/추가구성품 재고체크 안함 (이미 재고를 잡아놓은상태기 때문에)
		if ((StringUtil.isNotEmpty(rvo.getPresentViewYN()) && YN_Y.equals(rvo.getPresentViewYN()))) {
			rvo.setSellable(true);
			rvo.setSaleStatus(SaleStatus.FOR_SALE);
			rvo.setSaleStatusDescription("판매중");
			
			return;
		}
		
		// 사은품이 있으면
		if (rvo.getActualGift() != null) {
			ProductPromotionGiftSupport gifts = rvo.getActualGift(); 
			List<SimpleProductRVO> allGiveawayGifts = gifts.getAllGiveawayGifts();
			List<ChoiceOnlyGiftPartition> choiceOnlyGifts = gifts.getChoiceOnlyGifts();
			
			// 전체 지급 사은품 확인
			boolean sellabilityByGifts = true;
			if (CollectionUtils.isNotEmpty(allGiveawayGifts)) {
				int availableProductCount = countSellableProduct(allGiveawayGifts.iterator(), true);
				if (availableProductCount == 0) {
					// 반환값이 0이면 전체사은품 중에 매진된 사은품이 있다는 말.
					sellabilityByGifts = false;
				}
				// countOfGiveaway: 지급 가능한 사은품의 수
				// 전체 지급 사은품은 프로모션과 상관 없이 판매가능한 모든 상품 수만큼 지급하는걸로 계산한다.
				gifts.setCountOfGiveaway(gifts.getCountOfGiveaway() + availableProductCount);
			}
			
			// 선택 지급 사은품 확인
			if (sellabilityByGifts && CollectionUtils.isNotEmpty(choiceOnlyGifts)) {
				Iterator<ChoiceOnlyGiftPartition> partitionIterator = choiceOnlyGifts.iterator();
				while (partitionIterator.hasNext()) {
					ChoiceOnlyGiftPartition partition = partitionIterator.next();
					int availableProductCount = 0;
					if (CollectionUtils.isNotEmpty(partition.getProductList()))	{
						availableProductCount = countSellableProduct(partition.getProductList().iterator(), false);
					}
					// 사용가능한 상품이 하나도 없으면
					if (availableProductCount == 0) {
						partitionIterator.remove(); // 내가 지우라고 했지?
					} else {
						// 선택 지급 사은품은 유효한 프로모션 하나 당 한 개만 지급하는걸로 계산
						gifts.setCountOfGiveaway(gifts.getCountOfGiveaway() + 1);
					}
				}
				if (CollectionUtils.isEmpty(choiceOnlyGifts)) {
					sellabilityByGifts = false;
				}
			}
			
			// 다 돌리고 봤더니...
			if (!sellabilityByGifts || (CollectionUtils.isEmpty(allGiveawayGifts) && CollectionUtils.isEmpty(choiceOnlyGifts))) {
				rvo.setSellable(false); // 상품의 주문 불가 처리
				rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
				rvo.setSaleStatusDescription("주문 불가: 지정된 사은품이 모두 매진되었거나 전체사은품 중 매진이 존재함");
				if (!sellabilityByGifts) {
					rvo.setSaleStatus(SaleStatus.SOLD_OUT);
				}
				return;
			}
		}
			
		
		// 추가구성품이 있으면
		if (rvo.getAddComponents() != null) {
			ProductPromotionGiftSupport gifts = rvo.getAddComponents(); 
			List<SimpleProductRVO> allGiveawayGifts = gifts.getAllGiveawayGifts();
			List<ChoiceOnlyGiftPartition> choiceOnlyGifts = gifts.getChoiceOnlyGifts();
			
			// 전체 지급 추가구성품 확인
			boolean sellabilityByGifts = true;
			if (CollectionUtils.isNotEmpty(allGiveawayGifts)) {
				int availableProductCount = countSellableProduct(allGiveawayGifts.iterator(), true);
				if (availableProductCount == 0) {
					// 반환값이 0이면 전체추가구성품 중에 매진된 추가구성품이 있다는 말.
					sellabilityByGifts = false;
				}
				// countOfGiveaway: 지급 가능한 추가구성품의 수
				// 전체 지급 추가구성품은 프로모션과 상관 없이 판매가능한 모든 상품 수만큼 지급하는걸로 계산한다.
				gifts.setCountOfGiveaway(gifts.getCountOfGiveaway() + availableProductCount);
			}
			
			// 선택 지급 추가구성품 확인
			if (sellabilityByGifts && CollectionUtils.isNotEmpty(choiceOnlyGifts)) {
				Iterator<ChoiceOnlyGiftPartition> partitionIterator = choiceOnlyGifts.iterator();
				while (partitionIterator.hasNext()) {
					ChoiceOnlyGiftPartition partition = partitionIterator.next();
					int availableProductCount = 0;
					if (CollectionUtils.isNotEmpty(partition.getProductList()))	{
						availableProductCount = countSellableProduct(partition.getProductList().iterator(), false);
					}
					// 사용가능한 상품이 하나도 없으면
					if (availableProductCount == 0) {
						partitionIterator.remove(); // 내가 지우라고 했지?
					} else {
						// 선택 지급 추가구성품은 유효한 프로모션 하나 당 한 개만 지급하는걸로 계산
						gifts.setCountOfGiveaway(gifts.getCountOfGiveaway() + 1);
					}
				}
				if (CollectionUtils.isEmpty(choiceOnlyGifts)) {
					sellabilityByGifts = false;
				}
			}
			
			// 다 돌리고 봤더니...
			if (!sellabilityByGifts || (CollectionUtils.isEmpty(allGiveawayGifts) && CollectionUtils.isEmpty(choiceOnlyGifts))) {
				rvo.setSellable(false); // 상품의 주문 불가 처리
				rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
				rvo.setSaleStatusDescription("주문 불가: 지정된 추가구성품이 모두 매진되었거나 전체추가구성품 중 매진이 존재함");
				if (!sellabilityByGifts) {
					rvo.setSaleStatus(SaleStatus.SOLD_OUT);
				}
				return;
			}
		}
		
		// 지뢰를 모두 피했으면
		rvo.setSellable(true);
		rvo.setSaleStatus(SaleStatus.FOR_SALE);
		rvo.setSaleStatusDescription("판매중");
	}

	/**
	 * productIterator에서 판매중이 아닌 상품을 제거하고, 매진이 아니면서 판매중인 상품의 개수를 반환함.
	 * 
	 * @param productIterator
	 * @param breakWhenSoldout 매진이 하나라도 걸리면 메서드 종료
	 * @return
	 * @author removealot
	 * @since 2019. 6. 11.
	 */
	private static int countSellableProduct(Iterator<SimpleProductRVO> productIterator, boolean breakWhenSoldout) {
		int count = 0;
		while (productIterator.hasNext()) {
			// 사은품은 판매중/매진일 때만 화면에 노출한다. 그 외엔 데이터를 날려서 화면에 노출되지 않게 함.
			SimpleProductRVO product = productIterator.next();
			// 옵션이 없거나 판매상태가 진행이 아니면
			if (CollectionUtils.isEmpty(product.getUnitList()) || !SL_STS_CD_00.equals(product.getSlStsCd())) {
				productIterator.remove(); // 상품목록에서 삭제해버림.
				continue;
			}
			boolean stockGreaterThanZero = checkAvailableStock(product.getUnitList());
			if (stockGreaterThanZero) {
				product.setSellable(true);
				product.setSaleStatus(SaleStatus.FOR_SALE);
				++count; // 매진이 아닐 때만 증가.
			} else {
				if (breakWhenSoldout) {
					return 0;
				}
				product.setSellable(false);
				product.setSaleStatus(SaleStatus.SOLD_OUT);
			}
		}
		return count;
	}

	/**
	 * 팩상품 판매상태 결정
	 * 
	 * @param rvo
	 * @author removealot
	 * @param now
	 * @since 2019. 4. 26.
	 */
	public static void decideSaleStatus(PackproductRVO rvo, LocalDateTime now) {
		// 데이터 유효성 검증 시작
		PackproductMasterWithComponentsRVO structure = rvo.getStructure();
		ProductWithRelevantInfoRVO productOfPackproduct = rvo.getPoop();
		List<ProductWithRelevantInfoRVO> productList = rvo.getProductList();

//		PackproductType packproductType = null;
//		switch (structure.getPkprdClsfCd()) {
//			case "10":
//			case "20":
//				packproductType = PackproductType.PACK;
//				break;
//			case "30":
//			case "40":
//				packproductType = PackproductType.DEAL;
//				break;
//			default:
//				break;
//		};
//		LOG.debug(String.valueOf(packproductType == PackproductType.DEAL));
//		if (packproductType == PackproductType.PACK) {
//		}

		if (structure == null || productOfPackproduct == null || CollectionUtils.isEmpty(productList)) {
			LOG.debug("decideSaleStatus - 구성 상품 목록 없음");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.YOU_SHALL_NOT_PASS);
			rvo.setSaleStatusDescription("주문 불가: 데이터가 없는데 으쯔르그");
			return;
		}

		// 여기까지 왔으면 데이터는 정상으로 간주한다.

		// 팩상품 자체 정보 판단부터
		// 사용여부가 Y가 아니거나 전시노출여부가 Y가 아니면
		if (!YN_Y.equals(productOfPackproduct.getUseYn()) || !YN_Y.equals(productOfPackproduct.getDpExpoYn())) {
			LOG.debug("decideSaleStatus - 전시 여부, 노출 여부");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.YOU_SHALL_NOT_PASS);
			rvo.setSaleStatusDescription("상품상세 진입 거부");
			return;
		}
		LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(productOfPackproduct.getSlBgnDtm());
		LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(productOfPackproduct.getSlClDtm());
		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
		if (saleCloseTime == null) {
			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
		}
		// 판매시작시간 혹은 판매종료시간이 null이거나 둘 다 null이 아니며 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
			LOG.debug("decideSaleStatus - 판매기간");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 판매 기간 아님.");
			return;
		}
		// 판매상태가 판매중단
		if (SL_STS_CD_11.equals(productOfPackproduct.getSlStsCd())) {
			LOG.debug("decideSaleStatus - 판매상태코드11");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.END_OF_SALE);
			rvo.setSaleStatusDescription("판매 중단: 상품 상태가 판매 중단.");
			return;
		}
		// 판매상태가 폐기/판매종료
		if (SL_STS_CD_19.equals(productOfPackproduct.getSlStsCd())) {
			LOG.debug("decideSaleStatus - 판매상태코드19");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.YOU_SHALL_NOT_PASS);
			rvo.setSaleStatusDescription("폐기: 상품 상태가 폐기.");
			return;
		}

		int notSellableCount = 0;
		/*
		 * TODO removealot: 기술서 검증 보류
		for (ProductWithRelevantInfoRVO component : productList) {
			if (CollectionUtils.isEmpty(component.getManualList())) {
				component.setSellable(false);
				component.setSaleStatus(SaleStatus.NOT_FOR_SALE);
				component.setSaleStatusDescription("판매 중단: 상품 기술서가 없음");
			}
			if (false == component.isSellable()) {
				++notSellableCount;
			}
		}
		*/
		// 모든 상품이 주문불가 상태면
		if (notSellableCount == productList.size()) {
			LOG.debug("decideSaleStatus - 주문불가");
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 모든 상품이 주문 불가");
			return;
		}

		// 팩상품유형별 구매가능여부 판단
		switch (structure.getPkprdClsfCd()) {
			case "10": // 패키지형 단품지정
			case "20": // 패키지형 단품선택
				// 상품 기술서가 EC/MC 모두 없으면
				// TODO removelaot: 첫 기획에선 이랬다가, 나중에 각 상품의 기술서를 쓰는걸로 바뀌지 않았나?
				/*
				if (CollectionUtils.isEmpty(rvo.getManualList()) || (findManual(rvo.getManualList(), ClientMediaType.EC) == null
						&& findManual(rvo.getManualList(), ClientMediaType.MC) == null)) {
					rvo.setSellable(false);
					rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
					rvo.setSaleStatusDescription("주문 불가: 상품 기술서 없음.");
					return;
				}
				*/

				break;
			case "30": // 딜상품형 필수구매
			case "40": // 딜상품형 선택구매

				break;
			default:
				break;
		}

		// 살아남았으면
		rvo.setSellable(true);
		rvo.setSaleStatus(SaleStatus.FOR_SALE);
		rvo.setSaleStatusDescription("판매중");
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
	 * 프로모션 관련 설정<br>
	 * 원판매가, 최저할인가, 각종 할인, 사은품 등
	 * 
	 * @author removealot
	 * @since 2019. 3. 14.
	 * @param rvo 상품 정보
	 * @param promotion 프로모션 정보
	 * @param productQueryType 팩상품 구성상품 여부
	 * @param pricesOnly true면 가격정보만 설정함.
	 * @param eventApCstTpCd 행사적용고객구분코드
	 */
	public static void loadPromotion(SuperProduct rvo, PromotionResponse promotion, ProductQueryType productQueryType,
			boolean pricesOnly, String eventApCstTpCd) {
		if (rvo == null) {
			return;
		}
		PromotionTargetRVO targetRvo = promotion.getTargetRvo(); // 상품/상품가격 정보
		PromotionRVO arsDiscount = promotion.getArsDiscount(); // ARS 할인(=TV쇼핑할인)
		PromotionRVO lumpSumDiscount = promotion.getLumpSumDiscount(); // 일시불할인
		PromotionRVO discountPrice = promotion.getDiscountPrice(); // 가격할인
		PromotionRVO duplicateDiscountPrice = promotion.getDuplicateDiscountPrice(); // 가격중복할인
//		List<CouponRVO> downloadCouponList = promotion.getDownloadCouponList(); // 다운로드가능 쿠폰
//		List<CardRVO> cardDiscountList = promotion.getCardDiscountList(); // 카드할인(카드즉시할인 OR 카드청구할인)
//		List<CardRVO> cardLongTermointerestList = promotion.getCardLongTermInterestFeeList(); // 카드장기무이자
//		List<PromotionRVO> savePointPromotionList = promotion.getSavePointPromotionList(); // 적립금
//		List<GiftRVO> giftList = promotion.getGiftList(); // 사은품
//		List<PackProductComponentRVO> packProductComponentList = promotion.getPackProductComponentList(); // 팩상품 프로모션 정보 

		rvo.setOriginalPrice(targetRvo.getSlPc());
		rvo.setLowestPrice(targetRvo.getSlPc()); // 원래 가격이 최저 가격

		// 최저 할인가 설정 시작
		if (duplicateDiscountPrice != null) { // 가격중복할인
			rvo.setLowestPrice(duplicateDiscountPrice.getApplyPromotionPrice());
		}
		else if (discountPrice != null) { // 가격할인
			rvo.setLowestPrice(discountPrice.getApplyPromotionPrice());
		}
		else if (lumpSumDiscount != null) { // 일시불할인
			rvo.setLowestPrice(lumpSumDiscount.getApplyPromotionPrice());
		}
		else if (arsDiscount != null) { // ARS 할인
			rvo.setLowestPrice(arsDiscount.getApplyPromotionPrice());
		}

		// 할인율 설정
		BigDecimal originalPrice = rvo.getOriginalPrice();
		BigDecimal lowestPrice = rvo.getLowestPrice();
		// 원래 가격, 최저할인가격이 null 혹은 0이거나, 둘을 나눴더니 1이면 할인율은 없는걸로 가정한다.
		if (originalPrice == null || originalPrice.compareTo(BigDecimal.ONE) == -1 || lowestPrice == null
				|| lowestPrice.compareTo(BigDecimal.ONE) == -1
				|| lowestPrice.divide(originalPrice, 6, RoundingMode.HALF_UP).equals(BigDecimal.ONE)) {
			rvo.setDiscountRate(0);
		} else {
			// 할인율 = (정상가 - 할인가) / 정상가 * 100
			rvo.setDiscountRate(originalPrice.subtract(lowestPrice).divide(originalPrice, 6, RoundingMode.HALF_UP)
					.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).intValue());
		}

		if (pricesOnly) {
			return;
		}
		
		// 모든 적용가능한 프로모션의 통합행사ID 목록을 상품 정보에 할당함.
		List<String> intgEventIds = new LinkedList<>();
		if (promotion.getArsDiscount() != null) {
			intgEventIds.add(promotion.getArsDiscount().getIntgEventId());
		}
		if (promotion.getLumpSumDiscount() != null) {
			intgEventIds.add(promotion.getLumpSumDiscount().getIntgEventId());
		}
		if (promotion.getDiscountPrice() != null) {
			intgEventIds.add(promotion.getDiscountPrice().getIntgEventId());
		}
		if (promotion.getDuplicateDiscountPrice() != null) {
			intgEventIds.add(promotion.getDuplicateDiscountPrice().getIntgEventId());
		}
		if (CollectionUtils.isNotEmpty(promotion.getDownloadCouponList())) {
			intgEventIds.addAll(getIntgEventIds(promotion.getDownloadCouponList()));
		}
		if (CollectionUtils.isNotEmpty(promotion.getCardDiscountList())) {
			intgEventIds.addAll(getIntgEventIds(promotion.getCardDiscountList()));
		}
		if (CollectionUtils.isNotEmpty(promotion.getCardLongTermInterestFeeList())) {
			intgEventIds.addAll(getIntgEventIds(promotion.getCardLongTermInterestFeeList()));
		}
		if (CollectionUtils.isNotEmpty(promotion.getSavePointPromotionList())) {
			intgEventIds.addAll(getIntgEventIds(promotion.getSavePointPromotionList()));
		}
		if (CollectionUtils.isNotEmpty(promotion.getGiftPromotionList())) {
			intgEventIds.addAll(getIntgEventIds(promotion.getGiftPromotionList()));
		}
		rvo.setIntgEventIds(intgEventIds);
		rvo.setPromotion(promotion);
	}
	
	private static List<String> getIntgEventIds(List<? extends SuperPromotion> promotionList) {
		if (CollectionUtils.isEmpty(promotionList)) {
			return null;
		}
		List<String> intgEventIds = new LinkedList<>();
		for (SuperPromotion ele : promotionList) {
			intgEventIds.add(ele.getIntgEventId());
		}
		return intgEventIds;
	}

	/**
	 * 행사적용고객구분코드에 따라 프로모션 하나 고름
	 * 
	 * @param promotionList
	 * @param eventApCstTpCd 행사적용고객구분코드
	 * @return
	 * @author removealot
	 * @since 2019. 4. 5.
	 */
	private static PromotionRVO chooseOneApplyPromotionPrice(List<PromotionRVO> promotionList, String eventApCstTpCd) {
//		BigDecimal firstOne = duplicateDiscountPriceList.get(0).getApplyPromotionPrice();
//		BigDecimal chosenOne = null;
//		BigDecimal defaultOne = null;
		PromotionRVO firstOne = promotionList.get(0);
		PromotionRVO chosenOne = null;
		PromotionRVO defaultOne = null;
		for (PromotionRVO ele : promotionList) {
			if (ele.getEventApCstTpCd() == null) {
				break;
			}
			if (ele.getEventApCstTpCd().equals(eventApCstTpCd)) {
				chosenOne = ele; // .getApplyPromotionPrice();
			}
			// 전체회원여부가 'Y'면
			if (YN_Y.equals(ele.getWhlMmrYn())) {
				// 기본값으로
				defaultOne = ele; // .getApplyPromotionPrice();
			}
		}
//		PromotionRVO realyFinalLastChosenOne = chosenOne != null ? chosenOne : defaultOne != null ? defaultOne : firstOne;
		return chosenOne != null ? chosenOne : defaultOne != null ? defaultOne : firstOne;
	}

	/**
	 * 사이즈에 따라 큰 이미지, 썸네일 분리
	 * 
	 * @author removealot
	 * @since 2019. 3. 20.
	 * @param rvo
	 */
	public static void separateImages(ProductImage rvo) {
		List<ProductImageDetailRVO> thumbnailList = new LinkedList<>();
		if (CollectionUtils.isNotEmpty(rvo.getImageList())) {
			List<ProductImageDetailRVO> imageList = rvo.getImageList();

			for (int i = 0; i < imageList.size(); i++) {
				ProductImageDetailRVO imageElement = imageList.get(i);
				// VCAST 이미지인 경우
				if(StringUtil.isNotEmpty(imageElement.getVcast()) && "Y".equals(imageElement.getVcast())) {
					// 이미지 목록에서 썸네일 목록으로 이동
					thumbnailList.add(imageElement);
				} else {
					// 이미지 사이즈가 199 혹은 280이면
					if (IMG_SZ_CLSF_CD_199.equals(imageElement.getImgSzClsfCd()) 
							|| IMG_SZ_CLSF_CD_280.equals(imageElement.getImgSzClsfCd())) {
						// 이미지 목록에서 썸네일 목록으로 이동
						thumbnailList.add(imageElement);
						imageList.remove(i);
						i--;
						continue;
					}
				}
				/*
				 * 2019-05-09, removealot: 이미지 사이즈 정책 변경으로 필요없는 로직 주석 처리. 큰 사이즈 이미지는 550으로 결정됨.
				 * 
				// 이미지 사이즈가 600이면
				if (IMG_SZ_CLSF_CD_600.equals(imageElement.getImgSzClsfCd())) {
					for (int j = 0; j < imageList.size(); j++) {
						ProductImageDetailRVO imageElement2 = imageList.get(j);
						// 같은 이미지 유형 중 사이즈 550 찾아서 삭제
						if (imageElement.getImgClsfCd().equals(imageElement2.getImgClsfCd())
								&& IMG_SZ_CLSF_CD_550.equals(imageElement2.getImgSzClsfCd())) {
							imageList.remove(j);
							j--;
							i--;
							break;
						}
					}
				}
				*/
			}
		}
		rvo.setThumbnailList(thumbnailList);
	}

	/**
	 * 쓰기 편하게 상품 데이터를 살짝 보정한다.
	 * 
	 * @param rvo
	 * @author removealot
	 * @since 2019. 4. 1.
	 */
	public static void adjustProduct(ProductWithRelevantInfoRVO rvo) {
		boolean isEcpnPrd = YN_Y.equals(rvo.getEcpnPrdYn());
		if (rvo.getMinOrdQty() == null || 0 >= rvo.getMinOrdQty()) {
			rvo.setMinOrdQty(1);
		}
		if (rvo.getMaxOrdQty() == null || 0 >= rvo.getMaxOrdQty()) {
			rvo.setMaxOrdQty(isEcpnPrd ? 200 : 99);
		}
	}

	/**
	 * 장바구니 담기 가능여부 외 기타 상태 설정<br>
	 * 여기서 설정하는 값은 주로 장바구니/구매 버튼 판단 시 사용함.
	 * 
	 * @param rvo
	 * @param broadcast
	 * @author removealot
	 * @since 2019. 4. 3.
	 */
	public static void decideCartAvailability(ProductWithRelevantInfoRVO rvo) {
		// 판매 불가 상태면 메서드를 종료한다.
		if (!rvo.isSellable()) {
			return;
		}
		// 단독주문 상품이면 장바구니 담기 불가
		if (YN_Y.equals(rvo.getSngOrdYn())) {
			rvo.setCartDisable(true);
		}
		// 방송상품이며 방송중판매 상품이면 장바구니 담기 불가
		if (SRCNG_MDA_TP_CD_01.equals(rvo.getSrcngMdaTpCd()) && YN_Y.equals(rvo.getOnairSlYn())) {
			rvo.setCartDisable(true);
		}
		// 상담 상품이면 장바구니 담기 불가
		if (rvo.isCounsel()) {
			rvo.setCartDisable(true);
		}
		// E쿠폰 상품이면 장바구니 담기 불가
		if (rvo.isEcoupon()) {
			rvo.setCartDisable(true);
		}
	}

	/**
	 * 모바일 웹/앱이면 모바일 상품명으로 상품명 덮어 쓰기
	 * 
	 * @param rvo
	 * @param clientMediaType
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	public static void overrideProductName(SuperProduct rvo) {
		rvo.setPrdNm(StringUtils.defaultIfBlank(rvo.getMobilePrdNm(), rvo.getPrdNm()));
	}

	/**
	 * <p>상품 형태 판단.</p>
	 * <p>항상 {@link ProductCommonBusiness#decideSaleStatus(SuperProduct, LocalDateTime, ProductQueryType)} 전에 실행되어야 함.</p>
	 * 
	 * @param rvo
	 * @author removealot
	 * @since 2019. 5. 2.
	 */
	public static void decideShapeType(ProductWithRelevantInfoRVO rvo) {
		final String FOOD_CATEGORY_ID = "45";
		final String HEALTH_CATEGORY_ID = "80";

		String categoryId = rvo.getPrdLclsId();

		// 식품 카테고리 확인
		boolean isFoodCategory = FOOD_CATEGORY_ID.equals(categoryId);
		rvo.setShowOrigin(isFoodCategory); // 원산지 표기

		// 건강 관련 카테고리 확인 (식품이면 자동으로 true)
		boolean isHealthRelatedCategory = isFoodCategory || HEALTH_CATEGORY_ID.equals(categoryId);
		rvo.setFoodlike(isHealthRelatedCategory);

		// 상담 상품 확인
		rvo.setCounsel(PRD_SP_TP_CD_10.equals(rvo.getPrdSpTpCd()));

		// E쿠폰 상품 확인
		rvo.setEcoupon(YN_Y.equals(rvo.getEcpnPrdYn()));
	}
	
	/**
	 * 선물하기 상품 상태 - 상태값에 따라 옵션변경 버튼 노출/미노출 처리
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	public static void getPresentPrdStatusInfo(ProductWithRelevantInfoRVO rvo, LocalDateTime now) {
		
		// 구매 가능한 옵션이 없으면
		if (CollectionUtils.isEmpty(rvo.getUnitList())) {
		    rvo.setPrdId(rvo.getPrdId());
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 옵션 목록이 없음.");
			return;
		}

		// 재고 확인
		boolean unitStockGreaterThanZero = ProductCommonBusiness.checkAvailableStock(rvo.getUnitList());
		// 모든 옵션의 재고가 하나도 없으면
		if (!unitStockGreaterThanZero) {
			rvo.setPrdId(rvo.getPrdId());
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.SOLD_OUT);
			rvo.setSaleStatusDescription("매진: 모든 옵션의 재고 없음.");
			return;
		}

		// KSHOPSR-11806 방송중판매상품 판매가능 여부 판매종료시간 or 방송종료 +1시간 기준으로 변경
		if (YN_Y.equals(rvo.getOnairSlYn()) && CollectionUtils.isNotEmpty(rvo.getBroadcastScheduleList()) && !rvo.isOnairOtherType()) {
			rvo.setPrdId(rvo.getPrdId());
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.FOR_SALE_BUT_OFF_AIR);
			return;
		} 
		
		LocalDateTime saleBeginTime = convertToLocalDateTimeViaInstant(rvo.getSlBgnDtm());
		LocalDateTime saleCloseTime = convertToLocalDateTimeViaInstant(rvo.getSlClDtm());
		// 판매종료시간이 null이면 9999-12-31 23:59로 간주한다.
		if (saleCloseTime == null) {
			saleCloseTime = LocalDateTime.of(9999, 12, 31, 23, 59);
		}
		// 판매시작시간이 null이거나 판매시간이 아니면(현재 시각이 판매시작시간 전 이거나 판매종료시간 후 이면)
		if (saleBeginTime == null || now.isBefore(saleBeginTime) || now.isAfter(saleCloseTime)) {
			rvo.setPrdId(rvo.getPrdId());
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("주문 불가: 판매 기간 아님.");
			return;
		}
		
		// 판매상태가 판매중단
		if (!SL_STS_CD_00.equals(rvo.getSlStsCd())) {
			rvo.setPrdId(rvo.getPrdId());
			rvo.setSellable(false);
			rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
			rvo.setSaleStatusDescription("상품판매불가");
			return;
		}
		
		// 지뢰를 모두 피했으면
		rvo.setPrdId(rvo.getPrdId());
		rvo.setSellable(true);
		rvo.setSaleStatus(SaleStatus.FOR_SALE);
		rvo.setSaleStatusDescription("판매중");
	}
}
