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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.RestUnwatchedException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.RvwSpecialplanCtntWithProductSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.*;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.PromotionDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.RvwSpecialplanDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.RvwSpecialplanMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;
import com.kth.nkshop.emtc.dsp.api.service.PromotionService;
import com.kth.nkshop.emtc.dsp.api.service.RvwSpecialplanService;
import io.swagger.models.auth.In;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 리뷰기획전 API Service
 *
 * @author minsung.lee
 * @since 2024. 7. 28.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2024. 7. 28.   minsung.lee  최초 생성
 * </pre>
 */
@Service
public class RvwSpecialplanServiceImpl implements RvwSpecialplanService {
	private static final Logger LOG = LoggerFactory.getLogger(RvwSpecialplanServiceImpl.class);

	@Autowired
	ProductService productService;

	@Autowired
	PromotionService promotionService;
	
	@Autowired
	RvwSpecialplanDspDbMapper rvwSpecialplanDspDbMapper;

	@Autowired
	PromotionDspDbMapper promotionDspDbMapper;

	@Autowired
	RvwSpecialplanMainDbMapper rvwSpecialplanMainDbMapper;

	/**
	 * 리뷰기획전 상세 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMdaTpCd, expoMmrClsfCd
	 * @return RvwSpecialplanRVO
	 * @throws
	 */
    @Override
    public RvwSpecialplanRVO getRvwSpecialplanDetail(@Valid RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectRvwSpecialplanDetail(svo);
    }

	/**
	 * 리뷰기획전 인기방송 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwProductRVO>
	 * @throws 
	 */
	@Override
	public List<RvwProductRVO> getPgmVodList(@Valid RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectPgmVodList(svo);
	}

	/**
	 * 편성 정보 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO spdpId, expoMmrClsfCd, replayExpoCont
	 * @return List<RvwPgmRVO>
	 * @throws
	 */
	@Override
	public List<RvwPgmRVO> getPgmList(@Valid RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectPgmList(svo);
	}

	/**
	 * 편성 상품 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO brdSchdId, expoMmrClsfCd
	 * @return List<RvwProductRVO>
	 * @throws
	 */
	@Override
	public List<RvwProductRVO> getPgmProductList(@Valid RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectPgmProductList(svo);
	}

	/**
	 * 리뷰 목록 조회
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return PagingVO<RvwSpecialplanCmntRVO>
	 * @throws
	 */
	@Override
	public PagingVO<RvwSpecialplanCmntRVO> getRvwCmntList(@Valid RvwSpecialplanCmntSVO svo) {
		PagingVO<RvwSpecialplanCmntRVO> pagingVO = new PagingVO<>(svo, rvwSpecialplanMainDbMapper.selectRvwCmntTotalCnt(svo));
		List<RvwSpecialplanCmntRVO> rvwCmntList = rvwSpecialplanMainDbMapper.selectRvwCmntList(svo);
		pagingVO.setList(rvwCmntList);

		return pagingVO;
	}

	/**
	 * 리뷰 등록
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return RvwPromotionRVO
	 * @throws
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public RestResponse<RvwPromotionRVO> regRvwCmnt(@Valid RvwSpecialplanCmntSVO svo) {
		int cnt = rvwSpecialplanMainDbMapper.insertRvwCmnt(svo);

		RestResponse<RvwPromotionRVO> restResp = new RestResponse<>();
		restResp.setData(new RvwPromotionRVO());
		if(cnt > 0) {
			restResp.setResult(HttpStatus.OK, "등록 완료되었습니다.");
			
			// 프로모션 유효성 체크
			RvwPromotionRVO rvo = rvwSpecialplanDspDbMapper.selectRvwSpecialplanEventInfo(svo);
			
			if(rvo != null && StringUtil.isNotEmpty(rvo.getIntgEventId())) {
				restResp.setData(rvo);
			}			
		} else {
			restResp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, "등록 실패하였습니다.");
		}
		
		return restResp;
	}

	/**
	 * 리뷰 수정
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return boolean
	 * @throws
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public RestResponse<?> modifyRvwCmnt(@Valid RvwSpecialplanCmntSVO svo) {
		int cnt = rvwSpecialplanMainDbMapper.updateRvwCmnt(svo);

		RestResponse<?> restResp = new RestResponse<>();
		if(cnt > 0) {
			restResp.setResult(HttpStatus.OK, "수정 완료되었습니다.");
		} else {
			restResp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, "수정 실패하였습니다.");
		}
		
		return restResp;
	}

	/**
	 * 리뷰 삭제
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanCmntSVO
	 * @return boolean
	 * @throws
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public boolean removeRvwCmnt(@Valid RvwSpecialplanCmntSVO svo) {
		int cnt = rvwSpecialplanMainDbMapper.deleteRvwCmnt(svo);

		if(cnt > 0) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * 리뷰기획전 상세 조회 (방송프로그램ID 조건으로 조회)
	 *
	 * @author minsung.lee
	 * @since 2024. 7. 29.
	 * @param RvwSpecialplanSVO brdPgmId
	 * @return RvwSpecialplanRVO
	 * @throws
	 */
	@Override
	public RvwSpecialplanRVO getRvwSpecialplanDetailByPgmId(@Valid RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectRvwSpecialplanDetailByPgmId(svo);
	}

