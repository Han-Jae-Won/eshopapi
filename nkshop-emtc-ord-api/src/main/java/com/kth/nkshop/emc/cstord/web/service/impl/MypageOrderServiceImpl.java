/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emc.cstord.web.service.PromotionService;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.OrderDetailResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.*;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


/**
 * [class 설명]
 *
 * @author choijinu
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * 
 * @since 2019.03.21.
 */
@Service("OrdMypageOrderServiceImpl")
public class MypageOrderServiceImpl implements MypageOrderService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageOrderServiceImpl.class);

	@Autowired
	private RestUtil restUtil;

	/* Api 호출 URL */
	@Value("${api.custord.url}")
	private String ordApiUrl;

	@Autowired
	private PromotionService promotionService;
	
	@Autowired
    private ProductService productService;
    
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	TempOrderMapper tempOrderMapper;
	/**
	 * 주문/배송조회 리스트 조회 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getOrderList(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO)
	 */
	@Override
	public PagingVO<MypageOrderRVO> getOrderList(MypageOrderSVO svo) throws RestException {
		PagingVO<MypageOrderRVO> pageRvo = null;
		try {
			RestResponse<PagingVO<MypageOrderRVO>> restResponse = ((ResponseEntity<RestResponse<PagingVO<MypageOrderRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/searchOrderList", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				pageRvo = objectMapper.convertValue(restResponse.getData(),new TypeReference<PagingVO<MypageOrderRVO>>() {});
				
	            
	            // E쿠폰, 선물하기, 상담상품, 비회원은 제외
	            for (MypageOrderRVO moRVO : pageRvo.getList()) {
	            	for (MypageOrderProductRVO prdRVO : moRVO.getProductList()) {
	            		// KSHOPSR-9229 상품옵션여부 조회
		            	String changeOptionPssYn = CodeConstants.YN_N;

//						if (svo.isLoginYn() && !CommonConstants.ORDER_TYPE_PRESENT.equals(moRVO.getOrderType()) && ("01".equals(svo.getSchOrdType()) || "00".equals(svo.getSchOrdType()))) {
            			if (svo.isLoginYn() && !CommonConstants.ORDER_TYPE_PRESENT.equals(moRVO.getOrderType()) && "01".equals(moRVO.getOrdType())) {
	            			UnitProductListSVO updSVO = new UnitProductListSVO();
	    	                updSVO.setDpPrdId(prdRVO.getDpPrdId());
	    	                updSVO.setPackproduct(false);
	    	                
	    	                List<UnitProductWithStockParentRVO> prdList = productService.findOptionList(updSVO);
	    	                
	    	                if (prdList != null && prdList.size() > 0) {
	    	                	
	    	                	for (UnitProductWithStockParentRVO unt : prdList) {
	    	                		if (unt.getUnitList() != null && unt.getUnitList().size() > 1) {
	    	                			changeOptionPssYn = CodeConstants.YN_Y;
	    	                			break;
	    	                		}
	    	                	}
	    	                }
	    	                
	            			
	    	                
	    	                
	    	                List<MypageOrderProductRVO> gfList = prdRVO.getGfList();
	    	                if (gfList != null && gfList.size() > 0) {
	    	                    for (MypageOrderProductRVO gfItem : gfList) {
	    	                        UnitProductListSVO gfUpdSVO = new UnitProductListSVO();
	    	                        gfUpdSVO.setDpPrdId(gfItem.getDpPrdId());
	    	                        gfUpdSVO.setPackproduct(false);
	    	                        
	    	                        String gfChangeOptionPssYn = CodeConstants.YN_N;
	    	                        List<UnitProductWithStockParentRVO> gfPrdList = productService.findOptionList(gfUpdSVO);
	    	                        
	    	                        if (gfPrdList != null && gfPrdList.size() > 0) {
	    	                            for (UnitProductWithStockParentRVO unt : gfPrdList) {
	    	                                if (unt.getUnitList() != null && unt.getUnitList().size() > 1) {
	    	                                    gfChangeOptionPssYn = CodeConstants.YN_Y;
	    	                                    break;
	    	                                }
	    	                            }
	    	                        }
	    	                        
	    	                        gfItem.setChangeOptionPssYn(gfChangeOptionPssYn); // 각 사은품별로 설정
	    	                    }
	    	                }

            			}
		            		
    	                prdRVO.setChangeOptionPssYn(changeOptionPssYn);
    	                
    	                // 상품옵션이 1depth,2depth 차례차례 등록이 되지 않고 1depth:단일옵션, 2depth:블랙 이런식으로 등록되어진 상품이 존재
    		            // 이런경우 옵션변경시 선택된 상품의 옵션을 select할수가 없게됨 
    		            if (CodeConstants.YN_Y.equals(changeOptionPssYn)) {
    		            	 StringBuilder selectUntDtlId = new StringBuilder();
    		            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl1Nm()) && !"단일상품".equals(prdRVO.getUntDtl1Nm()) && !"없음".equals(prdRVO.getUntDtl1Nm())) {
    		            		 selectUntDtlId.append(prdRVO.getUntDtl1Nm()).append(",");
    		                 }
    		            	 
    		            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl2Nm()) && !"단일상품".equals(prdRVO.getUntDtl2Nm()) && !"없음".equals(prdRVO.getUntDtl2Nm())) {
    		            		 selectUntDtlId.append(prdRVO.getUntDtl2Nm()).append(",");
    		                 }
    		            	 
    		            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl3Nm()) && !"단일상품".equals(prdRVO.getUntDtl3Nm()) && !"없음".equals(prdRVO.getUntDtl3Nm())) {
    		            		 selectUntDtlId.append(prdRVO.getUntDtl3Nm()).append(",");
    		                 }
    		            	 
    		            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl4Nm()) && !"단일상품".equals(prdRVO.getUntDtl4Nm()) && !"없음".equals(prdRVO.getUntDtl4Nm())) {
    		            		 selectUntDtlId.append(prdRVO.getUntDtl4Nm()).append(",");
    		                 }
    		            	 
    		            	 if(StringUtils.isNotEmpty(prdRVO.getEtcUntVal())) {
                                 if(!StringUtils.removeEnd(selectUntDtlId.toString(), "/").equals(prdRVO.getEtcUntVal())) {
                                	 selectUntDtlId.append(prdRVO.getEtcUntVal());
                                 }
                             }
    		            	 
    		            	 if(!StringUtils.isEmpty(StringUtils.removeEnd(selectUntDtlId.toString(), ","))) {
    		            		 prdRVO.setSelectUntDtlId(StringUtils.removeEnd(selectUntDtlId.toString(), ","));
    		            	 }
    		            }
	            		
	            	}
	            }
	    	}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return pageRvo;
	}

	/**
	 * 상세주문내역 조회 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#getOrderDetail(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO)
	 */
	@Override
	public MypageOrderRVO getOrderDetail(MypageOrderDetailSVO svo) throws ViewException {
		MypageOrderRVO rvo = null;
		try {
			RestResponse<MypageOrderRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderDetail", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRVO>() {
				});
				
				// 옵션변경 노출되는 화면만 조회되도록 수정 
            	if (StringUtils.isNotEmpty(svo.getOrderPayCtlType()) && "optionChange".equals(svo.getOrderPayCtlType())) {
					// E쿠폰, 선물하기, 상담상품, 비회원은 제외(E쿠폰,상담상품은 화면에서 버튼 미노출처리)
		            for (MypageOrderProductRVO prdRVO : rvo.getProductList()) {
		        
		            	// KSHOPSR-9229 상품옵션여부 조회
		            	String changeOptionPssYn = CodeConstants.YN_N;
		            	
	        			if (svo.isLoginYn() && !CommonConstants.ORDER_TYPE_PRESENT.equals(rvo.getOrderType()) && !"OLDGIFT".equals(rvo.getOrderType())) {
	            			UnitProductListSVO updSVO = new UnitProductListSVO();
	    	                updSVO.setDpPrdId(prdRVO.getDpPrdId());
	    	                updSVO.setPackproduct(false);
	    	                
	    	                List<UnitProductWithStockParentRVO> prdList = productService.findOptionList(updSVO);
	    	                
	    	                if (prdList != null && prdList.size() > 0) {
	    	                	
	    	                	for (UnitProductWithStockParentRVO unt : prdList) {
	    	                		if (unt.getUnitList() != null && unt.getUnitList().size() > 1) {
	    	                			changeOptionPssYn = CodeConstants.YN_Y;
	    	                			break;
	    	                		}
	    	                	}
	    	                }
	        			}
		            	
	        			prdRVO.setChangeOptionPssYn(changeOptionPssYn);
		                
		                // 상품옵션이 1depth,2depth 차례차례 등록이 되지 않고 1depth:단일옵션, 2depth:블랙 이런식으로 등록되어진 상품이 존재
			            // 이런경우 옵션변경시 선택된 상품의 옵션을 select할수가 없게됨 
			            if (CodeConstants.YN_Y.equals(changeOptionPssYn)) {
			            	 StringBuilder selectUntDtlId = new StringBuilder();
			            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl1Nm()) && !"단일상품".equals(prdRVO.getUntDtl1Nm()) && !"없음".equals(prdRVO.getUntDtl1Nm())) {
			            		 selectUntDtlId.append(prdRVO.getUntDtl1Nm()).append(",");
			                 }
			            	 
			            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl2Nm()) && !"단일상품".equals(prdRVO.getUntDtl2Nm()) && !"없음".equals(prdRVO.getUntDtl2Nm())) {
			            		 selectUntDtlId.append(prdRVO.getUntDtl2Nm()).append(",");
			                 }
			            	 
			            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl3Nm()) && !"단일상품".equals(prdRVO.getUntDtl3Nm()) && !"없음".equals(prdRVO.getUntDtl3Nm())) {
			            		 selectUntDtlId.append(prdRVO.getUntDtl3Nm()).append(",");
			                 }
			            	 
			            	 if(StringUtils.isNotEmpty(prdRVO.getUntDtl4Nm()) && !"단일상품".equals(prdRVO.getUntDtl4Nm()) && !"없음".equals(prdRVO.getUntDtl4Nm())) {
			            		 selectUntDtlId.append(prdRVO.getUntDtl4Nm()).append(",");
			                 }
			            	 
			            	 if(StringUtils.isNotEmpty(prdRVO.getEtcUntVal())) {
	                             if(!StringUtils.removeEnd(selectUntDtlId.toString(), "/").equals(prdRVO.getEtcUntVal())) {
	                            	 selectUntDtlId.append(prdRVO.getEtcUntVal());
	                             }
	                         }
			            	 
			            	 if(!StringUtils.isEmpty(StringUtils.removeEnd(selectUntDtlId.toString(), ","))) {
			            		 prdRVO.setSelectUntDtlId(StringUtils.removeEnd(selectUntDtlId.toString(), ","));
			            	 }
			            }
	            	}
	            }

				//tmpOrdSeq 추가 : 주문 완료페이지 내에서 뒤로 가기시 필요
				try {
					rvo.setTmpOrdSeq(tempOrderMapper.selectCurrTempOrderSeq(svo.getOrdId()));
				} catch(Exception e) {
					LOG.warn("{}", e);
				}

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

	/**
	 * 주문/배송조회 상태별 주문건수 조회
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#getOrderStatusCount(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO)
	 */
	@Override
	public MypageOrderStatusRVO getOrderStatusCount(MypageOrderStatusSVO svo) throws ViewException {
		MypageOrderStatusRVO rvo = null;
		try {
			@SuppressWarnings("unchecked")
			RestResponse<MypageOrderStatusRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderStatusRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderStatusCount", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderStatusRVO>() {
				});
			} else {
				throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "주문/배송조회 상태별 주문건수 조회가 실패되었습니다.");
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

	/**
	 * 취소/교환  CS분류관리마스터 조회 [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getClaimReasonCode(String)
	 */
	@Override
	public List<MypageCodeRVO> getClaimReasonCode(String csTpCd) throws ViewException {
		List<MypageCodeRVO> rvo = null;
		try {
			RestResponse<List<MypageCodeRVO>> restResponse = ((ResponseEntity<RestResponse<List<MypageCodeRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getClaimReasonCode", csTpCd, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<MypageCodeRVO>>() {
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

	/**
	 * 주문취소 취소/반품 환불금액 조회
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#getOrderRefundAmt(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public MypageOrderRefundRVO getOrderRefundAmt(MypageOrderClaimSVO svo) throws RestException {
		MypageOrderRefundRVO rvo = null;
		try {
			RestResponse<MypageOrderRefundRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderRefundRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderRefundAmt", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRefundRVO>() {
				});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}

	/**
	 * 주문취소 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setOrderCancel(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public Boolean setOrderCancel(MypageOrderClaimSVO svo) throws RestException {
		boolean status = false;

		svo.setCstPhone(SessionUtil.getCstPhone());
		
		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/setOrderCancel", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
			// KSHOPSR-3327 PG 결제 취소 오류시 오류코드값 받아서 Exception 처리 
			if (CodeConstants.ORDER_CANCEL_ERR_CD.equals(restResponse.getResultCode())) {
				throw new OrderErrorCodeException(CodeConstants.ORDER_CANCEL_ERR_CD, restResponse.getResultMessage());
			}
			
			if ("AC002".equals(restResponse.getResultCode()) || "AC003".equals(restResponse.getResultCode())) {
				throw new OrderErrorCodeException(restResponse.getResultCode(), restResponse.getResultMessage());
			}
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}  
		} catch (OrderErrorCodeException e) {
			throw new RestException(e.getErrorCode(), e.getErrorMsg());
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return status;
	}

	/**
	 * 반품신청 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setOrderReturn(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public Boolean setOrderReturn(MypageOrderClaimSVO svo) throws RestException {
		boolean status = false;

		svo.setCstPhone(SessionUtil.getCstPhone());
		
		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/setOrderReturn", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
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

	/**
	 * 상담수정 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setCounselModify(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public Boolean setCounselModify(MypageOrderClaimSVO svo) throws RestException {
		boolean status = false;

		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/setCounselModify", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return status;
	}

	/**
	 * 상담취소 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setCounselCancel(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public Boolean setCounselCancel(MypageOrderClaimSVO svo) throws RestException {
		boolean status = false;

		svo.setCstEmail(SessionUtil.getCstEmail());
        svo.setCstNm(SessionUtil.getCstNm());
        svo.setCstPhone(SessionUtil.getCstPhone());
		
		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/setCounselCancel", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				status = true;
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return status;
	}

	/**
	 * E쿠폰 상태 조회
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#getEcouponStatus(com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO)
	 */
	@Override
	public RestResponse<?> getEcouponStatus(EcouponStatusSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/ecoupon/getEcouponStatus", svo, RestResponse.class, restUtil.getHeader())).getBody();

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

	/**
	 * E쿠폰 재전송
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setOrderEcpnResend(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO)
	 */
	@Override
	public RestResponse<ResendECouponRVO> setOrderEcpnResend(ResendECouponSVO svo) throws RestException {
		RestResponse<ResendECouponRVO> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<ResendECouponRVO>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/resendECoupon", svo, RestResponse.class, restUtil.getHeader())).getBody();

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

	/**
	 * 상세주문내역 e쿠폰 재전송
	 *
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 *
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setOrderEcpnResend(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO)
	 */
	@Override
	public RestResponse<ResendECouponRVO> setOrderDetailEcpnResend(OrderDetailResendECouponSVO svo) throws RestException {
		RestResponse<ResendECouponRVO> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<ResendECouponRVO>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/orderDetailResendECoupon", svo, RestResponse.class, restUtil.getHeader())).getBody();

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

	/**
	 * e쿠폰 반품신청 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setOrderEcpnReturn(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ReturnECouponSVO)
	 */
	@Override
	public Boolean setOrderEcpnReturn(MypageOrderClaimSVO svo) throws RestException {
		boolean status = false;
		
        svo.setCstEmail(SessionUtil.getCstEmail());
        svo.setCstNm(SessionUtil.getCstNm());
        svo.setCstPhone(SessionUtil.getCstPhone());
        
		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/setOrderEcpnReturn", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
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

	/**
	 * 비회원 주문조회 로그인
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#getGuestOrder(com.kth.nkshop.emtc.domain.cst.mypage.order.GuestOrderSVO)
	 */
	@Override
	public RestResponse<MypageOrderRVO> getGuestOrder(GuestOrderSVO svo) throws RestException {
		RestResponse<MypageOrderRVO> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<MypageOrderRVO>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/getGuestOrder", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				MypageOrderRVO rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderRVO>() {});
				if(rvo != null && StringUtils.isNotEmpty(rvo.getCstId())) {
                    SessionUtil.setCstId(rvo.getCstId());
                    SessionUtil.setGuestCstId(rvo.getCstId()); // 비회원용 cstId 추가
                    SessionUtil.setCstPstnTpCd("00"); // 고객지위구분코드 SessionUtil에 설정 "00" : 비회원
                };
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

		return restResponse;
	}

	/**
	 * 결제수단변경 금액 계산
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#checkPayChange(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO)
	 */
	@Override
	public Boolean checkPayChange(@Valid MypagePayChangeSVO svo) throws RestException {
		// todo 카드 프로모션 체크
		// 카드 즉시 할인만 체크 한다.
		// 그리고 할부인지 체크 한다.
		//
		boolean status = true;

		for (String prdId : svo.getPrdIdList()) {
			PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
			promotionTargetSVO.setPrdId(prdId);
			promotionTargetSVO.setSlMdaTpCd(svo.getSlMdaTpCd());
			promotionTargetSVO.setLmsmDsnYn(StringUtils.defaultString(svo.getInttMmsYn(), "Y"));
			promotionTargetSVO.setServiceChannel(svo.getServiceChannel());
			promotionTargetSVO.setAppKind(svo.getAppKind());
			promotionTargetSVO.setDeviceType(svo.getDeviceType());

			PromotionResponse promoRtnVo = promotionService.getPromotion(promotionTargetSVO);

			// 5. 카드 추가혜택(청구할인 or 카드할인) 40 : 가격 중복 할인
			if (promoRtnVo.getCardDiscountList() != null && promoRtnVo.getCardDiscountList().size() > 0) {
				for (CardRVO proCVo : promoRtnVo.getCardDiscountList()) {
					if ("20".equals(proCVo.getAllCardEventTpCd())) {// 20 : 즉시할인
						if (proCVo.getCrcCtlId().equals(svo.getCardCode())) {
							LOG.debug(" 사용하지 않는것 같은 메소드");
						}
					}
				}
			}
		}
		return status;
	}

	@Override
	public MypageOrderCashReceiptRVO getOrderReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		MypageOrderCashReceiptRVO rvo = null;
		try {
			RestResponse<MypageOrderCashReceiptRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderCashReceiptRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getOrderReceipt", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderCashReceiptRVO>() {});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}
	
	@Override
	public MypageOrderCashReceiptRVO showCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		MypageOrderCashReceiptRVO rvo = null;
		try {
			RestResponse<MypageOrderCashReceiptRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderCashReceiptRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/showCashReceipt", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderCashReceiptRVO>() {});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}

	@Override
	public MypageOrderInfoReceiptRVO showDetailCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		MypageOrderInfoReceiptRVO rvo = null;
		try {
			RestResponse<MypageOrderInfoReceiptRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderInfoReceiptRVO>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/showDetailCashReceipt", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderInfoReceiptRVO>() {});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return rvo;
	}

	/**
	 * 현금영수증 수정 처리
	 * 
	 * [메소드 설명] [params 설명] [return 설명] [throws 설명]
	 * 
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageOrderService#setCounselCancel(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptSVO)
	 */
	@Override
	public Boolean modifyCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		boolean status = false;

		try {
			@SuppressWarnings("unchecked")
			RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/modifyCashReceipt", svo, RestResponse.class, restUtil.getHeader()))
							.getBody();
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
	
	/**
	 * 주문/배송조회 건수 조회
	 * @author soom1021
	 * @since 2019. 8. 30.
	 * @return
	 * @throws RestException
	 */
    @SuppressWarnings("unchecked")
	@Override
	public String searchOrderCount() throws RestException {
    	String orderCountStr = "0";
    	int orderCount = 0;
    	
    	if(SessionUtil.getCstId() == null) {
    		return orderCountStr;
    	}
		
    	MypageOrderStatusRVO statusRvo = null;
    	
        Date now = new Date();
        Calendar mon = Calendar.getInstance();
        mon.add(Calendar.MONTH , -1);
        
        MypageOrderStatusSVO svo = new MypageOrderStatusSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        svo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        
		try {
			RestResponse<MypageOrderStatusRVO> restResponse = ((ResponseEntity<RestResponse<MypageOrderStatusRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/searchOrderCount", svo, RestResponse.class, restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				statusRvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<MypageOrderStatusRVO>(){});
				orderCount = Integer.parseInt(statusRvo.getStsCnt1())+Integer.parseInt(statusRvo.getStsCnt2())+Integer.parseInt(statusRvo.getStsCnt3())+Integer.parseInt(statusRvo.getStsCnt4());
				if (orderCount > 99) {
					orderCountStr = "99+";
				}else {
					orderCountStr = Integer.toString(orderCount);
				}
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

        return orderCountStr;
	}
    
    /**
     * 개인통관부호 수정 처리
     * 
     */
    @Override
    public Boolean modifyIndvIhrtCuclMark(MypageOrderDetailSVO svo) throws RestException {
        boolean status = false;

        try {
            @SuppressWarnings("unchecked")
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(
                    ordApiUrl + "/mypage/order/modifyIndvIhrtCuclMark", svo, RestResponse.class, restUtil.getHeader()))
                            .getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public void getReturnClaimReasonCode(MypageOrderRVO rvo) throws ViewException {
    	
		List<String> prdCodeList = new ArrayList<>();
		String csErrMsg = "해당 주문의 반품 신청은 당사 고객센터(1899-2211)로 문의 부탁 드립니다.";
		
    	if (rvo == null || CollectionUtils.isEmpty(rvo.getProductList())) {
    		throw new ViewException("csErr500", csErrMsg);
    	}	
	
    	for (MypageOrderProductRVO prdRVO : rvo.getProductList()) {
			prdCodeList.add(prdRVO.getPrdId());
		}
        
		MypageOrderClaimCodeSVO claimSVO = new MypageOrderClaimCodeSVO();
		claimSVO.setCsTpCd("30"); // 반품 
		claimSVO.setPrdList(prdCodeList);
		
		List<MypagePrdClaimCodeList> codeClaimList = null;
		try {
			codeClaimList = getClaimReasonCodeDetailList(claimSVO);	
		} catch (RestException e) {
    		throw new ViewException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		
		if (CollectionUtils.isEmpty(codeClaimList)) {
			throw new ViewException("csErr500", csErrMsg);
		}
		
		for (MypagePrdClaimCodeList code : codeClaimList) {
			for (MypageOrderProductRVO prdRVO : rvo.getProductList()) {
				if (code.getPrdId().equals(prdRVO.getPrdId())) {
					prdRVO.setClaimCodeList(code.getClaimCodeList());
				}
			}
		}
		
    	// 상품마다 반품코드가 모두 들어있는지 확인
    	for (MypageOrderProductRVO prdCheckRVO : rvo.getProductList()) {
    		if (CollectionUtils.isEmpty(prdCheckRVO.getClaimCodeList())) {
    			throw new ViewException("csErr500", csErrMsg);
    		}
    	}
    }

    @Override
    public List<MypagePrdClaimCodeList> getClaimReasonCodeDetailList(MypageOrderClaimCodeSVO svo) throws RestException {
    	List<MypagePrdClaimCodeList> rvo = null;
		try {
			RestResponse<List<MypagePrdClaimCodeList>> restResponse = ((ResponseEntity<RestResponse<List<MypagePrdClaimCodeList>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/mypage/order/getClaimReasonCodeDetailList", svo, RestResponse.class,restUtil.getHeader())).getBody();
			
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<MypagePrdClaimCodeList>>() {});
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

	/**
	 * e쿠폰 발송실패 목록 조회
	 *
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getFailSMSList(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO)
	 */
	@Override
	public RestResponse<PagingVO<MypageFailSmsRVO>> getFailSMSList(MypageOrderSVO svo) throws RestException {
		PagingVO<MypageFailSmsRVO> pageRvo = null;
		RestResponse<PagingVO<MypageFailSmsRVO>> restResponse = null;
		try {
			restResponse = ((ResponseEntity<RestResponse<PagingVO<MypageFailSmsRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getFailSMSList", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				pageRvo = objectMapper.convertValue(restResponse.getData(),new TypeReference<PagingVO<MypageFailSmsRVO>>() {});
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return restResponse;
	}

	/**
	 * 기프티쇼 상품 발송 실패 엑셀다운로드 리스트
	 *
	 * @see com.kth.nkshop.emc.cstord.web.service.MypageService#getFailSMSExcelList(com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO)
	 */
	@Override
	public RestResponse<List<MypageFailSmsRVO>> getFailSMSExcelList(MypageOrderDetailSVO svo) throws RestException {
		RestResponse<List<MypageFailSmsRVO>> restResponse = null;
		try {
			restResponse = ((ResponseEntity<RestResponse<List<MypageFailSmsRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/getFailSMSExcelList", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}

		return restResponse;
	}
	
	/**
     * 주문상품의 프로모션 정보 설정
     * 
     * @param ordVo
     * @return
     * @throws Exception
     * @throws RestException
     */
    private PromotionResponse getPromotion(OrderSheetProductRVO orderSheetProductRvo, boolean isLogin) throws RestException {
    	HttpServletRequest request = CommonUtil.getHttpServletRequest();

    	String payboocYn = CodeConstants.YN_N;		
        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
        promotionTargetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        promotionTargetSVO.setPrdId(orderSheetProductRvo.getPrdId()); // 전시상품기준으로 프로모션 조회
        String device = "EC".equals(StringUtil.defaultString(DeviceUtil.getDevice(request), "MC"))?"EC":"MC";
        if ("EC".equals(device)) {
        	promotionTargetSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_61);
        	promotionTargetSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_WEB);
        } 
        else {
        	promotionTargetSVO.setSlMdaTpCd(CodeConstants.SL_MDA_TP_CD_65);
        	promotionTargetSVO.setOrdMdaTpCd(CodeConstants.ORD_MDA_CD_MOB);
        }
        promotionTargetSVO.setLmsmDsnYn("N");
        promotionTargetSVO.setOrdQty(orderSheetProductRvo.getOrdQty());
        promotionTargetSVO.setAllCoId(orderSheetProductRvo.getAllCoId());
        if(isLogin) {
            promotionTargetSVO.setCstId(orderSheetProductRvo.getCstId());
            promotionTargetSVO.setCstGdTpCd(orderSheetProductRvo.getCstGdTpCd());
        }
        promotionTargetSVO.setPayboocYn(payboocYn);
        promotionTargetSVO.setServiceChannel(orderSheetProductRvo.getServiceChannel());
        promotionTargetSVO.setAppKind(orderSheetProductRvo.getAppKind());
        
        PromotionResponse promoRtnVo = promotionService.getPromotion(promotionTargetSVO);
        
        return promoRtnVo;
    }
	/**
	 * 결제수단변경 현금영수증 조회
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public RestResponse<List<MypageOrderInfoReceiptRVO>> selectOrderCashReceipt(MypageOrderCashReceiptSVO svo) throws RestException {
		RestResponse<List<MypageOrderInfoReceiptRVO>> restResponse = null;
		try {
			restResponse = ((ResponseEntity<RestResponse<List<MypageOrderInfoReceiptRVO>>>) restUtil
					.sendPOSTRestFul(ordApiUrl + "/mypage/order/selectOrderCashReceipt", svo, RestResponse.class,
							restUtil.getHeader())).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			}
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
		}
		return restResponse;
	}

	/**
	 * 반품취소 처리
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public RestResponse<?> saveOrderReturnCancel(MypageOrderClaimSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/saveOrderReturnCancel", svo, RestResponse.class, restUtil.getHeader())).getBody();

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

    /**
     * 반품 배송 현황 조회
     *
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<MypageOrderDeliveryDetailsRVO> getOrderReturnDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        RestResponse<MypageOrderDeliveryDetailsRVO> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<MypageOrderDeliveryDetailsRVO>>) restUtil.sendPOSTRestFul(
                    ordApiUrl + "/mypage/order/getOrderReturnDeliveryInfo", svo, RestResponse.class, restUtil.getHeader()
            )).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }

    /**
     * 교환 배송 현황 조회
     * @param svo
     * @return
     * @throws RestException
     */
    @Override
    public RestResponse<MypageOrderDeliveryDetailsRVO> getOrderExchangeDeliveryInfo(MypageOrderDeliveryStatusInfoSVO svo) throws RestException {
        RestResponse<MypageOrderDeliveryDetailsRVO> restResponse = null;
        try {
            restResponse = ((ResponseEntity<RestResponse<MypageOrderDeliveryDetailsRVO>>) restUtil.sendPOSTRestFul(
                    ordApiUrl + "/mypage/order/getOrderExchangeDeliveryInfo", svo, RestResponse.class, restUtil.getHeader()
            )).getBody();
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return restResponse;
    }

	/**
	 * e쿠폰 예약발송일시 수정
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public RestResponse<?> updateReserveDate(MypageECouponDateSVO svo) throws RestException {
		RestResponse<?> restResponse = new RestResponse<>();
		try {

			restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(
					ordApiUrl + "/mypage/order/updateReserveDate", svo, RestResponse.class, restUtil.getHeader())).getBody();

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
}
