package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kth.nkshop.emc.common.util.CodeConstants;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummarySVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DspDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.ProductEtcDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.DisplayRecommendApiService;
import com.kth.nkshop.emtc.dsp.api.service.ProductService;

@Service
public class DisplayRecommendApiServiceImpl implements DisplayRecommendApiService {
	private static final Logger LOG = LoggerFactory.getLogger(DisplayRecommendApiServiceImpl.class);
	
	@Autowired
	private ProductService productService;
	@Autowired
	private ProductEtcDspDbMapper productEtcDspDbMapper;
	@Autowired
    private DspDspDbMapper dspMapper;
	
	/**
	 * 신규추천GNB.상품목록조회.
	 */
	@Override
	public List<Map<String, Object>> getRecommendGnbPrdIds(String ctgrCdId, String tmplNo, String dpCrnNo, int currentPage, int rowsPerPage) {
		//추천상품.샘플.
		LOG.info("#####ctgrCdId,tmplNo,dpCrnNo={},{},{}", ctgrCdId, tmplNo, dpCrnNo);
        Map<String, String> cornerExpoMap = dspMapper.selectDisplayCornerExpoMap(ctgrCdId, tmplNo);
		
        //추천타입정보.
        /*
         * EMC_DP_TMPL_CRN_EXPO_D.CRN_EXPO_INFO_CD : 101001
         * EMC_DP_TMPL_CRN_EXPO_D.CRN_EXPO_INFO_LWST_CD_VAL : 
         * 001:TV 인기항목:A01
		 * 002:TV 신상품:A02
		 * 003:모바일 인기상품:A03
		 * 004:후기 인기상품:A05
		 * 005:별점 인기상품:A15
         */
        String gnbRecommendTypeCd = "";
    	LOG.info("#####cornerExpoMap={}", cornerExpoMap );
    	String selectedKey = ctgrCdId + ":" + tmplNo + ":" + dpCrnNo;
        for(String key : cornerExpoMap.keySet()) {
        	LOG.info("#####key,selectedKey=[{}],[{}]", key,selectedKey );
        	if(key.startsWith(selectedKey) && key.indexOf(CodeConstants.CRN_EXPO_INFO_CD_101001) > -1) {//추천BO노출정보
        		String crnExpoInfoLwstCdVal = cornerExpoMap.get(key);
            	gnbRecommendTypeCd = crnExpoInfoLwstCdVal;
            	LOG.info("#####gnbRecommendTypeCd2={}", gnbRecommendTypeCd );
            	break;
        	}
        }
        
        //추천타입.코드체크.(코드정보.없으면.바로리턴)
        if(gnbRecommendTypeCd.equals("")) {
        	return new ArrayList<Map<String,Object>>();
        }
        
        
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("gnbRecommendTypeCd", gnbRecommendTypeCd);
		paramMap.put("rmdBatchTpCd", this.getRmdBatchTpCd(gnbRecommendTypeCd) );
		paramMap.put("limit", rowsPerPage);
		paramMap.put("offSet", ((currentPage - 1)*rowsPerPage) );
		
		List<Map<String, Object>> recommendRVO = productEtcDspDbMapper.selectRecommendGnbPrdIds(paramMap);
		LOG.info("#####recommendRVO.size={}", recommendRVO.size());
		
        return recommendRVO;
	}
	
	/**
	 * 추천데이터.타입코드.조회.
	 * @param gnbRecommendTypeCd
	 * @return
	 */
	private String getRmdBatchTpCd(String gnbRecommendTypeCd) {
		String rmdBatchTpCd = "";
		
		if(gnbRecommendTypeCd.equals("001")) {
			rmdBatchTpCd = "A01";
		}else if(gnbRecommendTypeCd.equals("002")) {
			rmdBatchTpCd = "A02";
		}else if(gnbRecommendTypeCd.equals("003")) {
			rmdBatchTpCd = "A03";
		}else if(gnbRecommendTypeCd.equals("004")) {
			rmdBatchTpCd = "A05";
		}else if(gnbRecommendTypeCd.equals("005")) {
			rmdBatchTpCd = "A15";
		}
		
		return rmdBatchTpCd;
	}
}
