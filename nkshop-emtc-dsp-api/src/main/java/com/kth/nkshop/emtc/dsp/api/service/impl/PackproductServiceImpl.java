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

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMetaSVO;
import com.kth.nkshop.emtc.dsp.api.model.GradeExpoMmrClsfCdEnum;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ComponentProductWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ImageSelectionType;
import com.kth.nkshop.emtc.domain.dsp.product.PackGoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductComponentItemRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterWithComponentsRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DspDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.PackproductDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.PackproductMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.PackproductService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;

import net.logstash.logback.encoder.org.apache.commons.lang3.ArrayUtils;
import org.springframework.util.StopWatch;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

/**
 * 팩상품 API 서비스 구현체
 *
 * @author removealot
 * @since 2019. 1. 28.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 28.  removealot  최초 생성
 *      </pre>
 */
@Service
public class PackproductServiceImpl implements PackproductService {
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(PackproductServiceImpl.class);
	@SuppressWarnings("unused")
	private static final String YES = "Y";
	@SuppressWarnings("unused")
	private static final String NO = "N";
	private static final String PRD_INQY_SR_LCLS_ID = "22"; // 상품문의 SR대분류
	private static final String PRD_INQY_SR_MCLS_ID = "01"; // 상품문의 SR중분류
	@Autowired
	private ProductService productService;
	@Autowired
	private PackproductDspDbMapper dspDbMapper;
    @Autowired
    private DspDspDbMapper dspMapper;
    
    @Autowired
    private PackproductMainDbMapper mainDbMapper;

	@Override
	public boolean isPack(PackproductSVO svo) {
		return dspDbMapper.selectPackproductCount(svo) > 0;
	}

	@Override
	public ProductMetaRVO getPackproductMetaInfo(ProductMetaSVO metaSvo) {

	    final String pkprdId = metaSvo.getPrdId();
	    ProductMetaRVO rvo = new ProductMetaRVO();

	    // 1. 마스터 팩상품 메타 조회
	    PackproductMasterMetaRVO packproduct = dspDbMapper.selectPackproductMeta(pkprdId);
	    if (packproduct == null) {
	        return null;
	    }

	    // 2. 마스터 상품 메타 조회
	    metaSvo.setDpPrdId(pkprdId);
	    ProductMetaRVO masterMeta = productService.getProductMeta(metaSvo);
	    if (masterMeta == null) {
	        return null;
	    }

	    // 3. 구성상품 ID 추출
	    List<PackproductUnitRVO> componentList = Optional.ofNullable(packproduct.getComponentProductList())
	            .orElse(Collections.emptyList());

	    String[] prdIds = componentList.stream()
	            .map(PackproductUnitRVO::getPrdId)
	            .filter(Objects::nonNull)
	            .toArray(String[]::new);

	    if (ArrayUtils.isEmpty(prdIds)) {
	        return rvo;
	    }

	    // 4. DP 상품ID 조회
	    String[] dpPrdIds = productService.getDisplayProductIds(prdIds);

	    // 5. 구성상품 메타 병렬 조회
	    List<ProductMetaRVO> dpProductList = fetchProductMetaListConcurrently(dpPrdIds, metaSvo);

	    // 6. 이미지/썸네일 리스트 병합
	    List<ProductImageDetailRVO> mergedImageList = new ArrayList<>();
	    List<ProductImageDetailRVO> mergedThumbnailList = new ArrayList<>();

	    // 마스터 상품 이미지
	    Optional.ofNullable(masterMeta.getImageList()).ifPresent(mergedImageList::addAll);
	    Optional.ofNullable(masterMeta.getThumbnailList()).ifPresent(mergedThumbnailList::addAll);

	    // 구성상품 이미지
	    Optional.ofNullable(dpProductList).orElse(Collections.emptyList()).forEach(productMeta -> {
	        Optional.ofNullable(productMeta.getImageList()).ifPresent(mergedImageList::addAll);
	        Optional.ofNullable(productMeta.getThumbnailList()).ifPresent(mergedThumbnailList::addAll);
	    });

	    // 7. 결과 세팅
	    rvo.setPrdNm(masterMeta.getPrdNm());
	    rvo.setImageList(mergedImageList);
	    rvo.setThumbnailList(mergedThumbnailList);
	    rvo.setPack(true);
	    rvo.setProductMetaList(dpProductList);

	    return rvo;
	}

