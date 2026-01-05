package com.kth.nkshop.emc.cstord.web.controller.emc;

import javax.servlet.http.HttpServletRequest;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.MypageTaxService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;

import java.util.Map;

@RestController("CstMypageTaxEMCController")
@RequestMapping(value = "/web/emc/mypage/tax")
@Api(value = "/web/emc/mypage/tax", description = "거래증빙 서류 신청/조회")
public class MypageTaxEMCController extends CustOrdDefaultEMCController {
    private static final Logger LOG = LoggerFactory.getLogger(MypageTaxEMCController.class);

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageTaxService mypageTaxService;

    @Autowired
    private MessageSource messageSource;

    /**
     * 거래증빙 서류 신청/조회 리스트
     *
     * @param
     * @return
     * @exception
     */
    @RequestMapping(value = "/auth/taxList")
    public RestResponse<Map<String, Object>> orderList(HttpServletRequest request) throws RestException {
        checkLogin();
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        mv.setViewName("ec/mypage/orderTaxList");

        mv.addObject("cstId", SessionUtil.getCstId());
        mv.addObject("cstNm", SessionUtil.getCstNm());

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 거래증빙 서류 신청/조회 리스트 조회
     * '조회하기' 클릭 시 요청이 들어와 응답값으로 하단 리스트 set
     * @param svo  MypageOrderSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "거래증빙 서류 신청/조회 대상 리스트 조회", notes = "거래증빙 서류 신청/조회 대상 주문 건의 리스트를 조회합니다.", response =  MypageOrderRVO.class)
    @RequestMapping(value = "/auth/getOrderTaxList", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "거래증빙 서류 신청/조회 대상 리스트 조회", response = MypageOrderRVO.class)
    })
    @MaskResponse
    public RestResponse<Map<String, Object>> getOrdTaxinvcApplList(@RequestBody MypageOrderSVO svo) throws RestException {
        checkLogin();


        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        mv.setViewName("ec/mypage/orderTaxPrdList");

        svo.setCstId(SessionUtil.getCstId());
        PagingVO<MypageOrderRVO> orderList = mypageTaxService.getOrderTaxList(svo);

        mv.addObject("orderList", orderList);

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 거래증빙 서류 신청/조회 리스트 조회
     * '거래내역서' 팝업
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "거래내역서 조회", notes = "거래내역서를 조회합니다.", response = DealSttOrdBscInfoRVO.class)
    @RequestMapping(value = "/auth/getOrderDealSttDoc", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "거래내역서 조회", response = DealSttOrdBscInfoRVO.class)
    })
    public RestResponse<Map<String, Object>> getDealSttDoc(HttpServletRequest request) throws ViewException {
        checkLogin();
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager);
        mv.setViewName("ec/mypage/popOrderDealSttDoc");

        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setOrdId(request.getParameter("ordIdDeal"));

        DealSttOrdBscInfoRVO rvo = mypageTaxService.getDealSttInfo(svo);
        LOG.info("rvo={}", rvo);
        if (rvo != null) {
            mv.addObject("dealInfo", rvo);
            // KSHOPSR-19077 거래내역서 이메일 부분만 마스킹 처리 
            mv.addObject("cstEmail", StringUtil.getMaskingEmail(SessionUtil.getCstEmail()));
        } else {
            return new RestResponse<>(mv.getModel(), HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }


        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }
}
