package com.kth.nkshop.emc.cstord.web.service.impl;

import static com.kth.nkshop.emc.cstord.web.util.ServletUtil.getOriginHeader;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.exception.RestExpiredException;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayCommonSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayMethodRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossAccountCheckSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.util.UserInfoService;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emc.cstord.web.service.ProductService;
import com.kth.nkshop.emc.cstord.web.service.PromotionService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.UnitProductWithStockParentRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CardRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliverFeeSumRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO;
import com.kth.nkshop.emtc.domain.ord.order.CardCodeVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderCstPayMnsRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsCardCodeRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsDetailRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderInttMmsSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderMyDupCouponListRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderPromoRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSelectCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.ProductPaymentPSSRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponAmtProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderMastSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderPromoVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSelectCouponSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderChangeCstIdSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchRVO;

@Service("OrdOrderSheetServiceImpl")
public class OrderSheetServiceImpl implements OrderSheetService {
    private static final Logger orderLog = LoggerFactory.getLogger("order.OrderSheetServiceImpl");

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(OrderSheetServiceImpl.class);

    @Autowired
    private RestUtil restUtil;

    /* Api 호출 URL */
    @Value("${api.custord.url}")
    private String ordApiUrl;

    /* Api 호출 URL */
    @Value("${order.sheet.timeout}")
    private String orderSheetTimeout;



    @Value("${img.root.path[0]}") // TODO: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
    private String tobeImageHost;

