package com.kth.nkshop.emtc.dsp.api.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.batch.JobVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionResponse;
import com.kth.nkshop.emtc.dsp.api.service.EMCBatchService;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@RestController
@RequestMapping("/api/reservationBatch")
public class EMCBatchController extends DefaultAPIController {

	private static final Logger LOG = LoggerFactory.getLogger(EMCBatchController.class);
	
	@Autowired
    private MessageSource messageSource;
	
	@Autowired
	private EMCBatchService eMCBatchService;
	
	@ApiOperation(value = "EMC배치 JOB 삭제", notes = "EMC배치 JOB을 삭제합니다.", response =Integer.class)
    @RequestMapping(value = "/deleteBatchData", method = RequestMethod.GET)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Integer.class)
    })
	public RestResponse<Integer> deleteBatchData(@RequestParam(value="batchId",   required=false) String batchId) throws RestException {
		RestResponse<Integer> restResponse = new RestResponse<Integer>();
        int tbResult = eMCBatchService.deleteBatchData(batchId);

        restResponse.setData(tbResult);
        restResponse.setResult(HttpStatus.OK, messageSource);
        
        return restResponse;
    }
	
	@ApiOperation(value = "EMC배치 JOB 등록", notes = "EMC배치 JOB을 등록합니다.", response =Integer.class)
    @RequestMapping(value = "/insertBatchData", method = RequestMethod.GET)
    @ApiResponses({
        @ApiResponse(code = 200, message = "결과목록", response = Integer.class)
    })
	public RestResponse<Integer> insertBatchData(
			@RequestParam(value="batchRelmNm",   required=false) String batchRelmNm
			, @RequestParam(value="schdulNm",   required=false) String schdulNm
			, @RequestParam(value="batchNm",   required=false) String batchNm
			, @RequestParam(value="javaClassNm",   required=false) String javaClassNm
			, @RequestParam(value="batchTrigrClsfNm",   required=false) String batchTrigrClsfNm
			, @RequestParam(value="reptitInrlVal",   required=false) String reptitInrlVal
			, @RequestParam(value="cronVal",   required=false) String cronVal
			, @RequestParam(value="useYn",   required=false) String useYn
			, @RequestParam(value="batchCmmt",   required=false) String batchCmmt
			) throws RestException {
		RestResponse<Integer> restResponse = new RestResponse<Integer>();
		
		JobVO jobVO = new JobVO();
		jobVO.setBatchRelmNm(batchRelmNm);
		jobVO.setSchdulNm(schdulNm);
		jobVO.setBatchNm(batchNm);
		jobVO.setJavaClassNm(javaClassNm);
		jobVO.setBatchTrigrClsfNm(batchTrigrClsfNm);
		jobVO.setReptitInrlVal(reptitInrlVal);
		jobVO.setCronVal(cronVal);
		jobVO.setUseYn(useYn);
		jobVO.setBatchCmmt(batchCmmt);
		jobVO.setInstprId("EMC_BASIC_BATCH");
		jobVO.setMdfprId("EMC_BASIC_BATCH");
		
        restResponse.setData(eMCBatchService.insertBatchData(jobVO));
        restResponse.setResult(HttpStatus.OK, messageSource);
        
        return restResponse;
    }
}
