package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.eai.EaiHttpClientContext;
import com.kth.nkshop.emc.common.exception.OrderRestException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.appCard.AppCardListRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkCstInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusMuteMemberRVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusMuteMemberSVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgRVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.LiveTalkMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.LiveTalkService;

import io.swagger.annotations.ApiModelProperty;

@Service
public class LiveTalkServiceImpl implements LiveTalkService {

	private static final Logger LOG = LoggerFactory.getLogger(LiveTalkServiceImpl.class);
	
	@Value("${emtc.gateway.url}")
    private String emtcGWUrl;
	
	@Value("${eai.base.url}") 
	private String baseUrl;
	
	@Value("${eai.connection.timeout}")
	private Integer connectionTimeout;
	
	@Value("${eai.read.timeout}")
	private Integer readTimeout;
	
	@Value("${eai.httpport}")
	private String httpPort;
	
	@Value("${eai.dbport}")
	private String dbPort;
	
	@Value("${eai.ftpport}")
	private String ftpPort;
	
	@Value("${eai.sapport}")
	private String sapPort;
	
	@Value("${eai.pid}")
	private String pId;
	
	@Autowired
    private RestUtil restUtil;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private LiveTalkMainDbMapper liveTalkMainDbMapper;
	
	@Override
	public LiveTalkInfoRVO getLiveTalkInfo(LiveTalkSVO svo) {
		LiveTalkInfoRVO rvo = null;
		String prtcPss = this.checkLiveTalkPrtcPss(svo);
		if("00".equals(prtcPss)) {
			rvo = liveTalkMainDbMapper.getLiveTalkInfo(svo);
			if(StringUtil.isNotEmpty(svo.getCstId())) {
				LiveTalkCstInfoSVO cstSvo = new LiveTalkCstInfoSVO();
				cstSvo.setChnlId(rvo.getChnlId());
				cstSvo.setCstId(svo.getCstId());
				cstSvo.setMuteYn(CodeConstants.YN_N);
				cstSvo.setInstprId(svo.getInstprId());
				cstSvo.setMdfprId(svo.getMdfprId());
				liveTalkMainDbMapper.insertLiveTalkChannelCstInfo(cstSvo);
			}
			rvo.setPrtcPss(prtcPss);
		} else {
			rvo = new LiveTalkInfoRVO();
			rvo.setPrtcPss(prtcPss);
		}
		return rvo;
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, noRollbackFor = RestException.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean liveTalkMessage(LiveTalkMessageSVO svo) {
		// TODO Auto-generated method stub
		// 라이브톡 메시지 저장
		if(liveTalkMainDbMapper.insertLiveTalkMessage(svo) > 0) {
			if(StringUtil.isNotEmpty(svo.getMsgTypeVal()) && ("deleteMessage".equals(svo.getMsgTypeVal()) || "recoverMessage".equals(svo.getMsgTypeVal()))) {
				svo.setDelYn(CodeConstants.YN_Y);
				if("recoverMessage".equals(svo.getMsgTypeVal())) svo.setDelYn(CodeConstants.YN_N);
				liveTalkMainDbMapper.updateLiveTalkMessage(svo);
			}
			
			try {
				// 고객정보 조회 
				LiveTalkMessageRVO custInfo = null;
				
				if (!"admin".equals(svo.getCstId())) {
					custInfo = liveTalkMainDbMapper.selectCstInfo(svo);
				}
				
				// 편성ID조회
				LiveTalkMessageRVO liveInfo = liveTalkMainDbMapper.selectPgmId(svo);
				
				// 알파룸 메시지 전달
				String ifId = "IF_LT_001";
				String apiUrl = baseUrl + ":" + httpPort + "/" + ifId;
				
				Map<String, Object> messageMap = new HashMap<String, Object>();
				messageMap.put("chnlId", svo.getChnlId());
				messageMap.put("livetalkMsgSeq", svo.getLivetalkMsgSeq());
				messageMap.put("cstId", svo.getCstId());
				messageMap.put("ncknmNm", svo.getNcknmNm());
				messageMap.put("livetalkTypeVal", svo.getLivetalkTypeVal());
				messageMap.put("livetalkMsgCnn", svo.getLivetalkMsgCnn());
				messageMap.put("msgTypeVal", svo.getMsgTypeVal());
				messageMap.put("orgCstId", svo.getOrgCstId());
				messageMap.put("orgNcknmNm", svo.getOrgNcknmNm());
				messageMap.put("orgLivetalkMsgSeq", svo.getOrgLivetalkMsgSeq());
				messageMap.put("orgLivetalkMsgCnn", svo.getOrgLivetalkMsgCnn());
				messageMap.put("delYn", svo.getDelYn());
				messageMap.put("instDtm", DateUtil.getDate(DateUtil.getToday("yyyyMMdd"), "yyyyMMdd"));
				messageMap.put("brdSchdId", liveInfo!=null?liveInfo.getBrdSchdId():"");
				messageMap.put("cstNm", custInfo!=null?custInfo.getCstNm():"");
				messageMap.put("cstPhoneNum", custInfo!=null?custInfo.getCstPhoneNum():"");
				messageMap.put("exempYn", custInfo!=null?custInfo.getExempYn():"");
				
				EaiHttpClientContext eaiHttpClientContext = new EaiHttpClientContext();
				Map<String, Object> resultMap = new HashMap<String, Object>();
			
				resultMap = eaiHttpClientContext.call(
						"LiveTalkServiceImpl",
						"CD",
						ifId,
						apiUrl,
						messageMap,
						new ParameterizedTypeReference<Map<String, Object>>() {}
					);
				
				LOG.info(">>>>>>>>알파룸 메시지 전달 결과값:{}", resultMap);
			} catch (Exception e) {
				LOG.error(">>>알파룸 메시지 전달 오류", e);
			}
		} else {
			//메시지 저장시 실패
			return false;
		}
		
		return true;
	}

	@Override
	public List<LiveTalkMessageRVO> liveTalkFullMessage(LiveTalkMessageSVO svo) {
		// 라이브톡 채널 전체 메시지 조회
		return liveTalkMainDbMapper.selecLiveTalkMessage(svo.getChnlId());
	}

	@Override
	public TalkPlusSendMsgRVO sendLiveTalkMessage(TalkPlusSendMsgSVO svo){
		// TODO Auto-generated method stub
		TalkPlusSendMsgRVO rvo = null;
		
		if("admin_hidden".equals(svo.getType()) && svo.getData() != null) {
			Map<String, String> mapData = svo.getData();
			if(mapData.get("type") != null && "deleteUserMessage".equals(mapData.get("type")) && mapData.get("targetUserId") != null) {
				TalkPlusMuteMemberSVO muteSVO = new TalkPlusMuteMemberSVO();
				muteSVO.setChannelId(svo.getChannelId());
				String[] targetMembers = {mapData.get("targetUserId")};
				muteSVO.setMembers(targetMembers);
				
				try {
					RestResponse<TalkPlusMuteMemberRVO> restResponse = (RestResponse<TalkPlusMuteMemberRVO>) restUtil
		                    .sendPOSTRestFul(emtcGWUrl + "/talkPlus/postMuteMember", muteSVO, RestResponse.class)
		                    .getBody();
		            
					if (!HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
						return rvo;
					}
				} catch (IOException | ResourceAccessException e) {
					LOG.error("라이브 톡 채널 종료 API 오류", e);
				} catch (Exception e) {
					LOG.error("라이브 톡 채널 종료 API 오류", e);
				}
			}
		}
		
		
		try {
			RestResponse<TalkPlusSendMsgRVO> restResponse = (RestResponse<TalkPlusSendMsgRVO>) restUtil
                    .sendPOSTRestFul(emtcGWUrl + "/talkPlus/postSendAdminMsg", svo, RestResponse.class)
                    .getBody();
            
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				rvo = objectMapper.convertValue(restResponse.getData(), TalkPlusSendMsgRVO.class);
			}
		} catch (IOException | ResourceAccessException e) {
			LOG.error("라이브 톡 채널 종료 API 오류", e);
		} catch (Exception e) {
			LOG.error("라이브 톡 채널 종료 API 오류", e);
		}
		return rvo;
	}

	@Override
	public String checkLiveTalkPrtcPss(LiveTalkSVO svo) {
		// TODO Auto-generated method stub
		LiveTalkInfoRVO rvo = liveTalkMainDbMapper.ckeckLiveTalkPrtcPss(svo);
		String prtcPss = "03";
		if(rvo != null) {
			int stateSel = CommonUtil.checkDateInt(rvo.getBrdBgnDtm(), rvo.getBrdClDtm());
            if(stateSel == 0) {
            	if(StringUtil.isNotEmpty(rvo.getChnlId())) {
            		if(CodeConstants.YN_Y.equals(rvo.getUseYn())) {
            			prtcPss = "00";
            		} else {
            			prtcPss = "03"; //방송중 + 라이브톡만 종료 -> 라이브톡 참여 불가
            		}
            	} else {
            		prtcPss = "03";
            	}
            } else if(stateSel == 1) {
            	prtcPss = "01";
            } else {
            	prtcPss = "02";
            }
		}
		return prtcPss;
	}
}
