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
package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.BasketService;
import com.kth.nkshop.emc.cstord.web.service.DisplayService;
import com.kth.nkshop.emc.cstord.web.service.impl.AddressServiceImpl;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.basket.BasketConditionSetRVO;
import com.kth.nkshop.emtc.domain.ord.basket.BasketSVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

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
@RestController("OrdBasketEMCController")
@RequestMapping(value = "/web/emc")
public class BasketEMCController extends CustOrdDefaultEMCController {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(BasketEMCController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.BasketEMCController");

    @Autowired
    private MessageSource messageSource;

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private BasketService basketService;

    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private String tobeImageHost;

    @Value("${img.root.asis.domain}")
    private String asisImageHost;

    @Value("${arguments.order.banner.ec.basket.categorycodeid}")
    private String categoryCodeId;

    @ApiOperation(value = "장바구니조회", notes = "장바구니조회 API", response = RestResponse.class)
    @RequestMapping(value = "/basket", method = RequestMethod.GET, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
    public RestResponse<Map<String, Object>> basket(HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws Exception {
    	boolean isLogin = checkLogin();
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        
        try {
            LOG.debug("basket custId : {},  cstIfyVal : {}", SessionUtil.getCstId(), SessionUtil.getCstIfyVal());

            BasketSVO basketSVO = new BasketSVO();
            basketSVO.setServiceChannel(channel);
            
            // 회원 아이디 있을때 기본 배송지 가져오기
            if (StringUtils.isEmpty(SessionUtil.getCstId())) {
                basketSVO.setCstIfyVal(SessionUtil.getCstIfyVal());
            } 
            else {
                basketSVO.setCstId(SessionUtil.getCstId());
                // 고객등급 추가
                basketSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
            }
            
            String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
            if ("EC".equals(device)) {
                basketSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
                basketSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
            } 
            else {
                basketSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
                basketSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
            }

            //앱이면 basketSVO.isAppYN()  == Y로 넣어주고..
            basketSVO.setAppYN(Objects.equals(DeviceUtil.isAPP(request), CodeConstants.APP));
            if(CodeConstants.APP.equals(DeviceUtil.isAPP(request))) {
                basketSVO.setAppYN(true);
            } else {
                basketSVO.setAppYN(false);
            }

            basketSVO.setImgClsfCd(CodeConstants.IMG_CLSF_CD_BASE);
            basketSVO.setImgSzClsfCd(CodeConstants.IMG_SZ_CLSF_CD_082);

            //장바구니 리스트 가져 오기 (성능 테스트중..)
            BasketConditionSetRVO basketConditionSetRVO = basketService.findSimpleBasketList(basketSVO, isLogin, staticUrlManager);

            if (basketConditionSetRVO.getTotalSlPc() == null) {
                basketConditionSetRVO.setTotalSlPc(BigDecimal.valueOf(0));
            }

            if (basketConditionSetRVO.getTotalDlvf() == null) {
                basketConditionSetRVO.setTotalDlvf(BigDecimal.valueOf(0));
            }

            if (basketConditionSetRVO.getTotalTmpUntOrdAmt() == null) {
                basketConditionSetRVO.setTotalTmpUntOrdAmt(BigDecimal.valueOf(0));
            }
            
            // KSHOPSR-9546 장바구니 진입시에는 핏콜 세션 삭제되도록 처리
            if(StringUtil.isNotEmpty(SessionUtil.getAppCrdLinkYn()) && SessionUtil.getAppCrdLinkYn().equalsIgnoreCase("Y")) {
        		SessionUtil.removeAppCrdLinkYn();
        	}
            
            mav.addObject("tobeImageHost", tobeImageHost);
            mav.addObject("asisImageHost", asisImageHost);
            mav.addObject("basketList", basketConditionSetRVO);
        } catch (Exception e) {
            LOG.error("basket Exception  custId : {},  cstIfyVal : {} ", SessionUtil.getCstId(), SessionUtil.getCstIfyVal(), e);
            throw new ViewException(e.getMessage());
        }

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

}
