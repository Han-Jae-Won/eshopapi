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
package com.kth.nkshop.emc.dsp.web.service.impl;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedList;
import java.util.List;

import com.kth.nkshop.emc.common.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductMasterWithComponentsRVO;
import com.kth.nkshop.emtc.domain.dsp.product.PackproductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationScoreRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductImageDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductManualDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductModifierDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductWithRelevantInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.product.SaleStatus;

/**
 * EC/MC 컨트롤러용 공통 메서드 모음.
 *
 * @author removealot
 * @since 2019. 5. 3.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 5. 3.  removealot  최초 생성
 * </pre>
 */
@Component
public class ProductCommonPresentation {
	/** VOD 호스트 */
	private static String vodHost;
	/** TOBE 이미지 호스트 */
	private static String imageHost;
	/** ASIS 이미지 호스트 */
	private static String asisImageHost;
	/** PROXY 이미지 호스트 */
    private static String proxyImageHost;
	/** 상품평 업로드 이미지 호스트 **/
	private static String uploadImageHost;
	
	/** 상품 수식어유형값 : 머릿말 */
	private static final String MDFR_CLSF_VAL_PRE = "PRE";
	/** 상품 수식어유형값 : 꼬릿말 */
	private static final String MDFR_CLSF_VAL_AFT = "AFT";
	
	private static final ObjectMapper objectMapper = new ObjectMapper()
			.setSerializationInclusion(Include.NON_NULL).configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	@Value("${vod.product.root.path}")
	private void setVodHost(String vodHost) {
		ProductCommonPresentation.vodHost = vodHost+"/skytshop";
	}
	
	@Value("${img.root.path[0]}") // TODO removealot: [0] 이거 빼야 하는데 에러나서 일단 넣어둠. 안책임한테 확인할 것
	private void setImageHost(String imageHost) {
		ProductCommonPresentation.imageHost = imageHost;
	}
	
	@Value("${img.root.asis.domain}")
	private void setAsisImageHost(String asisImageHost) {
		ProductCommonPresentation.asisImageHost = asisImageHost;
	}

    @Value("${img.root.proxy.domain}")
    private void setProxyImageHost(String proxyImageHost) {
        ProductCommonPresentation.proxyImageHost = proxyImageHost;
    }	
	
	@Value("${static.root.path[0]}")
    private void setUploadImageHost(String uploadImageHost) {
        ProductCommonPresentation.uploadImageHost = uploadImageHost;
    }
	
	/**
	 * 상품명 설정
	 * 
	 * @author mega
	 * @since 2019. 8. 28.
	 * @param rvo
	 */
	private static void decideProductName(ProductWithRelevantInfoRVO rvo) {
		if (rvo.getMdfrList() == null || CollectionUtils.isEmpty(rvo.getMdfrList())) {
			return;
		}
		String mdfrPre = "";
		String mdfrAft = "";
		
		for (ProductModifierDetailRVO mdf : rvo.getMdfrList()) {
			String boldStr = YN_Y.equals(mdf.getMdfrBlfcYn())?"font-weight:bold;":"";
			String colorStr = StringUtils.isNotEmpty(mdf.getMdfrClrVal())?String.format("color:%s;", mdf.getMdfrClrVal()):"";
			if (MDFR_CLSF_VAL_PRE.equals(mdf.getMdfrClsfVal())) {
				mdfrPre = String.format("<span style=%s%s>%s</span>", boldStr, colorStr, mdf.getMdfrVal());
			}
			else if (MDFR_CLSF_VAL_AFT.equals(mdf.getMdfrClsfVal())) {
				mdfrAft = String.format("<span style=%s%s>%s</span>", boldStr, colorStr, mdf.getMdfrVal());
			}
		}
		rvo.setPrdNmPreMdfrVal(mdfrPre);
		rvo.setPrdNmPostMdfrVal(mdfrAft);
	}
	
