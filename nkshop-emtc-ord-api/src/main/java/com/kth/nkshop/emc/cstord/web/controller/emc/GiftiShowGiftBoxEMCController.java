package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;

import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [class 설명]
 *
 * @author chanheejung
 * @since 2025.05.27
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.05.27    	chanheejung    최초작성
 *      </pre>
 */

@RestController("GiftiShowGiftBoxEMCController")
@RequestMapping(value = "/web/emc/giftbox")
@Api(value = "/web/emc/giftbox", description = "기프티쇼 선물함")
public class GiftiShowGiftBoxEMCController extends CustOrdDefaultEMCController {
	
	private static final Logger LOG = LoggerFactory.getLogger(MypageEMCController.class);
	
	@Autowired
	private GiftiShowGiftBoxService giftiShowGiftBoxService;

    /**
     * 기프티쇼 선물함 전체보기 탭 조회
     * @param svo
     * @return
     * @throws RestException
     */

    @ApiOperation(value = "기프티쇼 선물함 전체보기 탭 조회", notes = "기프티쇼 선물함 전체 목록을 조회합니다.")
	@RequestMapping(value = "/getCoupons")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
	@ResponseBody
	@MaskResponse
	public Map<String, Object> getCoupons(@RequestBody GiftiShowMBSCouponsSVO svo, HttpServletRequest request) throws RestException{
		Map<String, Object> couponsMap = new HashMap<>();
		RestResponse<List<MyCouponVO>> couponList = null;

		// 로그인 체크
		checkLogin();
		// 점유인증 체크
		String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
		// 앱은 점유인증 체크 하지 않는다.
		boolean isApp = false;
		if ("APP".equals(DeviceUtil.getDevice(request))) {
			isApp = true;
		}
		// 점유인증 또는 앱일 경우
		if("Y".equals(smsAuthCheckYn) || isApp){
			if(isApp){
				svo.setPhone_no(SessionUtil.getCrtftelno());
			}else{
				// 점유인증한 휴대전화 번호와 로그인한 사용자의 휴대전화 번호가 맞지 않으면 점유인증 재요청
				if(SessionUtil.getCrtftelno().equals(SessionUtil.getSmsAuthPhone())){
					// 점유 인증시 휴대폰 번호
					svo.setPhone_no(SessionUtil.getSmsAuthPhone());		
				}else{
					couponsMap.put("smsAuthCheckYn", "N");
					return couponsMap;
				}
			}

			couponList = giftiShowGiftBoxService.getCoupons(svo);

			couponsMap.put("couponList", couponList);
			couponsMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return couponsMap;
		}else{
			couponsMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return couponsMap;
		}
	}


