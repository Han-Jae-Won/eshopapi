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

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.BasketService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.ord.basket.*;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;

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
 * 2019.02.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.02.08
 */
@RestController("OrdBasketAPIController")
@RequestMapping(value = "/web/api/basket")
@Api(value = "/web/api/basket", description = "장바구니API")
public class BasketAPIController extends DefaultWebAPIController {

    private static final Logger orderLog = LoggerFactory.getLogger("order.BasketAPIController");

    @Autowired
    private BasketService basketService;

    @Autowired
    private OrderSheetService orderSheetService;

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private CustomerService customerService;
    
    //allCoId 예외처리 [NKSHOPB2C-22989]
    //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
    protected String allCoIdExcepHandling(String _str) {
        try {
            if(_str == null) {
                return "";
            }
            if (_str.length() != 6 || !_str.matches("\\d+")) {
                return "";
            }
        } catch(Exception e) {
            return "";
        }
        return _str;
    }

    @ApiOperation(value = "장바구니 등록", notes = "사용자의 장바구니에 상품을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addBasket")
    @ApiResponses({
            @ApiResponse(code = 200, message = "등록 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean addBasket(@Valid @RequestBody BasketAddSVO[] basketAddSVOs, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkLogin();
        //orderLog.info("{} addBasket",OrderUtil.getOrderLog(request));
        String withCode = allCoIdExcepHandling(SessionUtil.getWithCode());

        String userNo = StringUtils.defaultString(SessionUtil.getUserNo(),"");
        
        // KSHOPSR-1331 APP인 경우 session withCode,userNo 사용 안함 처리
        String deviceStr = DeviceUtil.getDevice(request);
        // KSHOPSR-9546 핏콜 withCode인경우 withCode값 삭제 처리
        if("APP".equals(deviceStr) || (StringUtil.isNotEmpty(withCode) && 
        		("100312".equals(withCode) || "100313".equals(withCode) || "100311".equals(withCode)))
        ) {
        	withCode = "";
        	userNo = "";
    	}
        
        for (BasketAddSVO basketAddSVO : basketAddSVOs) {
            String allCoId = allCoIdExcepHandling(basketAddSVO.getAllCoId());
            // KSHOPSR-9546 핏콜 withCode인경우 withCode값 삭제 처리
            if(StringUtils.isNotBlank(allCoId) && !"100312".equals(allCoId) && !"100313".equals(allCoId) && !"100311".equals(allCoId)) {
            	withCode = allCoId;
            }
        	basketAddSVO.setAllCoId(withCode);
            basketAddSVO.setAllCoUsrId(userNo);
            if ("EC".equals(DeviceUtil.getDevice(request))) {
            	OrderUtil.setEcLoginInfo(basketAddSVO);
            }
            else {
            	OrderUtil.setMcLoginInfo(basketAddSVO);
            }
            if (basketAddSVO.getSubBasketAddSVOList() != null && basketAddSVO.getSubBasketAddSVOList().size() > 0) {
                for (BasketAddSVO svo1 : basketAddSVO.getSubBasketAddSVOList()) {
                	svo1.setAllCoId(withCode);
                    basketAddSVO.setAllCoUsrId(userNo);
                    if ("EC".equals(DeviceUtil.getDevice(request))) {
                    	OrderUtil.setEcLoginInfo(svo1);
                    }
                    else {
                    	OrderUtil.setMcLoginInfo(svo1);
                    }
                    if (svo1.getSubBasketAddSVOList() != null && svo1.getSubBasketAddSVOList().size() > 0) {
                        for (BasketAddSVO svo2 : svo1.getSubBasketAddSVOList()) {
                            svo2.setAllCoId(withCode);
                            basketAddSVO.setAllCoUsrId(userNo);
                            if ("EC".equals(DeviceUtil.getDevice(request))) {
                            	OrderUtil.setEcLoginInfo(svo2);
                            }
                            else {
                            	OrderUtil.setMcLoginInfo(svo2);
                            }
                        }
                    }
                }
            }
        }

        return basketService.addBasket(basketAddSVOs);
    }

    @ApiOperation(value = "장바구니 계속 저장", notes = "사용자의 장바구니에 상품을 계속 저장합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBasketKeepStore")
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 계속 저장 성공 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean modifyBasketKeepStore(@Valid @RequestBody BasketKeepStoreSVO basketKeepStoreSVO, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} modifyBasketKeepStore",OrderUtil.getOrderLog(request));
        checkValidation(bindingResult);
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(basketKeepStoreSVO);
        }
        else {
        	OrderUtil.setMcLoginInfo(basketKeepStoreSVO);
        }
        return basketService.modifyBasketKeepStore(basketKeepStoreSVO);
    }

