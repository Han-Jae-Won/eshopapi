package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;

import javax.servlet.http.HttpServletRequest;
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
public interface QuickOrderService {
    /**
     * 퀵주문 정보 조회
     *
     * @param
     * @return
     * @exception
     */
    TempOrderSaveSVO getQuickOrderInfo(OrderSheetSVO svo, boolean checkLogin, HttpServletRequest request) throws RestException;

    /**
     * 퀵주문 마스킹 해제된 배송지 목록 조회
     *
     * @param
     * @return
     * @exception
     */
    List<CustomerDeliveryAddressDetailRVO> quickPayDlvrAddr(Map<String, Object> map) throws RestException;
}
