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
package com.kth.nkshop.emtc.cstord.api.controller;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.ErrorResponse;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emtc.cstord.api.service.IniPayService;
import com.kth.nkshop.emtc.cstord.api.service.PgLogService;
import com.kth.nkshop.emtc.cstord.api.service.SimpleMypageService;
import com.kth.nkshop.emtc.cstord.api.service.TossPayService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossAccountCheckRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossAccountCheckSVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 8.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 8.  goldfish  최초 생성
 * </pre>
 */
@RestController
@RequestMapping("/api/mypage")
@Api(value = "/mypage", description = "마이페이지")
@ApiResponses({
    @ApiResponse(code = 500, message = "서버에러", response = ErrorResponse.class)
})
public class SimpleMypageController extends DefaultAPIController{

	private static final Logger LOG = LoggerFactory.getLogger(SimpleMypageController.class);
	
	@Autowired
	SimpleMypageService simpleMypageService;

    @Autowired
    MypageService mypageService;

	@Autowired
	IniPayService iniPayService;
	@Autowired
    TossPayService tossPayService;
	
	@Autowired
    private Aes256Cipher cipher;
	
    @Autowired
    PgLogService pgLogService;

    @Autowired
    private MessageSource messageSource;
	@ApiOperation(value = "회원 상품평 대상 목록 조회", notes = "회원 상품평 대상 목록을 조회합니다.", response = AssessmentProductRVO.class)
    @RequestMapping(value = "/productToAssessmentList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "결과목록", response = AssessmentProductRVO.class)
    })
    @ResponseBody
    public RestResponse<PagingVO<AssessmentProductRVO>> productToAssessmentList(@Valid @RequestBody AssessmentProductSVO svo, BindingResult bindingResult) throws RestException {
        LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<AssessmentProductRVO>> restResponse = new RestResponse<>();
        
        PagingVO<AssessmentProductRVO> pagingVO = simpleMypageService.findProductListToAssessment(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("회원 상품평 대상 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "상품평 평가항목 목록 조회", notes = "상품평 평가항목 목록을 조회합니다.", response = ProductEvaluationItemMasterRVO.class)
	@RequestMapping(value = "/getProductEvaluationItemList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = AssessmentProductRVO.class) })
	@ResponseBody
	public RestResponse<List<ProductEvaluationItemMasterRVO>> getProductEvaluationItemList(@Valid @RequestBody ProductEvaluationItemSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: " + svo.toString());
		checkValidation(bindingResult);
		
		RestResponse<List<ProductEvaluationItemMasterRVO>> restResponse = new RestResponse<>();
		List<ProductEvaluationItemMasterRVO> rvoList = simpleMypageService.getProductEvaluationItemList(svo);
		
		if(rvoList != null && rvoList.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("정상적으로 처리되었습니다.");
			restResponse.setData(rvoList);
		}else{
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("상품평 평가항목 목록이 존재하지 않습니다.");
		}
		return restResponse;
	}
	
	@ApiOperation(value = "찜상품 조회", notes = "찜상품 목록을 조회합니다.", response = WishProductRVO.class)
    @RequestMapping(value = "/searchWishProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "찜상품 결과목록", response = WishProductRVO.class)
    })
    @ResponseBody
	public RestResponse<PagingVO<WishProductRVO>> searchWishProductList(@Valid @RequestBody WishProductSVO svo, BindingResult bindingResult) throws RestException {
		LOG.debug("svo: " + svo.toString());
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<WishProductRVO>> restResponse = new RestResponse<>();
        
        PagingVO<WishProductRVO> pagingVO = simpleMypageService.findWishProduct(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("찜상품 목록이 존재하지 않습니다.");
        }
        return restResponse;
	}



	@ApiOperation(value = "찜상품 조회 카운트", notes = "찜상품 목록 카운트를 조회합니다.", response = WishProductRVO.class)
    @RequestMapping(value = "/searchWishProductCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "찜상품 카운트", response = WishProductRVO.class)
    })
    @ResponseBody
	public RestResponse<Integer> searchWishProductCount(@Valid @RequestBody WishProductSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);

        int result = simpleMypageService.findWishProductCount(svo);

        RestResponse<Integer> restResponse = new RestResponse<>();
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(result);

        return restResponse;
	}


	
	@ApiOperation(value = "찜상품 등록", notes = "찜상품을 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "찜상품 등록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> addWishProduct(@Valid @RequestBody WishProductSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
//      동일 회원, 동일 상품인 경우 RETURN
        WishProductSaveSVO findAlreadyAddYn = simpleMypageService.findAlreadyAddYn(svo.getCstId(), svo.getPrdId());
        if(findAlreadyAddYn == null) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "존재하지 않는 상품입니다.");
        }
        if(!StringUtil.isEmpty(findAlreadyAddYn.getExistYn()) && findAlreadyAddYn.getExistYn() > 0) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "이미 등록된 상품입니다.");
        }
        if (simpleMypageService.addWishProduct(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "찜상품 삭제", notes = "찜상품을 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeWishProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "찜상품 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removeWishProduct(@Valid @RequestBody WishProductRemoveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if(svo.getPrdIds() == null || svo.getPrdIds().size() < 1) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "목록이 존재하지 않습니다.");
        }
        if (simpleMypageService.removeWishProduct(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "CS정보 조회", notes = "CS정보를 조회합니다.", response = CsInfoRVO.class)
    @RequestMapping(value = "/alliance/searchCsInfoList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "CS정보 결과목록", response = CsInfoRVO.class)
    })
    @ResponseBody
	public RestResponse<List<CsInfoRVO>> searchCsInfoList(@Valid @RequestBody CsInfoSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        List<CsInfoRVO> rvoList = simpleMypageService.findCsInfo(svo);
        RestResponse<List<CsInfoRVO>> restResponse = new RestResponse<>();
        
        if(rvoList != null && rvoList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("CS 정보 조회에 성공하였습니다.");
            restResponse.setData(rvoList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("CS 정보 조회 결과가 없습니다.");
        }
        return restResponse;
	}
	
	@ApiOperation(value = "CS정보 등록", notes = "CS정보를 등록합니다.", response = CsInfoSaveRVO.class)
    @RequestMapping(value = "/alliance/addCsInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "CS정보 등록", response = CsInfoSaveRVO.class)
    })
    @ResponseBody
    public RestResponse<CsInfoSaveRVO> addCsInfo(@Valid @RequestBody CsInfoSaveSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString()); 
		checkValidation(bindingResult);
		
        RestResponse<CsInfoSaveRVO> restResponse = new RestResponse<>();
      
        CsInfoSaveRVO saveRvo = simpleMypageService.addCsInfo(svo);
        
        if(saveRvo != null) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("CS 신청완료 하였습니다.");
            restResponse.setData(saveRvo);
        }else{
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("CS 정보를 입력하는 과정에서 오류가 발생되었습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "환불계좌 조회", notes = "환불계좌 목록을 조회합니다.", response = RefundAccountRVO.class)
    @RequestMapping(value = "/searchRefundAccountList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "환불계좌 결과목록", response = RefundAccountRVO.class)
    })
    @ResponseBody
	public RestResponse<PagingVO<RefundAccountRVO>> searchRefundAccountList(@Valid @RequestBody RefundAccountSVO svo, BindingResult bindingResult) throws RestException {
		LOG.info("svo: " + svo.toString());   
        checkValidation(bindingResult);
        
        RestResponse<PagingVO<RefundAccountRVO>> restResponse = new RestResponse<>();
        
        PagingVO<RefundAccountRVO> pagingVO = simpleMypageService.findRefundAccount(svo);
        
        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("환불계좌 목록이 존재하지 않습니다.");
        }
        return restResponse;
	}
	
	@ApiOperation(value = "환불계좌 등록", notes = "환불계좌를 등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/addRefundAccount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "환불계좌 등록", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> addRefundAccount(@Valid @RequestBody RefundAccountSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
//      은행코드가 없으면
        String bnId = simpleMypageService.findBnId(svo.getPgCoBnCdVal());
        if(bnId.equals("")) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "은행코드가 유효하지 않습니다.");
        }else {
        	svo.setBnId(bnId);
        }
