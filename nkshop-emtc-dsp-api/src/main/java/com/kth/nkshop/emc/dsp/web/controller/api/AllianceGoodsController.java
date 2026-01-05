/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emc.dsp.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.AllianceGoodsService;
import com.kth.nkshop.emtc.domain.alliance.AllianceGoodsInfoRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 8. 20.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 8. 20.    seo9093        최초작성
 *      </pre>
 */
@RestController("DspAllianceGoodsController")
@RequestMapping(value = "/web/goods")
@Api(value = "/web/goods", description = "제휴 상품 API")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러", response = ErrorResponse.class)
})
public class AllianceGoodsController extends DefaultAPIController{

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(AllianceGoodsController.class);
    
    @Autowired
    private AllianceGoodsService allianceGoodsService;
    
    @ApiOperation(value = "상품정보 조회 API", notes = "상품정보 조회 합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/{version}/goodsInfo", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = AllianceGoodsInfoRVO.class)
    })
    @ResponseBody
    public AllianceGoodsInfoRVO getGoodsInfo(@PathVariable("version") String version
            , @RequestParam(value = "goodsCode", required = true) String prdId) throws RestException {
        //checkValidation(bindingResult);
        return allianceGoodsService.getGoodsInfo(version, prdId);
    }
    
}
