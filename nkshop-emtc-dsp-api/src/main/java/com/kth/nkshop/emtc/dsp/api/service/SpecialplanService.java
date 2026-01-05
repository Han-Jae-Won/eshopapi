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

package com.kth.nkshop.emtc.dsp.api.service;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithTopContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;

/**
 * 기획전 API 서비스
 *
 * @author removealot
 * @since 2019. 1. 25.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자                수정내용
 * -------------  -------     -------------------
 * 2019. 1. 25.   removealot  최초 생성
 * 2019. 2. 15.   removealot  svo 제거
 *      </pre>
 */
public interface SpecialplanService {

	/**
	 * 기획전 개수 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param ctgrCdId 카테고리ID, 셋 중에 하나만 사용, 우선순위 1
	 * @param prdId 상품ID, 셋 중에 하나만 사용, 우선순위 2
	 * @param prdIds 상품ID 목록, 셋 중에 하나만 사용, 우선순위 3
	 * @param orderCondition blank 혹은 'for-product', 'for-product'일 땐 조회조건을 최근 전시시작일 순, 종료일이 오늘 기준 1년 후 까지로 제한
	 * @param expoMmrClsfCd 노출회원유형코드, 필수
	 * @param expoMdaTpCd 노출매체구분코드, 필수
	 * @param currentDateTime 테스트 시각, 생략하면 DB 기준 현재 시각 기준으로 조회
	 * @return
	 */
	int getSpecialplanCount(String ctgrCdId, String prdId, String[] prdIds, String orderCondition,
			String expoMmrClsfCd, String expoMdaTpCd, String currentDateTime);

	/**
	 * 기획전 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param startRow 조회 시작 번호
	 * @param endRow 조회 종료 번호
	 * @param ctgrCdId 카테고리ID, 셋 중에 하나만 사용, 우선순위 1
	 * @param prdId 상품ID, 셋 중에 하나만 사용, 우선순위 2
	 * @param prdIds 상품ID 목록, 셋 중에 하나만 사용, 우선순위 3
	 * @param orderCondition blank 혹은 'for-product', 'for-product'일 땐 조회조건을 최근 전시시작일 순, 종료일이 오늘 기준 1년 후 까지로 제한
	 * @param expoMmrClsfCd 노출회원유형코드, 필수, 항상 '001'(전체)를 포함하여 조회
	 * @param expoMdaTpCd 노출매체구분코드, 필수, 항상 '000'을 포함하여 조회하며, 이 값이 '006'(APP)이면 '005'도 포함하여 조회
	 * @param currentDateTime 테스트 시각, 생략하면 DB 기준 현재 시각 기준으로 조회
	 * @return
	 */
	List<SpecialplanMasterWithUnitRVO> getSpecialplanList(long startRow, long endRow, String ctgrCdId, String prdId,
			String[] prdIds, String orderCondition, String expoMmrClsfCd, String expoMdaTpCd,
			String currentDateTime);

