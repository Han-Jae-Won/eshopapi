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

import static com.kth.nkshop.emc.common.util.CodeConstants.*;
import java.time.LocalDateTime;
import java.util.List;

import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType;
import com.kth.nkshop.emtc.domain.dsp.product.ImageSelectionType;
import com.kth.nkshop.emtc.domain.dsp.product.ProductQueryType;
import com.kth.nkshop.emtc.domain.dsp.product.SpecialplanWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailContentsWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanDetailWithContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanListWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithTopContentsRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterWithUnitRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanTopContentsWithProductRVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.SpecialplanDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.SpecialplanMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.SpecialplanService;

/**
 * 기획전 API 서비스
 *
 * @author removealot
 * @since 2019. 1. 25.
 * @version
 * @see
 *
 *      <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 1. 25.  removealot  최초 생성
 *      </pre>
 */
@Service
public class SpecialplanServiceImpl implements SpecialplanService {
	private static final Logger LOG = LoggerFactory.getLogger(SpecialplanServiceImpl.class);

	@Autowired
	ProductService productService;
	@Autowired
	SpecialplanDspDbMapper specialplanDspDbMapper;
	@Autowired
	SpecialplanMainDbMapper specialplanMainDbMapper;

	@Override
	public int getSpecialplanCount(String ctgrCdId, String prdId, String[] prdIds, String orderCondition,
			String expoMmrClsfCd, String expoMdaTpCd, String currentDateTime) {
		return specialplanMainDbMapper.selectSpecialplanCount(ctgrCdId, prdId, prdIds, orderCondition, expoMmrClsfCd, expoMdaTpCd,
				currentDateTime);
	}

	@Override
	public List<SpecialplanMasterWithUnitRVO> getSpecialplanList(long startRow, long endRow, String ctgrCdId,
			String prdId, String[] prdIds, String orderCondition, String expoMmrClsfCd, String expoMdaTpCd,
			String currentDateTime) {
		return specialplanMainDbMapper.selectSpecialplanList(startRow, endRow, ctgrCdId, prdId, prdIds, orderCondition, expoMmrClsfCd,
				expoMdaTpCd, currentDateTime);
	}

