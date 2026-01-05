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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponDownloadResponseRVO;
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
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.MypageService;
import com.kth.nkshop.emtc.cstord.api.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerResultRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryPromotionCustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionAlphaPayEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionOrderSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPgmSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideMultiCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideNstPointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanBzetSVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 3. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 3. 7.    JoHyunChul        최초작성
 * 2021. 5. 31.   Andrew Kim        복수쿠폰 지급 API 추가 (provideCoupons api)
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/promotion")
public class PromotionController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(PromotionController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    private PromotionService promotionService;
            
    @Autowired
    private MypageService mypageService;
    
    @Autowired
    private CustomerService customerService;
    
    @ApiOperation(value = "쿠폰발급", notes = "쿠폰을 발급한다.", response =Boolean.class)
    @RequestMapping(value = "/provideCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> provideCoupon(@Valid @RequestBody ProvideCouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
            CouponRVO couponRVO = promotionService.provideCoupon(svo);
            RestResponse<CouponRVO> rst = new RestResponse<>(HttpStatus.OK, messageSource);
            rst.setData(couponRVO);
            return rst;

        } catch (RestUnwatchedException e) {
            RestResponse<?> rst = new RestResponse<>();
            rst.setResultCode(e.getErrorCode());
            rst.setResultMessage(e.getMessage());
            return rst;
        } catch (RestException e) {
        	throw new RestException(e.getErrorCode(), e.getErrorMsg());
        }
    }

    /**
     * 복수 쿠폰 지급 처리 API 2021-05-31 by Andrew Kim
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "복수쿠폰 발급", notes = "복수 쿠폰을 발급한다.", response = Boolean.class)
    @RequestMapping(value = "/provideCoupons", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과 목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> provideCoupons(@Valid @RequestBody ProvideMultiCouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation((bindingResult));

        try {
            Map<String, Object> resultMap = new HashMap<String, Object>();
            resultMap = promotionService.provideCoupons(svo);    // resultMap에는 성공, 실패한 쿠폰 정보와 성공/실패 여부 구분 텍스트(success/fail)이 들어감.

            if(null != resultMap && 0 < resultMap.size()) {
                String result = "";
                result = (String) resultMap.get("result");

                if(null != result && !"".equals(result) && 0 < result.length()) {
                    if("success".equals(result)) {
                        // 쿠폰 지급 성공 시
                        RestResponse<Map<String, Object>> rst = new RestResponse<>();
                        rst.setResultCode(HttpStatus.OK.toString());
                        rst.setResultMessage("success");
                        rst.setData(resultMap);

                        return rst;
                    } else {
                        // 쿠폰 지급 실패 시
                        RestResponse<Map<String, Object>> rst = new RestResponse<>();
                        rst.setResultCode(HttpStatus.NOT_FOUND.toString());
                        rst.setResultMessage("fail");
                        rst.setData(resultMap);

                        return rst;
                    }
                } else {
                    RestResponse<?> rst = new RestResponse<>();
                    rst.setResultCode(HttpStatus.NOT_FOUND.toString());
                    rst.setResultMessage("쿠폰 다운로드 과정에서 오류가 발생되었습니다.");

                    return rst;
                }
            } else {
                RestResponse<?> rst = new RestResponse<>();
                rst.setResultCode(HttpStatus.NOT_FOUND.toString());
                rst.setResultMessage("쿠폰 다운로드 과정에서 오류가 발생되었습니다.");

                return rst;
            }
            //if (promotionService.provideCoupons(svo)) {
            //    return new RestResponse<>(HttpStatus.OK, messageSource);
            //}
        } catch(RestException re) {
            RestResponse<?> rst = new RestResponse<>();
            rst.setResultCode(re.getErrorCode());
            rst.setResultMessage(re.getMessage());
            return rst;
        }

        //return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
    @ApiOperation(value = "고객등급 쿠폰 자동 다운로드", notes = "고객등급 쿠폰 자동 다운로드한다.", response =Boolean.class)
    @RequestMapping(value = "/provideGradeCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> provideGradeCoupon(@RequestBody ProvideCouponSVO svo) throws RestException {
        LOG.info("svo : {}", svo);
        
        promotionService.provideGradeCoupon(svo);
        return new RestResponse<>(HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "리스트 쿠폰발급", notes = "리스트 쿠폰을 발급한다.", response =Boolean.class)
    @RequestMapping(value = "/provideCouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> provideCouponList(@Valid @RequestBody List<ProvideCouponSVO> svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        if (promotionService.provideCouponList(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "리스트 쿠폰발급 v2", notes = "리스트 쿠폰을 발급하고 성공한 쿠폰 목록을 반환한다.", response = CouponDownloadResponseRVO.class)
    @RequestMapping(value = "/provideCouponListV2", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "쿠폰 발급 결과", response = CouponDownloadResponseRVO.class)
    })
    public RestResponse<CouponDownloadResponseRVO> provideCouponListV2(@Valid @RequestBody List<ProvideCouponSVO> svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);

        CouponDownloadResponseRVO result = promotionService.provideCouponListV2(svo);

        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "적립금지급", notes = "적립금을 지급한다.", response =Boolean.class)
    @RequestMapping(value = "/providePoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> providePoint(@Valid @RequestBody ProvidePointSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
        	if (promotionService.providePoint(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        }
        catch (RestException re) {
        	RestResponse<?> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(re.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
    /**
     * @Method provideNstPoint  
     * @Author boseong.hwang
     * @Desc 엔스테이션 적립금 지급 
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "엔스테이션 적립금지급", notes = "엔스테이션 적립금을 지급한다.", response =Boolean.class)
    @RequestMapping(value = "/provideNstPoint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
    	@ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> provideNstPoint(@Valid @RequestBody ProvideNstPointSVO svo, BindingResult bindingResult) throws RestException {
    	LOG.info("svo : {}", svo);
    	checkValidation(bindingResult);
    	
    	RestResponse<?> res = new RestResponse<>();
    	
    	try {
    		
    		promotionService.provideNstPoint(svo);
    		res = new RestResponse<>(HttpStatus.OK, messageSource);
    		
    	}catch (RestException re) {
    		res = new RestResponse<>(re.getErrorCode(), re.getMessage());
    	}
    	
    	return res;
    }
    
    @ApiOperation(value = "프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/entryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> entryPromotion(@Valid @RequestBody EntryCustomerSaveSVO svo, BindingResult bindingResult) {
        LOG.info("svo : {}", svo);
        try {
            checkValidation(bindingResult);
            
            if (promotionService.entryPromotion(svo)) {
                return new RestResponse<>(HttpStatus.OK, messageSource);
            } else {
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestException e) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
        }
    }
    
    @ApiOperation(value = "쿠폰 발급 이력 확인", notes = "특정 쿠폰 발급 이력 확인한다.", response =Boolean.class)
    @RequestMapping(value = "/hasCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> hasCoupon(@Valid @RequestBody ProvideCouponSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        try {
            checkValidation(bindingResult);
			
            boolean result = promotionService.hasCoupon(svo);
            if (result) {
            	return new RestResponse<>(HttpStatus.OK, messageSource);
            } else {
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestException e) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
        }
    }
    
    /**
	 * 쿠폰 및 적립금 자동 발급<br>
     * 
     * @param svo
     * @return
     * @throws RestException
     * @author leewo
     * @since 2021. 2. 19.
     */
    @ApiOperation(value = "쿠폰 및 적립금 자동 발급", notes = "쿠폰 및 적립금 자동 발급", response = Boolean.class)
    @RequestMapping(value = "/provideReward", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
    public RestResponse<?> provideReward (@Valid @RequestBody EventValidationSVO svo, BindingResult bindingResult) throws RestException {
    	LOG.info("provideReward svo : {}", svo);
    	checkValidation(bindingResult);
    	
    	try {
    		if (promotionService.provideReward(svo)) {
    			RestResponse<Map> rst = new RestResponse<Map>(HttpStatus.OK, messageSource);
    			Map map = new HashMap();
    			if(svo.getOfrAmt() != null && svo.getOfrAmt().longValue() > 0) {
    				map.put("ofrClsClsfCd", "20"); // 오퍼분류유형코드 : 20 적립금
    				map.put("ofrAmt", svo.getOfrAmt());
    			
					// KSHOPSR-7349 나의 적립금 결과 노출을 위한 정보
					if(svo.getCstId() != null) {
						SavePointSummarySVO savePointSummarySvo = new SavePointSummarySVO();
						savePointSummarySvo.setCustId(svo.getCstId());
						SavePointSummaryRVO savePointSummaryRVO = mypageService.getSummarySavePoint(savePointSummarySvo);
						map.put("usePssPnAmt", savePointSummaryRVO.getUsePssPnAmt());
					}
    			}
    			rst.setData(map);
    			
    			return rst;
    		}
    	}
    	catch (RestException re) {
    		RestResponse<?> rst = new RestResponse<>();
    		rst.setResultCode(HttpStatus.NOT_FOUND.toString());
    		rst.setResultMessage(re.getMessage());
    		return rst;
    	}
    	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
    
    /**
	 * KSHOPSR-7349 상품평 등록 관련 프로모션 목록 조회<br>
	 * 
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author YSA
	 * @since 2022. 10. 27.
	 */
	@ApiOperation(value = "상품평 등록 관련 프로모션 목록 조회", notes = "상품평 등록 관련 프로모션 목록 조회", response = Boolean.class)
	@RequestMapping(value = "/getGdasOngoingPromotionList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<?> getGdasOngoingPromotionList (@Valid @RequestBody EventValidationSVO svo, BindingResult bindingResult) throws RestException {
	    LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
        	List<CouponRVO> rvoList = promotionService.getGdasOngoingPromotionList(svo);
        	
        	if(rvoList != null && rvoList.size() > 0) {
                RestResponse<Map> rst = new RestResponse<Map>(HttpStatus.OK, messageSource);
    			Map map = new HashMap();
    			
    			map.put("promotionList", rvoList);
    			
    			if(svo.getOfrAmt() != null && svo.getOfrAmt().longValue() > 0) {
    				// KSHOPSR-7349 포토상품평 프로모션 적립금 노출을 위한 처리
    				map.put("ofrClsClsfCd", "20"); // 오퍼분류유형코드 : 20 적립금
    				map.put("ofrAmt", svo.getOfrAmt());
    			}
    			rst.setData(map);
    			
    			return rst;
            } else {
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestException re) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
	}
    /**
	 * KSHOPSR-7349 상품평 등록 관련 프로모션 목록 조회<br>
	 *
	 * @param svo
	 * @return
	 * @throws RestException
	 * @author KMK
	 * @since 2022. 11. 14.
	 */
	@ApiOperation(value = "상품평 등록 관련 프로모션 목록 조회", notes = "상품평 등록 관련 프로모션 목록 조회", response = Boolean.class)
	@RequestMapping(value = "/getGdasPromotionPntList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = Boolean.class) })
	public RestResponse<List<CouponRVO>> getGdasPromotionPntList (@Valid @RequestBody EventValidationSVO svo, BindingResult bindingResult) throws RestException {
	    LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        try {
        	List<CouponRVO> rvoList = promotionService.getGdasPromotionPntList(svo);
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        } catch (RestException re) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
	}
	
    @ApiOperation(value = "출석체크 프로모션 등록", notes = "출석체크 프로모션 정보를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/entryAttendance", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<?> entryAttendance(@Valid @RequestBody AttnEventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        try {
        	if (promotionService.entryAttendance(svo)) {
        		return new RestResponse<>(HttpStatus.OK, messageSource);
        	}
        	
        } catch (RestException e) {
        	RestResponse<EntryCustomerSaveRVO> rst = new RestResponse<>();
        	rst.setResultCode(HttpStatus.NOT_FOUND.toString());
        	rst.setResultMessage(e.getMessage());
        	return rst;
        }
        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
	
	@ApiOperation(value = "고객 등급 쿠폰 조회", notes = "고객 등급 쿠폰 조회한다.", response =Boolean.class)
    @RequestMapping(value = "/getGradeCouponEventInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<List<CouponRVO>> getGradeCouponEventInfo(@Valid @RequestBody List<ProvideCouponSVO> svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
		
        List<CouponRVO> rvoList = promotionService.getGradeCouponEventInfo(svo);
        
        if(rvoList != null) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

	@ApiOperation(value = "알파페이 등록 고객 응모등록", notes = "알파페이 등록고객 응모등록", response =Boolean.class)
	@RequestMapping(value = "/alphaPay/entryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "응모등록", response = Boolean.class)
	})
	public RestResponse<PromotionAlphaPayEventRVO> alphaPayEntryPromition(@Valid @RequestBody EntryPromotionCustomerSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
		checkValidation(bindingResult);
		
		PromotionAlphaPayEventRVO rvo = promotionService.alphaPayEntryPromition(svo);
		
		if(rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}
	
	@ApiOperation(value = "알파페이 응모 이벤트 당첨자 조회", notes = "알파페이 응모 이벤트 당첨자 조회", response =Boolean.class)
	@RequestMapping(value = "/alphaPay/getEntryPromotionWinner", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "당첨자조회", response = Boolean.class)
	})
	public RestResponse<List<EntryCustomerResultRVO>> getEntryPromotionWinner(@Valid @RequestBody EntryPromotionCustomerSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
		checkValidation(bindingResult);
		
		List<EntryCustomerResultRVO> rvo = promotionService.getEntryPromotionWinner(svo);
		
		if(rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

    /**
     * 제휴 골드 등급 부여 처리 추가 2022-08-19 by Andrew Kim
     * @param svo
     * @param bindingResult
     * @return
     * @throws RestException
     */
	@ApiOperation(value = "제휴 골드 등급 부여 처리", notes = "제휴 골드 등급 부여 처리", response = Boolean.class)
    @RequestMapping(value = "/provideBzetGrade", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "제휴골드등급부여", response = Boolean.class)
    })
    public RestResponse<SpecialplanBzetRVO> provideBzetGrade(@Valid @RequestBody SpecialplanBzetSVO svo, BindingResult bindingResult) throws RestException {
	    LOG.info("bzetsvo : " + svo);
	    checkValidation(bindingResult);

	    SpecialplanBzetRVO rvo = promotionService.provideBzetGrade(svo);

	    if(null != rvo) {
	        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        } else {
	        return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
	
	@ApiOperation(value = "고객 이벤트 상품 구매내역 조회", notes = "구매내역 조회.", response =Boolean.class)
    @RequestMapping(value = "/getEvtOrderInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<PromotionOrderRVO> getEvtOrderInfo(@Valid @RequestBody PromotionOrderSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
        
        PromotionOrderRVO rvo = promotionService.getEvtOrderInfo(svo);
        
        if(rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
    }
	
	@ApiOperation(value = "2023 추석프로모션(적립금지급)", notes = "2023추석프로모션(적립금지급)", response =Boolean.class)
	@RequestMapping(value = "/chuseok", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "응모등록", response = Boolean.class)
	})
	public RestResponse<PromotionEventRVO> chuseokPromotion(@Valid @RequestBody ProvidePointSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo : {}", svo);
		checkValidation(bindingResult);
		
		PromotionEventRVO rvo = promotionService.providePointByIds(svo);
		
		if(rvo != null) {
			return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
		}else{
			return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
		}
	}

    @ApiOperation(value = "ID 기준 적립금 지급(AS-IS 2023 추석프로모션)", notes = "ID 기준 적립금 지급(AS-IS 2023 추석프로모션)", response =Boolean.class)
    @RequestMapping(value = "/providePointByIds", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "응모등록", response = Boolean.class)
    })
    public RestResponse<PromotionEventRVO> providePointByIds(@Valid @RequestBody ProvidePointSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);

        try {
            PromotionEventRVO rvo = promotionService.providePointByIds(svo);

            if(rvo != null) {
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            }else{
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestUnwatchedException e) {
            PromotionEventRVO rvo = new PromotionEventRVO();
            rvo.setResult(false);
            rvo.setResultMessage(e.getErrorMsg());

            return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
        }

    }
	
	@ApiOperation(value = "PGM(기대평,라이브톡) 쿠폰 및 적립금 자동 발급", notes = "PGM(기대평,라이브톡) 쿠폰 및 적립금 자동 발급한다.", response =Boolean.class)
    @RequestMapping(value = "/providePgmReward", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> providePgmReward(@Valid @RequestBody PromotionPgmSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("provideReward svo : {}", svo);
    	checkValidation(bindingResult);
    	
    	try {
    		// 고객정보 조회
    		CustomerSVO customerSVO = new CustomerSVO();
    		customerSVO.setWebMmrId(svo.getCstId());
    		CustomerRVO customerRVO = customerService.searchCustomer(customerSVO);
    		if(customerRVO != null) {
    			svo.setCstPstnClsCd(customerRVO.getCustPositionClsCd());
    			svo.setCstGdTpCd(customerRVO.getCustLevelTpCd());
    			svo.setEmYn(customerRVO.getEmYn());
    			if (promotionService.providePgmReward(svo)) {
	    			RestResponse<?> rst = new RestResponse<>();
	        		rst.setResultCode(HttpStatus.OK.toString());
	        		rst.setResultMessage("정상 처리 되었습니다.");
	        		return rst;
	    		}
    		}
    	}
    	catch (RestException re) {
    		RestResponse<?> rst = new RestResponse<>();
    		rst.setResultCode(HttpStatus.NOT_FOUND.toString());
    		rst.setResultMessage(re.getMessage());
    		return rst;
    	}
    	return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
    }
}
