package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowCancelPayMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowCancelPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static com.kth.nkshop.emc.common.util.StringUtil.isEmpty;

/**
 * 클래스에 대한 상세 설명
 *
 * @author minseo
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.14.    minseo         최초작성
 *      </pre>
 *
 * @since 2025.08.14.
 */
@Service("GiftiShowCancelPayServiceImpl")
public class GiftiShowCancelPayServiceImpl implements GiftiShowCancelPayService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCancelPayServiceImpl.class);

    private static final String INSTPR_ID = "API";  // 등록자 ID
    private static final String MDFPR_ID = "API";   // 수정자 ID

    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private GiftiShowCancelPayMapper giftishowCancelPayMapper;

    @Autowired
    private GiftiShowMapper giftiShowMapper;

    /**
     * 기프티쇼 닷컴 결제 취소 수신 처리
     * G2004
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     *
     * @see com.kth.nkshop.emtc.cstord.api.service.GiftiShowCancelPayService#getCancelPayGiftishow(GiftiShowPayCancelSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<Void> getCancelPayGiftishow(GiftiShowPayCancelSVO svo) throws RestException {
        /**
         * 1. 기프티쇼 주문 취소 이력 테이블  insert
         * 2. 기프티쇼 주문 취소 상세 이력 테이블 insert
         * 3. 기프티쇼 주문 마스터 결제 취소 정보 update
         */
        RestResponse<Void> restResponse = new RestResponse<>();

        LOG.info("수신된 결제 취소 대상 결제번호 ==> {}", svo.getPayId());

        // 결제 취소 요청 결제 번호가 존재하는지 확인
        if (!giftishowCancelPayMapper.existsOrdId(svo.getPayId())) {
            LOG.error("결제 취소 요청 결제 번호 {}는 존재하지 않는 결제 번호입니다..",  svo.getPayId());
            restResponse.setResultMessage("요청하신 결제 번호는 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            return restResponse;
        }

        // 결제 취소 수신된 결제 내역이 이미 결제 취소가 완료되었는지 확인 (ORD_STS_CD == '90')
        if (giftishowCancelPayMapper.isAlreadyPayCanceled(svo.getPayId())) {
            LOG.error("{}는 이미 결제 취소 완료된 결제 번호입니다.", svo.getPayId());
            restResponse.setResultMessage("해당 결제 번호는 이미 결제 취소 완료되어 결제 취소 수신 처리가 불가능합니다.");
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            return restResponse;
        }

        // 부분취소 목록
        List<GiftishowPayCancelTrIdSVO> trIdList = svo.getCnlList();

        if ("Y".equals(svo.getParCnlYn())) {
            LOG.info("====================== 부분 취소 처리를 진행합니다. ======================");
            LOG.info("부분취소 trId 목록 ==> {}", trIdList.toString());
            svo.setCnlQty(trIdList.size()); // 취소 수량 설정
            LOG.info("부분취소 취소 수량 설정 :: 취소수량: {}건",  svo.getCnlQty());

            GiftiShowPayCancelQtyRVO qtyRVO = giftishowCancelPayMapper.selectOrdQtyAndCnlQty(svo.getPayId());

            int existOrderQty = qtyRVO.getExistOrderQty() == null ? 0 : qtyRVO.getExistOrderQty();
            int existCnlQty = qtyRVO.getExistCnlQty() == null ? 0 : qtyRVO.getExistCnlQty();
            int requestCnlQty = svo.getCnlQty();
            LOG.info("기존 주문 수량 : {}건", existOrderQty);
            LOG.info("기존 취소 수량 : {}건", existCnlQty);
            LOG.info("요청 취소 수량 : {}건", existOrderQty);

            // 기존 주문 수량 < (기존 취소 수량 + 요청 취소 수량) 일 때
            if (existOrderQty < existCnlQty + requestCnlQty) {
                LOG.error("기존 취소 수량과 부분 취소 요청 취소 수량의 합이 기존 주문 수량을 초과합니다.");
                restResponse.setResultMessage("기존 취소 수량과 부분 취소 요청 취소 수량의 합이 기존 주문 수량을 초과합니다.");
                restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
                return restResponse;
            }
        }

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");

        // 등록자 및 수정자 ID = API
        svo.setInstprId(INSTPR_ID);
        svo.setMdfprId(MDFPR_ID);

        // 기프티쇼닷컴 결제 취소 수신 로그 시퀀스 생성
        String logNo = giftishowCancelPayMapper.selectLogNo();
        LOG.info("로그 시퀀스 조회 결과: {}", logNo);
        // 결제취소일련번호 설정
        svo.setLogNo(logNo);
        LOG.info("결제취소일련번호 ==> {}", svo.getLogNo());

        // 주문 취소 이력 insert
        LOG.info("================================= 기프티쇼닷컴 결제 취소 이력 INSERT START =================================");
        LOG.info("기프티쇼 주문 취소 이력 INSERT 값 ==> {}", svo);
        giftishowCancelPayMapper.insertGiftiShowCancelPayLog(svo);
        LOG.info("================================== 기프티쇼닷컴 결제 취소 이력 INSERT END ==================================");

        // trId 리스트가 존재하는 경우에만 주문 취소 상세 이력 insert
        //`--> 1. 부분취소 이거나 2. 전체취소인데 파라미터에 trId 목록이 전달된 경우
        if (trIdList != null && !trIdList.isEmpty()) {
            LOG.info("================================= 기프티쇼닷컴 결제 취소 상세 이력 INSERT START =================================");
            trIdList.forEach(trId -> {
                trId.setLogNo(logNo);
                trId.setInstprId(INSTPR_ID);    // 등록자 ID
                trId.setMdfprId(MDFPR_ID);      // 수정자 ID
                LOG.info("기프티쇼 주문 취소 상세 이력 INSERT 값 ==> {}", trId);
                giftishowCancelPayMapper.insertGiftiShowCalcelPayDetailLog(trId);
            });
            LOG.info("===================================== 기프티쇼닷컴 결제 취소 상세 이력 END =====================================");
        }

        // 기프티쇼닷컴 결제 취소 처리 수신, 기프티쇼 주문 마스터 update
        LOG.info("===================================== 기프티쇼 주문 마스터 UPDATE START =====================================");
        LOG.info("기프티쇼 주문 마스터 UPDATE 값 ==> {}", svo);
        int updatedRows = giftishowCancelPayMapper.cancelPayGiftiShow(svo);
        LOG.info("기프티쇼 주문 마스터 UPDATE 결과 updatedRows : {}건", updatedRows);
        if (updatedRows == 0) {
            LOG.error("결제번호 {}는 존재하지 않습니다.", svo.getPayId());
            restResponse.setResultMessage("기프티쇼 주문 내역 업데이트 중 오류가 발생하였습니다.");
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
        } else {
            LOG.info("기프티쇼 주문 취소 정보 UPDATE 완료. UPDATE된 행 : {}건",  updatedRows);
        }
        LOG.info("===================================== 기프티쇼 주문 마스터 UPDATE END =====================================");

        LOG.info("==================== G2004 기프티쇼닷컴 결제 취소 수신처리 결과 ====================");
        LOG.info(restResponse.getResultMessage());
        LOG.info(restResponse.getResultMessage());
        LOG.info("==================== G2004 기프티쇼닷컴 결제 취소 수신처리 결과 ====================");
        return restResponse;
    }

    /**
     * 기프티쇼 닷컴 결제 취소 처리
     * G2003
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     *
     * @see com.kth.nkshop.emtc.cstord.api.service.GiftiShowCancelPayService#sendCancelPayGiftishow(GiftishowCancelPaymentSVO)
     */
    @Override
    public RestResponse<Void> sendCancelPayGiftishow (GiftishowCancelPaymentSVO svo) throws RestException {
        RestResponse<Void> restResponse = new RestResponse<>();
        // 파라미터 필수값 체크
        if (isEmpty(svo.getDigCstId())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "대표회원번호는 필수 값입니다.");
        }
        if (isEmpty(svo.getUserNo())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "기프티쇼회원번호는 필수 값입니다.");
        }
        if (isEmpty(svo.getOrdId())) {
            throw new RestException(HttpStatus.BAD_REQUEST.toString(), "주문번호(결제번호)는 필수 값입니다.");
        }
        LOG.info("[기프티쇼 닷컴 결제 취소 처리(G2003) gateway 요청 SVO] ===== {}", svo);

        GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

        String gftsLogNo = giftiShowMapper.selectLogNo();

        giftiShowLogSVO.setGftsLogNo(gftsLogNo);				   // 기프티쇼 로그 번호
        giftiShowLogSVO.setLinkClsfVal("GFTS");                    // 연동유형값
        giftiShowLogSVO.setApiCdVal("G2003");					   // API 코드값
        giftiShowLogSVO.setApiExeTpVal("FO_CLAIM");                // API 실행구분값
        giftiShowLogSVO.setCstId(svo.getCstId());				   // 고객ID
        giftiShowLogSVO.setOrdId(svo.getOrdId());                  // 주문ID
        giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());		   // 요청전문내용
        giftiShowLogSVO.setInstprId(svo.getCstId());			   // 등록자ID
        giftiShowLogSVO.setMdfprId(svo.getCstId());				   // 수정자ID

        try {
            giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
        } catch (Exception e) {
            LOG.error("[기프티쇼 닷컴 결제 취소 처리(G2003) GiftiShowCancelPayServiceImpl sendCancelPayGiftishow insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
        }

        try {
            restResponse = (RestResponse<Void>) restTemplate.postForObject(gatewayUrl + "/giftishow/order/cancelPayment", svo, RestResponse.class);

            LOG.info("[기프티쇼 닷컴 결제 취소 처리(G2003) gateway 요청 결과] ===== {}", restResponse);
            if (restResponse != null) {
                if(restResponse.getResultCode().length() > 10){
                    giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultCode() + ":" + restResponse.getResultMessage());
                    giftiShowLogSVO.setAnsTrnsMsgCnn(restResponse.toString());
                }else{
                    giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
                    giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());		// 응답코드값
                    giftiShowLogSVO.setAnsTrnsMsgCnn(restResponse.toString());		// 응답전문내용
                }

                if ("0000".equals(restResponse.getResultCode())){
                    restResponse.setResultCode(HttpStatus.OK.toString());

                    int updatedRows = giftishowCancelPayMapper.allCancelPayGiftiShow(svo);

                    LOG.info("[구 기프티쇼 주문 전체취소 처리 updatedRows] ===== {}", updatedRows);
                } else if ("0044".equals(restResponse.getResultCode())){ //이미 전체 취소된 결제번호이기 때문에 취소 처리 진행 할 수 없습니다.
                    int updatedRows = giftishowCancelPayMapper.allCancelPayGiftiShow(svo);

                    LOG.info("[구 기프티쇼 주문 전체취소 처리 (ResultCode - 0044)updatedRows] ===== {}", updatedRows);
                    restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                } else {
                    restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                }
            }

            try {
                giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
            } catch (Exception e) {
                LOG.error("[기프티쇼 닷컴 결제 취소 처리(G2003) GiftiShowCancelPayServiceImpl sendCancelPayGiftishow updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
            }
        } catch (Exception e) {
            LOG.error("[기프티쇼 닷컴 결제 취소 처리(G2003) 오류] ===== {}", e.getMessage());
        }
        return restResponse;
    }
}
