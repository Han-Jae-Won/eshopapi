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

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.impl.AddressServiceImpl;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrAddRVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.OrderDeliveryAddressModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
@RestController("OrdAddressAPIController")
@RequestMapping(value = "/web/api/address")
@Api(value = "/web/api/address", description = "고객")
@ApiResponses({
        @ApiResponse(code = 500, message = "서버 에러", response = ErrorResponse.class)
})
public class AddressAPIController extends DefaultAPIController {
	  /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(CustomerAPIController.class);

    @Autowired
    private AddressServiceImpl addressService;
    
    @Autowired
    private CustomerService customerService;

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
    @MaskResponse
    public CustomerDeliveryAddressDetailRVO deliveryAddressDetail(@RequestBody CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(customerDeliveryAddressDetailSVO);
        }else {
        	OrderUtil.setMcLoginInfo(customerDeliveryAddressDetailSVO);
        }
        return addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO);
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
    public RestResponse<PagingVO<CustomerDeliveryAddressDetailRVO>> deliveryAddresstList(@RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(customerDeliveryAddressSVO);
        }else {
        	OrderUtil.setMcLoginInfo(customerDeliveryAddressSVO);
        }
        return addressService.findDeliveryAddresstList(customerDeliveryAddressSVO);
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
    public boolean deliveryAddresstDetailAdd(@RequestBody CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		customerDeliveryAddressDetailAddSVO.setMdaType(DeviceUtil.getDevice(request));
    		OrderUtil.setEcLoginInfo(customerDeliveryAddressDetailAddSVO);
        }else {
        	customerDeliveryAddressDetailAddSVO.setMdaType(DeviceUtil.getDevice(request));
        	OrderUtil.setMcLoginInfo(customerDeliveryAddressDetailAddSVO);
        }
        return addressService.addDeliveryAddresstDetail(customerDeliveryAddressDetailAddSVO);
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
    public Boolean deliveryAddresstDetailModify(@RequestBody CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO, HttpServletRequest request) throws Exception {
    	boolean result = false;
        // 고객정보조회
        if(!StringUtils.isEmpty(SessionUtil.getCstId())) {
        	CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerDeliveryAddressDetailModifySVO.getCstId());
            if(null!=cstInfo) {
            	LOG.info("배송지 리스트 cstId1 확인:"+ customerDeliveryAddressDetailModifySVO.getCstId());
            	LOG.info("배송지 리스트 cstId2 확인:"+ cstInfo.getCustId());
            	if(!customerDeliveryAddressDetailModifySVO.getCstId().equals(cstInfo.getCustId())) {
            		result = false;
            	}else {
                    try {
                    	if ("EC".equals(DeviceUtil.getDevice(request))) {
                    		customerDeliveryAddressDetailModifySVO.setMdaType(DeviceUtil.getDevice(request));
                    		OrderUtil.setEcLoginInfo(customerDeliveryAddressDetailModifySVO);
                        }else {
                        	customerDeliveryAddressDetailModifySVO.setMdaType(DeviceUtil.getDevice(request));
                        	OrderUtil.setMcLoginInfo(customerDeliveryAddressDetailModifySVO);
                        }
                    	result = addressService.modifyDeliveryAddresstDetail(customerDeliveryAddressDetailModifySVO);                        
                    } catch (Exception e) {
                    	result = false;
                    }            		
            	}
			}else {
				result = false;	
			}
        }else {
        	result = false;
        }
		return result;    	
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
    public Boolean orderDeliveryAddresstModify(@RequestBody OrderDeliveryAddressModifySVO orderDeliveryAddressModifySVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(orderDeliveryAddressModifySVO);
        }else {
        	OrderUtil.setMcLoginInfo(orderDeliveryAddressModifySVO);
        }
        return addressService.modifyOrderDeliveryAddress(orderDeliveryAddressModifySVO);
    }

    /**
     * @param customerDeliveryAddressDetailRemoveSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 배송지 삭제", notes = "회원 배송지를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/deliveryAddresstDetailRemove", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 배송지 삭제 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean deliveryAddresstDetailRemove(@RequestBody CustomerDeliveryAddressDetailRemoveSVO customerDeliveryAddressDetailRemoveSVO, HttpServletRequest request) throws RestException {
    	// KSHOPSR-7676 [보안성검토] 다른 사용자 1:1 문의 내역 수정이 가능한 취약점 개선
    	String cstDlvAddrId = customerDeliveryAddressDetailRemoveSVO.getCstDlvAddrId();
    	List<String> dlvAAddrIds = customerDeliveryAddressDetailRemoveSVO.getDlvAddrIds();
    	
    	if(StringUtil.isNotEmpty(cstDlvAddrId)) {
    		CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO = new CustomerDeliveryAddressDetailSVO();
    		customerDeliveryAddressDetailSVO.setCstDlvAddrId(customerDeliveryAddressDetailRemoveSVO.getCstDlvAddrId());
    		customerDeliveryAddressDetailSVO.setCstId(SessionUtil.getCstId());
    		
    		CustomerDeliveryAddressDetailRVO rvo = addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO);
    		if(rvo == null || StringUtil.isEmpty(rvo.getCstDlvAddrId())) {
    			return false;
    		}
    	} else if(dlvAAddrIds != null && dlvAAddrIds.size() > 0) {
    		for(String addrId : dlvAAddrIds) {
    			CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO = new CustomerDeliveryAddressDetailSVO();
        		customerDeliveryAddressDetailSVO.setCstDlvAddrId(addrId);
        		customerDeliveryAddressDetailSVO.setCstId(SessionUtil.getCstId());
        		
        		CustomerDeliveryAddressDetailRVO rvo = addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO);
        		if(rvo == null || StringUtil.isEmpty(rvo.getCstDlvAddrId())) {
        			return false;
        		}
    		}
    	}
        
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		customerDeliveryAddressDetailRemoveSVO.setMdaType(DeviceUtil.getDevice(request));
    		OrderUtil.setEcLoginInfo(customerDeliveryAddressDetailRemoveSVO);
        }else {
        	customerDeliveryAddressDetailRemoveSVO.setMdaType(DeviceUtil.getDevice(request));
        	OrderUtil.setMcLoginInfo(customerDeliveryAddressDetailRemoveSVO);
        }
        return addressService.removeDeliveryAddresstDetail(customerDeliveryAddressDetailRemoveSVO);
    }
    
    /**
     * @param customerDeliveryAddressDetailRemoveSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주소검색", notes = "주소를 검색합니다.")
    @RequestMapping(value = "/searchAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주소검색")
    })
    @ResponseBody
    public SearchAddrRVO searchAddress(@RequestBody SearchAddrSVO searchAddrSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(searchAddrSVO);
        }else {
        	OrderUtil.setMcLoginInfo(searchAddrSVO);
        }
        return addressService.getSearchAddress(searchAddrSVO);
    }
    
    /**
     * @param customerDeliveryAddressDetailAddSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송 메시지 등록", notes = "배송 메시지를 등록합니다.", response = DlvMsgHsrAddRVO.class)
    @RequestMapping(value = "/dlvMsgHsrAdd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송 메시지 등록 여부", response = DlvMsgHsrAddRVO.class)
    })
    @ResponseBody
    public boolean deliveryAddresstDetailAdd(@RequestBody DlvMsgHsrAddSVO dlvMsgHsrAddSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(dlvMsgHsrAddSVO);
        } else {
        	OrderUtil.setMcLoginInfo(dlvMsgHsrAddSVO);
        }
        return addressService.addDlvMsgHsr(dlvMsgHsrAddSVO);
    }
    
    
    /**
     * @param customerDeliveryAddressDetailSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "회원 주문 기본 배송지 조회", notes = "회원 주문 기본 배송지 조회 합니다.", response = CustomerDeliveryAddressDetailRVO.class)
    @RequestMapping(value = "/findBasicDeliveryAddressDetail", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "회원 주문 기본 배송지 조회", response = CustomerDeliveryAddressDetailRVO.class)
    })
    @ResponseBody
    public CustomerDeliveryAddressDetailRVO deliveryDefaultAddressDetail() throws RestException {
    	CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO(); 
    	customerDeliveryAddressSVO.setCstId(SessionUtil.getCstId());
    	return addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO);
    }
    
    /**
     * @param customerDeliveryAddressDetailAddSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송 메시지 변경", notes = "배송 메시지를 등록합니다.", response = DlvMsgHsrAddRVO.class)
    @RequestMapping(value = "/updateOrderDlvMsg", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송 메시지 등록 여부", response = DlvMsgHsrAddRVO.class)
    })
    @ResponseBody
    public boolean updateOrderDlvMsg(@RequestBody DlvMsgHsrAddSVO dlvMsgHsrAddSVO, HttpServletRequest request) throws RestException {
    	if ("EC".equals(DeviceUtil.getDevice(request))) {
    		OrderUtil.setEcLoginInfo(dlvMsgHsrAddSVO);
        } else {
        	OrderUtil.setMcLoginInfo(dlvMsgHsrAddSVO);
        }
        return addressService.updateOrderDlvMsg(dlvMsgHsrAddSVO);
    }

}
