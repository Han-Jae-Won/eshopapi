package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.CodeService;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DlvCsHolidayMessageRVO;


@Service
public class CodeServiceImpl implements CodeService{
	private static final Logger LOG = LoggerFactory.getLogger(CodeServiceImpl.class);
    @Autowired
    private OrderMapper orderMapper;
    
    @Override
    public List<CommCodeVO> selectBOCodeInfo(CommCodeVO svo) throws RestException {
    	// 새벽배송 상품 조회 
    	return orderMapper.selectBOCodeInfo(svo);
    }
    
    @Override
    public DlvCsHolidayMessageRVO selectDlvCsHolidayMessage(List<String> prdList) throws RestException {
    	
    	List<DlvCsHolidayMessageRVO> dlvHolidayCodeList = orderMapper.selectDlvCsHolidayMessage(prdList);
    	DlvCsHolidayMessageRVO rvo = new DlvCsHolidayMessageRVO();
    	int dlvCodeCJCnt = 0;
    	
    	if (dlvHolidayCodeList != null && dlvHolidayCodeList.size() > 0) {
    		dlvCodeCJCnt = dlvHolidayCodeList.get(0).getDlvCodeCJCnt();
    		rvo.setDlvCodeCJCnt(dlvCodeCJCnt);
    		
    		for (DlvCsHolidayMessageRVO mrvo : dlvHolidayCodeList) {
    			if ("DLV_CLL_MSG_CHG_AP_YN".equals(mrvo.getCodeGrpId())) { // 배송/회수 메시지 변경여부
    				rvo.setDlvCllMsgChgApYn(mrvo.getCode());
    			} else if ("DLV_MSG_HOLIDAYS_AP_YN".equals(mrvo.getCodeGrpId())) { // 배송메시지연휴적용여부
    				rvo.setDlvMsgHolidaysApYn(mrvo.getCode());
    			} else if ("CLL_MSG_HOLIDAYS_AP_YN".equals(mrvo.getCodeGrpId())) { // 회수메시지연휴적용여부
    				rvo.setCllMsgHolidaysApYn(mrvo.getCode());
    			} else if ("DLV_MSG_HOLIDAYS_PHRS_CNN".equals(mrvo.getCodeGrpId())) { // 배송메시지연휴문구내용
    				rvo.setDlvMsgHolidaysPhrsCnn(mrvo.getCodeNm());
    			} else if ("CLL_MSG_HOLIDAYS_PHRS_CNN".equals(mrvo.getCodeGrpId())) { // 회수메시지연휴문구내용	
    				rvo.setCllMsgHolidaysPhrsCnn(mrvo.getCodeNm());
    			} else if ("CLL_MSG_COMMON_PHRS_CNN".equals(mrvo.getCodeGrpId())) { // 회수메시지일반문구내용
    				rvo.setCllMsgCommonPhrsCnn(mrvo.getCodeNm());
    			}
    		}
    	}
    	
    	rvo.setDlvHolidayMsgYn(false);
    	rvo.setCsHolidayMsgYn(false);
    	rvo.setCsMsg(rvo.getCllMsgCommonPhrsCnn());
    	
    	// 메시지 변경 적용인경우 연휴메시지 처리
    	// 장바구니주문(센터배송상품 + 센터배송외 상품)인경우 연휴메시지 적용 
    	// 센터배송상품인경우에는 일반배송예정일 조회 
    	if (CodeConstants.YN_Y.equals(rvo.getDlvCllMsgChgApYn()) && prdList.size() != dlvCodeCJCnt) {
			// 배송메시지 연휴 적용여부 
			if (CodeConstants.YN_Y.equals(rvo.getDlvMsgHolidaysApYn())) {
				rvo.setDlvHolidayMsgYn(true);
			}
			
			// 회수 메시지 연휴 적용여부 
			if (CodeConstants.YN_Y.equals(rvo.getCllMsgHolidaysApYn())) {
				rvo.setCsHolidayMsgYn(true);
				rvo.setCsMsg(rvo.getCllMsgHolidaysPhrsCnn());
			}
		}
		
		return rvo;
	}
}
