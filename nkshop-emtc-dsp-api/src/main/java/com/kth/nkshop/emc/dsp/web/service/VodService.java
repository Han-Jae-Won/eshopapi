package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodEncodingSVO;

public interface VodService {

	RestResponse<?> vodIncodingResult(ProductVodEncodingSVO productVodEncodingSVO) throws RestException;
	
}
