/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.dsp.api.controller;

import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodEncodingSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodSVO;
import com.kth.nkshop.emtc.dsp.api.service.VodService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * [class 설명]
 *
 * @author pecman
 * @since 2019. 2. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 7.    pecman        최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/vod")
@Api(value = "/vod", description = "동영상")
public class VodController extends DefaultAPIController {

    private static final Logger LOG = LoggerFactory.getLogger(VodController.class);
    
    @Autowired
	private VodService vodService;

	@ApiOperation(value = "동영상 인코딩 결과 수신", notes = "동영상 인코딩 결과 수신", response = RestResponse.class)
	@RequestMapping(value = "/vod-encoding-result", method = RequestMethod.POST)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록", response = RestResponse.class) })
	@ResponseBody
	public RestResponse<?> vodIncodingResult(@Valid @RequestBody ProductVodEncodingSVO productVodEncodingSVO, BindingResult bindingResult) throws RestException {

	    checkValidation(bindingResult);
	    
		String message = "";
		String code = "";
		String stat = productVodEncodingSVO.getSTAT();
		String webCug = productVodEncodingSVO.getWebCUG();
		String vodId = productVodEncodingSVO.getVOD_ID();
		String assetID = productVodEncodingSVO.getAsset_ID();
		
		LOG.info("productVodEncodingSVO.getSTAT(): " + productVodEncodingSVO.getSTAT());
		LOG.info("productVodEncodingSVO.getWebCUG(): " + productVodEncodingSVO.getWebCUG());
		LOG.info("productVodEncodingSVO.getVOD_ID(): " + productVodEncodingSVO.getVOD_ID());
		LOG.info("productVodEncodingSVO.getAsset_ID(): " + productVodEncodingSVO.getAsset_ID());
		LOG.info("productVodEncodingSVO.getEncodingType(): " + productVodEncodingSVO.getEncodingType());
		LOG.info("productVodEncodingSVO.getRESOLUTION(): " + productVodEncodingSVO.getRESOLUTION());
		/*
		 * "encodingType":"ENC" -> TV
		 * 
		 * "encodingType":"TCOM_MP4" -> 기존EMC
		 * 
		 * "encodingType":"TCOM_MP4HD" -> 새로생길고해상도 (EC?)
		 */
		
		String encodingType = productVodEncodingSVO.getEncodingType();

		if (StringUtil.isEmptyOrWhitespace(stat) || StringUtil.isEmptyOrWhitespace(vodId)) {
			code = "100001";
			message = "파라미터 오류.[STAT : " + stat + ", vodId : " + vodId + "]";
			return new RestResponse<>(code, message);
		} else {
			if ("6".equals(stat)) {
				List<ProductVodSVO> insertData = new ArrayList<ProductVodSVO>();
				String inType = vodId.substring(0, 1);
				int rowCnt = 0;

				/*
				 * 고해상도 동영상 매핑작업 추가
				 * 
				 * stat 이 6일때도 던지고 7일때로 던지는데 EMC는 6일때 insert 하고있고 TV는 7일때 insert 하고있었음 그렇게 하고있던
				 * 히스토리가 있기는 하지만 encodingType 으로 구분하는게 맞으므로 encodingType 로 구붙처리하도록 변경한다. 기존 로그를 보니
				 * stat:7일때는 encodingType:"" 으로 넘어오고있음 그래서 stat:6 일 때 처리하도록 세팅함. stat = 6 일 경우
				 * "encodingType":"ENC" : TV "encodingType":"TCOM_MP4" : 기존 EC MC -> MC
				 * "encodingType":"TCOM_MP4HD" : 새로생길고해상도 EC
				 * 
				 */
				
				if ("X".equals(inType)) {

					/*
					 * "encodingType":"ENC" -> TV
					 * 
					 * "encodingType":"TCOM_MP4" -> 기존EMC
					 * 
					 * "encodingType":"TCOM_MP4HD" -> 새로생길고해상도 (EC?)
					 */
		
					if (encodingType.equals("ENC")) { // TV

						if (StringUtil.isEmptyOrWhitespace(assetID)) {
							code = "100001";
							message = "파라미터 오류.[assetID : " + assetID + "]";
							return new RestResponse<>(code, message);
						} else {

							ProductVodSVO ots = new ProductVodSVO();
							ots.setPrdId(vodId.substring(1, 7));
							ots.setPrfrRn(1);
							ots.setVodSeq(1);
							if(vodId.substring(7, 8).equals("S")) {
								ots.setOrdMdaTpCd("96");
							} else {
							    ots.setOrdMdaTpCd("46");
							}
							ots.setVodUrlAddr(assetID);
							ots.setInstprId("20100759");
							ots.setMdfprId("20100759");
							ots.setMdaCd("TV01");
							insertData.add(ots);

							ProductVodSVO otv = new ProductVodSVO();
							otv.setPrdId(vodId.substring(1, 7));
							otv.setPrfrRn(2);
							otv.setVodSeq(2);
							if(vodId.substring(7, 8).equals("S")) {
								otv.setOrdMdaTpCd("96");
							} else {
								otv.setOrdMdaTpCd("46");
							}
							otv.setVodUrlAddr(assetID);
							otv.setInstprId("20100759");
							otv.setMdfprId("20100759");
							otv.setMdaCd("TV02");
							insertData.add(otv);
						}
					} else if (encodingType.equals("TCOM_MP4")) { // 기존EMC (저해상도) -> MC
						//if (StringUtil.isEmptyOrWhitespace(webCug)) {
							//code = "100001";
							//message = "파라미터 오류.[webCug : " + webCug + "]";
							//return new RestResponse<>(code, message);
						//} else {
					                if(null != webCug && !"".equals(webCug)) {
							    webCug = webCug.replace(".ts", ".mp4");
					                }
							// 동영상 업로드
							ProductVodSVO mo = new ProductVodSVO();
							mo.setPrdId(vodId.substring(1, 7));
							mo.setPrfrRn(4);
							mo.setVodSeq(4);
							if(vodId.substring(7, 8).equals("S")) {
								mo.setOrdMdaTpCd("92");
							} else {
							    mo.setOrdMdaTpCd("62");
							}
							mo.setVodUrlAddr(webCug);
							mo.setInstprId("20100759");
							mo.setMdfprId("20100759");
							mo.setMdaCd("MC01");
							insertData.add(mo);
						//}
					} else if (encodingType.equals("TCOM_MP4HD")) { // 고해상도 (EC)
						//if (StringUtil.isEmptyOrWhitespace(webCug)) {
							//code = "100001";
							//message = "파라미터 오류.[webCug : " + webCug + "]";
							//return new RestResponse<>(code, message);
						//} else {
					                if(null != webCug && !"".equals(webCug)) {
							    webCug = webCug.replace(".ts", ".mp4");
					                }
							// 동영상 업로드
							ProductVodSVO pc = new ProductVodSVO();
							pc.setPrdId(vodId.substring(1, 7));
							pc.setPrfrRn(3);
							pc.setVodSeq(3);
							if(vodId.substring(7, 8).equals("S")) {
								pc.setOrdMdaTpCd("91");
							} else {
							    pc.setOrdMdaTpCd("61");
							}
							pc.setVodUrlAddr(webCug);
							pc.setInstprId("20100759");
							pc.setMdfprId("20100759");
							pc.setMdaCd("EC01");
							insertData.add(pc);
						//}
					}
				} else {

					/*
					 * "encodingType":"ENC" -> TV
					 * 
					 * "encodingType":"TCOM_MP4" -> 기존EMC
					 * 
					 * "encodingType":"TCOM_MP4HD" -> 새로생길고해상도 (EC?)
					 */
		
					if (encodingType.equals("ENC")) { // TV
						if (StringUtil.isEmptyOrWhitespace(assetID)) {
							code = "100001";
							message = "파라미터 오류.[assetID : " + assetID + "]";
							return new RestResponse<>(code, message);
						} else {
							// 동영상제작 업로드
							ProductVodSVO ots = new ProductVodSVO();
							ots.setPrdId(vodId.substring(1, 7));
							ots.setPrfrRn(1);
							ots.setVodSeq(1);
							if(vodId.substring(7, 8).equals("S")) {
								ots.setOrdMdaTpCd("96");
							} else {
							    ots.setOrdMdaTpCd("46");
							}
							ots.setMdaCd("TV01");
							rowCnt = vodService.checkUploadFile(ots);
							if (rowCnt < 1) {
								ots.setVodUrlAddr(assetID);
								ots.setInstprId("20100759");
								ots.setMdfprId("20100759");
								insertData.add(ots);
							}

							ProductVodSVO otv = new ProductVodSVO();
							otv.setPrdId(vodId.substring(1, 7));
							otv.setPrfrRn(2);
							otv.setVodSeq(2);
							if(vodId.substring(7, 8).equals("S")) {
								otv.setOrdMdaTpCd("96");
							} else {
							    otv.setOrdMdaTpCd("46");
							}
							otv.setMdaCd("TV02");
							rowCnt = vodService.checkUploadFile(otv);
							if (rowCnt < 1) {
								otv.setVodUrlAddr(assetID);
								otv.setInstprId("20100759");
								otv.setMdfprId("20100759");
								insertData.add(otv);
							}
						}
					} else if (encodingType.equals("TCOM_MP4")) { // 기존EMC (저해상도) -> MC
						//if (StringUtil.isEmptyOrWhitespace(webCug)) {
							//code = "100001";
							//message = "파라미터 오류.[webCug : " + webCug + "]";
							//return new RestResponse<>(code, message);
						//} else {
					                if(null != webCug && !"".equals(webCug)) {
							    webCug = webCug.replace(".ts", ".mp4");
					                }
							// 동영상제작 업로드
							ProductVodSVO mo = new ProductVodSVO();
							mo.setPrdId(vodId.substring(1, 7));
							mo.setPrfrRn(4);
							mo.setVodSeq(4);
							if(vodId.substring(7, 8).equals("S")) {
								mo.setOrdMdaTpCd("92");
							} else {
							    mo.setOrdMdaTpCd("62");
							}
							mo.setMdaCd("MC01");
							rowCnt = vodService.checkUploadFile(mo);
							if (rowCnt < 1) {
								mo.setVodUrlAddr(webCug);
								mo.setInstprId("20100759");
								mo.setMdfprId("20100759");
								insertData.add(mo);
							}
						//}
					} else if (encodingType.equals("TCOM_MP4HD")) { // 고해상도 (EC)
						//if (StringUtil.isEmptyOrWhitespace(webCug)) {
							//code = "100001";
							//message = "파라미터 오류.[webCug : " + webCug + "]";
							//return new RestResponse<>(code, message);
						//} else {
					                if(null != webCug && !"".equals(webCug)) {
							    webCug = webCug.replace(".ts", ".mp4");
					                }
							// 동영상제작 업로드
							ProductVodSVO pc = new ProductVodSVO();
							pc.setPrdId(vodId.substring(1, 7));
							pc.setPrfrRn(3);
							pc.setVodSeq(3);
							if(vodId.substring(7, 8).equals("S")) {
								pc.setOrdMdaTpCd("91");
							} else {
							    pc.setOrdMdaTpCd("61");
							}
							pc.setMdaCd("EC01");
							rowCnt = vodService.checkUploadFile(pc);
							if (rowCnt < 1) {
								pc.setVodUrlAddr(webCug);
								pc.setInstprId("20100759");
								pc.setMdfprId("20100759");
								insertData.add(pc);
							}
						//}
					}
				}

				if (null != insertData && 0 < insertData.size()) {
					try {
						vodService.insertGoodsVod(insertData);
						code = "0";
						message = "저장 성공";
					} catch (Exception e) {
						code = "100003";
						message = "저장 중 오류가 발생하였습니다. 로그를 확인해 주세요.[" + e.getCause() + "]";
					}
				} else {
					code = "100004";
					message = "기 등록된 내역이 있습니다.";
				}
			} else {
				code = "100002";
				message = "STAT 6일 경우만 처리한다.[STAT : " + stat + "]";
			}
		}
		
		return new RestResponse<>(code, message);
	}

	@ApiOperation(value = "", notes = "", response = String.class)
	@RequestMapping(value = "/vod-images", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ApiResponses({ @ApiResponse(code = 200, message = "결과목록") })
	@ResponseBody
	public String vodImages(@RequestParam(value = "goodsCode", required = false) String goodsCode,
			@RequestParam(value = "entpCode", required = false) String entpCode,
			@RequestParam(value = "trNo", required = false) String trNo) {
		StringBuilder sb = new StringBuilder();
		sb.append("http://kth.studio.vink.co.kr/encode");
		sb.append("?entpCode=");
		sb.append(StringUtil.isEmptyOrWhitespace(entpCode) ? "" : entpCode);
		sb.append("&goodsCode=");
		sb.append(StringUtil.isEmptyOrWhitespace(goodsCode) ? "" : goodsCode);
		sb.append("&TRNO=");
		sb.append(StringUtil.isEmptyOrWhitespace(trNo) ? "" : trNo);
		return "redirect:" + sb.toString();
	}
}
