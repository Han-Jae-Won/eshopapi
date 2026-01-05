package com.kth.nkshop.emtc.cstord.api.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderPgRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.cstord.api.service.NaverPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCheckBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayDetailTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayProductCategoryRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;

@Service
public class NaverPayServiceImpl implements NaverPayService{
	 /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(KcpPayServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.KcpPayServiceImpl");

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public NaverPayDetailTransRVO resultTrans(NaverPayTransSVO naverPayTransSVO) throws RestException {
    	NaverPayDetailTransRVO rvo = null;

        try {
            RestResponse<NaverPayDetailTransRVO> restResponse = (RestResponse<NaverPayDetailTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/naverpay/resultTrans", naverPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	rvo = objectMapper.convertValue(restResponse.getData(), NaverPayDetailTransRVO.class);
            } else {
                throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제 승인 통신 에러 입니다.");
            }
        } catch (Exception e) {
            LOG.error("네이버페이 결제 승인 오류 : ", e);
            throw new OrderPgRestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return rvo;
    }

    @Override
    public NaverPayCancelBodyTransRVO cancelResultTrans(NaverPayCancelTransSVO naverPayCancelTransSVO) throws RestException {
    	NaverPayCancelBodyTransRVO rvo = null;
    	
    	try {
    		RestResponse<NaverPayCancelBodyTransRVO> restResponse = (RestResponse<NaverPayCancelBodyTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/naverpay/cancelResultTrans", naverPayCancelTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			rvo = objectMapper.convertValue(restResponse.getData(), NaverPayCancelBodyTransRVO.class);
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제 취소 통신 에러 입니다.");
    		}
    	} catch (Exception e) {
    		LOG.error("네이버페이 결제 취소 오류 : ", e);
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 결제 취소시 오류가 발생하였습니다.");
    	}
    	return rvo;
    }
    
    @Override
    public NaverPayCheckBodyTransRVO checkResultTrans(NaverPayTransSVO naverPayTransSVO) throws RestException {
    	NaverPayCheckBodyTransRVO rvo = null;
    	
    	try {
    		RestResponse<NaverPayCheckBodyTransRVO> restResponse = (RestResponse<NaverPayCheckBodyTransRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/naverpay/checkResultTrans", naverPayTransSVO, RestResponse.class, restUtil.getHeader()).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			rvo = objectMapper.convertValue(restResponse.getData(), NaverPayCheckBodyTransRVO.class);
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 현금영수증 조회 통신 에러 입니다.");
    		}
    	} catch (Exception e) {
    		LOG.error("네이버페이 현금영수증 조회 오류 : ", e);
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "네이버페이 현금영수증 조회시 오류가 발생하였습니다.");
    	}
    	return rvo;
    }
    
    public NaverPayProductCategoryRVO getNaverPayPrdCatetory(String prdLclsId, String prdMclsId, String prdSclsId, String prdDclsId) {
    	NaverPayProductCategoryRVO prdCt = new NaverPayProductCategoryRVO();
    	
    	prdCt.setCategoryType("PRODUCT");
		prdCt.setCategoryId("GENERAL");
		
    	if ("70".equals(prdLclsId)) {
    		if ("01".equals(prdMclsId)) {
    			if ("05".equals(prdSclsId)) {
    				prdCt.setCategoryType("ETC");
    	    		prdCt.setCategoryId("ETC");
    			} else {
    				prdCt.setCategoryType("BOOK");
    	    		prdCt.setCategoryId("GENERAL");
    			}
    		} else if ("02".equals(prdMclsId)) {
    			if ("02".equals(prdSclsId)) {
    				prdCt.setCategoryType("MUSIC");
    	    		prdCt.setCategoryId("CD");
    			} else {
    				prdCt.setCategoryType("MOVIE");
    	    		prdCt.setCategoryId("DVD");
    			}
    		} else if ("05".equals(prdMclsId)) {
    			if ("01".equals(prdSclsId) || "03".equals(prdSclsId)) {
    				prdCt.setCategoryType("TRAVEL");
    	    		prdCt.setCategoryId("DOMESTIC");
    			} else if ("04".equals(prdSclsId)) {
    				if ("01".equals(prdDclsId)) {
    					prdCt.setCategoryType("PLAY");
        	    		prdCt.setCategoryId("TICKET");
    				} else {
    					prdCt.setCategoryType("ETC");
        	    		prdCt.setCategoryId("ETC");
    				}
    				
    			} else {
    				prdCt.setCategoryType("TRAVEL");
    	    		prdCt.setCategoryId("OVERSEA");
    			}
    		} else if ("06".equals(prdMclsId)) {
    			if ("01".equals(prdSclsId)) {
    				if ("01".equals(prdDclsId) || "03".equals(prdDclsId) || "99".equals(prdDclsId)) {
    					prdCt.setCategoryType("PRODUCT");
        	    		prdCt.setCategoryId("CASHABLE");
    				} else if ("02".equals(prdDclsId)) { 
    					prdCt.setCategoryType("MOVIE");
        	    		prdCt.setCategoryId("TICKET");
    				} else if ("04".equals(prdDclsId)) { 
    					prdCt.setCategoryType("PLAY");
        	    		prdCt.setCategoryId("TICKET");
    				}
    			} 
    		} else if ("07".equals(prdMclsId)) {
    			if ("01".equals(prdSclsId)) {
    				prdCt.setCategoryType("INSURANCE");
    				if ("01".equals(prdDclsId) || "09".equals(prdDclsId) || "12".equals(prdDclsId) || "14".equals(prdDclsId) || "99".equals(prdDclsId)) {
        	    		prdCt.setCategoryId("ACCIDENT");
    				} else if ("02".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("CANCER");
    				} else if ("03".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("DENTIST");
    				} else if ("04".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("ANNUITY");
    				} else if ("05".equals(prdDclsId) || "10".equals(prdDclsId) || "11".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("SAVING");
    				} else if ("06".equals(prdDclsId) || "08".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("HEALTH");
    				} else if ("07".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("CHILD");
    				} else if ("13".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("DRIVER");
    				} else if ("15".equals(prdDclsId)) { 
        	    		prdCt.setCategoryId("CAR");
    				}
    			} else {
    				prdCt.setCategoryType("ETC");
            		prdCt.setCategoryId("ETC");
    			}
    		} else {
    			prdCt.setCategoryType("ETC");
        		prdCt.setCategoryId("ETC");
    		}
    	} else if ("75".equals(prdLclsId)) {
    		prdCt.setCategoryType("PRODUCT");
    		prdCt.setCategoryId("CASHABLE");
    	} else if ("90".equals(prdLclsId)) {
    		prdCt.setCategoryType("ETC");
    		prdCt.setCategoryId("ETC");
    	} 
       
        return prdCt;
    }
}
