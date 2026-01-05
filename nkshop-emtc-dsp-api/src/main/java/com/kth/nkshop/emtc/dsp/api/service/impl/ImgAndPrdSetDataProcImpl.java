package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.kth.nkshop.emtc.domain.dsp.display.DspCrnMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.display.DspCrnSVO;
import com.kth.nkshop.emtc.dsp.api.model.DspCrnEnum;
import com.kth.nkshop.emtc.dsp.api.service.CrnDataService;
import com.kth.nkshop.emtc.dsp.api.service.CrnProcService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImgAndPrdSetDataProcImpl implements CrnProcService {

	private final CrnDataService crnDataService;

	@Override
	public DspCrnEnum getSupportedCrnType() {
		return DspCrnEnum.IMG_AND_PRD_SET; // "0010"
	}

	@Override
	public void processData(String dpPageCrnId, DspCrnSVO dspCrnSVO, DspCrnMasterRVO responseModel) {
		if("40".equals(responseModel.getDtlInfo().getPrdExpoStdCd())) {
			// 이미지/상품 SET 구좌 기획전일때 아직 처리없음
		} else {
			crnDataService.setDspCrnDtlArcModels(dpPageCrnId, dspCrnSVO, responseModel);
		}
	}
}
