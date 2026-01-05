package com.kth.nkshop.emc.cstord.web.controller.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustOrdDefaultService;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emc.cstord.web.service.GiftishowAlphaPointService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * [class 설명]
 *
 * @author taeyong
 * @since 2025.06.24
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.06.24    	taeyong    최초작성
 *      </pre>
 */

@RestController("GiftiShowAlphaPointAPIController")
@RequestMapping(value = "/web/api/alphaPoint")
@Api(value = "/web/api/alphaPoint", description = "기프티쇼 알파포인트 API")
public class GiftiShowAlphaPointAPIController extends DefaultWebAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowAlphaPointAPIController.class);

    @Autowired
    private GiftiShowGiftBoxService giftiShowGiftBoxService;

    @Autowired
    private GiftishowAlphaPointService giftishowAlphaPointService;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private CustOrdDefaultService custOrdDefaultService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MessageSource messageSource;


    /**
     * 기프티쇼 상품권 등록 알파포인트 전환
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 상품권 등록 알파포인트 전환", notes = "기프티쇼 상품권 등록 알파포인트 전환 처리합니다.")
    @RequestMapping(value = "/cpnReg")
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 상품권 등록 알파포인트 전환 결과")
    })
    @ResponseBody
    public RestResponse<?> cpnReg(@RequestBody GiftiShowMBSCouponSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkValidation(bindingResult);

        LOG.info("GiftiShowAlphaPointAPIController cpnReg svo: " + svo.toString());
        LOG.info("GiftiShowAlphaPointAPIController cpnReg SessionUtil.getCstId() : " + SessionUtil.getCstId());
        LOG.info("GiftiShowAlphaPointAPIController cpnReg svo.getPin_no() : " + svo.getPin_no());

        if(StringUtil.isEmpty(svo.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        if(StringUtil.isEmpty(svo.getPin_no())) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "상품권 번호를 확인해 주세요.");
        }

        String clientIp = DeviceUtil.getClntIp(request);

        LOG.info("GiftiShowAlphaPointAPIController clientIp: " + clientIp);

        CustomerUseLmtSVO useLmtSVO = new CustomerUseLmtSVO();
        useLmtSVO.setUseLmtId(clientIp);
        useLmtSVO.setUseLmtTpCd("11");
        if ("EC".equals(DeviceUtil.getDevice(request))){
            CommonUtil.setEcSystemId(useLmtSVO);
        } else {
            CommonUtil.setMcSystemId(useLmtSVO);
        }

        svo.setUseLmtId(useLmtSVO.getUseLmtId());
        svo.setInstprId(useLmtSVO.getInstprId());
        svo.setMdfprId(useLmtSVO.getMdfprId());

        // 기프티쇼 상품권 등록 알파포인트 전환
        RestResponse<Map<String, Object>> restResponse = giftishowAlphaPointService.cpnRegToAlphaPointChgn(svo);
        Map<String, Object> map = new HashMap<String, Object>();
        map = objectMapper.convertValue(restResponse.getData(), Map.class);

        return restResponse;
    }

    /**
     * 알파포인트 환불 신청
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 환불 신청", notes = "알파포인트 환불 신청을 처리합니다.")
    @RequestMapping(value = "/refundRequest")
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 환불 신청 결과")
    })
    @ResponseBody
    public RestResponse<?> refundRequest(@RequestBody GiftiShowPointSVO svo , BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        LOG.info("GiftiShowAlphaPointAPIController refundRequest SessionUtil.getCstId() : " + SessionUtil.getCstId());
        LOG.info("GiftiShowAlphaPointAPIController refundRequest svo.getCstId() : " + svo.getCstId());

        if(StringUtil.isEmpty(svo.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        // 알파포인트 환불 신청
        RestResponse<Map<String, Object>> restResponse = giftishowAlphaPointService.refundRequest(svo);
        Map<String, Object> map = new HashMap<String, Object>();
        map = objectMapper.convertValue(restResponse.getData(), Map.class);

        return restResponse;
    }

    /**
     * 알파포인트 포인트 적립 취소(충전취소)
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 포인트 적립 취소(충전 취소)", notes = "알파포인트 포인트 적립 취소 처리합니다.")
    @RequestMapping(value = "/pointAddCancel")
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 포인트 적립 취소 결과")
    })
    @ResponseBody
    public RestResponse<?> pointAddCancel(@RequestBody GiftiShowPointSVO svo , BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        LOG.info("GiftiShowAlphaPointAPIController pointAddCancel SessionUtil.getCstId() : " + SessionUtil.getCstId());

        if(StringUtil.isEmpty(svo.getCstId()) || StringUtil.isEmpty(SessionUtil.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        // 알파포인트 포인트 적립 취소(충전취소)
        RestResponse<Map<String, Object>> restResponse = giftishowAlphaPointService.pointAddCancel(svo);
        Map<String, Object> map = new HashMap<String, Object>();
        map = objectMapper.convertValue(restResponse.getData(), Map.class);

        return restResponse;
    }

    /**
     * 알파포인트 화면 정보 조회
     * @param request, giftiShowPointSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 화면 정보 조회", notes = "알파포인트 화면 정보를 조회합니다")
    @RequestMapping(value = "/alphaPointInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 화면 정보 조회 결과")
    })
    @ResponseBody
    public RestResponse<?> alphaPointInfo(HttpServletRequest request, @RequestBody GiftiShowPointSVO giftiShowPointSVO) throws ViewException, RestException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());

        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo giftiShowPointSVO : " + giftiShowPointSVO);
        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo SessionUtil.getCstId() : " + SessionUtil.getCstId());

        if(StringUtil.isEmpty(SessionUtil.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        //기프티쇼 알파포인트 사용가능 포인트 조회
        String usePssAlphaPnAmt = giftishowAlphaPointService.getUsePssAlphaPnAmt(SessionUtil.getCstId());
        mav.addObject("usePssAlphaPnAmt", usePssAlphaPnAmt);
        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo usePssAlphaPnAmt : " + usePssAlphaPnAmt);

        //소멸예정포인트(30일이내) 조회
        String extAlphaPnAmt = giftishowAlphaPointService.getExtAlphaPnAmt(SessionUtil.getCstId());
        mav.addObject("extAlphaPnAmt", extAlphaPnAmt);
        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo extAlphaPnAmt : " + extAlphaPnAmt);

        //포인트 이력 조회
        GiftiShowPointSVO.PointHistoryParam pointHistoryParam = new GiftiShowPointSVO.PointHistoryParam();
        pointHistoryParam.setUser_id(SessionUtil.getCstId());
        pointHistoryParam.setStart_dt(giftiShowPointSVO.getSchSttDt());
        pointHistoryParam.setEnd_dt(giftiShowPointSVO.getSchEndDt());
        pointHistoryParam.setPage_no(String.valueOf(giftiShowPointSVO.getPageNo()));
        pointHistoryParam.setPage_size("10");

        GiftiShowPointRVO giftiShowPointRVO = giftishowAlphaPointService.getAlphaPnHistoryList(pointHistoryParam);
//        alphaPnHistoryList = rvo.getPointList();

        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo alphaPnHistoryList : " + giftiShowPointRVO);
        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo giftiShowPointRVO.getPointList() : " + giftiShowPointRVO.getPointList());

        mav.addObject("alphaPnHistoryList", giftiShowPointRVO.getPointList());
//        mav.addObject("pageNo", Integer.parseInt(giftiShowPointRVO.getPageNo()));
//        mav.addObject("pageSize", Integer.parseInt(giftiShowPointRVO.getPageSize()));
//        mav.addObject("totalPage", Integer.parseInt(giftiShowPointRVO.getTotalPage()));
//        mav.addObject("totalElements", Integer.parseInt(giftiShowPointRVO.getTotalElements()));
        mav.addObject("pageNo", parseOrDefault(giftiShowPointRVO.getPageNo(), 1));
        mav.addObject("pageSize", parseOrDefault(giftiShowPointRVO.getPageSize(), 10));
        mav.addObject("totalPage", parseOrDefault(giftiShowPointRVO.getTotalPage(), 0));
        mav.addObject("totalElements", parseOrDefault(giftiShowPointRVO.getTotalElements(), 0));

        //환불 가능 포인트 목록 조회
        GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam = new GiftiShowPointSVO.PointRefundPossibleParam();
        pointRefundPossibleParam.setUser_id(SessionUtil.getCstId());

        List<GiftiShowPointRVO.GSPointListVo> pointRefundPossibleList = giftishowAlphaPointService.getAlphaPnRefundPossibleList(pointRefundPossibleParam);
        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo pointRefundPossibleList : " + pointRefundPossibleList);

        if (pointRefundPossibleList != null && !pointRefundPossibleList.isEmpty()) {
            LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo pointRefundPossibleList.size() : " + pointRefundPossibleList.size());
            mav.addObject("alphaPnRefundPossibleYn", pointRefundPossibleList.size() > 0 ? "Y" : "N");
        } else {
            mav.addObject("alphaPnRefundPossibleYn", "N");
        }

        int maxPoint = giftishowAlphaPointService.getMaxPoint();
        mav.addObject("maxPoint", maxPoint);

//		mav.addObject("alphaPnRefundPossibleYn", "Y");

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }

    /**
     * 알파포인트 계좌로 환불신청 화면 정보 조회
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 계좌로 환불신청 화면 정보 조회", notes = "알파포인트 계좌로 환불신청 화면 정보를 조회합니다")
    @RequestMapping(value = "/pointRefundInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 계좌로 환불신청 화면 정보 조회 결과")
    })
    @ResponseBody
    public RestResponse<?> pointRefundInfo(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) throws ViewException, RestException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());

        LOG.info("GiftiShowAlphaPointAPIController pointRefundInfo SessionUtil.getCstId() : " + SessionUtil.getCstId());

        if(StringUtil.isEmpty(SessionUtil.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        //환불 계좌 조회
        mav.addObject("selectAcnYn", "N");
        String decodedSelectAcn = (String) requestBody.get("decodedSelectAcn");

        RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
        refundAccountSVO.setCstId(SessionUtil.getCstId());
        refundAccountSVO.setCurrentPage(1);
        refundAccountSVO.setRowsPerList(1);
        refundAccountSVO.setRowsPerPage(1);
        if(!StringUtil.isEmpty(decodedSelectAcn)) {
            refundAccountSVO.setAccountEncryptYn("N");
            refundAccountSVO.setAcnNo(decodedSelectAcn);
            mav.addObject("selectAcnYn", "Y");
        }

        PagingVO<RefundAccountRVO> refundAccountList = mypageService.getRefundAccountList(refundAccountSVO);

        RefundAccountRVO refundAccountRVO = new RefundAccountRVO();

        if(refundAccountList != null && refundAccountList.getList() != null) {
            refundAccountList.getList().forEach(refundAccount -> {
                refundAccount.setMaskAcnNo(StringUtil.getMaskingAccNum(refundAccount.getAcnNo()));
            });

            refundAccountRVO = refundAccountList.getList().get(0);
        }
        mav.addObject("refundAccount", refundAccountRVO);

        //환불 가능 포인트 조회
        String refundPssAlphaPnAmt = giftishowAlphaPointService.getPointRefundRemain(SessionUtil.getCstId());
        mav.addObject("refundPssAlphaPnAmt", refundPssAlphaPnAmt);

        //환불 가능 포인트 목록 조회
        GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam = new GiftiShowPointSVO.PointRefundPossibleParam();
        pointRefundPossibleParam.setUser_id(SessionUtil.getCstId());

//		pointHistoryParam.setUser_id("202503516797");

        List<GiftiShowPointRVO.GSPointListVo> pointRefundPossibleList = giftishowAlphaPointService.getAlphaPnRefundPossibleList(pointRefundPossibleParam);
        mav.addObject("pointRefundPossibleList", pointRefundPossibleList);

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }

    /**
     *  신용카드 관리 ID 정보 조회
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "신용카드 관리 ID 정보 조회", notes = "신용카드 관리 ID 정보를 조회합니다")
    @RequestMapping(value = "/getCardCdInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "CardCodeVO 리스트")
    })
    @ResponseBody
    public RestResponse<?> getCardCdInfo(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) throws ViewException, RestException {

        LOG.info("GiftiShowAlphaPointAPIController getCardCdInfo SessionUtil.getCstId() : " + SessionUtil.getCstId());
        String cstId = (String) requestBody.get("cstId");


        MypageOrderRVO rvo = giftishowAlphaPointService.getCardCdInfo(cstId);

        return new RestResponse<>(rvo.getCardCodeList(),  HttpStatus.OK, messageSource);
    }

    /**
     * 알파포인트 사용 가능 금액 조회
     * @param request, giftiShowPointSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 사용 가능 금액 조회", notes = "알파포인트 사용 가능 금액을 조회합니다")
    @RequestMapping(value = "/usePssAlphaPnAmt")
    @ApiResponses({
            @ApiResponse(code = 200, message = "알파포인트 사용 가능 금액")
    })
    @ResponseBody
    public RestResponse<?> usePssAlphaPnAmt(HttpServletRequest request, @RequestBody GiftiShowPointSVO giftiShowPointSVO) throws ViewException, RestException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, custOrdDefaultService.getMCBasicInfo());

        LOG.info("GiftiShowAlphaPointAPIController alphaPointInfo SessionUtil.getCstId() : " + SessionUtil.getCstId());

        if(StringUtil.isEmpty(SessionUtil.getCstId())) {
            return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
        }

        //기프티쇼 알파포인트 사용가능 포인트 조회
        String usePssAlphaPnAmt = giftishowAlphaPointService.getUsePssAlphaPnAmt(SessionUtil.getCstId());
        mav.addObject("usePssAlphaPnAmt", usePssAlphaPnAmt);

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }

    private int parseOrDefault(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
