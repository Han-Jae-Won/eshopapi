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
package com.kth.nkshop.emtc.cstord.api.service;

import java.util.List;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRefundSVO;
import com.kth.nkshop.emtc.domain.ord.inipay.IniPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kcppay.KcpPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.KiccChangeTransRVO;
import com.kth.nkshop.emtc.domain.ord.mobiliansPay.MobiliansPayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCancelBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.OrderPaySVO;
import com.kth.nkshop.emtc.domain.ord.smilepay.SmilePayCancelTransRVO;
import com.kth.nkshop.emtc.domain.ord.tossPay.TossPayCancelsRVO;
import com.kth.nkshop.emtc.domain.ord.tvHubPay.TvHubPayCancelTransRVO;

/**
 * 클래스에 대한 상세 설명
 *
 * @author choijinu
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.21.    choijinu        최초작성
 *      </pre>
 * @since 2019.03.21.
 */
public interface MypagePayService {

    /**
     * 결재취소
     * 
     * @param svo
     * @return List<OrderPaySVO>
     */
	List<OrderPaySVO> setPayCancel(List<MypageOrderPayRVO> payList, MypageOrderRefundSVO mypageOrderRefundSVO) throws RestException;

    /**
     * 이니시스 결제 취소
     *
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    IniPayCancelTransRVO iniPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;

    /**
     * KCP 결제 취소
     *
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    KcpPayCancelTransRVO kcpPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;

    /**
     * 스마일페이 결제 취소
     *
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    SmilePayCancelTransRVO smilePayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;

    /**
     * tv hub 결제 취소
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    TvHubPayCancelTransRVO tvhubPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;

    /**
     * 모빌리언스 결제 취소
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    MobiliansPayCancelTransRVO mobiliansPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;

    /**
     * 네이버페이 결제 취소
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @throws RestException
     */
    NaverPayCancelBodyTransRVO naverPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;
    
    /**
     * 토스 결제 취소 
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @return
     * @throws RestException
     */
    TossPayCancelsRVO tossPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;
    
    /**
     * KICC 결제취소
     * @param pay
     * @param insertOrderPaySVO
     * @param updateOrderPaySVO
     * @return
     * @throws RestException
     */
    KiccChangeTransRVO kiccPayCancel(MypageOrderPayRVO pay, OrderPaySVO insertOrderPaySVO, OrderPaySVO updateOrderPaySVO) throws RestException;
}
