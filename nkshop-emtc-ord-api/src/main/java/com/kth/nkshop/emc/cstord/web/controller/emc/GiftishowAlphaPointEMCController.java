package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.GiftishowAlphaPointService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.giftishow.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author taeyong
 * @since 2025.06.20
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.06.20    	taeyong    최초작성
 *      </pre>
 */

@RestController("GiftishowAlphaPointEMCController")
@RequestMapping(value = "/web/emc/alphaPoint")
@Api(value = "/web/emc/alphaPoint", description = "기프티쇼 알파포인트")
public class GiftishowAlphaPointEMCController extends CustOrdDefaultEMCController {
	
	private static final Logger LOG = LoggerFactory.getLogger(GiftishowAlphaPointEMCController.class);
	
	@Autowired
	private GiftishowAlphaPointService giftishowAlphaPointService;

	@Autowired
	private MypageService mypageService;

	@Autowired
	private MessageSource messageSource;

	/* Static url manager */
	@Autowired
	StaticUrlManager staticUrlManager;

    /**
     * 알파포인트 화면 정보 조회
     * @param request, giftiShowPointSVO
     * @return
     * @throws RestException
     */
    @ApiOperation(value = "알파포인트 화면 정보 조회", notes = "알파포인트 화면 정보를 조회합니다.")
	@RequestMapping(value = "/auth/alphaPointInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "알파포인트 화면 정보")})
	@ResponseBody
	public RestResponse<?> alphaPointInfo(HttpServletRequest request, @RequestBody GiftiShowPointSVO giftiShowPointSVO) throws ViewException, RestException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
			return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
		}

		//기프티쇼 알파포인트 사용가능 포인트 조회
		String usePssAlphaPnAmt = giftishowAlphaPointService.getUsePssAlphaPnAmt(SessionUtil.getCstId());
		mav.addObject("usePssAlphaPnAmt", usePssAlphaPnAmt);

		//소멸예정포인트(30일이내) 조회
		String extAlphaPnAmt = giftishowAlphaPointService.getExtAlphaPnAmt(SessionUtil.getCstId());
		mav.addObject("extAlphaPnAmt", extAlphaPnAmt);

		//포인트 이력 조회
		GiftiShowPointSVO.PointHistoryParam pointHistoryParam = new GiftiShowPointSVO.PointHistoryParam();
		pointHistoryParam.setUser_id(SessionUtil.getCstId());
		pointHistoryParam.setStart_dt(giftiShowPointSVO.getSchSttDt());
		pointHistoryParam.setEnd_dt(giftiShowPointSVO.getSchEndDt());
		pointHistoryParam.setPage_no(String.valueOf(giftiShowPointSVO.getPageNo()));
		pointHistoryParam.setPage_size("10");

		GiftiShowPointRVO giftiShowPointRVO = giftishowAlphaPointService.getAlphaPnHistoryList(pointHistoryParam);
		mav.addObject("alphaPnHistoryList", giftiShowPointRVO.getPointList());
		mav.addObject("pageNo", Integer.parseInt(giftiShowPointRVO.getPageNo()));
		mav.addObject("pageSize", Integer.parseInt(giftiShowPointRVO.getPageSize()));
		mav.addObject("totalPage", Integer.parseInt(giftiShowPointRVO.getTotalPage()));
		mav.addObject("totalElements", Integer.parseInt(giftiShowPointRVO.getTotalElements()));

		//환불 가능 포인트 목록 조회
		GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam = new GiftiShowPointSVO.PointRefundPossibleParam();
		pointRefundPossibleParam.setUser_id(SessionUtil.getCstId());

		List<GiftiShowPointRVO.GSPointListVo> pointRefundPossibleList = giftishowAlphaPointService.getAlphaPnRefundPossibleList(pointRefundPossibleParam);
		mav.addObject("alphaPnRefundPossibleYn", pointRefundPossibleList != null && pointRefundPossibleList.size() > 0 ? "Y" : "N");

		return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
	}

	/**
	 * 알파포인트 계좌로 환불신청 화면 정보 조회
	 * @param request
	 * @return
	 * @throws RestException
	 */
    @ApiOperation(value = "알파포인트 계좌로 환불신청 화면 정보 조회", notes = "계좌로 알파포인트 환불신청 화면 정보를 조회합니다.")
	@RequestMapping(value = "/auth/pointRefundInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "환불신청 화면 정보")})
	@ResponseBody
	public RestResponse<?> pointRefundInfo(HttpServletRequest request, @RequestBody Map<String, Object> requestBody) throws ViewException, RestException {
		CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

		LOG.info("GiftishowAlphaPointEMCController pointRefundInfo SessionUtil.getCstId() : " + SessionUtil.getCstId());

		if(StringUtil.isEmpty(SessionUtil.getCstId())) {
			return new RestResponse<>(HttpStatus.UNAUTHORIZED.toString(), "로그인 후 이용해 주세요.");
		}

		//환불 계좌 조회
		mav.addObject("selectAcnYn", "N");
		String decodedSelectAcn = (String) requestBody.get("decodedSelectAcn");

		RefundAccountSVO refundAccountSVO = new RefundAccountSVO();
		refundAccountSVO.setCstId(SessionUtil.getCstId());
		refundAccountSVO.setCurrentPage(1);
		refundAccountSVO.setRowsPerList(1);
		refundAccountSVO.setRowsPerPage(1);
		if(!StringUtil.isEmpty(decodedSelectAcn)) {
			refundAccountSVO.setAccountEncryptYn("N");
			refundAccountSVO.setAcnNo(decodedSelectAcn);
			mav.addObject("selectAcnYn", "Y");
		}

		PagingVO<RefundAccountRVO> refundAccountList = mypageService.getRefundAccountList(refundAccountSVO);

		RefundAccountRVO refundAccountRVO = new RefundAccountRVO();

		if(refundAccountList != null && refundAccountList.getList() != null) {
			refundAccountList.getList().forEach(refundAccount -> {
				refundAccount.setMaskAcnNo(StringUtil.getMaskingAccNum(refundAccount.getAcnNo()));
			});

			refundAccountRVO = refundAccountList.getList().get(0);
		}
		mav.addObject("refundAccount", refundAccountRVO);

		//환불 가능 포인트 조회
		String refundPssAlphaPnAmt = giftishowAlphaPointService.getPointRefundRemain(SessionUtil.getCstId());
		mav.addObject("refundPssAlphaPnAmt", refundPssAlphaPnAmt);

		//환불 가능 포인트 목록 조회
		GiftiShowPointSVO.PointRefundPossibleParam pointRefundPossibleParam = new GiftiShowPointSVO.PointRefundPossibleParam();
		pointRefundPossibleParam.setUser_id(SessionUtil.getCstId());

//		pointHistoryParam.setUser_id("202503516797");

		List<GiftiShowPointRVO.GSPointListVo> pointRefundPossibleList = giftishowAlphaPointService.getAlphaPnRefundPossibleList(pointRefundPossibleParam);
		mav.addObject("pointRefundPossibleList", pointRefundPossibleList);

		return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
	}
}

