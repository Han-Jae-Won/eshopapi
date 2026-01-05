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

package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.*;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EventWinInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.dsp.api.service.BoardService;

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
@RestController
@RequestMapping(value = "/api/board")
@Api(value = "/board", description = "게시판")
@ApiResponses({
       @ApiResponse(code=500, message = "서버 에러.", response = ErrorResponse.class)
})
public class BoardController extends DefaultAPIController{

    private static final Logger LOG = LoggerFactory.getLogger(BoardController.class);
    
    @Autowired
    private BoardService boardService;
    
    @ApiOperation(value = "FAQ 검색조회", notes = "FAQ 전체목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getFaqList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<FaqRVO>> getFaqList(@Valid @RequestBody FaqListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);


        RestResponse<PagingVO<FaqRVO>> restResponse = new RestResponse<>();
        /*
        if(!CommonUtil.isNumberString(svo.getExpoMdaTpCd()) || svo.getExpoMdaTpCd().length() != 3) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
            return restResponse;
        }
        if(!StringUtils.isEmpty(svo.getFaqClsClsfCd())) {
            if(!CommonUtil.isNumberString(svo.getFaqClsClsfCd()) || svo.getFaqClsClsfCd().length() != 3) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
                return restResponse;
            }
        }
        */
        if(!StringUtils.isEmpty(svo.getExpoChnlTpCd()) || svo.getExpoChnlTpCd().length() == 2) {
            if(!CommonUtil.isNumberString(svo.getExpoChnlTpCd()) || svo.getExpoChnlTpCd().length() != 2) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
                return restResponse;
            }
        }

