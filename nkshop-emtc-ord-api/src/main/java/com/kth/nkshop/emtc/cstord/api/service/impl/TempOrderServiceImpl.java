package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.mask.MaskRules;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.*;
import com.kth.nkshop.emtc.domain.common.PromotionSystemConfigDateRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.DlvMsgHsrSVO;
import com.kth.nkshop.emtc.domain.cst.customer.UnipassModelRVO;
import com.kth.nkshop.emtc.domain.cst.customer.UnipassModelSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.*;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPointSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.RequestEcouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import com.kth.nkshop.emtc.domain.ord.order.GiftiOrderSVO.GiftiReceiver;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponRVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderCouponSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderPromoVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DspCommCodeVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderInfoRVO;
import com.kth.nkshop.emtc.domain.ord.present.PresentOrderMappingSVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockFunCallSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockOrdSVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockRVO;
import com.kth.nkshop.emtc.domain.ord.stock.StockSVO;
import com.kth.nkshop.emtc.domain.ord.tempOrder.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TempOrderServiceImpl implements TempOrderService {

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(TempOrderServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.TempOrderServiceImpl");

    @Autowired
    private TempOrderMapper tempOrderMapper;

    @Autowired
    private StockService stockService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;

    @Autowired
    protected StockMapper stockMapper;

    @Autowired
    private KtVoucherMapper ktVoucherMapper;

    @Autowired
    private PromotionService promotionService;

    @Autowired
    BOCodeDbMapper boCodeDbMapper;

    @Autowired
    private RmValidationService rmValidationService;

    @Autowired
    private EcouponService ecouponService;

    @Autowired
    private ProductMapper productMapper;


    /* gw 호출 URL */
    @Value("${emtc.gateway.url}")
    private String gatewayUrl;

    @Value("${ini.alphaPay.openDate}")
    private String alphaPayOpenDate;

    @Value("${api.display.url}")
    private String apiDspUrl;

    @Autowired
    private RestUtil restUtil;

    @Autowired
    private CustomerService customerService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Integer addTempOrder(TempOrderMastSVO tempOrderMastSVO) throws RestException {
        int tmpOrdSeq = 0;
//        tempOrderMapper.deleteTmpOrdDlvp(tempOrderMastSVO);
//        tempOrderMapper.deleteTmpOrdDlvPrds(tempOrderMastSVO);
//        tempOrderMapper.deleteTmpOrdDsnAll(tempOrderMastSVO);
//        tempOrderMapper.deleteTmpOrdDlvpAll(tempOrderMastSVO);
//        tempOrderMapper.deleteTmpOrdDlvPrdsAll(tempOrderMastSVO);

        orderLog.info("addTempOrder custId : {},  cstIfyVal : {}, tempOrderMastSVO : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), tempOrderMastSVO.toString());

        MadCodeVO madCodeVO = OrderUtil.getMediaType(tempOrderMastSVO);//yongho
        BeanUtils.copyProperties(madCodeVO, tempOrderMastSVO);
        LOG.info("addTempOrderMdaCode : {}, tempOrderMastSVO {}", madCodeVO, tempOrderMastSVO);
        Map tempOrderMap = new HashMap();
        for (TempOrderSVO tempOrderSVO : tempOrderMastSVO.getTempOrderSVOS()) {
            tempOrderMap.put(tempOrderSVO.getSeq(), tempOrderSVO);
        }


        List<EmcOrderBasicDetailRVO> emcOrderBasicDetailRVOS = tempOrderMapper.selectTempOrderPrdInfo(tempOrderMastSVO.getTempOrderSVOS());

        for (EmcOrderBasicDetailRVO rvo : emcOrderBasicDetailRVOS) {// 상품 등록 체크
            rvo.setSlMdaTpCd(tempOrderMastSVO.getSlMdaTpCd());
            rvo.setOrdMdaTpCd(tempOrderMastSVO.getOrdMdaTpCd());

            // KSHOPSR-11406 팩상품 주문시 주문상세정보에 팩상품 ID 등록 
            rvo.setPkprdYn(StringUtil.isNotEmpty(rvo.getPkprdId()) ? CodeConstants.YN_Y : CodeConstants.YN_N);

            BeanUtils.copyProperties(tempOrderMap.get(rvo.getSeq()), rvo);
        }

        //주문 정보의 상품정보를 조회하여, 주문 정보 유효성 체크
        checkProduct(emcOrderBasicDetailRVOS, tempOrderMastSVO);

        //가격 조회
//        getProductPrice(emcOrderBasicDetailRVOS);

        // 4. 동일 주문서 가능 상품인지 체크 : 상품유형, E쿠폰상품

        //임시주문 일련번호 생성
        tmpOrdSeq = tempOrderMapper.selectTempOrderSeq();
        LOG.info("Temp Order : New Temp Ord Seq : {}", tmpOrdSeq);

        //주문ID 생성 : 재고 차감시 사용 => 주문생성 시 그대로 사용
        String ordId = tempOrderMapper.selectOrdId();
        LOG.info("Temp Order : New Order ID : {}", ordId);


        List<EmcOrderBasicDetailRVO> returnRVO = new ArrayList<>();
        for (EmcOrderBasicDetailRVO rvo : emcOrderBasicDetailRVOS) {
            if ("0".equals(rvo.getUpperSeq())) {//마스트 상품일 경우 returnRVO 에 넣는다.
                returnRVO.add(rvo);
            } else {// 마스터가 아닌경우 returnRVO 에서 부모 찾아 담는다.
                addBasketList(rvo, returnRVO);
            }
        }

        /**
         * 1. 쿠폰적용 개선으로 여러 수량 주문시 1개 수량으로 주문수량 만큼 row 생성.(NKSHOPEMC-216)
         * 사은품(subList)도 수량 만큼 생성되어야 하기 때문에 addTempOrderProduct안 detail insert 부분에서 for문 돌리지 않음
         *
         * 2. 20201027. KSHOPSR-1232 개선안
         * 다수의 상품 구매시 - 99건 이상- 데이터 셋팅 99회 insert 99회 발생
         * 데이터 셋팅은 수량 1개 기준으로 하고 셋팅된 데이를 99회 insert 수행
         */

        //임시테이블에 저장할 데이터 셋팅 VO
        List<EmcTempOrderDetailRVO> prdList = new ArrayList<>();

        // 5. 임시 주문서 데이터 조회
        for (EmcOrderBasicDetailRVO obj1 : returnRVO) {

            List<EmcTempOrderDetailRVO> subList = new ArrayList<>();    //사은품 정보

            EmcTempOrderDetailRVO orderDeail = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj1, 0);   //주문상품 조회

            // KSHOPSR-10828 장바구니 주문 사은품 지급 방식 개선(장바구니쪽을 포함해 addTemper호출시 사은품 프로모션 조회하여 가능한프로모션인지 확인)
            // 본품상품코드로 조회(일반상품만 체크) 
            if (!"Y".equals(obj1.getEcpnPrdYn()) && !CodeConstants.PRD_SP_TP_CD_10.equals(obj1.getPrdSpTpCd())) {
                promotionService.getCheckGiftPromotion(obj1, tempOrderMastSVO, obj1.getSubList());
            }

            if (obj1.getSubList() != null && obj1.getSubList().size() > 0) {  //사은품 존재하면 사은품 셋팅
                for (EmcOrderBasicDetailRVO obj2 : obj1.getSubList()) {

                    EmcTempOrderDetailRVO subDetail = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj2, 0);
                    subList.add(subDetail);

                    if (obj2.getSubList() != null && obj2.getSubList().size() > 0) {  //사은품은 최대 2개
                        for (EmcOrderBasicDetailRVO obj3 : obj2.getSubList()) {
                            EmcTempOrderDetailRVO subDetail2 = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj3, 0);
                            subList.add(subDetail2);
                        }
                    }

                    orderDeail.setSubList(subList);
                }
            }

//            }

            prdList.add(orderDeail);
        } //상품별로 임시주문내역 생성 Loop End

        // 6. 임시 주문서 데이터 저장
        for (EmcTempOrderDetailRVO ordDtl : prdList) {

            StockRVO stockPrdInfo = null;
            try {
                // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
                //stockPrdInfo = stockMapper.getStockPrdInfo(excSvo.getPrdId());    // 전시상품아이디(DP_PRD_ID)로 상품정보 조회
                StockFunCallSVO stockFunCallSVO = new StockFunCallSVO();
                stockFunCallSVO.setPrdId(ordDtl.getPrdDetail().getPrdId());
                stockFunCallSVO.setUntSeq(ordDtl.getPrdDetail().getUntSeq());
                stockPrdInfo = stockMapper.getStockFunCallInfo(stockFunCallSVO);    // 재고조회 함수 호출 
            } catch (Exception e) {
                e.toString();
                orderLog.error("error : " + e.toString());
            }

            // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            ordDtl.getStcDetail().setOrdQtyTpCd(stockPrdInfo.getOrdQtyTpCd());
            
            /*if (CodeConstants.PRS_WAY_TP_CD_11.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_13.equals(stockPrdInfo.getPrsWayTpCd()) || CodeConstants.PRS_WAY_TP_CD_21.equals(stockPrdInfo.getPrsWayTpCd())) {
                ordDtl.getStcDetail().setOrdQtyTpCd("1");
            } else if(CodeConstants.PRS_WAY_TP_CD_22.equals(stockPrdInfo.getPrsWayTpCd())) {
                if (stockPrdInfo != null && !org.springframework.util.StringUtils.isEmpty(stockPrdInfo.getBrdSchdId())) {
                    ordDtl.getStcDetail().setOrdQtyTpCd("2");
                } else {
                    ordDtl.getStcDetail().setOrdQtyTpCd("3");
                }
            }*/


            for (int i = 0; i < ordDtl.getForOrdQty(); i++) {   //수량 1개씩 주문 수량별로 데이터 insert

                // TVAPP에서 인입 시 동일한 매체코드 및 주문매체 구분코드가 구분자로 여러개 들어오는 경우에 대한 방어 처리 추가 2022-07-04 by Andrew Kim
                if (null != ordDtl.getPrdDetail()) {
                    if (null != ordDtl.getPrdDetail().getMdaCd() && !"".equals(ordDtl.getPrdDetail().getMdaCd()) && 0 < ordDtl.getPrdDetail().getMdaCd().length()) {
                        ordDtl.getPrdDetail().setMdaCd(arrValue(ordDtl.getPrdDetail().getMdaCd(), ","));
                    }

                    if (null != ordDtl.getPrdDetail().getOrdMdaTpCd() && !"".equals(ordDtl.getPrdDetail().getOrdMdaTpCd()) && 0 < ordDtl.getPrdDetail().getOrdMdaTpCd().length()) {
                        ordDtl.getPrdDetail().setOrdMdaTpCd(arrValue(ordDtl.getPrdDetail().getOrdMdaTpCd(), ","));
                    }
                }

                tempOrderMapper.insertTempOrderDetail(ordDtl.getPrdDetail());   //emc_ord_bsc_dtl_t
                ordDtl.getStcDetail().setTmpOrdDtlSeq(ordDtl.getPrdDetail().getTmpOrdDtlSeq()); //insert한 tmpOrdDtlSeq를 바로 받아 임시주문재고테이블에 insert
                tempOrderMapper.insertTmpOrdStock(ordDtl.getStcDetail());   //emc_ord_stock_t

                if (ordDtl.getSubList() != null && ordDtl.getSubList().size() > 0) {  //사은품이 존재하면
                    for (EmcTempOrderDetailRVO subDtl : ordDtl.getSubList()) {

                        subDtl.getPrdDetail().setUpperTmpOrdDtlSeq(ordDtl.getPrdDetail().getTmpOrdDtlSeq());    //본품의 tmpOrdDtlSeq를 사은품의 upper에 셋팅

                        // TVAPP에서 인입 시 동일한 매체코드 및 주문매체 구분코드가 구분자로 여러개 들어오는 경우에 대한 방어 처리 추가 2022-07-04 by Andrew Kim
                        if (null != subDtl.getPrdDetail()) {
                            if (null != subDtl.getPrdDetail().getMdaCd() && !"".equals(subDtl.getPrdDetail().getMdaCd()) && 0 < subDtl.getPrdDetail().getMdaCd().length()) {
                                subDtl.getPrdDetail().setMdaCd(arrValue(subDtl.getPrdDetail().getMdaCd(), ","));
                            }

                            if (null != subDtl.getPrdDetail().getOrdMdaTpCd() && !"".equals(subDtl.getPrdDetail().getOrdMdaTpCd()) && 0 < subDtl.getPrdDetail().getOrdMdaTpCd().length()) {
                                subDtl.getPrdDetail().setOrdMdaTpCd(arrValue(subDtl.getPrdDetail().getOrdMdaTpCd(), ","));
                            }
                        }

                        tempOrderMapper.insertTempOrderDetail(subDtl.getPrdDetail());   //사은품 emc_ord_bsc_dtl_t

                        subDtl.getStcDetail().setTmpOrdDtlSeq(subDtl.getPrdDetail().getTmpOrdDtlSeq()); //insert한 사은품 tmpOrdDtlSeq를 바로 받아 임시주문재고테이블에 insert

                        tempOrderMapper.insertTmpOrdStock(subDtl.getStcDetail());   //사은품 emc_ord_stock_t
                    }
                }
            }

        }

        // KSHOPSR-2205 선물하기 임시 주문서 생성(seq, 주문번호, 선택한 카드 이미지 seq insert)  
        if (StringUtil.isNotEmpty(tempOrderMastSVO.getOrderType()) && CommonConstants.ORDER_TYPE_PRESENT.equals(tempOrderMastSVO.getOrderType())) {
            PresentOrderMappingSVO presentOrder = new PresentOrderMappingSVO();
            presentOrder.setTmpOrdSeq(tmpOrdSeq);
            presentOrder.setOrdId(ordId);
            presentOrder.setInstprId(tempOrderMastSVO.getInstprId());
            presentOrder.setMdfprId(tempOrderMastSVO.getMdfprId());
            tempOrderMapper.insertTempPresentOrder(presentOrder);
        }

        return tmpOrdSeq;
    }

    @Override
    public Integer addTempOrderGiftishow(TempOrderMastSVO tempOrderMastSVO) throws RestException {
        int tmpOrdSeq = 0;

        orderLog.info("addTempOrderGiftishow custId : {},  cstIfyVal : {}, tempOrderMastSVO : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), tempOrderMastSVO.toString());

        MadCodeVO mdaCodeVO = OrderUtil.getMediaType(tempOrderMastSVO);//yongho
        BeanUtils.copyProperties(mdaCodeVO, tempOrderMastSVO);

        Map tempOrderMap = new HashMap();
        for (TempOrderSVO tempOrderSVO : tempOrderMastSVO.getTempOrderSVOS()) {
            tempOrderMap.put(tempOrderSVO.getSeq(), tempOrderSVO);
        }

        List<EmcOrderBasicDetailRVO> emcOrderBasicDetailRVOS = tempOrderMapper.selectTempOrderPrdInfo(tempOrderMastSVO.getTempOrderSVOS());

        for (EmcOrderBasicDetailRVO rvo : emcOrderBasicDetailRVOS) {// 상품 등록 체크
            rvo.setSlMdaTpCd(tempOrderMastSVO.getSlMdaTpCd());
            rvo.setOrdMdaTpCd(tempOrderMastSVO.getOrdMdaTpCd());

            // KSHOPSR-11406 팩상품 주문시 주문상세정보에 팩상품 ID 등록
            rvo.setPkprdYn(StringUtil.isNotEmpty(rvo.getPkprdId()) ? CodeConstants.YN_Y : CodeConstants.YN_N);

            BeanUtils.copyProperties(tempOrderMap.get(rvo.getSeq()), rvo);
        }

        //주문 정보의 상품정보를 조회하여, 주문 정보 유효성 체크
        checkProduct(emcOrderBasicDetailRVOS, tempOrderMastSVO);

        //임시주문 일련번호 생성
        tmpOrdSeq = tempOrderMapper.selectTempOrderSeq();
        LOG.info("Temp Order : New Temp Ord Seq : {}", tmpOrdSeq);

        //주문ID 생성 : 재고 차감시 사용 => 주문생성 시 그대로 사용
        String ordId = tempOrderMapper.selectOrdId();
        LOG.info("Temp Order : New Order ID : {}", ordId);


        List<EmcOrderBasicDetailRVO> returnRVO = new ArrayList<>();
        for (EmcOrderBasicDetailRVO rvo : emcOrderBasicDetailRVOS) {
            if ("0".equals(rvo.getUpperSeq())) {//마스트 상품일 경우 returnRVO 에 넣는다.
                returnRVO.add(rvo);
            } else {// 마스터가 아닌경우 returnRVO 에서 부모 찾아 담는다.
                addBasketList(rvo, returnRVO);
            }
        }

        /**
         * 1. 쿠폰적용 개선으로 여러 수량 주문시 1개 수량으로 주문수량 만큼 row 생성.(NKSHOPEMC-216)
         * 사은품(subList)도 수량 만큼 생성되어야 하기 때문에 addTempOrderProduct안 detail insert 부분에서 for문 돌리지 않음
         *
         * 2. 20201027. KSHOPSR-1232 개선안
         * 다수의 상품 구매시 - 99건 이상- 데이터 셋팅 99회 insert 99회 발생
         * 데이터 셋팅은 수량 1개 기준으로 하고 셋팅된 데이를 99회 insert 수행
         */

        //임시테이블에 저장할 데이터 셋팅 VO
        List<EmcTempOrderDetailRVO> prdList = new ArrayList<>();

        // 5. 임시 주문서 데이터 조회
        for (EmcOrderBasicDetailRVO obj1 : returnRVO) {

            List<EmcTempOrderDetailRVO> subList = new ArrayList<>();    //사은품 정보

            EmcTempOrderDetailRVO orderDeail = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj1, 0);   //주문상품 조회

            // KSHOPSR-10828 장바구니 주문 사은품 지급 방식 개선(장바구니쪽을 포함해 addTemper호출시 사은품 프로모션 조회하여 가능한프로모션인지 확인)

            if (obj1.getSubList() != null && obj1.getSubList().size() > 0) {  //사은품 존재하면 사은품 셋팅
                for (EmcOrderBasicDetailRVO obj2 : obj1.getSubList()) {

                    EmcTempOrderDetailRVO subDetail = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj2, 0);
                    subList.add(subDetail);

                    if (obj2.getSubList() != null && obj2.getSubList().size() > 0) {  //사은품은 최대 2개
                        for (EmcOrderBasicDetailRVO obj3 : obj2.getSubList()) {
                            EmcTempOrderDetailRVO subDetail2 = addTempOrderProduct(tempOrderMastSVO, tmpOrdSeq, ordId, obj3, 0);
                            subList.add(subDetail2);
                        }
                    }

                    orderDeail.setSubList(subList);
                }
            }

//            }

            prdList.add(orderDeail);
        } //상품별로 임시주문내역 생성 Loop End

        // 6. 임시 주문서 데이터 저장
        for (EmcTempOrderDetailRVO ordDtl : prdList) {

            StockRVO stockPrdInfo = null;
            try {
                StockFunCallSVO stockFunCallSVO = new StockFunCallSVO();
                stockFunCallSVO.setPrdId(ordDtl.getPrdDetail().getPrdId());
                stockFunCallSVO.setUntSeq(ordDtl.getPrdDetail().getUntSeq());
                stockPrdInfo = stockMapper.getStockFunCallInfo(stockFunCallSVO);    // 재고조회 함수 호출
            } catch (Exception e) {
                e.toString();
                orderLog.error("error : " + e.toString());
            }

            // KSHOPSR-11663 주문/교환/옵션 변경시 주문수량 구분코드(ORD_QTY_TP_CD)는 FN_GET_ORD_PSS_QTY함수에서 나온 결과값으로 처리
            ordDtl.getStcDetail().setOrdQtyTpCd(stockPrdInfo.getOrdQtyTpCd());

            for (int i = 0; i < ordDtl.getForOrdQty(); i++) {   //수량 1개씩 주문 수량별로 데이터 insert

                // TVAPP에서 인입 시 동일한 매체코드 및 주문매체 구분코드가 구분자로 여러개 들어오는 경우에 대한 방어 처리 추가 2022-07-04 by Andrew Kim
                if (null != ordDtl.getPrdDetail()) {
                    if (null != ordDtl.getPrdDetail().getMdaCd() && !"".equals(ordDtl.getPrdDetail().getMdaCd()) && 0 < ordDtl.getPrdDetail().getMdaCd().length()) {
                        ordDtl.getPrdDetail().setMdaCd(arrValue(ordDtl.getPrdDetail().getMdaCd(), ","));
                    }

                    if (null != ordDtl.getPrdDetail().getOrdMdaTpCd() && !"".equals(ordDtl.getPrdDetail().getOrdMdaTpCd()) && 0 < ordDtl.getPrdDetail().getOrdMdaTpCd().length()) {
                        ordDtl.getPrdDetail().setOrdMdaTpCd(arrValue(ordDtl.getPrdDetail().getOrdMdaTpCd(), ","));
                    }
                }

                if (StringUtil.isNotEmpty(tempOrderMastSVO.getOrderType()) && (CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderMastSVO.getOrderType()))) {

                    String getGiftishowTempOrderType = tempOrderMastSVO.getGiftishowTempOrderType() == null ? "10" :  tempOrderMastSVO.getGiftishowTempOrderType();
                    if( CodeConstants.GFTS_TEMP_ORDER_TYPE_20.equals(getGiftishowTempOrderType) ) {     //상품 상세 -나에게 보내기에서 들어왔기때문에 모든 수량이 한명에게
                        ordDtl.getPrdDetail().setRcvrNm(tempOrderMastSVO.getGiftiOrder().getReceivers().get(0).getName()+"^"+tempOrderMastSVO.getGiftiOrder().getReceivers().get(0).getPhoneNumber().replaceAll("-",""));
                    } else {        //꾸미기로 진입..
                        ordDtl.getPrdDetail().setRcvrNm(tempOrderMastSVO.getGiftiOrder().getReceivers().get(i).getName()+"^"+tempOrderMastSVO.getGiftiOrder().getReceivers().get(i).getPhoneNumber().replaceAll("-",""));
                        ordDtl.getPrdDetail().setSndrNm(tempOrderMastSVO.getGiftiOrder().getSender());
                    }

                }

                tempOrderMapper.insertReTempOrderDetail(ordDtl.getPrdDetail());   //emc_ord_bsc_dtl_t
                ordDtl.getStcDetail().setTmpOrdDtlSeq(ordDtl.getPrdDetail().getTmpOrdDtlSeq()); //insert한 tmpOrdDtlSeq를 바로 받아 임시주문재고테이블에 insert
                tempOrderMapper.insertTmpOrdStock(ordDtl.getStcDetail());   //emc_ord_stock_t

                if (ordDtl.getSubList() != null && ordDtl.getSubList().size() > 0) {  //사은품이 존재하면
                    for (EmcTempOrderDetailRVO subDtl : ordDtl.getSubList()) {

                        subDtl.getPrdDetail().setUpperTmpOrdDtlSeq(ordDtl.getPrdDetail().getTmpOrdDtlSeq());    //본품의 tmpOrdDtlSeq를 사은품의 upper에 셋팅

                        // TVAPP에서 인입 시 동일한 매체코드 및 주문매체 구분코드가 구분자로 여러개 들어오는 경우에 대한 방어 처리 추가 2022-07-04 by Andrew Kim
                        if (null != subDtl.getPrdDetail()) {
                            if (null != subDtl.getPrdDetail().getMdaCd() && !"".equals(subDtl.getPrdDetail().getMdaCd()) && 0 < subDtl.getPrdDetail().getMdaCd().length()) {
                                subDtl.getPrdDetail().setMdaCd(arrValue(subDtl.getPrdDetail().getMdaCd(), ","));
                            }

                            if (null != subDtl.getPrdDetail().getOrdMdaTpCd() && !"".equals(subDtl.getPrdDetail().getOrdMdaTpCd()) && 0 < subDtl.getPrdDetail().getOrdMdaTpCd().length()) {
                                subDtl.getPrdDetail().setOrdMdaTpCd(arrValue(subDtl.getPrdDetail().getOrdMdaTpCd(), ","));
                            }
                        }

                        tempOrderMapper.insertTempOrderDetail(subDtl.getPrdDetail());   //사은품 emc_ord_bsc_dtl_t

                        subDtl.getStcDetail().setTmpOrdDtlSeq(subDtl.getPrdDetail().getTmpOrdDtlSeq()); //insert한 사은품 tmpOrdDtlSeq를 바로 받아 임시주문재고테이블에 insert

                        tempOrderMapper.insertTmpOrdStock(subDtl.getStcDetail());   //사은품 emc_ord_stock_t
                    }
                }
            }

        }

        //기프티쇼 꾸미기 정보 입력
        if (StringUtil.isNotEmpty(tempOrderMastSVO.getOrderType()) && (CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderMastSVO.getOrderType()))) {

            //디폴트 선물하기로..
            String getGiftishowTempOrderType = tempOrderMastSVO.getGiftishowTempOrderType() == null ? "10" :  tempOrderMastSVO.getGiftishowTempOrderType();

            GiftiOrderMappingSVO giftiOrderMapping = new GiftiOrderMappingSVO();

            //CodeConstants.GFTS_TEMP_ORDER_TYPE_10 : 상품상세 - 선물하기 (여기 들어올수 없다..기존 가주문 프로세스)
            if( CodeConstants.GFTS_TEMP_ORDER_TYPE_30.equals(getGiftishowTempOrderType) ) {//꾸미기 후 주문서 진입
                GiftiOrderSVO giftiOrder = tempOrderMastSVO.getGiftiOrder();

                giftiOrderMapping.setTmpOrdSeq(tmpOrdSeq);
                giftiOrderMapping.setOrdId(ordId);
                giftiOrderMapping.setInstprId(tempOrderMastSVO.getInstprId());
                giftiOrderMapping.setMdfprId(tempOrderMastSVO.getMdfprId());

                giftiOrderMapping.setBannerId(giftiOrder.getBannerId());
                giftiOrderMapping.setBannerImg(giftiOrder.getBannerImg());
                giftiOrderMapping.setCardId(giftiOrder.getCardId());
                giftiOrderMapping.setCardImg(giftiOrder.getCardImg());
                giftiOrderMapping.setCardMsg(giftiOrder.getCardMsg());

                giftiOrderMapping.setSenderNum(giftiOrder.getSenderNum().replaceAll("-",""));
                giftiOrderMapping.setReservationYn(giftiOrder.getReservationYn());
                giftiOrderMapping.setReservationDateTime(setReservationDateTime(giftiOrder.getReservationDate(), giftiOrder.getReservationTime()) );
            } else if( CodeConstants.GFTS_TEMP_ORDER_TYPE_20.equals(getGiftishowTempOrderType) ) { //상품상세 - 나에게보내기
                giftiOrderMapping.setTmpOrdSeq(tmpOrdSeq);
                giftiOrderMapping.setOrdId(ordId);
                giftiOrderMapping.setInstprId(tempOrderMastSVO.getInstprId());
                giftiOrderMapping.setMdfprId(tempOrderMastSVO.getMdfprId());

                Map<String, Object> giftishowDefaultImg =  tempOrderMapper.selectGiftiShowDefaultImg(tempOrderMastSVO.getCstId());

                String bannerId = giftishowDefaultImg.get("SAVED_BANNER_ID") == null ? String.valueOf(giftishowDefaultImg.get("DEF_BANNER_ID")) : String.valueOf(giftishowDefaultImg.get("SAVED_BANNER_ID"));
                String cardId = giftishowDefaultImg.get("SAVED_CARD_ID") == null ? String.valueOf(giftishowDefaultImg.get("DEF_CARD_ID")) : String.valueOf(giftishowDefaultImg.get("SAVED_CARD_ID"));

                giftiOrderMapping.setBannerId(bannerId);
                giftiOrderMapping.setCardId(cardId);

                //나에게 보내기는 보내는 사람 : 내번호 , 대표번호 , 즉시발송으로 셋팅
//                giftiOrderMapping.setSenderNum(CodeConstants.GFTS_MMS_SENDER_DEFAULT_NO);
                try {

                    giftiOrderMapping.setSenderNum(tempOrderMastSVO.getGiftiOrder().getReceivers().get(0).getPhoneNumber().replaceAll("-",""));
                } catch(Exception e) {
                    giftiOrderMapping.setSenderNum(CodeConstants.GFTS_MMS_SENDER_DEFAULT_NO);
                }
                giftiOrderMapping.setReservationYn(CodeConstants.YN_N);

            }

            tempOrderMapper.insertTempGiftiDecoOrder(giftiOrderMapping);

        }

        return tmpOrdSeq;
    }

    private String setReservationDateTime(String reservationDate, String reservationTime) {

        if(reservationDate.replaceAll("-","").length() == 8
            && reservationTime.length() == 2
        ) {
            return reservationDate.replaceAll("-", "") + reservationTime + "0000";
        } else if(reservationDate.replaceAll("-","").length() == 8
                && reservationTime.length() == 1
        ) {
            return reservationDate.replaceAll("-","")+"0"+reservationTime+"0000";

        } else {
            return reservationDate + reservationTime;
        }

    }

    @Override
    public boolean modifyTempOrderChangeCstId(TempOrderChangeCstIdSVO svo) throws RestException {
        return tempOrderMapper.updateTempOrderChangeCstId(svo) > 0;
    }

    private void addBasketList(EmcOrderBasicDetailRVO rvo, List<EmcOrderBasicDetailRVO> list) {
        for (EmcOrderBasicDetailRVO o : list) {
            if (o.getSeq().equals(rvo.getUpperSeq())) {
                if (o.getSubList() == null) {
                    o.setSubList(new ArrayList<>());
                }
                o.getSubList().add(rvo);
            } else {
                if (o.getSubList() != null) {
                    addBasketList(rvo, o.getSubList());
                }
            }
        }
    }

    private EmcTempOrderDetailRVO addTempOrderProduct(TempOrderMastSVO tempOrderMastSVO, int tmpOrdSeq, String ordId, EmcOrderBasicDetailRVO emcOrderBasicDetailRVO, int upperTmpOrdDtlSeq) throws RestException {

        EmcTempOrderDetailRVO ordRvo = new EmcTempOrderDetailRVO();

        try {
            if (tmpOrdSeq > 0) {
                emcOrderBasicDetailRVO.setTmpOrdSeq(tmpOrdSeq);
            }
            emcOrderBasicDetailRVO.setCstId(tempOrderMastSVO.getCstId());
            emcOrderBasicDetailRVO.setCstIfyVal(tempOrderMastSVO.getCstIfyVal());

            int forOrdQty = emcOrderBasicDetailRVO.getOrdQty().intValue();  // KSHOPSR-1232 주문수량만큼 for문 실행을 위해

            //5-1. 상품 단품별 재고 조회 (전시상품인 경우 하위 상품의 단품재고 조회)
            StockSVO stockVo = new StockSVO();
            stockVo.setDpPrdId(emcOrderBasicDetailRVO.getPrdId());

            // 여기서 일단 상품코드로 해당 상품의 전시상품코드 및 하위상품 구성여부 확인하여 만약 전시상품이 하위상품을 포함하고 있으면 조회할 상품아이디에 전시상품 아이디 세팅 2021-10-14 by Andrew Kim
            List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
            Map<String, Object> paramMap = new HashMap<String, Object>();
            paramMap.put("prdId", emcOrderBasicDetailRVO.getPrdId());
            resultList = stockMapper.getDetailPrdInfo(paramMap);

            if (null != resultList && 0 < resultList.size()) {
                Map<String, Object> resultMap = new HashMap<String, Object>();
                resultMap = resultList.get(0);

                if (null != resultMap) {
                    orderLog.info("result info : " + String.valueOf(resultMap.get("SL_STS_CD")) + "/" + String.valueOf(resultMap.get("DP_PRD_COMP_YN")) + "/" + String.valueOf(resultMap.get("DP_PRD_ID")));
                    // 상품의 상태가 판매중이고 하위상품 구성여부가 Y인 경우 통합전시상품이므로 전시상품아이디로 재고 조회가 되도록 조회용 상품 아이디를 전시상품아이디로 세팅
                    // 하위상품 구성여부는 통합전시상품 및 그 하위상품 모두 Y로 세팅되어 있음
                    if ("00".equals(String.valueOf(resultMap.get("SL_STS_CD")))) {
                        if ("Y".equals(String.valueOf(resultMap.get("DP_PRD_COMP_YN")))) {
                            stockVo.setDpPrdId(String.valueOf(resultMap.get("DP_PRD_ID")));
                        } else {
                            stockVo.setDpPrdId(emcOrderBasicDetailRVO.getPrdId());
                        }
                    }
                }
            }

            stockVo.setUntSeq(emcOrderBasicDetailRVO.getUntSeq());

            if (StringUtils.isEmpty(emcOrderBasicDetailRVO.getPkprdYn()) || ("N").equals(emcOrderBasicDetailRVO.getPkprdYn())) {
                stockVo.setPkprdYn("N");
            } else {
                stockVo.setPkprdYn("Y");
                stockVo.setPkprdId(emcOrderBasicDetailRVO.getPkprdId());
            }
            orderLog.info("dpPrdId : " + stockVo.getDpPrdId());
            List<StockRVO> prdUntStockList = stockService.getProductOrdPssQty(stockVo);
            if (prdUntStockList == null || prdUntStockList.isEmpty()) {
                orderLog.info("addTempOrderProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getPrdId(), "주문가능 재고가 없습니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, emcOrderBasicDetailRVO.getPrdNm() + "은(는) 주문가능 재고가 없습니다.");
            }


            //5-2. 재고 차감
            emcOrderBasicDetailRVO.setOrdId(ordId);

            //주문가능 재고 와 주문수량 체크
            StockRVO orderStockRVO = null;
            String optionNm = emcOrderBasicDetailRVO.getUntPrdNm().equals("없음") ? "" : " " + emcOrderBasicDetailRVO.getUntPrdNm();
            for (StockRVO stockRvo : prdUntStockList) {//리스트중 가능 수량 확인
                if (stockRvo.getMaxOrdPssQty() >= emcOrderBasicDetailRVO.getOrdQty().intValue()) {   //KSHOPSR-1232 주문가능수량 체크는 실제주문수량으로 체크.
                    orderStockRVO = stockRvo;
                    break;
                }
            }
            if (orderStockRVO == null || orderStockRVO.getMaxOrdPssQty() < emcOrderBasicDetailRVO.getOrdQty().intValue()) {
                orderLog.info("addTempOrderProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getPrdId(), "Insufficient Quantity.");
                throw new RestException(HttpStatus.BAD_REQUEST, emcOrderBasicDetailRVO.getPrdNm() + optionNm + "은(는) 주문가능 재고가 부족합니다.");
            }

            LOG.info(">>>>>주문재고 확인용 로그(주문서페이지진입) - 주문번호:{}, 선택된 재고 데이터:{}", ordId, orderStockRVO.toString());

            emcOrderBasicDetailRVO.setPrdId(orderStockRVO.getPrdId());
            emcOrderBasicDetailRVO.setUntPrdId(orderStockRVO.getUntPrdId());
            emcOrderBasicDetailRVO.setUntSeq(orderStockRVO.getUntSeq());
            emcOrderBasicDetailRVO.setWhNo(orderStockRVO.getWhNo());

            // 판매우선순위에 따라 조회된  상품정보 조회 
            EmcOrderBasicDetailRVO prdRvo = tempOrderMapper.selectStockPrdInfo(orderStockRVO.getPrdId());
            emcOrderBasicDetailRVO.setDlvfSeq(prdRvo.getDlvfSeq());
            emcOrderBasicDetailRVO.setDlvPnpTpCd(prdRvo.getDlvPnpTpCd());
            emcOrderBasicDetailRVO.setDlvMtdTpCd(prdRvo.getDlvMtdTpCd());
            emcOrderBasicDetailRVO.setDlvCoId(prdRvo.getDlvCoId());

            //가격 조회 - 재고에서 판매우선순위에 따라 조회된  prd_id로 가격 조회
            emcOrderBasicDetailRVO.setOrdQty(new BigDecimal(1));    //KSHOPSR-1232 데이터는 1개씩 들어가기때문에 가격, 수량등 기준을 1개로 변경

            getProductPrice(emcOrderBasicDetailRVO);

            emcOrderBasicDetailRVO.setOrdClsfCd(CodeConstants.ORD_CLSF_10); // 일반주문
            emcOrderBasicDetailRVO.setMdaCd(OrderUtil.getMdaCd(tempOrderMastSVO.getMdaCd(), emcOrderBasicDetailRVO.getAllCoId()));
            emcOrderBasicDetailRVO.setSlMdaTpCd(tempOrderMastSVO.getSlMdaTpCd());
            emcOrderBasicDetailRVO.setOrdMdaTpCd(tempOrderMastSVO.getOrdMdaTpCd());
            emcOrderBasicDetailRVO.setCstId(tempOrderMastSVO.getCstId());
            emcOrderBasicDetailRVO.setSndrNm(tempOrderMastSVO.getCstNm());
            emcOrderBasicDetailRVO.setOrdId(ordId);
//                    emcOrderBasicDetailRVO.setExempTpCd(tempOrderMastSVO.getExempTpCd());   // 임직원구분
//                    emcOrderBasicDetailRVO.setCstPstnTpCd(tempOrderMastSVO.getCstPstnTpCd());  //회원10 비회원00
//            emcOrderBasicDetailRVO.setUpperTmpOrdDtlSeq(upperTmpOrdDtlSeq);   //KSHOPSR-1232 데이터 처리 위치 변경
            emcOrderBasicDetailRVO.setPrdChcSeq(tempOrderMapper.selectPrdChcSeq());

            //재고 공급계획
            emcOrderBasicDetailRVO.setSplyPlanId(orderStockRVO.getSplyPlanId());
            emcOrderBasicDetailRVO.setSplyPlanDtlSeq(orderStockRVO.getSplyPlanDtlSeq());

            //5-3 주문상세 내역 저장 + 생성 번호 return
//            tempOrderMapper.insertTempOrderDetail(emcOrderBasicDetailRVO);    //KSHOPSR-1232 데이터 처리 위치 변경
            int tmpOrdDtlSeq = emcOrderBasicDetailRVO.getTmpOrdDtlSeq();

            //5-4 주문재고 : 재고 선점 처리 : 전시통합 상품은 여러건으로 나누어 저장 가능
            int remainOrdQty = emcOrderBasicDetailRVO.getOrdQty().intValue();

            StockOrdSVO ordStock = new StockOrdSVO();
            BeanUtils.copyProperties(orderStockRVO, ordStock);
            ordStock.setOrdStockHngTpCd(CodeConstants.ORD_STOCK_HNG_100);   //주문재고 처리구분 코드 100:재고선점
            ordStock.setInstprId(emcOrderBasicDetailRVO.getInstprId());
            ordStock.setOrdId(ordId);
            if (remainOrdQty < orderStockRVO.getMaxOrdPssQty()) {
                ordStock.setOrdQty(remainOrdQty);
            } else {
                ordStock.setOrdQty(orderStockRVO.getMaxOrdPssQty());
                remainOrdQty -= orderStockRVO.getMaxOrdPssQty();
            }
            //주문일련번호 : NOT NULL이라 임의생성 yongho 이게 뭐지?
            ordStock.setOrdSeq(StringUtils.leftPad(String.valueOf(tmpOrdDtlSeq), 3, "0"));
            ordStock.setPrdChcSeq(emcOrderBasicDetailRVO.getPrdChcSeq());
            // 2020.06.18 NKSHOPEMC-454 재고선점방식 변경  
            //주문재고상세 저장
            //stockMapper.insertOrdStockDetail(ordStock);

            //임시주문재고 정보 저장
            TempOrderStockVO tmpOrdStock = new TempOrderStockVO();
            tmpOrdStock.setTmpOrdSeq(tmpOrdSeq);
            tmpOrdStock.setTmpOrdDtlSeq(tmpOrdDtlSeq);
            tmpOrdStock.setOrdId(ordId);
            tmpOrdStock.setDpPrdId(emcOrderBasicDetailRVO.getDpPrdId());
            tmpOrdStock.setPrdId(ordStock.getPrdId());
            tmpOrdStock.setUntPrdId(ordStock.getUntPrdId());
            tmpOrdStock.setOrdQty(ordStock.getOrdQty());
            tmpOrdStock.setOrdQtyTpCd(ordStock.getOrdQtyTpCd());
            tmpOrdStock.setInstprId(emcOrderBasicDetailRVO.getInstprId());
//            tempOrderMapper.insertTmpOrdStock(tmpOrdStock);   //KSHOPSR-1232 데이터 처리 위치 변경

            ordRvo.setForOrdQty(forOrdQty);
            ordRvo.setPrdDetail(emcOrderBasicDetailRVO);
            ordRvo.setStcDetail(tmpOrdStock);

        } catch (RestException e) {
            throw e;
        } catch (Exception e) {
            String error = String.format("dpPrdId : %s , untSeq : %s 임시 저장시 오류 입니다.", emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq());
            LOG.info(error, e);
            throw new RestException(HttpStatus.BAD_REQUEST, "시스템 에러가 발생 하였습니다.");
        }
        return ordRvo;
    }

    /**
     * 주문 정보 유효성 체크
     *
     * @param emcOrderBasicDetailRVOS
     */
    private void checkProduct(List<EmcOrderBasicDetailRVO> emcOrderBasicDetailRVOS, TempOrderMastSVO tempOrderMastSVO) throws RestException {

        try {
            String chkPrdSpTpCd = CodeConstants.PRD_SP_TP_CD_20.equals(emcOrderBasicDetailRVOS.get(0).getPrdSpTpCd()) ? CodeConstants.PRD_SP_TP_CD_00 : emcOrderBasicDetailRVOS.get(0).getPrdSpTpCd();     // 상품형태 00:일반 10:상담

            String chkEcpnPrdYn = emcOrderBasicDetailRVOS.get(0).getEcpnPrdYn();      // E쿠폰
            String chkNotMember = tempOrderMastSVO.getCstPstnTpCd();                   //00:비회원
            // KSHOPSR-9097 임직원 상품 주문 가능 오류 수정
            String emYn = StringUtil.defaultString(tempOrderMastSVO.getEmYn(), CodeConstants.YN_N);                        //임직원구분코드

            Map<String, String> productMap = new HashMap<>();//사품 아이디 기준

            EmcOrderBasicDetailRVO sngOrdProduct = null;//단독 주문 첫번째 상품
            EmcOrderBasicDetailRVO dpCompProduct = null;//통합전시상품
            for (EmcOrderBasicDetailRVO emcOrderBasicDetailRVO : emcOrderBasicDetailRVOS) {
                int ordQty = 0;

                for (EmcOrderBasicDetailRVO qtyVO : emcOrderBasicDetailRVOS) {
                    if (emcOrderBasicDetailRVO.getDpPrdId().equals(qtyVO.getDpPrdId())) {
                        ordQty += qtyVO.getOrdQty().intValue();
                    }
                }


                if (CodeConstants.YN_N.equals(emcOrderBasicDetailRVO.getSlStsYn())) {
                    orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "판매 중인 상품이 존재 하지 않습니다.");
                    throw new RestException(HttpStatus.BAD_REQUEST, "판매 중인 상품이 존재 하지 않습니다.");
                }

                if (!CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getGfYn())) {

                    String tmpPrdSpTpCd = CodeConstants.PRD_SP_TP_CD_20.equals(emcOrderBasicDetailRVO.getPrdSpTpCd()) ? CodeConstants.PRD_SP_TP_CD_00 : emcOrderBasicDetailRVO.getPrdSpTpCd();     // 상품형태 00:일반 10:상담

                    // 1. 상품 형태 별 주문서 분리 체크
                    if (!chkPrdSpTpCd.equals(tmpPrdSpTpCd) || !chkEcpnPrdYn.equals(emcOrderBasicDetailRVO.getEcpnPrdYn())) {
                        orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "함께 주문할 수 없는 상품유형입니다.");
                        throw new RestException(HttpStatus.BAD_REQUEST, emcOrderBasicDetailRVO.getPrdNm() + "은(는) 함께 주문할 수 없는 상품유형입니다.");
                    }
                    //2. 비회원 구매불가체크
                    if (("00").equals(chkNotMember) && ("Y").equals(emcOrderBasicDetailRVO.getNotMmrPrchImpssYn())) {
                        orderLog.debug("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "비회원이 구매불가한 상품입니다.");
                        throw new RestException(HttpStatus.BAD_REQUEST, emcOrderBasicDetailRVO.getPrdNm() + "은(는) 비회원이 구매불가한 상품입니다.");
                    }
                    //3. 임직원상품 체크
                    if (CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getExempPrdYn()) && CodeConstants.YN_N.equals(emYn)) {
                        orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "임직원 상품입니다.");
                        //throw new RestException(HttpStatus.BAD_REQUEST, emcOrderBasicDetailRVO.getPrdNm() + "은(는) 임직원 상품입니다.");
                        throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 임직원 전용 상품으로 임직원만 구매가 가능합니다.");
                    }
                    //방송 전용 상품은 방송중일때만 구매 할수 있다.
                    if (CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getOnairSlYn()) && CodeConstants.PRD_CLSF_CD_00.equals(emcOrderBasicDetailRVO.getPrdClsfCd())) {
                        if (tempOrderMapper.selectBroadcastScheduleCnt(emcOrderBasicDetailRVO.getDpPrdId()) < 1) {// 0보다 크면 방송중 상품을 구매 할수 있음.
                            LOG.info("{} : 방송중 판매 상품 인데 방송중이 아닌 상품", emcOrderBasicDetailRVO.getDpPrdId());
                            throw new RestException(HttpStatus.BAD_REQUEST, "방송 중 구매가능 상품입니다.");
                        }
                    }
                }

                if (CodeConstants.YN_N.equals(emcOrderBasicDetailRVO.getSlDtmYn())) {
                    String error = String.format("%s 은(는) 판매 기간이 아닙니다.", emcOrderBasicDetailRVO.getPrdNm());
                    LOG.info(error);
                    orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {} , prdId : {},untSeq : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq(), error);
                    throw new RestException(HttpStatus.BAD_REQUEST, error);
                }

                if (CodeConstants.YN_N.equals(emcOrderBasicDetailRVO.getDlvfYn())) {
                    LOG.info("{} : 배송비 정책이 존재 하지 않습니다.", emcOrderBasicDetailRVO.getDpPrdId());
                    orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "배송비 정책이 존재 하지 않습니다.");
                    throw new RestException(HttpStatus.BAD_REQUEST, "배송비 정책이 존재 하지 않습니다.");
                }

                //최소 최대 주문 가능 수량 체크
                if (ordQty > 0 && emcOrderBasicDetailRVO.getMinOrdQty() > 0 && ordQty < emcOrderBasicDetailRVO.getMinOrdQty()) {
                    String error = String.format("최소 %s개부터 구매 가능한 상품입니다.", emcOrderBasicDetailRVO.getMinOrdQty());
                    LOG.info(error);
                    orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}, prdId : {}, untSeq : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq(), error);
                    throw new RestException(HttpStatus.BAD_REQUEST, error);
                }

                //최소 최대 주문 가능 수량 체크
                // KSHOPSR-16707 상품별 최대주문수량 미설정시 99개까지 변경 적용
                if (0 >= emcOrderBasicDetailRVO.getMaxOrdQty()) {

                    emcOrderBasicDetailRVO.setMaxOrdQty(99);
                    //기프티쇼 상품 200개로 예외 처리
                    if (StringUtil.isNotEmpty(tempOrderMastSVO.getOrderType()) && (CommonConstants.ORDER_TYPE_GIFTISHOW.equals(tempOrderMastSVO.getOrderType()))) {
                        emcOrderBasicDetailRVO.setMaxOrdQty(200);
                    }


                }
                if (ordQty > 0 && emcOrderBasicDetailRVO.getMaxOrdQty() > 0 && ordQty > emcOrderBasicDetailRVO.getMaxOrdQty()) {
                    String error = String.format("최대 %s개까지 구매 가능한 상품입니다.", emcOrderBasicDetailRVO.getMaxOrdQty());
                    LOG.info(error);
                    orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), error);
                    throw new RestException(HttpStatus.BAD_REQUEST, error);
                }
                //--******************************************************************************************************************************************************--//
                // 이쿠폰인경우 주문가능수량체크는 RM에서 관리
                if ("N".equals(chkEcpnPrdYn)) {
                    //주문 가능 수량 체크
                    if(CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getOrdLmtPrdyn())){
                        if(StringUtils.isEmpty(tempOrderMastSVO.getCstId())){
                            // KSHOPSR-6772 비회원 주문불가 상품인 경우 임시주문서 생성 후 로그인 페이지 이동하도록 변경 - 모바일라이브 player 우선 적용
                            // 핏콜인경우도 임시주문서 생성후 앱카드 인증 처리 진행
                            if(!"PLAYER".equals(tempOrderMastSVO.getRedirectType()) && !"FITCOLL".equals(tempOrderMastSVO.getRedirectType())) {
                                orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "회원만 주문 가능 합니다.");
                                throw new RestException(HttpStatus.BAD_REQUEST, "회원만 주문 가능 합니다.");
                            }
                        }
                        OrderLimitProductSVO orderLimitProductSVO = new OrderLimitProductSVO();
                        orderLimitProductSVO.setCstId(tempOrderMastSVO.getCstId());
                        orderLimitProductSVO.setPrdId(emcOrderBasicDetailRVO.getDpPrdId());

                        OrderLimitProductRVO orderLimitProductRVO = this.getOrderLimitProduct(orderLimitProductSVO);
                        if(orderLimitProductRVO.getTotalOrdQty() + ordQty > orderLimitProductRVO.getOrdLmtQty()){
                            orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}",tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "주문 제한 수량 초과 입니다.");
                            String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", orderLimitProductRVO.getOrdLmtQty());
                            throw new RestException(HttpStatus.BAD_REQUEST, error);
                        }
                    }

                    // KSHOPSR-9558 임직원 리셀링 방지를 위한 주문제한수량 체크 (임직원 주문 제한 상품인경우)
                    if (CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getExempOrdLmtPrdYn()) && CodeConstants.YN_Y.equals(emYn)) {
                        OrderLimitProductSVO exempLimitSVO = new OrderLimitProductSVO();
                        exempLimitSVO.setCstId(tempOrderMastSVO.getCstId());
                        exempLimitSVO.setPrdId(emcOrderBasicDetailRVO.getDpPrdId());

                        OrderLimitProductRVO exempLimitRVO = this.getExempOrderLimitProduct(exempLimitSVO);
                        if(exempLimitRVO.getTotalOrdQty() + ordQty > exempLimitRVO.getExempOrdLmtQty()){
                            orderLog.info("exempOrderLimitProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}",tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "임직원 주문제한 수량을 모두 주문하여 주문이 불가합니다.");
                            String error = String.format("일정 기간 내 %s개까지 구매 가능한 상품입니다.", exempLimitRVO.getExempOrdLmtQty());
                            throw new RestException(HttpStatus.BAD_REQUEST, error);
                        }
                    }
                }
                // E쿠폰인경우 RM관리에서 수량체크한다
                else {
                    // E쿠폰인경우 RM관리에서 수량체크한다
                    RmValidationSVO rmValidationSVO = new RmValidationSVO();
                    rmValidationSVO.setCstId(tempOrderMastSVO.getCstId());
                    rmValidationSVO.setPrdId(emcOrderBasicDetailRVO.getDpPrdId());
                    rmValidationSVO.setOrdQty(emcOrderBasicDetailRVO.getOrdQty().intValue());
                    rmValidationSVO.setOrdAmt(emcOrderBasicDetailRVO.getOrdAmt().floatValue());


                    //mblTelNoList
                    if(!CodeConstants.GFTS_TEMP_ORDER_TYPE_10.equals( tempOrderMastSVO.getGiftishowTempOrderType())) {       //나에게 주문하기 임시 주문 생성
                        List<String> mblTelnoList = new ArrayList<String>();
                        if(tempOrderMastSVO.getGiftiOrder() != null && tempOrderMastSVO.getGiftiOrder().getReceivers().size() > 0) {        //나에게 주문하기시 본인 정보를 넣는다.
                            for(GiftiReceiver receiver : tempOrderMastSVO.getGiftiOrder().getReceivers()) {
                                if(receiver.getPhoneNumber() == null || "".equals(receiver.getPhoneNumber())) {
                                    continue;
                                } else {
                                    mblTelnoList.add(receiver.getPhoneNumber());
                                }
                            }
                            rmValidationSVO.setMblTelnoList(mblTelnoList);
                        }
                    }


                    List<RmValidationRVO> rmList = rmValidationService.getRmValidationResult(rmValidationSVO);
                    if (rmList != null && rmList.size() > 0) {
                        if (!"0000".equals(rmList.get(0).getRsltCd())) {
                            orderLog.info("exempOrderLimitProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "RM관리로 인해 주문이 불가합니다.");
                            String error = rmList.get(0).getRsltMsg();
                            throw new RestException(HttpStatus.BAD_REQUEST, error);
                        }
                    }
                }

                // 사은품 본품 체크
                if (CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getGfYn())) {
                    if (StringUtils.isEmpty(emcOrderBasicDetailRVO.getGfPmtId())) {
                        String error = String.format("prdId : %s , untSeq : %s  사은품은 사은품프로모션ID가 필수 값 입니다.", emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq());
                        orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "사은품은 사은품프로모션ID가 필수 값 입니다.");
                        LOG.info(error);
                        throw new RestException(HttpStatus.BAD_REQUEST, "사은품 프로모션 정보가 없습니다.");
                    }
                    if (StringUtils.isEmpty(emcOrderBasicDetailRVO.getGfBndlSeq())) {
                        orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "사은품은 gfBndlSeq 필수 값 입니다.");
                        String error = String.format("prdId : %s , untSeq : %s  사은품은 gfBndlSeq 필수 값 입니다.", emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq());
                        LOG.info(error);
                        throw new RestException(HttpStatus.BAD_REQUEST, "사은품 연결 정보가 없습니다.");
                    }

                    Boolean isParent = false;

                    for (EmcOrderBasicDetailRVO rvo : emcOrderBasicDetailRVOS) {
                        if (rvo.getSeq().equals(emcOrderBasicDetailRVO.getUpperSeq())) {
                            isParent = true;
                        }
                    }

                    if (!isParent) {
                        orderLog.info("checkProduct custId : {},  cstIfyVal : {}, prdId : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), emcOrderBasicDetailRVO.getDpPrdId(), "본품의 값을 찾을수 없습니다.");
                        String error = String.format("prdId : %s , untSeq : %s  본품의 값을 찾을수 없습니다.", emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getUntSeq());
                        LOG.info(error);
                        throw new RestException(HttpStatus.BAD_REQUEST, "본품 정보가 없습니다.");
                    }
                } else {
                    productMap.put(emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getPrdNm());
                    if ("Y".equals(emcOrderBasicDetailRVO.getSngOrdYn())) {
                        sngOrdProduct = emcOrderBasicDetailRVO;
                    }

                    if ("Y".equals(emcOrderBasicDetailRVO.getDpPrdCompYn())) {
                        dpCompProduct = emcOrderBasicDetailRVO;
                    }
                }

                // E쿠폰 상품상태 조회
                if (CodeConstants.YN_Y.equals(emcOrderBasicDetailRVO.getEcpnPrdYn())) {
                    ProductMasterRVO prdRVO = productMapper.selectProductMaster(emcOrderBasicDetailRVO.getDpPrdId());

                    if (StringUtil.isEmpty(prdRVO) || StringUtil.isEmpty(prdRVO.getDlrPrdId())) {
                        throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 판매 종료된 상품입니다.");
                    }

                    RequestEcouponSVO requestEcouponSVO = new RequestEcouponSVO();
                    requestEcouponSVO.setGoodsId(prdRVO.getDlrPrdId());
                    requestEcouponSVO.setPrdId(emcOrderBasicDetailRVO.getDpPrdId());
                    if (!ecouponService.getCheckProductInfo(requestEcouponSVO)) {
                        throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 판매 종료된 상품입니다.");
                    }

                }
            }

            //단독주문상품 체크
            if (sngOrdProduct != null && productMap.size() > 1) {
                orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "다른상품과 주문할 수 없는 상품입니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, sngOrdProduct.getPrdNm() + "은(는) 다른상품과 주문할 수 없는 상품입니다.");
            }

            // 통합전시상품 체크
            if (dpCompProduct != null && productMap.size() > 1) {
                orderLog.info("checkProduct custId : {},  cstIfyVal : {}, message : {}", tempOrderMastSVO.getCstId(), tempOrderMastSVO.getCstIfyVal(), "다른상품과 주문할 수 없는 상품입니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, dpCompProduct.getPrdNm() + "은(는) 다른상품과 주문할 수 없는 상품입니다.");
            }
        } catch(RestException re) {
            throw re;
        } catch(Exception e ) {
            throw new RestException("일시적인 장애가 발생 하였습니다.");
        }

    }

    @Override
    public OrderLimitProductRVO getOrderLimitProduct(OrderLimitProductSVO ordSvo) throws RestException {
        return tempOrderMapper.getOrderLimitProduct(ordSvo);
    }

    @Override
    public OrderLimitProductRVO getExempOrderLimitProduct(OrderLimitProductSVO ordSvo) throws RestException {
        return tempOrderMapper.getExempOrderLimitProduct(ordSvo);
    }


    /**
     * 임시 주문서 상품 등록을 위해서
     * 상품 가격 조회 및 등록 vo 에 세팅
     *
     * @param emcOrderBasicDetailRVOS
     * @throws RestException
     */
    @Override
    public void getProductPrice(EmcOrderBasicDetailRVO emcOrderBasicDetailRVO) throws RestException {
        //가격정보 조회
        /*if(CodeConstants.PRD_SP_TP_CD_10.equals(emcOrderBasicDetailRVO.getPrdSpTpCd())){
            return;
        }*/
        ProductPriceRVO productPriceRVO = tempOrderMapper.selectOrderPrdPriceInfo(emcOrderBasicDetailRVO);

        // 전시상품ID기준으로 가격조회 (마진률계산)
        ProductPriceRVO dpProductPriceRVO = tempOrderMapper.selectOrderDpPrdPriceInfo(emcOrderBasicDetailRVO);

        //if (!"Y".equals(emcOrderBasicDetailRVO.getGfYn()) && !CodeConstants.PRD_SP_TP_CD_10.equals(emcOrderBasicDetailRVO.getPrdSpTpCd())) {//일반 상품
        //상품 가격정보 조회
        if (productPriceRVO == null || productPriceRVO.getPrdId() == null || dpProductPriceRVO == null || dpProductPriceRVO.getPrdId() == null) {
            LOG.error("상품 가격 정보 데이터 없음.  dpPrdId:{}, prdId: {}", emcOrderBasicDetailRVO.getDpPrdId(), emcOrderBasicDetailRVO.getPrdId());
            throw new RestException(HttpStatus.BAD_REQUEST, "상품 가격 정보 데이터 없음.  dpPrdId:" + emcOrderBasicDetailRVO.getDpPrdId() + ",prdId:" + emcOrderBasicDetailRVO.getPrdId());
        } else {
            emcOrderBasicDetailRVO.setPrdPcSeq(productPriceRVO.getPrdPcSeq());
            emcOrderBasicDetailRVO.setPrsPc(productPriceRVO.getPrsPc()); // 재고조회에서 받은 상품의 매입가격
            emcOrderBasicDetailRVO.setSlVatRt(productPriceRVO.getSlVatRt());       //개당
            emcOrderBasicDetailRVO.setSlVatAmt(productPriceRVO.getSlVatAmt());    //개당
            emcOrderBasicDetailRVO.setSlPc(productPriceRVO.getSlPc());            //개당
            emcOrderBasicDetailRVO.setMktSlPc(productPriceRVO.getMktSlPc());      //개당
            emcOrderBasicDetailRVO.setLmsmDsnAmt(productPriceRVO.getLmsmDsnAmt());
            emcOrderBasicDetailRVO.setDpPrdPrsPc(dpProductPriceRVO.getPrsPc()); // 전시상품의 매입가격
            emcOrderBasicDetailRVO.setPrsCost(productPriceRVO.getPrsCost());

            LOG.debug("## emcOrderBasicDetailRVO : {}", emcOrderBasicDetailRVO.toString());
            LOG.debug("## productPriceRVO : {}", productPriceRVO.toString());

            //TODO 여기서 매출공급금액 계산
            BigDecimal slsSplyAmt = productPriceRVO.getSlPc().subtract(productPriceRVO.getSlVatAmt()).multiply(emcOrderBasicDetailRVO.getOrdQty());
            if (CodeConstants.PRS_CLSF_CD_00.equals(emcOrderBasicDetailRVO.getPrsClsfCd())) {
                LOG.debug("매출공급금액 계산 추가 해야 한다.");
            } else if (CodeConstants.PRS_CLSF_CD_10.equals(emcOrderBasicDetailRVO.getPrsClsfCd())) {
                slsSplyAmt = slsSplyAmt.subtract(productPriceRVO.getPrsCost().multiply(emcOrderBasicDetailRVO.getOrdQty()));
            } else if (CodeConstants.PRS_CLSF_CD_20.equals(emcOrderBasicDetailRVO.getPrsClsfCd())) {
                slsSplyAmt = slsSplyAmt.subtract(emcOrderBasicDetailRVO.getPrsPc().multiply(emcOrderBasicDetailRVO.getOrdQty()));
            }
            emcOrderBasicDetailRVO.setSlsSplyAmt(slsSplyAmt);
            LOG.debug("## slsSplyAmt : {}", slsSplyAmt);
            // 가격할인은 무조건 적용인 항목만 임시 주문서 진입 시 적용.
            // 판매가(가격할인 포함) * 수량
            BigDecimal ordAmt = productPriceRVO.getSlPc().multiply(emcOrderBasicDetailRVO.getOrdQty());
            // 할인 가격은 주문서 진입시 설정-> 변경
//                    prdVo.setPrdDsnAmt(0f);
//                    if (("Y").equals(orderSVO.getArsOrdYn()) && prdPrcVo.getArsDsnAmt() != null
//                            && prdPrcVo.getArsDsnAmt().compareTo(0f) > 0) {
//                        ordAmt = (prdPrcVo.getSlPc() - prdPrcVo.getArsDsnAmt()) * orderSVO.getOrdQty();
//                        prdVo.setPrdDsnAmt(prdPrcVo.getArsDsnAmt());
//                    }
//                    // 시장판매가 대비 할인율
//                    // TODO 판매가 대비 할인율 인지 체크 필요 (상품할인은 판매가에 이미 포함됨)
//                    Float mktSlPcTotal = prdPrcVo.getMktSlPc() * orderSVO.getOrdQty();
//                    Float dsnRt = (mktSlPcTotal - ordAmt) / mktSlPcTotal * 100;
//                    prdVo.setPrdDsnRt(dsnRt);

            emcOrderBasicDetailRVO.setPrdDsnRt(BigDecimal.valueOf(0));          // 할인 가격은 주문서 진입시 설정
            emcOrderBasicDetailRVO.setPrdDsnAmt(BigDecimal.valueOf(0));       // 할인 가격은 주문서 진입시 설정

            emcOrderBasicDetailRVO.setOrdAmt(ordAmt);
        }
        /*} else {
            emcOrderBasicDetailRVO.setPrdPcSeq(productPriceRVO.getPrdPcSeq());
            emcOrderBasicDetailRVO.setPrsPc(BigDecimal.valueOf(0));
            emcOrderBasicDetailRVO.setSlVatRt(BigDecimal.valueOf(0));       //개당
            emcOrderBasicDetailRVO.setSlVatAmt(BigDecimal.valueOf(0));    //개당
            emcOrderBasicDetailRVO.setSlPc(BigDecimal.valueOf(0));            //개당
            emcOrderBasicDetailRVO.setMktSlPc(BigDecimal.valueOf(0));      //개당
            emcOrderBasicDetailRVO.setLmsmDsnAmt(BigDecimal.valueOf(0));
            emcOrderBasicDetailRVO.setIntfInttUseYn("N");
            emcOrderBasicDetailRVO.setIntfInttMmsCunt(0);


            emcOrderBasicDetailRVO.setPrdDsnRt(BigDecimal.valueOf(0));          // 할인 가격은 주문서 진입시 설정
            emcOrderBasicDetailRVO.setPrdDsnAmt(BigDecimal.valueOf(0));       // 할인 가격은 주문서 진입시 설정
            emcOrderBasicDetailRVO.setOrdAmt(BigDecimal.valueOf(0));
        }*/
    }

    @Override
    public OrderSheetRVO getTempOrder(OrderSheetSVO orderSheetSVO) throws RestException {

        OrderSheetRVO rvo = new OrderSheetRVO();
        List<String> dpPrdIdList = new ArrayList<String>();

        // KSHOPSR-3849 주문서 진입 시 주문 가능 시간 갱신
        updateMdfDtmForOrdersheetTimeout(null, orderSheetSVO);

        //2. 상품 조회
        //상품이미지 사이즈 set
        orderSheetSVO.setImgSzClsfCd(CodeConstants.IMG_SZ_CLSF_CD_199);         //TODO 이미지 사이즈 결정되면 사이즈 변경
        List<OrderSheetProductRVO> orderSheetProductLIst = tempOrderMapper.selectTempOrderList(orderSheetSVO);
        
        if (orderSheetProductLIst.isEmpty()) {
            String error = String.format("올바르지 않은 임시 주문 정보 입니다. tepOrdSeq: %s", orderSheetSVO.getTmpOrdSeq());
            LOG.error(error);
            throw new RestException(HttpStatus.BAD_REQUEST, error);
        }

        BigDecimal totalDiscountPrice = new BigDecimal(0);

        //상품추가정보 set
        int productSize = 0;
        int taxProductSize = 0;
        int taxExProductSize = 0;
        String naverPayPssYN = "Y";
        String homeBarWithCodeYn = "N";
        String alphaPnPssYN = "Y";

        // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
        BigDecimal discountPrice = new BigDecimal(0);
        String dpPrdId = "";

        for (OrderSheetProductRVO productRVO : orderSheetProductLIst) {
        	if (("Y").equals(productRVO.getSmsIssYn())) {
        		rvo.setSmsIssYn("Y");
        	} else {
        		rvo.setSmsIssYn("N");
        	}
            if (!("00").equals(productRVO.getSlStsCd())) {
                String error = String.format("판매상태가 아닌 상품이 포함되어 있습니다. prdId: %s  untSeq : %s", productRVO.getPrdId(), productRVO.getUntSeq());
                LOG.error(error);
                throw new RestException(HttpStatus.BAD_REQUEST, error);
            }
            dpPrdIdList.add(productRVO.getDpPrdId());

            if ("Y".equals(orderSheetSVO.getExempYn())) {

                // selectTempOrderList에서 조회한 결과값으로 처리 가능함
//	            EmcOrderBasicDetailRVO emcOrderBasicDetailRVO = new EmcOrderBasicDetailRVO();
//	            
//	            emcOrderBasicDetailRVO.setPrdId(productRVO.getPrdId());
//	            emcOrderBasicDetailRVO.setOrdMdaTpCd(productRVO.getOrdMdaTpCd());
//	            emcOrderBasicDetailRVO.setSlMdaTpCd(productRVO.getSlMdaTpCd());
//	            
//	            ProductPriceRVO productPriceRVO = tempOrderMapper.selectOrderPrdPriceInfo(emcOrderBasicDetailRVO);

                PromotionTargetRVO targetRvo = new PromotionTargetRVO();

                targetRvo.setPrsPc(productRVO.getPrsPc());
                targetRvo.setSlPc(productRVO.getSlPc());
                targetRvo.setDpPrdPrsPc(productRVO.getDpPrdPrsPc()); // 전시상품ID 매입가격

                // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
                if (!productRVO.getDpPrdId().equals(dpPrdId)) {
                    discountPrice = exempSectionDiscount(targetRvo);
                }
                dpPrdId = productRVO.getDpPrdId();

                totalDiscountPrice = totalDiscountPrice.add(discountPrice);
            }

            // 네이버페이 과세상품,면세상품 
            if (!"Y".equals(productRVO.getGfYn())) {
                if ("1".equals(productRVO.getTxtnClsfCd())) {
                    taxProductSize++;
                } else {
                    taxExProductSize++;
                }
                productSize++;
            }

            // 네이버페이 카테고리 분류에 따른 네이버페이 결제 미노출 처리 
            if (("75".equals(productRVO.getPrdLclsId()) && "01".equals(productRVO.getPrdMclsId())) || "90".equals(productRVO.getPrdLclsId())) {
                naverPayPssYN = "N";
            }

            //해외배송상품 포함 여부 셋팅
            if (CodeConstants.YN_Y.equals(productRVO.getOssDrctPrchYn())) {
                rvo.setOssDrctPrchYn(CodeConstants.YN_Y);
            }

            // KSHOPSR-2976 홈빠로 유입한 경우 제3자 동의안내 추가 
            if ("100008".equals(productRVO.getAllCoId()) || "100009".equals(productRVO.getAllCoId()) || "100010".equals(productRVO.getAllCoId())) {
                homeBarWithCodeYn = "Y";
            }

            // 알파포인트 - 결제 불가상품 처리 
            if (("75".equals(productRVO.getPrdLclsId()) && "01".equals(productRVO.getPrdMclsId()))
                    || ("70".equals(productRVO.getPrdLclsId()) && "06".equals(productRVO.getPrdMclsId()) && "01".equals(productRVO.getPrdSclsId()) && "01".equals(productRVO.getPrdDclsId()))) {
                alphaPnPssYN = "N";
            }

        }

        rvo.setExempTotalSlPcAmt(totalDiscountPrice);
        rvo.setHomeBarWithCodeYn(homeBarWithCodeYn);

        LOG.debug("rvo : " + rvo.toString());

        OrderSheetProductRVO orderSheetProductRVO = orderSheetProductLIst.get(0);
        rvo.setOrdMdaTpCd(orderSheetProductRVO.getOrdMdaTpCd());
        rvo.setInstDtm(orderSheetProductRVO.getInstDtm());


        if ("Y".equals(orderSheetProductRVO.getEcpnPrdYn())) {
            rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_E);
        } else if (CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
            rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_C);
        } else {
            rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
        }


        //미리 생성한 주문ID
        rvo.setOrdId(orderSheetProductRVO.getOrdId());
        //결제용 상품이름
        String payPrdNm = orderSheetProductRVO.getPrdNm();
        if (payPrdNm.getBytes().length > 40) {
            payPrdNm = String.format("%s...", payPrdNm.substring(0, 13));
        }

        if (orderSheetProductLIst.size() > 1) {
            payPrdNm = String.format("%s 외 %s", payPrdNm, String.valueOf((orderSheetProductLIst.size() - 1)));
        }
        payPrdNm = OrderUtil.payPrdNmReplace(payPrdNm);

        rvo.setPayPrdNm(payPrdNm);
        rvo.setDlgPrdNm(OrderUtil.payPrdNmReplace(orderSheetProductRVO.getPrdNm()));
        //1. 기본 배송지 세팅
        if (StringUtils.isNotEmpty(orderSheetSVO.getCstId())) {
            CustomerDeliveryAddressSVO customerDeliveryAddressSVO = new CustomerDeliveryAddressSVO();
            customerDeliveryAddressSVO.setCstId(orderSheetSVO.getCstId());
            rvo.setAddress(addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO));

            if (rvo.getAddress() == null) {
                DlvMsgHsrSVO dlvMsgHsrSVO = new DlvMsgHsrSVO();

                dlvMsgHsrSVO.setCstId(orderSheetSVO.getCstId());

                rvo.setAddress(addressService.findPaymentAddressDetail(dlvMsgHsrSVO));

            }

            // 배송지 정보에 특수문자 포함 여부 확인 추가 2021-06-30 by Andrew Kim
            if (null != rvo.getAddress()) {
                boolean addrUseYn = false;

                try {
                    addrUseYn = chkAddrUseYn(rvo.getAddress());
                } catch (IllegalAccessException e) {
                    LOG.warn(e.getMessage(), e);
                }
                CustomerDeliveryAddressDetailRVO address = rvo.getAddress();
                address.setCngNm(MaskRules.maskName(address.getCngNm()));
                address.setCngTelofTelno(MaskRules.maskTelMiddle(address.getCngTelofTelno()));
                address.setCngEchTelno(MaskRules.maskTelLast(address.getCngEchTelno()));
                address.setCngMblTelno(MaskRules.maskTel(address.getCngMblTelno()));
                address.setCngMblTelofTelNo(MaskRules.maskTelMiddle(address.getCngMblTelofTelNo()));
                address.setCngMblEchTelNo(MaskRules.maskTelLast(address.getCngMblEchTelNo()));
                address.setInputDtlAddr(MaskRules.maskAddressDetail(address.getInputDtlAddr()));
                address.setRnmDtlAddr(MaskRules.maskAddressDetail(address.getRnmDtlAddr()));
                address.setLnmDtlAddr(MaskRules.maskAddressDetail(address.getLnmDtlAddr()));
                address.setDlvDtlAddr(MaskRules.maskAddressDetail(address.getDlvDtlAddr()));
                address.setWhlAddr(MaskRules.maskAddressDetail(address.getWhlAddr()));
                address.setCustInfoTelNo(MaskRules.maskTel(address.getCustInfoTelNo()));
                address.setIndvIhrtCuclMark(MaskRules.maskCustomsCode(address.getIndvIhrtCuclMark()));
                
                if (!addrUseYn) {
                    rvo.setAddress(null);
                }
            }

            //KSHOPSR-1702 - 회원이지만 신규회원이라 배송지가 없는 회원일경우 휴대전화번호 셋팅을 위해 
            if (rvo.getAddress() == null) {
                customerDeliveryAddressSVO.setGabegeYn("Y");
                CustomerDeliveryAddressDetailRVO telno = addressService.getMyDeliveryAddInsWithCustInfoTelNo(customerDeliveryAddressSVO);
                // 기본배송지의 전화번호가 없거나 전화번호 이력 테이블에도 전화번호가 없을 경우 nullpointerexception 발생되므로 방어로직 추가 2021-01-18 by Andrew Kim
                if (null != telno) {
                    rvo.setCustInfoTelNo(telno.getCustInfoTelNo());
                } else {
                    // 만약 전화번호 이력테이블도 비어있을 경우 기본배송지이면서 우편번호 999998에 있는 전화번호를 가져와 세팅 2021-01-18 by Andrew Kim
                    Map<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("cstId", orderSheetSVO.getCstId());
                    String tmpTelno = addressService.getTelno(paramMap);

                    if (null != tmpTelno && !"".equals(tmpTelno)) {
                        rvo.setCustInfoTelNo(tmpTelno);
                    }
                }
            } else {
                // KSHOPSR-6148 신규 회원인 경우 기타 배송지가 있어도 전화번호를 가져오지 못하는 경우가 있어 추가 처리 진행 2022-03-04 by Andrew Kim
                // KSHOPSR-13819 기본배송지가 없고 일반배송지가 있는 고객인경우 배송지 수정시 기본배송지로 저장 체크하면 휴대폰번호가 일반배송지의 휴대폰번호로 셋팅되어 전화번호 이력테이블에 insert되는 오류 수정
                //if(!StringUtil.isEmpty(String.valueOf(rvo.getAddress().getCngMblTelno()))) {
                //	rvo.setCustInfoTelNo(rvo.getAddress().getCngMblTelno());
                //} else {
                customerDeliveryAddressSVO.setGabegeYn("Y");
                CustomerDeliveryAddressDetailRVO telno = addressService.getMyDeliveryAddInsWithCustInfoTelNo(customerDeliveryAddressSVO);

                if (null != telno) {
                    rvo.setCustInfoTelNo(telno.getCustInfoTelNo());
                } else {
                    Map<String, Object> paramMap = new HashMap<String, Object>();
                    paramMap.put("cstId", orderSheetSVO.getCstId());
                    String tmpTelno = addressService.getTelno(paramMap);

                    if (null != tmpTelno && !"".equals(tmpTelno)) {
                        rvo.setCustInfoTelNo(tmpTelno);
                    }
                }
                //}
            }
        }

        rvo.setAreaCode(orderMapper.selectCommCode("AREA_CODE"));//일반전화번호 국번
        rvo.setMobilePrefix(orderMapper.selectCommCode("MOBILE_PREFIX"));//핸드폰 전화번호 국번

        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(rvo.getOrderSheetType())) {
            rvo.setDlvMsgCd(orderMapper.selectCommCode("DLV_MSG_TP_CD"));//배송메시지 선택
            rvo.setCardCodeList(orderMapper.selectCardCdInfo());//카드 리스트
            rvo.setBankCodeList(orderMapper.selectBankCdInfo());//은행 리스트

            for (CardCodeVO cardVO : rvo.getCardCodeList()) {
                if (CodeConstants.CARD_CODE_WRBC.equals(cardVO.getCrcCtlId())) {
                    cardVO.setCardCoNm("우리BC(36개월 전용)");
                }
            }

            rvo.setOrderProductList(orderSheetProductHierarchical(orderSheetProductLIst));// 일반 상품의 경우 계층 구조 만들기
            rvo.setProductPaymentPSS(tempOrderMapper.selectProductPssPayment(orderSheetSVO.getTmpOrdSeq()));// 결제 가능 수단 리스트
            rvo.setInicisAlphaPayPssYN(tempOrderMapper.selectInicisAlphaPayPssYN()); // 알파페이 결제 가능한지 조회(이니시스 장애시 대응)

            // KSHOPSR-573 네이버페이 - 면세 상품 이거나 특정 카테고리(쿠폰, 쥬얼리)인경우  네이버페이 미노출 처리  
            // 네이버페이는 CtlAll로 안보고 CtlNaverPay로만 보기 때문에 전체결제수단인경우 CtlNaverPay를 Y로 처리 
            // 네이버페이 노출 여부 코드값 조회 
            List<CommCodeVO> configCodeList = orderMapper.selectConfigCode("NAVER_PAY_SHOW_YN");
            if (configCodeList != null && configCodeList.size() > 0) {
                naverPayPssYN = configCodeList.get(0).getCode().equals(CodeConstants.YN_Y) ? naverPayPssYN : CodeConstants.YN_N;
            }
            if ("Y".equals(rvo.getProductPaymentPSS().getCtlAll())) {
                rvo.getProductPaymentPSS().setCtlNaverpay("Y");
            }

            if (productSize != taxProductSize || "N".equals(naverPayPssYN)) {
                rvo.getProductPaymentPSS().setCtlNaverpay("N");
            }

            // 앱카드 결제 노출여부 (티비허브 장애 대응 앱카드결제 노출여부)
            Map<String, Object> paramAppCard = new HashMap<String, Object>();
            paramAppCard.put("clsCdId", CodeConstants.DP_CTL_CLS_CD_BASE);
            paramAppCard.put("cdGrpId", CodeConstants.DP_CTL_GRP_BASE_PAY);
//            paramAppCard.put("cdVal", CodeConstants.DP_CTL_CD_VAL_APP_CARD_SHOW_YN);
            paramAppCard.put("infoStsCds", Arrays.asList(CodeConstants.YN_Y));

            String appCardShowYn = "Y";
            String quickAccountTransferYn = "Y";
            List<DspCommCodeVO> commCode = boCodeDbMapper.selectDspCommInfoList(paramAppCard);
            if(commCode != null && commCode.size() > 0) {
                for (DspCommCodeVO dspCommCodeVO : commCode) {

                    //앱카드 노출 정책
                    if(CodeConstants.DP_CTL_CD_VAL_APP_CARD_SHOW_YN.equals(dspCommCodeVO.getCdVal())) {
                        appCardShowYn = dspCommCodeVO.getBscInfo1Val();
                    }

                    //토스 퀵 계좌이체 노출 정책
                    if(CodeConstants.DP_CTL_CD_VAL_TOSS_QUICK_SHOW_YN.equals(dspCommCodeVO.getCdVal())) {
                        quickAccountTransferYn = dspCommCodeVO.getBscInfo1Val();
                    }
                }
            }
            rvo.setTvhubAppCardPayPssYN(appCardShowYn);
            rvo.getProductPaymentPSS().setCtlQuickBank(quickAccountTransferYn);

            // 앱카드 결제 노출여부 (티비허브 장애 대응 앱카드결제 노출여부)
//            List<CommCodeVO> configAppCardCodeList = orderMapper.selectConfigCode("APPCARD_SHOW_YN");
//            if (configAppCardCodeList != null && configAppCardCodeList.size() > 0) {
//                rvo.setTvhubAppCardPayPssYN(configAppCardCodeList.get(0).getCode());
//            }

            // 핏콜인경우 포인트, 알파포인트, 앱카드결제만 노출되도록 수정 
            if (CodeConstants.YN_Y.equals(orderSheetSVO.getFitCollYn())) {
                ProductPaymentPSSRVO fitCollPssRvo = new ProductPaymentPSSRVO();
                fitCollPssRvo.setCtlAll(CodeConstants.YN_N);

                if (CodeConstants.YN_Y.equals(rvo.getProductPaymentPSS().getCtlAll())) {
                    fitCollPssRvo.setCtlPointmoney(CodeConstants.YN_Y);
                    fitCollPssRvo.setCtlAlphaPoint(CodeConstants.YN_Y);
                    fitCollPssRvo.setCtlAppCard(CodeConstants.YN_Y);
                } else {
                    if (CodeConstants.YN_Y.equals(rvo.getProductPaymentPSS().getCtlPointmoney())) {
                        fitCollPssRvo.setCtlPointmoney(CodeConstants.YN_Y);
                    }

                    if (CodeConstants.YN_Y.equals(rvo.getProductPaymentPSS().getCtlAlphaPoint())) {
                        fitCollPssRvo.setCtlAlphaPoint(CodeConstants.YN_Y);
                    }

                    if (CodeConstants.YN_Y.equals(rvo.getProductPaymentPSS().getCtlAppCard())) {
                        fitCollPssRvo.setCtlAppCard(CodeConstants.YN_Y);
                    }
                }

                rvo.setProductPaymentPSS(fitCollPssRvo);
            }


            // 알파포인트 결제불가상품 
            rvo.getProductPaymentPSS().setAlphaPointPssYN(alphaPnPssYN);

            List<String> pssList = getProductPaymentPSSList(rvo.getProductPaymentPSS());
            int pssListCnt = pssList.size();

            if ("Y".equals(rvo.getProductPaymentPSS().getCtlPointmoney())) {
                pssListCnt--;
            }

            if ("Y".equals(rvo.getProductPaymentPSS().getCtlAlphaPoint())) {
                pssListCnt--;
            }

            rvo.setProductPaymentPSSCnt(pssListCnt);

            if (pssList.size() > 0) {
                // 알파페이 오픈전 고객이 저장한 결제수단 조회 안되도록 처리(주문서페이지에서 알파페이/다른결제수단 모두 노출해주기위해)
                rvo.setCstPayMns(tempOrderMapper.selectCustomerPayMns(orderSheetSVO.getCstId(), pssList, alphaPayOpenDate));    //고객의 저장한 결제수단.
            }

            rvo.setVbankExpDate(getVbankExpDate()); // 무통장입금 마감일.

            // 새벽배송 상품인지 확인 
            String oasisPrdYn = CodeConstants.YN_N;

            if (StringUtils.isNotBlank(orderSheetSVO.getCstId())) {
                // 사용가능한 쿠폰 세팅.
                //getTempOrderCouponList(orderSheetSVO, rvo);
                /**
                 * KSHOPSR-5808 쿠폰조회 쿼리 성능 개선 수정
                 * getTempOrderMyCouponList 상품별로 적용가능한 상품조회로 인하여 getRemoveCouponList 제거.
                 */
                //rvo.setMyCouponList(tempOrderMapper.getTempOrderCouponList(orderSheetSVO));
                List<OrderCouponRVO> myCouponList = new ArrayList<OrderCouponRVO>();
                List<String> param = new ArrayList<String>();

                for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                    if (!param.contains(prd.getDpPrdId())) {
                        param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));    //상품코드 중복 제거를 위한 용도
                        TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
                        myCoponSVO.setCstId(orderSheetSVO.getCstId());
                        myCoponSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
                        myCoponSVO.setPrdId(StringUtil.defaultString(prd.getDpPrdId(), ""));
                        myCoponSVO.setPrdClsId(StringUtil.defaultString(prd.getPrdClsId(), ""));
                        myCoponSVO.setCtgrCdId(StringUtil.defaultString(prd.getCtgrCdId(), ""));
                        myCoponSVO.setBrndId(StringUtil.defaultString(prd.getBrndId(), ""));
                        myCoponSVO.setDlrId(StringUtil.defaultString(prd.getDlrId(), ""));
                        myCoponSVO.setMdId(StringUtil.defaultString(prd.getMdId(), ""));
                        myCoponSVO.setPkprdId(StringUtil.defaultString(prd.getPkprdId(), ""));

                        List<OrderCouponRVO> couponList = tempOrderMapper.getTempOrderMyCouponList(myCoponSVO);
                        if (couponList != null && couponList.size() > 0 && "N".equals(prd.getPrdCpnUseImpssYn())) {
                            myCouponList.addAll(couponList);
                        }

                    }
                }
                rvo.setMyCouponList(myCouponList);

                for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                    List<OrderCouponRVO> cList = new ArrayList<OrderCouponRVO>();
                    List<OrderCouponRVO> cDupList = new ArrayList<OrderCouponRVO>();
                    List<OrderCouponRVO> cDeliveryList = new ArrayList<OrderCouponRVO>();

                    for (OrderCouponRVO cvo : rvo.getMyCouponList()) {
                        if (prd.getDpPrdId().equals(cvo.getCpnUseTrtId())) {
                            if (CodeConstants.CPN_TP_CD_10.equals(cvo.getCpnTpCd())) {
                                cList.add(cvo);
                            } else if (CodeConstants.CPN_TP_CD_20.equals(cvo.getCpnTpCd())) {
                                cDupList.add(cvo);
                            } else if (CodeConstants.CPN_TP_CD_30.equals(cvo.getCpnTpCd())) {
                                cDeliveryList.add(cvo);
                            }
                        }
                    }

                    prd.setPromoCouponList(cList);
                    prd.setPromoDupCouponList(cDupList);
                    prd.setPromoDlvFeeCouponList(cDeliveryList);
                }

                /**
                 * KSHOPSR-2690 쿠폰 적용 제외 처리 변경 -제외 상품, 제외 카테고리 등 제외 처리가 되지 않음
                 * myCouponList가 존재 하면 주문한 상품의 상품코드, 카테고리등을 가지고 적용 예외 정보를 가지고 온다.
                 */