	/**
	 * 매뉴얼 목록 코멘트 HTML 내용 변환
	 * 
	 * @author mega
	 * @since 2019. 10. 1.
	 * @param rvo
	 */
	private static void decideManualComments(ProductWithRelevantInfoRVO rvo) {
		if (rvo.getManualList() == null || CollectionUtils.isEmpty(rvo.getManualList()) || rvo.getManualList().get(0) == null) {
			return;
		}
		for (ProductManualDetailRVO manual : rvo.getManualList()) {
			if (!MNL_ARC_CLSF_CD_02.equals(manual.getMnlArcClsfCd())) {
				continue;
			}
			if (MNL_ARC_CD_999.equals(manual.getMnlArcCd()) || MNL_ARC_CD_998.equals(manual.getMnlArcCd())) {
                manual.setMnlArcCmmt(htmlToString(manual.getMnlArcCmmt())); // XSS 방어용 태그 변환
                manual.setMnlArcCmmt(setProxyManualComments(manual.getMnlArcCmmt(), rvo.isUseExtendedProxy())); // http 요청 이미지 proxy 도메인으로 변경
			}
		}
	}
	
	private static String htmlToString(String mnlArcCmmt) {
		if (StringUtils.isEmpty(mnlArcCmmt)) {
			return mnlArcCmmt;
		}
		return mnlArcCmmt.replaceAll("&amp;", "&")
				.replaceAll("&lt;", "<")
				.replaceAll("&gt;", ">")
				.replaceAll("&quot;", "\"")
				.replaceAll("&#39;", "\'");
	}
	
    /**
     * 상품기술서에 사용되는 이미지 태그 중 HTTP 인 경우 cdn proxy도메인 사용되도록 변경 
     * 
     * @author mslee
     * @since 2020. 11. 12.
     * @param cmmt
     */
    private static String setProxyManualComments(String cmmt, boolean useExtendedProxy) {
        try {
            boolean isPrivate = false;
            boolean hasProxy = false;
            Document doc = Jsoup.parseBodyFragment(cmmt);
            doc.outputSettings().prettyPrint(false);
            
            Elements imgs = doc.getElementsByTag("img");
            for(Element img : imgs) {
                String src = img.attr("src");
                isPrivate = false;
                                
                // 내부 호스트를 사용하는 이미지 여부 체크
                if(src.indexOf("https://imgs.kshop.co.kr") != -1 
                        || src.indexOf("https://shfile.kshop.co.kr") != -1 
                        || src.indexOf(proxyImageHost) != -1) {
                    isPrivate = true;
                }
                
                if(src.toLowerCase().indexOf("http://") != -1 || (!isPrivate && useExtendedProxy)) {
                    byte[] b = Base64.getEncoder().encode(src.getBytes());
                    img.attr("src", proxyImageHost + "/get/" + URLEncoder.encode(new String(b), "UTF-8"));
                    hasProxy = true;
                }
            }
            
            if(hasProxy) {
                return doc.body().html();
            } else {
                return cmmt;
            }
        } catch(Exception e) {
            return cmmt;
        }
    }

	/**
	 * 메뉴얼 목록에서 특정 매체용 메뉴얼 찾기. 여기서 메뉴얼이란 일반상품고시(=상품기술서)를 의미한다.
	 * 
	 * @param manualList
	 * @param clientMediaType
	 * @author removealot
	 * @since 2019. 4. 26.
	 */
	public static ProductManualDetailRVO findManual(List<ProductManualDetailRVO> manualList, ClientMediaType clientMediaType) {
		if (CollectionUtils.isEmpty(manualList)) {
			return null;
		}
		ProductManualDetailRVO foundOne = null;
		loop: for (ProductManualDetailRVO ele : manualList) {
			if (MNL_ARC_CLSF_CD_02.equals(ele.getMnlArcClsfCd())) {
				switch (clientMediaType) {
					case EC:
						if (MNL_ARC_CD_999.equals(ele.getMnlArcCd())) {
							foundOne = ele;
							break loop;
						}
						break;
					case MC:
					case APP:
						if (MNL_ARC_CD_998.equals(ele.getMnlArcCd())) {
							foundOne = ele;
							break loop;
						}
						break;
					default:
						break;
				}
			}
		}
		return foundOne;
	}
	
