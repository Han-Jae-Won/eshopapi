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

package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithTopContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;

/**
 * 기획전 오라클 db sql 매퍼
 *
 * @author removealot
 * @since 2019. 1. 25.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 25.  removealot  최초 생성
 *      </pre>
 */
@Mapper
@Repository
public interface SpecialplanMainDbMapper {
	/**
	 * 기획전 목록 전체개수 조회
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
	int selectSpecialplanCount(@Param("ctgrCdId") String ctgrCdId, @Param("prdId") String prdId, @Param("prdIds") String[] prdIds,
			@Param("orderCondition") String orderCondition, @Param("expoMmrClsfCd") String expoMmrClsfCd,
			@Param("expoMdaTpCd") String expoMdaTpCd, @Param("currentDateTime") String currentDateTime);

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
	List<SpecialplanMasterWithUnitRVO> selectSpecialplanList(@Param("startRow") long startRow, @Param("endRow") long endRow,
			@Param("ctgrCdId") String ctgrCdId, @Param("prdId") String prdId, @Param("prdIds") String[] prdIds,
			@Param("orderCondition") String orderCondition, @Param("expoMmrClsfCd") String expoMmrClsfCd,
			@Param("expoMdaTpCd") String expoMdaTpCd, @Param("currentDateTime") String currentDateTime);

	/**
	 * 카테고리별 기획전 연결상품 포함 목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param ctgrCdId 카테고리코드ID, 필수, 이 카테고리와 연결된 기획전만 조회
	 * @param expoMmrClsfCd 노출회원유형코드, 필수, 항상 '001'(전체)를 포함하여 조회
	 * @param expoMdaTpCd 노출매체구분코드, 필수, 항상 '000'을 포함하여 조회하며, 이 값이 '006'(APP)이면 '005'도 포함하여 조회
	 * @param currentDateTime 테스트 시각, 생략하면 DB 기준 현재 시각 기준으로 조회
	 * @param imgSzClsfCds 이미지사이즈유형코드
	 * @return
	 */
	List<SpecialplanMasterWithUnitRVO> selectSpecialplanWithProductList(@Param("ctgrCdId") String ctgrCdId,
			@Param("expoMmrClsfCd") String expoMmrClsfCd, @Param("expoMdaTpCd") String expoMdaTpCd,
			@Param("currentDateTime") String currentDateTime, @Param("imgSzClsfCds") String[] imgSzClsfCds);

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
	SpecialplanMasterWithTopContentsRVO selectSpecialplan(@Param("spdpId") String spdpId, @Param("expoMmrClsfCd") String expoMmrClsfCd,
			@Param("expoMdaTpCd") String expoMdaTpCd, @Param("currentDateTime") String currentDateTime);

	/**
	 * 기획전 유닛별 상품목록 조회
	 * 
	 * @author removealot
	 * @since 2019. 2. 15.
	 * @param spdpId 기획전ID, 필수
	 * @param spdpDtlNo 기획전상세번호, 생략하면 모든 기획전상세(=유닛)의 상품을 조회함
	 * @param spdpDtlNos 기획전상세번호 목록, In절에 사용할 목록. spdpDtlNo가 있으면 무시됨. spdpDtlNo와 spdpDtlNos 둘 다 없으면 모든 전시중인 유닛의 상품 조회
	 * @param imgSzClsfCds 이미지사이즈유형코드
	 * @return
	 */
	List<SpecialplanDetailContentsWithProductRVO> selectSpecialplanContentsList(@Param("spdpId") String spdpId,
			@Param("spdpDtlNo") String spdpDtlNo, @Param("spdpDtlNos") String[] spdpDtlNos, @Param("imgSzClsfCds") String[] imgSzClsfCds);
	
	/**
     * @param spdpId
     * @param isMain
     * @return
     */
    int selectDelegateSpecialplanContentsCount(@Param("spdpId") String spdpId, @Param("isMain") boolean isMain);
	
	/**
     * 기획전 메인페이지 상품목록 조회
     * 
     * @author removealot
     * @since 2019. 2. 15.
     * @param spdpId 기획전ID, 필수
     * @param spdpDtlNo 기획전상세번호, 생략하면 모든 기획전상세(=유닛)의 상품을 조회함
     * @param spdpDtlNos 기획전상세번호 목록, In절에 사용할 목록. spdpDtlNo가 있으면 무시됨. spdpDtlNo와 spdpDtlNos 둘 다 없으면 모든 전시중인 유닛의 상품 조회
     * @param imgSzClsfCds 이미지사이즈유형코드
     * @return
     */
    List<SpecialplanDetailContentsWithProductRVO> selectDelegateSpecialplanContentsList(@Param("startRow") long startRow, @Param("endRow") long endRow,
            @Param("spdpId") String spdpId, @Param("isMain") boolean isMain, @Param("imgSzClsfCds") String[] imgSzClsfCds);

    /**
     * @param spdpId
     * @param spdpDtlNo
     * @param chooseImageSizeClassificationCodes
     * @return
     */
    SpecialplanDetailWithContentsRVO selectSpecialplanDetail(String spdpId, String spdpDtlNo, String[] imgSzClsfCds);
    
    /**
     * 기획전 조회수 업데이트
     * @author goldfish
     * @since 2019. 9. 10.
     * @param spdpId
     * @return
     */
    int updateSpecialplanInqCount(@Param("spdpId")String spdpId);
}
