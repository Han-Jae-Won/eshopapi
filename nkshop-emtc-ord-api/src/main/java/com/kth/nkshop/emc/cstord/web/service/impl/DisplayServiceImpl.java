package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.DisplayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("OrdDisplayServiceImpl")
public class DisplayServiceImpl implements DisplayService {

    @Autowired
    private RestUtil restUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MessageSource messageSource;

    /* Api 호출 URL */
    @Value("${api.dsp.url}")
    private String dspApiUrl;

    @Override
    public DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo) throws RestException {
        RestResponse<DisplayCornerRVO> restResponse = null;
        DisplayCornerRVO result = null;
        try {
            restResponse = (RestResponse<DisplayCornerRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/getDisplayCornerContentListWIthoutTemplate", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), DisplayCornerRVO.class);
            }
        } catch (Exception e) {
            throw  new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return result;
    }

    @Override
    public DisplayCornerRVO getCategoryCorner(DisplayCornerSVO svo) throws RestException {
        RestResponse<DisplayCornerRVO> restResponse = null;
        DisplayCornerRVO result = null;
        try {
            restResponse = (RestResponse<DisplayCornerRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/getCategoryCorner", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), DisplayCornerRVO.class);
            }
        } catch (Exception e) {
            throw  new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return result;
    }

    @Override
    public DisplayTemplateRVO getDisplayTemplate(DisplayTemplateSVO svo) throws RestException {
        RestResponse<DisplayTemplateRVO> restResponse = null;
        DisplayTemplateRVO result = null;
        try {
            restResponse = (RestResponse<DisplayTemplateRVO>) restUtil
                    .sendPOSTRestFul(dspApiUrl + "/display/getDpTmpl", svo, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), DisplayTemplateRVO.class);
            }
        } catch (Exception e) {
            throw  new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return result;
    }
}
