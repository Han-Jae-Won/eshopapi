/**
 * [KShopping] version [1.0.0]
 * <p>
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 * <p>
 * This is a proprietary software of kth corp, and you may not use this file except in
 * compliance with license agreement with kth corp. Any redistribution or use of this
 * software, with or without modification shall be strictly prohibited without prior written
 * approval of kth corp, and the copyright notice above does not evidence any actual or
 * intended publication of such software.
 */
package com.kth.nkshop.emtc.cstord.api.service.impl;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.DealerDeliveryMapper;
import com.kth.nkshop.emtc.cstord.api.service.DealerDeliveryService;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliveryRVO;
import com.kth.nkshop.emtc.domain.ord.dealer.DealerSharRtarDeliverySVO;
import com.kth.nkshop.emtc.domain.ord.dealer.PayPostVO;
import com.skytshop.library.address.domain.AddressRefineVO;
import com.skytshop.library.address.response.AddressRefineResponse;
import com.skytshop.library.address.service.AddressRefineService;
import com.skytshop.library.address.service.impl.AddressRefineServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [class 설명] 
 *
 * @author yhmoon76
 * @since 2018.12.18
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2018.12.18    yhmoon76        최초작성
 *      </pre>
 */
@Service
public class DealerDeliveryServiceImpl implements DealerDeliveryService {
    /* Logger */
    private static final Logger LOG = LoggerFactory.getLogger(DealerDeliveryService.class);

    @Autowired
    private DealerDeliveryMapper dealerDeliveryMapper;

    @Override
    public List<DealerSharRtarDeliveryRVO> findDealerSharRtarDeliveryList(DealerSharRtarDeliverySVO dealerSharRtarDeliverySVO)  throws RestException{
        List<DealerSharRtarDeliveryRVO> dealerSharRtarDeliveryRVOS = dealerDeliveryMapper.selectDealerSharRtarDeliveryList(dealerSharRtarDeliverySVO);

        return getEntpuser(dealerSharRtarDeliveryRVOS);
    }

    @Override
    public List<DealerSharRtarDeliveryRVO> findDealerSharRtarDelivery()  throws RestException {
        List<DealerSharRtarDeliveryRVO> dealerSharRtarDeliveryRVOS = dealerDeliveryMapper.selectDealerSharRtarDelivery();
        return getEntpuser(dealerSharRtarDeliveryRVOS);
    }

    private List<DealerSharRtarDeliveryRVO> getEntpuser(List<DealerSharRtarDeliveryRVO> dealerSharRtarDeliveryRVOS) throws RestException{
        try {
            for(DealerSharRtarDeliveryRVO dealerSharRtarDeliveryRVO : dealerSharRtarDeliveryRVOS){
                Map<String, Object> addressMap = new HashMap<String, Object>();
                addressMap = addressRefine( String.valueOf(dealerSharRtarDeliveryRVO.getFullAddr()));

                // 11번가의 경우 반드시 건물관리번호가 있어야한다 현재 주소정제서버를 호출하는 모듈 tshop-address-1.2.0.jar 에서는 건물관리번호를 리턴하지않는다 (주소정제서버에서는 리턴하겠지만..)
                // troadpostaddr 테이블에 건물관리번호가 있어서 건물본번 건물부번 있으면 해당하는 건물관리번호 조회가능할듯
                // 주소정제서버에서 리턴한 건물본번(roadmn) 건물부번(roadsn) rdCode(ROAD_CODE 14자리, DONG_CODE 2자리 조합) 을 가지고
                // troadpostaddr 에서 건물관리번호(bdcode) 를 조회한다.
                // addressMap 이 null 이면 주소정제타도 도로명못가져오는거니깐 건물관리번호조회로직안태움
                if(null != addressMap && 0 < addressMap.size()) {
                    List<Map<String, Object>> roadsList = (List<Map<String, Object>>) addressMap.get("roads");
                    if(null != roadsList && 0 < roadsList.size()) {
                        Map<String, Object> paramMap = roadsList.get(0);
                        String rdCode = String.valueOf(paramMap.get("rdCode"));
                        String roadCode = rdCode.substring(0, 12);
                        String dongSeq = rdCode.substring(12, 14);
                        paramMap.put("roadCode", roadCode);
                        paramMap.put("dongSeq", dongSeq);

                        String bdcode = dealerDeliveryMapper.getBdcode(paramMap);
                        dealerSharRtarDeliveryRVO.setAddr(bdcode);
                        dealerSharRtarDeliveryRVO.setAddressMap(addressMap);
                    }
                }

            }
        } catch (Exception e) {
            LOG.error("Error : 출고지/회수지  조회 과정에서 오류가 발생되었습니다. - " + e.toString());
            throw new RestException("500","출고지/회수지 조회 과정에서 오류가 발생되었습니다. - " + e.toString());
        }
        return dealerSharRtarDeliveryRVOS;
    }


