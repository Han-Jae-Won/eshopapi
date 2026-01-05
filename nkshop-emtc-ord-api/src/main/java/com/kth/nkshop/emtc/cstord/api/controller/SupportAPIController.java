package com.kth.nkshop.emtc.cstord.api.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.kth.nkshop.emc.common.controller.DefaultAPIController;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.cstord.api.service.SupportService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.dsp.support.PgSettleMonRVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 모니터링 조회 controller
 *
 * @author heomh
 * @since 2020. 6. 19.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        		수정자        			수정내용
 * -------------    ---------		------------
 * 2020. 6. 19.    	heomh			 최초작성
 *      </pre>
 */

@RestController
@RequestMapping(value = "/api/support")
@Api(value = "/api/support", description = "모니터링")
public class SupportAPIController extends DefaultAPIController {
	private static final Logger LOG = LoggerFactory.getLogger(SupportAPIController.class);
	
	@Autowired
    private SupportService supportService;
	
	@ApiOperation(value = "pg사별 결제 건수 조회", notes = "pg사별 결제 건수를 조회합니다.", response = PgSettleMonRVO[].class)
    @RequestMapping(value = "/getPgSettleMonList", method = RequestMethod.POST,produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiResponses(
            {@ApiResponse(code = 200, message = "pg사별 결제 건수 목록", response = PgSettleMonRVO[].class)}
            )
    @ResponseBody
    private RestResponse<List<PgSettleMonRVO>> getPgSettleMonList() throws RestException{
    	StopWatch watch = new StopWatch();
    	
    	watch.start();
    	RestResponse<List<PgSettleMonRVO>> restResponse = new RestResponse<List<PgSettleMonRVO>>();
    	
    	List<PgSettleMonRVO> list = supportService.getPgSettleMonList();
    	LOG.info("List<PgSettleMonRVO> : "+list);
    	watch.stop();
    	
        restResponse.setResultCode(HttpStatus.OK.toString());
        restResponse.setResultMessage("정상적으로 처리되었습니다.");
        restResponse.setData(list);
        
        return restResponse;
    }
}
