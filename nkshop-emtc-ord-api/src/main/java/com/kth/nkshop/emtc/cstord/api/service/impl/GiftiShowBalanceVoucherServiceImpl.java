package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowBalanceVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service("GiftiShowBalanceVoucherServiceImpl")
public class GiftiShowBalanceVoucherServiceImpl implements GiftiShowBalanceVoucherService {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowBalanceVoucherServiceImpl.class);

    @Value("${emtc.gateway.url}")
    private String gatewayUrl;
    //private String gatewayUrl = "http://127.0.0.1:9021/emtcgw";			// test

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 기프티쇼 잔액관리형 상품 조회
     * 1. 핀 상세 정보 확인 2. 현재 잔액 조회 3. 사용 내역 조회
     * @param svo :: GiftiShowBalanceVoucherSVO
     * @return GiftiShowBalanceVoucherRVO (사용 내역 리스트와 현재 잔액 정보 통합)
     * @throws RestException
     */
    @Override
    public GiftiShowBalanceVoucherRVO getCurrentBalanceAndHistory(GiftiShowBalanceVoucherSVO svo) throws RestException{
        GiftiShowBalanceVoucherRVO rvo = new GiftiShowBalanceVoucherRVO();                                          // EMC api 최종 결과

        PinDetailInfoRVO pinDetailInfoRvo = new PinDetailInfoRVO();                                                 // 핀 상세 정보 조회 결과
        RestResponse<?> pinDetailRestResponse = new RestResponse<>();

        GiftiShowBalanceVoucherCurrentBalanceRVO balanceRvo = new GiftiShowBalanceVoucherCurrentBalanceRVO();       // 현재 잔액 조회(0312) 결과
        RestResponse<?> balanceRestResponse = new RestResponse<>();

        GiftiShowBalanceVoucherHistoryRVO listRvo = new GiftiShowBalanceVoucherHistoryRVO();                        // 핀 이력 조회(0311) 결과
        RestResponse<?> historyRestResponse = new RestResponse<>();

        // 현재 잔액 조회(0312)를 위한 요청 클래스 생성 (기프티쇼 API 요구 파라미터 포함한 필드 값 setting)
        GiftiShowBalanceVoucherCurrentBalanceSVO balanceSVO = new GiftiShowBalanceVoucherCurrentBalanceSVO(svo.getPin_no(), svo.getPhone_no());

        // 핀 이력 조회(0311)를 위한 요청 클래스 생성 (기프티쇼 API 요구 파라미터 포함한 필드 값 setting)
        GiftiShowBalanceVoucherSVO historySVO = new GiftiShowBalanceVoucherSVO(svo.getPin_no(), svo.getPhone_no());

        // 쿠폰번호와 전화번호 필수
        if (Objects.isNull(svo.getPhone_no()) || Objects.isNull(svo.getPin_no())) {
//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "기프티쇼 쿠폰 번호를 정확히 입력해 주세요");
            rvo.setErrorCode("2101");
        } else {
            rvo.setErrorCode("0000");
        }

        try {
            // 기프티쇼 매체연동 핀 상세 정보 확인을 위한 요청 클래스 생성 (핀 번호)
            PinDetailInfoSVO pinDetailInfoSVO = new PinDetailInfoSVO();
            pinDetailInfoSVO.setPin_no(svo.getPin_no());

            // 1. 핀 상세 정보 조회
            pinDetailRestResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowapi/pinDetailInfo", pinDetailInfoSVO, RestResponse.class, restUtil.getHeader()).getBody();
            pinDetailInfoRvo = objectMapper.convertValue(pinDetailRestResponse.getData(), PinDetailInfoRVO.class);
            LOG.info("[기프티쇼 매체연동 기프티쇼 매체연동 핀 상세 정보 확인 Gateway 호출 결과 ===== ] {}",  pinDetailInfoRvo.toString());

            if ("0".equals(pinDetailInfoRvo.getResult().getCode())){
                String pinStatus = pinDetailInfoRvo.getValue().getPinDetailInfo().getPinStatus();
                // 핀 상태가 "구매취소(폐기)", "관리폐기", "환불" 상태일 경우
                if("H".equals(pinStatus) || "D".equals(pinStatus) || "F".equals(pinStatus)) {
                    rvo.setErrorCode("E0005");
                    LOG.error("핀 상세정보 조회 중 에러: 핀 상태가 구매취소(폐기), 관리폐기, 환불 상태입니다");
                }
                //Pin번호 Setting
                balanceSVO.setPin_no(pinDetailInfoRvo.getValue().getPinDetailInfo().getPinNo());
                historySVO.setPin_no(pinDetailInfoRvo.getValue().getPinDetailInfo().getPinNo());
            } else {
                rvo.setErrorCode("0002"); // 수신자 번호 또는 쿠폰번호 확인 필요
                LOG.error("핀 상세정보 조회 중 에러: 수신자 번호 또는 쿠폰번호 확인이 필요합니다");
            }

            if ("0000".equals(rvo.getErrorCode())){ // 1-1 핀 상태 정상
                // 2. 잔액형 상품권 현재 잔액 조회
                balanceRestResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/balancevoucher/currentbalance", balanceSVO, RestResponse.class, restUtil.getHeader()).getBody();
                balanceRvo = objectMapper.convertValue(balanceRestResponse.getData(), GiftiShowBalanceVoucherCurrentBalanceRVO.class);
                LOG.info("[기프티쇼 매체연동 잔액관리형 상품 현재 잔액 확인(0312) Gateway 호출 결과 ===== ] {}",  balanceRvo.toString());

                if ("0000".equals(balanceRvo.getResCode())) {   // 2-1 잔액 조회 성공
                    rvo.setBalance(balanceRvo.getBalance());
                    rvo.setGoodsName(balanceRvo.getGoodsName());
                    rvo.setGoodsCd(balanceRvo.getGoodsCd());
                    rvo.setToAmt(balanceRvo.getToAmt());
                    rvo.setPinNo(balanceRvo.getPinNo());
                    // 3. 잔액형 상품권 사용 내역 조회
                    historyRestResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/balancevoucher/historyList", historySVO, RestResponse.class, restUtil.getHeader()).getBody();
                    listRvo = objectMapper.convertValue(historyRestResponse.getData(), GiftiShowBalanceVoucherHistoryRVO.class);
                    LOG.info("[기프티쇼 매체연동 잔액형 상품권 내역 (0311) Gateway 호출 결과 ===== ] {}",  listRvo.toString());

                    if ("0000".equals(listRvo.getResCode())) {                      // 3-1 이력 조회 성공
                        rvo.setListNum(listRvo.getListNum());
                        rvo.setPointBalHistList(listRvo.getPointBalHistList());
                    } else {                                                        // 3-2 이력 조회 실패
                        rvo.setErrorCode(listRvo.getResCode());
                        log.error("[기프티쇼 매체연동 잔액형 상품권 내역 (0311) Gateway 호출 오류 ===== ] {}", listRvo.getResMsg());

                    }
                } else {                                        // 2-2 잔액 조회 실패
                    rvo.setErrorCode(balanceRvo.getResCode());
                    log.error("[기프티쇼 매체연동 잔액관리형 상품 현재 잔액 확인(0312) Gateway 호출 오류 ===== ] {}", balanceRvo.getResMsg());
                }
            }
        } catch (NullPointerException e) {
            LOG.error("NullPointerException e=" + e.getMessage());
        } catch (Exception e) {
            LOG.error("Exception e=" + e.getMessage());
        }
        return rvo;
    }
}