    @Value("${img.root.asis.domain}")
    private String asisImageHost;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    private UserInfoService userInfoService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    StaticUrlManager staticUrlManager;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public HashMap<String, Object> addTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException {
        HashMap<String, Object> returnMap = null;
        try {
            RestResponse<HashMap<String, Object>> restResponse = ((ResponseEntity<RestResponse<HashMap<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/addTempOrder", tempOrderMastSVO, RestResponse.class, restUtil.getHeader())).getBody();

            // 사은품 관련 오류 (상품상세 refresh처리를 위해 코드구분)
            if ("1001".equals(restResponse.getResultCode())) {
                throw new OrderErrorCodeException("1001", restResponse.getResultMessage());
            }

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = restResponse.getData();
                if(StringUtil.isEmpty(SessionUtil.getCstId()) && StringUtil.isNotEmpty(tempOrderMastSVO.getCstIfyVal())) {
                    returnMap.put("tmpVar", tempOrderMastSVO.getCstIfyVal());
                }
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
        return returnMap;
    }

    @Override
    public HashMap<String, Object> addTempOrderGiftishow(TempOrderMastSVO tempOrderMastSVO) throws RestException {
        HashMap<String, Object> returnMap = null;
        try {
            RestResponse<HashMap<String, Object>> restResponse = ((ResponseEntity<RestResponse<HashMap<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/addTempOrderGiftishow", tempOrderMastSVO, RestResponse.class, restUtil.getHeader())).getBody();

            // 사은품 관련 오류 (상품상세 refresh처리를 위해 코드구분)
            if ("1001".equals(restResponse.getResultCode())) {
                throw new OrderErrorCodeException("1001", restResponse.getResultMessage());
            }

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = restResponse.getData();
                if(StringUtil.isEmpty(SessionUtil.getCstId()) && StringUtil.isNotEmpty(tempOrderMastSVO.getCstIfyVal())) {
                    returnMap.put("tmpVar", tempOrderMastSVO.getCstIfyVal());
                }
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
        return returnMap;
    }

    @Override
    public OrderSheetRVO getOrderSheet(OrderSheetSVO svo, Boolean isLogin, StaticUrlManager staticUrlManager) throws RestException {

        OrderSheetRVO orderSheetRVO = null;
        boolean wrbcYn = false;
        List<Boolean> wrbcYnList = new ArrayList<Boolean>();

        List<OrderSheetProductRVO> samePrdList = new ArrayList<>();  //주문수량이 여러개일 경우 1개씩 저장하기 때문에 화면에 보여주기 위해서는 같은 unt_prd_id일 경우 합쳐서 화면에 보여준다

        List<String> containsPrdList = new ArrayList<String>();  //중복제거를 위한 string list. vo list는 contains가 안됨

        svo.setExempYn(SessionUtil.getEmYn());

        try {
            RestResponse<OrderSheetRVO> restResponse = ((ResponseEntity<RestResponse<OrderSheetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getTempOrder", svo, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                orderSheetRVO = objectMapper.convertValue(restResponse.getData(), OrderSheetRVO.class);

                long diffSec = ((new Date()).getTime() - orderSheetRVO.getInstDtm().getTime()) / (1000 * 60);
                if (diffSec >= Long.parseLong(StringUtils.defaultString(orderSheetTimeout,"10"))) {
                    throw new RestExpiredException(HttpStatus.INTERNAL_SERVER_ERROR, "이용 가능시간이 초과되었습니다.");
                }

                // 적립금만 사용가능한 상품인지 여부.
                ProductPaymentPSSRVO productPaymentPSSRVO = orderSheetRVO.getProductPaymentPSS();

                if(productPaymentPSSRVO != null && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlAll()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlBank()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlCard())
                		&& CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlHp()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlKbank()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlKko())
                		&& CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlSp()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlVbank()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlNaverpay())
                		&& (CodeConstants.YN_Y.equals(productPaymentPSSRVO.getCtlPointmoney()) || CodeConstants.YN_Y.equals(productPaymentPSSRVO.getCtlAlphaPoint()))
                        && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlToss()) && CodeConstants.YN_N.equals(productPaymentPSSRVO.getCtlPayco())) {
                	orderSheetRVO.setPointMoneyOnlyYn("Y");
                }else {
                	orderSheetRVO.setPointMoneyOnlyYn("N");
                }

                //이미지 경로 변경
                if (staticUrlManager != null) {
                	OrderUtil.decideImageHost(orderSheetRVO.getOrderProductList(), staticUrlManager);
                }

                if (orderSheetRVO != null && orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0 && !CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetRVO.getOrderSheetType())) {
                    //배송비  계산 기본 정보 세팅
                    DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO();
                    List<DeliveryFeeProductSVO> deliveryFeeProductList = new ArrayList<>();
                    if(orderSheetRVO.getAddress() != null && orderSheetRVO.getAddress().getCstDlvAddrId() != null){
                    	orderSheetRVO.getAddress().setMaskingCngNm(StringUtil.getMaskingCstNm(orderSheetRVO.getAddress().getCngNm()));
                    	orderSheetRVO.getAddress().setMaskingCngMblTelNo(StringUtil.maskingReceiptCPNum(orderSheetRVO.getAddress().getCngMblTelofTelNo()+""+orderSheetRVO.getAddress().getCngMblEchTelNo()));
                    	orderSheetRVO.getAddress().setMaskingRnmBscAddr(StringUtil.maskingBscAddr(orderSheetRVO.getAddress().getRnmBscAddr()));
                    	orderSheetRVO.getAddress().setMaskingRnmDtlAddr(StringUtil.maskingStr(orderSheetRVO.getAddress().getRnmDtlAddr()));
                        deliveryFeeSVO.setCstDlvAddrId(orderSheetRVO.getAddress().getCstDlvAddrId());
                    }

                    BigDecimal totalOrdAmt = new BigDecimal(0);//주문금액 총 합계
                    BigDecimal totalArsDsnAmt = new BigDecimal(0);//ARS 할인
                    BigDecimal totalLumpSumDsnAmt = new BigDecimal(0);//일시불 할인 금액
                    BigDecimal totalPromoDsnAmt = new BigDecimal(0);//프로모션 할인 금액
                    BigDecimal totalPreDsnAmt = new BigDecimal(0);//즉시할인 총 합계(가격할인, 가격중복할인)
                    BigDecimal totalCardDsnAmt = new BigDecimal(0);//카드 즉시 할인
                    BigDecimal totalSlPcAmt = new BigDecimal(0);//상품 총 판매금액 합계
                    BigDecimal totalPnAlwnAmt = new BigDecimal(0);//적립예정금액

                    BigDecimal totalKtPromoDsnAmt = new BigDecimal(0);//KT멤버십 연동 프로모션 가격할인 합계


                    int maxDlvCnt = 0;
                    StringBuffer ordPrdIds	= new StringBuffer();			//상품ID:수량,상품ID:수량...

                    DeliveryFeeProductSVO deliveryFeeProductSVO = null;
                    // 카드 즉시 할인 정보를 위한 중복 상품코드 확인
//                  boolean isCardinstantDiscount = orderSheetRVO.getOrderProductList().size() == 1 ? true : false;
                    List<String> containsProdList = new ArrayList<String>();
					for (OrderSheetProductRVO prdRVO : orderSheetRVO.getOrderProductList()) {
						//중복된 상품은 담지 않음
						if (!containsProdList.contains(prdRVO.getDpPrdId())) {
							containsProdList.add(prdRVO.getDpPrdId());
						}

						// 상품명 특수문자 제거 처리 추가 2022-4-22 by Andrew Kim
						if(StringUtils.isNotEmpty(prdRVO.getPrdNm())) {
							prdRVO.setPrdNm(StringUtil.unEscapeString(prdRVO.getPrdNm()));
						}
					}

					boolean isCardinstantDiscount = containsProdList.size() == 1 ? true : false;

                    // 안심택배 사용여부 초기화 - 모든 상품이 Y일때만 사용가능.
                    orderSheetRVO.setSafetyHdlvUseYn("Y");

                    String dpPrdId = "";
                    PromotionResponse promoRtnVo = null;

                    String ktPromoIntgEventId = "";
                    for (OrderSheetProductRVO ordVo : orderSheetRVO.getOrderProductList()) {
                        ordVo.setInstprId(svo.getInstprId());
                        ordVo.setMdfprId(svo.getMdfprId());
                        ordVo.setCstGdTpCd(svo.getCstGdTpCd());
                        ordVo.setServiceChannel(svo.getServiceChannel());
                        ordVo.setAppKind(svo.getAppKind());	
                        ordVo.setDeviceType(svo.getDeviceType());
                        LOG.info(">>>> setPromotion ordVo : {}, isLogin : {}, svo.getCardCode() : {}, svo.getInttMmsYn() : {}, isCardinstantDiscount : {}", ordVo, isLogin, svo.getCardCode(), svo.getInttMmsYn(), isCardinstantDiscount);

                        //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                        String svoCardCode = "033".equals(StringUtil.defaultString(svo.getCardCode()))?"031":svo.getCardCode();

                        // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
                        if(ordVo.getDpPrdId().equals(dpPrdId)) {
                            setPromotion(ordVo, isLogin, svoCardCode, svo.getInttMmsYn(), isCardinstantDiscount, promoRtnVo);
                        } else {
                            promoRtnVo = setPromotion(ordVo, isLogin, svoCardCode, svo.getInttMmsYn(), isCardinstantDiscount);
                        }
                        dpPrdId = ordVo.getDpPrdId();

                        //가격할인 적용된 금액으로 부가세 금액 계산
                        if (ordVo.getSlVatRt().compareTo(BigDecimal.ZERO) > 0) {       //부가세율이 있는 경우만
                            // 부가세율 10 이면, 총금액 /1.1
                            //순금액
                            BigDecimal supAmt = ordVo.getOrdAmt().divide(((ordVo.getSlVatRt().add(BigDecimal.valueOf(100))).divide(BigDecimal.valueOf(100))), BigDecimal.ROUND_HALF_UP);     //TODO ROUND나 절사처리
                            //부가세 금액
                            BigDecimal vatAmt = ordVo.getOrdAmt().subtract(supAmt);               //TODO ROUND나 절사처리
                            ordVo.setSlVatAmt(vatAmt);
                        } else if (ordVo.getSlVatRt().compareTo(BigDecimal.ZERO) == 0) {    //0일경우 null로 변환되어 오류
                            ordVo.setSlVatAmt(BigDecimal.ZERO);
                        }

                        totalOrdAmt = totalOrdAmt.add(ordVo.getOrdAmt());//주문금액
                        maxDlvCnt += ordVo.getOrdQty();//총 상품 갯수

                        totalArsDsnAmt = totalArsDsnAmt.add(ordVo.getArsDsnAmt());//ARS 할인 금액
                        totalLumpSumDsnAmt = totalLumpSumDsnAmt.add(ordVo.getLumpSumDsnAmt());//일시불 할인 금액
                        totalPromoDsnAmt = totalPromoDsnAmt.add(ordVo.getPromoDsnAmt());//프로모션 할인 금액  (가격일반할인 /임직원할인/1.5요금제할인 + 가격중복할인)
                        totalPreDsnAmt = totalPreDsnAmt.add(ordVo.getLumpSumDsnAmt()).add(ordVo.getPromoDsnAmt()).add(ordVo.getArsDsnAmt()).add(ordVo.getCardDsnAmt());//ARS 할인 + 프로모션 할인 + 일시불할인 + 카드즉시할인
                        totalCardDsnAmt = totalCardDsnAmt.add(ordVo.getCardDsnAmt());//카드 즉시 할인
                        totalSlPcAmt = totalSlPcAmt.add(ordVo.getSlPc().multiply(BigDecimal.valueOf(ordVo.getOrdQty())));//판매가
                        totalPnAlwnAmt = totalPnAlwnAmt.add(ordVo.getPnAlwnAmt());//적립 예정금액 합계
                        ordPrdIds.append(ordVo.getUntPrdId()).append(":").append(ordVo.getOrdQty()).append(":").append(ordVo.getTmpOrdDtlSeq()) .append(",");

                        //kt멤버십  연동 최종 합계 금액 계산  b2c추가
                        if (ordVo.getPromoDsnAmt().compareTo(BigDecimal.ZERO) > 0) {
                            for(OrderPromoRVO promo : ordVo.getPromoDscList()) {
                                if( CodeConstants.BZET_KT_MEMBERS_NOTE_STR.equals(promo.getEventNote())) {
                                    totalKtPromoDsnAmt = totalKtPromoDsnAmt.add(promo.getApplyRealPrice());
                                    ktPromoIntgEventId = promo.getIntgEventId();
                                }
                            }
                        }

                        /*
                        //배송비 계산할 상품 set
                        deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                        deliveryFeeProductSVO.setPrdId(ordVo.getPrdId());
                        deliveryFeeProductSVO.setUntSeq(ordVo.getUntSeq());
                        deliveryFeeProductSVO.setOrdQty(ordVo.getOrdQty());
                        deliveryFeeProductSVO.setOrdAmt(ordVo.getOrdAmt());
                        deliveryFeeProductList.add(deliveryFeeProductSVO);
                        */

                        // 안심택배 사용여부 - 모든 상품이 Y일때만 사용가능.
                        if(CodeConstants.YN_N.equals(ordVo.getSafetyHdlvUseYn())) {
                        	orderSheetRVO.setSafetyHdlvUseYn("N");
                        }

                        boolean tmpYn = false;
                        if(ordVo.getCardLongTermInterestFeeList() != null && ordVo.getCardLongTermInterestFeeList().size() > 0) {
                        	for(CardRVO card : ordVo.getCardLongTermInterestFeeList()) {
                        		if(CodeConstants.CARD_CODE_WRBC.equals(card.getCrcCtlId())) {
                        			tmpYn = true;
                        		}
                        	}
                        }
                        wrbcYnList.add(tmpYn);

                        /**
                         * 임시테이블에 수량이 1개씩 저장 된 데이터를 주문서 화면에 sum 데이터를 보여주기 위해 orderProductList 를 옵션 별로 sum
                         * orderPrdList.html
                         */
                        OrderSheetProductRVO samePrd    =   new OrderSheetProductRVO();
                        List<OrderSheetProductRVO> sameSubPrdList = new ArrayList<>();  //사은품

                        BeanUtils.copyProperties(ordVo, samePrd); //상품 정보 기본셋팅


                        //중복된 상품은 합쳤기 때문에 담지 않음
                        if (!containsPrdList.contains(samePrd.getUntPrdId())) {

                            BigDecimal ordAmt               =   new BigDecimal(0);
                            BigDecimal slVatAmt             =   new BigDecimal(0);
                            int ordQty                      =   0;

                            //상품
                            for (OrderSheetProductRVO samePrdVo : orderSheetRVO.getOrderProductList()) {

                                if (samePrdVo.getUntPrdId().equals(ordVo.getUntPrdId())) {  //옵션이 같은것이면 합치자
                                    ordQty      +=   ordVo.getOrdQty();
                                    ordAmt      =   ordAmt.add(ordVo.getOrdAmt());
                                    slVatAmt    =   slVatAmt.add(ordVo.getSlVatAmt());

                                }
                            }

                            containsPrdList.add(samePrd.getUntPrdId());

                            //사은품이 존재 하면
                            if (samePrd.getSubPrdList().size() > 0) {
                                List<String> containsSubPrdList = new ArrayList<String>();  //중복제거를 위한 string list. vo list는 contains가 안됨

                                for (OrderSheetProductRVO ordSubPrdVo : samePrd.getSubPrdList()) {
                                    OrderSheetProductRVO sameSubPrd =   new OrderSheetProductRVO();
                                    BeanUtils.copyProperties(ordSubPrdVo, sameSubPrd);   //사은품 기본셋팅

                                    sameSubPrd.setOrdQty(ordQty); //사은품 수량은 주문상품 수량과 같다. 주문 1개당 사은품 1개
                                    //중복된 상품은 담지 않음
                                    if (!containsSubPrdList.contains(sameSubPrd.getUntPrdId())) {
                                        containsSubPrdList.add(sameSubPrd.getUntPrdId());
                                        sameSubPrdList.add(sameSubPrd);
                                    }

                                }
                                samePrd.setSubPrdList(sameSubPrdList);
                            }

                            samePrdList.add(samePrd);

                            //KSHOPSR-1232 - 같은 상품 복수개 일시 복수개 만큼 api를 호출할 필요 없음. 상품당 한번만 수행 하면 됨
                            List<DeliveryFeeProductSVO> deliveryFeeProductList2 = new ArrayList<>();
                            DeliveryFeeProductSVO deliveryFeeProductSVO2 = new DeliveryFeeProductSVO();
                            BigDecimal deliveryFee = new BigDecimal(0);

                            deliveryFeeProductSVO2.setPrdId(samePrd.getPrdId());
                            deliveryFeeProductSVO2.setUntSeq(samePrd.getUntSeq());
                            deliveryFeeProductSVO2.setOrdQty(ordQty);
                            deliveryFeeProductSVO2.setOrdAmt(ordAmt);
                            
                            deliveryFeeProductList.add(deliveryFeeProductSVO2); //총 배송비 조회
                            deliveryFeeProductList2.add(deliveryFeeProductSVO2); //상품별 배송비 조회

                            DeliveryFeeSVO deliveryFeeSameSVO = new DeliveryFeeSVO();

                            deliveryFeeSameSVO.setProductSVOList(deliveryFeeProductList2);
                            DeliveryFeeSVO[] deliveryFeeSameSVOS = new DeliveryFeeSVO[1];
                            deliveryFeeSameSVOS[0] = deliveryFeeSameSVO;

                            DeliverFeeSumRVO deliverFeeSumRVO = findDeliveryFeeSumList(deliveryFeeSameSVOS);

                            deliveryFee = deliverFeeSumRVO.getTotalDeliveryFee() == null ? BigDecimal.ZERO :  deliverFeeSumRVO.getTotalDeliveryFee();

                            //중복상품 값 sum
                            samePrd.setOrdQty(ordQty);
                            samePrd.setOrdAmt(ordAmt);
                            samePrd.setSlVatAmt(slVatAmt);
                            samePrd.setDeliveryFee(deliveryFee);
                            
                            
                            // KSHOPSR-9229 상품옵션여부 조회
                            String changeOptionPssYn = CodeConstants.YN_N;
                            
                            // E쿠폰,상담상품은 제외
                            if (!CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetRVO.getOrderSheetType()) 
                            		&& !CommonConstants.ORDER_SHEET_TYPE_E.equals(orderSheetRVO.getOrderSheetType())
                            ) {
                            	UnitProductListSVO updSVO = new UnitProductListSVO();
                                updSVO.setDpPrdId(dpPrdId);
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
                            
                            samePrd.setChangeOptionPssYn(changeOptionPssYn);
                            
                            // 상품옵션이 1depth,2depth 차례차례 등록이 되지 않고 1depth:단일옵션, 2depth:블랙 이런식으로 등록되어진 상품이 존재
                            // 이런경우 옵션변경시 선택된 상품의 옵션을 select할수가 없게됨 
                            if (CodeConstants.YN_Y.equals(changeOptionPssYn)) {
                            	 StringBuilder selectUntDtlId = new StringBuilder();
                            	 if(StringUtils.isNotEmpty(samePrd.getUntDtl1Nm()) && !"단일상품".equals(samePrd.getUntDtl1Nm()) && !"없음".equals(samePrd.getUntDtl1Nm())) {
                            		 selectUntDtlId.append(samePrd.getUntDtl1Nm()).append(",");
                                 }
                            	 
                            	 if(StringUtils.isNotEmpty(samePrd.getUntDtl2Nm()) && !"단일상품".equals(samePrd.getUntDtl2Nm()) && !"없음".equals(samePrd.getUntDtl2Nm())) {
                            		 selectUntDtlId.append(samePrd.getUntDtl2Nm()).append(",");
                                 }
                            	 
                            	 if(StringUtils.isNotEmpty(samePrd.getUntDtl3Nm()) && !"단일상품".equals(samePrd.getUntDtl3Nm()) && !"없음".equals(samePrd.getUntDtl3Nm())) {
                            		 selectUntDtlId.append(samePrd.getUntDtl3Nm()).append(",");
                                 }
                            	 
                            	 if(StringUtils.isNotEmpty(samePrd.getUntDtl4Nm()) && !"단일상품".equals(samePrd.getUntDtl4Nm()) && !"없음".equals(samePrd.getUntDtl4Nm())) {
                            		 selectUntDtlId.append(samePrd.getUntDtl4Nm()).append(",");
                                 }
                            	 
                            	 if(StringUtils.isNotEmpty(samePrd.getEtcUntVal())) {
                                     if(!StringUtils.removeEnd(selectUntDtlId.toString(), "/").equals(samePrd.getEtcUntVal())) {
                                    	 selectUntDtlId.append(samePrd.getEtcUntVal());
                                     }
                                 }
                            	 
                            	 if(!StringUtils.isEmpty(StringUtils.removeEnd(selectUntDtlId.toString(), ","))) {
                            		 samePrd.setSelectUntDtlId(StringUtils.removeEnd(selectUntDtlId.toString(), ","));
                            	 }
                            }
                        }
                    }
                    orderSheetRVO.setOrderSameProductList(samePrdList);

                    // 상품 중 우리BC 행사가 아닌 상품이 있으면 우리BC는 노출하지 않는다.
                    int cnt = 0;
                    for(boolean tmpYn : wrbcYnList) {
                    	if(!tmpYn) {
                    		cnt++;
                    	}
                    }
                    if(cnt > 0) {
                    	wrbcYn = false;
                    }else {
                    	wrbcYn = true;
                    }

                    //배송비 계산 호출
                    deliveryFeeSVO.setProductSVOList(deliveryFeeProductList);
                    deliveryFeeSVO.setGiftYn(orderSheetRVO.getGiftYn());
                    DeliveryFeeSVO[] deliveryFeeSVOS = new DeliveryFeeSVO[1];
                    deliveryFeeSVOS[0] = deliveryFeeSVO;

                    DeliverFeeSumRVO deliverFeeSumRVO = new DeliverFeeSumRVO();
                    deliverFeeSumRVO = findDeliveryFeeSumList(deliveryFeeSVOS);

                    // 선물하기인 경우 기본 배송비만 부여하고 주문자의 기본 배송지에 따라 계산된 제주 또는 도서산간 배송비는 제외되도록 수정 2021-08-26 by Andrew Kim
                    //setProductDeliveryFee(orderSheetRVO, findDeliveryFeeSumList(deliveryFeeSVOS));
                    setProductDeliveryFee(orderSheetRVO, deliverFeeSumRVO);
                    
                    BigDecimal totalDeliveryFee = orderSheetRVO.getTotalDeliveryFee() == null ? BigDecimal.ZERO :  orderSheetRVO.getTotalDeliveryFee();

                    orderSheetRVO.setKtPromoIntgEventId(ktPromoIntgEventId);
                    orderSheetRVO.setTotalKtPromoDsnAmt(totalKtPromoDsnAmt);//KT멤버십 연동 프로모션 가격할인 합계
                    orderSheetRVO.setTotalOrdAmt(totalOrdAmt);//주문금액
                    orderSheetRVO.setTotalArsDsnAmt(totalArsDsnAmt);//ARS 할인 금액
                    orderSheetRVO.setTotalLumpSumDsnAmt(totalLumpSumDsnAmt);//일시불할인
                 // orderSheetRVO.setTotalPromoDsnAmt(totalPromoDsnAmt.subtract(orderSheetRVO.getExempTotalSlPcAmt()));//프로모션 할인 금액  (가격일반할인 /임직원할인/1.5요금제할인 + 가격중복할인)
                    orderSheetRVO.setTotalPromoDsnAmt(totalPromoDsnAmt);//프로모션 할인 금액  (가격일반할인 /임직원할인/1.5요금제할인 + 가격중복할인)

                    orderSheetRVO.setTotalPreDsnAmtOnlyPmo(totalPreDsnAmt); //프로모션(ARS 할인 + 프로모션 할인 + 일시불할인)
                    orderSheetRVO.setTotalPreDsnAmtOnlyCpn(svo.getTotalCouponAmt()); //쿠폰만

                    totalPreDsnAmt = totalPreDsnAmt.add(svo.getUsePssPnAmt()).add(svo.getTotalCouponAmt());
                    orderSheetRVO.setTotalPreDsnAmt(totalPreDsnAmt);//전체 할인
                    orderSheetRVO.setTotalPreDsnRt(totalPreDsnAmt.multiply(BigDecimal.valueOf(100)).divide((totalSlPcAmt.add(totalDeliveryFee)), 1, BigDecimal.ROUND_HALF_UP));////ARS 할인 + 프로모션 할인 + 일시불할인
                    orderSheetRVO.setTotalCardDsnAmt(totalCardDsnAmt);//카드 즉시 할인
                    orderSheetRVO.setTotalCardDsnRt(totalCardDsnAmt.multiply(BigDecimal.valueOf(100)).divide((totalSlPcAmt.add(totalDeliveryFee)), 1, BigDecimal.ROUND_HALF_UP));//카드 즉시 할인 비율



                    orderSheetRVO.setMaxDlvCnt(maxDlvCnt);//총 상품 갯수
                    orderSheetRVO.setTotalSlPcAmt(totalSlPcAmt);//판매가
                    orderSheetRVO.setTotalPnAlwnAmt(totalPnAlwnAmt);//적립 예정금액 합계
                    orderSheetRVO.setOrdPrdIds(ordPrdIds.toString().substring(0, ordPrdIds.length()-1));

                    //최소 청구 할인 가져 오기
                    List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(orderSheetRVO.getOrderProductList());
                    orderSheetRVO.setMinimBillingDiscountList(minimBillingDiscountList);

                    orderSheetRVO.setTotalDsnRt((orderSheetRVO.getTotalPreDsnAmt().add(orderSheetRVO.getTotalCardDsnAmt())).multiply(BigDecimal.valueOf(100)).divide((orderSheetRVO.getTotalSlPcAmt().add(totalDeliveryFee)),2,BigDecimal.ROUND_HALF_UP));//주문금액 총 할인율

                    BigDecimal rlTotalOrdAmt = totalOrdAmt.subtract(svo.getUsePssPnAmt()).subtract(svo.getTotalCouponAmt()).add(orderSheetRVO.getTotalDeliveryFee()).subtract(svo.getUseAlphaPnAmt());
                    orderSheetRVO.setRlTotalOrdAmt(rlTotalOrdAmt);

                    //설정 카드 청구 할인 최저 가져 오기
                    OrderCstPayMnsRVO cstPayMns = null;
                    // 퀵결제에서 온경우 request(cardCode)로 청구할인 조회
                    if (CodeConstants.YN_Y.equals(svo.getQuickPayAccessYN()) && StringUtil.isNotEmpty(svo.getCardCode())) {
                    	cstPayMns = new OrderCstPayMnsRVO();
                    	cstPayMns.setPayMnsCtlId(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD);
                    	cstPayMns.setCrcCtlId(svo.getCardCode());
                    } else {
                		cstPayMns = orderSheetRVO.getCstPayMns();
                	}

                    orderSheetRVO.setQuickPayAccessYN(svo.getQuickPayAccessYN());
                    orderSheetRVO.setQuickPayCardCode(svo.getCardCode());
                    orderSheetRVO.setMinimBillingDiscount(BigDecimal.ZERO);//카드 최소는 0을 넣고 아래에서 있으면 넣는다.
                    orderSheetRVO.setMinimBillingDiscountCardName("");
                	orderSheetRVO.setMinimBillingDiscountAmt(BigDecimal.ZERO);

                    if(minimBillingDiscountList != null && minimBillingDiscountList.size() > 0){
                        for(CardRVO rvo : minimBillingDiscountList) {
                            /*if (StringUtils.defaultString(svo.getCardCode()).equals(rvo.getCrcCtlId()) && rlTotalOrdAmt.compareTo(rvo.getApStdAmt()) > 0){
                                orderSheetRVO.setMinimBillingDiscount(rvo.getOfrAmt());
                            }*/
                        	//TODO 2020-01-06 청구 할인
                        	//TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선

                            if(cstPayMns != null) {
                            	String crcCtlId = "033".equals(StringUtil.defaultString(cstPayMns.getCrcCtlId()))?"031":cstPayMns.getCrcCtlId();
                            	if((PgConstants.PAY_MNS_CTL_ID_CARD.equals(cstPayMns.getPayMnsCtlId()) || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(cstPayMns.getPayMnsCtlId())|| PgConstants.PAY_MNS_CTL_ID_APP_CARD.equals(cstPayMns.getPayMnsCtlId()))
                            			&& rvo.getCrcCtlId().equals(crcCtlId) && rlTotalOrdAmt.compareTo(rvo.getApStdAmt()) >= 0) {
	                            	orderSheetRVO.setMinimBillingDiscount(rvo.getOfrAmt());
	                                //2020-01-21 orderSheetRVO 에 청구 할인 이벤트 아이디 추가
	                            	orderSheetRVO.setBillingDsnEventId(rvo.getIntgEventId());

	                            	BigDecimal minimBillingDiscountAmt = rlTotalOrdAmt.multiply(orderSheetRVO.getMinimBillingDiscount()).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP);
		                        	orderSheetRVO.setMinimBillingDiscountCardName(rvo.getCardCoNm());
		                        	if(rvo.getMaxDsnAmt() == null || BigDecimal.ZERO.equals(rvo.getMaxDsnAmt()) || minimBillingDiscountAmt.compareTo(rvo.getMaxDsnAmt()) < 0) {
		                        		orderSheetRVO.setMinimBillingDiscountAmt(rlTotalOrdAmt.subtract(minimBillingDiscountAmt));
		                        	}else {
		                        		orderSheetRVO.setMinimBillingDiscountAmt(rlTotalOrdAmt.subtract(rvo.getMaxDsnAmt()));
		                        	}
                            	}
                            }


                        	// KSHOPSR-10662 KB 청구할인 안내사항 문구 노출(여기에서는 kb청구할인 프로모션 여부 및 청구할인 날짜만 return, 문구는 tempOrderServiceImpl.java에서 처리)
                        	if ("011".equals(StringUtil.defaultString(rvo.getCrcCtlId()))) {
                        		orderSheetRVO.setKbCardPromotionYN(CodeConstants.YN_Y);
                        		if (StringUtil.isNotEmpty(orderSheetRVO.getKbCardPromoInfoTxt())) {
                        			StringBuffer kbCardPromoContent = new StringBuffer();
                        			kbCardPromoContent.append("[");
                        			kbCardPromoContent.append(rvo.getDisplayDateTxt());
                        			kbCardPromoContent.append("]");
                        			if (StringUtil.isNotEmpty(orderSheetRVO.getKbCardPromoInfoTitle())) {
                        				kbCardPromoContent.append(" ");
                        				kbCardPromoContent.append(orderSheetRVO.getKbCardPromoInfoTitle());
                        			}
                        			kbCardPromoContent.append(orderSheetRVO.getKbCardPromoInfoTxt());
                        			orderSheetRVO.setKbCardPromoInfoTxt(kbCardPromoContent.toString());
                            	}
                        		
                        		if (StringUtil.isNotEmpty(orderSheetRVO.getKbPayPromoInfoTxt())) {
                        			StringBuffer kbPayPromoContent = new StringBuffer();
                        			kbPayPromoContent.append("[");
                        			kbPayPromoContent.append(rvo.getDisplayDateTxt());
                        			kbPayPromoContent.append("]");
                        			if (StringUtil.isNotEmpty(orderSheetRVO.getKbPayPromoInfoTitle())) {
                        				kbPayPromoContent.append(" ");
                        				kbPayPromoContent.append(orderSheetRVO.getKbPayPromoInfoTitle());
                        			}
                        			kbPayPromoContent.append(orderSheetRVO.getKbPayPromoInfoTxt());
                        			orderSheetRVO.setKbPayPromoInfoTxt(kbPayPromoContent.toString());
                        		}
                        	}
                        }
                    }

                    OrderUtil.setLoginInfo(orderSheetRVO);
                    createTempOrderDscInfo(orderSheetRVO, svo);

                    if(isLogin) {
                    	getTempOrderCouponList(svo, orderSheetRVO);
                    }

                    BigDecimal maxRlTotalOrdAmt = BigDecimal.ZERO;
                    if(StringUtil.isEmpty(SessionUtil.getEmYn()) || CodeConstants.YN_N.equals(SessionUtil.getEmYn())) {
                        maxRlTotalOrdAmt = (orderSheetRVO.getRlTotalOrdAmt().add(svo.getUsePssPnAmt()).add(svo.getUseAlphaPnAmt()).subtract(totalDeliveryFee)).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(orderSheetRVO.getSaveamtUseRate()));
                    }else{
                        maxRlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt().add(svo.getUsePssPnAmt()).add(svo.getUseAlphaPnAmt()).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(orderSheetRVO.getSaveamtUseRate()));
                    }

                    if(orderSheetRVO.getUsePssPnAmt().compareTo(maxRlTotalOrdAmt) > 0){
                        orderSheetRVO.setMaxUsePssPnAmt(maxRlTotalOrdAmt);
                    }else{
                        orderSheetRVO.setMaxUsePssPnAmt(orderSheetRVO.getUsePssPnAmt());
                    }

                    // 우리BC 장기무이자 카드 노출/비노출 처리.
                    CardCodeVO tmpCard = new CardCodeVO();

                    for(CardCodeVO card : orderSheetRVO.getCardCodeList()) {
                		if(CodeConstants.CARD_CODE_WRBC.equals(card.getCrcCtlId())){
                			tmpCard = card;
                		}
                	}
                    if(!wrbcYn && orderSheetRVO != null && orderSheetRVO.getCardCodeList() != null) {
                    	orderSheetRVO.getCardCodeList().remove(tmpCard);

                    	orderLog.info("## DELETE WRBC : CSTID - {}, NONCSTID - {}, wrbcYn - {}, testPgCoId - {}", orderSheetRVO.getCstId(), orderSheetRVO.getCstIfyVal(), wrbcYn, svo.getTestPgCoId());
                    }

                    // KSHOPSR-784 청구할인 속도개선
                    orderSheetRVO.setTotalMinimBillingDiscountListCnt(minimBillingDiscountList.size());

                    // KSHOPSR-784 즉시카드할인 노출속도 개선 - 동일한 상품인경우만 즉시 카드 할인 적용되기 때문에  첫번재 즉시카드할인 프로모션 정보 가져와서 set하기
                    if (isCardinstantDiscount && orderSheetRVO.getOrderProductList().get(0).getPromoCardList().size() > 0) {
                    	orderSheetRVO.setTotalPromoCardList(orderSheetRVO.getOrderProductList().get(0).getPromoCardList());
                    	orderSheetRVO.setTotalPromoCardListCnt(orderSheetRVO.getOrderProductList().get(0).getPromoCardList().size());
                    }

                    // S - 테스트완료 후 아래 코드 삭제.
                    if(StringUtil.isEmpty(svo.getTestPgCoId())) {
                    	orderSheetRVO.getCardCodeList().remove(tmpCard);
                    }

                    //APPCARD  제어 연동값 조히


                                        // E - 테스트완료 후 여기까지 삭제.
                } else if (orderSheetRVO != null && orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0 && CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetRVO.getOrderSheetType())) {
                	//상담상품일 경우 수량 만. (기존 - 상위로직 타지 않음)
                	for (OrderSheetProductRVO ordVo : orderSheetRVO.getOrderProductList()) {
                        ordVo.setInstprId(svo.getInstprId());
                        ordVo.setMdfprId(svo.getMdfprId());

                        /**
                         * 임시테이블에 수량이 1개씩 저장 된 데이터를 주문서 화면에 sum 데이터를 보여주기 위해 orderProductList 를 옵션 별로 sum
                         * orderPrdList.html
                         */
                        OrderSheetProductRVO samePrd    =   new OrderSheetProductRVO();
                        BigDecimal ordAmt               =   new BigDecimal(0);
                        int ordQty                      =   0;
                        List<OrderSheetProductRVO> sameSubPrdList = new ArrayList<>();  //사은품

                        BeanUtils.copyProperties(ordVo, samePrd); //상품 정보 기본셋팅

                        //상품
                        for (OrderSheetProductRVO samePrdVo : orderSheetRVO.getOrderProductList()) {

                            if (samePrdVo.getUntPrdId().equals(ordVo.getUntPrdId())) {  //옵션이 같은것이면 합치자
                                ordQty      +=   ordVo.getOrdQty();
                                ordAmt      =   ordAmt.add(ordVo.getOrdAmt());

                            }
                        }

                        //중복상품 값 sum
                        samePrd.setOrdQty(ordQty);
                        samePrd.setOrdAmt(ordAmt);

                        //중복된 상품은 합쳤기 때문에 담지 않음
                        if (!containsPrdList.contains(samePrd.getUntPrdId())) {
                            containsPrdList.add(samePrd.getUntPrdId());

                            //사은품이 존재 하면
                            if (ordVo.getSubPrdList().size() > 0) {
                                List<String> containsSubPrdList = new ArrayList<String>();  //중복제거를 위한 string list. vo list는 contains가 안됨
                                for (OrderSheetProductRVO ordSubPrdVo : ordVo.getSubPrdList()) {
                                    OrderSheetProductRVO sameSubPrd =   new OrderSheetProductRVO();
                                    BeanUtils.copyProperties(ordSubPrdVo, sameSubPrd);   //사은품 기본셋팅

                                    sameSubPrd.setOrdQty(ordQty); //사은품 수량은 주문상품 수량과 같다. 주문 1개당 사은품 1개
                                    //중복된 상품은 담지 않음
                                    if (!containsSubPrdList.contains(sameSubPrd.getUntPrdId())) {
                                        containsSubPrdList.add(sameSubPrd.getUntPrdId());
                                        sameSubPrdList.add(sameSubPrd);
                                    }

                                }
                                samePrd.setSubPrdList(sameSubPrdList);
                            }
                            samePrdList.add(samePrd);
                        }
                    }

                    orderSheetRVO.setOrderSameProductList(samePrdList);
                }

                // 로그인 상태이면서 획원 아이디가 있을 경우 최근 접속일 및 접속 이력 갱신 처리 추가 2021-06-18 by Andrew Kim
                if(isLogin) {
                    if(StringUtil.isNotEmpty(svo.getCstId())) {
                        userInfoService.insertCustomerLoginHistory(svo.getCstId());
                    }
                }
            }
        }catch (RestException e){
            throw e;
        } catch (ResourceAccessException e) {
            LOG.info("주문서 페이지 데이타 조회 오류 ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("주문서 페이지 데이타 조회 오류 Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return orderSheetRVO;
    }

    private void getTempOrderCouponList(OrderSheetSVO orderSheetSVO, OrderSheetRVO rvo) throws RestException {
        HttpServletRequest request = CommonUtil.getHttpServletRequest();


    	List<TempOrderSearchRVO> prdList = new ArrayList<TempOrderSearchRVO>();
    	List<String> tempPromoCouponCpnIseSeqList   =   new ArrayList<String>();

    	Map<String, TempOrderSearchRVO> prdMap = new HashMap<>();
    	try {
    		RestResponse<List<TempOrderSearchRVO>> restResponse = ((ResponseEntity<RestResponse<List<TempOrderSearchRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getTempOrderPrdListIncDscAmt", orderSheetSVO, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	prdList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<TempOrderSearchRVO>>(){});
            	for(TempOrderSearchRVO prdVO : prdList) {
            		prdMap.put(prdVO.getDpPrdId(), prdVO);
            	}
            }

            int pCnt = rvo.getOrderProductList().size();

            List<OrderSheetProductRVO> pList = rvo.getOrderProductList();
            Collections.sort(pList, new Comparator<OrderSheetProductRVO>() {
                @Override
                public int compare(OrderSheetProductRVO o1, OrderSheetProductRVO o2) {
                    if (o1.getOrdAmt().intValue() < o2.getOrdAmt().intValue()) {
                        return 1;
                    } else if (o1.getOrdAmt().intValue() > o2.getOrdAmt().intValue()) {
                        return -1;
                    } else {
                        return 0;
                    }
                }
            });

            String nowDateStr = DateUtil.getToday("yyyy.MM.dd");
            Date nowDate = DateUtil.getDate(nowDateStr, "yyyy.MM.dd");
            for(OrderSheetProductRVO prdVo : pList) {
            	List<OrderCouponRVO> cList = new ArrayList<OrderCouponRVO>();
            	List<OrderCouponRVO> cDupList = new ArrayList<OrderCouponRVO>();
            	List<OrderCouponRVO> cDeliveryList = new ArrayList<OrderCouponRVO>();
            	BigDecimal cAmt = new BigDecimal(0);

            	// 일반쿠폰 셋팅
            	if (prdVo.getPromoCouponList() != null && prdVo.getPromoCouponList().size() > 0) {
            		TempOrderSearchRVO tmpPrdAmtVO = prdMap.get(prdVo.getDpPrdId());

            		for (OrderCouponRVO cp : prdVo.getPromoCouponList()) {
            			// 사용가능한 쿠폰 체크
            			if (useAbleCouponCheck(cp, prdVo, pCnt, tmpPrdAmtVO, BigDecimal.ZERO)) {
            				String endDateStr = cp.getUsePssClDtm();
            				Date endDate = DateUtil.getDate(endDateStr, "yyyy.MM.dd");
            				long diffDays = (endDate.getTime() - nowDate.getTime()) / (24*60*60*1000); //일자수 차이
            				cp.setUsePssClDtm(endDateStr.replace(".", "-")+"까지 ("+diffDays+"일 남음)");
            				
            				cList.add(cp);
            				
            				
            				
            	    	}
            		}
            	}

            	//쿠폰 금액별 정렬
            	cList.sort(Comparator.reverseOrder());

            	//일반 쿠폰 최대할인금액 선 적용
                if(cList.size() > 0) {

                	for(OrderCouponRVO ordPromCpn : cList){
                		String tmpCpYn = "N";

                		//이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                		for (int i = 0; i < tempPromoCouponCpnIseSeqList.size(); i ++) {
                			if (tempPromoCouponCpnIseSeqList.get(i).toString().equals(ordPromCpn.getCpnIseSeq())) {
                				tmpCpYn = "Y";
                				break;
                			}
                		}

                		if(CodeConstants.YN_Y.equals(tmpCpYn)) { //사용한 쿠폰이면 다음 쿠폰으로
                			continue;
                		} else {
                			//사용하지 않은 쿠폰이면 일반쿠폰 할인금액 추가(중복쿠폰시 마진율 체크)
                			tempPromoCouponCpnIseSeqList.add(ordPromCpn.getCpnIseSeq());
                			cAmt = cAmt.add(ordPromCpn.getDsnAmt());
                			break;
                		}
                	}
                }

            	// 중복쿠폰 셋팅
                if (prdVo.getPromoDupCouponList() != null && prdVo.getPromoDupCouponList().size() > 0) {
            		TempOrderSearchRVO tmpPrdAmtVO = prdMap.get(prdVo.getDpPrdId());

            		for (OrderCouponRVO cp : prdVo.getPromoDupCouponList()) {
            			// 사용가능한 쿠폰 체크
            			if (useAbleCouponCheck(cp, prdVo, pCnt, tmpPrdAmtVO, cAmt)) {
            				String endDateStr = cp.getUsePssClDtm();
            				Date endDate = DateUtil.getDate(endDateStr, "yyyy.MM.dd");
            				long diffDays = (endDate.getTime() - nowDate.getTime()) / (24*60*60*1000); //일자수 차이
            				cp.setUsePssClDtm(endDateStr.replace(".", "-")+"까지 ("+diffDays+"일 남음)");
            				
            				cDupList.add(cp);
            			}
            		}
            	}

            	//쿠폰 금액별 정렬
            	cDupList.sort(Comparator.reverseOrder());

            	// 배송비 쿠폰 셋팅
            	if (prdVo.getPromoDlvFeeCouponList() != null && prdVo.getPromoDlvFeeCouponList().size() > 0) {
            		TempOrderSearchRVO tmpPrdAmtVO = prdMap.get(prdVo.getDpPrdId());

            		for (OrderCouponRVO cp : prdVo.getPromoDlvFeeCouponList()) {
            			// 사용가능한 쿠폰 셋체크
            			if (useAbleCouponCheck(cp, prdVo, pCnt, tmpPrdAmtVO, BigDecimal.ZERO)) {

            				if(!"A".equals(prdVo.getDlvfPlcyClsfCd())) {	//무료배송이 아니면 배송비 쿠폰을 세팅.
                				//cVo.setDsnAmt(cVo.getOfrAmt());

                				if(cp.getOfrAmt() == null) {
                					cp.setOfrAmt(BigDecimal.ZERO);
                				}

                				if(prdVo.getDeliveryFee() == null) {
                					prdVo.setDeliveryFee(BigDecimal.ZERO);
                				}

                				if(cp.getOfrAmt().compareTo(prdVo.getDeliveryFee()) > 0) {
                					cp.setDsnAmt(prdVo.getDeliveryFee());
                				} else {
                					cp.setDsnAmt(cp.getOfrAmt());
                				}
                				
                				String endDateStr = cp.getUsePssClDtm();
                				Date endDate = DateUtil.getDate(endDateStr, "yyyy.MM.dd");
                				long diffDays = (endDate.getTime() - nowDate.getTime()) / (24*60*60*1000); //일자수 차이
                				cp.setUsePssClDtm(endDateStr.replace(".", "-")+"까지 ("+diffDays+"일 남음)");

                				cDeliveryList.add(cp);
                			}

            			}
            		}
            	}


            	prdVo.setPromoCouponList(cList);
            	prdVo.setPromoDupCouponList(cDupList);
            	prdVo.setPromoDlvFeeCouponList(cDeliveryList);
            }


            int couponCnt = 0;
            int couponNorDupCnt = 0;
            StringBuffer couponIds = new StringBuffer();
            for(OrderSheetProductRVO prdVo : rvo.getOrderProductList()) {
            	for(OrderCouponRVO couponVo : prdVo.getPromoCouponList()) {
            		if(couponIds != null && !couponIds.toString().contains(couponVo.getCpnId()+":"+couponVo.getCpnIseSeq())) {
            			couponIds.append(couponVo.getCpnId()).append(":").append(couponVo.getCpnIseSeq()).append("|");
            			couponCnt++;
                        couponNorDupCnt++;
            		}
            	}

            	for(OrderCouponRVO couponVo : prdVo.getPromoDupCouponList()) {
            		if(couponIds != null && !couponIds.toString().contains(couponVo.getCpnId()+":"+couponVo.getCpnIseSeq())) {
            			couponIds.append(couponVo.getCpnId()).append(":").append(couponVo.getCpnIseSeq()).append("|");
            			couponCnt++;
                        couponNorDupCnt++;
            		}
            	}

            	for(OrderCouponRVO couponVo : prdVo.getPromoDlvFeeCouponList()) {
            		if(couponIds != null && !couponIds.toString().contains(couponVo.getCpnId()+":"+couponVo.getCpnIseSeq())) {
            			couponIds.append(couponVo.getCpnId()).append(":").append(couponVo.getCpnIseSeq()).append("|");
            			couponCnt++;
            		}
            	}
        	}
            rvo.setCouponCnt(couponCnt); // 화면에 보여줄 쿠폰 수.
            rvo.setCouponNorDupCnt(couponNorDupCnt); // 화면에 보여줄 일반/중복 쿠폰 수.
            orderLog.info("{} getTempOrderCouponList couponCnt  : {}  ", OrderUtil.getOrderLog(request), couponCnt);

    	}catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
    	    LOG.info("getTempOrderCouponList error : ",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    private void setCoupon(OrderSheetProductRVO pVo, OrderCouponRVO cVo) {
    	//TODO 할인금액(ARS,일시불) 제외하고 계산
    	// 적용기준 금액보다 상품금액이 큰 경우에만 쿠폰 세팅.
    	if(pVo.getOrdAmt().divide(BigDecimal.valueOf(pVo.getOrdQty())).subtract(cVo.getApStdAmt()).intValue() > 0 ) {
    		// 정률인 경우 금액으로 계산.
    		if(CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cVo.getFeeRtAmntTpCd())) {
        		//BigDecimal tmpDiscountAmt = pVo.getOrdAmt().divide(BigDecimal.valueOf(pVo.getOrdQty()), BigDecimal.ROUND_HALF_UP).multiply(cVo.getOfrAmt().divide(BigDecimal.valueOf(100)));
    			BigDecimal tmpDiscountAmt = pVo.getOrdAmt().divide(BigDecimal.valueOf(pVo.getOrdQty()), BigDecimal.ROUND_HALF_UP).multiply(cVo.getOfrAmt().divide(BigDecimal.valueOf(100)));
        		if(cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).equals(cVo.getMaxDsnAmt())) {
        			// 정률 쿠폰인 경우 1원단위는 버린다.
        			cVo.setDsnAmt( tmpDiscountAmt.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR).multiply(BigDecimal.valueOf(10)));
        		}else {
        			cVo.setDsnAmt(cVo.getMaxDsnAmt());
        		}
        	}else if(CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(cVo.getFeeRtAmntTpCd())) {
        		BigDecimal tmpDiscountAmt = cVo.getOfrAmt();
        		if(cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).equals(cVo.getMaxDsnAmt())) {
        			cVo.setDsnAmt( tmpDiscountAmt);
        		}else {
        			cVo.setDsnAmt(cVo.getMaxDsnAmt());
        		}
        	}

    		//쿠폰 세팅.
    		if(CodeConstants.CPN_TP_CD_10.equals(cVo.getCpnTpCd())) {
    			pVo.getPromoCouponList().add(cVo);
    		}else if(CodeConstants.CPN_TP_CD_20.equals(cVo.getCpnTpCd())) {
    			pVo.getPromoDupCouponList().add(cVo);
    		}else if(CodeConstants.CPN_TP_CD_30.equals(cVo.getCpnTpCd())) {
    			if(!"A".equals(pVo.getDlvfPlcyClsfCd())) {	//무료배송이 아니면 배송비 쿠폰을 세팅.
    				//cVo.setDsnAmt(cVo.getOfrAmt());

    				if(cVo.getOfrAmt() == null) {
    					cVo.setOfrAmt(BigDecimal.ZERO);
    				}

    				if(pVo.getDeliveryFee() == null) {
    					pVo.setDeliveryFee(BigDecimal.ZERO);
    				}

    				if(cVo.getOfrAmt().compareTo(pVo.getDeliveryFee()) > 0) {
    					cVo.setDsnAmt(pVo.getDeliveryFee());
    				} else {
    					cVo.setDsnAmt(cVo.getOfrAmt());
    				}

    				pVo.getPromoDlvFeeCouponList().add(cVo);
    			}
    		}
    	}
    }

    @Override
    public  boolean modifyTempOrderChangeCstId(TempOrderChangeCstIdSVO svo) throws RestException {
        boolean status = false;

        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/modifyTempOrderChangeCstId", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
    public OrderSheetRVO findOrderSheetAmt(OrderSheetSVO svo, Boolean isLogin, String isEc) throws RestException {
        OrderSheetRVO orderSheetRVO = null;
        boolean wrbcYn = false;
        List<Boolean> wrbcYnList = new ArrayList<Boolean>();

        svo.setExempYn(SessionUtil.getEmYn());

        try {
            RestResponse<OrderSheetRVO> restResponse = ((ResponseEntity<RestResponse<OrderSheetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/findOrderSheetAmt", svo, RestResponse.class, getOriginHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                orderSheetRVO = objectMapper.convertValue(restResponse.getData(), OrderSheetRVO.class);

                long diffSec = ((new Date()).getTime() - orderSheetRVO.getInstDtm().getTime()) / (1000 * 60);
                LOG.info("findOrderSheetAmt order retired diffSec : {} orderSheetTimeout : {} orderSheetRVO.getInstDtm() : {}",diffSec ,orderSheetTimeout, orderSheetRVO.getInstDtm() );
                if (diffSec >= Long.parseLong(StringUtils.defaultString(orderSheetTimeout,"10"))) {
                    throw new RestExpiredException(HttpStatus.INTERNAL_SERVER_ERROR, "이용 가능시간이 초과되었습니다.");
                }

                if (orderSheetRVO != null && orderSheetRVO.getOrderProductList() != null && orderSheetRVO.getOrderProductList().size() > 0 && !CommonConstants.ORDER_SHEET_TYPE_C.equals(orderSheetRVO.getOrderSheetType())) {
                    BigDecimal totalOrdAmt = new BigDecimal(0);//주문금액 총 합계
                    BigDecimal totalArsDsnAmt = new BigDecimal(0);//ARS 할인
                    BigDecimal totalLumpSumDsnAmt = new BigDecimal(0);//일시불 할인 금액
                    BigDecimal totalPromoDsnAmt = new BigDecimal(0);//프로모션 할인 금액
                    BigDecimal totalPreDsnAmt = new BigDecimal(0);//즉시할인 총 합계(가격할인, 가격중복할인)
                    BigDecimal totalCardDsnAmt = new BigDecimal(0);//카드 즉시 할인
                    BigDecimal totalSlPcAmt = new BigDecimal(0);//상품 총 판매금액 합계
                    BigDecimal totalPnAlwnAmt = new BigDecimal(0);//적립예정금액

                    BigDecimal totalKtPromoDsnAmt = new BigDecimal(0); //KT멤버십 연동 프로모션 가격할인 합계

                    int maxDlvCnt = 0;
                    StringBuffer ordPrdIds	= new StringBuffer();			//상품ID:수량,상품ID:수량...

                    DeliveryFeeProductSVO deliveryFeeProductSVO = null;
                    // 카드 즉시 할인 정보를 위한 중복 상품코드 확인
//                    boolean isCardinstantDiscount = orderSheetRVO.getOrderProductList().size() == 1 ? true : false;
                    List<String> containsProdList = new ArrayList<String>();
					for (OrderSheetProductRVO prdRVO : orderSheetRVO.getOrderProductList()) {
						//중복된 상품은 담지 않음
						if (!containsProdList.contains(prdRVO.getPrdId())) {
							containsProdList.add(prdRVO.getPrdId());
						}
					}

					boolean isCardinstantDiscount = containsProdList.size() == 1 ? true : false;
                    String dpPrdId = "";
                    PromotionResponse promoRtnVo = null;

					for (OrderSheetProductRVO ordVo : orderSheetRVO.getOrderProductList()) {
                        ordVo.setInstprId(svo.getInstprId());
                        ordVo.setMdfprId(svo.getMdfprId());
                        ordVo.setCstGdTpCd(svo.getCstGdTpCd());
                        ordVo.setServiceChannel(svo.getServiceChannel());
                        ordVo.setAppKind(svo.getAppKind());
                        ordVo.setDeviceType(svo.getDeviceType());
                        //TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                        String svoCardCode = "033".equals(StringUtil.defaultString(svo.getCardCode()))?"031":svo.getCardCode();

                        // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
                        if(ordVo.getDpPrdId().equals(dpPrdId)) {
                            setPromotion(ordVo, isLogin, svoCardCode, svo.getInttMmsYn(), isCardinstantDiscount, promoRtnVo);
                        } else {
                            promoRtnVo = setPromotion(ordVo, isLogin, svoCardCode, svo.getInttMmsYn(), isCardinstantDiscount);
                        }
                        dpPrdId = ordVo.getDpPrdId();

                        //가격할인 적용된 금액으로 부가세 금액 계산
                        if (ordVo.getSlVatRt().compareTo(BigDecimal.ZERO) > 0) {       //부가세율이 있는 경우만
                            // 부가세율 10 이면, 총금액 /1.1
                            //순금액
                            BigDecimal supAmt = ordVo.getOrdAmt().divide(((ordVo.getSlVatRt().add(BigDecimal.valueOf(100))).divide(BigDecimal.valueOf(100))), BigDecimal.ROUND_HALF_UP);
                            //부가세 금액
                            BigDecimal vatAmt = ordVo.getOrdAmt().subtract(supAmt);
                            ordVo.setSlVatAmt(vatAmt);
                        }

                        totalOrdAmt = totalOrdAmt.add(ordVo.getOrdAmt());//주문금액
                        maxDlvCnt += ordVo.getOrdQty();//총 상품 갯수

                        //kt멤버십  연동 최종 합계 금액 계산  b2c추가
                        if (ordVo.getPromoDsnAmt().compareTo(BigDecimal.ZERO) > 0) {
                            for(OrderPromoRVO promo : ordVo.getPromoDscList()) {
                                if( CodeConstants.BZET_KT_MEMBERS_NOTE_STR.equals(promo.getEventNote())) {
                                    totalKtPromoDsnAmt = totalKtPromoDsnAmt.add(promo.getApplyRealPrice());
                                }
                            }
                        }

                        /*
                        BigDecimal test = new BigDecimal("63000");
                        abctest = ordVo.getSlPc().multiply(BigDecimal.valueOf(ordVo.getOrdQty())).subtract(ordVo.getLumpSumDsnAmt().add(ordVo.getPromoDsnAmt()).add(ordVo.getArsDsnAmt()).add(ordVo.getCardDsnAmt()));
                            if(ordVo.getPromoPointList() != null && ordVo.getPromoPointList().size() > 0){
                                for(OrderPromoRVO orderPromoRVO : ordVo.getPromoPointList()){
                                	// 2021.06.11 기준 정립금 테스트

                                	if(abctest.subtract(test).compareTo(BigDecimal.ZERO) < 0) {
                                		orderPromoRVO.setApStdAmt(test);
                                	}
                                	if(abctest.subtract(orderPromoRVO.getApStdAmt()).compareTo(BigDecimal.ZERO) > 0) {


                                		totalPnAlwnAmt = totalPnAlwnAmt.add(ordVo.getPnAlwnAmt());//적립 예정금액 합계


                                	}
                                }
                            }
                            */
                        totalArsDsnAmt = totalArsDsnAmt.add(ordVo.getArsDsnAmt());//ARS 할인 금액
                        totalLumpSumDsnAmt = totalLumpSumDsnAmt.add(ordVo.getLumpSumDsnAmt());//일시불 할인 금액
                        totalPromoDsnAmt = totalPromoDsnAmt.add(ordVo.getPromoDsnAmt());//프로모션 할인 금액  (가격일반할인 /임직원할인/1.5요금제할인 + 가격중복할인)
                        totalPreDsnAmt = totalPreDsnAmt.add(ordVo.getLumpSumDsnAmt()).add(ordVo.getPromoDsnAmt()).add(ordVo.getArsDsnAmt()).add(ordVo.getCardDsnAmt());//ARS 할인 + 프로모션 할인 + 일시불할인 + 카드즉시할인
                        totalCardDsnAmt = totalCardDsnAmt.add(ordVo.getCardDsnAmt());//카드 즉시 할인
                        totalSlPcAmt = totalSlPcAmt.add(ordVo.getSlPc().multiply(BigDecimal.valueOf(ordVo.getOrdQty())));//판매가
                        totalPnAlwnAmt = totalPnAlwnAmt.add(ordVo.getPnAlwnAmt());//적립 예정금액 합계
                        ordPrdIds.append(ordVo.getUntPrdId()).append(":").append(ordVo.getOrdQty()) .append(",");

                        //배송비 계산할 상품 set
                        deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                        deliveryFeeProductSVO.setPrdId(ordVo.getPrdId());
                        deliveryFeeProductSVO.setUntSeq(ordVo.getUntSeq());
                        deliveryFeeProductSVO.setOrdQty(ordVo.getOrdQty());
                        deliveryFeeProductSVO.setOrdAmt(ordVo.getOrdAmt());

                        boolean tmpYn = false;
                        if(ordVo.getCardLongTermInterestFeeList() != null && ordVo.getCardLongTermInterestFeeList().size() > 0) {
                        	for(CardRVO card : ordVo.getCardLongTermInterestFeeList()) {
                        		if(CodeConstants.CARD_CODE_WRBC.equals(card.getCrcCtlId())) {
                        			wrbcYn = true;
                        		}
                        	}
                        	 wrbcYnList.add(tmpYn);
                        }
                    }

                    // 상품 중 우리BC 행사가 아닌 상품이 있으면 우리BC는 노출하지 않는다.
                    int cnt = 0;
                    for(boolean tmpYn : wrbcYnList) {
                    	if(!tmpYn) {
                    		cnt++;
                    	}
                    }
                    if(cnt > 0) {
                    	wrbcYn = false;
                    }else {
                    	wrbcYn = true;
                    }


                    BigDecimal totalDeliveryFee = svo.getTotalDeliveryFee() == null ? BigDecimal.ZERO :  svo.getTotalDeliveryFee();

                    orderSheetRVO.setTotalKtPromoDsnAmt(totalKtPromoDsnAmt);//KT멤버십 연동 프로모션 가격할인 합계
                    orderSheetRVO.setTotalOrdAmt(totalOrdAmt);//주문금액
                    orderSheetRVO.setTotalArsDsnAmt(totalArsDsnAmt);//ARS 할인 금액
                    orderSheetRVO.setTotalLumpSumDsnAmt(totalLumpSumDsnAmt);//일시불할인
                    orderSheetRVO.setTotalPromoDsnAmt(totalPromoDsnAmt);//프로모션 할인 금액  (가격일반할인 /임직원할인/1.5요금제할인 + 가격중복할인)

                    orderSheetRVO.setTotalPreDsnAmtOnlyPmo(totalPreDsnAmt); //프로모션(ARS 할인 + 프로모션 할인 + 일시불할인)
                    orderSheetRVO.setTotalPreDsnAmtOnlyCpn(svo.getTotalCouponAmt()); //쿠폰만

                    totalPreDsnAmt = totalPreDsnAmt.add(svo.getTotalCouponAmt()); // 적립금 제외, 쿠폰금액만 합산
                    orderSheetRVO.setTotalPreDsnAmt(totalPreDsnAmt);////ARS 할인 + 프로모션 할인 + 일시불할인
                    orderSheetRVO.setTotalPreDsnRt(totalPreDsnAmt.multiply(BigDecimal.valueOf(100)).divide((totalSlPcAmt.add(totalDeliveryFee)), 1, BigDecimal.ROUND_HALF_UP));////ARS 할인 + 프로모션 할인 + 일시불할인
                    orderSheetRVO.setTotalCardDsnAmt(totalCardDsnAmt);//카드 즉시 할인
                    orderSheetRVO.setTotalCardDsnRt(totalCardDsnAmt.multiply(BigDecimal.valueOf(100)).divide((totalSlPcAmt.add(totalDeliveryFee)), 1, BigDecimal.ROUND_HALF_UP));//카드 즉시 할인 비율



                    orderSheetRVO.setMaxDlvCnt(maxDlvCnt);//총 상품 갯수
                    orderSheetRVO.setTotalSlPcAmt(totalSlPcAmt);//판매가
                    orderSheetRVO.setTotalPnAlwnAmt(totalPnAlwnAmt);//적립 예정금액 합계
                    orderSheetRVO.setOrdPrdIds(ordPrdIds.toString().substring(0, ordPrdIds.length()-1));

                    orderSheetRVO.setTotalDsnRt((orderSheetRVO.getTotalPreDsnAmt().add(orderSheetRVO.getTotalCardDsnAmt())).multiply(BigDecimal.valueOf(100)).divide((orderSheetRVO.getTotalSlPcAmt().add(totalDeliveryFee)),2,BigDecimal.ROUND_HALF_UP));//주문금액 총 할인율

                    //최소 청구 할인 가져 오기
                    List<CardRVO> minimBillingDiscountList = OrderUtil.minimBillingDiscount(orderSheetRVO.getOrderProductList());
                    orderSheetRVO.setMinimBillingDiscountList(minimBillingDiscountList);

                    BigDecimal rlTotalOrdAmt = totalOrdAmt.subtract(svo.getUsePssPnAmt()).subtract(svo.getTotalCouponAmt()).add(svo.getTotalDeliveryFee()).subtract(svo.getUseAlphaPnAmt());
                    orderSheetRVO.setRlTotalOrdAmt(rlTotalOrdAmt);

                    //설정 카드 청구 할인 최저 가져 오기
                    orderSheetRVO.setMinimBillingDiscount(BigDecimal.ZERO);//카드 최소는 0을 넣고 아래에서 있으면 넣는다.
                    orderSheetRVO.setMinimBillingDiscountCardName("");
                	orderSheetRVO.setMinimBillingDiscountAmt(BigDecimal.ZERO);
                    if(minimBillingDiscountList != null && minimBillingDiscountList.size() > 0){
                        for(CardRVO rvo : minimBillingDiscountList) {
                        	//TODO 2020-01-06 청구 할인
                        	//TODO KSHOPSR-2092 카드 결제 UI 개선 - 우리카드 추가 및 카드 결제 안내문구 개선
                            String crcCtlId = "033".equals(StringUtil.defaultString(svo.getCardCode()))?"031":svo.getCardCode();
                        	if (StringUtils.defaultString(crcCtlId).equals(rvo.getCrcCtlId()) && rlTotalOrdAmt.compareTo(rvo.getApStdAmt()) >= 0){
                                orderSheetRVO.setMinimBillingDiscount(rvo.getOfrAmt());
                                //2020-01-21 orderSheetRVO 에 청구 할인 이벤트 아이디 추가
                                orderSheetRVO.setBillingDsnEventId(rvo.getIntgEventId());

                                BigDecimal minimBillingDiscountAmt = rlTotalOrdAmt.multiply(orderSheetRVO.getMinimBillingDiscount()).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP);
                            	orderSheetRVO.setMinimBillingDiscountCardName(rvo.getCardCoNm());
                            	if(rvo.getMaxDsnAmt() == null || BigDecimal.ZERO.equals(rvo.getMaxDsnAmt()) || minimBillingDiscountAmt.compareTo(rvo.getMaxDsnAmt()) < 0) {
                            		orderSheetRVO.setMinimBillingDiscountAmt(rlTotalOrdAmt.subtract(minimBillingDiscountAmt));
                            	}else {
                            		orderSheetRVO.setMinimBillingDiscountAmt(rlTotalOrdAmt.subtract(rvo.getMaxDsnAmt()));
                            	}
                            }
                        }
                    }

                    BigDecimal maxRlTotalOrdAmt = BigDecimal.ZERO;
                    if(StringUtil.isEmpty(SessionUtil.getEmYn()) || CodeConstants.YN_N.equals(SessionUtil.getEmYn())) {
                        maxRlTotalOrdAmt = (orderSheetRVO.getRlTotalOrdAmt().add(svo.getUsePssPnAmt()).add(svo.getUseAlphaPnAmt()).subtract(totalDeliveryFee)).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(orderSheetRVO.getSaveamtUseRate()));
                    }else{
                        maxRlTotalOrdAmt = orderSheetRVO.getRlTotalOrdAmt().add(svo.getUsePssPnAmt()).add(svo.getUseAlphaPnAmt()).divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(orderSheetRVO.getSaveamtUseRate()));
                    }
                    if(orderSheetRVO.getUsePssPnAmt().compareTo(maxRlTotalOrdAmt) > 0){
                        orderSheetRVO.setMaxUsePssPnAmt(maxRlTotalOrdAmt);
                    }else{
                        orderSheetRVO.setMaxUsePssPnAmt(orderSheetRVO.getUsePssPnAmt());
                    }

                    if(!wrbcYn && orderSheetRVO != null && orderSheetRVO.getCardCodeList() != null) {
                    	CardCodeVO tmpCard = new CardCodeVO();
                    	for(CardCodeVO card : orderSheetRVO.getCardCodeList()) {
                    		if(CodeConstants.CARD_CODE_WRBC.equals(card.getCrcCtlId())){
                    			tmpCard = card;
                    		}
                    	}
                    	orderSheetRVO.getCardCodeList().remove(tmpCard);
                    }

                    // KSHOPSR-784 즉시카드할인 노출속도 개선 - 동일한 상품인경우만 즉시 카드 할인 적용되기 때문에  첫번재 즉시카드할인 프로모션 정보 가져와서 set하기
                    if (isCardinstantDiscount && orderSheetRVO.getOrderProductList().get(0).getPromoCardList().size() > 0) {
                    	orderSheetRVO.setTotalPromoCardList(orderSheetRVO.getOrderProductList().get(0).getPromoCardList());
                    }
                }

                //KSHOPSR-1227 EC, MC 인지 파악후 그에 맞는 ordMdaTpCd 셋팅
                if (CodeConstants.EC.equals(isEc)) {
                    OrderUtil.setEcLoginInfo(orderSheetRVO);
                } else {
                    OrderUtil.setMcLoginInfo(orderSheetRVO);
                }
                createTempOrderDscInfo(orderSheetRVO, svo);

                //2020.05.11 정률 계산시 쿠폰 할인 금액이 변경되지 않아 주문서 금액 계산시 쿠폰 리스트를 새로 조회(일시불 할인으로 인한 할인금액이 변경됨)
                if(isLogin) {
                    getTempOrderCouponList(svo, orderSheetRVO);
                }




            }
        }catch (RestException e){
            throw e;
        } catch (ResourceAccessException e) {
            LOG.info("주문서 페이지 데이타 조회 오류 ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
               LOG.info("주문서 페이지 데이타 조회 오류 Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return orderSheetRVO;
    }

    private void setProductDeliveryFee(OrderSheetRVO orderSheetRVO, DeliverFeeSumRVO deliveryFee){
        if(orderSheetRVO != null && !orderSheetRVO.getOrderProductList().isEmpty()) {
            for (OrderSheetProductRVO orderSheetProductRVO : orderSheetRVO.getOrderProductList()) {
                if(deliveryFee != null && !deliveryFee.getDeliveryRVOList().isEmpty() && !deliveryFee.getDeliveryRVOList().get(0).getDeliveryFeeList().isEmpty())
                for (DeliveryFeeRVO deliveryFeeRVO : deliveryFee.getDeliveryRVOList().get(0).getDeliveryFeeList()) {
                    if (deliveryFeeRVO.getPrdId() != null && deliveryFeeRVO.getPrdId().equals(orderSheetProductRVO.getPrdId())) {
                        orderSheetProductRVO.setDeliveryFee(deliveryFeeRVO.getSubSumDlvf());
                    }
                }
            }
            orderSheetRVO.setTotalDeliveryFee(Optional.ofNullable(deliveryFee).orElse(new DeliverFeeSumRVO()).getTotalDeliveryFee());
        }
    }


    /**
     * 주문상품의 프로모션 정보 설정
     *
     * @param ordVo
     * @return
     * @throws Exception
     * @throws RestException
     */
    private PromotionResponse setPromotion(OrderSheetProductRVO ordVo, Boolean isLogin, String crcCtlId, String lmsmDsnYn, boolean isCardinstantDiscount) throws RestException {
        return this.setPromotion(ordVo, isLogin, crcCtlId, lmsmDsnYn, isCardinstantDiscount, null);
    }

    /**
     * 주문상품의 프로모션 정보 설정
     * KSHOPSR-4528 동일상품 여러개 주문하는 경우 조회한 프로모션 정보 재 사용
     *
     * @param ordVo
     * @return
     * @throws Exception
     * @throws RestException
     */
    private PromotionResponse setPromotion(OrderSheetProductRVO ordVo, Boolean isLogin, String crcCtlId, String lmsmDsnYn, boolean isCardinstantDiscount, PromotionResponse promoRtnVo) throws RestException {
    	HttpServletRequest request = CommonUtil.getHttpServletRequest();
    	
    	String payboocYn = CodeConstants.YN_N;
		String allianceCode = CommonUtil.getCookie(request, SessionUtil.ALLIANCECODE);
		if (StringUtil.isNotEmpty(allianceCode) && staticUrlManager.getPayboocWithCode().equals(allianceCode)) {
			payboocYn = CodeConstants.YN_Y;
		}
		
        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
        promotionTargetSVO.setPrdId(ordVo.getDpPrdId()); // 전시상품기준으로 프로모션 조회
        promotionTargetSVO.setSlMdaTpCd(ordVo.getSlMdaTpCd());
        promotionTargetSVO.setOrdMdaTpCd(ordVo.getOrdMdaTpCd());
        promotionTargetSVO.setLmsmDsnYn(StringUtils.defaultString(lmsmDsnYn,"Y"));
        promotionTargetSVO.setOrdQty(ordVo.getOrdQty());
        promotionTargetSVO.setAllCoId(ordVo.getAllCoId());
        if(isLogin){
            promotionTargetSVO.setCstId(ordVo.getCstId());
            promotionTargetSVO.setCstGdTpCd(ordVo.getCstGdTpCd());
        }
        promotionTargetSVO.setPayboocYn(payboocYn);
        promotionTargetSVO.setServiceChannel(ordVo.getServiceChannel());
        promotionTargetSVO.setAppKind(ordVo.getAppKind());
        promotionTargetSVO.setDeviceType(ordVo.getDeviceType());
        if(promoRtnVo == null) {
            promotionTargetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
            promoRtnVo = promotionService.getPromotion(promotionTargetSVO);
        }
        LOG.info("OrderSheetServiceImpl.setPromotion : {}, result : {}", promotionTargetSVO, promoRtnVo);
        OrderUtil.setPromotion(ordVo,promoRtnVo, isLogin,crcCtlId, isCardinstantDiscount);

        return promoRtnVo;
    }


    /**
     *
     * 임시주문 할인정보 저장 API 호출 method
     *
     * @see OrderSheetOldService#selectTempOrderBscInfo(int)
     */


    /**
     *
     * @param svos
     * @return
     * @throws RestException
     */
    public Boolean createTempOrderDscInfo(OrderSheetRVO rvo, OrderSheetSVO svo) throws RestException {
        //사용 금액에 따른 적립금 계산
    	Map<String, BigDecimal> cpnAmtPrdMap = new HashMap<String, BigDecimal>();

    	BigDecimal totalPnAlwnAmt = BigDecimal.ZERO;

    	if(rvo.getCpnAmtPrdList() != null && rvo.getCpnAmtPrdList().size() > 0) {
    		for(TempOrderCouponAmtProductRVO cpnAmtPrdVo : rvo.getCpnAmtPrdList()) {
    			cpnAmtPrdMap.put(String.valueOf(cpnAmtPrdVo.getTmpOrdDtlSeq()).concat(cpnAmtPrdVo.getUntPrdId()), cpnAmtPrdVo.getDsnAmt());
    		}

    	}

        if(rvo.getOrderProductList() != null && rvo.getOrderProductList().size() > 0){
            for(OrderSheetProductRVO productRVO : rvo.getOrderProductList()){
                if(productRVO.getPromoPointList() != null && productRVO.getPromoPointList().size() > 0){
                    for(OrderPromoRVO orderPromoRVO : productRVO.getPromoPointList()){
                    	String tmpSeqUntPrdId = String.valueOf(productRVO.getTmpOrdDtlSeq()).concat(productRVO.getUntPrdId());
                    	BigDecimal couponAmt = cpnAmtPrdMap.get(tmpSeqUntPrdId)!=null?cpnAmtPrdMap.get(tmpSeqUntPrdId):BigDecimal.ZERO;

                    	//2021.06.21 KSHOPSR-3777 구매적립금 기준금액 적용
                    	if((productRVO.getOrdAmt().subtract(couponAmt)).subtract(orderPromoRVO.getApStdAmt()).compareTo(BigDecimal.ZERO) > 0) {
	                        if(CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(orderPromoRVO.getFeeRtAmntTpCd())){
	                            /*
	                                적립금 계산
	                                상품별 결제 금액 / 총 결제 금액 * 적립금사용을 제외한 결제 금액 * 적립율 / 상품 갯수 후 소수점 버림 * 상품 갯수
	                             */
	                            BigDecimal applyRealPrice = (productRVO.getOrdAmt().subtract(couponAmt))
	                            		.multiply(rvo.getRlTotalOrdAmt().add(svo.getUseAlphaPnAmt()).subtract(svo.getTotalDeliveryFee()))
	                            		.multiply(orderPromoRVO.getOfrAmt())
	                            		.divide((svo.getUsePssPnAmt().add(rvo.getRlTotalOrdAmt().add(svo.getUseAlphaPnAmt()).subtract(svo.getTotalDeliveryFee()))),100,BigDecimal.ROUND_FLOOR)
	                                    .divide(BigDecimal.valueOf(100),100,BigDecimal.ROUND_FLOOR)
	                                    .divide(BigDecimal.valueOf(productRVO.getOrdQty()),0,BigDecimal.ROUND_FLOOR);
	                            BigDecimal maxSvngAmt = orderPromoRVO.getMaxSvngAmt();
	                            LOG.info("PromoPoint : {}", svo.getCstId());
	                            LOG.info("PromoPoint intgEventId : {}", orderPromoRVO.getIntgEventId());
	                            LOG.info("PromoPoint : {}, {}, {}, {}", productRVO.getOrdAmt(), couponAmt, svo.getUsePssPnAmt(), rvo.getRlTotalOrdAmt());
	                            LOG.info("PromoPoint : {}, {}, {}, {}", orderPromoRVO.getOfrAmt(), productRVO.getOrdQty(), applyRealPrice, maxSvngAmt);
	                            if(maxSvngAmt.compareTo(applyRealPrice) < 0) {
	                            	applyRealPrice = maxSvngAmt;
	                            }

	                            orderPromoRVO.setShopBrnAmt(applyRealPrice.divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(orderPromoRVO.getShopBrnAmt()).multiply(BigDecimal.valueOf(orderPromoRVO.getPrchCont())));
	                            orderPromoRVO.setDlrBrnAmt(applyRealPrice.divide(BigDecimal.valueOf(100),2,BigDecimal.ROUND_HALF_UP).multiply(orderPromoRVO.getDlrBrnAmt()).multiply(BigDecimal.valueOf(orderPromoRVO.getPrchCont())));
	                            orderPromoRVO.setApplyRealPrice(applyRealPrice);

	                            totalPnAlwnAmt = totalPnAlwnAmt.add(applyRealPrice.multiply(BigDecimal.valueOf(productRVO.getOrdQty())));
	                        }else {
	                        	if(orderPromoRVO.getOfrAmt() != null) {
	                        		totalPnAlwnAmt = totalPnAlwnAmt.add(orderPromoRVO.getOfrAmt());
	                        	}
	                        }

                    	}
                    	//2021.06.21 KSHOPSR-3777 구매적립금 기준금액 적용 END
                    }
                }
            }
        }

        // 예상적립금
        rvo.setTotalPnAlwnAmt(totalPnAlwnAmt);

        Boolean result = false;
        try {
            //임시주문서 할인정보 등록
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/createTempOrderDscInfo", rvo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), Boolean.class);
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

        return result;
    }


    @Override
    public DeliverFeeSumRVO findDeliveryFeeSumList(DeliveryFeeSVO[] svo) throws RestException {
        DeliverFeeSumRVO deliverFeeSumRVO = new DeliverFeeSumRVO();

        try {
            RestResponse<DeliverFeeSumRVO> restResponse = ((ResponseEntity<RestResponse<DeliverFeeSumRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/deliveryFee/findDeliveryFeeSumList", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                deliverFeeSumRVO = objectMapper.convertValue(restResponse.getData(), DeliverFeeSumRVO.class);
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return deliverFeeSumRVO;
    }

    @Override
    public List<OrderInttMmsCardCodeRVO> findOrderInttMms(OrderInttMmsSVO svo) throws RestException{
        OrderInttMmsRVO rvo = new OrderInttMmsRVO();
        boolean wrbcYn = false;
        boolean isSamePrdId = true;
        boolean longPromotionYn = false;

        List<OrderInttMmsDetailRVO> removeOrderInttMmsDetailList = new ArrayList<OrderInttMmsDetailRVO>();
        try {
            RestResponse<OrderInttMmsRVO> restResponse = ((ResponseEntity<RestResponse<OrderInttMmsRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/findOrderInttMms", svo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), OrderInttMmsRVO.class);

                if(rvo.getPrdIdList() != null && rvo.getPrdIdList().size() > 0) {

                    String prdId = "";

                    for(int i = 0 ; i < rvo.getPrdIdList().size() ; i++){//상품


                        //동일 상품 존재 여부 확인
                        for(int j = 0 ; j < rvo.getPrdIdList().size() ; j++){

                            if (!rvo.getPrdIdList().get(i).equals(rvo.getPrdIdList().get(j))) {
                                //동일 상품 주문, 다른 상품 주문시 다른 장기 무의자 셋팅을 위해
                                isSamePrdId = false;
                                break;
                            }

                        }

                        prdId = rvo.getPrdIdList().get(i);

                        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                        promotionTargetSVO.setPrdId(prdId);
                        promotionTargetSVO.setSlMdaTpCd(svo.getSlMdaTpCd());
                        promotionTargetSVO.setServiceChannel(svo.getServiceChannel());
                        promotionTargetSVO.setAppKind(svo.getAppKind());
                        promotionTargetSVO.setDeviceType(svo.getDeviceType());
                        PromotionResponse promoRtnVo = promotionService.getPromotion(promotionTargetSVO);

                        // 장기무이자 프로모션 체크 (장바구니 상품결제시 두상품에 모두 서로다른 장기무이자가 걸려져있을때)
                        if (promoRtnVo.getCardLongTermInterestFeeList() != null && promoRtnVo.getCardLongTermInterestFeeList().size() > 0) {
                        	for (OrderInttMmsCardCodeRVO cardCodeInfo : rvo.getInttMmsList()) { //조회된 무이자개월수
                        		int longPromoCnt = 0;
                        		for(CardRVO cardRVO : promoRtnVo.getCardLongTermInterestFeeList()){//프로모션
                        			if((cardCodeInfo.getCardCode().equals(cardRVO.getCrcCtlId()) || "Y".equals(cardRVO.getWhlCardCoYn()))
                                			&& svo.getRlTotalOrdAmt().compareTo(cardRVO.getApStdAmt()) >= 0
                                	){
                        				longPromoCnt++;
                        				if (cardCodeInfo.getLongPromotionCnt() > 0) {
                        					cardCodeInfo.setLongPromotionCnt(cardCodeInfo.getLongPromotionCnt() + longPromoCnt);
                        				} else {
                        					cardCodeInfo.setLongPromotionCnt(longPromoCnt);
                        				}

                                    	break;
                                    }
                                }
                        	}
                        }

                        if (promoRtnVo.getCardLongTermInterestFeeList() != null && promoRtnVo.getCardLongTermInterestFeeList().size() > 0) {
                        	longPromotionYn = true;
                        	for (OrderInttMmsCardCodeRVO cardCodeInfo : rvo.getInttMmsList()) { //조회된 무이자개월수
                        		for(CardRVO cardRVO : promoRtnVo.getCardLongTermInterestFeeList()){//프로모션
//                                    if((svo.getCardCode().equals(cardRVO.getCrcCtlId()) || "Y".equals(cardRVO.getWhlCardCoYn()))
//                                            && svo.getRlTotalOrdAmt().compareTo(cardRVO.getApStdAmt()) >= 0
//                                    ){
                                	if((cardCodeInfo.getCardCode().equals(cardRVO.getCrcCtlId()) || "Y".equals(cardRVO.getWhlCardCoYn()))
                                			&& svo.getRlTotalOrdAmt().compareTo(cardRVO.getApStdAmt()) >= 0
                                	){
                                		if("10".equals(cardRVO.getAllCardEventTpCd())){//장기무이자 조회
                                        	if (isSamePrdId) {
                                        		//주문에 동일 상품만 존재 한다면 최대 장기 셋팅 실행
                                                if((i == 0 && cardCodeInfo.getMinCardIntfInttMms() == 0) || cardRVO.getCardIntfInttMms() > cardCodeInfo.getMinCardIntfInttMms()){
                                                	cardCodeInfo.setMinCardIntfInttMms(cardRVO.getCardIntfInttMms());
                                                }
                                            } else {
                                            	//주문에 다른 상품이 존재 한다면 최소 장기 셋팅 실행
                                            	if((i == 0 && cardCodeInfo.getMinCardIntfInttMms() == 0) || cardRVO.getCardIntfInttMms() < cardCodeInfo.getMinCardIntfInttMms()){
                                            		cardCodeInfo.setMinCardIntfInttMms(cardRVO.getCardIntfInttMms());

                                                }
                                            }
                                        }
                                    }

                                    if(CodeConstants.CARD_CODE_WRBC.equals(cardRVO.getCrcCtlId())) {
                                    	wrbcYn = true;
                                    }
                                }
                        	}
                           // rvo.setInttMmsList(cardCodeInfo);
                        } else {
                        	// minCardIntfInttMms 초기화
                        	longPromotionYn = false;

                        }
                    }
                }

                for (OrderInttMmsCardCodeRVO cardCode : rvo.getInttMmsList()) {
                	// 상품의 갯수와 장기무이자 갯수가 동일하지 않을경우 장기무이자 초기화 처리
                	if (cardCode.getLongPromotionCnt() != rvo.getPrdIdList().size()) {
                		cardCode.setMinCardIntfInttMms(0);
                	}

                	for(OrderInttMmsDetailRVO orderInttMmsDetailRVO : cardCode.getOrderInttMmsDetailList()){
                		// 장기무이자프로모션 무이자여부값 셋팅
                		if(longPromotionYn && cardCode.getMinCardIntfInttMms() > 0 ) {

                    		if(orderInttMmsDetailRVO.getInstallmentMonth() <= cardCode.getMinCardIntfInttMms() && CodeConstants.YN_Y.equals(orderInttMmsDetailRVO.getIntfYn())){/*YONGHO 불가 여부 기능 추가*/
                                orderInttMmsDetailRVO.setInterestFreeYn("Y");
                            }else{
                                orderInttMmsDetailRVO.setInterestFreeYn("N");
                            }
                    	}

                    	if(cardCode.getMinCardIntfInttMms() > 0 && orderInttMmsDetailRVO.getInstallmentMonth() > cardCode.getMinCardIntfInttMms()) {
                        	removeOrderInttMmsDetailList.add(orderInttMmsDetailRVO);
                        }

                        if((!longPromotionYn || cardCode.getMinCardIntfInttMms() == 0) && orderInttMmsDetailRVO.getInstallmentMonth() > 12) {
                        	removeOrderInttMmsDetailList.add(orderInttMmsDetailRVO);
                        }
                    }

                	if (removeOrderInttMmsDetailList != null && removeOrderInttMmsDetailList.size() > 0) {
                		for(OrderInttMmsDetailRVO removeOrderInttMmsDetailRVO : removeOrderInttMmsDetailList){
                			cardCode.getOrderInttMmsDetailList().remove(removeOrderInttMmsDetailRVO);
                        }
                	}


                    //if(CodeConstants.CARD_CODE_WRBC.equals(svo.getCardCode())) {
                    if(wrbcYn && cardCode.getOrderInttMmsDetailList() != null && cardCode.getOrderInttMmsDetailList().size() == 0) {
                    	OrderInttMmsDetailRVO inttMmsVo = new OrderInttMmsDetailRVO();
                    	inttMmsVo.setInstallmentMonth(36);
                    	inttMmsVo.setInterestFreeYn("Y");
                    	inttMmsVo.setIntfYn("Y");
                    	cardCode.getOrderInttMmsDetailList().add(inttMmsVo);
                    }
                }

                // KSHOPSR-9523 씨티카드인경우 12개월까지 노출 처리
                if (StringUtil.isNotEmpty(svo.getInttMmsPayType()) && ("ALPHAPAY".equals(svo.getInttMmsPayType()) || "APPCARD".equals(svo.getInttMmsPayType()))) {
                	for (String cardCode : svo.getCardCodeList()) {
                		if ("036".equals(cardCode)) {
                			setCityCardInttMnsList(cardCode, rvo);
                		}
                	}
                } else {
                	if ("036".equals(svo.getCardCode())) {
                		setCityCardInttMnsList(svo.getCardCode(), rvo);
                	}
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

        return rvo.getInttMmsList();
    }

    /**
     *  임시 주문의 사용가능한 쿠폰  API 호출 method(최초 주문서 진입시 쿠폰 자동 적용시 임시할인테이블에 저장 용도)
     *
     * @param tmpOrdSeq : 임시주문서 번호
     *              cstId : 주문회원ID
     *  @return : 사용가능한 쿠폰 리스트
     * @throws RestException
     */
    public boolean insertTempOrderCouponList(TempOrderCouponSVO couponSVo, List<TempOrderCouponRVO> cpnList) throws RestException {

    	List<TempOrderPromoVO> saveCpnList = new ArrayList<TempOrderPromoVO>();
    	List<TempOrderSearchRVO> prdList = new ArrayList<TempOrderSearchRVO>();
    	TempOrderCouponSVO svo = new TempOrderCouponSVO();
    	boolean returnVal = true;

    	svo.setCstId(couponSVo.getCstId());
    	svo.setTmpOrdSeq(couponSVo.getTmpOrdSeq());


    	try {
    		RestResponse<List<TempOrderSearchRVO>> restResponse = ((ResponseEntity<RestResponse<List<TempOrderSearchRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getTempOrderPrdListIncDscAmt", svo, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	prdList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<TempOrderSearchRVO>>(){});
            }

            for(TempOrderSearchRVO prdVO : prdList) {
            	for(TempOrderCouponRVO cpnVO : cpnList) {
            	    /**
            	     * NKSHOPEMC-216 -> 2) 동일상품 다른 옵션 2개 이상 구매시 주문 실패.
            	     * - 해당 사항은 PG사에서 return된 결제 금액과 조회 해온 결제 금액이 맞는지 체크 하는 로직에서 다르게 나와 exception을 발생 시키는 것.
            	     *   OrderPayController -> orderAmtValidation
            	     * - 쿠폰 적용시 상품 ID로만 장바구니 상품과 비교를 해서 데이터를 넣다보니 같은 종류의 상품이 2개 이상 주문 된다면 쿠폰이 적용된 상품이 1개여도 쿠폰을 2개 이상 생성 함.
            	     *   if(prdVO.getPrdId().equals(cpnVO.getPrdId()))
            	     * - 상품 속성상품 ID를 가져와 속성상품 ID까지 비교하게 처리
            	     * - 20200620 변경 복수쿠폰 적용 관련하여 같은 상품이 여러개일경우 상품으로 비교하면 1개의 쿠폰적용시에도 모든 상품에 쿠폰 적용.
            	     *   각 상품의 임시주문번호 비교로 변경
            	     */
//            		if(prdVO.getPrdId().equals(cpnVO.getPrdId()) && prdVO.getUntPrdId().equals(cpnVO.getUntPrdId())) {
            		if(prdVO.getTmpOrdSeq().equals(cpnVO.getTmpOrdSeq()) && prdVO.getTmpOrdDtlSeq().equals(cpnVO.getTmpOrdDtlSeq())) {
            			//1.마진률 계산
                    	//AS-IS 쿠폰 기준마진율 계산 (판매가 - 할인가 - 매체할인 - 쿠폰할인가 - 매입가 / 판매가 - 할인가 - 매체할인 - 쿠폰할인가) * 100
            			//Float margin = (((prdVO.getSlPc()*prdVO.getOrdQty()) - prdVO.getTotalDsnAmt() - cpnVO.getDsnAmt().floatValue() - (prdVO.getPrsPc()*prdVO.getOrdQty())) / ((prdVO.getSlPc()*prdVO.getOrdQty()) - prdVO.getTotalDsnAmt() - cpnVO.getDsnAmt().floatValue()))*100;
            			//LOG.debug("TEST : {}, {}, {}, {}", prdVO.getSlPc(), prdVO.getTotalDsnAmt(), cpnVO.getDsnAmt(), prdVO.getPrsPc());
            			//LOG.debug("TEST : {}, {}, {}", cpnVO.getStdMagnRt(), margin, cpnVO.getCpnTpCd());
                		//if(!CodeConstants.CPN_TP_CD_30.equals(cpnVO.getCpnTpCd()) && cpnVO.getStdMagnRt().floatValue() > margin) {
                		//	throw new RestException("9999", "마진률을 초과하여 쿠폰을  적용할 수 없습니다.");
                		//}else {
                			//2.데이터 세팅
                			TempOrderPromoVO saveCpnVO = new TempOrderPromoVO();
                			saveCpnVO.setTmpOrdSeq(prdVO.getTmpOrdSeq());
                			saveCpnVO.setTmpOrdDtlSeq(prdVO.getTmpOrdDtlSeq());
                			saveCpnVO.setIntgEventId(cpnVO.getIntgEventId());
                			saveCpnVO.setOfrClsClsfCd(CodeConstants.OFR_CLS_CLSF_CD_50);
                			saveCpnVO.setFeeRtAmntTpCd(cpnVO.getFeeRtAmntTpCd());
                			saveCpnVO.setOfrAmt(cpnVO.getDsnAmt());
                			saveCpnVO.setDlrId(prdVO.getDlrId());
                			saveCpnVO.setShopBrnAmt(cpnVO.getShopBrnAmt());
                			saveCpnVO.setDlrBrnAmt(cpnVO.getDlrBrnAmt());
                			saveCpnVO.setTotalDsnAmt(cpnVO.getDsnAmt());
                			saveCpnVO.setCpnId(cpnVO.getCpnId());
                			saveCpnVO.setCpnIseSeq(cpnVO.getCpnIseSeq());
                			saveCpnVO.setInstprId(couponSVo.getCstId());

                			saveCpnList.add(saveCpnVO);
                		//}
            		}
            	}
            }

            svo.setSaveCouponList(saveCpnList);

        	//3.데이터 저장.
            returnVal = insertTempOrderCouponInfoAPI(svo);

    	}catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

    	return returnVal;
    }

    /**
     *
     * 임시주문 쿠폰정보 저장 API 호출 method
     *
     * @see OrderSheetOldService#selectTempOrderBscInfo(int)
     */
    public Boolean insertTempOrderCouponInfoAPI(TempOrderCouponSVO saveCpnVo) throws RestException {
        Boolean result = false;
        try {
            //임시주문서 쿠폰정보 등록
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/insertTempOrderCouponInfo", saveCpnVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                result = objectMapper.convertValue(restResponse.getData(), Boolean.class);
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

        return result;
    }

    /**
     * 비회원 환불계좌 인증하기
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emc.cstord.web.service.MypageService#accountCheck(com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO)
     */
    @Override
    public RestResponse<?> accountCheck(AccountCheckSVO accountCheckSVO, HttpServletRequest request) throws RestException {
        try {
            if (accountCheckSVO.getBanksett() != null && accountCheckSVO.getBanksett().length() > 2) {
                accountCheckSVO.setBanksett(accountCheckSVO.getBanksett().substring(accountCheckSVO.getBanksett().length() - 2, accountCheckSVO.getBanksett().length()));
            }
            TossAccountCheckSVO svo = new TossAccountCheckSVO();
            svo.setLgdAccountno(accountCheckSVO.getNoacct());
            //svo.setLgdBuyerip(request.getRemoteAddr());
            svo.setLgdBuyerip(DeviceUtil.getClntIp(request));
            svo.setLgdBankcode(accountCheckSVO.getBanksett());
            svo.setLgdName(accountCheckSVO.getNmcomp());
            RestResponse<TossAccountCheckRVO> restTossResponse = ((ResponseEntity<RestResponse<TossAccountCheckRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/tossPay/accountCheck", svo, RestResponse.class, restUtil.getHeader())).getBody();
            TossAccountCheckRVO tossAccountCheckRVO = objectMapper.convertValue(restTossResponse.getData(), new TypeReference<TossAccountCheckRVO>() {

            });
            if (tossAccountCheckRVO.getMSzResCode() == null || !"0000".equals(tossAccountCheckRVO.getMSzResCode() )) {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "환불계좌 정보가 일치하지 않습니다.\n확인 후 다시 입력해 주세요.");
            }
            return  restTossResponse;
        }catch (RestException e){
            throw e;
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }


    /**
     * 개인통관부호 유효성체크
     *
     */
    public RestResponse<?> checkIndvIhrtCuclMark(CustomerSVO svo) throws RestException{
        RestResponse<?> restResponse = new RestResponse<String>();
        CommonUtil.setSystemId(svo);
        try {
            restResponse = ((ResponseEntity<RestResponse<String>>) restUtil.sendPOSTRestFul(ordApiUrl + "/customer/uniPassNumCheck", svo, RestResponse.class, restUtil.getHeader())).getBody();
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
    public HashMap<String, Object> presentAddTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException {
        HashMap<String, Object> returnMap = null;

        try {
            RestResponse<HashMap<String, Object>> restResponse = ((ResponseEntity<RestResponse<HashMap<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/present/addTempOrder", tempOrderMastSVO, RestResponse.class, restUtil.getHeader())).getBody();
            
            // 사은품 관련 오류 (상품상세 refresh처리를 위해 코드구분)
            if ("1001".equals(restResponse.getResultCode())) {
            	throw new OrderErrorCodeException("1001", restResponse.getResultMessage());
            }
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = restResponse.getData();
                if(StringUtil.isEmpty(SessionUtil.getCstId()) && StringUtil.isNotEmpty(tempOrderMastSVO.getCstIfyVal())) {
                    returnMap.put("tmpVar", tempOrderMastSVO.getCstIfyVal());
                }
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
        return returnMap;
    }

    public boolean isPresentTempOrder(String tmpOrdSeq) throws RestException {
        boolean isPresent = false;
        try {
            RestResponse<Boolean> restResponse = ((ResponseEntity<RestResponse<Boolean>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/selectTempPresentOrderYn", tmpOrdSeq, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                isPresent = restResponse.getData();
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

        return isPresent;
    }

    public PresentOrderInfoRVO getTmpPresentOrderInfo(int tmpOrdSeq) throws RestException {
        PresentOrderInfoRVO presentOrderInfoRVO = null;

        try {
            RestResponse<PresentOrderInfoRVO> restResponse = ((ResponseEntity<RestResponse<PresentOrderInfoRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/selectTmpPresentOrderInfo", Integer.toString(tmpOrdSeq), RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                presentOrderInfoRVO = objectMapper.convertValue(restResponse.getData(), PresentOrderInfoRVO.class);
            }

        } catch (RestException e){
            throw e;
        } catch (ResourceAccessException e) {
            LOG.info("주문서 페이지 데이타 조회 오류 ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("주문서 페이지 데이타 조회 오류 Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return presentOrderInfoRVO;
    }

    public CustomerDeliveryAddressDetailRVO getTmpOrderDelivery(int tmpOrdSeq) throws RestException {
        CustomerDeliveryAddressDetailRVO rvo = null;

        try {
            RestResponse<CustomerDeliveryAddressDetailRVO> restResponse = ((ResponseEntity<RestResponse<CustomerDeliveryAddressDetailRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/selectTmpOrderDelivery", tmpOrdSeq, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), new TypeReference<CustomerDeliveryAddressDetailRVO>(){});
            }

        } catch (RestException e){
            throw e;
        } catch (ResourceAccessException e) {
            LOG.info("주문서 페이지 데이타 조회 오류 ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.info("주문서 페이지 데이타 조회 오류 Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

        return rvo;
    }

    @Override
    public void setAutoCouponAmt(OrderSheetRVO orderSheetRVO, int tmpOrdSeq) throws RestException  {
    	//쿠폰 금액별 선 적용
        BigDecimal totalPromoCouponAmt = new BigDecimal(0);    //주문서에 표시될 총 할인 금액
        BigDecimal totalPromoNorDupCouponAmt = new BigDecimal(0);    //주문서에 표시될 일반쿠폰+중복쿠폰 할인 금액
        BigDecimal totalPromoDlvCouponAmt = new BigDecimal(0);    //주문서에 표시될 배송비 쿠폰 할인 금액
        int couponSelectCount = 0;  //주문서에 표시될 적용된 총 쿠폰 건수
        int couponNorDupSelectCount = 0;  //주문서에 표시될 적용된 일반+중복 쿠폰 건수

        List<TempOrderCouponRVO> cpnList = new ArrayList<TempOrderCouponRVO>(); //최대금액 적용한 쿠폰 리스트
        List<OrderSheetSelectCouponRVO> orderSheetSelectCouponRVOList = new ArrayList<OrderSheetSelectCouponRVO>(); //쿠폰 적용 시킬 selectbox id 리스트

        //상품 정보
        List<OrderSheetProductRVO> prdList = orderSheetRVO.getOrderProductList();

        if(prdList != null && prdList.size() > 0) {
            //적용된 쿠폰을 담아 중복 체크를 위한 리스트
            List<TempOrderCouponRVO> tempPromoCouponCpnIseSeqList   =   new ArrayList<TempOrderCouponRVO>();
            List<TempOrderCouponRVO> tempDupCouponCpnIseSeqList     =   new ArrayList<TempOrderCouponRVO>();
            List<TempOrderCouponRVO> tempDlvFeeCouponCpnIseSeqList  =   new ArrayList<TempOrderCouponRVO>();

            //상품별 쿠폰 리스트
            List<OrderCouponRVO> orderPromCouponList    =   null;
            List<OrderCouponRVO> orderDupCouponList     =   null;
            List<OrderCouponRVO> orderDlvCouponList     =   null;

            //쿠폰 적용을 위한 임시상품번호
            String tempPromPrdId    =   "";
            String tempDupPrdId     =   "";
            String tempDlvPrdId     =   "";
            // KSHOPSR-11045 제휴쿠폰 적용 대상/미대상 상품 장바구니 주문 개선
            String tempAllCoId		=	"";

            //화면 쿠폰 selectbox id
            int selectBoxId = 0;


            //주문 금액이 높은 상품에 최대 할인 금액으로 쿠폰 적용을 위해 상품 주문 금액이 높은 순으로 정렬 (ex. 주문 금액이 1000, 500 원 상품에 5% 할인 쿠폰이 있다면 1000원 상품에 쿠폰 적용)
            Collections.sort(prdList, new Comparator<OrderSheetProductRVO>() {
                @Override
                public int compare(OrderSheetProductRVO o1, OrderSheetProductRVO o2) {
                    if (o1.getOrdAmt().intValue() < o2.getOrdAmt().intValue()) {
                        return 1;
                    } else if (o1.getOrdAmt().intValue() > o2.getOrdAmt().intValue()) {
                        return -1;
                    } else {
                        return 0;
                    }
                }
            });

            //최대할인액 적용
            for(OrderSheetProductRVO prd : prdList){

                selectBoxId++;

                //프로모션 쿠폰 최대할인금액 선 적용
                if(orderPromCouponList != null && orderPromCouponList.size() > 0) {
                	// KSHOPSR-11045 제휴쿠폰 적용 대상/미대상 상품 장바구니 주문 개선 -> 상품의 제휴ID도 동일한지 체크
                	if(!tempPromPrdId.equals(prd.getPrdId())) {
                        orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                        tempPromPrdId = prd.getPrdId();
                        tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                    } else {
                    	if(!tempAllCoId.equals(StringUtil.defaultString(prd.getAllCoId(), ""))) {
                    		orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                            tempPromPrdId = prd.getPrdId();
                            tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                    	}
                    }
                } else {
                    orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                    tempPromPrdId = prd.getPrdId();
                    tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                }

                if(orderPromCouponList.size() > 0) {
                    int i = 0;
                    for(OrderCouponRVO ordPromCpn : orderPromCouponList){
                        String tmpCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempPromCpn : tempPromoCouponCpnIseSeqList) {
                            String cpnIseSeq = tempPromCpn.getCpnIseSeq();

                            if (cpnIseSeq.equals(prd.getPromoCouponList().get(i).getCpnIseSeq())) {
                                tmpCpList = "Y";
                                break;
                            }
                        }

                        i++;

                        if(CodeConstants.YN_Y.equals(tmpCpList)) { //사용한 쿠폰이면 다음 쿠폰으로
                            continue;
                        } else {   //사용하지 않은 쿠폰이면 해당 상품에 적용하고 다음 상품으로
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordPromCpn.getDsnAmt());
                            totalPromoNorDupCouponAmt = totalPromoCouponAmt;

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordPromCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordPromCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordPromCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordPromCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordPromCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordPromCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordPromCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordPromCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordPromCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
                            tmpVO.setDsnAmt(ordPromCpn.getDsnAmt());

                            cpnList.add(tmpVO);

                            tempPromoCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("radDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            /* b2c 통합 프로젝트 한개로 통일
                            if (CodeConstants.ORD_MDA_CD_MOB.equals(orderSheetRVO.getOrdMdaTpCd())) {
                                selectRVO.setSelectId("radDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());
                            } else {
                            	selectRVO.setSelectId("radDcBox_" + selectBoxId);
                            }
                             */

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;
                            couponNorDupSelectCount++;

                            break;
                        }
                    }
                }


                //중복 쿠폰 최대할인금액 선 적용
//                if(orderDupCouponList != null && orderDupCouponList.size() > 0) {
//                    if(!tempDupPrdId.equals(prd.getUntPrdId())) {
//                        orderDupCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDupCouponList());
//                        tempDupPrdId = prd.getUntPrdId();
//                    }
//                } else {
//                    orderDupCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDupCouponList());
//                    tempDupPrdId = prd.getUntPrdId();
//                }

                if (prd.getPromoDupCouponList().size() > 0) {
                	for(OrderCouponRVO ordDupCpn : prd.getPromoDupCouponList()){
                        String tmpDupCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempDupCpn : tempDupCouponCpnIseSeqList) {
                            String cpnIseSeq = tempDupCpn.getCpnIseSeq();

                            if (cpnIseSeq.equals(ordDupCpn.getCpnIseSeq())) {
                                tmpDupCpList = "Y";
                                break;
                            }
                        }

                        if(CodeConstants.YN_Y.equals(tmpDupCpList)) {
                            continue;
                        } else {
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordDupCpn.getDsnAmt());
                            totalPromoNorDupCouponAmt = totalPromoCouponAmt;

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordDupCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordDupCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordDupCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordDupCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordDupCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordDupCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordDupCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordDupCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordDupCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
                            tmpVO.setDsnAmt(ordDupCpn.getDsnAmt());

                            cpnList.add(tmpVO);

                            tempDupCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("dupRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            /* b2c 통합 프로젝트 한개로 통일
                            if (CodeConstants.ORD_MDA_CD_MOB.equals(orderSheetRVO.getOrdMdaTpCd())) {
                            	selectRVO.setSelectId("dupRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());
                            } else {
                            	selectRVO.setSelectId("dupRadDc_" + selectBoxId);
                            }
                            */

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;
                            couponNorDupSelectCount++;

                            break;
                        }
                    }
                }

                //배송비 쿠폰 최대할인금액 선 적용
                if(orderDlvCouponList != null && orderDlvCouponList.size() > 0) {
                    if(!tempDlvPrdId.equals(prd.getPrdId())) {
                        orderDlvCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDlvFeeCouponList());
                        tempDlvPrdId = prd.getPrdId();
                    }
                } else {
                    orderDlvCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDlvFeeCouponList());
                    tempDlvPrdId = prd.getPrdId();
                }

                if(orderDlvCouponList.size() > 0) {
                    int j = 0;
                    for(OrderCouponRVO ordDlvCpn : orderDlvCouponList){
                        String tmpDlvCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempDlvCpn : tempDlvFeeCouponCpnIseSeqList) {
                            String cpnIseSeq = tempDlvCpn.getCpnIseSeq();
                            if (cpnIseSeq.equals(prd.getPromoDlvFeeCouponList().get(j).getCpnIseSeq())) {
                                tmpDlvCpList = "Y";
                                break;
                            }
                        }

                        j++;

                        if(CodeConstants.YN_Y.equals(tmpDlvCpList)) {
                            continue;
                        } else {
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordDlvCpn.getDsnAmt());
                            totalPromoDlvCouponAmt = ordDlvCpn.getDsnAmt();

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordDlvCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordDlvCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordDlvCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordDlvCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordDlvCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordDlvCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordDlvCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordDlvCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordDlvCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());

                            //b2c as-is 배송비 쿠폰 할인 금액 셋팅 안됨..
                            if(orderSheetRVO.getTotalDeliveryFee().compareTo(BigDecimal.ZERO) > 0) {
                                tmpVO.setDsnAmt(orderSheetRVO.getTotalDeliveryFee());
                            } else {
                                tmpVO.setDsnAmt(ordDlvCpn.getDsnAmt());
                            }

                            cpnList.add(tmpVO);

                            tempDlvFeeCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("dlvFeeRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            /* b2c 통합 프로젝트 한개로 통일
                            if (CodeConstants.ORD_MDA_CD_MOB.equals(orderSheetRVO.getOrdMdaTpCd())) {
                            	selectRVO.setSelectId("dlvFeeRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());
                            } else {
                            	selectRVO.setSelectId("dlvFeeRadDc_" + selectBoxId);
                            }
                             */

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;

                            break;
                        }
                    }
                }
            }
        }

        orderSheetRVO.setTotalPromoCouponAmt(totalPromoCouponAmt);
        orderSheetRVO.setTotalPromoNorDupCouponAmt(totalPromoNorDupCouponAmt);
        orderSheetRVO.setTotalPromoDlvCouponAmt(totalPromoDlvCouponAmt);
        orderSheetRVO.setCouponSelectCount(couponSelectCount);
        orderSheetRVO.setCouponNorDupSelectCount(couponNorDupSelectCount);

        TempOrderCouponSVO couponSVo = new TempOrderCouponSVO();

        //1.회원정보 가져오기 및 체크
        couponSVo.setTmpOrdSeq(tmpOrdSeq);
        couponSVo.setCstId(SessionUtil.getCstId());
        couponSVo.setMediaTp("62");

        //2.데이터 세팅 //3.마진률 계산 //4.데이터 저장.
        insertTempOrderCouponList(couponSVo, cpnList);

        orderSheetRVO.setOrderSheetSelectCouponList(orderSheetSelectCouponRVOList);
    }

    @Override
    public void setOnlyAutoCouponAmt(OrderSheetRVO orderSheetRVO, int tmpOrdSeq) throws RestException  {
        //쿠폰 금액별 선 적용
        BigDecimal totalPromoCouponAmt = new BigDecimal(0);    //주문서에 표시될 총 할인 금액
        BigDecimal totalPromoNorDupCouponAmt = new BigDecimal(0);    //주문서에 표시될 일반쿠폰+중복쿠폰 할인 금액
        BigDecimal totalPromoDlvCouponAmt = new BigDecimal(0);    //주문서에 표시될 배송비 쿠폰 할인 금액
        int couponSelectCount = 0;  //주문서에 표시될 적용된 총 쿠폰 건수
        int couponNorDupSelectCount = 0;  //주문서에 표시될 적용된 일반+중복 쿠폰 건수

        List<TempOrderCouponRVO> cpnList = new ArrayList<TempOrderCouponRVO>(); //최대금액 적용한 쿠폰 리스트
        List<OrderSheetSelectCouponRVO> orderSheetSelectCouponRVOList = new ArrayList<OrderSheetSelectCouponRVO>(); //쿠폰 적용 시킬 selectbox id 리스트

        //상품 정보
        List<OrderSheetProductRVO> prdList = orderSheetRVO.getOrderProductList();

        if(prdList != null && prdList.size() > 0) {
            //적용된 쿠폰을 담아 중복 체크를 위한 리스트
            List<TempOrderCouponRVO> tempPromoCouponCpnIseSeqList   =   new ArrayList<TempOrderCouponRVO>();
            List<TempOrderCouponRVO> tempDupCouponCpnIseSeqList     =   new ArrayList<TempOrderCouponRVO>();
            List<TempOrderCouponRVO> tempDlvFeeCouponCpnIseSeqList  =   new ArrayList<TempOrderCouponRVO>();

            //상품별 쿠폰 리스트
            List<OrderCouponRVO> orderPromCouponList    =   null;
            List<OrderCouponRVO> orderDupCouponList     =   null;
            List<OrderCouponRVO> orderDlvCouponList     =   null;

            //쿠폰 적용을 위한 임시상품번호
            String tempPromPrdId    =   "";
            String tempDupPrdId     =   "";
            String tempDlvPrdId     =   "";
            // KSHOPSR-11045 제휴쿠폰 적용 대상/미대상 상품 장바구니 주문 개선
            String tempAllCoId		=	"";

            //화면 쿠폰 selectbox id
            int selectBoxId = 0;


            //주문 금액이 높은 상품에 최대 할인 금액으로 쿠폰 적용을 위해 상품 주문 금액이 높은 순으로 정렬 (ex. 주문 금액이 1000, 500 원 상품에 5% 할인 쿠폰이 있다면 1000원 상품에 쿠폰 적용)
            Collections.sort(prdList, new Comparator<OrderSheetProductRVO>() {
                @Override
                public int compare(OrderSheetProductRVO o1, OrderSheetProductRVO o2) {
                    if (o1.getOrdAmt().intValue() < o2.getOrdAmt().intValue()) {
                        return 1;
                    } else if (o1.getOrdAmt().intValue() > o2.getOrdAmt().intValue()) {
                        return -1;
                    } else {
                        return 0;
                    }
                }
            });

            //최대할인액 적용
            for(OrderSheetProductRVO prd : prdList){

                selectBoxId++;

                //프로모션 쿠폰 최대할인금액 선 적용
                if(orderPromCouponList != null && orderPromCouponList.size() > 0) {
                    // KSHOPSR-11045 제휴쿠폰 적용 대상/미대상 상품 장바구니 주문 개선 -> 상품의 제휴ID도 동일한지 체크
                    if(!tempPromPrdId.equals(prd.getPrdId())) {
                        orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                        tempPromPrdId = prd.getPrdId();
                        tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                    } else {
                        if(!tempAllCoId.equals(StringUtil.defaultString(prd.getAllCoId(), ""))) {
                            orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                            tempPromPrdId = prd.getPrdId();
                            tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                        }
                    }
                } else {
                    orderPromCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoCouponList());
                    tempPromPrdId = prd.getPrdId();
                    tempAllCoId = StringUtil.defaultString(prd.getAllCoId(), "");
                }

                if(orderPromCouponList.size() > 0) {
                    int i = 0;
                    for(OrderCouponRVO ordPromCpn : orderPromCouponList){
                        String tmpCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempPromCpn : tempPromoCouponCpnIseSeqList) {
                            String cpnIseSeq = tempPromCpn.getCpnIseSeq();

                            if (cpnIseSeq.equals(prd.getPromoCouponList().get(i).getCpnIseSeq())) {
                                tmpCpList = "Y";
                                break;
                            }
                        }

                        i++;

                        if(CodeConstants.YN_Y.equals(tmpCpList)) { //사용한 쿠폰이면 다음 쿠폰으로
                            continue;
                        } else {   //사용하지 않은 쿠폰이면 해당 상품에 적용하고 다음 상품으로
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordPromCpn.getDsnAmt());
                            totalPromoNorDupCouponAmt = totalPromoCouponAmt;

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordPromCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordPromCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordPromCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordPromCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordPromCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordPromCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordPromCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordPromCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordPromCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
                            tmpVO.setDsnAmt(ordPromCpn.getDsnAmt());

                            cpnList.add(tmpVO);

                            tempPromoCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("radDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;
                            couponNorDupSelectCount++;

                            break;
                        }
                    }
                }


                if (prd.getPromoDupCouponList().size() > 0) {
                    for(OrderCouponRVO ordDupCpn : prd.getPromoDupCouponList()){
                        String tmpDupCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempDupCpn : tempDupCouponCpnIseSeqList) {
                            String cpnIseSeq = tempDupCpn.getCpnIseSeq();

                            if (cpnIseSeq.equals(ordDupCpn.getCpnIseSeq())) {
                                tmpDupCpList = "Y";
                                break;
                            }
                        }

                        if(CodeConstants.YN_Y.equals(tmpDupCpList)) {
                            continue;
                        } else {
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordDupCpn.getDsnAmt());
                            totalPromoNorDupCouponAmt = totalPromoCouponAmt;

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordDupCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordDupCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordDupCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordDupCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordDupCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordDupCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordDupCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordDupCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordDupCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());
                            tmpVO.setDsnAmt(ordDupCpn.getDsnAmt());

                            cpnList.add(tmpVO);

                            tempDupCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("dupRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;
                            couponNorDupSelectCount++;

                            break;
                        }
                    }
                }

                //배송비 쿠폰 최대할인금액 선 적용
                if(orderDlvCouponList != null && orderDlvCouponList.size() > 0) {
                    if(!tempDlvPrdId.equals(prd.getPrdId())) {
                        orderDlvCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDlvFeeCouponList());
                        tempDlvPrdId = prd.getPrdId();
                    }
                } else {
                    orderDlvCouponList = new ArrayList<OrderCouponRVO>(prd.getPromoDlvFeeCouponList());
                    tempDlvPrdId = prd.getPrdId();
                }

                if(orderDlvCouponList.size() > 0) {
                    int j = 0;
                    for(OrderCouponRVO ordDlvCpn : orderDlvCouponList){
                        String tmpDlvCpList = "N";

                        //이미 사용한 쿠폰을 list로 담고 있다가 체크 하여 사용했다면 셋팅 로직 수행하지 않음
                        for (TempOrderCouponRVO tempDlvCpn : tempDlvFeeCouponCpnIseSeqList) {
                            String cpnIseSeq = tempDlvCpn.getCpnIseSeq();
                            if (cpnIseSeq.equals(prd.getPromoDlvFeeCouponList().get(j).getCpnIseSeq())) {
                                tmpDlvCpList = "Y";
                                break;
                            }
                        }

                        j++;

                        if(CodeConstants.YN_Y.equals(tmpDlvCpList)) {
                            continue;
                        } else {
                            totalPromoCouponAmt = totalPromoCouponAmt.add(ordDlvCpn.getDsnAmt());
                            totalPromoDlvCouponAmt = ordDlvCpn.getDsnAmt();

                            TempOrderCouponRVO tmpVO = new TempOrderCouponRVO();

                            tmpVO.setCpnId(ordDlvCpn.getCpnId());
                            tmpVO.setPrdId(prd.getPrdId());
                            tmpVO.setUntPrdId(prd.getUntPrdId());
                            tmpVO.setCpnIseSeq(ordDlvCpn.getCpnIseSeq());
                            tmpVO.setIntgEventId(ordDlvCpn.getIntgEventId());
                            tmpVO.setStdMagnRt(ordDlvCpn.getStdMagnRt());
                            tmpVO.setFeeRtAmntTpCd(ordDlvCpn.getFeeRtAmntTpCd());
                            tmpVO.setOfrAmt(ordDlvCpn.getOfrAmt());
                            tmpVO.setShopBrnAmt(ordDlvCpn.getShopBrnAmt());
                            tmpVO.setDlrBrnAmt(ordDlvCpn.getDlrBrnAmt());
                            tmpVO.setCpnTpCd(ordDlvCpn.getCpnTpCd());
                            tmpVO.setTmpOrdSeq(prd.getTmpOrdSeq());
                            tmpVO.setTmpOrdDtlSeq(prd.getTmpOrdDtlSeq());

                            //b2c as-is 배송비 쿠폰 할인 금액 셋팅 안됨..
                            if(orderSheetRVO.getTotalDeliveryFee().compareTo(BigDecimal.ZERO) > 0) {
                                tmpVO.setDsnAmt(orderSheetRVO.getTotalDeliveryFee());
                            } else {
                                tmpVO.setDsnAmt(ordDlvCpn.getDsnAmt());
                            }

                            cpnList.add(tmpVO);

                            tempDlvFeeCouponCpnIseSeqList.add(tmpVO);

                            OrderSheetSelectCouponRVO selectRVO = new OrderSheetSelectCouponRVO();

                            selectRVO.setSelectId("dlvFeeRadDc_" + tmpVO.getPrdId() + "_" +  tmpVO.getTmpOrdDtlSeq());

                            selectRVO.setSelectValue(tmpVO.getCpnIseSeq());

                            orderSheetSelectCouponRVOList.add(selectRVO);

                            couponSelectCount++;

                            break;
                        }
                    }
                }
            }
        }

        orderSheetRVO.setTotalPromoCouponAmt(totalPromoCouponAmt);
        orderSheetRVO.setTotalPromoNorDupCouponAmt(totalPromoNorDupCouponAmt);
        orderSheetRVO.setTotalPromoDlvCouponAmt(totalPromoDlvCouponAmt);
        orderSheetRVO.setCouponSelectCount(couponSelectCount);
        orderSheetRVO.setCouponNorDupSelectCount(couponNorDupSelectCount);
        orderSheetRVO.setOrderSheetSelectCouponList(orderSheetSelectCouponRVOList);
    }


    @Override
    public OrderMyDupCouponListRVO applyDupCouponList(TempOrderSelectCouponSVO svo) throws RestException {

    	List<TempOrderSearchRVO> prdList = new ArrayList<TempOrderSearchRVO>();
    	Map<String, TempOrderSearchRVO> prdMap = new HashMap<>();
    	List<OrderCouponRVO> cList = new ArrayList<OrderCouponRVO>();
    	OrderSheetRVO orvo = null;

    	try {
    		// 사용 가능한 중복쿠폰 리스트 조회
    		RestResponse<OrderSheetRVO> restResponse = ((ResponseEntity<RestResponse<OrderSheetRVO>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/applyDupCouponList", svo, RestResponse.class, restUtil.getHeader())).getBody();
    		if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
    			orvo = objectMapper.convertValue(restResponse.getData(), OrderSheetRVO.class);
    		}

    		if (orvo != null && orvo.getOrderProductList() != null && orvo.getOrderProductList().size() > 0) {
    			for (OrderSheetProductRVO prdVo : orvo.getOrderProductList()) {
    				if (prdVo.getPrdId().equals(svo.getPrdId())) {
    					if (prdVo.getPromoDupCouponList() != null && prdVo.getPromoDupCouponList().size() > 0) {

    	        			TempOrderCouponSVO tcsvo = new TempOrderCouponSVO();
    	        	    	tcsvo.setCstId(svo.getCstId());
    	        			tcsvo.setTmpOrdSeq(svo.getTmpOrdSeq());

    	        			// 마진율 체크 하기 위한 데이터 조회
    	        	    	RestResponse<List<TempOrderSearchRVO>> restAmtResponse = ((ResponseEntity<RestResponse<List<TempOrderSearchRVO>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getTempOrderPrdListIncDscAmt", tcsvo, RestResponse.class, getOriginHeader())).getBody(); //250916 emtc.cstord.api SessionUtil 사용으로 getOriginHeader 적용
    	                    if (HttpStatus.OK.toString().equals(restAmtResponse.getResultCode())) {
    	                    	prdList = objectMapper.convertValue(restAmtResponse.getData(), new TypeReference<List<TempOrderSearchRVO>>(){});
    	                    	for(TempOrderSearchRVO prdVO : prdList) {
    	                    		prdMap.put(prdVO.getDpPrdId(), prdVO);
    	                    	}
    	                    }

    	                    TempOrderSearchRVO tmpPrdAmtVO = prdMap.get(svo.getPrdId());

	                		// 주문금액수정(할인금액추가) - 중복쿠폰 조회시 할인금액이 적용되지 않아 상품금액으로 정률계산진행하여 수정
	                		prdVo.setOrdAmt(BigDecimal.valueOf(tmpPrdAmtVO.getUntRealamt()));

    	                    // 중복쿠폰
	                		String nowDateStr = DateUtil.getToday("yyyy.MM.dd");
            	            Date nowDate = DateUtil.getDate(nowDateStr, "yyyy.MM.dd");
            				for (OrderCouponRVO dupVo : prdVo.getPromoDupCouponList()) {
    	                		// 사용가능한 쿠폰 체크
    	            			boolean insertCoupon = useAbleCouponCheck(dupVo, prdVo, prdVo.getPromoDupCouponList().size(), tmpPrdAmtVO, svo.getDsnAmt()); // 읾반쿠폰 가격 더하기 (svo.getDsnAmt())

    	            			if (insertCoupon) {
    	            				String endDateStr = dupVo.getUsePssClDtm();
    	            				Date endDate = DateUtil.getDate(endDateStr, "yyyy.MM.dd");
    	            				long diffDays = (endDate.getTime() - nowDate.getTime()) / (24*60*60*1000); //일자수 차이
    	            				dupVo.setUsePssClDtm(endDateStr.replace(".", "-")+"까지 ("+diffDays+"일 남음)");
    	            				
    	            				cList.add(dupVo);
    	            			}
    	                	}

    	                	//쿠폰 금액별 정렬
    	                	cList.sort(Comparator.reverseOrder());
    	                }
    				}
    			}

    		}

    		OrderMyDupCouponListRVO rvo = new OrderMyDupCouponListRVO();

    		rvo.setSeq(svo.getSeq());
    		rvo.setPrdId(svo.getPrdId());
    		rvo.setUntPrdId(svo.getUntPrdId());
    		rvo.setUntSeq(svo.getUntSeq());
    		rvo.setOrdQty(svo.getOrdQty());
    		rvo.setTmpOrdSeq(svo.getTmpOrdSeq());
    		rvo.setTmpOrdDtlSeq(svo.getTmpOrdDtlSeq());

    		rvo.setMyDupCouponList(cList);

            return rvo;

    	}catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
    	    LOG.info("getTempOrderCouponList error : ",e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
    }

    /**
     * 쿠폰 적용 팝업에서 쿠폰 사용시 임시할인테이블에 저장 용도 (쿠폰금액 위변조 때문에 추가됨)
     *
     * @param
     * @return
     * @exception
     */
    @Override
    public boolean setMyCouponUsePossibleCheckSave(TempOrderCouponSVO couponSVo) throws RestException {
    	List<TempOrderPromoVO> saveCpnList = new ArrayList<TempOrderPromoVO>();
    	boolean returnVal = false;

    	try {
    		// 금액 위변조 및 사용가능한 쿠폰인지 조회
    		RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getMyCouponUsePossibleCheck", couponSVo, RestResponse.class, restUtil.getHeader())).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
            	List<TempOrderCouponRVO> saveCouponList = objectMapper.convertValue(restResponse.getData(), new TypeReference<List<TempOrderCouponRVO>>(){});

            	if (saveCouponList != null && saveCouponList.size() > 0) {
            		for(TempOrderCouponRVO cpnVO : saveCouponList) {
                		TempOrderPromoVO saveCpnVO = new TempOrderPromoVO();
            			saveCpnVO.setTmpOrdSeq(cpnVO.getTmpOrdSeq());
            			saveCpnVO.setTmpOrdDtlSeq(cpnVO.getTmpOrdDtlSeq());
            			saveCpnVO.setIntgEventId(cpnVO.getIntgEventId());
            			saveCpnVO.setOfrClsClsfCd(CodeConstants.OFR_CLS_CLSF_CD_50);
            			saveCpnVO.setFeeRtAmntTpCd(cpnVO.getFeeRtAmntTpCd());
            			saveCpnVO.setOfrAmt(cpnVO.getDsnAmt());
            			saveCpnVO.setDlrId(cpnVO.getDlrId());
            			saveCpnVO.setShopBrnAmt(cpnVO.getShopBrnAmt());
            			saveCpnVO.setDlrBrnAmt(cpnVO.getDlrBrnAmt());
            			saveCpnVO.setTotalDsnAmt(cpnVO.getDsnAmt());
            			saveCpnVO.setCpnId(cpnVO.getCpnId());
            			saveCpnVO.setCpnIseSeq(cpnVO.getCpnIseSeq());
            			saveCpnVO.setInstprId(couponSVo.getInstprId());

            			saveCpnList.add(saveCpnVO);
                    }
            	}
            }

            TempOrderCouponSVO svo = new TempOrderCouponSVO();
        	svo.setCstId(couponSVo.getCstId());
        	svo.setTmpOrdSeq(couponSVo.getTmpOrdSeq());
            svo.setSaveCouponList(saveCpnList);

        	//3.데이터 저장.
            returnVal = insertTempOrderCouponInfoAPI(svo);

    	}catch (ResourceAccessException e) {
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }

    	return returnVal;
    }

    /**
     * 쿠폰 사용 가능한지 체크
     *
     * @param
     * @return
     * @exception
     */
    private boolean useAbleCouponCheck(OrderCouponRVO couponVo, OrderSheetProductRVO prdVo, int prdListCnt, TempOrderSearchRVO tmpPrdAmtVO, BigDecimal cAmt) {
    	boolean insertCoupon = false;

    	if(CodeConstants.CPN_USE_TP_CD_10.equals(couponVo.getCpnUseTpCd())) {			//쿠폰 사용 가능 상품
    		if(CodeConstants.EVENT_TRT_CLSF_CD_10.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getDpPrdId(), "").equals(couponVo.getCpnUseTrtId())) {			//상품
    			insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_20.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getPrdClsId(), "").equals(couponVo.getCpnUseTrtId())) { //상품별
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_30.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getCtgrCdId(), "").contains(StringUtil.defaultString(couponVo.getCpnUseTrtId(),"blank"))) {	//카테고리
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_40.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getBrndId(), "").equals(couponVo.getCpnUseTrtId())) {	//브랜드
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_50.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getDlrId(), "").equals(couponVo.getCpnUseTrtId())) {	//공급업체
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_60.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getMdId(), "").equals(couponVo.getCpnUseTrtId())) {		//MD
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_70.equals(couponVo.getEventTrtClsfCd())) {	//TODO PGM ->편성프로그램ID 가져오는 곳 확인필요.
                LOG.debug("코드 추가 해야 함");
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_80.equals(couponVo.getEventTrtClsfCd()) &&  StringUtil.defaultString(prdVo.getPkprdId(), "").equals(couponVo.getCpnUseTrtId())) {	//팩상품
        		insertCoupon = true;
        	}else if(CodeConstants.EVENT_TRT_CLSF_CD_90.equals(couponVo.getEventTrtClsfCd())) {													//전체
        		insertCoupon = true;
        	}
		}

    	if(insertCoupon && prdVo.getOrdAmt().divide(BigDecimal.valueOf(prdVo.getOrdQty())).subtract(cAmt).subtract(couponVo.getApStdAmt()).intValue() > 0 ) { // 기준금액 이상이어야지만 사용 가능
			// 최대 할인금액 처리
    		if(CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(couponVo.getFeeRtAmntTpCd())) {
    			// 정률인 경우 금액으로 계산.
        		BigDecimal tmpDiscountAmt = prdVo.getOrdAmt().divide(BigDecimal.valueOf(prdVo.getOrdQty()), BigDecimal.ROUND_HALF_UP).subtract(cAmt).multiply(couponVo.getOfrAmt().divide(BigDecimal.valueOf(100)));

        		if(couponVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).equals(couponVo.getMaxDsnAmt())) {
        			// 정률 쿠폰인 경우 1원단위는 버린다.
        			couponVo.setDsnAmt( tmpDiscountAmt.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR).multiply(BigDecimal.valueOf(10)));
        		}else {
        			couponVo.setDsnAmt(couponVo.getMaxDsnAmt());
        		}
        	}else if(CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(couponVo.getFeeRtAmntTpCd())) {
        		BigDecimal tmpDiscountAmt = couponVo.getOfrAmt();
        		if(couponVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0 || BigDecimal.valueOf(0).equals(couponVo.getMaxDsnAmt())) {
        			couponVo.setDsnAmt( tmpDiscountAmt);
        		}else {
        			couponVo.setDsnAmt(couponVo.getMaxDsnAmt());
        		}
        	}
    	} else {
    		insertCoupon = false;
    	}

    	if (insertCoupon && !CodeConstants.CPN_TP_CD_30.equals(couponVo.getCpnTpCd())) {
    		insertCoupon = couponMarginCheck(couponVo,tmpPrdAmtVO,cAmt);
    	}

    	// 배송비 쿠폰은 한종류의 상품을 하나만 구매할때만 노출함.
		if(insertCoupon && CodeConstants.CPN_TP_CD_30.equals(couponVo.getCpnTpCd()) && (prdListCnt > 1 || prdVo.getOrdQty() > 1)) {
            insertCoupon = false;
		}

		// 소싱매체구분 적용.
		if(insertCoupon && !"00".equals(prdVo.getSrcngMdaTpCd()) && !"00".equals(couponVo.getSrcngMdaTpCd()) && !StringUtil.defaultString(prdVo.getSrcngMdaTpCd(), "").equals(couponVo.getSrcngMdaTpCd())) {
            insertCoupon = false;
		}

		// 제휴사인입시 쿠폰 노출여부 체크
		if(insertCoupon && CodeConstants.YN_N.equals(couponVo.getWhlAllChnlYn())
				&& !StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains(StringUtils.defaultIfBlank(prdVo.getAllCoId(),"empty"))) {
            LOG.debug("getTempOrderCouponList cpnid  : {} 제휴사인입시  couponVo.getAllCoId : {} prdVo.getAllCoId : {} ", couponVo.getCpnId(), couponVo.getAllCoId(), prdVo.getAllCoId());
            insertCoupon = false;
		}

		// 제휴사가 라이브홈(000007), 홈쇼핑모아(000004)이 혼합상품일 경우 해당 제휴사 쿠폰적용 예외처리
		if(insertCoupon && "20".equals(prdVo.getPrdSpTpCd()) && "000007,000004".contains(StringUtils.defaultIfBlank(prdVo.getAllCoId(),""))
				&& (StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains("000007")||StringUtils.defaultIfBlank(couponVo.getAllCoId(), "blank").contains("000004"))) {
            LOG.debug("getTempOrderCouponList cpnid  : {} 000007 000004 예외처리  couponVo.getAllCoId : {} prdVo.getAllCoId : {} prdVo.getPrdSpTpCd : {} ", couponVo.getCpnId(), couponVo.getAllCoId(), prdVo.getAllCoId(), prdVo.getPrdSpTpCd());
            insertCoupon = false;
		}

		return insertCoupon;
    }

    private boolean couponMarginCheck(OrderCouponRVO couponVo, TempOrderSearchRVO tmpPrdAmtVO, BigDecimal cAmt) {
    	boolean result = false;

		if(tmpPrdAmtVO != null) {
			//1.마진률 계산
        	//AS-IS 쿠폰 기준마진율 계산 (판매가 - 할인가 - 매체할인 - 쿠폰할인가 - 매입가 / 판매가 - 할인가 - 매체할인 - 쿠폰할인가) * 100
			BigDecimal margin = new BigDecimal(0);

			if((tmpPrdAmtVO.getSlPc()*tmpPrdAmtVO.getOrdQty()) - tmpPrdAmtVO.getTotalDsnAmt() - couponVo.getDsnAmt().floatValue() > 0) {
				if(CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(couponVo.getFeeRtAmntTpCd())) {
    				BigDecimal tmpDiscountAmt = (BigDecimal.valueOf(tmpPrdAmtVO.getOrdAmt())
    											.divide(BigDecimal.valueOf(tmpPrdAmtVO.getOrdQty()), BigDecimal.ROUND_HALF_UP)
    											.subtract(BigDecimal.valueOf(tmpPrdAmtVO.getTotalDsnAmt())))
    											.multiply(couponVo.getOfrAmt().divide(BigDecimal.valueOf(100)));
    				// KSHOPSR-3695 쿠폰 기준마진율 계산시 최대할인금액 적용
    				if(couponVo.getMaxDsnAmt() == null || BigDecimal.ZERO.equals(couponVo.getMaxDsnAmt())) {
    				    // 최대할인금액 설정 없는 경우 쿠폰 할인금액 적용
                    } else if(tmpDiscountAmt.compareTo(couponVo.getMaxDsnAmt()) > 0) {
                        // 최대할인금액 보다 쿠폰 할인금액 큰 경우 쿠폰 최대할인금액 적용
                        tmpDiscountAmt = couponVo.getMaxDsnAmt();
                    }

    				// 중복쿠폰 마진율 체크시에는 일반쿠폰의 할인금액까지 더해서 체크
    				if (cAmt.compareTo(BigDecimal.ZERO) > 0) {
    					tmpDiscountAmt = tmpDiscountAmt.add(cAmt);
    				}

    				//전시상품매입가격으로 마진계산
    				margin = (BigDecimal.valueOf(tmpPrdAmtVO.getSlPc() - tmpPrdAmtVO.getTotalDsnAmt() - tmpDiscountAmt.floatValue() - tmpPrdAmtVO.getDpPrdPrsPc()))
    						.multiply(new BigDecimal(100))
                            .divide(BigDecimal.valueOf(tmpPrdAmtVO.getSlPc() - tmpPrdAmtVO.getTotalDsnAmt() - tmpDiscountAmt.floatValue()), 2, BigDecimal.ROUND_HALF_UP);
                }else {
    				BigDecimal tmpDiscountAmt = couponVo.getDsnAmt();

    				// 중복쿠폰 마진율 체크시에는 일반쿠폰의 할인금액까지 더해서 체크
    				if (cAmt.compareTo(BigDecimal.ZERO) > 0) {
    					tmpDiscountAmt = tmpDiscountAmt.add(cAmt);
    				}

    				//전시상품매입가격으로 마진계산
    				margin = (BigDecimal.valueOf(tmpPrdAmtVO.getSlPc() - tmpPrdAmtVO.getTotalDsnAmt() - tmpDiscountAmt.floatValue() - tmpPrdAmtVO.getDpPrdPrsPc()))
    						.multiply(new BigDecimal(100))
                            .divide(BigDecimal.valueOf(tmpPrdAmtVO.getSlPc() - tmpPrdAmtVO.getTotalDsnAmt() - tmpDiscountAmt.floatValue()), 2, BigDecimal.ROUND_HALF_UP);
    			}
			}
			// KSHOPSR-11046 쿠폰 마진율 0인 경우 쿠폰 사용 가능 처리
			if(margin.compareTo(couponVo.getStdMagnRt()) >= 0) {
            	result = true;
            }

			LOG.info(">>>쿠폰 마진율:{}, 계산된 마진율:{}, 결과:{}", couponVo.getStdMagnRt(), margin, result);
		}

		return result;

    }

    private void setCityCardInttMnsList(String cardCode, OrderInttMmsRVO rvo) {
    	OrderInttMmsCardCodeRVO citycardRvo = new OrderInttMmsCardCodeRVO();
    	List<OrderInttMmsDetailRVO> cityCardDetailList = new ArrayList<OrderInttMmsDetailRVO>();

    	for (int i=2; i < 13; i++) {
			OrderInttMmsDetailRVO inttMmsVo = new OrderInttMmsDetailRVO();
        	inttMmsVo.setInstallmentMonth(i);
        	inttMmsVo.setInterestFreeYn("N");
        	inttMmsVo.setIntfYn("N");
        	cityCardDetailList.add(inttMmsVo);
        }
    	citycardRvo.setCardCode(cardCode);
		citycardRvo.setOrderInttMmsDetailList(cityCardDetailList);

		if (rvo.getInttMmsList() == null) {
			List<OrderInttMmsCardCodeRVO> citycardCodeList = new ArrayList<OrderInttMmsCardCodeRVO>();
			citycardCodeList.add(citycardRvo);
			rvo.setInttMmsList(citycardCodeList);
		} else {
			rvo.getInttMmsList().add(citycardRvo);
		}
    }

    /**
     * 주문서 대표결제수단 상위 정렬 후 반환
     */
    @Override
    public List<Map<String, Object>> orderByMnsListOrder(AlphaPayCommonSVO svo) throws RestException {
        List<Map<String, Object>> list = new ArrayList<>();
        String url = ordApiUrl + "/alphaPay/orderByMnsListOrder";

        try {
            RestResponse<List<Map<String, Object>>> restResponse = ((ResponseEntity<RestResponse>) restUtil.sendPOSTRestFul(url, svo, RestResponse.class, restUtil.getHeader())).getBody();
            list = restResponse.getData();
        } catch (Exception e) {
            LOG.info("주문서 대표결제수단 상위 정렬 오류 >>>> : {}", e.getMessage());
        }

        return list;
    }

    @Override
    public boolean modifyPrdOption(TempOrderSVO svo) throws RestException {
    	boolean status = false;

        try {
        	RestResponse<?> restResponse = ((ResponseEntity<RestResponse<?>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/modifyPrdOption", svo, RestResponse.class, restUtil.getHeader())).getBody();
        	if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                status = true;
            }
        } catch (ResourceAccessException e) {
            LOG.error("orderSheet modifyPrdOption ResourceAccessException : ", e);
            if (e.getCause() instanceof RestException) {
                throw (RestException) e.getCause();
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
            }
        } catch (Exception e) {
            LOG.error("orderSheet modifyPrdOption Exception : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }

    @Override
    public HashMap<String, Object> getReOrderSheetType(TempOrderSVO svo) throws RestException {
        HashMap<String, Object> returnMap = null;
        try {
            RestResponse<HashMap<String, Object>> restResponse = ((ResponseEntity<RestResponse<HashMap<String, Object>>>) restUtil.sendPOSTRestFul(ordApiUrl + "/order/getReOrderSheetType", svo, RestResponse.class, restUtil.getHeader())).getBody();

            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                returnMap = restResponse.getData();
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
        return returnMap;
    }
}
