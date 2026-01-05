package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emtc.cstord.api.dao.maindb.AlphaPayMapper;
import com.kth.nkshop.emtc.domain.alphaPay.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageAlphaPayMapper;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaPayService;
import com.kth.nkshop.emtc.domain.common.RestResponse;

import java.util.Objects;

@Service
public class MypageAlphaPayServiceImpl implements MypageAlphaPayService{

	private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaPayServiceImpl.class);

	@Value("${emtc.gateway.url}")
	private String gatewayUrl;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private MypageAlphaPayMapper mypageAlphaPayMapper;

	@Autowired
	private AlphaPayMapper alphaPayMapper;

	@Autowired
	private RestUtil restUtil;

	@Override
	public AlphaPayCustomerInfoRVO searchAlphaPayUserInfo(AlphaPaySchMemSVO svo) throws RestException {
		AlphaPayCustomerInfoRVO rvo = null;
		try {
		    // DB 조회 고객번호 : svo.getUserId()
		    // 알파페이 결제관리 명세 조회
			// AlphaPayCustomerInfoRVO payCtlRvo = mypageAlphaPayMapper.getAlphaPayCtl(svo.getUserId());

			AlphaPayCustomerInfoRVO payCtlRvo = alphaPayMapper.getAlphaPayCtl(svo);
			if(Objects.nonNull(payCtlRvo)) {
				rvo = payCtlRvo;
			} else {
				rvo = new AlphaPayCustomerInfoRVO();
			}

		    /*if(payCtlRvo != null) {
		    	if(StringUtil.isNotEmpty(payCtlRvo.getWpayCstKey())) {
			    	// 회원 상태 조회
			    	AlphaPayBaseSVO baseSVO = new AlphaPayBaseSVO();
			    	baseSVO.setWpayUserKey(payCtlRvo.getWpayCstKey());

			    	RestResponse<AlphaPayUserInfoRVO> restResponse = (RestResponse<AlphaPayUserInfoRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/userinfo", baseSVO, RestResponse.class, restUtil.getHeader()).getBody();
			    	AlphaPayUserInfoRVO userInfoRvo = objectMapper.convertValue(restResponse.getData(), AlphaPayUserInfoRVO.class);

			    	if(userInfoRvo != null) {

			    		// wpay연동결과 조회 성공인 경우
			    		if(CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(userInfoRvo.getResultCode())) {
			    			rvo = payCtlRvo;
			    			// 회원상태가 정상인 아닌 경우(탈퇴/미등록)
			    			if(!"00".equals(userInfoRvo.getStatus()) || CodeConstants.YN_Y.equals(payCtlRvo.getWtwYn())) {
			    				// 탈퇴 회원인 경우
//			    				if("02".equals(userInfoRvo.getStatus())) {
//			    					// DB상 탈퇴회원이 아닌 경우 탈퇴회원으로 변경 추가
//			    					if(payCtlRvo.getWtwYn() != null && CodeConstants.YN_N.equals(payCtlRvo.getWtwYn())) {
//				    					AlphaPayCtlSVO uptSvo = new AlphaPayCtlSVO();
//				    					uptSvo.setCstId(payCtlRvo.getCstId());
//				    					uptSvo.setMdfprId(svo.getMdfprId());
//				    					uptSvo.setWtwYn(CodeConstants.YN_Y);
//
//				    					mypageAlphaPayMapper.updateAlphaPayCtl(uptSvo);
//				    				}
//			    				}
			    				// 고객정보 및 ci 조회
			    				AlphaPayCustomerInfoRVO customerRvo = mypageAlphaPayMapper.searchCustomer(svo.getUserId());
			    				rvo = customerRvo;
			    			}
//			    			else {
//			    				// DB에 탈퇴 회원이 인 경우 정상회원으로 변경 추가
//			    				if(payCtlRvo.getWtwYn() != null && CodeConstants.YN_Y.equals(payCtlRvo.getWtwYn())) {
//			    					AlphaPayCtlSVO uptSvo = new AlphaPayCtlSVO();
//			    					uptSvo.setCstId(payCtlRvo.getCstId());
//			    					uptSvo.setMdfprId(svo.getMdfprId());
//			    					uptSvo.setWtwYn(CodeConstants.YN_N);
//
//			    					mypageAlphaPayMapper.updateAlphaPayCtl(uptSvo);
//			    				}
//			    			}
			    			return rvo;
			    		}
			    	}
			    }
		    }
		    // 알파페이 결제관리 명세 조회 데이터가 없는 경우
			else {
				// 고객정보 및 ci 조회
				AlphaPayCustomerInfoRVO customerRvo = mypageAlphaPayMapper.searchCustomer(svo.getUserId());

				if(customerRvo != null) {
					rvo = customerRvo;
				} else {
					throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "고객 정보가 존재하지 않습니다.");
				}
		    }*/
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

		return rvo;
	}

	@Override
	public AlphaPayPayinfosRVO searchPayInfos(AlphaPayPayinfosSVO svo) throws RestException {
		AlphaPayPayinfosRVO rvo = null;
		try {
		    RestResponse<AlphaPayPayinfosRVO> restResponse = (RestResponse<AlphaPayPayinfosRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/payinfos", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayPayinfosRVO.class);

	    	if(rvo != null) {
	    		return rvo;
	    	} else { // 소스 오류 수정으로 임시로 수정(추후 수정 필요!)
	    		rvo = new AlphaPayPayinfosRVO();
				return rvo;
	    	}
		} catch(Exception e) {
            LOG.debug(e.getMessage());
//            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            rvo = new AlphaPayPayinfosRVO();
			return rvo;
		}
//		return rvo;
	}

	@Override
	public boolean withdrawal(AlphaPayCtlSVO svo) throws RestException {
		AlphaPayBaseRVO rvo = null;
		try {
			// 알파페이 결제관리 명세 조회
			AlphaPayCustomerInfoRVO userInfoRvo = mypageAlphaPayMapper.getAlphaPayCtltoWpay(svo.getWpayCstKey());

			if(userInfoRvo != null && StringUtil.isNotEmpty(userInfoRvo.getWpayCstKey())) {
				AlphaPaySchMemSVO alphaPaySchMemSVO = new AlphaPaySchMemSVO();
				alphaPaySchMemSVO.setUserId(userInfoRvo.getCstId());
				alphaPaySchMemSVO.setWpayUserKey(userInfoRvo.getWpayCstKey());
				alphaPaySchMemSVO.setCi(StringUtil.defaultString(userInfoRvo.getWpayCiNo(),""));
				RestResponse<AlphaPaySchMemRVO> restResponse = (RestResponse<AlphaPaySchMemRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/memunreg", alphaPaySchMemSVO, RestResponse.class, restUtil.getHeader()).getBody();
				rvo = objectMapper.convertValue(restResponse.getData(), AlphaPaySchMemRVO.class);

		    	if(rvo != null) {
		    		if(!CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(rvo.getResultCode())) {
		    			throw new RestException(HttpStatus.BAD_REQUEST, rvo.getResultMsg());
		    		} else {
		    			// 탈퇴 여부 저장
		    			svo.setCstId(userInfoRvo.getCstId());
		    			svo.setWtwYn(CodeConstants.YN_Y);
		    			mypageAlphaPayMapper.updateAlphaPayCtl(svo);
		    		}
		    	}
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 회원가입 정보가 없습니다. 회원가입 진행 부탁드립니다.");
			}
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

		return true;
	}

	@Override
	public boolean delPayInfo(AlphaPayCtlSVO svo) throws RestException {
		AlphaPayBaseRVO rvo = null;
		try {
			// 알파페이 결제관리 명세 조회
			AlphaPayCustomerInfoRVO userInfoRvo = mypageAlphaPayMapper.getAlphaPayCtl(svo.getCstId());

			if(userInfoRvo != null && StringUtil.isNotEmpty(userInfoRvo.getWpayCstKey())) {
				AlphaPayBaseSVO baseSvo = new AlphaPayBaseSVO();
				baseSvo.setWpayUserKey(userInfoRvo.getWpayCstKey());
				baseSvo.setWpayToken(svo.getWpayToken());
				baseSvo.setCi(StringUtil.defaultString(userInfoRvo.getWpayCiNo(),""));
				RestResponse<AlphaPayBaseRVO> restResponse = (RestResponse<AlphaPayBaseRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/delPayInfo", baseSvo, RestResponse.class, restUtil.getHeader()).getBody();
				rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayBaseRVO.class);

		    	if(rvo != null) {
		    		if(!CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(rvo.getResultCode())) {
		    			throw new RestException(HttpStatus.BAD_REQUEST, rvo.getResultMsg());
		    		}
		    	}
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 회원가입 정보가 없습니다. 회원가입 진행 부탁드립니다.");
			}
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

		return true;
	}

	@Override
	public AlphaPayPayReqApplRVO payReqAppl(AlphaPayPayReqApplSVO alphaPayPayReqApplSVO) throws RestException {
		AlphaPayPayReqApplRVO rvo = null;
		try {
		    RestResponse<AlphaPayPayReqApplRVO> restResponse = (RestResponse<AlphaPayPayReqApplRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/payReqAppl", alphaPayPayReqApplSVO, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayPayReqApplRVO.class);

	    	if(rvo != null) {
	    		if(CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(rvo.getResultCode())) {
	    			return rvo;
	    		} else {
	    			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, rvo.getResultMsg());
	    		}
	    	}
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

		return rvo;
	}

	@Override
	public boolean setReqPay(AlphaPayMajSVO alphaPayMajSVO) throws RestException {
		AlphaPayBaseRVO rvo = null;
		try {
			// 알파페이 결제관리 명세 조회
			AlphaPayCustomerInfoRVO userInfoRvo = mypageAlphaPayMapper.getAlphaPayCtl(alphaPayMajSVO.getCstId());
			alphaPayMajSVO.setWpayUserKey(userInfoRvo.getWpayCstKey());
			alphaPayMajSVO.setCi(StringUtil.defaultString(userInfoRvo.getWpayCiNo(),""));

			RestResponse<AlphaPayBaseRVO> restResponse = (RestResponse<AlphaPayBaseRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/order/alphaPay/setMajYn", alphaPayMajSVO, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), AlphaPayBaseRVO.class);

	    	if(rvo != null) {
	    		if(rvo != null) {
		    		if(!CodeConstants.INI_APPROVE_RESULT_CODE_SUCCESS.equals(rvo.getResultCode())) {
		    			throw new RestException(HttpStatus.BAD_REQUEST, rvo.getResultMsg());
		    		}
		    	}
	    	}
		} catch(Exception e) {
            LOG.debug(e.getMessage());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

		return true;
	}

	@Override
	public boolean updateAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException{
		AlphaPayCustomerInfoRVO userInfoRvo = mypageAlphaPayMapper.getAlphaPayCtl(svo.getCstId());
		if(userInfoRvo != null) {
			// 알파페이 결제관리 정보 수정
			if(mypageAlphaPayMapper.updateAlphaPayCtl(svo) < 1) {
				throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 결제관리 정보 수정에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
			}
		} else {
			throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 회원가입 정보가 없습니다. 회원가입 진행 부탁드립니다.");
		}
		return true;
	}

	@Override
	public boolean insertAlphaPayCtl(AlphaPayCtlSVO svo) throws RestException{
		AlphaPayCustomerInfoRVO userInfoRvo = mypageAlphaPayMapper.getAlphaPayCtl(svo.getCstId());
		if(userInfoRvo == null) {
			// 알파페이 결제관리 정보 등록
			if(mypageAlphaPayMapper.insertAlphaPayCtl(svo) < 1) {
				throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 결제관리 정보 저장에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
			}
		} else {
			// 회원 탈퇴 후 재가입인 경우
			if(userInfoRvo.getWtwYn() != null && CodeConstants.YN_Y.equals(userInfoRvo.getWtwYn())) {
				if(mypageAlphaPayMapper.updateAlphaPayCtl(svo) < 1) {
					throw new RestException(HttpStatus.BAD_REQUEST, "알파페이 결제관리 정보 수정에 실패하였습니다. 잠시 후 다시 시도해 주세요.");
				}
			} else {
				throw new RestException(HttpStatus.BAD_REQUEST, "이미 회원가입 정보가 있습니다. 다시 확인 부탁드립니다.");
			}
		}
		return true;
	}


	/* Brandpay */

	/* 알파페이 가입자 여부 확인 */
	@Override
	public AlphaPayCstCtlVO selectAlphaPayUserInfo(AlphaPayCstCtlVO svo) throws RestException {
		AlphaPayCstCtlVO rvo = alphaPayMapper.selectOneAlphaPayCstInfo(svo);

		if (rvo == null) {
			rvo = new AlphaPayCstCtlVO();

			rvo.setCstId(svo.getCstId());
			rvo.setWtwYn("Y");
			rvo.setClusAgrmYn("N");
		}

		return rvo;
	}
}