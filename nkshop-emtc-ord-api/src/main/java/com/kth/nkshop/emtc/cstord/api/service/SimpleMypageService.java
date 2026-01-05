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
package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 8.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 8.  goldfish  최초 생성
 * </pre>
 */
public interface SimpleMypageService {

	/**
     * 회원 상품평 대상 목록
     */
    PagingVO<AssessmentProductRVO> findProductListToAssessment(AssessmentProductSVO svo) throws RestException;
    
    /**
     * 상품평 평가항목 목록 조회
     */
    List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO svo) throws RestException;
    
    /**
     * 찜상품
     */
    PagingVO<WishProductRVO> findWishProduct(WishProductSVO svo) throws RestException;

    int findWishProductCount(WishProductSVO svo) throws RestException;

    /**
     *  찜상품 등록 여부 조회
	 *
	 * @author goldfish
	 * @since 2019. 2. 8.
     * @param cstId 로그인 회원 아이디
     * @param prdId 찜 상태 조회할 특정 상품의 아이디
     * @return 쿼리 결과의 총 개수
     */
    WishProductSaveSVO findAlreadyAddYn(String cstId, String prdId);
    
    int addWishProduct(WishProductSaveSVO svo) throws RestException;
    
    int removeWishProduct(WishProductRemoveSVO listSvo) throws RestException;
    
    /**
     * CS정보
     */
    List<CsInfoRVO> findCsInfo(CsInfoSVO svo) throws RestException;
    
    CsInfoSaveRVO addCsInfo(CsInfoSaveSVO svo) throws RestException;
    
    /**
     * 환불계좌 목록 조회
     * @author goldfish
     * @since 2019. 2. 19.
     * @param RefundAccountSVO
     * @return
     */
    PagingVO<RefundAccountRVO> findRefundAccount(RefundAccountSVO svo) throws RestException;
    
    /**
     * 은행 목록 조회
     * @author dltpgns2006
     * @since 2019. 4. 18.
     * @param RefundAccountSVO
     * @return
     */
    List<PgBankCodeVO> getBankList() throws RestException;
    
    /**
     * 기존에 등록된 환불계좌인지 체크
     * @author goldfish
     * @since 2019. 2. 20.
     * @param cstId
     * @param acnNo
     * @return
     * @throws RestException
     */
    int findRefundAccountAlreadyAddYn(RefundAccountSaveSVO svo) throws RestException;
    /**
     * 기본계좌로 설정된 환불계좌가 있는지 체크
     * @author goldfish
     * @since 2019. 2. 20.
     * @param cstId
     * @return
     * @throws RestException
     */
    RefundAccountRVO findBasicAccountDetail(String cstId) throws RestException;
    /**
     * 기본계좌로 설정된 환불계좌가 있는지 체크
     * @author goldfish
     * @since 2019. 2. 20.
     * @param cstId
     * @return
     * @throws RestException
     */
    int findBasicAccountCnt(String cstId) throws RestException;
    /**
     * 은행 ID 조회
     * @author goldfish
     * @since 2019. 2. 20.
     * @param pgCoBnCdVal
     * @return
     * @throws RestException
     */
    String findBnId(String pgCoBnCdVal)throws RestException;
    /**
     * 환불계좌 등록
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    int addRefundAccount(RefundAccountSaveSVO svo) throws RestException;
    /**
     * 환불계좌 수정
     * @author goldfish
     * @since 2019. 2. 20.
     * @param svo
     * @return
     * @throws RestException
     */
    int modifyRefundAccount(RefundAccountSaveSVO svo) throws RestException;
    /**
     * 환불계좌 삭제
     * @author goldfish
     * @since 2019. 2. 20.
     * @param listSvo
     * @return
     * @throws RestException
     */
    int removeRefundAccount(RefundAccountRemoveSVO listSvo) throws RestException;
    
    /**
     * 비회원 환불계좌 삭제
     * @author heomh
     * @since 2019. 2. 20.
     * @return
     * @throws RestException
     */
    int nonCstRemoveRefundAccount(RefundAccountRemoveSVO listSvo) throws RestException;
    
    /**
     * 1:1문의 유형조회
     * @author soungjun
     * @since 2025. 1. 14.
     * @return
     * @throws RestException
     */
	List<SrClsDto> getSrClsList(SrClsDto svo) throws RestException;

    /**
     * 연락처관리 그룹 목록조회
     * @param
     * @return
     * @throws RestException
     */
    PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookGroupList(MobilePhoneAddressSVO svo) throws RestException;


    /**
     * 연락처관리 상세 조회
     * @param
     * @return
     * @throws RestException
     */
    PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookDetailList(MobilePhoneAddressSVO svo) throws RestException;

    /**
     * 연락처관리 등록,삭제
     * @param
     * @return
     * @throws RestException
     */
    int upsertCustomerAddressBookGroup(List<MobilePhoneAddressSVO> svoList) throws RestException;

    /**
     * 연락처관리 상세 등록
     * @param
     * @return
     * @throws RestException
     */
    int insertCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException;

    /**
     * 연락처관리 상세 삭제
     * @param
     * @return
     * @throws RestException
     */
    int deleteCustomerAddressBookGroup(MobilePhoneAddressSVO svo) throws RestException;

    /**
     * 연락처관리 상세 수정
     * @param
     * @return
     * @throws RestException
     */
    int updateCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException;

    /**
     * 연락처관리 상세 삭제
     * @param
     * @return
     * @throws RestException
     */
    int deleteCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException;

    /**
     * 계좌정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    RefundAccountRVO selectFindRefundAccount(RefundAccountSVO svo) throws RestException;
}
