package com.kth.nkshop.emtc.dsp.api.model;

import com.kth.nkshop.emtc.domain.dsp.display.DpPageCnrPrdRVO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class ProductSummarySVO {
    private List<DpPageCnrPrdRVO> prdList;
    private String cstId;
    private String gradeExpoMmrClsfCd;
    private String expoMmrClsfCd;
    private boolean activeOnly;
}