	/**
	 * 상품 데이터 조정
	 * 
	 * @param rvo
	 * @param productQueryType 상품 조회 유형
	 * @author removealot
	 * @since 2019. 4. 2.
	 */
	public static void adjustProduct(ProductWithRelevantInfoRVO rvo, ProductQueryType productQueryType) {
		// TODO removealot: test code
//		int rnd = RandomUtils.nextInt(0, 6);
//		ArrayList<ProductVodRVO> a = new ArrayList<ProductVodRVO>(1);
//		ProductVodRVO b = new ProductVodRVO();
//		b.setVodUrlAddr("/display/videojs-test/contents/sample" + rnd + ".mp4");
//		a.add(b);
//		rvo.setVodList(a);
		
//		rvo.setBroadcastScheduleList(null);
		
//		rvo.setCartDisable(true);
//		rvo.setCounsel(true);
//		rvo.setEcoupon(true);
		// //test code
		
		switch (productQueryType) {
			case PRODUCT:
				// vod가 있으면
/*				if (CollectionUtils.isNotEmpty(rvo.getVodList())) {
					for (ProductVodRVO ele : rvo.getVodList()) {
						if (StringUtils.isNotBlank(ele.getVodUrlAddr())) {
							ele.setVodUrlAddr(vodHost + "/" + ele.getVodUrlAddr());
						}
					}
				}*/
				/**
				String brandLogo = rvo.getBrandLogoImageWebLocation();
				if (StringUtils.isNotBlank(brandLogo)) {
					// 브랜드 로고 이미지 경로가 '/image/product/brnd/201903/22/123123123.jpg' 요딴식이라서 앞에 '/image' 지움
					// TODO removealot 이걸 왜 여기서 리플레이스 하고 있냐. 데이터 등록할 때 빼고 넣어야지
					brandLogo = imageHost + brandLogo.substring(6, brandLogo.length());
					rvo.setBrandLogoImageWebLocation(brandLogo);
				}
				 */
			case PACKCOMPONENT:
			case UNKNOWN:
			case PRODUCT_OF_PACKPRODUCT:
				// do nothing
				break;
			default:
				break;
		}

		// 이미지 호스트 설정
		decideImageHost(rvo.getImageList());
		decideImageHost(rvo.getThumbnailList());
		
		if ( rvo.getBroadcastBrotherList() != null && CollectionUtils.isNotEmpty(rvo.getBroadcastBrotherList())) {
			for ( ProductWithRelevantInfoRVO broadBro : rvo.getBroadcastBrotherList() ) {
				decideImageHost(broadBro.getThumbnailList());
			}
		}
		
		switch (productQueryType) {
			case PRODUCT:
				decideProductName(rvo);
				break;
			default:
				break;
		}
		
		decideManualComments(rvo);
	}
	
	/**
	 * 이미지 파일의 경로에 따라 TOBE URL인지 ASIS URL인지 판단하고 호스트 설정
	 * 
	 * @param imageList
	 * @param asisImageHost ASIS 호스트 URL
	 * @param imageHost TOBE 호스트 URL
	 * @author removealot
	 * @since 2019. 3. 21.
	 */
	public static void decideImageHost(List<ProductImageDetailRVO> imageList) {
		if (CollectionUtils.isEmpty(imageList)) {
			return;
		}
		for (ProductImageDetailRVO ele : imageList) {
			if (StringUtils.isEmpty(ele.getImgPtNm())) continue;
			
			if (ele.getImgPtNm().startsWith("/goods/")) {
				ele.setHost(asisImageHost);
			} else {
				ele.setHost(imageHost);
			}
		}
	}
	
