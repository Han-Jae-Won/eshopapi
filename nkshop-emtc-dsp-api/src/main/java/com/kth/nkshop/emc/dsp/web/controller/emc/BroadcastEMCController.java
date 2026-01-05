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

package com.kth.nkshop.emc.dsp.web.controller.emc;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.controller.DefaultEMCController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.tvapp.util.Constants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.dsp.web.service.BroadcastService;
import com.kth.nkshop.emc.dsp.web.service.DisplayService;
import com.kth.nkshop.emc.dsp.web.service.ProductService;
import com.kth.nkshop.emc.dsp.web.service.impl.DspData;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageRVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkMessageSVO;
import com.kth.nkshop.emtc.domain.dsp.liveTalk.LiveTalkSVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명] 
 *
 * @author JoHyunChul
 * @since 2019. 4. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 3.    JoHyunChul        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/web/emc/broadcast")
public class BroadcastEMCController extends DefaultEMCController {
	
	private static final Logger LOG = LoggerFactory.getLogger(BroadcastEMCController.class);
	
	@Autowired
    private StaticUrlManager staticUrlManager;
    
    @Autowired
    private BroadcastService broadcastService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
	private DisplayService displayService;
    
    @Autowired
    private DspData dspData;
    
    @Value("${web.mobile.domain}")
	private String displayDomain;
    
    @Autowired
    private MessageSource messageSource;
    
    private static final ObjectMapper objectMapper = new ObjectMapper()
		    .setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    @GetMapping(value = "/tvshoppingListForActionBar")
    public RestResponse<?> tvshoppingListForActionBar(@RequestParam(name = "dateValue") String dateValue, HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, null);
        
        // 방송편성 조회
        TvshoppingScheduleSVO svo = new TvshoppingScheduleSVO();
        svo.setSearchDate(dateValue);
        svo.setClientMediaType("MC");
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
        }
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        } else {
            svo.setSessionCstClsfCd("001");
        }
        svo.setCurrentPage(1);
        svo.setRowsPerList(10);
        svo.setRowsPerPage(1);
        
        PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingList = broadcastService.getTvshoppingScheduleListForActionBar(svo);
        
        mv.addObject("broadcastListForAB", tvshoppingList);
        mv.addObject("currentTime", System.currentTimeMillis());
        mv.addObject("deviceDetail", DeviceUtil.getDeviceDetail(request));
        //mv.addObject("type", "tvshopping");
        //mv.setViewName("mc/broadcast/actionBarOnAirPopupMain");
        
        return new RestResponse<>(mv, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "라이브톡 정보 조회", notes = "방송, 라이브톡의 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "라이브톡 정보", response = LiveTalkInfoRVO.class),
            @ApiResponse(code = 720, message = "라이브톡 참여 불가 상태")
    })
    @GetMapping("/liveTalk")
    public RestResponse<LiveTalkInfoRVO> liveTalk(@RequestParam(name = "brdSchdId") String brdSchdId) {
        LiveTalkSVO svo = new LiveTalkSVO();
        svo.setBrdSchdId(brdSchdId);
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
            CommonUtil.setSystemId(svo);
        }

        LiveTalkInfoRVO rvo = broadcastService.getLiveTalkInfo(svo);
        if(rvo != null) {
            if(!"00".equals(rvo.getPrtcPss())) {
                return new RestResponse<>(Constants.LIVETALK_NOT_READY, "방송이 시작 전 이거나 라이브톡 참여가 종료되었습니다.");
            }
        }

        return new RestResponse<>(rvo, HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "라이브톡 메세지 저장", notes = "라이브톡 메세지를 저장합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "저장완료"),
    })
    @PostMapping(value = "/saveLiveTalkMessage")
    public RestResponse<LiveTalkMessageRVO> saveLiveTalkMessage(@RequestBody LiveTalkMessageSVO liveTalkMessageSVO) throws RestException {
        broadcastService.saveLiveTalkMessage(liveTalkMessageSVO);
        return new RestResponse<>(HttpStatus.OK,messageSource);
    }
}
