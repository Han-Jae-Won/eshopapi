package com.kth.nkshop.emc.cstord.web.controller.emc;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.service.GiftishowBalanceVoucherService;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowBalanceVoucherSVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * [class 설명]
 *
 * @author minseo.lee
 * @since 2025.07.01
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.07.01    	minseo.lee    최초작성
 *      </pre>
 */

@RestController("GiftishowPointsBalEMCController")
@RequestMapping(value = "/web/emc/balancevoucher")
@Api(value = "/web/emc/balancevoucher", description = "기프티쇼 잔액형 상품권")
public class GiftishowBalanceVoucherEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(GiftishowBalanceVoucherEMCController.class);

    @Autowired
    GiftishowBalanceVoucherService giftishowBalanceVoucherService;

    /**
     * 기프티쇼 잔액관리형 상품
     * 1. 핀 상세조회
     * 2. 핀 이력 리스트 조회 (0311)
     * 3. 현재 잔액 확인 (0312)
     * @param svo GiftiShowBalanceVoucherSVO
     * @return 이력 리스트 + 현재 잔액
     * @throws RestException
     */
    @ApiOperation(value = "기프티쇼 잔액형 상품권 내역 조회", notes = "핀 상세조회 후 기프티쇼 잔액형 상품권의 사용 이력과 현재 잔액을 조회합니다.", response =  GiftiShowBalanceVoucherRVO.class)
    @RequestMapping(value = "/history", method = RequestMethod.POST)
    @ApiResponses({
            @ApiResponse(code = 200, message = "기프티쇼 잔액형 상품권 내역 및 잔액 조회", response =  GiftiShowBalanceVoucherRVO.class)
    })
    public RestResponse<GiftiShowBalanceVoucherRVO> getCurrentBalanceAndHistory(@RequestBody GiftiShowBalanceVoucherSVO svo) throws RestException {
        RestResponse<GiftiShowBalanceVoucherRVO> restResponse = new RestResponse<>();

        // 쿠폰번호와 전화번호 필수
        // KSHOPSR-19077 화면에서 마스킹이 안되는 전화번호가 올라옴 , 해당값은 세션에 있는 정보로 체크하고 있어서 서버로직으로 변경 
        String phoneNo = SessionUtil.getCrtftelno();
        //if (Objects.isNull(svo.getPhone_no()) || Objects.isNull(svo.getPin_no())) {
        if (StringUtil.isEmpty(phoneNo) || Objects.isNull(svo.getPin_no())) {
            throw new RestException(HttpStatus.BAD_REQUEST, "기프티쇼 쿠폰 번호를 정확히 입력하세요");
        }
        
        svo.setPhone_no(SessionUtil.getCrtftelno());

        LOG.info("쿠폰번호 요청 값 : {}", svo.getPin_no());
        LOG.info("요청 사용자 전화번호 : {}",  svo.getPhone_no());
        
        restResponse = giftishowBalanceVoucherService.getCurrentBalanceAndHistory(svo);

        return restResponse;
    }
}