	@Override
	public List<SpecialplanMasterWithUnitRVO> getSpecialplanWithProductList(String ctgrCdId, String expoMmrClsfCd,
			String expoMdaTpCd, String currentDateTime, ClientMediaType clientMediaType, LocalDateTime now,
			String sessionCstClsfCd, String cstId) throws RestException {
		List<SpecialplanMasterWithUnitRVO> list
				= specialplanMainDbMapper.selectSpecialplanWithProductList(ctgrCdId, expoMmrClsfCd, expoMdaTpCd, currentDateTime,
						ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, ImageSelectionType.FULL));
		for (SpecialplanMasterWithUnitRVO splan : list) {
			for (SpecialplanDetailWithContentsRVO unit : splan.getUnitList()) {
				for (SpecialplanDetailContentsWithProductRVO product : unit.getContentsList()) {
					adjustProductAfterDbRead(clientMediaType, now, product, sessionCstClsfCd, cstId);
				}
			}
		}
		return null;
	}

	@Override
	public SpecialplanMasterWithTopContentsRVO getSpecialplan(String spdpId, String expoMmrClsfCd, String expoMdaTpCd,
			String currentDateTime) {
		SpecialplanMasterWithTopContentsRVO model
				= specialplanMainDbMapper.selectSpecialplan(spdpId, expoMmrClsfCd, expoMdaTpCd, currentDateTime);
		return model;
	}

	@Override
	public List<SpecialplanDetailContentsWithProductRVO> getSpecialplanContentsList(String spdpId, String spdpDtlNo,
			String[] spdpDtlNos, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd, String cstId)
			throws RestException {
		List<SpecialplanDetailContentsWithProductRVO> list = specialplanMainDbMapper.selectSpecialplanContentsList(spdpId, spdpDtlNo,
				spdpDtlNos, ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, ImageSelectionType.FULL));
		for (SpecialplanDetailContentsWithProductRVO product : list) {
			adjustProductAfterDbRead(clientMediaType, now, product, sessionCstClsfCd, cstId);
		}
		return list;
	}
	
	/** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SpecialplanService#getDelegateSpecialplanContentsCount(java.lang.String, boolean)
     */
    @Override
    public int getDelegateSpecialplanContentsCount(String spdpId, boolean isMain) throws RestException {
        return specialplanMainDbMapper.selectDelegateSpecialplanContentsCount(spdpId, isMain);
    }
	
	@Override
    public List<SpecialplanDetailContentsWithProductRVO> getDelegateSpecialplanContentsList(long startRow, long endRow, String spdpId, boolean isMain,
            String cstId, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd)
            throws RestException {
        List<SpecialplanDetailContentsWithProductRVO> list = specialplanMainDbMapper.selectDelegateSpecialplanContentsList(startRow, endRow, spdpId, isMain,
                ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, ImageSelectionType.FULL));
        for (SpecialplanDetailContentsWithProductRVO product : list) {
        	adjustProductAfterDbRead(clientMediaType, now, product, sessionCstClsfCd, cstId);            
			if (!StringUtil.isEmpty(cstId)) {
				product.setResisteredWishlist(productService.isResisteredWishlist(product.getPrdId(), cstId));
			} else {
				product.setResisteredWishlist(false);
			}
        }
        return list;
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SpecialplanService#getSpecialplanDetail(java.lang.String, java.lang.String, com.kth.nkshop.emtc.domain.dsp.product.ClientMediaType, java.time.LocalDateTime, java.lang.String)
     */
    @Override
    public SpecialplanDetailWithContentsRVO getSpecialplanDetail(String spdpId, String spdpDtlNo,
            String cstId, ClientMediaType clientMediaType, LocalDateTime now, String sessionCstClsfCd) throws RestException {
        
        SpecialplanDetailWithContentsRVO rvo = specialplanMainDbMapper.selectSpecialplanDetail(spdpId, spdpDtlNo,
                ProductCommonBusiness.chooseImageSizeClassificationCodes(clientMediaType, ImageSelectionType.FULL));
        if (rvo == null) {
        	return null;
        }
        for (SpecialplanDetailContentsWithProductRVO product : rvo.getContentsList()) {
        	adjustProductAfterDbRead(clientMediaType, now, product, sessionCstClsfCd, cstId);
			if (!StringUtil.isEmpty(cstId)) {
				product.setResisteredWishlist(productService.isResisteredWishlist(product.getPrdId(), cstId));
			} else {
				product.setResisteredWishlist(false);
			}
        }
        return rvo;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SpecialplanService#getSpecialplanListWithProducts(com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanWithProductListSVO)
     */
    @Override
    public List<SpecialplanListWithProductRVO> getSpecialplanListWithProducts(SpecialplanListSVO svo) {
        List<SpecialplanListWithProductRVO> specialplanList = specialplanDspDbMapper.selectSpecialplanListByCategory(svo);
        for(SpecialplanListWithProductRVO specialplan : specialplanList) {
//	        ProductSummarySVO productSvo = new ProductSummarySVO();
//	        productSvo.setCstId(svo.getCstId());
//	        productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
//	        productSvo.setSpdpId(specialplan.getSpdpId());
//	        productSvo.setDlgPrd(true);
//	        productSvo.setMainSpdp(true);
//	        
//	        specialplan.setProductList(productService.getProductSummaryList(productSvo));
            
		    SpecialplanWithProductSVO productSvo = new SpecialplanWithProductSVO();
		    productSvo.setCstId(svo.getCstId());
		    productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
		    productSvo.setSpdpId(specialplan.getSpdpId());
		    productSvo.setDlgPrd(true);
		    productSvo.setMainSpdp(true);
		    productSvo.setPrdListType("specialplan");
		    specialplan.setProductList(productService.getSpecialplanProductSummaryList(productSvo));
        }
        
        return specialplanList;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SpecialplanService#getSpecialplanTopContents(com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanMasterSVO)
     */
    @Override
    public SpecialplanTopContentsWithProductRVO getSpecialplanTopContents(@Valid SpecialplanMasterSVO svo) {
        SpecialplanTopContentsWithProductRVO specialplanTopContents = specialplanDspDbMapper.selectSpecialplanTopContents(svo);
        
        if(specialplanTopContents == null) {
        	return null;
        }
        specialplanTopContents.setSpdpNm(StringUtil.unEscapeString(specialplanTopContents.getSpdpNm()));
        if(specialplanTopContents.getTopCtntClsfCd().equals(TOP_CTNT_CLSF_CD_10)) {
        	for(SpecialplanTopContentsDetailRVO ele : specialplanTopContents.getTopContentsList()) {
    			ele.setEcCtntHtmlCnn(StringUtil.unEscapeString(ele.getEcCtntHtmlCnn()));
    			ele.setMcCtntHtmlCnn(StringUtil.unEscapeString(ele.getMcCtntHtmlCnn()));
        	}
        }
        if(specialplanTopContents.getUnitList().size() > 0) {
        	for(SpecialplanDetailRVO ele : specialplanTopContents.getUnitList()) {
        		ele.setSpdpDtlNm(StringUtil.unEscapeString(ele.getSpdpDtlNm()));
        	}
        }
        //조회수 올리기 - 사용하지 않는 것으로 결정
        // specialplanMainDbMapper.updateSpecialplanInqCount(svo.getSpdpId());
//        ProductSummarySVO productSvo = new ProductSummarySVO();
//        productSvo.setCstId(svo.getCstId());
//        productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
//        productSvo.setSpdpId(specialplanTopContents.getSpdpId());
//        productSvo.setDlgPrd(true);
//        productSvo.setMainSpdp(true);
//        
//        specialplanTopContents.setProductList(productService.getProductSummaryList(productSvo));
        
        //TODO goldfish:topCtntClsfCd = 30(템플릿형)일때만 조회해도 될것같음
        SpecialplanWithProductSVO productSvo = new SpecialplanWithProductSVO();
        productSvo.setCstId(svo.getCstId());
        productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
        productSvo.setSpdpId(specialplanTopContents.getSpdpId());
        productSvo.setDlgPrd(true);
        productSvo.setMainSpdp(false);
        productSvo.setPrdListType("specialplan");
        specialplanTopContents.setProductList(productService.getSpecialplanProductSummaryList(productSvo));
        
        return specialplanTopContents;
    }
    
    /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.SpecialplanService#getSpecialplanContents(com.kth.nkshop.emtc.domain.dsp.specialplan.SpecialplanContentsSVO)
     */
    @Override
    public List<SpecialplanDetailWithContentsRVO> getSpecialplanContents(SpecialplanContentsSVO svo) {
//  public SpecialplanDetailWithContentsRVO getSpecialplanContents(SpecialplanContentsSVO svo) {
        List<SpecialplanDetailWithContentsRVO> specialplanContentsRvo = specialplanDspDbMapper.selectSpecialplanContents(svo);
//        SpecialplanDetailWithContentsRVO specialplanContentsRvo = specialplanDspDbMapper.selectSpecialplanContents(svo);
        
//        ProductSummarySVO productSvo = new ProductSummarySVO();
//        productSvo.setCstId(svo.getCstId());
//        productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
//        productSvo.setSpdpId(specialplanContentsRvo.getSpdpId());
//        productSvo.setSpdpDtlNo(specialplanContentsRvo.getSpdpDtlNo());
//        productSvo.setDlgPrd(false);
//        productSvo.setMainSpdp(false);
//        
//        specialplanContentsRvo.setProductList(productService.getProductSummaryList(productSvo));
        
        if(specialplanContentsRvo != null && specialplanContentsRvo.size() > 0) {
        	SpecialplanWithProductSVO productSvo = new SpecialplanWithProductSVO();
    		productSvo.setCstId(svo.getCstId());
    		productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
    		productSvo.setSpdpId(svo.getSpdpId());
    		productSvo.setDlgPrd(false);
    		productSvo.setMainSpdp(false);
    		productSvo.setPrdListType("specialplan");
    		for(SpecialplanDetailWithContentsRVO ele : specialplanContentsRvo) {
    			//유닛명,홍보문구
    			ele.setSpdpDtlNm(StringUtil.unEscapeString(ele.getSpdpDtlNm()));
        		ele.setMdPmtPhrsNm(StringUtil.unEscapeString(ele.getMdPmtPhrsNm()));
    			productSvo.setSpdpDtlNo(ele.getSpdpDtlNo());
    			productSvo.setExpoPrdCunt(ele.getExpoPrdCunt());
    			ele.setProductList(productService.getSpecialplanProductSummaryList(productSvo));
    		}
        }
//      SpecialplanWithProductSVO productSvo = new SpecialplanWithProductSVO();
//		productSvo.setCstId(svo.getCstId());
//		productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
//		productSvo.setSpdpId(svo.getSpdpId());
//		productSvo.setSpdpDtlNo(specialplanContentsRvo.getSpdpDtlNo());
//		productSvo.setDlgPrd(false);
//		productSvo.setMainSpdp(false);
//		productSvo.setPrdListType("specialplan");
//		specialplanContentsRvo.setProductList(productService.getSpecialplanProductSummaryList(productSvo));
	      
        return specialplanContentsRvo;
    }
    
	/**
	 * 기획전-상품 조회 후 데이터 보정
	 * 
	 * @param clientMediaType
	 * @param now
	 * @param product
	 * @param sessionCstClsfCd
	 * @throws RestException
	 * @author removealot
	 * @since 2019. 4. 24.
	 */
	private void adjustProductAfterDbRead(ClientMediaType clientMediaType, LocalDateTime now,
			SpecialplanDetailContentsWithProductRVO product, String sessionCstClsfCd, String cstId) throws RestException {
		// 조회한 상품의 기본 가격, 판매 상태 설정
		// 옵션+재고 조회
		product.setUnitList(productService.getUnitList(product.getPrdId(), null));
		// 판매가격, 할인금액, 무이자 설정
		productService.loadPromotion(product, clientMediaType, ProductQueryType.PRODUCT, false, sessionCstClsfCd, cstId);
		// 구매 상태 설정
		ProductCommonBusiness.decideSaleStatus(product, now, null);
		// 상품명 설정
		ProductCommonBusiness.overrideProductName(product);
	}

	@Override
	public List<SpecialplanListWithProductRVO> selectSpecialplanListForSearch(SpecialplanListSVO svo) throws RestException {
		return specialplanDspDbMapper.selectSpecialplanListForSearch(svo);
	}

	@Override
	public boolean isRvwSpecialplan(String spdpId) throws RestException {
		return specialplanDspDbMapper.isRvwSpecialplan(spdpId);
	}

	@Override
	public boolean isReadySpecialplan(String spdpId) throws RestException {
		return specialplanDspDbMapper.isReadySpecialplan(spdpId);
	}
}