	/**
	 * 리뷰기획전 추천상품 조회
	 *
	 * @author
	 * @since 2025.02.06.
	 * @param RvwSpecialplanCtntCtlSVO
	 * @return RvwSpecialplanCtntWithProductRVO
	 * @throws
	 */
	@Override
	public RvwSpecialplanCtntWithProductRVO getRvwSpecialplanCtnt(@Valid RvwSpecialplanCtntCtlSVO svo) {
		// 상품정보 조회
		RvwSpecialplanCtntWithProductSVO productSvo = new RvwSpecialplanCtntWithProductSVO();
		productSvo.setCstId(svo.getCstId());
        productSvo.setExpoMmrClsfCd(svo.getExpoMmrClsfCd());
        productSvo.setRvwSpdpId(svo.getRvwSpdpId());
        productSvo.setRvwSpdpDtlId(svo.getRvwSpdpDtlId());
        productSvo.setRvwSpdpDtlCtntNo(svo.getRvwSpdpDtlCtntNo());
        productSvo.setSearchType(svo.getSearchType());
        productSvo.setPrdListType("rvwSpecialplan");
        List<ProductSummaryRVO> productSummaryList = productService.getRvwSpecialplanProductSummaryList(productSvo);
        
        // 상품유닛 조회
        RvwSpecialplanCtntWithProductRVO rvwSpecialplanCtnt = new RvwSpecialplanCtntWithProductRVO();
		
        // 상품정보가 있는 상품유닛만 노출 될 수 있게 prdIds 셋팅
        List<String> prdIdsList = productSummaryList.stream()
                .map(ProductSummaryRVO::getDpPrdId)
                .collect(Collectors.toList());
        String[] prdIdsArray = prdIdsList.toArray(new String[0]);
        svo.setPrdIds(prdIdsArray);
        if(prdIdsArray != null && prdIdsArray.length > 0) {
        	rvwSpecialplanCtnt.setCtntList(rvwSpecialplanDspDbMapper.selectRvwSpecialplanCtnt(svo));
        	rvwSpecialplanCtnt.setProductList(productSummaryList);
        }
        
		return rvwSpecialplanCtnt;
	}

	@Override
	public List<RvwSpecialplanRVO> selectRvwSpecialplanDetailList(RvwSpecialplanSVO svo) {
		return rvwSpecialplanDspDbMapper.selectRvwSpecialplanDetailList(svo);
	}

	@Override
	public PagingVO<RvwSpecialplanCmntRVO> getPgmRvwList(@Valid RvwSpecialplanCmntSVO svo) {
		PagingVO<RvwSpecialplanCmntRVO> pagingVO = new PagingVO<>(svo, rvwSpecialplanMainDbMapper.selectPgmRvwTotalCnt(svo));
		List<RvwSpecialplanCmntRVO> rvwCmntList = rvwSpecialplanMainDbMapper.selectPgmRvwList(svo);

		List<Integer> cmntNoList = rvwCmntList.stream()
				.map(RvwSpecialplanCmntRVO::getCmntNo)
				.collect(Collectors.toList());

		List<RvwSpecialplanCmntRVO> replyList = cmntNoList.isEmpty()
				? Collections.emptyList()
				: rvwSpecialplanMainDbMapper.selectPgmRvwReplyList(cmntNoList);

		Map<Integer, List<RvwSpecialplanCmntRVO>> replyMap = replyList.stream()
				.collect(Collectors.groupingBy(RvwSpecialplanCmntRVO::getUpperCmntNo));

		for (RvwSpecialplanCmntRVO comment : rvwCmntList) {
			comment.setPgmRvwReplyList(replyMap.getOrDefault(comment.getCmntNo(), new ArrayList<>()));
		}
		pagingVO.setList(rvwCmntList);

		return pagingVO;
	}

	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public RestResponse<RvwPromotionRVO> regPgmRvw(@Valid RvwSpecialplanCmntSVO svo) {
		int cnt = rvwSpecialplanMainDbMapper.insertRvwCmnt(svo);

		RestResponse<RvwPromotionRVO> restResp = new RestResponse<>();
		restResp.setData(new RvwPromotionRVO());
		if(cnt > 0) {
			restResp.setResult(HttpStatus.OK, "등록 완료되었습니다.");

			// 프로모션 유효성 체크
			RvwPromotionRVO rvo = rvwSpecialplanDspDbMapper.selectPgmRvwEventInfo(svo);

			if(rvo != null && StringUtil.isNotEmpty(rvo.getIntgEventId())) {
				restResp.setData(rvo);
			}
		} else {
			restResp.setResult(HttpStatus.INTERNAL_SERVER_ERROR, "등록 실패하였습니다.");
		}

		return restResp;
	}

}
