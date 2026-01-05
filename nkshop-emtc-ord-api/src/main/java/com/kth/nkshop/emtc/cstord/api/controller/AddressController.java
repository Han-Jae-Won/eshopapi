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
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.impl.AddressServiceImpl;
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
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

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
 * 2018.12.17    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.17
 */
@RestController
@RequestMapping(value = "/api/address")
@Api(value = "/api/address", description = "회원 배송지")
public class AddressController extends DefaultAPIController {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private AddressServiceImpl addressService;

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(AddressServiceImpl.class);

    /**
     * @param customerDeliveryAddressDetailSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 주문 배송지 조회", notes = "회원 주문 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/deliveryAddressDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 주문 배송지 조회", response = CustomerDeliveryAddressDetailRVO.class)
    })
    @ResponseBody
    public RestResponse<CustomerDeliveryAddressDetailRVO> deliveryAddressDetail(@Valid @RequestBody CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        CustomerDeliveryAddressDetailRVO rvo = addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }


    /**
     * @param customerDeliveryAddressSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 기본 주문 배송지 조회", notes = "회원 기본 주문 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/basicDeliveryAddressDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 기본 주문 배송지 조회", response = CustomerDeliveryAddressDetailRVO.class)
    })
    @ResponseBody
    public RestResponse<CustomerDeliveryAddressDetailRVO> basicDeliveryAddressDetail(@Valid @RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        CustomerDeliveryAddressDetailRVO rvo = addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }

    /**
     * @param customerDeliveryAddressSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 조회", notes = "회원 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO[].class)
    @RequestMapping(value = "/userDeliveryAddressList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 조회", response = CustomerDeliveryAddressDetailRVO[].class)
    })
    @ResponseBody
    public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> userDeliveryAddressList(@Valid @RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        PagingVO<CustomerDeliveryAddressDetailRVO> pagingVO = addressService.findUserDeliveryAddressList(customerDeliveryAddressSVO);
        RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = new RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>();
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원 배송지 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }


    /**
     * @param customerDeliveryAddressSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 조회", notes = "회원 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO[].class)
    @RequestMapping(value = "/deliveryAddresstList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 조회", response = CustomerDeliveryAddressDetailRVO[].class)
    })
    @ResponseBody
    public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> deliveryAddresstList(@Valid @RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        PagingVO<CustomerDeliveryAddressDetailRVO> pagingVO = addressService.findDeliveryAddresstList(customerDeliveryAddressSVO);
        RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = new RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>();
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원 배송지 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }

    /**
     * @param customerDeliveryAddressDetailAddSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 등록", notes = "회원 배송지를 등록합니다.", response = CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/deliveryAddresstDetailAdd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 등록 여부", response = CustomerDeliveryAddressDetailRVO.class)
    })
    @ResponseBody
    public RestResponse<?> deliveryAddresstDetailAdd(@Valid @RequestBody CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        /*if ("Y".contentEquals(customerDeliveryAddressDetailAddSVO.getBscAddrYn())) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "기본 배송지는 회원 배송지 수정을 통해서만 등록 가능합니다.");
        }*/
        
