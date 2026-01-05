package com.kth.nkshop.emc.cstord.web.controller.emc;

import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_004;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_005;
import static com.kth.nkshop.emc.common.util.CodeConstants.EXPO_MDA_TP_CD_006;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_Y;
import static com.kth.nkshop.emc.common.util.CodeConstants.YN_N;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import static com.kth.nkshop.emc.common.util.CodeConstants.HEADER_CURRENT_CHANNEL;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.xml.ws.Response;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.util.*;
import com.kth.nkshop.emc.cstord.web.service.GiftiShowGiftBoxService;
import com.kth.nkshop.emtc.cstord.api.model.GradeExpoMmrClsfCdEnum;
import com.kth.nkshop.emtc.domain.common.EMCMemberRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerOrdRcntRcrdRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.gdas.GoodsAssessmentListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.PromotionPasswordCmpnRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.ProvideCouponSVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanRVO;
import com.kth.nkshop.emtc.domain.dsp.rvwspecialplan.RvwSpecialplanSVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowMBSReceiverExchposblInfoSVO;
import com.kth.nkshop.emtc.domain.giftishow.MyCouponVO;
import io.swagger.annotations.Api;
import io.swagger.models.Model;
import org.apache.commons.collections.CollectionUtils;
import org.json.simple.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kth.nkshop.emc.common.encrypt.OasisAlphaEncrypt;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.exception.ViewException;
import com.kth.nkshop.emc.cstord.web.mask.MaskResponse;
import com.kth.nkshop.emc.common.tvapp.util.DateUtil;
import com.kth.nkshop.emc.common.web.CustomModelAndView;
import com.kth.nkshop.emc.common.web.StaticUrlManager;
import com.kth.nkshop.emc.cstord.web.controller.CustOrdDefaultEMCController;
import com.kth.nkshop.emc.cstord.web.dto.SrClsDto;
import com.kth.nkshop.emc.cstord.web.service.AddressService;
import com.kth.nkshop.emc.cstord.web.service.CustomerCenterService;
import com.kth.nkshop.emc.cstord.web.service.CustomerService;
import com.kth.nkshop.emc.cstord.web.service.DisplayService;
import com.kth.nkshop.emc.cstord.web.service.FileStorageService;
import com.kth.nkshop.emc.cstord.web.service.MypageClaimService;
import com.kth.nkshop.emc.cstord.web.service.MypageOrderService;
import com.kth.nkshop.emc.cstord.web.service.MypageService;
import com.kth.nkshop.emc.cstord.web.service.OasisAlphaService;
import com.kth.nkshop.emc.cstord.web.service.SnsAuthService;
import com.kth.nkshop.emtc.domain.appCard.AppCardCustomerRVO;
import com.kth.nkshop.emtc.domain.common.FileStorageEntity;
import com.kth.nkshop.emtc.domain.common.PagingVO;
import com.kth.nkshop.emtc.domain.common.RestResponse;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressSVO;
import com.kth.nkshop.emtc.domain.cst.address.SearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkRVO;
import com.kth.nkshop.emtc.domain.cst.auth.CustomerSnsLinkSVO;
import com.kth.nkshop.emtc.domain.cst.auth.SnsSecPwdRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerFindCstIdSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerKtGrp3rdInfAgRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerLoginNoSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerNickNameSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerPasswordSVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.AssessmentProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.ChangeDeliverySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductRemoveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.WishProductSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.alphaPoint.AlphaPointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.changeDelivery.ChangeDeliveryInfoRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.claim.MypageClaimTotalCountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.coupon.CouponListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.eCoupon.ECouponStatusListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerRMRKRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderDetailSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.order.MypageOrderStatusSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.safePost.SafePostListSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointInfoSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.savePoint.SavePointSummarySVO;
import com.kth.nkshop.emtc.domain.cst.mypage.voucher.VoucherUseListSVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventRVO;
import com.kth.nkshop.emtc.domain.dsp.board.EntryEventSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryDeleteSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryProductSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationDetailSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastNotification.BroadcastNotificationSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaRVO;
import com.kth.nkshop.emtc.domain.dsp.display.OasisAlphaSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleSVO;
import com.kth.nkshop.emtc.domain.dsp.broadcastschedule.TvshoppingScheduleWithProductRVO;
import com.kth.nkshop.emtc.domain.dsp.product.BestProductSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentImageDetailSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentListSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentModifySVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentRemoveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSVO;
import com.kth.nkshop.emtc.domain.dsp.product.GoodsAssessmentSaveSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemMasterRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductEvaluationItemSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquiryRVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductInquirySVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductSummaryRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.CouponRVO;
import com.kth.nkshop.emtc.domain.dsp.promotion.EventValidationSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentListWIthoutTemplateSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerContentRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerSVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayCornerTargetRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateRVO;
import com.kth.nkshop.emtc.domain.dsp.template.DisplayTemplateSVO;
import com.kth.nkshop.emtc.domain.ord.order.PgBankCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import net.sf.ehcache.search.expression.And;

/**
 * [class 설명]
 *
 * @author theonesangdy
 * @since 2019.03.08
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019.03.08    theonesangdy        최초작성
 * 2020.03.23       mkkim           기존 - 무조건 세션 cstId로 변경 하여 셋팅 -> 비회원일때 null로 셋팅됨
 *                                  변경 - 세션이 있을때(회원) 일때만 세션에서 셋팅 하게 변경
 *      </pre>
 */
@RestController("CstMypageEMCController")
@RequestMapping(value = "/web/emc/mypage")
@Api(value = "/web/emc/mypage", description = "마이페이지 EMC")
public class MypageEMCController extends CustOrdDefaultEMCController {

    private static final Logger LOG = LoggerFactory.getLogger(MypageEMCController.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    /* Static url manager */
    @Autowired
    StaticUrlManager staticUrlManager;

    @Autowired
    private MypageService mypageService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private MypageOrderService mypageOrderService;

    @Autowired
    private MypageClaimService mypageClaimService;

    @Autowired
    private FileStorageService fileService;

    @Autowired
    private SnsAuthService snsAuthService;

    @Autowired
    private DisplayService displayService;

    @Autowired
    private OasisAlphaService oasisAlphaService;

    @Autowired
    private CustomerCenterService custCenterService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private Aes256Cipher aes256Cipher;

    @Autowired
    private GiftiShowGiftBoxService giftiShowGiftBoxService;

    @Value("${static.root.path[0]}")
    private String uploadImageHost;

    @Value("${img.root.path[0]}")
    private String imageHost;

    @Value("${file.upload-dir}")
    private String uploadImagePath;

    @Value("${web.mobile.domain}")
    private String webDomain;

    @Value("${code.spdpId}")
    private String spdpId;

    @Value("${mypage.card.banner.dp.crn.no}")
    private String cardBannerDpCrnNo;

    final String mainCtgrCdId = "549";

    @ApiOperation(value = "마이페이지 메인", notes = "마이페이지 메인 화면을 로드합니다.")
    @RequestMapping(value = "/auth/main")
    @ApiResponses({@ApiResponse(code = 200, message = "마이페이지 메인")})
    public RestResponse<?> main(HttpServletRequest request) throws ViewException, RestException {

    	LOG.info("####################################################################################");
    	LOG.info("####################################################################################");
    	LOG.info(">>>>> /auth/main >> main >>> SessionUtil.getCstId() : " + SessionUtil.getCstId());
    	LOG.info("####################################################################################");
    	LOG.info("####################################################################################");

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mav.setViewName("mc/mypage/main");

        Date now = new Date();
        Calendar mon = Calendar.getInstance();
        mon.add(Calendar.MONTH , -3);



        MypageOrderStatusSVO orderStatusSvo = new MypageOrderStatusSVO();
        orderStatusSvo.setCstId(SessionUtil.getCstId());
        orderStatusSvo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        orderStatusSvo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        MypageOrderStatusRVO orderStatus = mypageOrderService.getOrderStatusCount(orderStatusSvo);

        MypageClaimTotalCountSVO mypageClaimTotalCountSVO = new MypageClaimTotalCountSVO();
        mypageClaimTotalCountSVO.setCstId(SessionUtil.getCstId());
        mypageClaimTotalCountSVO.setSchSttDt(new java.text.SimpleDateFormat("yyyy-MM-dd").format(mon.getTime()));
        mypageClaimTotalCountSVO.setSchEndDt(DateUtil.getFormattedDate(now, "yyyy-MM-dd"));
        MypageClaimTotalCountRVO claimStatus = mypageClaimService.getClaimTotalStatusCount(mypageClaimTotalCountSVO);

        /* 사용가능 기프티쇼 */

        RestResponse<List<MyCouponVO>> giftiShowList = new RestResponse<>();

        /* 고객 등급 */
        CustomerSVO FrcCustSvo = new CustomerSVO();
        FrcCustSvo.setCstId(SessionUtil.getCstId());
        EMCMemberRVO memberRVO = new EMCMemberRVO();
        CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
        if(FrcCustRvo != null) {
            memberRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
            memberRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
            memberRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt(): BigDecimal.ZERO);
            memberRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
            memberRVO.setAchvCustLevelTpNm(FrcCustRvo.getAchvCustLevelTpNm());
        }
        mav.addObject("memberRVO", memberRVO);


        GiftiShowMBSReceiverExchposblInfoSVO giftiShowSvo = new GiftiShowMBSReceiverExchposblInfoSVO();

        if(SessionUtil.getCrtftelno() != null && !"".equals(SessionUtil.getCrtftelno())) {
            giftiShowSvo.setReceiver_tel_no(SessionUtil.getCrtftelno());
            giftiShowList = giftiShowGiftBoxService.getReceiverExchposblInfo(giftiShowSvo);
        }

        mav.addObject("giftiShowList", giftiShowList);
        mav.addObject("orderStatus", orderStatus);
        mav.addObject("claimStatus", claimStatus);

        // EMC회원이 아닌 TV회원 여부 판단
        String tvCertLoginYn = "N";
        if ("Y".equals(SessionUtil.getTvCertYn())) {
        	tvCertLoginYn = "Y";
    	}
        mav.addObject("tvCertLoginYn", tvCertLoginYn);

        mav.addObject("imageHost", imageHost);

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }

    @RequestMapping(value = "/ecouponOrderDetail")
    public ModelAndView ecouponOrderDetail(HttpServletRequest request) throws RestException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/ecouponOrderDetail");