        PagingVO<FaqRVO> pagingVO = boardService.getFaqList(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
        }
        restResponse.setData(pagingVO);
        return restResponse;
    }

    @ApiOperation(value = "FAQ 상세조회", notes = "FAQ 상세정보를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getFaqDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<FaqRVO> getFaqDetail(@Valid @RequestBody FaqDetailSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);
        
        RestResponse<FaqRVO> restResponse = new RestResponse<FaqRVO>();
        
        if(!CommonUtil.isNumberString(svo.getExpoMdaTpCd()) || svo.getExpoMdaTpCd().length() != 3) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
            return restResponse;
        }
        if(!CommonUtil.isNumberString(svo.getFaqSeq())) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
            return restResponse;
        }
        
        FaqRVO rvo = boardService.getFaqDetail(svo);

        if(rvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvo);
            boardService.saveFaqInqCunt(svo);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }
    
    @ApiOperation(value = "FAQ TOP10조회", notes = "FAQ TOP목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getTopFaqList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO.class)
    })
    @ResponseBody
    public RestResponse<List<FaqRVO>> getTopFaqList(@Valid @RequestBody FaqListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);
        
        List<FaqRVO> rvoList = boardService.getTopFaqList(svo);
        RestResponse<List<FaqRVO>> restResponse = new RestResponse<List<FaqRVO>>();
        
        if(rvoList != null && rvoList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("FAQ정보가 존재하지 않습니다.");
        }
        
        return restResponse;
    }  
    
    @ApiOperation(value = "이용약관조회", notes = "약관목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getClauseList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = ClauseRVO.class)
    })
    @ResponseBody
    public RestResponse<Map<String, List<ClauseRVO>>> getClauseList(@Valid @RequestBody ClauseListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);
        
        RestResponse<Map<String, List<ClauseRVO>>> restResponse = new RestResponse<Map<String, List<ClauseRVO>>>();
        
        if(!StringUtils.isEmpty(svo.getImplDate())) {
            if(svo.getImplDate().length() != 12 || StringUtils.isEmpty(svo.getClusClsfCd())) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("약관정보가 존재하지 않습니다.");
                return restResponse;
            }
        }
        svo.setClusClsfCd(StringUtil.defaultString(svo.getClusClsfCd(), "200"));    //약관구분코드가 없으면 이용약관으로 세팅
        if(svo.getClusClsfCd().equals("200")) {
            svo.setClusDtlClsfCd(StringUtil.defaultString(svo.getClusDtlClsfCd(), "201"));  //약관상세구분코드가 없으면 웹이용약관으로 세팅
        }
        if(!CommonUtil.isNumberString(svo.getClusClsfCd()) || svo.getClusClsfCd().length() != 3) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("약관정보가 존재하지 않습니다.");
            return restResponse;
        }
        if(!StringUtils.isEmpty(svo.getClusDtlClsfCd())) {
            if(!CommonUtil.isNumberString(svo.getClusDtlClsfCd()) || svo.getClusDtlClsfCd().length() != 3) {
                restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
                restResponse.setResultMessage("약관정보가 존재하지 않습니다.");
                return restResponse;
            }
        }
        
        List<ClauseRVO> rvoList = boardService.getClauseList(svo);
        List<ClauseRVO> rvoDetail = boardService.getClauseDetail(svo);
        Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();
        
        /*업체 & 협력사 리스트*/
        if("400".equals(svo.getClusClsfCd()) && "204".equals(svo.getClusDtlClsfCd()) && "Y".equals(svo.getDlrYn())) {
           /* List<ClauseRVO> dlrList   = boardService.getDlrList();
            List<ClauseRVO> dlrList1  = Optional.ofNullable(boardService.getDlrList1("")).orElseGet(Collections::emptyList);
            List<ClauseRVO> dlrList10 = boardService.getDlrList1("10");
            List<ClauseRVO> dlrList20 = boardService.getDlrList1("20");
            List<ClauseRVO> dlrList30 = boardService.getDlrList1("30");
            List<ClauseRVO> dlrList2  = Optional.ofNullable(boardService.getDlrList2()).orElseGet(Collections::emptyList);
            List<ClauseRVO> dlrList4  = boardService.getDlrList4();

            // 수정 가능한 리스트로 변환
            dlrList1 = new ArrayList<>(dlrList1);
            dlrList2 = new ArrayList<>(dlrList2);

            // dlrList가 있으면 둘 다에 병합
            if (dlrList != null) {
                dlrList1.addAll(dlrList);
                dlrList2.addAll(dlrList);
            }

            // null 요소 제거 (안전)
            dlrList1.removeIf(Objects::isNull);
            dlrList2.removeIf(Objects::isNull);

            // 공통 Comparator
            Comparator<ClauseRVO> CLAUSE_ORDER =
                    Comparator.comparing(ClauseRVO::getGroupN, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(ClauseRVO::getDlrId, Comparator.nullsLast(Comparator.naturalOrder()));

            // 정렬 (여기서 버그 수정: dlrList2도 정렬)
            dlrList1.sort(CLAUSE_ORDER);
            dlrList2.sort(CLAUSE_ORDER);

            rvoMap.put("dlrList1",  dlrList1);
            rvoMap.put("dlrList10", dlrList10);
            rvoMap.put("dlrList20", dlrList20);
            rvoMap.put("dlrList30", dlrList30);
            rvoMap.put("dlrList2",  dlrList2);
            rvoMap.put("dlrList4",  dlrList4);*/
        }
        
        rvoMap.put("rvoList", rvoList);
        rvoMap.put("rvoDetail", rvoDetail);
        
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(rvoMap);

        
        return restResponse;
    }

    @ApiOperation(value = "공지사항조회", notes = "공지사항 전체목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getNoticeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = NoticeRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<NoticeRVO>> getNoticeList(@Valid @RequestBody NoticeListSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<NoticeRVO>> restResponse = new RestResponse<>();
        
//        if(!CommonUtil.isNumberString(svo.getExpoMdaTpCd()) || svo.getExpoMdaTpCd().length() != 3) {
//            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
//            restResponse.setResultMessage("공지사항 정보가 존재하지 않습니다.");
//            return restResponse;
//        }

        if(!CommonUtil.isNumberString(svo.getExpoChnlTpCd()) || svo.getExpoChnlTpCd().length() != 2) {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("공지사항 정보가 존재하지 않습니다.");
            return restResponse;
        }

        if (!StringUtils.isEmpty(svo.getPreviewNtcSeq())) {
            svo.setNtcSeq(svo.getPreviewNtcSeq());
        }
        
        PagingVO<NoticeRVO> pagingVO = boardService.getNoticeList(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("공지사항 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "문의 목록 카운트 조회", notes = "문의 목록 개수를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getInquiryCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = PersonalInquiryRVO.class)
    })
    @ResponseBody
    public RestResponse<PersonalInquiryRVO> getInquiryCount(@Valid @RequestBody PersonalInquirySVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PersonalInquiryRVO> restResponse = new RestResponse<>();
        //FIXME SR분류코드 생기면 DEFAULT값 넣어주기
        if(StringUtils.isEmpty(svo.getSrMclsId())) {
            svo.setSrMclsId("01");
        }
        
        List<PersonalInquiryRVO> groupByCntList = boardService.getGroupByCnt(svo);
        PersonalInquiryRVO groupByCnt = new PersonalInquiryRVO();
        if(groupByCntList != null && groupByCntList.size() > 0) {
            for(int i = 0; i < groupByCntList.size(); i++) {
                if(groupByCntList.get(i).getSrMclsId().equals("01") && groupByCntList.get(i).getSrPgsStsCd().equals("900")) {
                    groupByCnt.setPersonalComplete(groupByCnt.getPersonalComplete()+1);
                }
                if(groupByCntList.get(i).getSrMclsId().equals("01") && !(groupByCntList.get(i).getSrPgsStsCd().equals("900"))) {
                    groupByCnt.setPesronalNotComplete(groupByCnt.getPesronalNotComplete()+1);
                }
                if(groupByCntList.get(i).getSrMclsId().equals("02") && groupByCntList.get(i).getSrPgsStsCd().equals("900")) {
                    groupByCnt.setProductComplete(groupByCnt.getProductComplete()+1);
                }
                if(groupByCntList.get(i).getSrMclsId().equals("02") && !(groupByCntList.get(i).getSrPgsStsCd().equals("900"))) {
                    groupByCnt.setProductNotComplete(groupByCnt.getProductNotComplete()+1);
                }
            }
        }
        /*if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {*/
        if(groupByCnt != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(groupByCnt);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("문의 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "1:1문의 목록 조회", notes = "1:1문의 목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/getPersonalInquiryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = PersonalInquiryRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<PersonalInquiryRVO>> getPersonalInquiryList(@Valid @RequestBody PersonalInquirySVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<PersonalInquiryRVO>> restResponse = new RestResponse<>();
        //FIXME SR분류코드 생기면 DEFAULT값 넣어주기
        if(StringUtils.isEmpty(svo.getSrMclsId())) {
            svo.setSrMclsId("01");
        }
        
//        if(StringUtils.isEmpty(svo.getSchSrPgsStsCd())) {
//            svo.setSchSrPgsStsCd("01");       //진행상태코드가 비었으면 접수/진행으로 검색
//        }
//        if(!CommonUtil.isNumberString(svo.getSchSrPgsStsCd()) || svo.getSchSrPgsStsCd().length() != 2) {
//            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
//            restResponse.setResultMessage("1:1문의 정보가 존재하지 않습니다.");
//            return restResponse;
//        }
        
        PagingVO<PersonalInquiryRVO> pagingVO = boardService.getPersonalInquiryList(svo);
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("1:1문의 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "1:1문의 연결 가능 상품 조회", notes = "1:1문의 연결 가능 상품 목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/orderProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "1:1문의 연결 가능 상품", response = PersonalInquiryProductRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<PersonalInquiryProductRVO>> orderProductList(@Valid @RequestBody PersonalInquiryProductSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<PersonalInquiryProductRVO>> restResponse = new RestResponse<>();
        
        PagingVO<PersonalInquiryProductRVO> pagingVO = boardService.findOrderProduct(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("주문 상품 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "1:1문의 등록", notes = "1:1문의를 등록합니다.", response = Boolean.class)
//    @RequestMapping(value = "/auth/addPersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/addPersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> addPersonalInquiry(@Valid @RequestBody PersonalInquirySaveSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        if(svo.getSmsReqsYn().equals("Y") && (StringUtil.isEmpty(svo.getCstTelno()) || !CommonUtil.isNumberString(svo.getCstTelno()) || !CommonUtil.isValidCellPhoneNumber(svo.getCstTelno()))) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객전화번호가 올바르지 않습니다.");
        }
        if(svo.getEmailReqsYn().equals("Y") && StringUtil.isEmpty(svo.getEmailAddr())) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객 EMAIL주소가 올바르지 않습니다.");
        }
        //줄바꿈
        //svo.setSrHngSttCnn(StringUtil.nl2br(svo.getSrHngSttCnn()));
        if(boardService.savePersonalInquiry(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "1:1문의 수정", notes = "1:1문의를 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/modifyPersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyPersonalInquiry(@Valid @RequestBody PersonalInquirySaveSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        if(StringUtil.isEmpty(svo.getSrId()) || StringUtil.isEmpty(svo.getSrLclsId()) || StringUtil.isEmpty(svo.getSrMclsId()) || StringUtil.isEmpty(svo.getCstId())) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "1:1문의 정보가 존재하지 않습니다.");
        }
        if(svo.getSmsReqsYn().equals("Y") && (StringUtil.isEmpty(svo.getCstTelno()) || !CommonUtil.isNumberString(svo.getCstTelno()) || !CommonUtil.isValidCellPhoneNumber(svo.getCstTelno()))) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객전화번호가 올바르지 않습니다.");
        }
        if(svo.getEmailReqsYn().equals("Y") && StringUtil.isEmpty(svo.getEmailAddr())) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객 EMAIL주소가 올바르지 않습니다.");
        }
        //줄바꿈
        svo.setSrHngSttCnn(StringUtil.nl2br(svo.getSrHngSttCnn()));
        if(boardService.savePersonalInquiry(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "1:1문의 삭제", notes = "1:1문의를 삭제합니다.", response = Boolean.class)
//    @RequestMapping(value = "/auth/removePersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "/removePersonalInquiry", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removePersonalInquiry(@Valid @RequestBody PersonalInquiryDeleteSVO svo, BindingResult bindingResult) throws RestException {
        
        LOG.info("svo: " + svo);
        checkValidation(bindingResult);
        if(StringUtil.isEmpty(svo.getSrId()) || StringUtil.isEmpty(svo.getSrMclsId()) || StringUtil.isEmpty(svo.getCstId())) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "1:1문의 정보가 존재하지 않습니다.");
        }
        if(boardService.removePersonalInquiry(svo)) {
            return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
    
    @ApiOperation(value = "당첨자 발표 조회", notes = "당첨자 발표 전체목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getEventWinInfoList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = EventWinInfoRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<EventWinInfoRVO>> getEventWinInfoList(@Valid @RequestBody EventWinInfoSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<EventWinInfoRVO>> restResponse = new RestResponse<>();
        
        PagingVO<EventWinInfoRVO> pagingVO = boardService.getEventWinInfoList(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("당첨자 발표 정보가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "참여한 이벤트 조회", notes = "참여한 이벤트 목록을 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/auth/getEntryEventList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = EntryEventRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<EntryEventRVO>> getEntryEventList(@Valid @RequestBody EntryEventSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<EntryEventRVO>> restResponse = new RestResponse<>();
        
        PagingVO<EntryEventRVO> pagingVO = boardService.getEntryEventList(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("참여한 이벤트가 존재하지 않습니다.");
        }
        return restResponse;
    }
    
    @ApiOperation(value = "업체 & 협력사 리스트", notes = "업체 & 협력사 리스트를 조회합니다.", response = Boolean.class)
    @RequestMapping(value = "/getDlrList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = ClauseRVO.class)
    })
    @ResponseBody
    public RestResponse<Map<String, List<ClauseRVO>>> getDlrList() throws RestException {
        
        RestResponse<Map<String, List<ClauseRVO>>> restResponse = new RestResponse<Map<String, List<ClauseRVO>>>();
        
        Map<String, List<ClauseRVO>> rvoMap = new HashMap<>();

        List<ClauseRVO> dlrList   = boardService.getDlrList();
        List<ClauseRVO> dlrList1  = Optional.ofNullable(boardService.getDlrList1("")).orElseGet(Collections::emptyList);
        List<ClauseRVO> dlrList10 = boardService.getDlrList1("10");
        List<ClauseRVO> dlrList20 = boardService.getDlrList1("20");
        List<ClauseRVO> dlrList30 = boardService.getDlrList1("30");
        List<ClauseRVO> dlrList2  = Optional.ofNullable(boardService.getDlrList2()).orElseGet(Collections::emptyList);
        List<ClauseRVO> dlrList4  = boardService.getDlrList4();

        // 수정 가능한 리스트로 변환
        dlrList1 = new ArrayList<>(dlrList1);
        dlrList2 = new ArrayList<>(dlrList2);

        // dlrList가 있으면 둘 다에 병합
        if (dlrList != null) {
            dlrList1.addAll(dlrList);
            dlrList2.addAll(dlrList);
        }

        // null 요소 제거 (안전)
        dlrList1.removeIf(Objects::isNull);
        dlrList2.removeIf(Objects::isNull);

        // 공통 Comparator
        Comparator<ClauseRVO> CLAUSE_ORDER =
                Comparator.comparing(ClauseRVO::getGroupN, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ClauseRVO::getDlrId, Comparator.nullsLast(Comparator.naturalOrder()));

        // 정렬 (여기서 버그 수정: dlrList2도 정렬)
        dlrList1.sort(CLAUSE_ORDER);
        dlrList2.sort(CLAUSE_ORDER);

        rvoMap.put("dlrList1",  dlrList1);
        rvoMap.put("dlrList10", dlrList10);
        rvoMap.put("dlrList20", dlrList20);
        rvoMap.put("dlrList30", dlrList30);
        rvoMap.put("dlrList2",  dlrList2);
        rvoMap.put("dlrList4",  dlrList4);

        /*업체 & 협력사 리스트*/
        /*List<ClauseRVO> dlrList1 = boardService.getDlrList1("");
        List<ClauseRVO> dlrList10 = boardService.getDlrList1("10");
        List<ClauseRVO> dlrList20 = boardService.getDlrList1("20");
        List<ClauseRVO> dlrList30 = boardService.getDlrList1("30");
        List<ClauseRVO> dlrList2 = boardService.getDlrList2();

        rvoMap.put("dlrList1", dlrList1);
        rvoMap.put("dlrList10", dlrList10);
        rvoMap.put("dlrList20", dlrList20);
        rvoMap.put("dlrList30", dlrList30);
        rvoMap.put("dlrList2", dlrList2);*/
           
        if((dlrList1 != null && dlrList1.size() > 0) && (dlrList2 != null && dlrList2.size() > 0)) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(rvoMap);

        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("업체 & 협력사 리스트가 존재하지 않습니다.");
        }
        
        return restResponse;
    } 
    
}
