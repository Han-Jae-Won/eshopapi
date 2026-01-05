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

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.*;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCheckBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DeliveryFeeMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageClaimMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.MypageClaimService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;

import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @since 2019. 03. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 03. 19.    theonesangdy        최초작성
 *      </pre>
 */

@Service
public class MypageClaimServiceImpl implements MypageClaimService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageClaimServiceImpl.class);

	@Autowired
	protected Aes256Cipher aes256Cipher;

	@Autowired
	private MypageClaimMapper mypageClaimMapper;

	@Autowired
	MypageOrderMapper mypageOrderMapper;

	@Autowired
	private DeliveryFeeMapper deliveryFeeMapper;

	@Autowired
	protected TempOrderMapper tempOrderMapper;

	// 페이북 머니 전용 MID
	@Value("${paybooc.kicc.mid}")
	private String payboocKiccMid;

	@Value("${paybooc.toss.mid}")
	private String payboocTossMid;

	@Value("${paybooc.smatro.mid}")
	private String payboocSmatroMid;

	@Autowired
	private MypagePayServiceImpl mypagePayService;

	/**
	 * 취소완료, 교환신청, 교환완료, 반품신청, 반품완료 총 건수 [메소드 설명] [params 설명] [return 설명] [throws
	 * 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getClaimTotalCount(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountSVO)
	 */
	@Override
	public MypageClaimTotalCountRVO getClaimTotalStatusCount(MypageClaimTotalCountSVO mypageClaimTotalCountSVO) {
//		MypageClaimTotalCountRVO mypageClaimTotalCountRVO = null;
//		mypageClaimTotalCountRVO = mypageClaimMapper.getClaimTotalStatusCount(mypageClaimTotalCountSVO); // 교환 리스트

		MypageClaimTotalCountRVO mypageClaimTotalCountRVO = new MypageClaimTotalCountRVO();

		MypageOrderClaimListSVO detailSvo = new MypageOrderClaimListSVO();
		detailSvo.setCstId(mypageClaimTotalCountSVO.getCstId());
		detailSvo.setSchEndDt(mypageClaimTotalCountSVO.getSchEndDt().replaceAll("-", ""));
		detailSvo.setSchSttDt(mypageClaimTotalCountSVO.getSchSttDt().replaceAll("-", ""));
		detailSvo.setSchOrdType("ALL");
		detailSvo.setSchType("CNT");

		detailSvo.setClaimDiv("70"); //취소
		List<MypageOrderProductRVO> cancelCnt = mypageClaimMapper.selectClaimProductList(detailSvo);
		mypageClaimTotalCountRVO.setTotCancelCmpl(cancelCnt.size());

		detailSvo.setClaimDiv("40"); //교환
		List<MypageOrderProductRVO> exchangeCnt = mypageClaimMapper.selectClaimProductList(detailSvo);
		mypageClaimTotalCountRVO.setTotExchangeCmpl(exchangeCnt.size());

		detailSvo.setClaimDiv("30"); //반품
		List<MypageOrderProductRVO> returnCnt = mypageClaimMapper.selectClaimProductList(detailSvo);
		mypageClaimTotalCountRVO.setTotReturnCmpl(returnCnt.size());

		return mypageClaimTotalCountRVO;
	}

	// 기존의 중복되던 사은품 처리 로직을 하나의 메소드로 추출
	private List<MypageOrderProductRVO> buildHierarchicalProductList(List<MypageOrderProductRVO> productList, Map<String, List<MypageOrderProductRVO>> giftMap) {
		List<MypageOrderProductRVO> hierarchical = new ArrayList<>();
		for (MypageOrderProductRVO prd : productList) {
			if (!"Y".equals(prd.getGfYn())) {
				hierarchical.add(prd);
			} else {
				addGiftList(prd, hierarchical);
			}
		}

		for (MypageOrderProductRVO prd : hierarchical) {
			if ("Y".equals(prd.getGfInclYn()) && prd.getGfList() == null) {
				prd.setGfList(giftMap.get(prd.getOrdId()));
			}
		}
		return hierarchical;
	}

	/**
	 * 취소/교환/반품 리스트 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getClaimList(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO)
	 */
	@Override
	public PagingVO<MypageClaimListRVO> getClaimList(MypageClaimListSVO svo) {
		if (svo.getClaimDivs() == null || svo.getClaimDivs().isEmpty()) {
			svo.setClaimDivs(Arrays.asList("30", "40", "90")); // 반품, 교환, 취소 등
		}

		int totalCount = mypageClaimMapper.selectClaimListCnt(svo);
		if (totalCount == 0) {
			return new PagingVO<>(svo, 0);
		}

		List<MypageClaimListRVO> claimList = mypageClaimMapper.selectClaimList(svo);

		List<String> ordIds = claimList.stream()
				.map(MypageClaimListRVO::getOrdId)
				.distinct()
				.collect(Collectors.toList());

		Map<String, List<MypageOrderProductRVO>> productMap = new HashMap<>();
		if (!ordIds.isEmpty()) {
			List<MypageOrderProductRVO> allProducts = mypageClaimMapper.selectProductListByOrdIds(ordIds);
			productMap = allProducts.stream().collect(Collectors.groupingBy(MypageOrderProductRVO::getOrdId));
		}

		Map<String, List<MypageOrderProductRVO>> giftMap = new HashMap<>();

		for (MypageClaimListRVO claim : claimList) {
			List<MypageOrderProductRVO> productList = productMap.getOrDefault(claim.getOrdId(), new ArrayList<>());

			productList = buildHierarchicalProductList(productList, giftMap);

			claim.setProductList(productList);
		}

		PagingVO<MypageClaimListRVO> pagingVo = new PagingVO<>(svo, totalCount);
		pagingVo.setList(claimList);

		return pagingVo;
	}

	/**
	 * 취소/교환/반품 리스트 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getClaimList(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListSVO)
	 */
	@Override
	public PagingVO<MypageOrderRVO> getTotalClaimList(MypageClaimListSVO svo) {
		svo.setSchEndDt(svo.getSchEndDt().replaceAll("-", ""));
		svo.setSchSttDt(svo.getSchSttDt().replaceAll("-", ""));

//		MypageOrderSVO mypageOrderSVO = new MypageOrderSVO();
//		BeanUtils.copyProperties(svo, mypageOrderSVO);
//
//		if(svo.getClaimDivs().isEmpty()){
//			List<String> schClsfCd = new ArrayList<>();
//			schClsfCd.add("70");	//취소
//			schClsfCd.add("30");	//반품
//			schClsfCd.add("40");	//교환
//
//			mypageOrderSVO.setSchClsfCd(schClsfCd);	//주문상태
//		}else{
//			boolean allNull = svo.getClaimDivs().stream().allMatch(Objects::isNull);
//			if (allNull) {
//				List<String> schClsfCd = new ArrayList<>();
//				schClsfCd.add("70");	//취소
//				schClsfCd.add("30");	//반품
//				schClsfCd.add("40");	//교환
//
//				mypageOrderSVO.setSchClsfCd(schClsfCd);	//주문상태
//			}else {
//				mypageOrderSVO.setSchClsfCd(svo.getClaimDivs());	//주문상태
//			}
//		}
//		mypageOrderSVO.setSchPageName("claimList");

//		if(!svo.getSchOrdTypes().isEmpty()){ // 상품유형
//			mypageOrderSVO.setSchOrdType(svo.getSchOrdTypes().get(0));
//		}

		MypageOrderClaimListSVO detailSvo = new MypageOrderClaimListSVO();
		BeanUtils.copyProperties(svo, detailSvo);

		detailSvo.setCstId(svo.getCstId());
		detailSvo.setClaimDivs(svo.getClaimDivs());

		detailSvo.setClaimDiv("ALL");
		boolean allNullClaimDivs = svo.getClaimDivs().stream().allMatch(Objects::isNull);
		if(svo.getClaimDivs().isEmpty() || allNullClaimDivs){
			detailSvo.setClaimDiv("ALL");
		}else{
			detailSvo.setClaimDiv(svo.getClaimDivs().get(0));
		}
		detailSvo.setKeyword(svo.getKeyword());
		detailSvo.setSchSttDt(svo.getSchSttDt());
		detailSvo.setSchEndDt(svo.getSchEndDt());

		detailSvo.setSchOrdType("ALL");
		boolean allNullArrOrdType = svo.getArrOrdType().stream().allMatch(Objects::isNull);
		if(svo.getArrOrdType().isEmpty() || allNullArrOrdType){
			detailSvo.setSchOrdType("ALL");
		}else{
			detailSvo.setSchOrdType(svo.getArrOrdType().get(0));
		}
		detailSvo.setSchType("CNT");

		if(!"ALL".equals(detailSvo.getClaimDiv()) && !"70".equals(detailSvo.getClaimDiv()) && !"40".equals(detailSvo.getClaimDiv()) && !"30".equals(detailSvo.getClaimDiv())){
			LOG.info(">>>>>>>>>>>>>getTotalClaimList claimDiv error detailSvo : {}",detailSvo);
			PagingVO<MypageOrderRVO> errorPagingVo = new PagingVO<>(detailSvo, 0);
			errorPagingVo.setList(new ArrayList<>());
			return errorPagingVo;
		}

		if(!"ALL".equals(detailSvo.getSchOrdType()) && !"01".equals(detailSvo.getSchOrdType()) && !"02".equals(detailSvo.getSchOrdType()) && !"03".equals(detailSvo.getSchOrdType())){
			LOG.info(">>>>>>>>>>>>>getTotalClaimList SchOrdType error detailSvo : {}",detailSvo);
			PagingVO<MypageOrderRVO> errorPagingVo = new PagingVO<>(detailSvo, 0);
			errorPagingVo.setList(new ArrayList<>());
			return errorPagingVo;
		}

		if (StringUtils.isEmpty(detailSvo.getSchSttDt()) || StringUtils.isEmpty(detailSvo.getSchEndDt())) {
			LOG.info(">>>>>>>>>>>>>getTotalClaimList SchDt error detailSvo : {}",detailSvo);
			PagingVO<MypageOrderRVO> errorPagingVo = new PagingVO<>(detailSvo, 0);
			errorPagingVo.setList(new ArrayList<>());
			return errorPagingVo;
		}

		if (StringUtils.isEmpty(detailSvo.getCstId())) {
			LOG.info(">>>>>>>>>>>>>getTotalClaimList CstId error detailSvo : {}",detailSvo);
			PagingVO<MypageOrderRVO> errorPagingVo = new PagingVO<>(detailSvo, 0);
			errorPagingVo.setList(new ArrayList<>());
			return errorPagingVo;
		}

		List<MypageOrderProductRVO> cnt = mypageClaimMapper.selectClaimProductList(detailSvo);

		PagingVO<MypageOrderRVO> pagingVo = new PagingVO<>(detailSvo, cnt.size());

		detailSvo.setSchType("LIST");
		List<MypageOrderProductRVO> prdRvos = mypageClaimMapper.selectClaimProductList(detailSvo);

		List<MypageOrderRVO> mypageClaimListRVO = new ArrayList<>();
//		List<MypageOrderProductRVO> hierarchical = new ArrayList<>();// 계층형 구조로 변경

		for (MypageOrderProductRVO prd : prdRvos) {
			if ("Y".equals(prd.getGfInclYn())) {
				detailSvo.setOrdId(prd.getOrdId());
				detailSvo.setOrgOrdId(prd.getOrgOrdId());
				detailSvo.setGfPrdtOrdId(prd.getOrdId());
				detailSvo.setGfPrdtOrdSeq(prd.getOrdSeq());
				detailSvo.setSchType("GIFT");
				if (!StringUtils.isEmpty(prd.getOrdSeqListStr())) {
					String ordSeqList = prd.getOrdSeqListStr();
					List<String> ordSeqArray = Arrays.asList(ordSeqList.split(","));
					detailSvo.setGfPrdtOrdSeqList(ordSeqArray);
				}else{
					detailSvo.setGfPrdtOrdSeqList(new ArrayList<>());
				}
				prd.setGfList(mypageClaimMapper.selectClaimProductList(detailSvo));
			}

			// 클레임 주문의 사은품 정보가 없을 경우 원주문 사은품 정보 조회
			if ("Y".equals(prd.getGfInclYn()) && prd.getGfList() == null) {
				prd.setGfList(mypageClaimMapper.selectGiftProductList(prd));
			}

			if("30".equals(prd.getClaimDiv())){
				// 반품 취소 가능 여부 체크
				// OrdStsCd: 56(회수운송장출력)
				// ordStsCdChk true면 반품 취소 불가
				boolean ordStsCdChk = Integer.parseInt(prd.getOrdStsCd()) > 56;

				// 반품 취소 가능 여부 체크
				// 선환불여부 Y가 하나라도 있으면 반품 취소 불가
				// preRfnYnChk true면 반품 취소 불가
				boolean preRfnYnChk = "Y".equals(prd.getPreRfnYn());

				// 반품 취소 가능 여부 체크
				//사은품포함여부
				// gfInclYnChk true면 반품 취소 불가
				boolean gfInclYnChk = "Y".equals(prd.getGfInclYn());

				prd.setReturnCancelYn(ordStsCdChk || preRfnYnChk || gfInclYnChk ? "N" : "Y");
			}

			MypageOrderRVO rvo = new MypageOrderRVO();
			rvo.setOrgOrdId(prd.getOrgOrdId());
			rvo.setOrdId(prd.getOrdId());
			rvo.setOrdType(prd.getOrdType());
			rvo.setOrderType(prd.getOrderType());
			rvo.setOrdDtm(prd.getDateOrdDtm());
			rvo.setClaimDtm(prd.getDateClaimDtm());

			List<MypageOrderProductRVO> productList = new ArrayList<>();
			productList.add(prd);
			rvo.setProductList(productList);
			mypageClaimListRVO.add(rvo);
		}

//		List<MypageOrderRVO> mypageClaimListRVO = new ArrayList<>();
//
//		for (MypageOrderProductRVO prd : prdRvos) {
//			MypageOrderRVO rvo = new MypageOrderRVO();
//			rvo.setOrdId(prd.getOrdId());
//			rvo.setOrdType(prd.getOrdType());
//			rvo.setOrderType(prd.getOrderType());
//			rvo.setOrdDtm(prd.getDateOrdDtm());
//			rvo.setClaimDtm(prd.getDateClaimDtm());
//
//			List<MypageOrderProductRVO> productList = new ArrayList<>();
//			productList.add(prd);
//			rvo.setProductList(productList);
//			mypageClaimListRVO.add(rvo);
//		}





//		List<MypageOrderRVO> mypageClaimListRVO = mypageOrderMapper.selectOrderList(mypageOrderSVO);
//
//		for (MypageOrderRVO rvo : mypageClaimListRVO) {
//			MypageOrderDetailSVO detailSvo = new MypageOrderDetailSVO();
//			detailSvo.setCstId(svo.getCstId());
////			detailSvo.setOrdId(rvo.getOrdId());
////			detailSvo.setSchOrdType(rvo.getOrdType());
//			detailSvo.setClaimDivs(svo.getClaimDivs());
//			detailSvo.setKeyword(svo.getKeyword());
//
//			List<MypageOrderProductRVO> prdRvos = mypageClaimMapper.selectClaimProductList(detailSvo);
//
//			// 반품 상세 상품 합치기  start
//			// 상품 목록 중에 반품이 아닌 애들은 일단 제거
//			List<MypageOrderProductRVO> prdRvosWithoutClaim30 = prdRvos.stream()
//					.filter(o -> !"30".equals(o.getClaimDiv()))
//					.collect(Collectors.toList());
//
//			// 상품 목록 중에 반품인 애들만 가져오기
//			List<MypageOrderProductRVO> filteredList = prdRvos.stream()
//					.filter(o -> "30".equals(o.getClaimDiv()))
//					.collect(Collectors.toList());
//
//			// 상품 목록 중에 반품인 애들 중 주문번호로 합치기
//			Map<String, List<MypageOrderProductRVO>> groupedByOrdId = filteredList.stream()
//					.collect(Collectors.groupingBy(MypageOrderProductRVO::getOrdId));
//
//			List<MypageOrderProductRVO> resultList = groupedByOrdId.entrySet().stream()
//					.map(entry -> {
//						List<MypageOrderProductRVO> groupList = entry.getValue();
//
//						// 반품 상품중에 주문상태가 제일 진행 되지 않은 상태가져오기
//						String minOrdStsCd = groupList.stream()
//								.map(MypageOrderProductRVO::getOrdStsCd)
//								.min(String::compareTo)
//								.orElse(null);
//
//						// 반품 상품중에 주문상태가 제일 진행 되지 않은 상태 첫번째 상품 가져오기
//						MypageOrderProductRVO baseData = groupList.stream()
//								.filter(o -> o.getOrdStsCd().equals(minOrdStsCd))
//								.findFirst()
//								.orElse(null);
//
//						// 반품 상품 데이터 수량 합치기(사은품이 아닌 것들만 합치기)
//						int totalOrdQty = groupList.stream()
//								.filter(o -> "N".equals(o.getGfYn()))
//								.mapToInt(MypageOrderProductRVO::getOrdQty)
//								.sum();
//
//						// 반품 상품 데이터 주문금액 합치기(사은품이 아닌 것들만 합치기)
//						BigDecimal totalOrdAmt = groupList.stream()
//								.filter(o -> "N".equals(o.getGfYn()))
//								.map(MypageOrderProductRVO::getOrdAmt)          // BigDecimal 반환
//								.filter(Objects::nonNull)                        // 혹시 null 값 있으면 걸러주기
//								.reduce(BigDecimal.ZERO, BigDecimal::add);      // 0부터 모두 더하기
//
//						// 반품 취소 가능 여부 체크
//						// OrdStsCd: 56(회수운송장출력)
//						// ordStsCdChk true면 반품 취소 불가
//						boolean ordStsCdChk = groupList.stream().anyMatch(o -> Integer.parseInt(o.getOrdStsCd()) > 56);
//
//						// 반품 취소 가능 여부 체크
//						// 선환불여부 Y가 하나라도 있으면 반품 취소 불가
//						// preRfnYnChk true면 반품 취소 불가
//						boolean preRfnYnChk = groupList.stream().anyMatch(o -> "Y".equals(o.getPreRfnYn()));
//
//						// 반품 취소 가능 여부 체크
//						//사은품포함여부
//						// gfInclYnChk true면 반품 취소 불가
//						boolean gfInclYnChk = groupList.stream().anyMatch(o -> "Y".equals(o.getGfInclYn()));
//
//						if (baseData != null) {
//							// 복사 생성자 또는 수동 복사 필요 (BeanUtils.copyProperties 등 사용 가능)
//							MypageOrderProductRVO newData = new MypageOrderProductRVO();
//							BeanUtils.copyProperties(baseData, newData);
//							newData.setOrdQty(totalOrdQty);
//							newData.setOrdAmt(totalOrdAmt);
//							newData.setReturnCancelYn(ordStsCdChk || preRfnYnChk || gfInclYnChk ? "N" : "Y");
//							return newData;
//						} else {
//							return null; // 혹은 적절한 기본값
//						}
//					})
//					.filter(Objects::nonNull)
//					.collect(Collectors.toList());
//
//			// 반품이 아닌 상품 제거 했던것들 다시 합치기
//			List<MypageOrderProductRVO> finalList = new ArrayList<>(prdRvosWithoutClaim30);
//			finalList.addAll(resultList);
//
//			prdRvos = finalList;
//			// 반품 상세 상품 합치기 end
//
//			// 기프티쇼 상품 예약발송에서 취소된 건들 합치기 START
//			if("02".equals(rvo.getOrdType())){ // 기프티쇼
//				// 1. ClaimDiv == "90" 인 애들만 모으기
//				List<MypageOrderProductRVO> claim90List = prdRvos.stream()
//						.filter(o -> "90".equals(o.getClaimDiv()))
//						.collect(Collectors.toList());
//
//				if (!claim90List.isEmpty()) {
//					// 2. 수량 합계 (사은품 제외)
//					int totalOrdQty = claim90List.stream()
//							.filter(o -> "N".equals(o.getGfYn()))
//							.mapToInt(MypageOrderProductRVO::getOrdQty)
//							.sum();
//
//					// 3. 금액 합계 (사은품 제외)
//					BigDecimal totalOrdAmt = claim90List.stream()
//							.filter(o -> "N".equals(o.getGfYn()))
//							.map(MypageOrderProductRVO::getOrdAmt)
//							.filter(Objects::nonNull)
//							.reduce(BigDecimal.ZERO, BigDecimal::add);
//
//					// 4. 대표 데이터 하나 선택 (예: 첫번째)
//					MypageOrderProductRVO baseData = claim90List.get(0);
//
//					// 5. 새 객체 만들어서 합계 반영
//					MypageOrderProductRVO mergedData = new MypageOrderProductRVO();
//					BeanUtils.copyProperties(baseData, mergedData);
//					mergedData.setOrdQty(totalOrdQty);
//					mergedData.setOrdAmt(totalOrdAmt);
//
//					// 6. 기존 prdRvos 에서 ClaimDiv == "90" 은 제거
//					prdRvos = prdRvos.stream()
//							.filter(o -> !"90".equals(o.getClaimDiv()))
//							.collect(Collectors.toList());
//
//					// 7. 합쳐진 데이터만 다시 추가
//					prdRvos.add(mergedData);
//				}
//			}
//			// 기프티쇼 상품 예약발송에서 취소된 건들 합치기 END
//
//			prdRvos.sort(Comparator
//					.comparing(MypageOrderProductRVO::getOrdId, Comparator.reverseOrder())
//					.thenComparing(MypageOrderProductRVO::getOrdSeq)
//					.thenComparing(MypageOrderProductRVO::getOrdCnlSeq, Comparator.nullsFirst(Comparator.naturalOrder()))
//			);
//
//			List<MypageOrderProductRVO> hierarchical = new ArrayList<>();// 계층형 구조로 변경
//
//			for (MypageOrderProductRVO prd : prdRvos) {
//				if (!"Y".equals(prd.getGfYn())) {
//					hierarchical.add(prd);
//				} else {
//					addGiftList(prd, hierarchical);
//				}
//			}
//
//			// 클레임 주문의 사은품 정보가 없을 경우 원주문 사은품 정보 조회
//			for (MypageOrderProductRVO prd : hierarchical) {
//				if ("Y".equals(prd.getGfInclYn()) && prd.getGfList() == null) {
//					prd.setGfList(mypageClaimMapper.selectGiftProductList(prd));
//				}
//			}
//
//			rvo.setProductList(hierarchical);
//		}

		pagingVo.setList(mypageClaimListRVO);

		return pagingVo;
	}

	/**
	 * 취소/교환/반품 상세 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getClaimDetail(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDetailSVO)
	 */
	@Override
	public List<MypageClaimDetailRVO> getClaimDetail(MypageClaimDetailSVO mypageClaimDetailSVO) {
		List<MypageClaimDetailRVO> mypageClaimDetailRVO = null;
		String claimDiv = mypageClaimDetailSVO.getClaimDiv();
		if ("40".equals(claimDiv)) {
			mypageClaimDetailRVO = mypageClaimMapper.getClaimExchangeDetail(mypageClaimDetailSVO); // 교환 상세
		} else if ("90".equals(claimDiv)) {
			mypageClaimDetailRVO = mypageClaimMapper.getClaimCancelDetail(mypageClaimDetailSVO); // 취소 상세
		} else {
			mypageClaimDetailRVO = mypageClaimMapper.getClaimReturnDetail(mypageClaimDetailSVO); // 반품 상세
		}

		for (int j = 0; j < mypageClaimDetailRVO.size(); j++) {
			MypageClaimGiftListSVO mypageClaimGiftListSVO = new MypageClaimGiftListSVO();
			String gfInclYn = mypageClaimDetailRVO.get(j).getGfInclYn();
			if (!"Y".equals(gfInclYn)) {
				String gfPrdtOrdId = mypageClaimDetailRVO.get(j).getGfPrdtOrdId(); // 사은품본품주문ID
				String gfPrdtOrdSeq = mypageClaimDetailRVO.get(j).getGfPrdtOrdSeq(); // 사은품본품주문일련번호
				mypageClaimGiftListSVO.setGfPrdtOrdId(gfPrdtOrdId);
				mypageClaimGiftListSVO.setGfPrdtOrdSeq(gfPrdtOrdSeq);
//				mypageClaimDetailRVO.get(j).setGiftList(mypageClaimMapper.getClaimGiftList(mypageClaimGiftListSVO)); // 취소/교환/반품 사은품 목록
			}
		}

		return mypageClaimDetailRVO;
	}

	/**
	 * 상품 배송비 조회(제주, 도서산간 포함) [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getProductDeliveryAmt(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimDeliveryAmtSVO)
	 */
	@Override
	public BigDecimal getProductDeliveryAmt(MypageClaimDeliveryAmtSVO svo) {
		BigDecimal totalDlvAmt = BigDecimal.ZERO;
		BigDecimal exnDlvAmt = BigDecimal.ZERO;

		for (MypageOrderClaimProductSVO prd : svo.getProductList()) {
			//"색상,사이즈,디자인 등 불만족" 고객귀책 배송비 조회
			if ("922701".equals(prd.getCsClsCdVal())) {
				// 배송지역구분코드 구하기
				DeliveryFeeSVO dlvfSVO = new DeliveryFeeSVO();

				List<DeliveryFeeProductSVO> productSVOList = new ArrayList<>();

				DeliveryFeeProductSVO dlvfPrdSVO = new DeliveryFeeProductSVO();
				dlvfPrdSVO.setPrdId(prd.getPrdId());

				productSVOList.add(dlvfPrdSVO);

				dlvfSVO.setProductSVOList(productSVOList);

				// 반품 배송비 계산(제주/도서산산 포함)
				if (StringUtils.isEmpty(svo.getCstDlvAddrId())) {
					dlvfSVO.setZipNo(svo.getNewZipNo());
					dlvfSVO.setDlvBscAddr(svo.getNewLnmBscAddr());
				}else {
					dlvfSVO.setCstDlvAddrId(svo.getCstDlvAddrId());
				}

				MypageClaimExchangeProductSVO exnPrd = new MypageClaimExchangeProductSVO();

				// KSHOPSR-1162 제주도/도서산간 지역 추가 배송비 미부과
				String dlvArTpCd = deliveryFeeMapper.selectDlvArTpCd(dlvfSVO);

				if (StringUtil.isEmpty(dlvArTpCd)) {
					dlvArTpCd = deliveryFeeMapper.selectRnmDlvArTpCd(dlvfSVO);
				}

				exnPrd.setDlvArTpCd(StringUtils.defaultString(dlvArTpCd,"10"));
				exnPrd.setPrdId(prd.getPrdId());

				exnDlvAmt = mypageClaimMapper.selectExnDeliveryAmt(exnPrd);

				if (exnDlvAmt != null) {
					totalDlvAmt = totalDlvAmt.add(exnDlvAmt.multiply(BigDecimal.valueOf(prd.getOptQty())));
				}
			}
		}

		return totalDlvAmt;
	}

	@Override
	public List<OrderSheetProductRVO> getOrderPayChangePrdIdList(MypageClaimPayChangeSVO svo) {
		return mypageOrderMapper.selectOrderPayChangePrdIdList(svo);
	}

	/**
	 * 상품 배송비 조회(제주, 도서산간 포함) [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#getOrderPayInfo(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPaySVO)
	 */
	@Override
	public MypageOrderPayRVO getOrderPayInfo(MypageOrderPaySVO mypageOrderPaySVO) {
		MypageOrderPayRVO rvo = null;

		MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
		svo.setOrdId(mypageOrderPaySVO.getOrdId());
		svo.setPayId(mypageOrderPaySVO.getPayId());

		List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(svo);

		if (payList.size() > 0) {
			rvo = payList.get(0);
		}

		return rvo;
	}

	/*
	 * 임시주문ID 조회
	 */
	@Override
	public MypageOrderRVO selectTmpOrdSeq(String ordId) throws RestException {
		return tempOrderMapper.selectTmpOrdSeq(ordId);
	}


	/*
	 * merchantData 조회
	 */
	@Override
	public MypageOrderRVO selectWpayLinkCnn(String tmpOrdId) throws RestException {
		return mypageOrderMapper.selectWpayLinkCnn(tmpOrdId);
	}

	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdCnlSeq().equals(rvo.getOrdCnlSeq()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}

	/**
	 * 상품 배송비 조회(제주, 도서산간 포함) [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emtc.cstord.api.service.MypageClaimService#saveOrderExchCan(com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimExchangeCancelSVO)
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public MypageClaimExchangeCancelResultRVO saveOrderExchCan(MypageClaimExchangeCancelSVO svo) throws RestException {
		LOG.info(">>>>>>>>>>>>>saveOrderExchCan svo :{}",svo);

		MypageClaimExchangeCancelResultRVO rvo = new MypageClaimExchangeCancelResultRVO();

		List<MypageClaimExchangeCancelRVO> exchCanList = mypageClaimMapper.selectExchCanList(svo);

		/*결제 취소*/
		//교환배송비결제내역을 조회한다.
		List<MypageClaimExchangeCancelDlvpPayRVO> rtnCnlDlvpPayList= mypageClaimMapper.selectRtnCnlDlvpPayList(svo);

		LOG.info(">>>>>>>>>>>>>saveOrderExchCan rtnCnlDlvpPayList :{}",rtnCnlDlvpPayList);

		if(exchCanList.size() < 2) {
//			rvo.setResultCode("9999");
//			rvo.setResultMessage("교환취소 가능 상품이 없습니다.");
//			return rvo;
			throw new RestException(HttpStatus.BAD_REQUEST, "교환취소 가능 상품이 없습니다.");
		}

		// ORD_CLSF_CD 45: 교환반품
		// OrdStsCd: 56(회수운송장출력)
		// exchReturnOrdStsCdChk true면 교환 취소 불가
		boolean exchReturnOrdStsCdChk = exchCanList.stream().filter(o -> "45".equals(o.getOrdClsfCd())).anyMatch(o -> Integer.parseInt(o.getOrdStsCd()) > 56);
		if(exchReturnOrdStsCdChk) {
//			rvo.setResultCode("9999");
//			rvo.setResultMessage("교환취소가 불가능한 상태입니다.");
//			return rvo;
			throw new RestException(HttpStatus.BAD_REQUEST, "교환취소가 불가능한 상태입니다.");
		}

		// ORD_CLSF_CD 40: 교환주문
		// OrdStsCd: 30(출하지시)
		// exchOrdStsCdChk true면 교환 취소 불가
		boolean exchOrdStsCdChk = exchCanList.stream().filter(o -> "40".equals(o.getOrdClsfCd())).anyMatch(o -> Integer.parseInt(o.getOrdStsCd()) > 30);
		if(exchOrdStsCdChk) {
//			rvo.setResultCode("9999");
//			rvo.setResultMessage("교환취소가 불가능한 상태입니다.");
//			return rvo;
			throw new RestException(HttpStatus.BAD_REQUEST, "교환취소가 불가능한 상태입니다.");

		}

		for (MypageClaimExchangeCancelRVO exchCan : exchCanList) {
			if (exchCan.getRmQty() == 0) {
//				rvo.setResultCode("9999");
//				rvo.setResultMessage("교환취소 가능수량이 부족합니다.");
//				return rvo;
				throw new RestException(HttpStatus.BAD_REQUEST, "교환취소 가능수량이 부족합니다.");
			}

			Map<String, Object> param = new HashMap<String, Object>();

			// 주문상품 교환수량 업데이트
			if (exchCan.getJbfOrdId() != null && !"".equals(exchCan.getJbfOrdId())) {
				param.put("ordId", exchCan.getJbfOrdId());
				param.put("ordSeq", exchCan.getJbfOrdSeq());
			} else {
				param.put("ordId", exchCan.getOrgOrdId());
				param.put("ordSeq", exchCan.getOrgOrdSeq());
			}

			// 교환주문
			if ("40".equals(exchCan.getOrdClsfCd())) {
				param.put("rtnQty", exchCan.getOrdQty() * -1);

				//운송장 취소 상태 변경 프로시저
				//25: 업체지시, 30: 출하지시
				if("25".equals(exchCan.getOrdStsCd()) || "30".equals(exchCan.getOrdStsCd())) {
					//1-4. 업체지시 후 주문취소 시 물류 프로시저 호출
					SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
					vo.setOrdId(exchCan.getOrdId());
					vo.setOrdSeq(exchCan.getOrdSeq());
					vo.setOrdCnlQty(exchCan.getOrdQty());
					vo.setUserId(svo.getInstprId());

					mypageOrderMapper.callSpFulInvcStsCnl(vo);

					if (!"00000".equals(vo.getOutResultCode())) {
//						rvo.setResultCode("9999");
//						rvo.setResultMessage("운송장 상태 변경 프로시저 오류");
//						return rvo;
						throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
					}
				}
			}else{ //교환반품
				param.put("rtnQty", 0);

				//50: 회수지시, 56: 회수운송장출력
				if("50".equals(exchCan.getOrdStsCd()) || "56".equals(exchCan.getOrdStsCd())) {
					SpFulInvcStsCnlVO vo = new SpFulInvcStsCnlVO();
					vo.setOrdId(exchCan.getOrdId());
					vo.setOrdSeq(exchCan.getOrdSeq());
					vo.setOrdCnlQty(exchCan.getOrdQty());
					vo.setUserId(svo.getInstprId());

					mypageOrderMapper.callSpFulInvcStsCnl(vo);

					if (!"00000".equals(vo.getOutResultCode())) {
//						rvo.setResultCode("9999");
//						rvo.setResultMessage("운송장 상태 변경 프로시저 오류");
//						return rvo;
						throw new RestException(HttpStatus.BAD_REQUEST, "운송장 상태 변경 프로시저 오류");
					}
				}
			}

			param.put("mdfprId", svo.getMdfprId());
			mypageClaimMapper.updateShipCanBscD(param);

			MypageClaimExchangeCancelBscSVO mypageClaimExchangeCancelBscSVO = new MypageClaimExchangeCancelBscSVO();
			mypageClaimExchangeCancelBscSVO.setOrdId(exchCan.getOrdId());
			mypageClaimExchangeCancelBscSVO.setOrdSeq(exchCan.getOrdSeq());
			mypageClaimExchangeCancelBscSVO.setOrdStsCd("90");
			mypageClaimExchangeCancelBscSVO.setOrdCnlQty(exchCan.getOrdQty());
			mypageClaimExchangeCancelBscSVO.setRmQty(0);
			mypageClaimExchangeCancelBscSVO.setTotalRmDsnAmt(BigDecimal.ZERO);
			mypageClaimExchangeCancelBscSVO.setTotalRmAmt(BigDecimal.ZERO);
			mypageClaimExchangeCancelBscSVO.setTotalRmNamt(BigDecimal.ZERO);
			mypageClaimExchangeCancelBscSVO.setTotalRmVatAmt(BigDecimal.ZERO);
			mypageClaimExchangeCancelBscSVO.setMdfprId(svo.getMdfprId());
//			input.put("rtnExnCnlRsnVal", "");
//			input.put("cnlAcpWayTpCd", "01"); //전화

			mypageClaimMapper.updateExchCanBscD(mypageClaimExchangeCancelBscSVO);

			// 교환주문
			if ("40".equals(exchCan.getOrdClsfCd())) {
				Map<String, Object> dlvParam = new HashMap<String, Object>();
				dlvParam.put("ordId", exchCan.getOrdId());
				dlvParam.put("ordSeq", exchCan.getOrdSeq());

				MypageClaimExchangeCancelRVO dlvf = mypageClaimMapper.selectExchDlvfCan(dlvParam);
				if (dlvf != null) {
					MypageClaimExchangeProductSVO excSvo = new MypageClaimExchangeProductSVO();
					excSvo.setNewOrdId(dlvf.getOrdId());
					excSvo.setExnCstDlvAddrId(dlvf.getCstDlvAddrId());
					excSvo.setDlvfOtkClsfCd("41");
					excSvo.setExnOrdSeq(dlvf.getOrdSeq());
					excSvo.setDlrId(dlvf.getDlrId());
					excSvo.setDlvPnpTpCd(dlvf.getDlvPnpTpCd());
					excSvo.setDlvfAmt(dlvf.getDlvfAmt());
					excSvo.setCsHngPayNo(dlvf.getCsHngPayNo());
					excSvo.setInstprId(svo.getInstprId());
					excSvo.setMdfprId(svo.getMdfprId());
					mypageClaimMapper.insertOrdOrdDlvfD(excSvo);
				}

				/* 재고선점 취소*/
				Map<String, Object> ordOrdbscDInfo = new HashMap<String, Object>();

				//상품재고정보 조회(이전 재고 정보)
				ordOrdbscDInfo.put("ordStockHngTpCd", "120");
				ordOrdbscDInfo.put("ordId", exchCan.getOrdId());
				ordOrdbscDInfo.put("ordSeq", exchCan.getOrdSeq());
				ordOrdbscDInfo.put("prdChcSeq", exchCan.getPrdChcSeq());

				MypageClaimExchangePreOrdOrdStockRVO preOrdOrdStockDInfo = mypageClaimMapper.selectPreOrdOrdStockD(ordOrdbscDInfo);
				if (preOrdOrdStockDInfo != null) {
					MypageClaimExchangeProductSVO mypageClaimExchangeListSVO = new MypageClaimExchangeProductSVO();

					//취소 재고 인서트
					mypageClaimExchangeListSVO.setInstprId(svo.getInstprId());
					mypageClaimExchangeListSVO.setMdfprId(svo.getMdfprId());
					mypageClaimExchangeListSVO.setOrdStockHngTpCd("130");
					mypageClaimExchangeListSVO.setPrdId(preOrdOrdStockDInfo.getPrdId());
					mypageClaimExchangeListSVO.setUntPrdId(preOrdOrdStockDInfo.getUntPrdId());
					mypageClaimExchangeListSVO.setWhNo(preOrdOrdStockDInfo.getWhNo());
					mypageClaimExchangeListSVO.setInvcId(preOrdOrdStockDInfo.getInvcId());
					mypageClaimExchangeListSVO.setOrdId(preOrdOrdStockDInfo.getOrdId());
					mypageClaimExchangeListSVO.setOrdSeq(preOrdOrdStockDInfo.getOrdSeq());
					mypageClaimExchangeListSVO.setOrdQtyTpCd(preOrdOrdStockDInfo.getOrdQtyTpCd());
					mypageClaimExchangeListSVO.setOrdQty(preOrdOrdStockDInfo.getOrdQty());
					mypageClaimExchangeListSVO.setPrdChcSeq(preOrdOrdStockDInfo.getPrdChcSeq());

					mypageClaimMapper.insertExchabgeCancelOrdOrdStockD(mypageClaimExchangeListSVO);
				}
			}
		}



		// 결제취소 목록
		List<MypageOrderPayRVO> cnlPayList = new ArrayList<MypageOrderPayRVO>();

		// 결제 취소 목록
		List<OrderPaySVO> payCancelList = new ArrayList<OrderPaySVO>();

		for (MypageClaimExchangeCancelDlvpPayRVO rtnCnlDlvpPay : rtnCnlDlvpPayList) {
			MypageOrderDetailSVO mypageOrderDetailSVO = new MypageOrderDetailSVO();
			mypageOrderDetailSVO.setOrdId(svo.getOrdId());
			mypageOrderDetailSVO.setPayId(rtnCnlDlvpPay.getPayId());

			List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(mypageOrderDetailSVO);
			LOG.info(">>>>>>>>>>>>>saveOrderExchCan payList :{}",payList);

			// 총취소금액
			BigDecimal totalCnlAmt = BigDecimal.ZERO;

			for (MypageOrderPayRVO pay : payList) {
				LOG.info(">>>>>>>>>>>>>saveOrderExchCan pay :{}", pay);
				LOG.info(">>>>>>>>>>>>>saveOrderExchCan PayMnsCtlId :{}", pay.getPayMnsCtlId());
				LOG.info(">>>>>>>>>>>>>saveOrderExchCan MID :{}", pay.getMid());

				if (pay.getPayMnsIdNo() != null) {
					pay.setPayMnsIdNo(aes256Cipher.decrypt(pay.getPayMnsIdNo()));
				}

				// 페이북 머니 전용인경우 구분값 처리 (화면에서 카드번호 미노출 처리필요)
				if (payboocKiccMid.equals(pay.getMid()) || payboocTossMid.equals(pay.getMid()) || payboocSmatroMid.equals(pay.getMid())) {
					pay.setPayboocMoneyPayYn(CodeConstants.YN_Y);
				}

				// 현금(무통장) 또는 휴대폰
				if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(pay.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId())){
					throw new RestException(HttpStatus.BAD_REQUEST, "현금(무통장) 또는 휴대폰 교환취소는 고객센터(1899-2211)로 문의해 주시기 바랍니다.");
				}

				if ("N".equals(pay.getCnlYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) > 0) {
					pay.setBlanceAmt(pay.getRfnPssAmt());
					totalCnlAmt.add(pay.getRfnPssAmt());
				}else{
					throw new RestException(HttpStatus.BAD_REQUEST, "환불 가능 금액이 없습니다.");
				}

				if (pay.getBlanceAmt() != null && pay.getBlanceAmt().compareTo(BigDecimal.ZERO) > 0) {
					// 처리시스템구분코드
					String hngSysTpCs = "";

					// 시스템ID set
					if ("005".equals(svo.getMdaTpCd())) {
						hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_MC;
					} else {
						hngSysTpCs = CodeConstants.HNG_SYS_TP_CD_EC;
					}

					pay.setCncrId(svo.getCstId());
					pay.setInstprId(svo.getInstprId());
					pay.setMdfprId(svo.getInstprId());
					pay.setHngSysTpCd(hngSysTpCs);

//					pay.setTotalDlvfAmt(totalDlvfAmt);
//					pay.setNaverPayCancelPrdList(naverPayCancelPrdList);

					// 페이북 여부
					pay.setPayboocYn(svo.getPayboocYn());
					pay.setPayboocYn("N");
					//교환취소여부
					pay.setExchangeCancelYn("Y");
					cnlPayList.add(pay);
				}else{
					throw new RestException(HttpStatus.BAD_REQUEST, "환불 가능 금액이 없습니다.");
				}
			}

			LOG.info(">>>>>>>>>>>>>saveOrderExchCan cnlPayList :{}",cnlPayList);
			if (cnlPayList.size() > 0 && totalCnlAmt.compareTo(BigDecimal.ZERO) == 0) {
				payCancelList = mypagePayService.setPayCancel(cnlPayList, new MypageOrderRefundSVO());
				LOG.info(">>>>>>>>>>>>>saveOrderExchCan payCancelList :{}",payCancelList);
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "환불 금액이 올바르지 않습니다.");
			}
		}

//		ordCstIntgHMapper.updateOrdCstOrdPrstS(cstMap); //최종접속이력
		rvo.setResultCode("0000");

		return rvo;
	}
}
