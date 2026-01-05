package com.kth.nkshop.emc.cstord.web.controller.api;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emc.common.util.SessionUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.PresentOrderService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderPrdSVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderSVO;

@RestController("OrdPresentOrderAPIController")
@RequestMapping(value = "/web/api/present/order")
@Api(value = "/web/api/present/order", description = "선물하기API")
public class PresentOrderAPIController extends DefaultWebAPIController {
	private final static Logger LOG = LoggerFactory.getLogger(PresentOrderAPIController.class);
    
    
    @Autowired
    private PresentOrderService presentOrderService;
    
	/* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;
    
    @Autowired
    protected Aes256Cipher aes256Cipher;
    
    /**
     * 배송지 입력시 배송가능한 주소인지 확인 - 추가배송비가 존재하거나, 배송불가지역 조회 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "배송지 입력 시 배송가능 주소인지 확인", notes = "배송지 입력시 배송가능한 주소인지 확인합니다.(추가배송비 존재, 배송불가지역 조회")
    @RequestMapping(value = "/checkPossibleDelivery")
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송가능여부")
    })
    @ResponseBody
    public RestResponse<?> checkPossibleDelivery (@RequestBody ChangeDeliveryDetailSVO deliverySVO) throws RestException {
    	String ordId = aes256Cipher.decrypt(StringUtils.defaultString(deliverySVO.getOrdId()));
    	deliverySVO.setOrdId(ordId);
    	LOG.info(">>>ordId >>>:{}", ordId);
    	
    	RestResponse<?> result =  presentOrderService.checkPossibleDelivery(deliverySVO);
    	LOG.info(">>>배송 가능한 지역  result값 >>>:{}", result);
    	
    	return result;
    }

    /**
     * 선물 수락 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "선물 수락 처리", notes = "선물을 수락 처리합니다.")
    @RequestMapping(value = "/accept")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<?> accept(@RequestBody PresentOrderDeliverySVO deliverySVO) throws RestException {
    	String ordId = aes256Cipher.decrypt(StringUtils.defaultString(deliverySVO.getOrdId()));
    	deliverySVO.setOrdId(ordId);
    	LOG.info(">>>ordId >>>:{}", ordId);
    	
    	RestResponse<?> result =  presentOrderService.accept(deliverySVO);
    	LOG.info(">>>선물수락 result값 >>>:{}", result);
    	
    	return result;
    }
    
    /**
     * 선물 거절 처리 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "선물 거절 처리", notes = "선물을 거절 처리합니다")
    @RequestMapping(value = "/refusal")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public RestResponse<?> refusal(@Valid @RequestBody MypageOrderClaimSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
    	//svo.setIpAddr(StringUtil.getMaskingIp());
        svo.setIpAddr(OrderUtil.getMaskingClientIp(request));
        if ("005".equals(svo.getMdaTpCd())) {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_MOB)); //Email전송시 필요한 Static 정보세팅.
        } else {
        	svo.setMailStaticVO(OrderUtil.setMailStatic(staticUrlManager, CodeConstants.ORD_MDA_WEB)); //Email전송시 필요한 Static 정보세팅.
        }
        
        String ordId = aes256Cipher.decrypt(StringUtils.defaultString(svo.getOrdId()));
        svo.setOrdId(ordId);
        LOG.info(">>>ordId >>>:{}", ordId);
        
        return presentOrderService.refusal(svo);
     }

    /**
     * 상품 옵션 변경 처리  
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "상품옵션변경처리", notes = "상품 옵션을 변경 처리합니다.", response = Boolean.class)
    @RequestMapping(value = "/changeUntPrd")
    @ApiResponses({
            @ApiResponse(code = 200,  message = "처리결과", response = Boolean.class)
    })
    @ResponseBody
    public Boolean changeUntPrd(@Valid @RequestBody List<PresentOrderPrdSVO> svoList, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        for (PresentOrderPrdSVO svo: svoList) {
            String ordId = aes256Cipher.decrypt(StringUtils.defaultString(svo.getOrdId()));
            svo.setOrdId(ordId);

            // untPrdId값 적용
            svo.setUntPrdId(svo.getPrdId().concat(svo.getUntSeq()));
            svo.setCallType("PRESENT");

            RestResponse<?> restResponse = presentOrderService.changeUntPrd(svo);

            if (!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 알림톡/SMS 제전송
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "알림톡/SMS 재전송", notes = "알림톡 및 SMS를 재전송 처리합니다.")
    @RequestMapping(value = "/resendSms")
    @ApiResponses({
            @ApiResponse(code = 200, message = "처리결과")
    })
    @ResponseBody
    public int resendSms(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
    	return presentOrderService.resendSms(svo);
    }

    /**
     * SMS 템플릿 조회
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "SMS 템플릿 조회", notes = "SMS 템플릿을 조회합니다.")
    @RequestMapping(value = "/getSmsTemplate")
    @ApiResponses({
            @ApiResponse(code = 200, message = "조회결과")
    })
    @ResponseBody
    public RestResponse<?> getSmsTemplate(@Valid @RequestBody PresentOrderSVO svo, BindingResult bindingResult, HttpServletRequest request) throws RestException {
        svo.setCstId(SessionUtil.getCstId());
        return presentOrderService.getSmsTemplate(svo);
    }
  }