	/**
	 * 카테고리별 기획전 연결상품 포함 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param ctgrCdId 카테고리코드ID, 필수, 이 카테고리와 연결된 기획전만 조회
	 * @param expoMmrClsfCd 노출회원유형코드, 필수, 항상 '001'(전체)를 포함하여 조회
	 * @param expoMdaTpCd 노출매체구분코드, 필수, 항상 '000'을 포함하여 조회하며, 이 값이 '006'(APP)이면 '005'도 포함하여 조회
	 * @param currentDateTime 테스트 시각, 생략하면 DB 기준 현재 시각 기준으로 조회
	 * @param clientMediaType TODO
	 * @param now TODO
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @return
	 * @throws RestException 
	 */
	List<SpecialplanMasterWithUnitRVO> getSpecialplanWithProductList(String ctgrCdId, String expoMmrClsfCd,
			String expoMdaTpCd, String currentDateTime, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException;

	/**
	 * 기획전 한 건 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param spdpId 기획전ID, 필수
	 * @param expoMmrClsfCd 노출회원유형코드, 필수, 항상 '001'(전체)를 포함하여 조회
	 * @param expoMdaTpCd 노출매체구분코드, 필수, 항상 '000'을 포함하여 조회하며, 이 값이 '006'(APP)이면 '005'도 포함하여 조회
	 * @param currentDateTime 테스트 시각, 생략하면 DB 기준 현재 시각 기준으로 조회
	 * @return
	 */
	SpecialplanMasterWithTopContentsRVO getSpecialplan(String spdpId, String expoMmrClsfCd, String expoMdaTpCd,
			String currentDateTime);

	/**
	 * 기획전 유닛별 상품목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param spdpId 기획전ID, 필수
	 * @param spdpDtlNo 기획전상세번호, 생략하면 모든 기획전상세(=유닛)의 상품을 조회함
	 * @param spdpDtlNos 기획전상세번호 목록, In절에 사용할 목록. spdpDtlNo가 있으면 무시됨. spdpDtlNo와 spdpDtlNos 둘 다 없으면 모든 전시중인 유닛의 상품 조회
	 * @param clientMediaType 클라이언트 기기 매체
	 * @param now TODO
	 * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
	 * @return
	 * @throws RestException 
	 */
	List<SpecialplanDetailContentsWithProductRVO> getSpecialplanContentsList(String spdpId, String spdpDtlNo,
			String[] spdpDtlNos, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd, String cstId) throws RestException;
	
	/**
     * @param spdpId
     * @param b
     * @return
     */
    int getDelegateSpecialplanContentsCount(String spdpId, boolean b) throws RestException;
	
	/**
     * 기획전 메인페이지 상품목록 조회
     * 
     * @author removealot
     * @since 2019. 2. 15.
     * @param spdpId 기획전ID, 필수
     * @param spdpDtlNo 기획전상세번호, 생략하면 모든 기획전상세(=유닛)의 상품을 조회함
     * @param spdpDtlNos 기획전상세번호 목록, In절에 사용할 목록. spdpDtlNo가 있으면 무시됨. spdpDtlNo와 spdpDtlNos 둘 다 없으면 모든 전시중인 유닛의 상품 조회
     * @param clientMediaType 클라이언트 기기 매체
     * @param now TODO
     * @param sessionCstClsfCd 세션에서 가져온 회원유형코드. 이 값을 생략하면 일반회원으로 간주함
     * @return
     * @throws RestException 
     */
    List<SpecialplanDetailContentsWithProductRVO> getDelegateSpecialplanContentsList(long startRow, long endRow, String spdpId, boolean isMain,
            String cstId, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd) throws RestException;

    /**
     * @param spdpId
     * @param spdpDtlNo
     * @param valueOfIAESafe
     * @param now
     * @param sessionCstClsfCd
     * @return
     */
    SpecialplanDetailWithContentsRVO getSpecialplanDetail(String spdpId, String spdpDtlNo,
            String cstId, ClientMediaType valueOfIAESafe, LocalDateTime now, String sessionCstClsfCd) throws RestException;

    /**
     * @param svo
     * @return
     */
    List<SpecialplanListWithProductRVO> getSpecialplanListWithProducts(SpecialplanListSVO svo);

    /**
     * @param svo
     * @return
     */
    SpecialplanTopContentsWithProductRVO getSpecialplanTopContents(@Valid SpecialplanMasterSVO svo);

    /**
     * @param svo
     * @return
     */
    List<SpecialplanDetailWithContentsRVO> getSpecialplanContents(@Valid SpecialplanContentsSVO svo);
//    SpecialplanDetailWithContentsRVO getSpecialplanContents(@Valid SpecialplanContentsSVO svo);

    /**
     * @author soom1021
     * @since 2019. 10. 25.
     * @param svo
     * @return
     * @throws RestException
     */
	public List<SpecialplanListWithProductRVO> selectSpecialplanListForSearch(SpecialplanListSVO svo) throws RestException;

	/**
	 * @author minsung.lee
	 * @since 2024. 7. 22.
	 * @param spdpId
	 * @return
	 * @throws RestException
	 */
	boolean isRvwSpecialplan(String spdpId) throws RestException;

	/**
	 * @author minsung.lee
	 * @since 2024. 7. 22.
	 * @param spdpId
	 * @return
	 * @throws RestException
	 */
	boolean isReadySpecialplan(String spdpId) throws RestException;
}
