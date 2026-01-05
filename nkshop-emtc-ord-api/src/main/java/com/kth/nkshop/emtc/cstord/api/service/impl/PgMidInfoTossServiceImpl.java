package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.*;
import com.kth.nkshop.emtc.cstord.api.service.KiccPayService;
import com.kth.nkshop.emtc.cstord.api.service.PgMidInfoKiccService;
import com.kth.nkshop.emtc.cstord.api.service.PgMidInfoTossService;
import com.kth.nkshop.emtc.cstord.api.service.TossPayService;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderPayRVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.KiccCommonRegTransSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.OrderInfoSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.PayMethodInfoSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.Integration.cert.VirtualAccountMethodInfoSVO;
import com.kth.nkshop.emtc.domain.ord.kiccpay.cert.KiccCommonCertEcRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetProductRVO;
import com.kth.nkshop.emtc.domain.ord.order.OrderSheetSVO;
import com.kth.nkshop.emtc.domain.ord.order.TempOrderSaveSVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.PgMidInfoSVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class PgMidInfoTossServiceImpl implements PgMidInfoTossService {
    @Autowired
    private MypageClaimMapper mypageClaimMapper; // 2023-06-16 Toss 예외처리를 위한 추가
    @Autowired
    private TempOrderMapper tempOrderMapper;
    @Autowired
    private PgMidInfoMapper pgMidInfoMapper;
    @Autowired
    protected OrderPayMapper orderPayMapper;
    @Autowired
    protected OrderMapper orderMapper;
    @Autowired
    protected KiccPayService kiccPayService;
    @Autowired
    protected TossPayService tossPayService;
    @Autowired
    protected OrderPayGeneralServiceImpl orderPayService;
    @Value("${kcp.pay.site.name}")
    private String kcpPaySiteName;
    @Value("${toss.payments.mid}")
    private String tossPaymentsMid;
    @Value("${toss.bank.mid}")
    private String tossBankMid;
    @Value("${toss.vbank.mid}")
    private String tossVbankMid;
    @Value("${toss.payments.emc.returnUrl}")
    private String tossPaymentsEcReuturnUrl;
    @Value("${toss.payments.emc.returnUrl}")
    private String tossPaymentsMcReuturnUrl;
    @Value("${toss.ec.exchange.returnUrl}")
    private String tossEcExchangeReturnUrl;
    @Value("${toss.mc.exchange.returnUrl}")
    private String tossMcExchangeReturnUrl;
    @Value("${toss.ec.payChange.returnUrl}")
    private String tossEcPayChangeReturnUrl;
    @Value("${toss.mc.payChange.returnUrl}")
    private String tossMcPayChangeReturnUrl;

    private static final Logger LOG = LoggerFactory.getLogger(PgMidInfoServiceImpl.class);
    private static final Logger orderLog = LoggerFactory.getLogger("order.PgMidInfoServiceImpl");
    @Override
    public PgMidInfoRVO getPgMidInfo4Toss(PgMidInfoSVO svo, TempOrderSaveSVO tempOrderSaveSVO) throws RestException {
        PgMidInfoRVO pgMidInfoRVO = new PgMidInfoRVO();
        PgMidInfoSVO pgMidInfoSVO = tempOrderSaveSVO.getPgMidInfoSVO();
        String pgCoId = PgConstants.PAY_PG_TOSS;

        if(Objects.isNull(pgMidInfoSVO)) {
            throw new RestException(HttpStatus.NO_CONTENT, "결제정보가 존재하지 않습니다.");
        } else {
            if(CodeConstants.CARD_CODE_WRBC.equals(pgMidInfoSVO.getCrcCtlId()) && pgMidInfoSVO.getInttMms() > 12) {
                pgMidInfoSVO.setLngtrIntfYn("Y"); // 우리비씨 12개월이상일 경우 장기무이자 플래그 세팅.
            } else {
                pgMidInfoSVO.setLngtrIntfYn("N");
            }
        }

        // 상품명 가져오기
        // 교환의 경우 상품이름 없음 예외처리
        String goodsName=tempOrderSaveSVO.getDlgPrdNm();
        
        if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
        	goodsName = StringUtil.unEscapeString(goodsName);
        } else {
        	OrderSheetSVO sheetSVO = new OrderSheetSVO();
            BeanUtils.copyProperties(tempOrderSaveSVO,sheetSVO);
            List<OrderSheetProductRVO> orderSheetProductList = tempOrderMapper.selectTempOrderList(sheetSVO);
            if(Objects.nonNull(orderSheetProductList)&&!orderSheetProductList.isEmpty()){
                OrderSheetProductRVO orderSheetProductRVO = orderSheetProductList.get(0);
                String payPrdNm = orderSheetProductRVO.getPrdNm();

                goodsName = StringUtil.unEscapeString(payPrdNm);
//                if(orderSheetProductList.size() > 1) {
//                    if(goodsName.length()>17) goodsName = goodsName.substring(0,15).trim()+"...";
//                    goodsName = String.format("%s 외 %s",goodsName,(orderSheetProductList.size()-1));
//                }else {
//                    if(goodsName.length()>22) goodsName = goodsName.substring(0,20).trim()+"...";
//                }
//                goodsName = StringUtil.unEscapeString(goodsName);
            }
        }
        
        pgMidInfoRVO.setGoodsName(goodsName);
        pgMidInfoRVO.setAlphaGoodsName(goodsName);
        pgMidInfoRVO.setPgCoId(pgCoId);
        pgMidInfoRVO.setPayMnsCtlId(pgMidInfoSVO.getPayMnsCtlId());
        pgMidInfoRVO.setCrcCtlId(pgMidInfoSVO.getCrcCtlId());
        pgMidInfoRVO.setBnId(pgMidInfoSVO.getBnId());
        pgMidInfoRVO.setOrdId(tempOrderSaveSVO.getOrdId());
        pgMidInfoRVO.setTmpOrdSeq(tempOrderSaveSVO.getTmpOrdSeq());
        pgMidInfoRVO.setShopNm(kcpPaySiteName);
        
        /* EC MC 별 returnUrl 정의 */
        if(PgConstants.PAY_SYS_TP_CD_EC.equals(pgMidInfoSVO.getSysTpCd())) {
            if (CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType())) {
                /* EC 교환 */
                pgMidInfoRVO.setReturnUrl(tossEcExchangeReturnUrl);
            } else if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
            	pgMidInfoRVO.setReturnUrl(tossEcPayChangeReturnUrl);
            } else {
                pgMidInfoRVO.setReturnUrl(tossPaymentsEcReuturnUrl);
            }
        } else {
            if (CommonConstants.ORDER_SHEET_TYPE_EX.equals(tempOrderSaveSVO.getOrderSheetType())) {
                /* MC 교환 */
                pgMidInfoRVO.setReturnUrl(tossMcExchangeReturnUrl);
            } else if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
            	pgMidInfoRVO.setReturnUrl(tossMcPayChangeReturnUrl);
            } else {
                pgMidInfoRVO.setReturnUrl(tossPaymentsMcReuturnUrl);
            }
        }

        if(PgConstants.PAY_MNS_CTL_ID_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD.equals(pgMidInfoSVO.getPayMnsCtlId())
                || PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
        	
        	if (StringUtil.isNotEmpty(tempOrderSaveSVO.getPayboocYn()) && CodeConstants.YN_Y.equals(tempOrderSaveSVO.getPayboocYn())
        			&& StringUtil.isNotEmpty(pgMidInfoSVO.getPayboocMoneyPayYn()) && CodeConstants.YN_Y.equals(pgMidInfoSVO.getPayboocMoneyPayYn())) {
    			pgMidInfoRVO.setMid(pgMidInfoSVO.getPayboocTossMid());
                pgMidInfoRVO.setShopKey(pgMidInfoSVO.getPayboocTossClientKey());
    		} else {
        		PgMidInfoRVO rvo = pgMidInfoMapper.getPgMid(pgMidInfoSVO, pgCoId, tempOrderSaveSVO.getOrdMdaTpCd(), tempOrderSaveSVO.getOrderSheetType()); // pgCoId, mid, shopkey
                String tossShopKey = rvo.getShopKey();
                String[] tossShopKeyArr = tossShopKey.split(":");
                String clientKey = tossShopKeyArr[0];

                pgMidInfoRVO.setMid(rvo.getMid());
                pgMidInfoRVO.setShopKey(clientKey);
        	}
        	
            pgMidInfoRVO.setCardCode(orderMapper.selectPgCardCode(pgMidInfoRVO));
            // Toss Card 의 경우 주문번호 중복 문제로 변경 2023-06-22 by 서민재
            String payId = orderPayMapper.selectPayId();
            pgMidInfoRVO.setOrdId(pgMidInfoRVO.getOrdId()+"-"+payId);
            pgMidInfoRVO.setPayId(payId);
        } else if(PgConstants.PAY_MNS_CTL_ID_VBANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            String mid = tossVbankMid;
            pgMidInfoRVO.setMid(mid);
            pgMidInfoRVO.setShopKey(getClientKey(pgCoId, mid));
            
            // 가상계좌
            if (CommonConstants.ORDER_SHEET_TYPE_CH.equals(tempOrderSaveSVO.getOrderSheetType())) {
            	// 무통장입금 입금기한 설정(+3)
            	StringBuilder expDateBuild = new StringBuilder();
                expDateBuild.append(LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                pgMidInfoRVO.setVbankExpDate(expDateBuild.toString());
                
                // 주문시에는 화면에 있는 최종결제금액을 pg로 연동해서 내려줄 필요없었지만, 결제변경인경우는 최종결제금액 내려줌 
                pgMidInfoRVO.setTotalPayAmount(tempOrderSaveSVO.getRlTotalOrdAmt()); 
            } else {
            	int VbankExpDate = Integer.parseInt(StringUtils.defaultString(pgMidInfoMapper.selectVBankExpDate(),"0"));
                pgMidInfoRVO.setVbankExpDate(DateUtil.format(DateUtil.addDate(new Date(),VbankExpDate),"yyyy-MM-dd"));
            }
            pgMidInfoRVO.setPayId(orderPayMapper.selectPayId());
        } else if(PgConstants.PAY_MNS_CTL_ID_BANK.equals(pgMidInfoSVO.getPayMnsCtlId())) {
            String mid = tossBankMid;
            pgMidInfoRVO.setMid(mid);
            pgMidInfoRVO.setShopKey(getClientKey(pgCoId, mid));
        } else if(PgConstants.PAY_MNS_CTL_ID_TOSS.equals(pgMidInfoSVO.getPayMnsCtlId())){
            String mid = tossPaymentsMid;
            pgMidInfoRVO.setMid(mid);
            pgMidInfoRVO.setShopKey(getClientKey(pgCoId, mid));
        }else return null;
        String inttMms = "00";
        if(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms()>0) {
            if(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms() < 10) {
                inttMms = "0" + String.valueOf(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms());
            } else {
                inttMms = String.valueOf(tempOrderSaveSVO.getPgMidInfoSVO().getInttMms());
            }
        }
        pgMidInfoRVO.setCardQuota(inttMms); //할부
        pgMidInfoRVO.setCardInterest(tempOrderSaveSVO.getPgMidInfoSVO().getIntfYn()); // 무이자 여부
        return pgMidInfoRVO;
    }

    @Override
    public boolean isTossMnsCtl(String mnsCtlId) {
        String[] tossMnsCtlIdList = {PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_CARD
                , PgConstants.PAY_MNS_CTL_ID_ALPHAPAY_BANK
                , PgConstants.PAY_MNS_CTL_ID_TOSS
                , PgConstants.PAY_MNS_CTL_ID_CARD
                , PgConstants.PAY_MNS_CTL_ID_VBANK
                , PgConstants.PAY_MNS_CTL_ID_BANK
        };
        if(Arrays.asList(tossMnsCtlIdList).contains(mnsCtlId)) return true;
        return false;
    }

    private String getClientKey(String pgCoId, String mid) {
        String clientKey = "";
        MypageOrderPayRVO pay = new MypageOrderPayRVO();
        pay.setPgCoId(pgCoId);
        pay.setMid(mid);
        String tossShopKey = pgMidInfoMapper.selectShopKey(pay);

        String[] tossShopKeyArr = tossShopKey.split(":");
        clientKey = tossShopKeyArr[0];
        return clientKey;
    }

}