	/**
	 * 이미지 파일의 경로에 따라 TOBE URL인지 ASIS URL인지 판단하고 호스트 설정. 상품평 첨부 사진용
	 * 
	 * @param imageList
	 * @param asisImageHost
	 * @param imageHost
	 * @author removealot
	 * @since 2019. 6. 20.
	 */
	public static void decideImageHostForReview(List<GoodsAssessmentImageDetailRVO> imageList) {
		if (CollectionUtils.isEmpty(imageList)) {
			return;
		}
		for (GoodsAssessmentImageDetailRVO ele : imageList) {
			if (ele.getImgUrlAddr().startsWith("/goodsComment")) {
//				ele.setImgUrlAddr(asisImageHost + ele.getImgUrlAddr());
				ele.setImgHost(asisImageHost + "/irs");
				ele.setImgUrlShort(ele.getImgUrlAddr());
				ele.setImgUrlAddr(asisImageHost + "/irs/640" + ele.getImgUrlAddr());
			} else {
//				ele.setImgUrlAddr(uploadImageHost + "/" + ele.getImgUrlAddr());
				ele.setImgHost(imageHost + "/irs");
				ele.setImgUrlShort("/d2/emc/review/" + ele.getImgUrlAddr());
				ele.setImgUrlAddr(imageHost + "/irs/640/d2/emc/review/" + ele.getImgUrlAddr());
			}
		}
	}
	
	/**
	 * 대표상품 고르기
	 * 
	 * @param productList
	 * @author removealot
	 * @since 2019. 4. 29.
	 */
	public static ProductWithRelevantInfoRVO chooseDelegateProduct(List<ProductWithRelevantInfoRVO> productList) {
		for (ProductWithRelevantInfoRVO ele : productList) {
			if (ele.isDelegated()) {
				return ele;
			}
		}
		return null;
	}

	/**
	 * 상품의 일부 정보를 JSON 문자열로 반환
	 * 
	 * @param origin
	 * @return JSON object
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 4. 24.
	 */
	public static String generateLimitedRawJson(ProductWithRelevantInfoRVO origin) throws JsonProcessingException {
		ProductWithRelevantInfoRVO clone = cloneLimitedRVO(origin);
		return objectMapper.writeValueAsString(clone);
	}

	/**
	 * 상품의 일부 정보를 JSON 문자열로 반환
	 * 
	 * @param origins
	 * @return JSON array object
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 4. 24.
	 */
	public static String generateLimitedRawJson(List<ProductWithRelevantInfoRVO> origins) throws JsonProcessingException {
		List<ProductWithRelevantInfoRVO> raws = new LinkedList<>();
		for (ProductWithRelevantInfoRVO origin : origins) {
			// 자바스크립트에서 사용할 JSON 만들기
			ProductWithRelevantInfoRVO clone = cloneLimitedRVO(origin);
			raws.add(clone);
		}
		return objectMapper.writeValueAsString(raws);
	}

