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
package com.kth.nkshop.emc.cstord.web.controller.api;

import java.io.Console;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.EmployessService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@RestController("CstEmployeeAPIController")
@RequestMapping(value = "/web/api/employee")
@Api(value = "/web/api/employee", description = "임직원")
public class EmployeeAPIController extends DefaultAPIController {

    @Autowired
    EmployessService employessService;

    @Autowired
    StaticUrlManager staticUrlManager;
    
    // 임직원 재인증 처리
    @ApiOperation(value = "임직원 중복가입 방어처리 API", notes = "임직원 중복가입 방어처리 합니다.")
    @RequestMapping(value = "/auth/withdrawal", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "임직원 중복가입 방어처리 성공")
    })
    @ResponseBody
    public Boolean withdrawal(@Valid @RequestBody EmployeeFindSVO employeeFindSVO, HttpServletRequest request) throws RestException{
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		employeeFindSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }else {
        	employeeFindSVO.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        }
    	
        return employessService.withdrawal(employeeFindSVO);
    }

    @ApiOperation(value = "baseExempDmList")
    @RequestMapping(value = "/basedmcode", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "baseExempDmList")
    })
    @ResponseBody
    public RestResponse<?> baseExempDmList() throws RestException{
      RestResponse<List<CommCodeVO>> response = new RestResponse<>(); 
      List<CommCodeVO> baseExempList = new ArrayList<CommCodeVO>(); 
      try {
        baseExempList = employessService.baseExempDmList();
        
        response.setData(baseExempList);
        response.setResultCode(HttpStatus.OK.toString());
      }
      catch (RestException e) {
        response.setData(baseExempList);
        response.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
      }

      return response;
    }
}
