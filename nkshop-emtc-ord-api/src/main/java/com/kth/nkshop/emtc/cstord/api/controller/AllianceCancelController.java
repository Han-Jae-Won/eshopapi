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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import com.kth.nkshop.emtc.cstord.api.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelDoFlagRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelRequestSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelWithdrawalRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelWithdrawalSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCsOrderSVO;
import com.kth.nkshop.emtc.domain.alliance.AlliancePaySelectGoodsSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsRVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/cancel")
public class AllianceCancelController extends DefaultAPIController {
    private static final Logger logger = LoggerFactory.getLogger(AllianceCancelController.class);

    @Autowired
    private AllianceOrderService orderService;

    @Autowired
    private AllianceCancelService cancelService;

    @Autowired
    private AllianceNewCancelService newCancelService;

    @Autowired
    private AllianceNewReturnService newReturnService;

    @Autowired
    private AllianceMemberService memberService;

    @Autowired
    private AllianceCsService csService;

    @Autowired
    private AllianceECouponReturnService allianceECouponReturnService;

    /**
     * <pre>
     * 1. 개요 : 해당 주문의 진행상태 조회 API
     * 2. 처리내용 : 제휴주문번호, ordSeq 를 이용하여 주문의 진행상태를 조회한다 ( 취소가능상태인지 판단하기 위해)
     * </pre>
     *
     * @Methoe Name : getDoFlag
     * @param version
     * @param ordId
     * @param ordSeq
     * @return
     */
    @Deprecated
    @ApiOperation(value = "제휴사 주문 진행상태 조회", notes = "제휴사 주문 진행상태 조회 합니다.", response = AllianceCancelDoFlagRVO.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "주문 진행상태 조회에 성공하였습니다.", response = AllianceCancelDoFlagRVO.class)
    })
    @RequestMapping(value = "/api/{version}/getTorderdtDoFlag", method = RequestMethod.GET)
    @ResponseBody
    public AllianceCancelDoFlagRVO getDoFlag(
            @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String ordId
            , @RequestParam(value = "orderGSeq", required = true) String ordSeq
    ) throws RestException {
        AllianceCancelDoFlagRVO rvo = new AllianceCancelDoFlagRVO();

        logger.info("/getTorderdtDoFlag 제휴사 주문 진행상태  시작 orderNo >>> " + ordId);
        logger.info("/getTorderdtDoFlag 제휴사 주문 진행상태  시작 orderGSeq >>> " + ordSeq);

        try {
            rvo = orderService.getTorderdtDoFlag(ordId, ordSeq);
        } catch(Exception e) {
            logger.error("Error : " + e.toString());
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("조회된 주문이 없습니다.");
        }
        logger.info("/getTorderdtDoFlag 제휴사 주문 진행상태  시작 >>> " + ConvertUtil.objectToJson(rvo));

        return rvo;
    }

    /**
     * <pre>
     * 1. 개요 : 반품/교환 신청 철회 API
     * 2. 처리내용 : 주문번호, 구분자값, 상품정보를 이용하여 반품/교환 신청된 내용을 철회한다.
     * </pre>
     *
     * @Methoe Name : withdrawal
     * @param version
     * @param ordId
     * @param gu
     * @param allCoOrdNo : 이 값이 넘어오면 이 값이 들어있는(제휴주문번호) 반품건에 대해서만 철회처리한다.
     * @param svo
     * @return
     */
    @Deprecated
    @ApiOperation(value = "반품 신청 철회 API", notes = "반품 신청 철회 API", response = AllianceCancelWithdrawalRVO.class)
    @ApiResponses({
            @ApiResponse(code = 200, message = "반품 신청 철회에 성공하였습니다.", response = AllianceCancelWithdrawalRVO.class)
    })
    @RequestMapping(value = "/api/{version}/withdrawal", method = RequestMethod.POST)
    public AllianceCancelWithdrawalRVO withdrawal(
            @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String ordId
            , @RequestParam(value = "gu", required = true) String gubun
            , @RequestParam(value = "allianceCancelNo", required = false, defaultValue = "") String allCoOrdNo
            , @Valid @RequestBody AllianceCancelWithdrawalSVO svo
    ) throws RestException {
        AllianceCancelWithdrawalRVO rvo = new AllianceCancelWithdrawalRVO();

        logger.error("에러아님 전문 확인용/withdrawal 반품 신청 철회 시작 >>> {} > {} > {} > {}", ordId, gubun, allCoOrdNo, ConvertUtil.objectToJson(svo));

        String gu = gubun;
        logger.debug("========withdrawal start=========");
        logger.debug("========orderNo : "+ordId);
        logger.debug("========gu : "+gu);
        logger.debug("========allianceCancelNo : "+allCoOrdNo);

        // 버전정보 및 주문번호, 철회할 상품정보가 있어야 진행 가능
        if(!CommonUtil.nvl(version).contentEquals("")) {
            if(!CommonUtil.nvl(ordId).contentEquals("")) {
                if(!CommonUtil.nvl(svo).contentEquals("")) {
                    List<AllianceCsOrderSVO> orderList = new ArrayList<AllianceCsOrderSVO>();

                    orderList = svo.getOrderList();    // 객체에 주문하고자 하는 상품 리스트 세팅

                    // 구분자값이 없으면 기본적으로 반품철회로 세팅한다. - 전체반품철회 : RW / 부분반품철회 : PRW / 전체교환철회 : CW / 부분교환철회 : PCW
                    if(CommonUtil.nvl(gu).contentEquals("")) {
                        if(null != orderList &&  0 < orderList.size()) {
                            gu = "PRW";
                        } else {
                            gu = "RW";
                        }
                    }

                    /* ORD_ORD_BSC_D.ORD_CLSF_CD
                     *  10  일반주문
                        30  일반반품
                        40  교환주문
                        45  교환반품
                        70  출고전취소
                     */
                    /* 반품 교환 철회 가능 상태인지 체크해야함
                     *
                     1. 교환/반품 신청내역이 있는지 체크 -> (교환/반품 신청내역이 존재하지 않습니다)
                     2. 이미 교환취소가 되었는지 체크 -> ORD_CLSF_CD 가 40 혹은 45 이 존재하면 교환철회불가 (이미 교환취소신청하였습니다)
                     3. 이미 반품철회가 되었는지 체크 -> ORD_CLSF_CD 가 30 이 존재하면 반품철회불가(이미 반품취소하였습니다)
                     4. 주문상태가 접수상태(10)일때만 가능? (이미 진행중입니다? 이미 배송중입니다?)
                    */

                    // 모든 값의 확인 및 세팅이 완료되면 철회 처리를 시작한다.
                    // 교환철회는 SR로 처리하기로해서 실제로는 반품철회만 있음.
                    try {
                        rvo = cancelService.allianceReturnWithdrawal(ordId, gu, allCoOrdNo, orderList);
                    } catch(Exception e) {
                        logger.error("Error : " + e.toString());
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("반품/교환 철회 과정에서 오류가 발생되었습니다.");
                    }

                } else {
                    rvo.setCode("204");
                    rvo.setResult("fail");
                    rvo.setMessage("반품/교환 철회에 필요한 상품정보가 없습니다.");
                }
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("반품/교환 철회에 필요한 주문번호가 없습니다.");
            }
        } else {
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("버전정보가 없습니다.");
        }
        logger.debug("========withdrawal end=========");
        logger.debug("/withdrawal 반품 신청 철회 끝 >>> " + ConvertUtil.objectToJson(rvo));

        return rvo;
    }

    /**
     * <pre>
     * 1. 개요 : 결제취소 처리 API
     * 2. 처리내용 : 주문번호와 구분자값 및 상품정보를 이용하여 결제취소, 반품 처리를 진행한다.
     * </pre>
     *
     * @Methoe Name : cancel
     * @param req
     * @param res
     * @param version
     * @param orderNo
     * @param gu
     * @param allianceCancelYn
     * @param allianceCancelNo
     * @param alliance
     * @param orderRequest
     * @return
     */
    @Deprecated
    @ApiOperation(value = "결제취소  API", notes = "결제취소  API", response = AllianceCancelRVO.class)
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "결제취소에 성공하였습니다.", response = AllianceCancelRVO.class)
    })
    @RequestMapping(value = "/api/{version}/cancel", method = RequestMethod.POST)
    public AllianceCancelRVO cancel(
            HttpServletRequest req
            , HttpServletResponse res
            , @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String orderNo
            , @RequestParam(value = "gu", required = true) String gubun
            , @RequestParam(value = "allianceCancelYn", required = false) String allianceCancelYn
            , @RequestParam(value = "allianceCancelNo", required = false) String allianceCancelNo
            , @RequestParam(value = "alliance", required = false, defaultValue="GMARKET") String alliance
            , @RequestParam(value = "overseasCancelBeforeShipmentYN", required = false, defaultValue="0") String overseasCancelBeforeShipmentYN
            , @Valid @RequestBody AllianceCancelRequestSVO orderRequest
    ) throws RestException {
        String gu = gubun;
        logger.debug("========cancel start========");
        logger.debug("========orderNo : "+orderNo);
        logger.debug("========gu : "+gu);
        logger.debug("========allianceCancelYn : "+allianceCancelYn);
        logger.debug("========allianceCancelNo : "+allianceCancelNo);
        logger.debug("========alliance : "+alliance);
        logger.debug("========overseasCancelBeforeShipmentYN : "+overseasCancelBeforeShipmentYN);
        AllianceCancelRVO rvo = new AllianceCancelRVO();

        logger.error("에러아님 전문 확인용/cancel 결제취소 시작 >>> {} > {} > {} > {} > {} > {} > {}", orderNo, gubun, allianceCancelYn, allianceCancelNo, alliance, ConvertUtil.objectToJson(orderRequest), overseasCancelBeforeShipmentYN);

        List<AllianceCsOrderSVO> orderList = null;

        if(null != orderNo && !"".equals(orderNo)) {
            String custNo = "";
            List<Map<String, Object>> goodsInfo = new ArrayList<Map<String, Object>>();
            Map<String, Object> custNoMap = new HashMap<String, Object>();
            AllianceSaveCsSVO changeRequest = new AllianceSaveCsSVO();
            try {
                custNoMap = orderService.getCustNoForOrderNo(orderNo);
                goodsInfo = orderService.getOrderGoodsName(orderNo);
            } catch(Exception e) {
                logger.error("Error cancel1 : " + e.toString());

                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("고객번호를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());

                return rvo;
            }

            if(null != custNoMap && 0 < custNoMap.size()) {
                if("200".equals(String.valueOf(custNoMap.get("code")))) {
                    custNo = String.valueOf(custNoMap.get("custNo"));

                    if(null != custNo && !"".equals(custNo) && !"fail".equals(String.valueOf(custNoMap.get("result")))) {

                        // allianceCancelYn 이 1로 들어오면 이미 제휴에서 취소처리되었다는말이므로 배송중인지 여부 조회해서 배송중이면 더 진행하지 않고 SMS발송 및 CS 등록.
                        if(null != allianceCancelYn && !"".equals(allianceCancelYn) && "1".equals(allianceCancelYn)){
                            int shipCnt = 0;
                            try {
                                shipCnt = orderService.getShipCnt(orderNo);
                            } catch (RestException e) {
                                logger.warn(e.getMessage(), e);
                            }

                            if(shipCnt > 0){
                                Map<String, Object> smsResultMap1 = new HashMap<String, Object>();

                                smsResultMap1.put("send_flag", "99");
                                smsResultMap1.put("send_msg", "주문번호 "+orderNo+" : 제휴몰 출고전 반품");
                                smsResultMap1.put("send_tel", "01023784340");
                                smsResultMap1.put("user_id", "JOIN");

                                Map<String, Object> smsResultMap2 = new HashMap<String, Object>();

                                smsResultMap2.put("send_flag", "99");
                                smsResultMap2.put("send_msg", "주문번호 "+orderNo+" : 제휴몰 출고전 반품");
                                smsResultMap2.put("send_tel", "01045090451");
                                smsResultMap2.put("user_id", "JOIN");

                                try {
                                    // SMS 발송(서비스운영팀 이수정, 고객서비스팀 김영락)
                                    // 201904 이수정차장님 제외. 본인요청
                                    //orderService.callGmarketShippedTsms(smsResultMap1);
                                    //orderService.callGmarketShippedTsms(smsResultMap2);

                                    // CS 입력
                                    changeRequest = new AllianceSaveCsSVO();
//                                  logger.info("==============================custNo : " + custNo);
                                    Map<String, Object> custHpMap = memberService.getReceiverHp(custNo);
                                    if(null != custHpMap && 0 < custHpMap.size()) {
                                        String phoneNo1 = String.valueOf(custHpMap.get("RECEIVER_HP1"));
                                        String phoneNo2 = String.valueOf(custHpMap.get("RECEIVER_HP2"));
                                        String phoneNo3 = String.valueOf(custHpMap.get("RECEIVER_HP3"));
                                        changeRequest.setPhoneNo1(phoneNo1);
                                        changeRequest.setPhoneNo2(phoneNo2);
                                        changeRequest.setPhoneNo3(phoneNo3);
                                    }

                                    StringBuilder goodsInfoSb = new StringBuilder();
                                    goodsInfoSb.append("[응대 불필요]");
                                    goodsInfoSb.append("[K쇼핑 주문번호] : ").append(orderNo);

                                    if(null != goodsInfo && 0 < goodsInfo.size()) {
                                        String goodsName = "";
                                        String goodsNameVal = String.valueOf(goodsInfo.get(0).get("mobileGoodsName"));
                                        String goodsPrice = String.valueOf(goodsInfo.get(0).get("salePrice"));

                                        if(goodsInfo.size() > 1) {
                                            goodsName = goodsNameVal + " 외 " + String.valueOf(goodsInfo.get(0).get("goodsCnt")) + "건";
                                        }else {
                                            goodsName = goodsNameVal;
                                        }

                                        goodsInfoSb.append("[주문 상품명] : ").append(goodsName);
                                        goodsInfoSb.append("[주문 상품 가격] : ").append(goodsPrice);
                                    }
                                    // 2023-09-11 KDEAL일 경우 SR 메시지에서 아래 메시지 제외처리 요청으로 인해 예외처리
                                    if(!"KDEAL".equals(alliance) || !"MADLAN".equals(alliance))
                                    {
                                        goodsInfoSb.append("위 상품이 선 환불 되었습니다.");
                                    }

                                    changeRequest.setChangeContent(goodsInfoSb.toString());


                                    String srGu = "";
                                    if(alliance.equals("GMARKET")){
                                        srGu = "94";
                                    }else if(alliance.equals("11ST")){
                                        srGu = "194";
                                    }else if(alliance.equals("AUCTION")){
                                        srGu = "294";
                                    }else if(alliance.equals("COUPANG")){
                                        srGu = "395";
                                    }else if(alliance.equals("WMP")){
                                        srGu = "495";
                                    }else if(alliance.equals("LOTTEON")){
                                        srGu = "594"; // 출고전반품
                                    }else if(alliance.equals("CAFE24")){
                                        srGu = "694";
                                    }else if(alliance.equals("INTERPARK")){
                                        srGu = "794";
                                    }else if(alliance.equals("KDEAL")){
                                        srGu = "1196";  //출고전반품
                                    }else if(alliance.equals("TMON")){
                                        srGu = "834";   //출고전반품
                                    }else if(alliance.equals("SSG")){
                                        srGu = "994";   //출고전반품
                                    }else if(alliance.equals("QUEENIT_API")){ //QUEENIT_API : 퀸잇 직접연동 추가
                                        srGu = "1092";   //출고전반품
                                    }else if(alliance.equals("FSPLUS")){ //FSPLUS
                                        srGu = "1292";   //출고전반품
                                    }else if(alliance.equals("HALFCLUB")){ //HALFCLUB
                                        srGu = "1392";   //출고전반품
                                    }else if(alliance.equals("NAVER_DIR")){ //NAVER직연동
                                        srGu = "1492";   //출고전반품
                                    }else if(alliance.equals("MADLAN")){
                                        srGu = "1592";  //출고전반품
                                    }



                                    rvo.setCode("999");
                                    rvo.setResult("fail");
                                    rvo.setMessage("이미 출고되었습니다 - 출고전반품 - 담당자 SMS발송 및 CS등록");

                                    orderList = new ArrayList<AllianceCsOrderSVO>();
                                    for(AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                                        AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                                        csOrderSVO.setGoodsCode(vo.getGoodsCode());
                                        csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                                        orderList.add(csOrderSVO);
                                    }

                                    csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);

                                    return rvo;

                                } catch (Exception e) {
                                    // TODO Auto-generated catch block
                                    
                                    rvo.setCode("999");
                                    rvo.setResult("fail");
                                    rvo.setMessage("이미 출고되었습니다 - 출고전반품 - 담당자 SMS발송 및 CS등록중 에러 발생" + e.toString());

                                    return rvo;
                                }
                            }
                        }

                        String ip = "";
                        String wasName = "";
                        String serviceMode = "";
                        String insertId = "";
                        String cancelCode = "";
                        String cancelMsg = "";
                        String bankCode = "";
                        String bankNum = "";
                        String accountHolder = "";
                        String receiverSeq = "";
                        List<AlliancePaySelectGoodsSVO> goodsList = new ArrayList<AlliancePaySelectGoodsSVO>();

                        ip = req.getRemoteAddr();
                        wasName = req.getServerName();
                        serviceMode = CodeConstants.CODE_SERVICEMODE;
                        insertId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
                        cancelCode = CodeConstants.CODE_CANCELCODE;
                        cancelMsg = "제휴사 취소요청";

                        Map<String, Object> receiverSeqMap = new HashMap<String, Object>();

                        try {
                            receiverSeqMap = orderService.getReceiverSeqInfo(custNo, orderNo);
                        } catch(Exception e) {
                            logger.error("Error cancel2 : " + e.toString());

                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage("배송지의 seq 정보를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());
                        }

                        if(null != receiverSeqMap && 0 < receiverSeqMap.size()) {
                            receiverSeq = String.valueOf(receiverSeqMap.get("receiverSeq"));
                        }

                        // 취소를 위한 정보 인입 시 취소 대상 상품 리스트가 있을 경우에는 부분취소로 본다.
                        // 부분 취소가 아닌 경우에는 취소대상 리스트를 빈 값으로 보내면 된다.
                        if(null != orderRequest) {
                            goodsList = orderRequest.getOrderList();    // 객체에 주문하고자 하는 상품 리스트 세팅
                        }

                        // 결제 취소 요청 파라메터 확인
                        if(null != orderRequest) {
                            logger.info("================cancel param");
                            if(null != goodsList && 0 < goodsList.size()) {
                                for(int i=0; i < goodsList.size(); i++) {
                                    logger.info("=====orderNo : " + orderNo);
                                    logger.info("=====gu : " + gu);
                                    logger.info("=====allianceCancelYn : " + allianceCancelYn);
                                    logger.info("=====goodsCode" + i + " : " + goodsList.get(i).getGoodsCode());
                                    logger.info("=====goodsdtCode" + i + " : " + goodsList.get(i).getGoodsdtCode());
                                    logger.info("=====orderQty" + i + " : " + goodsList.get(i).getOrderQty());
                                    logger.info("=====orderGseq" + i + " : " + goodsList.get(i).getOrderGSeq());
                                    if(null != goodsList.get(i).getGifts() && 0 < goodsList.get(i).getGifts().size()) {
                                        for(int j=0; j < goodsList.get(i).getGifts().size(); j++) {
                                            logger.info("=====giftGoodsCode" + j + " : " + goodsList.get(i).getGifts().get(j).getGiftGoodsCode());
                                            logger.info("=====giftGoodsdtCode" + j + " : " + goodsList.get(i).getGifts().get(j).getGiftGoodsdtCode());
                                            logger.info("=====promoNo" + j + " : " + goodsList.get(i).getGifts().get(j).getPromoNo());
                                        }
                                    }
                                }
                            }
                        }

                        // 취소/반품 구분값이 없을 경우에는 취소로 세팅한다. 취소/반품의 경우 값을 총 4개로 구분하여 전체취소, 전체반품, 부분취소, 부분반품으로 한다.
                        // 전체취소 - C / 부분취소 - PC
                        // 전체반품 - R / 부분반품 - PR(수량별부분반품도 PR 이며 allianceCancelNo 의 유무로 구분한다)
                        if(CommonUtil.nvl(gu).contentEquals("")) {
                            if(null != goodsList && 0 < goodsList.size()) {
                                gu = "PC";
                            } else {
                                gu = "C";
                            }
                        }
                        logger.info("cancel.gu : "+gu);
                        //boolean result = false;
                        logger.info("orderNo : "+orderNo+" ,custNo : "+custNo+" ,serviceMode : "+serviceMode);
                        logger.info("goodsList.size() : "+goodsList.size());

                        try {
                            if("PC".equals(gu) || "C".equals(gu)) {
                                logger.info("=================call allianceCancel" );
                                rvo = newCancelService.allianceCancel(orderNo, custNo, ip, wasName, serviceMode, insertId, cancelCode, cancelMsg, bankCode, bankNum, accountHolder, goodsList, gu, allianceCancelNo, alliance, req, overseasCancelBeforeShipmentYN);
                                logger.info("=================after allianceCancel" );

                                // 결제취소 결과를 확인하여 취소 실패 시 오류 메시지 남기기
                                if(null != rvo) {
                                    if(!CommonUtil.nvl(rvo.getCode()).contentEquals("")) {
                                        // 성공코드 200 뿐만아니라  설치상품이라서 반품불가(코드 400) 인 경우에도 실패 SR 남기지 않음
                                        // 700 사은품포한된 반품
                                        // 800 출고전 취소
                                        if(!"200".equals(String.valueOf(rvo.getCode()))
                                                && !"400".equals(String.valueOf(rvo.getCode()))
                                                && !"700".equals(String.valueOf(rvo.getCode()))
                                                && !"800".equals(String.valueOf(rvo.getCode()))) {
                                            changeRequest = new AllianceSaveCsSVO();

                                            StringBuilder cancelFailSb = new StringBuilder();
                                            cancelFailSb.append("[응대 불필요]");
                                            cancelFailSb.append("[K쇼핑 주문번호]").append(orderNo);

                                            // 20180122  취소/반품 실패 시 사유 남기던 것 안남기도록 주석처리(상담원들이 보는 내용인데 message  에 Exception 같은 시스템로그가 나오므로)
//                                          if(!StringUtil.isEmptyOrWhitespace(String.valueOf(resultMap.get("message")))) {
//                                              cancelFailSb.append(String.valueOf(resultMap.get("message")));
//                                          }
                                            changeRequest.setChangeContent(cancelFailSb.toString());
                                            String srGu = "";
                                            if(alliance.equals("GMARKET")){
                                                srGu = "95";
                                            }else if(alliance.equals("11ST")){
                                                srGu = "195";
                                            }else if(alliance.equals("AUCTION")){
                                                srGu = "295";
                                            }else if(alliance.equals("COUPANG")){
                                                srGu = "391";
                                            }else if(alliance.equals("WMP")){
                                                srGu = "491";
                                            }else if(alliance.equals("LOTTEON")){
                                                srGu = "595"; // 취소실패
                                            }else if(alliance.equals("CAFE24")){
                                                srGu = "695";
                                            }else if(alliance.equals("INTERPARK")){
                                                srGu = "795";
                                            }else if(alliance.equals("KDEAL")){
                                                srGu = "1193";
                                            }else if(alliance.equals("TMON")){
                                                srGu = "832";   //취소실패
                                            }else if(alliance.equals("SSG")){
                                                srGu = "995";   //취소실패
                                            }else if(alliance.equals("QUEENIT_API")){ //QUEENIT_API : 퀸잇 직접연동 추가
                                                srGu = "1093";   //취소실패
                                            }else if(alliance.equals("FSPLUS")){ //FSPLUS
                                                srGu = "1293";   //취소실패
                                            }else if(alliance.equals("HALFCLUB")){ //HALFCLUB
                                                srGu = "1393";   //취소실패
                                            }else if(alliance.equals("NAVER_DIR")){ //NAVER직연동
                                                srGu = "1493";   //취소실패
                                            }else if(alliance.equals("MADLAN")){
                                                srGu = "1593";
                                            }

                                            orderList = new ArrayList<AllianceCsOrderSVO>();
                                            for(AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                                                AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                                                csOrderSVO.setGoodsCode(vo.getGoodsCode());
                                                csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                                                orderList.add(csOrderSVO);
                                            }

                                            csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                        }
                                    }
                                }
                            } else {
                                logger.info("==============call allianceReturn  ");
                                rvo = newReturnService.allianceReturn(orderNo, custNo, receiverSeq, ip, wasName, serviceMode, insertId, goodsList, gu, orderRequest.getReturnType(),allianceCancelNo);
                                logger.info("==============after allianceReturn  ");

                                // 반품 신청이 완료된 경우 해당 정보를 CS로 남겨준다.
                                changeRequest = new AllianceSaveCsSVO();
                                StringBuilder returnSb = new StringBuilder();
                                String addr = orderRequest.getAddr1();
                                if(null != rvo) {
                                    if(!CommonUtil.nvl(rvo.getCode()).contentEquals("")) {
                                        // 설치상품/주문제작상품 인 경우
                                        if("400".equals(String.valueOf(rvo.getCode()))) {
                                            returnSb.append("[응대 불필요 : 설치상품/주문제작상품 반품 요청입니다. 반품 접수해 주세요]");
                                            returnSb.append("[K쇼핑 주문번호]").append(orderNo);
                                            if(!CommonUtil.nvl(addr).contentEquals("")) {
                                                returnSb.append("[회수 정보] : ").append(addr);
                                            }else{
                                                returnSb.append("[회수 정보] : 주문정보와 동일");
                                            }

                                            if(!CommonUtil.nvl(orderRequest.getReturnContent()).contentEquals("")) {
                                                returnSb.append("[반품 사유] : ").append(orderRequest.getReturnContent());
                                            }
                                            returnSb.append("[업체 과실일 경우, 배송료 차감해주셔야 합니다.]");
                                        }else if("700".equals(String.valueOf(rvo.getCode()))) {
                                            returnSb.append("[응대 불필요 : 사은품이 포함된 반품 요청입니다. 반품 접수가 필요한 주문입니다.]");
                                            returnSb.append("[K쇼핑 주문번호]").append(orderNo);
                                            if(!CommonUtil.nvl(addr).contentEquals("")) {
                                                returnSb.append("[회수 정보] : ").append(addr);
                                            }else{
                                                returnSb.append("[회수 정보] : 주문정보와 동일");
                                            }

                                            if(!CommonUtil.nvl(orderRequest.getReturnContent()).contentEquals("")) {
                                                returnSb.append("[반품 사유] : ").append(orderRequest.getReturnContent());
                                            }
                                            returnSb.append("[업체 과실일 경우, 배송료 차감해주셔야 합니다.]");
                                        }else{
                                            returnSb.append("[응대 불필요]");
                                            returnSb.append("[K쇼핑 주문번호]").append(orderNo);

                                            if(!CommonUtil.nvl(addr).contentEquals("")) {
                                                returnSb.append("[회수 정보] : ").append(addr);
                                            }else{
                                                returnSb.append("[회수 정보] : 주문정보와 동일");
                                            }

                                            if(!CommonUtil.nvl(orderRequest.getReturnContent()).contentEquals("")) {
                                                returnSb.append("[반품 사유] : ").append(orderRequest.getReturnContent());
                                            }
                                            returnSb.append("[업체 과실일 경우, 배송료 차감해주셔야 합니다.]");
                                        }
                                    }
                                }

                                changeRequest.setChangeContent(returnSb.toString());

                                String srGu = "";
                                if(alliance.equals("GMARKET")){
                                    srGu = "96";
                                }else if(alliance.equals("11ST")){
                                    srGu = "196";
                                }else if(alliance.equals("AUCTION")){
                                    srGu = "296";
                                }else if(alliance.equals("COUPANG")){
                                    srGu = "392";
                                }else if(alliance.equals("WMP")){
                                    srGu = "492";
                                }else if(alliance.equals("LOTTEON")){
                                    srGu = "596"; // 반품
                                }else if(alliance.equals("CAFE24")){
                                    srGu = "696";
                                }else if(alliance.equals("INTERPARK")){
                                    srGu = "796";
                                }else if(alliance.equals("KDEAL")){
                                    srGu = "1194";
                                }else if(alliance.equals("TMON")){
                                    srGu = "831";   //반품
                                }else if(alliance.equals("SSG")){
                                    srGu = "996";   //반품
                                }else if(alliance.equals("QUEENIT_API")){ //QUEENIT_API : 퀸잇 직접연동 추가
                                    srGu = "1094";   //반품
                                }else if(alliance.equals("FSPLUS")){ //FSPLUS
                                    srGu = "1294";   //반품
                                }else if(alliance.equals("HALFCLUB")){ //HALFCLUB
                                    srGu = "1394";   //반품
                                }else if(alliance.equals("NAVER_DIR")){ //NAVER직연동
                                    srGu = "1494";   //반품
                                }else if(alliance.equals("MADLAN")){
                                    srGu = "1594";
                                }

                                orderList = new ArrayList<AllianceCsOrderSVO>();
                                for(AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                                    AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                                    csOrderSVO.setGoodsCode(vo.getGoodsCode());
                                    csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                                    csOrderSVO.setOrderGSeq(vo.getOrderGSeq());
                                    orderList.add(csOrderSVO);
                                }

                                if("200".equals(String.valueOf(rvo.getCode()))
                                        && "3".equals(orderRequest.getReturnType())) { //해외몰 refund 반품 성공시 다른 제휴사와 다르게 sr 생성해야됨
                                    srGu = "691";   //refund반품
                                    csService.insertCsInfo(rvo.getOrderWSeq(), custNo, srGu, "", orderList, changeRequest, req);
                                } else {
                                    // 케이딜만 반품 CS 처리 후 상담일련번호 리턴
                                    // 케이딜은 해외몰 관련 반품 로직이 없는 것으로 판단되어 위에는 따로 작업안함
                                    if("KDEAL".equals(alliance) || "MADLAN".equals(alliance)) {
                                        AllianceSaveCsRVO allianceSaveCsRVO = csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                        rvo.setCounselSeq(allianceSaveCsRVO.getCounselSeq());
                                        csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                    } else {
                                        csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                    }
                                }
                                rvo.setResult("success");
                            }

                            // 2017.12.14
                            // 결제취소결과와 상관없이 CS 는 insert했으므로 result를 success 로 보낸다
                            // fail로 리턴하면 5분마다 계속호출하게됨
                            // 강치성대리요청

                            // resultMap.put("result", "success");

//                          if(!result) {
//                              // 결과가 false 인 경우 실패값 return
//                              resultMap.put("code", "204");
//                              resultMap.put("result", "fail");
//                              resultMap.put("message", "결제 취소에 실패하였습니다.");
//                          } else {
//                              // 결과가 성공인 경우 성공값 return
//                              resultMap.put("code", "200");
//                              resultMap.put("result", "success");
//                              resultMap.put("message", "결제 취소에 성공하였습니다.");
//                          }
                        } catch(Exception e) {
                            logger.info("Error cancel3 : " + e.toString());

                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage(e.toString());
                        }
                    }
                }
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("결제 취소/반품에 필요한 고객번호가 확인되지 않습니다.");

                try {
                    changeRequest = new AllianceSaveCsSVO();
                    changeRequest.setChangeContent(String.valueOf("결제취소/반품에 필요한 고객번호가 확인되지 않습니다."));
                    String srGu = "";
                    // 원래 1:1상담 - 기타 (60,160,260) 이었는데... 주문실패인데 1:1상담? 잘못들어가있는거임. 기타 - 취소실패(95,195,295,391) 로 바꿈
                    if(alliance.equals("GMARKET")){
                        srGu = "95";
                    }else if(alliance.equals("11ST")){
                        srGu = "195";
                    }else if(alliance.equals("AUCTION")){
                        srGu = "295";
                    }else if(alliance.equals("COUPANG")){
                        srGu = "391";
                    }else if(alliance.equals("WMP")){
                        srGu = "491";
                    }else if(alliance.equals("LOTTEON")){
                        srGu = "595"; // 취소실패? (주문취소실패?)
                    }else if(alliance.equals("CAFE24")){
                        srGu = "695";
                    }else if(alliance.equals("INTERPARK")){
                        srGu = "795";
                    }else if(alliance.equals("KDEAL")){
                        srGu = "1193";
                    }else if(alliance.equals("TMON")){
                        srGu = "832";   //취소실패
                    }else if(alliance.equals("SSG")){
                        srGu = "995";   //취소실패
                    }else if(alliance.equals("QUEENIT_API")){ //QUEENIT_API : 퀸잇 직접연동 추가
                        srGu = "1093";   //취소실패
                    }else if(alliance.equals("FSPLUS")){ //FSPLUS
                        srGu = "1293";   //취소실패
                    }else if(alliance.equals("HALFCLUB")){ //HALFCLUB
                        srGu = "1393";   //취소실패
                    }else if(alliance.equals("NAVER_DIR")){ //NAVER직연동
                        srGu = "1493";   //취소실패
                    }else if(alliance.equals("MADLAN")){
                        srGu = "1593";
                    }

                    orderList = new ArrayList<AllianceCsOrderSVO>();
                    for(AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                        AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                        csOrderSVO.setGoodsCode(vo.getGoodsCode());
                        csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                        orderList.add(csOrderSVO);
                    }

                    csService.insertCsInfo(orderNo, "", srGu, "", orderList, changeRequest, req);
                } catch(Exception e) {
                    logger.error("Error cancel4 : " + e.toString());
                }
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("결제 취소/반품에 필요한 주문번호가 없습니다.");

            try {
                AllianceSaveCsSVO changeRequest = new AllianceSaveCsSVO();
                changeRequest.setChangeContent(String.valueOf("결제 취소/반품에 필요한 주문번호가 없습니다."));
                String srGu = "";
                // 원래 1:1상담 - 기타 (60,160,260) 이었는데... 주문실패인데 1:1상담? 잘못들어가있는거임. 기타 - 취소실패(95,195,295,391) 로 바꿈
                if(alliance.equals("GMARKET")){
                    srGu = "95";
                }else if(alliance.equals("11ST")){
                    srGu = "195";
                }else if(alliance.equals("AUCTION")){
                    srGu = "295";
                }else if(alliance.equals("COUPANG")){
                    srGu = "391";
                }else if(alliance.equals("WMP")){
                    srGu = "491";
                }else if(alliance.equals("LOTTEON")){
                    srGu = "595"; // 취소실패? (주문취소실패?)
                }else if(alliance.equals("CAFE24")){
                    srGu = "695";
                }else if(alliance.equals("INTERPARK")){
                    srGu = "795";
                }else if(alliance.equals("KDEAL")){
                    srGu = "1193";
                }else if(alliance.equals("TMON")){
                    srGu = "832";   //취소실패
                }else if(alliance.equals("SSG")){
                    srGu = "995";   //취소실패
                }else if(alliance.equals("QUEENIT_API")){ //QUEENIT_API : 퀸잇 직접연동 추가
                    srGu = "1093";   //취소실패
                }else if(alliance.equals("FSPLUS")){ //FSPLUS
                    srGu = "1293";   //취소실패
                }else if(alliance.equals("HALFCLUB")){ //HALFCLUB
                    srGu = "1393";   //취소실패
                }else if(alliance.equals("NAVER_DIR")){ //NAVER직연동
                    srGu = "1493";   //취소실패
                }else if(alliance.equals("MADLAN")){
                    srGu = "1593";
                }

                orderList = new ArrayList<AllianceCsOrderSVO>();
                for(AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                    AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                    csOrderSVO.setGoodsCode(vo.getGoodsCode());
                    csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                    orderList.add(csOrderSVO);
                }

                csService.insertCsInfo("", "", srGu, "", orderList, changeRequest, req);
            } catch(Exception e) {
                logger.error("Error cancel5 : " + e.toString());
            }
        }
        logger.debug("========cancel end========");
        logger.debug("/cancel 결제취소 끝 >>> " + ConvertUtil.objectToJson(rvo));
        return rvo;
    }


    @ApiOperation(value = "이쿠폰 반품 API", notes = "이쿠폰 반품 API", response = AllianceCancelRVO.class)
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "이쿠폰 반품에 성공하였습니다.", response = AllianceCancelRVO.class)
    })
    @RequestMapping(value = "/api/{version}/returnECoupon", method = RequestMethod.POST)
    public AllianceCancelRVO returnECoupon (
            HttpServletRequest req
            , HttpServletResponse res
            , @PathVariable("version") String version
            , @RequestParam(value = "orderNo", required = true) String orderNo
            , @RequestParam(value = "gu", required = true) String gubun
            , @RequestParam(value = "alliance", required = false, defaultValue="GMARKET") String alliance
            , @Valid @RequestBody AllianceCancelRequestSVO orderRequest
    ) throws RestException {
        String gu = gubun;
        logger.debug("========returnECoupon start========");
        logger.debug("========orderNo : " + orderNo);
        logger.debug("========gu : " + gu);
        logger.debug("========alliance : " + alliance);
        AllianceCancelRVO rvo = new AllianceCancelRVO();

        logger.error("에러아님 전문 확인용/이쿠폰 반품 시작 >>> {} > {} > {} > {}", orderNo, gubun, alliance, ConvertUtil.objectToJson(orderRequest));

        List<AllianceCsOrderSVO> orderList = null;

        if (null != orderNo && !"".equals(orderNo)) {
            String custNo = "";
            List<Map<String, Object>> goodsInfo = new ArrayList<Map<String, Object>>();
            Map<String, Object> custNoMap = new HashMap<String, Object>();
            AllianceSaveCsSVO changeRequest = new AllianceSaveCsSVO();
            try {
                custNoMap = orderService.getCustNoForOrderNo(orderNo);
                goodsInfo = orderService.getOrderGoodsName(orderNo);
            } catch (Exception e) {
                logger.error("Error cancel1 : " + e.toString());

                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("고객번호를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());

                return rvo;
            }

            if (null != custNoMap && 0 < custNoMap.size()) {
                if ("200".equals(String.valueOf(custNoMap.get("code")))) {
                    custNo = String.valueOf(custNoMap.get("custNo"));

                    if (null != custNo && !"".equals(custNo) && !"fail".equals(String.valueOf(custNoMap.get("result")))) {


                        String ip = "";
                        String wasName = "";
                        String serviceMode = "";
                        String insertId = "";
                        List<AlliancePaySelectGoodsSVO> goodsList = new ArrayList<AlliancePaySelectGoodsSVO>();

                        ip = req.getRemoteAddr();
                        wasName = req.getServerName();
                        serviceMode = CodeConstants.CODE_SERVICEMODE;
                        insertId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;


                        // 취소를 위한 정보 인입 시 취소 대상 상품 리스트가 있을 경우에는 부분취소로 본다.
                        // 부분 취소가 아닌 경우에는 취소대상 리스트를 빈 값으로 보내면 된다.
                        if (null != orderRequest) {
                            goodsList = orderRequest.getOrderList();    // 객체에 주문하고자 하는 상품 리스트 세팅
                        }

                        // 결제 취소 요청 파라메터 확인
                        if (null != orderRequest) {
                            logger.info("================cancel param");
                            if (null != goodsList && 0 < goodsList.size()) {
                                for (int i = 0; i < goodsList.size(); i++) {
                                    logger.info("=====orderNo : " + orderNo);
                                    logger.info("=====gu : " + gu);
                                    logger.info("=====goodsCode" + i + " : " + goodsList.get(i).getGoodsCode());
                                    logger.info("=====goodsdtCode" + i + " : " + goodsList.get(i).getGoodsdtCode());
                                    logger.info("=====orderQty" + i + " : " + goodsList.get(i).getOrderQty());
                                    logger.info("=====orderGseq" + i + " : " + goodsList.get(i).getOrderGSeq());
                                    if (null != goodsList.get(i).getGifts() && 0 < goodsList.get(i).getGifts().size()) {
                                        for (int j = 0; j < goodsList.get(i).getGifts().size(); j++) {
                                            logger.info("=====giftGoodsCode" + j + " : " + goodsList.get(i).getGifts().get(j).getGiftGoodsCode());
                                            logger.info("=====giftGoodsdtCode" + j + " : " + goodsList.get(i).getGifts().get(j).getGiftGoodsdtCode());
                                            logger.info("=====promoNo" + j + " : " + goodsList.get(i).getGifts().get(j).getPromoNo());
                                        }
                                    }
                                }
                            }
                        }

                        try {

                            logger.info("==============call ECoupon allianceReturn  ");
                            rvo = allianceECouponReturnService.eCouponReturn(orderNo, custNo, ip, wasName, serviceMode, insertId, goodsList, gu, Optional.ofNullable(orderRequest).orElse(new AllianceCancelRequestSVO()).getReturnType());
                            logger.info("==============after ECoupon allianceReturn  ");

                            // 이쿠폰은 반품 완료까지 하는데 굳이 cs 남길 필요가 없을듯.
                        /*    changeRequest = new AllianceSaveCsSVO();
                            StringBuilder returnSb = new StringBuilder();
                            String addr = orderRequest.getAddr1();
                            if (null != rvo) {
                                if (!CommonUtil.nvl(rvo.getCode()).contentEquals("")) {
                                    // 설치상품/주문제작상품 인 경우
                                    returnSb.append("[응대 불필요]");
                                    returnSb.append("[K쇼핑 주문번호]").append(orderNo);

                                    if (!CommonUtil.nvl(addr).contentEquals("")) {
                                        returnSb.append("[회수 정보] : ").append(addr);
                                    } else {
                                        returnSb.append("[회수 정보] : 주문정보와 동일");
                                    }

                                    if (!CommonUtil.nvl(orderRequest.getReturnContent()).contentEquals("")) {
                                        returnSb.append("[반품 사유] : ").append(orderRequest.getReturnContent());
                                    }
                                    returnSb.append("[업체 과실일 경우, 배송료 차감해주셔야 합니다.]");
                                }
                            }

                            changeRequest.setChangeContent(returnSb.toString());

                            String srGu = "";
                            if (alliance.equals("MADLAN")) {
                                srGu = "1594";
                            }

                            orderList = new ArrayList<AllianceCsOrderSVO>();
                            for (AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                                AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                                csOrderSVO.setGoodsCode(vo.getGoodsCode());
                                csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                                csOrderSVO.setOrderGSeq(vo.getOrderGSeq());
                                orderList.add(csOrderSVO);
                            }

                            if ("200".equals(String.valueOf(rvo.getCode()))) { //해외몰 refund 반품 성공시 다른 제휴사와 다르게 sr 생성해야됨
                                srGu = "691";   //refund반품
                                csService.insertCsInfo(rvo.getOrderWSeq(), custNo, srGu, "", orderList, changeRequest, req);
                            } else {
                                if ("MADLAN".equals(alliance)) {
                                    AllianceSaveCsRVO allianceSaveCsRVO = csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                    rvo.setCounselSeq(allianceSaveCsRVO.getCounselSeq());
                                    csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                } else {
                                    csService.insertCsInfo(orderNo, custNo, srGu, "", orderList, changeRequest, req);
                                }
                            }*/
                            rvo.setResult("success");

                        } catch(Exception e){
                            logger.info("Error cancel3 : " + e.toString());

                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage(e.toString());
                        }
                    }
                }
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("이쿠폰 반품에 필요한 고객번호가 확인되지 않습니다.");

                try {
                    changeRequest = new AllianceSaveCsSVO();
                    changeRequest.setChangeContent(String.valueOf("이쿠폰 반품에 필요한 고객번호가 확인되지 않습니다."));
                    String srGu = "";
                    // 원래 1:1상담 - 기타 (60,160,260) 이었는데... 주문실패인데 1:1상담? 잘못들어가있는거임. 기타 - 취소실패(95,195,295,391) 로 바꿈
                    if (alliance.equals("MADLAN")) {
                        srGu = "1593";
                    }

                    orderList = new ArrayList<AllianceCsOrderSVO>();
                    for (AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                        AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                        csOrderSVO.setGoodsCode(vo.getGoodsCode());
                        csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                        orderList.add(csOrderSVO);
                    }

                    csService.insertCsInfo(orderNo, "", srGu, "", orderList, changeRequest, req);
                } catch (Exception e) {
                    logger.error("Error cancel4 : " + e.toString());
                }
            }
        } else {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("204");
            rvo.setResult("fail");
            rvo.setMessage("결제 취소/반품에 필요한 주문번호가 없습니다.");

            try {
                AllianceSaveCsSVO changeRequest = new AllianceSaveCsSVO();
                changeRequest.setChangeContent(String.valueOf("returnECoupon에 필요한 주문번호가 없습니다."));
                String srGu = "";
                // 원래 1:1상담 - 기타 (60,160,260) 이었는데... 주문실패인데 1:1상담? 잘못들어가있는거임. 기타 - 취소실패(95,195,295,391) 로 바꿈
                if (alliance.equals("MADLAN")) {
                    srGu = "1593";
                }

                orderList = new ArrayList<AllianceCsOrderSVO>();
                for (AlliancePaySelectGoodsSVO vo : orderRequest.getOrderList()) {
                    AllianceCsOrderSVO csOrderSVO = new AllianceCsOrderSVO();
                    csOrderSVO.setGoodsCode(vo.getGoodsCode());
                    csOrderSVO.setGoodsdtCode(vo.getGoodsdtCode());
                    orderList.add(csOrderSVO);
                }

                csService.insertCsInfo("", "", srGu, "", orderList, changeRequest, req);
            } catch (Exception e) {
                logger.error("Error cancel5 : " + e.toString());
            }
        }
        logger.debug("========returnECoupon end========");
        logger.debug("/returnECoupon 끝 >>> " + ConvertUtil.objectToJson(rvo));
        return rvo;
    }
}
