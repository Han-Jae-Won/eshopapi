package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.kplayy.GeneralRequestVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyApiContentVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyResponse;
import com.kth.nkshop.emtc.domain.kplayy.KplayyVodUrlVo;
import com.kth.nkshop.emtc.domain.kplayy.SeriesContentInfo;

public interface KPlayyService {

	KplayyResponse<KplayyApiContentVo> getMain(KplayyApiContentVo kplayyApiContentVo);
	KplayyResponse<KplayyApiContentVo> getContentList(KplayyApiContentVo kplayyApiContentVo);
	KplayyResponse<KplayyApiContentVo> getContentDetail(KplayyApiContentVo kplayyApiContentVo);
	KplayyResponse<KplayyApiContentVo> getContentDetail2(KplayyApiContentVo kplayyApiContentVo);
	KplayyResponse<KplayyApiContentVo> getSeries(KplayyApiContentVo kplayyApiContentVo);
	RestResponse<KplayyApiContentVo> getTimeSave(KplayyApiContentVo kplayyApiContentVo);

	RestResponse<SeriesContentInfo> getSeriesContentInfo(GeneralRequestVo kplayyApiContentVo);
	RestResponse<KplayyVodUrlVo> getVodUrl(GeneralRequestVo kplayyApiContentVo);

}