	/**
	 * 상품의 일부 정보만 담은 새 객체 생성
	 * 
	 * @param origin
	 * @return
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	public static ProductWithRelevantInfoRVO cloneLimitedRVO(ProductWithRelevantInfoRVO origin) {
		// 자바스크립트에서 사용할 JSON 만들기
		ProductWithRelevantInfoRVO clone = new ProductWithRelevantInfoRVO();
		clone.setPrdId(origin.getPrdId());
		clone.setDpPrdId(origin.getDpPrdId());
		clone.setPrdNm(origin.getPrdNm());
		clone.setSellable(origin.isSellable());
		clone.setSaleStatus(origin.getSaleStatus());
		clone.setOriginalPrice(origin.getOriginalPrice());
		clone.setLowestPrice(origin.getLowestPrice());
		clone.setUnitList(origin.getUnitList());
		clone.setMinOrdQty(origin.getMinOrdQty());
		clone.setMaxOrdQty(origin.getMaxOrdQty());
		clone.setOrdLmtPrdYn(origin.getOrdLmtPrdYn());
		clone.setOrdLmtDur(origin.getOrdLmtDur());
		clone.setOrdLmtQty(origin.getOrdLmtQty());
		clone.setVodList(origin.getVodList());
		clone.setPkprdId(origin.getPkprdId());
		clone.setThumbnailList(origin.getThumbnailList());
		clone.setBroadcastBrotherList(origin.getBroadcastBrotherList());
		clone.setSaleStatusDescription(origin.getSaleStatusDescription());
		clone.setCartDisable(origin.isCartDisable());
		clone.setCounsel(origin.isCounsel());
		clone.setFoodlike(origin.isFoodlike());
		clone.setVodList(origin.getVodList());
		clone.setDelegated(origin.isDelegated());
		clone.setIntgEventIds(origin.getIntgEventIds());
		clone.setActualGift(origin.getActualGift());
		clone.setAddComponents(origin.getAddComponents());
		clone.setNotMmrPrchImpssYn(origin.getNotMmrPrchImpssYn());
		clone.setRecentProductSale(origin.isRecentProductSale());
		clone.setSingleOptionYN(origin.getSingleOptionYN());
		//KSHOPSR-2269 방송 연관상품 편성표 반영
		clone.setBrdSchdId(origin.getBrdSchdId());
		clone.setPresentPssYN(origin.getPresentPssYN());
		// 이게 뭐하는 짓이냐 (이런건 정리해 주세요)
		clone.setAdltPrdYn(origin.getAdltPrdYn());
		clone.setOasisPrdYn(origin.getOasisPrdYn());
		clone.setExempPrdYn(origin.getExempPrdYn());
		return clone;
	}
	
	/**
	 * 팩상품의 일부 정보를 JSON 문자열로 변환
	 * 
	 * @param origin
	 * @return
	 * @throws JsonProcessingException
	 * @author removealot
	 * @since 2019. 5. 14.
	 */
	public static String generateLimitedRawJson(PackproductRVO origin) throws JsonProcessingException {
		PackproductRVO clone = cloneLimitedRVO(origin);
		return objectMapper.writeValueAsString(clone);
	}
	
	/**
	 * 팩상품의 일부 정보만 담은 새 객체 생성
	 * 
	 * @param origin
	 * @return
	 * @author removealot
	 * @since 2019. 4. 15.
	 */
	public static PackproductRVO cloneLimitedRVO(PackproductRVO origin) {
		PackproductRVO clone = new PackproductRVO();
		
		PackproductMasterWithComponentsRVO cloneStructure = new PackproductMasterWithComponentsRVO();
		PackproductMasterWithComponentsRVO originStructure = origin.getStructure();
		cloneStructure.setPkprdId(originStructure.getPkprdId());
		cloneStructure.setPkprdClsfCd(originStructure.getPkprdClsfCd());
		clone.setStructure(cloneStructure);
		
		clone.setPoop(cloneLimitedRVO(origin.getPoop()));
		
		List<ProductWithRelevantInfoRVO> cloneList = new ArrayList<>();
		for (ProductWithRelevantInfoRVO ele : origin.getProductList()) {
			cloneList.add(cloneLimitedRVO(ele));
		}
		clone.setProductList(cloneList);
		
		clone.setSellable(origin.isSellable());
		clone.setSaleStatus(origin.getSaleStatus());
		clone.setSaleStatusDescription(origin.getSaleStatusDescription());
		
		return clone;
	}
	
	/**
	 * ID의 일부분을 별표 처리
	 * 뒷자리 3자리에서 앞 3자리 빼고 모두 마스킹(*) 처리로 수정. 2020-06-30 NKSHOPEMC-435
	 * 네이버(n_12~) 또는 카카오(k_12~)에서 등록되어 생성된 아이디 제외
	 * @param id
	 * @return
	 * @author removealot
	 * @since 2019. 6. 3.
	 */
	public static String markStarToPartofId(String id) {
		if (id == null) {
			return null;
		}
		
		id = id.trim();
		
		// 이메일 아이디의 경우
		if(id.contains("@")) {
			String[] emailIds = id.split("@");
			if(emailIds[0].length() < 4) {
				return String.format("%-"+emailIds[0].length()+"s", "").replace(" ", "*")+"@"+emailIds[1];
			} else {
				return String.format("%-"+emailIds[0].length()+"s", emailIds[0].substring(0, emailIds[0].length()-3)).replace(" ", "*")+"@"+emailIds[1];
			}
		}
		
		// 일반 아이디의 경우
		if( id.length() < 3 || id.startsWith("n_") || id.startsWith("k_")) {
			return null;
		}
		//return id.substring(0, id.length() -(id.length()- 3)) + "***";
		if(id.length() < 4) {
			return String.format("%-"+id.length()+"s", "").replace(" ", "*");
		} else {
			return String.format("%-"+id.length()+"s", id.substring(0, id.length()-3)).replace(" ", "*");
		}
	}
	
