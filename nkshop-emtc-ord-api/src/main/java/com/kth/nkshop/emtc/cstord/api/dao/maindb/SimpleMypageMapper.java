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
package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;
import java.util.Map;

import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceChangeDetailRVO;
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
@Mapper
@Repository
public interface SimpleMypageMapper {

	/**
	 * 회원 상품평 대상 목록 조회
	 */
	int selectProductListToAssessmentCnt(AssessmentProductSVO svo);
	List<AssessmentProductRVO> selectProductListToAssessment(AssessmentProductSVO svo);
	
	/**
	 * 상품평 평가항목 목록 조회
	 */
	List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO svo);
	
	/**
	 * 상품평 평가항목 상세 목록 조회
	 */
	List<ProductEvaluationItemDetailRVO> getProductEvaluationItemDetailList(ProductEvaluationItemSVO svo);
	
	/**
	 * 찜상품
	 */
	int selectWishProductCnt(WishProductSVO svo);
	
	List<WishProductRVO> selectWishProduct(WishProductSVO svo);
//	List<WishProductRVO> selectOrderPossibleQuantity(@Param("prdId") String prdId);
	
	WishProductSaveSVO selectAlreadyAddYn(@Param("cstId") String cstId, @Param("prdId") String prdId);
	
	int insertWishProduct(WishProductSaveSVO svo);
	
	int deleteWishProduct(WishProductRemoveSVO listSvo);
	
	/**
	 * CS정보
	 */
	List<CsInfoRVO> selectCsInfo(CsInfoSVO svo);
	
	int insertCsInfoMaster(CsInfoSaveSVO svo);
	int insertCsInfoDetail(CsInfoSaveSVO svo);
	
	String selectCstIdFromOrderNo(@Param("ordId") String ordId);
	String getSrIdSequenceNo();
	/**
	 * 환불계좌
	 */
	int selectRefundAccountCnt(RefundAccountSVO svo);
	List<RefundAccountRVO> selectRefundAccount(RefundAccountSVO svo);
	
	int selectRefundAccountAlreadyAddYn(RefundAccountSaveSVO svo);
	RefundAccountRVO selectBasicAccountDetail(@Param("cstId") String cstId);
	int selectBasicAccountCnt(@Param("cstId") String cstId);
	
	String selectBnId(@Param("pgCoBnCdVal") String pgCoBnCdVal);
	int insertRefundAccount(RefundAccountSaveSVO svo);
	
	int selectAlreadyRefundUseN(RefundAccountSaveSVO svo);
	
	int updateAlreadyRefundAccount(RefundAccountSaveSVO svo);
	
	int updateRefundAccount(RefundAccountSaveSVO svo);
	
	int deleteRefundAccount(RefundAccountRemoveSVO svo);
    /**
     * @return
     */
    List<PgBankCodeVO> selectPgBankCdInfo();

    int updateRfnInfo(RefundAccountRemoveSVO svo);

    void insertRfnDelH(Map<String, Object> insertMap);

	/**
	 * 1:1 문의유형
	 */
	List<SrClsDto> selectSrClsList();

	/**
	 * 연락처관리
	 */
	int selectCustomerAddressBookGroupListCnt(MobilePhoneAddressSVO svo);
	List<MobilePhoneAddressRVO> selectCustomerAddressBookGroupList(MobilePhoneAddressSVO svo);

	int selectCustomerAddressBookDetailListCnt(MobilePhoneAddressSVO svo);
	List<MobilePhoneAddressRVO> selectCustomerAddressBookDetailList(MobilePhoneAddressSVO svo);

	int upsertCustomerAddressBookGroup(MobilePhoneAddressSVO svo);

	int insertCustomerAddressBookDetail(MobilePhoneAddressSVO svo);

	int deleteCustomerAddressBookGroup(MobilePhoneAddressSVO svo);

	int updateCustomerAddressBookGroup(MobilePhoneAddressSVO svo);

	int updateCustomerAddressBookDetail(MobilePhoneAddressSVO svo);

	int deleteCustomerAddressBookDetail(MobilePhoneAddressSVO svo);
    
    List<RefundAccountRVO> selectFindRefundAccount(RefundAccountSVO svo);
}