//                if (rvo.getMyCouponList() != null) {
//                    List<String> param = new ArrayList<String>();
//                    for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {    //쿠폰 적용 또는 제외 대상 테이블(MKT_CPN_USE_PSS_TRT_D)의 비교값은 CPN_USE_TRT_ID필드 하나이기 때문에 수직으로 통합
//                        if (!param.contains(prd.getDpPrdId())) {
//                            param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));    //EVENT_TRT_CLSF_CD_10 - 상품 코드
//                            param.add(StringUtil.defaultString(prd.getPrdClsId(), "")); //EVENT_TRT_CLSF_CD_20 - 상품 별
//                            param.add(StringUtil.defaultString(prd.getCtgrCdId(), "")); //EVENT_TRT_CLSF_CD_30 - 카테고리
//                            param.add(StringUtil.defaultString(prd.getBrndId(), ""));   //EVENT_TRT_CLSF_CD_40 - 브렌드
//                            param.add(StringUtil.defaultString(prd.getDlrId(), ""));    //EVENT_TRT_CLSF_CD_50 - 판매자
//                            param.add(StringUtil.defaultString(prd.getMdId(), ""));     //EVENT_TRT_CLSF_CD_60 - md
//                            param.add(StringUtil.defaultString(prd.getPkprdId(), ""));  //EVENT_TRT_CLSF_CD_80 - 팩상품
//                        }
//                    }
//                    rvo.setRmvCouponList(tempOrderMapper.getRemoveCouponList(orderSheetSVO.getCstId(), param));
//                    LOG.info("RmvCoupon list : {}", rvo.getRmvCouponList());
//                }

                // 사용가능한 적립금 조회.
                rvo.setUsePssPnAmt(getUsePssPnAmt(orderSheetSVO));

                // 사용 가능한 알파포인트 조회 
                rvo.setUsePssAlphaPnAmt(getUsePssAlphaPnAmt(orderSheetSVO));

                // 결제수단 알파페이(계좌) 인경우 알파페이 현금영수증 등록된 정보로 조회
                rvo.setAlphaPayCashReceiptInfo(tempOrderMapper.selectAlphaPayCashReceipt(orderSheetSVO.getCstId()));

                // 새벽배송 상품 조회 
                CommCodeVO ccvo = new CommCodeVO();
                ccvo.setCodeGrpId("OASIS_EMDLV_PRD");
                List<CommCodeVO> oasisPrdList = orderMapper.selectBOCodeInfo(ccvo);
                if (oasisPrdList != null && oasisPrdList.size() > 0) {
                    for (CommCodeVO oasisPrd : oasisPrdList) {
                        for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                            if (oasisPrd.getCode().equals(prd.getDpPrdId())) {
                                oasisPrdYn = CodeConstants.YN_Y;
                                break;
                            }
                        }
                    }
                }

            } else {
                rvo.setCouponCnt(0);
                rvo.setUsePssPnAmt(BigDecimal.valueOf(0));
                rvo.setUsePssAlphaPnAmt(BigDecimal.valueOf(0));
            }
            // 새벽배송 여부
            rvo.setOasisPrdYn(oasisPrdYn);

        } else if (CommonConstants.ORDER_SHEET_TYPE_E.equals(rvo.getOrderSheetType())) {
            rvo.setCardCodeList(orderMapper.selectCardCdInfo());//카드 리스트
            rvo.setBankCodeList(orderMapper.selectBankCdInfo());//은행 리스트

            rvo.setProductPaymentPSS(tempOrderMapper.selectProductPssPayment(orderSheetSVO.getTmpOrdSeq()));// 결제 가능 수단 리스트

            // KSHOPSR-573 E쿠폰은 네이버페이 결제수단 제외 
            rvo.getProductPaymentPSS().setCtlNaverpay("N");

            // 알파포인트 결제불가상품 
            rvo.getProductPaymentPSS().setAlphaPointPssYN(alphaPnPssYN);

            // 앱카드 결제 노출여부 (티비허브 장애 대응 앱카드결제 노출여부)
            Map<String, Object> paramAppCard = new HashMap<String, Object>();
            paramAppCard.put("clsCdId", CodeConstants.DP_CTL_CLS_CD_BASE);
            paramAppCard.put("cdGrpId", CodeConstants.DP_CTL_GRP_BASE_PAY);
//            paramAppCard.put("cdVal", CodeConstants.DP_CTL_CD_VAL_APP_CARD_SHOW_YN);
            paramAppCard.put("infoStsCds", Arrays.asList(CodeConstants.YN_Y));

            String appCardShowYn = "Y";
            String quickAccountTransferYn = "N"; //기프티쇼 상품 퀵 계좌이체 사용 불가
            List<DspCommCodeVO> commCode = boCodeDbMapper.selectDspCommInfoList(paramAppCard);
            if(commCode != null && commCode.size() > 0) {
                for (DspCommCodeVO dspCommCodeVO : commCode) {

                    //앱카드 노출 정책
                    if(CodeConstants.DP_CTL_CD_VAL_APP_CARD_SHOW_YN.equals(dspCommCodeVO.getCdVal())) {
                        appCardShowYn = dspCommCodeVO.getBscInfo1Val();
                    }

                }
            }
            rvo.setTvhubAppCardPayPssYN(appCardShowYn);
            rvo.getProductPaymentPSS().setCtlQuickBank(quickAccountTransferYn);

            List<String> pssList = getProductPaymentPSSList(rvo.getProductPaymentPSS());
            int pssListCnt = pssList.size();

            if ("Y".equals(rvo.getProductPaymentPSS().getCtlPointmoney())) {
                pssListCnt--;
            }

            if ("Y".equals(rvo.getProductPaymentPSS().getCtlAlphaPoint())) {
                pssListCnt--;
            }

            rvo.setProductPaymentPSSCnt(pssListCnt);

            if (pssList.size() > 0) {
                rvo.setCstPayMns(tempOrderMapper.selectCustomerPayMns(orderSheetSVO.getCstId(), pssList, null));    //고객의 저장한 결제수단.
            }

            rvo.setOrderProductList(orderSheetProductLIst);
            
            //b2c e 쿠폰 주문 쿠폰 사용하게 변경
            if (StringUtils.isNotBlank(orderSheetSVO.getCstId())) {
                // 사용가능한 쿠폰 세팅.
                //getTempOrderCouponList(orderSheetSVO, rvo);
                List<OrderCouponRVO> myCouponList = new ArrayList<OrderCouponRVO>();
                List<String> param = new ArrayList<String>();

                for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                    if (!param.contains(prd.getDpPrdId())) {
                        param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));    //상품코드 중복 제거를 위한 용도
                        TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
                        myCoponSVO.setCstId(orderSheetSVO.getCstId());
                        myCoponSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
                        myCoponSVO.setPrdId(StringUtil.defaultString(prd.getDpPrdId(), ""));
                        myCoponSVO.setPrdClsId(StringUtil.defaultString(prd.getPrdClsId(), ""));
                        myCoponSVO.setCtgrCdId(StringUtil.defaultString(prd.getCtgrCdId(), ""));
                        myCoponSVO.setBrndId(StringUtil.defaultString(prd.getBrndId(), ""));
                        myCoponSVO.setDlrId(StringUtil.defaultString(prd.getDlrId(), ""));
                        myCoponSVO.setMdId(StringUtil.defaultString(prd.getMdId(), ""));
                        myCoponSVO.setPkprdId(StringUtil.defaultString(prd.getPkprdId(), ""));

                        List<OrderCouponRVO> couponList = tempOrderMapper.getTempOrderMyCouponList(myCoponSVO);
                        if (couponList != null && couponList.size() > 0 && "N".equals(prd.getPrdCpnUseImpssYn())) {
                            myCouponList.addAll(couponList);
                        }

                    }
                }
                rvo.setMyCouponList(myCouponList);

                for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                    List<OrderCouponRVO> cList = new ArrayList<OrderCouponRVO>();
                    List<OrderCouponRVO> cDupList = new ArrayList<OrderCouponRVO>();
                    List<OrderCouponRVO> cDeliveryList = new ArrayList<OrderCouponRVO>();

                    for (OrderCouponRVO cvo : rvo.getMyCouponList()) {
                        if (prd.getDpPrdId().equals(cvo.getCpnUseTrtId())) {
                            if (CodeConstants.CPN_TP_CD_10.equals(cvo.getCpnTpCd())) {
                                cList.add(cvo);
                            } else if (CodeConstants.CPN_TP_CD_20.equals(cvo.getCpnTpCd())) {
                                cDupList.add(cvo);
                            } else if (CodeConstants.CPN_TP_CD_30.equals(cvo.getCpnTpCd())) {
                                cDeliveryList.add(cvo);
                            }
                        }
                    }

                    prd.setPromoCouponList(cList);
                    prd.setPromoDupCouponList(cDupList);
                    prd.setPromoDlvFeeCouponList(cDeliveryList);
                }
                // 사용가능한 적립금 조회.
                rvo.setUsePssPnAmt(getUsePssPnAmt(orderSheetSVO));

            }else {
                rvo.setCouponCnt(0);
                rvo.setUsePssPnAmt(BigDecimal.valueOf(0));
            }

            /* b2c 쿠폰 사용 가능 - 적립금 사용가능
            rvo.setCouponCnt(0);
            rvo.setUsePssPnAmt(BigDecimal.valueOf(0));
            */
            // 사용 가능한 알파포인트 조회 
            rvo.setUsePssAlphaPnAmt(getUsePssAlphaPnAmt(orderSheetSVO));

        } else {
            // 무형상품일때 대표협력사가 있으면 대표협력사 이름을 가져온다.
            // KSHOPSR-13397 무형상품 제3자 정보제공동의 대상 복수 협력사 노출
            for (OrderSheetProductRVO productRVO : orderSheetProductLIst) {
                TempOrderInfoPrvsAgreeVO n3pPrvsRVO = tempOrderMapper.selectConsultingInfoPrvsAgree(productRVO.getPrdId());

                if (n3pPrvsRVO != null) {
                    // 제공받는자(협력사 이름)
                    if (StringUtil.isEmpty(n3pPrvsRVO.getInfoPrvsDlrVal())) {
                        // 제공받는자 조회 (대표협력사, 공급협력사)
                        if (productRVO != null && StringUtil.isNotEmpty(productRVO.getDlrId())) {
                            StringBuffer infoPrvsDlrVal = new StringBuffer();

                            // 대표협력사
                            if (StringUtil.isNotEmpty(productRVO.getDlgDlrId()) && !productRVO.getDlrId().equals(productRVO.getDlgDlrId())) {
                                infoPrvsDlrVal.append(tempOrderMapper.selectEntpName(productRVO.getDlgDlrId()));
                            }

                            if (infoPrvsDlrVal.length() > 0) {
                                infoPrvsDlrVal.append(",");
                            }

                            // 공급협력사
                            infoPrvsDlrVal.append(tempOrderMapper.selectEntpName(productRVO.getDlrId()));
                            n3pPrvsRVO.setInfoPrvsDlrVal(infoPrvsDlrVal.toString());
                        }
                    }

                    rvo.setConsultingN3pInfoPrvs(n3pPrvsRVO);
                } else {
                    TempOrderInfoPrvsAgreeVO n3pPrvsSVO = new TempOrderInfoPrvsAgreeVO();

                    // 제공정보, 보유 및 이용기간 조회
                    if (StringUtil.isNotEmpty(productRVO.getN3pInfoPrvsClsfCd())) {
                        CommCodeVO codeVO = new CommCodeVO();
                        codeVO.setCodeGrpId("N3P_INFO_PRVS_CLSF_TXT");
                        codeVO.setCode(productRVO.getN3pInfoPrvsClsfCd());

                        List<CommCodeVO> boCodeList = boCodeDbMapper.getBOCodeInfo(codeVO);
                        if (boCodeList != null && boCodeList.size() > 0) {
                            n3pPrvsSVO.setInfoUseDurVal(boCodeList.get(0).getUsrDfnt3Val());
                            n3pPrvsSVO.setInfoPrvsVal(boCodeList.get(0).getUsrDfnt2Val());
                        }
                    }

                    // 제공받는자(대표협력사, 공급협력사)
                    if (productRVO != null && StringUtil.isNotEmpty(productRVO.getDlrId())) {
                        StringBuffer infoPrvsDlrVal = new StringBuffer();

                        // 대표협력사
                        if (StringUtil.isNotEmpty(productRVO.getDlgDlrId()) && !productRVO.getDlrId().equals(productRVO.getDlgDlrId())) {
                            infoPrvsDlrVal.append(tempOrderMapper.selectEntpName(productRVO.getDlgDlrId()));
                        }

                        if (infoPrvsDlrVal.length() > 0) {
                            infoPrvsDlrVal.append(",");
                        }

                        // 공급협력사
                        infoPrvsDlrVal.append(tempOrderMapper.selectEntpName(productRVO.getDlrId()));
                        n3pPrvsSVO.setInfoPrvsDlrVal(infoPrvsDlrVal.toString());
                    }

                    rvo.setConsultingN3pInfoPrvs(n3pPrvsSVO);
                }

            }
            rvo.setOrderProductList(orderSheetProductLIst);
        }


        if (StringUtils.isNotBlank(orderSheetSVO.getCstId())) {
            //적립금 최대 사용 비율 조회
            if (CodeConstants.YN_N.equals(StringUtils.defaultIfEmpty(orderSheetSVO.getExempYn(), "N"))) {
                rvo.setSaveamtUseRate(Integer.parseInt(StringUtils.defaultIfEmpty(tempOrderMapper.selectSaveamtUseRate(), "0")));
            } else {
                rvo.setSaveamtUseRate(100);
            }
        }

        LOG.debug("## YPSTYLE : {}", dpPrdIdList.size());
        //제3자 정보제공동의
        rvo.setInfoPrvsAgreeList(tempOrderMapper.selectInfoPrvsAgree(dpPrdIdList));

        OrderPayMnsSVO orderPayMnsSVO = new OrderPayMnsSVO();

        orderPayMnsSVO.setCstId(orderSheetSVO.getCstId());

        List<OrderPayMnsRVO> orderPayMnsList = tempOrderMapper.getOrdPayMnsList(orderPayMnsSVO);

        for (OrderPayMnsRVO orderPayMnsRVO : orderPayMnsList) {
            if (orderPayMnsRVO != null) {
                rvo.setPayStsCd(orderPayMnsRVO.getPayStsCd());
                rvo.setPayMnsId(orderPayMnsRVO.getPayMnsId());
                rvo.setPayMnsIdNm(orderPayMnsRVO.getPayMnsIdNm());
                rvo.setInttMms(orderPayMnsRVO.getInttMms());
                rvo.setPayMnsCtlId(orderPayMnsRVO.getPayMnsCtlId());
            }
        }

        // 선뭃하기 주문 여부 확인 추가 (선물하기 주문인 경우 배송비 계산 차단 목적) 2021-07-07 by Andrew Kim
        /**
         int giftYn = 0;
         Map<String, Object> paramMap = new HashMap<String, Object>();
         paramMap.put("tmpOrdSeq", orderSheetSVO.getTmpOrdSeq());
         paramMap.put("ordId", rvo.getOrdId());

         try {
         giftYn = tempOrderMapper.selectTempPresentOrderYn(paramMap);

         if(0 < giftYn) {
         rvo.setGiftYn("Y");
         } else {
         rvo.setGiftYn("N");
         }
         } catch(Exception e) {
         }
         **/
        if (null != orderSheetSVO && null != orderSheetSVO.getOrderType() && !"".equals(orderSheetSVO.getOrderType())) {
            if (orderSheetSVO.getOrderType().equals("PRESENTORDER")) {
                rvo.setGiftYn("Y");
            } else {
                rvo.setGiftYn("N");
            }
        } else {
            rvo.setGiftYn("N");
        }

        // KSHOPSR-10546 페이코 결제수단 선택 시 하단 안내영역 노출 개선
        PromotionSystemConfigDateRVO paycoPromo = orderMapper.selectDateSystemConfig("PAYCO_PROMOTION_INFO");

        if (paycoPromo != null) {
            rvo.setPaycoPromoYN(CodeConstants.YN_Y);

            StringBuffer displayDateTxt = getCardPromotionInfo(paycoPromo);

            if (displayDateTxt != null) {
                rvo.setDisplayDateTxt(displayDateTxt.toString());
            }
        }

        // KSHOPSR-10662 KB카드/KBPAY 프로모션 안내 문구 노출
        CommCodeVO kbCodeVO = new CommCodeVO();
        kbCodeVO.setCodeGrpId("EMC_PROMOTION_INFO");

        if (CodeConstants.ORD_MDA_CD_WEB.equals(orderSheetSVO.getOrdMdaTpCd())) {
            kbCodeVO.setCode("EC_KBCARD");
            List<CommCodeVO> ecKbCardRVO = boCodeDbMapper.getBOCodeInfo(kbCodeVO);

            if (ecKbCardRVO != null && ecKbCardRVO.size() > 0) {
                rvo.setKbCardPromoInfoTitle(ecKbCardRVO.get(0).getUsrDfnt1Val());
                rvo.setKbCardPromoInfoTxt(StringUtil.unEscapeString(ecKbCardRVO.get(0).getCodeDc()));
            }

            kbCodeVO.setCode("EC_KBPAY");
            List<CommCodeVO> ecKbPayRVO = boCodeDbMapper.getBOCodeInfo(kbCodeVO);

            if (ecKbPayRVO != null && ecKbPayRVO.size() > 0) {
                rvo.setKbPayPromoInfoTitle(ecKbPayRVO.get(0).getUsrDfnt1Val());
                rvo.setKbPayPromoInfoTxt(StringUtil.unEscapeString(ecKbPayRVO.get(0).getCodeDc()));
            }

        } else {
            kbCodeVO.setCode("MC_KBCARD");
            List<CommCodeVO> mcKbCardRVO = boCodeDbMapper.getBOCodeInfo(kbCodeVO);

            if (mcKbCardRVO != null && mcKbCardRVO.size() > 0) {
                rvo.setKbCardPromoInfoTitle(mcKbCardRVO.get(0).getUsrDfnt1Val());
                rvo.setKbCardPromoInfoTxt(StringUtil.unEscapeString(mcKbCardRVO.get(0).getCodeDc()));
            }

            kbCodeVO.setCode("MC_KBPAY");
            List<CommCodeVO> mcKbPayRVO = boCodeDbMapper.getBOCodeInfo(kbCodeVO);

            if (mcKbPayRVO != null && mcKbPayRVO.size() > 0) {
                rvo.setKbPayPromoInfoTitle(mcKbPayRVO.get(0).getUsrDfnt1Val());
                rvo.setKbPayPromoInfoTxt(StringUtil.unEscapeString(mcKbPayRVO.get(0).getCodeDc()));
            }
        }

        List<OrderPayMnsBenefitRVO> benefitList =  tempOrderMapper.selectOrderPayMnsBenefitList();

        //퀵 계좌이체 혜택 추가



        //결제수단 전시관리 -> 두번째구좌
        rvo.setOrderPayMnsBenefitList(tempOrderMapper.selectOrderPayMnsBenefitList());

        return rvo;
    }

    private String getVbankExpDate() {
        int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(), "0"));
        return DateUtil.format(DateUtil.addDate(new Date(), VbankExpDate), "yyyy.MM.dd");
    }

    @Override
    public OrderSheetRVO findOrderSheetAmt(OrderSheetSVO orderSheetSVO) throws RestException {

        OrderSheetRVO rvo = new OrderSheetRVO();
        //2. 상품 조회
        List<OrderSheetProductRVO> orderSheetProductLIst = tempOrderMapper.selectTempOrderList(orderSheetSVO);

        if (orderSheetProductLIst != null && orderSheetProductLIst.size() > 0) {//주문서 진입시간 체크에 사용하기 위해서
            OrderSheetProductRVO orderSheetProductRVO = orderSheetProductLIst.get(0);

            rvo.setInstDtm(orderSheetProductRVO.getInstDtm());

            if ("Y".equals(orderSheetProductRVO.getEcpnPrdYn())) {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_E);
            } else if (CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_C);
            } else {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
            }
        }

        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(rvo.getOrderSheetType())) {
            rvo.setOrderProductList(orderSheetProductHierarchical(orderSheetProductLIst));// 일반 상품의 경우 계층 구조 만들기
            rvo.setUsePssPnAmt(getUsePssPnAmt(orderSheetSVO));

        } else if (CommonConstants.ORDER_SHEET_TYPE_E.equals(rvo.getOrderSheetType())) {
            rvo.setOrderProductList(orderSheetProductLIst);
            rvo.setUsePssPnAmt(getUsePssPnAmt(orderSheetSVO));
        } else {
            rvo.setOrderProductList(orderSheetProductLIst);
        }

        if (StringUtils.isNotBlank(orderSheetSVO.getCstId())) {
            //적립금 최대 사용 비율 조회
            if (CodeConstants.YN_N.equals(StringUtils.defaultIfEmpty(orderSheetSVO.getExempYn(), "N"))) {
                rvo.setSaveamtUseRate(Integer.parseInt(StringUtils.defaultIfEmpty(tempOrderMapper.selectSaveamtUseRate(), "0")));
            } else {
                rvo.setSaveamtUseRate(100);
            }
        }

        //상품별 쿠폰 적용금액 리스트. 주문서 금액 재계산시 사용.
        if (orderSheetSVO.getTotalCouponAmt() != null && !BigDecimal.ZERO.equals(orderSheetSVO.getTotalCouponAmt())) {
            rvo.setCpnAmtPrdList(tempOrderMapper.selecCouponAmtPrdList(orderSheetSVO.getTmpOrdSeq()));
        }

        //임시주문서 체류 시간, 재고 수량 체크 연장을 위한시간 업데이트
        updateMdfDtmForOrdersheetTimeout(orderSheetProductLIst, orderSheetSVO);

        //2020.05.11 정률 계산시 쿠폰 할인 금액이 변경되지 않아 주문서 금액 계산시 쿠폰 리스트를 새로 조회(일시불 할인으로 인한 할인금액이 변경됨) 
        if (StringUtils.isNotBlank(orderSheetSVO.getCstId())) {
            // 사용가능한 쿠폰 세팅.
            /**
             * KSHOPSR-5808 쿠폰조회 쿼리 성능 개선 수정
             * getTempOrderMyCouponList 상품별로 적용가능한 상품조회로 인하여 getRemoveCouponList 제거.
             */
            //rvo.setMyCouponList(tempOrderMapper.getTempOrderCouponList(orderSheetSVO));
            List<OrderCouponRVO> myCouponList = new ArrayList<OrderCouponRVO>();
            List<String> param = new ArrayList<String>();
            for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                if (!param.contains(prd.getDpPrdId())) {
                    param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));    //상품코드 중복 제거를 위한 용도
                    TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
                    myCoponSVO.setCstId(orderSheetSVO.getCstId());
                    myCoponSVO.setOrdMdaTpCd(orderSheetSVO.getOrdMdaTpCd());
                    myCoponSVO.setPrdId(StringUtil.defaultString(prd.getDpPrdId(), ""));
                    myCoponSVO.setPrdClsId(StringUtil.defaultString(prd.getPrdClsId(), ""));
                    myCoponSVO.setCtgrCdId(StringUtil.defaultString(prd.getCtgrCdId(), ""));
                    myCoponSVO.setBrndId(StringUtil.defaultString(prd.getBrndId(), ""));
                    myCoponSVO.setDlrId(StringUtil.defaultString(prd.getDlrId(), ""));
                    myCoponSVO.setMdId(StringUtil.defaultString(prd.getMdId(), ""));
                    myCoponSVO.setPkprdId(StringUtil.defaultString(prd.getPkprdId(), ""));

                    List<OrderCouponRVO> couponList = tempOrderMapper.getTempOrderMyCouponList(myCoponSVO);
                    if (couponList != null && couponList.size() > 0 && "N".equals(prd.getPrdCpnUseImpssYn())) {
                        myCouponList.addAll(couponList);
                    }
                }
            }
            rvo.setMyCouponList(myCouponList);

            for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                List<OrderCouponRVO> cList = new ArrayList<OrderCouponRVO>();
                List<OrderCouponRVO> cDupList = new ArrayList<OrderCouponRVO>();
                List<OrderCouponRVO> cDeliveryList = new ArrayList<OrderCouponRVO>();

                for (OrderCouponRVO cvo : rvo.getMyCouponList()) {
                    if (prd.getDpPrdId().equals(cvo.getCpnUseTrtId())) {
                        if (CodeConstants.CPN_TP_CD_10.equals(cvo.getCpnTpCd())) {
                            cList.add(cvo);
                        } else if (CodeConstants.CPN_TP_CD_20.equals(cvo.getCpnTpCd())) {
                            cDupList.add(cvo);
                        } else if (CodeConstants.CPN_TP_CD_30.equals(cvo.getCpnTpCd())) {
                            cDeliveryList.add(cvo);
                        }
                    }
                }

                prd.setPromoCouponList(cList);
                prd.setPromoDupCouponList(cDupList);
                prd.setPromoDlvFeeCouponList(cDeliveryList);
            }


