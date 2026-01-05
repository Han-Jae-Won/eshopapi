package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCheckBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayDetailTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayProductCategoryRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;

public interface NaverPayService {
	NaverPayDetailTransRVO resultTrans(NaverPayTransSVO naverPayTransSVO) throws RestException;
	NaverPayCancelBodyTransRVO cancelResultTrans(NaverPayCancelTransSVO naverPayCancelTransSVO) throws RestException;
	NaverPayCheckBodyTransRVO checkResultTrans(NaverPayTransSVO naverPayTransSVO) throws RestException;
	
	NaverPayProductCategoryRVO getNaverPayPrdCatetory(String prdLclsId, String prdMclsId, String prdSclsId, String prdDclsId) throws RestException;
}
