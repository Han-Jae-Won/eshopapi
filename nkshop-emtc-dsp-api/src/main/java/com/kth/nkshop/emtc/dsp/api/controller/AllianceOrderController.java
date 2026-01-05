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

package com.kth.nkshop.emtc.dsp.api.controller;

import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.dsp.api.service.AllianceOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/order")
public class AllianceOrderController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(AllianceOrderController.class);

    @Autowired
    private AllianceOrderService allianceOrderService;

    @RequestMapping(value = "/link/{alliance}/{allOrdNo}", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<List<AllianceOrderLinkRVO>> getOrderLinkInfo(@PathVariable("alliance") String alliance, @PathVariable("allOrdNo") String allOrdNo) {
        RestResponse<List<AllianceOrderLinkRVO>> restResponse = new RestResponse<>();

        switch (alliance) {
            case CodeConstants.CODE_AUCTION_MEDIACODE:
                alliance = "AUCTION2";
                break;
            case CodeConstants.CODE_GMARKET_MEDIACODE:
                alliance = "GMARKET2";
                break;
            case CodeConstants.CODE_11ST_MEDIACODE:
                alliance = "ST11";
                break;
            case CodeConstants.CODE_COUPANG_MEDIACODE:
                alliance = "COUPANG";
                break;
            case CodeConstants.CODE_WEMAKEPRICE_MEDIACODE:
                alliance = "WMP";
                break;
            case CodeConstants.CODE_LOTTEON_MEDIACODE:
                alliance = "LOTTEON";
                break;
            case CodeConstants.CODE_INTERPARK_MEDIACODE:
                alliance = "INTERPARK";
                break;
            case CodeConstants.CODE_TMON_MEDIACODE:
                alliance = "TMON";
                break;
            case CodeConstants.CODE_SSG_MEDIACODE:
                alliance = "SSG";
                break;
            case CodeConstants.CODE_QUEENIT_MEDIACODE:
                alliance = "QUEENIT";
                break;
            case CodeConstants.CODE_KDEAL_MEDIACODE:
                alliance = "KDEAL";
                break;
            case CodeConstants.CODE_MADLAN_MEDIACODE:
                alliance = "MADLAN";
                break;
            case CodeConstants.CODE_BENEPIA_MEDIACODE:
                alliance = "BENEPIA";
                break;
            case CodeConstants.CODE_TOSS_MEDIACODE:
                alliance = "TOSS";
                break;
            case CodeConstants.CODE_HALFCLUB_MEDIACODE:
                alliance = "HALFCLUB";
                break;
            case CodeConstants.CODE_FSPLUS_MEDIACODE:
                alliance = "FSPLUS";
                break;
            case CodeConstants.CODE_NAVER_DIR_MEDIACODE:
                alliance = "NAVER";
                break;
            default:
                alliance = null;
        }

        if (alliance == null) {
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("매체코드가 유효하지 않습니다.");
            return restResponse;
        }

        AllianceOrderLinkSVO svo = new AllianceOrderLinkSVO();
        svo.setAlliance(alliance);
        svo.setAllOrdNo(allOrdNo);

        List<AllianceOrderLinkRVO> orderLink = allianceOrderService.getOrderLink(svo);
        List<AllianceOrderLinkHistoryRVO> orderLinkHistoryList = null;

        // 24.11.21 조회된 주문번호가 한개일 때는 기존과 동일한 로직적용
        // 조회된 주문번호가 2개이상일 때는 ROW를 클릭하여 데이터 조회하는 것으로 변경하여 히스토리 조회 안함
        if(orderLink != null && orderLink.size() == 1) {
            svo.setOrdId(orderLink.get(0).getOrdId());
            svo.setOrdSeq(orderLink.get(0).getOrdSeq());
            orderLinkHistoryList = allianceOrderService.getOrderLinkHistoryList(svo);
        }

        // 이베이의 경우, 1.0, 2.0 이 같은 미디어 코드(MC51, MC52)를 사용하기 때문에 1.0 / 2.0 구분을 못해서
        // 2.0 조회 결과가 없으면 1.0 조회를 시도한다.
        if ((orderLink == null || orderLink.isEmpty()) && (orderLinkHistoryList == null || orderLinkHistoryList.isEmpty())) {
            if ("GMARKET2".equals(svo.getAlliance()) || "AUCTION2".equals(svo.getAlliance())) {

                if ("GMARKET2".equals(svo.getAlliance())) {
                    svo.setAlliance("GMARKET");
                } else {
                    svo.setAlliance("AUCTION");
                }

                orderLink = allianceOrderService.getOrderLink(svo);
                if (orderLink != null && orderLink.size() == 1) {
                    svo.setOrdId(orderLink.get(0).getOrdId());
                    svo.setOrdSeq(orderLink.get(0).getOrdSeq());
                    orderLinkHistoryList = allianceOrderService.getOrderLinkHistoryList(svo);
                }
            }
        }

        if (orderLink != null && !orderLink.isEmpty()) {
            if(orderLink.size() == 1) {
                orderLink.get(0).setHistory(orderLinkHistoryList);
            }
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(orderLink);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("주문연계정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

    // 24.11.22 연게주문 팝업 > GRID.ROW 클릭 시 호출
    @RequestMapping(value = "/link/{alliance}/{orderNo}/{allOrdNo}", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<AllianceOrderLinkDetailRVO> getOrderLinkDetailInfo(@PathVariable("alliance") String alliance, @PathVariable("orderNo") String orderNo, @PathVariable("allOrdNo") String allOrdNo) {
        RestResponse<AllianceOrderLinkDetailRVO> restResponse = new RestResponse<>();

        if(alliance == null){
            restResponse.setResultCode(HttpStatus.BAD_REQUEST.toString());
            restResponse.setResultMessage("매체코드가 유효하지 않습니다.");
            return restResponse;
        }

        AllianceOrderLinkSVO svo = new AllianceOrderLinkSVO();
        svo.setAlliance(alliance);
        svo.setAllOrdNo(allOrdNo);
        svo.setOrdId(orderNo);

        // 제휴몰 주문번호 + K쇼핑 주문번호를 통하여 조회
        AllianceOrderLinkDetailRVO orderLink = allianceOrderService.getOrderLinkDetail(svo);
        List<AllianceOrderLinkHistoryRVO> orderLinkHistoryList = null;

        // 이베이의 경우, 1.0, 2.0 이 같은 미디어 코드(MC51, MC52)를 사용하기 때문에 1.0 / 2.0 구분을 못해서
        // 2.0 조회 결과가 없으면 1.0 조회를 시도한다.
        if (orderLink == null && ("AUCTION2".equals(svo.getAlliance()) || "GMARKET2".equals(svo.getAlliance()))) {
            if ("GMARKET2".equals(svo.getAlliance())) {
                svo.setAlliance("GMARKET");
            } else {
                svo.setAlliance("AUCTION");
            }

            orderLink = allianceOrderService.getOrderLinkDetail(svo);
        }

        if(orderLink != null) {
            svo.setOrdSeq(orderLink.getOrdSeq());
            // 기존사용하였던 히스토리 로직 사용
            orderLinkHistoryList = allianceOrderService.getOrderLinkHistoryList(svo);
            orderLink.setHistory(orderLinkHistoryList);
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(orderLink);
        }else{
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("주문연계정보가 존재하지 않습니다.");
        }

        return restResponse;
    }

}