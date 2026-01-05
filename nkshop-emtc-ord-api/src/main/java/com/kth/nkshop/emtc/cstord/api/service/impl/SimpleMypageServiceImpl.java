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
package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import com.kth.nkshop.emc.cstord.web.mask.MaskRules;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.EncoderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.CipherException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CipherUtil;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emtc.cstord.api.dao.dspdb.SimpleMypageDspDbMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.SimpleMypageMapper;
import com.kth.nkshop.emtc.cstord.api.service.SimpleMypageService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.CsInfoSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemDetailRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductPriceChangeDetailRVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;

import static com.kth.nkshop.emc.common.util.CodeConstants.*;

/**
 * 클래스에 대한 상세 설명
 *
 * @author goldfish
 * @since 2019. 2. 8.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 2. 8.  goldfish  최초 생성
 * </pre>
 */
@Service
public class SimpleMypageServiceImpl implements SimpleMypageService{

	private static final Logger LOG = LoggerFactory.getLogger(SimpleMypageServiceImpl.class);
	
	private static final String SR_LCLS_ID = "13";
    private static final String SR_MCLS_ID = "11";
    private static final String SR_SCLS_ID = "06";
    private static final String ORD_MDA_TP_CD = "62";
    private static final String INSTPR_ID = "JOIN";
    
	@Autowired
	SimpleMypageMapper simpleMypageMapper;
	
	@Autowired
	SimpleMypageDspDbMapper dspMapper;
	
	@Autowired
    private Aes256Cipher cipher;
	/**
	 * 회원 상품평 대상 상품 목록 조회
	 *
	 * @author goldfish
	 * @since 2019. 2. 8.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public PagingVO<AssessmentProductRVO> findProductListToAssessment(AssessmentProductSVO svo) throws RestException {
		PagingVO<AssessmentProductRVO> pagingVo = new PagingVO<>(svo, simpleMypageMapper.selectProductListToAssessmentCnt(svo));
		List<AssessmentProductRVO> rvo = simpleMypageMapper.selectProductListToAssessment(svo);
		
		for (AssessmentProductRVO prd : rvo) {
			if ("Y".equals(prd.getGfInclYn())) {
				prd.setGfList(dspMapper.selectGfProductList(prd));
			}
		}
		
        pagingVo.setList(rvo);
        
        return pagingVo;
	}
	
	/**
	 * 상품평 평가항목 목록 조회
	 *
	 * @author
	 * @since 
	 * @param
	 * @return
	 * @throws RestException
	 */
	public List<ProductEvaluationItemMasterRVO> getProductEvaluationItemList(ProductEvaluationItemSVO svo){
    	List<ProductEvaluationItemMasterRVO> prdEvalItemList = simpleMypageMapper.getProductEvaluationItemList(svo);
    	LOG.info("getProductEvaluationItemList-------------------------1 : ");
    	if(prdEvalItemList != null && prdEvalItemList.size() > 0) {
    		LOG.info("getProductEvaluationItemList-------------------------2 : ");
			List<ProductEvaluationItemDetailRVO> prdEvalItemDetailList = simpleMypageMapper.getProductEvaluationItemDetailList(svo);
			LOG.info("getProductEvaluationItemList-------------------------3 : ");
			if(prdEvalItemDetailList != null && prdEvalItemDetailList.size() > 0) {
				LOG.info("getProductEvaluationItemList-------------------------4 : prdEvalItemList size" + prdEvalItemList.size());
				for(ProductEvaluationItemMasterRVO eval : prdEvalItemList) {
					LOG.info("getProductEvaluationItemList-------------------------5 eval : " + eval);
					List<ProductEvaluationItemDetailRVO> dList = prdEvalItemDetailList.stream().filter(p -> p.getPrdEvalArcSeq() == eval.getPrdEvalArcSeq()).collect(Collectors.toList());
					LOG.info("getProductEvaluationItemList-------------------------6 : ");
					if(dList != null && dList.size() > 0) {
						LOG.info("getProductEvaluationItemList-------------------------7 : ");
						eval.setProductEvalItemDetailList(dList);
					}
					LOG.info("getProductEvaluationItemList-------------------------8 : ");
				}
			}

			prdEvalItemList = prdEvalItemList.stream()
					.filter(p -> p.getProductEvalItemDetailList() != null && !p.getProductEvalItemDetailList().isEmpty())
					.collect(Collectors.toList());
		}
    	LOG.info("getProductEvaluationItemList-------------------------9 prdEvalItemList: " + prdEvalItemList);
		return prdEvalItemList;
	}
	
	
	/**
	 * 찜상품 목록 조회
	 *
	 * @author goldfish
	 * @since 2019. 2. 8.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public PagingVO<WishProductRVO> findWishProduct(WishProductSVO svo) throws RestException {
	    PagingVO<WishProductRVO> pagingVo = new PagingVO<>(svo, simpleMypageMapper.selectWishProductCnt(svo));
	    List<WishProductRVO> rvo = simpleMypageMapper.selectWishProduct(svo);
	    
	    /* KSHOPSR-11270 마이쇼핑 찜목록 팩상품 이미지 미노출 오류 수정 */
	    if(rvo != null && rvo.size() > 0) {
	    	for(WishProductRVO wPrd : rvo) {
	    		if("50".equals(wPrd.getPrdClsfCd()) && svo.getClientMediaType() != null) {
	    			// 팩상품 이미지 없을 경우
	    			if(wPrd.getImgPtNm() == null || wPrd.getImgFlNm() == null) {
		    			svo.setPrdId(wPrd.getPrdId());
		    			// 팩상품 정보 조회
		    			WishProductRVO pkPrdImgInfo = dspMapper.selectPackProductInfo(svo);
		    			if(pkPrdImgInfo != null) {
	    					wPrd.setImgFlNm(pkPrdImgInfo.getImgFlNm());
	    					wPrd.setImgPtNm(pkPrdImgInfo.getImgPtNm());
	    				}
	    			}
	    		}
	    	}
	    }
	    
