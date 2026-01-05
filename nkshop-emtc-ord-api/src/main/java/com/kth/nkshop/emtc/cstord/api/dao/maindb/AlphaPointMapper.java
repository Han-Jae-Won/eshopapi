package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdApnPaymAppDSVO;
import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdApnPaymAppMSVO;
import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdCstApnRfnReqXSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface AlphaPointMapper {
    /* 알파포인트 지급결재 마스터 시퀀스 생성 */
    String getPnAlwnUseSequenceNo();

    /* 알파포인트 지급결재 마스터 INSERT */
    void insertOrdApnPaymAppM(AlphaPointOrdApnPaymAppMSVO alphaPointOrdApnPaymAppMSVO);

    /* 알파포인트 지급결재 마스터 UPDATE */
    void updateReqsOrdApnPaymAppM(AlphaPointOrdApnPaymAppMSVO alphaPointOrdApnPaymAppMSVO);

    /* 알파포인트 지급결재 상세 INSERT */
    void insertOrdApnPaymAppD(AlphaPointOrdApnPaymAppDSVO alphaPointOrdApnPaymAppDSVO);

    /* 알파포인트 환불요청 시퀀스 생성 */
    String getAlphaPointRefundSequenceNo();

    /* 알파포인트 환불요청 insert */
    void insertOrdCstApnRfnReqX(AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO);

    /* 알파포인트 환불요청 update */
    void updateOrdCstApnRfnReqX(AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO);
}
