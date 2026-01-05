/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.service.impl;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceAddressMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceMemberMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceAddressService;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;
import com.kth.nkshop.emtc.domain.alliance.AllianceAddrZipRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceModifyAddrRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchAddrRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchAddrSVO;
import com.kth.nkshop.emtc.domain.cst.address.AllianceModifyAddrSVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 10.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 10.    seo9093        최초작성
 *      </pre>
 */
@Service
public class AllianceAddressServiceImpl implements AllianceAddressService {
    /* Logger */
    private static final Logger logger = LoggerFactory.getLogger(AllianceAddressService.class);
    
    @Autowired
    private AllianceAddressMapper addressMapper;
    
    @Autowired
    private AllianceOrderMapper orderMapper;

    @Autowired
    private AllianceCsService csService;
    
    @Autowired
    private AllianceMemberMapper memberMapper;
    
    @Override
    public AllianceSearchAddrRVO getReceiverAddress(String ordId, String prdId, String untPrdId, String gu) throws RestException {
        AllianceSearchAddrRVO rvo = new AllianceSearchAddrRVO();

        try {
            AllianceSearchAddrSVO allianceSearchAddrSVO = new AllianceSearchAddrSVO();
            allianceSearchAddrSVO.setOrdId(ordId);
            allianceSearchAddrSVO.setPrdId(prdId);
            allianceSearchAddrSVO.setUntPrdId(untPrdId);
            /* 2020.03.10 조회 조건에 운송장유형코드 추가 */
            allianceSearchAddrSVO.setGu(gu);
            
            rvo = addressMapper.getAllianceDlvInfo(allianceSearchAddrSVO);
            
            if(!CommonUtil.nvl(rvo).contentEquals("")) {
                // 배송 관련 정보가 없어도 실패는 아니므로...
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("고객의 배송지 정보 조회에 성공하였습니다.");
                
                if(CommonUtil.nvl(rvo.getSlipGb()).contentEquals("")) {
                    rvo.setSlipGb("");
                }
                if(CommonUtil.nvl(rvo.getSlipName()).contentEquals("")) {
                    rvo.setSlipName("");
                }
                if(CommonUtil.nvl(rvo.getSlipNo()).contentEquals("")) {
                    rvo.setSlipNo("");
                }
                if(CommonUtil.nvl(rvo.getDelyGb()).contentEquals("")) {
                    rvo.setDelyGb("");
                }
                if(CommonUtil.nvl(rvo.getDelyType()).contentEquals("")) {
                    rvo.setDelyType("");
                }
            } else {
                rvo = new AllianceSearchAddrRVO();
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("고객의 배송지 정보가 없습니다.");
            }
        } catch(Exception e) {
            rvo = new AllianceSearchAddrRVO();
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("고객의 배송지 정보를 조회하는 과정에서 오류가 발생되었습니다. - " + e.toString());
        }

        return rvo;
    }
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceModifyAddrRVO updateReceiverAddress(String ordId, AllianceModifyAddrSVO allianceModifyAddrSVO, HttpServletRequest req) throws RestException {
        AllianceModifyAddrRVO rvo = new AllianceModifyAddrRVO();
        // 배송지 변경은 기본적으로 원래 배송지를 사용안함으로 변경하고 새로 입력하는 것임
        String mediaType = CodeConstants.CODE_CUSTOMER_MEDIATYPE;

        // 1. orderNo로 고객번호 조회
        String cstId = "";

        try {
            String errMsg = validationCheck(allianceModifyAddrSVO);
            
            //필수 파라미터 체크
            if(!CommonUtil.nvl(errMsg).contentEquals("")) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage(errMsg);
                return rvo;
            }

            cstId = orderMapper.getCustNoForOrderNo(ordId);
            
            if(!CommonUtil.nvl(cstId).contentEquals("")) {

                String addr = allianceModifyAddrSVO.getAddr1();
                String postNo = allianceModifyAddrSVO.getPostNo().replaceAll("[^0-9]", "").trim();
                String alliance = allianceModifyAddrSVO.getAlliance();
                String cngNm = allianceModifyAddrSVO.getName();
                String addr2 = allianceModifyAddrSVO.getAddr2();
                String addr3 = allianceModifyAddrSVO.getAddr3();
                String telNum = allianceModifyAddrSVO.getPhoneNo1() + allianceModifyAddrSVO.getPhoneNo2() + allianceModifyAddrSVO.getPhoneNo3();

                Map<String, Object> toBeAddrData = new HashMap<String, Object>();
                
                toBeAddrData.put("ORD_ID", ordId);
                toBeAddrData.put("WHL_ADDR", addr);
                toBeAddrData.put("CNG_NM", cngNm);
                toBeAddrData.put("CNG_TELNO", telNum);
                
                Map<String, Object> getAddrDataInfo = addressMapper.getAddressCheck(toBeAddrData);
                
                if(getAddrDataInfo != null && getAddrDataInfo.size() > 0) {
                    
                    String code = getAddrDataInfo.get("CODE").toString(); //주문 상태 코드
                    String oldCngNm = getAddrDataInfo.get("CNG_NM").toString(); //받는사람 이름
                    String changeYn = getAddrDataInfo.get("CHANGE_YN").toString(); //주소 변경 여부
                    
                    if(changeYn.equals("Y")) { //동일한 주소(변경 불필요)
                        rvo.setCode("200");
                        rvo.setResult("success");
                        rvo.setMessage("이미 등록된 주소와 동일한 주소입니다.");
                        return rvo;
                    }else if(code.equals("25")||code.equals("30")||code.equals("40")||code.equals("80")) { //변경 불가능한 상태

                        String msg = convertingAddressMsg(getAddrDataInfo, allianceModifyAddrSVO); //getAddrDataInfo : 변경전, allianceModifyAddrSVO :변경 후 주소
                        
                        String csCode = allianceAddrCs(alliance);
                        
                        if(CommonUtil.nvl(csCode).contentEquals("")) {
                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage("제휴사 cs코드가 매핑되지 않았습니다. 주소변경  api 소스에서 cs코드 매핑 진행해주세요.");
                            return rvo;
                        }
                        
                        AllianceSaveCsSVO csVo = new AllianceSaveCsSVO();
                        csVo.setChangeContent(msg);
                        csVo.setOrdMdaTpCd(alliance);
                        
                        csService.insertCsInfo(ordId, cstId, csCode, "", null, csVo, req);
                        
                        rvo.setCode("514");
                        rvo.setResult("fail");
                        rvo.setMessage(msg);
                        return rvo;
                    }
                    
                    //이름이 없는 경우 등록되어 있는 이름으로 세팅
                    if(CommonUtil.nvl(allianceModifyAddrSVO.getName()).contentEquals("")) {
                        cngNm = oldCngNm;
                    }
    
                    AllianceAddrZipRVO addressMap = new AllianceAddrZipRVO();
    
                    // 2. 신규 배송지 정보를  입력 처리
                    // receiverSeq값 가져오기
                    String dlvAddrSeq = "";

                    try {
                        dlvAddrSeq = memberMapper.getReceiverSeq(cstId);

                        if(CommonUtil.nvl(dlvAddrSeq).contentEquals("")) {
                            rvo.setCode("204");
                            rvo.setResult("fail");
                            rvo.setMessage("배송지 seq값이 없습니다.");
                            return rvo;
                        }
                    } catch(Exception re) {
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("배송지 seq값을 가져오는 과정에서 오류가 발생되었습니다. - " + re.toString());
                        return rvo;
                    }

                    addressMap = memberMapper.getRecentPostSeqForPostNo(postNo);

                    if(!CommonUtil.nvl(addressMap).contentEquals("")) {
                        try {
                            Map<String, Object> insertAddrMap = new HashMap<String, Object>();

                            String postSeq = String.valueOf(addressMap.getZipNoSeq());

                            String postSeqAddr = "";
                            String detailAddr = "";

                            // 동주소와 상세주소가 들어있는(넘어온) 경우에는 넘어온 값을 그대로 집어넣는다.
                            if(!CommonUtil.nvl(addr2).contentEquals("") && !CommonUtil.nvl(addr3).contentEquals("")) {
                                postSeqAddr = addr2;
                                detailAddr = addr3;
                            }else{ // 지마켓의 경우에는 동주소와 상세주소가 넘어오지 않으므로 전체주소를 가지고 잘라서 넣어야한다. full_addr 만 제대로 집어넣으면 되므로 적당히 잘라서 넣으면된다.
                                // 다만 동주소가 너무 길면 SCM에 넘길 때 제대로 안넘어간 케이스가 있었으므로 동주소의 길이는 10자리로 고정시킨다. 상세주소(postSeqAddr)은 길어도 상관없다.
                                if(addr.length()>10){
                                    postSeqAddr = addr.substring(0, 10);
                                    detailAddr = addr.substring(10, addr.length());
                                }else{
                                    postSeqAddr = addr.substring(0, Math.round(addr.length()/2) );
                                    detailAddr = addr.substring(Math.round(addr.length()/2), addr.length());
                                }
                            }

                            insertAddrMap.put("cstId", cstId);
                            insertAddrMap.put("dlvAddrSeq", dlvAddrSeq);
                            insertAddrMap.put("cngNm", cngNm);
                            insertAddrMap.put("cngTelno", allianceModifyAddrSVO.getPhoneNo1() + allianceModifyAddrSVO.getPhoneNo2() + allianceModifyAddrSVO.getPhoneNo3());
                            insertAddrMap.put("cngArTelno", allianceModifyAddrSVO.getPhoneNo1());
                            insertAddrMap.put("cngTelofTelno", allianceModifyAddrSVO.getPhoneNo2());
                            insertAddrMap.put("cngEchTelno", allianceModifyAddrSVO.getPhoneNo3());
                            insertAddrMap.put("cngMblTelno", allianceModifyAddrSVO.getPhoneNo1() + allianceModifyAddrSVO.getPhoneNo2() + allianceModifyAddrSVO.getPhoneNo3());
                            insertAddrMap.put("cngMblIfyTelno", allianceModifyAddrSVO.getPhoneNo1());
                            insertAddrMap.put("cngMblTelofTelNo", allianceModifyAddrSVO.getPhoneNo2());
                            insertAddrMap.put("cngMblEchTelNo", allianceModifyAddrSVO.getPhoneNo3());
                            insertAddrMap.put("inputZipNo", postNo);
                            insertAddrMap.put("inputZipNoSeq", postSeq);
                            insertAddrMap.put("inputBscAddr", postSeqAddr);
                            if("".equals(allianceModifyAddrSVO.getBldName()) || null == allianceModifyAddrSVO.getBldName()) {
                                insertAddrMap.put("inputDtlAddr", detailAddr);
                            }else{
                                insertAddrMap.put("inputDtlAddr", "(" + allianceModifyAddrSVO.getBldName() + ")" + detailAddr);
                            }
                            insertAddrMap.put("zipNo", postNo);
                            insertAddrMap.put("whlAddr", allianceModifyAddrSVO.getAddr1());
                            insertAddrMap.put("dlvBscAddr", postSeqAddr);
                            insertAddrMap.put("dlvDtlAddr", detailAddr);
                            insertAddrMap.put("instprId", mediaType);
                            insertAddrMap.put("mdfprId", mediaType);

                            // 3. 기존의 기본이 아닌 배송지를 사용안함으로 변경
                            addressMapper.updateReceiverNotUse(cstId);
                            memberMapper.modifyAllianceDlvInfo(insertAddrMap);
                            
                            String cstdlvAddrId = cstId+dlvAddrSeq;//고객배송주소ID
                            // 새 배송지 입력 후 ORD_ORD_BSC_D /* 주문기본상세 */ 의 배송지시퀀스도 새 주소로 업데이트해야한다.
                            orderMapper.updateOrderReceiverSeq(ordId, cstdlvAddrId);
                            
                            // 새 배송지 입력 후 ORD_ORD_DLVF_D /* 주문배송비상세 */ 의 배송지시퀀스도 업데이트해야한다.
                            orderMapper.updateordershipCostReceiverSeq(ordId, cstdlvAddrId);

                            rvo.setCode("200");
                            rvo.setResult("success");
                            rvo.setMessage("주소변경에 성공하였습니다.");
                            rvo.setCustNo(cstId);
                            rvo.setOrderNo(ordId);
                            rvo.setAddr(allianceModifyAddrSVO.getAddr1());
                        } catch(Exception ie) {
                            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage("고객의 배송지 변경 과정에서 오류가 발생되었습니다. - " + ie.toString());
                        }
                    }else{
                        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                        rvo.setCode("999");
                        rvo.setResult("fail");
                        rvo.setMessage("입력받은 우편번호에 해당하는 postSeq 가 없습니다.");
                    }
                } else {
                    // 주소지 정보를 조회할수 없는경우 오류
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    rvo.setCode("999");
                    rvo.setResult("fail");
                    rvo.setMessage("기존 주문 배송지 정보를 찾을수 없습니다.");
                }

            } else {
                // 고객번호가 없으면 오류
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("고객의 배송지 정보 변경에 필요한 고객번호가 없습니다.");
            }
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("고객번호를 조회하는 과정에서 오류가 발생되었습니다. - " + e.toString());
        }

