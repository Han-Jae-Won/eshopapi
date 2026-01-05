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

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.print.attribute.standard.Media;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;

import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.service.MypageService;
import com.kth.nkshop.emtc.cstord.api.service.impl.CustomerServiceImpl;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.changeDelivery.ChangeDeliveryInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponDownListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerNameChangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostCityListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author theonesangdy
 * @since 2019. 01. 31.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 01. 31.    theonesangdy        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/mypage")
@Api(value = "/api/mypage", description = "마이페이지")
public class MypageController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(MessageController.class);
    
    @Autowired
    private MypageService mypageService;
    
    @Autowired
    private CustomerServiceImpl customerService;
    
	@Autowired
	private MessageSource messageSource;

    
	@ApiOperation(value = "회원 사용가능 적립금 조회", notes = "회원의 사용가능 정보를 조회합니다.", response = SavePointRVO.class)
    @RequestMapping(value = "/getUsePssPnAmt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "적립금 합계 조회", response = SavePointRVO.class)
    })
    @ResponseBody
    public RestResponse<BigDecimal> getUsePssPnAmt(@Valid @RequestBody SavePointSummarySVO savePointSummarySVO, BindingResult bindingResult) throws RestException{
        LOG.info("savePointSummarySVO: " + savePointSummarySVO);
        
        checkValidation(bindingResult);
        BigDecimal res = mypageService.getUsePssPnAmt(savePointSummarySVO);
        RestResponse<BigDecimal> restResponse = new RestResponse<BigDecimal>();

        if(res != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(res);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
	
    @ApiOperation(value = "적립금 합계 조회", notes = "적립금 합계 정보를 조회합니다.", response = SavePointRVO.class)
    @RequestMapping(value = "/getSummarySavePoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "적립금 합계 조회", response = SavePointRVO.class)
    })
    @ResponseBody
    public RestResponse<SavePointSummaryRVO> getSummarySavePoint(@Valid @RequestBody SavePointSummarySVO savePointSummarySVO, BindingResult bindingResult) throws RestException{
        LOG.info("savePointSummarySVO: " + savePointSummarySVO);
        
        checkValidation(bindingResult);
        SavePointSummaryRVO savePointSummaryRVO = mypageService.getSummarySavePoint(savePointSummarySVO);
        RestResponse<SavePointSummaryRVO> restResponse = new RestResponse<SavePointSummaryRVO>();

        if(savePointSummaryRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(savePointSummaryRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "적립금 적립/사용/소멸예정 내역조회", notes = "적립금 적립/사용/소멸예정 내역을 조회합니다.", response = SavePointRVO[].class)
    @RequestMapping(value = "/getSavePointList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "적립금 적립/사용/소멸예정 내역조회", response = SavePointRVO[].class)
    })
    @ResponseBody
    public RestResponse<PagingVO<SavePointRVO>> getSavePointList(@Valid @RequestBody SavePointSVO savePointSVO, BindingResult bindingResult) throws RestException{
        LOG.info("savePointSVO: " + savePointSVO);
        
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<SavePointRVO>>    restResponse    = new RestResponse<>();
        PagingVO<SavePointRVO>                  pagingVO        = mypageService.getSavePointList(savePointSVO);
        
        
        if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "이용권 사용", notes = "이용권을 사용합니다.", response = Boolean.class)
    @RequestMapping(value = "/useVoucher", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "이용권 사용 여부", response = Boolean.class)
    })
    @ResponseBody
    @IntegrityConstraint(trstId = "'TRC008-'.concat(#voucherUseInfoSVO.getCstId())")
    public RestResponse<?> useVoucher(@Valid @RequestBody VoucherUseInfoSVO voucherUseInfoSVO, BindingResult bindingResult) throws RestException{
        LOG.info("voucherInfoSVO: " + voucherUseInfoSVO);
        
        checkValidation(bindingResult);
        
        VoucherUseInfoRVO voucherUseInfoRVO = mypageService.getVoucherInfo(voucherUseInfoSVO);

        if (CommonUtil.nvl(voucherUseInfoRVO).contentEquals("")) {
            throw new RestException(HttpStatus.BAD_REQUEST, "유효하지 않은 이용권 입니다.");
        }
        
        /*20210603 이용권 등록 가능 기간 체크  */
        if("N".equals(voucherUseInfoRVO.getInsertYn())) {
             throw new RestException(HttpStatus.BAD_REQUEST, "이용권 등록 가능 기간이 아닙니다.");
        }
        /*
        if (CommonUtil.nvl(voucherUseInfoRVO).contentEquals("") || "N".equals(voucherUseInfoRVO.getInsertYn())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "유효하지 않은 이용권 입니다.");
        }
        */
        /* 임직원사용여부 체크 */
        if(StringUtils.isNotEmpty(voucherUseInfoSVO.getEmYn()) && "Y".equals(voucherUseInfoSVO.getEmYn())) {
            if("N".equals(voucherUseInfoRVO.getExempUsePssYn())) {
                throw new RestException(HttpStatus.BAD_REQUEST, "이용권 등록 대상이 아닙니다.");
            }
        }
        
        /* 중복사용가능여부 체크 */
        if("N".equals(voucherUseInfoRVO.getDplcUsePssYn())) {
            int tktIseCnt = voucherUseInfoRVO.getTktIseCnt();
            if(tktIseCnt > 0) {
                throw new RestException(HttpStatus.BAD_REQUEST, "이용권 등록 가능 횟수를 초과하였습니다.");
            }
        }
        
        voucherUseInfoRVO.setCstId(voucherUseInfoSVO.getCstId()); //고객번호
        voucherUseInfoRVO.setTktNo(voucherUseInfoSVO.getTktNo()); //이용권번호
        voucherUseInfoRVO.setInstprId(voucherUseInfoSVO.getInstprId());
        voucherUseInfoRVO.setMdfprId(voucherUseInfoSVO.getMdfprId()); 
        
        if (mypageService.useVoucher(voucherUseInfoRVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
        
    }
    
    @ApiOperation(value = "회원 이용권 사용목록 조회", notes = "회원 이용권 사용목록 조회합니다.", response = VoucherUseListRVO[].class)
    @RequestMapping(value = "/getVoucherUseList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 이용권 사용목록 조회", response = VoucherUseListRVO[].class)
    })
    @ResponseBody
    public RestResponse<PagingVO<VoucherUseListRVO>> getVoucherUseList(@Valid @RequestBody VoucherUseListSVO voucherUseListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("voucherUseListSVO: " + voucherUseListSVO);
        
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<VoucherUseListRVO>>   restResponse    = new RestResponse<>();
        PagingVO<VoucherUseListRVO>                 pagingVO        = mypageService.getVoucherUseList(voucherUseListSVO);
        
        
        if (pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "회원이름변경", notes = "회원 이름을 변경합니다.")
    @RequestMapping(value = "/updateCustomerName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원이름변경")
    })
    @ResponseBody
    public RestResponse<?> updateCustomerName(@Valid @RequestBody  CustomerNameChangeSVO cstNameChangeSVO, BindingResult bindingResult) throws RestException{
        LOG.info("CustomerNameChangeSVO: " + cstNameChangeSVO);
        
        checkValidation(bindingResult);
        
        // 한글, 영어 이름이 둘다 없는 경우 예외처리
        customerService.chkCustNmValid(cstNameChangeSVO.getCustNm(), cstNameChangeSVO.getCustEngNm());
        
        if (mypageService.updateCustomerName(cstNameChangeSVO) > 0) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");            
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "회원 수정", notes = "회원 수정를 변경합니다.")
    @RequestMapping(value = "/updateCustomerInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 수정")
    })
    @ResponseBody
    public RestResponse<?> updateCustomerInfo(@Valid @RequestBody  CustomerInfoUpdateSVO customerInfoUpdateSVO, BindingResult bindingResult) throws RestException{
        LOG.info("MypageController updateCustomerInfo CustomerInfoUpdateSVO : " + customerInfoUpdateSVO);
        
        checkValidation(bindingResult);
        
        if (mypageService.updateCustomerInfo(customerInfoUpdateSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");            
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "고객 특이사항상세 조회", notes = "고객 특이사항상세 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/searchCustomerRMRK", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "비밀번호 에러 카운트 변경 완료", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<List<CustomerRMRKRVO>> searchCustomerRMRK(@Valid @RequestBody CustomerRMRKSVO customerRMRKSVO, BindingResult bindingResult) throws RestException{
        
        checkValidation(bindingResult);
        
        RestResponse<List<CustomerRMRKRVO>> restResponse    = new RestResponse<List<CustomerRMRKRVO>>();
        List<CustomerRMRKRVO>               listRestul      = customerService.searchCustomerRMRK(customerRMRKSVO);
        
        if(listRestul != null && listRestul.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(listRestul);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    
    @ApiOperation(value = "회원 쿠폰 적용대상 조회", notes = "회원 쿠폰 적용대상 조회합니다.", response = CouponApplyNmRVO.class)
    @RequestMapping(value = "/getCouponApplyName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 쿠폰목록 조회", response = CouponApplyNmRVO.class)
    })
    @ResponseBody
    public RestResponse<List<CouponApplyNmRVO>> getCouponApplyName(@Valid @RequestBody CouponApplyNmSVO couponApplyNmSVO, BindingResult bindingResult) throws RestException{
        LOG.info("couponListSVO: " + couponApplyNmSVO);
        
        checkValidation(bindingResult);
        RestResponse<List<CouponApplyNmRVO>>    restResponse    = new RestResponse<>();
        List<CouponApplyNmRVO> rvo = mypageService.getCouponApplyName(couponApplyNmSVO);
        
        if (rvo != null && rvo.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "회원 쿠폰목록 조회", notes = "회원 쿠폰목록을 조회합니다.", response = PagingVO.class)
    @RequestMapping(value = "/getCouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 쿠폰목록 조회", response = PagingVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<CouponListRVO>> getCouponList(@Valid @RequestBody CouponListSVO couponListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("couponListSVO: " + couponListSVO);
        
        checkValidation(bindingResult);
        RestResponse<PagingVO<CouponListRVO>>    restResponse    = new RestResponse<>();
        PagingVO<CouponListRVO> couponListRVO = mypageService.getCouponList(couponListSVO);
        
        
        if (couponListRVO != null && couponListRVO.getList() != null && couponListRVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(couponListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "회원 쿠폰목록 개수 조회", notes = "회원 쿠폰목록 개수를 조회합니다.", response = String.class)
    @RequestMapping(value = "/getCouponListCnt", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 쿠폰목록 개수 조회", response = String.class)
    })
    @ResponseBody
    public RestResponse<String> getCouponListCnt(@Valid @RequestBody CouponListSVO couponListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("couponListSVO: " + couponListSVO);
        
        checkValidation(bindingResult);
        RestResponse<String>    restResponse    = new RestResponse<>();
        String cpnCnt = mypageService.getCouponListCnt(couponListSVO);
        
        
        if (StringUtils.isNotEmpty(cpnCnt)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(cpnCnt);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "회원이 다운로드 가능한 쿠폰목록 조회", notes = "회원이 다운로드 가능한 쿠폰목록 조회합니다.", response = CouponListRVO[].class)
    @RequestMapping(value = "/getDownloadCouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 쿠폰목록 조회", response = CouponListRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<CouponListRVO>> getDownloadCouponList(@Valid @RequestBody CouponDownListSVO svo, BindingResult bindingResult) throws RestException{
        LOG.info("CouponDownListSVO : " + svo);
        
        checkValidation(bindingResult);
        List<CouponListRVO> couponListRVO = mypageService.getDownloadCouponList(svo);
        RestResponse<List<CouponListRVO>> restResponse = new RestResponse<List<CouponListRVO>>();
        
        if(couponListRVO != null && couponListRVO.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(couponListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "E쿠폰현황 목록 조회", notes = "E쿠폰현황 목록을 조회합니다.", response = ECouponStatusListRVO[].class)
    @RequestMapping(value = "/getECouponStsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "E쿠폰현황 목록 조회", response = ECouponStatusListRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<ECouponStatusListRVO>> getECouponStsList(@Valid @RequestBody ECouponStatusListSVO eCouponStatusListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("eCouponStatusListSVO: " + eCouponStatusListSVO);
        
        checkValidation(bindingResult);
        List<ECouponStatusListRVO> eCouponStatusListRVO = mypageService.getECouponStsList(eCouponStatusListSVO);
        RestResponse<List<ECouponStatusListRVO>> restResponse = new RestResponse<List<ECouponStatusListRVO>>();
        
        if(eCouponStatusListRVO != null && eCouponStatusListRVO.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(eCouponStatusListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "E쿠폰 재전송", notes = "E쿠폰을 재전송합니다.", response = ResendECouponRVO[].class)
    @RequestMapping(value = "/resendECoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "E쿠폰 재전송", response = ResendECouponRVO[].class)
    })
    @ResponseBody
    public RestResponse<ResendECouponRVO> resendECoupon(@Valid @RequestBody ResendECouponSVO resendECouponSVO, BindingResult bindingResult) throws RestException{
        LOG.info("resendECouponSVO: " + resendECouponSVO);
        
        checkValidation(bindingResult);
        ResendECouponRVO resendECouponRVO = mypageService.resendECoupon(resendECouponSVO);
        RestResponse<ResendECouponRVO> restResponse = new RestResponse<ResendECouponRVO>();
        
        if(resendECouponRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(resendECouponRVO);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("정상적으로 처리되지 않았습니다.");
        }
        
        return restResponse;
    }

    @ApiOperation(value = "상세주문내역 e쿠폰 재전송", notes = "상세주문내역에서 E쿠폰을 재전송합니다.", response = ResendECouponRVO[].class)
    @RequestMapping(value = "/orderDetailResendECoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상세주문내역 e쿠폰 재전송", response = ResendECouponRVO[].class)
    })
    @ResponseBody
    public RestResponse<ResendECouponRVO> orderDetailResendECoupon(@Valid @RequestBody OrderDetailResendECouponSVO resendECouponSVO, BindingResult bindingResult) throws RestException{
        LOG.info("resendECouponSVO: " + resendECouponSVO);

        checkValidation(bindingResult);
        ResendECouponRVO resendECouponRVO = mypageService.orderDetailResendECoupon(resendECouponSVO);
        RestResponse<ResendECouponRVO> restResponse = new RestResponse<ResendECouponRVO>();

        if(resendECouponRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(resendECouponRVO);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("정상적으로 처리되지 않았습니다.");
        }

        return restResponse;
    }
    
    @ApiOperation(value = "쿠폰 조회", notes = "다운로드 가능한 쿠폰 조회.", response = ResendECouponRVO[].class)
    @RequestMapping(value = "/getDownloadCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "E쿠폰 재전송", response = ResendECouponRVO[].class)
    })
    @ResponseBody
    public RestResponse<ResendECouponRVO> getDownloadCoupon(@Valid @RequestBody ResendECouponSVO resendECouponSVO, BindingResult bindingResult) throws RestException{
        LOG.info("resendECouponSVO: " + resendECouponSVO);
        
        checkValidation(bindingResult);
        ResendECouponRVO resendECouponRVO = mypageService.resendECoupon(resendECouponSVO);
        RestResponse<ResendECouponRVO> restResponse = new RestResponse<ResendECouponRVO>();
        
        if(resendECouponRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(resendECouponRVO);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("정상적으로 처리되지 않았습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "안심택배함 팝업 시/도 목록 조회", notes = "안심택배함 팝업 시/도 목록을 조회합니다.", response = SafePostCityListRVO[].class)
    @RequestMapping(value = "/getSafePostCityList", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "안심택배함 팝업 시/도 목록 조회", response = SafePostCityListRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<SafePostCityListRVO>> getSafePostCityList() throws RestException{
        List<SafePostCityListRVO> safePostCityListRVO = mypageService.getSafePostCityList();
        RestResponse<List<SafePostCityListRVO>> restResponse = new RestResponse<List<SafePostCityListRVO>>();
        
        if(safePostCityListRVO != null && safePostCityListRVO.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(safePostCityListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "안심택배함 팝업 시/군/구 목록 조회", notes = "안심택배함 팝업 시/군/구 목록을 조회합니다.", response = SafePostSiGuGunListRVO[].class)
    @RequestMapping(value = "/getSafePostSiGuGunList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "안심택배함 팝업 시/군/구 목록 조회", response = SafePostSiGuGunListRVO[].class)
    })
    @ResponseBody
    public RestResponse<List<SafePostSiGuGunListRVO>> getSafePostSiGuGunList(@Valid @RequestBody SafePostSiGuGunListSVO safePostSiGuGunListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("safePostSiGuGunListSVO: " + safePostSiGuGunListSVO);
        
        checkValidation(bindingResult);
        List<SafePostSiGuGunListRVO> safePostSiGuGunListRVO = mypageService.getSafePostSiGuGunList(safePostSiGuGunListSVO);
        RestResponse<List<SafePostSiGuGunListRVO>> restResponse = new RestResponse<List<SafePostSiGuGunListRVO>>();
        
        if(safePostSiGuGunListRVO != null && safePostSiGuGunListRVO.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(safePostSiGuGunListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "안심택배함 팝업 목록 조회", notes = "안심택배함 팝업 목록을 조회합니다.", response = SafePostListRVO[].class)
    @RequestMapping(value = "/getSafePostList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "안심택배함 팝업 목록 조회", response = PagingVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<SafePostListRVO>> getSafePostList(@Valid @RequestBody SafePostListSVO safePostListSVO, BindingResult bindingResult) throws RestException{
        LOG.info("safePostListSVO: " + safePostListSVO);
        
        checkValidation(bindingResult);
        PagingVO<SafePostListRVO> safePostListRVO = mypageService.getSafePostList(safePostListSVO);
        RestResponse<PagingVO<SafePostListRVO>> restResponse = new RestResponse<PagingVO<SafePostListRVO>>();
        
        if(safePostListRVO != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(safePostListRVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("조회 결과가 없습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "주문배송정보 변경", notes = "주문배송정보를 변경합니다.")
    @RequestMapping(value = "/changeOrderDeliveryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "주문배송정보 변경")
    })
    @ResponseBody
    public Map<String, Object> changeOrderDeliveryInfo(@Valid @RequestBody ChangeDeliverySVO changeDeliverySVO, BindingResult bindingResult) throws RestException{
        LOG.info("changeDeliverySVO : " + changeDeliverySVO);
        checkValidation(bindingResult);
        Map<String, Object> restResponse = mypageService.changeOrderDeliveryInfo(changeDeliverySVO);
        if(restResponse == null){
            restResponse = new HashMap<String, Object>();
            restResponse.put("resultCode", HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.put("resultMessage", "정상적으로 처리되지 않았습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "배송지변경 공통 코드 조회", notes = "배송지변경 공통 코드 조회합니다.")
    @RequestMapping(value = "/getChangeDeliveryInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "배송지변경 공통 코드")
    })
    @ResponseBody
    public RestResponse<ChangeDeliveryInfoRVO> getChangeDeliveryInfo() throws RestException{
    	RestResponse<ChangeDeliveryInfoRVO> restResponse = new RestResponse<>();

    	ChangeDeliveryInfoRVO rvo = mypageService.getChangeDeliveryInfo();

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문/배송조회 건수가 존재하지 않습니다.");
		}
		return restResponse;
    }
    
    @ApiOperation(value = "닉네임 조회", notes = "닉네임을 조회합니다.")
    @RequestMapping(value = "/getCustomerNickName", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "닉네임 조회")
    })
    @ResponseBody
    public RestResponse<CustomerNickNameRVO> getCustomerNickName(@Valid @RequestBody CustomerNickNameSVO svo, BindingResult bindingResult) throws RestException{
    	RestResponse<CustomerNickNameRVO> restResponse = new RestResponse<CustomerNickNameRVO>();

    	CustomerNickNameRVO rvo = mypageService.getCustomerNickName(svo);

		if (rvo != null) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvo);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("주문/배송조회 건수가 존재하지 않습니다.");
		}
		return restResponse;
    }
    
    @ApiOperation(value = "회원 휴대폰번호 수정", notes = "회원 휴대폰번호를 변경합니다.")
    @RequestMapping(value = "/updateCustomerMblTelno", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "회원 휴대폰번호 수정")
    })
    @ResponseBody
    public RestResponse<?> updateCustomerMblTelno(@Valid @RequestBody  CustomerInfoUpdateSVO customerInfoUpdateSVO, BindingResult bindingResult) throws RestException{
        LOG.info("CustomerInfoUpdateSVO : " + customerInfoUpdateSVO);
        
        checkValidation(bindingResult);

//        int crtfCnt = mypageService.getCrtfCnt(ciSvo);

        if("ModifyCustInfo".equals(customerInfoUpdateSVO.getViewNm())){
//            if(crtfCnt > 0){
            SocialLoginSVO ciSvo = new SocialLoginSVO();
            ciSvo.setCstId(customerInfoUpdateSVO.getCstId()); // 또는 SessionUtil.getCstId();
            ciSvo.setSessionApCi(SessionUtil.getApCi());

            // 통합회원만 체크
            if("Y".equals(SessionUtil.getUmmryn())){
                if(mypageService.getCrtfCnt(ciSvo) == 0) {
                    return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "개인 식별 정보가 일치하지 않아 회원정보를 수정할 수 없습니다.\nKT알파 고객센터(1899-2211)로 문의해 주세요.");
                }
            }

//            }
        }

        if (mypageService.updateCustomerMblTelno(customerInfoUpdateSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");            
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "SMS 수신동의 변경", notes = "회원 수정를 변경합니다.")
    @RequestMapping(value = "/updateSmsReceive", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "SMS 수신동의 변경")
    })
    @ResponseBody
    public RestResponse<?> updateSmsReceive(@Valid @RequestBody  CustomerInfoUpdateSVO customerInfoUpdateSVO, BindingResult bindingResult) throws RestException{
        LOG.info("CustomerInfoUpdateSVO : " + customerInfoUpdateSVO);
        
        checkValidation(bindingResult);
        
        if (mypageService.updateSmsReceive(customerInfoUpdateSVO)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");            
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }

    @ApiOperation(value = "고객 결제 건수 조회", notes = "고객 결제 건수를 조회합니다.")
    @RequestMapping(value = "/getOrderCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "고객 결제 건수 조회")
    })
    @ResponseBody
    public RestResponse<OrderCountRVO> getOrderCount(@Valid @RequestBody OrderCountSVO orderCountSVO, BindingResult bindingResult) throws RestException {
        LOG.info("OrderCountSVO : " + orderCountSVO);

        checkValidation(bindingResult);

        RestResponse<OrderCountRVO> restResponse = new RestResponse<OrderCountRVO>();

        OrderCountRVO rvo = mypageService.getOrderCount(orderCountSVO);

        if(null != rvo) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("success");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("fail");
        }

        return restResponse;
    }
    
    @ApiOperation(value = "적립여부 확인", notes = "이전에 적립여부를 조회합니다.")
    @RequestMapping(value = "/getGdasPointInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "적립 건수 조회")
    })
    @ResponseBody
    public RestResponse<List<SavePointRVO>> getGdasPointInfo(@Valid @RequestBody SavePointInfoSVO savePointInfoSVO, BindingResult bindingResult) throws RestException {
        LOG.info("SavePointInfoSVO : " + savePointInfoSVO);

        checkValidation(bindingResult);

        RestResponse<List<SavePointRVO>> restResponse = new RestResponse<List<SavePointRVO>>();

        List<SavePointRVO> rvo = mypageService.getGdasPointInfo(savePointInfoSVO);
        
        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("success");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("fail");
        }

        return restResponse;
    }
    
    @ApiOperation(value = "NStation 연동 최대 적립금 조회", notes = "NStation 연동 최대 적립금 조회")
    @RequestMapping(value = "/getNStnMxRwd", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "NStation 연동 최대 적립금 조회")
    })
    @ResponseBody
    public RestResponse<CustomerRVO> getNStnMxRwd(@Valid @RequestBody CustomerSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("CustomerSVO : " + svo);

        checkValidation(bindingResult);

        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        CustomerRVO rvo = mypageService.getNStnMxRwd(svo);

        if(null != rvo) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("success");
            restResponse.setData(rvo);
        } else {
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("fail");
        }

        return restResponse;
    }

    @ApiOperation(value = "배송 미수령 신고 처리 ", notes = "배송 미수령 신고 처리 ")
    @RequestMapping(value = "/unReceived/report", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "배송 미수령 신고 처리 ")
    })
    @ResponseBody
    public RestResponse<CustomerUnReceivedReportRVO> setUnReceivedReport(@Valid @RequestBody CustomerUnReceivedReportSVO svo, BindingResult bindingResult) throws RestException {
    	LOG.info("CustomerSVO : " + svo);
    	checkValidation(bindingResult);
    	
    	CustomerUnReceivedReportRVO rvo = mypageService.setUnReceivedReport(svo);
    	
    	if(rvo != null) {
    		return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    	}else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "방송상품 알림 등록", notes = "방송상품 알림을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 등록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<String> addBroadcastNtfc(@Valid @RequestBody BroadcastNotificationSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        RestResponse<String> restResponse = new RestResponse<String>();
        
        if(!StringUtil.isEmpty(svo.getSmsRcvYn()) && !svo.getSmsRcvYn().equals("Y")) {
        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("방송 알림을 받기 위해서는 반드시 광고성정보 SMS 수신동의를 하셔야합니다.");
			return restResponse;
        }
        
        // 동일 회원, 동일 상품일 경우 RETURN
        // KSHOPSR-13483 기획 PGM 방송알림 등록 체크 로직 분기 처리
        if(!"02".equals(svo.getBrdNtfcInstTpCd()) && StringUtil.isEmpty(svo.getBrdPgmId())) {
            BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn = mypageService.findbroadcastNtfcAlreadyAddYn(svo.getCstId(), svo.getPrdId());
            if (findbroadcastNtfcAlreadyAddYn == null) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("존재하지 않는 상품입니다.");
                return restResponse;
            }
            if (!StringUtil.isEmpty(findbroadcastNtfcAlreadyAddYn.getExistYn()) && findbroadcastNtfcAlreadyAddYn.getExistYn() > 0) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("이미 등록된 상품입니다.");
                return restResponse;
            }
        } else {
            BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn = mypageService.findPgmNtfcAlreadyAddYn(svo.getCstId(), svo.getBrdPgmId());
            
            if (findbroadcastNtfcAlreadyAddYn.getExistYn() > 0) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("이미 등록된 방송알림입니다.");
                return restResponse;
            }
        }
        
        svo.setMlNtfcYn("N");
        String brdNtfcSeq = mypageService.addBroadcastNtfc(svo);
        if (StringUtil.isNotEmpty(brdNtfcSeq)) {
        	restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(brdNtfcSeq);
        }else {
        	restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("처리되지 않았습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "방송상품 알림 수정", notes = "방송상품 알림을 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBroadcastNtfc", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyBroadcastNtfc(@Valid @RequestBody BroadcastNotificationSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if(StringUtil.isEmpty(svo.getBrdNtfcCtlSeq())) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "상품이 존재하지 않습니다.");
        }
        if (mypageService.modifyBroadcastNtfc(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
}
