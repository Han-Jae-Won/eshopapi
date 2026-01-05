package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoAddInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.display.*;
import org.apache.ibatis.annotations.Param;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface DisplayEMCMainDbMapper {
    List<GnbRVO> getGnbList(@Param("dmTpCd") String dmTpCd, @Param("expoChnlTpCd") String expoChnlTpCd);

    List<GnbRVO> getGnbInfo(GnbSVO gnbSVO);

    DspPageRVO getDspPageInfo(String dpPageId);

    List<DspPageCrnRVO> getDspPageCrnList(DspPageSVO dspPageSVO);

    DspCrnDetailRVO selectCrnDetailInfo(DspCrnSVO dspCrnSVO);

    List<DspCrnDtlArcRVO> selectDpCrnDtlArcList(@Param("dpCrnNo") String dpCrnNo);

    DspCrnCtntRVO selectDpPageCnrCtnt(@Param("dpPageCrnId") String dpPageCrnId, @Param("crnCtntClsfCd") String crnCtntClsfCd, @Param("isPreview") boolean isPreview);

    List<DspCrnCpnRVO> selectDpCrnCpnList(@Param("dpPageCrnId") String dpPageCrnId, @Param("cstId") String cstId,@Param("isPreview") boolean isPreview);

    List<DpPageCnrPrdRVO> selectDpPageCnrPrdList(@Param("dpPageCrnId") String dpPageCrnId, @Param("prdExpoCont") Integer prdExpoCont, @Param("isPreview") boolean isPreview);

    List<DpPageCnrPrdRVO> selectDpPageCrnPrdListForSpdp(@Param("dpPageCrnId") String dpPageCrnId);

    List<DpPageCrnPrdGrpRVO> selectDpPageCnrPrdGrpList(@Param("dpPageCrnId") String dpPageCrnId, @Param("prdExpoCont") Integer prdExpoCont, @Param("isPreview") boolean isPreview);

    List<DspCrnCtntRVO> selectDpPageCnrCtntList(@Param("dpPageCrnId") String dpPageCrnId, @Param("crnCtntClsfCd") String crnCtntClsfCd,  @Param("isPreview") boolean isPreview);

    List<DspCrnPgmRVO> selectDspPageIdList(DspCrnSVO dspCrnSVO);

    List<CommInfoAddInfoRVO> selectDspCommInfoAddInfoList(Map<String, String> params);

    DspPageImgRVO selectDspPageImgList(@Param("dpPageId") String dpPageId, @Param("dpPageImgClsfCd") String dpPageImgClsfCd);

    //BO 미리보기용
    List<DspPageCrnRVO> getDspPreviewPageCrnList(String dpPageId);
    DspCrnDetailRVO selectPreviewCrnDetailInfo(String dpPageCrnId);
}
