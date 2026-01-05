package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowApnHngRVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface GiftiShowAlphaPointMapper {
    /**
     * 알파포인트처리내역 알파포인트처리일련번호 조회
     * @return
     */
    String getOrdApnHngSequenceNo();

    /**
     * 알파포인트처리내역 저장
     * @param paramMap
     * @return
     */
    void insertApnHngX(Map<String, Object> paramMap);

    /**
     * 알파포인트처리내역 트랜잭션ID값, 로그ID 업데이트
     * @param paramMap
     * @return
     */
    int updateApnHngXTrstIdValLogId(Map<String, Object> paramMap);

    /**
     * 알파포인트 환불 요청 내역 알파포인트환불요청일련번호
     * @return
     */
    String getApnRfnReqsSeq();

    /**
     * 알파포인트 환불 요청 내역 저장
     * @param paramMap
     * @return
     */
    void insertApnRfnReqs(Map<String, Object> paramMap);

    /**
     * 알파포인트 환불 요청 내역 로그ID 업데이트
     * @param paramMap
     * @return
     */
    void updateApnRfnReqsLogId(Map<String, Object> paramMap);

    /**
     * 알파포인트처리상세 저장
     * @param paramMap
     * @return
     */
    void insertApnHngD(Map<String, Object> paramMap);

    /**
     * 알파포인트 포인트충전 내역 목록
     * @param paramMap
     * @return
     */
    List<GiftiShowApnHngRVO> selectApnHngList(Map<String, Object> paramMap);

    /**
     * 알파포인트처리상세 트랜잭션ID값 업데이트
     * @param paramMap
     * @return
     */
    void updateApnHngDTrstIdVal(Map<String, Object> paramMap);

    /**
     * 알파포인트 포인트충전 결제 내역
     * @param paramMap
     * @return
     */
    MypageOrderPayRVO selectAlphaPnPayList(Map<String, Object> paramMap);

    /**
     * 주문번호가 존재하는지 체크
     * @param paramMap
     * @return
     */
    int orderChk(Map<String, Object> paramMap);

    /**
     * 전시공통정보관리 maxPoint 조회
     * @return
     */
    int getMaxPoint();

}