	/**
	 * 기프티쇼 선물함 사용가능 탭 조회
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
    @ApiOperation(value = "기프티쇼 선물함 사용가능 탭 조회", notes = "사용가능한 기프티쇼를 조회합니다.")
	@RequestMapping(value = "/getReceiverExchposblInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
	@ResponseBody
	@MaskResponse
	public Map<String, Object> getReceiverExchposblInfo(@RequestBody GiftiShowMBSReceiverExchposblInfoSVO svo, HttpServletRequest request) throws RestException{
		Map<String, Object> receiverExchposblInfoMap = new HashMap<>();
		RestResponse<List<MyCouponVO>> couponList = null;

        // 바텀바 > 바코드(바로사용 기프티쇼) 호출 여부
        if (!"Y".equals(svo.getIsBarcodeYn())) {
            svo.setIsBarcodeYn("N");
        }

		// 로그인 체크
		checkLogin();
		// 점유인증 체크
		String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
		// 앱은 점유인증 체크 하지 않는다.
		boolean isApp = false;
		if ("APP".equals(DeviceUtil.getDevice(request))) {
			isApp = true;
		}
		// 점유인증 또는 앱일 경우
		if("Y".equals(smsAuthCheckYn) || isApp){
			if(isApp){
				svo.setReceiver_tel_no(SessionUtil.getCrtftelno());
			}else{
				// 점유인증한 휴대전화 번호와 로그인한 사용자의 휴대전화 번호가 맞지 않으면 점유인증 재요청
				if(SessionUtil.getCrtftelno().equals(SessionUtil.getSmsAuthPhone())){
					// 점유 인증시 휴대폰 번호
					svo.setReceiver_tel_no(SessionUtil.getSmsAuthPhone());
				}else{
					receiverExchposblInfoMap.put("smsAuthCheckYn", "N");
					return receiverExchposblInfoMap;
				}
			}

			couponList = giftiShowGiftBoxService.getReceiverExchposblInfo(svo);

			receiverExchposblInfoMap.put("couponList", couponList);
			receiverExchposblInfoMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return receiverExchposblInfoMap;
		}else{
			receiverExchposblInfoMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return receiverExchposblInfoMap;
		}
	}


	
	/**
	 * 기프티쇼 선물함 상세화면
	 * @param apiDto
	 * @return Map<String, Object>
	 * @throws RestException
	 */
    @ApiOperation(value = "기프티쇼 선물함 상세화면", notes = "선물함의 기프티쇼를 상세조회합니다.")
	@RequestMapping(value = "/getCouponDetail")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
	@ResponseBody
	@MaskResponse
	public Map<String, Object> getCouponDetail(@RequestBody ApiDto apiDto, HttpServletRequest request) throws RestException{
		Map<String, Object> couponDetailMap = new HashMap<>();

		// 로그인 체크
		checkLogin();
		// 점유인증 체크
		String smsAuthCheckYn = SessionUtil.getSmsAuthCheckYn();
		// 앱은 점유인증 체크 하지 않는다.
		boolean isApp = false;
		if ("APP".equals(DeviceUtil.getDevice(request))) {
			isApp = true;
		}
		// 점유인증 또는 앱일 경우
		if("Y".equals(smsAuthCheckYn) || isApp){
//			apiDto.setMdcode(apiDto.getSendMassId);
			// S-받은내역 상세리스트
			apiDto.setMode("S");
			if(isApp){
				apiDto.setPhoneNo(SessionUtil.getCrtftelno());
			}else{
				// 점유인증한 휴대전화 번호와 로그인한 사용자의 휴대전화 번호가 맞지 않으면 점유인증 재요청
				if(SessionUtil.getCrtftelno().equals(SessionUtil.getSmsAuthPhone())){
					// 점유 인증시 휴대폰 번호
					apiDto.setPhoneNo(SessionUtil.getSmsAuthPhone());
				}else{
					couponDetailMap.put("smsAuthCheckYn", "N");
					return couponDetailMap;
				}
			}
			// GISHOWCOM-2526_받은선물 상세 API 관련 변경의 건 (reqApiTridYn = 'Y' 시)
			// -- 받은선물 상세 조회 시 전화번호와 기간으로 조회하여 1000 건 제한 걸리는 경우가 발생 하여 원하는 정보를 가져오지 못함
			// -- 외부핀이 대상인 듯... 내부핀은 selectPinInfo 에서 조회 결과 가 있을 때 payID 정보가 셋팅되어 처리됨...
			// -- 받은선물 상세 조회 시 TRID로 원하는 정보만 조회하도록 처리 (외부/내부 상관 없이 trid 로 조회함)
			apiDto.setReqApiTridYn("Y");
			// 쿠폰상세 데이터
			RestResponse<MyCouponVO> couponDetail = null;
			couponDetail = giftiShowGiftBoxService.getCouponDetail(apiDto);

			// 환불제외 대상 브랜드 코드
			List<String> noRefundBrandCodeList = new ArrayList<>();
			noRefundBrandCodeList = giftiShowGiftBoxService.noRefundBrandCodeList();

			// 기프티쇼 기간만료 환불 가능 채널(매체)코드
			List<String> refundChanlList = new ArrayList<>();
			refundChanlList = giftiShowGiftBoxService.refundChanl();

			couponDetailMap.put("couponDetail", couponDetail);
			couponDetailMap.put("noRefundBrandCodeList", noRefundBrandCodeList);
			couponDetailMap.put("refundChanlList", refundChanlList);
			couponDetailMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return couponDetailMap;
		}else{
			couponDetailMap.put("smsAuthCheckYn", smsAuthCheckYn);
			return couponDetailMap;
		}
	}
	
	

	/**
	 * 기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
    @ApiOperation(value = "기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)", notes = "기프티쇼 단일 쿠폰의 상세정보를 조회합니다.")
	@RequestMapping(value = "/getCouponInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "조회결과")})
	@ResponseBody
	public Map<String, Object> getCouponInfo(@RequestBody GiftiShowMBSCouponSVO svo) throws RestException{
		checkLogin();		// 로그인 체크

		Map<String, Object> couponInfoMap = new HashMap<>();

		RestResponse<MyCouponVO> couponInfo = null;
		couponInfo = giftiShowGiftBoxService.getCouponInfo(svo);

		couponInfoMap.put("couponInfo", couponInfo);
		return couponInfoMap;
	}



	/**
	 * 점유인증 1.1
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
    @ApiOperation(value = "점유인증", notes = "점유인증 여부를 조회합니다.")
	@RequestMapping(value = "/certified")
    @ApiResponses({@ApiResponse(code = 200, message = "점유인증결과")})
	@ResponseBody
	public Map<String, Object> certified(@RequestBody GiftiShowMBSReceiverExchposblInfoSVO svo) throws RestException{
		checkLogin();		// 로그인 체크
		String cstPhone = "";
		cstPhone = SessionUtil.getCstPhone();
		String smsAuthCheckYn = "N";
		
		if(SessionUtil.getSmsAuthCheckYn() != null && SessionUtil.getSmsAuthCheckYn().equals("Y")) {
			smsAuthCheckYn ="Y";
		} else {
			smsAuthCheckYn ="N";
		}
		Map<String, Object> map = new HashMap<>();
		map.put("cstPhone", cstPhone);
		map.put("smsAuthCheckYn", smsAuthCheckYn);
		return map;
	}
    
}