        if (addressService.addDeliveryAddresstDetail(customerDeliveryAddressDetailAddSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
     * @param customerDeliveryAddressDetailModifySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 수정", notes = "회원 배송지를 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/deliveryAddresstDetailModify", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 수정 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> deliveryAddresstDetailModify(@Valid @RequestBody CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (addressService.modifyDeliveryAddresstDetail(customerDeliveryAddressDetailModifySVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
     * @param orderDeliveryAddressModifySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 주문 배송지 수정", notes = "회원 주문 배송지를 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/orderDeliveryAddresstModify", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 주문 배송지 수정 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> orderDeliveryAddresstModify(@Valid @RequestBody OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (addressService.modifyOrderDeliveryAddress(orderDeliveryAddressModifySVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    /**
     * @param svo
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 삭제", notes = "회원 배송지를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/deliveryAddresstDetailRemove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 삭제 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> deliveryAddresstDetailRemove(@Valid @RequestBody CustomerDeliveryAddressDetailRemoveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if (StringUtil.isEmpty(svo.getCstDlvAddrId()) && svo.getDlvAddrIds().isEmpty()) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "cstDlvAddrId 또는 dlvAddrIds에 값이 있어야합니다.");
        }
        
        if (addressService.removeDeliveryAddresstDetail(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
    
    /**
     * 
     * @param searchAddrSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주소검색", notes = "주소를 검색합니다.")
    @RequestMapping(value = "/searchAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주소검색")
    })
    @ResponseBody
    public RestResponse<SearchAddrRVO> searchAddress(@Valid @RequestBody SearchAddrSVO searchAddrSVO, BindingResult bindingResult) throws RestException {  
        checkValidation(bindingResult);
        return new RestResponse<SearchAddrRVO>(addressService.getSearchAddress(searchAddrSVO), HttpStatus.OK, messageSource);
    }
    
    /**
     * 
     * @param allianceSearchAddrSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "제휴사 주문 배송지 조회", notes = "제휴사 주문 배송지 조회 합니다.", response = AllianceSearchAddrRVO.class)
    @RequestMapping(value = "/getAllianceDlvInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "제휴사 주문 배송지 조회", response = AllianceSearchAddrRVO.class)
    })
    @ResponseBody
    public RestResponse<AllianceSearchAddrRVO> getAllianceDlvInfo(@Valid @RequestBody AllianceSearchAddrSVO allianceSearchAddrSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        AllianceSearchAddrRVO rvo = addressService.getAllianceDlvInfo(allianceSearchAddrSVO);
        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }
    }
    
    /**
     * 
     * @param orderNo
     * @param allianceModifyAddrSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "제휴사 주문 배송지 변경", notes = "제휴사 주문 배송지를 변경합니다.", response = AllianceModifyAddrRVO.class)
    @RequestMapping(value = "/modifyAllianceDlvInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "제휴사 주문 배송지 변경", response = AllianceModifyAddrRVO.class)
    })
    @ResponseBody
    public RestResponse<AllianceModifyAddrRVO> modifyAllianceDlvInfo(@RequestParam(value = "orderNo", required = false) String orderNo, @Valid @RequestBody AllianceModifyAddrSVO allianceModifyAddrSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        AllianceModifyAddrRVO rvo = new AllianceModifyAddrRVO();
        if (CommonUtil.nvl(orderNo).contentEquals("")) {
            rvo.setResult("fail");
            rvo.setCode("204");
            rvo.setMessage("배송지 변경에 필요한 주문번호가 없습니다.");
            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }else{
            if (CommonUtil.nvl(allianceModifyAddrSVO).contentEquals("")) {
                rvo.setResult("fail");
                rvo.setCode("204");
                rvo.setMessage("배송지 변경에 필요한 주소정보가 없습니다.");
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }else{
                rvo = addressService.modifyAllianceDlvInfo(orderNo, allianceModifyAddrSVO);
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }
            
        }
        
    }
    
    /**
     * @param dlvMsgHsrAddSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송메시지 등록", notes = "배송메시지를 등록합니다.", response = DlvMsgHsrAddRVO.class)
    @RequestMapping(value = "/dlvMsgHsrAdd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송메시지 등록 여부", response = DlvMsgHsrAddRVO.class)
    })
    @ResponseBody
    public RestResponse<?> dlvMsgHsrAdd(@Valid @RequestBody DlvMsgHsrAddSVO dlvMsgHsrAddSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if (addressService.addDlvMsgHsr(dlvMsgHsrAddSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    /**
    *
    * @param dlvMsgHsrSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "배송메시지 조회", notes = "배송메시지를 조회합니다.")
   @RequestMapping(value = "/getDlvMsgHsr", method = RequestMethod.POST)
   @ApiResponses({
           @ApiResponse(code = 200, message = "배송메시지 조회")
   })
   @ResponseBody
   public RestResponse<PagingVO<DlvMsgHsrRVO>> searchDlvMsgHsr(@Valid @RequestBody DlvMsgHsrSVO dlvMsgHsrSVO, BindingResult bindingResult) throws RestException{

	   PagingVO<DlvMsgHsrRVO> dlvMsgHsrRVO = addressService.searchDlvMsgHsr(dlvMsgHsrSVO);
       RestResponse<PagingVO<DlvMsgHsrRVO>> restResponse = new RestResponse<PagingVO<DlvMsgHsrRVO>>();
       
       if(dlvMsgHsrRVO != null && dlvMsgHsrRVO.getList() != null && dlvMsgHsrRVO.getList().size() > 0) {    	   
           restResponse.setResultCode(HttpStatus.OK.toString());
           restResponse.setResultMessage("정상적으로 처리되었습니다.");
           restResponse.setData(dlvMsgHsrRVO);
       } 

       return restResponse;
   }
   
   /**
   *
   * @param dlvMsgHsrSVO
   * @param bindingResult
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "배송메시지 목록 조회", notes = "배송메시지 목록을 조회합니다.")
  @RequestMapping(value = "/getDlvMsgHsrList", method = RequestMethod.POST)
  @ApiResponses({
          @ApiResponse(code = 200, message = "배송메시지 조회")
  })
  @ResponseBody
  public RestResponse<PagingVO<DlvMsgHsrRVO>> searchDlvMsgHsrList(@Valid @RequestBody DlvMsgHsrSVO dlvMsgHsrSVO, BindingResult bindingResult) throws RestException{

	   PagingVO<DlvMsgHsrRVO> dlvMsgHsrRVO = addressService.searchDlvMsgHsrList(dlvMsgHsrSVO);
      RestResponse<PagingVO<DlvMsgHsrRVO>> restResponse = new RestResponse<PagingVO<DlvMsgHsrRVO>>();
      
      if(dlvMsgHsrRVO != null && dlvMsgHsrRVO.getList() != null && dlvMsgHsrRVO.getList().size() > 0) {    	   
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(dlvMsgHsrRVO);
      } 

      return restResponse;
  }
  
  /**
   * @param customerDeliveryAddressSVO
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "회원 배송지 조회", notes = "회원 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO[].class)
  @RequestMapping(value = "/latelyAddresstList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "회원 배송지 조회", response = CustomerDeliveryAddressDetailRVO[].class)
  })
  @ResponseBody
  public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> latelyAddresstList(@Valid @RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, BindingResult bindingResult) throws RestException {
      checkValidation(bindingResult);
      
      PagingVO<CustomerDeliveryAddressDetailRVO> pagingVO = addressService.findLatelyAddresstList(customerDeliveryAddressSVO);
      RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> restResponse = new RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>>();
      if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
          restResponse.setResultCode(HttpStatus.OK.toString());
          restResponse.setResultMessage("정상적으로 처리되었습니다.");
          restResponse.setData(pagingVO);
      } else {
          restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
          restResponse.setResultMessage("회원 배송지 목록이 존재하지 않습니다.");
      }
      return restResponse;
  }
  
  @ApiOperation(value = "주문 배송메시지 변경", notes = "주문 배송메시지 변경", response = DlvMsgHsrAddRVO.class)
  @RequestMapping(value = "/updateOrderDlvMsg", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "배송메시지 등록 여부", response = DlvMsgHsrAddRVO.class)
  })
  @ResponseBody
  public RestResponse<?> updateOrderDlvMsg(@Valid @RequestBody DlvMsgHsrAddSVO dlvMsgHsrAddSVO, BindingResult bindingResult) throws RestException {
      checkValidation(bindingResult);
      
      if (addressService.updateOrderDlvMsg(dlvMsgHsrAddSVO)) {
          return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
      }else {
          return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
      }
  }
  
  
  /**
   * @param customerDeliveryAddressSVO
   * @return
   * @throws RestException
   */
  @ApiOperation(value = "주문 배송지 추가 조회", notes = "주문 배송지 추가 조회 합니다.", response = CustomerDeliveryAddressDetailRVO.class)
  @RequestMapping(value = "/getMyDeliveryAddInsWithCustInfoTelNo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  @ApiResponses({
          @ApiResponse(code = 200, message = "주문 배송지 추가 조회", response = CustomerDeliveryAddressDetailRVO.class)
  })
  @ResponseBody
  public RestResponse<CustomerDeliveryAddressDetailRVO> getMyDeliveryAddInsWithCustInfoTelNo(@Valid @RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, BindingResult bindingResult) throws RestException {
      checkValidation(bindingResult);
      CustomerDeliveryAddressDetailRVO rvo = addressService.getMyDeliveryAddInsWithCustInfoTelNo(customerDeliveryAddressSVO);
      if (rvo == null) {
          return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
      } else {
          return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
      }
  }
  
}
