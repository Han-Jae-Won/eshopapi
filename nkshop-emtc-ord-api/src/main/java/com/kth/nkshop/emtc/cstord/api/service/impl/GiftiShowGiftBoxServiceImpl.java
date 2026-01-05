package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AlphaPointMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.GiftiShowMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.PresentOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.CustomerService;
import com.kth.nkshop.emtc.cstord.api.service.EcouponService;
import com.kth.nkshop.emtc.cstord.api.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdApnPaymAppDSVO;
import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdApnPaymAppMSVO;
import com.kth.nkshop.emtc.domain.alphaPoint.AlphaPointOrdCstApnRfnReqXSVO;
import com.kth.nkshop.emtc.domain.common.MhowsResult;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.*;
import com.kth.nkshop.emtc.domain.ord.ecoupon.EcouponCancelSVO;
import com.kth.nkshop.emtc.domain.ord.ecoupon.ResendEcouponSVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service("GiftiShowGiftBoxServiceImpl")
public class GiftiShowGiftBoxServiceImpl implements GiftiShowGiftBoxService {

	@Value("${emtc.gateway.url}")
	private String gatewayUrl;
	//private String gatewayUrl = "http://127.0.0.1:9021/emtcgw";			// test
	@Value("${giftishow.chanlCd}")
	private String giftishowChanlCd;

	@Autowired
	private RestUtil restUtil;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private GiftiShowMapper giftiShowMapper;

	@Autowired
	private PresentOrderMapper presentOrderMapper;

	@Autowired
	private AlphaPointMapper alphaPointMapper;

	@Autowired
	private Aes256Cipher cipher;

	@Autowired
	private CustomerService customerService;

	@Autowired
	private EcouponService ecouponService;
	// 이미지가 보이면 안되는 교환처 코드 목록
	private static final List<String> mmsNotList = new ArrayList<String>();
	static {
		mmsNotList.add("MNS001");
		mmsNotList.add("IBGIFT");
		mmsNotList.add("KTDATA");
		mmsNotList.add("WEMAKE");
		mmsNotList.add("HTL001");
		mmsNotList.add("HAPPY0");
		mmsNotList.add("TNCASH");
		mmsNotList.add("YES24Y");
		mmsNotList.add("BOOKNL");
		mmsNotList.add("ONLINE");
		mmsNotList.add("CULTUL");
		mmsNotList.add("CULTUR");
		mmsNotList.add("MOBILE");
		mmsNotList.add("LDCCAA");
		mmsNotList.add("CINEMA");
		mmsNotList.add("CASHBX");
		mmsNotList.add("MEDIAP");
	}

    // NKSHOPB2C-22928 - 잔액 정보 확인이 불가한 교환처 기프티쇼 바코드 목록 제외 추가
    private static final List<String> balanceCouponNotList = new ArrayList<String>();
    static {
        balanceCouponNotList.add("MNS001");
        balanceCouponNotList.add("IBGIFT");
        balanceCouponNotList.add("KTDATA");
        balanceCouponNotList.add("WEMAKE");
        balanceCouponNotList.add("HTL001");
        balanceCouponNotList.add("HAPPY0");
        balanceCouponNotList.add("TNCASH");
        balanceCouponNotList.add("YES24Y");
        balanceCouponNotList.add("BOOKNL");
        balanceCouponNotList.add("ONLINE");
        balanceCouponNotList.add("CULTUL");
        balanceCouponNotList.add("CULTUR");
        balanceCouponNotList.add("MOBILE");
        balanceCouponNotList.add("LDCCAA");
        balanceCouponNotList.add("CINEMA");
        balanceCouponNotList.add("CASHBX");
        balanceCouponNotList.add("MEDIAP");
        balanceCouponNotList.add("3CVSST");
        balanceCouponNotList.add("GSNETV");
    }

	/**
	 * 기프티쇼 매체연동 구매내역 및 선물 받은 내역 리스트 (0401)
	 * METHOD : POST
	 * @param svo 타입의 요청 모델
	 * @return List<MyCouponVO> 결과 모델
	 * @throws RestException
	 */
	@Override
	public List<MyCouponVO> getCoupons(GiftiShowMBSCouponsSVO svo) throws RestException {
		GiftiShowMBSCouponsRVO rvo = new GiftiShowMBSCouponsRVO();
		List<MyCouponVO> list = new ArrayList<>();
		svo.setOperation_type("S");		// S: 받은내역
		String usecomCd	= "";

		if(Objects.isNull(svo.getPhone_no())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "전화번호는 필수 값입니다.");
		}