//      동일 회원, 동일 계좌번호인 경우 RETURN
        if(simpleMypageService.findRefundAccountAlreadyAddYn(svo) > 0) {
            return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "이미 등록된 환불계좌입니다.\n 확인 후 다시 입력해 주세요.");
        }
        //FIXME 현재 테스트 데이터 : 은행코드마스터 - PG사은행코드상세 테이블 JOIN 시 실명인증 가능한 은행없음
//      실명인증
        TossAccountCheckSVO tossAccountCheckSVO = new TossAccountCheckSVO();
        tossAccountCheckSVO.setLgdName(svo.getAcchNm());
        tossAccountCheckSVO.setLgdBankcode(svo.getPgCoBnCdVal());
        tossAccountCheckSVO.setLgdAccountno(svo.getAcnNo());
        // IP가 필수여서 server로
        String serverHost = null;
        try{
            serverHost = InetAddress.getLocalHost().getHostAddress();
        }catch (UnknownHostException e ){
            serverHost= "127.0.0.1";
        }
        tossAccountCheckSVO.setLgdBuyerip(serverHost);
        TossAccountCheckRVO tossAccountCheckRVO = tossPayService.tossAccountCheck(tossAccountCheckSVO);
        if(Objects.isNull(tossAccountCheckRVO)) return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "환불 계좌 인증에 실패하였습니다.\n입력하신 정보를 다시 확인해 주세요.");
        pgLogService.insertPgLog(svo,tossAccountCheckRVO);
        //계좌본인인증
        if (tossAccountCheckRVO.getMSzResCode() == null || !"0000".equals(tossAccountCheckRVO.getMSzResCode() )) {
            return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "환불 계좌 인증에 실패하였습니다.\n입력하신 정보를 다시 확인해 주세요.");
        }
