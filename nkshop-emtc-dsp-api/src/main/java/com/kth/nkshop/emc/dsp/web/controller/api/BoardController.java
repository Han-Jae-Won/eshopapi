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

package com.kth.nkshop.emc.dsp.web.controller.api;

import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.dsp.web.service.BoardService;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명] 
 *
 * @author yhk
 * @since 2019. 1. 2.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 1. 2.    yhk        최초작성
 *      </pre>
 */
@RestController("DspBoardController")
@RequestMapping(value = "/web/board")
@Api(value = "/web/board", description = "게시판")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러", response = ErrorResponse.class)
})
public class BoardController extends DefaultAPIController{

    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(BoardController.class);
    
    @Autowired
    private BoardService boardService;
    
    @ApiOperation(value = "FAQ 전체조회", notes = "FAQ 전체목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/getFaqList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public List<FaqRVO> getFaqList(@Valid @RequestBody FaqListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        return StringUtils.isEmpty(svo.getFaqQstCnn()) ? boardService.getFaqListNoQuestion(svo) : boardService.getFaqList(svo);
    }
    
    @ApiOperation(value = "FAQ 상세조회", notes = "FAQ 상세정보를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/getFaqDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public FaqRVO getFaqDetail(@Valid @RequestBody FaqDetailSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        return boardService.getFaqDetail(svo);
    }
    
    @ApiOperation(value = "FAQ TOP10조회", notes = "FAQ TOP목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/getTopFaqList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public List<FaqRVO> getTopFaqList(@Valid @RequestBody FaqListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo); 
        checkValidation(bindingResult);
        return StringUtils.isEmpty(svo.getFaqQstCnn()) ? boardService.getTopFaqListNoQuestion(svo) : boardService.getTopFaqList(svo);
    }
    
    @ApiOperation(value = "이용약관조회", notes = "약관목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/getClauseList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = ClauseRVO.class)
    })
    @ResponseBody
    public Map<String, List<ClauseRVO>> getClauseList(@Valid @RequestBody ClauseListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        return boardService.getClauseList(svo);
    }
    
    @ApiOperation(value = "공지사항조회", notes = "공지사항 전체목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/api/getNoticeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = NoticeRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<NoticeRVO>> getNoticeList(@Valid @RequestBody NoticeListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        return boardService.getNoticeList(svo);
    }
}
