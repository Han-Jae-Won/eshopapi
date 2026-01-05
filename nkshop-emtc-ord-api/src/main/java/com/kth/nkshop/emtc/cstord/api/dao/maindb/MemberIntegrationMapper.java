package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailAddSVO;
import com.kth.nkshop.emtc.domain.cst.address.CustomerDeliveryAddressDetailRVO;
import com.kth.nkshop.emtc.domain.cst.customer.CustomerBzetInfo;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountRVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.RefundAccountSaveSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.mobilePhoneAddress.MobilePhoneAddressSVO;
import com.kth.nkshop.emtc.domain.cst.mypage.myinfo.CustomerInfoUpdateSVO;
import com.kth.nkshop.emtc.domain.dsp.board.PersonalInquirySaveSVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
@Repository
public interface MemberIntegrationMapper {

    List<Map<String, Object>> selectOrdCstDlgcstId(Map<String, Object> paramData);

    Map<String, Object> selectOrdCstDWebTvYn(Map<String, Object> paramData);

    void updateDupId(Map<String, Object> paramData);

    void updateOrdCstDlvAddrDPslInfo(Map<String, Object> paramData);

    void updateOrdCstMPslInfo(Map<String, Object> paramData);

    void updateIpinCiNo(Map<String, Object> paramData);

    void updateOrdCstDlvAddrD02(Map<String, Object> paramData);                // 고객통합시, 		기본주소여부업데이트(==> 'N')

    void updateAllBzetCstClDtm(Map<String, Object> paramMap);

    void updateOrdCstDWebMMrIdUseYn(Map<String, Object> paramData);

    void updateOrdCstDWebMMrInfo(Map<String, Object> paramData);        // 통합회원의 EMC회원정보(흡수회원 -> 대표회원 이관처리)

    void updateOrdCstDWebMMrInstDtm(Map<String, Object> paramData);        // 흡수웹회원이 n명일 경우, 등록일시는 최초등록일시로 update

    void updateOrdCstDMblTelLgnJnDtm(Map<String, Object> paramData);    // 흡수웹회원이 n명일 경우, 등록일시는 최초등록일시로 update

    void updateOrdCstDMblTelLgnYn(Map<String, Object> paramData);        // 모바일간편로그인업데이트

    void updateOrdCstDMblTelLgnInfo(Map<String, Object> paramData);        // 통합회원의 모바일간편로그인정보(흡수회원 -> 대표회원 이관처리)

    void updateOrdCstMDlgCstId(Map<String, Object> paramData);

    void updateOrdCstEtcD(Map<String, Object> paramData);

    // 통합이력 저장
    void insertOrdCstIntgH(Map<String, Object> paramData);

    void insertOrdCstUmmrIntgH(Map<String, Object> paramData);

    void insertOrdCstGftsIntgH(Map<String, Object> paramData);

    void saveOrdCstCnncH(Map<String, Object> paramData);

    // 2019.12.06 Update by SoO EMC회원 통합시, 체크사항들
    Map<String, Object> selectCntWebMmrInfo(Map<String, Object> paramData);    // 통합고객의 웹회원정보

    Map<String, Object> selectCntMblTelLgnUseY(Map<String, Object> paramData);    // 통합고객의 모바일로그인정보

    Map<String, Object> selectDrmnGdTpCd(Map<String, Object> paramData);        // 통합고객의 휴면등급

    void updateOrdCstOrdPrstS(Map<String, Object> paramData);

    void insertEmcCstSnsLinkX(Map<String, Object> paramData);          //SNS연동정보 이관처리(흡수회원 -> 대표회원 이관처리)

    void updateEmcCstSnsLinkX(Map<String, Object> paramData);          //SNS연동정보 이관처리(흡수회원 -> 대표회원 이관처리)

    void insertOrdCstTcM(Map<String, Object> paramData);          //흡수회원의 셋탑박스정보를 대표회원으로 이관

    void updateOrdCstTcM(Map<String, Object> paramData);          //흡수회원의 셋탑박스정보 통합에 의한 탈퇴처리

    Map<String, Object> selectOrdCstTcM(Map<String, Object> paramData);

    void updateOrdCstDTvMmrInfo(Map<String, Object> paramData);   //통합회원의 TV회원정보(흡수회원 -> 대표회원 이관처리)

    void updateOrdCstDTvMmrJnDtm(Map<String, Object> paramData);  //통합회원의 TV회원가입일자반영

    void updateOrdCstEtcDCstPstnCd(Map<String, Object> paramData);  //통합에 의한 고객지위분류코드 수정

    void updateOrdCstDExempInfo(Map<String, Object> paramData);        // 통합회원의 임직원여부및관련정보반영(흡수회원 -> 대표회원 이관처리)

    void updateAllBzetCstGdD(Map<String, Object> paramData);        // 제휴업체정보 이관처리(흡수회원 -> 대표회원 이관처리)

    void updateDupCrtfPhoneNo(Map<String, Object> paramData);       // 중복 인증전화번호 삭제

    CustomerBzetInfo selectOrdCstLinkBzetCdM(Map<String, Object> paramData);    // 제휴업체 정보 조회

    int insertBzetCstInfo(Map<String, Object> paramData);                      // 제휴연동정보 조회

    int updateCrtfPhoneNo(Map<String, Object> paramData);   // 인증전화번호 갱신

    int insertCustomerAddressBookGroup(MobilePhoneAddressSVO svo) throws RestException;

    int insertCustomerAddressBookDetail(@Param("cstId") String cstId, @Param("addrDtlList") List<MobilePhoneAddressSVO> addrsDtlList) throws RestException;

    String getSrIdSequenceNo();

    void insertPersonalInquiryMaster(PersonalInquirySaveSVO svo);

    void insertPersonalInquiryDetail(PersonalInquirySaveSVO svo);

    List<RefundAccountRVO> selectRefundAccount(RefundAccountSVO svo);

    int insertRefundAccount(RefundAccountSaveSVO svo);

    int deleteRefundAccount(String cstId);

    int updateCustomerEtc(CustomerInfoUpdateSVO cstInfoUpdateSVO);

    int selectIntegratedMemberCnt(String gftsCstId);

    List<CustomerDeliveryAddressDetailRVO> selectDeliveryAddresstList(String cstId);

    int insertDeliveryAddresstDetail(CustomerDeliveryAddressDetailAddSVO svo);

    int updateAddrBscUseYn(CustomerDeliveryAddressDetailAddSVO svo);

    String selectRecentlyDeliveryAddressId(String dlgCstid);
}