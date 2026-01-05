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

package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageClaimMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.OrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SnsAuthMainDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.TempOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AddressService;
import com.kth.nkshop.emtc.cstord.api.service.EcouponService;
import com.kth.nkshop.emtc.cstord.api.service.MypageService;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailModifySVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerUnReceivedReportSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLoginSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SocialLogoutSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerChangeNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRMDKSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerTelNoSVO;
import com.kth.nkshop.emtc.domain.cst.message.SMSSendSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliveryDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.OrderCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.changeDelivery.ChangeDeliveryInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponApplyNmSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponDownListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.OrderDetailResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponItem;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.SaveECouponLogSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerNameChangeSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderReturnSrdRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderReturnSrmRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostCityListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeProductSVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeRVO;
import com.kth.nkshop.emtc.domain.ord.deliveryFee.DeliveryFeeSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponStatusSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.ResendEcouponSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2018. 12. 27.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018. 12. 27.    pecman        최초작성
 *      </pre>
 */

@Service
public class MypageServiceImpl implements MypageService{
	
	private static final Logger LOG = LoggerFactory.getLogger(MypageServiceImpl.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MypageMapper mypageMapper;

    @Autowired
    MypageOrderMapper mypageOrderMapper;

    @Autowired
    CustomerMapper customerMapper;

    @Autowired
    private MypageClaimMapper mypageClaimMapper;

    @Autowired
	private OrderMapper orderMapper;

    @Autowired
    private CustomerServiceImpl customerService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private DeliveryFeeServiceImpl deliveryFeeService;

   @Value("${emtc.gateway.url}")
    // @Value("http://211.45.143.12:8180/emtcgw")
    private String gatewayUrl;

    @Autowired
    private RestUtil restUtil;
    
    @Autowired
    private PromotionServiceImpl promotionService;
    
    @Autowired
    private MessageServiceImpl messageService;
    
    @Autowired
    private EcouponService ecouponService;

    @Autowired
    private TempOrderMapper tempOrderMapper;

    @Autowired
    private GiftiShowMapper giftiShowMapper;

    @Autowired
    private SnsAuthMainDbMapper snsAuthMainDbMapper;

    /**
     * 적립포인트 및 소멸예정 합계 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MyPageService#getSummarySavePoint(com.kth.nkshop.emtc.domain.cst.myPage.savePoint.SavePointSVO)
     */
    @Override
    public SavePointSummaryRVO getSummarySavePoint(SavePointSummarySVO savePointSummarySVO) {
        return mypageMapper.getSummarySavePoint(savePointSummarySVO);
    }

    /**
     * 적립/사용내역 조회 및 소멸예정 적립금 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MyPageService#getSavePointList(com.kth.nkshop.emtc.domain.cst.myPage.savePoint.SavePointSVO)
     */
    @Override
    public PagingVO<SavePointRVO> getSavePointList(SavePointSVO savePointSVO) {

        //적립 탭 구분(100:적립/사용내역, 200:소멸예정 적립금)
        if ("100".equals(savePointSVO.getTabDiv())) {
            return getSavePoint(savePointSVO);
        } else {
            return getExtiExpePoint(savePointSVO);
        }
    }

    private PagingVO<SavePointRVO> getSavePoint(SavePointSVO savePointSVO) {
        PagingVO<SavePointRVO>  pagingVo    = new PagingVO<>(savePointSVO, mypageMapper.getSavePointListCnt(savePointSVO));
        pagingVo.setList(mypageMapper.getSavePointList(savePointSVO));
        return pagingVo;
    }

    private PagingVO<SavePointRVO> getExtiExpePoint(SavePointSVO savePointSVO) {
        PagingVO<SavePointRVO>  pagingVo    = new PagingVO<>(savePointSVO, mypageMapper.getExtiExpePointListCnt(savePointSVO));
        pagingVo.setList(mypageMapper.getExtiExpePointList(savePointSVO));
        return pagingVo;
    }



    /**
     * 이용권 정보 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MypageService#getVoucherInfo(com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO)
     */
    @Override
    public VoucherUseInfoRVO getVoucherInfo(VoucherUseInfoSVO voucherUseInfoSVO) {
        return mypageMapper.getVoucherInfo(voucherUseInfoSVO); //적립/사용내역 조회
    }

    /**
     * 이용권 사용
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws RestException
     * @see com.kth.nkshop.emtc.cst.api.service.MypageService#getVoucherInfo(com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseInfoSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean useVoucher(VoucherUseInfoRVO voucherUseInfoRVO) throws RestException {
        int     succCnt = 0;
        int     chkDuplCnt = 0;
        boolean useYn   = false;

        String tktTpCd = voucherUseInfoRVO.getTktTpCd(); //이용권구분코드(10:쿠폰, 20:적립금)

        switch (tktTpCd) {
            case "10":
                if("N".equals(voucherUseInfoRVO.getCpnInsertYn())) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "유효하지 않은 이용권 입니다.");
                }

                //이용권정보 쿠폰제공상세 테이블에 저장
                succCnt = mypageMapper.insertCouponDetail(voucherUseInfoRVO);

                chkDuplCnt = mypageMapper.updateVoucherDetail(voucherUseInfoRVO); //이용권발급고객상세 사용여부 업데이트
                if(chkDuplCnt < 1) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "이미 사용된 이용권 입니다.");
                }

                break;
            case "20":
                /*적립금증감사유코드에 이용권 코드 추가*/
                voucherUseInfoRVO.setPnIadRsnCd("70");

                if("20".equals(voucherUseInfoRVO.getPnUsePssDdTpCd())) {
                    int pnUseDdCunt = Integer.parseInt(voucherUseInfoRVO.getPnUseDdCunt()); // 적립금사용일수

                    Calendar cal = Calendar.getInstance();
                    cal.setTime(new Date());
                    cal.add(Calendar.DATE, pnUseDdCunt);

                    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                    String pnVldClDate = sdf.format(cal.getTime()).concat("235959");

                    voucherUseInfoRVO.setVldClDate(pnVldClDate);

                }else if("30".equals(voucherUseInfoRVO.getPnUsePssDdTpCd())) {
                    String pnVldClDate = voucherUseInfoRVO.getPnVldClDate(); // 적립금유효종료일자
                    voucherUseInfoRVO.setVldClDate(pnVldClDate);

                }else {
                    String intgEventClDtm = voucherUseInfoRVO.getIntgEventClDtm(); // 통합행사종료일시
                    voucherUseInfoRVO.setVldClDate(intgEventClDtm);
                }

                succCnt = mypageMapper.insertSavePointDetail(voucherUseInfoRVO); //이용권정보 고객적립금부여사용상세 테이블에 저장
                succCnt = mypageMapper.updateSavePointMaster(voucherUseInfoRVO); //이용권정보 고객적립금마스터 테이블에 저장

                chkDuplCnt = mypageMapper.updateVoucherDetail(voucherUseInfoRVO); //이용권발급고객상세 사용여부 업데이트
                if(chkDuplCnt < 1) {
                    throw new RestException(HttpStatus.BAD_REQUEST, "이미 사용된 이용권 입니다.");
                }

                break;
            default:
                break;
        }

        if(succCnt > 0) {
            useYn = true;
        }

