/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */

package com.kth.nkshop.emtc.cstord.api.controller;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.MobileLiveService;
import com.kth.nkshop.emtc.cstord.api.service.StockService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * [class 설명] 
 *
 * @author choijinu
 * @since 2019. 9. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 9. 24.    choijinu        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/mobileLive")
@Api(value = "/mobileLive", description = "모바일라이브")
public class MobileLiveAPIController extends DefaultAPIController {

    @Autowired
    private MobileLiveService mobileLiveService;

    @Autowired
    private StockService stockService;

    /**
     * 구매인증 API
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "구매인증", notes = "고객의 주문여부를 조회합니다.")
    @RequestMapping(value = "/getCustomerOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "구매인증")
    })
    @ResponseBody
    public RestResponse<MobileLiveCstOrdRVO> getCustomerOrder(@Valid @RequestBody MobileLiveCstOrdSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<MobileLiveCstOrdRVO> restResponse = new RestResponse<>();

        MobileLiveCstOrdRVO mobileLiveCstOrdRVO = mobileLiveService.getCustomerOrder(svo);

        if (mobileLiveCstOrdRVO != null && mobileLiveCstOrdRVO.getPrdlist() != null
                && mobileLiveCstOrdRVO.getPrdlist().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(mobileLiveCstOrdRVO);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("구매인증 내역이 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     * 구매인증 API
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "분당 판매정보 조회", notes = "분당 판매정보 조회.")
    @RequestMapping(value = "/getSalesInformationPerMinute", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "분당 판매정보 조회",
            response = MobileLiveSalesInformationSVO.class)})
    @ResponseBody
    public RestResponse<List<MobileLiveSalesInformationRVO>> getSalesInformationPerMinute(@Valid @RequestBody MobileLiveSalesInformationSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        RestResponse<List<MobileLiveSalesInformationRVO>> restResponse = new RestResponse<>();

        List<MobileLiveSalesInformationRVO> salesInformationPerMinuteList = mobileLiveService.getSalesInformationPerMinute(svo);
        StockSVO stockSVO = null;
        int ordPssQty = 0;
        for (MobileLiveSalesInformationRVO rvo : salesInformationPerMinuteList) {
            ordPssQty = 0;
            stockSVO = new StockSVO();
            stockSVO.setDpPrdId(rvo.getDpPrdId());
            stockSVO.setUntSeq(rvo.getUntSeq());
            List<StockRVO> stockRVOS = stockService.getProductOrdPssQty(stockSVO);
            if (stockRVOS != null && stockRVOS.size() > 0) {
                for (StockRVO stockRVO : stockRVOS) {
                    ordPssQty += stockRVO.getMaxOrdPssQty();
                }
            }
            rvo.setOrdPssQty(ordPssQty);
        }

        if (salesInformationPerMinuteList != null && salesInformationPerMinuteList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(salesInformationPerMinuteList);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("판매 정보가 존재하지 않습니다.");
        }

        return restResponse;
    }
}
