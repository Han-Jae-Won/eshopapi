/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayPaymentSVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransRVO;
import com.kth.nkshop.emtc.domain.alphaPay.AlphaPayTransSVO;
import com.kth.nkshop.emtc.domain.appCard.AppCardPayTransSVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inicis.InicisCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.ec.InicisTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inicis.mc.InicisTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.ec.IniPayTransECSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.mc.IniPayTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.*;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCertMcRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderMasterSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayBankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCardTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayCellphoneTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.ec.SmilePayVbankTransECSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayBankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCardTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayCellphoneTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.mc.SmilePayVbankTransMCSVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.reqVO.TossPayPaymentsApprovalSVO;

import javax.servlet.http.HttpServletRequest;

/**
 * [class 설명]
 *
 * @author yhmoon76
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.01.08    yhmoon76        최초작성
 *      </pre>
 * @since 2019.01.08
 */
public interface OrderPgTransService {

    /**
     * 무형상품 주문
     *
     * @param payTransVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO onlyPointPay(PayTransVO payTransVO) throws RestException;

    /**
     * EC 이니시스 결제 승인 호출
     *
     * @param iniPayTransECSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO iniPayECResultTrans(IniPayTransECSVO iniPayTransECSVO, Boolean isLogin) throws RestException;

    /**
     * MC 이니시스 결제 승인 호출
     * @param iniPayTransMCSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO iniPayMCResultTrans(IniPayTransMCSVO iniPayTransMCSVO, Boolean isLogin) throws RestException;

    @Deprecated
    RestResponse<IniPayCancelTransRVO> iniPayCancelResultTrans(IniPayCancelTransSVO iniPayCancelTransSVO) throws RestException;

    /**
     * b2c EC 이니시스 결제 승인 호출
     *
     * @param inicisTransECSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO inicisECResultTrans(InicisTransECSVO inicisTransECSVO, Boolean isLogin) throws RestException;

    /**
     *  b2c MC 이니시스 결제 승인 호출
     * @param inicisTransMCSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO inicisMCResultTrans(InicisTransMCSVO inicisTransMCSVO, Boolean isLogin) throws RestException;

    @Deprecated
    RestResponse<InicisCancelTransRVO> inicisCancelResultTrans(InicisCancelTransSVO inicisCancelTransSVO) throws RestException;


    @Deprecated
    KcpPayPreTransRegRVO kcpPayPreTransReg(KcpPayPreTransRegSVO kcpPayPreTransRegSVO) throws RestException;

    /**
     * KCP 결제 승인 호출
     * @param kcpPayTransSVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO kcpPayResultTrans(KcpPayTransSVO kcpPayTransSVO, Boolean isLogin) throws RestException;

    @Deprecated
    RestResponse<KcpPayCardTransRVO> kcpPayCardResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    @Deprecated
    RestResponse<KcpPayBankTransRVO> kcpPayBankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    @Deprecated
    RestResponse<KcpPayVbankTransRVO> kcpPayVbankResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;

    @Deprecated
    OrderMasterSVO kcpPayCellphoneResultTrans(KcpPayTransSVO kcpPayTransSVO) throws RestException;


    OrderMasterSVO smilePayCardResultTrans(SmilePayCardTransECSVO smilePayCardTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCardMcResultTrans(SmilePayCardTransMCSVO smilePayCardTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayBankResultTrans(SmilePayBankTransECSVO smilePayBankTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayBankMcResultTrans(SmilePayBankTransMCSVO smilePayBankTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayVbankResultTrans(SmilePayVbankTransECSVO smilePayVbankTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayVbankMcResultTrans(SmilePayVbankTransMCSVO smilePayVbankTransMCSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCellphoneResultTrans(SmilePayCellphoneTransECSVO smilePayCellphoneTransECSVO, Boolean isLogin) throws RestException;

    OrderMasterSVO smilePayCellphoneMcResultTrans(SmilePayCellphoneTransMCSVO smilePayCellphoneTransMCSVO, Boolean isLogin) throws RestException;

    /**
     * 무형상품 주문
     *
     * @param payTransVO
     * @return
     * @throws RestException
     */
    OrderMasterSVO orderConsulting(PayTransVO payTransVO, Boolean isLogin) throws RestException;

    /**
     * 네이버페이 결제 승인요청
     *
     * @param
     * @return
     * @exception
     */
    OrderMasterSVO naverPayReturnTrans(NaverPayTransSVO naverPayTransSVO, Boolean isLogin) throws RestException;

    /**
     * 알파페이 결제 승인요청
     *
     * @param
     * @return
     * @exception
     */
    OrderMasterSVO alphaPayResultTrans(AlphaPayTransSVO alphaPayTransSVO, Boolean isLogin) throws RestException;

    /**
     * 브랜드페이 결제 승인요청
     *
     * @param
     * @return
     * @exception
     */
    OrderMasterSVO brandPayResultTrans(AlphaPayPaymentSVO svo, Boolean isLogin) throws RestException;

    /**
     * 알파페이 인증 완료후 필요한 정보 조회
     *
     * @param
     * @return
     * @exception
     */
    AlphaPayTransRVO getAlphaPayReqAuthInfo(AlphaPayTransSVO svo) throws RestException;

    /**
     * 앱카드 결제 승인요청 - 기존로직
     *
     * @param
     * @return
     * @exception
     */
    OrderMasterSVO appCardPayReturnTrans(AppCardPayTransSVO appCardPayTransSVO) throws RestException;
    /**
     * EC KICC 승인 호출
     */
    OrderMasterSVO kiccPayECResultTrans(Object object, Boolean isLogin,String pathVariable) throws RestException;

    /**
     * MC KICC 승인 호출
     */
    OrderMasterSVO kiccPayMCResultTrans(Object object, Boolean isLogin, String pathVariable) throws RestException;

    /**
     * EC KICC 인증 리스폰 Mapping 해서 받기
     */
    KiccCertEcRVO getKiccEcCertRVO(HttpServletRequest request, String payType)throws RestException;

    /**
     * MC KiCC 인증 리스폰 Mapping
     */
    KiccCertMcRVO getKiccMcCertRVO(HttpServletRequest request, String payType) throws RestException;

    String getDspPrdtNm(OrderMasterSVO param) ;

    OrderMasterSVO tossPayResultTrans(TossPayPaymentsApprovalSVO tossPayPaymentsApprovalSVO) throws RestException;

    String getTempOrderId(String orderId) throws RestException;
}