    @ApiOperation(value = "장바구니 수량 변경", notes = "사용자의 장바구니에 옵션및 사은품 수량을 변경합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyBasketQuantity")
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 수정 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean modifyBasketQuantity(@Valid @RequestBody BasketQuantityModifySVO basketQuantityModifySVO, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} modifyBasketQuantity",OrderUtil.getOrderLog(request));
        checkValidation(bindingResult);
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(basketQuantityModifySVO);
        }
        else {
        	OrderUtil.setMcLoginInfo(basketQuantityModifySVO);
        }
        OrderUtil.setLoginInfo(basketQuantityModifySVO);
        return basketService.modifyBasketQuantity(basketQuantityModifySVO);
    }


    @RequestMapping(value = "/modifyBasket")
    @ResponseBody
    public Boolean modifyBasket(@Valid @RequestBody List<BasketModifySVO> basketModifySVOList, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} modifyBasket",OrderUtil.getOrderLog(request));
        checkValidation(bindingResult);

        for (BasketModifySVO basketModifySVO : basketModifySVOList) {
        	if ("EC".equals(DeviceUtil.getDevice(request))) {
        		OrderUtil.setEcLoginInfo(basketModifySVO);
        	}
        	else {
        		OrderUtil.setMcLoginInfo(basketModifySVO);
        	}
        }

        return basketService.modifyBasket(basketModifySVOList);
    }

    @ApiOperation(value = "장바구니 삭제", notes = "사용자의 장바구니에 상품을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeBasket")
    @ApiResponses({
            @ApiResponse(code = 200, message = "삭제 여부", response = Boolean.class)
    })
    @ResponseBody
    public Boolean removeBasket(@Valid @RequestBody BasketRemoveSVO basketRemoveSVO, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} removeBasket",OrderUtil.getOrderLog(request));
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(basketRemoveSVO);
        }
        else {
        	OrderUtil.setMcLoginInfo(basketRemoveSVO);
        }
        return basketService.removeBasket(basketRemoveSVO);
    }

    @ApiOperation(value = "임시주문서 등록", notes = "임시주문서에 상품을 등록합니다.",  response = java.util.HashMap.class)
    @RequestMapping(value = "/addTempOrder")
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 주문서 생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public HashMap<String, Object> addTempOrder(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult,HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        boolean isLogin = checkLogin();

        if(isLogin) {
            CustomerSVO customer = new CustomerSVO();

            customer.setCstId(SessionUtil.getCstId());

            if(customerService.orderLimitCustomerChk(customer)) {
                HashMap<String, Object> returnObj = new HashMap<>();
                returnObj.put("limitCustomer", "Y");
                return returnObj;
            }
        }

        orderLog.info("{} addTempOrder",OrderUtil.getOrderLog(request));
        OrderUtil.setLoginInfo(basketSVO);

        List<TempOrderSVO> tempOrderSVOS = basketService.findBasketOrderList(basketSVO);

        if(
            CodeConstants.APP.equals(DeviceUtil.isAPP(request))
            && CollectionUtils.isNotEmpty(tempOrderSVOS)
        ) {
            for(TempOrderSVO bkSvo : tempOrderSVOS) {
                bkSvo.setAllCoId(null);
            }
        }

        TempOrderMastSVO tempOrderMastSVO = new TempOrderMastSVO();
        // 서비스채널 추가 alpha or giftshow
        tempOrderMastSVO.setServiceChannel(channel);
        tempOrderMastSVO.setAppKind(DeviceUtil.getAppKind(request));
        tempOrderMastSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        tempOrderMastSVO.setMdaTp(basketSVO.getMdaTp());
        tempOrderMastSVO.setTempOrderSVOS(tempOrderSVOS);
        OrderUtil.setLoginInfo(tempOrderMastSVO);
        
        orderLog.info("addTempOrder - SessionUtil.getCstId() , SessionUtil.getCstIfyVal() ", SessionUtil.getCstId(), SessionUtil.getCstIfyVal());
        
        if (StringUtils.isEmpty(SessionUtil.getCstId())) {
            tempOrderMastSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
            tempOrderMastSVO.setCstPstnTpCd("00");
            tempOrderMastSVO.setExempTpCd("");
            tempOrderMastSVO.setEmYn("N");
        } else {
            tempOrderMastSVO.setCstId(SessionUtil.getCstId());
            tempOrderMastSVO.setCstPstnTpCd(SessionUtil.getCstPstnTpCd());
            tempOrderMastSVO.setExempTpCd(SessionUtil.getExempTpCd());
            tempOrderMastSVO.setEmYn(SessionUtil.getEmYn());
            // KSHOPSR-13709 주문 취소 시 간헐적으로 취소 알림 발송되지 않는 현상 개선
            tempOrderMastSVO.setCstNm(SessionUtil.getCstNm());
            
        }

        HashMap<String, Object> returnMap = orderSheetService.addTempOrder(tempOrderMastSVO);
        returnMap.put("limitCustomer", "N");

        return returnMap;
    }

    @ApiOperation(value = "장바구니 리스트", notes = "사용자의 장바구니 내역을 조회 합니다.", response = BasketConditionSetRVO.class)
    @RequestMapping(value = "/findSlPc", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 리스트", response = BasketConditionSetRVO.class)
    })
    @ResponseBody
    public BasketConditionSetRVO findSlPc(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(basketSVO);
        }
        else {
        	OrderUtil.setMcLoginInfo(basketSVO);
        }
        if (StringUtils.isEmpty(SessionUtil.getCstId())) {
            basketSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
        } 
        else {
            basketSVO.setCstId(SessionUtil.getCstId());
            // 고객등급 추가
            basketSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        }
        
        orderLog.info("{} findSlPc",OrderUtil.getOrderLog(request));
        String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
        if ("EC".equals(device)) {
            basketSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
            basketSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
        } 
        else {
            basketSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
            basketSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
        }

        if(CodeConstants.APP.equals(DeviceUtil.isAPP(request))) {
            basketSVO.setAppYN(true);
        } else {
            basketSVO.setAppYN(false);
        }

        BasketConditionSetRVO basketConditionSetRVO = null;
        if (basketSVO.getBaskSeqs() != null && basketSVO.getBaskSeqs().length > 0) {
            basketConditionSetRVO = basketService.findSimpleBasketList(basketSVO, checkLogin(),staticUrlManager);
        }
        return basketConditionSetRVO;
    }

    @ApiOperation(value = "장바구니 상품 옵션 목록 조회", notes = "장바구니 상품의 옵션 목록을 조회한다.", response = UnitProductWithStockParentRVO[].class)
    @RequestMapping(value = "/findOptionList", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = UnitProductWithStockParentRVO[].class)
    })
    @ResponseBody
    public List<UnitProductWithStockParentRVO> findOptionList(@Valid @RequestBody BasketSVO svo, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} findOptionList",OrderUtil.getOrderLog(request));
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(svo);
        }
        else {
        	OrderUtil.setMcLoginInfo(svo);
        }
        BasketConditionSetRVO basketConditionSetRVO = basketService.findBasketInfo(svo);
        List<BasketRVO> rvos = basketConditionSetRVO.getSellingList();

        UnitProductListSVO unitProductListSVO = null;
        List<UnitProductWithStockParentRVO> tempOrderSVOS = new ArrayList<>();
        for (BasketRVO rvo : rvos) {
            unitProductListSVO = new UnitProductListSVO();
            unitProductListSVO.setPackproduct(false);
            unitProductListSVO.setDpPrdId(rvo.getPrdId());//<===장바구니 상품 아이디는 상품의 전시 상품 아이디 이다. 옵션 제고 조회시에는 전시 상품 아이디에 담아서 조회 해야 한다.
            tempOrderSVOS.addAll(basketService.findOptionList(unitProductListSVO));
        }

        return tempOrderSVOS;
    }

    @ApiOperation(value = "장바구니 임시 회원을 회원으로 합치기", notes = "장바구니 임시 회원을 회원으로 합치기", response = Boolean.class)
    @RequestMapping(value = "/modifySwitchMembers")
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 임시 회원을 회원으로 합치기", response = Boolean.class)
    })
    @ResponseBody
    public Boolean modifySwitchMembers(HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} modifySwitchMembers",OrderUtil.getOrderLog(request));
        BasketSVO svo = new BasketSVO();
        svo.setCstIfyVal(SessionUtil.getCstIfyVal());
        svo.setCstId(SessionUtil.getCstId());


        Boolean state = basketService.modifySwitchMembers(svo);
        
        orderLog.info("SessionUtil.getCstId({}_t) , SessionUtil.getCstIfyVal({}))",  SessionUtil.getCstId(), SessionUtil.getCstIfyVal());
        
        if (StringUtils.isNotEmpty(SessionUtil.getCstId()) && StringUtils.isNotEmpty(SessionUtil.getCstIfyVal())) {
            //임시주문서 사용자 변경
            TempOrderChangeCstIdSVO tempOrderChangeCstIdSVO = new TempOrderChangeCstIdSVO();
            tempOrderChangeCstIdSVO.setCstId(SessionUtil.getCstId());
            tempOrderChangeCstIdSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
            tempOrderChangeCstIdSVO.setMdfprId(svo.getMdfprId());
            
            // KSHOPSR-13709 주문 취소 시 간헐적으로 취소 알림 발송되지 않는 현상 개선
            tempOrderChangeCstIdSVO.setCstNm(SessionUtil.getCstNm());
            
            orderSheetService.modifyTempOrderChangeCstId(tempOrderChangeCstIdSVO);
        }
        SessionUtil.removeCstIfyVal();
        return state;
    }

    /**
     * 장바구니 상품수 카운트 정보
     *
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "장바구니 상품수 카운트 정보", notes = "장바구니 상품수 카운트 정보를 조회합니다.", response = BasketCountRVO.class)
    @RequestMapping(value = "/findBasketCount")
    @ApiResponses({
            @ApiResponse(code = 200, message = "장바구니 상품수 카운트 정보", response = BasketCountRVO.class)
    })
    @ResponseBody
    public BasketCountRVO findBasketCount(HttpServletRequest request) throws RestException {
    	String headReferer = StringUtil.defaultString(request.getHeader("referer"),"");
    	boolean guestOrder = false;
    	if(!"".equals(headReferer) && (headReferer.contains("/guestOrderDetail") || headReferer.contains("/guestOrderCancel") || headReferer.contains("/guestOrderEcpnReturn"))) {
    		guestOrder = true;
    	} else {
    		checkLogin();
    	}
        orderLog.info("{} findBasketCount",OrderUtil.getOrderLog(request));
        BasketCountSVO svo = new BasketCountSVO();
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(svo);
        }
        else {
        	OrderUtil.setMcLoginInfo(svo);
        }
        if((StringUtils.isNotEmpty(SessionUtil.getCstId()) && SessionUtil.getPassUpdateYn()) || guestOrder) {
        	svo.setCstId("");
        	if( StringUtils.isEmpty(svo.getCstIfyVal())) {        		
        		svo.setCstIfyVal( SessionUtil.getCstIfyVal());
        	}
        }
        return basketService.findBasketCount(svo);
    }

    /**
     * checklogin 페이지이동없이 토큰 갱신필요할때
     * */
    @ApiOperation(value = "토큰 갱신", notes = "토큰을 갱신합니다", response = String.class)
    @RequestMapping(value = "/checklogin")
    @ApiResponses({
            @ApiResponse(code = 200, message = "토큰 갱신 정보", response = String.class)
    })
    @ResponseBody
    public String asyncChecklogin(HttpServletRequest request) throws RestException{

        boolean chk = checkLogin();
        orderLog.info("asyncChekclogin {}, nkat {} , nkrt{}", chk , SessionUtil.getNkat() , SessionUtil.getNkrt());

        String r = chk + "/" + SessionUtil.getNkat() + "/" + SessionUtil.getNkrt();

        return r;
    }
    
    @RequestMapping(value = "/present/addTempOrder")
    @ApiResponses(
            {@ApiResponse(code = 200, message = "선물하기 임시 주문서 생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public HashMap<String, Object> presentAddTempOrder(@Valid @RequestBody BasketSVO basketSVO, BindingResult bindingResult,HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        boolean isLogin = checkLogin();

        if(isLogin) {
            CustomerSVO customer = new CustomerSVO();

            customer.setCstId(SessionUtil.getCstId());

            if(customerService.orderLimitCustomerChk(customer)) {
                HashMap<String, Object> returnObj = new HashMap<>();
                returnObj.put("limitCustomer", "Y");
                return returnObj;
            }
        }

        orderLog.info("{} presentAddTempOrder",OrderUtil.getOrderLog(request));
        OrderUtil.setLoginInfo(basketSVO);

        List<TempOrderSVO> tempOrderSVOS = basketService.findBasketOrderList(basketSVO);
        
        // 선물하기 가능한 상품인지 조회 
        List<String> prdList = new ArrayList<String>();
        
        if (tempOrderSVOS != null) {
        	for (TempOrderSVO prd : tempOrderSVOS) {
//            	if ("Y".equals(prd.getBasketOrdMkgYn()) || "Y".equals(prd.getBasketInslDlvYn()) || "Y".equals(prd.getBasketOssDrctPrchYn()) || 
//            			StringUtil.isNotEmpty(prd.getPkprdId()) || !"00".equals(prd.getBasketPrdSpTpCd())) {
        		if ("N".equals(prd.getGfYn()) && "N".equals(prd.getGiftPssPrdYn())) {
            		if (!prdList.contains(prd.getBasketPrdNm())) {
            			prdList.add(prd.getBasketPrdNm());
            		}
            	}
            }
        	
        	// 선물 불가능한 상품 존재 
            if (prdList != null && prdList.size() > 0) {
            	HashMap<String, Object> resultMap = new HashMap<String,Object>();
        		resultMap.put("resultCode", "500");
        		resultMap.put("resultMessage", "선물주문 불가능한 상품이 포함되어 있습니다.");
        		resultMap.put("prdList", prdList);
        		
        		return resultMap;
        	}
        }


        if(
                CodeConstants.APP.equals(DeviceUtil.isAPP(request))
                        && CollectionUtils.isNotEmpty(tempOrderSVOS)
        ) {
            for(TempOrderSVO bkSvo : tempOrderSVOS) {
                bkSvo.setAllCoId(null);
            }
        }

        TempOrderMastSVO tempOrderMastSVO = new TempOrderMastSVO();
        CommonUtil.setSystemId(tempOrderMastSVO);
        tempOrderMastSVO.setMdaTp(basketSVO.getMdaTp());
        tempOrderMastSVO.setServiceChannel(channel);
        tempOrderMastSVO.setAppKind(DeviceUtil.getAppKind(request));   
        tempOrderMastSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        tempOrderMastSVO.setTempOrderSVOS(tempOrderSVOS);        
        
        orderLog.info("presentAddTempOrder - SessionUtil.getCstId() , SessionUtil.getCstIfyVal() ", SessionUtil.getCstId(), SessionUtil.getCstIfyVal());
        
        if (StringUtils.isEmpty(SessionUtil.getCstId())) {
            tempOrderMastSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
            tempOrderMastSVO.setCstPstnTpCd("00");
            tempOrderMastSVO.setExempTpCd("");
            tempOrderMastSVO.setEmYn("N");
        } else {
            tempOrderMastSVO.setCstId(SessionUtil.getCstId());
            tempOrderMastSVO.setCstPstnTpCd(SessionUtil.getCstPstnTpCd());
            tempOrderMastSVO.setExempTpCd(SessionUtil.getExempTpCd());
            tempOrderMastSVO.setEmYn(SessionUtil.getEmYn());
        }

        HashMap<String, Object> returnMap = orderSheetService.presentAddTempOrder(tempOrderMastSVO);
        returnMap.put("limitCustomer", "N");

        return returnMap;
    }

}
