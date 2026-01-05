package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.OrderEtcService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;


@RestController("OrdOrderEtcEMCController")
@RequestMapping(value = "/web/emc/orderEtc")
@Api(value = "/web/emc/orderEtc", description = "배송지관리")
public class OrderEtcEMCController extends CustOrdDefaultEMCController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderEtcEMCController.class);

    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    OrderEtcService orderEtcService;

    /*나의 배송지*/
    @ApiOperation(value = "나의 배송지", notes = "나의 배송지 목록", response = CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/auth/getDeliveryAddrList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "나의 배송지 목록", response = CustomerDeliveryAddressDetailRVO.class)
    })
    public ModelAndView getDeliveryAddrList() throws ViewException {
        final boolean isLogin = checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/orderEtc/myDeliveryList");

        CustomerDeliveryAddressSVO svo = new CustomerDeliveryAddressSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setCurrentPage(1);
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);

        PagingVO<CustomerDeliveryAddressDetailRVO> cstDeliveryAddrList = orderEtcService.getDeliveryAddrList(svo);

        mav.addObject("cstDeliveryAddrList", cstDeliveryAddrList);
        return mav;
    }

    /*나의 배송지 삭제*/
    @ApiOperation(value = "나의 배송지 삭제", notes = "나의 배송지를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/delDeliveryAddr")
    @ApiResponses({
            @ApiResponse(code = 200, message = "나의 배송지 삭제 결과", response = Boolean.class)
    })
    @ResponseBody
    public Boolean delDeliveryAddr(@RequestBody CustomerDeliveryAddressDetailRemoveSVO svo) throws ViewException {
        final boolean isLogin = checkLogin();

        LOG.debug("배송지 삭제SVO : "+svo.toString());
        svo.setMdfprId(SessionUtil.getCstId());
        return orderEtcService.delDeliveryAddr(svo);
    }

    /*배송지 더보기*/
    @ApiOperation(value = "배송지 더보기", notes = "배송지 더보기", response =  CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/getMoreDeliveryAddr")
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송지 더보기 결과", response = CustomerDeliveryAddressDetailRVO.class)
    })
    @ResponseBody
    public PagingVO<CustomerDeliveryAddressDetailRVO> getMoreDeliveryAddr(@RequestParam(name = "currentPage") String currentPage) throws ViewException {
        final boolean isLogin = checkLogin();

        CustomerDeliveryAddressSVO svo = new CustomerDeliveryAddressSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setCurrentPage(Integer.parseInt(currentPage));
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);

        PagingVO<CustomerDeliveryAddressDetailRVO> cstDeliveryAddrList = orderEtcService.getDeliveryAddrList(svo);
        return cstDeliveryAddrList;
    }


    /*상품 미수령 등록*/
    @ApiOperation(value = "상품 미수령 등록", notes = "상품 미수령 신고 처리를 수행합니다.", response = CustomerUnReceivedReportRVO.class)
    @RequestMapping(value = "/unReceived/report")
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품 미수령 신고 처리 결과", response = CustomerUnReceivedReportRVO.class)
    })
    public RestResponse<CustomerUnReceivedReportRVO> setUnReceivedReport(@RequestParam(name = "ordId") String ordId,
                                                                         @RequestParam(name = "ordSeq") String ordSeq) throws ViewException {
        RestResponse<CustomerUnReceivedReportRVO> restResponse = new RestResponse<>();

        LOG.info("ordId param 값 : {}, ordSeq param 값: {}", ordId, ordSeq);
        // 파라미터가 null 일 경우 판별하는 방어 코드 추가
        if (ordId == null || ordSeq == null) {
            restResponse.setResultCode("500");
            restResponse.setResultMessage("잘못된 요청입니다");
            return restResponse;
        }

        // 배송상태 조회하여 출고확정상태인경우 미수령 신고처리
        CustomerUnReceivedReportSVO svo = new CustomerUnReceivedReportSVO();
        svo.setOrdId(ordId);
        svo.setOrdSeq(ordSeq);
        // 화면에 반환되는 값
        //        cstId: string           고객번호
        //        repOrdStsCd: string     주문상태코드
        //        sndrNm: string          주문자이름
        //        prdNm: string           상품명
        //        prdCnt: int             주문상품갯수

        CustomerUnReceivedReportRVO rvo = orderEtcService.setUnReceivedReport(svo);
        LOG.info("미수령 정보 조회 결과 : {}", rvo.toString());
        restResponse.setData(rvo);

        if ("40".equals(rvo.getRepOrdStsCd())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("상품 미수령 신고 처리가 완료되었습니다.");
        } else if ("80".equals(rvo.getRepOrdStsCd())) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("상품 배송 완료 상태입니다.");
        } else {
            restResponse.setResultCode("500");
            restResponse.setResultMessage("고객센터로 문의가 필요합니다");
        }
        return restResponse;
    }
}
