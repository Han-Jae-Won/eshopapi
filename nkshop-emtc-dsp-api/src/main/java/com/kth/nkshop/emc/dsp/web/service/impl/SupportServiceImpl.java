package com.kth.nkshop.emc.dsp.web.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.common.util.RestUtil;
import com.kth.nkshop.emc.dsp.web.service.SupportService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;

@Service("DspSupportServiceImpl")
public class SupportServiceImpl implements SupportService {
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
    private RestUtil restUtil;
	
	/** 고객주문 API URL */
    @Value("${api.custord.url}")
    private String custordApiUrl;
	
	@Override
	public List<PgSettleMonRVO> getPgSettleMonList() throws ViewException {
		// TODO Auto-generated method stub
		List<PgSettleMonRVO> list = new ArrayList<PgSettleMonRVO>();

        try {
            RestResponse<List<PgSettleMonRVO>> response = 
                    ((ResponseEntity<RestResponse<List<PgSettleMonRVO>>>) restUtil.sendPOSTRestFul(custordApiUrl + "/support/getPgSettleMonList", null, RestResponse.class, restUtil.getHeader())).getBody();
            
            if (HttpStatus.OK.toString().equals(response.getResultCode())) {
            	list = objectMapper.convertValue(response.getData(), new TypeReference<List<PgSettleMonRVO>>() {});
            }
            
        } catch(Exception e) {
            throw new ViewException(e.getMessage());
        }
        
        return list;
	}

}