	private List<ProductMetaRVO> fetchProductMetaListConcurrently(String[] dpPrdIds, ProductMetaSVO metaSvo) {
	    if (ArrayUtils.isEmpty(dpPrdIds)) {
	        return Collections.emptyList();
	    }

	    ForkJoinPool pool = new ForkJoinPool(5);
	    try {
	        List<CompletableFuture<ProductMetaRVO>> futures = Arrays.stream(dpPrdIds)
	                .map(prdId -> CompletableFuture.supplyAsync(() -> {
	                    try {
	                        ProductMetaSVO reqSvo = new ProductMetaSVO();
	                        BeanUtils.copyProperties(metaSvo, reqSvo);
	                        reqSvo.setPrdId(prdId);
	                        reqSvo.setDpPrdId(prdId);
	                        return productService.getProductMeta(reqSvo);
	                    } catch (Exception e) {
	                        LOG.error("팩상품 구성상품 데이터 요청 중 오류: {}", prdId, e);
	                        return null;
	                    }
	                }, pool))
	                .collect(Collectors.toList());

	        return futures.stream()
	                .map(CompletableFuture::join)
	                .filter(Objects::nonNull)
	                .collect(Collectors.toList());

	    } catch (Exception e) {
	        LOG.error("팩상품 구성상품 데이터 요청 중 오류", e);
	        return Collections.emptyList();
	    } finally {
	        pool.shutdown();
	    }
	}