//      기본계좌 설정 환불계좌 조회
        RefundAccountRVO basicAccount = simpleMypageService.findBasicAccountDetail(svo.getCstId());
        int result = simpleMypageService.addRefundAccount(svo);
        if(svo.getBscAcnYn().equals("Y")&&basicAccount!=null) {
            svo.setCstId(basicAccount.getCstId());
            svo.setPreAcnNo(cipher.encrypt(basicAccount.getAcnNo()));
            svo.setAcnNo(basicAccount.getAcnNo());
            svo.setAcchNm(basicAccount.getAcchNm());
            svo.setBnId(basicAccount.getBnId());
            svo.setBscAcnYn("N");
            simpleMypageService.modifyRefundAccount(svo);
        }
        if (result > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	@ApiOperation(value = "환불계좌 수정", notes = "환불계좌를 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/modifyRefundAccount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "환불계좌 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> modifyRefundAccount(@Valid @RequestBody RefundAccountSaveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
//      은행코드가 없으면
        String bnId = simpleMypageService.findBnId(svo.getPgCoBnCdVal());
        if(bnId.equals("")) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "은행코드가 유효하지 않습니다.");
        }else {
        	svo.setBnId(bnId);
        }
        
        // KSHOPSR-16965 환불계좌 수정 마스킹 처리 - 마스킹된 정보일경우 DB조회
        RefundAccountSVO originSVO = new RefundAccountSVO();
        originSVO.setCstId(svo.getCstId());
        originSVO.setAcnNo(svo.getPreAcnNo());
        RefundAccountRVO originAccount = simpleMypageService.selectFindRefundAccount(originSVO);
        
        if (svo.getAcchNm().contains("*")) {
        	svo.setAcchNm(originAccount.getAcchNm());
        }
        
        if (svo.getAcnNo().contains("*")) {
        	svo.setAcnNo(cipher.decrypt(originAccount.getAcnNo()));
        }
        
        if (StringUtil.isEmpty(svo.getAcchNm()) || StringUtil.isEmpty(svo.getAcnNo())
        		|| svo.getAcchNm().contains("*") || svo.getAcnNo().contains("*")) {
        	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객명 또는 환불계좌 입력이 필요합니다.");
        }


//      기본계좌 설정 환불계좌 조회
        RefundAccountRVO basicAccount = simpleMypageService.findBasicAccountDetail(svo.getCstId());
//      환불계좌 수정
        int result = simpleMypageService.modifyRefundAccount(svo);
//      기본계좌여부가 Y일 경우 기존에 등록된 기본계좌 N으로 설정
        if(svo.getBscAcnYn().equals("Y")&&basicAccount!=null) {
            svo.setCstId(basicAccount.getCstId());
            svo.setAcnNo(basicAccount.getAcnNo());
            svo.setPreAcnNo(cipher.encrypt(basicAccount.getAcnNo()));
            svo.setAcchNm(basicAccount.getAcchNm());
            svo.setBnId(basicAccount.getBnId());
            svo.setBscAcnYn("N");
            simpleMypageService.modifyRefundAccount(svo);
        }
        if (result > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "환불계좌 삭제", notes = "환불계좌를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/removeRefundAccount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "환불계좌 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> removeRefundAccount(@Valid @RequestBody RefundAccountRemoveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        if(svo.getAcnNos() == null || svo.getAcnNos().size() < 1) {
        	return new RestResponse<>(HttpStatus.NOT_FOUND.toString(), "목록이 존재하지 않습니다.");
        }
        
        if (simpleMypageService.removeRefundAccount(svo) > 0) {
        	return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
        }else {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "처리되지 않았습니다.");
        }
    }
	
	@ApiOperation(value = "은행 조회", notes = "은행목록을 조회합니다..", response = Boolean.class)
    @RequestMapping(value = "/getBankList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "은행 조회", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<List<PgBankCodeVO>> getBankList(@Valid @RequestBody PgBankCodeVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        RestResponse<List<PgBankCodeVO>> restResponse = new RestResponse<>();
        
        List<PgBankCodeVO> bankList = simpleMypageService.getBankList();
        
        if(bankList != null && bankList.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(bankList);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("은행 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }
	
	@ApiOperation(value = "비회원 환불계좌 삭제", notes = "비회원 환불계좌를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/nonCstRemoveRefundAccount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "환불계좌 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> nonCstRemoveRefundAccount(@Valid @RequestBody RefundAccountRemoveSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);
        
        simpleMypageService.nonCstRemoveRefundAccount(svo);
        	
        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }
	
	@ApiOperation(value = "1:1문의 유형 조회", notes = "1:1문의 유형을 조회합니다.", response = Boolean.class)
	@RequestMapping(value = "/getSrClsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({
		@ApiResponse(code = 200, message = "1:1문의 유형 조회", response = Boolean.class)
	})
	@ResponseBody
	public RestResponse<?> getSrClsList(@Valid @RequestBody SrClsDto vo, BindingResult bindingResult)
			throws RestException {
		checkValidation(bindingResult);

		List<SrClsDto> srClsList = simpleMypageService.getSrClsList(vo);

		RestResponse<List<SrClsDto>> restResponse = new RestResponse<>();

		if (srClsList != null && srClsList.size() > 0) {
			restResponse.setResultCode(HttpStatus.OK.toString());
			restResponse.setResultMessage("CS 정보 조회에 성공하였습니다.");
			restResponse.setData(srClsList);
		} else {
			restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
			restResponse.setResultMessage("CS 정보 조회 결과가 없습니다.");
		}
		return restResponse;
	}

    @ApiOperation(value = "연락처관리 그룹 조회", notes = "연락처관리 그룹 목록을 조회합니다.", response = AssessmentProductRVO.class)
    @RequestMapping(value = "/selectCustomerAddressBookGroupList", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<PagingVO<MobilePhoneAddressRVO>> selectCustomerAddressBookGroupList(@Valid @RequestBody MobilePhoneAddressSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<MobilePhoneAddressRVO>> restResponse = new RestResponse<>();

        PagingVO<MobilePhoneAddressRVO> pagingVO = simpleMypageService.selectCustomerAddressBookGroupList(svo);

        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("연락처관리 그룹 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }

    @ApiOperation(value = "연락처관리 그룹 등록, 수정", notes = "연락처관리 그룹을  등록, 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/upsertCustomerAddressBookGroup", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "연락처관리 그룹 등록, 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> upsertCustomerAddressBookGroup(@Valid @RequestBody List<MobilePhoneAddressSVO> svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        simpleMypageService.upsertCustomerAddressBookGroup(svo);

        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }

    @ApiOperation(value = "연락처관리 그룹 삭제", notes = "연락처관리 그룹을  삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/deleteCustomerAddressBookGroup", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "연락처관리 그룹 삭제", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> deleteCustomerAddressBookGroup(@Valid @RequestBody MobilePhoneAddressSVO svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        simpleMypageService.deleteCustomerAddressBookGroup(svo);

        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }

    @ApiOperation(value = "연락처관리 상세 조회", notes = "연락처관리 상세 목록을 조회합니다.", response = AssessmentProductRVO.class)
    @RequestMapping(value = "/selectCustomerAddressBookDetailList", method = RequestMethod.POST)
    @ResponseBody
    public RestResponse<PagingVO<MobilePhoneAddressRVO>> selectCustomerAddressBookDetailList(@Valid @RequestBody MobilePhoneAddressSVO svo, BindingResult bindingResult) throws RestException {
        LOG.info("svo: " + svo.toString());
        checkValidation(bindingResult);

        RestResponse<PagingVO<MobilePhoneAddressRVO>> restResponse = new RestResponse<>();

        PagingVO<MobilePhoneAddressRVO> pagingVO = simpleMypageService.selectCustomerAddressBookDetailList(svo);

        if(pagingVO != null && pagingVO.getList() != null && pagingVO.getList().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(pagingVO);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("연락처관리 상세 목록이 존재하지 않습니다.");
        }
        return restResponse;
    }

    @ApiOperation(value = "연락처관리 그룹 등록", notes = "연락처관리 그룹을  등록합니다.", response = Boolean.class)
    @RequestMapping(value = "/insertCustomerAddressBookDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "연락처관리 그룹 등록, 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> insertCustomerAddressBookDetail(@Valid @RequestBody List<MobilePhoneAddressSVO> svo, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        simpleMypageService.insertCustomerAddressBookDetail(svo);

        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }

    @ApiOperation(value = "연락처관리 상세 수정", notes = "연락처관리 상세를 수정합니다.", response = Boolean.class)
    @RequestMapping(value = "/updateCustomerAddressBookDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "연락처관리 상세 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> updateCustomerAddressBookDetail(@Valid @RequestBody List<MobilePhoneAddressSVO> svoList, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        simpleMypageService.updateCustomerAddressBookDetail(svoList);

        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }

    @ApiOperation(value = "연락처관리 상세 삭제", notes = "연락처관리 상세를 삭제합니다.", response = Boolean.class)
    @RequestMapping(value = "/deleteCustomerAddressBookDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "연락처관리 상세 수정", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> deleteCustomerAddressBookDetail(@Valid @RequestBody List<MobilePhoneAddressSVO> svoList, BindingResult bindingResult) throws RestException {
        checkValidation(bindingResult);

        simpleMypageService.deleteCustomerAddressBookDetail(svoList);

        return new RestResponse<>(HttpStatus.OK.toString(), "정상적으로 처리되었습니다.");
    }

    @ApiOperation(value = "적립여부 확인", notes = "이전에 적립여부를 조회합니다.")
    @RequestMapping(value = "/provideGdasPoint", method = RequestMethod.POST)
    @ResponseBody
    @ApiResponses({
            @ApiResponse(code = 200, message = "적립 건수 조회")
    })
    public RestResponse<?> provideGdasPoint(@Valid @RequestBody SavePointInfoSVO svo, HttpServletRequest request) throws RestException {
        RestResponse<?> restResp = new RestResponse<>();
        EventValidationSVO eventData = new EventValidationSVO();

        // 일단 적립여부 체크
        if(mypageService.getGdasPointInfo(svo)) {
            eventData.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
            eventData.setCstId(svo.getCstId());
            eventData.setEmYn(svo.getEmYn());
            eventData.setCstGdTpCd(svo.getCstGdTpCd());

            eventData.setOfrPrvsPntmTpCd("18");
            eventData.setOrdId(svo.getOrdId());
            eventData.setOrdSeq(svo.getOrdSeq());
            eventData.setPrdId(svo.getPrdId());
            eventData.setBhvrTpDtlCd("20"); // KSHOPSR-7670 상품평 리워드 지급은 등록된 상품평 데이터로 구분 처리
            eventData.setDeviceType(svo.getDeviceType());
            eventData.setServiceChannel(svo.getServiceChannel());
            eventData.setAppKind(svo.getAppKind());
            restResp = mypageService.provideReward(eventData);
        } else {
            return new RestResponse<>(HttpStatus.NOT_FOUND, messageSource);
        }

        return restResp;
    }

}

