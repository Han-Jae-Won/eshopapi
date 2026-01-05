package com.kth.nkshop.emc.cstord.web.service.impl;

import java.util.List;

import com.kth.nkshop.emtc.domain.ord.present.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.PresentOrderService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;

@Service("OrdPresentOrderServiceImpl")
public class PresentOrderServiceImpl implements PresentOrderService {
	/* Logger */
	private static final Logger orderLog = LoggerFactory.getLogger("order.PresentOrderSeviceImpl");
    private static final Logger LOG = LoggerFactory.getLogger(PresentOrderServiceImpl.class);
    
    @Autowired
    private RestUtil restUtil;

    @Autowired
    private ObjectMapper objectMapper;
    
    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;
    
    @Value("${api.dsp.url}")
	private String dspApiUrl;
	
     
    @Override
    public PresentOrderInfoRVO getPresentOrderInfo(PresentOrderSVO svo) throws RestException {
    	PresentOrderInfoRVO orderRvo = null;
    	
    	try {
            RestResponse<PresentOrderInfoRVO> restResponse = ((ResponseEntity<RestResponse<PresentOrderInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/main", svo, RestResponse.class, restUtil.getHeader())).getBody();
             
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	orderRvo = objectMapper.convertValue(restResponse.getData(), PresentOrderInfoRVO.class);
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
    	
    	return orderRvo;
    	
    }
    
    @Override
    public RestResponse<?> checkPossibleDelivery(ChangeDeliveryDetailSVO deliverySVO) throws RestException {
    	RestResponse<?> restResponse = new RestResponse<>();
    	try {
    		restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/checkPossibleDelivery", deliverySVO, RestResponse.class, restUtil.getHeader())).getBody();
    	} catch (ResourceAccessException e) {
    		if (e.getCause() instanceof RestException) {
    			throw (RestException) e.getCause();
    		} else {
    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    		}
    	} catch (Exception e) {
    		throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
    	}
    	return restResponse;
    }
    
    @Override
    public RestResponse<?> accept(PresentOrderDeliverySVO deliverySVO) throws RestException {
    	RestResponse<?> restResponse = new RestResponse<>();
        try {
            restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/accept", deliverySVO, RestResponse.class, restUtil.getHeader())).getBody();
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }
    
	@Override
	public RestResponse<?> refusal(MypageOrderClaimSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		svo.setCstPhone(SessionUtil.getCstPhone());
		
		try {
			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/refusal", svo, RestResponse.class, restUtil.getHeader())).getBody();
		} catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

		return restResponse;
	}

	@Override
	public ProductWithRelevantInfoRVO getProductInfo(ProductSVO svo) throws RestException {
		ProductWithRelevantInfoRVO rvo = null;
    	
    	try {
            RestResponse<ProductWithRelevantInfoRVO> restResponse = ((ResponseEntity<RestResponse<ProductWithRelevantInfoRVO>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/productInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
             
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	rvo = objectMapper.convertValue(restResponse.getData(), ProductWithRelevantInfoRVO.class);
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
	public DeliveryFeeInfoRVO getDeliveryFeeInfo (ProductSVO svo) throws RestException {
		DeliveryFeeInfoRVO rvo = null;
	
		try {
			RestResponse<DeliveryFeeInfoRVO> restResponse = ((ResponseEntity<RestResponse<DeliveryFeeInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/deliveryFeeInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				rvo = objectMapper.convertValue(restResponse.getData(), DeliveryFeeInfoRVO.class);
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
	public List<ProductWithRelevantInfoRVO> getPresentPrdStatus(ProductSVO svo) throws RestException {
		List<ProductWithRelevantInfoRVO> rvo = null;
    	
    	try {
            RestResponse<List<ProductWithRelevantInfoRVO>> restResponse = ((ResponseEntity<RestResponse<List<ProductWithRelevantInfoRVO>>>) restUtil.sendPOSTRestFul(dspApiUrl + "/product/getPresentPrdStatus", svo, RestResponse.class, restUtil.getHeader())).getBody();
             
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<ProductWithRelevantInfoRVO>>() {});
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
	public RestResponse<?> changeUntPrd(PresentOrderPrdSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		
		try {
			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/changeUntPrd", svo, RestResponse.class, restUtil.getHeader())).getBody();
		} catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

		return restResponse;
	}

	@Override
	public int resendSms(PresentOrderSVO svo) throws RestException {
		RestResponse<Integer> restResponse = new RestResponse<>();
		int resendCount = 0;
		
		try {
			restResponse = ((ResponseEntity<RestResponse<Integer>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/resendSms", svo, RestResponse.class, restUtil.getHeader())).getBody();
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				resendCount = restResponse.getData().intValue();
				LOG.info(">>>>>>>>>resendCount:>>>>>>>{}", resendCount);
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
		
		return resendCount;
	}
	
	@Override
	public PresentOrderSummaryRVO getPresentOrderSummaryInfo(PresentOrderSVO svo) throws RestException {
		PresentOrderSummaryRVO orderRvo = null;
    	
    	try {
            RestResponse<PresentOrderSummaryRVO> restResponse = ((ResponseEntity<RestResponse<PresentOrderSummaryRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getPresentOrderSummaryInfo", svo, RestResponse.class, restUtil.getHeader())).getBody();
             
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	orderRvo = objectMapper.convertValue(restResponse.getData(), PresentOrderSummaryRVO.class);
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
    	
    	return orderRvo;
	}

	@Override
	public List<PresentCardThemeRVO> getPresentCardThemeList(PresentCardThemeSVO svo) throws RestException {
		List<PresentCardThemeRVO> cardThemeList = null;

		try {
			RestResponse<List<PresentCardThemeRVO>> restResponse = ((ResponseEntity<RestResponse<List<PresentCardThemeRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getPresentCardThemeList", svo, RestResponse.class, restUtil.getHeader())).getBody();

			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				cardThemeList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<PresentCardThemeRVO>>() {});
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

		return cardThemeList;

	}


	@Override
    public List<PresentCardImageRVO> getPresentCardImgList(PresentCardImageSVO svo) throws RestException {
    	List<PresentCardImageRVO> cardImgList = null;
    	
        try {
        	 RestResponse<List<PresentCardImageRVO>> restResponse = ((ResponseEntity<RestResponse<List<PresentCardImageRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getPresentCardImgList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            
        	 if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
        		 cardImgList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<PresentCardImageRVO>>() {});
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

        return cardImgList;
    }
    
    @Override
	public String getPresentShortUrl(String ordId) throws RestException {
		String presentShorturl = null;
		
		try {
			RestResponse restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getPresentShortUrl", ordId, RestResponse.class, restUtil.getHeader())).getBody();
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				presentShorturl = restResponse.getData().toString();
				LOG.info(">>>>>>>>>presentShorturl:>>>>>>>{}", presentShorturl);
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
		
		return presentShorturl;
	}

	@Override
	public RestResponse<?> getSmsTemplate(PresentOrderSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();

		try {
			 restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getSmsTemplate", svo, RestResponse.class, restUtil.getHeader())).getBody();
		} catch (ResourceAccessException e) {
			if (e.getCause() instanceof RestException) {
				throw (RestException) e.getCause();
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return restResponse;
	}


	@Override
	public PresentOrderInfoRVO getAuthPhoneNumber(PresentOrderSVO svo) throws RestException {
		PresentOrderInfoRVO orderRvo = null;

		try {
			RestResponse<PresentOrderInfoRVO> restResponse = ((ResponseEntity<RestResponse<PresentOrderInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/present/getAuthPhoneNumber", svo, RestResponse.class, restUtil.getHeader())).getBody();

			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				orderRvo = objectMapper.convertValue(restResponse.getData(), PresentOrderInfoRVO.class);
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

		return orderRvo;

	}
}
