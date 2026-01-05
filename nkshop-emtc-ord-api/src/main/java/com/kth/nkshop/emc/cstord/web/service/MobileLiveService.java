package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveCstOrdSVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationRVO;
import com.kth.nkshop.emtc.domain.mobilelive.MobileLiveSalesInformationSVO;

import java.util.List;

public interface MobileLiveService {

    /**
     *
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<MobileLiveCstOrdRVO> getCustomerOrder(MobileLiveCstOrdSVO svo) throws RestException;

    /**
     * 분당 판매정보 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    RestResponse<List<MobileLiveSalesInformationRVO>> getSalesInformationPerMinute(MobileLiveSalesInformationSVO svo) throws RestException;
}
