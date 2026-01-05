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

package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.customer.*;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.service.MessageService;
import com.kth.nkshop.emtc.cstord.api.service.SnsAuthService;
import com.kth.nkshop.emtc.cstord.api.service.impl.CustomerServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendRVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import static net.logstash.logback.encoder.org.apache.commons.lang3.ObjectUtils.isEmpty;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/customer")
@Api(value = "/customer", description = "회원정보")
public class CustomerController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private CustomerServiceImpl customerService;

    @Autowired
    SnsAuthService snsAuthService;
    
    @Autowired
	MessageService messageService;

    @Autowired
    protected Aes256Cipher aes256Cipher;

    /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "WEB회원ID 회원정보 조회", notes = "WEB회원ID를 이용한 회원정보를 조회합니다.")
    @RequestMapping(value = "/searchCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원정보 조회")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> searchCustomer(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerSVO: " + customerSVO);

        checkValidation(bindingResult);

        CustomerRVO customerRVO = customerService.searchCustomer(customerSVO);
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }


    /**
    *
    * @param webId
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "회원정보 조회", notes = "분리보관 안내페이지에서 회원정보를 조회합니다.")
   @RequestMapping(value = "/search2/{webId}", method = RequestMethod.GET)
   @ApiResponses({
           @ApiResponse(code = 200, message = "회원정보 조회")
   })
   @ResponseBody
   public RestResponse<CustomerRVO> searchCustomer2(@PathVariable(value="webId") String webId) throws RestException{
       LOG.info("webId: " + webId);

       CustomerRVO customerRVO;
       
       if (CommonUtil.nvl(webId).contentEquals("")) {
           customerRVO = null;
        }else {
           CustomerSVO customerSVO = new CustomerSVO();
           customerSVO.setWebMmrId(webId);
           customerSVO.setPrInfoSprnYn("Y");
           customerRVO = customerService.searchCustomer(customerSVO);
       }

       RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

       if(customerRVO != null) {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");
           restResponse.setData(customerRVO);
       }else{
           restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
           restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
       }

       return restResponse;
   }

    /**
     *
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "고객ID 회원정보 조회", notes = "고객ID를 이용한 회원정보를 조회합니다.")
    @RequestMapping(value = "/searchCustomerByCstId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원정보 조회")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> searchCustomerByCstId(@Valid @RequestBody CustomerFindCstIdSVO svo, BindingResult bindingResult) throws RestException{
        LOG.info("customerSVO: " + svo);

        checkValidation(bindingResult);

        CustomerRVO customerRVO = customerService.searchCustomerByCstId(svo);
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     *
     * @param CustomerReceptionSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 수신동의 조회", notes = "회원 수신동의 조회합니다.")
    @RequestMapping(value = "/searchCustomerReception", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 수신동의 조회")
    })
    @ResponseBody
    public RestResponse<CustomerReceptionRVO> searchCustomerReception(@Valid @RequestBody CustomerReceptionSVO customerSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerSVO: " + customerSVO);

        checkValidation(bindingResult);

        CustomerReceptionRVO customerRVO = customerService.searchCustomerReception(customerSVO);
        RestResponse<CustomerReceptionRVO> restResponse = new RestResponse<CustomerReceptionRVO>();

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }
        return restResponse;
    }

    /**
     *
     * @param webId
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원정보 조회", notes = "회원정보를 조회합니다.")
    @RequestMapping(value = "/search/{webId}", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원정보 조회")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> searchCustomer1(@PathVariable(value="webId") String webId) throws RestException{
        LOG.info("webId: " + webId);

        CustomerRVO customerRVO = customerService.searchCustomer(webId);
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
    *
    * @param webId
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "회원정보 조회", notes = "회원정보를 조회합니다.")
   @RequestMapping(value = "/searchList/{webId}", method = RequestMethod.GET)
   @ApiResponses({
           @ApiResponse(code = 200, message = "회원정보 조회")
   })
   @ResponseBody
   public RestResponse<List<CustomerRVO>> searchCustomerList(@PathVariable(value="webId") String webId) throws RestException{
       LOG.info("webId: " + webId);

       List<CustomerRVO> 				customerRVO 	= customerService.searchCustomerList(webId);
       RestResponse<List<CustomerRVO>> restResponse 	= new RestResponse<List<CustomerRVO>>();

       if(customerRVO != null) {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");
           restResponse.setData(customerRVO);
       }else{
           //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
           restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
           restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
       }

       return restResponse;
   }

   /**
   *
   * @param webId
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "회원정보 조회", notes = "웹 회원 아이디로 회원 정보를 모두 검색한다.")
  @RequestMapping(value = "/searchCustomerListByWebId/{webId}", method = RequestMethod.GET)
  @ApiResponses({
          @ApiResponse(code = 200, message = "회원정보 조회")
  })
  @ResponseBody
  public RestResponse<List<CustomerRVO>> searchCustomerListByWebId(@PathVariable(value="webId") String webId) throws RestException{
      LOG.info("webId: " + webId);

      List<CustomerRVO>                customerRVO     = customerService.searchCustomerListByWebId(webId);
      RestResponse<List<CustomerRVO>> restResponse     = new RestResponse<List<CustomerRVO>>();

      if(customerRVO != null) {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(customerRVO);
      }else{
          //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
          restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
          restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
      }

      return restResponse;
  }

   /**
   *
   * @param email
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "회원Email 조회", notes = "회원Email를 조회합니다.")
  @RequestMapping(value = "/searchEmailList/{email}", method = RequestMethod.GET)
  @ApiResponses({
          @ApiResponse(code = 200, message = "회원Email 조회")
  })
  @ResponseBody
  public RestResponse<List<CustomerRVO>> searchEmailList(@PathVariable(value="email") String email) throws RestException{
      LOG.info("webId: " + email);

      List<CustomerRVO> 				customerRVO 	= customerService.searchCustomerEmailList(email);
      RestResponse<List<CustomerRVO>> restResponse 	= new RestResponse<List<CustomerRVO>>();

      if(customerRVO != null) {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(customerRVO);
      }else{
          //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
          restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
          restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
      }

      return restResponse;
  }

    /**
     *
     * @param customerFindSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "아이디 찾기", notes = "아이디를 찾습니다.")
    @RequestMapping(value = "/findCustomerId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "아이디 찾기")
    })
    @ResponseBody
    public RestResponse<List<CustomerFindRVO>> findCustomerId(@Valid @RequestBody CustomerFindSVO customerFindSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerFindSVO: " + customerFindSVO);

        checkValidation(bindingResult);

        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerFindSVO.getCustNm(), customerFindSVO.getCustEngNm());

        List<CustomerFindRVO> rvos = customerService.findCustomerId(customerFindSVO);
        
        // sns 회원 가입 정보 있는 지 체크
        if ( !StringUtils.isEmpty(customerFindSVO.getSnsUsrId()) && (rvos == null || rvos.size() == 0) ) {
            rvos = customerService.findCustomerIdForWithdrawalForSns(customerFindSVO);
        }

        if (rvos == null || rvos.size() == 0) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
    *
    * @param customerFindSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "아이디 찾기", notes = "아이디를 찾습니다.")
   @RequestMapping(value = "/findCustomerIdForWithdrawal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "아이디 찾기")
   })
   @ResponseBody
   public RestResponse<List<CustomerFindRVO>> findCustomerIdForWithdrawal(@Valid @RequestBody CustomerFindSVO customerFindSVO, BindingResult bindingResult) throws RestException{
       LOG.info("customerFindSVO: " + customerFindSVO);

       checkValidation(bindingResult);

       // 한글, 영어 이름이 둘다 없는 경우 예외처리
       customerService.chkCustNmValid(customerFindSVO.getCustNm(), customerFindSVO.getCustEngNm());

       List<CustomerFindRVO> rvos = customerService.findCustomerIdForWithdrawal(customerFindSVO);

       // sns 회원 가입 정보 있는 지 체크
       if ( !StringUtils.isEmpty(customerFindSVO.getSnsUsrId()) && (rvos == null || rvos.size() == 0) ) {
           rvos = customerService.findCustomerIdForWithdrawalForSns(customerFindSVO);
       }

       if (rvos == null || rvos.size() == 0) {
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       } else {
           return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
       }
   }

    /**
     *
     * @param customerFindSVO
     * @return rvo
     * @throws RestException
     */
    @ApiOperation(value = "통합회원정보 조회 By CI", notes = "통합회원 정보를 CI 값으로 조회한다.")
    @RequestMapping(value = "/findCustomerByCiForWithdrawal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "통합회원정보 조회 By CI")
    })
    @ResponseBody
    public RestResponse<CustomerFindRVO> findCustomerByCiForWithdrawal(@RequestBody CustomerFindSVO customerFindSVO) throws RestException{
        LOG.info("findCustomerByCiForWithdrawal svo ::: " + customerFindSVO);

        List<CustomerFindRVO> rvo = customerService.findCustomerByCiForWithdrawal(customerFindSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }
    }

   /**
   *
   * @param customerFindSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "tv회원 휴먼 상태 체크", notes = "tv회원의 휴면 상태를 체크합니다.")
  @RequestMapping(value = "/findCustomerTvMemDormantCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "tv회원 휴면 상태 체크")
  })
  @ResponseBody
  public RestResponse<List<CustomerFindRVO>> findCustomerTvMemDormantCheck(@Valid @RequestBody CustomerFindSVO customerFindSVO, BindingResult bindingResult) throws RestException{
      checkValidation(bindingResult);

      // 한글, 영어 이름이 둘다 없는 경우 예외처리
      List<CustomerFindRVO> rvos = customerService.findCustomerTvMemDormantCheck(customerFindSVO);
      LOG.info("findCustomerTvMemDormantCheck rvos 개수 ========================> : " + rvos);
      RestResponse<List<CustomerFindRVO>> restResponse 	= new RestResponse<List<CustomerFindRVO>>();

      if(rvos != null) {

          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(rvos);
      }else{
          //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
          restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
          restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
      }

      return restResponse;
  }


    /**
     *
     * @param customerFindSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "핸드폰 번호 찾기", notes = "핸드폰 번호 찾기.")
    @RequestMapping(value = "/findPhoneNo/{phoneNo}", method = RequestMethod.GET)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "아이디 찾기")
    })
    @ResponseBody
    public RestResponse<List<CustomerFindRVO>> findPhoneNo(@PathVariable(value="phoneNo") String phoneNo) throws RestException{


    	if (!StringUtils.isEmpty(phoneNo)) {
    		List<CustomerFindRVO> rvos = customerService.findPhoneNo(phoneNo);

        	if (rvos == null || rvos.size() == 0) {
        		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        	} else {
        		return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        	}
    	} else {
    		return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    	}


    }

    /**
     *
     * @param customerFindSVO
     * @param bindingResult
     * @return
     * @throws RestException
     * @todo cstId를 기준으로 웹 회원이 아닌 회원 정보도 가져옵니다.
     */
    @ApiOperation(value = "회원 찾기", notes = "회원을 찾습니다.")
    @RequestMapping(value = "/findCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "아이디 찾기")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> findCustomer(@Valid @RequestBody CustomerFindCstIdSVO svo, BindingResult bindingResult) throws RestException{
    	checkValidation(bindingResult);

    	RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();
    	CustomerRVO customerRVO = customerService.findCustomer(svo);

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     *
     * @param customerFindSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "비밀번호찾기 시 회원조회", notes = "비밀번호찾기 시 회원조회 합니다.")
    @RequestMapping(value = "/findCustomerByPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호찾기 시 회원조회")
    })
    @ResponseBody
    public RestResponse<CustomerFindRVO> findCustomerByPassword(@Valid @RequestBody CustomerFindByPWSVO customerFindByPWSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerFindSVO: " + customerFindByPWSVO);

        checkValidation(bindingResult);

        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerFindByPWSVO.getCustNm(), customerFindByPWSVO.getCustEngNm());

        List<CustomerFindRVO> customerFindRVO = customerService.findCustomerId(customerFindByPWSVO);
        RestResponse<CustomerFindRVO> restResponse = new RestResponse<CustomerFindRVO>();

        if(customerFindRVO != null && customerFindRVO.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerFindRVO.get(0));
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    /**
     *
     * @param customerTokenSaveSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원토큰정보 업데이트", notes = "회원의 토큰을 업데이트합니다. 토큰을 삭제하려면 userToken에 빈값을 입력하세요.")
    @RequestMapping(value = "/updateCustomerToken", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원토큰정보 업데이트")
    })
    @ResponseBody
    public RestResponse<?> updateCustomerToken(@Valid @RequestBody CustomerTokenSaveSVO customerTokenSaveSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerTokenSVO: " + customerTokenSaveSVO);
        checkValidation(bindingResult);

        if(customerService.updateCustomerToken(customerTokenSaveSVO) > 0) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
     *
     * @param customerTokenSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 토큰정보 조회", notes = "회원 토큰정보를 조회합니다.")
    @RequestMapping(value = "/searchCustomerToken", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 토큰정보 조회")
    })
    @ResponseBody
    public RestResponse<CustomerTokenRVO> searchCustomerToken(@Valid @RequestBody CustomerTokenSVO customerTokenSVO, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        CustomerTokenRVO customerTokenRVO = customerService.searchCustomerToken(customerTokenSVO);
        RestResponse<CustomerTokenRVO> restResponse = new RestResponse<CustomerTokenRVO>();

        if(customerTokenRVO != null) {
            if(customerTokenRVO.getUserToken() != null && !customerTokenRVO.getUserToken().equals("")) {
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
                restResponse.setData(customerTokenRVO);
            }else {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("토큰이 존재하지 않습니다.");
            }
        }else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("토큰이 존재하지 않습니다.");
        }

        return restResponse;
    }


    @ApiOperation(value = "회원 가입", notes = "회원 가입을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/join", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원가입 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> joinCustomer(@Valid @RequestBody CustomerJoinSVO customerJoinSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<String> restResponse = new RestResponse<String>();
        CustomerRVO customerRVO = customerService.searchCustomer(customerJoinSVO.getWebMmrId());

        if (!CommonUtil.nvl(customerRVO).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "중복된 ID가 존재합니다.");
        }

        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerJoinSVO.getCustNm(), customerJoinSVO.getCustEngNm());

        // 14세 미만이면 예외처리
        customerService.chkBirthValid(customerJoinSVO.getBirDate());

        if (customerService.joinCustomer(customerJoinSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerJoinSVO.getCustId());
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("처리되지 않았습니다.");
        }
        return restResponse;
    }

    @ApiOperation(value = "SNS 회원 가입", notes = "SNS 회원 가입을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/joinSNS", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원가입 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> joinSNSCustomer(@Valid @RequestBody CustomerSNSJoinSVO customerSNSJoinSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
        SocialLoginRVO  socialLoginRVO  = new SocialLoginRVO();
        RestResponse<String> restResponse = new RestResponse<String>();

        socialLoginRVO.setProviderUserId(customerSNSJoinSVO.getSnsUsrId());
        socialLoginRVO.setSnsTpCd(customerSNSJoinSVO.getSnsTpCd());

        CustomerSnsLinkRVO resultRvo = snsAuthService.getCustomerSnsLink(socialLoginRVO);

        if (resultRvo != null && !CommonUtil.nvl(resultRvo).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "중복된 SNS ID가 존재합니다.");
        }

        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerSNSJoinSVO.getCustNm(), customerSNSJoinSVO.getCustEngNm());

        BeanUtils.copyProperties(customerSNSJoinSVO, customerJoinSVO);

        LOG.info("joinSNSCustomer customerSNSJoinSVO ===> "+ customerSNSJoinSVO.toString());
        LOG.info("joinSNSCustomer customerJoinSVO ===> "+ customerJoinSVO.toString());
        
        // 페이북 가입 시 통합 프로세스 제외처리
        if(customerJoinSVO.getSnsTpCd().equals("06")) {
            customerJoinSVO.setJoinType("PAYBOOC");
            customerJoinSVO.setLofoTpCd("10");
        }

        if (customerService.joinCustomer(customerJoinSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerJoinSVO.getCustId());
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("처리되지 않았습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "회원 통합", notes = "회원 통합을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/combineJoin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원통합 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> combineJoin(@Valid @RequestBody CustomerJoinSVO customerJoinSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        CustomerRVO customerRVO = customerService.searchCustomer(customerJoinSVO.getWebMmrId());

        if (!CommonUtil.nvl(customerRVO).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "중복된 ID가 존재합니다.");
        }

        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerJoinSVO.getCustNm(), customerJoinSVO.getCustEngNm());

        if (customerService.combineJoin(customerJoinSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "회원 통합", notes = "회원 통합을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/combineJoinSns", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "회원통합 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> combineJoinSns(@Valid @RequestBody CustomerSNSJoinSVO customerSNSJoinSVO, BindingResult bindingResult) throws RestException{

    	checkValidation(bindingResult);

    	// 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerSNSJoinSVO.getCustNm(), customerSNSJoinSVO.getCustEngNm());

        SocialLoginRVO  socialLoginRVO  = new SocialLoginRVO();
        CustomerJoinSVO customerJoinSVO = new CustomerJoinSVO();
        RestResponse<String> restResponse = new RestResponse<String>();

    	BeanUtils.copyProperties(customerSNSJoinSVO, customerJoinSVO);

        if (customerService.combineJoin(customerJoinSVO)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerJoinSVO.getCustId());
        }else {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("처리되지 않았습니다.");
        }

        return restResponse;
    }


    /**
     *
     * @param webId
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "비밀번호 검증", notes = "현재 패스워가 일치하는지 확인합니다.")
    @RequestMapping(value = "/verifyPassword", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "비밀번호 검증")
    })
    @ResponseBody
    public RestResponse<?> verifyPassword(@Valid @RequestBody CustomerPasswordSVO customerPasswordSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);


        if(customerService.verifyPassword(customerPasswordSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "현재 패스워드와 일치합니다.");
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "일치하지 않은 패스워드입니다.");
        }
    }

    @ApiOperation(value = "비밀번호 검증 및 결과에 따른 에러 카운트 변경", notes = "비밀번호 검증 및 결과에 따른 에러 카운트 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/checkPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 검증 및 결과에 따른 에러 카운트 변경", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Integer> checkPassword(@Valid @RequestBody CustomerPasswordSVO customerPasswordSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<Integer>   restResponse    = new RestResponse<Integer>();
        int                     nErrCnt         = customerService.checkPassword(customerPasswordSVO);

        if(nErrCnt > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(nErrCnt);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "비밀번호 변경", notes = "비밀번호 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/changePassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> changePassword(@Valid @RequestBody CustomerPasswordChangeSVO customerPCSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        // KSHOPSR-7674 [보안성검토] 이전 패스워드 재사용 - 이전 패스워드 동일여부 체크
        CustomerPasswordSVO customerPasswordSVO     = new CustomerPasswordSVO();
        customerPasswordSVO.setWebMmrId(customerPCSVO.getWebMmrId());
        customerPasswordSVO.setPassword(customerPCSVO.getNewPassword());	// 변경될 비밀번호

        if (customerService.verifyPassword(customerPasswordSVO)) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "현재 비밀번호와 동일합니다. 다른 새 비밀번호를 입력해 주세요.");
        }

        if (customerService.changePassword(customerPCSVO)) {
            // KSHOPSR-8739 비밀번호 변경 프로모션
            ProvideCouponSVO coupon = new ProvideCouponSVO();
            coupon.setInstprId(customerPCSVO.getInstprId());
            coupon.setMdfprId(customerPCSVO.getMdfprId());
            coupon.setIseCstId(customerPCSVO.getCstId());
            coupon.setEmYn(customerPCSVO.getEmYn());

            boolean isProvideCoupon = customerService.provideCouponPasswordCmpn(coupon);

            RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(isProvideCoupon);

            return restResponse;
        }else {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "비밀번호가 다릅니다.");
        }
    }

    @ApiOperation(value = "비밀번호 변경일자 변경", notes = "비밀번호 변경 확인 인자를 30일 뒤로 연장합니다. (현재일자로 변경하면 30일 뒤부터 체크)", response = Boolean.class)
    @RequestMapping(value = "/changePasswordModifyDtm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "비밀번호 변경일자 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> changePasswordModifyDtm(@Valid @RequestBody CustomerSVO svo) throws RestException{
        RestResponse<Boolean> res = new RestResponse<>();
        try {
            Boolean rvo = customerService.updatePasswordModifyDtm(svo);
            res.setResultCode(HttpStatus.OK.toString());
            res.setResultMessage("비밀번호 변경일자를 성공적으로 변경 하였습니다.");
            res.setData(rvo);
        } catch (Exception e) {
            res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            res.setResultMessage("비밀번호 변경일자 변경 중 오류가 발생했습니다.");
        }

        return res;
    }

    @ApiOperation(value = "셋탑비밀번호 변경", notes = "셋탑 비밀번호 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/changeSaPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "셋탑 비밀번호 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> changeSaPassword(@Valid @RequestBody CustomerSettopPasswordSVO customerSPSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);


        if (customerService.changeSaPassword(customerSPSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "비밀번호 재설정", notes = "비밀번호 재설정합니다.", response = Boolean.class)
    @RequestMapping(value = "/resetPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 재설정완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> resetPassword(@Valid @RequestBody CustomerPasswordResetSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);


        if (customerService.resetPassword(svo)) {
            // KSHOPSR-8739 비밀번호 변경 프로모션
            ProvideCouponSVO coupon = new ProvideCouponSVO();
            coupon.setInstprId(svo.getInstprId());
            coupon.setMdfprId(svo.getMdfprId());
            coupon.setIseCstId(svo.getCstId());
            coupon.setEmYn(svo.getEmYn());

            boolean isProvideCoupon = customerService.provideCouponPasswordCmpn(coupon);

            RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(isProvideCoupon);

            return restResponse;
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "비밀번호 변경 기간 연장", notes = "비밀번호 변경 기간 연장합니다.", response = Boolean.class)
    @RequestMapping(value = "/noChangePassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> noChangePassword(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);
        if(customerService.noChangePassword(customerSVO)){
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }

    }

    @ApiOperation(value = "비밀번호 에러 카운트 변경", notes = "비밀번호 에러카운트를 증가합니다.", response = Boolean.class)
    @RequestMapping(value = "/updatePasswordErrCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 에러 카운트 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Integer> updatePasswordErrCnt(@Valid @RequestBody CustomerPwdErrSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<Integer>   restResponse    = new RestResponse<Integer>();
        int                     nErrCnt         = customerService.updatePasswordErrCnt(svo);

        if(nErrCnt > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(nErrCnt);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "회원 탈퇴 ", notes = "회원 탈퇴합니다..", response = Boolean.class)
    @RequestMapping(value = "/auth/deleteCustomerInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 탈퇴 성공" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> deleteCustomerInfo(@Valid @RequestBody CustomerDeleteSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        if (customerService.deleteCustomerInfo(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "회원 이름 변경", notes = "회원 이름 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/updateCstName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 이름 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updateCstName(@Valid @RequestBody CustomerInfoUpdateSVO customerChnageNameSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        SocialLoginSVO ciSvo = new SocialLoginSVO();
        ciSvo.setCstId(customerChnageNameSVO.getCstId()); // 또는 SessionUtil.getCstId();
//        int crtfCnt = customerService.getCrtfCnt(ciSvo);
//        if(crtfCnt > 0){
        ciSvo.setSessionApCi(SessionUtil.getApCi());

        // 통합회원만 체크
        if("Y".equals(SessionUtil.getUmmryn())){
            if(customerService.getCrtfCnt(ciSvo) == 0) {
                return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "개인 식별 정보가 일치하지 않아 회원정보를 수정할 수 없습니다.\nKT알파 고객센터(1899-2211)로 문의해 주세요.");
            }
        }
//        }


        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(customerChnageNameSVO.getCstName(), customerChnageNameSVO.getCstEngName());

        if (customerService.updateCstName(customerChnageNameSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "고객 CI 정보 등록", notes = "고객 CI 정보를 등록 합니다.", response = Boolean.class)
    @RequestMapping(value = "/updateIpinCiNo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "CI 정보 등록 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updateIpinCiNo(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        if (customerService.updateIpinCiNo(customerSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원등급기준정보 조회", notes = "회원등급기준정보를 조회합니다.")
    @RequestMapping(value = "/searchCustomerGrade", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원정보 조회")
    })
    @ResponseBody
    public RestResponse<List<CustomerGradeRVO>> searchCustomerGrade(@Valid @RequestBody GradeBenefitSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        List<CustomerGradeRVO> customerGradeList = customerService.searchCustomerGrade(svo);
        RestResponse<List<CustomerGradeRVO>> restResponse = new RestResponse<List<CustomerGradeRVO>>();

        if(customerGradeList != null && customerGradeList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(customerGradeList);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원등급기준정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "회원등급산정현황 조회", notes = "회원등급산정 현황을 조회합니다.")
    @RequestMapping(value = "/searchGradeStandard", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원등급산정현황 조회")
    })
    @ResponseBody
    public RestResponse<CustomerGradeStandardRVO> searchGradeStandard(@Valid @RequestBody GradeBenefitSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        CustomerGradeStandardRVO gradeStandardRvo = customerService.searchGradeStandard(svo);
        RestResponse<CustomerGradeStandardRVO> restResponse = new RestResponse<CustomerGradeStandardRVO>();

        if(gradeStandardRvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(gradeStandardRvo);
        }else{
            //throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "휴먼 회원 복원", notes = "휴먼 회원 복원합니다.", response = Boolean.class)
    @RequestMapping(value = "/restoreCustomerInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "휴먼 회원 복원 성공" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> restoreCustomerInfo(@Valid @RequestBody CustomerRestoreSVO cstRestoreSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        if (cstRestoreSVO == null) cstRestoreSVO = new CustomerRestoreSVO();

        if (customerService.isRestoreCustomer(cstRestoreSVO)) {

            /*
             * 일반회원 - 각 sns의 snsUsrId에 다수의 cstId가 맵핑 된 경우의 처리
                 1. 중복이 없다면 > 복원
                 2. 정상 계정과 1개씩만 중복 된다면 >  분리 보관된 계정의 중복되는 snsUserId의 정보 삭제 > 복원
                 3. 그외) 분리보관된 계정과 중복 , 각 sns 계정이.. 하나는 정상과 중복 다른건 분리보관과 중복, 2개 이상 중복이 있는 경우
                 */
            if(cstRestoreSVO != null && !CommonUtil.nvl(cstRestoreSVO.getIsNotRestoreSnsYN()).contentEquals("") && cstRestoreSVO.getIsNotRestoreSnsYN().equalsIgnoreCase("Y") ){
                List<CustomerRestoreRVO>   listResult  = new ArrayList<>();
                listResult  = customerService.searchDuplSnsUsridList(cstRestoreSVO);

                String snsTpCdStream = "";

                LOG.info(">>>>> searchDuplSnsUsridList size : {}" , listResult.size());

                if(listResult != null && listResult.size() > 0) { // 중복된 뭔가가 있다.

                    for(int i=0; i < listResult.size(); i++) {

                        LOG.info(">>>>> check  i : {} ,  PrinfoSprnStorYn : {} , SnsTpCd : {}" , i, listResult.get(i).getPrinfoSprnStorYn(), listResult.get(i).getSnsTpCd());

                        if(listResult.get(i).getPrinfoSprnStorYn().equalsIgnoreCase("Y")) { // 분리보관과 중복된 경우
                            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "타 분리보관 SNS 연결 계정과 중복 됩니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
                        }

                        if(snsTpCdStream.indexOf(listResult.get(i).getSnsTpCd()) > -1) { // 스트림에 snsTpCd값이 들어 있음 ex) 2개 이상의 snsTpcd 존재
                            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "2개 이상의 SNS 연결 계정과 중복 됩니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
                        }else { // 각 sns별 첫 번째 snsTpCd는 스트림에 저장
                            snsTpCdStream = snsTpCdStream + listResult.get(i).getSnsTpCd();
                        }
                    }

                    // 위에서 분리보관과 snsTpCd가 2개 이상인건 걸러 냈음 . sns_link_x 테이블의 데이터 삭제
                    SocialLogoutSVO svo = new SocialLogoutSVO();
                    svo.setCstId(cstRestoreSVO.getCstId());

                    LOG.info(">>>>> snsTpCdStream : {}" , snsTpCdStream);

                    for(int i=0; i < listResult.size(); i++) {
                        if(snsTpCdStream.indexOf(listResult.get(i).getSnsTpCd() )> -1) { // 있음

                            LOG.info(">>>>> remove  i : {} ,  PrinfoSprnStorYn : {} , SnsTpCd : {}" , i, listResult.get(i).getPrinfoSprnStorYn(), listResult.get(i).getSnsTpCd());

                            svo.setSnsTpCd(listResult.get(i).getSnsTpCd());
                            boolean result = snsAuthService.socialLogout(svo);
                            if(!result) { // 1개라도 정상적으로 지워 지지 않았다면. 복원 안함
                                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "SNS 연결 계정 초기화에 실패 하였습니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
                            }
                        }
                    }

                }

            }

            /* 상용 기본배송지가 2개 이상인 경우 : 가장 최신것 하나만 사용여부 'Y' 업데이트 , 나머지 기본배송지 'N' 처리
            상용 기본배송지가 없는경우 : 복원 불가 안내 경고창*/
            int bscAddrCnt  = customerService.searchBscAddrYCnt(cstRestoreSVO);
            if(bscAddrCnt == 0) { // 기본 배송지가 없으면
                LOG.info(">>>>> searchBscAddrYCnt cst_idi : {}" , cstRestoreSVO.getCstId());
                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "휴면해제중 오류가 발생했습니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
            }

            if(bscAddrCnt > 1) { // 기본 배송지가 2개 이상 > 가장 최근거(CST_DLV_ADDR_ID가 제일 큰거)의 사용여부 Y 업데이트하고 나머지 것들은 기본배송지 N으로 업데이트
                CustomerRestoreRVO maxDlvAddrIdRvo = customerService.maxDlvAddrId(cstRestoreSVO);
                cstRestoreSVO.setManyBscAddrY("Y");
                cstRestoreSVO.setCstDlvAddrId(maxDlvAddrIdRvo.getCstDlvAddrId());
            }

            /* 회원 데이터 파기 관련 : 분리보관 일자가 2019년 11/5 이전 (2019년 11월 4일까지)  복원 대상 아님.
                 or 분리보관 날짜가 오늘 기준 4년 넘어가면 복원 대상 아님.*/
            int destroyCstInfoCnt  = customerService.destroyCstInfoCnt(cstRestoreSVO);
            if(destroyCstInfoCnt > 0) {
                LOG.info(">>>>> destroyCstInfoCnt cst_idi : {}" , cstRestoreSVO.getCstId());
                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "휴면해제중 오류가 발생했습니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
            }

            /* 분리보관 대상 고객 식별자 유효성 체크 */
            CustomerRVO cRvo = customerService.checkIdentiDormantCustomer(cstRestoreSVO);
            if(cRvo != null) {
                LOG.info(">>>>> checkIdentiDormantCustomer cst_idi : {}" , cstRestoreSVO.getCstId());

                boolean result = true;

                /*if(CommonUtil.nvl(cRvo.getGnrTpCd()).contentEquals("")  || CommonUtil.nvl(cRvo.getBirDate()).contentEquals("")
                        || (CommonUtil.nvl(cRvo.getCustNm()).contentEquals("") && CommonUtil.nvl(cRvo.getCustEngNm()).contentEquals(""))) {
                    result = false;
                }*/

                if(CommonUtil.nvl(cRvo.getBirDate()).contentEquals("")) {
                    result = false;
                }

                if(!result) {
                    return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "복원이 불가능합니다. 자세한 문의는 고객센터(1899-2211)를 이용해주세요");
                }
            }

            if (customerService.restoreCustomerInfo(cstRestoreSVO)) {
                return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
            }else {
                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
            }

        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "휴면 회원이 존재하지 않습니다.");
        }

    }

    @ApiOperation(value = "성인 인증 처리", notes = "성인 인증 처리를 합니다.", response = Boolean.class)
    @RequestMapping(value = "/updateAdultYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "성인 인증 처리 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updateAdultYn(@Valid @RequestBody CustomerFindCstIdSVO customerFindCstIdSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        if (customerService.updateAdultYn(customerFindCstIdSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "TV 셋탑 아이디 갱신", notes = "TV 셋탑 아이디 갱신을 합니다.", response = Boolean.class)
    @RequestMapping(value = "/mergeSaid", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "TV 셋탑 아이디 갱신 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> mergeSaid(@Valid @RequestBody SaidUpdateSVO svo, BindingResult bindingResult) throws RestException{

    	checkValidation(bindingResult);

    	if (customerService.mergeSaid(svo)) {
    		return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    	}else {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
    	}
    }

    @ApiOperation(value = "로그인 이력 추가", notes = "로그인 이력을 추가 합니다.", response = Boolean.class)
    @RequestMapping(value = "/insertCustomerLoginHistory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "로그인 이력 추가 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> insertCustomerLoginHistory(@RequestBody CustomerLoginHistorySVO svo, BindingResult bindingResult) throws RestException{

    	checkValidation(bindingResult);
        LOG.debug("$$$$$$$$$$$$$$$$$$$$$$$$$ svo : {}", svo);
    	if (customerService.insertCustomerLoginHistory(svo)) {
    		return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    	}else {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
    	}
    }

    @ApiOperation(value = "비밀번호 강제업데이트 회원 조회 ", notes = "비밀번호 강제업데이트 회원을 조회합니다.")
    @RequestMapping(value = "/searchBlockCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "비밀번호 강제업데이트 회원 조회")
    })
    @ResponseBody
    public RestResponse<String> searchBlockCustomer(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        String result = customerService.searchBlockCustomer(svo);
        RestResponse<String> restResponse = new RestResponse<String>();

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(result);

        return restResponse;
    }

    @ApiOperation(value = "비밀번호 에러 횟수 조회", notes = "비밀번호 에러 횟수를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/searchCustomerPwdErrCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 에러 횟수 조회 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Integer> searchCustomerPwdErrCnt(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<Integer>   restResponse    = new RestResponse<Integer>();
        int                     nErrCnt         = customerService.searchCustomerPwdErrCnt(svo);

        if(nErrCnt > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(nErrCnt);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "닉네임 등록 수정", notes = "닉네임 등록 수정을 한다.")
    @RequestMapping(value = "/insertCustomerNickName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "닉네임 등록 수정")
    })
    @ResponseBody
    public RestResponse<?> insertCustomerNickName(@Valid @RequestBody CustomerNickNameSVO svo, BindingResult bindingResult) throws RestException{
    	checkValidation(bindingResult);

    	// 닉네임 정보 변경
    	RestResponse<?> restResponse = new RestResponse<String>();
    	CustomerNickNameRVO rvo = customerService.insertCustomerNickName(svo);
    	if (rvo != null) {
    		restResponse.setResultCode(rvo.getResultCode());
            restResponse.setResultMessage(rvo.getResultMessage());
    	}else {
    		return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
    	}
    	return restResponse;
    }

    @ApiOperation(value = "닉네임 중복 체크", notes = "닉네임 중복 체크를 한다.")
    @RequestMapping(value = "/checkNickName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "닉네임 등록 수정")
    })
    @ResponseBody
    public RestResponse<?> checkNickName(@Valid @RequestBody CustomerNickNameSVO svo, BindingResult bindingResult) throws RestException{
    	checkValidation(bindingResult);

    	RestResponse<?> restResponse = new RestResponse<String>();
    	CustomerNickNameRVO rvo = customerService.checkNickName(svo);
    	if (rvo != null) {
    		restResponse.setResultCode(rvo.getResultCode());
            restResponse.setResultMessage(rvo.getResultMessage());
    	}else {
    		restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
    	}
    	return restResponse;
    }

    @ApiOperation(value = "사용자제한 조회", notes = "사용자제한 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/searchCustomerUseLmt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "사용자제한 조회 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<CustomerUseLmtRVO> searchCustomerUseLmt(@Valid @RequestBody CustomerUseLmtSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<CustomerUseLmtRVO>   restResponse    = new RestResponse<CustomerUseLmtRVO>();
        CustomerUseLmtRVO rvo = customerService.customerUseLmtCheck(svo);

        if("01".equals(svo.getUseLmtTpCd()) && !"0".equals(rvo.getUseLmtYn())) {
        	String msg = rvo.getMessage();
        	throw new RestException(HttpStatus.BAD_REQUEST.toString(), msg);
        }
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvo);

        return restResponse;
    }

    @ApiOperation(value = "신규 회원 여부", notes = "신규 회원인지 체크를 한다.")
    @RequestMapping(value = "/checkNewCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "신규 회원 여부")
    })
    @ResponseBody
    public RestResponse<String> checkNewCustomer(@Valid @RequestBody EventValidationSVO svo, BindingResult bindingResult) throws RestException{
    	checkValidation(bindingResult);

    	RestResponse<String> restResponse = new RestResponse<String>();
    	boolean result = customerService.checkNewCustomer(svo);

    	if(result) {
    		restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
    	} else {
    		restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("이벤트 참여 대상이 아닙니다.");
    	}

    	return restResponse;
    }

    @ApiOperation(value = "마케팅 정보수집 동의여부 업데이트", notes = "마케팅 정보수집 동의여부를 업데이트 한다.")
    @RequestMapping(value = "/updateCustomerMktAgree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "마케팅 정보수집 동의여부 업데이트")
    })
    @ResponseBody
    public RestResponse<?> updateCustomerMktAgree(@Valid @RequestBody CustomerMktAgreeSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        if (customerService.updateCustomerMktAgree(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }


    /**
    *
    * @param customerSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "가입자 아이디(이메일) 중복 확인", notes = "이미 사용중인 이메일입니다.")
   @RequestMapping(value = "/checkDupCustomMailAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "가입자 아이디(이메일) 중복 확인")
   })
   @ResponseBody
   public RestResponse<CustomerRVO> checkDupCustomMailAuth(@RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{

       if (StringUtils.isEmpty(svo.getEmail())) {
           return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이메일이 존재하지 않습니다.");
       }

       RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();
       CustomerRVO rvo = customerService.searchCustomerEmail(svo.getEmail());

       if (rvo != null) {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("이미 사용중인 이메일입니다.");
           restResponse.setData(rvo);
       } else {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("이메일 사용이 가능합니다.");
       }

       return restResponse;
   }

   /**
   *
   * @param customerSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "이메일 인증 정보 조회", notes = "이메일 인증 정보 조회.")
  @RequestMapping(value = "/searchEmailAuthCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
      @ApiResponse(code = 200, message = "이메일 인증 정보 조회")
  })
  @ResponseBody
  public RestResponse<CustomerAuthEmailRVO> searchEmailAuthCustomer(@RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{

	  checkValidation(bindingResult);

      RestResponse<CustomerAuthEmailRVO> restResponse = new RestResponse<CustomerAuthEmailRVO>();
      CustomerAuthEmailRVO rvo = customerService.searchEmailAuthCustomer(svo);

      restResponse.setResultCode(HttpStatus.OK.toString());
      restResponse.setResultMessage("정상적으로 처리되었습니다.");
      restResponse.setData(rvo);

      return restResponse;
  }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 정보 저장", notes = "이메일 인증 정보 저장")
   @RequestMapping(value = "/insertCustomerMailAuth", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 정보 저장")
   })
   @ResponseBody
   public RestResponse<?> insertCustomerMailAuth(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.insertCustomerMailAuth(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 완료", notes = "이메일 인증 완료")
   @RequestMapping(value = "/updateCustEmailAuthYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 완료")
   })
   @ResponseBody
   public RestResponse<?> updateCustEmailAuthYn(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.updateCustEmailAuthYn(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 완료", notes = "이메일 인증 완료")
   @RequestMapping(value = "/updateUseEmailAuthYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 완료")
   })
   @ResponseBody
   public RestResponse<?> updateUseEmailAuthYn(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.updateUseEmailAuthYn(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 완료 - ID 변경", notes = "이메일 인증 완료 - ID 변경")
   @RequestMapping(value = "/updateCustIDChange", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 완료 - ID 변경")
   })
   @ResponseBody
   public RestResponse<?> updateCustIDChange(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.updateCustIDChange(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 완료 - 이메일 변경", notes = "이메일 인증 완료 - 이메일 변경")
   @RequestMapping(value = "/updateCustEmailChange", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 완료 - 이메일 변경")
   })
   @ResponseBody
   public RestResponse<?> updateCustEmailChange(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.updateCustEmailChange(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증 취소", notes = "이메일 인증 취소")
   @RequestMapping(value = "/emailAuthCancle", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증 취소")
   })
   @ResponseBody
   public RestResponse<?> emailAuthCancle(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.deleteCustAuthCode(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   @ApiOperation(value = "닉네임 등록 수정", notes = "닉네임 등록 수정을 한다.")
   @RequestMapping(value = "/updateNickName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "닉네임 등록 수정")
   })
   @ResponseBody
   public RestResponse<?> updateNickName(@Valid @RequestBody CustomerNickNameSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   // 닉네임 정보 변경
	   RestResponse<?> restResponse = new RestResponse<String>();
	   CustomerNickNameRVO rvo = customerService.updateNickName(svo);
	   if (rvo != null) {
		   restResponse.setResultCode(rvo.getResultCode());
		   restResponse.setResultMessage(rvo.getResultMessage());
	   } else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
	   return restResponse;
   }


   @ApiOperation(value = "닉네임 삭제", notes = "닉네임 삭제를 한다.")
   @RequestMapping(value = "/deleteNickName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "닉네임 삭제")
   })
   @ResponseBody
   public RestResponse<?> deleteNickName(@Valid @RequestBody CustomerNickNameSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   // 닉네임 정보 변경
	   RestResponse<?> restResponse = new RestResponse<String>();
	   CustomerNickNameRVO rvo = customerService.deleteNickName(svo);
	   if (rvo != null) {
		   restResponse.setResultCode(rvo.getResultCode());
		   restResponse.setResultMessage(rvo.getResultMessage());
	   } else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "사용중인 계정의 닉네임이 없습니다.");
	   }
	   return restResponse;
   }


   /**
   *
   * @param CustomerChangeEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 - 이메일 변경", notes = "이메일 - 이메일 변경")
   @RequestMapping(value = "/updateEmailAddr", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 - 이메일 변경")
   })
   @ResponseBody
   public RestResponse<?> updateEmailAddr(@Valid @RequestBody CustomerChangeEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if (customerService.updateEmailAddr(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

    /**
     *
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "이메일인증이력 처리여부 조회", notes = "이메일인증이력 처리여부 조회")
    @RequestMapping(value = "/searchPushEmailYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일인증이력 처리여부 조회")
    })
    @ResponseBody
    public RestResponse<?> searchPushEmailYn(@Valid @RequestBody CustomerChangeEmailSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        String result = customerService.searchPushEmailYn(svo);
        RestResponse<String> restResponse = new RestResponse<String>();

        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(result);

        return restResponse;
    }


   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 인증처리", notes = "이메일 인증처리")
   @RequestMapping(value = "/emailAuthCodeConfirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 인증처리")
   })
   @ResponseBody
   public RestResponse<?> emailAuthCodeConfirm(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   //if (customerService.updateCustEmailAuthYn(svo) && customerService.updateUseEmailAuthYn(svo)) {
	   if (customerService.updateUseEmailAuthYn(svo)) {

		   if("authId".equals(svo.getEmailAuthType())){
		       if(svo.getChngTp().equalsIgnoreCase("default")) {
		           customerService.updateCustIDChange(svo);
		       }
			   customerService.updateCustEmailChange(svo);
		   }else{
			   customerService.updateCustEmailChange(svo);
		   }

		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "이메일 수신 동의 인증처리", notes = "이메일 수신 동의 인증처리")
   @RequestMapping(value = "/pushEmailAuthConfirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "이메일 수신 동의 인증처리")
   })
   @ResponseBody
   public RestResponse<?> pushEmailAuthConfirm(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   //if (customerService.updateCustEmailAuthYn(svo) && customerService.updateUseEmailAuthYn(svo)) {
	   if (customerService.updateUseEmailAuthYn(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }

   /**
   *
   * @param CustomerAuthEmailSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
   @ApiOperation(value = "맞춤형 광고 설정 처리", notes = "맞춤형 광고 설정 처리")
   @RequestMapping(value = "/customAdConfirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "맞춤형 광고 설정 처리")
   })
   @ResponseBody
   public RestResponse<?> customAdConfirm(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   //if (customerService.updateCustEmailAuthYn(svo) && customerService.updateUseEmailAuthYn(svo)) {
	   if (customerService.updateCustomAdConfirm(svo)) {
		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	   }else {
		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	   }
   }


    /**
     *
     * @param CustomerAuthEmailSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KT그룹 마케팅 동의  설정 처리", notes = "KT그룹 마케팅 동의  설정 처리")
    @RequestMapping(value = "/ktGroupAdConfirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "KT그룹 마케팅 동의  설정 처리")
    })
    @ResponseBody
    public RestResponse<?> ktGroupAdConfirm(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);

        if (customerService.updateKTgroupAdConfirm(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
    *
    * @param CustomerAuthEmailSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "맞춤형 상품 및 혜택 안내 처리", notes = "맞춤형 상품 및 혜택 안내 동의  설정 처리")
   @RequestMapping(value = "/rmdPrdRcvConfirm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "맞춤형 상품 및 혜택 안내 동의  설정 처리")
   })
   @ResponseBody
   public RestResponse<?> rmdPrdRcvConfirm(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
       checkValidation(bindingResult);

       if (customerService.updateRmdPrdRcvConfirm(svo)) {
           return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
       }else {
           return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
       }
   }

   /**
   *
   * @param customerSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "이메일 인증 정보", notes = "이메일 인증 정보")
  @RequestMapping(value = "/getEmailAuthInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
      @ApiResponse(code = 200, message = "이메일 인증 정보")
  })
  @ResponseBody
  public RestResponse<CustomerRVO> getEmailAuthInfo(@RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{

      RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();
      CustomerRVO rvo = customerService.getEmailAuthInfo(svo);

      if (rvo != null) {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("");
          restResponse.setData(rvo);
      } else {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("");
      }

      return restResponse;
  }

  /**
  *
  * @param CustomerAuthEmailSVO
  * @param bindingResult
  * @return
  * @throws RestException
  */
  @ApiOperation(value = "이메일 인증처리된 사용자 아이디 바로 변경 처리", notes = "이메일 인증처리된 사용자 아이디 바로 변경 처리")
  @RequestMapping(value = "/emailAuthIdUpdate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "이메일 인증처리")
  })
  @ResponseBody
  public RestResponse<?> emailAuthIdUpdate(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);

	   if(svo.getChngTp().equalsIgnoreCase("default")) {
	       if (customerService.updateCustIDChange(svo) && customerService.updateCustEmailChange(svo)) {
	           return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	       }else {
	           return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	       }
	   }else {
	       if (customerService.updateCustEmailChange(svo)) {
	           return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	       }else {
	           return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	       }
	   }
  }

  /**
   * 휴면방지기간 변경
   * @author jhn
   * @since 2020. 11. 03
   * @param svo
   * @param request
   * @return
   * @throws RestException
   */

  @ApiOperation(value = "휴면방지기간 변경", notes = "휴면방지기간 변경")
  @RequestMapping(value = "/updateChangeDormandy", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "휴면방지기간 설정")
  })
  @ResponseBody
  public RestResponse<?> updateChangeDormandy(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);
	  if (customerService.updateChangeDormandy(customerSVO)) {
  		  return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	  }else {
		  return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	  }
  }

  /**
   * 개인통관고유부호 변경
   * @author jhn
   * @since 2020. 12
   * @param svo
   * @param request
   * @return
   * @throws RestException
   */

  @ApiOperation(value = "개인통관고유부호 변경", notes = "개인통관고유부호 변경")
  @RequestMapping(value = "/upadteChangeUniPassNum", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "개인통관고유부호 설정")
  })
  @ResponseBody
  public RestResponse<?> upadteChangeUniPassNum(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);
	  if (customerService.upadteChangeUniPassNum(customerSVO)) {
  		  return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	  }else {
		  return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	  }
  }

  /**
   * 개인통관고유부호 삭제 변경
   * @author jhn
   * @since 2020. 12
   * @param svo
   * @param request
   * @return
   * @throws RestException
   */

  @ApiOperation(value = "개인통관고유부호 삭제 변경", notes = "개인통관고유부호 삭제 변경")
  @RequestMapping(value = "/deleteChangeUniPassNum", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "개인통관고유부호 삭제 설정")
  })
  @ResponseBody
  public RestResponse<?> deleteChangeUniPassNum(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);
	  if (customerService.deleteChangeUniPassNum(customerSVO)) {
  		  return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	  }else {
		  return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
	  }
  }

  /**
   * 개인통관고유부호 유효성 체크
   * @author jhn
   * @since 2020. 12
   * @param svo
   * @param request
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "개인통관고유부호 유효성 체크", notes = "개인통관고유부호 유효성 체크를 한다.")
  @RequestMapping(value = "/uniPassNumCheck", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({@ApiResponse(code = 200, message = "개인통관고유부호 유효성 체크")  })
  @ResponseBody
  public RestResponse<?> uniPassNumCheck(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{
  	checkValidation(bindingResult);
  	RestResponse<?> restResponse = new RestResponse<String>();
  	CustomerRVO rvo = customerService.uniPassNumCheck(svo);
  	String result = rvo.getResultCode();
  	LOG.info("resultCode ============================> " + result);
  	if (rvo != null) {
  		if(result == "01") {
  			restResponse.setResultCode(rvo.getResultCode());
  	        //restResponse.setResultMessage(rvo.getResultMessage());
  	        restResponse.setResultMessage("개인통관고유부호가 유효합니다.");
  		}else if(result == "02") {
  			restResponse.setResultCode(rvo.getResultCode());
  	  		restResponse.setResultMessage("개인통관고유부호 유효하지 않습니다.");
  		}else {
  			restResponse.setResultCode(rvo.getResultCode());
  	  		restResponse.setResultMessage(rvo.getResultMessage());
  		}
  	}else {
  		restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
        //restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
  	}
  	return restResponse;
  }

  /**
   * TV 비밀번호 설정
   * @author jhn
   * @since 2021. 01
   * @param svo
   * @param request
   * @return
   * @throws RestException
   */

  @ApiOperation(value = "TV 비밀번호 설정", notes = "TV 비밀번호 설정")
  @RequestMapping(value = "/updateTvMobilePassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "TV 비밀번호 설정")
  })
  @ResponseBody
  public RestResponse<?> insertTvMobilePassword(@Valid @RequestBody CustomerSettopPasswordSVO customerSPSVO, BindingResult bindingResult) throws RestException{
	   checkValidation(bindingResult);
	   //RestResponse<?> restResponse = new RestResponse<String>();
	  if (customerService.updateTvMobilePassword(customerSPSVO)) {
  		  return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
	  }else {
		  return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "TV 비밀번호 설정 중 오류가 발생했습니다.");
	  }
  }

  /**
  *
  * @param CustomerTvSVO
  * @param bindingResult
  * @return
  * @throws RestException
  */
 @ApiOperation(value = "TV 회원 인증 조회", notes = "식별자 4개가 일치하는 고객을 찾습니다")
 @RequestMapping(value = "/searchCustomerTv", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
 @ApiResponses({
         @ApiResponse(code = 200, message = "고객 찾기")
 })
 @ResponseBody
 public RestResponse<List<CustomerRVO>> searchCustomerTv(@Valid @RequestBody CustomerTvSVO   customerTvSVO, BindingResult bindingResult) throws RestException{
     LOG.info("customerTvSVO: " + customerTvSVO);

     checkValidation(bindingResult);

     // 한글, 영어 이름이 둘다 없는 경우 예외처리
     customerService.chkCustNmValid(customerTvSVO.getCustNm(), customerTvSVO.getCustEngNm());

     List<CustomerRVO> rvo = customerService.searchCustomerTv(customerTvSVO);

     if (rvo == null || rvo.size() == 0) {
         return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
     } else {
         return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
     }
 }

 @ApiOperation(value = "TV 비밀번호 설정 유무", notes = "TV 비번 설정된 고객인지 카운트", response = Boolean.class)
 @RequestMapping(value = "/searchTvPwCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
 @ApiResponses({
     @ApiResponse(code = 200, message = "TV 비번 설정된 고객인지 카운트", response = Boolean.class)
 })
 @ResponseBody
 public RestResponse<Integer> searchTvPwCnt(@Valid @RequestBody CustomerTvSVO svo, BindingResult bindingResult) throws RestException{

     checkValidation(bindingResult);

     RestResponse<Integer>   restResponse    = new RestResponse<Integer>();
     int cnt         = customerService.searchTvPwCnt(svo);

     if(cnt > 0) {
         restResponse.setResultCode(HttpStatus.OK.toString());
         restResponse.setResultMessage("TV 비번 설정된 고객 입니다");
         restResponse.setData(cnt);
     }else{
         restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
         restResponse.setResultMessage("TV 비번 미 설정 고객 입니다");
     }

     return restResponse;
 }

 /**
 *
 * @param customerSVO
 * @param bindingResult
 * @return
 * @throws RestException
 */
@ApiOperation(value = " 회원 이용 불능 조건 조회", notes = "고객ID를 이용한 회원 이용 불능 조건을 조회합니다.")
@RequestMapping(value = "/searchInvldCustomer", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
@ApiResponses({
        @ApiResponse(code = 200, message = "회원정보 조회")
})
@ResponseBody
public RestResponse<CustomerRVO> searchInvldCustomer(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
    LOG.info("customerSVO: " + customerSVO);

    checkValidation(bindingResult);

    CustomerRVO customerRVO = customerService.searchInvldCustomer(customerSVO);
    RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

    if(customerRVO != null) {
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(customerRVO);
    }else{
        restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
        restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
    }

    return restResponse;
}

    /**
     *
     * @param customerSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "15세이상여부 조회", notes = "고객ID를 이용한 회원나이가 만 15세 이상인지 조회합니다.")
    @RequestMapping(value = "/chkAge15", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원정보 조회")
    })
    @ResponseBody
    public RestResponse<Boolean> chkAge15(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
        LOG.info("customerSVO: " + customerSVO);

        checkValidation(bindingResult);

        RestResponse<Boolean> restResponse = new RestResponse<Boolean>();

        if(customerService.chkAge15(customerSVO.getCstId())){
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("15세이상입니다.");
            restResponse.setData(true);

        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("15세미만입니다.");
            restResponse.setData(false);
        }

        return restResponse;
    }


	@ApiOperation(value = "OTT VOD 시청여부 조회", notes = "OTT VOD 시청여부 조회를 한다.")
	@RequestMapping(value = "/ottVodPlayYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
	        @ApiResponse(code = 200, message = "신규 회원 여부")
	})
	@ResponseBody
	public RestResponse<String> ottVodPlayYn(@Valid @RequestBody EventValidationSVO svo, BindingResult bindingResult) throws RestException{
		checkValidation(bindingResult);

		RestResponse<String> restResponse = new RestResponse<String>();
		boolean result = customerService.ottVodPlayYn(svo);

		if(result) {
			restResponse.setResultCode(HttpStatus.OK.toString());
	        restResponse.setResultMessage("정상적으로 처리되었습니다.");
		} else {
			restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
	        restResponse.setResultMessage("이벤트 참여 대상이 아닙니다.");
		}

		return restResponse;
	}

	 /**
    *
    * @param customerSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "고객 (최근/당월) 등급 조회", notes = "고객 (최근/당월) 등급 조회합니다.")
   @RequestMapping(value = "/searchCstLevel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "고객 (최근/당월) 등급 조회")
   })
   @ResponseBody
   public RestResponse<CustomerRVO> searchCstLevel(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
       LOG.info("customerSVO: " + customerSVO);

       checkValidation(bindingResult);

       CustomerRVO customerRVO = customerService.searchCstLevel(customerSVO);
       RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

       if(customerRVO != null) {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");
           restResponse.setData(customerRVO);
       }else{
           restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
           restResponse.setResultMessage("회원 등급정보가 존재하지 않습니다.");
       }

       return restResponse;
   }

   /**
   *
   * @param customerSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "고객 다음달 예상 등급 조회", notes = "고객 다음달 예상 등급 조회합니다.")
  @RequestMapping(value = "/searchFrcCstLevel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "고객 다음달 예상 등급 조회")
  })
  @ResponseBody
  public RestResponse<List<CustomerRVO>> searchFrcCstLevel(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
      LOG.info("customerSVO: " + customerSVO);

      checkValidation(bindingResult);

      List<CustomerRVO> customerRVO = customerService.searchFrcCstLevel(customerSVO);
      RestResponse<List<CustomerRVO>> restResponse  = new RestResponse<List<CustomerRVO>>();

      if(customerRVO != null) {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(customerRVO);
      }else{
          restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
          restResponse.setResultMessage("회원 예상 등급정보가 존재하지 않습니다.");
      }

      return restResponse;
  }

    /**
     *
     * @param cstId
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임직원여부조회", notes = "고객번호로 임직원 여부를 판별한다. ")
    @RequestMapping(value = "/checkEmployee", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "임직원입니다.")
    })
    @ResponseBody
    public RestResponse<Boolean> checkEmployee(@Valid @RequestBody String cstId, BindingResult bindingResult) throws RestException{
        LOG.info("cstId: " + cstId);

        checkValidation(bindingResult);

        boolean result = customerService.checkEmployee(cstId);
        RestResponse<Boolean> restResponse  = new RestResponse<>();

        if(result) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("임직원입니다.");
            restResponse.setData(result);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("임직원이 아닙니다.");
        }

        return restResponse;
    }

    @ApiOperation(value = "이메일 수신 거부 처리 ", notes = "이메일 수신 거부 처리")
    @RequestMapping(value = "/email/emailUnsubscribe", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "이메일 인증처리")
    })
    @ResponseBody
    public RestResponse<?> emailUnsubscribe(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
        checkValidation(bindingResult);
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        // 고객조회
        CustomerFindCstIdSVO findSvo = new CustomerFindCstIdSVO();
        findSvo.setCstId(svo.getCustId());
        CustomerRVO customerRVO = customerService.searchCustomerByCstId(findSvo);

        if(customerRVO != null) {
            // 이메일 수신 거부 처리
            if (customerService.updateEmailUnsubscribe(svo)) {
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
            } else {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResultMessage("처리되지 않았습니다.");
            }

        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원정보가 존재하지 않습니다.");
        }

        return restResponse;

    }

    /**
     * KT 그룹 제3자 정보 동의 등록 및 수정
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "KT 그룹 제3자 정보 동의 등록 및 수정", notes = "KT 그룹 제3자 정보 동의 등록 및 수정 한다", response = Boolean.class)
    @RequestMapping(value = "/mdyKtGrp3rdInfAg", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "KT 그룹 제3자 정보 동의 등록 및 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> mdyKtGrp3rdInfAg(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        if (customerService.mdyKtGrp3rdInfAg(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
     * 회원 CI 정보 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 CI 정보 조회", notes = "회원 CI 정보 조회 한다", response = Boolean.class)
    @RequestMapping(value = "/searchCi", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 CI 정보 조회", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> searchCi(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<String> restResponse = new RestResponse<String>();

        String ci = customerService.searchCi(svo);

        if(!isEmpty(ci)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("회원 CI 정보 조회");
            restResponse.setData(ci);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원 CI 정보 조회 실패");
            restResponse.setData("");
        }

        return restResponse;
    }

    /**
     * KT 그룹 제3자 정보 동의 상세 정보 조회
     * @param ipinCiNo
     * @return
     * @throws RestException
     */
      @ApiOperation(value = "KT 그룹 제3자 정보 동의 상세 정보 조회", notes = "KT 그룹 제3자 정보 동의 상세 정보 조회")
      @RequestMapping(value = "/searchKtGrp3rdInfAg", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
      @ApiResponses({
              @ApiResponse(code = 200, message = "KT 그룹 제3자 정보 동의 상세 정보 조회")
      })
      @ResponseBody
      public RestResponse<CustomerKtGrp3rdInfAgRVO> searchKtGrp3rdInfAg(@Valid @RequestBody String ipinCiNo, BindingResult bindingResult) throws RestException{

          checkValidation(bindingResult);
          CustomerKtGrp3rdInfAgRVO rvo = null;
          RestResponse<CustomerKtGrp3rdInfAgRVO> restResponse = new RestResponse<CustomerKtGrp3rdInfAgRVO>();

          rvo = customerService.searchKtGrp3rdInfAg(ipinCiNo);

          if(rvo != null) {
              restResponse.setResultCode(HttpStatus.OK.toString());
              restResponse.setResultMessage("정상적으로 처리되었습니다.");
              restResponse.setData(rvo);
          }else{
              restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
              restResponse.setResultMessage("KT 그룹 제3자 정보 동의가 없습니다.");
          }

          return restResponse;
      }

      /**
       * 6개월내 구매이력 조회
       * @param ipinCiNo
       * @return
       * @throws RestException
       */
      @RequestMapping(value = "/orderHistoryCheck", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
      @ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
      @ResponseBody
      public RestResponse<Boolean> orderHistory(@RequestBody CustomerWithProductSVO svo) throws RestException{
    	  RestResponse<Boolean> restResponse = new RestResponse<Boolean>();

    	  if(customerService.orderHistoryCheck(svo)) {
    		  restResponse.setResultCode(HttpStatus.OK.toString());
              restResponse.setResultMessage("주문내역 확인");
        	  restResponse.setData(true);
    	  } else {
    		  restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
              restResponse.setResultMessage("주문내역 al확인");
        	  restResponse.setData(false);
    	  }

    	  return restResponse;
      }

     /**
      *
      * @param customerSVO
      * @param bindingResult
      * @return
      * @throws RestException
      */
     @ApiOperation(value = "제휴사 등급 조회", notes = "제휴사 등급 조회합니다.")
     @RequestMapping(value = "/searchBzetCstLvl", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
             @ApiResponse(code = 200, message = "제휴사 등급 조회")
     })
     @ResponseBody
     public RestResponse<CustomerRVO> searchBzetCstLvl(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
         LOG.info("customerSVO: " + customerSVO);

         checkValidation(bindingResult);

         CustomerRVO customerRVO = customerService.searchBzetCstLvl(customerSVO);
         RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

         if(customerRVO != null) {
             restResponse.setResultCode(HttpStatus.OK.toString());
             restResponse.setResultMessage("정상적으로 처리되었습니다.");
             restResponse.setData(customerRVO);
         }else{
             restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
             restResponse.setResultMessage("제휴사 등급 정보가 존재하지 않습니다.");
         }

         return restResponse;
     }

     @ApiOperation(value = "제휴사 등급 등록", notes = "제휴사 등급 등록 합니다.", response = Boolean.class)
     @RequestMapping(value = "/insertBzetCstGdD", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
         @ApiResponse(code = 200, message = "비밀번호 재설정완료", response = Boolean.class)
     })
     @ResponseBody
     public RestResponse<?> insertBzetCstGdD(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{

         checkValidation(bindingResult);

         boolean result = customerService.insertBzetCstGdD(svo);
         RestResponse<Boolean> restResponse  = new RestResponse<>();

         if (result) {
             restResponse.setResultCode(HttpStatus.OK.toString());
             restResponse.setResultMessage("정상적으로 처리되었습니다.");
             restResponse.setData(result);
         }else {
             restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
             restResponse.setResultMessage("처리되지 않았습니다.");
         }
         return restResponse;
     }

     /**
     *
     * @param CustomerAuthEmailSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
     @ApiOperation(value = "이메일 인증 실패 업데이트", notes = "이메일 인증 실패 업데이트")
     @RequestMapping(value = "/updateUseEmailAuthFailCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
     @ApiResponses({
             @ApiResponse(code = 200, message = "이메일 인증 완료")
     })
     @ResponseBody
     public RestResponse<?> updateUseEmailAuthFailCnt(@Valid @RequestBody CustomerAuthEmailSVO svo, BindingResult bindingResult) throws RestException{
  	   checkValidation(bindingResult);

  	   if (customerService.updateUseEmailAuthFailCnt(svo)) {
  		   return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
  	   }else {
  		   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
  	   }
     }

     /**
     *
     * @param customerSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "티비허브 장애 대응 앱카드결제 노출여부 조회", notes = "티비허브 장애 대응 앱카드결제 노출여부 조회")
    @RequestMapping(value = "/searchAppCrdErrYN", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "티비허브 장애 대응 앱카드결제 노출여부 조회")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> searchAppCrdErrYN(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        CustomerRVO customerRVO = customerService.searchAppCrdErrYN(customerSVO);
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        if(customerRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 조회 되었습니다.");
            restResponse.setData(customerRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("앱카드 노출 여부 조회에 실패 하였습니다.");
        }

        return restResponse;
    }

    /**
     *
     * @return RestResponse<PromotionPasswordCmpnRVO>
     * @throws RestException
     */
    @ApiOperation(value = "비밀번호변경 프로모션 정보 조회", notes = "비밀번호변경 프로모션 정보를 조회합니다.")
    @RequestMapping(value = "/getPromotionPasswordCmpnInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "프로모션 정보 조회 완료")
    })
    @ResponseBody
    public RestResponse<PromotionPasswordCmpnRVO> getPromotionPasswordCmpnInfo() throws RestException {
        PromotionPasswordCmpnRVO rvo = customerService.getPromotionPasswordCmpnInfo();
        RestResponse<PromotionPasswordCmpnRVO> restResponse = new RestResponse<PromotionPasswordCmpnRVO>();

        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("프로모션 정보가 존재하지 않습니다.");
        }

        return restResponse;
    }    
    
    @ApiOperation(value = "생년월일 변경", notes = "생년월일을 변경 합니다.", response = Boolean.class)
    @RequestMapping(value = "/updateBirthDay", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "생년월일 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updateBirthDay(@Valid @RequestBody CustomerChangeBirthDaySVO customerCBSVO, BindingResult bindingResult) throws RestException{

        checkValidation(bindingResult);

        RestResponse<String> restResponse = new RestResponse<String>();
        
        // cstId로 회원 이름, 성별, 휴대폰 정보 조회
        CustomerFindCstIdSVO CustomerFCSVO = new CustomerFindCstIdSVO();
        CustomerFCSVO.setCstId(customerCBSVO.getCustId());
        CustomerRVO customerRVO = customerService.searchCustomerByCstId(CustomerFCSVO);
        
        if (CommonUtil.nvl(customerRVO).contentEquals("")) {
            throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
        }
        
        // 이름, 성별, 휴대폰, 변경 할 생년월일로 중복 회원 정보 조회
        CustomerFindSVO customerFindSVO = new CustomerFindSVO();
        customerFindSVO.setCustNm(customerRVO.getCustNm());
        customerFindSVO.setGnrTpCd(customerRVO.getGnrTpCd());
        customerFindSVO.setPhoneNo(customerRVO.getPhoneNo());
        customerFindSVO.setBirDate(customerCBSVO.getBirDate());
        List<CustomerFindRVO> customerFindRVOS = customerService.findCustomerId(customerFindSVO);        

        if (customerFindRVOS != null && customerFindRVOS.size() > 0) {
        	restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("이미 가입된 회원정보 입니다.");
        } else {
        	if (customerService.updateBirthDay(customerCBSVO)) {
                restResponse.setResultCode(HttpStatus.OK.toString());
                restResponse.setResultMessage("정상적으로 처리되었습니다.");
            }else {
                restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
                restResponse.setResultMessage("처리되지 않았습니다.");
            }
        }
        
        return restResponse;
    }
    
   /**
    *
    * @param customerSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "대표고객아이디로 고객아이디 조회", notes = "대표고객아이디로 고객아이디 조회합니다.")
   @RequestMapping(value = "/searchDLGCustomerList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "제휴사 등급 조회")
   })
   @ResponseBody
   public RestResponse<List<CustomerRVO>> searchDLGCustomerList(@Valid @RequestBody CustomerSVO customerSVO, BindingResult bindingResult) throws RestException{
       List<CustomerRVO> listCustomerRVO = customerService.searchDLGCustomerList(customerSVO);
       RestResponse<List<CustomerRVO>> restResponse = new RestResponse<List<CustomerRVO>>();

       if(listCustomerRVO != null && listCustomerRVO.size() > 0) {
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");
           restResponse.setData(listCustomerRVO);
       }else{
           restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
           restResponse.setResultMessage("제휴사 등급 정보가 존재하지 않습니다.");
       }

       return restResponse;
   }
   
   @ApiOperation(value = "WebMmrId 변경", notes = "WebMmrId 변경합니다.", response = Boolean.class)
   @RequestMapping(value = "/changeWebMmrId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "WebMmrId 변경 완료", response = Boolean.class)
   })
   @ResponseBody
   public RestResponse<?> changeWebMmrId(@Valid @RequestBody CustomerChangeWebMmrIdSVO customerWMISVO, BindingResult bindingResult) throws RestException{

       checkValidation(bindingResult);

       if (customerService.changeWebMmrId(customerWMISVO)) {

           RestResponse<Boolean> restResponse = new RestResponse<Boolean>();
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");

           return restResponse;
       }else {
           return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "처리되지 않았습니다.");
       }
   }
   
   /**
    * 메시지발송 API
    * @param smsSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "메시지발송", notes = "고객에게 메시지를 발송합니다.")
   @RequestMapping(value = "/sendJoinSms", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "메시지발송")
   })
   @ResponseBody
   public RestResponse<?> sendJoinSms(@RequestBody SMSSendSVO<CustomerRVO> smsSVO, BindingResult bindingResult) throws RestException{
       checkValidation(bindingResult);
       
       RestResponse<Boolean> restResponse = new RestResponse<Boolean>(HttpStatus.OK, messageSource);
       SMSSendRVO smsRVO = messageService.sendSms(smsSVO);
       
       restResponse.setResultCode(HttpStatus.OK.toString());
       restResponse.setResultMessage("정상적으로 처리되었습니다.");
       
       return restResponse;
   }
   
   @ApiOperation(value = "주문거절고객 체크 ", notes = "주문거절고객 체크", response = Boolean.class)
   @RequestMapping(value = "/orderLimitCustomerChk", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "주문거절고객" , response = Boolean.class)
   })
   @ResponseBody
   public RestResponse<?> orderLimitCustomerChk(@RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{

       checkValidation(bindingResult);
       
       RestResponse<Boolean> restResponse = new RestResponse<Boolean>(HttpStatus.OK, messageSource);
       
       if(customerService.checkOrderLimitCustomer(svo)) {
    	   return new RestResponse<>(HttpStatus.OK.toString(), "주문 거절 고객입니다.");
       } else {
    	   return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "일반 고객 입니다.");
       }
   }

    @ApiOperation(value = "개인정보 업데이트 ", notes = "4대정보 누락된 회원 개인정보 업데이트", response = Boolean.class)
    @RequestMapping(value = "/updatePersonalInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "개인정보 업데이트" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updatePersonalInfo(@RequestBody CustomerSVO svo) throws RestException{
        RestResponse<Boolean> restResponse = new RestResponse<Boolean>(HttpStatus.OK, messageSource);

        customerService.updatePersonalInfo(svo);

        return restResponse;
    }

    @ApiOperation(value = "최근 3개월 주문실적 조회 ", notes = "최근 3개월 주문실적 내역을 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/orders/recent-performance", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "최근 3개월 주문실적 조회" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<CustomerOrdRcntRcrdRVO> getRecentOrderPerformance(@RequestParam(value="cstId", required=true) String cstId) throws RestException {
        if(isEmpty(cstId)) throw new RestException("회원ID는 필수 값입니다.");

        RestResponse<CustomerOrdRcntRcrdRVO> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 조회되었습니다.");

        try {
            List<CustomerOrdRcntRcrdRVO> rvo = customerService.getRecentOrderPerformance(cstId);

            res.setDataList(rvo);
        } catch(Exception e) {
            LOG.error("getRecentOrderPerformance ERROR ::: ", e.getMessage());
            throw new RestException("최근 3개월 주문실적 조회 중 오류가 발생했습니다 :::" + e.getMessage());
        }

        return res;
    }

    @ApiOperation(value = "회원 APP 로그인 디바이스 UUID 인증 정보 상태 반환", notes = "로그인 사용자가 접속한 디바이스가 APP UUID를 서버 APP 인증 이력과 비교합니다.", response = Boolean.class)
    @RequestMapping(value = "/app/login/check/uuid", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "APP 로그인 디바이스 UUID 검증" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Boolean> checkRequireAuthByAppUUID(@Valid @RequestBody AppUUIDAuthSVO svo, BindingResult bindingResult) throws RestException {
       checkValidation(bindingResult);
        RestResponse<Boolean> res = new RestResponse<>();
       try {
           Boolean rvo = customerService.checkRequireAuthByAppUUID(svo);
           if (rvo) {
               res.setResultCode(HttpStatus.OK.toString());
               res.setResultMessage("UUID 검증 결과 추가 인증이 필요하지 않습니다.");
           } else {
               res.setResultCode(HttpStatus.UNAUTHORIZED.toString());
               res.setResultMessage("UUID 검증 결과 추가 인증이 필요합니다.");
           }
           res.setData(rvo);
       } catch(Exception e) {
           res.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
           res.setResultMessage("UUID 검증 중 오류가 발생하였습니다.");
       }
       return res;
    }

    @ApiOperation(value = "추가 인증이 완료된 새로운 디바이스 로그인의 APP 인증 정보 저장", notes = "추가 인증이 완료된 새로운 디바이스 로그인의 APP 인증 정보를 서버에 저장합니다.", response = RestResponse.class)
    @RequestMapping(value = "/app/login/set/uuid", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "추가 인증 완료 APP 로그인 디바이스 UUID 저장" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<Void> insertAppUUIDAuthInfo(@Valid @RequestBody AppUUIDAuthSVO svo, BindingResult bindingResult) throws RestException {
       checkValidation(bindingResult);
       RestResponse<Void> restResponse = new RestResponse<>();
       try {
           int result = customerService.insertNewAppUUIDAuth(svo);
           if (result > 0) {
               restResponse.setResultCode(HttpStatus.OK.toString());
               restResponse.setResultMessage("추가 인증 완료 APP 인증 이력 정보 저장 성공");
           } else {
               restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
               restResponse.setResultMessage("추가 인증 완료 APP 로그인 디바이스 UUID 저장 중 오류가 발생했습니다");
           }
           return restResponse;
       } catch (Exception e) {
           throw new RestException("추가 인증 완료 APP 로그인 디바이스 UUID 저장 중 오류가 발생했습니다 :::" + e.getMessage());
       }
    }

    @ApiOperation(value = "암호화", notes = "암호화.", response = RestResponse.class)
    @RequestMapping(value = "/encrypt", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "추가 인증 완료 APP 로그인 디바이스 UUID 저장" , response = Boolean.class)
    })
    @ResponseBody
    public String encrypt(@RequestParam(value="plainText", required=true) String plainText) throws RestException {
        return aes256Cipher.encrypt(plainText);
    }

    @ApiOperation(value = "기프티쇼 이용약관 동의 대상 조회", notes = "기프티쇼 이용약관 동의 대상을 조회한다.", response = Boolean.class)
    @RequestMapping(value = "/giftiShowTermsTarget", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 이용약관 동의 대상 조회" , response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> giftiShowTermsTarget(@RequestParam(value="cstId", required=true) String cstId) throws RestException {
        if(isEmpty(cstId)) throw new RestException("회원ID는 필수 값입니다.");

        RestResponse<String> res = new RestResponse<>();
        res.setResultCode(HttpStatus.OK.toString());
        res.setResultMessage("정상적으로 조회되었습니다.");

        try {
            String dlgCstId = customerService.giftiShowTermsTarget(cstId);

            if(!StringUtils.isEmpty(dlgCstId)){
                res.setResultCode(HttpStatus.OK.toString());
                res.setResultMessage("약관동의 대상자 입니다.");
                res.setData(dlgCstId);
            }else{
                res.setResultCode(HttpStatus.OK.toString());
                res.setResultMessage("약관동의 대상자가 아님니다.");
                res.setData("");
            }
        } catch(Exception e) {
            LOG.error("giftiShowTermsTarget ERROR ::: ", e.getMessage());

            res.setResultCode(HttpStatus.BAD_REQUEST.toString());
            res.setResultMessage("기프티쇼 이용약관 동의 대상 조회 중 오류가 발생했습니다.");
            res.setData("");
//            throw new RestException("기프티쇼 이용약관 동의 대상 조회 중 오류가 발생했습니다 :::" + e.getMessage());
        }

        return res;
    }

    @ApiOperation(value = "기프티쇼 이용약관 동의", notes = "기프티쇼 이용약관 동의를 저장한다..", response = Boolean.class)
    @RequestMapping(value = "/giftiShowTermsAgree", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 이용약관 동의", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> giftiShowTermsAgree(@RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException{
        if(isEmpty(svo.getCstId())) throw new RestException("회원ID는 필수 값입니다.");

        if (customerService.giftiShowTermsAgree(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
}