	    pagingVo.setList(rvo);
	    return pagingVo;
	}

	@Override
	public int findWishProductCount(WishProductSVO svo) throws RestException {
		return dspMapper.selectWishProductCnt(svo);
	}

	@Override
	public WishProductSaveSVO findAlreadyAddYn(String cstId, String prdId) {
		return simpleMypageMapper.selectAlreadyAddYn(cstId, prdId);
	}
	
	/**
	 * 찜상품 등록
	 *
	 * @author goldfish
	 * @since 2019. 2. 8.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public int addWishProduct(WishProductSaveSVO svo) throws RestException {
		return simpleMypageMapper.insertWishProduct(svo);
	}
	
	/**
	 * 찜상품 삭제
	 *
	 * @author goldfish
	 * @since 2019. 2. 8.
	 * @param listSvo
	 * @return
	 * @throws RestException
	 */
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int removeWishProduct(WishProductRemoveSVO listSvo) throws RestException {
		return simpleMypageMapper.deleteWishProduct(listSvo);
	}
	
	/**
	 * CS정보 조회
	 * @author goldfish
	 * @since 2019. 2. 13.
	 * @param svo
	 * @return
	 * @throws RestException
	 */
	@Override
	public List<CsInfoRVO> findCsInfo(CsInfoSVO svo) throws RestException {
		if(!StringUtil.isEmpty(svo.getOrdId())) {
			try {
				svo.setCstId(simpleMypageMapper.selectCstIdFromOrderNo(svo.getOrdId()));
			} catch (Exception e) {
				LOG.error("Error :" + e.toString());
	            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"CS정보 확인에 필요한 고객번호를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());
			}
		}
		try {
			//ORD_SR_M 의 SR_PGS_STS_CD 가 900(완료)인 데이터만 조회한다(처리완료(SR_PGS_STS_CD:900)된 CS건에 대해 처리결과(SR_HNG_STT_CNN)만을 가져간다)
			return simpleMypageMapper.selectCsInfo(svo);
		} catch (Exception e) {
			LOG.error("Error :" + e.toString());
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"CS정보를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());
		}
//		return simpleMypageMapper.selectCsInfo(svo);
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public CsInfoSaveRVO addCsInfo(CsInfoSaveSVO svo) throws RestException {
		
		//파라미터 세팅
		if(StringUtil.isEmpty(svo.getCstId()) && !StringUtil.isEmpty(svo.getOrdId())) {
			svo.setCstId(simpleMypageMapper.selectCstIdFromOrderNo(svo.getOrdId()));
		}else {
			svo.setCstId("999999999999");
		}
		if(!StringUtil.isEmpty(svo.getGu())) {
			setSrClsId(svo);
		}else {
			svo.setSrLclsId(SR_LCLS_ID);
	        svo.setSrMclsId(SR_MCLS_ID);
	        svo.setSrSclsId(SR_SCLS_ID);
		}
		
		svo.setSrPgsStsCd("100");
		svo.setCstTelno(svo.getCstArTelno()+svo.getCstTelofTelno()+svo.getCstEchTelno());
		svo.setEmailReqsYn("N");
		svo.setSmsReqsYn("N");
		svo.setStrgTpCd("0");
		svo.setEmerYn("N");
		svo.setInstprId(INSTPR_ID);
		svo.setMdfprId(INSTPR_ID);
		svo.setDlrTnrYn("N");
		svo.setOrdMdaTpCd(ORD_MDA_TP_CD);
		svo.setSrHngSeq("100");
		svo.setSrHngStsCd("10");
		svo.setDpYn("Y");
		svo.setDelYn("N");
		svo.setSrHngSttCnn(StringUtil.nl2br(svo.getSrHngSttCnn()));
		svo.setReLdinYn("N");
		svo.setLdinTpCd("1");
		//BO에서 가져온 srId 조합
		svo.setSrId(simpleMypageMapper.getSrIdSequenceNo());
		CsInfoSaveRVO saveRvo = new CsInfoSaveRVO();
		if(simpleMypageMapper.insertCsInfoMaster(svo) > 0 && simpleMypageMapper.insertCsInfoDetail(svo) > 0) {
			saveRvo.setCstId(svo.getCstId());
			saveRvo.setSrId(svo.getSrId());
		}
		return saveRvo;
	}
	
	@Override
	public PagingVO<RefundAccountRVO> findRefundAccount(RefundAccountSVO svo) throws RestException {
		String acnNo = null;
		if (StringUtil.isNotEmpty(svo.getAccountEncryptYn()) && CodeConstants.YN_N.equals(svo.getAccountEncryptYn())) {
			acnNo = svo.getAcnNo();
		} else {
			acnNo = cipher.encrypt(svo.getAcnNo());
		}
		
	    svo.setAcnNo(acnNo);
		PagingVO<RefundAccountRVO> pagingVo = new PagingVO<>(svo, simpleMypageMapper.selectRefundAccountCnt(svo));
        pagingVo.setList(simpleMypageMapper.selectRefundAccount(svo));
        for(int i=0; i<pagingVo.getList().size(); i++) {
        	pagingVo.getList().get(i).setEncryptAcnNo(pagingVo.getList().get(i).getAcnNo());
            pagingVo.getList().get(i).setAcnNo(cipher.decrypt(pagingVo.getList().get(i).getAcnNo()));
			pagingVo.getList().get(i).setMaskAcnNo(StringUtil.getMaskingAccNum(pagingVo.getList().get(i).getAcnNo()));
        }
        return pagingVo;
	}
	
    @Override
    public List<PgBankCodeVO> getBankList() throws RestException {
        return simpleMypageMapper.selectPgBankCdInfo();
    }

    @Override
	public int findRefundAccountAlreadyAddYn(RefundAccountSaveSVO svo) throws RestException {
        if(svo.getAcnNo()!=null&&svo.getAcnNo()!=""&&!"".equals(svo.getAcnNo())) {
            svo.setAcnNo(cipher.encrypt(svo.getAcnNo()));
        }
        int count = simpleMypageMapper.selectRefundAccountAlreadyAddYn(svo);
        svo.setAcnNo(cipher.decrypt(svo.getAcnNo()));
		return count;
	}
	
    @Override
    public RefundAccountRVO findBasicAccountDetail(String cstId) throws RestException {
        RefundAccountRVO rvo = simpleMypageMapper.selectBasicAccountDetail(cstId);
        if(rvo!=null) {
            String acnNo = cipher.decrypt(rvo.getAcnNo());
            rvo.setAcnNo(acnNo);
        }
        return rvo;
    }

    @Override
	public int findBasicAccountCnt(String cstId) throws RestException {
		return simpleMypageMapper.selectBasicAccountCnt(cstId);
	}
	@Override
	public String findBnId(String pgCoBnCdVal) throws RestException {
		return simpleMypageMapper.selectBnId(pgCoBnCdVal);
	}
	@Override
	public int addRefundAccount(RefundAccountSaveSVO svo) throws RestException {
		svo.setBscAcnYn(StringUtil.isEmpty(svo.getBscAcnYn()) ? "N" : svo.getBscAcnYn());
		svo.setSelfAcnYn(StringUtil.isEmpty(svo.getSelfAcnYn()) ? "N" : svo.getSelfAcnYn());
		svo.setUseYn("Y");	//사용여부
		/*환불계좌 암호화처리*/
		if(svo.getAcnNo()!=null&&svo.getAcnNo()!="") {
		    svo.setAcnNo(cipher.encrypt(svo.getAcnNo()));
		}
		return simpleMypageMapper.insertRefundAccount(svo);
	}
	
	@Override
	public int modifyRefundAccount(RefundAccountSaveSVO svo) throws RestException {
		int result = 0;
		List<String> acnNos = new ArrayList<String>();
		svo.setAcnNo(cipher.encrypt(svo.getAcnNo()));
		svo.setPreAcnNo(svo.getPreAcnNo());
		acnNos.add(svo.getPreAcnNo());
	    svo.setBscAcnYn(StringUtil.isEmpty(svo.getBscAcnYn()) ? "N" : svo.getBscAcnYn());
		svo.setSelfAcnYn(StringUtil.isEmpty(svo.getSelfAcnYn()) ? "N" : svo.getSelfAcnYn());
        /*환불계좌 암호화처리*/
		int alreadyRefund = simpleMypageMapper.selectAlreadyRefundUseN(svo);
		if(alreadyRefund>0) {
		    result = simpleMypageMapper.updateAlreadyRefundAccount(svo);
		    RefundAccountRemoveSVO removeSvo = new RefundAccountRemoveSVO();
		    removeSvo.setAcnNos(acnNos);
		    removeSvo.setCstId(svo.getCstId());
//			기쇼 통합으로 인한 데이터 정합성 이상으로 삭제처리 제거   
//		    simpleMypageMapper.deleteRefundAccount(removeSvo);
		}else {
		    result = simpleMypageMapper.updateRefundAccount(svo);
		}
		return result;
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int removeRefundAccount(RefundAccountRemoveSVO listSvo) throws RestException {
	    List<String> acnNos = new ArrayList<String>();
	    for(int i=0;i<listSvo.getAcnNos().size();i++) {
	    	String acnNo = null;
	    	if (StringUtil.isNotEmpty(listSvo.getAccountEncryptYn()) && CodeConstants.YN_N.equals(listSvo.getAccountEncryptYn())) {
	    		acnNo = listSvo.getAcnNos().get(i);
	    	} else {
	    		acnNo = cipher.encrypt(listSvo.getAcnNos().get(i));
	    	}
	        acnNos.add(acnNo);
	    }


	    // 계좌번호 삭제 이력 입력 처리 추가 2022-08-16 by Andrew Kim
		if(null != acnNos && 0 < acnNos.size()) {
	    	Map<String, Object> insertMap = new HashMap<String, Object>();
	    	insertMap.put("cstId", listSvo.getCstId());
	    	insertMap.put("instprId", listSvo.getInstprId());
	    	insertMap.put("mdfprId", listSvo.getMdfprId());
	    	for(int i =0; i < acnNos.size(); i++) {
	    		insertMap.put("acnNo", String.valueOf(acnNos.get(i)));

				simpleMypageMapper.insertRfnDelH(insertMap);
				insertMap.remove("acnNo");
			}
		}

	    listSvo.setAcnNos(acnNos);
	    LOG.info("=====mdfprid : " + listSvo.getMdfprId());
		return simpleMypageMapper.deleteRefundAccount(listSvo);
		//return simpleMypageMapper.updateRfnInfo(listSvo);    // 환불계좌를 삭제하지 않고 USE_YN 값만 N 으로 업데이트 하도록 수정 2022-08-05 by Andrew Kim
	}
	
	private LocalDateTime convertToLocalDateTimeViaInstant(Date dateToConvert) {
		if (dateToConvert == null) {
			return null;
		}
		return dateToConvert.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
	}
	
	private void setSrClsId(CsInfoSaveSVO svo) {
// 		gu - CS구분값 (반품 : 기타 - 99 / 1:1상담 :  상품 - 10, 배송 - 20, 취소 - 30, 반품 - 40, 교환 - 50, 기타 - 60 / 기타 : 긴급문의 - 91, 미수령신고 - 92, 주문실패 - 93, 출고전반품 - 94 / 일반 - 90)
		svo.setSrLclsId("13");	//대분류코드
		switch(svo.getGu()) {
		case "99" : // 반품 - 기타
	        svo.setSrMclsId("10");
	        svo.setSrSclsId("01");
	        break;
	    case "10" :  // 1:1상담 - 상품
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("01");
	        break;
	    case "20" :  // 1:1상담 - 배송
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("02");
	        break;
	    case "30" :  // 1:1상담 - 취소
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("03");
	        break;
	    case "40" :  // 1:1상담 - 반품
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("04");
	        break;
	    case "50" :  // 1:1상담 - 교환
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("05");
	        break;
	    case "60" :  // 1:1상담 - 기타
	        svo.setSrMclsId("11");
	        svo.setSrSclsId("06");
	        break;
	    case "91" :  // 기타 - 긴급문의
	        svo.setSrMclsId("12");
	        svo.setSrSclsId("01");
	        break;
	    case "92" :  // 기타 - 미수령신고
	        svo.setSrMclsId("12");
	        svo.setSrSclsId("02");
	        break;
	    case "93" :  // 기타 - 주문실패
	        svo.setSrMclsId("12");
	        svo.setSrSclsId("03");
	        break;
	    case "94" :  // 기타 - 출고전반품
	        svo.setSrMclsId("12");
	        svo.setSrSclsId("04");
	        break;
	    case "90" :  // 일반
	    	svo.setSrLclsId("90");
	        svo.setSrMclsId("26");
	        svo.setSrSclsId("01");
	        break;
	    default : 
	    	svo.setSrLclsId(SR_LCLS_ID);
	        svo.setSrMclsId(SR_MCLS_ID);
	        svo.setSrSclsId(SR_SCLS_ID);
	        break;
		}
	}
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int nonCstRemoveRefundAccount(RefundAccountRemoveSVO listSvo) throws RestException {
	    return simpleMypageMapper.deleteRefundAccount(listSvo);
	}

	@Override
	public List<SrClsDto> getSrClsList(SrClsDto vo) throws RestException {
		return simpleMypageMapper.selectSrClsList();
	}

	@Override
	public PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookGroupList(MobilePhoneAddressSVO svo) throws RestException {
		PagingVO<MobilePhoneAddressRVO> pagingVo = new PagingVO<>(svo, simpleMypageMapper.selectCustomerAddressBookGroupListCnt(svo));
		List<MobilePhoneAddressRVO> rvo = simpleMypageMapper.selectCustomerAddressBookGroupList(svo);
		pagingVo.setList(rvo);
		return pagingVo;
	}

	@Override
	public PagingVO<MobilePhoneAddressRVO> selectCustomerAddressBookDetailList(MobilePhoneAddressSVO svo) throws RestException {
		PagingVO<MobilePhoneAddressRVO> pagingVo = new PagingVO<>(svo, simpleMypageMapper.selectCustomerAddressBookDetailListCnt(svo));
		List<MobilePhoneAddressRVO> rvo = simpleMypageMapper.selectCustomerAddressBookDetailList(svo);
		pagingVo.setList(rvo);
		return pagingVo;
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int upsertCustomerAddressBookGroup(List<MobilePhoneAddressSVO> list) throws RestException {
		int result = 0;
		for (MobilePhoneAddressSVO item : list) {
			result += simpleMypageMapper.upsertCustomerAddressBookGroup(item);
		}
		return result;
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int insertCustomerAddressBookDetail(List<MobilePhoneAddressSVO> list) throws RestException {
		int result = 0;
		for (MobilePhoneAddressSVO item : list) {
			result += simpleMypageMapper.insertCustomerAddressBookDetail(item);
		}
		return result;
	}


	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int deleteCustomerAddressBookGroup(MobilePhoneAddressSVO svo) throws RestException {
		int result = 0;
		result += simpleMypageMapper.deleteCustomerAddressBookGroup(svo);
		result += simpleMypageMapper.updateCustomerAddressBookGroup(svo);
		return result;

	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int updateCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException {
		int result = 0;
		for (MobilePhoneAddressSVO item : svoList) {
			if (MaskRules.isMaskedName(item.getAddrbkDtlNm())) {
				item.setAddrbkDtlNm(null);
			}
			if (MaskRules.isMaskedTel(item.getMblTelno())) {
				item.setMblTelno(null);
			}
			result += simpleMypageMapper.updateCustomerAddressBookDetail(item);
		}
		return result;
	}

	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	public int deleteCustomerAddressBookDetail(List<MobilePhoneAddressSVO> svoList) throws RestException {
		int result = 0;
		for (MobilePhoneAddressSVO item : svoList) {
			result += simpleMypageMapper.deleteCustomerAddressBookDetail(item);
		}
		return result;
	}
	
	@Override
	public RefundAccountRVO selectFindRefundAccount(RefundAccountSVO svo) throws RestException {
		List<RefundAccountRVO> accList = simpleMypageMapper.selectFindRefundAccount(svo);
		
		if (accList == null || accList.isEmpty()) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR.toString(),"조회할 계좌정보가 없습니다."); 
		}
		
		return accList.get(0);
    }
}
