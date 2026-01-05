package com.kth.nkshop.emtc.dsp.api.dao.dspdb;

import com.kth.nkshop.emtc.domain.dsp.display.CategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackProductImageRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwProductRVO;
import com.kth.nkshop.emtc.dsp.api.model.ProductSummarySVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DisplayEmcDspDbMapper {
    List<ProductSummaryRVO> getProductSummaryList(ProductSummarySVO productSummarySVO);
    List<PackProductImageRVO> getPkprdImgList(String pkprdId);

    List<RvwProductRVO> selectCrnPgmVodList(String brdPgmId, String expoMmrClsfCd, String gradeExpoMmrClsfCd);
    List<RvwProductRVO> selectCrnPrdVodList(List<String> productCodes, String expoMmrClsfCd, String gradeExpoMmrClsfCd);

    String getDmTpCdByCtgrCdId(@Param("ctgrCdId") String ctgrCdId, @Param("giftshowRootCtgrCdId") String giftshowRootCtgrCdId);
    List<CategoryRVO> getSubCategories(@Param("ctgrCdId") String ctgrCdId);
}