	@Override
    public PackproductRVO getPackproduct(ClientMediaType clientMediaType, LocalDateTime now, PackproductSVO svo) throws RestException {

        final String pkprdId = svo.getPkprdId();

        ProductSVO productSvo = new ProductSVO();
        productSvo.setCstId(svo.getCstId());
        productSvo.setSessionCstClsfCd(svo.getSessionCstClsfCd());
        productSvo.setAllCoId(svo.getAllCoId());
        productSvo.setOrdMdaTpCd(svo.getOrdMdaTpCd());
        productSvo.setSlMdaTpCd(svo.getSlMdaTpCd());
        productSvo.setDeviceType(svo.getDeviceType());
        productSvo.setMdaCd(svo.getMdaCd());

        PackproductRVO rvo = new PackproductRVO();
        //  팩상품 구성 상품 목록 조회
		String cstClsfCd = StringUtil.defaultString(productSvo.getSessionCstClsfCd(), EXPO_MMR_CLSF_CD_001);
		String gradeExpoMmrClsfCd = GradeExpoMmrClsfCdEnum.toEnum(svo.getCstGdTpCd(), cstClsfCd).getCode();
		PackproductMasterWithComponentsRVO packproduct = dspDbMapper.selectPackproduct(pkprdId, cstClsfCd, svo.getClientMediaType(), gradeExpoMmrClsfCd);
        if (packproduct == null) {
            return null;
        }

		// 팩상품 구성 상품중 가장 저렴한 상품 조회
		final String cheapestPrdId = dspDbMapper.selectCheapestCompoProduct(pkprdId, StringUtil.defaultString(productSvo.getSessionCstClsfCd(), EXPO_MMR_CLSF_CD_001), svo.getClientMediaType());
		LOG.info("팩상품[" + pkprdId + "]의 가장 저렴한 상품은 " + cheapestPrdId + "]");

		// 팩상품 마스터 자체 정보
        ProductWithRelevantInfoRVO productOfPackproduct = productService.getProduct(pkprdId, null, clientMediaType, now, ProductQueryType.PRODUCT_OF_PACKPRODUCT, productSvo);
        if (productOfPackproduct == null) {
            return null;
        }

		/*
        if(packproduct.getComponentProductList() != null) {
			// KSHOPSR-7876 대표상품 전시여부, 전시노출여부 'N'일 경우 미노출 처리
        	for (ComponentProductWithUnitRVO product : packproduct.getComponentProductList()) {
        		if (YN_Y.equals(product.getDlgPrdYn())) {
        			if(!YN_Y.equals(product.getDpYn()) || !YN_Y.equals(product.getDpExpoYn()) || product.getPrdSpTpCd().equals("10") || YN_Y.equals(product.getEcpnPrdYn())) {
        				return null;
        			}
        		}
        	}
        	
        	ListIterator<ComponentProductWithUnitRVO> iter = packproduct.getComponentProductList().listIterator();
        	while (iter.hasNext()) {
        		ComponentProductWithUnitRVO ele = iter.next();
        		if (ele.getPrdSpTpCd().equals("10") || YN_Y.equals(ele.getEcpnPrdYn())) {
        			iter.remove();
        		}
        	}
        }
		*/
        
        // 팩상품 구조 정보
        rvo.setStructure(packproduct);
        // 팩상품마스터 자체의 상품정보 조회
        rvo.setPoop(productOfPackproduct);
        // 구성상품 목록 만들기. 모든 단품이 팩상품으로 구성되는건 아니기 때문에 상품ID + 속성일련번호의 조합으로 속성상품ID를 만든다.
        String[] untPrdIds = Optional.ofNullable(packproduct.getComponentProductList()).orElse(new ArrayList<>()).stream()
                .flatMap(p -> p.getUnitList().stream().map(u -> p.getPrdId() + u.getUntSeq()))
                .toArray(String[]::new);
        String[] prdIds = null;
        if (ArrayUtils.isNotEmpty(untPrdIds)) {
            // 위에서 만든 구성상품 목록만큼 상품 기본정보 조회
			StopWatch testTime = new StopWatch();
            prdIds = Optional.ofNullable(packproduct.getComponentProductList()).orElse(new ArrayList<>()).stream().map(p -> p.getPrdId()).toArray(String[]::new);

			testTime.start("팩상품 구성 상품");
			final String[] orderedPrdId = productService.getDisplayProductIds(prdIds);
			testTime.stop();
			// parallel 처리해도 처음 요청한 목록(orderedPrdId) 순서대로 나오더라
			testTime.start("구성 상품 조회 API");

			List<ProductWithRelevantInfoRVO> orderedProductList = new LinkedList<>();

			ForkJoinPool forkjoinPool = new ForkJoinPool(5);	// 동시에 5 개 쓰레드
			try{
				List<CompletableFuture<ProductWithRelevantInfoRVO>> reqs = new LinkedList<>();

				// pool 에 요청 밀어넣기
				Stream.of(orderedPrdId).forEach(prdId -> {
					reqs.add( CompletableFuture.supplyAsync( () -> {
						ProductWithRelevantInfoRVO prod = null;
						try {
							prod = productService.getProduct(prdId, untPrdIds, clientMediaType, now, ProductQueryType.PACKCOMPONENT, productSvo);
							LOG.info("팩상품 [" + pkprdId + "] 구성상품[" + prdId + "] FJP[" + Thread.currentThread().getName() + "] -- " + prod.getMobilePrdNm());
						}catch (Exception e){
							LOG.error("팩상품[" + pkprdId + "] 구성상품[" + prdId + "] 조회 중 오류", e);
						}
						return prod;
					}, forkjoinPool));
				});
				orderedProductList = reqs.stream().map(a -> a.join()).filter(Objects::nonNull).collect(Collectors.toList());
			}catch (Exception e){
				LOG.error("팩상품 데이터 요청 중 오류", e);
			}finally {
				forkjoinPool.shutdown();
			}

			/*	// 동시 동작할 쓰레드 수 제한을 하지 않아서 나중에 부하 테스트 후 판단해 보는걸로
			orderedProductList = Stream.of(orderedPrdId).parallel().map(dpPrdId -> {
                ProductWithRelevantInfoRVO prod = null;
                try {
                    prod = productService.getProduct(dpPrdId, untPrdIds, clientMediaType, now, ProductQueryType.PACKCOMPONENT, productSvo);
					if(prod != null)
					{
						LOG.debug("팩상품[" + pkprdId + "]의 구성 상품[" + dpPrdId + "] 정보 검색 -- " + prod.getBkgPssYn() + "/" + prod.getDstArrDateValue());
					}
                } catch (Exception e) {
                    LOG.error("팩상품[" + pkprdId + "]의 구성 상품[" + dpPrdId + "] 조회 중 오류", e);
                }
                return prod;
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
			*/

			rvo.setProductList( orderedProductList );
			testTime.stop();
			LOG.info("팩상품 시간 측정 : " + testTime.prettyPrint());
        }
		LOG.debug("팩상품 조회 결과 = pkprdId = " + pkprdId + ", packproduct = " + packproduct + ", productOfPackproduct = " + productOfPackproduct);

		ProductCommonBusiness.decideSaleStatus(rvo, now);

		// 팩상품 정보 보정
		LOG.debug("팩상품 정보 보정 시작");
        adjustComponents(rvo.getStructure(), rvo.getProductList(), cheapestPrdId);

        // 팩 상품 방송중 판매 상태 추가 업데이트 (기존 로직은 유지) 
        if (CollectionUtils.isNotEmpty(rvo.getProductList())) {
            Map<String, Boolean> prdOnAir = dspMapper.prdOnAir(prdIds);
            rvo.getProductList().stream().filter(p -> StringUtils.equals(p.getOnairSlYn(), "Y") && !prdOnAir.get(p.getDpPrdId())).forEach(p -> {
                p.setSellable(false);
                p.setSaleStatus(SaleStatus.FOR_SALE_BUT_OFF_AIR);
            });
        }

        // 왜 발생하는지 확인 필요
        if (Objects.nonNull(rvo) && rvo.getSaleStatus() == null) {
            rvo.setSaleStatus(SaleStatus.NOT_FOR_SALE);
        } 

        return rvo;
    }

