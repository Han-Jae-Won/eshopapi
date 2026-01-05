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

package com.kth.nkshop.emtc.dsp.api.controller;

import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.product.TestRVO;
import com.kth.nkshop.emtc.domain.dsp.product.TestSVO;
import com.kth.nkshop.emtc.dsp.api.service.TestService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2018. 12. 18.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 18.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/validation")
@Api(value = "/validation", description = "validation check")
@ApiResponses({
    @ApiResponse(code=500, message = "서버 에러", response = ErrorResponse.class)
})
public class TestValidationController extends DefaultAPIController{

    //private static final Logger LOG = LoggerFactory.getLogger(ProductController.class);
    
    @Autowired
    TestService testService;
    
    @ApiOperation(value = "validation check", notes = "validatioin check test api", response = Boolean.class)
    @RequestMapping(value = "/validation", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = TestRVO.class)
    })
    @ResponseBody
    public TestRVO validationTest(@Valid @RequestBody TestSVO svo, BindingResult bindingResult) throws RestException {
        
        //checkValidation(bindingResult);
        throw new RestException("500", "this is 500 error");
        //LOG.info("svo: " + svo.toString());
        //TestRVO testRVO = new TestRVO();

        //return testRVO;
    }
}
