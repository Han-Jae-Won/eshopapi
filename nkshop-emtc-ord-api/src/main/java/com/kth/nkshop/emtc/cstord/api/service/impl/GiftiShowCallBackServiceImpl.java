package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowCallBackMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowCallBackService;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowLogSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackSVO;
import com.mysql.jdbc.log.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * [class 설명]
 *
 * @author minseo.lee
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.08.14.    minseo.lee        최초작성
 *      </pre>
 * @since 2025.08.14.
 */

@Service("GiftiShowCallBackServiceImpl")
public class GiftiShowCallBackServiceImpl implements GiftiShowCallBackService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCallBackServiceImpl.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private GiftiShowCallBackMapper giftiShowCallBackMapper;

    /**
     * 기프티쇼 e쿠폰 MBS 발송 문자 수신 결과 리포트
     * [메소드 설명] [params 설명] [return 설명] [throws 설명]
     *
     * @see com.kth.nkshop.emtc.cstord.api.service.GiftiShowCallBackService#getMbsMessageSendReport(GiftiShowMessageSendCallBackSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public RestResponse<Void> getMbsMessageSendReport(GiftiShowMessageSendCallBackSVO svo) throws RestException {

        RestResponse<Void> restResponse = new RestResponse<>();
        GiftiShowMessageSendCallBackRVO rvo = null;

        String reportCode = svo.getRCODE();
        int updatedRows = 0;

        // trId로 e쿠폰 정보 조회
        String trId = svo.getTR_ID();

        // trId 생성 규칙에 따라 역조립하기 때문에 20자리가 아닌 경우 Exception 처리
//        if (trId == null || trId.length() != 20) {
//            throw new RestException(HttpStatus.BAD_REQUEST, "trId는 반드시 20자리여야 합니다.");
//        }

        // trId 분해/역조립
        String ordIdParam = "20" + trId.substring(0,15);
        String ordSeqParam = trId.substring(15,18);
        String ecpnDstSeqParam = "0" + trId.substring(18, 20);
        LOG.info("[trId 분해/역조립] ordIdParam = {}, ordSeqParam = {}, ecpnDstSeqParam = {}", ordIdParam, ordSeqParam, ecpnDstSeqParam);

        rvo = giftiShowCallBackMapper.selectEcpnInfoByTrid(ordIdParam, ordSeqParam, ecpnDstSeqParam);
        LOG.info("[수신 결과 리포트 대상 e쿠폰 정보 조회 결과] ==== {}", rvo);

        if (null != rvo) {
            rvo.setInstprId(svo.getInstprId()); // 등록자 ID 설정 (MessageService Null 방지)
            rvo.setMdfprId(svo.getMdfprId()); // 수정자 ID 설정

            // 수신 결과 리포트 전송 API 로그 기프티쇼 로그 테이블에 INSERT
            try {
                GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();
                String giftiShowLogNo = giftiShowCallBackMapper.selectGiftiShowLogNo();

                giftiShowLogSVO.setGftsLogNo(giftiShowLogNo);
                giftiShowLogSVO.setLinkClsfVal("MBS");
                giftiShowLogSVO.setApiCdVal("report");
                giftiShowLogSVO.setApiExeTpVal("CALL_BACK");
                //giftiShowLogSVO.setAnsDtm("SYSDATE"); // SYSDATE
                giftiShowLogSVO.setCstId(rvo.getCstId());
                giftiShowLogSVO.setOrdId(rvo.getOrdId());
                giftiShowLogSVO.setEcpnPinNo(rvo.getEcpnPinNo());
                giftiShowLogSVO.setTrstIdVal(trId);
                giftiShowLogSVO.setAnsTrnsMsgCnn(svo.getRMSG().toString());
                giftiShowLogSVO.setAnsCdVal(svo.getRCODE().toString());
                giftiShowLogSVO.setAnsMsgCnn(svo.getRMSG().toString());
                giftiShowLogSVO.setInstprId(svo.getInstprId());
                giftiShowLogSVO.setMdfprId(svo.getMdfprId());

                LOG.info("[수신 결과 리포트 전송 API 로그 INSERT] === {}",  giftiShowLogSVO);
                giftiShowCallBackMapper.insertGiftiShowL(giftiShowLogSVO);
            } catch (Exception e) {
                LOG.error("[기프티쇼 e쿠폰 MBS 발송 문자 수신 결과 리포트 로그 GiftiShowCallBackMapper insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
            }

            if ("1000".equals(reportCode) || "114".equals(reportCode)) {
                LOG.info("[수신 결과 리포트 :: 발송 완료] trId({})", svo.getTR_ID());

                rvo.setEcpnDstStsCd("40"); // 발송 완료

                // 번호도용문자차단서비스 가입에 따른 발송 번호 변경 알림톡 전송
                if ("114".equals(reportCode)) {
                    try {
                        SMSSendSVO<GiftiShowMessageSendCallBackRVO> smsMbsReportSVO = new SMSSendSVO<>();
                        smsMbsReportSVO.setCustId(rvo.getCstId());
                        smsMbsReportSVO.setData(rvo);
                        smsMbsReportSVO.setSmsKnd("mbs_msg_send_report_114");
                        messageService.sendSms(smsMbsReportSVO);
                    } catch (Exception e) {
                        // 메시지 발송 예외 시에도 rollback 방지를 위해 예외 swallow(삼키기) 처리
                        LOG.error("[결과코드(=114) 번호도용문자차단서비스 가입에 따른 발송 번호 변경(고객번호->기프티쇼 대표 번호) 안내 문자 발송 실패] === {}", e.getMessage());
                    }
                }
            } else {
                LOG.info("[수신 결과 리포트 :: 발송 실패] trId({}) 발송 실패사유 === {}", svo.getTR_ID(), svo.getRMSG());

                rvo.setEcpnDstStsCd("90"); // 발송 실패
            }

            updatedRows = giftiShowCallBackMapper.updateEcpnDstStsCdByMessageSendReport(rvo);

            if (updatedRows < 0) {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResultMessage("E쿠폰주문발송내역갱신 중 오류가 발생했습니다.");
            } else {
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
            }

        } else {
            LOG.error("trId로 조회된 e쿠폰 정보가 존재하지 않습니다");
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("trId로 조회된 e쿠폰 정보가 존재하지 않습니다");
        }

        return restResponse;
    }
}
