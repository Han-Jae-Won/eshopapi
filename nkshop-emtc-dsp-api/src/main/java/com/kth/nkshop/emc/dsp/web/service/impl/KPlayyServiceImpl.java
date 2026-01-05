package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.KPlayyService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.kplayy.GeneralRequestVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyApiContentVo;
import com.kth.nkshop.emtc.domain.kplayy.KplayyResponse;
import com.kth.nkshop.emtc.domain.kplayy.KplayyVodUrlVo;
import com.kth.nkshop.emtc.domain.kplayy.SeriesContentInfo;

@Service("DspKPlayyServiceImpl")
public class KPlayyServiceImpl implements KPlayyService{

	@Value("${api.dsp.url}")
    private String dspApiUrl;
		
	@Autowired
    private RestUtil restUtil;
	
    @Autowired
	private MessageSource messageSource;
        
    @Override
	public KplayyResponse<KplayyApiContentVo> getMain(KplayyApiContentVo kplayyApiContentVo) {
    	KplayyResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (KplayyResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/main", kplayyApiContentVo, KplayyResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new KplayyResponse<KplayyApiContentVo>(messageSource, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return restResp;	
	}

	@Override
	public KplayyResponse<KplayyApiContentVo> getContentList(KplayyApiContentVo kplayyApiContentVo) {
    	KplayyResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (KplayyResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/contentlist", kplayyApiContentVo, KplayyResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new KplayyResponse<KplayyApiContentVo>(messageSource, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return restResp;	
	}

	@Override
	public KplayyResponse<KplayyApiContentVo> getContentDetail(KplayyApiContentVo kplayyApiContentVo) {
    	KplayyResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (KplayyResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/contentdetail", kplayyApiContentVo, KplayyResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new KplayyResponse<KplayyApiContentVo>(messageSource, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return restResp;	
	}
	@Override
	public KplayyResponse<KplayyApiContentVo> getContentDetail2(KplayyApiContentVo kplayyApiContentVo) {
    	KplayyResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (KplayyResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/contentdetail2", kplayyApiContentVo, KplayyResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new KplayyResponse<KplayyApiContentVo>(messageSource, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return restResp;	
	}
	@Override
	public KplayyResponse<KplayyApiContentVo> getSeries(KplayyApiContentVo kplayyApiContentVo) {
    	KplayyResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (KplayyResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/series", kplayyApiContentVo, KplayyResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new KplayyResponse<KplayyApiContentVo>(messageSource, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		return restResp;	
	}

	@Override
	public RestResponse<KplayyApiContentVo> getTimeSave(KplayyApiContentVo kplayyApiContentVo) {
		RestResponse<KplayyApiContentVo> restResp = null;
		try {
			restResp = (RestResponse<KplayyApiContentVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/timesave", kplayyApiContentVo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<KplayyApiContentVo>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;	
	}

	@Override
	public RestResponse<SeriesContentInfo> getSeriesContentInfo(GeneralRequestVo kplayyApiContentVo) {
		RestResponse<SeriesContentInfo> restResp = null;
		try {
			restResp = (RestResponse<SeriesContentInfo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/getSeriesContentInfo", kplayyApiContentVo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<SeriesContentInfo>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;	
	}

	@Override
	public RestResponse<KplayyVodUrlVo> getVodUrl(GeneralRequestVo kplayyApiContentVo) {
		RestResponse<KplayyVodUrlVo> restResp = null;
		try {
			restResp = (RestResponse<KplayyVodUrlVo>) 
						restUtil.sendPOSTRestFul(dspApiUrl + "/kplayy/vodurl", kplayyApiContentVo, RestResponse.class, restUtil.getHeader()).getBody();
		} catch (Exception e) {
			return new RestResponse<KplayyVodUrlVo>(HttpStatus.INTERNAL_SERVER_ERROR, messageSource);
		}
		return restResp;	
	}	
}