        return mav;
    }

    @RequestMapping(value = "/getECouponStsList")
    public ModelAndView getECouponStsList(@RequestBody ECouponStatusListSVO eCouponStatusListSVO) throws RestException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/ecouponStsList");
        mav.addObject("ecouponStsList", mypageService.getECouponStsList(eCouponStatusListSVO));

        return mav;
    }

    /**
     * 찜한 상품 리스트 조회
     * @param WishProductRemoveSVO
     * @param bindingResult
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "찜한 상품 리스트 조회", notes = "찜한 상품 리스트를 조회합니다.", response = WishProductRVO.class)
    @RequestMapping(value = "/auth/wishProductList")
    @ApiResponses({@ApiResponse(code = 200, message = "찜한 상품 리스트")})
    public RestResponse<PagingVO<WishProductRVO>> wishProductList(HttpServletRequest request) throws RestException,ViewException {
        //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        ModelAndView mav = new ModelAndView();
        checkLogin();
        //mav.setViewName("mc/mypage/wishProductList");
        String cstNm = SessionUtil.getCstNm();

        WishProductSVO svo = new WishProductSVO();
        svo.setCstId(SessionUtil.getCstId());
        svo.setMdaTpCd("005");
        svo.setCurrentPage(1);
        svo.setRowsPerPage(10);
        svo.setRowsPerList(10);

        /* KSHOPSR-11270 마이쇼핑 찜목록 팩상품 이미지 미노출 오류 수정 */
        svo.setClientMediaType("MC");
        if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
            svo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
        } else {
            svo.setExpoMmrClsfCd("001");
        }
        PagingVO<WishProductRVO> allWishProductList = new PagingVO<WishProductRVO>();
        allWishProductList = mypageService.wishProductList(svo);

        //svo.setSchType("01");   //판매코드 '01' 판매중인 리스트
        //PagingVO<WishProductRVO> wishProductList = mypageService.wishProductList(svo);

        //svo.setSchType("02");   //판매코드 '02' 판매종료 리스트
        //PagingVO<WishProductRVO> endWishProductList = mypageService.wishProductList(svo);

        //mav.addObject("cstNm", cstNm);
        //mav.addObject("allWishProductList", allWishProductList);
        //mav.addObject("wishProductList", wishProductList);
        //mav.addObject("endWishProductList", endWishProductList);
        //mav.addObject("deviceDetail", DeviceUtil.getDevice(request));
        return new RestResponse<PagingVO<WishProductRVO>>(allWishProductList, HttpStatus.OK, messageSource);
    }

    /**
     * 찜상품 더보기 목록 조회
     * @param AssessmentProductSVO
     * @param bindingResult
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "찜상품 더보기 목록 조회", notes = "찜상품 더보기 목록을 조회합니다.", response = WishProductRVO.class)
    @RequestMapping(value = "/wishProductMoreList")
    @ApiResponses({@ApiResponse(code = 200, message = "찜상품 더보기 목록")})
    @ResponseBody
    public RestResponse<PagingVO<WishProductRVO>> getwishProductMoreList(@RequestBody WishProductSVO svo, HttpServletRequest request) throws RestException,ViewException {
        //CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        //mav.setViewName("mc/mypage/viewMore/wishPrdList");

        ModelAndView mav = new ModelAndView();
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        svo.setMdaTpCd("005");
        svo.setRowsPerPage(10);
        svo.setRowsPerList(10);
        PagingVO<WishProductRVO> wishPrdList = new PagingVO<WishProductRVO>();
        wishPrdList = mypageService.wishProductList(svo);
        mav.addObject("wishPrdList", wishPrdList);
        mav.addObject("deviceDetail", DeviceUtil.getDevice(request));
        return new RestResponse<PagingVO<WishProductRVO>>(wishPrdList, HttpStatus.OK, messageSource);
    }

    /**
     * 찜한 상품 삭제
     * @param WishProductRemoveSVO
     * @param bindingResult
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "찜한 상품 삭제", notes = "찜한 상품을 삭제합니다.")
    @RequestMapping(value = "/delWishProduct")
    @ApiResponses({@ApiResponse(code = 200, message = "찜한 상품 삭제 결과")})
    @ResponseBody
    public RestResponse<?> delWishProduct(@RequestBody WishProductRemoveSVO svo) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        return mypageService.delWishProduct(svo);
    }

    /*개인정보 수정 전 비밀번호 확인 페이지*/
    @RequestMapping(value = "/auth/chkPassword")
    public ModelAndView chkPassword(HttpServletRequest request,
            @RequestParam(value="redirectUrl", required=false, defaultValue="") String redirectUrl) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        mav.setViewName("mc/mypage/chkPassword");
        mav.addObject("redirectUrl", UrlValidator.validateRedirectUrl(redirectUrl));
        return mav;
    }

    @RequestMapping(value = "/auth/modifyCustInfo")
    @MaskResponse
    public ModelAndView modifyCustInfo(HttpServletRequest request,
                                       @RequestParam(value="chngPrvcyFlag",  required=false, defaultValue="N") String chngPrvcyFlag,
                                       @RequestParam(value="redirectUrl",  required=false, defaultValue="") String redirectUrl,
                                       CustomerPasswordSVO svo, CustomerLoginNoSVO customerLoginNoSVO) throws ViewException, IOException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        String              webId   = SessionUtil.getCstWebId();
        String              changeNameFlag   = request.getParameter("changeNameFlag");
        JSONArray           jsonArray = new JSONArray();
        CustomerRVO         rvo;
        List<CustomerRMRKRVO> listRVO;
        String				ncknmNm = "";

        CustomerDeliveryAddressSVO  		addrSVO     = new CustomerDeliveryAddressSVO();
        CustomerDeliveryAddressDetailRVO 	addrRVO    	= new CustomerDeliveryAddressDetailRVO();
        CustomerSnsLinkSVO                  snsLinkSVO  = new CustomerSnsLinkSVO();
        SnsSecPwdRVO                        snsAuthRVO  = snsAuthService.getSnsSecPwdInfo(SessionUtil.getCstId());
        boolean                             bSnsLogin   = ("Y".equals(SessionUtil.getSnsLoginYn())) ? true : false;

        boolean noTelno = false;

        // KT 그룹 제3자 정보 동의 상세
        CustomerKtGrp3rdInfAgRVO ktG3rdRvo = null;

        // KSHOPSR-8739 비밀번호 변경 프로모션
        PromotionPasswordCmpnRVO pwdCmpnRVO = null;
        try {
            pwdCmpnRVO = customerService.getPromotionPasswordCmpnInfo();
            mav.addObject("pwdCmpnRVO", pwdCmpnRVO);
        } catch (Exception e) {
            LOG.error(e.getMessage(), e);
        }

        //String reqUrl = request.getRequestURL().toString();

        if(redirectUrl.contains("noTelMsg")) {
            noTelno = true;
        }

        // checkPassword로 넘어가지 말아야함
        /*if(chngPrvcyFlag.equalsIgnoreCase("Y")) {
            SessionUtil.setModifyCustYn("Y");
            SessionUtil.setSnsLoginAuthYn("Y");
        }*/

        // 로그인번호 인증페이지 이동
        if ("Y".equals(SessionUtil.getLoginNoYn()) && !"Y".equals(StringUtil.null2void(customerLoginNoSVO.getAttribute2())) ) {

            mav.setViewName("mc/mypage/loginNoAuth");

            /* password 가 없거나 일치하지 않는 경우 비밀번호 확인 페이지로 이동
             * 보인인증 서비스로 이름이 변경된 경우 바로 들어온다.*/

        } else if ((!bSnsLogin && !"Y".equals(SessionUtil.getModifyCustYn())
                || bSnsLogin && !"Y".equals(SessionUtil.getSnsLoginAuthYn()))
                && !"Y".equals(StringUtil.null2void(customerLoginNoSVO.getAttribute2())) && chngPrvcyFlag.equalsIgnoreCase("N")
        ) {

            mav.addObject("redirectUrl", "/custord/mc/mypage/auth/modifyCustInfo");
            if (!StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
                snsAuthRVO.setSnsTpCd(SessionUtil.getSnsTpcd());
            }
            mav.addObject("snsAuthRVO", snsAuthRVO);

            /*if(!StringUtils.isEmpty(svo.getWebMmrId())) {
            	mav.addObject("loginWebIdStr", svo.getWebMmrId());
            }*/

            if(noTelno) {
                mav.addObject("alertYn", "1");
                mav.addObject("noTelno", "휴대폰 번호가 유효하지 않습니다.\n마이페이지 > 회원정보 수정에서 휴대폰 번호를 등록해주세요.");
            } else {
                mav.addObject("alertYn", "0");
            }

            LOG.info("###$$$$$ modifyCustInfo IOS 세션 재생 후 snsTpcd  ({}) snsAuthRVO.SnsTpCd ({}) SnsLoginYn ({})", SessionUtil.getSnsTpcd(), snsAuthRVO.getSnsTpCd(), SessionUtil.getSnsLoginYn());

            mav.setViewName("mc/mypage/chkPassword");

            // 확인용으로 삭제
            SessionUtil.removeModifyCustYn();

            if (StringUtils.isEmpty(SessionUtil.getSnsTpcd())) {
                SessionUtil.setSnsTpcd(snsAuthRVO.getSnsTpCd());
            }

        } else {

            try {
                if ("Y".equals(SessionUtil.getLoginNoYn()) && "Y".equals(StringUtil.null2void(customerLoginNoSVO.getAttribute2())) ) {
                    CustomerSnsLinkRVO slrVO = new CustomerSnsLinkRVO();
                    slrVO.setCstId(SessionUtil.getCstId());
                    slrVO.setLoginNoYn("Y");
                    rvo = customerService.searchCustomerByCstId(slrVO);
                }else {
                    if (webId.equals(SessionUtil.getCstId())) {
                        rvo = customerService.searchCustomerByCstId(SessionUtil.getCstId());
                    } else {
                        rvo = customerService.searchCustomer(webId);
                    }
                    //rvo = (StringUtils.isEmpty(webId)) ? customerService.searchCustomerByCstId(SessionUtil.getCstId()) : customerService.searchCustomer(webId);
                }

                listRVO = customerService.searchCustomerRMRK();
                addrSVO.setCstId(SessionUtil.getCstId());
                addrSVO.setGabegeYn("Y");
                addrRVO = addressService.findBasicDeliveryAddressDetail(addrSVO);

                // sns 2차 비밀번호
                snsLinkSVO.setCstId(SessionUtil.getCstId());

                mav.addObject("isSnsUser",      "N");
                mav.addObject("SnsSecPwdRVO",   snsAuthRVO);

                List<CustomerSnsLinkRVO>  rvos = snsAuthService.getSocialInfoById(snsLinkSVO);

                if (rvos != null && rvos.size() > 0) {
                    for (CustomerSnsLinkRVO tempRvo : rvos) {
                        if (!StringUtils.isEmpty(tempRvo.getSnsTpCd())){
                            // sns 2차 비밀번호 설정 display 유무
                            mav.addObject("isSnsUser", "Y");
                            break;
                        }
                    }
                }

                CustomerNickNameSVO ncknmSvo = new CustomerNickNameSVO();
                ncknmSvo.setCstId(SessionUtil.getCstId());
                CustomerNickNameRVO ncknmRvo = mypageService.getCustomerNickName(ncknmSvo);

                if (ncknmRvo != null) {
                    ncknmNm = ncknmRvo.getNcknmNm();
                }

                LOG.info(">>>>> modifyCustOnfo IpinCiNo = {}"+ rvo.getIpinCiNo());

                // KT 그룹 제3자 정보 동의 상세 정보 조회
                if(!StringUtils.isEmpty(rvo.getIpinCiNo())) {
                    ktG3rdRvo  = customerService.searchKtGrp3rdInfAg(rvo.getIpinCiNo());
                }

                if(ktG3rdRvo != null && ktG3rdRvo.getCUST_AGRMENT_INFO() != null) {
                    for(int i=0; i<ktG3rdRvo.getCUST_AGRMENT_INFO().size(); i++) {
                        LOG.info(">>>>> CustomerAgInfRVO getAGRMENT_YN = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getAGRMENT_YN());
                        LOG.info(">>>>> CustomerAgInfRVO getPRVDR_GRP_CHN_ID = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getPRVDR_GRP_CHN_ID());
                        LOG.info(">>>>> CustomerAgInfRVO getRCVR_GRP_CHN_ID = {}", ktG3rdRvo.getCUST_AGRMENT_INFO().get(i).getRCVR_GRP_CHN_ID());
                    }
                }

            } catch (Exception e) {
                throw new ViewException(e.getMessage());
            }

            if(!StringUtils.isEmpty(webId)){
                mav.addObject("webId",          webId);
            }

            /*패스 워드 유무 체크 */
            if(!StringUtils.isEmpty(rvo.getPassword())){
                rvo.setPasswordYn("Y");
            }
            
            //KSHOPSR-19077 - 회원정보수정 개인통관고유부호는 수동으로 마스킹 처리
            //ModelAndView 는 어노테이션이 적용되지 않는다고 함
            if(!StringUtils.isEmpty(rvo.getIndvIhrtCuclMark())) {
            	rvo.setIndvIhrtCuclMark(StringUtil.getMaskingIndvIhrtCuclMark(rvo.getIndvIhrtCuclMark()));
            }

            rvo.setPassword("");
            mav.addObject("custInfo",       rvo);
            mav.addObject("addrRVO",        addrRVO);
            mav.addObject("ncknmNm",		ncknmNm);

            // KT 그룹 제3자 정보 동의 상세 정보 조회
            mav.addObject("ktG3rdRvo",        ktG3rdRvo);
            mav.addObject("chngPrvcyFlag",       chngPrvcyFlag);
            mav.addObject("chngPrvcyFromPage",       "modifyCustInfo");

            // KT 그룹 제3자 정보 - 원본 데이터
            mav.addObject("rcvrGrpKtAgrYnOri",        ktG3rdRvo != null ? ktG3rdRvo.getRcvrGrpKtAgrYn() : "");
            mav.addObject("rcvrGrpBcAgrYnOri",        ktG3rdRvo != null ? ktG3rdRvo.getRcvrGrpBcAgrYn () : "");
            mav.addObject("AD_RCV_AGRMENT_YNOri",        ktG3rdRvo != null ? ktG3rdRvo.getAD_RCV_AGRMENT_YN() : "");

            if (!listRVO.isEmpty()) {
                mav.addObject("listCustRMRK",   jsonArray.toJSONString(listRVO));
            }

            mav.addObject("infoHTML", customerService.getClauseListByInfo());
            mav.addObject("webDomain", webDomain);

            SessionUtil.removeSnsRedirectUrl();
            SessionUtil.removeSnsLoginAuthYn();
            SessionUtil.removeModifyCustYn();
            mav.setViewName("mc/mypage/modifyCustInfo");
        }

        return mav;
    }

    @ApiOperation(value = "보유쿠폰/소멸예정쿠폰 개수조회", notes = "파라미터 값에 따라 보유쿠폰 or 소멸예정쿠폰 개수를 조회합니다", response = CouponCountRVO.class)
    @RequestMapping(value = "/auth/coupon")
    @ApiResponses({@ApiResponse(code = 200, message = "쿠폰 개수", response = CouponCountRVO.class)})
    public RestResponse<CouponCountRVO> couponSheet(HttpServletRequest request) throws RestException {
        RestResponse<CouponCountRVO> restResponse = new RestResponse<>();
        CouponCountRVO rvo = new CouponCountRVO();
        int nExpireCnt = 0;
        int nCnt = 0;

        try {
            checkLogin();
        	nExpireCnt = mypageService.getCouponCount("200"); // getCouponType 반환 타입 : int
        	nCnt = mypageService.getCouponCount("100");

            rvo.setExpireCouponCnt(nExpireCnt);
            rvo.setHaveCouponCnt(nCnt);

            restResponse.setResultCode(HttpStatus.OK.toString());
            restResponse.setResultMessage("정상적으로 처리되었습니다.");

        } catch (Exception e) {
            restResponse.setResultCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());
            restResponse.setResultMessage("서버 오류가 발생했습니다.");
            throw new RestException(e.getMessage()); //
        }
        restResponse.setData(rvo);

        return restResponse;
    }

    /*마이페이지 > 보유 쿠폰 리스트를 가져온다.*/
    @ApiOperation(value = "보유 쿠폰 리스트", notes = "보유 쿠폰 리스트를 조회합니다.", response = CouponListRVO.class)
    @RequestMapping(value = "/auth/getHaveCoupon", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "보유쿠폰목록", response =  CouponListRVO.class)})
    @ResponseBody
    public RestResponse<PagingVO<CouponListRVO>> getHaveCoupon(@RequestBody CouponListSVO couponListSVO) throws RestException{
        checkLogin();
        //CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        RestResponse<PagingVO<CouponListRVO>> restResponse = new RestResponse<>();
        LOG.info("클라이언트 세션 cstId : " + couponListSVO.getCstId());
        LOG.info("서버 세션 cstId : " + SessionUtil.getCstId());
        //mav.setViewName("mc/mypage/couponList");
        try {
//            mav.addObject("couponList", mypageService.getHaveCouponList(couponListSVO).getData());
//            mav.addObject("sortCol",    couponListSVO.getSortCol()); // thymleaf에서 정렬 조건 선택을 지원하지 않음
            restResponse = mypageService.getHaveCouponList(couponListSVO);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        return restResponse;
    }

    /*마이페이지 > 소멸 쿠폰 리스트를 가져온다.*/
    @ApiOperation(value = "소멸 쿠폰 리스트", notes = "소멸 쿠폰 리스트를 조회합니다.", response = CouponListRVO.class)
    @RequestMapping(value = "/auth/getExpireCoupon", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "소멸예정쿠폰목록", response =  CouponListRVO.class)})
    @ResponseBody
    public RestResponse<PagingVO<CouponListRVO>> getExpireCoupon(@RequestBody CouponListSVO couponListSVO) throws RestException{
        RestResponse<PagingVO<CouponListRVO>> restResponse = new RestResponse<>();

        try {
            restResponse = mypageService.getExpireCouponList(couponListSVO);
            //mav.addObject("couponList", mypageService.getExpireCouponList(couponListSVO).getData());
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        //mav.setViewName("mc/mypage/couponList");
        return restResponse;
    }

    // 적립 페이지
    @ApiOperation(value = "적립 페이지 정보 세팅", notes = "적립 페이지의 기본 정보를 반환합니다.")
    @RequestMapping(value = "/auth/point")
    @ApiResponses({@ApiResponse(code = 200, message = "적립 페이지 정보")})
    public RestResponse<Map<String, Object>> pointSheet(HttpServletRequest request) throws RestException {
        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        checkLogin();

        SavePointSummarySVO svo     = new SavePointSummarySVO();

        svo.setCustId(SessionUtil.getCstId());

        try {
            mav.addObject("pointSummary", mypageService.getSummarySavePoint(svo));
            mav.addObject("encCustId", aes256Cipher.encrypt(SessionUtil.getCstId()));
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        mav.setViewName("mc/mypage/pointSheet");

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }


    @ApiOperation(value = "적립금 적립/사용/소멸예정 내역조회", notes = "적립금 적립/사용/소멸예정 내역을 조회합니다.")
    @RequestMapping(value = "/getSavePointList", method = RequestMethod.POST)
    @ApiResponses({@ApiResponse(code = 200, message = "적립금 적립/사용/소멸예정 내역조회")})
    @ResponseBody
    public RestResponse<Map<String, Object>> getSavePointList(@RequestBody SavePointSVO savePointSVO) throws RestException{
        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        checkLogin();
        savePointSVO.setCustId(SessionUtil.getCstId());
        try {
            mav.addObject("pointList", mypageService.getSavePointList(savePointSVO).getData());
            mav.addObject("currentPage", savePointSVO.getCurrentPage());
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

        if ("100".equals(savePointSVO.getTabDiv())) {
            mav.setViewName("mc/mypage/pointListHistory");
        } else {
            mav.setViewName("mc/mypage/pointListExpire");
        }


        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    // 이용권 페이지
    @RequestMapping(value = "/auth/pass")
    public ModelAndView passSheet(HttpServletRequest request) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        mav.setViewName("mc/mypage/passSheet");

        return mav;
    }

    @ApiOperation(value = "회원 이용권 사용목록 조회", notes = "회원 이용권 사용목록 조회합니다.")
    @RequestMapping(value = "/getPassList")
    @ApiResponses({@ApiResponse(code = 200, message = "회원 이용권 사용목록")})
    public RestResponse<?> passList(@RequestBody VoucherUseListSVO voucherUseListSVO) throws ViewException, RestException {
        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        try {
            mav.addObject("passList", mypageService.getVoucherUseList(voucherUseListSVO).getData());
            mav.setViewName("mc/mypage/passList");
            return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
        } catch (Exception e) {
            return new RestResponse<>(null, "500", e.getMessage());
        }
    }

    /*방송알림 등록 신규*/
    @ApiOperation(value = "방송알림 등록", notes = "방송알림 정보를 등록한다.")
    @PostMapping(value = "/auth/addBroadcastNtfc")
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송상품 알림 등록", response = String.class)
    })
    @ResponseBody
    public RestResponse<?> addBroadcastNtfc(@RequestBody BroadcastNotificationSaveSVO saveSvo) throws RestException{
        saveSvo.setCstId(SessionUtil.getCstId());
        Date now = new Date();
        saveSvo.setApBgnDtm(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        CommonUtil.setEcSystemId(saveSvo);

        return mypageService.addBroadcastNtfc(saveSvo);
    }

    /*방송알림 리스트 수정*/
    @ApiOperation(value = "방송알림 리스트 조회", notes = "방송알림 리스트 정보를 조회한다.")
    @PostMapping(value = "/auth/getBroadcastNotificationList")
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송알림 리스트 정보를 조회한다.", response = BroadcastNotificationSaveSVO.class)
    })
    @MaskResponse
    public RestResponse<?> getBroadcastNotificationList(@RequestBody BroadcastNotificationSVO broadcastNotificationSVO) throws RestException {

        broadcastNotificationSVO.setBrdNtfcInstTpCd("02");   // PGM 방송알림 등록 조회 포함인 경우
        broadcastNotificationSVO.setCstId(SessionUtil.getCstId());
        broadcastNotificationSVO.setMdaTpCd("005");
        broadcastNotificationSVO.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        if(broadcastNotificationSVO.getCurrentPage()==0) {
            broadcastNotificationSVO.setCurrentPage(1);
        }
        broadcastNotificationSVO.setRowsPerList(10);
        broadcastNotificationSVO.setRowsPerPage(10);

        try {
            PagingVO<BroadcastNotificationRVO> broadcastList = mypageService.getBroadcastNtfcList(broadcastNotificationSVO);
            return new RestResponse<>(broadcastList, "200", "success");
        }catch (Exception e){
            return new RestResponse<>(null, "500", e.getMessage());
        }
    }

    /*방송알림 더보기 리스트*/
    @RequestMapping(value = "/broadcastNtchMoreList")
    @ResponseBody
    public ModelAndView getBroadcastNtchMoreList(@RequestBody BroadcastNotificationSVO svo) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/viewMore/broadcastNtfcList");

        svo.setBrdNtfcInstTpCd("02");   // PGM 방송알림 포함해서 조회하는 경우
        svo.setCstId(SessionUtil.getCstId());
        svo.setMdaTpCd("005");
        svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
        svo.setRowsPerList(10);
        svo.setRowsPerPage(10);
        PagingVO<BroadcastNotificationRVO> broadcastList = mypageService.getBroadcastNtfcList(svo);

        mav.addObject("notificationList", broadcastList);
        return mav;
    }

    /*방송알림 단건 조회 신규*/
    @ApiOperation(value = "방송알림 상세 정보 조회", notes = "방송알림 상세 정보를 조회한다.")
    @PostMapping(value = "/auth/getBroadcastDetail")
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송알림 상세 정보를 조회한다.", response = BroadcastNotificationRVO.class)
    })
    @ResponseBody
    @MaskResponse
    public RestResponse<?> getBroadcastDetail(@RequestBody BroadcastNotificationDetailSVO detailSvo) throws ViewException{

        detailSvo.setBrdNtfcInstTpCd("02");   // PGM 방송알림 포함해서 조회하는 경우
        detailSvo.setCstId(SessionUtil.getCstId());
        detailSvo.setMdaTpCd("005");
        try{
            RestResponse<BroadcastNotificationRVO> broadcastDetail = mypageService.updateBroadcastForm(detailSvo);
            return new RestResponse<>(broadcastDetail, "200", "success");
        }catch (Exception e){
            return new RestResponse<>(null, "500", e.getMessage());
        }
    }

    /*방송알림 수정팝업*/
    @RequestMapping(value = "/updateBroadcastPopup", method = RequestMethod.POST)
    @ResponseBody
    public ModelAndView updateBroadcastForm(@RequestBody BroadcastNotificationDetailSVO detailSvo) throws ViewException{
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/broadcastAlarmPopup");

        detailSvo.setBrdNtfcInstTpCd("02");   // PGM 방송알림 포함해서 조회하는 경우
        detailSvo.setCstId(SessionUtil.getCstId());
        detailSvo.setMdaTpCd("005");
        RestResponse<BroadcastNotificationRVO> broadcastDetail = mypageService.updateBroadcastForm(detailSvo);
        mav.addObject("broadcastDetail", broadcastDetail.getData());
        return mav;
    }

    /*방송알림 수정*/
    @ApiOperation(value = "방송알림 정보 수정", notes = "방송알림 정보를 수정하는 API.")
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송알림 정보를 수정한다.", response = String.class)
    })
    @PostMapping(value = "/auth/updateBroadcastNtfc")
    @ResponseBody
    public RestResponse<?> updateBroadcastNtfc(@RequestBody BroadcastNotificationSaveSVO saveSvo) throws RestException{
        saveSvo.setCstId(SessionUtil.getCstId());
        Date now = new Date();
        saveSvo.setApBgnDtm(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        CommonUtil.setMcSystemId(saveSvo);
        return mypageService.updateBroadcastNtfc(saveSvo);
    }

    /*방송알림 삭제*/
    @ApiOperation(value = "방송알림 정보 삭제", notes = "방송알림 정보를 삭제하는 API.")
    @PostMapping(value = "/auth/delBroadcastNtfc")
    @ApiResponses({
            @ApiResponse(code = 200, message = "방송알림 정보를 삭제한다.", response = Boolean.class)
    })
    @ResponseBody
    public RestResponse<?> delBroadcastNtfc(@RequestBody BroadcastNotificationRemoveSVO svo) throws RestException {
        svo.setCstId(SessionUtil.getCstId());
        CommonUtil.setMcSystemId(svo);
        return mypageService.delBroadcastNtfc(svo);
    }
    
    // 배송지 리스트를 가져온다.
    @ApiOperation(value = "배송지 리스트", notes = "배송지 리스트를 가져온다.")
    @RequestMapping(value = "/auth/deliveryAddress")
    @ApiResponses({@ApiResponse(code = 200, message = "배송지 리스트")})
    @MaskResponse
    public RestResponse<?> deliveryAddress(@RequestBody CustomerDeliveryAddressSVO svo) throws ViewException {
        Map<String, Object> result = new HashMap<>();
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        PagingVO<CustomerDeliveryAddressDetailRVO> shpngList;
        try {
            shpngList = addressService.deliveryAddresstList(svo);
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        result.put("shpngList", shpngList);

        return new RestResponse<>(result, HttpStatus.OK, messageSource);
    }

    // 우편번호조회 api 정보를 가져온다.
    @ApiOperation(value = "우편번호조회 정보", notes = "우편번호조회 api의 정보를 가져옵니다.")
    @RequestMapping(value = "/deliveryAddressApiInfo")
    @ApiResponses({@ApiResponse(code = 200, message = "우편번호조회 정보")})
    public RestResponse<?> deliveryAddressApiInfo() throws ViewException {
        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);
        RestResponse<CommInfoRVO> commInfo;
        try {
            commInfo = customerService.commInfoDetail("MYSHOP","ADDR","POSTNUM");
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.addObject("commInfo",commInfo);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    // 배송지 리스트를 가져온다.
    @ApiOperation(value = "배송지 리스트", notes = "배송지 리스트를 가져온다.")
    @RequestMapping(value = "/getDeliveryAddress")
    @ApiResponses({@ApiResponse(code = 200, message = "배송지 리스트")})
    public RestResponse<?> getDeliveryAddress(@RequestBody CustomerDeliveryAddressSVO svo) throws ViewException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        CustomModelAndView  mav     = new CustomModelAndView(staticUrlManager);

        PagingVO<CustomerDeliveryAddressDetailRVO> shpngList;
        try {
            shpngList = mypageService.deliveryAddresstList(svo);

            for (CustomerDeliveryAddressDetailRVO item : shpngList.getList()) {
                item.setMaskingRnmBscAddr(staticUrlManager.maskingBscAddr(item.getRnmBscAddr()));
                item.setMaskingRnmDtlAddr(staticUrlManager.maskingStr(item.getRnmDtlAddr()));
            }

        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.addObject("shpngList", shpngList);

        mav.setViewName("mc/mypage/deliveryAddressList");

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    // 배송지 리스트를 가져온다.
    @RequestMapping(value = "/modifyDeliveryAddress")
    public ModelAndView modifyDeliveryAddress(@RequestBody CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) throws ViewException, RestException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        // 고객정보조회
        try {
	        if(!StringUtils.isEmpty(SessionUtil.getCstId())) {
	        	CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerDeliveryAddressDetailSVO.getCstId());
	            if(null!=cstInfo) {
	            	LOG.info("배송지 리스트 cstId1 확인:"+ customerDeliveryAddressDetailSVO.getCstId());
	            	LOG.info("배송지 리스트 cstId2 확인:"+ cstInfo.getCustId());
	            	if(!customerDeliveryAddressDetailSVO.getCstId().equals(cstInfo.getCustId())) {
	            		mav.addObject("shpngInfo", null);
	            	}else {
	                    try {
	                        mav.addObject("shpngInfo", addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO));
	                    } catch (Exception e) {
	                    	mav.addObject("shpngInfo", null);
	                    }            		
	            	}
				}else {
					mav.addObject("shpngInfo", null);
				}
	        }else {
	        	mav.addObject("shpngInfo", null);
	        }
        }catch(Exception e){
        	mav.addObject("shpngInfo", null);
        }
        mav.setViewName("mc/mypage/modifyDeliveryAddress");
        return mav;
    }

    // 우편조회 조회 결과 페이지를 가져온다.
    @ApiOperation(value = "우편번호 조회 결과 페이지", notes = "우편번호 조회 결과 페이지를 가져옵니다.")
    @RequestMapping(value = "/getSearchAddress")
    @ApiResponses({@ApiResponse(code = 200, message = "우편번호 조회 결과 페이지")})
    public RestResponse<Map<String, Object>> getSearchAddress(@RequestBody SearchAddrSVO searchAddrSVO) throws RestException, ViewException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        try {
            mav.addObject("addrInfo", addressService.getSearchAddress(searchAddrSVO));
        } catch (Exception e) {
            LOG.info("getSearchAddress = " + e.getMessage());
            throw new RestException(e.getMessage());
        }

        mav.setViewName("mc/common/postalPopupResult");

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /*1:1 문의Form*/
    @ApiOperation(value = "1:1문의 Form", notes = "1:1 문의 Form을 반환합니다.")
    @RequestMapping(value = "/auth/personalInquiryForm")
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의 Form")})
    public RestResponse<Map<String, Object>> personalInquiryForm(PersonalInquirySaveSVO svo) throws ViewException, RestException {
        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        /*mav.setViewName("/mypage/addPersonalInquiry");*/
        RestResponse<?> srClslist = mypageService.getSrList();
        
        mav.addObject("updateSvo", svo);
        if(svo.getOrdId()!=null&&svo.getOrdId()!="") {
            MypageOrderDetailSVO orderSvo = new MypageOrderDetailSVO();
            orderSvo.setCstId(SessionUtil.getCstId());
            orderSvo.setOrdId(svo.getOrdId());
            orderSvo.setOrdSeq(svo.getOrdSeq());
            MypageOrderRVO getOrderDetail = mypageService.getOrderDetailSvo(orderSvo);
            mav.addObject("getOrderDetail", getOrderDetail);
        }else {
            PersonalInquiryProductSVO ordSvo = new PersonalInquiryProductSVO();
            ordSvo.setCstId(SessionUtil.getCstId());
            ordSvo.setCurrentPage(1);
            ordSvo.setRowsPerList(10);
            ordSvo.setRowsPerPage(10);
            ordSvo.setMdaTpCd("005");
            if (!StringUtils.isEmpty(svo.getSrMclsId()) && !StringUtils.isEmpty(svo.getSrSclsId())) {
                ordSvo.setSrMclsId(svo.getSrMclsId());
                ordSvo.setSrSclsId(svo.getSrSclsId());
            }
            PagingVO<PersonalInquiryProductRVO> orderProductList = mypageService.getOrderProductList(ordSvo);
            mav.addObject("orderProductList", orderProductList);
        }

        // NKSHOPB2C-22525 모의해킹 으로 ASIS 소스 주석처리
        //        CustomerFindCstIdSVO custSvo = new CustomerFindCstIdSVO();
        //        custSvo.setCstId(SessionUtil.getCstId());
        //        CustomerRVO rvo = mypageService.searchCustomer(custSvo);
        //        mav.addObject("rvo", rvo);
        mav.addObject("srClslist",srClslist);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 주문/배송조회 리스트 조회
     *
     * @param request
     * @return
     * @throws ViewException
     */
    @ApiOperation(value = "주문/배송 조회 리스트", notes = "주문/배송 조회 리스트를 조회합니다.")
    @RequestMapping(value = "/searchMyOrderList")
    @ApiResponses({@ApiResponse(code = 200, message = "주문/배송조회 리스트")})
    @ResponseBody
    @MaskResponse
    public RestResponse<Map<String, Object>> searchOrderList(@RequestBody MypageOrderSVO svo) throws ViewException {
        checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        svo.setCstId(SessionUtil.getCstId());
        PagingVO<MypageOrderRVO> orderList;
		try {
			orderList = mypageOrderService.getOrderList(svo);
		} catch (RestException e) {
			throw new ViewException(e.getMessage());
		}
        mav.addObject("orderList", orderList);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /*1:1 문의하기*/
    @ApiOperation(value = "1:1 문의하기", notes = "1:1 문의하기를 처리합니다.")
    @RequestMapping(value = "addPersonalInquiry")
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의하기")})
    @ResponseBody
    public RestResponse<?> addPersonalInquiry(@RequestBody PersonalInquirySaveSVO svo) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        CommonUtil.setMcSystemId(svo);
        String phone;
        if ("Y".equals(SessionUtil.getUmmryn())) {
            phone = SessionUtil.getCrtftelno();
        } else {
            phone = SessionUtil.getCstPhone();
        }
        svo.setCstTelno(phone);
        svo.setEmailAddr(SessionUtil.getCstEmail());
        return mypageService.addPersonalInquiry(svo);
    }

    /*1:1문의 내역*/
    @ApiOperation(value = "1:1 문의 내역", notes = "1:1 문의 내역을 조회합니다.")
    @RequestMapping(value = "/auth/getPersonalInquiryList")
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의 내역")})
    @MaskResponse
    public RestResponse<?> getPersonalInquiryList(@RequestBody PersonalInquirySVO svo) throws ViewException {
        checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        svo.setSrMclsId(CommonUtil.nvl(svo.getSrMclsId(), "01"));
        mav.addObject("srMclsId", svo.getSrMclsId());
        mav.addObject("schSrPgsStsCd", svo.getSchSrPgsStsCd());
        if(svo.getSrMclsId().equals("01")) {
            svo.setCstId(SessionUtil.getCstId());
            // 문의내역에서 페이지네이션필요
            svo.setCurrentPage(svo.getCurrentPage() > 0 ? svo.getCurrentPage() : 1);
            svo.setMdaTpCd("005");
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
            svo.setSrMclsId("01");
            List<String> list = Arrays.asList("01", "72");
            svo.setSrMclsIdList(list);
            Date        now = new Date();
            Calendar    mon = Calendar.getInstance();

            mon.add(Calendar.YEAR , -1);

            svo.setSchClDtm(DateUtil.getFormattedDate(now, "yyyyMMdd"));
            svo.setSchBgnDtm(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
            PagingVO<PersonalInquiryRVO> inquiryList = mypageService.getPersonalInquiryList(svo);

            mav.addObject("inquiryList", inquiryList);
        } else {
            ProductInquirySVO prdSvo = new ProductInquirySVO();
            prdSvo.setCstId(SessionUtil.getCstId());
            // 문의내역에서 페이지네이션필요
            prdSvo.setCurrentPage(svo.getCurrentPage() > 0 ? svo.getCurrentPage() : 1);
            prdSvo.setRowsPerList(10);
            prdSvo.setRowsPerPage(10);
            prdSvo.setSrLclsId("13");
            prdSvo.setSrMclsId("02");
            prdSvo.setSrPgsStsCd(svo.getSchSrPgsStsCd());
            PagingVO<ProductInquiryRVO> productList = mypageService.getProductInquiryList(prdSvo);

            mav.addObject("productList", productList);
        }

        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "1:1 문의 내역 더보기", notes = "1:1 문의 내역 더보기를 조회합니다.")
    @RequestMapping(value = "/getPersonalInquiryMoreList")
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의 내역 더보기")})
    @ResponseBody
    @MaskResponse
    public RestResponse<?> getPersonalInquiryMoreList(@RequestBody PersonalInquirySVO svo) throws ViewException{
        checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/viewMore/inquiryList");
        if(svo.getSrMclsId().equals("01")) {
            svo.setCstId(SessionUtil.getCstId());
            svo.setMdaTpCd("005");
            svo.setRowsPerList(10);
            svo.setRowsPerPage(10);
            Date        now = new Date();
            Calendar    mon = Calendar.getInstance();
            mon.add(Calendar.YEAR , -1);
            svo.setSchClDtm(DateUtil.getFormattedDate(now, "yyyyMMdd"));
            svo.setSchBgnDtm(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
            PagingVO<PersonalInquiryRVO> inquiryList = mypageService.getPersonalInquiryList(svo);
            mav.addObject("inquiryList", inquiryList);
        } else {
            ProductInquirySVO prdSvo = new ProductInquirySVO();
            prdSvo.setCstId(SessionUtil.getCstId());
            prdSvo.setCurrentPage(svo.getCurrentPage());
            prdSvo.setRowsPerList(10);
            prdSvo.setRowsPerPage(10);
            prdSvo.setSrLclsId("13");
            prdSvo.setSrMclsId("02");
            prdSvo.setSrPgsStsCd(svo.getSchSrPgsStsCd());
            PagingVO<ProductInquiryRVO> productList = mypageService.getProductInquiryList(prdSvo);

            mav.addObject("productList", productList);
        }
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "1:1문의 삭제", notes = "1:1문의를 삭제합니다.")
    @RequestMapping(value = "/delInquiry")
    @ApiResponses({@ApiResponse(code = 200, message = "삭제 결과")})
    @ResponseBody
    public RestResponse<?> delInquiry(@RequestBody PersonalInquiryDeleteSVO svo) throws ViewException {
        checkLogin();

        svo.setCstId(SessionUtil.getCstId());
        CommonUtil.setMcSystemId(svo);
        return mypageService.delInquiry(svo);
    }

    @RequestMapping(value = "/modifyProductInquiryPopup")
    @ResponseBody
    public ModelAndView modifyProductInquiryPopup(@RequestBody ProductInquirySVO svo) throws ViewException {
        checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/modifyProductInquiryPopup");

        svo.setCstId(SessionUtil.getCstId());
        svo.setCurrentPage(1);
        svo.setRowsPerList(1);
        svo.setRowsPerPage(1);
        svo.setSrLclsId("13");
        svo.setSrMclsId("02");
        PagingVO<ProductInquiryRVO> productList = mypageService.getProductInquiryList(svo);

        mav.addObject("productList", productList);
        return mav;
    }

    /*1:1 문의 수정Form*/
    @ApiOperation(value = "1:1 문의 수정Form", notes = "1:1 문의 수정Form을 조회합니다.")
    @RequestMapping(value = "/updatePersonalInquiryForm")
    @ApiResponses({@ApiResponse(code = 200, message = "1:1 문의 수정Form")})
    @ResponseBody
    @MaskResponse
    public RestResponse<?> updatePersonalInquiryForm(@RequestBody PersonalInquirySVO svo) throws ViewException {
        checkLogin();

        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        svo.setCstId(SessionUtil.getCstId());
        svo.setMdaTpCd("004");
        svo.setCurrentPage(1);
        svo.setRowsPerList(1);
        svo.setRowsPerPage(1);
        svo.setSrMclsId("01");
        Date        now = new Date();
        Calendar    mon = Calendar.getInstance();

        mon.add(Calendar.YEAR , -1);

        svo.setSchClDtm(DateUtil.getFormattedDate(now, "yyyyMMdd"));
        svo.setSchBgnDtm(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
        PagingVO<PersonalInquiryRVO> inquiryList = mypageService.getPersonalInquiryList(svo);
        mav.addObject("inquiryList", inquiryList);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /*상품 문의 수정Form*/
    @ApiOperation(value = "상품 문의 수정Form", notes = "상품 문의 수정Form을 조회합니다.")
    @RequestMapping(value = "/updateProductInquiryForm")
    @ApiResponses({@ApiResponse(code = 200, message = "상품 문의 수정Form")})
    @ResponseBody
    public RestResponse<?> updatePersonalInquiryForm(@RequestBody ProductInquirySVO svo) throws ViewException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        svo.setCstId(SessionUtil.getCstId());
        svo.setCurrentPage(1);
        svo.setRowsPerList(1);
        svo.setRowsPerPage(1);

        PagingVO<ProductInquiryRVO> inquiryList = mypageService.getProductInquiryList(svo);

        mav.addObject("inquiryList", inquiryList.getList());
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    /**
     * 배송지 변경 팝업
     * @param changeDeliverySVO
     * @param bindingResult
     * @return
     * @throws RestException
     * @throws ViewException
     */
    @RequestMapping(value = "/changeDeliveryView")
    public ModelAndView changeDeliveryView(@Valid @RequestBody ChangeDeliverySVO svo, BindingResult bindingResult) throws RestException, ViewException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/orderChangeDeliveryPopup");

        mav.addObject("claimDiv", svo.getClaimDiv()); //클래임구분
        mav.addObject("cstId", svo.getCstId()); //고객아이디
        mav.addObject("ordId", svo.getOrdId()); //주문아이디
        mav.addObject("safetyHdlvPssYn", svo.getSafetyHdlvPssYn()); //안심택배사용가능여부

        ChangeDeliveryInfoRVO codeInfo = mypageService.getChangeDeliveryInfo();

        mav.addObject("codeInfo", codeInfo);

        return mav;
    }

    /**
     * 나의주소리스트에서 더보기
     * @param svo
     * @return
     * @throws RestException
     * @throws ViewException
     */
    @RequestMapping(value = "/getDeliveryAddrList")
    public ModelAndView getDeliveryAddrList(@Valid @RequestBody CustomerDeliveryAddressSVO svo, BindingResult bindingResult) throws ViewException {
    	CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/myDeliveryList");
        PagingVO<CustomerDeliveryAddressDetailRVO> shpngList;
        try {
            shpngList = mypageService.deliveryAddresstList(svo);
        } catch (Exception e) {
            throw new ViewException(e.getMessage());
        }
        mav.addObject("shpngList", shpngList);

        ChangeDeliveryInfoRVO codeInfo = null;
		try {
			codeInfo = mypageService.getChangeDeliveryInfo();
		} catch (RestException e) {
			throw new ViewException(e.getMessage());
		}

        mav.addObject("codeInfo", codeInfo);

        return mav;
    }

    /**
     * 안심택배함 팝업 목록 조회
     * @param safePostListSVO
     * @param bindingResult
     * @return
     * @throws RestException
     */
    @RequestMapping(value = "/getSafePostList")
    public ModelAndView getSafePostList(@Valid @RequestBody SafePostListSVO safePostListSVO, BindingResult bindingResult) throws RestException {
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        mav.setViewName("mc/mypage/safePostPopupList");
        PagingVO<SafePostListRVO> safePostList = mypageService.getSafePostList(safePostListSVO); //안심택배함 팝업 시/도 목록 조회
        mav.addObject("safePostList", safePostList);
        return mav;
    }

   @ApiOperation(value = "상품평 대상 목록 정보 조회", notes = "상품평 대상 목록 정보 조회 API")
   @PostMapping("/auth/goodsAssessmentList")
   @ApiResponses({
           @ApiResponse(code = 200, message = "상품평 대상 목록 정보 조회 API", response = GoodsAssessmentListRVO.class)
   })
   @MaskResponse
   public RestResponse<GoodsAssessmentListRVO> getGoodsAssessmentList(@RequestBody AssessmentProductSVO assessmentProductSVO, HttpServletRequest request) throws RestException {

       GoodsAssessmentListRVO resp = new GoodsAssessmentListRVO();
       String deviceType = DeviceUtil.getDeviceDetail(request);
       AssessmentProductSVO svo = new AssessmentProductSVO();
       svo.setCstId(SessionUtil.getCstId());
       svo.setMdaTpCd(StringUtil.equals("EC", deviceType) ? "004" : "005");
       svo.setCurrentPage(1);
       svo.setRowsPerPage(10);
       svo.setRowsPerList(50);

       PagingVO<AssessmentProductRVO> productList = mypageService.getGoodsAssessmentList(svo);

       GoodsAssessmentListSVO assessmentSvo = new GoodsAssessmentListSVO();
       assessmentSvo.setCstId(SessionUtil.getCstId());
       Date        now = new Date();
       Calendar    mon = Calendar.getInstance();

       switch(CommonUtil.nvl(assessmentProductSVO.getPeriod(), "1")) {
           case "1" : mon.add(Calendar.MONTH , -3); break;
           case "2" : mon.add(Calendar.MONTH , -6); break;
           case "3" : mon.add(Calendar.MONTH , -12); break;
           default : mon.add(Calendar.MONTH , -3); break;
       }

       if(CommonUtil.nvl(assessmentProductSVO.getProdType(), "").equals("normal")) {
    	   assessmentSvo.setWrtgPntmTpYn("N"); 		// 일반상품평
    	   assessmentSvo.setImgAttYn("N");
       } else if(CommonUtil.nvl(assessmentProductSVO.getProdType(), "").equals("afterAMonth")) {
    	   assessmentSvo.setWrtgPntmTpYn("Y"); 		// 한달사용상품평
       } else if(CommonUtil.nvl(assessmentProductSVO.getProdType(), "").equals("photo")) {
    	   assessmentSvo.setImgAttYn("Y"); 			// 포토상품평
       } else if(CommonUtil.nvl(assessmentProductSVO.getProdType(), "").equals("helpful")) {
    	   assessmentSvo.setRmdYn("Y"); 			// 도움됐어요 상품평
       }
       
       assessmentSvo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
       assessmentSvo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
       assessmentSvo.setMdaTpCd(StringUtil.equals("EC", deviceType) ? "004" : "005");
       assessmentSvo.setCurrentPage(1);
       assessmentSvo.setDelYn("N");
       assessmentSvo.setRowsPerList(50);
       assessmentSvo.setRowsPerPage(10);
       assessmentSvo.setSortOption("recent");
       assessmentSvo.setPrdDtlCstId(SessionUtil.getCstId());
       PagingVO<GoodsAssessmentRVO> assessmentList = mypageService.getCompleteGoodsAssessmentList(assessmentSvo);

       Date startDtm = DateUtil.getDate("20210831235959", "yyyyMMddHHmmss");
       if( now.after( startDtm ) ) {
           resp.setShowToolTip("N");
       }

       // 좋아요 상품 목록 조회
       WishProductSVO wishSvo = new WishProductSVO();
       wishSvo.setCstId(SessionUtil.getCstId());
       wishSvo.setMdaTpCd(StringUtil.equals("EC", deviceType) ? "004" : "005");
       wishSvo.setCurrentPage(1);
       wishSvo.setRowsPerList(10);
       wishSvo.setRowsPerPage(1);
       PagingVO<WishProductRVO> wishList = mypageService.wishList(wishSvo);

       // 인기 베스트 상품 목록 조회
       BestProductSVO bestSvo = new BestProductSVO();
       bestSvo.setCurrentPage(1);
       bestSvo.setRowsPerList(10);
       bestSvo.setRowsPerPage(1);
       bestSvo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
       bestSvo.setExpoMmrClsfCd(SessionUtil.getCstClsfCd());
       bestSvo.setExpoMdaTpCd(StringUtil.equals("EC", deviceType) ? "004" : "005");
       PagingVO<ProductSummaryRVO> bestList = mypageService.getBestProductSummary(bestSvo);

       resp.setProductList(productList); // 등록가능 상품평
       resp.setAssessmentList(assessmentList); // 등록 완료 상품평
       resp.setWishList(wishList); // 찜한 상품
       resp.setBestList(bestList);

       return new RestResponse<>(resp, HttpStatus.OK, messageSource);
   }

   /**
    * 상품평 대상 목록 더보기 조회
    * @param AssessmentProductSVO
    * @param bindingResult
    * @return
    * @throws ViewException
    */
   @RequestMapping(value = "/goodsAssessmentMoreList")
   @ResponseBody
   public ModelAndView getGoodsAssessmentMoreList(@RequestBody AssessmentProductSVO svo) throws RestException {
       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/viewMore/gdasList");

       if(StringUtil.isEmpty(svo.getCstId())) {
    	   svo.setCstId(SessionUtil.getCstId());
       }
       svo.setMdaTpCd("005");
       svo.setRowsPerPage(10);
       svo.setRowsPerList(10);

       PagingVO<AssessmentProductRVO> productList = mypageService.getGoodsAssessmentList(svo);
       mav.addObject("productList", productList);
       mav.addObject("uploadImageHost", imageHost);
       return mav;
   }

   /**
    * 작성한 상품평 목록 더보기 조회
    * @param AssessmentProductSVO
    * @param bindingResult
    * @return
    * @throws ViewException
    */
   @RequestMapping(value = "/completeGdasMoreList")
   @ResponseBody
   public ModelAndView getCompleteGdasMoreList(@RequestBody GoodsAssessmentListSVO assessmentSvo) throws ViewException, RestException {
       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/viewMore/gdasList");

       if(StringUtil.isEmpty(assessmentSvo.getCstId())) {
    	   assessmentSvo.setCstId(SessionUtil.getCstId());
       }
       Date        now = new Date();
       Calendar    mon = Calendar.getInstance();
       switch(CommonUtil.nvl(assessmentSvo.getSchSttDt(), "1")) {
           case "1" : mon.add(Calendar.MONTH , -3); mav.addObject("date", "1"); break;
           case "2" : mon.add(Calendar.MONTH , -6); mav.addObject("date", "2"); break;
           case "3" : mon.add(Calendar.MONTH , -12); mav.addObject("date", "3"); break;
           default : mon.add(Calendar.MONTH , -3); mav.addObject("date", "1"); break;
       }
       if(CommonUtil.nvl(assessmentSvo.getSearchOption(), "").equals("normal")) {
    	   assessmentSvo.setWrtgPntmTpYn("N"); 		// 일반상품평
    	   assessmentSvo.setImgAttYn("N");
       } else if(CommonUtil.nvl(assessmentSvo.getSearchOption(), "").equals("afterAMonth")) {
    	   assessmentSvo.setWrtgPntmTpYn("Y"); 		// 한달사용상품평
       } else if(CommonUtil.nvl(assessmentSvo.getSearchOption(), "").equals("photo")) {
    	   assessmentSvo.setImgAttYn("Y"); 			// 포토상품평
       } else if(CommonUtil.nvl(assessmentSvo.getSearchOption(), "").equals("helpful")) {
    	   assessmentSvo.setRmdYn("Y"); 			// 도움됐어요 상품평
       }
       
       assessmentSvo.setSchSttDt(new java.text.SimpleDateFormat("yyyyMMdd").format(mon.getTime()));
       assessmentSvo.setSchEndDt(DateUtil.getFormattedDate(now, "yyyyMMdd"));
       assessmentSvo.setMdaTpCd("005");
       assessmentSvo.setDelYn("N");
       assessmentSvo.setRowsPerList(10);
       assessmentSvo.setRowsPerPage(10);
       assessmentSvo.setSortOption("recent");
       PagingVO<GoodsAssessmentRVO> assessmentList = mypageService.getCompleteGoodsAssessmentList(assessmentSvo);
       mav.addObject("cstId", assessmentSvo.getCstId());
       mav.addObject("assessmentList", assessmentList);
       mav.addObject("uploadImageHost", imageHost);
       mav.addObject("searchOption", CommonUtil.nvl(assessmentSvo.getSearchOption(), "all"));
       return mav;
   }

   /*상품평 등록 팝업*/
   @ApiOperation(value = "상품평 등록 정보 조회", notes = "상품평 대상 등록 정보 조회 API")
   @PostMapping("/auth/addGoodsAssessmentForm")
   @ApiResponses({
           @ApiResponse(code = 200, message = "상품평 대상 등록 정보 조회 API", response = AssessmentProductRVO.class)
   })
   public RestResponse<PagingVO<AssessmentProductRVO>> addGoodsAssessmentForm(@RequestBody AssessmentProductRVO rvo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException{

       AssessmentProductSVO detailSvo = new AssessmentProductSVO();
       detailSvo.setCstId(SessionUtil.getCstId());
       detailSvo.setOrdId(rvo.getOrdId());
       detailSvo.setOrdSeq(rvo.getOrdSeq());
       detailSvo.setMdaTpCd("005");
       detailSvo.setCurrentPage(1);
       detailSvo.setRowsPerList(1);
       detailSvo.setRowsPerPage(1);

       // 상품 정보 단건 조회
       PagingVO<AssessmentProductRVO> orderDetail = mypageService.getGoodsAssessmentList(detailSvo);
       
       if(orderDetail != null && orderDetail.getList() != null && orderDetail.getList().size() > 0) {
    	   AssessmentProductRVO detailRvo = orderDetail.getList().get(0);

           ProductEvaluationItemSVO svo = new ProductEvaluationItemSVO();
           svo.setPrdId(rvo.getPrdId());
           // 상품평 평가항목 목록
           List<ProductEvaluationItemMasterRVO> productEvaluationItemList = mypageService.getProductEvaluationItemList(svo);
           if(productEvaluationItemList != null) {
                detailRvo.setPrdEvaluationItemMaster(productEvaluationItemList);
           }

           // KSHOPSR-7349 프로모션 여부에 따라 툴팁 & 텍스트 입력 안내 문구 적용
           String showToolTip = "N";
           List<CouponRVO> promotionList = new ArrayList<CouponRVO>();

           EventValidationSVO eSvo = new EventValidationSVO();
           eSvo.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
           eSvo.setPrdId(svo.getPrdId());
           eSvo.setCstId(SessionUtil.getCstId());
           eSvo.setServiceChannel(channel);
           eSvo.setAppKind(DeviceUtil.getAppKind(request));
           eSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));

           SavePointInfoSVO saveSvo = new SavePointInfoSVO();
           saveSvo.setCstId(SessionUtil.getCstId());
           saveSvo.setOrdId(rvo.getOrdId());
           saveSvo.setOrdSeq(rvo.getOrdSeq());
           // 적립여부 체크
           if(mypageService.getGdasPointInfo(saveSvo)) {
               RestResponse<Map> restResp = new RestResponse<Map>();
               restResp = (RestResponse<Map>) mypageService.getGdasOngoingPromotionList(eSvo);

               if(restResp != null) {

                   Map resultMap = (Map) restResp.getData();

                   if(resultMap != null && resultMap.get("promotionList") != null) {

                       promotionList = objectMapper.convertValue((ArrayList)resultMap.get("promotionList"), new TypeReference<List<CouponRVO>>() {});

                       if(promotionList != null && promotionList.size() > 0) {

                           // 포토상품평 프로모션 적립금 노출을 위한 처리
                           if(resultMap.get("ofrClsClsfCd") != null && resultMap.get("ofrAmt") != null && resultMap.get("ofrClsClsfCd").toString().equals("20")) {
                               showToolTip = "Y";
                               detailRvo.setOfrAmt(resultMap.get("ofrAmt").toString());
                           }
                           detailRvo.setPromotionList(promotionList);
                       } else {
                           showToolTip = "N";
                       }
                   }
               }
           }
           detailRvo.setShowToolTip(showToolTip);
           detailRvo.setGdasWrtgPntmTpCd(rvo.getGdasWrtgPntmTpCd());
       }
       return new RestResponse<>(orderDetail, HttpStatus.OK, messageSource);
   }

   /*상품평 상세 팝업*/
   @ApiOperation(value = "상품평 상세 풀 팝업 조회", notes = "상품평 상세 풀 팝업 조회한다.")
   @PostMapping(value = "/auth/detailGoodsAssessmentForm")
   @ApiResponses({
           @ApiResponse(code = 200, message = "상품평 상세 풀 팝업 조회 API", response = AssessmentProductRVO.class)
   })
   public RestResponse<GoodsAssessmentRVO> detailGoodsAssessmentForm(@RequestBody GoodsAssessmentSVO svo) throws RestException {
	   svo.setMdaTpCd("005");

       GoodsAssessmentRVO res = mypageService.updateGoodsAssessmentForm(svo);

       return new RestResponse<>(res, HttpStatus.OK, messageSource);
   }
   
   /*상품평 수정 팝업*/
   @ApiOperation(value = "상품평 수정 팝업", notes = "상품평 수정 팝업 정보 조회")
   @PostMapping(value = "/auth/updateGoodsAssessmentForm")
   @ApiResponses({
           @ApiResponse(code = 200, message = "상품평 수정 팝업 정보 조회", response = AssessmentProductRVO.class)
   })
   public RestResponse<GoodsAssessmentRVO> updateGoodsAssessmentForm(@RequestBody GoodsAssessmentSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException{
	   svo.setMdaTpCd("005");

       GoodsAssessmentRVO detail = mypageService.updateGoodsAssessmentForm(svo);

	   ProductEvaluationItemSVO evalSvo = new ProductEvaluationItemSVO();
	   evalSvo.setPrdId(svo.getPrdId());
	   evalSvo.setGdasNo(svo.getGdasNo());
	   evalSvo.setCstId(request.getParameter("cstId") == null ? SessionUtil.getCstId():request.getParameter("cstId"));

       List<ProductEvaluationItemMasterRVO> prdEvaluationItemMaster = mypageService.getProductEvaluationItemList(evalSvo);
	   
	   // KSHOPSR-7349 프로모션 여부에 따라 툴팁 & 텍스트 입안내 문구 적용
	   String showToolTip = "N";
	   List<CouponRVO> promotionList = new ArrayList<CouponRVO>();
       String ofrAmt = null;
	   
	   EventValidationSVO eSvo = new EventValidationSVO();
	   eSvo.setIntgEventId(" ");	// ordApi로 넘겨줄때 빈값이면 문제됨
	   eSvo.setPrdId(svo.getPrdId());
	   eSvo.setCstId(SessionUtil.getCstId());
	   eSvo.setDeviceType(DeviceUtil.getDeviceDetail(request));
	   eSvo.setServiceChannel(channel);
	   eSvo.setAppKind(DeviceUtil.getAppKind(request));
	   
       SavePointInfoSVO saveSvo = new SavePointInfoSVO();
       saveSvo.setCstId(SessionUtil.getCstId());
       saveSvo.setOrdId(svo.getOrdId());
       saveSvo.setOrdSeq(svo.getOrdSeq());
       // 적립여부 체크
       if(mypageService.getGdasPointInfo(saveSvo)) {

           RestResponse<Map> restResp = (RestResponse<Map>) mypageService.getGdasOngoingPromotionList(eSvo);

           if (restResp != null) {

               Map resultMap = (Map) restResp.getData();

               if (resultMap != null && resultMap.get("promotionList") != null) {

                   promotionList = objectMapper.convertValue((ArrayList) resultMap.get("promotionList"), new TypeReference<List<CouponRVO>>() {
                   });

                   if (promotionList != null && promotionList.size() > 0) {

                       // KSHOPSR-7349 포토상품평 프로모션 적립금 노출을 위한 처리
                       if (resultMap.get("ofrClsClsfCd") != null && resultMap.get("ofrAmt") != null && resultMap.get("ofrClsClsfCd").toString().equals("20")) {
                           showToolTip = "Y";
                           ofrAmt = String.valueOf(resultMap.get("ofrAmt"));
                       }

                   } else {
                       showToolTip = "N";
                   }
               }
           }
       }
       detail.setPrdEvaluationItemMaster(prdEvaluationItemMaster);
       detail.setPromotionList(promotionList);
       detail.setShowToolTip(showToolTip);
       detail.setOfrAmt(ofrAmt);

       return new RestResponse<>(detail, HttpStatus.OK, messageSource);
   }

    /*상품평 등록 API*/
   @ApiOperation(value = "상품평 등록 API", notes = "상품평 등록한다.")
   @PostMapping(value ="/auth/addGoodsAssessment", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiResponses(
   {@ApiResponse(
           code = 200, message = "상품평 등록 API", response = AssessmentProductRVO.class)
   })
   public RestResponse<?> addGoodsAssessment(
           @ModelAttribute("goodsAssessmentSave") GoodsAssessmentSaveSVO svo,
           @RequestPart(value = "goodsAssessmentfiles", required = false) List<MultipartFile> goodsAssessmentfiles
           ,HttpServletRequest request
   ) throws RestException, IOException {

       svo.setDpYn("Y");
       long gdasScr = svo.getGdasScr() > 0 ? svo.getGdasScr() : 0;
       svo.setGdasScr(gdasScr);
       long dlvGdasScr = svo.getDlvGdasScr() > 0 ? svo.getDlvGdasScr() : 0;
       svo.setDlvGdasScr(dlvGdasScr);

       svo.setDelYn("N");
       svo.setCstId(SessionUtil.getCstId());

       if(!StringUtil.equals(svo.getGdasClsfCd(), "10")){

           //상품평 비속어 포함 여부 체크 후 비속어 정보 반환
           Map<String, Object> checkCnnResultMap = mypageService.chkBadWordGdasCnn(svo);
           if(checkCnnResultMap != null && checkCnnResultMap.get("word") != null && checkCnnResultMap.get("word") != "") {
        	   return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "badWord:"+checkCnnResultMap.get("word")+":"+checkCnnResultMap.get("startIdx")+":"+checkCnnResultMap.get("endIdx"));
           }

           if(!goodsAssessmentfiles.isEmpty() && goodsAssessmentfiles != null) {
               List<GoodsAssessmentImageDetailSaveSVO> goodsFiles = new ArrayList<GoodsAssessmentImageDetailSaveSVO>();
               GoodsAssessmentImageDetailSaveSVO fileSvo = new GoodsAssessmentImageDetailSaveSVO();
               int i = 0;
               for(MultipartFile file : goodsAssessmentfiles) {
                   if(file.getSize()<1) {
                       continue;
                   }
                   FileStorageEntity fileEntity = fileService.storeFile(file);
                   fileSvo.setImgExtsNm(fileEntity.getFileExtension());
                   fileSvo.setImgUrlAddr(fileEntity.getUploadUrlAddress()+"/"+fileEntity.getFileName()+"."+fileEntity.getFileExtension());
                   fileSvo.setImgFile(file);
                   goodsFiles.add(i, fileSvo);
                   svo.setGoodsAssessmentImageDetailList(goodsFiles);
                   i++;
                   fileSvo = new GoodsAssessmentImageDetailSaveSVO();
               }
           }
       }

       RestResponse<?> res = mypageService.addGoodsAssessment(svo);
       if(StringUtil.equals(HttpStatus.BAD_REQUEST.toString(), res.getResultCode())){
           return new RestResponse<>(res, HttpStatus.BAD_REQUEST, messageSource);
       }else{
           return new RestResponse<>(res, HttpStatus.OK, messageSource);
       }
   }

   @ApiOperation(
           value = "상품평 삭제",
           notes = "상품평을 삭제합니다.",
           response = String.class
   )
   @PostMapping("/auth/delGoodsAssessment")
   @ApiResponses({
           @ApiResponse(code = 200, message = "처리결과 메시지", response = String.class)
   })
   public RestResponse<?> delGoodsAssessment(@RequestBody GoodsAssessmentRemoveSVO svo) throws RestException{
       svo.setInstMdaTpCd("002");
       svo.setCstId(SessionUtil.getCstId());
       return mypageService.delGoodsAssessment(svo);
   }

    @ApiOperation(value = "상품평 수정 API", notes = "상품평을 수정한다.")
    @PostMapping(value = "/auth/updateGoodsAssessment", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품평 수정 API")
    })
   @ResponseBody
    public RestResponse<?> updateGoodsAssessment(
            @ModelAttribute("goodsAssessmentSave") GoodsAssessmentModifySVO svo,
            @RequestPart(value = "goodsAssessmentfiles", required = false) List<MultipartFile> goodsAssessmentfiles,
            @RequestParam(value = "deleteImgNo", required = false) String[] deleteImgNo, // 삭제할 이미지 번호
            @RequestParam(value = "deleteImgAddr", required = false) String[] deleteImgAddr, // 삭제할 이미지 주소
            HttpServletRequest request
    ) throws RestException, IOException {

	   GoodsAssessmentSaveSVO chkSvo = new GoodsAssessmentSaveSVO();
       // KSHOPSR-7676 [보안성검토] 다른 사용자 1:1 문의 내역 수정이 가능한 취약점 개선
       try {
           GoodsAssessmentSVO goodsSVO = new GoodsAssessmentSVO();
           goodsSVO.setPrdId(svo.getPrdId());
           goodsSVO.setGdasNo(svo.getGdasNo());
           goodsSVO.setMdaTpCd("005");
           GoodsAssessmentRVO goodsRVO = mypageService.updateGoodsAssessmentForm(goodsSVO);
            if (goodsRVO == null) {
    //				String sessionCstId = SessionUtil.getCstId();
    //				if(!sessionCstId.equals(goodsRVO.getCstId())) {
    //					LOG.debug("sessionCstId 상실 sessionCstId : " + sessionCstId + ", goodsRVO.getCstId() : " + goodsRVO.getCstId());
    //					return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "상품평정보가 존재하지 않습니다.");
    //				}
                return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "상품평정보가 존재하지 않습니다.");
            }

		} catch (RestException e) {
			return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "상품평정보가 조회에 실패하였습니다.");
		}

       svo.setCstId(SessionUtil.getCstId());
       svo.setGdasWrtgPntmTpCd(svo.getGdasWrtgPntmTpCd());
       svo.setDelYn("N");
       svo.setDpYn("Y");
       svo.setInstprId(SessionUtil.getCstWebId());
       svo.setMdfprId(SessionUtil.getCstWebId());

        if (svo.getProductEvaluationItemList() != null && !svo.getProductEvaluationItemList().isEmpty()) {
            List<ProductEvaluationItemSVO> productEvalItemDetailList = svo.getProductEvaluationItemList();
            svo.setProductEvaluationItemList(productEvalItemDetailList);
        }

        if(!StringUtil.equals(svo.getGdasClsfCd(), "10")){
           chkSvo.setGdasCnn(svo.getGdasCnn());
           
         //상품평 비속어 포함 여부 체크 후 비속어 정보 반환
           Map<String, Object> checkCnnResultMap = mypageService.chkBadWordGdasCnn(chkSvo);
           if(checkCnnResultMap != null && checkCnnResultMap.get("word") != null && checkCnnResultMap.get("word") != "") {
        	   return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "badWord:"+checkCnnResultMap.get("word")+":"+checkCnnResultMap.get("startIdx")+":"+checkCnnResultMap.get("endIdx"));
           }
            if (deleteImgNo != null && deleteImgAddr != null) {
                List<GoodsAssessmentImageDetailSaveSVO> delFileSvo = new ArrayList<>();
                for (int i = 0; i < deleteImgNo.length; i++) {
                    fileService.deleteFile(uploadImagePath + "/" + deleteImgAddr[i]); // 이미지 삭제 처리
                    GoodsAssessmentImageDetailSaveSVO delSvo = new GoodsAssessmentImageDetailSaveSVO();
                    delSvo.setGdasImgNo(deleteImgNo[i]);
                    delFileSvo.add(delSvo);
                }
                svo.setDeleteGdasImageList(delFileSvo); // 삭제된 이미지 정보 설정
            }

            // 새로운 이미지 업로드 처리
            if (!goodsAssessmentfiles.isEmpty()) {
                List<GoodsAssessmentImageDetailSaveSVO> goodsFiles = new ArrayList<>();
                int i = 0;
                for (MultipartFile file : goodsAssessmentfiles) {
                    if (file.getSize() < 1) {
                        continue;
                    }
                    FileStorageEntity fileEntity = fileService.storeFile(file);
                    GoodsAssessmentImageDetailSaveSVO fileSvo = new GoodsAssessmentImageDetailSaveSVO();
                    fileSvo.setImgExtsNm(fileEntity.getFileExtension());
                    fileSvo.setImgUrlAddr(fileEntity.getUploadUrlAddress() + "/" + fileEntity.getFileName() + "." + fileEntity.getFileExtension());
                    fileSvo.setImgFile(file);
                    goodsFiles.add(i, fileSvo);
                    i++;
                }
                svo.setGoodsAssessmentImageDetailList(goodsFiles); // 새로운 이미지 정보 추가
            }
       }
       return mypageService.updateGoodsAssessment(svo);
   }

   /*환불계좌 조회*/
   @ApiOperation(value = "환불계좌 조회", notes = "환불 계좌를 조회합니다.")
   @RequestMapping(value = "/getRefundAccountList")
   @ApiResponses({@ApiResponse(code = 200, message = "환불계좌목록")})
   @ResponseBody
   @MaskResponse
   public RestResponse<?> getRefundAccountList(@RequestBody RefundAccountSVO svo) throws ViewException{
       CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
        if (svo.getCstId() == null || "".equals(svo.getCstId())) {
            svo.setCstId(SessionUtil.getCstId());
        }

       PagingVO<RefundAccountRVO> refundAccountList = mypageService.getRefundAccountList(svo);

       if(refundAccountList != null && refundAccountList.getList() != null) {
    	   for(RefundAccountRVO rvo : refundAccountList.getList()) {
    		   rvo.setMaskAcnNo(StringUtil.getMaskingAccNum(rvo.getAcnNo()));
    	   }
       }

       List<PgBankCodeVO> bankList = mypageService.getBankList();

       // 환불계좌 마스킹처리
//       if (refundAccountList.getList() != null) {
//    	   refundAccountList.setList(mypageService.refundAccountMasking(refundAccountList.getList()));
//       }

       mav.addObject("refundAccountList", refundAccountList);
       mav.addObject("bankList", bankList);
       return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
   }

   /*환불계좌 더보기 조회*/
    @ApiOperation(value = "환불계좌 더보기 조회", notes = "환불계좌 더보기를 조회합니다.")
   @RequestMapping(value = "/refundAccountMoreList")
    @ApiResponses({@ApiResponse(code = 200, message = "환불계좌 더보기")})
   @ResponseBody
   public RestResponse<?> getRefundAccountMoreList(@RequestBody RefundAccountSVO svo) throws ViewException{
       checkLogin();

       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/viewMore/refundAccountList");
       svo.setCstId(SessionUtil.getCstId());
       svo.setRowsPerList(10);
       svo.setRowsPerPage(10);
       PagingVO<RefundAccountRVO> refundAccountList = mypageService.getRefundAccountList(svo);

       if(refundAccountList != null && refundAccountList.getList() != null) {
     	   for(RefundAccountRVO rvo : refundAccountList.getList()) {
     		   rvo.setAcnNo(StringUtil.getMaskingAccNum(rvo.getAcnNo()));
     	   }
       }

       mav.addObject("refundAccountList", refundAccountList);
       List<PgBankCodeVO> bankList = mypageService.getBankList();
       mav.addObject("bankList", bankList);
       return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
   }

   /*환불계좌 등록*/
    @ApiOperation(value = "환불계좌 등록", notes = "환불계좌를 등록합니다.")
   @RequestMapping(value = "/addRefundAccount")
    @ApiResponses({@ApiResponse(code = 200, message = "환불계좌 등록")})
   @ResponseBody
   public RestResponse<?> addRefundAccount(@RequestBody RefundAccountSaveSVO svo) throws RestException{
       checkLogin();

	   String cstNm = "";
	   if (SessionUtil.getCstId() != null) {    //2020.07.23
           svo.setCstId(SessionUtil.getCstId());
           cstNm = SessionUtil.getCstNm();
       }
	   
	   // 환불계좌 등록시 계좌 성명과 로그인한 사용자 성명 체크 추가
	   if(!StringUtils.isEmpty(cstNm)) {
		   if(!cstNm.equals(svo.getAcchNm())) {
		    	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "예금주명이 고객명과 일치하지 않습니다.");
		    }
	   }
	   
       CommonUtil.setMcSystemId(svo);
       return mypageService.addRefundAccount(svo);
   }

   @ApiOperation(value = "환불계좌 삭제", notes = "환불계좌를 삭제합니다.")
   @RequestMapping(value = "/delRefundAccount")
   @ApiResponses({@ApiResponse(code = 200, message = "환불계좌 삭제")})
   @ResponseBody
   public RestResponse<?> delRefundAccount(@RequestBody RefundAccountRemoveSVO svo) throws RestException{
       checkLogin();
       svo.setCstId(SessionUtil.getCstId());
       CommonUtil.setMcSystemId(svo);
       return mypageService.delRefundAccount(svo);
   }

   @ApiOperation(value = "환불계좌 수정 팝업", notes = "환불게좌 수정 팝업을 조회합니다.")
   @RequestMapping(value = "/updateRefundAccountPopup")
   @ApiResponses({@ApiResponse(code = 200, message = "환불계좌 수정 팝업")})
   @ResponseBody
   public RestResponse<?> updateRefundAccountPopup(@RequestBody RefundAccountSVO svo) throws ViewException{
       checkLogin();

       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/refundAccountPopup");
       if (SessionUtil.getCstId() != null) {    //2020.03.23
           svo.setCstId(SessionUtil.getCstId());
       }
       svo.setCurrentPage(1);
       svo.setRowsPerList(1);
       svo.setRowsPerPage(1);
       PagingVO<RefundAccountRVO> refundAccountDetail = mypageService.getRefundAccountList(svo);
       List<PgBankCodeVO> bankList = mypageService.getBankList();
       mav.addObject("refundAccountDetail", refundAccountDetail);
       mav.addObject("bankList", bankList);
       return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
   }

   @ApiOperation(value = "환불계좌 수정", notes = "환불계좌를 수정합니다.")
   @RequestMapping(value = "/updateRefundAccount")
   @ApiResponses({@ApiResponse(code = 200, message = "환불계좌 수정")})
   @ResponseBody
   public RestResponse<?> updateRefundAccount(@RequestBody RefundAccountSaveSVO svo) throws RestException{
       checkLogin();

	   String cstNm = "";
       svo.setCstId(SessionUtil.getCstId());
	   if (SessionUtil.getCstId() != null) {    //2020.07.23
		   svo.setCstId(SessionUtil.getCstId());
	       cstNm = SessionUtil.getCstNm();
	   }
	 	   
//	   // 환불계좌 등록시 계좌 성명과 로그인한 사용자 성명 체크 추가
//	   if(!StringUtils.isEmpty(cstNm)) {
//		   if(!cstNm.equals(svo.getAcchNm())) {
//		    	return new RestResponse<>(HttpStatus.BAD_REQUEST.toString(), "고객명과 예금주명이 일치해야 합니다.");
//		    }
//	   }
	   
       CommonUtil.setMcSystemId(svo);
       return mypageService.updateRefundAccount(svo);
   }

   @RequestMapping(value = "/returnOrderDeliveryInfo")
   @ResponseBody
   public ModelAndView returnOrderDeliveryInfo(@RequestBody ChangeDeliverySVO svo) throws ViewException{
       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/claimChangeDeliveryInfo");

       mav.addObject("changeDeliveryInfo", svo);
       return mav;
   }

   /* SNS 계정 연동 */
    @ApiOperation(value = "sns 계정 연동", notes = "sns 계정을 연동합니다.")
   @RequestMapping(value = "/auth/snsAccountLink")
    @ApiResponses({@ApiResponse(code = 200, message = "sns 계정 연동")})
   public RestResponse<?>  snsAccountLink(HttpServletRequest request,
           @RequestParam(value="alertSns", required=false, defaultValue="") String alertSns,
           @RequestParam(value="isPwdGuide", required=false, defaultValue="") String isPwdGuide
           ) throws ViewException {

       CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       CustomerSnsLinkSVO svo  = new CustomerSnsLinkSVO();

       try {
    	   String cstId = SessionUtil.getCstId();
    	   
           svo.setCstId(cstId);
           List<CustomerSnsLinkRVO>  rvos = snsAuthService.getSocialInfoById(svo);
           
           mav.addObject("snsLinkKakao", "N");
           mav.addObject("snsLinkNaver", "N");
           mav.addObject("snsLinkFB", "N");
           mav.addObject("snsLinkApple", "N");
           mav.addObject("alertSns", alertSns);
           mav.addObject("isPwdGuide", isPwdGuide);
           mav.addObject("linkAppCard", "N");

           //최초가입수단
           mav.addObject("firstSignup", "");

           if (rvos != null && rvos.size() > 0) {
               for (CustomerSnsLinkRVO rvo : rvos) {
                   switch (rvo.getSnsTpCd()) {
                       case "01":
                           mav.addObject("snsLinkNaver", "Y");
                           mav.addObject("firstSignup", "".equals(mav.getModel().get("firstSignup")) ? "Y".equals(rvo.getSnsMmrJnYn()) ? "naver" : "" : mav.getModel().get("firstSignup"));
                           break;
                       case "02":
                           mav.addObject("snsLinkFB", "Y");
                           break;
                       case "03":
                           mav.addObject("snsLinkKakao", "Y");
                           mav.addObject("firstSignup", "".equals(mav.getModel().get("firstSignup")) ? "Y".equals(rvo.getSnsMmrJnYn()) ? "kakao" : "" : mav.getModel().get("firstSignup"));
                           break;
                       case "04":
                           mav.addObject("snsLinkApple", "Y");
                           mav.addObject("firstSignup", "".equals(mav.getModel().get("firstSignup")) ? "Y".equals(rvo.getSnsMmrJnYn()) ? "apple" : "" : mav.getModel().get("firstSignup"));
                           break;
                       case "05":
                           mav.addObject("linkAppCard", "Y");
                           mav.addObject("firstSignup", "".equals(mav.getModel().get("firstSignup")) ? "Y".equals(rvo.getSnsMmrJnYn()) ? "appcard" : "" : mav.getModel().get("firstSignup"));
                           break;
                       default: break;
                   }
               }
           }
           
       } catch (Exception e) {
           throw new ViewException(e.getMessage());
       }

       mav.setViewName("mc/mypage/snsAccountLink");

//       return mav;
       return new RestResponse<>(mav,  HttpStatus.OK, messageSource);

   }

   @RequestMapping(value = "/recentProductList")
   @ResponseBody
   public ModelAndView recentProductList() throws ViewException {
       CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

       mv.setViewName("mc/fragments/recentPrdPanel");
       return mv;
   }

   /*참여한 이벤트*/
   @RequestMapping(value = "/auth/entryEventList")
   public ModelAndView entryEventList(EntryEventSVO svo) throws ViewException{
       CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       mav.setViewName("mc/mypage/entryEvent");
       svo.setCstId(SessionUtil.getCstId());
       svo.setCurrentPage(1);
       svo.setRowsPerList(10);
       svo.setRowsPerPage(10);

       PagingVO<EntryEventRVO> entryEventList = mypageService.getEntryEventList(svo);
       mav.addObject("entryEventList", entryEventList);
       return mav;
   }

   /*참여한 이벤트 더보기 조회*/
   @RequestMapping(value = "/entryEventMoreList")
   @ResponseBody
   public ModelAndView entryEventMoreList(@RequestBody EntryEventSVO svo) throws ViewException{
       CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
       mav.setViewName("mc/mypage/viewMore/entryEventList");
       svo.setCstId(SessionUtil.getCstId());
       svo.setRowsPerList(10);
       svo.setRowsPerPage(10);

       PagingVO<EntryEventRVO> entryEventList = mypageService.getEntryEventList(svo);
       mav.addObject("entryEventList", entryEventList);
       return mav;
   }

   /**
    * 배송지 목록을 가져온다.
    *
    * @param orderVo
    * @return
    * @throws RestException
    */
   @RequestMapping(value = "/getMyDeliveryAddressList")
   public ModelAndView getMyDeliveryAddressList(@RequestBody CustomerDeliveryAddressSVO svo) throws ViewException {
       CustomModelAndView  mav     = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
       try {
           // KSHOPSR-4670 보안성검토 파라미터 위변조 취약점 대응
           svo.setCstId(SessionUtil.getCstId());

    	   mav.addObject("shpngList", mypageService.deliveryAddresstList(svo));
       } catch (Exception e) {
           throw new ViewException(e.getMessage());
       }

       mav.setViewName("mc/mypage/myDeliveryAddressList");

       return mav;
   }
   
   /**
    * @param customerDeliveryAddressDetailRemoveSVO
    * @return
    * @throws RestException
    */
   @ApiOperation(value = "배송지 정보를 가져온다.", notes = "배송지 정보를 가져온다.")
   @RequestMapping(value = "/getMyDeliveryAddressCount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
   @ApiResponses({
           @ApiResponse(code = 200, message = "배송지 정보를 가져온다.")
   })
   @ResponseBody
   public PagingVO<CustomerDeliveryAddressDetailRVO> getMyDeliveryAddressCount(@RequestBody CustomerDeliveryAddressSVO svo) throws RestException {
       return addressService.deliveryAddresstList(svo);
   }

   /**
    * 배송지 목록을 가져온다.
    *
    * @param orderVo
    * @return
    * @throws RestException
    */
   @RequestMapping(value = "/getMyDeliveryAddressListNew")
   public ModelAndView getMyDeliveryAddressList(@RequestBody CustomerDeliveryAddressSVO svo, HttpServletRequest request) throws ViewException {
	   CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

       try {
           // KSHOPSR-4670 보안성검토 파라미터 위변조 취약점 대응
           svo.setCstId(SessionUtil.getCstId());

    	   mav.addObject("safetyHdlvUseYn", svo.getSafetyHdlvUseYn());
    	   svo.setSafetyHdlvUseYn("");
    	   mav.addObject("shpngList",  addressService.deliveryAddresstList(svo));
       } catch (Exception e) {
    	   throw new ViewException(e.getMessage());
       }

       mav.setViewName("mc/mypage/myDeliveryAddressList");

       return mav;
   }

   /**
    * 배송지 추가 상세 정보를 가져온다.
    *
    * @param orderVo
    * @return
    * @throws RestException
    */
   @RequestMapping(value = "/getMyDeliveryAddressInsertDetail")
   public ModelAndView getShippingAddress(@RequestBody CustomerDeliveryAddressSVO customerDeliveryAddressSVO) throws ViewException {
       CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

       try {
           mv.addObject("shpngInfo", addressService.findBasicDeliveryAddressDetail(customerDeliveryAddressSVO));
       } catch (Exception e) {
           throw new ViewException(e.getMessage());
       }

       mv.setViewName("mc/mypage/myDeliveryAddressInsert");
       return mv;
   }

   /**
    * 배송지 수정 상세 정보를 가져온다.
    *
    * @param orderVo
    * @return
    * @throws RestException
    */
   @RequestMapping(value = "/getMyDeliveryAddressUpdateDetail")
   public ModelAndView getMyDeliveryAddressUpdateDetail(@RequestBody CustomerDeliveryAddressDetailSVO customerDeliveryAddressDetailSVO) throws ViewException, Exception {
       CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

       // 고객정보조회
       try{
	       if(!StringUtils.isEmpty(SessionUtil.getCstId()) && customerDeliveryAddressDetailSVO.getCstId().equals(SessionUtil.getCstId())) {
	       	   CustomerRVO cstInfo = customerService.searchCustomerByCstId(customerDeliveryAddressDetailSVO.getCstId());
	           if(null!=cstInfo) {
		           	LOG.info("배송지 리스트 cstId1 확인:"+ customerDeliveryAddressDetailSVO.getCstId());
		           	LOG.info("배송지 리스트 cstId2 확인:"+ cstInfo.getCustId());
		           	if(!customerDeliveryAddressDetailSVO.getCstId().equals(cstInfo.getCustId())) {
		           		mv.addObject("shpngInfo", null);
		           	}else {
		               try {
		            	   mv.addObject("shpngInfo", addressService.findDeliveryAddressDetail(customerDeliveryAddressDetailSVO));
		               } catch (Exception e) {
		            	   mv.addObject("shpngInfo", null);
		               }            		
		           	}
				}else {
					mv.addObject("shpngInfo", null);
				}
	       }else {
	    	   mv.addObject("shpngInfo", null);
	       }   
       }catch(Exception e){
	       	mv.addObject("shpngInfo", null);
       }
       
       mv.setViewName("mc/mypage/myDeliveryAddressUpdate");
       return mv;
   }
   
   /*2021.04.14 고객등급제 멤버십*/
   @RequestMapping(value = "/auth/membership")
   public ModelAndView membershipDetail(HttpServletRequest request) throws ViewException, RestException {
	   CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());
	   
	   mav.setViewName("mc/mypage/membership");
	   CustomerSVO svo = new CustomerSVO();
	   svo.setCstId(SessionUtil.getCstId());
	   svo.setStdYymmYn("TM");//당월등급 조회
   	
	   CustomerRVO rvo = customerService.searchCstLevel(svo);

	   if(rvo.getDdlBgnYymm() != null) {
		   rvo.setDdlBgnYymm(rvo.getDdlBgnYymm().substring(0,4) +"." +rvo.getDdlBgnYymm().substring(4,6)+".21");
	   }
	   if(rvo.getDdlClYymm() != null) {
		   rvo.setDdlClYymm(rvo.getDdlClYymm().substring(0,4) +"." +rvo.getDdlClYymm().substring(4,6)+".20");
	   }
	   mav.addObject("customer", rvo);
	   mav.addObject("spdpId", spdpId);
	   
	   rvo = customerService.searchFrcCstLevel(svo);
	   mav.addObject("customerfrc", rvo);

	   return mav;
   }
   
   @GetMapping(value = "/tvshoppingListForActionBar")
   public ModelAndView tvshoppingListForActionBar(@RequestParam(name = "dateValue") String dateValue, HttpServletRequest request) throws ViewException {
       CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, null);
       
       // 방송편성 조회
       TvshoppingScheduleSVO svo = new TvshoppingScheduleSVO();
       svo.setSearchDate(dateValue);
       svo.setClientMediaType("MC");
       if(!StringUtil.isEmpty(SessionUtil.getCstId())) {
           svo.setCstId(SessionUtil.getCstId());
       }
       if(!StringUtil.isEmpty(SessionUtil.getCstClsfCd())) {
           svo.setSessionCstClsfCd(SessionUtil.getCstClsfCd());
       } else {
           svo.setSessionCstClsfCd("001");
       }
       svo.setCurrentPage(1);
       svo.setRowsPerList(10);
       svo.setRowsPerPage(1);
       
       PagingVO<TvshoppingScheduleWithProductRVO> tvshoppingList = mypageService.getTvshoppingScheduleListForActionBar(svo);
       mv.addObject("broadcastListForAB", tvshoppingList);
       
       mv.addObject("currentTime", System.currentTimeMillis());
       mv.addObject("deviceDetail", DeviceUtil.getDeviceDetail(request));
       //mv.addObject("type", "tvshopping");
       mv.setViewName("mc/fragments/actionBarOnAirPopupMain");
       
       return mv;
   }
   
   @RequestMapping(value = "/onAirTvShoppingProductList")
   public ModelAndView onAirTvShoppingProductList(@RequestParam(name = "brdSchdId") String brdSchdId, HttpServletRequest request) throws ViewException {
       CustomModelAndView mv = new CustomModelAndView(checkLogin(), staticUrlManager, null);
       
       
       List<ProductSummaryRVO> productList = mypageService.onAirTvShoppingProductList(brdSchdId);
       mv.addObject("productList", productList);
       mv.addObject("brdSchdId", brdSchdId);
       
       mv.addObject("currentTime", System.currentTimeMillis());
       mv.addObject("deviceDetail", DeviceUtil.getDeviceDetail(request));
       //mv.addObject("type", "tvshopping");
       mv.setViewName("mc/fragments/actionBarOnAirProductPopupMain");
       
       return mv;
   }


   @ApiOperation(value = "방송알림 기획전시 정보 조회", notes = "방송알림 기획전시 정보 조회한다.")
   @PostMapping(value = "/auth/getSpecialplanDetailList")
   @ApiResponses({
           @ApiResponse(code = 200, message = "방송알림 기획전시 정보 조회한다.")
   })
   @ResponseBody
   public RestResponse<List<BroadcastNotificationRVO>> getSpecialplanDetailList(@RequestBody BroadcastNotificationDetailSVO broadcastNotificationDetailSVO) throws RestException {
       try {
           return mypageService.getSpecialplanDetailList(broadcastNotificationDetailSVO);
       }catch (Exception e) {
          return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "fail");
       }
   }

    @ApiOperation(value = "회원정보 조회", notes = "회원정보를 조회합니다.")
    @PostMapping(value = "/auth/searchCustomer")
    @ApiResponses({@ApiResponse(code = 200, message = "회원정보 조회")})
    @ResponseBody
    public RestResponse<CustomerRVO> searchCustomer(HttpServletRequest request) throws RestException {
        checkLogin();
        try {
            String webId = SessionUtil.getCstId();
            CustomerRVO rvo = customerService.searchCustomer(webId);
            CustomerRVO convertRvo = new CustomerRVO();
            // NKSHOPB2C-22526 [모의해킹] 6차 과도한 정보 노출 - 편성표>방송알림등록 리턴객체영역 수정
            convertRvo.setSmsReceiveYn(rvo.getSmsReceiveYn());
            convertRvo.setNghtSmsRcvYn(rvo.getNghtSmsRcvYn());

            return new RestResponse<>(convertRvo, HttpStatus.OK, messageSource);
        }catch (Exception e) {
            return new RestResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "fail");
        }
    }

    @ApiOperation(value = "연락처관리 그룹 조회", notes = "연락처관리 그룹 목록을 조회합니다.")
    @RequestMapping("/auth/addressGroupList")
    @ApiResponses({@ApiResponse(code = 200, message = "결과목록")})
    public RestResponse<?> addressGroupList(@RequestBody MobilePhoneAddressSVO svo) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        PagingVO<MobilePhoneAddressRVO> list;
        try {
            list = mypageService.selectCustomerAddressBookGroupList(svo);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        mav.addObject("groupList", list);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "연락처관리 그룹 등록, 수정", notes = "연락처관리 그룹을  등록, 수정합니다.")
    @RequestMapping(value = "/auth/addressGroupUpsert")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 그룹 등록, 수정")})
    @ResponseBody
    public RestResponse<?> addressGroupUpsert(@RequestBody List<MobilePhoneAddressSVO> svoList) throws RestException {
        checkLogin();
        String cstId = SessionUtil.getCstId();
        String cstWebId = SessionUtil.getCstWebId();
        for (MobilePhoneAddressSVO svo : svoList) {
            svo.setCstId(cstId);
            svo.setInstprId(cstWebId);
            svo.setMdfprId(cstWebId);
        }
        try {
            return mypageService.upsertCustomerAddressBookGroup(svoList);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }


    @ApiOperation(value = "연락처관리 그룹 삭제", notes = "연락처관리 그룹을  삭제합니다.")
    @RequestMapping(value = "/auth/addressGroupDelete")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 그룹 삭제")})
    @ResponseBody
    public RestResponse<?> addressGroupDelete(@RequestBody MobilePhoneAddressSVO svo) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        svo.setInstprId(SessionUtil.getCstWebId());
        svo.setMdfprId(SessionUtil.getCstWebId());
        try {
            return mypageService.deleteCustomerAddressBookGroup(svo);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @ApiOperation(value = "연락처관리 상세 조회", notes = "연락처관리 상세 목록을 조회합니다.")
    @RequestMapping("/auth/addressDetailList")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 상세")})
    public RestResponse<?> addressDetailList(@RequestBody MobilePhoneAddressSVO svo) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        PagingVO<MobilePhoneAddressRVO> list;
        try {
            list = mypageService.selectCustomerAddressBookDetailList(svo);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
        mav.addObject("detailList", list);
        return new RestResponse<>(mav.getModel(), HttpStatus.OK, messageSource);
    }

    @ApiOperation(value = "연락처관리 그룹 등록/수정", notes = "연락처관리 그룹을  등록/수정합니다.")
    @PostMapping("/auth/addressDetailInsert")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 그룹 등록, 수정")})
    public RestResponse<?> addressDetailInsert(@RequestBody List<MobilePhoneAddressSVO> svoList) throws RestException {
        checkLogin();

        String cstId = SessionUtil.getCstId();
        String cstWebId = SessionUtil.getCstWebId();
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        for (MobilePhoneAddressSVO svo : svoList) {
            svo.setCstId(cstId);
            svo.setInstprId(cstWebId);
            svo.setMdfprId(cstWebId);
        }
        try {
            return mypageService.insertCustomerAddressBookDetail(svoList);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @ApiOperation(value = "연락처관리 상세 수정", notes = "연락처관리 상세를 수정합니다.")
    @RequestMapping(value = "/auth/addressDetailUpdate")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 상세 수정")})
    @ResponseBody
    public RestResponse<?> addressDetailUpdate(@RequestBody List<MobilePhoneAddressSVO> svoList) throws RestException {
        checkLogin();
        String cstId = SessionUtil.getCstId();
        String cstWebId = SessionUtil.getCstWebId();
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        for (MobilePhoneAddressSVO svo : svoList) {
            svo.setCstId(cstId);
            svo.setInstprId(cstWebId);
            svo.setMdfprId(cstWebId);
        }
        try {
            return mypageService.updateCustomerAddressBookDetail(svoList);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }

    }

    @ApiOperation(value = "연락처관리 상세 삭제", notes = "연락처관리 상세를 삭제합니다.")
    @RequestMapping(value = "/auth/addressDetailDelete")
    @ApiResponses({@ApiResponse(code = 200, message = "연락처관리 상세 삭제")})
    @ResponseBody
    public RestResponse<?> addressDetailDelete(@RequestBody List<MobilePhoneAddressSVO> svoList) throws RestException {
        checkLogin();
        String cstId = SessionUtil.getCstId();
        String cstWebId = SessionUtil.getCstWebId();
        CustomModelAndView mav = new CustomModelAndView(staticUrlManager);
        for (MobilePhoneAddressSVO svo : svoList) {
            svo.setCstId(cstId);
            svo.setInstprId(cstWebId);
            svo.setMdfprId(cstWebId);
        }
        try {
            return mypageService.deleteCustomerAddressBookDetail(svoList);
        } catch (Exception e) {
            throw new RestException(e.getMessage());
        }
    }

    @ApiOperation(value = "상품평 적립 대상 프로모션 조회", notes = "상품평 적립 대상 프로모션 조회한다.")
    @PostMapping(value = "/auth/provideGdasPoint")
    @ApiResponses({
            @ApiResponse(code = 200, message = "상품평 적립 대상 프로모션 조회한다.")
    })
    @ResponseBody
    public RestResponse<?> provideGdasPoint(@RequestBody SavePointInfoSVO svo, HttpServletRequest request, @RequestHeader(value = HEADER_CURRENT_CHANNEL, required = false) String channel) throws RestException {
        checkLogin();
        svo.setCstId(SessionUtil.getCstId());
        svo.setEmYn(SessionUtil.getEmYn());
        svo.setCstGdTpCd(SessionUtil.getCstGdTpCd());
        svo.setServiceChannel(channel);
        svo.setAppKind(DeviceUtil.getAppKind(request));
        svo.setDeviceType(DeviceUtil.getDeviceDetail(request));
        return mypageService.provideGdasPoint(svo);
    }

    @ApiOperation(value = "멤버십페이지 로드", notes = "멤버십페이지 화면을 로드합니다.")
    @RequestMapping(value = "/auth/memberShip")
    @ApiResponses({@ApiResponse(code = 200, message = "멤버십페이지")})
    public RestResponse<?> memberShip(HttpServletRequest request) throws ViewException, RestException {

        CustomModelAndView mav = new CustomModelAndView(checkLogin(), staticUrlManager, getMCBasicInfo());

        /* 고객 등급 */
        CustomerSVO FrcCustSvo = new CustomerSVO();
        FrcCustSvo.setCstId(SessionUtil.getCstId());
        EMCMemberRVO memberRVO = new EMCMemberRVO();
        CustomerRVO FrcCustRvo = customerService.searchFrcCstLevel(FrcCustSvo);
        if(FrcCustRvo != null) {
            memberRVO.setFrcCustLevelTpCd(FrcCustRvo.getFrcCustLevelTpCd());
            memberRVO.setFrcCustLevelTpNm(FrcCustRvo.getFrcCustLevelTpNm());
            memberRVO.setFrcReqNordAmt((FrcCustRvo.getFrcReqNordAmt() != null )?FrcCustRvo.getFrcReqNordAmt(): BigDecimal.ZERO);
            memberRVO.setFrcReqNordQty(FrcCustRvo.getFrcReqNordQty());
            memberRVO.setAchvCustLevelTpNm(FrcCustRvo.getAchvCustLevelTpNm());
        }
        mav.addObject("memberRVO", memberRVO);

        /* 전시공통정보 배너 조회 */
        RestResponse<CommInfoRVO> commInfo;
        commInfo = customerService.commInfoDetail("IMGS","IMGS_BNR","imgGradeBnr");

        mav.addObject("commInfo", commInfo);

        RestResponse<CustomerOrdRcntRcrdRVO> recentOrdRcntRvo = customerService.getRecentOrderPerformance(SessionUtil.getCstId());

        if(recentOrdRcntRvo.getResultCode().equals("200")) {
            mav.addObject("recentOrdRcntList", recentOrdRcntRvo.getDataList());
        }

        return new RestResponse<>(mav,  HttpStatus.OK, messageSource);
    }
}