		try {
			RestResponse<GiftiShowMBSCouponsRVO> restResponse = (RestResponse<GiftiShowMBSCouponsRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/coupons", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSCouponsRVO.class);
		} catch (Exception e) {
			log.error("[기프티쇼 매체연동 구매내역 및 선물 받은 내역 리스트 (0401) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		if(rvo.getCouponList() == null || rvo.getCouponList().size() == 0) {
			return null;
		}

		// 선물받은 내역 리스트에서 TR_ID만 가져온다
		List<String> trIdList = rvo.getCouponList().stream()
				.map(GiftiShowMBSCouponsRVO.Coupon::getTrId)
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
//		log.info("trIdList: {}", trIdList);

		// TR_ID로 발신자명 가져오기
		List<Map<String, Object>> senderNameList = this.getSenderNameByTrId(trIdList);

		for (GiftiShowMBSCouponsRVO.Coupon coupon : rvo.getCouponList()) {
			MyCouponVO vo = new MyCouponVO();
			// 사용여부 확인불가 핀 체크
			usecomCd = CommonUtil.nvl(coupon.getUsecomCd(),"");

			if(mmsNotList.contains(usecomCd)) {
				// 사용여부 확인 불가 핀은 999일 세팅
				log.info("> receiveList :: 쿠폰번호 [" + coupon.getPinNo() + "] 사용불가핀 [" + usecomCd + "]");
				coupon.setLeftDateDif("0");
			}

			// 쿠폰정보 Setting..
			//vo.setSenderCtn(coupon.getSenderTelNo());
			// 전화번호 마스킹 처리
			vo.setSenderCtn(coupon.getSenderTelNo());
//			vo.setSenderCtn(StringUtil.maskingReceiptCPNum(coupon.getSenderTelNo()));
			vo.setReceiverCtn(coupon.getRecverTelNo());
			vo.setPinNo(coupon.getPinNo());
			vo.setTrId(coupon.getTrId());
			vo.setSendMassId(coupon.getChanlCd());
			vo.setGoodsName(coupon.getGoodsNm());
			vo.setLimitEndDate(coupon.getValidEndDt());
			vo.setUseComCode(coupon.getUsecomCd());
			vo.setUseComName(coupon.getUsecomNm());
			vo.setRegDate(coupon.getOrderDtm().substring(0, 8));
			vo.setRegTime(coupon.getOrderDtm().substring(8, 14));
			vo.setRealTotalPrice(String.valueOf(coupon.getRealSellPrice()));
			vo.setPinStatusName(coupon.getPinStatusNm());
			vo.setPinStatus(coupon.getPinStatusCd());
			vo.setGoodsSeq(coupon.getGoodsCd());
			vo.setGoodsImage(coupon.getGoodsImgFullPath());
			vo.setCouponStatusPosbl(coupon.getPinStatusInqryIntercYn());
			vo.setExtdPosblYn(coupon.getExtdPosblYn());
			vo.setGoodsImgFullPath(coupon.getGoodsImgFullPath());
			vo.setGoodsPath(coupon.getGoodsImg500Path());
			// dday
			vo.setLeftDate(String.valueOf(diffDate(coupon.getValidEndDt(), getDate("yyyyMMdd"), "yyyyMMdd")));

			// mms메시지
			vo.setMmsMessage(coupon.getMmsCdet());

			// 해당 TR_ID에 맞는 발행자가 없으면 빈값으로
			vo.setSenderName("");

			if(senderNameList != null){
				Iterator<Map<String, Object>> iterator = senderNameList.iterator();
				while (iterator.hasNext()) {
					Map<String, Object> senderName = iterator.next();
					if (senderName.get("TR_ID").equals(coupon.getTrId())) {
						vo.setSenderName((String) senderName.get("SNDR_NM"));
						iterator.remove(); // 리스트에서 제거
						break;
					}
				}
			}

//			if( "15886474".equals(coupon.getSenderTelNo()) ){
//				vo.setSenderName("기프티쇼");
//			} else if( !"".equals(svo.getPhone_no()) && coupon.getSenderTelNo().equals(svo.getPhone_no()) ) {
//				vo.setSenderName("나에게");
//			} else {
//				// 해당 TR_ID에 맞는 발행자가 없으면 빈값으로
//				vo.setSenderName("");
//
//				if(senderNameList != null){
//					Iterator<Map<String, Object>> iterator = senderNameList.iterator();
//					while (iterator.hasNext()) {
//						Map<String, Object> senderName = iterator.next();
//						if (senderName.get("TR_ID").equals(coupon.getTrId())) {
//							vo.setSenderName((String) senderName.get("SNDR_NM"));
//							iterator.remove(); // 리스트에서 제거
//							break;
//						}
//					}
//				}
//			}

			list.add(vo);
		}
		return list;
	}

	/**
	 * 기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410)
	 * @param svo 타입의 요청 모델
	 * @return List<MyCouponVO> 결과 모델
	 * @throws RestException
	 */
	@Override
	public List<MyCouponVO> getReceiverExchposblInfo(GiftiShowMBSReceiverExchposblInfoSVO svo) throws RestException {
		GiftiShowMBSReceiverExchposblInfoRVO rvo = new GiftiShowMBSReceiverExchposblInfoRVO();
		List<MyCouponVO> list = new ArrayList<>();

		if(Objects.isNull(svo.getReceiver_tel_no())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "전화번호는 필수 값입니다.");
		}

		try {
			RestResponse<GiftiShowMBSReceiverExchposblInfoRVO> restResponse = (RestResponse<GiftiShowMBSReceiverExchposblInfoRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/receiverExchposblInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSReceiverExchposblInfoRVO.class);
		} catch (Exception e) {
			log.error("[기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		if(rvo.getRecvExchPosblList() == null || rvo.getRecvExchPosblList().size() == 0) {
			return null;
		}

		// 선물받은 내역 리스트에서 TR_ID만 가져온다
		List<String> trIdList = rvo.getRecvExchPosblList().stream()
				.map(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl::getTrId)
				.filter(Objects::nonNull)
				.collect(Collectors.toList());
//		log.info("trIdList: {}", trIdList);

//        // 선물받은 내역 리스트에서 기프티쇼 연동 상품 아이디를 중복 제거하여 리스트 생성 // 251119 service 분리로 주석처리 (바로사용 바코드)
//        List<String> goodsCdList = rvo.getRecvExchPosblList().stream()
//                .map(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl::getGoodsCd)
//                .filter(Objects::nonNull)
//                .distinct()
//                .collect(Collectors.toList());

		// TR_ID로 발신자명 가져오기
		List<Map<String, Object>> senderNameList = this.getSenderNameByTrId(trIdList);
//        // 기프티쇼 연동 상품 아이디로 브랜드명 가져오기 // 251119 service 분리로 주석처리 (바로사용 바코드)
//        List<Map<String, Object>> brandNameList = this.getBrandNameByGoodsCd(goodsCdList);

		// 잔여일 설정
		for (GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl v : rvo.getRecvExchPosblList()) {
			// 쿠폰 잔여일 체크
			v.setLeftDateDif(String.valueOf(diffDate(v.getValidEndDt(), getDate("yyyyMMdd"), "yyyyMMdd")));
			// 잔여기간 정렬을 위해 만료된 핀은 999일 세팅
			if ( Integer.parseInt(v.getLeftDateDif()) < 0 ) {
				v.setLeftDateDif("999");
			}
		}
		// 잔여일 기준 정렬 (사용여부 확인불가 핀은 후순위로. 최신순 정렬)
		if ("remaining".equals(svo.getSortType())) {
			UseLeftDateTimeCompare timeCompare = new UseLeftDateTimeCompare();
			Collections.sort(rvo.getRecvExchPosblList(), timeCompare);
		}
		// 구매일순(최신 발행 기준 - 발행, 재발행) 정렬
		else {
			UseSendDateTimeCompare timeCompare = new UseSendDateTimeCompare();
			Collections.sort(rvo.getRecvExchPosblList(), timeCompare);
		}

		for (GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl recvExchPosbl : rvo.getRecvExchPosblList()) {
			MyCouponVO vo = new MyCouponVO();

			// 발행, 재발행, 반품 상태가 아닌 쿠폰 제외
			if(("발행".equals(recvExchPosbl.getPinStatusNm()) || "재발행".equals(recvExchPosbl.getPinStatusNm()) || "반품".equals(recvExchPosbl.getPinStatusNm())) ){

				// 사용여부 확인 불가 쿠폰 제외
				boolean removeFlag = false;
				for( int k=0; k<mmsNotList.size(); k++ ) {
					if( mmsNotList.get(k).equals(CommonUtil.nvl(recvExchPosbl.getUseComCd(), "")) ) {
						removeFlag = true;
						break;
					}
				}
				if ( !removeFlag ) {
					vo.setSenderCtn(recvExchPosbl.getSenderTelNo());
//				vo.setSenderCtn(StringUtil.maskingReceiptCPNum(recvExchPosbl.getSenderTelNo()));
					vo.setReceiverCtn(recvExchPosbl.getRecverTelNo());
					vo.setPinNo(recvExchPosbl.getPinNo());
					vo.setTrId(recvExchPosbl.getTrId());
					vo.setSendMassId(recvExchPosbl.getMdCode());
					vo.setGoodsName(recvExchPosbl.getGoodsNm());
					vo.setLimitEndDate(recvExchPosbl.getValidEndDt());
					vo.setUseComName(recvExchPosbl.getUseComNm());
					vo.setRegDate(recvExchPosbl.getOrderDtm().substring(0, 8));
					vo.setRegTime(recvExchPosbl.getOrderDtm().substring(8, 14));
					vo.setRealTotalPrice(recvExchPosbl.getRealSellPrice());
					vo.setPinStatusName(recvExchPosbl.getPinStatusNm());
					vo.setGoodsSeq(recvExchPosbl.getGoodsCd());
					vo.setGoodsImage(recvExchPosbl.getGoodsImgFullPath());
					vo.setCouponStatusPosbl(recvExchPosbl.getPinStatusInqryIntercYn());
					vo.setGishowpickYn("N");
					vo.setExtdPosblYn(recvExchPosbl.getExtdPosblYn());
					// mms메시지
					vo.setMmsMessage(recvExchPosbl.getMmsCdet());
					// 잔여기간 설정을 위해 만료된 핀은 999일 세팅후 다시 0일로 변경
					if ( "999".equals(recvExchPosbl.getLeftDateDif()) ) {
						vo.setLeftDate("0");
					}
					else {
						vo.setLeftDate(recvExchPosbl.getLeftDateDif());
					}

					// 해당 TR_ID에 맞는 발행자가 없으면 빈값으로
					vo.setSenderName("");

					if(senderNameList != null){
						Iterator<Map<String, Object>> iterator = senderNameList.iterator();
						while (iterator.hasNext()) {
							Map<String, Object> senderName = iterator.next();
							if (senderName.get("TR_ID").equals(recvExchPosbl.getTrId())) {
								vo.setSenderName((String) senderName.get("SNDR_NM"));
								iterator.remove(); // 리스트에서 제거
								break;
							}
						}
					}
//					// 브랜드명 미존재시 빈값 처리 // 251119 service 분리로 주석처리 (바로사용 바코드)
//					vo.setBrandNm("");
//					if (brandNameList != null) {
//						Iterator<Map<String, Object>> iterator = brandNameList.iterator();
//						while (iterator.hasNext()) {
//							Map<String, Object> brandNm = iterator.next();
//							if (brandNm.get("GOODS_CD").equals(recvExchPosbl.getGoodsCd())) {
//								vo.setBrandNm((String) brandNm.get("BRAND_NAME"));
//								break;
//							}
//						}
//					}
//				if( "15886474".equals(recvExchPosbl.getSenderTelNo()) ){
//					vo.setSenderName("기프티쇼");
//				} else if( !"".equals(svo.getReceiver_tel_no()) && recvExchPosbl.getSenderTelNo().equals(svo.getReceiver_tel_no()) ) {
//					vo.setSenderName("나에게");
//				} else {
//					// 해당 TR_ID에 맞는 발행자가 없으면 빈값으로
//					vo.setSenderName("");
//
//					if(senderNameList != null){
//						Iterator<Map<String, Object>> iterator = senderNameList.iterator();
//						while (iterator.hasNext()) {
//							Map<String, Object> senderName = iterator.next();
//							if (senderName.get("TR_ID").equals(recvExchPosbl.getTrId())) {
//								vo.setSenderName((String) senderName.get("SNDR_NM"));
//								iterator.remove(); // 리스트에서 제거
//								break;
//							}
//						}
//					}
//				}

					list.add(vo);
				}
			}
		}
		return list;
	}


    /**
     * 기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410)
     * 바텀바 > 바코드 > 바로사용 기프티쇼 목록 조회 (잔액 존재 금액권도 목록에 노출)
     *
     * @param svo 타입의 요청 모델
     * @return List<MyCouponVO> 결과 모델
     * @throws RestException
     */
    @Override
    public List<MyCouponVO> getReceiverExchposblInfoBarcode(GiftiShowMBSReceiverExchposblInfoSVO svo) throws RestException {
        GiftiShowMBSReceiverExchposblInfoRVO rvo = new GiftiShowMBSReceiverExchposblInfoRVO();
        List<MyCouponVO> list = new ArrayList<>();

        if (Objects.isNull(svo.getReceiver_tel_no())) {
            throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "전화번호는 필수 값입니다.");
        }

        try {
            RestResponse<GiftiShowMBSReceiverExchposblInfoRVO> restResponse = (RestResponse<GiftiShowMBSReceiverExchposblInfoRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/receiverExchposblInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
            rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSReceiverExchposblInfoRVO.class);
            //log.info("사용가능 기프티쇼 GW Response ::: {}", rvo.toString());
        } catch (Exception e) {
            log.error("[기프티쇼 매체연동 수신자 교환가능 핀 정보 조회 (0410) Gateway 호출 오류 ===== ] {}", e.getMessage());
        }

        if (rvo.getRecvExchPosblList() == null || rvo.getRecvExchPosblList().size() == 0) {
            return null;
        }

        // 선물받은 내역 리스트에서 기프티쇼 연동 상품 아이디를 중복 제거하여 리스트 생성
        List<String> goodsCdList = rvo.getRecvExchPosblList().stream()
                .map(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl::getGoodsCd)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 기프티쇼 연동 상품 아이디로 브랜드명 가져오기
        List<Map<String, Object>> brandNameList = this.getBrandNameByGoodsCd(goodsCdList);

        // 잔여일 설정
        for (GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl v : rvo.getRecvExchPosblList()) {
            // 쿠폰 잔여일 체크
            v.setLeftDateDif(String.valueOf(diffDate(v.getValidEndDt(), getDate("yyyyMMdd"), "yyyyMMdd")));
            // 잔여기간 정렬을 위해 만료된 핀은 999일 세팅
            if (Integer.parseInt(v.getLeftDateDif()) < 0) {
                v.setLeftDateDif("999");
            }
        }
        // 잔여일 기준 정렬
        if ("remaining".equals(svo.getSortType())) {
            UseLeftDateTimeCompareBarcode timeCompare = new UseLeftDateTimeCompareBarcode();
            Collections.sort(rvo.getRecvExchPosblList(), timeCompare);
        }
        // 구매일순(기프티쇼 수신일 기준) 정렬
        else {
            UseSendDateTimeCompareBarcode timeCompare = new UseSendDateTimeCompareBarcode();
            Collections.sort(rvo.getRecvExchPosblList(), timeCompare);
        }

        for (GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl recvExchPosbl : rvo.getRecvExchPosblList()) {
            MyCouponVO vo = new MyCouponVO();

            // 발행, 재발행, 반품 상태가 아닌 쿠폰 제외
            if (("발행".equals(recvExchPosbl.getPinStatusNm())
                    || "재발행".equals(recvExchPosbl.getPinStatusNm())
                    || "반품".equals(recvExchPosbl.getPinStatusNm()))
                    // + 발행, 재발행, 반품 상태가 아닌 쿠폰 중 금액권 case 중 잔액이 0이 아닌 쿠폰
                    || ("교환(사용완료)".equals(recvExchPosbl.getPinStatusNm())
                    && "BAL".equals(recvExchPosbl.getGoodsTypeCd())
                    && "Y".equals(recvExchPosbl.getBalInqryYn())
                    && !"0".equals(recvExchPosbl.getBalance()))
            ) {

                // 사용여부 확인 불가 교환처 제외 NKSHOPB2C-23003
                boolean removeFlag = false;
                for( int k=0; k<balanceCouponNotList.size(); k++ ) {
                    if (CommonUtil.nvl(recvExchPosbl.getUseComCd(), "").contains(balanceCouponNotList.get(k))) {
                        removeFlag = true;
                        break;
                    }
                }

                if (!removeFlag) {
                    vo.setSenderCtn(recvExchPosbl.getSenderTelNo());
//				vo.setSenderCtn(StringUtil.maskingReceiptCPNum(recvExchPosbl.getSenderTelNo()));
                    vo.setReceiverCtn(recvExchPosbl.getRecverTelNo());
                    vo.setPinNo(recvExchPosbl.getPinNo());
                    vo.setTrId(recvExchPosbl.getTrId());
                    vo.setSendMassId(recvExchPosbl.getMdCode());
                    vo.setGoodsName(recvExchPosbl.getGoodsNm());
                    vo.setLimitEndDate(recvExchPosbl.getValidEndDt());
                    vo.setUseComCode(recvExchPosbl.getUseComCd());              // 기프티쇼 교환처 코드
                    vo.setUseComName(recvExchPosbl.getUseComNm());              // 기프티쇼 교환처 이름
                    vo.setRegDate(recvExchPosbl.getOrderDtm().substring(0, 8));
                    vo.setRegTime(recvExchPosbl.getOrderDtm().substring(8, 14));
                    vo.setRealTotalPrice(recvExchPosbl.getRealSellPrice());
                    vo.setPinStatusName(recvExchPosbl.getPinStatusNm());
                    vo.setGoodsSeq(recvExchPosbl.getGoodsCd());
                    vo.setGoodsImage(recvExchPosbl.getGoodsImgFullPath());
                    vo.setCouponStatusPosbl(recvExchPosbl.getPinStatusInqryIntercYn());
                    vo.setGishowpickYn("N");
                    vo.setExtdPosblYn(recvExchPosbl.getExtdPosblYn());
                    // mms메시지
                    vo.setMmsMessage(recvExchPosbl.getMmsCdet());
                    // 잔여기간 설정을 위해 만료된 핀은 999일 세팅후 다시 0일로 변경
                    if ("999".equals(recvExchPosbl.getLeftDateDif())) {
                        vo.setLeftDate("0");
                    } else {
                        vo.setLeftDate(recvExchPosbl.getLeftDateDif());
                    }
                    // 하단 기프티쇼 바코드 용 필드 값 추가
                    vo.setCnsmPrice(recvExchPosbl.getCnsmPrice());          // 소비자금액
                    vo.setGoodsTypeCd(recvExchPosbl.getGoodsTypeCd());
                    vo.setBalInqryYn(recvExchPosbl.getBalInqryYn());
                    vo.setBalance(recvExchPosbl.getBalance());

                    // 브랜드명 미존재시 빈값 처리
                    vo.setBrandNm("");
                    if (brandNameList != null) {
                        Iterator<Map<String, Object>> iterator = brandNameList.iterator();
                        while (iterator.hasNext()) {
                            Map<String, Object> brandNm = iterator.next();
                            if (brandNm.get("GOODS_CD").equals(recvExchPosbl.getGoodsCd())) {
                                vo.setBrandNm((String) brandNm.get("BRAND_NAME"));
                                break;
                            }
                        }
                    }
                    list.add(vo);
                }
            }
        }
        return list;
    }



