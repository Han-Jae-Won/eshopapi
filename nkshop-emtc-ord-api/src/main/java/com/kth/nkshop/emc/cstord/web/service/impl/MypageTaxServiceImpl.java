package com.kth.nkshop.emc.cstord.web.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.cstord.web.service.MypageTaxService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;

@Service("CstMypageTaxServiceImpl")
public class MypageTaxServiceImpl implements MypageTaxService {
	/* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(MypageTaxServiceImpl.class);
    
    @Autowired
    private RestUtil restUtil;
    
    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
	public BusinessInfoRVO getBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	BusinessInfoRVO rvo = null;
		try {
			RestResponse<BusinessInfoRVO> restResponse = ((ResponseEntity<RestResponse<BusinessInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/getBusinessInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				rvo = objectMapper.convertValue(restResponse.getData(), BusinessInfoRVO.class);
			}
		} catch (ResourceAccessException e) {
    		if (e.getCause() instanceof RestException) {
    			throw (RestException) e.getCause();
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}

		return rvo;
	}

    @Override
    public boolean insertBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	boolean status = false;
    	try {
    		RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/insertBusinessInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
    		
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public boolean updateBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	boolean status = false;
    	try {
    		RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/updateBusinessInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			status = true;
    		}
    		
    	} catch (ResourceAccessException e) {
    		if (e.getCause() instanceof RestException) {
    			throw (RestException) e.getCause();
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	return status;
    }
    
    
	@Override
	public PagingVO<MypageOrderRVO> getOrderTaxList(MypageOrderSVO svo) throws RestException {
		PagingVO<MypageOrderRVO> pageRvo = null;
		try {
			RestResponse<PagingVO<MypageOrderRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<MypageOrderRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/tax/searchOrderTaxList", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				pageRvo = objectMapper.convertValue(restResponse.getData(),
						new TypeReference<PagingVO<MypageOrderRVO>>() {
						});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return pageRvo;
	}
	
    @Override
    public boolean insertTax(TaxSVO svo) throws RestException {
    	boolean status = false;
    	try {
    		RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/insertTax", svo, RestResponse.class, restUtil.getHeader())).getBody();

			if ("AC004".equals(restResponse.getResultCode())) {
				throw new OrderErrorCodeException(restResponse.getResultCode(), restResponse.getResultMessage());
			}
			
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			status = true;
    		}
    		
    	} catch (OrderErrorCodeException e) {
        	throw new RestException(e.getErrorCode(), e.getErrorMsg());
        } catch (ResourceAccessException e) {
    		if (e.getCause() instanceof RestException) {
    			throw (RestException) e.getCause();
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	return status;
    }
    
    
	@Override
	public DealSttOrdBscInfoRVO getDealSttInfo(MypageOrderDetailSVO svo) throws ViewException {
		DealSttOrdBscInfoRVO rvo = null;
		try {
			RestResponse<DealSttOrdBscInfoRVO> restResponse = ((ResponseEntity<RestResponse<DealSttOrdBscInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/tax/getDealSttInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<DealSttOrdBscInfoRVO>() {
				});
			}
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof ViewException) {
				throw (ViewException) e.getCause();
			} else {
				throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}
}
