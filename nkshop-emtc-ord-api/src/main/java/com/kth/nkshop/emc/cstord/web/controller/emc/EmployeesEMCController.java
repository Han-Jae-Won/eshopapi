package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.io.UnsupportedEncodingException;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.service.EmployessService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.employee.EmployeeFindSVO;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @since 2019.03.08
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 * 2019.03.19    이세훈          목록조회, 삭제
 *      </pre>
 */
@RestController("CstEmployeesEMCController")
@RequestMapping(value = "/web/emc/employess")
@Api(value = "/web/emc/employess", description = "임직원 인증")
public class EmployeesEMCController extends CustOrdDefaultEMCController {

    private final static Logger LOG = LoggerFactory.getLogger(EmployeesEMCController.class);

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    EmployessService employessService;


    @Autowired
    private Aes256Cipher cipher;

    @ApiOperation(value = "임직원 인증", notes = "임직원 인증을 진행합니다.")
    @RequestMapping(value = "/auth/result")
    @ApiResponses({
            @ApiResponse(code = 200, message = "임직원 인증", response = boolean.class)
    })
    public RestResponse<?> authResult(HttpServletRequest request,
            @RequestParam(value="custEncode",   required=true) String custEncode,
            @RequestParam(value="type",         required=false, defaultValue="") String type
            ) throws ViewException, UnsupportedEncodingException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getECBasicInfo());
        EmployeeFindSVO     employeeFindSVO = new EmployeeFindSVO();
        RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
        
        employeeFindSVO.setAuthCode(custEncode.replace(" ", "+"));
        employeeFindSVO.setEncodeEmail(type.replace(" ", "+"));
        employeeFindSVO.setCustId(SessionUtil.getCstId());

        Boolean result = false;
        try {
          result = employessService.updateEmYn(employeeFindSVO);
          
          if(result) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("성공");
            restResponse.setData(result);
          }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("시스템에 문제가 있습니다. 관리자에게 문의해 주세요.");
            restResponse.setData(result);
          }
        } catch (RestException e) {
          LOG.info(e.getErrorMsg());
          restResponse.setResultCode(e.getErrorCode());
          restResponse.setResultMessage(e.getErrorMsg());
          restResponse.setData(false);
        }

        return restResponse;
    }
}
