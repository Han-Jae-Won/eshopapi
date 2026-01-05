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

import com.kth.nkshop.emtc.domain.alliance.*;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.dsp.api.service.AllianceGoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import java.util.List;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 7.    seo9093        최초작성
 *      </pre>
 */
@RestController
@RequestMapping(value = "/goods")
@Api(value = "/goods", description = "제휴 상품 API")
public class AllianceGoodsController extends DefaultAPIController {

    private static final Logger logger = LoggerFactory.getLogger(AllianceGoodsController.class);
    
    @Autowired
    private AllianceGoodsService allianceGoodsService;

    @RequestMapping(value = "/api/deploy", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<String> deploy() {
        RestResponse<String> restResponse = new RestResponse<>();
        restResponse.setResult(HttpStatus.OK, "20251210");
        return restResponse;
    }
    
    /**
     * <pre>
     * 1. 개요 : 상품 상세정보 API
     * 2. 처리내용 : 상품코드로 요청 시 해당 상품의 상세정보를 return 한다.
     * </pre>
     *  
     * @param version
     * @param prdId
     * @return AllianceGoodsInfoRVO
     * @throws RestException
     */
    @ApiOperation(value = "상품정보 조회 API", notes = "상품정보 조회 합니다.", response = AllianceGoodsInfoRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "상품정보 조회에 성공하였습니다.", response = AllianceGoodsInfoRVO.class)
    })
    @Deprecated
    @RequestMapping(value = "/api/{version}/goodsInfo", method = RequestMethod.GET)
    @ResponseBody
    public AllianceGoodsInfoRVO getGoodsInfo(
              @PathVariable("version") String version
            , @RequestParam(value = "goodsCode", required = true) String prdId
            ) throws RestException {
        AllianceGoodsInfoRVO rvo = new AllianceGoodsInfoRVO();
        
        if(!CommonUtil.nvl(prdId).contentEquals("")) {
            try {
                rvo = allianceGoodsService.getGoodsInfo(prdId);
            } catch(Exception e) {
                logger.error("Error : 상품정보 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("상품정보 조회에 실패하였습니다.");
                rvo.setInfo(null);
                return rvo;
            }
        } else {
            // 상품코드 없음
            logger.info("상품정보 조회를 위한 상품코드가 없습니다.");
            rvo.setCode("300");
            rvo.setResult("fail");
            rvo.setMessage("상품정보 조회를 위한 상품코드가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }
    
    /**
     * <pre>
     * 1. 개요 : 상품 재고수량 확인용 API
     * 2. 처리내용 : 상품코드로 요청 시 해당 상품의 재고수량을 return 한다.
     * </pre>
     * 
     * @Methoe Name : orderAbleQty
     * @param version : api 버전
     * @param prdId : 상품코드
     * @return AllianceGoodsAbleQtyRVO
     */
    @ApiOperation(value = "재고수량 API", notes = "재고수량 API", response = AllianceGoodsAbleQtyRVO.class)
    @ApiResponses({
        @ApiResponse(code = 200, message = "재고수량 조회에 성공하였습니다.", response = AllianceGoodsAbleQtyRVO.class)
    })
    @RequestMapping(value = "/api/{version}/orderAbleQty", method = RequestMethod.GET)
    @ResponseBody
    public AllianceGoodsAbleQtyRVO orderAbleQty(
              @PathVariable("version") String version
            , @RequestParam(value = "goodsCode", required = true) String prdId
            , @RequestParam(value = "alliance", required = false, defaultValue="") String alliance
            ) throws RestException {
        AllianceGoodsAbleQtyRVO rvo = new AllianceGoodsAbleQtyRVO();
        
        if(!"".equals(version) && null != version) {
            if("1.0".equals(version)) {
                if(!CommonUtil.nvl(prdId).contentEquals("")) {
                    
                    try {
                        rvo = allianceGoodsService.getOrderAbleQty(prdId, alliance);
                        
                    } catch(Exception e) {
                        logger.error("Error : 재고수량 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                        rvo.setCode("204");
                        rvo.setResult("fail");
                        rvo.setMessage("재고수량 조회에 실패하였습니다.");
                        rvo.setInfo(null);
                    }

                } else {
                    logger.info("재고수량 조회를 위한 상품코드가 없습니다.");
                    rvo.setCode("300");
                    rvo.setResult("fail");
                    rvo.setMessage("재고수량 조회를 위한 상품코드가 없습니다.");
                    rvo.setInfo(null);
                }
            } else {
                logger.info("API 버전 정보가 잘못되었습니다.");
                rvo.setCode("400");
                rvo.setResult("fail");
                rvo.setMessage("API 버전 정보가 잘못되었습니다.");
                rvo.setInfo(null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }


    @RequestMapping(value = "/api/{alliance}/products/{productId}/availability", method = RequestMethod.GET)
    @ResponseBody
    public RestResponse<AllianceGoodsAbleQtyRVO> getProductAvailability(
            @PathVariable("alliance") String alliance,
            @PathVariable("productId") String productId) throws RestException {
        RestResponse<AllianceGoodsAbleQtyRVO> restResponse = new RestResponse<>();

        AllianceGoodsAbleQtyRVO result = allianceGoodsService.getProductAvailability(alliance, productId);

        if (result.getInfo() != null && result.getInfo().size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(result);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("재고가 없습니다.");
            return restResponse;
        }

        return restResponse;
    }


    /**
     * <pre>
     * 1. 개요 : 출고지, 회수 조회 API
     * 2. 처리내용 : 상품의 출고지, 회수지를 리턴한다 
     * </pre>
     * 
     * @Methoe Name : getEnteuser
     * @param version : api 버전
     * @param allYn : 전체 조회 여부
     * @param bdmnYn : 건물관리번호 조회 여부
     * @param startRow : 시작일
     * @param endRow : 종료일
     * @return
     */
    @ApiOperation(value = "출고지, 회수지 조회 API(전체업체(전체기간) OR 최근변경분)",
            notes = "출고지/회수지 조회 API. allYn:Y(전체)/N(최근하루변경분)(default:N) startRow:전체조회시 시작로우(default:0) endRow:전체조회시마지막로우(default:0) ", 
            response = AllianceGoodsEnteuserRVO.class)
    @ApiResponses(value = {
            @ApiResponse(code = 200,
                    message = "출고/회수지 조회에 성공하였습니다.", response = AllianceGoodsEnteuserRVO.class)}
    )
    @RequestMapping(value  = "/api/{version}/getEntpuser", method =  RequestMethod.GET)
    public AllianceGoodsEnteuserRVO getEnteuser(
              @PathVariable("version") String version
            , @RequestParam(value = "allYn", required = false, defaultValue = "N") String allYn
            , @RequestParam(value = "bdmnYn", required = false, defaultValue = "N") String bdmnYn
            , @RequestParam(value = "startRow", required = false, defaultValue = "0") String startRow
            , @RequestParam(value = "endRow", required = false, defaultValue = "0") String endRow
            ) throws RestException {
        AllianceGoodsEnteuserRVO rvo = new AllianceGoodsEnteuserRVO();
        
        if(!CommonUtil.nvl(version).contentEquals("")) {
            try {
                rvo = allianceGoodsService.getEntpuser(allYn, bdmnYn, startRow, endRow);
            } catch(Exception e) {
                logger.error("Error : 출고지/회수지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("업체별 출고지/회수지 조회에 실패하였습니다.");
                rvo.setInfo(null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }
    
    /**
     * <pre>
     * 1. 개요 : 출고지, 회수지 개별 조회 API
     * 2. 처리내용 : 업체별 출고지, 회수지를 리턴한다 
     * </pre>
     * 
     * @Methoe Name : getEnteuserByCode
     * @param version : api 버전
     * @param dlrId : 업체번호
     * @param entpManSeq : 업체담당자순번
     * @param bdmnYn : 건물관리번호 조회 여부
     * @return
     */
    @ApiOperation(value = "(업체개별) 출고지, 회수지 조회 API",
            notes = "(업체개별) 출고지/회수지 조회 API. entpCode:업체번호  entpManSeq:업체담당자순번 ",
            response = AllianceGoodsEnteuserRVO.class)
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "업체 출고/회수지 조회에 성공하였습니다.", response = AllianceGoodsEnteuserRVO.class)}
    )
    @Deprecated
    @RequestMapping(value  = "/api/{version}/getEnteuserByCode", method =  RequestMethod.GET)
    public AllianceGoodsEnteuserRVO getEnteuserByCode(
              @PathVariable("version") String version
            , @RequestParam(value = "entpCode", required = true) String dlrId
            , @RequestParam(value = "entpManSeq", required = false) String entpManSeq
            , @RequestParam(value = "bdmnYn", required = false, defaultValue = "N") String bdmnYn
            ) throws RestException {
        AllianceGoodsEnteuserRVO rvo = new AllianceGoodsEnteuserRVO();
        
        if(!CommonUtil.nvl(version).contentEquals("")) {
            try {
                rvo = allianceGoodsService.getEntpuserByCode(dlrId, entpManSeq, bdmnYn);
            } catch(Exception e) {
                logger.error("Error : 업체별 출고지/회수지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("업체별 출고지/회수지 조회에 실패하였습니다.");
                rvo.setInfo(null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }

    @RequestMapping(value  = "/api/shippingReturnCenters/day", method =  RequestMethod.GET)
    public RestResponse<List<AllianceSearchGoodsEnteuserRVO>> getShippingReturnCenterDay() {
        RestResponse<List<AllianceSearchGoodsEnteuserRVO>> restResponse = new RestResponse<>();

        List<AllianceSearchGoodsEnteuserRVO> result = allianceGoodsService.getShippingReturnCenterDay();
        if (result != null && result.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(result);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("출고지/회수지 정보가 존재하지 않습니다.");
            return restResponse;
        }

        return restResponse;
    }

    /**
     * <pre>
     * 1. 개요 : 출고지, 회수지 개별 조회 API
     * 2. 처리내용 : 업체별 출고지, 회수지를 리턴한다
     * </pre>
     *
     * @Methoe Name : getShippingReturnCenter
     * @param dlrId : 업체번호
     * @param sharCrrSeq : 출고지업체담당자순번
     * @param rtarCrrSeq : 회수지업체담당자순번
     * @return
     */
    @RequestMapping(value  = "/api/shippingReturnCenters/{dlrId}", method =  RequestMethod.GET)
    public RestResponse<List<AllianceSearchGoodsEnteuserRVO>> getShippingReturnCenter(
            @PathVariable("dlrId") String dlrId,
            @RequestParam(value = "sharCrrSeq", required = false) String sharCrrSeq,
            @RequestParam(value = "rtarCrrSeq", required = false) String rtarCrrSeq
    ) {
        RestResponse<List<AllianceSearchGoodsEnteuserRVO>> restResponse = new RestResponse<>();

        List<AllianceSearchGoodsEnteuserRVO> result = allianceGoodsService.getShippingReturnCenter(dlrId, sharCrrSeq, rtarCrrSeq);

        if (result != null && result.size() > 0) {
            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");
            restResponse.setData(result);
        } else {
            restResponse.setResultCode(HttpStatus.NOT_FOUND.toString());
            restResponse.setResultMessage("출고지/회수지 정보가 존재하지 않습니다.");
            return restResponse;
        }

        return restResponse;
    }
    
    /**
     * <pre>
     * 1. 개요 : 방송 편성표 조회 API
     * 2. 처리내용 : 시작일, 종료일로 방송 편성표 조회 처리
     * </pre>
     * 
     * @Methoe Name : broadCastSchedule
     * @param version : api 버전
     * @param sDate : 시작일
     * @param eDate : 종료일
     * @return
     */
    @ApiOperation(value = "편성표조회 API",
            notes = "편성표조회 API"
            )
    @ApiResponses(value = {
            @ApiResponse(code = 200,
                    message = "편성표 조회에 성공하였습니다.")}
    )
    @RequestMapping(value  = "/api/{version}/broadCastSchedule", method =  RequestMethod.GET)
    public AllianceBroadCastScheduleRVO broadCastSchedule(
              @PathVariable("version") String version
            , @RequestParam(value = "sDate", required = true) String sDate
            , @RequestParam(value = "eDate", required = true) String eDate
            ) throws RestException {
        AllianceBroadCastScheduleRVO rvo = new AllianceBroadCastScheduleRVO();
        
        if(!CommonUtil.nvl(version).contentEquals("")) {
            if(!CommonUtil.nvl(sDate).contentEquals("")) {
                if(!CommonUtil.nvl(eDate).contentEquals("")) {
                    try {
                        rvo = allianceGoodsService.getBroadCastSchedule(sDate, eDate);
                    } catch(Exception e) {
                        logger.error("Error : 편성표정보 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                        rvo.setCode("204");
                        rvo.setResult("fail");
                        rvo.setMessage("편성표 조회에 실패하였습니다.");
                        rvo.setInfo(null);
                    }
                } else {
                    logger.info("편성표 조회를 위한 종료일 정보가 없습니다.");
                    rvo.setCode("300");
                    rvo.setResult("fail");
                    rvo.setMessage("편성표 조회를 위한 종료일 정보가 없습니다.");
                    rvo.setInfo(null);
                }
            } else {
                logger.info("편성표 조회를 위한 시작일 정보가 없습니다.");
                rvo.setCode("300");
                rvo.setResult("fail");
                rvo.setMessage("편성표 조회를 위한 시작일 정보가 없습니다.");
                rvo.setInfo(null);
            }
        } else {
            logger.info("API 버전 정보가 없습니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("API 버전 정보가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }
    
}