        return useYn;
    }

    /**
     * 회원 이용권 사용목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MypageService#getVoucherUseList(com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO)
     */
    @Override
    public PagingVO<VoucherUseListRVO> getVoucherUseList(VoucherUseListSVO voucherUseListSVO) {

        PagingVO<VoucherUseListRVO> pagingVo = new PagingVO<>(voucherUseListSVO, mypageMapper.getVoucherUseListCnt(voucherUseListSVO));

        pagingVo.setList(mypageMapper.getVoucherUseList(voucherUseListSVO));
        return pagingVo;
    }

     /**
     * [메소드 설명] 고객명 변경
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws RestException
     * @see com.kth.nkshop.emtc.cst.api.service.MypageService#updateCustomerName()
     */
    @SuppressWarnings("unused")
    @Override
    public int updateCustomerName(CustomerNameChangeSVO cstNameChangeSVO) throws RestException {

        CustomerRVO customerRVO = customerService.searchCustomer(cstNameChangeSVO.getWebMmrId());

        // 사용자가 없는 경우 예외처리
        if (customerRVO == null) {
            throw new RestException(HttpStatus.NOT_FOUND, "회원정보가 존재하지 않습니다.");
        }

        // 기존 고객명과 변경된 고객명이 일치한 경우 예외처리
        if (((!CommonUtil.nvl(cstNameChangeSVO.getCustNm()).contentEquals(""))
                    && cstNameChangeSVO.getCustNm().contentEquals(customerRVO.getCustNm()))
            || ((!CommonUtil.nvl(cstNameChangeSVO.getCustEngNm()).contentEquals(""))
                    && cstNameChangeSVO.getCustEngNm().contentEquals(customerRVO.getCustEngNm()))) {
            throw new RestException(HttpStatus.BAD_REQUEST, "입력된 변경전/후 고객명이 동일합니다");
        }

        cstNameChangeSVO.setCustId(customerRVO.getCustId());
        cstNameChangeSVO.setMdfprId(cstNameChangeSVO.getWebMmrId());

        return mypageMapper.updateCustomerName(cstNameChangeSVO);
    }

     /**
     * [메소드 설명] 고객 정보 업데이트
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MypageService#updateCustomerInfo(com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean updateCustomerInfo(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException {

        /*
        기존 asis 기능
        - 회원 정보 변경 알림 메일 발송
        - 광고성 정보수신(SMS/EMAIL) 변경시 SMS로 안내
         */
    	
    	/* 이메일 수신동의 여부 및 sms 수신동의 여부 안내 메시지 전송을 위한 조회 */
    	CustomerRVO cstRvo = null;
    	if("1".equals(cstInfoUpdateSVO.getUpdateInfoType()) && (StringUtil.isNotEmpty(cstInfoUpdateSVO.getSmsYn()) || StringUtil.isNotEmpty(cstInfoUpdateSVO.getEmailYn()))) {
    		CustomerFindCstIdSVO svo = new CustomerFindCstIdSVO();
        	svo.setCstId(cstInfoUpdateSVO.getCstId());
        	cstRvo = customerMapper.searchCustomerByCstId(svo);
    	}

    	if("1".equals(cstInfoUpdateSVO.getUpdateInfoType())) {
	        // 회원 정보 변경
	        mypageMapper.updateCustomerInfo(cstInfoUpdateSVO);

	        mypageMapper.updateCustomerEtc(cstInfoUpdateSVO);

	        // 관심정보등록
	        updateCustomerInterest(cstInfoUpdateSVO);

	        // 정보동의 정보 변경
	        updateCustomerSpInfo(cstInfoUpdateSVO);
	        
    	} else {
    		mypageMapper.updateCustomerAddPhoneNo(cstInfoUpdateSVO);
    	}
    	
    	if(cstRvo != null) {
    		String etcSmsYn = StringUtil.defaultString(cstRvo.getSmsReceiveYn(), ""); 
    		String updtSmsYn = StringUtil.defaultString(cstInfoUpdateSVO.getSmsYn(), "");
    		String etcEmailYn = StringUtil.defaultString(cstRvo.getGdncEmailRcvYn(), "");
    		String updtEmailYn = StringUtil.defaultString(cstInfoUpdateSVO.getEmailYn(), "");
    		String etcNghtSmsYn = StringUtil.defaultString(cstRvo.getNghtSmsRcvYn(), "");
    		String updtNghtSmslYn = StringUtil.defaultString(cstInfoUpdateSVO.getNghtSmsRcvYn(), "");
    		String mobTelNo = StringUtil.isNotEmpty(cstInfoUpdateSVO.getCngMblTelno())?cstInfoUpdateSVO.getCngMblTelno():cstRvo.getCngMblIfyTelno()+""+cstRvo.getCngMblTelofTelNo()+""+cstRvo.getCngMblEchTelNo();
            String telRcvYn = StringUtil.defaultString(cstRvo.getTelRcvYn(), "");
            String updtTelRcvYn= StringUtil.defaultString(cstInfoUpdateSVO.getTelRcvYn(), "");
			
    		if(!"".equals(updtSmsYn) && !etcSmsYn.equals(updtSmsYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setData(cstInfoUpdateSVO);
    			smsSVO.setSmsKnd("update_rcvr_agrm");
    			if("Y".equals(updtSmsYn)) {
    				smsSVO.setMsgTmplSeq("78");
    			} else {
    				smsSVO.setMsgTmplSeq("79");
    			}
		        messageService.sendSms(smsSVO);
    		}
    		
    		if(!"".equals(updtEmailYn) && !etcEmailYn.equals(updtEmailYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setData(cstInfoUpdateSVO);
    			smsSVO.setSmsKnd("update_rcvr_agrm");
    			if("Y".equals(updtEmailYn)) {
    				smsSVO.setMsgTmplSeq("81");
    			} else {
    				smsSVO.setMsgTmplSeq("82");
    			}
		        messageService.sendSms(smsSVO);
    		}

            if(!"".equals(updtTelRcvYn) && !telRcvYn.equals(updtTelRcvYn)) {
                SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
                smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
                smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
                smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
                smsSVO.setCustName(cstRvo.getCustNm());
                smsSVO.setCustPhoneNum(mobTelNo);
                smsSVO.setData(cstInfoUpdateSVO);
                smsSVO.setSmsKnd("update_rcvr_agrm");
                if("Y".equals(updtTelRcvYn)) {
                    smsSVO.setMsgTmplSeq("1232");
                } else {
                    smsSVO.setMsgTmplSeq("1233");
                }
                messageService.sendSms(smsSVO);
            }
    		
    		if(!"".equals(updtNghtSmslYn) && !etcNghtSmsYn.equals(updtNghtSmslYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setData(cstInfoUpdateSVO);
    			smsSVO.setSmsKnd("update_nght_rcvr_agrm");
    			if("Y".equals(updtNghtSmslYn)) {
    				smsSVO.setMsgTmplSeq("817");
    			} else {
    				smsSVO.setMsgTmplSeq("818");
    			}
		        messageService.sendSms(smsSVO);
    		}
    	}

        // 배송지 정보 변경
        //updateCustomerDeliveryAddress(cstInfoUpdateSVO);
        // if ("Y".equals(cstInfoUpdateSVO.getAddrUpdateYn())){
        // }

        // 닉네임 정보 변경
        /*
        if("Y".equals(cstInfoUpdateSVO.getChgNcknmNm())) {
        	CustomerNickNameSVO customerNickNameSVO = new CustomerNickNameSVO();
        	customerNickNameSVO.setCstId(cstInfoUpdateSVO.getCstId());
        	if(StringUtils.isNotBlank(cstInfoUpdateSVO.getNcknmNm())) {
	        	customerNickNameSVO.setNcknmNm(cstInfoUpdateSVO.getNcknmNm());
	        	customerNickNameSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
	        	customerNickNameSVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());

	        	customerMapper.insertCustomerNickName(customerNickNameSVO);
        	} else {
        		customerMapper.deleteCustomerNickName(customerNickNameSVO);
        	}
        }
		*/
        return true;
    }

    /**
     * 배송지 정보 변경
     * @throws RestException
     */
    private void updateCustomerDeliveryAddress(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException {
        // TODO Auto-generated method stub

        // if (!"999998".contentEquals(cstInfoUpdateSVO.getInputZipNo()) &&
        //         !"999999".contentEquals(cstInfoUpdateSVO.getInputZipNo())) {
        //         }
        CustomerDeliveryAddressDetailModifySVO customerDeliveryAddressDetailModifySVO   = new CustomerDeliveryAddressDetailModifySVO();

        BeanUtils.copyProperties(cstInfoUpdateSVO, customerDeliveryAddressDetailModifySVO);

        addressService.modifyDeliveryAddresstDetail(customerDeliveryAddressDetailModifySVO);

    }

    // 관심분야 등록
    public void updateCustomerInterest(CustomerInfoUpdateSVO cstInfoUpdateSVO) {

        CustomerRMDKSVO     rmdkVO      = new CustomerRMDKSVO();
        String              custId       = cstInfoUpdateSVO.getCstId();

        rmdkVO.setCustId(custId);
        rmdkVO.setRmrk_tpcd("10");

        // 기존 관심 정보 삭제
        mypageMapper.deleteCustomerRmdk(rmdkVO);

        int seq = 0;
        String tmpSeq = "000";

        if (cstInfoUpdateSVO.getArrInterest() != null && cstInfoUpdateSVO.getArrInterest().length > 0) {
            // 새로운 기존 정보 등록

            for (String interest : cstInfoUpdateSVO.getArrInterest()) {

            	// String 배열 값 올려보내기 위한 쓰레기값 제외
            	if ("999".equals(interest)) {
            		continue;
            	}

                CustomerRMDKSVO     tempRmdkVO      = new CustomerRMDKSVO();

                // 시퀀스 만들기 (관심분야가 100개를 넘어갈 일이 없음) 2019.11.14
                if (++seq < 10) {
                	tmpSeq = "00" + Integer.toString(seq);
                } else if (seq < 100) {
                	tmpSeq = "0" + Integer.toString(seq);
                }
                tempRmdkVO.setTmpSeq(tmpSeq);
                tempRmdkVO.setCustId(custId);
                tempRmdkVO.setRmrk_tpcd("10");
                tempRmdkVO.setRmrk_cnn(interest);
                tempRmdkVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
                tempRmdkVO.setInstprId(cstInfoUpdateSVO.getInstprId());

                switch (interest) {
                    case "001": tempRmdkVO.setRmk("패션/의류/잡화"); break;
                    case "002": tempRmdkVO.setRmk("이미용/언더웨어"); break;
                    case "003": tempRmdkVO.setRmk("스포츠/레저"); break;
                    case "004": tempRmdkVO.setRmk("생활/건강"); break;
                    case "005": tempRmdkVO.setRmk("주방/식품"); break;
                    case "006": tempRmdkVO.setRmk("가구/침구"); break;
                    case "007": tempRmdkVO.setRmk("유아동/교구"); break;
                    case "008": tempRmdkVO.setRmk("디지털/렌탈"); break;
                    default: tempRmdkVO.setRmk("여행/기타"); break;
                }

                mypageMapper.insertCustomerRmdk(tempRmdkVO);
            }
        }
    }

    // 정보동의 정보 변경
    public void updateCustomerSpInfo(CustomerInfoUpdateSVO cstInfoUpdateSVO) {

        if ("Y".contentEquals(cstInfoUpdateSVO.getSmsYn()) ||
            (StringUtil.isNotEmpty(cstInfoUpdateSVO.getEmailYn()) && "Y".contentEquals(cstInfoUpdateSVO.getEmailYn()))) {

            CustomerRMDKSVO     rmdkVO      = new CustomerRMDKSVO();
            String              custId       = cstInfoUpdateSVO.getCstId();

            rmdkVO.setCustId(custId);
            rmdkVO.setRmrk_tpcd("50");

            // 시퀀스 만들기 2019.11.14
            int seq = mypageMapper.getCustomerRmdkSequence(rmdkVO);
            String tmpSeq = "00000";
            if (++seq < 10) {
            	tmpSeq = "0000" + Integer.toString(seq);
            } else if (seq < 100) {
            	tmpSeq = "000" + Integer.toString(seq);
            } else if (seq < 1000){
            	tmpSeq = "00" + Integer.toString(seq);
            } else if (seq < 10000) {
            	tmpSeq = "0" + Integer.toString(seq);
            } else {
            	tmpSeq = Integer.toString(seq);
            }
            rmdkVO.setTmpSeq(tmpSeq);
            rmdkVO.setRmrk_cnn("1");
            rmdkVO.setRmk("정보동의 정보 변경");
            rmdkVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
            rmdkVO.setInstprId(cstInfoUpdateSVO.getInstprId());

            mypageMapper.insertCustomerRmdk(rmdkVO);
        }
    }

    /**
     * 회원 쿠폰목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getCouponList(com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO)
     */
    @Override
    public List<CouponApplyNmRVO> getCouponApplyName(CouponApplyNmSVO couponApplyNmSVO) {

        /*
        List<CouponApplyNmRVO>  rvo     = null;

        switch (couponApplyNmSVO.getEventTrtCd()) {
            case "20":
                rvo = mypageMapper.getCouponApplyNameBySCLS(couponApplyNmSVO);
                break;
            case "30":
                rvo = mypageMapper.getCouponApplyNameByCTGR(couponApplyNmSVO);
                break;
            case "40":
                rvo = mypageMapper.getCouponApplyNameByBrand(couponApplyNmSVO);
                break;

            default:
                break;
        } */

        return mypageMapper.getCouponApplyName(couponApplyNmSVO);
    }

    /**
     * 회원 쿠폰목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getCouponList(com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO)
     */
    @Override
    public PagingVO<CouponListRVO> getCouponList(CouponListSVO couponListSVO) {
        PagingVO<CouponListRVO> pagingVo = new PagingVO<>(couponListSVO, mypageMapper.getCouponListDuplCnt(couponListSVO));
        List<CouponListRVO> cpnList = mypageMapper.getCouponList(couponListSVO);
        if(cpnList != null && cpnList.size() > 0) {
        	for(CouponListRVO cpn: cpnList) {
        		// 적용대상 노출 처리
        		if("Y".equals(cpn.getWhlOrdMdaYn())) {
        			if("Y".equals(cpn.getWhlAllChnlYn())) {
        				cpn.setMdaNm("모바일웹/<br>Android App/<br>iOS App/<br>PC");
        			} else {
        				cpn.setMdaNm("모바일웹/<br>PC");
        			}
        		} else {
        			if(cpn.getOrdMdaTpCd() != null) {
	        			String[] ordMdaStr = cpn.getOrdMdaTpCd().split(",");
	    				String mdaNm = "";
	        			for(String ordMda: ordMdaStr) {
	        				if(!"".equals(mdaNm)) {
	    						mdaNm = mdaNm+"/<br>";
	    					}
	        				if("62".equals(ordMda)) {
	    						if("Y".equals(cpn.getWhlAllChnlYn())) {
	    							mdaNm = mdaNm+"모바일웹/<br>Android App/<br>iOS App";
	    						} else {
	    							mdaNm = mdaNm+"모바일웹";
	    						}
	    					} else if("61".equals(ordMda)) {
	    						mdaNm = mdaNm+"PC";
	    					}
	    				}
	        			cpn.setMdaNm(mdaNm);
        			}
        		}
        	}
        }
        pagingVo.setList(cpnList);
        return pagingVo;
    }

    /**
     * 회원 쿠폰목록 개수 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getCouponListCnt(com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO)
     */
    @Override
    public String getCouponListCnt(CouponListSVO couponListSVO) {
    	int cpnCnt = mypageMapper.getCouponListCnt(couponListSVO);
        return Integer.toString(cpnCnt);
    }

    /**
     * 회원 다운로드 가능한  쿠폰목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getCouponList(com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO)
     */
    @Override
    public List<CouponListRVO> getDownloadCouponList(CouponDownListSVO svo) {
        return mypageMapper.getDownloadCouponList(svo); //적립/사용내역 조회
    }



    /**
     * E쿠폰현황 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @throws RestException
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getECouponStsList(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO)
     */
    @Override
    public List<ECouponStatusListRVO> getECouponStsList(ECouponStatusListSVO eCouponStatusListSVO) throws RestException {
        RestResponse<?> restResponse = new RestResponse<>();
        List<ECouponStatusListRVO> eCouponStatusListRVO = mypageMapper.getECouponStsList(eCouponStatusListSVO); //적립/사용내역 조회
        if(eCouponStatusListRVO != null && eCouponStatusListRVO.size() > 0) {
            for(int i = 0; i < eCouponStatusListRVO.size(); i++) {
                String ecpnStsCd = "";
                String ecpnStsTxt = "";

                EcouponStatusSVO ecouponStatusSVO = new EcouponStatusSVO();
                String ordId = eCouponStatusListRVO.get(i).getOrdId();
                String ordSeq = eCouponStatusListRVO.get(i).getOrdSeq();
                String ecpnDstSeq = eCouponStatusListRVO.get(i).getEcpnDstSeq();
                String trId = ordId + ordSeq + ecpnDstSeq; //trID 조합(주문번호 + 주문일련번호 + E쿠폰발송일련번호)
                ecouponStatusSVO.setTrId(trId);

                /* E쿠폰 상태값 조회 게이트웨이 API 호출 */
                String url = gatewayUrl + "/ecouponOrder/getEcouponStatus";
                restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(url, ecouponStatusSVO, RestResponse.class, restUtil.getHeader()).getBody();
                MhowsResult mhowsResult = new MhowsResult();
                mhowsResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
                String mdcode = mhowsResult.getMdcode();
                if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                    ecpnStsCd = mhowsResult.getStatusCode(); //상태코드
                    ecpnStsTxt = mhowsResult.getStatusText(); //상태코드
                }

                eCouponStatusListRVO.get(i).setEcpnStsCd(ecpnStsCd);
                eCouponStatusListRVO.get(i).setEcpnStsTxt(ecpnStsTxt);

                /* E쿠폰연동로그 저장 */
                SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
                saveECouponLogSVO.setOrdId(ordId);                                          //주문아이디
                saveECouponLogSVO.setOrdSeq(ordSeq);                                        //주문일련번호
                saveECouponLogSVO.setEcpnDstSeq(ecpnDstSeq);                                //E쿠폰발송일련번호
                saveECouponLogSVO.setCstId(eCouponStatusListSVO.getCstId());                //고객ID
                saveECouponLogSVO.setMblTelno(eCouponStatusListRVO.get(i).getMblTelno());   //휴대전화번호
                saveECouponLogSVO.setReqsTypeVal("coupon_status");                          //요청타입값
                saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode +"&tr_id=" + trId);  //연동파라미터내용
                saveECouponLogSVO.setHngRslCdVal(mhowsResult.getStatusCode());              //처리결과코드
                saveECouponLogSVO.setHngRslCnn(mhowsResult.getStatusText());                //처리결과내용
                mypageMapper.insertECouponSendHistory(saveECouponLogSVO);                   //E쿠폰연동로그 저장
            }
        }else{
            throw new RestException(HttpStatus.NOT_FOUND, "e쿠폰정보가 존재하지 않습니다.");
        }
        return eCouponStatusListRVO;
    }

    /**
    * E쿠폰 재전송
    *
    * [메소드 설명]
    * [params 설명]
    * [return 설명]
    * [throws 설명]
    * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#resendECoupon(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ResendECouponSVO)
    */
   @Override
   public ResendECouponRVO resendECoupon(ResendECouponSVO resendECouponSVO) throws RestException {
       ResendECouponRVO resendECouponRVO = new ResendECouponRVO();
       RestResponse<?> restResponse = new RestResponse<>();

       String ordId = resendECouponSVO.getOrdId();
       String ordSeq = resendECouponSVO.getOrdSeq();
       String ecpnDstSeq = resendECouponSVO.getEcpnDstSeq();
       String trId = resendECouponSVO.getTrId();
       String mdcode = "";

       ResendEcouponSVO reSVO = new ResendEcouponSVO();
       reSVO.setTrId(trId);

       /* E쿠폰 상태값 조회 게이트웨이 API 호출 */
       restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/ecouponOrder/getEcouponStatus", reSVO, RestResponse.class, restUtil.getHeader()).getBody();
       MhowsResult statusResult = new MhowsResult();
       statusResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
       mdcode = statusResult.getMdcode();

       /* E쿠폰연동로그 저장 */
       SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
       saveECouponLogSVO.setOrdId(ordId);                                          //주문아이디
       saveECouponLogSVO.setOrdSeq(ordSeq);                                        //주문일련번호
       saveECouponLogSVO.setEcpnDstSeq(ecpnDstSeq);                                //E쿠폰발송일련번호
       saveECouponLogSVO.setCstId(resendECouponSVO.getCstId());                    //고객ID
       saveECouponLogSVO.setMblTelno(resendECouponSVO.getMblTelno());              //휴대전화번호
       saveECouponLogSVO.setReqsTypeVal("coupon_status");                          //요청타입값
       saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode +"&tr_id=" + trId);  //연동파라미터내용
       saveECouponLogSVO.setHngRslCdVal(statusResult.getStatusCode());              //처리결과코드
       saveECouponLogSVO.setHngRslCnn(statusResult.getStatusText());                //처리결과내용
       if ("005".equals(resendECouponSVO.getMdaTpCd())) {
           CommonUtil.setMcSystemId(saveECouponLogSVO);
       }else {
           CommonUtil.setEcSystemId(saveECouponLogSVO);
       }
       mypageMapper.insertECouponSendHistory(saveECouponLogSVO);                   //E쿠폰연동로그 저장

       if("0".equals(statusResult.getStatusCode())){
           reSVO.setSmsFlag(resendECouponSVO.getSmsFlag()); //SMS발송여부
           reSVO.setOrdId(ordId);
           reSVO.setInstprId(saveECouponLogSVO.getInstprId());
           reSVO.setMdfprId(saveECouponLogSVO.getMdfprId());
           /* E쿠폰 재전송 게이트웨이 API 호출 */
           //restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/ecouponOrder/resendEcoupon", reSVO, RestResponse.class, restUtil.getHeader()).getBody();
           restResponse = ecouponService.resendEcoupon(reSVO);
           MhowsResult resendResult = new MhowsResult();
           resendResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
           mdcode = resendResult.getMdcode();

           if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
               resendECouponRVO.setTrId(resendResult.getTrId());
               resendECouponRVO.setCode(resendResult.getCode());
               resendECouponRVO.setReason(resendResult.getReason());
               if("0".equals(resendResult.getCode())) {
                   resendECouponRVO.setReceiveSts("수신완료");
                   // KSHOPSR-10606 E쿠폰 재발행 처리 방법 개선
                   /*if ("005".equals(resendECouponSVO.getMdaTpCd())) {
                       CommonUtil.setMcSystemId(resendECouponSVO);
                   }else {
                       CommonUtil.setEcSystemId(resendECouponSVO);
                   }
                   mypageMapper.insertECouponOrderDetail(resendECouponSVO);*/ //E쿠폰주문상세 저장
               }else{
                   resendECouponRVO.setReceiveSts("수신불가");
               }
           }else{
               resendECouponRVO.setReceiveSts("수신불가");
           }

           /* E쿠폰발송이력 저장 */
           saveECouponLogSVO.setReqsTypeVal("Resend");                                 //요청타입값
           saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode +"&tr_id=" + trId);  //연동파라미터내용
           saveECouponLogSVO.setHngRslCdVal(resendResult.getCode());                    //처리결과코드
           saveECouponLogSVO.setHngRslCnn(resendResult.getReason());                    //처리결과내용
           mypageMapper.insertECouponSendHistory(saveECouponLogSVO);                   //E쿠폰연동로그 저장
       }else{
           resendECouponRVO.setEcpnStsCd(statusResult.getStatusCode());
           resendECouponRVO.setEcpnStsTxt(statusResult.getStatusText());
       }

       return resendECouponRVO;
    }

    /**
     * 상세주문내역 e쿠폰 재전송
     *
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#orderDetailResendECoupon(com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.OrderDetailResendECouponSVO)
     */
    @Override
    public ResendECouponRVO orderDetailResendECoupon(OrderDetailResendECouponSVO resendECouponSVO) throws RestException {
        ResendECouponRVO resendECouponRVO = new ResendECouponRVO();

        int totalResendCouponCnt = 0;
        for (ResendECouponItem resendECouponItem : resendECouponSVO.getResendECouponList()) {
            String trId = resendECouponItem.getTrId();

            Map<String, Object> resendCouponCntMap = new HashMap<>();
            resendCouponCntMap.put("trId", trId);
            resendCouponCntMap.put("apiExeTpVal", "FO_CLAIM");

            totalResendCouponCnt += giftiShowMapper.getResendCouponCnt(resendCouponCntMap);
        }

        if(totalResendCouponCnt >= resendECouponSVO.getResendECouponList().size() * 2){
            resendECouponRVO.setCode("9998");
            return resendECouponRVO;
        }

        for (ResendECouponItem resendECouponItem : resendECouponSVO.getResendECouponList()) {
            RestResponse<?> restResponse = new RestResponse<>();
            RestResponse<?> resendResponse = new RestResponse<>();

            String ordId = resendECouponItem.getOrdId();
            String ordSeq = resendECouponItem.getOrdSeq();
            String ecpnDstSeq = resendECouponItem.getEcpnDstSeq();
            String trId = resendECouponItem.getTrId();
            String mdcode = "";

            Map<String, Object> resendCouponCntMap = new HashMap<>();
            resendCouponCntMap.put("trId", trId);
            resendCouponCntMap.put("apiExeTpVal", "FO_CLAIM");

            int resendCouponCnt = giftiShowMapper.getResendCouponCnt(resendCouponCntMap);

            if (resendCouponCnt >= 2) {
                continue;
//                resendECouponRVO.setCode("9999");
//                resendECouponRVO.setReceiveSts("수신불가");
//                break;
            }

            ResendEcouponSVO reSVO = new ResendEcouponSVO();
            reSVO.setTrId(trId);

            // 신규 기쇼상품 여부
            if (ordId != null) {
                Map<String,String> param = new HashMap<String,String>();
                param.put("ordId", ordId);
                int prdCnt = giftiShowMapper.selectGftsPrdCountByOrdId(param);
                if (prdCnt == 0) {
                    reSVO.setGftsMstPrdYn("N");
                }
                else {
                    reSVO.setGftsMstPrdYn("Y");
                }
            }
            else {
                reSVO.setGftsMstPrdYn("N");
            }

            /* E쿠폰 상태값 조회 게이트웨이 API 호출 */
            restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/ecouponOrder/getEcouponStatus", reSVO, RestResponse.class, restUtil.getHeader()).getBody();
            MhowsResult statusResult = new MhowsResult();
            statusResult = objectMapper.convertValue(restResponse.getData(), MhowsResult.class);
            mdcode = statusResult.getMdcode();

            LOG.info(">>>>>>>>>>>>>>>>>>orderDetailResendECoupon statusResult:{}", statusResult);

            /* E쿠폰연동로그 저장 */
            SaveECouponLogSVO saveECouponLogSVO = new SaveECouponLogSVO();
            saveECouponLogSVO.setOrdId(ordId);                                          //주문아이디
            saveECouponLogSVO.setOrdSeq(ordSeq);                                        //주문일련번호
            saveECouponLogSVO.setEcpnDstSeq(ecpnDstSeq);                                //E쿠폰발송일련번호
            saveECouponLogSVO.setCstId(resendECouponItem.getCstId());                    //고객ID
            saveECouponLogSVO.setMblTelno(resendECouponItem.getMblTelno());              //휴대전화번호
            saveECouponLogSVO.setReqsTypeVal("coupon_status");                          //요청타입값
            saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode +"&tr_id=" + trId);  //연동파라미터내용
            saveECouponLogSVO.setHngRslCdVal(statusResult.getStatusCode());              //처리결과코드
            saveECouponLogSVO.setHngRslCnn(statusResult.getStatusText());                //처리결과내용
            if ("005".equals(resendECouponSVO.getMdaTpCd())) {
                CommonUtil.setMcSystemId(saveECouponLogSVO);
            }else {
                CommonUtil.setEcSystemId(saveECouponLogSVO);
            }
            mypageMapper.insertECouponSendHistory(saveECouponLogSVO);                   //E쿠폰연동로그 저장

            if("0".equals(statusResult.getStatusCode())){
                reSVO.setSmsFlag(resendECouponSVO.getSmsFlag()); //SMS발송여부
                reSVO.setOrdId(ordId);
                reSVO.setInstprId(saveECouponLogSVO.getInstprId());
                reSVO.setMdfprId(saveECouponLogSVO.getMdfprId());
                reSVO.setApiExeTpVal("FO_CLAIM");
                /* E쿠폰 재전송 게이트웨이 API 호출 */
                //restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/ecouponOrder/resendEcoupon", reSVO, RestResponse.class, restUtil.getHeader()).getBody();
                resendResponse = ecouponService.resendEcoupon(reSVO);
                MhowsResult resendResult = new MhowsResult();
                resendResult = objectMapper.convertValue(resendResponse.getData(), MhowsResult.class);
//                mdcode = resendResult.getMdcode();

                LOG.info(">>>>>>>>>>>>>>>>>>orderDetailResendECoupon resendResponse:{}", resendResponse);
                LOG.info(">>>>>>>>>>>>>>>>>>orderDetailResendECoupon resendResult:{}", resendResult);

                if (HttpStatus.OK.toString().equals(resendResponse.getResultCode())) {
                    resendECouponRVO.setTrId(trId);
                    resendECouponRVO.setCode("0000");
                    resendECouponRVO.setReason(resendResult.getReason());
                    if("0".equals(resendResult.getCode())) {
                        resendECouponRVO.setReceiveSts("수신완료");
                        // KSHOPSR-10606 E쿠폰 재발행 처리 방법 개선
                       /*if ("005".equals(resendECouponSVO.getMdaTpCd())) {
                           CommonUtil.setMcSystemId(resendECouponSVO);
                       }else {
                           CommonUtil.setEcSystemId(resendECouponSVO);
                       }
                       mypageMapper.insertECouponOrderDetail(resendECouponSVO);*/ //E쿠폰주문상세 저장
                    }else{
                        resendECouponRVO.setCode("9999");
                        resendECouponRVO.setReceiveSts("수신불가");
                        break;
                    }
                }else{
                    resendECouponRVO.setCode("9999");
                    resendECouponRVO.setReceiveSts("수신불가");
                    break;
                }

                /* E쿠폰발송이력 저장 */
                saveECouponLogSVO.setReqsTypeVal("Resend");                                 //요청타입값
                saveECouponLogSVO.setLinkParamtrCnn("MDCODE=" + mdcode +"&tr_id=" + trId);  //연동파라미터내용
                saveECouponLogSVO.setHngRslCdVal(resendResult.getCode());                    //처리결과코드
                saveECouponLogSVO.setHngRslCnn(resendResult.getReason());                    //처리결과내용
                mypageMapper.insertECouponSendHistory(saveECouponLogSVO);                   //E쿠폰연동로그 저장
            }else{
                resendECouponRVO.setCode("9999");
                resendECouponRVO.setEcpnStsCd(statusResult.getStatusCode());
                resendECouponRVO.setEcpnStsTxt(statusResult.getStatusText());
                break;
            }
        }

        return resendECouponRVO;
    }

    /**
     * 안심택배함 팝업 시/도 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getSafePostCityList()
     */
    @Override
    public List<SafePostCityListRVO> getSafePostCityList() {
        return mypageMapper.getSafePostCityList();
    }

    /**
     * 안심택배함 팝업 시/군/구 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getSafePostSiGuGunList(com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostSiGuGunListSVO)
     */
    @Override
    public List<SafePostSiGuGunListRVO> getSafePostSiGuGunList(SafePostSiGuGunListSVO safePostSiGuGunListSVO) {
        return mypageMapper.getSafePostSiGuGunList(safePostSiGuGunListSVO);
    }

    /**
     * 안심택배함 팝업 목록 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#getSafePostList(com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO)
     */
    @Override
    public PagingVO<SafePostListRVO> getSafePostList(SafePostListSVO safePostListSVO) {
        PagingVO<SafePostListRVO> pagingVo = new PagingVO<>(safePostListSVO, mypageMapper.getSafePostListCnt(safePostListSVO));
        pagingVo.setList(mypageMapper.getSafePostList(safePostListSVO));
        return pagingVo;
    }

    /**
     * 주문배송정보 변경
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#changeOrderDeliveryInfo(com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO)
     */