	/**
	 * 구성상품 정보 조정
	 * 
	 * @param structure 팩상품 구조 정보
	 * @param productList 상품 목록
	 * @author removealot
	 * @since 2019. 4. 30.
	 */
	private void adjustComponents(PackproductMasterWithComponentsRVO structure, List<ProductWithRelevantInfoRVO> productList, String cheapestPrdId) {
		if (structure == null || productList == null || CollectionUtils.isEmpty(productList)) {
			return;
		}
		
		// KSHOPSR-7876 판매중단 상품 노출처리
//		// 상품 상태에 따라 상품 목록에서 제거: 판매중단인 구성상품은 화면에 노출하지 않는 팩상품 정책이 있음. 그런데 사실 이 상품들 각 상품상세로 가면 보임. 뭔가 안맞지 않냐?
//		ListIterator<ProductWithRelevantInfoRVO> iter = productList.listIterator();
//		while (iter.hasNext()) {
//			ProductWithRelevantInfoRVO ele = iter.next();
//			if (!ele.isSellable() && ele.getSaleStatus() != SaleStatus.SOLD_OUT) {
//				iter.remove();
//			}
//		}
		
		// 필수구매, 대표상품 속성 설정
		HashMap<String, Boolean> delegatedPrdIds = new HashMap<>(); 			// 대표상품
		HashMap<String, Boolean> purchaseRequiredPrdIds = new HashMap<>();
		HashMap<String, Boolean> purchaseRequiredUntPrdIds = new HashMap<>();

		LOG.debug("가장 싼 상품 조회 시작. n = " + structure.getComponentProductList().size());

		for (ComponentProductWithUnitRVO product : structure.getComponentProductList()) {

			if (YN_Y.equals(product.getDlgPrdYn())) {
				delegatedPrdIds.put(product.getPrdId(), true);
			}

			if (YN_Y.equals(product.getEsnlPrchYn())) {
				purchaseRequiredPrdIds.put(product.getPrdId(), true);
			}
			if (!CollectionUtils.isEmpty(product.getUnitList())) {
				for (PackproductComponentItemRVO unit : product.getUnitList()) {
					if (YN_Y.equals(unit.getEsnlPrchYn())) {
						purchaseRequiredUntPrdIds.put(unit.getPrdId() + unit.getUntSeq(), true);
					}
				}
			}
		}
		for (ProductWithRelevantInfoRVO product : productList) {
			product.setParentPkprdId(structure.getPkprdId());
			if (delegatedPrdIds.get(product.getPrdId()) != null) {
				product.setDelegated(true);	// 대표 상품 설정
			}
			if(cheapestPrdId != null && cheapestPrdId.equals(product.getPrdId())) {
				product.setCheapest(true);	// 가장 저렴이 상품으로 설정
//				product.setDelegated(true);	// 대표 상품 설정
			}
			if (purchaseRequiredPrdIds.get(product.getPrdId()) != null) {
				product.setPurchaseRequired(true);
			}
			if (!CollectionUtils.isEmpty(product.getUnitList())) {
				seekUnitAndSetRequired(purchaseRequiredUntPrdIds, product.getPrdId(), product.getUnitList());
			}
		}
	}