	/**
	 * 전화번호의 일부분를 별표처리
	 * @param id
	 * @return
	 */
	public static String markMaskedToTelno(String telNo) {
		if (telNo == null) {
			return null;
		}
		telNo = telNo.trim();
		int _length = telNo.length();
		if( _length > 11) {
			return telNo.substring(0, _length -10) + "-" + telNo.substring(_length -8, _length -6)+"**-"+telNo.substring(_length -4,_length -2)+"**";			
		}else if( _length == 11) {
			return telNo.substring(0, 3) + "-" + telNo.substring(3, 5)+"**-*"+telNo.substring(_length -3,_length);
		}else if( _length == 10) {
			return telNo.substring(0, 3) + "-" + telNo.substring(3, 4)+"**-*"+telNo.substring(_length -3,_length);
		}else if( telNo.startsWith("02") && _length == 9 || _length == 9) {
			return telNo.substring(0, 2) + "-" + telNo.substring(2, 3)+"**-*"+telNo.substring(_length -3,_length);
		}else if( _length == 1) {
			return telNo + "*";
		}
		return String.format("%-"+_length+"s", telNo.substring(0, _length/2)).replace(' ', '*');
	}
	
	/**
	 * abc**** (앞 3글자 외 나머지 마스킹), 010-12* *-34 * *(각 국번 뒷 2자리 마스킹), 아이디, 전화번호 없는 경우 *** 로 표시
	 * @param id
	 * @return
	 */
	public static String markMaskedUserInformation(String id, String telNo) {
		String _id = markStarToPartofId(id);
		String _telNo = markMaskedToTelno(telNo);
		
		if( _id == null && _telNo == null) {
			return "***";
		}else if( _id != null) {
			return _id;
		}else {
			return _telNo;
		}
	}
	
	/**
	 * 상품평점수 round해서 정수로 가져옴
	 * 
	 * @param gdasScr
	 * @return
	 * @author removealot
	 * @since 2019. 6. 3.
	 */
	public static int getRoundedValue(long gdasScr) {
		if (gdasScr == 0) {
			return 0;
		}
		return (int) (gdasScr % 10) == 0 ? (int) (gdasScr / 10) : (int) (gdasScr / 10) + 1;
	}
	
	/**
	 * 평점 데이터 조정
	 * 
	 * @param prdEvalScrRestResp
	 * @return
	 * @author removealot
	 * @since 2019. 6. 3.
	 */
	public static ProductEvaluationScoreRVO adjustEvaluationScore(RestResponse<ProductEvaluationScoreRVO> prdEvalScrRestResp) {
		ProductEvaluationScoreRVO prdEvalScrRvo = objectMapper.convertValue(prdEvalScrRestResp.getData(), ProductEvaluationScoreRVO.class);
		if (prdEvalScrRvo != null) {
			int starScore = ProductCommonPresentation.getRoundedValue(prdEvalScrRvo.getGdasAvgScr());
			prdEvalScrRvo.setStarScore(String.valueOf(starScore));
		}
		return prdEvalScrRvo;
	}
	/**
	 * 평점 데이터 조정
	 *
	 * @param reviewRestResp
	 * @return
	 * @author removealot
	 * @since 2019. 6. 3.
	 */
	public static GoodsAssessmentRVO adjustReview(RestResponse<GoodsAssessmentRVO> reviewRestResp) {
		GoodsAssessmentRVO review = objectMapper.convertValue(reviewRestResp.getData(), GoodsAssessmentRVO.class);
		if (review != null) {

			// 상품평점수 round해서 정수로 가져옴
			int starScore = getRoundedValue(review.getGdasScr());
			review.setStarScore(String.valueOf(starScore%2==1 ? starScore+1 : starScore));
			//상품평 별점 *.5일 경우 별점 올림 RETURN(KSHOPSR-7349)
			review.setGdasStarCls(getCalcStarScore(Long.toString(review.getGdasScr()), "1"));
			review.setWebMmrId(markStarToPartofId(review.getWebMmrId()));
			review.setCngMblTelno(markMaskedToTelno(review.getCngMblTelno()));
			review.setCngMblTelnoStr(markMaskedUserInformation(review.getWebMmrId(), review.getCngMblTelno()));
			if (CollectionUtils.isNotEmpty(review.getGoodsAssessmentImageDetailList())) {
				decideImageHostForReview(review.getGoodsAssessmentImageDetailList());
			}
		}
		return review;
	}
	
