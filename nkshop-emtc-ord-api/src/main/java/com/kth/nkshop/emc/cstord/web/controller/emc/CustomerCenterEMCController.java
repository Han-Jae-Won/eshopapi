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

package com.kth.nkshop.emc.cstord.web.controller.emc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.*;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.CustomerCenterService;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageCodeRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderClaimSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundRVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.ClauseRVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.FaqRVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.NoticeRVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

/**
 * [class 설명] 
 *
 * @author sehun
 * @since 2019. 4. 9.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 4. 9.    sehun        최초작성
 *      </pre>
 */
@RestController("CstCustomerCenterEMcController")
@RequestMapping(value = "/web/emc/customerCenter")
public class CustomerCenterEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerCenterEMCController.class);
    
    /* Static url manager */
    @Autowired
    private MessageSource messageSource;
    
    @Autowired
    StaticUrlManager staticUrlManager;
    
    @Autowired
    CustomerCenterService custCenterService;
    
    @Autowired
    MypageService mypageService;
    
    @Autowired
    MypageOrderService mypageOrderService;

    @ApiOperation(value = "FAQ 전체조회", notes = "FAQ 전체목록을 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = FaqRVO[].class)
    })
    @RequestMapping(value = "/getFaqList")
    public RestResponse<Map<String, Object>> getFaqList(@RequestBody FaqListSVO svo, HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        System.out.println("expoMdaTpCd: [" + svo.getExpoMdaTpCd() + "]");

        if(svo.getCurrentPage() == 0) {
            svo.setCurrentPage(1);
        }
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);
        svo.setExpoMdaTpCd("000"); //더미 000
        svo.setExpoChnlTpCd(getExpoChnlTpCd(DeviceUtil.getDevice(request))); //DEVICE 정보 받아와 수정

        PagingVO<FaqRVO> faqList = custCenterService.getFaqList(svo);
        CommCodeVO dmTpCdVo = new CommCodeVO();
        dmTpCdVo.setCodeGrpId("DM_TP_CD");
        List<CommCodeVO> dmTpCdList = custCenterService.getCodeList(dmTpCdVo);

        CommCodeVO faqDtlClsClsfCdVo = new CommCodeVO();
        faqDtlClsClsfCdVo.setCodeGrpId("FAQ_DTL_CLS_CLSF_CD");
        List<CommCodeVO> faqDtlClsClsfCdList = custCenterService.getCodeList(faqDtlClsClsfCdVo);


        for(int i=0; i<dmTpCdList.size(); i++) {
            if(dmTpCdList.get(i).getCode().equals(svo.getDmTpCd())) {
                dmTpCdVo = dmTpCdList.get(i);
                break;
            }
        }

        for(int i=0; i<faqDtlClsClsfCdList.size(); i++) {
            if(faqDtlClsClsfCdList.get(i).getCode().equals(svo.getFaqClsClsfCd())) {
                faqDtlClsClsfCdVo = faqDtlClsClsfCdList.get(i);
                break;
            }
        }

        mav.addObject("faqQstCnn", svo.getFaqQstCnn());
        mav.addObject("dmTpCdList", dmTpCdList);
        mav.addObject("faqDtlClsClsfCdList", faqDtlClsClsfCdList);
        mav.addObject("dmTpCdVo", dmTpCdVo);
        mav.addObject("faqDtlClsClsfCdVo", faqDtlClsClsfCdVo);
        mav.addObject("faqList", faqList);

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }


    private String getExpoChnlTpCd(String deviceTp) {
        if(CodeConstants.MC.equals(deviceTp)) {
            return "40"; //Mobile WEB
        }
        else if(CodeConstants.APP.equals(deviceTp)) {
            return "50"; //APP
        }
        else return "30"; //PC WEB
    }

    /*
    * 미사용 제거
    *
    @RequestMapping(value = "/faqMoreList")
    @ResponseBody
    public ModelAndView faqMoreList(@RequestBody FaqListSVO svo) throws ViewException{
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("emc/customerCenter/viewMore/faqList");
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);
        svo.setExpoMdaTpCd("005");
        PagingVO<FaqRVO> faqList = custCenterService.getFaqList(svo);
        mav.addObject("faqList", faqList);
        return mav;
    }
    */
    @ApiOperation(value = "공지사항 목록 조회", notes = "공지사항 목록 조회을 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "공지사항 목록 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/getNoticeList", method = RequestMethod.GET)
    public RestResponse<Map<String, Object>> getNoticeList(NoticeListSVO svo, HttpServletRequest request) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
    	mav.setViewName("emc/customerCenter/noticeList");
//    	svo.setCurrentPage(1);
    	svo.setRowsPerList(10);
    	svo.setRowsPerPage(10);
    	svo.setExpoMdaTpCd("005");
        svo.setExpoChnlTpCd(getExpoChnlTpCd(DeviceUtil.getDevice(request))); //DEVICE 정보 받아와 수정
    	PagingVO<NoticeRVO> noticeList = custCenterService.getNoticeList(svo);
    	mav.addObject("noticeList", noticeList);
    	return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }
    /* 미사용 삭제
    *

    @RequestMapping(value = "/noticeMoreList")
    @ResponseBody
    public ModelAndView noticeMoreList(@RequestBody NoticeListSVO svo) throws ViewException{
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("emc/customerCenter/viewMore/noticeList");
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);
        svo.setExpoMdaTpCd("005");
        PagingVO<NoticeRVO> noticeList = custCenterService.getNoticeList(svo);
        mav.addObject("noticeList", noticeList);
        return mav;
    }
* */
    /*
    * 미사용 제거
    @RequestMapping(value = "/customerCenterMain")
    public ModelAndView customerCenterMain() throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mav.setViewName("emc/customerCenter/customerCenterMain");
        FaqListSVO svo = new FaqListSVO();
        svo.setExpoMdaTpCd("005");
        List<FaqRVO> topFaqList = custCenterService.getTopFaqList(svo);
        
        NoticeListSVO noticeSvo = new NoticeListSVO();
        noticeSvo.setCurrentPage(1);
        noticeSvo.setRowsPerList(3);
        noticeSvo.setRowsPerPage(10);
        noticeSvo.setExpoMdaTpCd("005");
        PagingVO<NoticeRVO> noticeList = custCenterService.getNoticeList(noticeSvo);
        
        EventSVO eventSvo = new EventSVO();
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            eventSvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        }
        if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
            eventSvo.setCstId(SessionUtil.getCstId());
        }
        eventSvo.setExpoMdaTpCd("005");
        eventSvo.setCurrentPage(1);
        eventSvo.setRowsPerList(3);
        eventSvo.setRowsPerPage(10);
        PagingVO<EventWinnerRVO> eventList = custCenterService.getEventWinnerList(eventSvo);
        
        mav.addObject("topFaqList", topFaqList);
        mav.addObject("noticeList", noticeList);
        mav.addObject("eventList", eventList);
        return mav;
    }
    */
    /*
    * 미사용 삭제
    @RequestMapping(value = "/policy")
    public ModelAndView policy() throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mav.setViewName("emc/customerCenter/policy");
        return mav;
    }
    * */

    @ApiOperation(value = "이용약관 목록 조회", notes = "이용약관 목록 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이용약관 목록 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/policyList")
    @ResponseBody
    public RestResponse<?> policyList(@RequestBody ClauseListSVO svo) throws ViewException,RestException {
        //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        ModelAndView mav = new ModelAndView();
        mav.setViewName("ec/customerCenter/policyList");
        Map<String, List<ClauseRVO>> mapRvo = custCenterService.getPolicyList(svo);
        mav.addObject("rvoList", mapRvo.get("rvoList"));
        mav.addObject("rvoDetail", mapRvo.get("rvoDetail"));
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "이용약관 상세 조회", notes = "이용약관 상세 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "이용약관 상세 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/policyDetail")
    public RestResponse<?> policyDetail(@RequestBody ClauseListSVO svo) throws ViewException,RestException {
        //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        ModelAndView mav = new ModelAndView();
        mav.setViewName("emc/customerCenter/policyDetail");
        svo.setClusClsfCd("200");
        Map<String, List<ClauseRVO>> mapRvo = custCenterService.getPolicyList(svo);
        
        CommCodeVO commCodeVO = new CommCodeVO();
        commCodeVO.setCodeGrpId("CLUS_DTL_CLSF_CD");

        List<CommCodeVO> codeList = new ArrayList<>();
        
        try {
            codeList = custCenterService.getCodeList(commCodeVO);
            codeList = codeList.stream()
                .filter(code -> 
                    !"204".equals(code.getCode()) &&
                    !"206".equals(code.getCode())
                )
                .collect(Collectors.toList());
        } catch (ViewException e) {
            LOG.error(e.toString(), e.fillInStackTrace());
        }
        
        mav.addObject("rvoList", mapRvo.get("rvoList"));
        mav.addObject("rvoDetail", mapRvo.get("rvoDetail"));
        mav.addObject("codeList",codeList);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /*
   * 미사용 삭제
   @RequestMapping(value = "/privacy")
   public ModelAndView privacy(ClauseListSVO svo) throws ViewException,RestException {
       //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       ModelAndView mav = new ModelAndView();
       mav.setViewName("emc/customerCenter/privacy");
       return mav;
   }
   */
    @ApiOperation(value = "개인정보처리방침 목록 조회", notes = "개인정보처리방침 목록 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "개인정보처리방침 목록 조회", response = RestResponse.class)
    })
   @RequestMapping(value = "/privacyDetail")
   public RestResponse<?> privacyDetail(@RequestBody ClauseListSVO svo) throws ViewException,RestException {
       //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       ModelAndView mav = new ModelAndView();
       mav.setViewName("emc/customerCenter/privacyDetail");
       Map<String, List<ClauseRVO>> mapRvo = custCenterService.getPolicyList(svo);
       mav.addObject("rvoList", mapRvo.get("rvoList"));
       mav.addObject("rvoDetail", mapRvo.get("rvoDetail"));
       mav.addObject("dlrList1", mapRvo.get("dlrList1"));
       mav.addObject("dlrList10", mapRvo.get("dlrList10"));
       mav.addObject("dlrList20", mapRvo.get("dlrList20"));
       mav.addObject("dlrList30", mapRvo.get("dlrList30"));
       mav.addObject("dlrList2", mapRvo.get("dlrList2"));
       mav.addObject("dlrList4", mapRvo.get("dlrList4"));

       // 오늘 날짜 추가
       SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
       Date now = new Date();
       String now_dt = format.format(now);
       mav.addObject("today", now_dt);

       return  new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
   }

   /*
   * 미사용 삭제
   @RequestMapping(value = "/guestOrder")
   public ModelAndView guestOrder() throws ViewException {
       CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       mav.setViewName("emc/customerCenter/guestOrder");
       return mav;
   }
   */

    @ApiOperation(value = "비회원 주문 상세 조회", notes = "비회원 주문 상세 조회합니다.")
    @ApiResponses({
           @ApiResponse(code = 200, message = "비회원 주문 상세 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/guestOrderDetail")
    public RestResponse<Map<String, Object>> guestOrderDetail(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
        mav.setViewName("emc/customerCenter/guestOrderDetail");
        
        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(request.getParameter("cstId"));
        svo.setOrdId(request.getParameter("ordId"));
        svo.setCstGuestYn("Y");
        
        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);
        
        if(rvo.getDlvList() != null && rvo.getDlvList().size() > 0) {
        	for(MypageOrderDlvRVO dlvRVO : rvo.getDlvList()) {
        		dlvRVO.setCngMblTelno(StringUtil.getMaskingCPNum(dlvRVO.getCngMblTelno()));
        	}
        }
        
        if(rvo.getPayList() != null && rvo.getPayList().size() > 0) {
        	List<MypageOrderPayRVO> payList = rvo.getPayList();
        	for(int i = 0; i < payList.size(); i++) {
        		//카드번호 마스킹.
        		if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(payList.get(i).getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_CARD.equals(payList.get(i).getPayMnsCtlId())) {
        			if(payList.get(i).getPayMnsIdNo() != null)
        				payList.get(i).setPayMnsIdNo(StringUtil.getMaskingCardNum(payList.get(i).getPayMnsIdNo()));
        		}
        		
        		//휴대폰번호 마스킹.
        		if(PgConstants.PAY_MNS_CTL_ID_CELLPHONE.equals(payList.get(i).getPayMnsCtlId()) || PgConstants.RFN_FLAG_VAL_CELLPHONE.equals(payList.get(i).getPayMnsCtlId())) {
        			if(payList.get(i).getPayMnsIdNo() != null)
        				payList.get(i).setPayMnsIdNo(StringUtil.getMaskingCPNum(payList.get(i).getPayMnsIdNo()));
        		}
        		
        		//환불계좌번호 마스킹.
        		// 2020-01-07 PG사에서 전달받은 무통장입금 가상계좌번호를 마스킹 처리하고 있어 고객이 입력한 환불계좌를 마스킹 처리하도록 수정 by Andrew Kim 
        		if(PgConstants.RFN_FLAG_VAL_VBANK.equals(payList.get(i).getPayMnsCtlId()) && ("22".equals(payList.get(i).getPayStsCd()) || "90".equals(payList.get(i).getPayStsCd()))) {
        			if(payList.get(i).getPayMnsIdNo() != null)
        				payList.get(i).setPayMnsIdNo(StringUtil.getMaskingAccNum(payList.get(i).getPayMnsIdNo()));
        		}
        	}
        	
        	rvo.setPayList(payList);
        }
        
        mav.addObject("LOGIN", false);
        mav.addObject("orderDetail", rvo);

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }
    
    /**
     * 비회원 주문취소 화면 로드 
     * 
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "비회원 주문취소 조회", notes = "비회원 주문취소 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "비회원 주문취소 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/guestOrderCancel")
    public RestResponse<Map<String, Object>> orderCancel(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/guestOrderCancel");
        
        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(request.getParameter("cstId"));
        svo.setOrdId(request.getParameter("ordId"));
        svo.setSchPageName("cancelRequest");
        
        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);
        
        MypageOrderClaimSVO claimSVO = new MypageOrderClaimSVO();
        claimSVO.setMdaTpCd("005");
        claimSVO.setCsTpCd("20");
        claimSVO.setCstId(svo.getCstId());
        claimSVO.setOrdId(svo.getOrdId());
        
        List<MypageOrderClaimProductSVO> claimProductList = new ArrayList<>();
        for (MypageOrderProductRVO prdRvo : rvo.getProductList()) {
        	MypageOrderClaimProductSVO claimPrdSvo = new MypageOrderClaimProductSVO();
        	BeanUtils.copyProperties(prdRvo, claimPrdSvo);
        	claimPrdSvo.setCnlQty(prdRvo.getRmQty());
        	claimProductList.add(claimPrdSvo);
        }
        
        claimSVO.setProductList(claimProductList);
        
        MypageOrderRefundRVO refundRvo = new MypageOrderRefundRVO();
        
		try {
			// KSHOPSR-11349 기존에 저장된 환불계좌 삭제
			RefundAccountRemoveSVO removeSvo = new RefundAccountRemoveSVO();
			removeSvo.setCstId(svo.getCstId());
			mypageService.nonCstRemoveRefundAccount(removeSvo);
			
			refundRvo = mypageOrderService.getOrderRefundAmt(claimSVO);
		} catch (RestException e) {
			throw new ViewException(e.getMessage());
		}
        		
        List<PgBankCodeVO> bankList = mypageService.getBankList();
        
        mv.addObject("LOGIN", false);
        mv.addObject("orderDetail", rvo);
        mv.addObject("refundDetail", refundRvo);
        mv.addObject("bankList", bankList);
        mv.addObject("csCodeList", mypageOrderService.getClaimReasonCode("20"));    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)

//        return mv;
        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 비회원 상담취소 화면 로드 
     * 
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "비회원 상담취소 조회", notes = "비회원 상담취소 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "비회원 상담취소 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/guestCounselCancel")
    public RestResponse<Map<String, Object>> counselCancel(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/guestCounselCancel");
        
        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(request.getParameter("cstId"));
        svo.setOrdId(request.getParameter("ordId"));
        svo.setSchPageName("cancelRequest");
        
        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);
        
        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", mypageOrderService.getClaimReasonCode("20"));    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)
        
//        return mv;
        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 앱 다운로드
     * 
     * @param request
     * @return
     * @throws ViewException
     */
    /*
    * 미사용 삭제

    @RequestMapping(value = "/appDown")
    public ModelAndView appDown(HttpServletRequest request) throws ViewException {

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);

        mav.setViewName("emc/customer/appDownload");

        return mav;
    }
    * */
    /**
     * 개인정보 이용내역 통지 안내 페이지
     * @author soom1021
     * @since 2019. 12. 13.
     * @return
     * @throws ViewException
     */
    @RequestMapping(value = "/privacy_intro")
    public  RestResponse<?>  privacy_intro() throws RestException{
        //CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        ModelAndView mv = new ModelAndView();
        mv.setViewName("ec/customerCenter/privacy_intro");
        /*업체 & 협력사 리스트*/
        Map<String, List<ClauseRVO>> mapRvo = custCenterService.getDlrList();
        mv.addObject("dlrList1", mapRvo.get("dlrList1"));
        mv.addObject("dlrList10", mapRvo.get("dlrList10"));
        mv.addObject("dlrList20", mapRvo.get("dlrList20"));
        mv.addObject("dlrList30", mapRvo.get("dlrList30"));
        mv.addObject("dlrList2", mapRvo.get("dlrList2"));
        mv.addObject("dlrList4", mapRvo.get("dlrList4"));

        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }
    
    /**
     * e쿠폰반품신청 화면 로드 
     * 
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "비회원 e쿠폰반품 조회", notes = "비회원 e쿠폰반품 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "비회원 e쿠폰반품 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/guestOrderEcpnReturn")
    public RestResponse<Map<String, Object>> orderEpcnReturn(HttpServletRequest request) throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/guestOrderEcpnReturn");
        
        MypageOrderDetailSVO svo = new MypageOrderDetailSVO();
        svo.setCstId(request.getParameter("cstId"));
        svo.setOrdId(request.getParameter("ordId"));
        svo.setOrdSeq(request.getParameter("ordSeq"));
        svo.setSchPageName("cancelRequest");
        
        MypageOrderRVO rvo = mypageOrderService.getOrderDetail(svo);
        
        List<MypageCodeRVO> codeList = mypageOrderService.getClaimReasonCode("91");
        
        // KSHOPSR-875 E쿠폰인경우 단순변심,상품불만,제공내용다름만 반품코드 노출되도록 수정
        List<MypageCodeRVO> returnCodeList = new ArrayList<MypageCodeRVO>();
        for (MypageCodeRVO code : codeList) {
        	if ("912702".equals(code.getCd()) || "912705".equals(code.getCd()) ||"912706".equals(code.getCd())) {
        		// KSHOPSR-1197 E쿠폰 반품 사유 수정
        		if ("912702".equals(code.getCd())) {
        			code.setCdNm("상품불만");
        		}
        		
        		returnCodeList.add(code);
        	}
        }
        
        mv.addObject("LOGIN", false);
        mv.addObject("orderDetail", rvo);
        mv.addObject("csCodeList", returnCodeList);    //20:취소,25:출고전취소,92:교환(EMC),91:반품(EMC)
        
//        return mv;
        return new RestResponse<>(mv.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 개인정보 이용내역 현황 안내 화면
     */
    @RequestMapping(value = "/privacy_intro1")
    public ModelAndView privacy_intro1() throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/privacy_intro1");
        return mv;
    }
    
    /**
     * 개인정보 수집 출처 안내 화면 KT
     */
    @RequestMapping(value = "/privacy_intro2")
    public ModelAndView privacy_intro2() throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/privacy_intro2");
        return mv;
    }
    
    /**
     * 개인정보 수집 출처 안내 화면 BC
     */
    @RequestMapping(value = "/privacy_intro4")
    public ModelAndView privacy_intro4() throws ViewException {
        CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mv.setViewName("emc/customerCenter/privacy_intro4");
        return mv;
    }


    @ApiOperation(value = "FAQ 분류 리스트 조회", notes = "FAQ 분류 리스트 조회합니다.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "FAQ 분류 리스트 조회", response = RestResponse.class)
    })
    @RequestMapping(value = "/getInqyClsfLclsIdList", method = RequestMethod.GET)
    public RestResponse<Map<String, Object>> getInqyClsfLclsIdList(NoticeListSVO svo) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
    	mav.setViewName("emc/customerCenter/getInqyClsfLclsIdList");
    	svo.setCurrentPage(1);
    	svo.setRowsPerList(10);
    	svo.setRowsPerPage(10);
    	svo.setExpoMdaTpCd("005");
    	return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }
}
