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
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.service.impl.BasketServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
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
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import java.util.List;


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
 * 2018.12.10    yhmoon76        최초작성
 *      </pre>
 * @since 2018.12.10
 */
@RestController
@RequestMapping(value = "/api/basket")
@Api(value = "/api/basket", description = "장바구니")
public class BasketController extends DefaultAPIController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(BasketController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private BasketServiceImpl basketService;

    /**
     * @param basketSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문에 전달할 장바구니 리스트 ", notes = "주문에 전달할 장바구니 리스트를 조회 합니다.", response = com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSVO[].class)
    @RequestMapping(value = "/basketOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주문에 전달할 장바구니 리스트", response = com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSVO[].class)
    })
    @ResponseBody
    public RestResponse<?> basketOrderList(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        List<TempOrderSVO> rvos = basketService.findBasketOrderList(basketSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
     * @param basketSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 정보 조회", notes = "장바구니 정보 조회를 조회 합니다.", response = com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSVO[].class)
    @RequestMapping(value = "/findBasketInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 정보 조회", response = com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSVO[].class)
    })
    @ResponseBody
    public RestResponse<?> findBasketInfo(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        List<BasketRVO> basketRVOS = basketService.findBasketInfo(basketSVO);
        BasketConditionSetRVO rvos = new BasketConditionSetRVO();
        rvos.setSellingList(basketRVOS);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
     * 장바구니 상품수 카운트 정보
     *
     * @param basketCountSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 상품수 카운트 정보", notes = "장바구니 상품수 카운트 정보를 조회 합니다.", response = BasketCountRVO.class)
    @RequestMapping(value = "/findBasketCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 상품수 카운트 정보", response = BasketCountRVO.class)
    })
    @ResponseBody
    public RestResponse<?> findBasketCount(@Valid @RequestBody BasketCountSVO basketCountSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        BasketCountRVO rvos = basketService.findBasketCount(basketCountSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
     * @param basketSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 리스트", notes = "사용자의 장바구니 내역을 조회 합니다.", response = BasketConditionSetRVO[].class)
    @RequestMapping(value = "/basketList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 리스트", response = BasketConditionSetRVO[].class)
    })
    @ResponseBody
    public RestResponse<BasketConditionSetRVO> basketList(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        BasketConditionSetRVO rvos = basketService.findBasketList(basketSVO);
        if (rvos == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        } else {
            return new RestResponse<>(rvos, HttpStatus.OK, messageSource);
        }
    }

    /**
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 등록", notes = "사용자의 장바구니에 상품을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "등록 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> addBasket(@Valid @RequestBody BasketAddSVO[] basketAddSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        //TODO 상품 등록시 체크 사항
        //상품 조회
        //판매 상태 체크 PRD_PRD_M.PRD_SL_STS_CD OR PRD_UNT_PRD_D.SL_STS_CD 값이 00 인 상품
        //판매 기간 체크 PRD_PRD_M.SL_BGN_DTM, PRD_PRD_M.SL_CL_DTM 기간 체크
        //방송 판매 여부 PRD_PRD_M.ONAIR_SL_YN 의 값이 Y 인경우 장바구니에 담기지 않고 바로구매만 가능하다.
        //상품 형태 구분코드 체크 PRD_PRD_M.PRD_SP_TP_CD 값이 00 이면서 PRD_PRD_M.ECPN_PRD_YN (E쿠폰상품여부) 가 N 인 값
        //전체판매매체여부 PRD_PRD_M.WHL_SL_MDA_YN 값이 Y 이거나 (SELECT 1 FROM PRD_PRD_CTL_CD_D WHERE CTL_TP_CD = '2' AND PRD_ID = BASK.PRD_ID AND DTL_CLSF_CD_VAL = '61') 데이타가 존재 하는지 체크 한다.
        //단독 주문 상품 제외


        if (basketService.addBasket(basketAddSVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    /**
     * @param basketQuantityModifySVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 수량 변경", notes = "사용자의 장바구니에 옵션및 사은품 수량을 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBasketQuantity", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 수정 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyBasketQuantity(@Valid @RequestBody BasketQuantityModifySVO basketQuantityModifySVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (basketService.modifyBasketQuantity(basketQuantityModifySVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    /**
     * @param basketModifySVOList
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 변경", notes = "사용자의 장바구니에 옵션및 사은품 수량을 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 수정 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyBasket(@Valid @RequestBody List<BasketModifySVO> basketModifySVOList, BindingResult bindingResult) throws RestException {
        checkListValidation(basketModifySVOList, bindingResult);
        if (basketService.modifyBasket(basketModifySVOList)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }


    /**
     * @param basketRemoveSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 삭제", notes = "사용자의 장바구니에 상품을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "삭제 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removeBasket(@Valid @RequestBody BasketRemoveSVO basketRemoveSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (basketService.removeBasket(basketRemoveSVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    /**
     * @param basketKeepStoreSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 계속 저장", notes = "사용자의 장바구니에 상품을 계속 저장합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBasketKeepStore", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 계속 저장 성공 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyBasketKeepStore(@Valid @RequestBody BasketKeepStoreSVO basketKeepStoreSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (basketService.modifyBasketKeepStore(basketKeepStoreSVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    /**
     * @param basketKeepStoreSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 임시 회원을 회원으로 합치기", notes = "장바구니 임시 회원을 회원으로 합치기", response = Boolean.class)
    @RequestMapping(value = "/modifySwitchMembers", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 임시 회원을 회원으로 합치기", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifySwitchMembers(@Valid @RequestBody BasketSVO svo, BindingResult bindingResult) throws RestException {
        if (basketService.modifySwitchMembers(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }
    
    /**
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 합치기", notes = "비로그인, 로그인 사용자의 장바구니를 합치기", response = Boolean.class)
    @RequestMapping(value = "/mergeBasket", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "합치기 성공 여부", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> mergeBasket(BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        String cstIfyVal =  SessionUtil.getCstIfyVal();
        String cstId = SessionUtil.getCstId();

        LOG.info("장바구니 합치기 시작 - cstId: {}, cstIfyVal: {}", cstId, cstIfyVal);


        return new RestResponse<>(HttpStatus.OK, messageSource);
//        try {
//            // 1. 로그인 상태 확인
//            if (StringUtils.isEmpty(cstId)) {
//                LOG.warn("로그인되지 않은 상태에서 장바구니 합치기 요청");
//                return new RestResponse<>(HttpStatus.BAD_REQUEST, "로그인이 필요합니다.", messageSource);
//            }
//
//            // 2. 비로그인 식별값이 없으면 합칠 필요 없음
//            if (StringUtils.isEmpty(cstIfyVal)) {
//                LOG.info("비로그인 장바구니가 없어 합치기 불필요");
//                return new RestResponse<>(HttpStatus.OK, messageSource);
//            }
//
//            // 3. 비로그인 장바구니 조회
//            BasketSVO guestBasketSVO = new BasketSVO();
//            guestBasketSVO.setCstIfyVal(cstIfyVal);
//
//            List<BasketRVO> guestBasketList = basketService.findBasketInfo(guestBasketSVO);
//
//            if (guestBasketList == null || guestBasketList.isEmpty()) {
//                LOG.info("비로그인 장바구니가 비어있어 합치기 불필요");
//                return new RestResponse<>(HttpStatus.OK, messageSource);
//            }
//
//            LOG.info("비로그인 장바구니 {} 개 항목 발견", guestBasketList.size());
//
//            BasketAddSVO basketAddSVO = new BasketAddSVO();
//
//            for (BasketRVO rvo : guestBasketList) {
//                basketService.addBasket();
//            }
//
//            // 5. 장바구니 합치기 처리
////            boolean mergeResult = basketService.mergeBasket(cstId, cstIfyVal, guestBasketList, memberBasketList);
//
//            if (mergeResult) {
//                LOG.info("장바구니 합치기 성공 - cstId: {}", cstId);
//
//                // 6. 합치기 성공 후 비로그인 장바구니 삭제
//                BasketRemoveSVO removeGuestBasket = new BasketRemoveSVO();
//                removeGuestBasket.setCstIfyVal(cstIfyVal);
//                basketService.removeBasket(removeGuestBasket);
//
//                return new RestResponse<>(HttpStatus.OK, "장바구니 합치기가 완료되었습니다.", messageSource);
//            } else {
//                LOG.error("장바구니 합치기 실패 - cstId: {}", cstId);
//                return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "장바구니 합치기에 실패했습니다.", messageSource);
//            }
//
//        } catch (Exception e) {
//            LOG.error("장바구니 합치기 중 오류 발생 - cstId: {}, cstIfyVal: {}", cstId, cstIfyVal, e);
//            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "장바구니 합치기 중 오류가 발생했습니다.", messageSource);
//        }


    }
}
