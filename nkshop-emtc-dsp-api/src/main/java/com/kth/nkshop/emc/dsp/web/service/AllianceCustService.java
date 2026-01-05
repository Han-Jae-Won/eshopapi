package com.kth.nkshop.emc.dsp.web.service;

import java.io.UnsupportedEncodingException;

import javax.servlet.http.HttpServletResponse;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginAppSVO;

public interface AllianceCustService {
	
	public CustomerSnsLinkRVO getCustomerSnsLink(SocialLoginAppSVO svo) throws RestException;
	
	void createLoginInfo(HttpServletResponse res, CustomerSnsLinkRVO rvo) throws UnsupportedEncodingException, RestException;

	void setLoginType(String type);
}
