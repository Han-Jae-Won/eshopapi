package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.controller.emc.MypageEMCController;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author chanheejung
 * @since 2025.05.27
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.05.27    	chanheejung    최초작성
 *      </pre>
 */

@RestController("GiftiShowGiftBoxAPIController")
@RequestMapping(value = "/web/api/giftbox")
@Api(value = "/web/api/giftbox", description = "기프티쇼 선물함 API")
public class GiftiShowGiftBoxAPIController extends DefaultWebAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(MypageEMCController.class);

    @Autowired
    private GiftiShowGiftBoxService giftiShowGiftBoxService;

    @Autowired
    private MypageService mypageService;

    /**
     * 기프티쇼 쿠폰 재전송
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 쿠폰 재전송", notes = "기프티쇼 쿠폰 재전송을 처리합니다.", response = GiftiShowMBSResponseRVO.class)
    @RequestMapping(value = "/resendCoupon")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<GiftiShowMBSResponseRVO> resendCoupon(@Valid @RequestBody GiftiShowMBSResendSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkValidation(bindingResult);
        // 기프티쇼 log insert, modifiy Id
        svo.setCstId(SessionUtil.getCstId());
        
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(svo);
        }
        else {
        	OrderUtil.setMcLoginInfo(svo);
        }
        svo.setLoggingInstprId(svo.getInstprId());
        svo.setLoggingMdfprId(svo.getMdfprId());
        RestResponse<GiftiShowMBSResponseRVO> restResp = giftiShowGiftBoxService.resendCoupon(svo);
        return restResp;
    }

    /**
     * 기프티쇼 쿠폰 자동 기간연장 API
     * @param apiDto
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 쿠폰 자동 기간연장 API", notes = "기프티쇼 쿠폰 기간을 자동 연장 처리합니다.", response = GiftiShowApiResponse.class)
    @RequestMapping(value = "/extendCoupon")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<GiftiShowApiResponse> extendCoupon(@RequestBody ApiDto apiDto, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        checkValidation(bindingResult);

        apiDto.setCstId(SessionUtil.getCstId());

        if ("EC".equals(DeviceUtil.getDevice(request))) {
            OrderUtil.setEcLoginInfo(apiDto);
        }
        else {
            OrderUtil.setMcLoginInfo(apiDto);
        }
        RestResponse<GiftiShowApiResponse> restResp = giftiShowGiftBoxService.extendCoupon(apiDto);

        return restResp;
    }

    /**
     * 기프티쇼 단일 상품 정보 (0101)
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 단일 상품 정보(0101", notes = "기프티쇼 단일 상품 정보를 조회합니다.", response = GiftiShowMBSGoodsRVO.class)
    @RequestMapping(value = "/goods")
    @ApiResponses({
            @ApiResponse(code = 200, message = "조회결과")
    })
    @ResponseBody
    public RestResponse<GiftiShowMBSGoodsRVO> goods(@RequestBody GiftiShowMBSGoodsSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);
        RestResponse<GiftiShowMBSGoodsRVO> restResp = giftiShowGiftBoxService.goods(svo);

        return restResp;
    }

    /**
     * 기프티쇼 선물함 환불신청(포인트 환불)
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 선물함 환불신청(포인트 환불)", notes = "기프티쇼 선물함에서 포인트 환불신청을 처리합니다.")
    @RequestMapping(value = "/pointRefund")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> pointRefund(@RequestBody GiftiShowRefundSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        checkValidation(bindingResult);
        
        svo.setCstId(SessionUtil.getCstId());
        svo.setReceiverNo(SessionUtil.getCrtftelno());

        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(svo);
        }
        else {
        	OrderUtil.setMcLoginInfo(svo);
        }
        svo.setLoggingInstprId(svo.getInstprId());
        svo.setLoggingMdfprId(svo.getMdfprId());
        RestResponse<Map<String, Object>> restResp = giftiShowGiftBoxService.pointRefund(svo);

        return restResp;
    }

    /**
     * 기프티쇼 선물함 환불신청(계좌입금 환불)
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 선물함 환불신청(계좌입금 환불)", notes = "기프티쇼 선물함에서 계좌입금 환불신청을 처리합니다.")
    @RequestMapping(value = "/acnRefund")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> acnRefund(@RequestBody GiftiShowRefundSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException{
        checkValidation(bindingResult);

        svo.setCstId(SessionUtil.getCstId());
        svo.setReceiverNo(SessionUtil.getCrtftelno());

        if ("EC".equals(DeviceUtil.getDevice(request))) {
            OrderUtil.setEcLoginInfo(svo);
        }
        else {
            OrderUtil.setMcLoginInfo(svo);
        }

        svo.setLoggingInstprId(svo.getInstprId());
        svo.setLoggingMdfprId(svo.getMdfprId());
        RestResponse<Map<String, Object>> restResp = giftiShowGiftBoxService.acnRefund(svo);

        return restResp;
    }

    /**
     * 환불계좌목록조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "환불계좌목록조회", notes = "환불 계좌목록을 조회합니다.", response = RefundAccountRVO.class)
    @RequestMapping(value = "/getRefundAccountList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public PagingVO<RefundAccountRVO> getRefundAccountList(@RequestBody RefundAccountSVO svo, BindingResult bindingResult) throws ViewException {
        final boolean isLogin = checkLogin();

        svo.setCstId(SessionUtil.getCstId());
        svo.setCurrentPage(1);
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);

        PagingVO<RefundAccountRVO> refundAccountList = mypageService.getRefundAccountList(svo);
        if(refundAccountList.getList() != null){
            refundAccountList.getList().forEach(refundAccount -> {
                refundAccount.setMaskAcnNo(StringUtil.getMaskingAccNum(refundAccount.getAcnNo()));
            });
        }

        return refundAccountList;
    }

    /**
     * 선물거절 리스트
     * @param apiDto
     * @return Map<String, Object>
     * @throws RestException
     */
    @ApiOperation(value = "선물거절 리스트", notes = "선물거절 리스트를 조회합니다.")
    @RequestMapping(value = "/getCouponRefuseReceiveList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록")
    })
    @ResponseBody
    public Map<String, Object> getCouponRefuseReceiveList(@RequestBody ApiDto apiDto) throws RestException{
        Map<String, Object> couponListMap = new HashMap<>();

        // 점유인증 체크
        String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
        if("Y".equals(smsAuthCheckYn)){
            // S-받은내역 상세리스트
            apiDto.setMode("S");
            // 점유 인증시 휴대폰 번호
            apiDto.setPhoneNo(SessionUtil.getSmsAuthPhone());
            // 쿠폰상세 데이터
            RestResponse<List<MyCouponVO>> couponList = null;
            couponList = giftiShowGiftBoxService.getCouponRefuseReceiveList(apiDto);

            couponListMap.put("couponList", couponList);
            couponListMap.put("smsAuthCheckYn", smsAuthCheckYn);
            return couponListMap;
        }else{
            couponListMap.put("smsAuthCheckYn", smsAuthCheckYn);
            return couponListMap;
        }
    }

    /**
     * 수신거절 API
     * @param recvRefuseListSVO
     * @return Map<String, Object>
     * @throws RestException
     */
    @ApiOperation(value = "수신거절 API", notes = "기프티쇼 선물 수신거절을 처리합니다")
    @RequestMapping(value = "/recvRefuse")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public Map<String, Object> recvRefuse(@RequestBody RecvRefuseListSVO recvRefuseListSVO, HttpServletRequest request) throws RestException{
        Map<String, Object> recvRefuseMap = new HashMap<>();

        if ("EC".equals(DeviceUtil.getDevice(request))) {
            OrderUtil.setEcLoginInfo(recvRefuseListSVO);
        }
        else {
            OrderUtil.setMcLoginInfo(recvRefuseListSVO);
        }
//        recvRefuseListSVO.setLoggingInstprId(recvRefuseListSVO.getInstprId());
//        recvRefuseListSVO.setLoggingMdfprId(recvRefuseListSVO.getMdfprId());

        // 점유인증 체크
        String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
        if("Y".equals(smsAuthCheckYn)){
            RestResponse<GiftiShowApiResult> result = null;
            result = giftiShowGiftBoxService.recvRefuse(recvRefuseListSVO);

            recvRefuseMap.put("result", result);
            recvRefuseMap.put("smsAuthCheckYn", smsAuthCheckYn);
            return recvRefuseMap;
        }else{
            recvRefuseMap.put("smsAuthCheckYn", smsAuthCheckYn);
            return recvRefuseMap;
        }
    }

    /**
     * 기프티쇼 환불잔액 조회
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 환불잔액 조회", notes = "기프티쇼 환불잔액을 조회합니다.", response = GiftiShowMBSResponseRVO.class)
    @RequestMapping(value = "/getRefundBalance")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<Map<String, Object>> getRefundBalance(@Valid @RequestBody GiftiShowRefundSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkValidation(bindingResult);

        svo.setCstId(SessionUtil.getCstId());

        if ("EC".equals(DeviceUtil.getDevice(request))) {
            OrderUtil.setEcLoginInfo(svo);
        }
        else {
            OrderUtil.setMcLoginInfo(svo);
        }
        svo.setLoggingInstprId(svo.getInstprId());
        svo.setLoggingMdfprId(svo.getMdfprId());
        RestResponse<Map<String, Object>> restResp = giftiShowGiftBoxService.getRefundBalance(svo);
        return restResp;
    }
}
