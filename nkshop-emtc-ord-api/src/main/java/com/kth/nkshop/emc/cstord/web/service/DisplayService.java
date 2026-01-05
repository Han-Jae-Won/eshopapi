package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;

public interface DisplayService {

    /**
     * 전시 구좌 컨텐츠 목록 조회
     *
     * @param svo
     * @return
     * @throws RestException
     * @author removealot
     * @since 2019. 5. 30.
     */
    DisplayCornerRVO getDisplayCornerContentListWIthoutTemplate(DisplayCornerContentListWIthoutTemplateSVO svo) throws RestException;
    
    DisplayCornerRVO getCategoryCorner(DisplayCornerSVO svo) throws RestException;
    
    DisplayTemplateRVO getDisplayTemplate(DisplayTemplateSVO svo) throws RestException;
}
