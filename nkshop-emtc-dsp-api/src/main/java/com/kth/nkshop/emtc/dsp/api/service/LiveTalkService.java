package com.kth.nkshop.emtc.dsp.api.service;

import java.util.List;

import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgRVO;
import com.kth.nkshop.emtc.domain.gw.liveTalk.TalkPlusSendMsgSVO;

public interface LiveTalkService {
	
	/**
	 * 라이브 톡 상세 조회
	 * @param svo
	 * @return
	 */
	LiveTalkInfoRVO getLiveTalkInfo(LiveTalkSVO svo);
	
	/**
	 * 라이브 톡 메시지 저장
	 * @param svo
	 * @return
	 */
	boolean liveTalkMessage(LiveTalkMessageSVO svo);
	
	/**
	 * 라이브 톡 전체 메시지 조회
	 * @param svo
	 * @return
	 */
	List<LiveTalkMessageRVO> liveTalkFullMessage(LiveTalkMessageSVO svo);

	TalkPlusSendMsgRVO sendLiveTalkMessage(TalkPlusSendMsgSVO svo);
	
	String checkLiveTalkPrtcPss(LiveTalkSVO svo);
}
