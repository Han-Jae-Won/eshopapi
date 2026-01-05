package com.kth.nkshop.emtc.dsp.api.dao.maindb;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkChnlSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkCstInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;

@Mapper
@Repository
public interface LiveTalkMainDbMapper {
	LiveTalkInfoRVO getLiveTalkInfo(LiveTalkSVO svo);
	
	int insertLiveTalkMessage(LiveTalkMessageSVO svo);
	
	int updateLiveTalkMessage(LiveTalkMessageSVO svo);
	
	List<LiveTalkMessageRVO> selecLiveTalkMessage(String channelId);
	
	int insertLiveTalkChannelCstInfo(LiveTalkCstInfoSVO svo);

	LiveTalkMessageRVO selectCstInfo(LiveTalkMessageSVO svo);
	
	LiveTalkMessageRVO selectPgmId(LiveTalkMessageSVO svo);
	
	LiveTalkInfoRVO ckeckLiveTalkPrtcPss(LiveTalkSVO svo);
}
