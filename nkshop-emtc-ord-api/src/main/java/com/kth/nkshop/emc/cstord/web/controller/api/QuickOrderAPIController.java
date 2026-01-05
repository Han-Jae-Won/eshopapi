package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.OrderUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.QuickOrderService;
import com.kth.nkshop.emtc.domain.alphaPay.QuickAlphaPayInfoRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 바로구매 클릭 시 케이스별로 노출하는 퀵주문
 *
 * @author mih
 * @since 2025. 1. 17.
 * @version 1.0.0
 * @see
 *
 * <pre>
 * << 개정이력(Modification information) >>
 *
 * 수정일                          수정자               수정내용
 * ------------- --------- ------------
 * 2025. 1. 17.      mih    최초작성
 * </pre>
 */
@RestController("QuickOrderAPIController")
@RequestMapping(value = "/web/api/quickOrder")
@Api(value = "/web/api/quickOrder", description = "퀵주문 API")
public class QuickOrderAPIController extends DefaultWebAPIController {
    private static final Logger LOG = LoggerFactory.getLogger(QuickOrderAPIController.class);

    @Autowired
    private QuickOrderService quickOrderService;

    /**
     * 퀵주문 정보 조회
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "퀵주문 정보 조회", notes = "퀵주문 정보를 조회합니다", response = TempOrderSaveSVO.class)
    @RequestMapping(value = "/info")
    @ApiResponses({
            @ApiResponse(code = 200, message = "조회결과", response = TempOrderSaveSVO.class)
    })
    @ResponseBody
    public TempOrderSaveSVO quickOrderInfo(@Valid @RequestBody OrderSheetSVO orderSheetSVO, HttpServletRequest request, BindingResult bindingResult, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        checkValidation(bindingResult);

        boolean checkLogin = checkLogin();        
        
        //KSHOPSR-1227 EC, MC 인지 파악후 그에 맞는 ordMdaTpCd 셋팅
        String isEc = DeviceUtil.getDevice(request);
        String acpWapTpCd = "03";
        if (CodeConstants.EC.equals(isEc)) {
            OrderUtil.setEcLoginInfo(orderSheetSVO);
            acpWapTpCd = "04";
        } else {
            OrderUtil.setMcLoginInfo(orderSheetSVO);
        }

        OrderUtil.setLoginInfo(orderSheetSVO);
        orderSheetSVO.setAcpWapTpCd(acpWapTpCd);

        if(!checkLogin){
            // 미로그인 상태인경우 퀵결제 가능여부 false로 처리
            TempOrderSaveSVO rvo = new TempOrderSaveSVO();
            QuickAlphaPayInfoRVO payrvo = new QuickAlphaPayInfoRVO();
            payrvo.setQuickPayPssYn(false);
            rvo.setAlphaPayInfo(payrvo);

            return rvo;
        }
        orderSheetSVO.setServiceChannel(channel);
        orderSheetSVO.setAppKind(DeviceUtil.getAppKind(request));
        orderSheetSVO.setDeviceType(DeviceUtil.getDeviceDetail(request));
        orderSheetSVO.setCstGdTpCd(SessionUtil.getCstGdTpCd());

        TempOrderSaveSVO tmpSvo = quickOrderService.getQuickOrderInfo(orderSheetSVO, checkLogin, request);

        return tmpSvo;
    }

    /**
     * 퀵주문 마스킹 해제된 배송지 목록 조회
     *
     * @param
     * @return
     * @exception
     */
    @ApiOperation(value = "퀵주문서 마스킹 해제된 배송지 목록조회", notes = "퀵주문서 마스킹 해제된 배송지 목록조회합니다.", response = CustomerDeliveryAddressDetailRVO.class, responseContainer = "List")
    @RequestMapping(value = "/quickPayDlvrAddr")
    @ApiResponses({
            @ApiResponse(code = 200, message = "조회결과", response = CustomerDeliveryAddressDetailRVO.class, responseContainer = "List")
    })
    @ResponseBody
    public List<CustomerDeliveryAddressDetailRVO> quickPayDlvrAddr(@RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        List<CustomerDeliveryAddressDetailRVO> rvo = null;
        String cstId = "";

        boolean checkLogin = checkLogin();

        if(checkLogin){
            cstId = SessionUtil.getCstId();
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("cstId", cstId);
            rvo = quickOrderService.quickPayDlvrAddr(map);
        }
        return rvo;
    }
}