	/**
	 * 옵션을 찾아서 뿅뿅한다. 뿅뿅
	 * 
	 * @param purchaseRequiredUntPrdIds
	 * @param product
	 * @param unit
	 * @author removealot
	 * @since 2019. 4. 30.
	 */
	private void seekUnitAndSetRequired(HashMap<String, Boolean> purchaseRequiredUntPrdIds, String prdId, List<UnitProductWithStockRVO> unitList) {
		for (UnitProductWithStockRVO unit : unitList) {
			if (!CollectionUtils.isEmpty(unit.getChildren())) {
				seekUnitAndSetRequired(purchaseRequiredUntPrdIds, prdId, unit.getChildren());
			}
			if (StringUtils.isNotBlank(unit.getUntSeq())) {
				if (purchaseRequiredUntPrdIds.get(prdId + unit.getUntSeq()) != null) {
					unit.setPurchaseRequired(true);
				}
			}
		}
	}

	@Override
	public List<ProductWithRelevantInfoRVO> getProductListByPackproductId(final String pkprdId, final String excludePrdId,
			final ClientMediaType clientMediaType, final LocalDateTime now, final String sessionCstClsfCd, String cstId) throws RestException {
		List<String> prdIds = getProductIdListByPackproductId(pkprdId, excludePrdId);
		if (CollectionUtils.isEmpty(prdIds)) {
			return new ArrayList<ProductWithRelevantInfoRVO>(0);
		}
		List<ProductWithRelevantInfoRVO> packproductBrotherList
				= productService.getProductMinimalList(prdIds, clientMediaType, ImageSelectionType.THUMBNAIL_ONLY, now, sessionCstClsfCd, cstId);
//		for (int i = 0; i < packproductBrotherList.size(); i++) {
//			ProductWithRelevantInfoRVO ele = packproductBrotherList.get(i);
//		}
		return packproductBrotherList;
	}

	@Override
	public List<String> getProductIdListByPackproductId(final String pkprdId, final String excludePrdId) {
		return dspDbMapper.selectProductIdListByPackproductId(pkprdId, excludePrdId);
	}
	
	@Override
	public PagingVO<GoodsAssessmentRVO> getPackGoodsAssessmentList(PackGoodsAssessmentListSVO svo) {
		PagingVO<GoodsAssessmentRVO> pagingVO = new PagingVO<>(svo, dspDbMapper.getPackGoodsAssessmentListTotalCnt(svo));
		//pagingVO.setList(dspDbMapper.getPackGoodsAssessmentList(svo));
		pagingVO.setList(mainDbMapper.getPackGoodsAssessmentList(svo));
		return pagingVO;
	}
	
	@Override
	public Integer getPackGoodsAssessmentCount(PackGoodsAssessmentListSVO svo) {
		return dspDbMapper.getPackGoodsAssessmentListTotalCnt(svo);
	}
	
	@Override
	public List<ProductEvaluationScoreRVO> getPackprdEvalScr(ProductEvaluationScoreSVO svo) {
		return dspDbMapper.selectPackprdEvalScr(svo);
	}
	
	@Override
	public List<GoodsAssessmentRVO> getPackEvaluationRatioScoreList(PackGoodsAssessmentListSVO svo) {
		return dspDbMapper.getPackEvaluationRatioScoreList(svo);
	}
	
	@Override
	public GoodsAssessmentRVO getMaxPackEvaluationScoreCnt(PackGoodsAssessmentListSVO svo) {
		return dspDbMapper.getMaxPackEvaluationScoreCnt(svo);
	}
	
	@Override
	public Integer getPackproductInquiryCnt(ProductInquirySVO svo) {
		svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
		svo.setSrMclsId(PRD_INQY_SR_MCLS_ID);
		svo.setDelYn(YN_N);
		
		return dspDbMapper.selectPackproductInquiryCnt(svo);
	}

	@Override
	public PagingVO<ProductInquiryRVO> getPackproductInquiryList(ProductInquirySVO svo) {
		svo.setSrLclsId(PRD_INQY_SR_LCLS_ID);
		svo.setSrMclsId(PRD_INQY_SR_MCLS_ID);
		svo.setDelYn(YN_N);
		
		PagingVO<ProductInquiryRVO> pagingVO = new PagingVO<>(svo, dspDbMapper.selectPackproductInquiryCnt(svo));
		List<ProductInquiryRVO> inquiryList = dspDbMapper.selectPackproductInquiryList(svo);
		for (ProductInquiryRVO ele : inquiryList) {
		    if(ele.getSrPgsStsCd().equals("900")) {
		        ele.setSrHngSttCnnAnswer(ele.getSrHngSttCnnAnswer().replaceAll("(\\r\\n|\\r|\\n|\\n\\r)", "<br>"));
		    }
		}
		pagingVO.setList(inquiryList);
		return pagingVO;
	}
}