        return rvo;
    }
    
    /**
     * 파라미터 유효성 체크를 진행하고 이후 로직 진행
     * 제휴사 중 해당 파라미터가 없는 경우 제외 하고 기존 주소 정보 가져올수 있도록 변경 필요
     * @param allianceModifyAddrSVO
     * @return
     */
    private String validationCheck(AllianceModifyAddrSVO allianceModifyAddrSVO) {
        
        if(CommonUtil.nvl(allianceModifyAddrSVO.getAddr1()).contentEquals("")) {
            return "전체 주소는 필수 입니다.";
        }
        
        if(CommonUtil.nvl(allianceModifyAddrSVO.getAlliance()).contentEquals("")) {
            return "제휴사 코드는 필수입니다.";
        }

        if(CommonUtil.nvl(allianceModifyAddrSVO.getPhoneNo1()).contentEquals("")) {
            return "전화번호는 필수입니다.";
        }
        
        if(CommonUtil.nvl(allianceModifyAddrSVO.getPhoneNo2()).contentEquals("")) {
            return "전화번호는 필수입니다.";
        }
        
        if(CommonUtil.nvl(allianceModifyAddrSVO.getPhoneNo3()).contentEquals("")) {
            return "전화번호는 필수입니다.";
        }
        
        if(CommonUtil.nvl(allianceModifyAddrSVO.getPostNo()).contentEquals("")) {
            return "우편번호는 필수입니다.";
        }
        
        return null;
    }

    /**
     * sr메시지 및 리턴 메시지
     * @param getAddrDataInfo 변경 전  주소
     * @param toBeAddrData 변경 후 주소
     * @return
     */
    private String convertingAddressMsg(Map<String, Object> getAddrDataInfo, AllianceModifyAddrSVO newAddr) {
        
        String oldAddr = getAddrDataInfo.get("WHL_ADDR").toString(); //받는사람 전체주소
        String oldCngNm = getAddrDataInfo.get("CNG_NM").toString(); //받는사람 이름
        String oldTelNo = getAddrDataInfo.get("CNG_TELNO").toString(); //받는사람 전화번호
        String code = getAddrDataInfo.get("CODE").toString(); //주문 상태 코드
        String codeNm = getAddrDataInfo.get("CODE_NM").toString(); //주문 상태명

        
        StringBuffer sb = new StringBuffer();
        
        sb.append("주소변경 <답변 불필요> \n");
        
        sb.append("주소가 변경되었으나 주소 변경이 불가능한 주문상태입니다. 주문상태[");
        sb.append(code);
        sb.append(":");
        sb.append(codeNm);
        sb.append("]");
        sb.append("\n");
        
        sb.append("<등록된  주소 정보>");
        sb.append("\n");
        sb.append("성명 : ");
        sb.append(oldCngNm);
        sb.append("\n");
        sb.append("전화번호 : ");
        sb.append(oldTelNo);
        sb.append("\n");
        sb.append("주소 : ");
        sb.append(oldAddr);
        sb.append("\n");
        
        sb.append("<변경  주소 정보>");
        sb.append("\n");
        sb.append("성명 : ");
        sb.append(newAddr.getName());
        sb.append("\n");
        sb.append("전화번호 : ");
        sb.append(newAddr.getPhoneNo1() + newAddr.getPhoneNo2() + newAddr.getPhoneNo3());
        sb.append("\n");
        sb.append("주소 : ");
        sb.append(newAddr.getAddr1());
        
        return sb.toString();
    }

    /**
     * 제휴사별 주소변경 실패코드 변환
     */
    private String allianceAddrCs(String alliance) {
        
        String csCode = null;
        
        switch(alliance) {
            // 지마켓 
            case "GMARKET" :  // 1:1상담 - 배송
                csCode = "20";
                break;
            // 11번가
            case "11ST" :  // 1:1상담 - 배송
                csCode = "120";
                break;
            // 옥션
            case "AUCTION" :  // 1:1상담 - 배송 
                csCode = "220";
                break;
            //위메프
            case "WMP" :   // 1:1상담 - 판매자문의(고객)
                csCode = "410";
                break;
            //롯데온
            case "LOTTEON" :  // 1:1상담 - 배송
                csCode = "520";
                break;
            //쿠팡
            case "COUPANG" :  // 1:1상담 - 고객문의
                csCode = "310";
                break;
            //인터파크
            case "INTERPARK" :  // 긴급알리미 - 배송
                csCode = "720";
                break;
            //케이딜
            case "KDEAL" :  // 상품문의 - 배송문의
                csCode = "1112";
                break;
            //SSG
            case "SSG" :  // 상담 - 고객문의
                csCode = "910";//Todo 주소변경 코드 지정 by leehwayong
                break;
            //QUEENIT_API : 퀸잇 직접연동 추가
            case "QUEENIT_API" :  // CX문의 - 배송문의
                csCode = "1012";
            //FSPLUS
            case "FSPLUS" :  // 패션플러스 긴급알리미 - 배송문의
                csCode = "1221";
                break;
             //HFCLUB
            case "HALFCLUB" :  // 하프클럽 긴급알리미 - 배송지연_3~4일
                csCode = "1325";
                break;     
              //HFCLUB
            case "NAVER_DIR" :  // 네이버직연동 QnA 배송문의
                csCode = "1412";
                break;
            case "MADLAN" :  // 마들랜 QnA 배송문의
                csCode = "1512";
                break;
            default :
        }
        
        return csCode;
    }
}
