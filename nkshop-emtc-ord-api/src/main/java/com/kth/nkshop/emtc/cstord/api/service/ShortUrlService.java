package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlRVO;
import com.kth.nkshop.emtc.domain.dsp.etc.ShortUrlSVO;

public interface ShortUrlService {
	
	ShortUrlRVO getShortUrl(ShortUrlSVO shortUrlSVO) throws RestException;
}