//            if (rvo.getMyCouponList() != null) {
//                List<String> param = new ArrayList<String>();
//                for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
//                    if (!param.contains(prd.getDpPrdId())) {
//                        param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));
//                        param.add(StringUtil.defaultString(prd.getPrdClsId(), ""));
//                        param.add(StringUtil.defaultString(prd.getCtgrCdId(), ""));
//                        param.add(StringUtil.defaultString(prd.getBrndId(), ""));
//                        param.add(StringUtil.defaultString(prd.getDlrId(), ""));
//                        param.add(StringUtil.defaultString(prd.getMdId(), ""));
//                        param.add(StringUtil.defaultString(prd.getPkprdId(), ""));
//                    }
//                }
//                LOG.info("1 param >>>>> {}", param);
//                rvo.setRmvCouponList(tempOrderMapper.getRemoveCouponList(orderSheetSVO.getCstId(), param));
//              List<OrderCouponRVO> remvCpnList = tempOrderMapper.getRemoveCouponList(orderSheetSVO.getCstId(), param);
//              if (remvCpnList != null) {
//                  for (OrderCouponRVO myCpn : rvo.getMyCouponList()) {
//                      for (OrderCouponRVO revCpn : remvCpnList) {
//                          if (revCpn.getCpnId().equals(myCpn.getCpnId())) {
//                              rvo.getMyCouponList().remove(myCpn);
//                          }
//                      }
//                  }
//              }
//            }
            // 사용가능한 적립금 조회.
            rvo.setUsePssPnAmt(getUsePssPnAmt(orderSheetSVO));

            // 사용가능한 알파포인트 조회 
            rvo.setUsePssAlphaPnAmt(getUsePssAlphaPnAmt(orderSheetSVO));
        } else {
            rvo.setCouponCnt(0);
            rvo.setUsePssPnAmt(BigDecimal.valueOf(0));
            rvo.setUsePssAlphaPnAmt(BigDecimal.valueOf(0));

        }

        return rvo;
    }

    //TODO 배송비 계산
    //todo 상품에 불가 기준 적용

    public List<String> getProductPaymentPSSList(ProductPaymentPSSRVO rvo) {
        List<String> payMnsCtlIds = new ArrayList<String>();

        if (rvo != null) {
            // KSHOPSR-573  네이버페이는 CtlAll로 안보고 CtlNaverPay로만 처리
            if (CodeConstants.YN_Y.equals(rvo.getCtlNaverpay())) {
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_NAVERPAY);
            }

            if (CodeConstants.YN_Y.equals(rvo.getCtlAll())) {
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_CARD);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_VBANK);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_POINTMONEY);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_BANK);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_KAKAO);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_SAMSUNG);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_KPAY);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_TOSS);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_PAYCO);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK);
                payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_APP_CARD);
            } else {
                if (CodeConstants.YN_Y.equals(rvo.getCtlCard())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_CARD);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlVbank())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_VBANK);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlPointmoney())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_POINTMONEY);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlHp())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_CELLPHONE);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlBank())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_BANK);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlKko())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_KAKAO);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlSp())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_SAMSUNG);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlKbank())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_KPAY);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlAlphaPoint())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlToss())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_TOSS);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlPayco())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_PAYCO);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlAlphaPayCard())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlAlphaPayBank())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK);
                }
                if (CodeConstants.YN_Y.equals(rvo.getCtlAppCard())) {
                    payMnsCtlIds.add(PgConstants.PAY_MNS_CTL_ID_APP_CARD);
                }
            }
        }
        return payMnsCtlIds;
    }

    private BigDecimal getUsePssPnAmt(OrderSheetSVO orderSheetSVO) {
        BigDecimal usePssPnAmt = tempOrderMapper.selectUsePssPnAmt(orderSheetSVO.getCstId());

        if (usePssPnAmt == null || usePssPnAmt.compareTo(BigDecimal.ZERO) < 0) {
            usePssPnAmt = BigDecimal.ZERO;
        }
        /*BigDecimal usePssPnAmt;
        SavePointSummarySVO savePointSummarySVO = new SavePointSummarySVO();
        savePointSummarySVO.setCustId(orderSheetSVO.getCstId());

        SavePointSummaryRVO spVo = mypageMapper.getSummarySavePoint(savePointSummarySVO);

        if(spVo != null && StringUtils.isNotBlank(spVo.getUsePssPnAmt())){
            usePssPnAmt = BigDecimal.valueOf(Long.parseLong(spVo.getUsePssPnAmt()));
        }else {
            usePssPnAmt = BigDecimal.valueOf(0);
        }*/

        return usePssPnAmt;
    }
    
    /*private void getTempOrderCouponList(OrderSheetSVO orderSheetSVO, OrderSheetRVO rvo) {

        List<OrderCouponRVO> couponList = tempOrderMapper.getTempOrderCouponList(orderSheetSVO);

        for(OrderSheetProductRVO prdVo : rvo.getOrderProductList()) {
            boolean insertCoupon = false;
            OrderCouponRVO tmpCouponVo = new OrderCouponRVO();
            for(OrderCouponRVO couponVo : couponList) {

                if(!couponVo.getCpnId().equals(tmpCouponVo.getCpnId())) {
                    if(insertCoupon) {
                        setCoupon(prdVo, tmpCouponVo);
                    }
                    tmpCouponVo = new OrderCouponRVO();
                    insertCoupon = false;
                }

                //insertCoupon = couponCheck(insertCoupon, prdVo, couponVo);
                if(CodeConstants.CPN_USE_TP_CD_10.equals(couponVo.getCpnUseTpCd())) {			//쿠폰 사용 가능 상품
                    if(CodeConstants.EVENT_TRT_CLSF_CD_10.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getDpPrdId().equals(couponVo.getCpnUseTrtId())) {			//상품
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_20.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getPrdClsId().equals(couponVo.getCpnUseTrtId())) { //상품별
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_30.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getCtgrCdId().equals(couponVo.getCpnUseTrtId())) {	//카테고리
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_40.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getBrndId().equals(couponVo.getCpnUseTrtId())) {	//브랜드
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_50.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getDlrId().equals(couponVo.getCpnUseTrtId())) {	//공급업체
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_60.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getMdId().equals(couponVo.getCpnUseTrtId())) {		//MD
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_70.equals(couponVo.getEventTrtClsfCd())) {	//TODO PGM ->편성프로그램ID 가져오는 곳 확인필요.
                        LOG.debug("코드 추가 해야 함");
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_80.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getPkprdId().equals(couponVo.getCpnUseTrtId())) {	//팩상품
                        insertCoupon = true;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_90.equals(couponVo.getEventTrtClsfCd())) {													//전체
                        insertCoupon = true;
                    }
                }else if(CodeConstants.CPN_USE_TP_CD_20.equals(couponVo.getCpnUseTpCd())) {	//쿠폰 사용 제외 상품
                    if(CodeConstants.EVENT_TRT_CLSF_CD_10.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getDpPrdId().equals(couponVo.getCpnUseTrtId())) {			//상품
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_20.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getPrdClsId().equals(couponVo.getCpnUseTrtId())) { //상품별
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_30.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getCtgrCdId().equals(couponVo.getCpnUseTrtId())) {	//카테고리
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_40.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getBrndId().equals(couponVo.getCpnUseTrtId())) {	//브랜드
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_50.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getDlrId().equals(couponVo.getCpnUseTrtId())) {	//공급업체
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_60.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getMdId().equals(couponVo.getCpnUseTrtId())) {		//MD
                        insertCoupon = false;
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_70.equals(couponVo.getEventTrtClsfCd())) {	//TODO PGM ->편성프로그램ID 가져오는 곳 확인필요.
                        LOG.debug("코드 추가 해야 함");
                    }else if(CodeConstants.EVENT_TRT_CLSF_CD_80.equals(couponVo.getEventTrtClsfCd()) &&  prdVo.getPkprdId().equals(couponVo.getCpnUseTrtId())) {	//팩상품
                        insertCoupon = false;
                    }
                }

                tmpCouponVo = (OrderCouponRVO)couponVo.clone();
            }

            if(insertCoupon) {
                setCoupon(prdVo, tmpCouponVo);

                tmpCouponVo = new OrderCouponRVO();
                insertCoupon = false;
            }

            //쿠폰 금액별 정렬
            prdVo.getPromoCouponList().sort(Comparator.reverseOrder());
        }

        int couponCnt = 0;
        for(OrderSheetProductRVO prdVo : rvo.getOrderProductList()) {
            couponCnt += prdVo.getPromoCouponList().size();
            couponCnt += prdVo.getPromoDupCouponList().size();
        }
        rvo.setCouponCnt(couponCnt); // 화면에 보여줄 쿠폰 수.
    }

    private void setCoupon(OrderSheetProductRVO pVo, OrderCouponRVO cVo) {
        //TODO 할인금액(ARS,일시불) 제외하고 계산
        // 적용기준 금액보다 상품금액이 큰 경우에만 쿠폰 세팅.
        if(pVo.getOrdAmt().subtract(cVo.getApStdAmt()).intValue() > 0 ) {
            // 정률인 경우 금액으로 계산.
            if(CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cVo.getFeeRtAmntTpCd())) {
                //BigDecimal tmpDiscountAmt = pVo.getOrdAmt().divide(BigDecimal.valueOf(pVo.getOrdQty()), BigDecimal.ROUND_HALF_UP).multiply(cVo.getOfrAmt().divide(BigDecimal.valueOf(100)));
                BigDecimal tmpDiscountAmt = pVo.getOrdAmt().multiply(cVo.getOfrAmt().divide(BigDecimal.valueOf(100)));
                if(cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0) {
                    cVo.setDsnAmt( tmpDiscountAmt);
                }else {
                    cVo.setDsnAmt(cVo.getMaxDsnAmt());
                }
            }else if(CodeConstants.FEE_RT_AMT_TP_CD_AMT.equals(cVo.getFeeRtAmntTpCd())) {
                BigDecimal tmpDiscountAmt = cVo.getOfrAmt().multiply(BigDecimal.valueOf(pVo.getOrdQty()));
                if(cVo.getMaxDsnAmt().compareTo(tmpDiscountAmt) > 0) {
                    cVo.setDsnAmt( tmpDiscountAmt);
                }else {
                    if(cVo.getMaxDsnAmt().compareTo(BigDecimal.valueOf(0)) == 0) {
                        cVo.setDsnAmt(tmpDiscountAmt);
                    }else {
                        cVo.setDsnAmt(cVo.getMaxDsnAmt());
                    }
                }
            }
            LOG.debug("TEST : {}, {}, {}", pVo.getDpPrdId(), cVo.getCpnId(), cVo.getDsnAmt());
            //쿠폰 세팅.
            if(CodeConstants.CPN_TP_CD_10.equals(cVo.getCpnTpCd())) {
                pVo.getPromoCouponList().add(cVo);
            }else if(CodeConstants.CPN_TP_CD_20.equals(cVo.getCpnTpCd())) {
                pVo.getPromoDupCouponList().add(cVo);
            }else if(CodeConstants.CPN_TP_CD_30.equals(cVo.getCpnTpCd())) {
                if(!"A".equals(pVo.getDlvfPlcyClsfCd())) {	//무료배송이 아니면 배송비 쿠폰을 세팅.
                    cVo.setDsnAmt(cVo.getOfrAmt());
                    pVo.getPromoDupCouponList().add(cVo);
                }
            }
        }
    }*/

    private List<OrderSheetProductRVO> orderSheetProductHierarchical(List<OrderSheetProductRVO> orderSheetProductRVOS) {
        List<OrderSheetProductRVO> returnRvo = new ArrayList<>();
        Map<String, OrderSheetProductRVO> prdMap = new HashMap<>();
        OrderSheetProductRVO generalPrd = null;
        for (OrderSheetProductRVO orderSheetProductRVO : orderSheetProductRVOS) {
            if (!"Y".equals(orderSheetProductRVO.getGfYn())) {
                prdMap.put(String.valueOf(orderSheetProductRVO.getTmpOrdDtlSeq()), orderSheetProductRVO);//yongho seq + upperSeq 를 사용한다. 우선 pkprdId + pkprdUntPrdId
                returnRvo.add(orderSheetProductRVO);
            } else {
                generalPrd = prdMap.get(String.valueOf(orderSheetProductRVO.getUpperTmpOrdDtlSeq()));//yongho seq + upperSeq 를 사용한다. 우선 pkprdId + pkprdUntPrdId
                generalPrd.getSubPrdList().add(orderSheetProductRVO);
            }
        }
        return returnRvo;
    }

    @Override
    public Boolean createTempOrderDscInfo(OrderSheetRVO addVo) throws RestException {

        int insertCnt = 0;
        try {
            if (addVo != null) {
                TempOrderSaveSVO tempOrderSaveSVO = new TempOrderSaveSVO();
                tempOrderSaveSVO.setCstId(addVo.getCstId());
                tempOrderSaveSVO.setCstIfyVal(addVo.getCstIfyVal());

                if (StringUtils.isNotEmpty(addVo.getOrdId())) {
                    tempOrderSaveSVO.setOrdId(addVo.getOrdId());
                } else {
                    for (OrderSheetProductRVO rvo : addVo.getOrderProductList()) {
                        if (StringUtils.isNotEmpty(rvo.getOrdId())) {
                            tempOrderSaveSVO.setOrdId(rvo.getOrdId());
                            break;
                        }
                    }
                }

                tempOrderMapper.deleteTmpOrderDiscount(tempOrderSaveSVO);
            }

            //사용 금액에 따른 적립금 계산
            Map<String, BigDecimal> cpnAmtPrdMap = new HashMap<String, BigDecimal>();

            //2021.06.18 수정 필요ㅕ
            if (addVo.getCpnAmtPrdList() != null && addVo.getCpnAmtPrdList().size() > 0) {
                for (TempOrderCouponAmtProductRVO cpnAmtPrdVo : addVo.getCpnAmtPrdList()) {
                    cpnAmtPrdMap.put(String.valueOf(cpnAmtPrdVo.getTmpOrdDtlSeq()).concat(cpnAmtPrdVo.getUntPrdId()), cpnAmtPrdVo.getDsnAmt());
                }
            }

            LOG.info(">>>>> createTempOrderDscInfo addVo : {}", addVo);
            // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
            List<TempOrderPromoVO> tempOrderPromoList = new ArrayList<TempOrderPromoVO>();
            for (OrderSheetProductRVO orderSheetProductRVO : addVo.getOrderProductList()) {
                if (!orderSheetProductRVO.getPromoDscList().isEmpty()) {
                    for (OrderPromoRVO orderPromoRVO : orderSheetProductRVO.getPromoDscList()) {
                        TempOrderPromoVO tempOrderPromoVO = new TempOrderPromoVO();
                        BeanUtils.copyProperties(orderPromoRVO, tempOrderPromoVO);

                        tempOrderPromoVO.setTmpOrdSeq(orderSheetProductRVO.getTmpOrdSeq());
                        tempOrderPromoVO.setTmpOrdDtlSeq(orderSheetProductRVO.getTmpOrdDtlSeq());
                        tempOrderPromoVO.setInstprId(orderSheetProductRVO.getInstprId());
                        tempOrderPromoVO.setMdfprId(orderSheetProductRVO.getMdfprId());
                        tempOrderPromoVO.setTotalDsnAmt(orderPromoRVO.getApplyRealPrice().multiply(BigDecimal.valueOf(orderPromoRVO.getPrchCont())));
                        tempOrderPromoVO.setLmtdQtyYn(orderPromoRVO.getLmtdQtyYn());

                        tempOrderPromoList.add(tempOrderPromoVO);
                    }
                }

                if (!orderSheetProductRVO.getPromoPointList().isEmpty()) {
                    for (OrderPromoRVO orderPromoRVO : orderSheetProductRVO.getPromoPointList()) {
                        if (BigDecimal.ZERO.compareTo(orderPromoRVO.getApplyRealPrice()) < 0) {
                            String tmpSeqUntPrdId = String.valueOf(orderSheetProductRVO.getTmpOrdDtlSeq()).concat(orderSheetProductRVO.getUntPrdId());
                            BigDecimal couponAmt = cpnAmtPrdMap.get(tmpSeqUntPrdId) != null ? cpnAmtPrdMap.get(tmpSeqUntPrdId) : BigDecimal.ZERO;

                            TempOrderPromoVO tempOrderPromoVO = new TempOrderPromoVO();
                            BeanUtils.copyProperties(orderPromoRVO, tempOrderPromoVO);

                            tempOrderPromoVO.setTmpOrdSeq(orderSheetProductRVO.getTmpOrdSeq());
                            tempOrderPromoVO.setTmpOrdDtlSeq(orderSheetProductRVO.getTmpOrdDtlSeq());
                            tempOrderPromoVO.setInstprId(orderSheetProductRVO.getInstprId());
                            tempOrderPromoVO.setMdfprId(orderSheetProductRVO.getMdfprId());
                            tempOrderPromoVO.setTotalDsnAmt(orderPromoRVO.getApplyRealPrice().multiply(BigDecimal.valueOf(orderPromoRVO.getPrchCont())));
                            tempOrderPromoVO.setLmtdQtyYn(orderPromoRVO.getLmtdQtyYn());

                            //KSHOPSR-978 비회원은 적립금 적립을 하지 않기 때문에 임시 할인정보에 저장 하지 않게하여 주문서 데이터 생성시 할인정보 테이블, 적립금 테이블에 데이터가 생성되지 않도록 한다.
                            if (!StringUtil.isEmpty(addVo.getCstId()) || !CodeConstants.OFR_CLS_CLSF_CD_20.equals(tempOrderPromoVO.getOfrClsClsfCd())) {
                                //2021.06.18  적립금 기준금액 적용 추가 수정
                                LOG.info(">>>>> tempOrderPromoVO getOrdAmt getOrdAmt getOrdAmt getOrdAmt : {}", orderSheetProductRVO.getOrdAmt() + ",getApStdAmt===" + orderPromoRVO.getApStdAmt() + ",couponAmt======================" + couponAmt);
                                if ((orderSheetProductRVO.getOrdAmt().subtract(couponAmt)).subtract(orderPromoRVO.getApStdAmt()).compareTo(BigDecimal.ZERO) > 0) {
                                    LOG.info(">>>>> tempOrderPromoVO tempOrderPromoVO tempOrderPromoVO tempOrderPromoVO tempOrderPromoVO : {}", tempOrderPromoVO);
                                    tempOrderPromoList.add(tempOrderPromoVO);
                                }

                                //2021.06.18 end 수정 
                            }

                        }
                    }

                }
                if (orderSheetProductRVO.getPromoCardList() != null && orderSheetProductRVO.getPromoCardList().size() > 0) {
                    for (OrderCardRVO proCVo : orderSheetProductRVO.getPromoCardList()) {
                        if ("20".equals(proCVo.getAllCardEventTpCd()) && proCVo.getApplyRealPrice() != null) {//20 : 즉시할인
                            TempOrderPromoVO tempOrderPromoVO = new TempOrderPromoVO();
                            BeanUtils.copyProperties(proCVo, tempOrderPromoVO);

                            tempOrderPromoVO.setTmpOrdSeq(orderSheetProductRVO.getTmpOrdSeq());
                            tempOrderPromoVO.setTmpOrdDtlSeq(orderSheetProductRVO.getTmpOrdDtlSeq());
                            tempOrderPromoVO.setInstprId(orderSheetProductRVO.getInstprId());
                            tempOrderPromoVO.setMdfprId(orderSheetProductRVO.getMdfprId());
                            tempOrderPromoVO.setTotalDsnAmt(proCVo.getApplyRealPrice().multiply(BigDecimal.valueOf(proCVo.getPrchCont())));

                            tempOrderPromoList.add(tempOrderPromoVO);
                        }
                    }
                }

                if (orderSheetProductRVO.getGiftPromotionList() != null && orderSheetProductRVO.getGiftPromotionList().size() > 0) {
                    for (GiftPromotionRVO proCVo : orderSheetProductRVO.getGiftPromotionList()) {
                        // 추가 구성품 or 사은품
                        for (GiftProductRVO giftProductRVO : proCVo.getGiftProductList()) {
                            if ("90".equals(giftProductRVO.getOfrClsClsfCd())) {//90 : 추가 구성품
                                if ("10".equals(proCVo.getIntgEventTpCd())//프로모션
                                        && "10".equals(proCVo.getOfrPrvsMtdTpCd())//시스템자동
                                        && "30".equals(proCVo.getEventApvTpCd())//승인완료
                                ) {
                                    TempOrderPromoVO tempOrderPromoVO = new TempOrderPromoVO();
                                    BeanUtils.copyProperties(giftProductRVO, tempOrderPromoVO);
                                    tempOrderPromoVO.setTmpOrdSeq(orderSheetProductRVO.getTmpOrdSeq());
                                    tempOrderPromoVO.setTmpOrdDtlSeq(orderSheetProductRVO.getTmpOrdDtlSeq());
                                    tempOrderPromoVO.setInstprId(orderSheetProductRVO.getInstprId());
                                    tempOrderPromoVO.setMdfprId(orderSheetProductRVO.getMdfprId());
                                    tempOrderPromoVO.setTotalDsnAmt(BigDecimal.ZERO);
                                    tempOrderPromoVO.setLmtdQtyYn(proCVo.getLmtdQtyYn());
                                    tempOrderPromoVO.setIntgEventId(proCVo.getIntgEventId());

                                    tempOrderPromoList.add(tempOrderPromoVO);
                                }
                            } else if ("10".equals(giftProductRVO.getOfrClsClsfCd())) {//10 : 사은품
                                if ("10".equals(proCVo.getIntgEventTpCd())//프로모션
                                        && "10".equals(proCVo.getOfrPrvsMtdTpCd())//시스템자동
                                        && "30".equals(proCVo.getEventApvTpCd())//승인완료
                                        && ("14".equals(proCVo.getOfrPrvsPntmTpCd()) || "15".equals(proCVo.getOfrPrvsPntmTpCd())) //주문완료 or 배송완료
                                ) {
                                    TempOrderPromoVO tempOrderPromoVO = new TempOrderPromoVO();
                                    BeanUtils.copyProperties(giftProductRVO, tempOrderPromoVO);
                                    tempOrderPromoVO.setTmpOrdSeq(orderSheetProductRVO.getTmpOrdSeq());
                                    tempOrderPromoVO.setTmpOrdDtlSeq(orderSheetProductRVO.getTmpOrdDtlSeq());
                                    tempOrderPromoVO.setInstprId(orderSheetProductRVO.getInstprId());
                                    tempOrderPromoVO.setMdfprId(orderSheetProductRVO.getMdfprId());
                                    tempOrderPromoVO.setTotalDsnAmt(BigDecimal.ZERO);
                                    tempOrderPromoVO.setLmtdQtyYn(proCVo.getLmtdQtyYn());
                                    tempOrderPromoVO.setIntgEventId(proCVo.getIntgEventId());

                                    tempOrderPromoList.add(tempOrderPromoVO);
                                }
                            }
                        }
                    }
                }
            }

            if (tempOrderPromoList.size() > 0) {
                insertCnt = tempOrderPromoList.size();
                tempOrderMapper.insertTmpOrdDsc(tempOrderPromoList);
            }

        } catch (Exception e) {
            LOG.info("임시 할인 등록 오류 : ", e);
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return insertCnt > 0;
    }

    /**
     * 할인 적용된 장바구니 상품리스트
     *
     * @param ordTempList
     * @param orderSVO
     * @return
     * @throws RestException
     */
    @Override
    public List<TempOrderSearchRVO> getTempOrderPrdListIncDscAmt(TempOrderSearchSVO ordSvo) throws RestException {
        return tempOrderMapper.selectTempOrderPrdListIncDscAmt(ordSvo);
    }

    /**
     * 임시주문서 쿠폰정보 저장
     *
     * @see com.kth.nkshop.emtc.cstord.api.service.TempOrderFormService#insertTempOrderDsnInfo(com.kth.nkshop.emtc.domain.ord.tempOrder.TempOrderSearchRVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT,
            transactionManager = "mainTxManager")
    public Boolean insertTempOrderCouponInfo(TempOrderCouponSVO saveCpnVo) throws RestException {

        List<TempOrderPromoVO> svos = saveCpnVo.getSaveCouponList();

        TempOrderSearchSVO tempOrderSVO = new TempOrderSearchSVO();
        tempOrderSVO.setTmpOrdSeq(saveCpnVo.getTmpOrdSeq());
        tempOrderSVO.setOfrClsClsfCd("50");
        //임시 주문 쿠폰 삭제
        tempOrderMapper.deleteTmpOrdDsnAll(tempOrderSVO);

        if (!svos.isEmpty()) {
            if (svos.get(0).getTmpOrdSeq() != null && svos.get(0).getTmpOrdSeq() > 0 &&
                    svos.get(0).getTmpOrdDtlSeq() != null && svos.get(0).getTmpOrdDtlSeq() > 0) {

                // KSHOPSR-4528 동일상품 여러개 주문 시 성능 개선
                List<TempOrderPromoVO> tempOrderPromoList = new ArrayList<TempOrderPromoVO>();
                for (TempOrderPromoVO vo : svos) {
                    //임시 주문 쿠폰 저장
                    //tempOrderMapper.insertTmpOrdDsc(vo);
                    // 임시 주문 쿠폰 저장 시 쿠폰 아이디와 쿠폰 발급 일련번호가 동일한 경우 저장 제외 처리 추가 2021-11-22 by Andrew Kim
                    int cpnCnt = 0;
                    try {
                        cpnCnt = tempOrderMapper.selectTmpOrdCpnCnt(vo);
                    } catch (Exception e) {
                        throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 정보 저장 오류");
                    }

                    if (cpnCnt > 0) {
                        // 쿠폰 아이디 및 쿠폰 발급 일련번호가 동일한 쿠폰이 이미 존재하는 경우에는 쿠폰 입력하지 않음 2021-11-22 by Andrew Kim
                        // 동일 주문에서는 쿠폰 아이디와 쿠폰 발급 일련번호가 동일한 쿠폰은 2개가 들어갈 수 없음.
                        throw new RestException(HttpStatus.BAD_REQUEST, "이미 사용한 쿠폰입니다.");
                    } else {
                        // 임시주문서 정보 저장 시 프로모션 아이디값이 텍스트 null로 되어 있을 경우 null string을 빈 값으로 변경 처리 -> 할인 상세 저장 시 프로모션 아이디값이 null string이 입력되는 문제 대응 처리 2022-06-15 by Andrew Kim
                        if (null != vo) {
                            if (null != vo.getIntgEventId() && !"".equals(vo.getIntgEventId()) && 0 < vo.getIntgEventId().length()) {
                                if (vo.getIntgEventId().contains("null")) {
                                    vo.setIntgEventId("");
                                }
                            } else {
                                vo.setIntgEventId("");
                            }
                        }
                        tempOrderPromoList.add(vo);
                    }
                }

                if (tempOrderPromoList.size() > 0) {
                    tempOrderMapper.insertTmpOrdDsc(tempOrderPromoList);
                }
            } else {
                throw new RestException(HttpStatus.BAD_REQUEST, "주문임시정보 누락.");
            }

        }
        return true;
    }

    @Override
    public List<String> findOrderPrdIds(int tmpOrdSeq) throws RestException {
        return tempOrderMapper.selectOrderPrdIds(tmpOrdSeq);
    }

    @Override
    public List<OrderInttMmsCardCodeRVO> findOrderInttMms(OrderInttMmsSVO orderInttMmsSVO) throws RestException {
        // 우리카드의 경우 할부개월수 조회시 BC카드 할부개월수로 조회 되도록 코드 변경
        if (CodeConstants.CARD_CODE_WR.equals(orderInttMmsSVO.getCardCode())) {
            orderInttMmsSVO.setCardCode(CodeConstants.CARD_CODE_BC);
        }

        return tempOrderMapper.selectOrderInttMms(orderInttMmsSVO);
    }

    public void updateMdfDtmForOrdersheetTimeout(List<OrderSheetProductRVO> orderSheetProductList, OrderSheetSVO orderSheetSVO) {
        //update할 상품 및 주문서가 list로 넘어 와도 주문번호로 한번에 update. 주문번호는 같기 때문 
        tempOrderMapper.updateTempOrderTimeoutBsc(orderSheetSVO.getTmpOrdSeq());    //주문서화면 체류시간 EMC_ORD_BSC_DTL_T mdf_dtm 변경

        // 2020.06.18 NKSHOPEMC-454 재고선점방식 변경
        //tempOrderMapper.updateTempOrderTimeoutStock(orderSheetProductList.get(0).getOrdId());    //재고체크 inst_dttm ORD_ORD_STOCK_D

    }

    /**
     * 임직원 구간할인 설정
     *
     * @param targetRvo
     * @param basePrice
     * @param resultRvo
     * @param promotion
     * @return
     * @author mega
     * @since 2019. 7. 29.
     */
    private BigDecimal exempSectionDiscount(PromotionTargetRVO targetRvo) {

        BigDecimal discountPrice = new BigDecimal(0);

        // 판매가격 - 판매부가세
        BigDecimal salePrice = targetRvo.getSlPc();
        BigDecimal buyPrice = targetRvo.getDpPrdPrsPc(); // 전시상품기준으로 매입가격 (마진률계산)
        BigDecimal basePrice = targetRvo.getSlPc();

        LOG.debug("targetRvo : " + targetRvo.toString());

        if (salePrice.compareTo(new BigDecimal(0)) < 1) {
            return discountPrice;
        }

        BigDecimal marginRate = (salePrice.subtract(buyPrice)).divide(salePrice, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));

        ExempSectionDiscountSVO exempDsnSvo = new ExempSectionDiscountSVO();
        exempDsnSvo.setBsnsGrpCd("000"); // 기업그룹코드(000: KT)
        exempDsnSvo.setBsnsCd("010"); // 기업코드(010: KTH)

        List<ExempSectionDiscountRVO> exempDsnList = tempOrderMapper.getExempDiscountInfoList(exempDsnSvo);

        BigDecimal exempDiscountRt = new BigDecimal(0);
        for (ExempSectionDiscountRVO dRvo : exempDsnList) {
            if (dRvo.getPrdBgnMagnRt().compareTo(marginRate) <= 0 && dRvo.getPrdClMagnRt().compareTo(marginRate) >= 0) {
                exempDiscountRt = dRvo.getDsnRt();
                LOG.debug("marginRate: {}, min: {}, max: {}, rt: {}", marginRate, dRvo.getPrdBgnMagnRt(), dRvo.getPrdClMagnRt(), dRvo.getDsnRt());
                break;
            }
        }

        if (exempDiscountRt != null) {
            discountPrice = discountPrice.add(basePrice.multiply(exempDiscountRt).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN));

            LOG.debug("discountPrice : " + discountPrice);
        }

        return discountPrice;
    }

    /**
     * 개인통관부호 윺효성 체크
     */
    @Override
    public Boolean checkIndvIhrtCuclMark(TempOrderSaveSVO tmpSvo) throws RestException {
        boolean status = false;

        UnipassModelSVO svo = new UnipassModelSVO();
        UnipassModelRVO rvo = new UnipassModelRVO();
        RestResponse<UnipassModelRVO> restResponse = new RestResponse<UnipassModelRVO>();

        svo.setPersEcm(tmpSvo.getIndvIhrtCuclMark()); // 필수 파리미터, 통관 부호
        svo.setPltxNm(tmpSvo.getNonCstNm());  // 필수 파라미터, 납세의무자명

        LOG.info(">>>>> checkIndvIhrtCuclMark setPersEcm : {}, setPltxNm : {} ", svo.getPersEcm(), svo.getPltxNm());
        try {
            restResponse = (RestResponse<UnipassModelRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/unipass/retrievePersEcm", svo, RestResponse.class, restUtil.getHeader(), 50 * 1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), UnipassModelRVO.class);

            /**
             * isSuccess : 관세청 통신 성공 여부 , 통관 부호 일치/불일치와 상관없이 통신 성공시 true,  통신 실패시와 결과 파싱에러시, false
             * getTCnt : 1(일치), 0(불일치), -1(시스템장애)
             * getNtceInfo : 응답 메시지 내용 ex) 유효성 검증결과 불일치
             */
            LOG.info(">>>>> checkIndvIhrtCuclMark isSuccess : {}, getTCnt : {}, getNtceInfo : {}", rvo.isSuccess(), rvo.getTCnt(), rvo.getNtceInfo());
            if (rvo.isSuccess()) {
                if ("1".equals(rvo.getTCnt())) {
                    status = true;
                } else {
                    status = false;
                }
            } else {
                throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "주문서 통관부호 연동 실패");
            }
        } catch (Exception e) {
            throw new RestException(HttpStatus.BAD_REQUEST, "주문서 통관부호 연동 실패");
        }
        LOG.info(">>>>> checkIndvIhrtCuclMark status : {}", status);
        return status;
    }

    /**
     * 배송정보에 특수문자 포함여부 확인
     *
     * @param rvo
     * @return
     * @author Andrew Kim
     * @since 2021.06.28
     */
    public boolean chkAddrUseYn(CustomerDeliveryAddressDetailRVO rvo) throws IllegalAccessException {
        boolean result = false;
        StringBuilder sb = new StringBuilder();

        if (null != rvo) {
            for (Field field : rvo.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(rvo);
                sb.append(value);
            }

            if (!sb.toString().contains(("*"))) {
                result = true;
            }
        }

        return result;
    }

    /**
     * 사용가능한 알파포인트 조회
     *
     * @param
     * @return
     * @throws
     */
    private BigDecimal getUsePssAlphaPnAmt(OrderSheetSVO orderSheetSVO) throws RestException {

        BigDecimal usePssAlphaPnAmt = BigDecimal.ZERO;

        RestResponse<GiftiShowPointRVO> restResponse = new RestResponse<GiftiShowPointRVO>();
        GiftiShowPointSVO.PointBalanceParam pointsvo = new GiftiShowPointSVO.PointBalanceParam();
        GiftiShowPointRVO rvo = new GiftiShowPointRVO();


        String dlgCstId = customerService.searchDlgCstIdByCstId(orderSheetSVO.getCstId());

        pointsvo.setUser_id(dlgCstId);

        try {
            restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointBalance", pointsvo, RestResponse.class, restUtil.getHeader(), 50 * 1000).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);

            if ("0000".equals(rvo.getResCode())) {
                rvo.setSuccess(true);

                if (rvo.getBalancePoint() != null && !rvo.getBalancePoint().isEmpty()) {
                    usePssAlphaPnAmt = new BigDecimal(rvo.getBalancePoint());
                } else {
                    usePssAlphaPnAmt = BigDecimal.ZERO; // 또는 다른 기본값
                }

            }

        } catch (Exception e) {

            LOG.error("알파포인트 조회 오류!! 0원 셋팅 {}", e.getMessage());
            usePssAlphaPnAmt = BigDecimal.ZERO;
        }

        return usePssAlphaPnAmt;
    }

    @Override
    public int selectTempPresentOrderYn(String tmpOrdSeq) throws RestException {
        return tempOrderMapper.selectTempPresentOrderYn(tmpOrdSeq);
    }

    @Override
    public PresentOrderInfoRVO selectTmpPresentOrderInfo(String tmpOrdSeq) throws RestException {
        PresentOrderInfoRVO rvo = tempOrderMapper.selectTmpPresentOrderInfo(tmpOrdSeq);

        if (StringUtils.isNotEmpty(rvo.getCngMblTelno())) {
            rvo.setCngMblIfyTelno(rvo.getCngMblTelno().substring(0, 3));
            rvo.setCngMblTelofTelNo(rvo.getCngMblTelno().substring(3));
        }

        return rvo;
    }

    @Override
    public CustomerDeliveryAddressDetailRVO selectTmpOrderDelivery(int tmpOrdSeq) throws RestException {
        CustomerDeliveryAddressDetailRVO rvo = tempOrderMapper.selectTmpOrderDelivery(tmpOrdSeq);

        return rvo;
    }

    @Override
    public OrderSheetRVO applyDupCouponList(TempOrderSelectCouponSVO svo) throws RestException {

        OrderSheetRVO rvo = new OrderSheetRVO();

        OrderSheetSVO osvo = new OrderSheetSVO();
        osvo.setCstId(svo.getCstId());
        osvo.setTmpOrdSeq(svo.getTmpOrdSeq());
        osvo.setImgSzClsfCd(CodeConstants.IMG_SZ_CLSF_CD_199);

        // 상품 기본 조회
        List<OrderSheetProductRVO> prdList = tempOrderMapper.selectTempOrderList(osvo);
        List<OrderCouponRVO> myDupCouponList = new ArrayList<OrderCouponRVO>();

        if (prdList != null && prdList.size() > 0) {
            OrderSheetProductRVO orderSheetProductRVO = prdList.get(0);

            if ("Y".equals(orderSheetProductRVO.getEcpnPrdYn())) {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_E);
            } else if (CodeConstants.PRD_SP_TP_CD_10.equals(orderSheetProductRVO.getPrdSpTpCd())) {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_C);
            } else {
                rvo.setOrderSheetType(CommonConstants.ORDER_SHEET_TYPE_G);
            }
        }

        if (CommonConstants.ORDER_SHEET_TYPE_G.equals(rvo.getOrderSheetType())) {
            rvo.setOrderProductList(orderSheetProductHierarchical(prdList));// 일반 상품의 경우 계층 구조 만들기
        } else if (CommonConstants.ORDER_SHEET_TYPE_E.equals(rvo.getOrderSheetType())) {
            rvo.setOrderProductList(prdList);
        } else {
            rvo.setOrderProductList(prdList);
        }

        if (StringUtils.isNotBlank(svo.getCstId())) {
            // 사용가능한 쿠폰 세팅.
            //getTempOrderCouponList(orderSheetSVO, rvo);
            /**
             * KSHOPSR-5808 쿠폰조회 쿼리 성능 개선 수정
             * getTempOrderMyCouponList 상품별로 적용가능한 상품조회로 인하여 getRemoveCouponList 제거.
             */
            List<String> param = new ArrayList<String>();

            for (OrderSheetProductRVO prd : rvo.getOrderProductList()) {
                if (svo.getUntPrdId().equals(prd.getUntPrdId()) && !param.contains(prd.getDpPrdId())) {
                    param.add(StringUtil.defaultString(prd.getDpPrdId(), ""));    //상품코드 중복 제거를 위한 용도

                    TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
                    myCoponSVO.setCstId(svo.getCstId());
                    myCoponSVO.setOrdMdaTpCd(svo.getOrdMdaTpCd());
                    myCoponSVO.setPrdId(StringUtil.defaultString(prd.getDpPrdId(), ""));
                    myCoponSVO.setPrdClsId(StringUtil.defaultString(prd.getPrdClsId(), ""));
                    myCoponSVO.setCtgrCdId(StringUtil.defaultString(prd.getCtgrCdId(), ""));
                    myCoponSVO.setBrndId(StringUtil.defaultString(prd.getBrndId(), ""));
                    myCoponSVO.setDlrId(StringUtil.defaultString(prd.getDlrId(), ""));
                    myCoponSVO.setMdId(StringUtil.defaultString(prd.getMdId(), ""));
                    myCoponSVO.setPkprdId(StringUtil.defaultString(prd.getPkprdId(), ""));

                    List<OrderCouponRVO> couponList = tempOrderMapper.getTempOrderMyCouponList(myCoponSVO);

                    if (couponList != null && couponList.size() > 0 && "N".equals(prd.getPrdCpnUseImpssYn())) {
                        for (OrderCouponRVO cvo : couponList) {
                            if (CodeConstants.CPN_TP_CD_20.equals(cvo.getCpnTpCd())) {
                                myDupCouponList.add(cvo);
                            }
                        }
                    }

                    prd.setPromoDupCouponList(myDupCouponList);
                }
            }
        }

        return rvo;
    }

    public String arrValue(String param, String splitVal) {
        String result = "";

        if (null != param && !"".equals(param) && 0 < param.length()) {
            if (param.contains(splitVal)) {
                String[] splitArr = param.split(splitVal);

                if (null != splitArr && 0 < splitArr.length) {
                    result = splitArr[0];
                }
            } else {
                result = param;
            }
        }

        return result;
    }

    /**
     * 상품 별 적용 가능한 쿠폰 = 소유 쿠폰 리스트 - 제외 쿠폰 리스트
     */
    @Override
    public ProductWithRelevantInfoRVO getCpnInfoByPrd(ProductSVO svo) throws RestException {

        ProductWithRelevantInfoRVO rvo = new ProductWithRelevantInfoRVO();

        // 소유 쿠폰 리스트
        // KSHOPSR-7637 상품상세 진입 시 쿠폰 조회 로직 개선(중복쿠폰 제외
//        rvo.setMyCouponList(tempOrderMapper.getTempOrderCouponList(svo));
        TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
        myCoponSVO.setCstId(svo.getCstId());
        myCoponSVO.setOrdMdaTpCd(svo.getOrdMdaTpCd());
        myCoponSVO.setPrdId(StringUtil.defaultString(svo.getPrdId(), ""));
        myCoponSVO.setPrdClsId(StringUtil.defaultString(svo.getPrdClsId(), ""));
        myCoponSVO.setCtgrCdId(StringUtil.defaultString(svo.getCtgrCdId(), ""));
        myCoponSVO.setBrndId(StringUtil.defaultString(svo.getBrndId(), ""));
        myCoponSVO.setDlrId(StringUtil.defaultString(svo.getDlrId(), ""));
        myCoponSVO.setMdId(StringUtil.defaultString(svo.getMdId(), ""));
        myCoponSVO.setPkprdId(StringUtil.defaultString(svo.getPkprdId(), ""));

        rvo.setMyCouponList(tempOrderMapper.getTempOrderMyCouponList(myCoponSVO));

        // 제외 쿠폰 리스트
/*        List<String> param = new ArrayList<String>();
        
        if (!param.contains(svo.getPrdId())) {
            param.add(StringUtil.defaultString(svo.getPrdId(), ""));    //EVENT_TRT_CLSF_CD_10 - 상품 코드
            param.add(StringUtil.defaultString(svo.getPrdClsId(), "")); //EVENT_TRT_CLSF_CD_20 - 상품 별
            param.add(StringUtil.defaultString(svo.getCtgrCdId(), "")); //EVENT_TRT_CLSF_CD_30 - 카테고리
            param.add(StringUtil.defaultString(svo.getBrndId(), ""));   //EVENT_TRT_CLSF_CD_40 - 브렌드
            param.add(StringUtil.defaultString(svo.getDlrId(), ""));    //EVENT_TRT_CLSF_CD_50 - 판매자
            param.add(StringUtil.defaultString(svo.getMdId(), ""));     //EVENT_TRT_CLSF_CD_60 - md
            param.add(StringUtil.defaultString(svo.getPkprdId(), ""));  //EVENT_TRT_CLSF_CD_80 - 팩상품
        }
        
        rvo.setRmvCouponList(tempOrderMapper.getRemoveCouponList(svo.getCstId(), param));        
*/
        return rvo;
    }

    @Override
    public List<TempOrderCouponRVO> getMyCouponUsePossibleCheck(TempOrderCouponSVO svo) throws RestException {
        Map<String, TempOrderSearchRVO> prdMap = new HashMap<>();
        Map<String, BigDecimal> cpAmtMap = new HashMap<>(); // 중복쿠폰사용시 일반쿠폰 사용금액까지 체크후 계산하기 위해
        List<String> cpUseList = new ArrayList<String>(); // 사용된 쿠폰인지 체크

        TempOrderSearchSVO ossvo = new TempOrderSearchSVO();
        ossvo.setCstId(svo.getCstId());
        ossvo.setTmpOrdSeq(svo.getTmpOrdSeq());
        List<TempOrderCouponRVO> saveCouponList = new ArrayList<TempOrderCouponRVO>();

        List<TempOrderSearchRVO> prdList = tempOrderMapper.selectTempOrderPrdListIncDscAmt(ossvo);
        for (TempOrderSearchRVO prd : prdList) {
            if (!prdMap.containsKey(prd.getPrdId())) { //상품코드 중복 제거를 위한 용도
                prdMap.put(prd.getPrdId(), prd);
            }
        }

        // 일반쿠폰 존재 체크
        if (svo.getCouponList() != null && svo.getCouponList().length > 0) {
            for (TempOrderCouponRVO cp : svo.getCouponList()) {
                cp.setOrdMdaTpCd(svo.getOrdMdaTpCd());

                TempOrderSearchRVO tmpPrd = prdMap.get(cp.getPrdId());
                TempOrderCouponRVO saveCoupon = getCouponAmtCheck(cp, tmpPrd, "10", cpUseList, cpAmtMap);
                saveCouponList.add(saveCoupon);

            }
        }

        // 증복쿠폰 존재 체크
        if (svo.getDupCouponList() != null && svo.getDupCouponList().length > 0) {
            for (TempOrderCouponRVO cp : svo.getDupCouponList()) {
                cp.setOrdMdaTpCd(svo.getOrdMdaTpCd());

                TempOrderSearchRVO tmpPrd = prdMap.get(cp.getPrdId());
                TempOrderCouponRVO saveCoupon = getCouponAmtCheck(cp, tmpPrd, "20", cpUseList, cpAmtMap);
                saveCouponList.add(saveCoupon);
            }
        }

        // 배송비쿠폰 존재 체크
        if (svo.getDlvFeeCouponList() != null && svo.getDlvFeeCouponList().length > 0) {
            for (TempOrderCouponRVO cp : svo.getDlvFeeCouponList()) {
                cp.setOrdMdaTpCd(svo.getOrdMdaTpCd());

                TempOrderSearchRVO tmpPrd = prdMap.get(cp.getPrdId());
                TempOrderCouponRVO saveCoupon = getCouponAmtCheck(cp, tmpPrd, "30", cpUseList, cpAmtMap);
                saveCouponList.add(saveCoupon);
            }
        }

        return saveCouponList;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean modifyPrdOption(TempOrderSVO svo) throws RestException {

        OrderSheetSVO orderSheetSVO = new OrderSheetSVO();
        orderSheetSVO.setCstId(svo.getCstId());
        orderSheetSVO.setCstIfyVal(svo.getCstIfyVal());
        orderSheetSVO.setTmpOrdSeq(Integer.parseInt(svo.getTmpOrdSeq()));

        List<OrderSheetProductRVO> orderSheetProductLIst = tempOrderMapper.selectTempOrderList(orderSheetSVO);

        if (orderSheetProductLIst.isEmpty()) {
            String error = String.format("올바르지 않은 임시 주문 정보 입니다. tempOrdSeq: %s", orderSheetSVO.getTmpOrdSeq());
            LOG.error(error);
            throw new RestException(HttpStatus.BAD_REQUEST, error);
        }

        // 입력된 상품코드와 조회된 상품코드가 동일한지 확인
        boolean exactYn = false;
        for (OrderSheetProductRVO pRVO : orderSheetProductLIst) {
            if (svo.getTmpOrdDtlSeq().equals(String.valueOf(pRVO.getTmpOrdDtlSeq()))) {

                if (svo.getPrdId().equals(pRVO.getPrdId())) {
                    LOG.info(">>>입력된 정보(상품코드:{})와 DB정보(상품코드:{}) 일치여부:{}", svo.getPrdId(), pRVO.getPrdId(), exactYn);
                    exactYn = true;
                    break;
                }
            }
        }
        LOG.info(">>>입력된 정보(상품코드:{}) 일치여부:{}", svo.getPrdId(), exactYn);

        if (exactYn) {
            // 변경할 상품의 재고 확인
            StockSVO stockVo = new StockSVO();
            stockVo.setDpPrdId(svo.getPrdId());
            stockVo.setUntSeq(svo.getUntSeq());
            // 재고 조회 시 전시상품코드가 아닌 상품코드로 조회가 되어야 해서 구분 코드 추가
            stockVo.setExchangeYn("YY");

            if (StringUtils.isEmpty(svo.getPkprdYn()) || ("N").equals(svo.getPkprdYn())) {
                stockVo.setPkprdYn("N");
            } else {
                stockVo.setPkprdYn("Y");
                stockVo.setPkprdId(svo.getPkprdId());
            }

            List<StockRVO> prdUntStockList = stockService.getProductOrdPssQty(stockVo);

            if (prdUntStockList == null || prdUntStockList.isEmpty()) {
                orderLog.info("modifyPrdOption1 prdId : {}, message : {}", svo.getPrdId(), "주문가능 재고가 없습니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다.\n최대한 빠른 시일 내에 찾아 뵙겠습니다.");
            }

            //주문가능 재고 와 주문수량 체크
            StockRVO orderStockRVO = null;
            for (StockRVO stockRvo : prdUntStockList) {//리스트중 가능 수량 확인
                if (stockRvo.getMaxOrdPssQty() >= svo.getOrdQty()) {
                    orderStockRVO = stockRvo;
                    break;
                }
            }

            if (orderStockRVO == null || orderStockRVO.getMaxOrdPssQty() < svo.getOrdQty()) {
                orderLog.info("modifyPrdOption3 prdId : {}, message : {}", svo.getPrdId(), "주문가능 재고가 없습니다.");
                throw new RestException(HttpStatus.BAD_REQUEST, "해당 상품은 품절되었습니다.\n최대한 빠른 시일 내에 찾아 뵙겠습니다.");
            }

            LOG.info(">>>>>주문재고 확인용 로그(주문서페이지>옵션변경) - 주문임시번호:{}, 선택된 재고 데이터:{}", svo.getTmpOrdSeq(), orderStockRVO.toString());

            svo.setPrdId(orderStockRVO.getPrdId());
            svo.setWhNo(orderStockRVO.getWhNo());
            svo.setOrdQtyTpCd(orderStockRVO.getOrdQtyTpCd());
            svo.setSplyPlanId(orderStockRVO.getSplyPlanId());
            svo.setSplyPlanDtlSeq(orderStockRVO.getSplyPlanDtlSeq());
            svo.setUntPrdId(orderStockRVO.getPrdId() + orderStockRVO.getUntSeq());

            // emc_ord_bsc_dtl_t, emc_ord_stock_t 상품번호 변경
            if (tempOrderMapper.updateOrdDtlPrdUntSeq(svo) > 0 && tempOrderMapper.updateOrdStockPrdUntSeq(svo) > 0) {
                return true;
            }
        }

        return false;
    }

    private TempOrderCouponRVO getCouponAmtCheck(TempOrderCouponRVO cpSvo, TempOrderSearchRVO tmpPrd, String cpnTpCd, List<String> cpUseList, Map<String, BigDecimal> cpAmtMap) throws RestException {
        if (tmpPrd == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰에 적용할 상품을 확인해주세요.");
        }

        TempOrderMyCouponSVO myCoponSVO = new TempOrderMyCouponSVO();
        myCoponSVO.setCstId(tmpPrd.getCstId());
        myCoponSVO.setOrdMdaTpCd(cpSvo.getOrdMdaTpCd());
        myCoponSVO.setPrdId(StringUtil.defaultString(tmpPrd.getDpPrdId(), ""));
        myCoponSVO.setPrdClsId(StringUtil.defaultString(tmpPrd.getPrdClsId(), ""));
        myCoponSVO.setCtgrCdId(StringUtil.defaultString(tmpPrd.getCtgrCdId(), ""));
        myCoponSVO.setBrndId(StringUtil.defaultString(tmpPrd.getBrndId(), ""));
        myCoponSVO.setDlrId(StringUtil.defaultString(tmpPrd.getDlrId(), ""));
        myCoponSVO.setMdId(StringUtil.defaultString(tmpPrd.getMdId(), ""));
        myCoponSVO.setPkprdId(StringUtil.defaultString(tmpPrd.getPkprdId(), ""));
        myCoponSVO.setCpnId(cpSvo.getCpnId());
        myCoponSVO.setCpnIseSeq(cpSvo.getCpnIseSeq());
        myCoponSVO.setCpnTpCd(cpnTpCd); // 쿠폰종류 조회(10:일반쿠폰, 20:중복쿠폰, 30:배송비쿠폰)

        // 사용가능한 쿠폰 조회
        TempOrderCouponRVO cpRvo = tempOrderMapper.selectMyCouponUsePossibleCheck(myCoponSVO);

        if (cpRvo == null) {
            throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 정보가 없습니다.");
        }

        if (cpUseList.contains(cpRvo.getCpnId() + "_" + cpRvo.getCpnIseSeq())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "이미 사용된 쿠폰이 존재합니다.");
        }

        cpUseList.add(cpRvo.getCpnId() + "_" + cpRvo.getCpnIseSeq());

        // 중복쿠폰인경우 사용된 일본쿠폰 금액 제외후 쿠폰금액 계산
        BigDecimal cAmt = BigDecimal.ZERO;
        if (CodeConstants.CPN_TP_CD_20.equals(cpnTpCd)) {
            cAmt = cpAmtMap.getOrDefault(cpSvo.getTmpOrdSeq() + "_" + cpSvo.getTmpOrdDtlSeq() + "_" + cpSvo.getUntPrdId(), BigDecimal.ZERO); // 일반쿠폰 금액 조회
        }

        // 쿠폰 금액 변조가능으로 금액 비교
        if ((tmpPrd.getSlPc() * tmpPrd.getOrdQty()) - tmpPrd.getTotalDsnAmt() - cAmt.intValue() - cpRvo.getDsnAmt().floatValue() > 0) {
            BigDecimal cpDiscountAmt = BigDecimal.ZERO;
            if (CodeConstants.FEE_RT_AMT_TP_CD_RT.equals(cpRvo.getFeeRtAmntTpCd())) {
                cpDiscountAmt = (BigDecimal.valueOf(tmpPrd.getOrdAmt())
                        .divide(BigDecimal.valueOf(tmpPrd.getOrdQty()), BigDecimal.ROUND_HALF_UP)
                        .subtract(BigDecimal.valueOf(tmpPrd.getTotalDsnAmt())))
                        .subtract(cAmt)
                        .multiply(cpRvo.getDsnAmt().divide(BigDecimal.valueOf(100)));
                // 정률 쿠폰인 경우 1원단위는 버린다.
                cpDiscountAmt = cpDiscountAmt.divide(BigDecimal.valueOf(10), 0, BigDecimal.ROUND_FLOOR).multiply(BigDecimal.valueOf(10));

                // 최대할인금액 보다 쿠폰 할인금액 큰 경우 쿠폰 최대할인금액 적용
                if (cpRvo.getMaxDsnAmt() != null && cpRvo.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 && cpDiscountAmt.compareTo(cpRvo.getMaxDsnAmt()) > 0) {
                    cpDiscountAmt = cpRvo.getMaxDsnAmt();
                }
            } else {
                cpDiscountAmt = cpRvo.getDsnAmt();

                if (cpRvo.getMaxDsnAmt() != null && cpRvo.getMaxDsnAmt().compareTo(BigDecimal.ZERO) > 0 && cpDiscountAmt.compareTo(cpRvo.getMaxDsnAmt()) > 0) {
                    cpDiscountAmt = cpRvo.getMaxDsnAmt();
                }
            }


            LOG.info(">>>>입력된 일반 쿠폰할인금액:{}, DB에서 조회한 쿠폰 할인금액:{}", cpSvo.getDsnAmt(), cpDiscountAmt);

            // 배송비 쿠폰인경우 기존 오류(추가배송비가 존재하는 배송지로 변경시 화면에서 배송비쿠폰을 재조회 하지 않아 서버에서 계산된 금액과 일치하지않음)으로 인해 가격비교 제외 - 추후 수정시 해당부분 제거
            if (!CodeConstants.CPN_TP_CD_30.equals(cpnTpCd) && cpDiscountAmt.compareTo(cpSvo.getDsnAmt()) != 0) {
                throw new RestException(HttpStatus.BAD_REQUEST, "쿠폰 할인금액을 확인해주세요.");
            }

            // 일반쿠폰 할인금액 Map에 저장(중복쿠폰 사용시 일반쿠폰금액을 제외하고 계산)
            if (CodeConstants.CPN_TP_CD_10.equals(cpnTpCd)) {
                cpAmtMap.put(cpSvo.getTmpOrdSeq() + "_" + cpSvo.getTmpOrdDtlSeq() + "_" + cpSvo.getUntPrdId(), cpDiscountAmt);
            }

            // DB에서 조회한 쿠폰정보로 저장 
            cpRvo.setTmpOrdSeq(cpSvo.getTmpOrdSeq());
            cpRvo.setTmpOrdDtlSeq(cpSvo.getTmpOrdDtlSeq());
            cpRvo.setDlrId(tmpPrd.getDlrId());

            // 배송비 쿠폰인경우 기존 오류(추가배송비가 존재하는 배송지로 변경시 화면에서 배송비쿠폰을 재조회 하지 않아 서버에서 계산된 금액과 일치하지않음)으로 인해 입력받은 할인금액으로 전달 - 추후 수정시 해당부분 제거 
            if (CodeConstants.CPN_TP_CD_30.equals(cpnTpCd)) {
                cpRvo.setDsnAmt(cpSvo.getDsnAmt());
            } else {
                cpRvo.setDsnAmt(cpDiscountAmt);
            }

        }

        return cpRvo;
    }

    private StringBuffer getCardPromotionInfo(PromotionSystemConfigDateRVO promo) {
        // 화면에 노출하는 프로모션 시작/종료 날짜
        StringBuffer displayDateTxt = new StringBuffer();
        if (promo.getPromoStartDate() != null && promo.getPromoEndDate() != null) {
            displayDateTxt.append("(");
            displayDateTxt.append(DateUtil.format(promo.getPromoStartDate(), "YYYY"));
            displayDateTxt.append(".");
            displayDateTxt.append(DateUtil.format(promo.getPromoStartDate(), "MM"));
            displayDateTxt.append(".");
            displayDateTxt.append(DateUtil.format(promo.getPromoStartDate(), "dd"));
            displayDateTxt.append("~");
            displayDateTxt.append(DateUtil.format(promo.getPromoEndDate(), "MM"));
            displayDateTxt.append(".");
            displayDateTxt.append(DateUtil.format(promo.getPromoEndDate(), "dd"));
            displayDateTxt.append(")");
        }

        // payco 프로모션 내용 조회 (시작날짜|종료날짜|이벤트내용)
        String[] valArr = promo.getCodeVal().split("\\|");

        if (null != valArr && valArr.length > 0) {
            displayDateTxt.append(" ");
            displayDateTxt.append(StringUtil.unEscapeString(valArr[2]));
        }

        return displayDateTxt;
    }

    @Override
    public String getReOrderSheetType(TempOrderSVO svo) throws RestException {
        return tempOrderMapper.selectReOrderSheetType(svo.getTmpOrdSeq());
    }
    @Override
    public boolean checkPLCYWebMmbrId(TempOrderMastSVO svo) {

        try {

            Map<String, Object> param = new HashMap<String, Object>();
            param.put("clsCdId", CodeConstants.DP_CTL_CLS_CD_PLCY);
            param.put("cdGrpId", CodeConstants.DP_CTL_GRP_PLCY_GFS_TEST_PAY);
            param.put("infoStsCds", Arrays.asList(CodeConstants.YN_Y));

            String webMmbrId = tempOrderMapper.selectWebMmbrId(svo.getCstId());

            if(webMmbrId == null) {
                return false;
            }
//        {"clsCdId":"PLCY","cdGrpId":"GFS_TEST_PAY","cdGrpNm":"기프티쇼 결제 테스트 계정 관리","cdVal":"GfsTestId","cdValNm":"기프티쇼 테스트 ID","dpPrfrRn":null,"infoStsCd":"Y","bscInfo1Val":"dcjh1314","bscInfo2Val":null,"instprId":null,"instDtm":"Fri Nov 07 15:17:53 KST 2025","mdfprId":null,"mdfDtm":"Fri Nov 07 15:17:53 KST 2025"}
            List<DspCommCodeVO> commCode = boCodeDbMapper.selectDspCommInfoList(param);
            if(commCode != null && commCode.size() > 0) {
                String whiteListStr = "";
                for (DspCommCodeVO dspCommCodeVO : commCode) {

                    whiteListStr = dspCommCodeVO.getBscInfo1Val();
                    if(whiteListStr != null && whiteListStr.length() > 0) {
                        List<String> whiteListIds = Arrays.stream(whiteListStr.split(",\\s*"))
                                .map(String::trim)
                                .collect(Collectors.toList());

                        // 2. webMmbrId가 whiteListIds 목록에 포함되어 있는지 확인합니다.
                        boolean isMemberInWhiteList = whiteListIds.contains(webMmbrId);
                        if(!isMemberInWhiteList) {
                            LOG.info("접근불가 ID webMmbrId : {}, isMemberInWhiteList : {}", webMmbrId, isMemberInWhiteList);
                            return false;
                        }

                    }

                }
            }

            return true;

        } catch(Exception e) {
            return true;
        }

    }

}
