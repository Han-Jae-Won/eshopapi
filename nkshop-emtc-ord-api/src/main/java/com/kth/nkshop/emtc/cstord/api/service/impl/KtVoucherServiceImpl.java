package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.KtVoucherMapper;
import com.kth.nkshop.emtc.cstord.api.service.KtVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerUseLmtSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayPreTransRegRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

@Service
public class KtVoucherServiceImpl implements KtVoucherService{
	
	private static final Logger LOG = LoggerFactory.getLogger(KtVoucherServiceImpl.class);
	
	@Value("${emtc.gateway.url}")
	private String gatewayUrl;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private KtVoucherMapper ktVoucherMapper;
	
	@Autowired
	private CustomerMapper customerMapper;
	
	@Autowired
	private RestUtil restUtil;
	
	@Autowired
    private Aes256Cipher cipher;
	
	@Value("${ktvoucher.revised.date}")
	private String ktVoucherRevDate;
	
	@Override
	public KtVoucherRVO voucherAuth(KtVoucherSVO svo) throws RestException{
		KtVoucherRVO rvo = null;
		try {
			RestResponse<KtVoucherRVO> restResponse = (RestResponse<KtVoucherRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/ktvoucher/voucherAuth", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), KtVoucherRVO.class);
			
			// 시스템ID 
	 		if ("005".equals(svo.getMdaTpCd())) {
	 			CommonUtil.setMcSystemId(rvo);
	 		} else {
	 			CommonUtil.setEcSystemId(rvo);
	 		}
	 		
	 		if (!rvo.isSuccess()) {
	 			rvo.setVchrNo(svo.getVchrNo());
	 			rvo.setKtVchrReqsTpCd(svo.getKtVchrReqsTpCd());
	 		}
	 		
	 		rvo.setCstId(svo.getCstId());
	 		
	 		// 연동 로그 저장 
	 		ktVoucherMapper.insertKtVoucherLog(rvo);
			
//			if (!rvo.isSuccess()) {
//	 			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getResultMsg());
//	 		} 
			
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
		
		return rvo;
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC005-'.concat(#svo.getVchrNo())")
	public KtVoucherRVO payRequest(KtVoucherSVO svo) throws RestException{
		KtVoucherRVO rvo = null;
		try {
			RestResponse<KtVoucherRVO> restResponse = (RestResponse<KtVoucherRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/ktvoucher/payRequest", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), KtVoucherRVO.class);
			
			// 시스템ID 
	 		if ("005".equals(svo.getMdaTpCd())) {
	 			CommonUtil.setMcSystemId(rvo);
	 		} else {
	 			CommonUtil.setEcSystemId(rvo);
	 		}
	 		
	 		if (!rvo.isSuccess()) {
	 			rvo.setVchrNo(svo.getVchrNo());
	 			rvo.setKtVchrReqsTpCd(svo.getKtVchrReqsTpCd());
	 		}
	 		
	 		// 연동 로그 저장 
			ktVoucherMapper.insertKtVoucherLog(rvo);
			
			if (rvo.isSuccess()) {
				// 고객 알파포인트 전환 insert
		 		rvo.setApnHngClsfCd("100"); // 전환
		 		rvo.setApnHngCnn("알파포인트 전환");
		 		rvo.setApnExhsTpCd("0"); // 진행
		 		
		 		// KSHOPSR-7070 KT통합 상품권 할인정보 연동
		 		Date now = new Date();
		    	Date startDate = DateUtil.parse(ktVoucherRevDate, "yyyyMMddHHmmss");
		    	
		    	if(now.before(startDate)) {
		 			rvo.setVchrDsnAmt("0");
		 			rvo.setApnCnvDsnAmt("0");
		 			rvo.setApnCnvDsnRmAmt("0");
		 			rvo.setApnRfnPssYn("Y");
		 			rvo.setVchrRvrtPssYn("Y");
		 		} else {
		 			String vchrDsnAmtStr = StringUtil.defaultString(svo.getVchrDsnAmt(), "0");
		 			rvo.setVchrDsnAmt(vchrDsnAmtStr);
		 			
		 			int vchrDsnAmt = Integer.parseInt(vchrDsnAmtStr);
		 			if(vchrDsnAmt > 0) {
		 				int reqsAmt = Integer.parseInt(svo.getReqsAmt());
		 				int vchrAmt = svo.getVchrAmt();
		 				
		 				rvo.setApnCnvDsnAmt(Double.toString(Math.floor((reqsAmt*vchrDsnAmt)/vchrAmt)));
		 			} else {
		 				rvo.setApnCnvDsnAmt("0");
		 			}
		 			
		 			rvo.setApnCnvDsnRmAmt(rvo.getApnCnvDsnAmt());
		 			
		 			if(svo.getKtVchrDealClsfCd().equals("01")) {
		 				rvo.setApnRfnPssYn("Y");
		 			} else {
		 				rvo.setApnRfnPssYn("N");
		 			}
		 			rvo.setVchrRvrtPssYn("N");
		 		}
		 		
		 		
		 		ktVoucherMapper.insertOrdCstApnCnvX(rvo);
		 		
		 		ktVoucherMapper.execSP_ORD_CST_APN_CNV(rvo);
        		
        		if (!"0000".equals(rvo.getOutResultCode())) { // 0000 이 아니면 실패 
        			LOG.error("execSP_ORD_CST_APN_CNV 프로시저 호출 에러 코드 : {}, 에러 메시지 : {}", rvo.getOutResultCode(), rvo.getOutResultMessage());
					throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 전환이 실패되었습니다.");
        		}
			}
		} catch(Exception e) {
			LOG.debug(e.getMessage());
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		
		return rvo;
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC006-'.concat(#svo.getVchrNo())")
	public KtVoucherRVO payCancel(KtVoucherSVO svo) throws RestException{
		KtVoucherRVO rvo = null;
		try {
			// 일련번호로 승인번호 조회 
			KtVoucherRVO apvNoRvo = ktVoucherMapper.selectApvNo(svo);
			
			if (StringUtil.isEmpty(apvNoRvo)) {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "취소할 알파포인트가 없습니다.");
			}
			
			if ("20".equals(apvNoRvo.getKtVchrClsfCd())) {
	    		svo.setKtVchrReqsTpCd("102"); //KT알파 쇼핑전용상품권
	    	} else {
	    		svo.setKtVchrReqsTpCd("202"); //범용상품권
	    	}
			svo.setPayApvNo(apvNoRvo.getPayApvNo());
			
			RestResponse<KtVoucherRVO> restResponse = (RestResponse<KtVoucherRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/ktvoucher/payCancel", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), KtVoucherRVO.class);
			
			// 시스템ID 
	 		if ("005".equals(svo.getMdaTpCd())) {
	 			CommonUtil.setMcSystemId(rvo);
	 		} else {
	 			CommonUtil.setEcSystemId(rvo);
	 		}
	 		
	 		if (!rvo.isSuccess()) {
	 			rvo.setVchrNo(svo.getVchrNo());
	 			rvo.setKtVchrReqsTpCd(svo.getKtVchrReqsTpCd());
	 		}
	 		
	 		// 연동 로그 저장 
			ktVoucherMapper.insertKtVoucherLog(rvo);
			
			if (rvo.isSuccess()) {
				// 고객 알파포인트 전환취소 insert
				rvo.setIntCnvSttSeq(svo.getApnCnvSttSeq());
		 		rvo.setApnHngCnn("알파포인트 전환취소");
		 		ktVoucherMapper.insertOrdCstApnCnvXCnvCancel(rvo);
		 		
		 		ktVoucherMapper.execSP_ORD_CST_APN_CNV_CNL(rvo);
		 		
				if (!"0000".equals(rvo.getOutResultCode())) { // 0000 이 아니면 실패 
					LOG.error("execSP_ORD_CST_APN_CNV_CNL 프로시저 호출 에러 코드 : {}, 에러 메시지 : {}", rvo.getOutResultCode(), rvo.getOutResultMessage());
					throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 전환취소가 실패되었습니다.");
				}
			}
		} catch(Exception e) {
			LOG.debug(e.getMessage());
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		
		return rvo;
	}

	@Override
	public CustomerUseLmtRVO customerUseLmtCheck(CustomerUseLmtSVO customerUseLmtSVO) {
		String useLmtYn = "";
		String type = "";
		long limitSecond = 0;	// 남은제한시간

		CustomerUseLmtRVO customerUseLmtRVO = customerMapper.getCustomerUseLmtCtl(customerUseLmtSVO);
		// 고객사용제한관리 데이터가 있는 경우
		if(customerUseLmtRVO != null) {
			useLmtYn = customerUseLmtRVO.getUseLmtYn();
			
			type = "alpha";
			Date nowDate = customerUseLmtRVO.getNowDate();			// DB현재시간
			Date accessBdate = customerUseLmtRVO.getAccessDate();		// 접근시작일시
			long longNowDate = nowDate.getTime();
			long longAccessDate = accessBdate.getTime();

			// 제한여부가 제한인 경우
			if("1".equals(useLmtYn)) {
				Date limitBdate = customerUseLmtRVO.getUseLmtBgnDtm();	// 제한시작일시
				Date limitEdate = customerUseLmtRVO.getUseLmtClDtm();	// 제한종료일시
				long longLimitBdate = limitBdate.getTime();
				long longLimitEdate = limitEdate.getTime();
				limitSecond = longLimitEdate-longNowDate;														// 제한종료시간 - 현재시간

				// 제한 시간이 지난 경우 (제한 종료 시간이 DB현재 시간보다 작은 경우)
				if(longLimitEdate < longNowDate) {
					useLmtYn = "0";
				}
			}
		} else {
			useLmtYn = "0";
		}

		customerUseLmtRVO = new CustomerUseLmtRVO();
		// 허용 인 경우
		if("0".equals(useLmtYn)) {
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		// 제한 인 경우
		} else {
			String msg = "6회 이상 잘못 입력되어 5분 동안 조회가 제한되었습니다.\n상품권 문의는 기프티쇼 고객센터(1588-6474)로 연락주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)";
			customerUseLmtRVO.setMessage(msg);
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		}

		return customerUseLmtRVO;
	}

	@Override
	public CustomerUseLmtRVO insertCustomerUseLmtCtl(CustomerUseLmtSVO customerUseLmtSVO) {
		String useLmtYn = "";
		String type = "";
		long limitSecond = 0;																					// 남은제한시간

		CustomerUseLmtRVO customerUseLmtRVO = customerMapper.getCustomerUseLmtCtl(customerUseLmtSVO);

		// 고객사용제한관리 데이터가 있는 경우
		if(customerUseLmtRVO != null) {
			useLmtYn = customerUseLmtRVO.getUseLmtYn();
			Date nowDate = customerUseLmtRVO.getNowDate();			// DB현재시간
			Date accessBdate = customerUseLmtRVO.getAccessDate();		// 접근시작일시
			long longNowDate = nowDate.getTime();
			long longAccessDate = accessBdate.getTime();

			// 제한여부가 제한인 경우
			if("1".equals(useLmtYn)) {
				Date limitBdate = customerUseLmtRVO.getUseLmtBgnDtm();	// 제한시작일시
				Date limitEdate = customerUseLmtRVO.getUseLmtClDtm();	// 제한종료일시
				long longLimitBdate = limitBdate.getTime();
				long longLimitEdate = limitEdate.getTime();
				limitSecond = longLimitEdate-longNowDate;														// 제한종료시간 - 현재시간

				// 제한 시간이 지난 경우 (제한 종료 시간이 DB현재 시간보다 작은 경우)
				if(longLimitEdate < longNowDate) {
					useLmtYn = "0";
					customerUseLmtRVO.setCnncCnt(0);
					// 초기화 및 접근 횟수 1회로 업데이트
					customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
				}
			// 제한여부가 허용인 경우
			} else {
				int accessCount = customerUseLmtRVO.getCnncCnt();

				// 횟수가 6회 미만인 경우
				if(accessCount < 6) {
					// 접근시작 1분 이내
					if(longNowDate-longAccessDate < 60000) {
						// 접속횟수가 5회인 경우 접속제한 처리
						if(accessCount == 5) {
							// 제한시간 1분 및 횟수 업데이트
							useLmtYn = "1";
							customerUseLmtSVO.setType("alpha");
							customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
						} else {
							// 접근 횟수 업데이트
							customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
						}
					// 접근시작 1분 이후
					} else {
						customerUseLmtRVO.setCnncCnt(0);
						// 초기화 및 접근 횟수 1회로 업데이트
						customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
					}
				// 횟수가 6회 이상인 경우
				} else {
					// 제한시간 1분 및 횟수 업데이트
					useLmtYn = "1";
					customerUseLmtSVO.setType("alpha");
					customerMapper.updateCustomerUseLmtCtl(customerUseLmtSVO);
				}
			}
		// 고객사용제한관리 데이터가 없는 경우
		} else {
			// 고객사용제한관리 데이터 인서트
			customerUseLmtRVO = new CustomerUseLmtRVO();
			useLmtYn = "0";
			customerUseLmtRVO.setCnncCnt(0);
			customerMapper.insertCustomerUseLmtCtl(customerUseLmtSVO);
		}
		
		// 허용 인 경우
		String msg = "유효한 번호가 아닙니다.\n번호를 다시 확인해주세요.\n6회 이상 오입력 시 조회가 제한됩니다. (1회/6회)";
		if("0".equals(useLmtYn)) {
			if(customerUseLmtRVO != null) {
				msg = "유효한 번호가 아닙니다.\n번호를 다시 확인해주세요.\n6회 이상 오입력 시 조회가 제한됩니다. ("+(customerUseLmtRVO.getCnncCnt()+1)+"회/6회)";
			}
			customerUseLmtRVO.setMessage(msg);
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		// 제한 인 경우
		} else {
			msg = "6회 이상 잘못 입력되어 5분 동안 조회가 제한되었습니다.\n상품권 문의는 기프티쇼 고객센터(1588-6474)로 연락주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)";
			customerUseLmtRVO.setMessage(msg);
			customerUseLmtRVO.setUseLmtYn(useLmtYn);
		}
		
		return customerUseLmtRVO;
	}
	
	@Override
	public void updateCustomerReset(CustomerUseLmtSVO customerUseLmtSVO) {
		customerUseLmtSVO.setType("coupon");
		customerMapper.updateCustomerUseLmtCtlReset(customerUseLmtSVO);
	}
	
	@Override
	public void ktVoucherAlertMessage(KtVoucherRVO rvo) {
		if("E0001".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("통신 오류가 발생하였습니다.\n잠시 후 다시 시도해주시고 지속 발생 시 기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
		else if("E0003".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("KT알파 쇼핑에서 사용할 수 없는 번호입니다.\n번호를 다시 확인해주세요.\n지속 발생 시 기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		} 
		else if("E0004".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("유효한 번호로 확인되지 않습니다.\n번호를 다시 확인해주세요.\n지속 발생 시 기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
		else if("E0006".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("이미 사용된 상품권입니다.\n상품권 문의는 기프티쇼 고객센터(1588-6474)로 연락주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		} 
		else if("E0007".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("유효기간이 만료된 상품권입니다.\n상품권 문의는 기프티쇼 고객센터(1588-6474)로 연락주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		} 
		else if("E0008".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("통신 오류가 발생하였습니다.\n잠시 후 다시 시도해주시고 지속 발생 시 기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
		else if("E0009".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("전환 내역이 없어 취소할 수 없습니다.\n기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		} 
		else if("E0106".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("상품권 전환/취소 처리가 정상적으로 이루어지지 않았습니다.\n기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		} 
		else if("E0108".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("잔액이 부족합니다.\n상품권 문의는 기프티쇼 고객센터(1588-6474)로 연락주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
		else if("E0109".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("전환 내역이 없어 취소할 수 없습니다.\n기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
		else if("E0303".equals(rvo.getErrCdVal())) {
			rvo.setErrRsnCmmt("전환/취소 처리가 불가한 상품권입니다.\n기프티쇼 고객센터(1588-6474)로 문의주세요.\n(고객센터 운영시간 : 공휴일 제외 평일 09:00~18:00)");
		}
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC008-'.concat(#svo.getCstId())")
	public KtVoucherRVO payRfn(KtVoucherSVO svo) throws RestException {
		KtVoucherRVO rvo = new KtVoucherRVO();
		try {
			RefundAccountRVO account = ktVoucherMapper.selectRefundAccount(svo.getCstId());
			
			if(account != null) {
				rvo.setCstId(svo.getCstId());
				rvo.setBnId(account.getBnId());
				rvo.setBnNm(account.getBnNm());
				rvo.setAcnNo(cipher.decrypt(account.getAcnNo()));
				rvo.setAcchNm(account.getAcchNm());
				rvo.setPaymRsn("환불요청");
				rvo.setInstprId(svo.getInstprId());
			} else {
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "알파포인트 환불 계좌가 존재하지 않습니다.");
			}
			
			ktVoucherMapper.execSP_ORD_CST_APN_RFN(rvo);
        		
    		if (!"0000".equals(rvo.getOutResultCode())) { // 0000 이 아니면 실패 
    			LOG.error("execSP_ORD_CST_APN_RFN 프로시저 호출 에러 코드 : {}, 에러 메시지 : {}", rvo.getOutResultCode(), rvo.getOutResultMessage());
				throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getOutResultMessage());
    		}
		} catch(Exception e) {
			LOG.debug(e.getMessage());
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		
		return rvo;
	}
}
