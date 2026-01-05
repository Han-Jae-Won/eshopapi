package com.kth.nkshop.emtc.dsp.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;

import java.util.List;

public interface DisplayEMCService {
    List<GnbRVO> getGnbList(String dmTpCd, String deviceTp) throws RestException;
    List<GnbRVO> getGnbInfo(GnbSVO gnbSVO) throws RestException;

    DspCrnMasterRVO getCrnInfo(DspCrnSVO dspCrnSVO) throws RestException;
    DspPageRVO getDspPageInfo(DspPageSVO dspPageSVO) throws RestException;
    List<DspPgmRVO> getCrnPgmDetail(DspPgmSVO dspPgmSVO) throws RestException;

    List<RvwProductRVO> getCrnPgmVodList(DspCrnSVO dspCrnSVO) throws RestException;

    //BO 미리보기용
    DspPageRVO getDspPreviewPageInfo(String dpPageId) throws RestException;
    DspCrnMasterRVO getPreviewCrnDetailInfo(String dpPageCrnId) throws RestException;

    String getDmTpCdByCtgrCdId(String ctgrCdId) throws RestException;
    List<CategoryRVO> getSubCategories(String ctgrCdId) throws RestException;

}
