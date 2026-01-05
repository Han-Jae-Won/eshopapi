package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.cstord.web.service.MobileLiveService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.validation.Valid;
import java.util.List;

@RestController("OrdMobileLiveAPIController")
@RequestMapping(value = "/web/api/mobileLive")
@Api(value = "web/api/mobileLive", description = "모바일라이브")
public class MobileLiveAPIController extends DefaultAPIController {

    @Autowired
    private MobileLiveService mobileLiveService;


    @ApiOperation(value = "구매인증", notes = "고객의 주문여부를 조회합니다.", response = MobileLiveCstOrdRVO.class)
    @RequestMapping(value = "/getCustomerOrder")
    @ApiResponses({
            @ApiResponse(code = 200, message = "구매인증", response = MobileLiveCstOrdRVO.class)
    })
    @ResponseBody
    public RestResponse<MobileLiveCstOrdRVO> getCustomerOrder(@Valid @RequestBody MobileLiveCstOrdSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        return mobileLiveService.getCustomerOrder(svo);
    }

    @ApiOperation(value = "분당 판매정보 조회", notes = "분당 판매정보 조회.", response = MobileLiveSalesInformationRVO.class)
    @RequestMapping(value = "/getSalesInformationPerMinute")
    @ApiResponses({@ApiResponse(code = 200, message = "분당 판매정보 조회",
            response = MobileLiveSalesInformationRVO.class)})
    @ResponseBody
    public RestResponse<List<MobileLiveSalesInformationRVO>> getSalesInformationPerMinute(@Valid @RequestBody MobileLiveSalesInformationSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        return mobileLiveService.getSalesInformationPerMinute(svo);
    }
}
