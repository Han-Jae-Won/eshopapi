package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageAlphaMapper;
import com.kth.nkshop.emtc.cstord.api.service.KtVoucherService;
import com.kth.nkshop.emtc.cstord.api.service.MypageAlphaService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummaryRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherRVO;
import com.kth.nkshop.emtc.domain.ord.ktVoucher.KtVoucherSVO;

@Service
public class MypageAlphaServiceImpl implements MypageAlphaService {

	private static final Logger LOG = LoggerFactory.getLogger(MypageAlphaServiceImpl.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MypageAlphaMapper mypageAlphaMapper;
	
    @Autowired
    private KtVoucherService ktVoucherService;
    
	/**
     * 알파포인트 및 소멸예정 합계 조회
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.cst.api.service.MyPageService#getSummaryAlphaPoint(com.kth.nkshop.emtc.domain.cst.myPage.alphaPoint.alphaPointSummarySVO)
     */
    @Override
    public AlphaPointSummaryRVO getSummaryAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) {
        return mypageAlphaMapper.getSummaryAlphaPoint(alphaPointSummarySVO);
    }

	/**
	 * 전환가능한 알파포인트 총합 조회
	 * @param alphaPointSummarySVO
	 * @return
	 */
	@Override
	public AlphaPointSummaryRVO getIntgTargetAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) {
		return mypageAlphaMapper.getIntgTargetAlphaPoint(alphaPointSummarySVO);
	}

	@Override
	public PagingVO<AlphaPointRVO> getAlphaPointList(AlphaPointSVO alphaPointSVO) {
		// TODO Auto-generated method stub
        //적립 탭 구분(100:적립/사용내역, 200:소멸예정 적립금)
        if ("100".equals(alphaPointSVO.getTabDiv())) {
            return getAlphaPoint(alphaPointSVO);
        } else {
            return getExtiExpeAlphaPoint(alphaPointSVO);
        }
	}
	
    private PagingVO<AlphaPointRVO> getAlphaPoint(AlphaPointSVO alphaPointSVO) {
        PagingVO<AlphaPointRVO>  pagingVo    = new PagingVO<>(alphaPointSVO, mypageAlphaMapper.getAlphaPointListCnt(alphaPointSVO));
        pagingVo.setList(mypageAlphaMapper.getAlphaPointList(alphaPointSVO));
        return pagingVo;
    }

    private PagingVO<AlphaPointRVO> getExtiExpeAlphaPoint(AlphaPointSVO alphaPointSVO) {
        PagingVO<AlphaPointRVO>  pagingVo    = new PagingVO<>(alphaPointSVO, mypageAlphaMapper.getExtiExpeAlphaPointListCnt(alphaPointSVO));
        pagingVo.setList(mypageAlphaMapper.getExtiExpeAlphaPointList(alphaPointSVO));
        return pagingVo;
    }

	@Override
	public AlphaPointInfoRVO getAlphaPointDetail(AlphaPointInfoSVO alphaPointInfoSVO) {
		AlphaPointInfoRVO rvo = new AlphaPointInfoRVO();
		
		List<AlphaPointInfoRVO> infoList = mypageAlphaMapper.getAlphaPointInfo(alphaPointInfoSVO);
		if(infoList != null && infoList.size() > 0) {
			rvo = infoList.get(0);
			String vchrNm = rvo.getVchrNm();
			double divideVchrAmt = rvo.getDivideVchrAmt();
			double defaultAmt = 1.0;
			String vchrAmtStr = Double.toString(divideVchrAmt).replace(".0","")+"만원권";
			if(divideVchrAmt < defaultAmt) {
				vchrAmtStr = Double.toString(divideVchrAmt*10).replace(".0","")+"천원권";
			}
			vchrNm = vchrNm+" "+vchrAmtStr;
			rvo.setVchrNm(vchrNm);
			rvo.setApnCnlYn("N");
			// 테스트 데이터 중 상품권 만료일자가 없는 경우가 있어서 null체크 추가
			// KSHOPSR-7070 전환 취소 가능 여부가 Y 인 조건 추가
			if("Y".equals(rvo.getVchrRvrtPssYn()) && rvo.getVldClDate() != null && rvo.getVchrVldClDate() != null) {
				long longNowDate = rvo.getNowDate().getTime();
				long longVldClDate = rvo.getVldClDate().getTime();
				long longVchrVldClDate = rvo.getVchrVldClDate().getTime();
				// 상품권 유효일자 이전 이면서 전환 알파포인트 소멸예정일 이전인 경우 
				if(longNowDate < longVldClDate && longNowDate < longVchrVldClDate) {
					if(rvo.getApnAmt().compareTo(BigDecimal.ZERO) != 0 && rvo.getApnCnvRmAmt().compareTo(BigDecimal.ZERO) != 0 && rvo.getApnAmt().compareTo(rvo.getApnCnvRmAmt()) == 0) {
						rvo.setVchrRmAmt(rvo.getVchrAmt().subtract(rvo.getTotalApnAmt()).add(rvo.getApnAmt()));	// 취소시 잔여 상품권 금액 계산
						rvo.setApnCnlYn("Y");
						// KT범용 상품권 이면서, 취소팝업으로 조회가 들어온 경우 환불 잔여 금액 조회 추가
						if("10".equals(rvo.getKtVchrClsfCd()) && StringUtil.isNotEmpty(alphaPointInfoSVO.getMdaTpCd())) {
							KtVoucherSVO voucherSvo = new KtVoucherSVO();
							voucherSvo.setVchrNo(rvo.getVchrNo());
							voucherSvo.setKtVchrReqsTpCd("100");
							voucherSvo.setReqsDtm(DateUtil.getToday("yyyyMMddHHmmss"));
							voucherSvo.setCstId(alphaPointInfoSVO.getCstId());
							voucherSvo.setMdaTpCd(alphaPointInfoSVO.getMdaTpCd());
							try {
								KtVoucherRVO voucherRvo = ktVoucherService.voucherAuth(voucherSvo);
								BigDecimal rmAmt = new BigDecimal(voucherRvo.getUsePssAmt());
								
								rvo.setVchrRmAmt(rmAmt.add(rvo.getApnAmt()));
							} catch (Exception e) {
								// TODO: handle exception
								LOG.debug("상품권 조회 시 오류 발생 !!!!");
								rvo.setVchrRmAmt(rvo.getApnAmt());
								rvo.setApnCnlYn("N");
							}
						}
					}
				}
			}
		}
		
		return rvo;
	}

	@Override
	public AlphaPointSummaryRVO getRfnPssAlphaPoint(AlphaPointSummarySVO alphaPointSummarySVO) {
		return mypageAlphaMapper.getRfnPssAlphaPoint(alphaPointSummarySVO);
	}

}
