package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;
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
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emtc.cstord.api.service.AlphaPayService;
import com.kth.nkshop.emtc.cstord.api.service.TempOrderService;
import com.kth.nkshop.emtc.domain.alphaPay.QuickAlphaPayInfoRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderLimitProductSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSelectCouponSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchRVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 임시주문서 처리 controller
 *
 * @author Dorothy
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 10.    yhmoon76        최초작성
 *      </pre>
 * @since 2019. 4. 10
 */

@RestController
@RequestMapping(value = "/api/order")
@Api(value = "/api/order", description = "임시주문")
public class TempOrderController extends DefaultAPIController {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TempOrderController.class);

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private TempOrderService tempOrderService;

    @Autowired
	private AlphaPayService alphaPayService;

    @ApiOperation(value = "임시주문서 등록", notes = "임시주문서에 상품을 등록합니다.",  response = java.util.HashMap.class)
    @RequestMapping(value = "/addTempOrder", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 주문서 생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public RestResponse<HashMap<String, Object>> addTempOrder (@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        LOG.info("addTempOrder parameter {}",tempOrderMastSVO);
        if(tempOrderMastSVO.getTempOrderSVOS() == null || tempOrderMastSVO.getTempOrderSVOS().isEmpty()){
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 존재 하지 않습니다.");
        }

        Integer newOrdTempSeq = tempOrderService.addTempOrder(tempOrderMastSVO);

        /*
        // 알파페이 퀵결제 가능여부 조회
        QuickAlphaPayInfoRVO alphaPayRVO = null;
        boolean alphaPayYN = alphaPayService.getQuickPayPossibleYN(tempOrderMastSVO, newOrdTempSeq);
        if (alphaPayYN) {
        	alphaPayRVO = alphaPayService.getQuickPayPossibleInfo(tempOrderMastSVO);
        } else {
        	alphaPayRVO = new QuickAlphaPayInfoRVO();
        	alphaPayRVO.setQuickPayPssYn(alphaPayYN);
        }
        */

        HashMap<String, Object> returnObj = new HashMap<>();
        returnObj.put("tmpOrdSeq", newOrdTempSeq);
//        returnObj.put("alphaPayInfo", alphaPayRVO);

        if (newOrdTempSeq <= 0) {
            return new RestResponse<>(returnObj, HttpStatus.BAD_REQUEST, messageSource);
        }
        return new RestResponse<>(returnObj, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시주문서 재등록", notes = "기 생성한 임시 주문을 삭제하고 꾸미기 데이터 적용한 임시 주문을 신규 등록",  response = java.util.HashMap.class)
    @RequestMapping(value = "/addTempOrderGiftishow", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 주문서 재생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public RestResponse<HashMap<String, Object>> addTempOrderGiftishow (@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        if(tempOrderMastSVO.getTempOrderSVOS() == null || tempOrderMastSVO.getTempOrderSVOS().isEmpty()){
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 존재 하지 않습니다.");
        }

        // 기프티쇼 주문  타입 설정
        tempOrderMastSVO.setOrderType(CommonConstants.ORDER_TYPE_GIFTISHOW);

        Integer newOrdTempSeq = tempOrderService.addTempOrderGiftishow(tempOrderMastSVO);

        HashMap<String, Object> returnObj = new HashMap<>();
        returnObj.put("tmpOrdSeq", newOrdTempSeq);

        if (newOrdTempSeq <= 0) {
            return new RestResponse<>(returnObj, HttpStatus.BAD_REQUEST, messageSource);
        }
        return new RestResponse<>(returnObj, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "주문서에서 비회원이 로그인시 회원 아이디로 변경 처리", notes = "주문서에서 비회원이 로그인시 회원 아이디로 변경 처리합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyTempOrderChangeCstId", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주문서에서 비회원이 로그인시 회원 아이디로 변경 처리", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyTempOrderChangeCstId(@Valid @RequestBody TempOrderChangeCstIdSVO tempOrderChangeCstIdSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        if (tempOrderService.modifyTempOrderChangeCstId(tempOrderChangeCstIdSVO)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "주문 제한 상품 초과 체크", notes = "주문 제한 상품 초과 체크 관련 데이타 를 조회합니다..",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/getOrderLimitProduct", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "주문 제한 상품 초과 체크 데이타",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public RestResponse<OrderLimitProductRVO> getOrderLimitProduct (@Valid @RequestBody OrderLimitProductSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        OrderLimitProductRVO rvo = tempOrderService.getOrderLimitProduct(svo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시주문서 조회", notes = "임시주문서에 상품을 조회합니다..",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/getTempOrder", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 주문서 조회",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public RestResponse<OrderSheetRVO> getTempOrder (@Valid @RequestBody OrderSheetSVO sheetSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        OrderSheetRVO rvo = tempOrderService.getTempOrder(sheetSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "금액 계산", notes = "금액 계산을 조회합니다..",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/findOrderSheetAmt", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "금액계산 조회",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public RestResponse<OrderSheetRVO> findOrderSheetAmt (@Valid @RequestBody OrderSheetSVO sheetSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        OrderSheetRVO rvo = tempOrderService.findOrderSheetAmt(sheetSVO);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시 테이블 프로모션 저장", notes = "임시 테이블 프로모션 저장 합니다..",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/createTempOrderDscInfo", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 테이블 프로모션 저장",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public RestResponse<Boolean> createTempOrderDscInfo (@Valid @RequestBody OrderSheetRVO addVo, BindingResult bindingResult)
            throws RestException {

        checkValidation(bindingResult);

        Boolean result =  tempOrderService.createTempOrderDscInfo(addVo);

        if (!result) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "할부 개월수 조회", notes = "할부 개월수 조회합니다.",
            response = CommCodeVO[].class)
    @RequestMapping(value = "/findOrderInttMms", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({@ApiResponse(code = 200, message = "할부 개월수 조회",
            response = CommCodeVO[].class)})
    @ResponseBody
    public RestResponse<OrderInttMmsRVO> findOrderInttMms(@Valid @RequestBody OrderInttMmsSVO svo, BindingResult bindingResult) throws RestException {
        OrderInttMmsRVO rvo = new OrderInttMmsRVO();
    	if (svo.getPrdIdList() == null) {// 주문서에서는 파라미터로 상품 코드를 전달 받지 않는다. 그래서 임시 주문서에서 상품 코드 값을 조회해 온다.
    		List<String> prdIds = tempOrderService.findOrderPrdIds(svo.getTmpOrdSeq());
            svo.setPrdIdList(prdIds);
    	}

    	List<OrderInttMmsCardCodeRVO> detailRvo = tempOrderService.findOrderInttMms(svo);

    	rvo.setPrdIdList(svo.getPrdIdList());
        rvo.setInttMmsList(detailRvo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "할인 적용된 임시주문서 상품리스트", notes = "할인 적용된 임시주문서 상품리스트를 조회합니다..", response = TempOrderSearchRVO[].class)
    @RequestMapping(value = "/getTempOrderPrdListIncDscAmt", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "할인 적용된 장바구니 상품리스트", response = TempOrderSearchRVO[].class)}
            )
    @ResponseBody
    public RestResponse<List<TempOrderSearchRVO>> getTempOrderPrdListIncDscAmt(@Valid @RequestBody TempOrderSearchSVO ordSvo, BindingResult bindingResult)
            throws RestException {

        checkValidation(bindingResult);
        List<TempOrderSearchRVO> prdList = tempOrderService.getTempOrderPrdListIncDscAmt(ordSvo);
        return new RestResponse<>(prdList, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시주문서 쿠폰정보 저장", notes = "임시주문서 쿠폰정보 정보를 저장합니다..", response = Boolean.class)
    @RequestMapping(value = "/insertTempOrderCouponInfo", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "쿠폰정보 저장성공 여부", response = Boolean.class)}
            )
    @ResponseBody
    public RestResponse<Boolean> insertTempOrderCouponInfo (@Valid @RequestBody TempOrderCouponSVO saveCpnVo, BindingResult bindingResult)
            throws RestException {

        checkValidation(bindingResult);
        Boolean result =  tempOrderService.insertTempOrderCouponInfo(saveCpnVo);

        if (!result) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "개인통관부호 유효성체크", notes = "개인통관부호 유효성체크 합니다.")
    @RequestMapping(value = "/checkIndvIhrtCuclMark", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "개인통관부호 변경 결과") })
    public RestResponse<Boolean> checkIndvIhrtCuclMark(@Valid @RequestBody TempOrderSaveSVO svo)
            throws RestException {
        LOG.info("svo: " + svo.toString());

        if (tempOrderService.checkIndvIhrtCuclMark(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "선물하기 임시주문서 등록", notes = "선물하기 임시주문서에 상품을 등록합니다.(KSHOPSR-2205)",  response = java.util.HashMap.class)
    @RequestMapping(value = "/present/addTempOrder", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "선물하기 임시 주문서 생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public RestResponse<HashMap<String, Object>> presentAddTempOrder (@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        if(tempOrderMastSVO.getTempOrderSVOS() == null || tempOrderMastSVO.getTempOrderSVOS().isEmpty()){
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 정보가 존재 하지 않습니다.");
        }

        // 선물하기주문 타입 설정
        tempOrderMastSVO.setOrderType(CommonConstants.ORDER_TYPE_PRESENT);

        Integer newOrdTempSeq = tempOrderService.addTempOrder(tempOrderMastSVO);

        HashMap<String, Object> returnObj = new HashMap<>();
        returnObj.put("tmpOrdSeq", newOrdTempSeq);

        if (newOrdTempSeq <= 0) {
            return new RestResponse<>(returnObj, HttpStatus.BAD_REQUEST, messageSource);
        }
        return new RestResponse<>(returnObj, HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "적용가능한 쿠폰리스트 조회", notes = "적용가능한 쿠폰리스트 조회",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/applyDupCouponList", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "적용가능한 쿠폰리스트 조회",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public RestResponse<OrderSheetRVO> applyDupCouponList (@Valid @RequestBody TempOrderSelectCouponSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        OrderSheetRVO rvo = tempOrderService.applyDupCouponList(svo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "선물하기 주문 여부 확인", notes = "선물하기 주문 여부 확인")
    @RequestMapping(value = "/selectTempPresentOrderYn", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "선물하기 주문 여부") })
    public RestResponse<Boolean> selectTempPresentOrderYn(@Valid @RequestBody String tmpOrdSeq)
            throws RestException {
        int cnt = tempOrderService.selectTempPresentOrderYn(tmpOrdSeq);
        return new RestResponse<>((cnt > 0), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "선물하기 주문 정보 조회", notes = "선물하기 주문 정보 조회")
    @RequestMapping(value = "/selectTmpPresentOrderInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "선물하기 정보 조회") })
    public RestResponse<PresentOrderInfoRVO> selectTmpPresentOrderInfo(@Valid @RequestBody String tmpOrdSeq) throws RestException {
        PresentOrderInfoRVO rvo = tempOrderService.selectTmpPresentOrderInfo(tmpOrdSeq);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "임시 주문서 배송지 정보 조회", notes = "임시 주문서 배송지 정보 조회")
    @RequestMapping(value = "/selectTmpOrderDelivery", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "선물하기 정보 조회") })
    public RestResponse<CustomerDeliveryAddressDetailRVO> selectTmpOrderDelivery(@Valid @RequestBody int tmpOrdSeq) throws RestException {
        CustomerDeliveryAddressDetailRVO rvo = tempOrderService.selectTmpOrderDelivery(tmpOrdSeq);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "상품 별 적용 가능한 쿠폰", notes = "소유 쿠폰 리스트 - 제외 쿠폰 리스트",  response = ProductWithRelevantInfoRVO.class)
    @RequestMapping(value = "/getCpnInfoByPrd", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "상품 별 적용 가능한 쿠폰",  response =  ProductWithRelevantInfoRVO.class )}
    )
    @ResponseBody
    public RestResponse<ProductWithRelevantInfoRVO> getCpnInfoByPrd (@Valid @RequestBody ProductSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        ProductWithRelevantInfoRVO rvo = tempOrderService.getCpnInfoByPrd(svo);

        if (rvo == null) {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }
        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "쿠폰금액 위변조 체크", notes = "쿠폰금액 위변조 체크",  response = ProductWithRelevantInfoRVO.class)
    @RequestMapping(value = "/getMyCouponUsePossibleCheck", method = RequestMethod.POST,
    consumes = MediaType.APPLICATION_JSON_VALUE,
    produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
    		{@ApiResponse(code = 200, message = "쿠폰금액 위변조 체크",  response =  ProductWithRelevantInfoRVO.class )}
    		)
    @ResponseBody
    public RestResponse<List<TempOrderCouponRVO>> getMyCouponUsePossibleCheck (@Valid @RequestBody TempOrderCouponSVO svo, BindingResult bindingResult) throws RestException {
    	checkValidation(bindingResult);
    	List<TempOrderCouponRVO> saveCouponlist = tempOrderService.getMyCouponUsePossibleCheck(svo);

    	 if (saveCouponlist == null || saveCouponlist.size() < 1) {
             return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
         }
         return new RestResponse<>(saveCouponlist, HttpStatus.OK, messageSource);
    }
    
    @ApiOperation(value = "주문서에서 옵션변경처리", notes = "주문서에서 옵션변경처리")
    @RequestMapping(value = "/modifyPrdOption", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주문서에서 옵션변경처리")
    })
    @ResponseBody
    public RestResponse<?> modifyPrdOption(@Valid @RequestBody TempOrderSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if (tempOrderService.modifyPrdOption(svo)) {
            return new RestResponse<>(HttpStatus.OK, messageSource);
        } else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
        }
    }

    @ApiOperation(value = "다시주문하기 주문타입 조회", notes = "주문처리 중 에러 발생시 다시 주문 버튼 처리",  response = java.util.HashMap.class)
    @RequestMapping(value = "/getReOrderSheetType", method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "다시주문하기 주문타입 조회",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public RestResponse<HashMap<String, Object>> getReOrderSheetType (@RequestBody TempOrderSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        LOG.info("getReOrderSheetType parameter {}",svo);
        if(svo.getTmpOrdSeq() == null || svo.getTmpOrdSeq().isEmpty()){
            throw new RestException(HttpStatus.BAD_REQUEST, "가주문 번호가 없어 주문서로 돌아 갈 수 없습니다.");
        }

        String orderSheetType = tempOrderService.getReOrderSheetType(svo);
        HashMap<String, Object> returnObj = new HashMap<>();
        returnObj.put("orderSheetType", orderSheetType);

        if (orderSheetType == null  || orderSheetType.isEmpty()) {
            return new RestResponse<>(returnObj, HttpStatus.BAD_REQUEST, messageSource);
        }
        return new RestResponse<>(returnObj, HttpStatus.OK, messageSource);
    }

}
