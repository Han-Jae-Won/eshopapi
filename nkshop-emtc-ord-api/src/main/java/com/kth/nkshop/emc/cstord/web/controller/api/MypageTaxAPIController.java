package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.validation.Valid;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.MypageTaxService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;

@RestController("CstMypageTaxAPIController")
@RequestMapping(value = "/web/api/mypage/tax")
@Api(value = "/web/api/mypage/tax", description = "사업자 정보 API")
public class MypageTaxAPIController extends DefaultAPIController {
	
	/* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageTaxService mypageTaxService;
    
    @Autowired
    private CustomerService customerService;
    
    /**
     * 사업자 번호로 정보 조회
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "사업자 번호로 정보 조회", notes = "사업자 번호로 사업자 등록 정보를 조회합니다.", response = BusinessInfoRVO.class)
    @RequestMapping(value = "/auth/getBusinessInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "사업자 번호로 사업자 정보 조회", response = BusinessInfoRVO.class)
    })
    @ResponseBody
    public BusinessInfoRVO getBusinessNum(@Valid @RequestBody BusinessInfoSVO svo) throws RestException {
    	if ("TAX".equals(svo.getViewType())) {
    		// 세금계산서 신청시 사업자 정보 조회인경우 고객정보까지 같이 리턴
        	BusinessInfoRVO rvo = mypageTaxService.getBusinessInfo(svo);
        	
        	if (rvo != null) {
        		CustomerRVO customerRVO = customerService.searchCustomerByCstId(SessionUtil.getCstId());
        		
        		rvo.setCustId(customerRVO.getCustId());
        		rvo.setCustNm(customerRVO.getCustNm());
        		rvo.setPhoneNo(customerRVO.getPhoneNo());
        		rvo.setCustEmail(customerRVO.getCustEmail());
        	}
            
        	return rvo;
    	} else {
    		return mypageTaxService.getBusinessInfo(svo);
    	}
    }

    /**
     * 사업자 정보 등록 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "사업자 정보 등록", notes = "사업자 정보를 등록합니다",  response = boolean.class)
    @RequestMapping(value = "/insertBusinessInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "사업자 정보 등록", response = boolean.class)
    })
    @ResponseBody
    public boolean insertBusinessInfo(@Valid @RequestBody BusinessInfoSVO svo) throws RestException {
    	return mypageTaxService.insertBusinessInfo(svo);
    }

    /**
     * 사업자 정보 수정 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "사업자 정보 수정", notes = "사업자 정보를 수정합니다", response = boolean.class)
    @RequestMapping(value = "/updateBusinessInfo")
    @ApiResponses({
            @ApiResponse(code = 200, message = "사업자 정보 수정", response = boolean.class)
    })
    @ResponseBody
    public boolean updateBusinessInfo(@Valid @RequestBody BusinessInfoSVO svo) throws RestException {
    	return mypageTaxService.updateBusinessInfo(svo);
    }

    /**
     * 세금계산서 신청 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "세금계산서 신청", notes = "세금계산서를 신청합니다", response = boolean.class)
    @RequestMapping(value = "/insertTax")
    @ApiResponses({
            @ApiResponse(code = 200, message = "세금계산서 신청", response = boolean.class)
    })
    @ResponseBody
    public boolean insertTax(@Valid @RequestBody TaxSVO svo) throws RestException {
    	return mypageTaxService.insertTax(svo);
    }
    
}