//    @Override
//    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
//    public Map<String, Object> changeOrderDeliveryInfo(ChangeDeliverySVO changeDeliverySVO) {
//        Map<String, Object> restResponse = new HashMap<String, Object>();
//        String claimDiv = changeDeliverySVO.getClaimDiv(); //클래임구분(10:일반, 30:반품, 40:교환, 90:취소)
//        String tabDiv = changeDeliverySVO.getTabDiv();
//        String bscAddrYn = changeDeliverySVO.getBscAddrYn();
//        String oldCstDlvAddrId = "";
//        String cstDlvAddrId = changeDeliverySVO.getCstDlvAddrId(); //변경 전 고객배송아이디
//        String newCstDlvAddrId = changeDeliverySVO.getNewCstDlvAddrId(); //변경 고객배송아이디
//        String addrChcClsfCd = changeDeliverySVO.getAddrChcClsfCd(); //변경할 주소선택유형코드(1:직접입력, 2:도로명, 3:지번)
//
//        ChangeDeliveryRVO changeDeliveryRVO = mypageMapper.getZipNoSeq(cstDlvAddrId); //배송비 계산을 위한 변경 전 우편번호, 우편번호 일련번호 조회
//
//        List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();
//        List<MypageOrderProductRVO> prdRvos;
//        if("10".equals(claimDiv)){
//            MypageOrderDetailSVO odSvo = new MypageOrderDetailSVO();
//            odSvo.setOrdId(changeDeliverySVO.getOrdId());
//            prdRvos = mypageOrderMapper.selectOrderProduct(odSvo);
//        }else if("30".equals(claimDiv)){
//            prdRvos = mypageClaimMapper.getPrdtInfo(changeDeliverySVO); //반품 상품 리스트
//        }else if("40".equals(claimDiv)){
//            prdRvos = mypageClaimMapper.getPrdtInfo(changeDeliverySVO); //교환 상품 리스트
//        }else {
//            prdRvos = mypageClaimMapper.getPrdtInfo(changeDeliverySVO); //취소 상품 리스트
//        }
//
//        List<DeliveryFeeRVO> deliveryFeeRVOS;
//
//        /* 배송지 변경 전 배송비 조회 */
//        DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
//        deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(cstDlvAddrId));
////        deliveryFeeSVO.setZipNo(changeDeliveryRVO.getZipNo());
////        deliveryFeeSVO.setZipNoSeq(changeDeliveryRVO.getZipNoSeq());
//        for (MypageOrderProductRVO prd : prdRvos) {
//            if("10".equals(claimDiv)){
//                if (cstDlvAddrId.equals(prd.getCstDlvAddrId())) {
//                    DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
//                    deliveryFeeProductSVO.setPrdId(prd.getPrdId());
//                    deliveryFeeProductSVO.setUntSeq(prd.getUntSeq());
//                    deliveryFeeProductSVO.setOrdQty(prd.getRmQty());
//                    deliveryFeeProductSVO.setOrdAmt(prd.getTotalRmAmt());
//                    deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
//                }
//            }else{
//                DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
//                deliveryFeeProductSVO.setPrdId(prd.getPrdId());
//                deliveryFeeProductSVO.setUntSeq(prd.getUntSeq());
//                deliveryFeeProductSVO.setOrdQty(prd.getRmQty());
//                deliveryFeeProductSVO.setOrdAmt(prd.getTotalRmAmt());
//                deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
//            }
//        }
//        deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
//        BigDecimal bfTotalDlvf = BigDecimal.valueOf(0); //이전 전체 배송비
//        deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
//        for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
//            if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()){
//                bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
//            }
//            if (deliveryFeeRVO.getRowspan() <= 1){
//                bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
//            }
//        }
//
//        /* 배송지 변경 후 배송비 조회 */
//        deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
//        if("1".equals(addrChcClsfCd)){
//            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(newCstDlvAddrId));
////            deliveryFeeSVO.setZipNo(changeDeliverySVO.getInputZipNo());
////            deliveryFeeSVO.setZipNoSeq(changeDeliverySVO.getInputZipNoSeq());
//        }else if("2".equals(addrChcClsfCd)){
//            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(newCstDlvAddrId));
////            deliveryFeeSVO.setZipNo(changeDeliverySVO.getRnmZipNo());
////            deliveryFeeSVO.setZipNoSeq(changeDeliverySVO.getRnmZipNoSeq());
//        }else{
//            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(newCstDlvAddrId));
////            deliveryFeeSVO.setZipNo(changeDeliverySVO.getLnmZipNo());
////            deliveryFeeSVO.setZipNoSeq(changeDeliverySVO.getLnmZipNoSeq());
//        }
//
//        deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
//        BigDecimal afTotalDlvf = BigDecimal.valueOf(0); //변경할 전체 배송비
//        deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
//        for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
//            if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() ==deliveryFeeRVO.getRowspan()){
//                afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
//            }
//            if (deliveryFeeRVO.getRowspan() <= 1){
//                afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
//            }
//        }
//        if(bfTotalDlvf.compareTo(afTotalDlvf) != 0){ //이전 배송비와 변경할 배송비 비교
//            restResponse.put("resultCode", HttpStatus.OK.toString());
//            restResponse.put("resultMessage", "배송비가 변경되어 당사 고객센터(1899-2211)로 문의바랍니다");
//        }else{
//            if(!"my".equals(tabDiv)){
//                if("Y".equals(bscAddrYn)) {
//                    oldCstDlvAddrId = mypageMapper.getBscCstDlvAddrId(changeDeliverySVO); //기본주소 고객배송아이디 조회
//                    changeDeliverySVO.setBfrDlvAddrSeq(oldCstDlvAddrId);
//                    mypageMapper.deleteBscAddr(changeDeliverySVO); //기존 기본고객주소 삭제
//                }
//                if(mypageMapper.insertDeliveryAddresstDetail(changeDeliverySVO) > 0) { //배송정보 등록
//                    changeDeliverySVO.setNewCstDlvAddrId(changeDeliverySVO.getCstId() + "" + changeDeliverySVO.getDlvAddrSeq()); //변경할 고객배송아이디
//                }
//            }
//            if(mypageMapper.changeOrderDeliveryInfo(changeDeliverySVO) > 0) { //주문상세에 배송지아이디 변경
//                restResponse.put("resultCode", HttpStatus.OK.toString());
//                restResponse.put("resultMessage", "배송지가 변경되었습니다");
//            }
//        }
//
//        return restResponse;
//    }

    /**
     * 주문배송정보 변경
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cstord.api.service.MypageService#changeOrderDeliveryInfo(com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO)
     */
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public Map<String, Object> changeOrderDeliveryInfo(ChangeDeliverySVO svo) {
        Map<String, Object> restResponse = new HashMap<String, Object>();

        String claimDiv = svo.getClaimDiv();

        List<ChangeDeliveryDetailSVO> cstDlvAddrList = svo.getCstDlvAddrList();

        for (ChangeDeliveryDetailSVO cstDlvAddr : cstDlvAddrList) {
            List<DeliveryFeeProductSVO> deliveryFeeProductSVOS = new ArrayList<>();
            List<MypageOrderProductRVO> prdRvos;

            // 시스템ID set
     		if ("005".equals(svo.getMdaTpCd())) {
     			CommonUtil.setMcSystemId(cstDlvAddr);
     		} else {
     			CommonUtil.setEcSystemId(cstDlvAddr);
     		}

            cstDlvAddr.setClaimDiv(claimDiv);
            cstDlvAddr.setCstId(svo.getCstId());
            cstDlvAddr.setOrdId(svo.getOrdId());
            cstDlvAddr.setOrdSeq(svo.getOrdSeq());
            cstDlvAddr.setSchPageName(svo.getSchPageName());
            cstDlvAddr.setOrdClsfCd(svo.getOrdClsfCd());
            cstDlvAddr.setOrgOrdSeq(svo.getOrgOrdSeq());

            if("10".equals(claimDiv)){
                MypageOrderDetailSVO odSvo = new MypageOrderDetailSVO();
                odSvo.setOrdId(svo.getOrdId());
                prdRvos = mypageOrderMapper.selectOrderProduct(odSvo);
                // 2021-02-08 주문 상태인 경우 주문번호로 주문의 진행 단계 조회하여 업체지시까지만 배송지 변경 허용하고 출하지시 이후 단계부터는 배송지 변경 차단하고 alert 메시지 노출 처리 by Andrew Kim
                String ordStsCd = "";
                ordStsCd = mypageOrderMapper.selectOrdStsCd(svo.getOrdId());
                
                // 2021-02-08 주문의 진행 상태가 업체지시인 경우 까지만 배송지 변경 허용. 출하지시(40) 이후부터는 배송지 변경 불가 by Andrew Kim
                if(Integer.parseInt(ordStsCd) > 30) {
                	restResponse.put("resultCode", HttpStatus.OK.toString());
                    restResponse.put("resultMessage", "주문 상태로 인해 배송지를 변경할 수 없습니다. 당사 고객센터(1899-2211)로 문의바랍니다.");
                    
                    return restResponse;
                }
            }else if("30".equals(claimDiv)){
                prdRvos = mypageClaimMapper.getPrdtInfo(svo); //반품 상품 리스트
            }else if("40".equals(claimDiv)){
                prdRvos = mypageClaimMapper.getPrdtInfo(svo); //교환 상품 리스트
            }else {
                prdRvos = mypageClaimMapper.getPrdtInfo(svo); //취소 상품 리스트
            }
            
            List<DeliveryFeeRVO> deliveryFeeRVOS = new ArrayList<>();
            LOG.info(">>>>>>>>>>>>>>>>>>고객ID:{}", cstDlvAddr.getCstDlvAddrId());
            /* 배송지 변경 전 배송비 조회 */
            DeliveryFeeSVO deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
            deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(cstDlvAddr.getCstDlvAddrId()));
            for (MypageOrderProductRVO prd : prdRvos) {
            	LOG.info(">>>>>>>>>>>>>>>>>>prd:{}", prd.getCstDlvAddrId());
                if("10".equals(claimDiv)){
                    if (cstDlvAddr.getCstDlvAddrId().equals(prd.getCstDlvAddrId())) {
                        DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                        deliveryFeeProductSVO.setPrdId(prd.getPrdId());
                        deliveryFeeProductSVO.setUntSeq(prd.getUntSeq());
                        deliveryFeeProductSVO.setOrdQty(prd.getRmQty());
                        deliveryFeeProductSVO.setOrdAmt(prd.getTotalRmAmt());
                        deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
                    }
                }else{
                    DeliveryFeeProductSVO deliveryFeeProductSVO = new DeliveryFeeProductSVO();
                    deliveryFeeProductSVO.setPrdId(prd.getPrdId());
                    deliveryFeeProductSVO.setUntSeq(prd.getUntSeq());
                    deliveryFeeProductSVO.setOrdQty(prd.getRmQty());
                    deliveryFeeProductSVO.setOrdAmt(prd.getTotalRmAmt());
                    deliveryFeeProductSVOS.add(deliveryFeeProductSVO);
                }
            }
            
            deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
            BigDecimal bfTotalDlvf = BigDecimal.ZERO; //이전 전체 배송비
            
            LOG.info(">>>>>>>>>>>배송지 조회 set : {}", deliveryFeeSVO.toString());
            
            deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
            LOG.info(">>>>>>>>>>>배송지 조회 set : {}", deliveryFeeRVOS.toString());
            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() == deliveryFeeRVO.getRowspan()){
                    bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                }
                if (deliveryFeeRVO.getRowspan() <= 1){
                    bfTotalDlvf = bfTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                }
            }

            /* 배송지 변경 후 배송비 조회 */
            deliveryFeeSVO = new DeliveryFeeSVO(); //배송 주소 세팅
            if (!StringUtils.isEmpty(cstDlvAddr.getNewCstDlvAddrId())) {
            	deliveryFeeSVO.setCstDlvAddrId(StringUtils.defaultString(cstDlvAddr.getNewCstDlvAddrId()));
            }else {
            	deliveryFeeSVO.setZipNo(cstDlvAddr.getLnmZipNo());
            }
            deliveryFeeSVO.setProductSVOList(deliveryFeeProductSVOS);
            BigDecimal afTotalDlvf = BigDecimal.ZERO; //변경할 전체 배송비
            deliveryFeeRVOS = deliveryFeeService.findDeliveryFeeList(deliveryFeeSVO); //배송비 조회
            for (DeliveryFeeRVO deliveryFeeRVO : deliveryFeeRVOS) {
                if (deliveryFeeRVO.getRowspan() > 1 && deliveryFeeRVO.getRowRn() ==deliveryFeeRVO.getRowspan()){
                    afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                }
                if (deliveryFeeRVO.getRowspan() <= 1){
                    afTotalDlvf = afTotalDlvf.add(deliveryFeeRVO.getSubSumDlvf());
                }
            }
            if(bfTotalDlvf.compareTo(afTotalDlvf) != 0){ //이전 배송비와 변경할 배송비 비교
                restResponse.put("resultCode", HttpStatus.NOT_MODIFIED.toString());
                restResponse.put("resultMessage", "배송비가 변경되어 당사 고객센터(1899-2211)로 문의바랍니다");
            }else{
                if(StringUtils.isEmpty(cstDlvAddr.getNewCstDlvAddrId())){
                    if("Y".equals(cstDlvAddr.getBscAddrYn())) {
                        cstDlvAddr.setBscCstDlvAddrId(mypageMapper.getBscCstDlvAddrId(cstDlvAddr));	//기본주소 고객배송아이디 조회
                        mypageMapper.deleteBscAddr(cstDlvAddr); //기존 기본고객주소 삭제
                    }
                    if(mypageMapper.insertCstDlvAddrInfo(cstDlvAddr) > 0) { //배송정보 등록
                    	cstDlvAddr.setNewCstDlvAddrId(cstDlvAddr.getCstId() + "" + cstDlvAddr.getDlvAddrSeq()); //변경할 고객배송아이디
                    }
                }

                // KSHOPSR-4553 배송메시지 중 '(최근)' 문자열 제거
                if(cstDlvAddr.getDlvMsgCnn() != null && cstDlvAddr.getDlvMsgCnn().startsWith("(최근) ")) {
                    cstDlvAddr.setDlvMsgCnn(cstDlvAddr.getDlvMsgCnn().substring(5));
                }

                if(mypageMapper.changeOrderDeliveryInfo(cstDlvAddr) > 0) { //주문상세에 배송지아이디 변경
                	mypageOrderMapper.updateCstDlvAddrInfo(cstDlvAddr); //배송비상세에 배송지아이디 변경

                    restResponse.put("resultCode", HttpStatus.OK.toString());
                    restResponse.put("resultMessage", "배송지가 변경되었습니다");
                }
            }
        }

        return restResponse;
    }

	@Override
	public ChangeDeliveryInfoRVO getChangeDeliveryInfo() {
		ChangeDeliveryInfoRVO rvo = new ChangeDeliveryInfoRVO();

		rvo.setAreaCode(orderMapper.selectCommCode("AREA_CODE"));//일반전화번호 국번
		rvo.setMobilePrefix(orderMapper.selectCommCode("MOBILE_PREFIX"));//핸드폰 전화번호 국번
		rvo.setDlvMsgCd(orderMapper.selectCommCode("DLV_MSG_TP_CD"));//배송메시지 선택

		return rvo;
	}

	@Override
	public CustomerNickNameRVO getCustomerNickName(CustomerNickNameSVO svo) {
		return mypageMapper.getCustomerNickName(svo);
	}

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public boolean updateCustomerMblTelno(@Valid CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException {
        if("ModifyCustInfo".equals(cstInfoUpdateSVO.getViewNm())){
//            if(crtfCnt == 0) {
//                CustomerSVO customerSVO = new CustomerSVO();
//                customerSVO.setCstId(cstInfoUpdateSVO.getCstId());
//                customerSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
//                customerSVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
//                customerSVO.setIpinCiNo(SessionUtil.getApCi());
//
////             고객인증상세 IPIN_CI번호 다르면 간편 로그인 연결 삭제 START
//                SocialLoginSVO ciSvo = new SocialLoginSVO();
//                ciSvo.setSessionApCi(SessionUtil.getApCi());
//                ciSvo.setCstId(cstInfoUpdateSVO.getCstId()); // 또는 SessionUtil.getCstId();
//                if (snsAuthMainDbMapper.getCrtfCnt(ciSvo) == 0) {
//                    SessionUtil.setKtmYn("N"); // CI가 다르면 KT멤버스회원여부 N 처리
//
//                    SocialLogoutSVO socialLogoutSVO = new SocialLogoutSVO();
//                    socialLogoutSVO.setCstId(cstInfoUpdateSVO.getCstId());// 또는 SessionUtil.getCstId();
//                    socialLogoutSVO.setDelType("ALL");
//
//                    CustomerSnsLinkSVO customerSnsLinkSVO = new CustomerSnsLinkSVO();
//                    customerSnsLinkSVO.setCstId(cstInfoUpdateSVO.getCstId());
//                    List<CustomerSnsLinkRVO> customerSnsLinkList = snsAuthMainDbMapper.getListCustomerSnsLink(customerSnsLinkSVO);
//
//                    // 앱카드로 최초가입했는지 여부 판단
//                    boolean appCrdExists = customerSnsLinkList.stream().anyMatch(link -> "Y".equals(link.getSnsMmrJnYn()) && "05".equals(link.getSnsTpCd()));
//
//                    snsAuthMainDbMapper.deleteCustomerSnsLink(socialLogoutSVO);
//
//                    // 앱카드로 최초가입 안 했을 경우만 삭제
//                    if (!appCrdExists) {
//                        snsAuthMainDbMapper.clsCstAppCrdLnk(socialLogoutSVO); // 앱카드 계정 연결 해지
//                    }
//                }
//                // 고객인증상세 IPIN_CI번호 다르면 간편 로그인 연결 삭제 END
//
//                // 고객 CI 등록
//                customerMapper.updateIpinCiNo(customerSVO);
//            }

            //회원정보 수정에서 핸드폰 번호 변경시 기본배송지 주소 핸드폰 번호 업데이트
            // 미통합 회원
            if(!"Y".equals(SessionUtil.getUmmryn())){
                CustomerDeliveryAddressDetailRVO defaultBasicAddr = new CustomerDeliveryAddressDetailRVO();

                CustomerDeliveryAddressSVO basicSVO = new CustomerDeliveryAddressSVO();
                basicSVO.setCstId(cstInfoUpdateSVO.getCstId());
                basicSVO.setGabegeYn("Y");
                defaultBasicAddr = addressService.findBasicDeliveryAddressDetail(basicSVO);

                cstInfoUpdateSVO.setCstDlvAddrId(defaultBasicAddr.getCstDlvAddrId());
                mypageMapper.updateDlvAddrBscAddrDel(cstInfoUpdateSVO);

                CustomerDeliveryAddressDetailAddSVO customerDeliveryAddressDetailAddSVO = new CustomerDeliveryAddressDetailAddSVO();
                customerDeliveryAddressDetailAddSVO.setCngMblTelno(cstInfoUpdateSVO.getCngMblTelno());
                customerDeliveryAddressDetailAddSVO.setCngMblIfyTelno(cstInfoUpdateSVO.getCngMblIfyTelno());
                customerDeliveryAddressDetailAddSVO.setCngMblTelofTelNo(cstInfoUpdateSVO.getCngMblTelofTelNo());
                customerDeliveryAddressDetailAddSVO.setCngMblEchTelNo(cstInfoUpdateSVO.getCngMblEchTelNo());
                customerDeliveryAddressDetailAddSVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
                customerDeliveryAddressDetailAddSVO.setInstprId(cstInfoUpdateSVO.getMdfprId());
                customerDeliveryAddressDetailAddSVO.setCstId(cstInfoUpdateSVO.getCstId());
                customerDeliveryAddressDetailAddSVO.setBfrDlvAddrId(defaultBasicAddr.getCstDlvAddrId());

                mypageMapper.selectInsertDeliveryAddresstDetail(customerDeliveryAddressDetailAddSVO);

                if(!StringUtils.isEmpty(SessionUtil.getCrtftelno())){
                    mypageMapper.updateCrtfTelno(cstInfoUpdateSVO);
                }
            }else{ // 통합회원
                CustomerChangeNameSVO customerChnageNameSVO = new CustomerChangeNameSVO();
                customerChnageNameSVO.setCstName(cstInfoUpdateSVO.getCstName());
                customerChnageNameSVO.setCstEngName(cstInfoUpdateSVO.getCstEngName());
                customerChnageNameSVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
                customerChnageNameSVO.setCstId(cstInfoUpdateSVO.getCstId());
                customerChnageNameSVO.setGender(cstInfoUpdateSVO.getGender());
                customerChnageNameSVO.setBirthDay(cstInfoUpdateSVO.getBirthDay());
                customerMapper.updateCstName(cstInfoUpdateSVO); // 이름, 생년월일, 성별 수정

                mypageMapper.updateCrtfTelno(cstInfoUpdateSVO);
            }

            mypageMapper.updateCustomerMblTelno(cstInfoUpdateSVO);
        } else {
            if(!StringUtils.isEmpty(cstInfoUpdateSVO.getCstDlvAddrId())) {
                mypageMapper.updateDeliveryAddressDetailMblTelno(cstInfoUpdateSVO);

                /** 기본배송지 수정시 전화번호 이력테이블 갱신*/

                CustomerTelNoSVO custTelSVO =  new CustomerTelNoSVO();
                custTelSVO.setCustId(cstInfoUpdateSVO.getCstId());
                customerMapper.deleteCustomerTelno(custTelSVO);

                custTelSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
                custTelSVO.setMdfprId(cstInfoUpdateSVO.getMdfprId());
                custTelSVO.setPhoneNo(cstInfoUpdateSVO.getCngMblTelno());

                customerMapper.insertJoinCustomerTelno(custTelSVO);


            }
            mypageMapper.updateCustomerMblTelno(cstInfoUpdateSVO);
        }

        return true;
    }

//    @Override
//    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    @Override
	public boolean updateSmsReceive(CustomerInfoUpdateSVO cstInfoUpdateSVO) throws RestException {
    	/* 이메일 수신동의 여부 및 sms 수신동의 여부 안내 메시지 전송을 위한 조회 */
    	CustomerFindCstIdSVO svo = new CustomerFindCstIdSVO();
    	svo.setCstId(cstInfoUpdateSVO.getCstId());
    	CustomerRVO cstRvo = customerMapper.searchCustomerByCstId(svo);
    	
        mypageMapper.updateCustomerEtc(cstInfoUpdateSVO);

        // 정보동의 정보 변경
        updateCustomerSpInfo(cstInfoUpdateSVO);
        
        if(cstRvo != null) {
    		String etcSmsYn = StringUtil.defaultString(cstRvo.getSmsReceiveYn(), ""); 
    		String updtSmsYn = StringUtil.defaultString(cstInfoUpdateSVO.getSmsYn(), "");
    		String etcEmailYn = StringUtil.defaultString(cstRvo.getGdncEmailRcvYn(), "");
    		String updtEmailYn = StringUtil.defaultString(cstInfoUpdateSVO.getEmailYn(), "");
    		String mobTelNo = StringUtil.isNotEmpty(cstInfoUpdateSVO.getCngMblTelno())?cstInfoUpdateSVO.getCngMblTelno():cstRvo.getCngMblIfyTelno()+""+cstRvo.getCngMblTelofTelNo()+""+cstRvo.getCngMblEchTelNo();
			
    		if(!"".equals(updtSmsYn) && !etcSmsYn.equals(updtSmsYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setSmsKnd("update_rcvr_agrm");
    			if("Y".equals(updtSmsYn)) {
    				smsSVO.setMsgTmplSeq("78");
    			} else {
    				smsSVO.setMsgTmplSeq("79");
    			}
		        messageService.sendSms(smsSVO);
    		}
    	}
        
		return true;
	}

	@Override
    public OrderCountRVO getOrderCount(OrderCountSVO orderCountSVO) throws RestException {

        OrderCountRVO orderCountRVO = new OrderCountRVO();
        Map<String, Object> paramMap = new HashMap<String, Object>();
        String message = "";
        int resultCnt = 0;
        String nkat = "";
        String nkrt = "";

        if(null != orderCountSVO) {

            if(StringUtil.isNotEmpty(orderCountSVO.getNkat())) { nkat = String.valueOf(orderCountSVO.getNkat()); }
            if(StringUtil.isNotEmpty(orderCountSVO.getNkrt())) { nkrt = String.valueOf(orderCountSVO.getNkrt()); }

            if(StringUtil.isNotEmpty(nkat) && StringUtil.isNotEmpty(nkrt)) {

                if(StringUtil.isNotEmpty(String.valueOf(orderCountSVO.getCstId()))) {

                    if(StringUtil.isNotEmpty(String.valueOf(orderCountSVO.getCheckDate()))) {

                        paramMap.put("cstId", String.valueOf(orderCountSVO.getCstId()));
                        paramMap.put("checkDate", String.valueOf(orderCountSVO.getCheckDate()));

                        try {
                            resultCnt = mypageMapper.getOrderCount(paramMap);

                            if (0 < resultCnt) {
                                orderCountRVO.setResultCode("200");
                                orderCountRVO.setResultMessage("success");
                                orderCountRVO.setOrderCnt(resultCnt);
                            } else {
                                orderCountRVO.setResultCode("200");
                                orderCountRVO.setResultMessage("success");
                                orderCountRVO.setOrderCnt(0);
                            }

                        } catch (Exception e) {
                            orderCountRVO.setResultCode("400");
                            orderCountRVO.setResultMessage("고객 결제 건수 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                            orderCountRVO.setOrderCnt(0);
                            LOG.error("===== error : 고객 결제 건수 조회 과정에서 오류가 발생되었습니다." + e.toString());
                        }

                    } else {
                        // 조회 일자가 없을 경우 에러
                        orderCountRVO.setResultCode("400");
                        message = "조회 일자가 없습니다.";
                        orderCountRVO.setResultMessage("Bad Request - " + message);
                        orderCountRVO.setOrderCnt(0);
                    }
                } else {
                    // 고객 아이디가 없을 경우 에러
                    orderCountRVO.setResultCode("400");
                    message = "고객 아이디가 없습니다.";
                    orderCountRVO.setResultMessage("Bad Request - " + message);
                    orderCountRVO.setOrderCnt(0);
                }
            } else {
                orderCountRVO.setResultCode("400");

                if(StringUtil.isEmpty(nkat)) {
                    message = "nkat 값이 없습니다.";
                    LOG.error("===== nkat 값이 없습니다.");
                } else if(StringUtil.isEmpty(nkrt)) {
                    message = "nkrt 값이 없습니다.";
                    LOG.error("===== nkrt 값이 없습니다.");
                }
                orderCountRVO.setResultMessage("Bad Request - " + message);
                orderCountRVO.setOrderCnt(0);
            }
        } else {

        }

        return orderCountRVO;
    }

	@Override
	public List<SavePointRVO> getGdasPointInfo(SavePointInfoSVO savePointInfoSVO) throws RestException {
		// TODO Auto-generated method stub
	    return mypageMapper.getGdasPointInfo(savePointInfoSVO);
	}
	
	/**
     * NStation 연동 최대 적립금 조회
     * @author nrwood
     * @since 2021. 12
     * @param CustomerSVO
     * @return
     * @throws Exception 
     */
    @Override
    public CustomerRVO getNStnMxRwd(CustomerSVO svo) throws RestException {
        
        CustomerRVO rvo = new CustomerRVO();
        RestResponse<CustomerRVO> restResponse = new RestResponse<CustomerRVO>();

        try {
            
            restResponse = (RestResponse<CustomerRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/nstn/mxRwd", svo, RestResponse.class, restUtil.getHeader(), 50*1000).getBody();
            if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
                rvo = objectMapper.convertValue(restResponse.getData(), CustomerRVO.class);
            }
        
        } catch (Exception e) {
            LOG.error("NStation 연동 최대 적립금 조회 에러  : {}", e);
            throw e;
        } 
        
        return rvo;

    }
    
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public CustomerUnReceivedReportRVO setUnReceivedReport(CustomerUnReceivedReportSVO svo) throws RestException {
    	CustomerUnReceivedReportRVO crvo = new CustomerUnReceivedReportRVO();
    	
    	// 배송상태 조회 (msg_seq기준으로 주문정보 조회)
    	List<CustomerUnReceivedReportRVO> rvoList = mypageMapper.selectDeliveryStatusList(svo);
    	List<String> prdList = new ArrayList<String>();
    	
    	if (rvoList != null && rvoList.size() > 0) {
    		// 알림톡/SMS로 들어온 ord_id, ord_seq 정보 조회 
    		CustomerUnReceivedReportRVO infoRVO = mypageMapper.selectViewOrderInfo(svo);
    		
    		for (CustomerUnReceivedReportRVO rvo : rvoList) {
                crvo.setInstDtm(rvo.getInstDtm()); // 화면에 문자 발송 일시 반환
				if (CodeConstants.ORD_STS_40.equals(rvo.getOrdStsCd())) {
					prdList.add(rvo.getDpPrdId());
					
					rvo.setInstprId(svo.getInstprId());
					rvo.setMdfprId(svo.getInstprId());
					
					// 배송수령 관리마스터 테이블에 상태값 UPDATE
					rvo.setRciptStsCd("10"); // 미수령
	    			
	    			int existCnt = mypageMapper.selectUnReceivedReportCount(rvo);
	    			
	    			// 이미 해당주문건으로 미수령신고가 되었는지 확인 
	    			if (existCnt < 1) {
	    				
	    				if(mypageMapper.updateFulDlvRciptCtlM(rvo) > 0) {
	    					// SR등록 
                			String srId = mypageOrderMapper.getSrId();
    						
    						// SR ID값이 있을 경우 입력값으로 추가
    						MypageOrderReturnSrmRVO srmRvo = new MypageOrderReturnSrmRVO();
    						MypageOrderReturnSrdRVO srdRvo = new MypageOrderReturnSrdRVO();
    						
    						// SR Table 입력용 데이터 생성 
    						srmRvo.setSrId(srId);
    						srmRvo.setSrLclsId("26");    // 배송/회수 
    						srmRvo.setSrMclsId("03");    // 배송불만
    						srmRvo.setSrSclsId("12");    // VOC미수령신고
    						srmRvo.setCstId(infoRVO.getCstId());
    						srmRvo.setOrdId(rvo.getOrdId());
    						srmRvo.setOrdSeq(rvo.getOrdSeq());
    						srmRvo.setPrdId(rvo.getPrdId());
    						srmRvo.setPrdUntId(rvo.getPrdUntId());
    						srmRvo.setSrPgsStsCd("100");
    						srmRvo.setDlrTnrYn("N");
    						srmRvo.setDspSrId(svo.getInstprId());
    						srmRvo.setInstprId(svo.getInstprId());
    						srmRvo.setMdfprId(svo.getInstprId());
    						
    						// SR Detail Table 입력용 데이터 생성 
    						srdRvo.setSrId(srId);
    						srdRvo.setSrHngSeq("100");
    						srdRvo.setSrHngStsCd("10");
    						srdRvo.setDspSrId(svo.getInstprId());
    						srdRvo.setInstprId(svo.getInstprId());
    						srdRvo.setMdfprId(svo.getInstprId());
    						
    						//미수령 안내문자/알림톡 발송 일시 : 2022-09-01 12:34:56
    						//EMC 미수령 처리 일시 : 2022-09-03 15:35:30
    						//고객님께서 상품 미수령 신고 하셨습니다.
    						StringBuffer cnn = new StringBuffer();
    						cnn.append("-미수령 안내문자/알림톡 발송 일시 :");
    						cnn.append(DateUtil.format(rvo.getInstDtm(), "yyyy-MM-dd HH:mm:ss"));
    						cnn.append("\n");
    						cnn.append("-EMC 미수령 처리 일시 :");
    						cnn.append(DateUtil.getToday("yyyy-MM-dd HH:mm:ss"));
    						cnn.append("\n");
    						cnn.append("-고객님께서 상품 미수령 신고 하셨습니다.");
    						srdRvo.setSrHngSttCnn(cnn.toString());
    						
    						mypageOrderMapper.insertOrdSrM(srmRvo);    
    						mypageOrderMapper.insertOrdSrD(srdRvo);    
    						
    						// 배송수령상태 변경 이력 테이블 입력 
                			mypageMapper.insertFulDlvRciptStsChgHistory(rvo);
    					}
	    				
	    			}
	    			
				} /*else if (CodeConstants.ORD_STS_80.equals(rvo.getOrdStsCd())) {
	    			rvo.setRciptStsCd("00"); // 수령
	    			
	    			// 이미 해당주문건으로 미수령신고가 되었는지 확인 
	    			int existCnt = mypageMapper.selectUnReceivedReportCount(rvo);
	    			if (existCnt < 1) {
	    				// 배송수령 관리마스터 테이블에 데이터 입력 처리 
	        			if(mypageMapper.updateFulDlvRciptCtlM(rvo) > 0) {
	        				// 배송수령상태 변경 이력 테이블 입력 
    						mypageMapper.insertFulDlvRciptStsChgHistory(rvo);
	    				}
	    			}
				}*/
			}
			
    		if (infoRVO != null) {
    			// 동일 상품인경우 중복 제거 
        		List<String> dupDelList = prdList.stream().distinct().collect(Collectors.toList());
        		crvo.setPrdCnt(dupDelList.size()-1);
        		
        		// 화면에 전달할 데이터 
        		crvo.setCstId(infoRVO.getCstId());
    			crvo.setSndrNm(infoRVO.getSndrNm());
    			crvo.setRepOrdStsCd(infoRVO.getRepOrdStsCd());
    			crvo.setPrdNm(infoRVO.getPrdNm());
    		}
		}
    	 
    	return crvo;
    	
    }
    
    @Override
	public BroadcastNotificationSaveSVO findbroadcastNtfcAlreadyAddYn(String cstId, String prdId) throws RestException {
		return mypageMapper.selectbroadcastNtfcAlreadyAddYn(cstId, prdId);
	}

    @Override
    public BroadcastNotificationSaveSVO findPgmNtfcAlreadyAddYn(String cstId, String brdPgmId) throws RestException {
        return mypageMapper.selectPgmNtfcAlreadyAddYn(cstId, brdPgmId);
    }
    
    @Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public String addBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException {
		if(StringUtil.isEmpty(svo.getUseYn()) || !"N".equals(svo.getUseYn()))svo.setUseYn("Y");	//사용여부
		String brdNtfcSeq = mypageMapper.selectBrdNtfCSeq(svo.getCstId());
		svo.setBrdNtfcCtlSeq(brdNtfcSeq);
		
		/* 이메일 수신동의 여부 및 sms 수신동의 여부 안내 메시지 전송을 위한 조회 */
    	CustomerFindCstIdSVO cstSVO = new CustomerFindCstIdSVO();
    	cstSVO.setCstId(svo.getCstId());
    	CustomerRVO cstRvo = customerMapper.searchCustomerByCstId(cstSVO);
    	
    	/* 고객 정보가 없는 경우 예외 처리 */
    	if(cstRvo == null) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "고객 정보를 찾을 수 없습니다.");
    	}

        String mobTelNo = "";
        if(StringUtils.equals(CodeConstants.YN_Y, cstRvo.getUmmrYn()) && StringUtil.isNotEmpty(cstRvo.getCrtfTelNo())) {
            mobTelNo = cstRvo.getCrtfTelNo();
        }else if(StringUtil.isNotEmpty(cstRvo.getPhoneNo())) {
            mobTelNo = cstRvo.getPhoneNo();
        }else if (null != cstRvo.getCngMblIfyTelno() &&
                null != cstRvo.getCngMblTelofTelNo() &&
                null != cstRvo.getCngMblEchTelNo()){
            /* 분리된 휴대전화번호 조합 */
            String cngMblIfyTelno = cstRvo.getCngMblIfyTelno();
            String cngMblTelofTelNo = cstRvo.getCngMblTelofTelNo();
            String cngMblEchTelNo = cstRvo.getCngMblEchTelNo();

            mobTelNo = cngMblIfyTelno + cngMblTelofTelNo + cngMblEchTelNo;
        }
    	
    	/* 휴대전화번호가 없는 경우 예외 처리 */
    	if(StringUtil.isEmpty(mobTelNo)) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "방송 알림을 받기 위해서는 휴대전화번호가 필요합니다.");
    	}
    	
    	svo.setMblTelno(mobTelNo);
		if(mypageMapper.insertBroadcastNtfc(svo) > 0) {
			CustomerInfoUpdateSVO cstInfoUpdateSVO = new CustomerInfoUpdateSVO();
			cstInfoUpdateSVO.setInstprId(svo.getInstprId());
			cstInfoUpdateSVO.setMdfprId(svo.getMdfprId());
			cstInfoUpdateSVO.setCstId(svo.getCstId());
			cstInfoUpdateSVO.setSmsYn(svo.getSmsRcvYn());
			cstInfoUpdateSVO.setNghtSmsRcvYn(svo.getNghtSmsRcvYn());
			cstInfoUpdateSVO.setCngMblTelno(mobTelNo);
			
			this.updateSmsReceive(cstInfoUpdateSVO, cstRvo);
		    
			return brdNtfcSeq;
		}else {
		    return null;
		}
	}
    
    @Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int modifyBroadcastNtfc(BroadcastNotificationSaveSVO svo) throws RestException {
    	/* 이메일 수신동의 여부 및 sms 수신동의 여부 안내 메시지 전송을 위한 조회 */
    	CustomerFindCstIdSVO cstSVO = new CustomerFindCstIdSVO();
    	cstSVO.setCstId(svo.getCstId());
    	CustomerRVO cstRvo = customerMapper.searchCustomerByCstId(cstSVO);
    	
    	/* 고객 정보가 없는 경우 예외 처리 */
    	if(cstRvo == null) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "고객 정보를 찾을 수 없습니다.");
    	}

        String mobTelNo = "";
        if(StringUtils.equals(CodeConstants.YN_Y, cstRvo.getUmmrYn()) && StringUtil.isNotEmpty(cstRvo.getCrtfTelNo())) {
            mobTelNo = cstRvo.getCrtfTelNo();
        }else if(StringUtil.isNotEmpty(cstRvo.getPhoneNo())) {
            mobTelNo = cstRvo.getPhoneNo();
        }else if (null != cstRvo.getCngMblIfyTelno() &&
                null != cstRvo.getCngMblTelofTelNo() &&
                null != cstRvo.getCngMblEchTelNo()){
            /* 분리된 휴대전화번호 조합 */
            String cngMblIfyTelno = cstRvo.getCngMblIfyTelno();
            String cngMblTelofTelNo = cstRvo.getCngMblTelofTelNo();
            String cngMblEchTelNo = cstRvo.getCngMblEchTelNo();

            mobTelNo = cngMblIfyTelno + cngMblTelofTelNo + cngMblEchTelNo;
        }
    	
    	/* 휴대전화번호가 없는 경우 예외 처리 */
    	if(StringUtil.isEmpty(mobTelNo)) {
    		throw new RestException(HttpStatus.BAD_REQUEST, "방송 알림을 받기 위해서는 휴대전화번호가 필요합니다.");
    	}
    	
    	svo.setMblTelno(mobTelNo);
    	
    	if(mypageMapper.updateBroadcastNtfc(svo) > 0) {
	    	CustomerInfoUpdateSVO cstInfoUpdateSVO = new CustomerInfoUpdateSVO();
			cstInfoUpdateSVO.setInstprId(svo.getInstprId());
			cstInfoUpdateSVO.setMdfprId(svo.getMdfprId());
			cstInfoUpdateSVO.setCstId(svo.getCstId());
			cstInfoUpdateSVO.setSmsYn(svo.getSmsRcvYn());
			cstInfoUpdateSVO.setNghtSmsRcvYn(svo.getNghtSmsRcvYn());
			cstInfoUpdateSVO.setCngMblTelno(mobTelNo);
			
			this.updateSmsReceive(cstInfoUpdateSVO, cstRvo);
			
            return 1;
        }else {
            return 0;
        }
	}

	@Override
	public boolean updateSmsReceive(CustomerInfoUpdateSVO cstInfoUpdateSVO, CustomerRVO cstRvo) throws RestException {
		mypageMapper.updateCustomerEtc(cstInfoUpdateSVO);

        // 정보동의 정보 변경
        updateCustomerSpInfo(cstInfoUpdateSVO);
        
        if(cstRvo != null) {
    		String etcSmsYn = StringUtil.defaultString(cstRvo.getSmsReceiveYn(), ""); 
    		String updtSmsYn = StringUtil.defaultString(cstInfoUpdateSVO.getSmsYn(), "");
    		String etcEmailYn = StringUtil.defaultString(cstRvo.getGdncEmailRcvYn(), "");
    		String updtEmailYn = StringUtil.defaultString(cstInfoUpdateSVO.getEmailYn(), "");
    		String etcNghtSmsYn = StringUtil.defaultString(cstRvo.getNghtSmsRcvYn(), "");
    		String updtNghtSmslYn = StringUtil.defaultString(cstInfoUpdateSVO.getNghtSmsRcvYn(), "");
    		String mobTelNo = StringUtil.isNotEmpty(cstInfoUpdateSVO.getCngMblTelno())?cstInfoUpdateSVO.getCngMblTelno():cstRvo.getCngMblIfyTelno()+""+cstRvo.getCngMblTelofTelNo()+""+cstRvo.getCngMblEchTelNo();
			
    		if(!"".equals(updtSmsYn) && !etcSmsYn.equals(updtSmsYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setSmsKnd("update_rcvr_agrm");
    			if("Y".equals(updtSmsYn)) {
    				smsSVO.setMsgTmplSeq("78");
    			} else {
    				smsSVO.setMsgTmplSeq("79");
    			}
		        messageService.sendSms(smsSVO);
    		}

    		if(!"".equals(updtNghtSmslYn) && !etcNghtSmsYn.equals(updtNghtSmslYn)) {
    			SMSSendSVO<CustomerInfoUpdateSVO> smsSVO = new SMSSendSVO<>();
    			smsSVO.setInstprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setMdfprId(cstInfoUpdateSVO.getInstprId());
    			smsSVO.setCustId(cstInfoUpdateSVO.getCstId());
    			smsSVO.setCustName(cstRvo.getCustNm());
    			smsSVO.setCustPhoneNum(mobTelNo);
    			smsSVO.setSmsKnd("update_nght_rcvr_agrm");
    			if("Y".equals(updtNghtSmslYn)) {
    				smsSVO.setMsgTmplSeq("817");
    			} else {
    				smsSVO.setMsgTmplSeq("818");
    			}
		        messageService.sendSms(smsSVO);
    		}
    	}
        
		return true;
	}
	
	@Override
    public BigDecimal getUsePssPnAmt(SavePointSummarySVO svo) {
		BigDecimal res = tempOrderMapper.selectUsePssPnAmt(svo.getCustId()); 
        return res;
    }

    @Override
    public int getCrtfCnt(SocialLoginSVO ciSvo) throws RestException {
        return snsAuthMainDbMapper.getCrtfCnt(ciSvo);
    }

}
