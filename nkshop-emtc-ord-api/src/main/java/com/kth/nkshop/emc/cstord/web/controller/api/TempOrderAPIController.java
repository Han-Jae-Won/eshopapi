package com.kth.nkshop.emc.cstord.web.controller.api;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.OrderSheetService;
import com.kth.nkshop.emtc.cstord.api.service.TempOrderService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliverFeeSumRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeInfoRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.AccountCheckSVO;
import com.kth.nkshop.emtc.domain.ord.order.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.*;


@RestController("OrdTempOrderAPIController")
@RequestMapping(value = "/web/api/order")
@Api(value = "/web/api/order", description = "주문서API")
public class TempOrderAPIController extends DefaultWebAPIController {
    private final static Logger LOG = LoggerFactory.getLogger(TempOrderAPIController.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.TempOrderAPIController");

    @Autowired
    private OrderSheetService orderSheetService;
    
    @Autowired
    private StaticUrlManager staticUrlManager;
    @Autowired
    private TempOrderService tempOrderService;

    @Autowired
    private CustomerService customerService;



    /**
     * 상품 주문서에 저장
     *
     * @param tempOrderMastSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "상품 주문서에 저장", notes = "상품을 주문서에 저장합니다")
    @RequestMapping(value = "/addTempOrder")
    @ApiResponses({@ApiResponse(code = 200, message = "상품 주문서에 저장")})
    @ResponseBody
    public HashMap<String, Object> addTempOrder(@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        boolean isLogin = checkLogin();

        if(isLogin) {
            CustomerSVO customer = new CustomerSVO();

            customer.setCstId(SessionUtil.getCstId());

            if(customerService.orderLimitCustomerChk(customer)) {
                HashMap<String, Object> returnObj = new HashMap<>();
                returnObj.put("limitCustomer", "Y");
                return returnObj;
            }
        }

        orderLog.info("{} addTempOrder",OrderUtil.getOrderLog(request));
        // 서비스채널 추가 alpha giftishow
        tempOrderMastSVO.setServiceChannel(channel);
        
        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        orderLog.info("sessionCheck  addTempOrder  uri : {}, sessionId : {}, CstIfyVal : {}, ",uri,sessionId,SessionUtil.getCstIfyVal());
        checkValidation(bindingResult);
        OrderUtil.setLoginInfo(tempOrderMastSVO);
        String deviceStr = DeviceUtil.getDevice(request);	// KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리
        
        LOG.info("SessionUtil.getAppCrdLinkYn() addTempOrder:{} " + SessionUtil.getAppCrdLinkYn());
    	LOG.info("SessionUtil.getAppCrdLinkYn() addTempOrder:{} " + SessionUtil.getWithCode());
        for(TempOrderSVO tempOrderSVO : tempOrderMastSVO.getTempOrderSVOS()){

            //allCoId 예외처리 [NKSHOPB2C-22989]
            //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
            tempOrderSVO.setAllCoId(allCoIdExcepHandling(tempOrderSVO.getAllCoId()));

            OrderUtil.setLoginInfo(tempOrderSVO);

            LOG.info(">>>>>>>>>>>>allCoId:{}", tempOrderSVO.getAllCoId());
            
            // 페이북 제휴가 아닌경우 처리  
            if (!staticUrlManager.getPayboocWithCode().equals(tempOrderSVO.getAllCoId())) {
            	if(StringUtils.isBlank(tempOrderSVO.getAllCoId())) {
                	// KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리
                	if(!"APP".equals(deviceStr)) {
                		orderLog.info("not  app : {}, sessionWithCode : {}",DeviceUtil.getDevice(request),StringUtils.defaultString(SessionUtil.getWithCode(),""));
                        //allCoId 예외처리 [NKSHOPB2C-22989]
                        //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
                        tempOrderSVO.setAllCoId(allCoIdExcepHandling(SessionUtil.getWithCode()));
//                		tempOrderSVO.setAllCoId(StringUtils.defaultString(SessionUtil.getWithCode(),""));
                	}
                }
                // APP이 아닌 경우에만 셋팅 되도록 처리
                if(!"APP".equals(deviceStr)) {
                	tempOrderSVO.setAllCoUsrId(StringUtils.defaultString(SessionUtil.getUserNo(),""));
                }
            }
            
        }
        tempOrderMastSVO.setServiceChannel(channel);
        tempOrderMastSVO.setAppKind(DeviceUtil.getAppKind(request));
        tempOrderMastSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        HashMap<String, Object> returnMap = orderSheetService.addTempOrder(tempOrderMastSVO);
        returnMap.put("limitCustomer", "N");

        orderLog.info("{} addTempOrder tmpOrdSeq : {}, tmpVar : {}",OrderUtil.getOrderLog(request),returnMap.get("tmpOrdSeq"),returnMap.get("tmpVar"));

        return returnMap;
    }

    //allCoId 예외처리 [NKSHOPB2C-22989]
    //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
    protected String allCoIdExcepHandling(String _str) {
        try {
            if(_str == null) {
                return "";
            }
            if (_str.length() != 6 || !_str.matches("\\d+")) {
                return "";
            }
        } catch(Exception e) {
            return "";
        }
        return _str;
    }

    /**
     * 기 생성한 임시 주문을 삭제하고 꾸미기 데이터 적용한 임시 주문을 신규 등록 후 주문서 페이지로 이동한다.
     *
     * @param tempOrderMastSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "임시주문서 재등록", notes = "기 생성한 임시 주문을 삭제하고 꾸미기 데이터 적용한 임시 주문을 신규 등록",  response = java.util.HashMap.class)
    @RequestMapping(value = "/addTempOrderGiftishow")
    @ApiResponses(
            {@ApiResponse(code = 200, message = "임시 주문서 재생성",  response =  java.util.HashMap.class )}
    )
    @ResponseBody
    public HashMap<String, Object> addTempOrderGiftishow(@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {

        boolean isLogin = checkLogin();

        if(isLogin) {
            CustomerSVO customer = new CustomerSVO();

            customer.setCstId(SessionUtil.getCstId());

            if(customerService.orderLimitCustomerChk(customer)) {
                HashMap<String, Object> returnObj = new HashMap<>();
                returnObj.put("limitCustomer", "Y");
                return returnObj;
            }
        }

        orderLog.info("{} addTempOrderGiftishow",OrderUtil.getOrderLog(request));

        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        orderLog.info("sessionCheck  addTempOrderGiftishow  uri : {}, sessionId : {}, CstIfyVal : {}, ",uri,sessionId,SessionUtil.getCstIfyVal());
        checkValidation(bindingResult);
        OrderUtil.setLoginInfo(tempOrderMastSVO);
        String deviceStr = DeviceUtil.getDevice(request);	// KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리


        /**
         *  b2c 전시공통정보관리에서 설정한 접근가능한 아이디만 처리 ::
         *  접근불가 아이디로 접근시 throw처리
         *  전시공통정보관리
         *      분류코드 : PLCY
         *      그룹 ID/명 : GFS_TEST_PAY/기프티쇼 결제 테스트 계정 관리
         *      정보 ID/명 : GfsTestId/기프티쇼 테스트 ID
         *
         *      1. 미등록시 전부 정상처리
         *      2. 기본정보1에 값이 없을 경우 전부 정상 처리
         *      3. 기본정보1에 값이 있으면 체크
        if(!tempOrderService.checkPLCYWebMmbrId(tempOrderMastSVO)) {
            throw new RestException("오픈전 기프티쇼 주문을 할 수 없습니다.");
        }
         */

        LOG.info("SessionUtil.getAppCrdLinkYn() addTempOrderGiftishow:{} " + SessionUtil.getAppCrdLinkYn());
        LOG.info("SessionUtil.getAppCrdLinkYn() addTempOrderGiftishow:{} " + SessionUtil.getWithCode());

        for(TempOrderSVO tempOrderSVO : tempOrderMastSVO.getTempOrderSVOS()){

            //allCoId 예외처리 [NKSHOPB2C-22989]
            //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
            tempOrderSVO.setAllCoId(allCoIdExcepHandling(tempOrderSVO.getAllCoId()));


            OrderUtil.setLoginInfo(tempOrderSVO);
            LOG.info(">>>>>>>>>>>>allCoId:{}", tempOrderSVO.getAllCoId());

            // 페이북 제휴가 아닌경우 처리
            if (!staticUrlManager.getPayboocWithCode().equals(tempOrderSVO.getAllCoId())) {
                if(StringUtils.isBlank(tempOrderSVO.getAllCoId())) {
                    // KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리
                    if(!"APP".equals(deviceStr)) {
                        orderLog.info("not  app : {}, sessionWithCode : {}",DeviceUtil.getDevice(request),StringUtils.defaultString(SessionUtil.getWithCode(),""));
                        //allCoId 예외처리 [NKSHOPB2C-22989]
                        //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
                        tempOrderSVO.setAllCoId(allCoIdExcepHandling(SessionUtil.getWithCode()));
                    }
                }
                // APP이 아닌 경우에만 셋팅 되도록 처리
                if(!"APP".equals(deviceStr)) {
                    tempOrderSVO.setAllCoUsrId(StringUtils.defaultString(SessionUtil.getUserNo(),""));
                }
            }

        }

        tempOrderMastSVO.setServiceChannel(channel);
        tempOrderMastSVO.setAppKind(DeviceUtil.getAppKind(request));
        tempOrderMastSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));

        HashMap<String, Object> returnMap;

        //나에게 주문하기시에는 세션값으로 GiftiOrder값을 생성한다.
        //디폴트 선물하기로..
        String getGiftishowTempOrderType = tempOrderMastSVO.getGiftishowTempOrderType() == null ? "10" :  tempOrderMastSVO.getGiftishowTempOrderType();
        if( CodeConstants.GFTS_TEMP_ORDER_TYPE_10.equals(getGiftishowTempOrderType) ) { //상품상세 - 주문하기
            returnMap = orderSheetService.addTempOrder(tempOrderMastSVO);
        } else if( CodeConstants.GFTS_TEMP_ORDER_TYPE_20.equals(getGiftishowTempOrderType) ) { //상품상세 - 나에게보내기
            GiftiOrderSVO giftiOrder = new GiftiOrderSVO();
            GiftiOrderSVO.GiftiReceiver receiver = new GiftiOrderSVO.GiftiReceiver();
            receiver.setName(SessionUtil.getCstNm());
            //receiver.setPhoneNumber(SessionUtil.getCstPhone());
            receiver.setPhoneNumber(SessionUtil.getCrtftelno());

            giftiOrder.setSendType("giftshow");
            giftiOrder.setSender("");
            giftiOrder.setSenderNum(CodeConstants.GFTS_MMS_SENDER_DEFAULT_NO);
            giftiOrder.setReservationYn(CodeConstants.YN_N);
            giftiOrder.setReceivers(new ArrayList<>(Arrays.asList(receiver)));
            tempOrderMastSVO.setGiftiOrder(giftiOrder);

            returnMap = orderSheetService.addTempOrderGiftishow(tempOrderMastSVO);
        } else if( CodeConstants.GFTS_TEMP_ORDER_TYPE_30.equals(getGiftishowTempOrderType) ) { //꾸미기 후 주문서 진입
            returnMap = orderSheetService.addTempOrderGiftishow(tempOrderMastSVO);
        } else {
            throw new RestException("가주문 주문 타입이 잘못 설정 되었습니다.");
        }

        returnMap.put("limitCustomer", "N");

        orderLog.info("{} addTempOrderGiftishow tmpOrdSeq : {}, tmpVar : {}",OrderUtil.getOrderLog(request),returnMap.get("tmpOrdSeq"),returnMap.get("tmpVar"));

        return returnMap;
    }

    /**
     * 배송비 조회
     *
     * @param deliveryFeeSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "배송지별 전체배송비 정책 조회", notes = "상품의 배송지별 전체배송비 정책을 조회 합니다.", response = DeliverFeeSumRVO.class)
    @RequestMapping(value = "/findDeliveryFeeSumList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "배송비 정책 조회", response = DeliverFeeSumRVO.class)
    })
    @ResponseBody
    public DeliverFeeSumRVO getDeliveryFee(@Valid @RequestBody DeliveryFeeSVO[] deliveryFeeSVO, BindingResult bindingResult,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} getDeliveryFee",OrderUtil.getOrderLog(request));

        checkValidation(bindingResult);
        if ("EC".equals(DeviceUtil.getDevice(request))) {
        	OrderUtil.setEcLoginInfo(deliveryFeeSVO);
        }
        else {
        	OrderUtil.setMcLoginInfo(deliveryFeeSVO);
        }
        return orderSheetService.findDeliveryFeeSumList(deliveryFeeSVO);
    }


    /**
     * 주문서 할부 개월수 조회
     *
     * @param orderinttMms
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "할부 개월수 조회", notes = "할부 개월수 조회합니다.", response = OrderInttMmsCardCodeRVO[].class)
    @RequestMapping(value = "/findInttMms")
    @ApiResponses({@ApiResponse(code = 200, message = "할부 개월수 조회", response = OrderInttMmsCardCodeRVO[].class)})
    @ResponseBody
    public List<OrderInttMmsCardCodeRVO> findInttMms(@Valid @RequestBody OrderInttMmsSVO orderinttMms,HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        checkLogin();
        orderLog.info("{} findInttMms",OrderUtil.getOrderLog(request));
        orderinttMms.setServiceChannel(channel);
        orderinttMms.setAppKind(DeviceUtil.getAppKind(request));
        orderinttMms.setDeviceType(DeviceUtil.getDeviceDetail(request));
        return orderSheetService.findOrderInttMms(orderinttMms);
    }


    /**
     * 주문서 금액 계산
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문서 금액 계산", notes = "주문서 금액 계산을 조회합니다..",  response = OrderSheetRVO.class)
    @RequestMapping(value = "/findOrderSheetAmt")
    @ApiResponses(
            {@ApiResponse(code = 200, message = "주문서금액계산 조회",  response =  OrderSheetRVO.class )}
    )
    @ResponseBody
    public OrderSheetRVO findOrderSheetAmt(@Valid @RequestBody OrderSheetSVO orderSheetSVO,HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        boolean isLogin = checkLogin();
        orderLog.info("{} findOrderSheetAmt",OrderUtil.getOrderLog(request));
        //KSHOPSR-1227 EC, MC 인지 파악후 그에 맞는 ordMdaTpCd 셋팅 
        String isEc = DeviceUtil.getDevice(request);
        if (CodeConstants.EC.equals(isEc)) {
            OrderUtil.setEcLoginInfo(orderSheetSVO);
        } else {
            OrderUtil.setMcLoginInfo(orderSheetSVO);
        }
        if (isLogin) {
        	orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        }
        orderSheetSVO.setServiceChannel(channel);
        orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
        orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));

        OrderSheetRVO orderSheet = orderSheetService.findOrderSheetAmt(orderSheetSVO, isLogin, isEc);
        orderSheet.setTmpOrdSeq(orderSheetSVO.getTmpOrdSeq());


        if(!CodeConstants.YN_Y.equals(SessionUtil.getUmmryn())) {      //미통합회원
            //orderSheet.setUsePssPnAmt(BigDecimal.ZERO);
            orderSheet.setUsePssAlphaPnAmt(BigDecimal.ZERO);
            //orderSheet.setTotalPnAlwnAmt(BigDecimal.ZERO);
        }


        // 1. as-is 일시불 할인 금액 변경시 배송비 쿠폰 할인금액 셋팅 안되는 버그 수정 
        // 2. to-be에서 orderSheetSelectCouponList가 필요하여 해당 부분 추가 
        orderSheet.setTotalDeliveryFee(orderSheetSVO.getTotalDeliveryFee());
        orderSheetService.setOnlyAutoCouponAmt(orderSheet, orderSheetSVO.getTmpOrdSeq());

        return orderSheet;
    }
    
    /**
     * 비회원 환불계좌 인증하기
     *
     * @param accountCheckSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "비회원 환불계좌 인증", notes = "비회원 환불계좌를 인증합니다.")
    @RequestMapping(value = "/accountCheck")
    @ApiResponses({@ApiResponse(code = 200, message = "비회원 환불계좌 인증")})
    @ResponseBody
    public RestResponse<?> accountCheck(@Valid @RequestBody AccountCheckSVO accountCheckSVO,HttpServletRequest request) throws RestException {
        checkLogin();
        orderLog.info("{} accountCheck",OrderUtil.getOrderLog(request));

        return orderSheetService.accountCheck(accountCheckSVO, request);
    }
    
    /**
     * 개인통관부호 유효성체크
     * 
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "개인통관부호 유효성 체크", notes = "개인통관부호의 유효성을 체크합니다.")
    @RequestMapping(value = "/checkIndvIhrtCuclMark/{indvIhrtCuclMark}/{custNm}/{custPhone}", method = RequestMethod.GET)
    @ApiResponses({@ApiResponse(code = 200, message = "개인통관부호 유효성 체크 결과")})
    @ResponseBody
    public RestResponse<?> checkIndvIhrtCuclMark(@PathVariable(value="indvIhrtCuclMark") String indvIhrtCuclMark
            ,@PathVariable(value="custNm") String custNm
            , @PathVariable(value="custPhone") String custPhone
            , HttpServletRequest request
            ) throws RestException{
        CustomerSVO svo = new CustomerSVO();
        if(StringUtils.isNotBlank(indvIhrtCuclMark) && StringUtils.isNotBlank(custNm) && StringUtils.isNotBlank(custPhone)) {
            svo.setIndvIhrtCuclMark(indvIhrtCuclMark);
            svo.setCustNm(custNm);
            svo.setCustPhone(custPhone);
        } else {
            throw new RestException(HttpStatus.BAD_REQUEST, "개인통관고유부호를 입력해 주세요.");
        }
        
        return orderSheetService.checkIndvIhrtCuclMark(svo);
    }
    
    /**
     * 선물하기 임시 주문서 생성 
     * 
     * @param 
     * @return 
     * @exception
     */
    @ApiOperation(value = "선물하기 임시 주문서 생성", notes = "선물하기 임시 주문서를 생성합니다.")
    @RequestMapping(value = "/present/addTempOrder")
    @ApiResponses({@ApiResponse(code = 200, message = "임시 주문서 생성 결과")})
    @ResponseBody
    public HashMap<String, Object> presentAddTempOrder(@Valid @RequestBody TempOrderMastSVO tempOrderMastSVO, BindingResult bindingResult, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        boolean isLogin = checkLogin();

        if(isLogin) {
            CustomerSVO customer = new CustomerSVO();

            customer.setCstId(SessionUtil.getCstId());

            if(customerService.orderLimitCustomerChk(customer)) {
                HashMap<String, Object> returnObj = new HashMap<>();
                returnObj.put("limitCustomer", "Y");
                return returnObj;
            }
        }

        orderLog.info("{} addTempOrder",OrderUtil.getOrderLog(request));

        String uri =  request.getRequestURI();
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        orderLog.info("sessionCheck  addTempOrder  uri : {}, sessionId : {}, CstIfyVal : {}, ",uri,sessionId,SessionUtil.getCstIfyVal());
        checkValidation(bindingResult);
        OrderUtil.setLoginInfo(tempOrderMastSVO);
        String deviceStr = DeviceUtil.getDevice(request);	// KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리

        for(TempOrderSVO tempOrderSVO : tempOrderMastSVO.getTempOrderSVOS()){
            tempOrderSVO.setAllCoId(allCoIdExcepHandling(tempOrderSVO.getAllCoId()));

            OrderUtil.setLoginInfo(tempOrderSVO);
            if(StringUtils.isBlank(tempOrderSVO.getAllCoId())) {
            	// KSHOPSR-1331 APP인 경우 session withCode 사용 안함 처리
            	if(!"APP".equals(deviceStr)) {
            		orderLog.info("not  app : {}, sessionWithCode : {}",DeviceUtil.getDevice(request),StringUtils.defaultString(SessionUtil.getWithCode(),""));
                    //allCoId 예외처리 [NKSHOPB2C-22989]
                    //6자리가 아니거나, 숫자가 아닌 값이 들어오면 null로 치환
                    tempOrderSVO.setAllCoId(allCoIdExcepHandling(SessionUtil.getWithCode()));
            	}
            }
            // APP이 아닌 경우에만 셋팅 되도록 처리
            if(!"APP".equals(deviceStr)) {
            	tempOrderSVO.setAllCoUsrId(StringUtils.defaultString(SessionUtil.getUserNo(),""));
            }
        }
        tempOrderMastSVO.setServiceChannel(channel);
        tempOrderMastSVO.setAppKind(DeviceUtil.getAppKind(request));
        tempOrderMastSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        HashMap<String, Object> returnMap = orderSheetService.presentAddTempOrder(tempOrderMastSVO);
        returnMap.put("limitCustomer", "N");

        orderLog.info("{} addTempOrder tmpOrdSeq : {}, tmpVar : {}",OrderUtil.getOrderLog(request),returnMap.get("tmpOrdSeq"),returnMap.get("tmpVar"));

        return returnMap;
    }
    

    /**
     * 적용가능한 중복 쿠폰 리스트 조회 
     *
     * @param orderSheetSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "적용가능한 중복 쿠폰 리스트 조회", notes = "적용가능한 중복 쿠폰 리스트를 조회합니다.", response = OrderMyDupCouponListRVO.class)
    @RequestMapping(value = "/applyDupCouponList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록", response = OrderMyDupCouponListRVO.class)})
    @ResponseBody
    public OrderMyDupCouponListRVO applyCouponList(@Valid @RequestBody TempOrderSelectCouponSVO svo, HttpServletRequest request) throws RestException {
        checkLogin();
        LOG.info("{} applyDupCouponList",OrderUtil.getOrderLog(request));
        
        svo.setCstId(SessionUtil.getCstId());
        
        String isEc = DeviceUtil.getDevice(request);
        if (CodeConstants.EC.equals(isEc)) {
            OrderUtil.setEcLoginInfo(svo);
        } else {
            OrderUtil.setMcLoginInfo(svo);
        }
        
        return orderSheetService.applyDupCouponList(svo);
    }
    
    
    /**
     * KSHOPSR-9229 주문서페이지 옵션변경처리
     * @param svoList
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "주문서페이지 옵션변경처리", notes = "주문서페이지에서 옵션변경을 처리합니다.", response = boolean.class)
    @RequestMapping(value = "/modifyPrdOption", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "처리결과", response = boolean.class)})
    @ResponseBody
    public boolean modifyPrdOption(@Valid @RequestBody List<TempOrderSVO> svoList, HttpServletRequest request) throws RestException{


        boolean isLogin = checkLogin();
        String deviceType = DeviceUtil.getDevice(request);
        String cstId = isLogin ? SessionUtil.getCstId() : null;

        for (TempOrderSVO svo : svoList) {
            if(isLogin){
                svo.setCstId(cstId);
            } else {
                svo.setCstIfyVal(svo.getCstIfyVal());
            }

            if (CodeConstants.EC.equals(deviceType)) {
                OrderUtil.setEcLoginInfo(svo);
            } else {
                OrderUtil.setMcLoginInfo(svo);
            }

            boolean result = orderSheetService.modifyPrdOption(svo);
            if (!result) {
                return false;
            }
        }

        return true;
    }


    /**
     * KSHOPSR-9229 다시주문하기 주문타입
     * @param svoList
     * @param request
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "다시주문하기 주문타입 조회", notes = "주문처리 중 에러 발생시 다시 주문 버튼 처리")
    @RequestMapping(value = "/findReOrderSheetType", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "처리결과")})
    @ResponseBody
    public Map<String, Object> findReOrderSheetType( @RequestBody TempOrderSVO svo, HttpServletRequest request) throws RestException{

        LOG.info("{} findReOrderSheetType {} ",OrderUtil.getOrderLog(request), svo);

        if(svo.getTmpOrdSeq() == null || svo.getTmpOrdSeq().isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            throw new RestException("임시주문번호가 누락 되었습니다.");
        }

        return orderSheetService.getReOrderSheetType(svo);

    }



}
