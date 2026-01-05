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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.kth.nkshop.emtc.dsp.api.dao.dspdb.AllianceGoodsDspDbMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.ConvertUtil;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emtc.domain.alliance.AllianceBroadCastScheduleInfoRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceBroadCastScheduleRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceGoodsAbleQtyRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceGoodsEnteuserRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceGoodsInfoRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsAbleQtyRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsEnteuserRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchGoodsInfoRVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrRVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrSVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionTargetSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.AllianceGoodsMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.AllianceGoodsService;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */
@Service
public class AllianceGoodsServiceImpl implements AllianceGoodsService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllianceGoodsService.class);
    
    @Autowired
    private AllianceGoodsMainDbMapper allianceGoodsMainDbMapper;

    @Autowired
    private AllianceGoodsDspDbMapper allianceGoodsDspDbMapper;
    
    @Autowired
    private RestUtil restUtil;
    
    @Value("${emtc.gateway.url}")
    private String emtcGWUrl;
    
    @Value("${api.display.url}")
    private String apiDpUrl;
    
    @Autowired
    PromotionService promotionService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public AllianceGoodsInfoRVO getGoodsInfo(String prdId) throws RestException {
        AllianceGoodsInfoRVO rvo = new AllianceGoodsInfoRVO();
        List<AllianceSearchGoodsInfoRVO> infoList = new ArrayList<AllianceSearchGoodsInfoRVO>();
        
        if(!CommonUtil.nvl(prdId).contentEquals("")) {
            try {
                infoList = allianceGoodsMainDbMapper.getGoodsInfo(prdId);
                
                if(!CommonUtil.nvl(infoList).contentEquals("")) {
                    for(AllianceSearchGoodsInfoRVO vo:infoList) {
                        String describeExt = "";
                        if(vo.getDescribeExt() != null){
                            describeExt = vo.getDescribeExt().replaceAll("&amp;", "&")
                                    .replaceAll("&lt;", "<")
                                    .replaceAll("&gt;", ">")
                                    .replaceAll("&quot;", "\"")
                                    .replaceAll("&#39;", "'");
                            
                            // logger.info("describeExt : {}", describeExt);
                            
                            // img > src 태그에 따옴표 없이 연동된 경우 쌍따옴표 연동하도록 수정 (방법 1). jumgo. KSHOPSR-13676
                            //String text = "<!DOCTYPE html><head><meta charset='UTF-8'><title>Insert title here</title></head><h1>img html</h1>1. <br><img src='https://01.jpg'/><br><br>2. <br><img src=https://02.jpg/><br><br>3. <br><img src=https://03.jpg /><br><br>4. <br><img src=04.jpg alt='01' />";
                            String imgReg = "<img[^>]+src\\s*=\\s*[\\\"']?([^>\\\"']+[^>\\/])[\\\"']?[^>]*>";
                            Pattern pattern = Pattern.compile(imgReg, Pattern.CASE_INSENSITIVE); 			//img 태그 src 추출 정규표현식
                            Matcher matcher = pattern.matcher(describeExt);
                            
                            while(matcher.find()){
                            	// 공백을 기준으로 문자열을 자른다.
                            	// 샘플 : (https://~~~/01.jpg)(https://~~~/01.jpg alt=) (https://~~~/01.jpg" alt=) (https://~~~/01.jpg' alt=)
                                String tmpTxt[];
                                if (matcher.group(1) != null) {
                                    tmpTxt = Optional.ofNullable(matcher.group(1)).orElse(" ").split(" ");
                                }
                                else {
                                    tmpTxt = new String[]{""};
                                }
                                
                                //logger.info("getGoodsInfo ({} / {}) > 쌍따옴표 확인 1 : tmpTxt[0] : {}", vo.getGoodsCode(), vo.getDescribeCode(), tmpTxt[0]);
                                //logger.info("tmpTxt \" true/false : " + tmpTxt[0].contains("\""));
                                //logger.info("tmpTxt \' true/false : " + tmpTxt[0].contains("\'"));
                                
                                // src 경로 끝에 따옴표가 없을 경우 쌍따옴표 추가하기
                                if (tmpTxt.length > 0 && tmpTxt[0] != null && !tmpTxt[0].contains("\"") && !tmpTxt[0].contains("\'")) {
                                	// 파일명에 space 있을 경우 대비. jumgo. KSHOPSR-13856
                                	// 샘플 : <img src="https://attrading.godohosting.com/info/delivery info_220523.jpg" />
                                	// space 가 없는 파일명일 경우 "." 가 확인되어 쌍따옴표 추가 대상이 됨.
                                	int lengTmpTxt = tmpTxt[0].length();
                                	char commaChk = tmpTxt[0].charAt(lengTmpTxt - 4);		// jpg, gif 대응
                                	char commaChk1 = tmpTxt[0].charAt(lengTmpTxt - 5);		// jpeg 대응
                                	//logger.info("getGoodsInfo ({} / {}) > 쌍따옴표 확인 2 : commaChk : {} / {}", vo.getGoodsCode(), vo.getDescribeCode(), commaChk, commaChk1);
                                	
                                	if (commaChk == '.' || commaChk1 == '.') {
                                		describeExt = describeExt.replace(tmpTxt[0], "\"" + tmpTxt[0] + "\"");
                                		logger.info("getGoodsInfo ({} / {}) > 쌍따옴표 추가하기 : {}", vo.getGoodsCode(), vo.getDescribeCode(), describeExt);
                                	}
                                }
                            }
                            
                            // img > src 태그에 따옴표 없이 연동된 경우 쌍따옴표 연동하도록 수정 (방법 2). jumgo. KSHOPSR-13676
                            /*
                            describeExt = describeExt.replaceAll("=http", "=\"http")
                                    .replaceAll(".jpg ", ".jpg\" ")
                                    .replaceAll(".jpg>", ".jpg\">")
                                    .replaceAll(".jpg/>", ".jpg\"/>")
                                    .replaceAll(".gif ", ".gif\" ")
                                    .replaceAll(".gif>", ".gif\">")
                                    .replaceAll(".gif/>", ".gif\"/>")
                                    .replaceAll(".png ", ".png\" ")
                                    .replaceAll(".png>", ".png\">")
                                    .replaceAll(".png/>", ".png\"/>")
                                    .replaceAll(".bmp ", ".bmp\" ")
                                    .replaceAll(".bmp>", ".bmp\">")
                                    .replaceAll(".bmp/>", ".bmp\"/>")
                                    .replaceAll(".jpeg ", ".jpeg\" ")
                                    .replaceAll(".jpeg>", ".jpeg\">")
                                    .replaceAll(".jpeg/>", ".jpeg\"/>");
                                    
                            logger.info("getGoodsInfo ({} / {}) > describeExt : {}", vo.getGoodsCode(), vo.getDescribeCode(), describeExt); */
                        }

                        vo.setDescribeExt(describeExt);
                    }
                    
                    rvo.setCode("200");
                    rvo.setResult("success");
                    rvo.setMessage("상품정보 조회에 성공하였습니다.");
                    rvo.setInfo(infoList);
                } else {
                    rvo.setCode("499");
                    rvo.setResult("fail");
                    rvo.setMessage("상품정보의 길이가 4,000bytes를 초과하여 상품정보를 가져올 수 없습니다.");
                    rvo.setInfo(infoList);
                }
            } catch(Exception e) {
                logger.error("Error : 상품정보 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("상품정보 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setInfo(null);
            }
        } else {
            logger.error("Error : 상품코드가 없습니다.");
            rvo.setCode("300");
            rvo.setResult("fail");
            rvo.setMessage("상품정보 조회를 위한 상품코드가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }
    
    @SuppressWarnings("unchecked")
    @Override
    public AllianceGoodsAbleQtyRVO getOrderAbleQty(String prdId, String alliance) throws RestException {
        AllianceGoodsAbleQtyRVO rvo = new AllianceGoodsAbleQtyRVO();
        List<AllianceSearchGoodsAbleQtyRVO> infoList = new ArrayList<AllianceSearchGoodsAbleQtyRVO>();
        
        String mediaCode = "";
        boolean newSearchQty = false; //2021.10.19 모든제휴사가 완료되면 new를 사용하면 됨
        boolean isArsDsnChk = false;
        
        if("AUCTION".equals(alliance)) {
            mediaCode = CodeConstants.CODE_AUCTION_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("GMARKET".equals(alliance)) {
            mediaCode = CodeConstants.CODE_GMARKET_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("11ST".equals(alliance)) {
            mediaCode = CodeConstants.CODE_11ST_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("COUPANG".equals(alliance)) {
            mediaCode = CodeConstants.CODE_COUPANG_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("WMP".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_WEMAKEPRICE_MEDIACODE;
        	newSearchQty = true;
            isArsDsnChk = true;
        } else if("LOTTEON".equals(alliance)) {
        	mediaCode = CodeConstants.CODE_LOTTEON_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("CAFE24".equals(alliance) || "NAVER".equals(alliance)
        		|| "KAKAO".equals(alliance) || "QUEENIT".equals(alliance)) {
            mediaCode = CodeConstants.CODE_MEDIACODE_NONE; // 미디어코드가 필요없는 제휴사를 위해 추가 = NONE
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("INTERPARK".equals(alliance)){
            mediaCode = CodeConstants.CODE_INTERPARK_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("TMON".equals(alliance)){
            mediaCode = CodeConstants.CODE_TMON_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("SSG".equals(alliance)){
            mediaCode = CodeConstants.CODE_SSG_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("QUEENIT_API".equals(alliance)){
            mediaCode = CodeConstants.CODE_CAFE24_QUEENIT_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("KDEAL".equals(alliance)){
            mediaCode = CodeConstants.CODE_KDEAL_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else if("MADLAN".equals(alliance)){
            mediaCode = CodeConstants.CODE_MADLAN_MEDIACODE;
            newSearchQty = true;
            isArsDsnChk = true;
        } else {
            mediaCode = CodeConstants.CODE_CUSTOMER_ALLIANCE_MEDIACODE;
        }
        
        if(!CommonUtil.nvl(prdId).contentEquals("")) {
            try {
                if(!CommonUtil.nvl(prdId).contentEquals("")) {
                	
                	//혼합편성 완료된 제휴사는 재고 조회 방법을 변경한다.
                	if(newSearchQty) {
                		infoList = allianceGoodsMainDbMapper.newGetOrderAbleQty(prdId);
                	} else {
                		infoList = allianceGoodsMainDbMapper.getOrderAbleQty(prdId);
                	}
                    
                    if(infoList.size() > 0 && !CommonUtil.nvl(infoList).contentEquals("")) {
                        
                        BigDecimal salePrice = new BigDecimal(infoList.get(0).getSalePrice());
                        BigDecimal totDsnPrc = BigDecimal.ZERO;
                                                
                        String saleMedia = "65";//MC
                        //프로모션
                        PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                        PromotionResponse promotionResponse = new PromotionResponse();
                        
                        promotionTargetSVO.setPrdId(prdId);
                        promotionTargetSVO.setSlMdaTpCd(saleMedia);
                        promotionTargetSVO.setMdaCd(mediaCode);
                        if(isArsDsnChk
                                && com.kth.nkshop.emc.common.util.CodeConstants.SRCNG_MDA_TP_CD_01.equals(infoList.get(0).getSrcngMdaTpCd())
                                && this.isExistsArsExceptProductHistory(alliance, prdId)
                        ){
                            promotionTargetSVO.setArsDsnYn("N");
                        }
                        logger.info("### ARS 자동할인 여부 : " + promotionTargetSVO.getArsDsnYn());
                        
                        promotionResponse = promotionService.getApplyPromotionList(promotionTargetSVO);
                        logger.info("프로모션 조회 >>> {}", ConvertUtil.objectToJson(promotionResponse));
                        
                        //ARS할인 프로모션
                        PromotionRVO promotionArsDsn = null;
                        if(promotionResponse.getArsDiscount() != null) {
                            promotionArsDsn = promotionResponse.getArsDiscount();
                            if(promotionArsDsn.getOfrAmt().intValue() > 0) {
                                BigDecimal arsDsn = this.getApplyPromotionList(promotionArsDsn, salePrice, prdId, "ARS할인 프로모션");
                                salePrice = salePrice.subtract(arsDsn);
                            }
                        }
                        
                        //가격할인 프로모션 
                        PromotionRVO promotionDsn = null;
                        List<PromotionRVO> promotionDsnList = null;
                        if(promotionResponse.getDiscountPrice() != null) {
                            promotionDsn = promotionResponse.getDiscountPrice();
                            if(promotionDsn.getOfrAmt().intValue() > 0) {
                                totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDsn, salePrice, prdId, "가격할인 프로모션"));
                            }
                        }else {
                            if(promotionResponse.getDiscountPriceList() != null && promotionResponse.getDiscountPriceList().size() > 0) {
                                promotionDsnList = promotionResponse.getDiscountPriceList();
                                for(PromotionRVO vo:promotionDsnList) {
                                    if(vo.getOfrAmt().intValue() > 0) {
                                        totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격할인 리스트 프로모션"));
                                    }
                                }
                            }
                        }
                        
                        //가격중복할인 프로모션
                        PromotionRVO promotionDupDsn = null;
                        List<PromotionRVO> promotionDupDsnList = null;
                        if(promotionResponse.getDuplicateDiscountPrice() != null) {
                            promotionDupDsn = promotionResponse.getDuplicateDiscountPrice();
                            if(promotionDupDsn.getOfrAmt().intValue() > 0) {
                                totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDupDsn, salePrice, prdId, "가격중복할인 프로모션"));
                            }
                        }else {
                            if(promotionResponse.getDuplicateDiscountPriceList() != null && promotionResponse.getDuplicateDiscountPriceList().size() > 0) {
                                promotionDupDsnList = promotionResponse.getDuplicateDiscountPriceList();
                                for(PromotionRVO vo:promotionDupDsnList) {
                                    if(vo.getOfrAmt().intValue() > 0) {
                                        totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격중복할인리스트 프로모션"));
                                    }
                                }
                            }
                        }
                        
                        //salePrice(SL_PC - ARS할인) - totDsnPrc(가격할인+가격중복할인)
                        logger.info("salePrice >> " + salePrice.intValue() + ", totDsnPrc >> " + totDsnPrc.intValue());
                        
                        //재고, 프로모션 적용
                        for(AllianceSearchGoodsAbleQtyRVO infoVo : infoList) {
                            infoVo.setOrgPrice(infoVo.getSalePrice());//원판매가
                            infoVo.setSalePrice(String.valueOf(salePrice.subtract(totDsnPrc).intValue()));//할인된판매가
                        }
                    }
                } else {
                    logger.error("Error : 상품코드가 없습니다.");
                }
            
                if(infoList.size() > 0 && !CommonUtil.nvl(infoList).contentEquals("")) {
                    rvo.setMessage("재고수량 조회에 성공하였습니다.");
                } else {
                    rvo.setMessage("재고가 없습니다.");
                }
                rvo.setInfo(infoList);
                
                rvo.setCode("200");
                rvo.setResult("success");

            } catch(Exception e) {
                logger.error("Error : 재고수량 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("재고수량 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                rvo.setInfo(null);
            }
        } else {
            logger.error("Error : 상품코드가 없습니다.");
            rvo.setCode("300");
            rvo.setResult("fail");
            rvo.setMessage("재고수량 조회를 위한 상품코드가 없습니다.");
            rvo.setInfo(null);
        }
        
        return rvo;
    }
    
    @Override
    public AllianceGoodsEnteuserRVO getEntpuser(String allYn, String bdmnYn, String startRow, String endRow) {
        AllianceGoodsEnteuserRVO rvo = new AllianceGoodsEnteuserRVO();
        List<AllianceSearchGoodsEnteuserRVO> entpuserList = new ArrayList<AllianceSearchGoodsEnteuserRVO>();
        
        try {
            
            logger.info("getEntpuser Start : allYn = " + allYn);
            
            // allYn 가 Y면 전체 출고/회수지 조회(초기 한번 전체 연동을 위해)
            if(allYn.equals("Y")) {
            	
            	startRow = startRow.replaceAll("[^0-9]","");
            	endRow = endRow.replaceAll("[^0-9]","");
            	
            	if(StringUtils.isEmpty(startRow)
            			||StringUtils.isEmpty(endRow)
            			|| endRow.equals("0")) { //전체 조회시 페이징 번호는 필수
                    logger.error("Error : 출고지/회수지 시작번호와 끝번호가 유효하지 않습니다.");
                    rvo.setCode("999");
                    rvo.setResult("fail");
                    rvo.setMessage("출고지/회수지 시작번호와 끝번호가 유효하지 않습니다.");
                    rvo.setInfo(null);
                    return rvo;
            	}
            	
                logger.info("반복문 Y 진입");
                entpuserList = allianceGoodsMainDbMapper.getEntpuserAll(startRow, endRow);
                if(null != entpuserList && 0 < entpuserList.size()) {
                    if ("Y".equals(bdmnYn)) {
                        for(AllianceSearchGoodsEnteuserRVO vo:entpuserList) {
                            String bdCode = "";
                            try {
                                bdCode = selectBdCode(vo);
                                vo.setBdcode(bdCode);
                            } catch (Exception e) {
                                // TODO: handle exception
                                vo.setBdcode("");
                            }
                        }
                    }

                    rvo.setCode("200");
                    rvo.setResult("success");
                    rvo.setMessage("전체 출고/회수지 조회에 성공하였습니다.");
                    rvo.setInfo(entpuserList);
                } else {
                    rvo.setCode("200");
                    rvo.setResult("success");
                    rvo.setMessage("출고/회수지 정보가 없습니다.");
                    rvo.setInfo(null);
                }
            } else {
                entpuserList = allianceGoodsMainDbMapper.getEntpuserDay();
                if(null != entpuserList && 0 < entpuserList.size()) {
                    if ("Y".equals(bdmnYn)) {
                        for(AllianceSearchGoodsEnteuserRVO vo:entpuserList) {
                            String bdCode = "";
                            try {
                                bdCode = selectBdCode(vo);
                                vo.setBdcode(bdCode);
                            } catch (Exception e) {
                                // TODO: handle exception
                                vo.setBdcode("");
                            }
                        }
                    }

                    rvo.setCode("200");
                    rvo.setResult("success");
                    rvo.setMessage("변경된 출고/회수지 조회에 성공하였습니다.");
                    rvo.setInfo(entpuserList);
                } else {
                    rvo.setCode("200");
                    rvo.setResult("success");
                    rvo.setMessage("변경된 출고/회수지 정보가 없습니다.");
                    rvo.setInfo(null);
                }
            }
        } catch (Exception e) {
            logger.error("Error : 출고지/회수지  조회 과정에서 오류가 발생되었습니다. - " + e.toString());
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("출고지/회수지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
            rvo.setInfo(null);
        }
        
        logger.info("getEntpuser End");
        
        return rvo;
    }
    
    @Override
    public AllianceGoodsEnteuserRVO getEntpuserByCode(String dlrId, String entpManSeq, String bdmnYn) {
        AllianceGoodsEnteuserRVO rvo = new AllianceGoodsEnteuserRVO();
        List<AllianceSearchGoodsEnteuserRVO> entpuserList = new ArrayList<AllianceSearchGoodsEnteuserRVO>();
        
        try {
            
            logger.info("getEntpuserByCode Start");
            
            entpuserList = allianceGoodsMainDbMapper.getEntpuserByCode(dlrId, entpManSeq);
            if(null != entpuserList && 0 < entpuserList.size()) {
                if ("Y".equals(bdmnYn)) {
                    for(AllianceSearchGoodsEnteuserRVO vo:entpuserList) {
                        String bdCode = "";
                        try {
                            bdCode = selectBdCode(vo);
                            vo.setBdcode(bdCode);
                        } catch (Exception e) {
                            // TODO: handle exception
                            vo.setBdcode("");
                        }
                    }
                }

                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("업체별 출고/회수지 조회에 성공하였습니다.");
                rvo.setInfo(entpuserList);
                
                logger.info("getEntpuserByCode End");
            } else {
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("해당(entpCode, entpManSeq) 출고/회수지 정보가 없습니다.");
                rvo.setInfo(null);
            }
                
        } catch (Exception e) {
            logger.error("Error : 업체별 출고지/회수지  조회 과정에서 오류가 발생되었습니다. - " + e.toString());
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("업체별 출고지/회수지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
            rvo.setInfo(null);
        }
        
        return rvo;
    }

    @Override
    public AllianceGoodsAbleQtyRVO getProductAvailability(String alliance, String prdId) throws RestException {
        AllianceGoodsAbleQtyRVO rvo = new AllianceGoodsAbleQtyRVO();

        //혼합편성 완료된 제휴사는 재고 조회 방법을 변경한다.
        List<AllianceSearchGoodsAbleQtyRVO> infoList = allianceGoodsMainDbMapper.newGetOrderAbleQty(prdId);

        if(infoList.size() > 0) {
            BigDecimal salePrice = new BigDecimal(infoList.get(0).getSalePrice());
            BigDecimal totDsnPrc = BigDecimal.ZERO;

            String saleMedia = "65";
            //프로모션
            PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();

            promotionTargetSVO.setPrdId(prdId);
            promotionTargetSVO.setSlMdaTpCd(saleMedia);
            promotionTargetSVO.setMdaCd(CodeConstants.Alliance.fromCode(alliance).getMedia());
            if(com.kth.nkshop.emc.common.util.CodeConstants.SRCNG_MDA_TP_CD_01.equals(infoList.get(0).getSrcngMdaTpCd())){
                promotionTargetSVO.setArsDsnYn("N");
            }
            logger.info("### ARS 자동할인 여부 : " + promotionTargetSVO.getArsDsnYn());

            PromotionResponse promotionResponse = promotionService.getApplyPromotionList(promotionTargetSVO);
            logger.info("프로모션 조회 >>> {}", ConvertUtil.objectToJson(promotionResponse));

            //ARS할인 프로모션
            PromotionRVO promotionArsDsn = null;
            if(promotionResponse.getArsDiscount() != null) {
                promotionArsDsn = promotionResponse.getArsDiscount();
                if(promotionArsDsn.getOfrAmt().intValue() > 0) {
                    BigDecimal arsDsn = this.getApplyPromotionList(promotionArsDsn, salePrice, prdId, "ARS할인 프로모션");
                    salePrice = salePrice.subtract(arsDsn);
                }
            }

            //가격할인 프로모션
            PromotionRVO promotionDsn = null;
            List<PromotionRVO> promotionDsnList = null;
            if(promotionResponse.getDiscountPrice() != null) {
                promotionDsn = promotionResponse.getDiscountPrice();
                if(promotionDsn.getOfrAmt().intValue() > 0) {
                    totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDsn, salePrice, prdId, "가격할인 프로모션"));
                }
            }else {
                if(promotionResponse.getDiscountPriceList() != null && promotionResponse.getDiscountPriceList().size() > 0) {
                    promotionDsnList = promotionResponse.getDiscountPriceList();
                    for(PromotionRVO vo:promotionDsnList) {
                        if(vo.getOfrAmt().intValue() > 0) {
                            totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격할인 리스트 프로모션"));
                        }
                    }
                }
            }

            //가격중복할인 프로모션
            PromotionRVO promotionDupDsn = null;
            List<PromotionRVO> promotionDupDsnList = null;
            if(promotionResponse.getDuplicateDiscountPrice() != null) {
                promotionDupDsn = promotionResponse.getDuplicateDiscountPrice();
                if(promotionDupDsn.getOfrAmt().intValue() > 0) {
                    totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDupDsn, salePrice, prdId, "가격중복할인 프로모션"));
                }
            }else {
                if(promotionResponse.getDuplicateDiscountPriceList() != null && promotionResponse.getDuplicateDiscountPriceList().size() > 0) {
                    promotionDupDsnList = promotionResponse.getDuplicateDiscountPriceList();
                    for(PromotionRVO vo:promotionDupDsnList) {
                        if(vo.getOfrAmt().intValue() > 0) {
                            totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격중복할인리스트 프로모션"));
                        }
                    }
                }
            }

            //salePrice(SL_PC - ARS할인) - totDsnPrc(가격할인+가격중복할인)
            logger.info("salePrice >> " + salePrice.intValue() + ", totDsnPrc >> " + totDsnPrc.intValue());

            //재고, 프로모션 적용
            for(AllianceSearchGoodsAbleQtyRVO infoVo : infoList) {
                infoVo.setOrgPrice(infoVo.getSalePrice());//원판매가
                infoVo.setSalePrice(String.valueOf(salePrice.subtract(totDsnPrc).intValue()));//할인된판매가
            }
        }

        rvo.setInfo(infoList);
        rvo.setCode("200");
        rvo.setResult("success");

        return rvo;
    }

    @Override
    public List<AllianceSearchGoodsEnteuserRVO> getShippingReturnCenterDay() {
        return allianceGoodsMainDbMapper.selectShippingReturnCenterDayList();
    }

    @Override
    public List<AllianceSearchGoodsEnteuserRVO> getShippingReturnCenter(String dlrId, String sharCrrSeq, String rtarCrrSeq) {
        return allianceGoodsMainDbMapper.selectShippingReturnCenterList(dlrId, sharCrrSeq, rtarCrrSeq);
    }

    @SuppressWarnings("unchecked")
    @Override
    public AllianceBroadCastScheduleRVO getBroadCastSchedule(String sDate, String eDate) {
        AllianceBroadCastScheduleRVO rvo = new AllianceBroadCastScheduleRVO();
        List<AllianceBroadCastScheduleInfoRVO> infoList = new ArrayList<AllianceBroadCastScheduleInfoRVO>();
        
        if(!CommonUtil.nvl(sDate).contentEquals("")) {
            if(!CommonUtil.nvl(eDate).contentEquals("")) {
                try {
                    Map<String, Object> selectMap = new HashMap<String, Object>();
                    selectMap.put("sDate", sDate);
                    selectMap.put("eDate", eDate);
                    infoList = allianceGoodsMainDbMapper.getBroadCastSchedule(selectMap);
                    
                    if(null != infoList && 0 < infoList.size()) {
                        for(AllianceBroadCastScheduleInfoRVO info : infoList) {
                            BigDecimal salePrice = new BigDecimal(info.getSalePrice());
                            BigDecimal totDsnPrc = BigDecimal.ZERO;
                            String prdId = info.getGoodsCode();
                            
                            PromotionTargetSVO promotionTargetSVO = new PromotionTargetSVO();
                            PromotionResponse promotionResponse = new PromotionResponse();
                            
                            if(salePrice.intValue() > 0) {
                                promotionTargetSVO.setPrdId(prdId);
                                promotionTargetSVO.setSlMdaTpCd("01");//TV
                                promotionTargetSVO.setMdaCd("MC01");
                                promotionTargetSVO.setOrdMdaTpCd("62");
                                
                                promotionResponse = promotionService.getApplyPromotionList(promotionTargetSVO);
                                logger.info("프로모션 조회 >>> {}", ConvertUtil.objectToJson(promotionResponse));
                                
                                //ARS할인 프로모션
                                PromotionRVO promotionArsDsn = null;
                                if(promotionResponse.getArsDiscount() != null) {
                                    promotionArsDsn = promotionResponse.getArsDiscount();
                                    if(promotionArsDsn.getOfrAmt().intValue() > 0) {
                                        BigDecimal arsDsn = this.getApplyPromotionList(promotionArsDsn, salePrice, prdId, "ARS할인 프로모션");
                                        salePrice = salePrice.subtract(arsDsn);
                                        info.setArsDcYn("Y");
                                        info.setArsDcAmt(arsDsn.toString());
                                    }
                                }
                                
                                //가격할인 프로모션 
                                PromotionRVO promotionDsn = null;
                                List<PromotionRVO> promotionDsnList = null;
                                if(promotionResponse.getDiscountPrice() != null) {
                                    promotionDsn = promotionResponse.getDiscountPrice();
                                    if(promotionDsn.getOfrAmt().intValue() > 0) {
                                        totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDsn, salePrice, prdId, "가격할인 프로모션"));
                                    }
                                }else {
                                    if(promotionResponse.getDiscountPriceList() != null && promotionResponse.getDiscountPriceList().size() > 0) {
                                        promotionDsnList = promotionResponse.getDiscountPriceList();
                                        for(PromotionRVO vo:promotionDsnList) {
                                            if(vo.getOfrAmt().intValue() > 0) {
                                                totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격할인 리스트 프로모션"));
                                            }
                                        }
                                    }
                                }
                                
                                //가격중복할인 프로모션
                                PromotionRVO promotionDupDsn = null;
                                List<PromotionRVO> promotionDupDsnList = null;
                                if(promotionResponse.getDuplicateDiscountPrice() != null) {
                                    promotionDupDsn = promotionResponse.getDuplicateDiscountPrice();
                                    if(promotionDupDsn.getOfrAmt().intValue() > 0) {
                                        totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(promotionDupDsn, salePrice, prdId, "가격중복할인 프로모션"));
                                    }
                                }else {
                                    if(promotionResponse.getDuplicateDiscountPriceList() != null && promotionResponse.getDuplicateDiscountPriceList().size() > 0) {
                                        promotionDupDsnList = promotionResponse.getDuplicateDiscountPriceList();
                                        for(PromotionRVO vo:promotionDupDsnList) {
                                            if(vo.getOfrAmt().intValue() > 0) {
                                                totDsnPrc = totDsnPrc.add(this.getApplyPromotionList(vo, salePrice, prdId, "가격중복할인리스트 프로모션"));
                                            }
                                        }
                                    }
                                }
                                
                                //salePrice(SL_PC - ARS할인) - totDsnPrc(가격할인+가격중복할인)
                                logger.info("salePrice >> " + salePrice.intValue() + ", totDsnPrc >> " + totDsnPrc.intValue());
                                
                                if(salePrice.subtract(totDsnPrc).intValue() > 0) {
                                    info.setPromoYn("Y");
                                }else {
                                    info.setPromoYn("N");
                                }
                                info.setDcPrice(salePrice.subtract(totDsnPrc).toString());
                            }
                        }
                        
                        rvo.setCode("200");
                        rvo.setResult("success");
                        rvo.setMessage("편성표 조회에 성공하였습니다.");
                        rvo.setInfo(infoList);
                    } else {
                        rvo.setCode("200");
                        rvo.setResult("success");
                        rvo.setMessage("편성표 정보가 없습니다.");
                        rvo.setInfo(null);
                    }
                } catch(Exception e) {
                    logger.error("Error : 편성표 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setCode("999");
                    rvo.setResult("fail");
                    rvo.setMessage("편성표 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
                    rvo.setInfo(null);
                }
            } else {
                logger.error("Error : 종료일자가 없습니다.");
                rvo.setCode("300");
                rvo.setResult("fail");
                rvo.setMessage("편성표 조회를 위한 종료일자가 없습니다.");
                rvo.setInfo(null);    
            }
        } else {
            logger.error("Error : 시작일자가 없습니다.");
            rvo.setCode("300");
            rvo.setResult("fail");
            rvo.setMessage("편성표 조회를 위한 시작일자가 없습니다.");
            rvo.setInfo(null);    
        }
        
        return rvo;
    }
    
    private String exceptCharacter(String val) {
        String expChr = val;
        expChr = expChr.replaceAll("<", "").replaceAll(">", "").replaceAll("%", "").replaceAll("=", "").replaceAll("#", "").trim();
        return expChr;
    }
    
    @SuppressWarnings("unchecked")
    private String selectBdCode(AllianceSearchGoodsEnteuserRVO vo) throws RestException {
        String bdCode = "";
        String juso = "";
        RestResponse<SearchAddrRVO> responseResult = new RestResponse<SearchAddrRVO>();
        SearchAddrSVO searchAddrSVO = new SearchAddrSVO();
        SearchAddrRVO searchAddrRVO = new SearchAddrRVO();
        String selectAddr = vo.getSelectAddr()==null?"1":vo.getSelectAddr();//1 직접입력,2  도로명,3   지번
        
        if("1".equals(selectAddr)) {
            juso = exceptCharacter(vo.getInputBscAddr());
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getRoadPostAddr());
            }
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getPostAddr());
            }
        }else if("2".equals(selectAddr)) {
            juso = exceptCharacter(vo.getRoadPostAddr());
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getInputBscAddr());
            }
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getPostAddr());
            }
        }else if("3".equals(selectAddr)) {
            juso = exceptCharacter(vo.getPostAddr());
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getRoadPostAddr());
            }
            if(juso == null || "".equals(juso) || juso.length() < 7) {
                juso = exceptCharacter(vo.getInputBscAddr());
            }
        }
        
        if(juso.length() < 7) {
            bdCode = "";
            return bdCode;
        }
        
        responseResult = new RestResponse<SearchAddrRVO>();
        searchAddrSVO = new SearchAddrSVO();
        searchAddrRVO = new SearchAddrRVO();
        searchAddrSVO.setCountPerPage("1");
        searchAddrSVO.setCurrentPage("1");
        searchAddrSVO.setKeyword(juso);
        searchAddrSVO.setResultType("json");
        
        responseResult = (RestResponse<SearchAddrRVO>) restUtil.sendPOSTRestFul(
                emtcGWUrl + "/cust/address/searchAddressJuso", searchAddrSVO, RestResponse.class,
                restUtil.getHeader()).getBody();
        
        if(responseResult.getResultCode().equals(HttpStatus.OK.toString())) {
            searchAddrRVO = objectMapper.convertValue(responseResult.getData(), SearchAddrRVO.class);
            if("0".equals(searchAddrRVO.getTotalCount())) {
                bdCode = "";
            }else {
                bdCode = searchAddrRVO.getJusoAddr().get(0).getBdMgtSn();
            }
        }else {
            bdCode = "";
        }
        logger.info("bdCode >>> " + bdCode);
        logger.info("juso >>> " + juso);
        
        return bdCode;
    }
    
    public BigDecimal getApplyPromotionList(PromotionRVO vo, BigDecimal salePrice, String goodsCode, String type) {
        String feeRtAmntTpCd = vo.getFeeRtAmntTpCd();
        BigDecimal dsnPrc = BigDecimal.ZERO;//할인금액
        BigDecimal doAmt = vo.getOfrAmt();//프로모션 정율또는정액
        BigDecimal maxDsnAmt = vo.getMaxDsnAmt();//최대할인금액
        
        //FEE_RT_AMNT_TP_CD(1:정액,2:정율)
        //null 들어올시 방어코드 
        if(null == feeRtAmntTpCd || "".equals(feeRtAmntTpCd)) {
            feeRtAmntTpCd = allianceGoodsMainDbMapper.selectFeeRtAmntTpCd(vo.getIntgEventId().toString(), goodsCode);
        }
        
        //할인금액
        if("1".equals(feeRtAmntTpCd)) {//정액
            dsnPrc = dsnPrc.add(doAmt);
        }else if("2".equals(feeRtAmntTpCd)) {//정율
            dsnPrc = dsnPrc.add(salePrice.multiply(doAmt).divide(new BigDecimal(100), -1, BigDecimal.ROUND_DOWN));
        }
        
        //계산된 할인금액이 최대할인금액보다 클경우 최대할인금액으로 변경(최대할인금액이 0이상일 경우)
        if(maxDsnAmt.doubleValue() < dsnPrc.doubleValue() && maxDsnAmt.doubleValue() > 0) {
            dsnPrc = maxDsnAmt;
        }
        
        logger.info(goodsCode + " " + type + " 할인금액 >>> " + dsnPrc);
        
        return dsnPrc;
    }

    protected boolean isExistsArsExceptProductHistory(String allianceCd, String productId) {
		switch (allianceCd){
			case "AUCTION" :
				allianceCd = "AUCTION2";
				break;
			case "GMARKET" :
				allianceCd = "GMARKET2";
				break;
			case "11ST" :
				allianceCd = "TMALL";
				break;
			case "NAVER" :
				allianceCd = "CAFE24";
				break;
			case "KAKAO" :
				allianceCd = "CAFE24";
				break;
			case "QUEENIT" :
				allianceCd = "CAFE24";
				break;
			default :
				break;
		}

		if(allianceCd == null){
			return false;
		}

		return allianceGoodsDspDbMapper.isExistsArsExceptProductHistory(allianceCd, productId) > 0 ? true : false;
	}

}
