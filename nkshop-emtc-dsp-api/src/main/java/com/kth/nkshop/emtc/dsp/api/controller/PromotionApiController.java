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

import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.event.AttendenceEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.AttnEventSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CalendarEventRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardInterestFreeSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EntryCustomerSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.GradeBenefitSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.OfferRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProductPromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionCntbtnSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionWinnerChkSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvidePointSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideRandomCpnSVO;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 2. 13.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 13.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping("/api/promotion")
public class PromotionApiController extends DefaultAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(PromotionApiController.class);
    
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    PromotionService promotionService;
    
    @ApiOperation(value = "적용 프로모션 조회", notes = "프로모션을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/getPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = PromotionResponse.class)
    })
    public RestResponse<?> getApplyPromotionList(@Valid @RequestBody PromotionTargetSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: {}", svo);
        checkValidation(bindingResult);

        PromotionResponse response = promotionService.getApplyPromotionList(svo);

        if (response != null) {
            return new RestResponse<>(response, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }

    @ApiOperation(value = "상품상세 적용 프로모션 조회", notes = "프로모션을 조회합니다.", response =Boolean.class)
    @RequestMapping(value = "/product/getPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = PromotionResponse.class)
    })
    public RestResponse<?> getApplyPromotionListForProduct(@Valid @RequestBody PromotionTargetSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        PromotionResponse response = promotionService.getApplyPromotionList(svo);

        if (response != null) {
            return new RestResponse<>(response, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
//    @ApiOperation(value = "장바구니 적용 프로모션 조회", notes = "장바구니 프로모션을 조회합니다.", response =Boolean.class)
//    @RequestMapping(value = "/getPromotionForBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    @ApiResponses({
//        @ApiResponse(code = 200, message = "결과목록", response = PromotionResponse.class)
//    })
//    public RestResponse<?> getApplyPromotionListForBasket(@Valid @RequestBody PromotionTargetSVO svo, BindingResult bindingResult) throws RestException {
//        LOG.info("svo: {}", svo);
//        checkValidation(bindingResult);
//
//        PromotionResponse response = promotionService.getApplyPromotionListForBasket(svo);
//
//        if (response != null) {
//            return new RestResponse<>(response, HttpStatus.OK, messageSource);
//        } else {
//            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
//        }
//    }
    
    @ApiOperation(value = "카드무이자할부 조회", notes = "카드사의 무이자할부 정보를 조회한다.")
    @RequestMapping(value = "/getCardInterestFreeList", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "카드무이자할부 조회")
    })
    public RestResponse<?> getCardInterestFreeList(CardInterestFreeSVO svo) throws RestException {
        List<CardInterestFreeRVO> rvoList = promotionService.getCardInterestFreeList(svo);
        
        if (null != rvoList && rvoList.size() > 0) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "프로모션에 걸린 상품ID 조회", notes = "특정 프로모션이 적용되는 상품ID를 조회한다.")
    @RequestMapping(value = "/getPrdIdListByEventId/{intgEventId}", method = RequestMethod.GET)
    @ApiResponses({
            @ApiResponse(code = 200, message = "프로모션에 걸린 상품ID 조회")
    })
    public RestResponse<?> getPrdIdListByEventId(@NotEmpty @PathVariable(value="intgEventId") String intgEventId) throws RestException {
        ProductPromotionRVO response = promotionService.getPrdIdListByEventId(intgEventId);
        
        if (response != null) {
            return new RestResponse<>(response, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "고객등급혜택 조회", notes = "고객등급에 따른 혜택을 조회한다.")
    @RequestMapping(value = "/getGradeBenefit", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "고객등급별 혜택 조회")
    })
    public RestResponse<?> getGradeBenefit(@RequestBody GradeBenefitSVO svo) throws RestException {
        List<GradeBenefitRVO> gradeBenefitList = promotionService.getGradeBenefit(svo);
        
        if (null != gradeBenefitList && gradeBenefitList.size() > 0) {
            return new RestResponse<>(gradeBenefitList, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "고객등급혜택 조회", notes = "고객등급에 따른 혜택을 조회한다.")
    @RequestMapping(value = "/getCustomerGradeBenefit", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "고객등급별 혜택 조회")
    })
    public RestResponse<?> getCustomerGradeBenefit(@RequestBody GradeBenefitSVO svo) throws RestException {
        GradeBenefitRVO gradeBenefit = promotionService.getCustomerGradeBenefit(svo);
        
        if (null != gradeBenefit) {
            return new RestResponse<>(gradeBenefit, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/validateEntryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> validateEntryPromotion(@Valid @RequestBody EventValidationSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        try {
            checkValidation(bindingResult);
			
            EntryCustomerSaveRVO rvo = promotionService.validateEntryPromotion(svo);
            if (rvo != null) {
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            } else {
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestException e) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
        }
    }
    
    @ApiOperation(value = "프로모션 응모등록", notes = "특정 프로모션에 응모데이터를 등록한다.", response =Boolean.class)
    @RequestMapping(value = "/entryPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<EntryCustomerSaveRVO> entryPromotion(@Valid @RequestBody EntryCustomerSaveSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        try {
            checkValidation(bindingResult);
			
            EntryCustomerSaveRVO rvo = promotionService.entryPromotion(svo);
            if (rvo != null) {
                return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
            } else {
                return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
            }
        } catch (RestException e) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
        }
    }
    
    @ApiOperation(value = "출석체크 일수 체크", notes = "출석체크 일수를 체크합니다.", response =Boolean.class)
    @RequestMapping(value = "/getAttendenceDateList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = AttendenceEventRVO.class)
    })
    public RestResponse<AttendenceEventRVO> getAttendenceDateList(@Valid @RequestBody AttnEventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo : {}", svo);
        checkValidation(bindingResult);
		
		AttendenceEventRVO rvoList = promotionService.getAttendenceDateList(svo);
        
        if(rvoList != null) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "출석체크 일수 체크", notes = "출석체크 일수를 체크합니다.", response =Boolean.class)
    @RequestMapping(value = "/getAttendenceEventList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = AttendenceEventRVO.class)
    })
    public RestResponse<List<CalendarEventRVO>> getAttendenceEventList() throws RestException {

    	List<CalendarEventRVO> rvoList = promotionService.getAttendenceEventList();
        
        if(rvoList != null) {
            return new RestResponse<>(rvoList, HttpStatus.OK, messageSource);
        }else{
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    

    /**
     * 랜덤 쿠폰 프로모션에 따른 쿠폰을 지급한다.
     * @return
     * @throws RestException
     * @author Andrew Kim
     * @since 2022. 04. 26.
     */
    @ApiOperation(value = "랜덤 쿠폰 프로모션", notes = "랜덤 쿠폰을 지급합니다.", response = Boolean.class)
    @RequestMapping(value = "/provideRandomCoupon", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = ProvideRandomCpnRVO.class)
    })
    public RestResponse<ProvideRandomCpnRVO> provideRandomCoupon(@Valid @RequestBody ProvideRandomCpnSVO svo, BindingResult bindingResult) throws RestException {

        LOG.info("randomcouponsvo : {}", svo);
        checkValidation(bindingResult);
        
        ProvideRandomCpnRVO result = new ProvideRandomCpnRVO();

        result = promotionService.provideRandomCoupon(svo);
        
        if(null != result) {
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    @ApiOperation(value = "랜덤 쿠폰 당첨 정보 확인 ", notes = "지급받은 쿠폰을 확인한다.", response = Boolean.class)
    @RequestMapping(value = "/chkDownloadCpn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = ProvideRandomCpnRVO.class)
    })
    public RestResponse<ProvideRandomCpnRVO> chkDownloadCpn(@RequestBody ProvideRandomCpnSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("randomcouponsvo : {}", svo);
        //checkValidation(bindingResult);
        
        ProvideRandomCpnRVO result = new ProvideRandomCpnRVO();
        
        result = promotionService.chkDownloadCpn(svo);
        
        if(null != result) {
            return new RestResponse<>(result, HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
    }
    
    /**
     * 기부 가능 주문 리스트 조회
     * @param PromotionCntbtnSVO 
     * @return
     */
    @ApiOperation(value = "기부 가능 주문 리스트 조회", notes = "이벤트 기간 내 주문 건수 중 결제 완료, 입금 완료 기준", response =Boolean.class)
    @RequestMapping(value = "/getCntbtnList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    public RestResponse<List<PromotionCntbtnRVO>> getCntbtnList(@Valid @RequestBody PromotionCntbtnSVO svo,  BindingResult bindingResult) throws RestException {
        
       LOG.info("getCntbtnList svo : {}", svo);
       checkValidation(bindingResult);
        
       List<PromotionCntbtnRVO> list = promotionService.getCntbtnList(svo);
        
       if(list != null) {
           return new RestResponse<>(list, HttpStatus.OK, messageSource);
       }else{
           return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
       }
    }

    /**
    *
    * @param PromotionCntbtnSVO
    * @param bindingResult
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "전체 기부 현황 조회", notes = "전체 기부 현황 조회을 조회합니다.")
   @RequestMapping(value = "/getCntbtnAmtSum", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "전체 기부 현황 조회 조회")
   })
   public RestResponse<PromotionCntbtnRVO> getCntbtnAmtSum(@Valid @RequestBody PromotionCntbtnSVO svo, BindingResult bindingResult) throws RestException{
       LOG.info("svo: " + svo);
       
       try {
           
           checkValidation(bindingResult);
           PromotionCntbtnRVO rvo = promotionService.getCntbtnAmtSum(svo);
    
           if(rvo != null) {
               return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
           }else{
               return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
           }
       } catch (RestException e) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
       }
   }
   
   @ApiOperation(value = "기부 프로모션 응모등록 및 기부하기", notes = "기부 프로모션에 응모데이터를 등록한 후 정상적일때 기부를 진행힌다.", response =Boolean.class)
   @RequestMapping(value = "/entryCntbtnPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
   })
   public RestResponse<EntryCustomerSaveRVO> entryCntbtnPromotion(@Valid @RequestBody EntryCustomerSaveSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
       
       LOG.info("entryCntbtnPromotion svo : {}", svo);
       
       try {
           checkValidation(bindingResult);
           
           EntryCustomerSaveRVO rvo = promotionService.entryCntbtnPromotion(svo);
           
           LOG.info("entryCntbtnPromotion rvo : {}", rvo);
           
           if (rvo != null) {
               return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
           } else {
               return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
           }
       } catch (RestException e) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
       }
   }
    
   @ApiOperation(value = "나의 기부 내역 조회", notes = "나의 기부 내역을 조회 한다.", response =Boolean.class)
   @RequestMapping(value = "/myGiveHistory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
   })
   public RestResponse<PromotionCntbtnRVO> myGiveHistory(@Valid @RequestBody PromotionCntbtnSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
       
       LOG.info("svo : {}", svo);
       
       try {
           checkValidation(bindingResult);
           
           // 기부 가능 리스트 조회
           List<PromotionCntbtnRVO> list = promotionService.getCntbtnList(svo);
           
           // 나의 기부 내역 조회
           PromotionCntbtnRVO rvo = promotionService.getCntbtnAmtSum(svo);
           
           // 기부 이력 체크
           if(rvo.getCntbtnAmtCnt() > 0) {
               rvo.setGiveHistory(true);
           }else {
               rvo.setGiveHistory(false);
           }
           
           // 개인 별 미 신청 기부 건수
           if (null != list && list.size() > 0) {
               rvo.setGiveBeforeCnt(list.size());
           }else {
               rvo.setGiveBeforeCnt(0);
           }

           if (rvo != null) {
               return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
           } else {
               return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
           }
       } catch (RestException e) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
       }
   }
   @ApiOperation(value = "응모 프로모션 당첨 조회", notes = "응모 프로모션 당첨을 조회한다.", response =Boolean.class)
   @RequestMapping(value = "/winnerCheckPromotion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
       @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
   })
   public RestResponse<PromotionWinnerChkRVO> winnerCheckPromotion(@Valid @RequestBody PromotionWinnerChkSVO svo, HttpServletRequest request, BindingResult bindingResult) throws RestException {
       
       LOG.info("entryCntbtnPromotion svo : {}", svo);
       
       try {
           checkValidation(bindingResult);
           
           PromotionWinnerChkRVO rvo = promotionService.winnerCheckPromotion(svo);
           
           LOG.info("winnerCheck rvo : {}", rvo);
           
           if (rvo != null) {
               return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
           } else {
               return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
           }
       } catch (RestException e) {
           return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), e.getMessage());
       }
   }
}
