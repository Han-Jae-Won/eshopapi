package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;

import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.ord.quickOrder.QuickOrderInfoRVO;

public interface QuickOrderService {

	QuickOrderInfoRVO getQuickOrderInfo(@Valid Map<String, Object> requestMap);

	List<CustomerDeliveryAddressDetailRVO> quickPayDlvrAddr(@Valid Map<String, Object> requestMap);
}
