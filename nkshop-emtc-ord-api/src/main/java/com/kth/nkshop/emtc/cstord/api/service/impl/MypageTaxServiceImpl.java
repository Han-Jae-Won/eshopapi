package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.validation.Valid;

import com.kth.nkshop.emc.common.annotation.IntegrityConstraint;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.OrderErrorCodeException;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.DateUtil;
import com.kth.nkshop.emc.common.util.PgConstants;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.CustomerMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageClaimMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageOrderMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageTaxMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PgMidInfoMapper;
import com.kth.nkshop.emtc.cstord.api.service.MailService;
import com.kth.nkshop.emtc.cstord.api.service.MypageTaxService;
import com.kth.nkshop.emtc.cstord.api.service.NaverPayService;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailRVO;
import com.kth.nkshop.emtc.domain.cst.mail.MailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderCashReceiptSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDlvRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDsnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderUsePnRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.BusinessInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdBscInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttOrdInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttPayInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.DealSttSellerInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.MypageDlvPayRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.tax.TaxSVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayCheckBodyTransRVO;
import com.kth.nkshop.emtc.domain.ord.naverpay.NaverPayTransSVO;
import com.kth.nkshop.emtc.domain.ord.order.PayTransVO;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MypageTaxServiceImpl implements MypageTaxService{
	
	private static final Logger LOG = LoggerFactory.getLogger(MypageTaxServiceImpl.class);
 
    @Autowired
    private MypageTaxMapper mypageTaxMapper;
    
	@Autowired
	private MypageOrderMapper mypageOrderMapper;
	
	@Autowired
	private Aes256Cipher cipher;
	
	@Autowired
    private NaverPayService naverPayService;
	
	@Autowired
	private MypageClaimMapper mypageClaimMapper;
	
	@Autowired
    private PgMidInfoMapper pgMidInfoMapper;
	
	@Autowired
	private MailService mailService;
	
    @Autowired
    private CustomerMapper customerMapper;
    
    @Override
   	public BusinessInfoRVO getBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	BusinessInfoRVO rvo =  mypageTaxMapper.selectBusinessInfo(svo);
    	
    	if (StringUtil.isEmpty(rvo)) {
    		rvo = new BusinessInfoRVO();
    		rvo.setExistBusinessInfoYN("N");
    	} else {
    		rvo.setExistBusinessInfoYN("Y");
    	}
    	
    	return rvo;
   	}

    @Override
    public boolean insertBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	CommonUtil.setEcSystemId(svo);
    	return mypageTaxMapper.insertBusinessInfo(svo) > 0;
    }

    @Override
    public boolean updateBusinessInfo(BusinessInfoSVO svo) throws RestException {
    	CommonUtil.setEcSystemId(svo);
    	return mypageTaxMapper.updateBusinessInfo(svo) > 0;
    }


	@Override
	public PagingVO<MypageOrderRVO> searchOrderTaxList(MypageOrderSVO svo) throws RestException {
		PagingVO<MypageOrderRVO> pagingVo = new PagingVO<>(svo, mypageTaxMapper.selectOrderTaxListCnt(svo));
		List<MypageOrderRVO> mypageOrderRVOList = mypageTaxMapper.selectOrderTaxList(svo);
		
		if(mypageOrderRVOList.size() > 0) {
			for(MypageOrderRVO rvo:mypageOrderRVOList) {
				int ordQty = 0;
				String taxDpYn = "Y";
				int clsfCd10Cnt = 0;									//일반주문 건
				List<MypageOrderProductRVO> excOrderList = new ArrayList<MypageOrderProductRVO>();	//교환 리스트
				List<MypageOrderProductRVO> rtnOrderList = new ArrayList<MypageOrderProductRVO>();	//반품 리스트
				BigDecimal payiAmtTot = BigDecimal.ZERO;				//총 결제 금액
				BigDecimal rfnPssAmtTot = BigDecimal.ZERO;				//총 환불가능 금액
				BigDecimal cardPayiAmtTot = BigDecimal.ZERO;			//카드 총 결제 금액
				BigDecimal cardRfnPssAmtTot = BigDecimal.ZERO;			//카드 총 환불가능 금액
				int ordStsCd10Exc = 0;
				int ecpnPrdYnCnt = 0;									//E-쿠폰 상품의 경우 현금영수증 버튼 미노출 처리를 위한 추가
				int ordStsCd80Exc = 0; // 배송완료건 
				String cartOrderYn = "N"; //장바구니 주문건 여부 
				
				// 세금계산서 제외 상품 건수 체크 
				int excPrdCnt = 0;
				
				for (MypageOrderProductRVO prd : rvo.getProductList()) {
					if(Integer.parseInt(prd.getOrdStsCd()) > 10 && Integer.parseInt(prd.getOrdStsCd()) < 80) {		// 주문상태가 결제완료 ~ 배송완료전 건 
						ordStsCd10Exc = ordStsCd10Exc+1;
					}
					
					if(CodeConstants.ORD_STS_80.equals(prd.getOrdStsCd())) {		//주문상태가 배송완료건 체크
						ordStsCd80Exc = ordStsCd80Exc+1;
					}
					
					//E-쿠폰 상품의 경우 현금영수증 버튼 미노출 처리를 위한 추가
					if("Y".equals(prd.getEcpnPrdYn())) {
						ecpnPrdYnCnt = ecpnPrdYnCnt+1;
					}
					
					// 제외 상품 체크
					if("0".equals(prd.getTxtnClsfCd())) {
						excPrdCnt = excPrdCnt+1;
					} else if("Y".equals(prd.getEcpnPrdYn())) {
						excPrdCnt = excPrdCnt+1;
					} else if("10".equals(prd.getPrdSpTpCd())) {
						excPrdCnt = excPrdCnt+1;
					} else if("Y".equals(prd.getOssDrctPrchYn())) {
						excPrdCnt = excPrdCnt+1; 
					} else {
						// 상품대분류 쿠폰(90)
						if("90".equals(prd.getPrdLclsId())) {
							excPrdCnt = excPrdCnt+1;
						} 
						// 상품대분류 문화서비스(70)
						else if("70".equals(prd.getPrdLclsId())) {
							// 상품중분류 여행/예약서비스(05), 상품권/할인권(06), 금융/보험서비스(07), 렌탈/생활서비스(08)
							if("05".equals(prd.getPrdMclsId()) || "06".equals(prd.getPrdMclsId()) || "07".equals(prd.getPrdMclsId()) || "08".equals(prd.getPrdMclsId())) {
								excPrdCnt = excPrdCnt+1;
							}
						}
					}
					
					ordQty = ordQty + prd.getRmQty();
					LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") prd.getOrdClsfCd() :"+prd.getOrdClsfCd());
					if(CodeConstants.ORD_CLSF_10.equals(prd.getOrdClsfCd())) {
						clsfCd10Cnt = clsfCd10Cnt+1;
					} else if(CodeConstants.ORD_CLSF_40.equals(prd.getOrdClsfCd())) {
						excOrderList.add(prd);
					} else if(CodeConstants.ORD_CLSF_30.equals(prd.getOrdClsfCd())) {
						rtnOrderList.add(prd);
					}
					LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") prd.getOrdStsCdNm() :"+prd.getOrdStsCdNm());
					if(CodeConstants.ORD_CLSF_10.equals(prd.getOrdClsfCd())) {
						if("Y".equals(taxDpYn) && !"배송완료".equals(prd.getOrdStsCdNm())) taxDpYn = "N";
					}
				}
				
				// 교환/반품 배송비 결제 내역 조회
				List<MypageDlvPayRVO> dlvPayList = mypageTaxMapper.selectOrderDlvPay(rvo.getOrgOrdId());
				
				int cardExnDlvPay = 0;	// 세금계산서 신청 가능 건수
				int cardRtnDlvPay = 0;	// 세금계산서 신청 가능 건수
				int rtnDlvSubPay = 0;	// 차감 결제
				int dlvMtdTpCdCnt = 0;	// 당사 배송비 건수 (dlrId가 100001인 경우)
				
				//교환,반품 신청 건이 있는 경우
				if(excOrderList.size() > 0) {
					if(dlvPayList.size() > 0) {
						for(MypageDlvPayRVO dlv:dlvPayList) {
							// 고환배송비가 카드납이면서 당사 배송인 경우 세금계산서 신청 가능
							if(CodeConstants.ORD_CLSF_40.equals(dlv.getDlvfOtkClsfCd()) && "01".equals(StringUtil.defaultString(dlv.getPayMnsCtlId(),"")) && "100001".equals(dlv.getDlrId())){
								cardExnDlvPay = cardExnDlvPay+1;
							}
						}
					}
				} 
				
				// 전체 반품 리스트 체크 로직에 쓰이는 부분
				if(rtnOrderList.size() > 0) {
					if(dlvPayList.size() > 0) {
						for(MypageDlvPayRVO dlv:dlvPayList) {
							// 반품배송비가 카드납이면서 당사 배송인 경우 세금계산서 신청 가능
							if(CodeConstants.ORD_CLSF_30.equals(dlv.getDlvfOtkClsfCd()) && "01".equals(StringUtil.defaultString(dlv.getPayMnsCtlId(),"")) && "100001".equals(dlv.getDlrId())){
								cardRtnDlvPay = cardRtnDlvPay+1;
							}
							// 차감 결제인 경우 (카드,적립금 포함)
							if(CodeConstants.ORD_CLSF_30.equals(dlv.getDlvfOtkClsfCd()) && "".equals(StringUtil.defaultString(dlv.getPayMnsCtlId(),"")) && "100001".equals(dlv.getDlrId())) {
								rtnDlvSubPay = rtnDlvSubPay+1;
							}
							// 당사 주문배송비 상품 카운트
							if(CodeConstants.ORD_CLSF_10.equals(dlv.getDlvfOtkClsfCd()) && "100001".equals(dlv.getDlrId())) {
								dlvMtdTpCdCnt = dlvMtdTpCdCnt;
							}
						}
					}
				}
				
				// KSHOPSR-4921 주문상품 과 제외 상품건수가 같은 경우 세금신청서 버튼 미노출 처리 
				if(rvo.getProductList().size() == excPrdCnt) {
					taxDpYn = "N";
				}
				
				LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") clsfCd10Cnt, excOrderList.size(), rtnOrderList.size(), taxDpYn :"+clsfCd10Cnt+", "+excOrderList.size()+", "+rtnOrderList.size()+", "+taxDpYn);
				
				MypageOrderDetailSVO myOrdDetailSvo = new MypageOrderDetailSVO();
				myOrdDetailSvo.setOrdId(rvo.getOrgOrdId());
				//버튼 노출 여부
				String ButtonYn = mypageOrderMapper.selectOrderButtonYn(myOrdDetailSvo.getOrdId()); // ordId임
				rvo.setReceiptsCardYn(ButtonYn);	// 거래 내역서 노출 여부

				// 결재 정보
				List<MypageOrderPayRVO> payList = mypageOrderMapper.selectOrderPay(myOrdDetailSvo);
				
				// 세금계산서 발급 진행 여부 flag(taxinvcFlag) (0: 발급대기, 1: 발급완료, 2: 신청, 3: 미제공 )
				rvo.setTaxinvcFlag("3");
				
				int cardTaxCnt = 0;		//카드결제 내역 건수
				int dlvTaxCnt = 0;		//교환/반품 배송비 건수
				int cardDlvTaxCnt = 0;	//카드결제 교환/반품 배송비 건수
				int dlvExnDlvCnt = 0;	//카드결제 교환/반품 당사 배송비 건수
				for (MypageOrderPayRVO pay : payList) {
					payiAmtTot = payiAmtTot.add(pay.getPayiAmt());
					rfnPssAmtTot = cardRfnPssAmtTot.add(pay.getRfnPssAmt());
					if (pay.getPayMnsIdNo() != null) {
						pay.setPayMnsIdNo(cipher.decrypt(pay.getPayMnsIdNo()));
					}
					
					if ("02".equals(pay.getPayMnsCtlId()) && "10".equals(pay.getPayStsCd())) {
						rvo.setPartCnlPssYn("N");
					}
					
					if ("10".equals(pay.getPayMnsCtlId()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
						rvo.setPartCnlPssYn("N");
					}
					
					if (ordQty > 1 && Integer.parseInt(pay.getPayMnsCtlId()) < 51 && "N".equals(pay.getParCnlPssYn()) && pay.getRfnPssAmt().compareTo(BigDecimal.ZERO) != 0) {
						rvo.setPartCnlPssYn("N");
					}
					/**
		             * 영수증 조회 통장 (02) 계좌이체 (12) K뱅크페이 (33)일 경우에만 조회버튼 활성화
		             * 결제 수단이 무통장 + 적립금 등 복수개일 경우가 생길수 있어서 for문에서 처리
		             */
					//2021.05.04 수정
					//2021.12.01 알파포인트 결제 현금영수증 추가
		            if ((PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pay.getPayMnsCtlId())) 
		            		|| (PgConstants.PAY_MNS_CTL_ID_BANK.equals(pay.getPayMnsCtlId()))
							|| (PgConstants.PAY_MNS_CTL_ID_KPAY.equals(pay.getPayMnsCtlId())) 
							|| (PgConstants.PAY_MNS_CTL_ID_KAKAO_BANK.equals(pay.getPayMnsCtlId()))
							|| (PgConstants.PAY_MNS_CTL_ID_PAYCO_BANK.equals(pay.getPayMnsCtlId()))
							|| (PgConstants.PAY_MNS_CTL_ID_TOSS_POINT.equals(pay.getPayMnsCtlId()))
							|| (PgConstants.PAY_MNS_CTL_ID_ALPHAPOINT.equals(pay.getPayMnsCtlId()))
							|| (PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pay.getPayMnsCtlId()))
						) {
		                rvo.setReceiptsYn(ButtonYn);
		            }
					//2021.05.04 수정
		            //네이버페이 계좌이체일 경우 영수증 조회 버튼
					//20210429 네이버페이 추가 (34) 현재 현금영수증만 구현. 카드결제까지 구현하게 되면 로그테이블에서 현금인지 카드인지 구분을 다시해야 함
		            if (PgConstants.PAY_MNS_CTL_ID_NAVERPAY.equals(pay.getPayMnsCtlId())) {
		            	//네이버페이 결제 후 현금영수증데이터는 배치로 작업되기 때문에 데이터가 있을때만 보여야 함.
						MypageOrderCashReceiptSVO rcpSvo = new MypageOrderCashReceiptSVO();
						rcpSvo.setCashRcpIseCnlTpCd("1");	//정상분
						rcpSvo.setCstId(svo.getCstId());
						rcpSvo.setOrdId(myOrdDetailSvo.getOrdId());

						int count = mypageOrderMapper.selectCashReceiptCount(rcpSvo);

		            	if (count > 0) {
							rvo.setReceiptsYn(ButtonYn);
							
						}
		            	//2021.05.20 네이버 페이 현금영수증 유무 api
		            	else {
		            		NaverPayTransSVO naverPayTransSVO = new NaverPayTransSVO();
			            	naverPayTransSVO.setPaymentId(pay.getTrstIdVal());
			            	NaverPayCheckBodyTransRVO naverPayCheckBodyTransRVO = naverPayService.checkResultTrans(naverPayTransSVO);
			            	  if ("Success".equals(naverPayCheckBodyTransRVO.getResultCode())) {
								  // 0보다 크면 현금 영수증 버튼 노출
								  if (naverPayCheckBodyTransRVO.getTotalCashAmount().compareTo(BigDecimal.ZERO) > 0) {
									  rvo.setReceiptsYn(ButtonYn);
								  }
							  }
							
						}
		            	//end
					}

		            //카드영수증 버튼
		            //KSHOPSR-3078 [EC] 삼성페이/카카오페이 영수증 추가
					if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pay.getPayMnsCtlId()) 
							|| PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pay.getPayMnsCtlId()) 
							|| PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pay.getPayMnsCtlId())
							|| PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pay.getPayMnsCtlId()) 
							|| PgConstants.PAY_MNS_CTL_ID_PAYCO.equals(pay.getPayMnsCtlId())
							|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId())
						) {
						cardPayiAmtTot = cardPayiAmtTot.add(pay.getPayiAmt());
						cardRfnPssAmtTot = cardRfnPssAmtTot.add(pay.getRfnPssAmt());
						cardTaxCnt = cardTaxCnt+1;
					}
					
					//배송비 결제 내역 중
					for(MypageDlvPayRVO dlv:dlvPayList) {
						// 교환배송비, 반품배송비 내역이 존재 하는 경우 (CsHngPayNo 값이 있는 경우 선결제)
						if((CodeConstants.ORD_CLSF_30.equals(dlv.getDlvfOtkClsfCd()) || CodeConstants.ORD_CLSF_40.equals(dlv.getDlvfOtkClsfCd())) && !"".equals(StringUtil.defaultString(dlv.getCsHngPayNo(),"")) && StringUtil.defaultString(pay.getCsHngPayNo(), "").equals(dlv.getCsHngPayNo())) {
							dlvTaxCnt = dlvTaxCnt + 1;
							if (PgConstants.PAY_MNS_CTL_ID_CARD.equals(pay.getPayMnsCtlId()) 
									|| PgConstants.PAY_MNS_CTL_ID_SAMSUNG.equals(pay.getPayMnsCtlId()) 
									|| PgConstants.PAY_MNS_CTL_ID_KAKAO.equals(pay.getPayMnsCtlId())
									|| PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pay.getPayMnsCtlId())
								) {
								cardDlvTaxCnt = cardDlvTaxCnt +1;
								// 업체 교환 배송 인 경우
								if("100001".equals(dlv.getDlrId())) {
									dlvExnDlvCnt = dlvExnDlvCnt + 1;
								}
							}
						}
					}
					
					// TV에서 결제가 진행된 경우 결제 취소 시 TV_PAY_MID의 값을 사용하도록 수정  2020-03-26 by Andrew Kim
					// TV는 결제 시 PG사 MID값을 ORD_ORD_PAY_D 테이블의 MID컬럼이 아닌 TV_PAY_MID 컬럼에 저장하고 MID 컬럼에는 TV Hub MID값을 저장하므로
					// 변경하지 않고 결제 취소 시 결제 취소 에러 발생되므로 반드시 변경하여 처리되어야 함.
					if("TVA".equals(pay.getInstprId()) && "50".equals(pay.getPgCoId())) {
						pay.setMid(pay.getTvPayMid());
					}
				}
				rvo.setPayList(payList);
				
				//카드 결제 금액 존재하는 경우
				//2021.12.16 카드 결제 취소 가능 금액이 존재 하는 경우 추가
				if(cardPayiAmtTot.compareTo(BigDecimal.ZERO) != 0 && cardRfnPssAmtTot.compareTo(BigDecimal.ZERO) != 0) {
					// 세금계산서 버튼여부값이 노출이면서 일반 주문건과 상품건수가 동일 한 경우(전체 주문완료 상태)
					if("Y".equals(taxDpYn) && clsfCd10Cnt > 0 && clsfCd10Cnt == rvo.getProductList().size()) {
						// 세금계산서 취소 진행 중인 건이 있는 경우
						if(rvo.getTaxinvcCnlCnt() > 0) {
							rvo.setTaxinvcFlag("4");
						} else {
							// 세금계산서 신청 이력이 있는 경우
							if(rvo.getTaxinvcHngTpCdCnt() > 0) {
								// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
								if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
									rvo.setTaxinvcFlag("1");
								} else {
									rvo.setTaxinvcFlag("0");
								}
							// 세금계산서 신청 이력이 없는 경우
							} else {
								rvo.setTaxinvcFlag("2");
							}
						}
					}
					// 세금계산서 버튼여부값이 노출
					else if("Y".equals(taxDpYn)) {
						// 세금계산서 노출 카드 결제 건수와 교환배송비(반품배송비) 카드 결제 건수가 같은경우
						if(cardTaxCnt == cardDlvTaxCnt) {
							// 당사 배송비 결제 건수 있으면
							if(dlvExnDlvCnt > 0) {
								// 세금계산서 취소 진행 중인 건이 있는 경우
								if(rvo.getTaxinvcCnlCnt() > 0) {
									rvo.setTaxinvcFlag("4");
								} else {
									// 세금계산서 신청 이력이 있는 경우
									if(rvo.getTaxinvcHngTpCdCnt() > 0) {
										// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
										if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
											rvo.setTaxinvcFlag("1");
										} else {
											rvo.setTaxinvcFlag("0");
										}
										// 세금계산서 신청 이력이 없는 경우
									} else {
										rvo.setTaxinvcFlag("2");
									}
								}
							} else {
								rvo.setTaxinvcFlag("3");
							}
						} 
						// 일반 주문건에 대한 결제내역이 있는 경우
						else {
							// 세금계산서 취소 진행 중인 건이 있는 경우
							if(rvo.getTaxinvcCnlCnt() > 0) {
								rvo.setTaxinvcFlag("4");
							} else {
								// 세금계산서 신청 이력이 있는 경우
								if(rvo.getTaxinvcHngTpCdCnt() > 0) {
									// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
									if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
										rvo.setTaxinvcFlag("1");
									} else {
										rvo.setTaxinvcFlag("0");
									}
								// 세금계산서 신청 이력이 없는 경우
								} else {
									rvo.setTaxinvcFlag("2");
								}
							}
						}
					}
					LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") clsfCd10Cnt>0 TaxinvcFlag :"+rvo.getTaxinvcFlag());
				}
				
				LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") cardPayiAmtTot, cardRfnPssAmtTot :"+cardPayiAmtTot.toString()+", "+cardRfnPssAmtTot.toString());
				
				// 반품 건수만 존재 하는 경우
				if(clsfCd10Cnt == 0) {
					// 전체반품의 경우 미제공 처리
					if(rvo.getProductList().size() == rtnOrderList.size()) {
						// 세금계산서 취소 진행 중인 건이 있는 경우
						if(rvo.getTaxinvcCnlCnt() > 0) {
							rvo.setTaxinvcFlag("4");
						} else {
							// 세금계산서 신청 건이 없는 경우
							if(rvo.getTaxinvcHngTpCdCnt() == 0) {
								// 선결제 인 경우
								if(cardRtnDlvPay > 0) {
									taxDpYn = "Y";
									rvo.setTaxinvcFlag("2");
								// 카드 결제 금액이 존재하면서 환불가능 금액이 있으며, 당사 차감 환불 인 경우
								} else if(cardPayiAmtTot.compareTo(BigDecimal.ZERO) != 0 && cardRfnPssAmtTot.compareTo(BigDecimal.ZERO) != 0 && rtnDlvSubPay > 0) {
									taxDpYn = "Y";
									rvo.setTaxinvcFlag("2");
								// 카드 결제 금액이 존재하면서 환불가능 금액이 있으며, 당사 배송비 건수가 있는 경우
								} else if(cardPayiAmtTot.compareTo(BigDecimal.ZERO) != 0 && cardRfnPssAmtTot.compareTo(BigDecimal.ZERO) != 0 && dlvMtdTpCdCnt > 0) {
									taxDpYn = "Y";
									rvo.setTaxinvcFlag("2");
								// 미발생
								} else {
									rvo.setTaxinvcFlag("3");
								}
							// 세금계산서 신청 이력이 있는 경
							} else {
								taxDpYn = "Y";
								// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
								if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
									rvo.setTaxinvcFlag("1");
								} else {
									rvo.setTaxinvcFlag("0");
								}
							}
						}
						// 거래내역서 미제공 여부 확인 (배송비 결제내역이 없으면서, 환불 가능 금액이 0이거나 전체 결제금액과 환불가능 금액이 같은 경우)
						// 2021.10.05 전체 반품시에도 거래내역서 버튼 노출 수정
//						if(dlvTaxCnt == 0 && rtnDlvSubPay == 0) {
//							rvo.setReceiptsCardYn("N");	// 거래 내역서 노출 여부
//						}
					}
				}
				LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") clsfCd10Cnt==0 TaxinvcFlag :"+rvo.getTaxinvcFlag()+", receiptsCardYn :"+rvo.getReceiptsCardYn());

				// 세금계산서 노출 여부값이 N의 경우
				if("N".equals(taxDpYn)) {
					rvo.setTaxinvcFlag("3");
					if(cardRtnDlvPay > 0 ||  cardExnDlvPay > 0) {
						// 세금계산서 취소 진행 중인 건이 있는 경우
						if(rvo.getTaxinvcCnlCnt() > 0) {
							rvo.setTaxinvcFlag("4");
						} else {
							// 세금계산서 신청 건이 없는 경우
							if(rvo.getTaxinvcHngTpCdCnt() == 0) {
								rvo.setTaxinvcFlag("2");
							// 세금계산서 신청 이력이 있는 경
							} else {
								// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
								if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
									rvo.setTaxinvcFlag("1");
								} else {
									rvo.setTaxinvcFlag("0");
								}
							}
						}
						LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") taxDpYn TaxinvcFlag :"+rvo.getTaxinvcFlag());
					}
					 
					// KSHOPSR-13867 부분 배송완료된 주문에 대해 고객세금계산서 신청처리 가능하도록 처리 (신청처리시 alert노출로 EMC에선 결과적으로 세금계산서 신청 못함)
					// 일반 주문건과 상품건수가 동일 한 경우(교환/출고전취소/반품 없음)
					int ordPrdQty = ordStsCd10Exc + ordStsCd80Exc;
					if(rvo.getProductList().size() != excPrdCnt && clsfCd10Cnt > 0 && clsfCd10Cnt == rvo.getProductList().size() && ordStsCd80Exc > 0 && ordPrdQty == rvo.getProductList().size()) {
						// 세금계산서 신청 버튼 노출 
						rvo.setTaxinvcFlag("2");
						cartOrderYn = "Y";
					}
				}
				
				//KSHOPSR-5283 적격증빙2차 - 특별 적립금 사용내역이 있으면서 세금계산서 신청 대상이면서 세금계산서 미노출인 경우
				if("Y".equals(taxDpYn) && "3".equals(rvo.getTaxinvcFlag())) {
					//특별 적립금 사용 정보
					MypageOrderPnRVO pnRvo = mypageTaxMapper.selectOrderPnUse(rvo.getOrgOrdId(), svo.getCstId());
					if(pnRvo != null) {
						LOG.info("========= searchOrderTaxList("+rvo.getOrgOrdId()+") pnRvo, taxDpYn, TaxinvcFlag :"+pnRvo.getPnAmt().toString()+", "+taxDpYn+", "+rvo.getTaxinvcFlag());
						if(pnRvo.getPnAmt().compareTo(BigDecimal.ZERO) > 0) {
							// 전체 반품의 경우
							if(rvo.getProductList().size() == rtnOrderList.size()) {
								// 세금계산서 취소 진행 중인 건이 있는 경우
								if(rvo.getTaxinvcCnlCnt() > 0) {
									rvo.setTaxinvcFlag("4");
								} else {
									// 세금계산서 신청 건이 없는 경우
									if(rvo.getTaxinvcHngTpCdCnt() == 0) {
										// 당사 반품배송비가 존재 하는 경우
										if(rtnDlvSubPay > 0) {
											taxDpYn = "Y";
											rvo.setTaxinvcFlag("2");
										} else {
											rvo.setTaxinvcFlag("3");
										}
									// 세금계산서 신청 이력이 있는 경
									} else {
										taxDpYn = "Y";
										// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
										if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
											rvo.setTaxinvcFlag("1");
										} else {
											rvo.setTaxinvcFlag("0");
										}
									}
								}
							} 
							// 배송완료 및 부분반품의 경우
							else {
								// 세금계산서 취소 진행 중인 건이 있는 경우
								if(rvo.getTaxinvcCnlCnt() > 0) {
									rvo.setTaxinvcFlag("4");
								} else {
									// 세금계산서 신청 이력이 있는 경우
									if(rvo.getTaxinvcHngTpCdCnt() > 0) {
										// 세금계산서 신청 건과 신청 완료건이 동일 한 경우
										if(rvo.getTaxinvcHngTpCdCnt() == rvo.getTaxinvcHngTpCd1Cnt()) {
											rvo.setTaxinvcFlag("1");
										} else {
											rvo.setTaxinvcFlag("0");
										}
									// 세금계산서 신청 이력이 없는 경우
									} else {
										rvo.setTaxinvcFlag("2");
									}
								}
							}
						}
					}
				}
				
				//세금계산서 버튼 노출 정책 : 배송완료일로 부터 익월 10일 체크 (날짜 체크 최종단계로 변경)
				if(!"3".equals(rvo.getTaxinvcFlag())) {
					String dlvCmpDtm = mypageTaxMapper.selectOrderDlvComplteDate(rvo.getOrgOrdId());
					if(StringUtil.isNotEmpty(dlvCmpDtm)) {
						int month1AferDlvCmpDtm = Integer.parseInt(DateUtil.addDate(Calendar.MONTH, DateUtil.parse(dlvCmpDtm, "yyyyMMdd"), 1, "yyyyMM"));
						int nowYyyyMm = Integer.parseInt(DateUtil.getToday("yyyyMM"));
						int nowDd = Integer.parseInt(DateUtil.getToday("dd"));
						//배송완료월+1이 현재 월보다 작으면 미노출 처리
						if(nowYyyyMm > month1AferDlvCmpDtm) {
							rvo.setTaxinvcFlag("3");
						} 
						//배송완료월+1이 현재 월과 같으면
						else if(nowYyyyMm == month1AferDlvCmpDtm ) {
							//현재 날짜가 10일보다 크면 미노출 처리
							if(nowDd > 10) {
								rvo.setTaxinvcFlag("3");
							}
						}
					} else {
						rvo.setTaxinvcFlag("3");
					}
				}
				
				//E-쿠폰 상품의 경우 현금영수증 버튼 미노출 처리를 위한 추가
				if(ecpnPrdYnCnt > 0) {
					rvo.setReceiptsYn("N");
				}
				
				// 장바구니 주문 여부 
				rvo.setCartOrderYn(cartOrderYn);
			}
		}
		pagingVo.setList(mypageOrderRVOList);
		return pagingVo;
	}
	
	
	@Override
	@Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
	@IntegrityConstraint(trstId = "'TRC007-'.concat(#svo.getOrdId())")
	public boolean insertTax(TaxSVO svo) throws RestException {
		boolean spResult = false;
		
		// KSHOPSR-13867 장바구니 주문부분 배송완료된 주문에 대해 고객세금계산서 신청처리가 가능하나 오류메시지로 노출
		MypageOrderSVO msvo = new MypageOrderSVO();
		msvo.setOrdId(svo.getOrdId());
		List<MypageOrderProductRVO> mypageOrderList = mypageTaxMapper.selectOrderTaxPrdList(msvo);
		
		int ordStsCd10Exc = 0; // 결제완료~배송완료전건
		int ordStsCd80Exc = 0; // 배송완료건
		int clsfCd10Cnt = 0; //일반주문 건
		for(MypageOrderProductRVO prd : mypageOrderList) {
			
			if(CodeConstants.ORD_CLSF_10.equals(prd.getOrdClsfCd())) {
				clsfCd10Cnt = clsfCd10Cnt+1;
			}
			if(Integer.parseInt(prd.getOrdStsCd()) > 10 && Integer.parseInt(prd.getOrdStsCd()) < 80) {		// 주문상태가 결제완료 ~ 배송완료전 건 
				ordStsCd10Exc = ordStsCd10Exc+1;
			}
			
			if(CodeConstants.ORD_STS_80.equals(prd.getOrdStsCd())) {		//주문상태가 배송완료건 체크
				ordStsCd80Exc = ordStsCd80Exc+1;
			}
		}
		
		int ordPrdQty = ordStsCd10Exc + ordStsCd80Exc;
		if(clsfCd10Cnt > 0 && clsfCd10Cnt == mypageOrderList.size() && ordStsCd10Exc > 0 && ordPrdQty == mypageOrderList.size()) {
			throw new OrderErrorCodeException("AC004", "전체배송완료되지 않은 주문건에 대한 고객세금계산서 신청은 고객센터에 문의하시기 바랍니다.");
		}
		
		// KSHOPSR-16601 세금계산서 신청시 이름, 연락처, 이메일 마스킹 체크
		CustomerFindCstIdSVO csvo = new CustomerFindCstIdSVO();
		csvo.setCstId(svo.getCustId());
		CustomerRVO customerRVO = customerMapper.searchCustomerByCstId(csvo);
		
		if (StringUtil.isNotEmpty(svo.getCustNm()) && svo.getCustNm().contains("*")) {
			svo.setCustNm(customerRVO.getCustNm());
		}
		
		if (StringUtil.isNotEmpty(svo.getPhoneNo()) && svo.getPhoneNo().contains("*")) {
			svo.setPhoneNo(customerRVO.getPhoneNo());
		}

		if (StringUtil.isNotEmpty(svo.getCustEmail()) && svo.getCustEmail().contains("*")) {
			svo.setCustEmail(customerRVO.getCustEmail());
		}
		
		// KSHOPSR-6552 세금계산서 등록 시 in_user_id 는 등록/수정자로 사용하고 있어 매체명으로 변경 처리
		svo.setCustId(CodeConstants.SYSTEM_EC_ID);
		
		mypageTaxMapper.callSpTaxAppl(svo);
		
		LOG.info("SP결과코드 : {}, SP결과 메시지 : {}", svo.getOutResultCode(), svo.getOutResultMessage());
        if ("0000".equals(svo.getOutResultCode())) {
        	spResult = true;
        }
         
        return spResult;
         
	}

	@Override
	public DealSttOrdBscInfoRVO getDealSttInfo(MypageOrderDetailSVO svo) throws RestException {
		// 주문 정보
		DealSttOrdBscInfoRVO rvo = mypageTaxMapper.selectDealSttOrdBscInfo(svo);
		
		if (rvo != null) {
			// 판매자 정보
			List<DealSttSellerInfoRVO> sellerList = mypageTaxMapper.selectDealSttSellerInfo(svo.getOrdId());
			
			// 거래내역 정보
			List<DealSttOrdInfoRVO> ordList = mypageTaxMapper.selectDealSttOrdInfo(svo.getOrdId());
			BigDecimal ordBaseTotalOrdAmt = BigDecimal.ZERO;
			BigDecimal ordBaseTotalDsnAmt = BigDecimal.ZERO;
			BigDecimal ordBaseTotalRlOrdAmt = BigDecimal.ZERO;
			
			if(sellerList != null && sellerList.size() > 0) {
				for(DealSttSellerInfoRVO seller:sellerList) {
					BigDecimal totalOrdAmt = BigDecimal.ZERO;	// 업체별 총 판매금액
					BigDecimal totalDsnAmt = BigDecimal.ZERO;	// 업체별 총 할인금액
					BigDecimal totalRlOrdAmt = BigDecimal.ZERO;	// 업체별 총 결제금액
					if(ordList != null && ordList.size() > 0) {
						for(DealSttOrdInfoRVO ord:ordList) {
							if(seller.getDlrId().equals(ord.getDlrId())) {
								totalOrdAmt = totalOrdAmt.add(ord.getOrdAmt());
								totalDsnAmt = totalDsnAmt.add(ord.getDsnAmt());
								totalRlOrdAmt = totalRlOrdAmt.add(ord.getRlOrdAmt());
							}
						}
					}
					seller.setTotalOrdAmt(totalOrdAmt);
					seller.setTotalDsnAmt(totalDsnAmt);
					seller.setTotalRlOrdAmt(totalRlOrdAmt);
					
					ordBaseTotalOrdAmt = ordBaseTotalOrdAmt.add(totalOrdAmt);
					ordBaseTotalDsnAmt = ordBaseTotalDsnAmt.add(totalDsnAmt);
					ordBaseTotalRlOrdAmt = ordBaseTotalRlOrdAmt.add(totalRlOrdAmt);
				}
			}
			rvo.setTotalOrdAmt(ordBaseTotalOrdAmt);
			rvo.setTotalDsnAmt(ordBaseTotalDsnAmt);
			rvo.setTotalRlOrdAmt(ordBaseTotalRlOrdAmt);
			
			
			// 결제내역 정보
			List<DealSttPayInfoRVO> payList = mypageTaxMapper.selectDealSttPayInfo(svo.getOrdId());
			
			rvo.setDealSttSellerInfoList(sellerList);
			rvo.setDealSttOrdInfoList(ordList);
			rvo.setDealSttPayInfoList(payList);
		} else {
            return null;
        }
		
		return rvo;
	}
	
	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}
	
	/**
	 * <pre>
	 *     상품 계층형 model 만들기 (상품 level)
	 *     부모 객체 찾아 하위에 담기
	 *     사은품
	 * </pre>
	 *
	 * @param rvo
	 * @param list
	 */
	private void addCnlGiftList(MypageOrderProductRVO rvo, List<MypageOrderProductRVO> list) {
		for (MypageOrderProductRVO o : list) {
			LOG.trace(o.getOrdId() + "=" + rvo.getGfPrdtOrdId());
			LOG.trace(o.getOrdSeq() + "=" + rvo.getGfPrdtOrdSeq());
			if (o.getOrdId().equals(rvo.getGfPrdtOrdId()) && o.getOrdCnlSeq().equals(rvo.getOrdCnlSeq()) && o.getOrdSeq().equals(rvo.getGfPrdtOrdSeq())) {
				if (o.getGfList() == null) {
					o.setGfList(new ArrayList<>());
				}
				o.getGfList().add(rvo);
			}
		}
	}
	
	private String getVbankExpDate() {
    	int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
        return DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyy.MM.dd");
    }

	@Override
	public boolean orderDealSttEmail(DealSttOrdBscInfoRVO dealSttOrdBscInfoRVO, PayTransVO svo) {
		// 메일발송 - 주문 정보
		try {
            MailSVO<DealSttOrdBscInfoRVO> mailSVO = new MailSVO<DealSttOrdBscInfoRVO>();

            mailSVO.setMailKnd("024");	//메일 테플릿 번호
            mailSVO.setStaticInfo(svo.getMailStaticVO());
            mailSVO.setCustId(svo.getCstId());
            mailSVO.setWebMmrId(svo.getCstWebId());
            mailSVO.setCustEmail(svo.getCstEmail());
            mailSVO.setCustName(svo.getCstNm());
            mailSVO.setData(dealSttOrdBscInfoRVO);
            
            MailRVO mailRVO = mailService.sendMail(mailSVO);
            if("100".equals(mailRVO.getResultCode())) {
            	return true;
            }
        }catch(Exception e) {
        	LOG.error("SEND EMAIL ERROR : {}", e.getMessage());
	    }
		
		return false;
	}

}