	/**
	 * 상품평 목록 데이터 보정
	 * 
	 * @param reviewRestResp
	 * @return
	 * @author removealot
	 * @since 2019. 6. 20.
	 */
	public static PagingVO<GoodsAssessmentRVO> adjustReviewList(RestResponse<PagingVO<GoodsAssessmentRVO>> reviewRestResp) {
		PagingVO<GoodsAssessmentRVO> reviewRvo
				= objectMapper.convertValue(reviewRestResp.getData(), new TypeReference<PagingVO<GoodsAssessmentRVO>>() {});
		if (reviewRvo != null && !reviewRvo.isEmpty()) {
			for (GoodsAssessmentRVO review : reviewRvo.getList()) {
				// 상품평점수 round해서 정수로 가져옴
				int starScore = getRoundedValue(review.getGdasScr());
				//상품평 별점 *.5일 경우 별점 올림 RETURN(KSHOPSR-7349)
				review.setStarScore(String.valueOf(starScore%2==1 ? starScore+1 : starScore));
				review.setWebMmrId(markStarToPartofId(review.getWebMmrId()));
				review.setCngMblTelno(markMaskedToTelno(review.getCngMblTelno()));
				review.setCngMblTelnoStr(markMaskedUserInformation(review.getWebMmrId(), review.getCngMblTelno()));
				if (CollectionUtils.isNotEmpty(review.getGoodsAssessmentImageDetailList())) {
					decideImageHostForReview(review.getGoodsAssessmentImageDetailList());
				}
			}
		}
		return reviewRvo;
	}
	
	/**
	 * 전시용 판매상태설명 설정
	 * 
	 * @param productModel
	 * @author removealot
	 * @since 2019. 7. 12.
	 */
	public static void setRealTrueActualSaleStatusDescription(ProductWithRelevantInfoRVO productModel) {
		// 바로구매바 텍스트 설정
		if (productModel.getSaleStatus() == null) {
			productModel.setSaleStatus(SaleStatus.NOT_FOR_SALE);
		}
		productModel.setSaleStatusDescription(productModel.getSaleStatus().getDescription());
	}

    /**
     * 별점.5점환산.(스트링형)
     *
     * @param gdasSumScr
     * @param gdasCunt
     * @return
     */
    private static String getCalcStarScore(String gdasSumScr, String gdasCunt) {
        String result = "0";

		//상품평.별점.계산추가.(KSHOPSR-6586:2022.04.25)
		if(StringUtil.isNotEmpty(gdasSumScr) && StringUtil.isNotEmpty(gdasCunt)
				&& !"0".equals(gdasSumScr) && !"0".equals(gdasCunt)) {

			//5점으로.환산하여.계산.
			float gdasCalScr = 5 * Float.parseFloat(gdasSumScr) / Float.parseFloat(gdasCunt) / 10;

			//상품평 별점 *.5일 경우 소수점 제외하여 RETURN(KSHOPSR-7349)
			if (((gdasCalScr / 10 == Math.floor(gdasCalScr / 10)) && !Float.isInfinite(gdasCalScr / 10)) || "1".equals(gdasCunt)) {
				// integer type
				result = Integer.toString(Math.round(gdasCalScr / 10));
			}else{
				result = String.format("%.1f", gdasCalScr / 10);
			}
		}

        return result;
    }
}