	/**
	 * 기프티쇼 내부연동 구매내역 및 선불 받은 내역 리스트 조회 (쿠폰상세)
	 * @param apiDto 타입의 요청 모델
	 * @return MyCouponVO 결과 모델
	 * @throws RestException
	 */
	@Override
	public MyCouponVO getCouponDetail(ApiDto apiDto) throws RestException {
		MyCouponVO vo = new MyCouponVO();
		RestResponse<?> restResponse = new RestResponse<>();
		RestResponse<?> restResponse2 = new RestResponse<>();
		try {

			restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowapi/apiCouponListMap", apiDto, RestResponse.class, restUtil.getHeader()).getBody();
			Map<String, Object> map = objectMapper.convertValue(restResponse.getData(), Map.class);

			List<Map<String, Object>> couponList = (List<Map<String, Object>>) map.getOrDefault("couponList", new ArrayList<>());
			
			// couponList가 비어 잆으면 null 리턴
			if(couponList.isEmpty()){
				return null;
			}

			// 선물받은 내역 리스트에서 TR_ID만 가져온다
			List<String> trIdList = new ArrayList<>();
			trIdList.add(apiDto.getTrId());
			// TR_ID로 발신자명 가져오기
			List<Map<String, Object>> senderNameList = this.getSenderNameByTrId(trIdList);

			// 보낸사람
			String senderCtn = (String) couponList.get(0).getOrDefault("mdn", "");
			// 받는사람
			String receiverCtn = ((String) couponList.get(0).getOrDefault("user_ctn", ""));;
			// 요청값 그대로 리턴
			vo.setTrId(apiDto.getTrId());

			vo.setSenderCtn(senderCtn);
			//vo.setSenderCtn(StringUtil.maskingReceiptCPNum((String) couponList.get(0).getOrDefault("mdn", "")));
			vo.setGoodsSeq((String) couponList.get(0).getOrDefault("goods_id", ""));
			vo.setRegDate((String) couponList.get(0).getOrDefault("reg_dt", ""));					// 유효기간 시작일
			vo.setRegTime((String) couponList.get(0).getOrDefault("reg_tm", ""));					// 유효기간 시작시간
			vo.setLimitEndDate((String) couponList.get(0).getOrDefault("period_end", ""));			// 유효기간 만료일
			vo.setUseComName((String) couponList.get(0).getOrDefault("usecom_nm", ""));				// 교환처
			vo.setUseComCode((String) couponList.get(0).getOrDefault("usecom_cd", ""));				// 교환처코드
			vo.setCouponStatusPosbl((String) couponList.get(0).getOrDefault("coupon_status_posbl", ""));
			vo.setExtdPosblYn((String) couponList.get(0).getOrDefault("extd_posbl", "")); 				// 유효기간 연장 가능여부
			vo.setB2bGoods((String) couponList.get(0).getOrDefault("b2b_goods", ""));				// B2B/B2C 상품 여부
			vo.setStadTermsApply((String) couponList.get(0).getOrDefault("stad_terms_apply", "")); 	// 표준약관 적용 여부
			vo.setGoodsName((String) couponList.get(0).getOrDefault("goods_nm", ""));
			vo.setGoodsType((String) couponList.get(0).getOrDefault("goods_type", ""));
			vo.setGoodsImage((String) couponList.get(0).getOrDefault("goods_img", ""));
			vo.setMmsImg((String) couponList.get(0).getOrDefault("mms_img", ""));
			vo.setMmsMessage((String) couponList.get(0).getOrDefault("mms_msg", ""));
			vo.setPinStatusName((String) couponList.get(0).getOrDefault("status", ""));				// 핀상태코드명
			vo.setPinNo((String) couponList.get(0).getOrDefault("pin_code", ""));					// 핀 번호
			vo.setTotalPrice((String) couponList.get(0).getOrDefault("total_price", ""));			// 가격
			vo.setReceiverCtn(receiverCtn);
			// dday
			vo.setLeftDate(String.valueOf(diffDate(vo.getLimitEndDate(), getDate("yyyyMMdd"), "yyyyMMdd")));

			// 기프티쇼, 나에게 아닌 경우 전화번호로 보여준다.
			vo.setSenderName("");

			if(senderNameList != null && senderNameList.size() > 0){
				vo.setSenderName((String) senderNameList.get(0).get("SNDR_NM"));
			}

//			if( "15886474".equals(senderCtn) ){
//				vo.setSenderName("기프티쇼");
//			} else if( !"".equals(receiverCtn) && senderCtn.equals(receiverCtn) ) {
//				vo.setSenderName("나에게");
//			} else {
//				// 기프티쇼, 나에게 아닌 경우 전화번호로 보여준다.
//				vo.setSenderName("");
//
//				if(senderNameList != null && senderNameList.size() > 0){
//					vo.setSenderName((String) senderNameList.get(0).get("SNDR_NM"));
//				}
//			}

			// 쿠폰 재전송 횟수 조회
			if(!StringUtil.isEmpty(apiDto.getTrId())){

				Map<String, Object> resendCouponCntMap = new HashMap<>();
				resendCouponCntMap.put("trId", apiDto.getTrId());
				resendCouponCntMap.put("apiExeTpVal", apiDto.getApiExeTpVal());

				int resendCouponCnt = giftiShowMapper.getResendCouponCnt(resendCouponCntMap);

				vo.setSendCnt(resendCouponCnt);
			}
			// 핀번호로 거래아이디 조회
			if(!StringUtil.isEmpty(vo.getPinNo())){
				String ordId = giftiShowMapper.findOrdIdByPin(vo.getPinNo());
				// 환불요청시 (0611) payId에 ordId로 값으로 넘긴다.
				vo.setPayId(ordId);
			}
			// 단일 쿠폰 상세 정보(0451) pinStatus (핀 상태코드)
			GiftiShowMBSCouponSVO svo = new GiftiShowMBSCouponSVO();
			svo.setTr_id(apiDto.getTrId());
			restResponse2 = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowmbs/coupon", svo, RestResponse.class, restUtil.getHeader()).getBody();
			Map<String, Object> map2 = objectMapper.convertValue(restResponse2.getData(), Map.class);
			List<Map<String, Object>> couponInfoList = (List<Map<String, Object>>) map2.getOrDefault("couponInfoList", new ArrayList<>());
			// 핀상태코드 추가
			vo.setPinStatus((String) couponInfoList.get(0).getOrDefault("pinStatusCd", ""));

			// 통합이전 상품에 대해서는 환불불가 처리
			// 신규 기쇼상품 여부
			if (vo.getTrId() != null) {
				Map<String,String> param = new HashMap<String,String>();
				param.put("trId", vo.getTrId());
				int prdCnt = giftiShowMapper.selectGftsPrdCountByTrId(param);
				if (prdCnt == 0) {
					vo.setGftsMstPrdYn("N");
				}
				else {
					vo.setGftsMstPrdYn("Y");
				}
			}
			else {
				vo.setGftsMstPrdYn("N");
			}

		} catch (Exception e) {
			log.error("[기프티쇼 내부연동 구매내역 및 선불 받은 내역 리스트 조회 Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		return vo;
	}



	/**
	 * 기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451)
	 * @param svo 타입의 요청 모델
	 * @return MyCouponVO 결과 모델
	 * @throws RestException
	 */
	@Override
	public MyCouponVO getCouponInfo(GiftiShowMBSCouponSVO svo) throws RestException {
		GiftiShowMBSCouponRVO rvo = new GiftiShowMBSCouponRVO();
		MyCouponVO vo = new MyCouponVO();


		if(Objects.isNull(svo.getPin_no()) && Objects.isNull(svo.getTr_id())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "핀번호 또는 거래아이디 중 하나는 필수 값입니다.");
		}

		try {
			RestResponse<GiftiShowMBSCouponRVO> restResponse = (RestResponse<GiftiShowMBSCouponRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/coupon", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSCouponRVO.class);
		} catch (Exception e) {
			log.error("[기프티쇼 매체연동 단일 쿠폰 상세 정보 (0451) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		if(rvo.getCouponInfoList() != null && !rvo.getCouponInfoList().isEmpty()) {
			GiftiShowMBSCouponRVO.CouponInfo couponInfo = new GiftiShowMBSCouponRVO.CouponInfo();
			couponInfo = rvo.getCouponInfoList().get(0);

			vo.setTrId(svo.getTr_id());
			//vo.setSendMassId(svo.getSendMassId());
			//vo.setSenderName(svo.getSenderName());
			//vo.setMmsMessage(svo.getSenderNameComment());

			vo.setSenderCtn(StringUtil.maskingReceiptCPNum(couponInfo.getSenderTelNo()));
			vo.setReceiverCtn(couponInfo.getRecverTelNo());
			vo.setPinNo(couponInfo.getPinNo());
			vo.setGoodsName(couponInfo.getGoodsNm());
			vo.setLimitEndDate(couponInfo.getValidPrdEndDt().substring(0, 8));
			vo.setRegDate(couponInfo.getOrderDtm().substring(0, 8));
			vo.setRegTime(couponInfo.getOrderDtm().substring(8, 14));
			vo.setRealTotalPrice(couponInfo.getSellPriceAmt());
			vo.setPinStatusCd(couponInfo.getPinStatusCd());
			vo.setPinStatusName(couponInfo.getPinStatusNm());
			vo.setGoodsSeq(couponInfo.getGoodsCd());
			vo.setGoodsImage(couponInfo.getGoodsImg500());
			vo.setGishowpickYn("N");
		}
		return vo;
	}




	/**
	 * 기프티쇼 쿠폰 재전송
	 * @param svo 타입의 요청 모델
	 * @return GiftiShowMBSResponseRVO 결과 모델
	 * @throws RestException
	 */
	@Override
	public GiftiShowMBSResponseRVO resendCoupon(GiftiShowMBSResendSVO svo) throws RestException{
		GiftiShowMBSResponseRVO rvo = new GiftiShowMBSResponseRVO();
		GiftiShowLogSVO resendLogMap = new GiftiShowLogSVO();
		RestResponse<GiftiShowMBSResponseRVO> restResendResponse = new RestResponse<>();
		RestResponse<?> resendResponse = new RestResponse<>();

		ResendEcouponSVO reSVO = new ResendEcouponSVO();
		reSVO.setTrId(svo.getTr_id());

		/* 쿠폰 재전송 게이트웨이 API 호출 */
		reSVO.setCstId(svo.getCstId());
		reSVO.setSmsFlag(svo.getSms_flag()); //SMS발송여부
//		reSVO.setOrdId(ordId);
		reSVO.setInstprId(svo.getInstprId());
		reSVO.setMdfprId(svo.getMdfprId());
		reSVO.setApiExeTpVal(svo.getLoggingApiExeTpVal());
		reSVO.setGftsMstPrdYn(svo.getGftsMstPrdYn());

		/* E쿠폰 재전송 게이트웨이 API 호출 */
		resendResponse = ecouponService.resendEcoupon(reSVO);
		MhowsResult resendResult = new MhowsResult();
		resendResult = objectMapper.convertValue(resendResponse.getData(), MhowsResult.class);
//                mdcode = resendResult.getMdcode();

		log.info(">>>>>>>>>>>>>>>>>>orderDetailResendECoupon resendResponse:{}", resendResponse);
		log.info(">>>>>>>>>>>>>>>>>>orderDetailResendECoupon resendResult:{}", resendResult);

		if (HttpStatus.OK.toString().equals(resendResponse.getResultCode())) {
			rvo.setResCode("0000");
			rvo.setResMsg(resendResult.getReason());
			if("0".equals(resendResult.getCode())) {

			}else{
				rvo.setResCode("9999");
				rvo.setResMsg("수신불가");
			}
		}else{
			rvo.setResCode("9999");
			rvo.setResMsg("수신불가");
		}

		return rvo;
	}




	/**
	 * 기프티쇼 쿠폰 자동 기간연장 API
	 * @param apiDto 타입의 요청 모델
	 * @return GiftiShowApiResponse 결과 모델
	 * @throws RestException
	 */
	@Override
	public GiftiShowApiResponse extendCoupon(ApiDto apiDto) throws RestException {
		GiftiShowApiResponse rvo = new GiftiShowApiResponse();

		if(Objects.isNull(apiDto.getTrId())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "거래아이디는 필수 값입니다.");
		}

		GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

		String gftsLogNo = giftiShowMapper.selectLogNo();

		giftiShowLogSVO.setGftsLogNo(gftsLogNo);							                    // 기프티쇼 로그 번호
		giftiShowLogSVO.setApiCdVal("extendCouponMedia");									    // API 코드값
		giftiShowLogSVO.setLinkClsfVal("MBS");            										// 연동유형값
		giftiShowLogSVO.setApiExeTpVal("FO_PRESENT");            								// API 실행구분값
		giftiShowLogSVO.setTrstIdVal(apiDto.getTrId());											// TR_ID
		giftiShowLogSVO.setEcpnPinNo(apiDto.getPinNo());										// PIN번호
//		giftiShowLogSVO.setOrdId("");			            									// 주문ID
		giftiShowLogSVO.setCstId(apiDto.getCstId());		            						// 고객ID
//		giftiShowLogSVO.setReqsAmt("");			            									// 요청금액
		giftiShowLogSVO.setReqsTrnsMsgCnn(apiDto.toString());			            			// 요청전문내용
		giftiShowLogSVO.setInstprId(apiDto.getInstprId());				    					// 등록자ID
		giftiShowLogSVO.setMdfprId(apiDto.getMdfprId());				    					// 수정자ID

		try {
			giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
		} catch (Exception e) {
			log.error("[기프티쇼 쿠폰 자동 기간연장 GiftishowGiftBoxServiceImpl extendCoupon insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
		}

		try {
			RestResponse<GiftiShowApiResponse> restResponse = (RestResponse<GiftiShowApiResponse>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowapi/extendCoupon", apiDto, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowApiResponse.class);

			if(rvo != null){
				giftiShowLogSVO.setAnsMsgCnn(rvo.getResult().getReason());			// 응답메시지내용
				giftiShowLogSVO.setAnsCdVal(rvo.getResult().getCode());				// 응답코드값
				giftiShowLogSVO.setAnsTrnsMsgCnn(rvo.getResult().toString());		// 응답전문내용
			}else{
				giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
				giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
			}

			try {
				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
			} catch (Exception e) {
				log.error("[기프티쇼 쿠폰 자동 기간연장 GiftishowGiftBoxServiceImpl extendCoupon updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}

		} catch (Exception e) {
			log.error("[기프티쇼 쿠폰 자동 기간연장 API Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		return rvo;
	}



	/**
	 * 기프티쇼 단일 상품 정보 (0101)
	 * @param svo 타입의 요청 모델
	 * @return GiftiShowMBSGoodsRVO 결과 모델
	 * @throws RestException
	 */
	@Override
	public GiftiShowMBSGoodsRVO goods(GiftiShowMBSGoodsSVO svo) throws RestException{
		GiftiShowMBSGoodsRVO rvo = new GiftiShowMBSGoodsRVO();

		if(Objects.isNull(svo.getGoods_cd())) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "상품아이디는 필수 값입니다.");
		}

		try {
			RestResponse<GiftiShowMBSGoodsRVO> restResponse = (RestResponse<GiftiShowMBSGoodsRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/goods", svo, RestResponse.class, restUtil.getHeader()).getBody();
			rvo = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSGoodsRVO.class);

		} catch (Exception e) {
			log.error("[기프티쇼 단일 상품 정보 (0101) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		return rvo;
	}



	/**
	 * 기프티쇼 환불 제외 대상 목록
	 */
	@Override
	public List<String> noRefundBrandCodeList() throws RestException{
		List<String> noRefundBrandCodeList = new ArrayList<>();
		noRefundBrandCodeList = giftiShowMapper.noRefundBrandCodeList();

//		List<String> noRefundBrandCodeList = Arrays.asList(noRefundBrandCode.split(","));

		return noRefundBrandCodeList;
	}



	/**
	 * 기프티쇼 선물함 환불신청(포인트 환불)
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
	@Override
	public Map<String, Object> pointRefund(GiftiShowRefundSVO svo) throws RestException{

		// 환불가능여부 체크
		if(!this.isRefundable(svo)){
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "기프티쇼 환불을 원하실 경우, 모바일 고객센터 또는 1:1 문의에서 신청해 주세요.");
		}

		// 포인트시스템 포인트 적립 (0103)
		GiftiShowPointSVO.PointAddParam pointAddParam = new GiftiShowPointSVO.PointAddParam();
		GiftiShowPointRVO pointAddRVO = new GiftiShowPointRVO();
		GiftiShowLogSVO pointAddLogMap = new GiftiShowLogSVO();

		// 기프티쇼 매체연동 환불관련요청(0611)
		GiftiShowMBSRefundPaymentSVO giftiShowMBSRefundPaymentSVO = new GiftiShowMBSRefundPaymentSVO();
		GiftiShowMBSRefundPaymentRVO giftiShowMBSRefundPaymentRVO = new GiftiShowMBSRefundPaymentRVO();
		GiftiShowLogSVO refundPaymentLogMap = new GiftiShowLogSVO();

		// 포인트시스템 포인트 적립 취소 (0104)
		GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam = new GiftiShowPointSVO.PointAddCancelParam();
		GiftiShowPointRVO pointAddCanCelRVO = new GiftiShowPointRVO();
		GiftiShowLogSVO pointAddCancelLogMap = new GiftiShowLogSVO();

		// 알파포인트 환불요청내역
		AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO = new AlphaPointOrdCstApnRfnReqXSVO();

		// return Map
		Map<String,Object> resultMap = new HashMap<>();

		String dlgCstId = customerService.searchDlgCstIdByCstId(svo.getUserId());
		
		// 포인트시스템 포인트 적립 (0103) param 설정
		pointAddParam.setUser_id(dlgCstId);
		pointAddParam.setCharge_amount(svo.getChargeAmount());
		pointAddParam.setRequest_info1(svo.getTrId());
		pointAddParam.setRequest_info2(svo.getPinNo());
		pointAddParam.setMemo("수신자환불");
		pointAddParam.setAction_type_detail("13");					// 13 (환불90%포인트적립)

		// log Insert 포인트시스템 포인트 적립 (0103) param
		pointAddLogMap.setGftsLogNo(this.selectLogNo());							// 기프티쇼 로그 번호
		pointAddLogMap.setLinkClsfVal(pointAddParam.getLoggingLinkClsfVal());		// 연동유형값
		pointAddLogMap.setApiCdVal("G3003");										// API 코드값
		pointAddLogMap.setApiExeTpVal("FO_PRESENT");								// API 실행구분값
		pointAddLogMap.setCstId(dlgCstId);											// 고객ID
		pointAddLogMap.setEcpnPinNo(svo.getPinNo());								// E쿠폰PIN번호
		pointAddLogMap.setTrstIdVal(svo.getTrId());									// 트랜잭션ID값
		pointAddLogMap.setReqsAmt(svo.getChargeAmount());							// 요청금액
		pointAddLogMap.setReqsTrnsMsgCnn(svo.toString());							// 요청전문내용
		pointAddLogMap.setInstprId(svo.getLoggingInstprId());						// 등록자ID
		pointAddLogMap.setMdfprId(svo.getLoggingMdfprId());							// 수정자ID
		// 포인트시스템 포인트 적립 (0103) Gateway 호출, 기프티쇼로그 insert, update
		pointAddRVO = this.pointAdd(pointAddParam, pointAddLogMap);


		// 포인트시스템 포인트 적립 (0103) 0000 이면 성공
		if("0000".equals(pointAddRVO.getResCode())){

			// 알파포인트 환불요청내역 param 설정 (alphaPointOrdCstApnRfnReqXSVO, GiftiShowRefundSVO, 알파포인트환불방법코드, 알파포인트환불상태코드, logIdx)
			alphaPointOrdCstApnRfnReqXSVO = this.setAlphaPointOrdCstApnRfnReqXSVO(alphaPointOrdCstApnRfnReqXSVO, svo, "30", "3", pointAddRVO.getLogIdx());
			// 알파포인트 환불요청내역 INSERT
			this.insertOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);

			// 기프티쇼 매체연동 환불관련요청(0611) param 설정
			giftiShowMBSRefundPaymentSVO.setOperation_type("01");					// 01:수신자 자동 환불(자사매체용도), 02: 매체 쿠폰 환불
			giftiShowMBSRefundPaymentSVO.setRefund_type("07");						// 07:포인트충전, 08:계좌입금
			giftiShowMBSRefundPaymentSVO.setPay_id(svo.getPayId());					// 결제번호
			giftiShowMBSRefundPaymentSVO.setTr_id(svo.getTrId());					// 거래ID
			giftiShowMBSRefundPaymentSVO.setPin_no(svo.getPinNo());					// 핀번호
			giftiShowMBSRefundPaymentSVO.setUser_no(svo.getUserId());				// 회원번호
			giftiShowMBSRefundPaymentSVO.setRefund_amount(svo.getChargeAmount());	// 환불금액
			giftiShowMBSRefundPaymentSVO.setReceiver_no(svo.getReceiverNo());


			// log Insert 기프티쇼 매체연동 환불관련요청(0611)
			refundPaymentLogMap.setGftsLogNo(this.selectLogNo());											// 기프티쇼 로그 번호
			refundPaymentLogMap.setLinkClsfVal(giftiShowMBSRefundPaymentSVO.getLoggingLinkClsfVal());		// 연동유형값
			refundPaymentLogMap.setApiCdVal(giftiShowMBSRefundPaymentSVO.getApiCode());						// API 코드값
			refundPaymentLogMap.setApiExeTpVal("FO_PRESENT");												// API 실행구분값
			refundPaymentLogMap.setCstId(svo.getUserId());													// 고객ID
			refundPaymentLogMap.setEcpnPinNo(svo.getPinNo());												// E쿠폰PIN번호
			refundPaymentLogMap.setTrstIdVal(svo.getTrId());												// 트랜잭션ID값
			refundPaymentLogMap.setReqsAmt(svo.getChargeAmount());											// 요청금액
			refundPaymentLogMap.setReqsTrnsMsgCnn(svo.toString());											// 요청전문내용
			refundPaymentLogMap.setInstprId(svo.getLoggingInstprId());										// 등록자ID
			refundPaymentLogMap.setMdfprId(svo.getLoggingMdfprId());										// 수정자ID
			// 기프티쇼 매체연동 환불관련요청(0611) Gateway 호출, 기프티쇼로그 insert, update
			giftiShowMBSRefundPaymentRVO = this.refundPayment(giftiShowMBSRefundPaymentSVO, refundPaymentLogMap);

		}else{
			// 포인트 적립 실패
			resultMap.put("resCode", pointAddRVO.getResCode());
			resultMap.put("resMsg", pointAddRVO.getResMsg());
		}

		// 기프티쇼 매체연동 환불관련요청(0611) 0이면 성공
		if("0000".equals(giftiShowMBSRefundPaymentRVO.getResCode())){
			// 알파포인트 환불요청내역 update (환불완료)
			alphaPointOrdCstApnRfnReqXSVO.setApnRfnReqsStsCd("3");
			alphaPointOrdCstApnRfnReqXSVO.setRfnCmpDspsrId(svo.getLoggingInstprId());
			this.updateOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);

			resultMap.put("resCode", giftiShowMBSRefundPaymentRVO.getResCode());
			resultMap.put("resMsg", giftiShowMBSRefundPaymentRVO.getResMsg());
		}else{
			// 기프티쇼 매체연동 환불관련요청(0611) 실패 시 적립했던 포인트 적립취소처리
			// 알파포인트지급결재마스터
			AlphaPointOrdApnPaymAppMSVO ordApnPaymAppMSVO = new AlphaPointOrdApnPaymAppMSVO();
			ordApnPaymAppMSVO.setApnPaymAppId(this.getPnAlwnUseSequenceNo());
			ordApnPaymAppMSVO.setCstId(svo.getUserId());
			ordApnPaymAppMSVO.setPaymReqsAmt(svo.getChargeAmount());
			ordApnPaymAppMSVO.setApnIadTpCd("200");						// 100:지급, 200:차감
			ordApnPaymAppMSVO.setApnAlwnTpCd("210");					// 210:관리자지급취소
			ordApnPaymAppMSVO.setOrdId(svo.getPayId());
			ordApnPaymAppMSVO.setEcpnPinNo(svo.getPinNo());
			ordApnPaymAppMSVO.setInstprId(svo.getLoggingInstprId());
			ordApnPaymAppMSVO.setMdfprId(svo.getLoggingMdfprId());
			ordApnPaymAppMSVO.setApnAlwnSttCnn("기프티쇼선물함_환불처리취소");
			this.insertOrdApnPaymAppM(ordApnPaymAppMSVO);

			// 알파포인트지급결재상세
			AlphaPointOrdApnPaymAppDSVO ordApnPaymAppDSVO = new AlphaPointOrdApnPaymAppDSVO();
			ordApnPaymAppDSVO.setApnPaymAppId(ordApnPaymAppMSVO.getApnPaymAppId());
			ordApnPaymAppDSVO.setAppStsCd("80");			// 80:승인
			ordApnPaymAppDSVO.setInstprId(svo.getLoggingInstprId());
			ordApnPaymAppDSVO.setMdfprId(svo.getLoggingMdfprId());
			this.insertOrdApnPaymAppD(ordApnPaymAppDSVO);


			// 포인트시스템 포인트 적립 취소 (0104) param 설정
			pointAddCancelParam.setUser_id(dlgCstId);
			pointAddCancelParam.setLog_idx(pointAddRVO.getLogIdx());
			pointAddCancelParam.setCancel_amount(svo.getChargeAmount());
			pointAddCancelParam.setRequest_info1("");							// 지급결제마스터 KRY
			pointAddCancelParam.setMemo("환불오류에의한차감");
			pointAddCancelParam.setAction_type_detail("04");					// 관리자차감

			// log Insert 포인트시스템 포인트 적립 취소 (0104) param
			pointAddCancelLogMap.setGftsLogNo(this.selectLogNo());						// 기프티쇼 로그 번호
			pointAddCancelLogMap.setLinkClsfVal(pointAddCancelParam.getLoggingLinkClsfVal());		// 연동유형값
			pointAddCancelLogMap.setApiCdVal("G3004");												// API 코드값
			pointAddCancelLogMap.setApiExeTpVal("FO_PRESENT");										// API 실행구분값
			pointAddCancelLogMap.setCstId(dlgCstId);												// 고객ID
			pointAddCancelLogMap.setLogId(pointAddRVO.getLogIdx());									// 로그ID
			pointAddCancelLogMap.setEcpnPinNo(svo.getPinNo());										// E쿠폰PIN번호
			pointAddCancelLogMap.setTrstIdVal(svo.getTrId());										// 트랜잭션ID값
			pointAddCancelLogMap.setReqsAmt(svo.getChargeAmount());									// 요청금액
			pointAddCancelLogMap.setReqsTrnsMsgCnn(svo.toString());									// 요청전문내용
			pointAddCancelLogMap.setInstprId(svo.getLoggingInstprId());								// 등록자ID
			pointAddCancelLogMap.setMdfprId(svo.getLoggingMdfprId());								// 수정자ID
			// 포인트시스템 포인트 적립 취소 (0104) Gateway 호출, 기프티쇼로그 insert, update
			pointAddCanCelRVO = this.pointAddCancel(pointAddCancelParam, pointAddCancelLogMap);

			// 포인트시스템 포인트 적립 취소 (0104) 성공
			if("0000".equals(pointAddCanCelRVO.getResCode())){
				// 알파포인트지급결재마스터 logId update
				ordApnPaymAppMSVO.setLogId(pointAddCanCelRVO.getLogIdx());
				this.updateReqsOrdApnPaymAppM(ordApnPaymAppMSVO);

				// 알파포인트 환불요청내역 update (요청반려)
				alphaPointOrdCstApnRfnReqXSVO.setApnRfnReqsStsCd("2");
				this.updateOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);
			}
			resultMap.put("resCode", giftiShowMBSRefundPaymentRVO.getResCode());
			resultMap.put("resMsg", giftiShowMBSRefundPaymentRVO.getResMsg());
		}

		return resultMap;
	}



	/**
	 * 기프티쇼 선물함 환불신청(계좌입금 환불)
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
	@Override
	public Map<String, Object> acnRefund(GiftiShowRefundSVO svo) throws RestException{

		// 환불가능여부 체크
		if(!this.isRefundable(svo)){
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, "기프티쇼 환불을 원하실 경우, 모바일 고객센터 또는 1:1 문의에서 신청해 주세요.");
		}

		// 기프티쇼 매체연동 환불관련요청(0611)
		GiftiShowMBSRefundPaymentSVO giftiShowMBSRefundPaymentSVO = new GiftiShowMBSRefundPaymentSVO();
		GiftiShowMBSRefundPaymentRVO giftiShowMBSRefundPaymentRVO = new GiftiShowMBSRefundPaymentRVO();
		GiftiShowLogSVO refundPaymentLogMap = new GiftiShowLogSVO();

		// 알파포인트 환불요청내역
		AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO = new AlphaPointOrdCstApnRfnReqXSVO();

		// return Map
		Map<String,Object> resultMap = new HashMap<>();

		// 알파포인트 환불요청내역 param 설정 (alphaPointOrdCstApnRfnReqXSVO, GiftiShowRefundSVO, 알파포인트환불방법코드, 알파포인트환불상태코드, logIdx)
		alphaPointOrdCstApnRfnReqXSVO = this.setAlphaPointOrdCstApnRfnReqXSVO(alphaPointOrdCstApnRfnReqXSVO, svo, "20", "3", null);
		// 알파포인트 환불요청내역 INSERT
		this.insertOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);
		
		// 기프티쇼 매체연동 환불관련요청(0611) param 설정
		giftiShowMBSRefundPaymentSVO.setOperation_type("01");					// 01:수신자 자동 환불(자사매체용도), 02: 매체 쿠폰 환불
		giftiShowMBSRefundPaymentSVO.setRefund_type("08");						// 07:포인트충전, 08:계좌입금
		giftiShowMBSRefundPaymentSVO.setPay_id(svo.getPayId());					// 결제번호
		giftiShowMBSRefundPaymentSVO.setTr_id(svo.getTrId());					// 거래ID
		giftiShowMBSRefundPaymentSVO.setPin_no(svo.getPinNo());					// 핀번호
		giftiShowMBSRefundPaymentSVO.setRefund_amount(svo.getChargeAmount());	// 환불금액
		giftiShowMBSRefundPaymentSVO.setUser_no(svo.getUserId());				// 회원번호
		giftiShowMBSRefundPaymentSVO.setReceiver_no(svo.getReceiverNo());
		giftiShowMBSRefundPaymentSVO.setBank_id(svo.getBankId());				// 은행코드
		giftiShowMBSRefundPaymentSVO.setAccount_num(svo.getAccountNum());		// 계좌번호
		giftiShowMBSRefundPaymentSVO.setUser_name(svo.getUserName());			// 예금주
		
		// log Insert 기프티쇼 매체연동 환불관련요청(0611)
		refundPaymentLogMap.setGftsLogNo(this.selectLogNo());											// 기프티쇼 로그 번호
		refundPaymentLogMap.setLinkClsfVal(giftiShowMBSRefundPaymentSVO.getLoggingLinkClsfVal());		// 연동유형값
		refundPaymentLogMap.setApiCdVal(giftiShowMBSRefundPaymentSVO.getApiCode());						// API 코드값
		refundPaymentLogMap.setApiExeTpVal("FO_PRESENT");												// API 실행구분값
		refundPaymentLogMap.setCstId(svo.getUserId());													// 고객ID
		refundPaymentLogMap.setEcpnPinNo(svo.getPinNo());												// E쿠폰PIN번호
		refundPaymentLogMap.setTrstIdVal(svo.getTrId());												// 트랜잭션ID값
		refundPaymentLogMap.setReqsAmt(svo.getChargeAmount());											// 요청금액
		refundPaymentLogMap.setReqsTrnsMsgCnn(svo.toString());											// 요청전문내용
		refundPaymentLogMap.setInstprId(svo.getLoggingInstprId());										// 등록자ID
		refundPaymentLogMap.setMdfprId(svo.getLoggingMdfprId());										// 수정자ID
		// 기프티쇼 매체연동 환불관련요청(0611) Gateway 호출, 기프티쇼로그 insert, update
		giftiShowMBSRefundPaymentRVO = this.refundPayment(giftiShowMBSRefundPaymentSVO, refundPaymentLogMap);

		// 기프티쇼 매체연동 환불관련요청(0611) 0이면 성공
		if("0000".equals(giftiShowMBSRefundPaymentRVO.getResCode())) {
			// 알파포인트 환불요청내역 update (환불완료)
			alphaPointOrdCstApnRfnReqXSVO.setApnRfnReqsStsCd("3");
			alphaPointOrdCstApnRfnReqXSVO.setRfnCmpDspsrId(svo.getLoggingInstprId());
			this.updateOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);

			resultMap.put("resCode", giftiShowMBSRefundPaymentRVO.getResCode());
			resultMap.put("resMsg", giftiShowMBSRefundPaymentRVO.getResMsg());
		}else{
			// 알파포인트 환불요청내역 update (환불실패)
			alphaPointOrdCstApnRfnReqXSVO.setApnRfnReqsStsCd("2");
			this.updateOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);

			resultMap.put("resCode", giftiShowMBSRefundPaymentRVO.getResCode());
			resultMap.put("resMsg", giftiShowMBSRefundPaymentRVO.getResMsg());
		}

		return resultMap;
	}
	
	

	/**
	 * 포인트시스템 포인트 적립 (0103)
	 * @param pointAddParam
	 * @param giftiShowLogSVO
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO pointAdd(GiftiShowPointSVO.PointAddParam pointAddParam, GiftiShowLogSVO giftiShowLogSVO) throws RestException {
		// 포인트시스템 포인트 적립 (0103)
		GiftiShowPointRVO pointRVO = new GiftiShowPointRVO();
		RestResponse<GiftiShowPointRVO> restResponse = null;

		if(giftiShowLogSVO != null){
			try {
				// log Insert 포인트시스템 포인트 적립 (0103)
				giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);

			} catch (Exception e) {
				log.error("[포인트시스템 포인트 적립 (0103) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}

		try {
			// 포인트시스템 포인트 적립 (0103) Gateway 호출
			restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointAdd", pointAddParam, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				pointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
			}else{
				log.error("[포인트시스템 포인트 적립 (0103) Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[포인트시스템 포인트 적립 (0103) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		////////////////////// log update 포인트시스템 포인트 적립 (0103) start ////////////////////////////////
		if(giftiShowLogSVO != null){
			try {
				if(pointRVO != null){
					// 포인트시스템 포인트 적립 (0103) Gateway 호출 성공시 log
					giftiShowLogSVO.setLogId(pointRVO.getLogIdx());						// 로그ID
					// AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
					if(pointRVO.getResCode().length() > 10){
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResCode() + ":" + pointRVO.getResMsg());
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());
					}else{
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResMsg());			// 응답메시지내용
						giftiShowLogSVO.setAnsCdVal(pointRVO.getResCode());			// 응답코드값
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());		// 응답전문내용
					}
				}else{
					giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
					giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
				}

				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
			} catch (Exception e) {
				log.error("[포인트시스템 포인트 적립 (0103) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}
		////////////////////// log update 포인트시스템 포인트 적립 (0103) end ////////////////////////////////
		return pointRVO;
	}



	/**
	 * 포인트시스템 포인트 적립 취소 (0104)
	 * @param pointAddCancelParam
	 * @param giftiShowLogSVO
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	public GiftiShowPointRVO pointAddCancel(GiftiShowPointSVO.PointAddCancelParam pointAddCancelParam, GiftiShowLogSVO giftiShowLogSVO) throws RestException {
		// 포인트시스템 포인트 적립 취소 (0104)
		GiftiShowPointRVO pointRVO = new GiftiShowPointRVO();
		RestResponse<GiftiShowPointRVO> restResponse = null;

		if(giftiShowLogSVO != null){
			try {
				// log Insert 포인트시스템 포인트 적립 취소 (0104)
				giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
			} catch (Exception e) {
				log.error("[포인트시스템 포인트 적립 취소 (0104) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}

		try {
			// 포인트시스템 포인트 적립 취소 (0104) Gateway 호출
			restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointAddCancel", pointAddCancelParam, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				pointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
			}else{
				log.error("[포인트시스템 포인트 적립 취소 (0104) Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[포인트시스템 포인트 적립 취소 (0104) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		////////////////////// log update 포인트시스템 포인트 적립 취소 (0104) start ////////////////////////////////
		if(giftiShowLogSVO != null){
			try {
				if(pointRVO != null){
					giftiShowLogSVO.setLogId(pointRVO.getLogIdx());						// 로그ID
					// AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
					if(pointRVO.getResCode().length() > 10){
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResCode() + ":" + pointRVO.getResMsg());
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());
					}else{
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResMsg());			// 응답메시지내용
						giftiShowLogSVO.setAnsCdVal(pointRVO.getResCode());			// 응답코드값
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());		// 응답전문내용
					}
				}else{
					giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
					giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
				}
				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);

			} catch (Exception e) {
				log.error("[포인트시스템 포인트 적립 취소 (0104) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}
		////////////////////// log update 포인트시스템 포인트 적립 취소 (0104) end ////////////////////////////////
		return pointRVO;
	}



	/**
	 * 포인트시스템 포인트 적립 (0105)
	 * @param pointUseParam
	 * @param giftiShowLogSVO
	 * @return GiftiShowPointRVO
	 * @throws RestException
	 */
	@Override
	public GiftiShowPointRVO pointUse(GiftiShowPointSVO.PointUseParam pointUseParam, GiftiShowLogSVO giftiShowLogSVO) throws RestException {
		// 포인트시스템 포인트 적립 (0103)
		GiftiShowPointRVO pointRVO = null;
		RestResponse<GiftiShowPointRVO> restResponse = null;

		// 대표고객 아이디 조회
		String dlgCstId = customerService.searchDlgCstIdByCstId(pointUseParam.getUser_id());
		pointUseParam.setUser_id(dlgCstId);
		giftiShowLogSVO.setCstId(dlgCstId);

		if(giftiShowLogSVO.getGftsLogNo() == null || "".equals(giftiShowLogSVO.getGftsLogNo())){
			giftiShowLogSVO.setGftsLogNo(this.selectLogNo());
		}

		if(giftiShowLogSVO != null){
			try {
				// log Insert 포인트시스템 포인트 적립 (0103)
				giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);

			} catch (Exception e) {
				log.error("[포인트시스템 포인트 사용 (0105) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}

		try {
			// 포인트시스템 포인트 사용 (0105) Gateway 호출
			restResponse = (RestResponse<GiftiShowPointRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowpoint/pointUse", pointUseParam, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				pointRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowPointRVO.class);
			}else{
				log.error("[포인트시스템 포인트 사용 (0105) Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[포인트시스템 포인트 사용 (0105) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		////////////////////// log update 포인트시스템 포인트 사용 (0105) start ////////////////////////////////
		if(giftiShowLogSVO != null){
			try {
				if(pointRVO != null){
					// 포인트시스템 포인트 사용 (0105) Gateway 호출 성공시 log
					giftiShowLogSVO.setLogId(pointRVO.getLogIdx());						// 로그ID
					// AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
					if(pointRVO.getResCode().length() > 10){
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResCode() + ":" + pointRVO.getResMsg());
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());
					}else{
						giftiShowLogSVO.setAnsMsgCnn(pointRVO.getResMsg());			// 응답메시지내용
						giftiShowLogSVO.setAnsCdVal(pointRVO.getResCode());			// 응답코드값
						giftiShowLogSVO.setAnsTrnsMsgCnn(pointRVO.toString());		// 응답전문내용
					}
				}else{
					giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
					giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
				}

				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
			} catch (Exception e) {
				log.error("[포인트시스템 포인트 사용 (0105) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}
		////////////////////// log update 포인트시스템 포인트 적립 (0103) end ////////////////////////////////
		return pointRVO;
	}

	/**
	 * 기프티쇼 매체연동 환불관련요청(0611)
	 * @param giftiShowMBSRefundPaymentSVO
	 * @param giftiShowLogSVO
	 * @return GiftiShowMBSRefundPaymentRVO
	 * @throws RestException
	 */
	public GiftiShowMBSRefundPaymentRVO refundPayment(GiftiShowMBSRefundPaymentSVO giftiShowMBSRefundPaymentSVO, GiftiShowLogSVO giftiShowLogSVO) throws RestException {
		GiftiShowMBSRefundPaymentRVO giftiShowMBSRefundPaymentRVO = new GiftiShowMBSRefundPaymentRVO();
		RestResponse<GiftiShowMBSRefundPaymentRVO> restResponse = null;
		try {
			if(giftiShowLogSVO != null){
				try {
					// log Insert 기프티쇼 매체연동 환불관련요청(0611)
					giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
				} catch (Exception e) {
					log.error("[기프티쇼 매체연동 환불관련요청(0611) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
				}
			}
		} catch (Exception e) {
			log.error("[기프티쇼 매체연동 환불관련요청(0611) insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
		}
		try {
			// 기프티쇼 매체연동 환불관련요청(0611) Gateway 호출
			restResponse = (RestResponse<GiftiShowMBSRefundPaymentRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/refundPayment", giftiShowMBSRefundPaymentSVO, RestResponse.class, restUtil.getHeader()).getBody();
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				giftiShowMBSRefundPaymentRVO = objectMapper.convertValue(restResponse.getData(), GiftiShowMBSRefundPaymentRVO.class);
			}else{
				log.error("[기프티쇼 매체연동 환불관련요청(0611) Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[기프티쇼 매체연동 환불관련요청(0611) Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		////////////////////// log update log update 기프티쇼 매체연동 환불관련요청(0611) start ////////////////////////////////
		if(giftiShowLogSVO != null) {
			try {
				if (giftiShowMBSRefundPaymentRVO.getResCode() != null) {
					// AnsMsgCnn 사이즈가 10이 넘어가면 AnsMsgCnn에 넣는다.
					if (giftiShowMBSRefundPaymentRVO.getResCode().length() > 10) {
						// log update data
						giftiShowLogSVO.setAnsCdVal("9999");
						giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSRefundPaymentRVO.getResCode() + ":" + giftiShowMBSRefundPaymentRVO.getResMsg());
						giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSRefundPaymentRVO.toString());
					} else {
						// log update data
						giftiShowLogSVO.setAnsMsgCnn(giftiShowMBSRefundPaymentRVO.getResMsg());            // 응답메시지내용
						giftiShowLogSVO.setAnsCdVal(giftiShowMBSRefundPaymentRVO.getResCode());            // 응답코드값
						giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowMBSRefundPaymentRVO.toString());        // 응답전문내용
					}
				}else{
					giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
					giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
				}
				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);

			} catch (Exception e) {
				log.error("[기프티쇼 매체연동 환불관련요청(0611) updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}
		}
		////////////////////// log update log update 기프티쇼 매체연동 환불관련요청(0611) end ////////////////////////////////
		return giftiShowMBSRefundPaymentRVO;
	}






	/**
	 * 기프티쇼로그 시퀀스 생성
	 */
	public String selectLogNo(){
		String selectLogNo = "";
		try{
			selectLogNo = giftiShowMapper.selectLogNo();
		} catch (Exception e) {
			log.error("[알파포인트 지급결재 마스터 시퀀스 생성 selectLogNo 호출 오류 ===== ] {}", e.getMessage());
		}
		return selectLogNo;
	}

	/**
	 * 알파포인트 지급결재 마스터 시퀀스 생성
	 */
	public String getPnAlwnUseSequenceNo(){
		String pnAlwnUseSequenceNo = "";
		try{
			pnAlwnUseSequenceNo = alphaPointMapper.getPnAlwnUseSequenceNo();
		} catch (Exception e) {
			log.error("[알파포인트 지급결재 마스터 시퀀스 생성 getPnAlwnUseSequenceNo 호출 오류 ===== ] {}", e.getMessage());
		}
		return pnAlwnUseSequenceNo;
	}

	/**
	 * 알파포인트 지급결재 마스터 INSERT
	 * @param alphaPointOrdApnPaymAppMSVO
	 * @throws RestException
	 */
	public void insertOrdApnPaymAppM(AlphaPointOrdApnPaymAppMSVO alphaPointOrdApnPaymAppMSVO){
		try{
			alphaPointMapper.insertOrdApnPaymAppM(alphaPointOrdApnPaymAppMSVO);
		} catch (Exception e) {
			log.error("[알파포인트 지급결재 마스터 INSERT insertOrdApnPaymAppM 호출 오류 ===== ] {}", e.getMessage());
		}
	}

	/**
	 * 알파포인트 지급결재 마스터 UPDATE
	 * @param alphaPointOrdApnPaymAppMSVO
	 * @throws RestException
	 */
	public void updateReqsOrdApnPaymAppM(AlphaPointOrdApnPaymAppMSVO alphaPointOrdApnPaymAppMSVO){
		try {
			alphaPointMapper.updateReqsOrdApnPaymAppM(alphaPointOrdApnPaymAppMSVO);
		} catch (Exception e) {
			log.error("[알파포인트 지급결재 마스터 UPDATE updateReqsOrdApnPaymAppM 호출 오류 ===== ] {}", e.getMessage());
		}
	}

	/**
	 * 알파포인트 지급결재 상세 INSERT
	 * @param alphaPointOrdApnPaymAppDSVO
	 * @throws RestException
	 */
	public void insertOrdApnPaymAppD(AlphaPointOrdApnPaymAppDSVO alphaPointOrdApnPaymAppDSVO){
		try{
			alphaPointMapper.insertOrdApnPaymAppD(alphaPointOrdApnPaymAppDSVO);
		} catch (Exception e) {
			log.error("[알파포인트 지급결재 상세 INSERT insertOrdApnPaymAppD 호출 오류 ===== ] {}", e.getMessage());
		}
	}

	/**
	 * 알파포인트 환불요청 시퀀스 생성
	 */
	public String getAlphaPointRefundSequenceNo(){
		String alphaPointRefundSequenceNo = "";
		try{
			alphaPointRefundSequenceNo = alphaPointMapper.getAlphaPointRefundSequenceNo();
		} catch (Exception e) {
			log.error("[알파포인트 환불요청 시퀀스 생성 getAlphaPointRefundSequenceNo 호출 오류 ===== ] {}", e.getMessage());
		}
		return alphaPointRefundSequenceNo;
	}

	/**
	 * 알파포인트 환불요청 파라미터셋팅
	 * @param svo
	 * @param data
	 * @param apnRfnWayCd		알파포인트환불방법코드
	 * @param apnRfnReqsStsCd	알파포인트환불상태코드
	 * @param logId				포인트적립 시 UNIQUE KEY
	 * @return AlphaPointOrdCstApnRfnReqXSVO
	 */
	public AlphaPointOrdCstApnRfnReqXSVO setAlphaPointOrdCstApnRfnReqXSVO(AlphaPointOrdCstApnRfnReqXSVO svo, GiftiShowRefundSVO data, String apnRfnWayCd,
		String apnRfnReqsStsCd, String logId
	){
		svo.setApnRfnReqsSeq(this.getAlphaPointRefundSequenceNo());
		svo.setApnRfnWayCd(apnRfnWayCd);					// 알파포인트환불방법코드
		svo.setApnRfnReqsAmt(data.getTotalPrice());			// 알파포인트환불요청금액
		svo.setApnRfnFeeAmt(data.getFee());					// 알파포인트환불수수료금액
		svo.setApnLsRfnAmt(data.getChargeAmount());			// 알파포인트최종환불금액
//		svo.setApnRfnAcpDtm();								// 알파포인트환불접수일자
//		svo.setApnRfnArrDate();								// 알파포인트환불예정일자
		svo.setApnRfnReqsStsCd(apnRfnReqsStsCd);			// 알파포인트환불상태코드
		svo.setCstId(data.getUserId());						// 고객ID
		svo.setAcnNo(cipher.encrypt(data.getAccountNum()));	// 계좌번호
		svo.setRfnCmpDspsrId("");							// 환불완료처리자
//		svo.setOrdId(data.getPayId());						// 주문ID
		svo.setEcpnPinNo(data.getPinNo());					// E쿠폰PIN번호
		svo.setLogId(logId);								// 포인트적립 시 UNIQUE KEY
		svo.setInstprId(data.getLoggingInstprId());
		svo.setMdfprId(data.getLoggingMdfprId());

		return svo;
	}

	/**
	 * 알파포인트 환불요청 insert
	 * @param alphaPointOrdCstApnRfnReqXSVO
	 * @throws RestException
	 */
	public void insertOrdCstApnRfnReqX(AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO){
		try{
			alphaPointMapper.insertOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);
		} catch (Exception e) {
			log.error("[알파포인트 환불요청 INSERT insertOrdCstApnRfnReqX 호출 오류 ===== ] {}", e.getMessage());
		}
	}

	/**
	 * 알파포인트 환불요청 update
	 * @param alphaPointOrdCstApnRfnReqXSVO
	 * @throws RestException
	 */
	public void updateOrdCstApnRfnReqX(AlphaPointOrdCstApnRfnReqXSVO alphaPointOrdCstApnRfnReqXSVO){
		try{
			alphaPointMapper.updateOrdCstApnRfnReqX(alphaPointOrdCstApnRfnReqXSVO);
		} catch (Exception e) {
			log.error("[알파포인트 환불요청 UPDATE updateOrdCstApnRfnReqX 호출 오류 ===== ] {}", e.getMessage());
		}
	}



	/**
	 * 수신거절 리스트
	 * @param apiDto 타입의 요청 모델
	 * @return List<MyCouponVO> 결과 모델
	 * @throws RestException
	 */
	@Override
	public List<MyCouponVO> getCouponRefuseReceiveList(ApiDto apiDto) throws RestException {
		List<MyCouponVO> myCouponList = new ArrayList<>();
		RestResponse<?> restResponse = new RestResponse<>();
		RestResponse<?> restResponse2 = new RestResponse<>();
		try {

			restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowapi/apiCouponListMap", apiDto, RestResponse.class, restUtil.getHeader()).getBody();
			Map<String, Object> map = objectMapper.convertValue(restResponse.getData(), Map.class);

			List<Map<String, Object>> couponList = (List<Map<String, Object>>) map.getOrDefault("couponList", new ArrayList<>());

			// couponList가 비어 잆으면 null 리턴
			if(couponList.isEmpty()){
				return null;
			}

			for (Map<String, Object> couponMap : couponList) {
				/**
				 * 노출조건
				 * 1.쿠폰상태가 ‘발행’
				 * 2.발신번호가 휴대폰 발신번화와 수신번호가 동일하지 않을 때
				 * 3.발행기업코드가 기프티쇼닷컴(giftishowb2c / M000002434)이 아닌 경우 비노출 (gateway호출 시 mdcode자체를 M000002434 호출함)
				 * */
				if( !StringUtil.isEmpty(couponMap.get("status")) && "발행".equals(couponMap.get("status"))
					&& !( apiDto.getPhoneNo().equals(couponMap.get("mdn")) )
					&& !( "15886474".equals(couponMap.get("mdn")) )					// 선물 거절하기 클릭 시, 고객센터한테 쿠폰이 발행이 되어서 제외처리
					&& !( "18992211".equals(couponMap.get("mdn")) )					// 선물 거절하기 클릭 시, 고객센터한테 쿠폰이 발행이 되어서 제외처리
				){

					MyCouponVO vo = new MyCouponVO();
					vo.setTrId((String) couponMap.getOrDefault("coupon_id", ""));
					// 보낸사람
					String senderCtn = (String) couponMap.getOrDefault("mdn", "");
					// 받는사람
					String receiverCtn = ((String) couponMap.getOrDefault("user_ctn", ""));
					vo.setReceiverCtn(receiverCtn);
					vo.setSenderCtn(senderCtn);
//					vo.setSenderCtn(StringUtil.getMaskUsrNm(null, senderCtn));
					//vo.setSenderCtn(StringUtil.maskingReceiptCPNum((String) couponList.get(0).getOrDefault("mdn", "")));
					vo.setGoodsSeq((String) couponMap.getOrDefault("goods_id", ""));
					vo.setRegDate((String) couponMap.getOrDefault("reg_dt", ""));					// 유효기간 시작일
					vo.setRegTime((String) couponMap.getOrDefault("reg_tm", ""));					// 유효기간 시작시간
					vo.setLimitEndDate((String) couponMap.getOrDefault("period_end", ""));			// 유효기간 만료일
					vo.setUseComName((String) couponMap.getOrDefault("usecom_nm", ""));				// 교환처
					vo.setUseComCode((String) couponMap.getOrDefault("usecom_cd", ""));				// 교환처코드
					vo.setCouponStatusPosbl((String) couponMap.getOrDefault("coupon_status_posbl", ""));
					vo.setExtdPosblYn((String) couponMap.getOrDefault("extd_posbl", "")); 			// 유효기간 연장 가능여부
					vo.setB2bGoods((String) couponMap.getOrDefault("b2b_goods", ""));				// B2B/B2C 상품 여부
					vo.setStadTermsApply((String) couponMap.getOrDefault("stad_terms_apply", "")); 	// 표준약관 적용 여부
					vo.setGoodsName((String) couponMap.getOrDefault("goods_nm", ""));
					vo.setGoodsType((String) couponMap.getOrDefault("goods_type", ""));
					vo.setGoodsImage((String) couponMap.getOrDefault("goods_img", ""));
					vo.setMmsImg((String) couponMap.getOrDefault("mms_img", ""));
					vo.setMmsMessage((String) couponMap.getOrDefault("mms_msg", ""));
					vo.setPinStatusName((String) couponMap.getOrDefault("status", ""));				// 핀상태코드명
					vo.setPinNo((String) couponMap.getOrDefault("pin_code", ""));					// 핀 번호
					vo.setTotalPrice((String) couponMap.getOrDefault("total_price", ""));			// 가격
					vo.setMediumCode((String) couponMap.getOrDefault("medium_code", ""));
					myCouponList.add(vo);
				}

			}
		} catch (Exception e) {
			log.error("[기프티쇼 내부연동 구매내역 및 선불 받은 내역 리스트 조회 Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		return myCouponList;
	}


	/**
	 * 수신거절 처리
	 * @param svo 타입의 요청 모델
	 * @return List<GiftiShowApiResult> 결과 모델
	 * @throws RestException
	 */
	@Override
	public List<RecvRefuseRVO> recvRefuse(RecvRefuseListSVO svo) throws RestException{
		List<RecvRefuseRVO> resultList = new ArrayList<>();
		try {
			for (RecvRefuseSVO recvRefuseSVO : svo.getRecvRefuseListSVO()){
				RecvRefuseRVO recvRefuseRVO = new RecvRefuseRVO();
				// 1. 기존 핀 관리폐기 -> 구매자번호로 핀 재발행 (MMS발송)
				GiftiShowApiResponse apiRecvRefuseResponse;
				// 수신거절 API Gateway 호출 (수신거절 호출시 발신자에게 재발행된 핀번호로 mms 발송)
				recvRefuseSVO.setInstprId(svo.getInstprId());
				recvRefuseSVO.setMdfprId(svo.getMdfprId());
				apiRecvRefuseResponse = this.apiRecvRefuse(recvRefuseSVO);

				if("0".equals(apiRecvRefuseResponse.getResult().getCode())){

					// ORD_ECPN_ORD_D 핀번호 수신자 번호 업데이트 (거절 처리후 PinNo NUll 처리 및 발신자번호 업데이트)
					Map<String, Object> updateRecvRefuse = new HashMap<>();
					try {
						updateRecvRefuse.put("mdfprId", svo.getMdfprId());
						updateRecvRefuse.put("trId", recvRefuseSVO.getTrId());
						updateRecvRefuse.put("mblTelno", recvRefuseSVO.getSenderCtn());
						giftiShowMapper.updateRecvRefuse(updateRecvRefuse);
					} catch (Exception e) {
						log.error("[ORD_ECPN_ORD_D 핀번호 수신자 번호 업데이트 호출 오류 ===== ] {}", e.getMessage());
					}

					// 2. 재발행되었는지 핀상태 확인 후 진행 - 핀 상세 정보 확인 API Gateway 호출
					PinDetailInfoSVO pinDetailInfoSVO = new PinDetailInfoSVO();
					pinDetailInfoSVO.setTr_id(recvRefuseSVO.getTrId());

					PinDetailInfoRVO pinDetailInfoRVO;
					// 핀 상세 정보 확인 API Gateway 호출
					pinDetailInfoRVO = this.apiPinDetailInfo(pinDetailInfoSVO);
					// 핀 재발행전
					if( !"0".equals(pinDetailInfoRVO.getResult().getCode()) || !"G".equals(pinDetailInfoRVO.getValue().getPinDetailInfo().getPinStatus()) ) {
						int s = 0;
						boolean couponFlag = false;
						while( s < 5 && !couponFlag ) {

							try{
								log.info("핀 재발행 결과 미처리! - " + s);
								Thread.sleep(1000);
							} catch (NullPointerException e){
								log.info("NullPointerException e=" + e.getMessage());
							} catch (Exception e) {
								log.info("Exception e=" + e.getMessage());
							}
							s++;
							pinDetailInfoRVO = this.apiPinDetailInfo(pinDetailInfoSVO);

							if( "0".equals(pinDetailInfoRVO.getResult().getCode()) && "G".equals(pinDetailInfoRVO.getValue().getPinDetailInfo().getPinStatus()) ) {
								couponFlag = true;
							}
						}
					}
					try {
						// ORD_ECPN_ORD_D 핀번호 수신자 번호 업데이트 (거절 처리후 PinNo 업데이트)
						updateRecvRefuse.put("pinNo", pinDetailInfoRVO.getValue().getPinDetailInfo().getPinNo());
						giftiShowMapper.updateRecvRefuse(updateRecvRefuse);
					} catch (Exception e) {
						log.error("[ORD_ECPN_ORD_D 핀번호 업데이트 호출 오류 ===== ] {}", e.getMessage());
					}

					/*
					// 3. MMS 발송한 휴대전화번호로 SMS 발송
					ApiSendsmsSVO apiSendsmsSVO = new ApiSendsmsSVO();
					apiSendsmsSVO.setMsg(recvRefuseSVO.getReceiverCtn() + "님이 수신거절 반송하였습니다(쿠폰번호:" + pinDetailInfoRVO.getValue().getPinDetailInfo().getPinNo() +")");
					apiSendsmsSVO.setPhone_no(recvRefuseSVO.getSenderCtn());
					apiSendsmsSVO.setCallback(recvRefuseSVO.getSenderCtn());
					apiSendsmsSVO.setUser_id(recvRefuseSVO.getMediumCode());
					// (내부) SMS 발송 Gateway 호출
					GiftiShowApiResponse apiSendSmsResponse;
					apiSendSmsResponse = this.apiSendsms(apiSendsmsSVO);
					if("0".equals(apiSendSmsResponse.getResult().getCode())){
						log.info("매체연동 sms api 결과 - " + apiSendSmsResponse.getResult().getReason());
					}
					 */

					// 4. 기프티쇼수신거부내역 INSERT
					try {
						// log Insert (기프티쇼수신거부내역)
						OrdGftsRcvRflXSVO ordGftsRcvRflXSVO = new OrdGftsRcvRflXSVO();

						ordGftsRcvRflXSVO.setGftsRcvRflSeq(this.selectSqOrdGftsRcvRflX());
						ordGftsRcvRflXSVO.setGftsPrdId(recvRefuseSVO.getGoodsSeq());								// 기프티쇼상품ID
						ordGftsRcvRflXSVO.setGftsPrdNm(recvRefuseSVO.getGoodsName());								// 기프티쇼상품명
						ordGftsRcvRflXSVO.setGftsSlPc(recvRefuseSVO.getTotalPrice());								// 기프티쇼상품가격
						ordGftsRcvRflXSVO.setGftsRcvrTelno(recvRefuseSVO.getReceiverCtn());							// 기프티쇼수신자전화번호
						ordGftsRcvRflXSVO.setGftsPrchrTelno(recvRefuseSVO.getSenderCtn());							// 기프티쇼구매자전화번호
						ordGftsRcvRflXSVO.setOrdId("");																// 주문ID
						ordGftsRcvRflXSVO.setEcpnPinNo(recvRefuseSVO.getPinNo());									// E쿠폰PIN번호
						ordGftsRcvRflXSVO.setTrstIdVal(pinDetailInfoRVO.getValue().getPinDetailInfo().getPinNo());	// 트랜잭션ID값 (구매자에게 재발행된 핀번호)
						ordGftsRcvRflXSVO.setInstprId(svo.getInstprId());
						ordGftsRcvRflXSVO.setMdfprId(svo.getMdfprId());
						giftiShowMapper.insertOrdGftsRcvRflX(ordGftsRcvRflXSVO);
					} catch (Exception e) {
						log.error("[기프티쇼수신거부내역 insertOrdGftsRcvRflX 호출 오류 ===== ] {}", e.getMessage());
					}


					// 성공시 처리결과
					recvRefuseRVO.setResultCode(apiRecvRefuseResponse.getResult().getCode());
					recvRefuseRVO.setResultMessage(apiRecvRefuseResponse.getResult().getReason());
					recvRefuseRVO.setTrId(recvRefuseSVO.getTrId());
					recvRefuseRVO.setPinNo(pinDetailInfoRVO.getValue().getPinDetailInfo().getPinNo());
				}else{
					// 실패시 처리결과
					recvRefuseRVO.setResultCode(apiRecvRefuseResponse.getResult().getCode());
					recvRefuseRVO.setResultMessage(apiRecvRefuseResponse.getResult().getReason());
				}

				resultList.add(recvRefuseRVO);
				
			}
		} catch (Exception e) {
			log.error("[기프티쇼 내부연동 구매내역 및 선불 받은 내역 리스트 조회 Gateway 호출 오류 ===== ] {}", e.getMessage());
		}

		return resultList;
	}



	/**
	 * 수신거절 API Gateway 호출
	 * @param svo
	 * @return GiftiShowApiResult
	 * @throws RestException
	 */
	public GiftiShowApiResponse apiRecvRefuse(RecvRefuseSVO svo) throws RestException {
		GiftiShowApiResponse giftiShowApiResponse = null;
		RestResponse<GiftiShowApiResponse> restResponse = null;

		GiftiShowLogSVO giftiShowLogSVO = new GiftiShowLogSVO();

		String gftsLogNo = giftiShowMapper.selectLogNo();

		giftiShowLogSVO.setGftsLogNo(gftsLogNo);							                    // 기프티쇼 로그 번호
		giftiShowLogSVO.setApiCdVal("recvRefuse");									            // API 코드값
		giftiShowLogSVO.setLinkClsfVal("MBS");            										// 연동유형값
		giftiShowLogSVO.setApiExeTpVal("FO_PRESENT");            								// API 실행구분값
		giftiShowLogSVO.setTrstIdVal(svo.getTrId());											// TR_ID
		giftiShowLogSVO.setEcpnPinNo(svo.getPinNo());											// PIN번호
		giftiShowLogSVO.setRcvMblTelno(svo.getReceiverCtn());									// 수신휴대전화번호
//		giftiShowLogSVO.setOrdId(pointUseCancelParam.getLoggingOrdId());			            // 주문ID
//		giftiShowLogSVO.setCstId("");		            										// 고객ID
//		giftiShowLogSVO.setReqsAmt("");			            									// 요청금액
		giftiShowLogSVO.setReqsTrnsMsgCnn(svo.toString());			            				// 요청전문내용
		giftiShowLogSVO.setInstprId(svo.getInstprId());				    						// 등록자ID
		giftiShowLogSVO.setMdfprId(svo.getMdfprId());				    						// 수정자ID

		try {
			giftiShowMapper.insertGiftiShowL(giftiShowLogSVO);
		} catch (Exception e) {
			log.error("[수신거절 API GiftishowGiftBoxServiceImpl apiRecvRefuse insertGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
		}

		try {
			// 수신거절 API Gateway 호출
			restResponse = (RestResponse<GiftiShowApiResponse>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowapi/recvRefuse", svo, RestResponse.class, restUtil.getHeader()).getBody();
			giftiShowApiResponse = objectMapper.convertValue(restResponse.getData(), GiftiShowApiResponse.class);
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				log.info("[수신거절 API Gateway ===== ] {}", restResponse.getResultMessage());
			}else{
				log.error("[수신거절 API Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}

			if(giftiShowApiResponse != null){
				giftiShowLogSVO.setAnsMsgCnn(giftiShowApiResponse.getResult().getReason());			// 응답메시지내용
				giftiShowLogSVO.setAnsCdVal(giftiShowApiResponse.getResult().getCode());			// 응답코드값
				giftiShowLogSVO.setAnsTrnsMsgCnn(giftiShowApiResponse.getResult().toString());		// 응답전문내용
			}else{
				giftiShowLogSVO.setAnsMsgCnn(restResponse.getResultMessage());		// 응답메시지내용
				giftiShowLogSVO.setAnsCdVal(restResponse.getResultCode());			// 응답코드값
			}

			try {
				giftiShowMapper.updateGiftiShowL(giftiShowLogSVO);
			} catch (Exception e) {
				log.error("[수신거절 API GiftishowGiftBoxServiceImpl apiRecvRefuse updateGiftiShowL 호출 오류 ===== ] {}", e.getMessage());
			}

		} catch (Exception e) {
			log.error("[수신거절 API Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		return giftiShowApiResponse;
	}



	/**
	 * 기프티쇼 환불잔액 조회
	 * @param svo
	 * @return Map<String, Object>
	 * @throws RestException
	 */
	@Override
	public Map<String, Object> getRefundBalance(GiftiShowRefundSVO svo) throws RestException{
		// return Map
		Map<String,Object> resultMap = new HashMap<>();

		Map<String,Object> map = new HashMap<>();
		map.put("CST_ID",svo.getCstId());
		map.put("TR_ID",svo.getTrId());
		resultMap = presentOrderMapper.getRefundBalance(map);

		return resultMap;
	}



	/**
	 * 핀 상세 정보 확인 API Gateway 호출
	 * @param svo
	 * @return GiftiShowApiResult
	 * @throws RestException
	 */
	public PinDetailInfoRVO apiPinDetailInfo(PinDetailInfoSVO svo) throws RestException {
		PinDetailInfoRVO pinDetailInfoRVO = null;
		RestResponse<PinDetailInfoRVO> restResponse = null;
		try {
			// 핀 상세 정보 확인 API Gateway 호출
			restResponse = (RestResponse<PinDetailInfoRVO>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowapi/pinDetailInfo", svo, RestResponse.class, restUtil.getHeader()).getBody();
			pinDetailInfoRVO = objectMapper.convertValue(restResponse.getData(), PinDetailInfoRVO.class);
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				log.info("[핀 상세 정보 확인 API Gateway ===== ] {}", restResponse.getResultMessage());
			}else{
				log.error("[핀 상세 정보 확인 API Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[핀 상세 정보 확인 API Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		return pinDetailInfoRVO;
	}



	/**
	 * (내부) SMS 발송 Gateway 호출
	 * @param svo
	 * @return GiftiShowApiResult
	 * @throws RestException
	 */
	public GiftiShowApiResponse apiSendsms(ApiSendsmsSVO svo) throws RestException {
		GiftiShowApiResponse giftiShowApiResponse = null;
		RestResponse<GiftiShowApiResponse> restResponse = null;
		try {
			// (내부) SMS 발송 Gateway 호출
			restResponse = (RestResponse<GiftiShowApiResponse>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowapi/sendsms", svo, RestResponse.class, restUtil.getHeader()).getBody();
			giftiShowApiResponse = objectMapper.convertValue(restResponse.getData(), GiftiShowApiResponse.class);
			if (HttpStatus.OK.toString().equals(restResponse.getResultCode())) {
				log.info("[(내부) SMS 발송 Gateway ===== ] {}", restResponse.getResultMessage());
			}else{
				log.error("[(내부) SMS 발송 Gateway 호출 오류 ===== ] {}", restResponse.getResultMessage());
			}
		} catch (Exception e) {
			log.error("[(내부) SMS 발송 Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		return giftiShowApiResponse;
	}



	/**
	 * 상품권 상태확인 API
	 * 상품권 취소 전 단계, 상품권 상태를 확인 한 후에 취소가 가능할 경우 취소API를 이용한다
	 * @param svo
	 * @return ApiCouponStatusResponse
	 * @throws RestException
	 */
	public ApiCouponStatusResponse apiCouponStatus(EcouponCancelSVO svo) throws RestException {
		ApiCouponStatusResponse apiCouponStatusResponse = null;
		RestResponse<ApiCouponStatusResponse> restCouponStatusResponse = new RestResponse<>();

		try {			
			// 신규 기쇼상품 여부
	        if (svo.getTrId() != null) {
	        	Map<String,String> param = new HashMap<String,String>();
	        	param.put("trId", svo.getTrId());
	        	int prdCnt = giftiShowMapper.selectGftsPrdCountByTrId(param);
	        	if (prdCnt == 0) {
	        		svo.setGftsMstPrdYn("N");
	        	}
	        	else {
	        		svo.setGftsMstPrdYn("Y");
	        	}
	        }
	        else {
	        	svo.setGftsMstPrdYn("N");
	        }

			restCouponStatusResponse = (RestResponse<ApiCouponStatusResponse>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowapi/apiCouponStatus", svo, RestResponse.class, restUtil.getHeader()).getBody();
			apiCouponStatusResponse = objectMapper.convertValue(restCouponStatusResponse.getData(), ApiCouponStatusResponse.class);

			if (HttpStatus.OK.toString().equals(restCouponStatusResponse.getResultCode())) {
				log.info("[상품권 상태확인 API Gateway ===== ] {}", restCouponStatusResponse.getResultMessage());
			}else{
				log.error("[상품권 상태확인 API Gateway 호출 오류 ===== ] {}", restCouponStatusResponse.getResultMessage());
			}

		} catch (Exception e) {
			log.error("[상품권 상태확인 API Gateway 호출 오류 ===== ] {}", e.getMessage());
		}
		return apiCouponStatusResponse;
	}
	
	
	
	/**
	 * 기프티쇼로그 시퀀스 생성
	 */
	public String selectSqOrdGftsRcvRflX(){
		String selectSqOrdGftsRcvRflX = "";
		try{
			selectSqOrdGftsRcvRflX = giftiShowMapper.selectSqOrdGftsRcvRflX();
		} catch (Exception e) {
			log.error("[기프티쇼수신거부내역 시퀀스 생성 selectSqOrdGftsRcvRflX 호출 오류 ===== ] {}", e.getMessage());
		}
		return selectSqOrdGftsRcvRflX;
	}

	/**
	 * 기프티쇼 기간만료 환불 가능 채널(매체)코드
	 */
	@Override
	public List<String> refundChanl() throws RestException{

		List<String> refundChanlList = Arrays.asList(giftishowChanlCd.split("\\|"));

		return refundChanlList;
	}


	/**
	 * 환불가능여부 체크
	 */
	public boolean isRefundable(GiftiShowRefundSVO svo) throws RestException{
		boolean result  = false;
		/**
		 * 1. 환불가능 여부 체크
		 * 2. 환불 가능 금액 체크
		 * 3. 환불제외 대상으로 등록된 브랜드 체크
		 * 4. 기간만료 환불 가능 채널(매체)코드 체크
		 */
		// 1. 환불가능 여부 체크 ( 상품정보리스트 API(0101) )
		GiftiShowMBSGoodsSVO giftiShowMBSGoodsSVO = new GiftiShowMBSGoodsSVO();
		giftiShowMBSGoodsSVO.setGoods_cd(svo.getGoodsCd());

		GiftiShowMBSGoodsRVO goodsRVO = this.goods(giftiShowMBSGoodsSVO);
		// - B2C 상품 → b2bGoodsYn = "N"
		// - 취소 가능 유무 → cancelPosblYn = "Y"
		// - 유효기간연장가능여부 → extdPosblYn ="Y"
		// - 환불 가능 여부 → refundPosblYn ="Y"
		if( !("N".equals(goodsRVO.getGoodsList().get(0).getB2bGoodsYn())
				&& "Y".equals(goodsRVO.getGoodsList().get(0).getCancelPosblYn())
				&& "Y".equals(goodsRVO.getGoodsList().get(0).getExtdPosblYn())
				&& "Y".equals(goodsRVO.getGoodsList().get(0).getRefundPosblYn()) )){
			log.error("환불가능여부 체크 isRefundable  B2C 상품 : {}", goodsRVO.getGoodsList().get(0).getB2bGoodsYn());
			log.error("환불가능여부 체크 isRefundable  취소 가능 유무 : {}", goodsRVO.getGoodsList().get(0).getCancelPosblYn());
			log.error("환불가능여부 체크 isRefundable  유효기간연장가능여부 : {}", goodsRVO.getGoodsList().get(0).getExtdPosblYn());
			log.error("환불가능여부 체크 isRefundable  환불 가능 여부 : {}", goodsRVO.getGoodsList().get(0).getRefundPosblYn());
			throw new RestException(HttpStatus.BAD_REQUEST, "기간만료 환불이 불가한 상품입니다.");
		}



		// 2. 환불 가능 금액 체크
		/**
		 * 1. 기간만료 환불: 결재내역에서 환불금액 계산
		 * 2. 잔액형 기간만료 환불: 현재 잔액 조회(0312)
		 */
		// 단일 쿠폰 상세 정보(0451) pinStatus (핀 상태코드)
		RestResponse<?> restResponse = new RestResponse<>();
		GiftiShowMBSCouponSVO couponSVO = new GiftiShowMBSCouponSVO();
		couponSVO.setTr_id(svo.getTrId());
		restResponse = (RestResponse<?>) restUtil.sendPOSTRestFul( gatewayUrl + "/giftishowmbs/coupon", couponSVO, RestResponse.class, restUtil.getHeader()).getBody();
		Map<String, Object> map = objectMapper.convertValue(restResponse.getData(), Map.class);
		List<Map<String, Object>> couponInfoList = (List<Map<String, Object>>) map.getOrDefault("couponInfoList", new ArrayList<>());

		String pinStatus = couponInfoList.get(0).getOrDefault("pinStatusCd", "").toString();

		// 기프티쇼 환불잔액 조회금액
		BigDecimal refundAmt = BigDecimal.ZERO;

		// 적립금액
		BigDecimal chargeAmount = BigDecimal.ZERO;

		if("08".equals(pinStatus)){				// 기간만료 환불 금액조회

			// 기프티쇼 환불잔액 조회금액
			Map<String, Object> refundBalanceMap = this.getRefundBalance(svo);
			if(refundBalanceMap != null){
				String refundStr = refundBalanceMap.get("REFUND_AMT").toString();
				BigDecimal refundToAdd = (refundStr == null || refundStr.isEmpty())
						? BigDecimal.ZERO
						: new BigDecimal(refundStr.replace(",", "")); // 쉼표 제거도 포함
				refundAmt = refundAmt.add(refundToAdd);
			}

		}else if("11".equals(pinStatus)){		// 잔액형 기간만료 환불 금액조회(잔액조회)
			// 현재 잔액 조회(0312)를 위한 요청 클래스 생성 (기프티쇼 API 요구 파라미터 포함한 필드 값 setting)
			GiftiShowBalanceVoucherCurrentBalanceSVO balanceSVO = new GiftiShowBalanceVoucherCurrentBalanceSVO(svo.getPinNo(), svo.getReceiverNo());
			// 잔액형 상품권 현재 잔액 조회
			RestResponse<?> balanceRestResponse = new RestResponse<>();
			GiftiShowBalanceVoucherCurrentBalanceRVO balanceRvo = new GiftiShowBalanceVoucherCurrentBalanceRVO();       // 현재 잔액 조회(0312) 결과

			balanceRestResponse = (RestResponse<?>) restUtil.sendPOSTRestFul(gatewayUrl + "/giftishowmbs/balancevoucher/currentbalance", balanceSVO, RestResponse.class, restUtil.getHeader()).getBody();
			balanceRvo = objectMapper.convertValue(balanceRestResponse.getData(), GiftiShowBalanceVoucherCurrentBalanceRVO.class);

			// 기프티쇼 환불잔액 조회금액
			String refundStr = balanceRvo.getBalance();
			BigDecimal refundToAdd = (refundStr == null || refundStr.isEmpty())
					? BigDecimal.ZERO
					: new BigDecimal(refundStr.replace(",", "")); // 쉼표 제거도 포함
			refundAmt = refundAmt.add(refundToAdd);
			// 환불금액은 잔액의 90%만 가능
			refundAmt = refundAmt.multiply(new BigDecimal("90")).divide(new BigDecimal("100"));

		}

		// 적립금액
		String chargeStr = svo.getChargeAmount();
		BigDecimal chargeToAdd = (chargeStr == null || chargeStr.isEmpty())
				? BigDecimal.ZERO
				: new BigDecimal(chargeStr.replace(",", "")); // 쉼표 제거도 포함
		chargeAmount = chargeAmount.add(chargeToAdd);


		// 통합이전 구매한 상품의 경우 결제내역이 없어 환불금액 조회 불가로 환불 불가
		if(refundAmt.compareTo(BigDecimal.ZERO) == 0){
			throw new RestException(HttpStatus.BAD_REQUEST, "기프티쇼 환불을 원하실 경우, 모바일 고객센터 또는 1:1 문의에서 신청해 주세요.");
		}

		if(chargeAmount.compareTo(refundAmt) != 0){
			log.error("환불가능여부 체크 isRefundable  chargeAmount : {} refundAmt : {}", chargeAmount, refundAmt);
			throw new RestException(HttpStatus.BAD_REQUEST, "환불가능 금액이 맞지 않습니다.");
		}



		// 3. 환불제외 대상으로 등록된 브랜드 체크
		boolean brandCdChk = false;
		// 기프티쇼 환불제외 대상 목록
		List<String> noRefundBrandCodeList = this.noRefundBrandCodeList();
		for (String noRefundBrandCode : noRefundBrandCodeList) {
			if(noRefundBrandCode.equals(goodsRVO.getGoodsList().get(0).getBrandCd())){
				brandCdChk = true;
				break;
			}
		}
		if(brandCdChk){
			throw new RestException(HttpStatus.BAD_REQUEST, "기간만료 환불이 불가한 상품입니다.");
		}



		// 4. 기간만료 환불 가능 채널(매체)코드 체크
		boolean refundChanlChk = false;
		List<String> refundChanlList = this.refundChanl();
		for (String refundChanl : refundChanlList) {
			if(refundChanl.equals(svo.getSendMassId())){
				refundChanlChk = true;
				break;
			}
		}
		if(!refundChanlChk){
			throw new RestException(HttpStatus.BAD_REQUEST, "기간만료 환불이 불가한 상품입니다.");
		}

		result = true;

		return result;
	}










	/**
	 * 24:00:00을 반환하는 > 000000으로 치환
	 * @param format
	 * @return
	 */
	public static String getDate(String format){
		SimpleDateFormat sdf  = new SimpleDateFormat(format, java.util.Locale.KOREA);

		String tmpFormat = sdf.format(new Date());
		if( "240000".equals(tmpFormat) ) {
			tmpFormat = "000000";
		}
		return tmpFormat;
	}

	// 시간 차이 계산
	public static long diffDate(String origTime, String compTime, String pattern){
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);

		try {
			Date origDate = sdf.parse(origTime);
			Date compDate = sdf.parse(compTime);
			return (origDate.getTime()/1000/3600/24)-(compDate.getTime()/1000/3600/24);
		} catch (ParseException e) {
			log.error("ERROR EXCEPTION :::: " +  e.getMessage());
			return -1;
		}
	}

	// 잔여일 기준 정렬 (사용여부 확인불가 핀은 후순위로. 최신순 정렬)
	class UseLeftDateTimeCompare implements Comparator<GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl> {
		public int compare(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c1, GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c2){
			// 잔여일 + 발행일 기준
			Long o1 = Long.parseLong(c1.getLeftDateDif() + c1.getCorrecDtm());
			Long o2 = Long.parseLong(c2.getLeftDateDif() + c2.getCorrecDtm());

			// 사용여부 확인 불가 핀 여부 확인
			boolean c1PinFlag = false;
			boolean c2PinFlag = false;

			boolean removeFlag = false;
			for( int k=0; k<mmsNotList.size(); k++ ) {
				if( mmsNotList.get(k).equals(CommonUtil.nvl(c1.getUseComCd(), "")) ) {
					removeFlag = true;
					break;
				}
			}

			if ( removeFlag ) {
				c1PinFlag = true;
			}

			boolean removeFlag2 = false;
			for( int k=0; k<mmsNotList.size(); k++ ) {
				if( mmsNotList.get(k).equals(CommonUtil.nvl(c2.getUseComCd(), "")) ) {
					removeFlag2 = true;
					break;
				}
			}

			if ( removeFlag2 ) {
				c2PinFlag = true;
			}

			// 둘 다 사용여부 확인 불가 핀의 경우
			if ( c1PinFlag && c2PinFlag ) {
				if(o1 < o2){
					return 1;
				} else if(o1 > o2){
					return -1;
				} else {
					return 0;
				}
			}
			// 둘 중 하나 사용여부 확인 불가 핀의 경우
			else if ( c1PinFlag || c2PinFlag ) {
				if(c1PinFlag){
					return 1;
				} else if(c2PinFlag){
					return -1;
				} else {
					return 0;
				}
			}
			// 둘 다 사용여부 확인 불가 핀이 아닌 경우
			else {
				if(o1 > o2){
					return 1;
				} else if(o1 < o2){
					return -1;
				} else {
					return 0;
				}
			}
		}
	}

    // 기프티쇼 바로사용 > 바코드 > 잔여일 순 정렬
    class UseLeftDateTimeCompareBarcode implements Comparator<GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl> {
        public int compare(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c1, GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c2){
            // 잔여일 + 발행일 기준
            int o1 = Integer.parseInt(c1.getLeftDateDif());
            int o2 = Integer.parseInt(c2.getLeftDateDif());

            if(o1 > o2){
                return 1;
            } else if(o1 < o2){
                return -1;
            } else {
                return 0;
            }
        }
    }

	//구매일 기준
	class UseSendDateTimeCompare implements Comparator<GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl> {
		public int compare(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c1, GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c2){
			long o2 = Long.parseLong(c1.getCorrecDtm());
			long o1 = Long.parseLong(c2.getCorrecDtm());

			if(o1 > o2){
				return 1;
			} else if(o1 < o2){
				return -1;
			} else {
				return 0;
			}
		}
	}

    // 기프티쇼 바로사용 > 바코드 > 최신순 정렬
    class UseSendDateTimeCompareBarcode implements Comparator<GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl> {
        public int compare(GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c1, GiftiShowMBSReceiverExchposblInfoRVO.RecvExchPosbl c2){
            long o2= 0L;
            long o1= 0L;

            try
            {
                if(c1 != null && c1.getRecvDtm() != null)
                    o2= Long.parseLong(c1.getRecvDtm().trim());
                if(c2 != null && c2.getRecvDtm() != null)
                    o1= Long.parseLong(c2.getRecvDtm().trim());

                if(o1 > o2){
                    return 1;
                } else if(o1 < o2){
                    return -1;
                } else {
                    return 0;
                }
            } catch (NullPointerException e) {
                return 0;
            } catch (Exception e) {
                return 0;
            }
        }
    }

	// TR_ID로 발신자명 가져오기
	public List<Map<String, Object>> getSenderNameByTrId(List<String> trIdList) {
		List<Map<String, Object>> senderNameArr = new ArrayList<>();

		if (trIdList != null && !trIdList.isEmpty()) {
			int chunkSize = 1000;
			int total = trIdList.size();

			for (int i = 0; i < total; i += chunkSize) {
				int end = Math.min(total, i + chunkSize);

				// 리스트 자르기
				List<String> chunkList = trIdList.subList(i, end);

				// 조회 후 결과 합치기
				List<Map<String, Object>> chunkResult = giftiShowMapper.selectSenderNameByTrId(chunkList);
				senderNameArr.addAll(chunkResult);
			}
		}

		return senderNameArr;
	}
    // 기프티쇼 연동 상품 아이디로 브랜드명 가져오기
    public List<Map<String, Object>> getBrandNameByGoodsCd(List<String> goodsCdList) {
        List<Map<String, Object>> brandNmList = new ArrayList<>();

        if (goodsCdList != null && !goodsCdList.isEmpty()) {
            int chunkSize = 1000;
            int total = goodsCdList.size();

            for (int i = 0; i < total; i += chunkSize) {
                int end = Math.min(total, i + chunkSize);

                // 리스트 자르기
                List<String> chunkList = goodsCdList.subList(i, end);

                // 조회 후 결과 합치기
                List<Map<String, Object>> chunkResult = giftiShowMapper.selectBrandNameByGoodsCd(chunkList);
                brandNmList.addAll(chunkResult);
            }
        }
        return brandNmList;
    }

//    public List<GiftiShowMBSReceiverExchposblAddInfoRVO> getAdditionalReceiverExchposblInfo(List<GiftiShowMBSReceiverExchposblAddInfoRVO> additionalInfoKey) {
//        List<GiftiShowMBSReceiverExchposblAddInfoRVO> additionalInfoList = new ArrayList<>();
//
//        if (additionalInfoKey != null && !additionalInfoKey.isEmpty()) {
//
//        }
//    }

}



