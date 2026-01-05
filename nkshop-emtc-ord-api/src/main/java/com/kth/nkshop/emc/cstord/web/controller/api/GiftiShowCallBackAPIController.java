package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowCallBackAPIService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMessageSendCallBackSVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * [class 설명]
 *
 * @author minseo
 * @since 2025.09.19
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일           수정자        수정내용
 * -------------    ---------     ------------
 * 2025.09.19    	minseo         최초작성
 *      </pre>
 */

@RestController("GiftiShowCallBackAPIController")
@RequestMapping(value = "/web/api/giftishow/callBack")
public class GiftiShowCallBackAPIController extends DefaultWebAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftiShowCallBackAPIController.class);

    @Autowired
    GiftiShowCallBackAPIService giftiShowCallBackAPIService;

    @PostMapping(value = "/message/send/result", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public RestResponse<Void> getGiftiShowMBSMessageSendReportCallBack(@ModelAttribute GiftiShowMessageSendCallBackSVO svo) throws RestException {
        LOG.info("getGiftiShowMBSMessageSendReportCallBack");
        LOG.info("[ReportCallBack SVO] === {}", svo);

        OrderUtil.setLoginInfo(svo);

        RestResponse<Void> restResponse = giftiShowCallBackAPIService.getGiftiShowMBSMessageSendReportCallBack(svo);

        LOG.info("[ReportCallBack result] === {}", restResponse);
        return restResponse;
    }
}
