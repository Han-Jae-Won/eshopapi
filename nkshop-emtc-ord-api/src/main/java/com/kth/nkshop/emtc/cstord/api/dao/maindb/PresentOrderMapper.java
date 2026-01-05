package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.present.*;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
* 선물 주문 
*
* @author mih
* @since 2021. 1. 20.
* @version 1.0.0
* @see
*
* <pre>
* << 개정이력(Modification information) >>
*
* 수정일                          수정자               수정내용
* ------------- --------- ------------
* 2021. 1. 20.      mih    최초작성
* </pre>
*/
@Mapper
@Repository
public interface PresentOrderMapper {
	/**
	 * 선물 주문 상태 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	PresentOrderInfoRVO selectPresentOrdStatusInfo(String ordId);
	
	/**
	 * 선물 주문 조회
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
	PresentOrderInfoRVO selectPresentOrderInfo(String ordId);
	

    /**
     * 선물하기 주문인지 조회 - 주문 
     * 
     * @param 
     * @return 
     * @exception
     */
	PresentOrderInfoRVO selectExistPresentOrd(PayTransVO payTransVO);
    
    /**
     * 선물하기 주문인지 조회 - 교환
     * 
     * @param 
     * @return 
     * @exception
     */
    int selectExchangePresentOrdCnt(PayTransVO payTransVO);
    
    /**
     * 선물하기 주문 UPDATE
     * 
     * @param 
     * @return 
     * @exception
     */
    int updatePresentOrderInfo(PresentOrderMappingSVO presentOrder);
    
    /**
     * 선물 거절 - 취소할 상품 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    List<MypageOrderClaimProductSVO> selectCancelPrdList(String ordId);

    /**
     * 배송예정일 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    String selectDlvArrDtm(String ordId);

    /***
     * 옵션 변경 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    int updateOrdBscUntPrdId(PresentOrderPrdSVO svo);
    
    /**
     * 알림톡/SMS 재전송시 필요한 정보 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    PresentOrderInfoRVO selectPresentResendInfo (PresentOrderSVO svo);
    
    /**
     * 알림톡/SMS 재전송 횟수 +1 update
     * 
     * @param 
     * @return 
     * @exception
     */
    int updatePresentSmsCount(PresentOrderSVO svo);
    
    /**
     * 알림톡/SMS 재전송 횟수 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    int resendSmsCount(PresentOrderSVO svo);
    
    /**
     * 선물주문 수량 및 가격 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    PresentOrderSummaryRVO selectPresentSummaryOrderInfo(PresentOrderSVO svo);
    
    /**
     * 선물주문 사은품 정보 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    List<PresentPrdRVO> selectPresentGiftList(PresentOrderSVO svo);

    /**
     * 선물 카드 테마 조회
     *
     * @param
     * @return
     * @exception
     */
    List<PresentCardThemeRVO> selectPresentCardThemeList(PresentCardThemeSVO svo);

    /**
     * 선물 카드 이미지 조회
     *
     * @param
     * @return
     * @exception
     */
    List<PresentCardImageRVO> selectPresentCardImgList(PresentCardImageSVO svo);

    /**
     * E쿠폰 유효기간 조회시 payId값 필요
     * 
     * @param 
     * @return 
     * @exception
     */
    List<String> selectPayId(String ordId);
    
    /**
     * 주문상품 상품코드 변경(옵션변경)
     * @param svo
     * @return
     */
    int updateOrdOrdPrdId(PresentOrderPrdSVO svo);

    /**
     * 점유인증시 선물상태및 수신자 전화번호 조회
     *
     * @param
     * @return
     * @exception
     */
    PresentOrderInfoRVO selectAuthPhoneNumber(String ordId);

    /**
     * 기프티쇼 환불잔액 조회
     *
     * @param
     * @return
     * @exception
     */
    Map<String, Object> getRefundBalance(Map<String, Object> sqlParam);
}
