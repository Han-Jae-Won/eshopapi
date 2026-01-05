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
package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.util.*;
import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.dsp.api.dao.dspdbwritable.MobileLiveBroadcastNotificationHistoryWritableMapper;
import com.kth.nkshop.emtc.dsp.api.model.MobileLiveNtfcResult;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.BroadcastNotificationMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.BroadcastNotificationService;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 20.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 20.  goldfish  최초 생성
 * </pre>
 */
@Service
@RequiredArgsConstructor
public class BroadcastNotificationServiceImpl implements BroadcastNotificationService{
	@SuppressWarnings("unused")
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastNotificationServiceImpl.class);
	
	public static final String CUSTOMER_SMS_SENDER = "18998869";
    public static final String CUSTOMER_SMS_TEMPLATE_NO = "0154";
    public static final String CUSTOMER_SMS_TEMPLATE_NAME = "KT알파 쇼핑 수신여부 발송";
	final String DEFAULT_INSTPR_ID = "EMC-API";

	private final RestTemplate restTemplate;
	
	final BroadcastNotificationMainDbMapper broadcastNotificationMainDbMapper;
	final MobileLiveBroadcastNotificationHistoryWritableMapper mobileLiveBroadcastNotificationHistoryWritableMapper;
	
	/* Api 호출 URL */
    @Value("${api.bo.url}")
    private String boApiUrl;
    
	@Override
	public BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn(String cstId, String prdId) throws RestException {
		return broadcastNotificationMainDbMapper.selectbroadcastNtfcAlreadyAddYn(cstId, prdId);
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public String addBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException {
		svo.setMblTelno(broadcastNotificationMainDbMapper.selectCstMblTelno(svo.getCstId()));
		if(StringUtil.isEmpty(svo.getUseYn()) || !"N".equals(svo.getUseYn()))
			svo.setUseYn("Y");	//사용여부
		String smsYn = broadcastNotificationMainDbMapper.selectSmsRcvYn(svo.getCstId());	// 현재 광고성 SMS 수신 여부 설정 상태
		String brdNtfcSeq = broadcastNotificationMainDbMapper.selectBrdNtfCSeq(svo.getCstId());
		svo.setBrdNtfcCtlSeq(brdNtfcSeq);

		if(broadcastNotificationMainDbMapper.insertBroadcastNtfc(svo) > 0) {
			if("Y".equals(svo.getSmsRcvYn()) && !svo.getSmsRcvYn().equals(smsYn)) {
				// 기존에 광고성 SMS 수신 안하고 있던 상태에서 광고성 수신 하기로 변경한 경우 광고성SMS 수신 동의 SMS 발송
	            if(broadcastNotificationMainDbMapper.updateCustomerSmsReceiveYn(svo) > 0) {
	                sendSms(svo.getMblTelno(), "광고성SMS 수신동의");
	            }
	        }
		    return brdNtfcSeq;
		}else {
			// ???
		    return null;
		}
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int modifyBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException {
		String smsYn = broadcastNotificationMainDbMapper.selectSmsRcvYn(svo.getCstId());

		if(broadcastNotificationMainDbMapper.updateBroadcastNtfc(svo) > 0) {
			if(!svo.getSmsRcvYn().equals(smsYn)) {
				if(broadcastNotificationMainDbMapper.updateCustomerSmsReceiveYn(svo) > 0) {
					sendSms(svo.getMblTelno(), "광고성SMS 수신동의");
				}
			}
			return 1;
		}else {
			return 0;
		}
	}
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int removeBroadcastNtfc(BroadcastNotificationRemoveSVO listSvo) throws RestException {
		return broadcastNotificationMainDbMapper.deleteBroadcastNtfc(listSvo);
	}

	@SuppressWarnings("unchecked")
    public Boolean sendSms(String phoneNo, String sendText) throws RestException {
        boolean                         status      = false;
        Map<String, Object>             resultMap   = new HashMap<>();
        HttpServletRequest              request      = CommonUtil.getHttpServletRequest();
        String                          strInstId    = (request != null && "EC".equals(DeviceUtil.getDevice(request))) ? "EC" : "MC";
        String activeProfile = CommonUtil.nvl(System.getProperty("spring.profiles.active"));
        
        if (activeProfile.contentEquals("local")
                || activeProfile.contentEquals("tb")
        ) {
            return false;
        }
        if (StringUtils.isEmpty(phoneNo) || StringUtils.isEmpty(sendText)) {
            return false;
        }
        
        try {
            MultiValueMap<String, Object> mvMap = new LinkedMultiValueMap<String, Object>();
            
            Calendar cal = Calendar.getInstance();
            StringBuilder todayText = new StringBuilder("");
            todayText.append(Integer.toString(cal.get(Calendar.YEAR)));
            todayText.append("년 ");
            todayText.append(Integer.toString(cal.get(Calendar.MONTH)+1));
            todayText.append("월 ");
            todayText.append(Integer.toString(cal.get(Calendar.DAY_OF_MONTH)));
            todayText.append("일");

            mvMap.add("MSG_TMPL_SEQ",    CUSTOMER_SMS_TEMPLATE_NO); // 인증 문자 메시지 템플릿
            mvMap.add("MSG_TMPL_NM",     CUSTOMER_SMS_TEMPLATE_NAME);
            mvMap.add("CALLBACK",        CUSTOMER_SMS_SENDER);
            mvMap.add("PHONE",           phoneNo);
            mvMap.add("MSG",             "[KT알파 쇼핑]" + todayText.toString() + " 요청하신 " + sendText + "가 정상적으로 처리되었습니다.");
            mvMap.add("INSTPR_ID",       strInstId);
            mvMap.add("MDFPR_ID",        strInstId);
            
            resultMap = restTemplate.postForObject(boApiUrl + "/message/workMsgSend", mvMap, Map.class);
            
            if (resultMap != null) {
                LOG.info("resultMap.get(success) : " + resultMap.get("success"));
                LOG.info("resultMap.get(errMessage) : " + resultMap.get("errMessage"));
            }

            if (resultMap != null && resultMap.get("success") != null && "true".equals(resultMap.get("success").toString())) {
                status = true;
            } 
        } catch (Exception e) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.toString());
        }
        return status;
    }
	
	@Override
	public PagingVO<BroadcastNotificationRVO> findBroadcastNtfc(BroadcastNotificationSVO svo) throws RestException {
		if("02".equals(svo.getBrdNtfcInstTpCd())) { // PGM 방송알림 조회 포함인 경우
			PagingVO<BroadcastNotificationRVO> pagingVo = new PagingVO<>(svo, broadcastNotificationMainDbMapper.selectBroadcastNtfcWithPgmCnt(svo));
			pagingVo.setList(broadcastNotificationMainDbMapper.selectBroadcastNtfcWithPgm(svo));
			return pagingVo;
		} else {	// 상품 방송알림만 조회
			PagingVO<BroadcastNotificationRVO> pagingVo = new PagingVO<>(svo, broadcastNotificationMainDbMapper.selectBroadcastNtfcCnt(svo));
			pagingVo.setList(broadcastNotificationMainDbMapper.selectBroadcastNtfc(svo));
			return pagingVo;
		}
	}
	
	@Override
	public BroadcastNotificationRVO findBroadcastNtfcDetail(BroadcastNotificationDetailSVO svo) throws RestException {
		if("02".equals(svo.getBrdNtfcInstTpCd())) { // PGM 방송알림 조회 포함인 경우
			return broadcastNotificationMainDbMapper.selectBroadcastNtfcWithPgmDetail(svo);			
		} else {
			return broadcastNotificationMainDbMapper.selectBroadcastNtfcDetail(svo);
		}
	}

	@Override
	public BroadcastNotificationSaveSVO findMobileLiveNtfcAlreadyAddYn(String cstId, String schdSeq) throws RestException {
		return broadcastNotificationMainDbMapper.selectMobileLiveNtfcAlreadyAddYn(cstId, schdSeq);
	}
	
	@Override
	public BroadcastNotificationSaveSVO findMobileLiveNtfcAllAddYn(String cstId) throws RestException {
		return broadcastNotificationMainDbMapper.selectMobileLiveNtfcAllAddYn(cstId);
	}

	@Override
	public BroadcastNotificationSaveSVO findMobileLiveNtfcAddYn(String cstId, String brdNtfcCtlSeq, String schdSeq)
			throws RestException {
		return broadcastNotificationMainDbMapper.selecMobileLiveNtfcAddYn(cstId,brdNtfcCtlSeq,schdSeq);
	}

	@Override
	public List<String> findMobileLiveNtfcList(String cstId) throws RestException {
		return broadcastNotificationMainDbMapper.selectMobileLiveNtfcList(cstId);
	}

	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public MobileLiveNtfcResult addMobileLiveNtfc(BroadcastNotificationSaveSVO svo) throws Exception	{
		RestResponse<String> restResponse = new RestResponse<String>();
		List<Map.Entry<String, Object>> history = new LinkedList<>();

		final String schdSeq = svo.getSchdSeq();
		final String cstId = svo.getCstId();

		BroadcastNotificationSaveSVO findMobileLiveNtfcAlreadyAddYn = findMobileLiveNtfcAllAddYn(cstId);
		if("ALL".equals(schdSeq)) {
			if(findMobileLiveNtfcAlreadyAddYn != null) {
				// 모든 방송 알림 받기가 이미 등록돼 있는데 또 다시 모든 방송 알림 받겠다고 하면...
				restResponse.setResultCode(HttpStatus.OK.toString());
				restResponse.setResultMessage("정상적으로 처리되었습니다.");
				restResponse.setData(findMobileLiveNtfcAlreadyAddYn.getBrdNtfcCtlSeq());
				return new MobileLiveNtfcResult(restResponse);
			}
		} else {
			// 전체 방송알림의 경우
			if(findMobileLiveNtfcAlreadyAddYn != null) {
				// 편성표 별 삭제 데이터 존재 여부 확인
				findMobileLiveNtfcAlreadyAddYn = findMobileLiveNtfcAddYn(svo.getCstId(), null, schdSeq);
				// 삭제 데이터 있을때
				if(findMobileLiveNtfcAlreadyAddYn != null) {
					BroadcastNotificationRemoveSVO rsvo = new BroadcastNotificationRemoveSVO();
					rsvo.setCstId(svo.getCstId());
					rsvo.setBrdNtfcCtlSeq(findMobileLiveNtfcAlreadyAddYn.getBrdNtfcCtlSeq());
					history.add(new AbstractMap.SimpleEntry<>("D", rsvo));
					if (broadcastNotificationMainDbMapper.deleteMobileLiveNtfc(rsvo) > 0) {
						restResponse.setResultCode(HttpStatus.OK.toString());
						restResponse.setResultMessage("정상적으로 처리되었습니다.");
						return new MobileLiveNtfcResult(restResponse, history);
					}else {
						restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
						restResponse.setResultMessage("처리되지 않았습니다.");
						return new MobileLiveNtfcResult(restResponse, history);
					}
					// 삭제 데이터가 없을때
				} else {
					restResponse.setResultCode(HttpStatus.OK.toString());
					restResponse.setResultMessage("정상적으로 처리되었습니다.");
					return new MobileLiveNtfcResult(restResponse, history);
				}
			} else {
				findMobileLiveNtfcAlreadyAddYn = findMobileLiveNtfcAlreadyAddYn(svo.getCstId(), schdSeq);
				if(findMobileLiveNtfcAlreadyAddYn == null) {
					restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
					restResponse.setResultMessage("존재하지 않는 라이브방송입니다.");
					return new MobileLiveNtfcResult(restResponse);
				}
				if(!StringUtil.isEmpty(findMobileLiveNtfcAlreadyAddYn.getExistYn()) && findMobileLiveNtfcAlreadyAddYn.getExistYn() > 0) {
//		        	restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
//					restResponse.setResultMessage("이미 등록된 라이브방송입니다.");
					restResponse.setResultCode(HttpStatus.OK.toString());
					restResponse.setResultMessage("정상적으로 처리되었습니다.");
					restResponse.setData(findMobileLiveNtfcAlreadyAddYn.getBrdNtfcCtlSeq());
					return new MobileLiveNtfcResult(restResponse, history);
				}
			}
		}

		svo.setMlNtfcYn("Y");
		history.add(new AbstractMap.SimpleEntry<>("C", svo));
		String brdNtfcSeq = addBroadcastNtfc(svo);
		if (StringUtil.isNotEmpty(brdNtfcSeq)) {
			// 전체방송 알림 등록의 경우 이전 편성별 알림 등록 데이터 삭제 처리
			if("ALL".equals(schdSeq)) {
				// 현재시간 이후 편성시간에 등록된 모바일라이브 알림리스트 seq 조회
				List<String> brdNtfcSeqs = findMobileLiveNtfcList(svo.getCstId());
				if(brdNtfcSeqs != null && brdNtfcSeqs.size() > 0) {
					BroadcastNotificationRemoveSVO rsvo = new BroadcastNotificationRemoveSVO();
					rsvo.setCstId(svo.getCstId());
					rsvo.setBrdNtfcCtlSeqs(brdNtfcSeqs);
					rsvo.setMlNtfcYn("Y");
					removeBroadcastNtfc(rsvo);
					history.add(new AbstractMap.SimpleEntry<>("D", history));
				}
			}
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(brdNtfcSeq);
		}else {
			restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
			restResponse.setResultMessage("처리되지 않았습니다.");
		}
		return new MobileLiveNtfcResult(restResponse, history);
	}

	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")

	public MobileLiveNtfcResult removeMobileLiveNtfc(BroadcastNotificationRemoveSVO svo) throws Exception{
		List<Map.Entry<String, Object>> removedHistory = new LinkedList<>();

		// 모바일 전체 알림 여부 조회
		BroadcastNotificationSaveSVO findMobileLiveNtfcAllAddYn = findMobileLiveNtfcAllAddYn(svo.getCstId());

		if(findMobileLiveNtfcAllAddYn != null) {
			if("".equals(StringUtil.defaultString(svo.getBrdNtfcCtlSeq(), "")) || !"0".equals(svo.getPrdId()) || !findMobileLiveNtfcAllAddYn.getBrdNtfcCtlSeq().equals(svo.getBrdNtfcCtlSeq())) {
				// 편성표 별 삭제 데이터 존재 여부 확인
				BroadcastNotificationSaveSVO findMobileLiveNtfc = findMobileLiveNtfcAddYn(svo.getCstId(), null, svo.getSchdSeq());
				if(findMobileLiveNtfc != null) {
//        			return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "이미 모바일라이브 알림이 해제되었습니다.");
					return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다."));
					// 사용여부 N인 데이터 생성
				} else {
					BroadcastNotificationSaveSVO saveSvo = new BroadcastNotificationSaveSVO();
					saveSvo.setCstId(svo.getCstId());
					saveSvo.setPrdId(svo.getPrdId());
					saveSvo.setMblTelno(findMobileLiveNtfcAllAddYn.getMblTelno());
					saveSvo.setApBgnDtm(DateUtil.getToday("yyyyMMdd"));
					saveSvo.setRcvDurTpCd("1");
					saveSvo.setRcvTmsTpCd("1");
					saveSvo.setUseYn("N");
					saveSvo.setMlNtfcYn("Y");
					saveSvo.setSchdSeq(svo.getSchdSeq());
					saveSvo.setSmsRcvYn("N");	// SMS수신동의 여부 업데이트 제외를 위해 N처리
					CommonUtil.setMcSystemId(saveSvo);

					removedHistory.add(new AbstractMap.SimpleEntry<>("C", saveSvo));
					String brdNtfcSeq = addBroadcastNtfc(saveSvo);
					if (StringUtil.isNotEmpty(brdNtfcSeq)) {
						return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다."), removedHistory);
					}else {
						return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다."), removedHistory);
					}
				}
			}
		} else {
			if("".equals(StringUtil.defaultString(svo.getBrdNtfcCtlSeq(), ""))) {
				return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다."));
			}
		}
		//완전삭제
		removedHistory.add(new AbstractMap.SimpleEntry<>("D", svo));
		if (broadcastNotificationMainDbMapper.deleteMobileLiveNtfc(svo) > 0) {
			// 삭제한 모바일라이브 알림이 전체알림인 경우
			if(!"".equals(StringUtil.defaultString(svo.getBrdNtfcCtlSeq(), "")) && findMobileLiveNtfcAllAddYn != null && findMobileLiveNtfcAllAddYn.getBrdNtfcCtlSeq().equals(svo.getBrdNtfcCtlSeq())) {
				// 현재시간 이후 편성시간에 등록된 모바일라이브 알림리스트 seq 조회
				List<String> brdNtfcSeqs = findMobileLiveNtfcList(svo.getCstId());
				if(brdNtfcSeqs != null && brdNtfcSeqs.size() > 0) {
					BroadcastNotificationRemoveSVO rsvo = new BroadcastNotificationRemoveSVO();
					rsvo.setCstId(svo.getCstId());
					rsvo.setBrdNtfcCtlSeqs(brdNtfcSeqs);
					rsvo.setMlNtfcYn("Y");
					removeBroadcastNtfc(rsvo);
					removedHistory.add(new AbstractMap.SimpleEntry<>("D", svo));	// 삭제 다수건
				}
			}
			return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다."), removedHistory);
		}else {
			return new MobileLiveNtfcResult(new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다."), removedHistory);
		}
	}

	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "dspWritableTxManager")
	public void saveMobileLiveNtfcHistory(MobileLiveNtfcResult result, Object _svo){

		if(_svo != null){
			if(_svo instanceof BroadcastNotificationRemoveSVO){
				BroadcastNotificationRemoveSVO svo = (BroadcastNotificationRemoveSVO) _svo;
				mobileLiveBroadcastNotificationHistoryWritableMapper.insertRemoveHistory("C", StringUtil.defaultString(svo.getCstId(), DEFAULT_INSTPR_ID), svo);
			}
			else if(_svo instanceof  BroadcastNotificationSaveSVO){
				BroadcastNotificationSaveSVO svo = (BroadcastNotificationSaveSVO) _svo;
				mobileLiveBroadcastNotificationHistoryWritableMapper.insertAddHistory("C", StringUtil.defaultString(svo.getCstId(), DEFAULT_INSTPR_ID), svo);
			}
		}

		if(result.getHistory() == null || result.getHistory().isEmpty())
			return;

		for(Map.Entry<String, Object> entry : result.getHistory()){
			if("C".equals(entry.getKey()))
				mobileLiveBroadcastNotificationHistoryWritableMapper.insertAddHistory("C", DEFAULT_INSTPR_ID, (BroadcastNotificationSaveSVO) entry.getValue());
			else if("D".equals(entry.getKey())) {
				BroadcastNotificationRemoveSVO value = (BroadcastNotificationRemoveSVO)entry.getValue();
				if(value.getBrdNtfcCtlSeqs() == null || value.getBrdNtfcCtlSeqs().isEmpty())
					mobileLiveBroadcastNotificationHistoryWritableMapper.insertRemoveHistory(entry.getKey(), DEFAULT_INSTPR_ID, (BroadcastNotificationRemoveSVO) entry.getValue());
				else {
					for (String brdNtfcCtlSeq : value.getBrdNtfcCtlSeqs()) {
						value.setBrdNtfcCtlSeq(brdNtfcCtlSeq);
						mobileLiveBroadcastNotificationHistoryWritableMapper.insertRemoveHistory(entry.getKey(), DEFAULT_INSTPR_ID, value);
					}
				}
			}
		}
	}

	@Override
	public BroadcastNotificationRVO findPgmNtfcDetail(BroadcastNotificationDetailSVO svo) throws RestException {
		return broadcastNotificationMainDbMapper.selectPgmNtfcDetail(svo);
	}

	@Override
	public List<BroadcastNotificationRVO> selectSpecialplanPgmList(BroadcastNotificationDetailSVO svo) throws RestException {
		return broadcastNotificationMainDbMapper.selectSpecialplanPgmList(svo);
	}

}
