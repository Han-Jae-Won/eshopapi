package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelQtyRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowPayCancelTrIdSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 기프티쇼닷컴 결제 취소 수신 처리 Mapper
 *
 * @author minseo
 * @since 25. 8. 18.
 * @version 1.0
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일         수정자       수정내용
 * ----------     --------     -------------------
 * 25. 8. 18.       minseo      최초 생성
 * </pre>
 */
@Mapper
@Repository
public interface GiftiShowCancelPayMapper {
    /* 기프티쇼닷컴 결제 취소 수신 로그 시퀀스 생성 */
    String selectLogNo();

    /* 구 기프티쇼 주문 취소 이력 생성 */
    void insertGiftiShowCancelPayLog(GiftiShowPayCancelSVO svo);

    /* 구 기프티쇼 주문 취소 상세 이력 생성 */
    void insertGiftiShowCalcelPayDetailLog(GiftishowPayCancelTrIdSVO svo);

    /* 구 기프티쇼 주문 취소 처리 */
    int cancelPayGiftiShow(GiftiShowPayCancelSVO svo);

    /* 구 기프티쇼 주문 취소 처리 결제번호 존재 여부 확인 */
    boolean existsOrdId(@Param("payId") String payId);

    /* 기프티쇼 주문 마스터에서 요청 결제취소번호가 이미 취소 완료되었는지 확인 */
    boolean isAlreadyPayCanceled(@Param("payId") String payId);

    /* 기프티쇼 주문 마스터에서 기존 주문 수량과 기존 취소 수량을 조회 */
    GiftiShowPayCancelQtyRVO selectOrdQtyAndCnlQty(@Param("payId") String payId);

    /* 구 기프티쇼 전체 취소인 경우 해당 주문 건 주문 상세 (trId 목록) 조회 */
    //List<GiftishowPayCancelTrIdSVO> selectGiftiShowPinNoByPayId(GiftiShowPayCancelSVO svo);

    /* 구 기프티쇼 주문 전체취소 처리 */
    int allCancelPayGiftiShow(GiftishowCancelPaymentSVO svo);
}
