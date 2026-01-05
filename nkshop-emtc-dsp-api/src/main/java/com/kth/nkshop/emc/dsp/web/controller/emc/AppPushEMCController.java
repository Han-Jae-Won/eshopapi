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
package com.kth.nkshop.emc.dsp.web.controller.emc;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.AppService;
import com.kth.nkshop.emtc.domain.app.AppRequestRVO;
import com.kth.nkshop.emtc.domain.app.AppRequestSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * [class 설명] 
 *
 * @author leewo
 * @since 2020. 11. 17.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2020. 11. 17.    leewo        최초작성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/web/emc/app/push")
@Api(value = "web/emc/app/push", description = "앱푸쉬")
public class AppPushEMCController extends DefaultAPIController{
	
	@Autowired
	private MessageSource messageSource;
	
    @Autowired
    private AppService appService;

	/**
     * APP push 이벤트 수신동의 조회 API
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "APP push 이벤트 수신동의 조회", notes = "")
    @RequestMapping(value = "/agreeInfo", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<AppRequestRVO> getCustomerPushAgree(@Valid @RequestBody AppRequestSVO svo) throws RestException {

        RestResponse<AppRequestRVO> restResponse = new RestResponse<>();

        try {
            AppRequestRVO appRequestRVO = appService.getCustomerPushAgree(svo.getUuid(), svo.getAppVersion());
            restResponse.setData(appRequestRVO);
            restResponse.setResult(HttpStatus.OK, messageSource);
        }catch(Exception e) {
            restResponse.setResult(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

        return restResponse;
    }
}
