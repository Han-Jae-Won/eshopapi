package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftishowCancelPayAPIService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPayCancelSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowCancelPaymentSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftishowPaymentResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Enumeration;

/**
 * [class 설명]
 *
 * @author minseo
 * @since 2025.08.14
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일           수정자        수정내용
 * -------------    ---------     ------------
 * 2025.08.14    	minseo         최초작성
 *      </pre>
 */

@RestController("GiftiShowCancelPayAPIController")
@RequestMapping(value = "/web/api/giftishow/pay")
@Api(value = "/web/api/giftishow/pay", description = "기프티쇼닷컴 결제취소 수신 처리 API(G2004)")
public class GiftiShowCancelPayAPIController extends DefaultWebAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCancelPayAPIController.class);

    // service
    @Autowired
    private GiftishowCancelPayAPIService giftishowCancelPayAPIService;

    @ApiOperation(value = "기프티쇼닷컴 결제 취소 수신 처리 API", notes = "기프티쇼닷컴에서 결제 취소 정보를 받아 주문 상태 변경 및 취소 이력을 생성합니다.", response =  GiftishowPaymentResponse.class)
    @RequestMapping(value = "/cancel")
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼닷컴 결제 취소 수신 처리 결과", response = GiftishowPaymentResponse.class)
    })
    public GiftishowPaymentResponse<Void> payCancel (@RequestHeader(value = "api-code", required = false) String apiCode, @RequestBody GiftiShowPayCancelSVO svo, HttpServletRequest request) throws RestException {

        GiftishowPaymentResponse<Void> response = new GiftishowPaymentResponse<>(); // 기프티쇼 닷컴 response 수신 형식

        Enumeration<String> headerNames = request.getHeaderNames();
        LOG.info("=================================================================================================");
        LOG.info("===================================== 기프티쇼닷컴 결제 취소 수신 처리 API =====================================");
        if (headerNames == null) {
            headerNames = Collections.emptyEnumeration();
        }
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            LOG.info(headerName + " : " + headerValue);
        }
        LOG.info("===================================== 기프티쇼닷컴 결제 취소 수신 처리 API =====================================");
        LOG.info("=================================================================================================");
        LOG.info("RequestHeader Api Code : " + apiCode);
        LOG.info("requestSVO : {} " , svo);
        try {
            response.setResCode("9999");
            if (apiCode == null || !apiCode.equals("G2004")) {
                response.setResMsg("요청 헤더의 api_code 정보가 유효하지 않습니다.");
                return response;
            }
            if (svo.getPayId() == null || svo.getPayId().isEmpty()) {
                response.setResMsg("닷컴 결제번호는 필수입니다.");
                return response;
            }
            if (svo.getParCnlYn() == null || svo.getParCnlYn().isEmpty()) {
                response.setResMsg("부분 취소 여부는 필수입니다.");
                return response;
            }
            if (!"Y".equals(svo.getParCnlYn()) && !"N".equals(svo.getParCnlYn())) {
                response.setResMsg("부분취소 값은 Y 또는 N만 가능합니다.");
                return response;
            }
            if (svo.getCardCnlAmt() == null) {
                response.setResMsg("카드 취소 금액은 필수입니다.");
                return response;
            }
            if (svo.getPointCnlAmt() == null) {
                response.setResMsg("포인트 취소 금액은 필수입니다.");
                return response;
            }
            if (svo.getKtmemCnlAmt() == null) {
                response.setResMsg("KT 멤버쉽 포인트 취소 금액은 필수입니다.");
                return response;
            }
            if ("Y".equals(svo.getParCnlYn())) {
                if (null == svo.getCnlList() || svo.getCnlList().isEmpty()) {
                    response.setResMsg("부분 취소의 경우 취소한 trId목록이 필요합니다.");
                    return response;
                }
            }
            // 파라미터 필수값이 누락된 경우
//            if (isBadRequest) {
//                response.setResCode("9999");
//                return response;
//            }

            RestResponse<Void> restResponse = giftishowCancelPayAPIService.cancelPay(svo);

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                response.setResCode("0000");
                response.setResMsg("정상처리 되었습니다.");
            } else {
                response.setResCode("9999");
                response.setResMsg(restResponse.getResultMessage());
            }
        } catch (Exception e) {
            LOG.error(e.getMessage());
            response.setResCode("9999");
            response.setResMsg("결제 취소 처리 수신 중 오류가 발생하였습니다");
        }
        return response;
    }

    @ApiOperation(value = "기프티쇼 닷컴 결제 취소 요청", notes = "기프티쇼 닷컴 결제 취소 요청합니다.")
    @RequestMapping(value = "/sendCancel")
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 닷컴 결제 취소 요청 결과")
    })
    @ResponseBody
    public GiftishowPaymentResponse<Void> sendCancel(@RequestBody GiftishowCancelPaymentSVO svo , BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        LOG.info("GiftiShowCancelPayAPIController sendCancel SessionUtil.getCstId() : " + SessionUtil.getCstId());

        GiftishowPaymentResponse<Void> response = new GiftishowPaymentResponse<>(); // 기프티쇼 닷컴 response 수신 형식

        try {
            response.setResCode("9999");
            if (StringUtil.isEmpty(svo.getCstId()) || StringUtil.isEmpty(SessionUtil.getCstId())) {
                response.setResMsg("로그인 후 이용해 주세요.");
                return response;
            }

            if (StringUtil.isEmpty(svo.getUserNo())) {
                response.setResMsg("기프티쇼 회원번호가 존재 하지 않습니다.");
                return response;
            }

            if (StringUtil.isEmpty(svo.getOrdId())) {
                response.setResMsg("주문 아이디가 존재 하지 않습니다.");
                return response;
            }

            RestResponse<Void> restResponse = giftishowCancelPayAPIService.sendCancel(svo);
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                response.setResCode("0000");
                response.setResMsg("정상처리 되었습니다.");
            } else {
                response.setResCode("9999");
                response.setResMsg(restResponse.getResultMessage());
            }

        } catch (Exception e) {
            LOG.error(e.getMessage());
            response.setResCode("9999");
            response.setResMsg("결제 취소 처리 수신 중 오류가 발생하였습니다");
        }

        return response;
    }
}
