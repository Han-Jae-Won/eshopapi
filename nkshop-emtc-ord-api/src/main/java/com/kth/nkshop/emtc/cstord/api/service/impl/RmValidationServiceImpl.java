/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.RmValidationMapper;
import com.kth.nkshop.emtc.cstord.api.service.RmValidationService;
import com.kth.nkshop.emtc.domain.ord.rm.RmProductVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationRVO;
import com.kth.nkshop.emtc.domain.ord.rm.RmValidationSVO;
import com.kth.nkshop.emtc.domain.ord.rm.SaveEcpnLimitVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goodbug
 * @since 2025. 6. 11.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일             수정자     수정내용
 * ----------         ------   -------------------
 * 2025. 6. 11.      goodbug   최초 생성
 * </pre>
 */
@Service
public class RmValidationServiceImpl implements RmValidationService {
	private static final Logger LOG = LoggerFactory.getLogger(RmValidationServiceImpl.class);
	
	@Autowired
	private RmValidationMapper rmValidationMapper;
	
	/**
	 * RM 검증
	 * 결제 시 svo.setMblTelNoList(telNoList)설정필요
	 */
	@Override
	public List<RmValidationRVO> getRmValidationResult(RmValidationSVO svo) throws RestException {
		LOG.info("svo : {}", svo);

		List<RmProductVO> prdList = new ArrayList<RmProductVO>();
		if (svo.getMblTelnoList() != null && svo.getMblTelnoList().size() > 0) {
			for (String mblTelno : svo.getMblTelnoList()) {
				RmProductVO pvo = new RmProductVO();
				pvo.setPrdId(svo.getPrdId());
				pvo.setOrdQty(svo.getOrdQty());
				pvo.setOrdAmt(svo.getOrdAmt());
				pvo.setMblTelno(mblTelno);
				prdList.add(pvo);
			}
		}
		else {
			RmProductVO pvo = new RmProductVO();
			pvo.setPrdId(svo.getPrdId());
			pvo.setOrdQty(svo.getOrdQty());
			pvo.setOrdAmt(svo.getOrdAmt());
			prdList.add(pvo);
		}
		svo.setPrdList(prdList);
		
		return rmValidationMapper.getRmValidationResult(svo);
	}
	
	/**
	 * 계정당 30일 주문일시 갱신
	 * 
	 * @param vo
	 */
	public void insertAccntEcpnPrchLmtX(SaveEcpnLimitVO vo) throws RestException {
		rmValidationMapper.insertAccntEcpnPrchLmtX(vo);
	}
	
	/**
	 * 번호당 주문일시 갱신
	 * 결제시 mblTelnoList 설정 필요
	 * @param vo
	 */
	public void insertMblEcpnPrchLmtX(SaveEcpnLimitVO vo) throws RestException {
		rmValidationMapper.insertMblEcpnPrchLmtX(vo);
	}
	
	/**
	 * 이쿠폰 입력 제한 날짜 입력
	 * 필수입력 cstId, prdId, mblTelnoList, instprId, mdfprId
	 * @param vo
	 * @throws RestException
	 */
	public void insertEcpnPrchLmtX(SaveEcpnLimitVO vo) throws RestException {
		rmValidationMapper.insertAccntEcpnPrchLmtX(vo);
		rmValidationMapper.insertMblEcpnPrchLmtX(vo);
	}
}




