    public Map<String, Object> addressRefine(String searchAddress)  {
        AddressRefineResponse refiedAddress = searchAddress(searchAddress);

        Map<String, Object> result = null;
        if (null != refiedAddress) {
            result = new HashMap<String, Object>();
            // 1 : 지번으로 검색, 2: 도로명으로 검색
            result.put("stdAddr", refiedAddress.getStdAddr());

            List<Map<String, Object>> tmpMapList = new ArrayList<Map<String, Object>>();
            Map<String, Object> tmpMap = new HashMap<String, Object>();
            PayPostVO tmpPost = null;
            StringBuilder sb = null;

            // 지번주소 체크
            for (AddressRefineVO ar : refiedAddress.getJibuns()) {
                // 지번주소의 시퀀스는 앞에 'N'을 붙이면 된다.
                sb = new StringBuilder();
                if (!StringUtil.isEmptyOrWhitespace(ar.getCityName())) {
                    sb.append(ar.getCityName());
                }
                if (!StringUtil.isEmptyOrWhitespace(ar.getGuName())) {
                    sb.append(" ").append(ar.getGuName());
                }
                if (!StringUtil.isEmptyOrWhitespace(ar.getDongName())) {
                    sb.append(" ").append(ar.getDongName());
                }

                Map<String, Object> params = new HashMap<String, Object>();
                params.put("postNo", ar.getPostNo());
                params.put("postSeq", "N" + ar.getPostSeq());

                tmpPost = dealerDeliveryMapper.selectPostByJibun(params);

                if (null != tmpPost) {
                    tmpMap = new HashMap<String, Object>();
                    tmpMap.put("selectAddr", "3");
                    tmpMap.put("post", tmpPost.getPostNo());
                    tmpMap.put("postSeq", tmpPost.getPostSeq());
                    tmpMap.put("addr", sb.toString());
                    tmpMap.put("custAreaGb", tmpPost.getCustAreaGb());
                    tmpMap.put("detail", ar.getAddr());
                    tmpMapList.add(tmpMap);
                }
            }
            if (null != tmpMapList && 0 < tmpMapList.size()) {
                result.put("jibunCount", tmpMapList.size());
                result.put("jibuns", tmpMapList);
            } else {
                result.put("jibunCount", 0);
                result.put("jibuns", null);
            }

            // 도로명주소 체크
            tmpMapList = new ArrayList<Map<String, Object>>();

            for (AddressRefineVO ar : refiedAddress.getRoads()) {
                sb = new StringBuilder();
                if (!StringUtil.isEmptyOrWhitespace(ar.getCityName())) {
                    sb.append(ar.getCityName());
                }
                if (!StringUtil.isEmptyOrWhitespace(ar.getGuName())) {
                    sb.append(" ").append(ar.getGuName());
                }
                if (!StringUtil.isEmptyOrWhitespace(ar.getDongName())) {
                    sb.append(" ").append(ar.getDongName());
                }

//				logger.info("=========roadmn : "+ ar.getRoadmn());
//				logger.info("=========roadsn : "+ ar.getRoadsn());
//				logger.info("=========rdCode : "+ ar.getRdCode());


                Map<String, Object> params = new HashMap<String, Object>();
                params.put("postNo", ar.getPostNo());
                params.put("rdCode", ar.getRdCode());
                tmpPost = dealerDeliveryMapper.selectPostByRoad(params);

                if (null != tmpPost) {
                    tmpMap = new HashMap<String, Object>();
                    tmpMap.put("selectAddr", "2");
                    tmpMap.put("post", tmpPost.getPostNo());
                    tmpMap.put("postSeq", tmpPost.getPostSeq());
                    tmpMap.put("addr", sb.toString());
                    tmpMap.put("custAreaGb", tmpPost.getCustAreaGb());
                    tmpMap.put("detail", ar.getAddr());
                    tmpMap.put("roadmn", ar.getRoadmn());
                    tmpMap.put("roadsn", ar.getRoadsn());
                    tmpMap.put("cityName", ar.getCityName());
                    tmpMap.put("guName", ar.getGuName());
                    tmpMap.put("dongName", ar.getDongName());
                    tmpMap.put("addr", ar.getAddr());
                    tmpMap.put("rdCode", ar.getRdCode());
                    tmpMapList.add(tmpMap);
                }
            }
            if (null != tmpMapList && 0 < tmpMapList.size()) {
                result.put("roadCount", tmpMapList.size());
                result.put("roads", tmpMapList);
            } else {
                result.put("roadCount", 0);
                result.put("roads", null);
            }
        }

        return result;
    }



    /**
     * 도로명 주소 정제 연동
     *
     * @param searchAddress
     *            : 사용자가 선택 한 주소와 입력한 주소를 모두 합해서 전달<br/>
     *            : ex) 충남 당진군 합덕읍 지새울길 64번지
     * @return : 정제 성공일 경우만 결과값 반환, 그외 null
     */
    public static AddressRefineResponse searchAddress(String searchAddress) {
        boolean isSuccess = false;
        AddressRefineService addressService = new AddressRefineServiceImpl();
        AddressRefineResponse res = addressService.getAddress(searchAddress);

        if (null != res) {
            int resCode = res.getResultCode();
            if ((10 < resCode && 17 > resCode)
                    || (20 < resCode && 24 > resCode)
                    || (50 < resCode && 57 > resCode)
                    || (60 < resCode && 64 > resCode)) {
                isSuccess = true;
            }
        }
        if (isSuccess) {
            return res;
        }

        return null;
    }
}
