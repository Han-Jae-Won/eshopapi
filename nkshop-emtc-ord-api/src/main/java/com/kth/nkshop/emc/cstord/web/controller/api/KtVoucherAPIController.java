package com.kth.nkshop.emc.cstord.web.controller.api;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.kth.nkshop.emc.common.controller.DefaultWebAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.cstord.web.service.KtVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

@RestController("OrdKtVoucherAPIController")
@RequestMapping(value = "/web/api/ktvoucher")
public class KtVoucherAPIController extends DefaultWebAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(KtVoucherAPIController.class);
	@Autowired
	private KtVoucherService ktVoucherService;
	
	/**
	 * 상품권 인증 및 잔액조회 
	 * 
	 * @param 
	 * @return 
	 * @exception
	 */
    @RequestMapping(value = "/voucherAuth")
    @ResponseBody
    public KtVoucherRVO voucherAuth(@RequestBody KtVoucherSVO svo, HttpServletRequest request) throws RestException {
    	/*String clientIp = request.getHeader("ns-client-ip");
    	if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getHeader("x-forwarded-for");
        }
        if (!org.springframework.util.StringUtils.hasText(clientIp)) {
            clientIp = request.getRemoteAddr();
        }*/
    	String clientIp = DeviceUtil.getClntIp(request);
        svo.setUseLmtId(clientIp);
//    	KtVoucherSVO svo = new KtVoucherSVO();
//    	svo.setVchrNo("900992398681");
//    	svo.setMdaTpCd("005"); // MC 005, EC : 006
    	svo.setKtVchrReqsTpCd("100");
    	svo.setReqsDtm(DateUtil.getToday("yyyyMMddHHmmss"));
    	svo.setCstId(SessionUtil.getCstId());
    	LOG.info("svo: " + svo.toString());
    	
    	return ktVoucherService.voucherAuth(svo);
    }
    
    /**
     * 알파포인트 전환
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/payRequest")
    @ResponseBody
    public RestResponse<?> payRequest(@RequestBody KtVoucherSVO svo) throws RestException {
//    	KtVoucherSVO svo = new KtVoucherSVO();
//		svo.setCstId("고객ID");
//    	svo.setVchrNo("900992398681");
//    	svo.setMdaTpCd("005"); // MC 005, EC : 006
//    	svo.setReqsAmt("100"); // 요청금액
//    	// KT상품권 유형코드
//    	svo.setKtVchrClsfCd("10"); //voucherAuth 리턴값중 ktVchrClsfCd
//    	// KT상품권 거래유형코드
//    	svo.setKtVchrDealClsfCd("02"); //voucherAuth 리턴값중 ktVchrDealClsfCd
//    	// 상품권 금액
//    	svo.setVchrAmt(10000);//voucherAuth 리턴값중 proCost
//    	// 삼품권 잔액(조회시점)
//    	svo.setVchrRmAmt(10000); //voucherAuth 리턴값중 usePssAmt
//    	// 상품권 유효시작일자
//    	svo.setVldBgnDate("20210909"); //voucherAuth 리턴값중 vldBgnDate
//    	// 상품권 유효종료일자
//    	svo.setVldClDate("20211009"); //voucherAuth 리턴값중 vldClDate
    	svo.setCstId(SessionUtil.getCstId());
		
		//KSHOPSR-5882 통합상품권의 경우 다른 사이트에서 원단위 결제에 대한 방어 코딩 추가
		if(StringUtils.isNumeric(svo.getReqsAmt())) {
			int amt = Integer.parseInt(svo.getReqsAmt());
			int reqsAmt = (int) (Math.floor(amt/100)*100);
			svo.setReqsAmt(Integer.toString(reqsAmt));
			LOG.info("svo.getReqsAmt(): " + svo.getReqsAmt());
		} else {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(), "전환 금액이 올바르지 않습니다.");
		}
    	
    	if ("20".equals(svo.getKtVchrClsfCd())) {
    		svo.setKtVchrReqsTpCd("101"); //K쇼핑전용상품권
    	} else {
    		svo.setKtVchrReqsTpCd("201"); //범용상품권
    	}
    	svo.setReqsDtm(DateUtil.getToday("yyyyMMddHHmmss"));
    	LOG.info("svo: " + svo.toString());
    	
    	return ktVoucherService.payRequest(svo);
    }
    
    /**
     * 알파포인트 전환취소
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/payCancel")
    @ResponseBody
    public RestResponse<?> payCancel(@RequestBody KtVoucherSVO svo) throws RestException {
//    	KtVoucherSVO svo = new KtVoucherSVO();
//    	// KT상품권 유형코드
//    	svo.setCstId("고객ID");
//    	svo.setVchrNo("900992398681");
//    	svo.setMdaTpCd("005"); // MC 005, EC : 006
//    	svo.setApnCnvSttSeq("전환내역일련번호"); ORD_CST_APN_CNV_X.APN_CNV_STT_SEQ
//    	svo.setReqsAmt("100"); // 요청금액
    	svo.setCstId(SessionUtil.getCstId());
    	
    	svo.setReqsDtm(DateUtil.getToday("yyyyMMddHHmmss"));

    	LOG.info("svo: " + svo.toString());
    	
    	return ktVoucherService.payCancel(svo);
    }
    
    /**
     * 알파포인트 환불 가능 금액 및 환불계좌 체크
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/getRfnPssAlphaPoint")
    @ResponseBody
    public RestResponse<?> getRfnPssAlphaPoint(@RequestBody KtVoucherSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	
    	return ktVoucherService.getRfnPssAlphaPoint(svo);
    }
    
    /**
     * 알파포인트 환불처리
     * 
     * @param 
     * @return 
     * @exception
     */
    @RequestMapping(value = "/payRfn")
    @ResponseBody
    public RestResponse<?> payRfn(@RequestBody KtVoucherSVO svo) throws RestException {
    	svo.setCstId(SessionUtil.getCstId());
    	
    	return ktVoucherService.payRfn(svo);
    }
}
