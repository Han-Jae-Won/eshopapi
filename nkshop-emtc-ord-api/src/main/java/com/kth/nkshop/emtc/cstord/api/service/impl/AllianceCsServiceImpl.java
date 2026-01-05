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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import com.kth.nkshop.emtc.domain.alliance.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceCsMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCsService;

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
public class AllianceCsServiceImpl implements AllianceCsService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllianceCsService.class);
    
    @Autowired
    private AllianceCsMapper csMapper;
    
    @Autowired
    private AllianceOrderMapper orderMapper;
    
    @Override
    public AllianceCsRVO getCsInfo(String ordId, String prdId, String allCsNo, String srId) {
        AllianceCsRVO rvo = new AllianceCsRVO();
        String cstId = "";
        
        // 주문번호가 있을 경우에는 고객번호와 주문번호로 CS 진행 상태를 조회하기 위해 고객번호를 확인한다.
        if(!CommonUtil.nvl(ordId).contentEquals("")) {
            try {
                cstId = csMapper.getCustNoForOrderNo(ordId);
            } catch(Exception e) {
                logger.error("Error : " + e.toString());
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("CS정보 확인에 필요한 고객번호를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());
                return rvo;
            }
        }

        try {
            List<AllianceSearchCsRVO> csList = new ArrayList<AllianceSearchCsRVO>();
            logger.info("============cstId : {} , prdId : {} , allCsNo : {} , srId : {}", cstId, prdId, allCsNo, srId);
            csList = csMapper.getCsInfo(cstId, prdId, allCsNo, srId);
            if(null != csList && 0 < csList.size()) {
                for(AllianceSearchCsRVO vo:csList) {
                    vo.setProcNote(vo.getProcNote().replaceAll("&amp;", "&")
                                                    .replaceAll("&lt;", "<")
                                                    .replaceAll("&gt;", ">")
                                                    .replaceAll("&quot;", "\"")
                                                    .replaceAll("&#39;", "'"));
                }
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("CS 정보 조회에 성공하였습니다.");
                rvo.setInfo(csList);
            } else {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("CS 정보 조회 결과가 없습니다.");
                rvo.setInfo(null);
            }
        } catch(Exception e) {
            logger.error("Error : " + e.toString());
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("CS정보를 확인하는 과정에서 오류가 발생되었습니다. - " + e.toString());
            return rvo;
        }

        return rvo;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)//SR은 트렌젝션 새로생성 기존 트렌젝션이랑 묶이면 같이 롤백됨(주문등록시)
    public AllianceSaveCsRVO insertCsInfo(String ordId, String cstId, String gu, String allCsNo, List<AllianceCsOrderSVO> orderList, AllianceSaveCsSVO svo, HttpServletRequest req){
        AllianceSaveCsRVO rvo = new AllianceSaveCsRVO();
        
        String questionContent = svo.getChangeContent();
        String srLclsId = "";
        String srMclsId = "";
        String srSclsId = "";
        String prdId = "";
        String prdUntId = "";
        String cst_id = cstId;
        String ordSeq = "";
        
        if(null != orderList && 0 < orderList.size()) {
            if(null != orderList.get(0).getGoodsCode()) {//방어코드
//                if(orderList.get(0).getGoodsCode().length() > 5) {
//                    prdId = orderList.get(0).getGoodsCode().substring(0, 6);
//                }else {
//                    prdId = orderList.get(0).getGoodsCode().substring(0, orderList.get(0).getGoodsCode().length());
//                }
            	prdId = orderList.get(0).getGoodsCode().trim(); /* 20210329 상품코드가 6자리 이상이 될수 있음 */
            }
            
            if(null != orderList.get(0).getGoodsdtCode()) {//시퀀스로 넘어올경우 단품코드로 합쳐서 보여줌(배치잡에서 동일하게 보내야됨)
//                if(orderList.get(0).getGoodsdtCode().length() == 3) {
//                    prdUntId = orderList.get(0).getGoodsCode() + orderList.get(0).getGoodsdtCode();
//                }else {
//                    prdUntId = orderList.get(0).getGoodsdtCode();
//                }
            	
            	/* 20210329 상품이 7자리가 되면서 그냥 substring 하면 상품코드에 문제가 발생할수 있음*/
                /* case 1: 상품코드 + 옵션코드로 들어옴 (ex : 12345 + 001)
                 * case 2: 옵션코드로만 들어옴 (ex : 001) 
                 * 위 두가지 케이스로 들어올수가 있어 상품코드를 무조건 제거 후 상품코드를 붙여준다. */	
              if(null != prdId) {
                  prdUntId = orderList.get(0).getGoodsCode() + orderList.get(0).getGoodsdtCode().replace(prdId, "");
              } else {
                  prdUntId = orderList.get(0).getGoodsdtCode();
              }
            }
            
            if(null != orderList.get(0).getOrderGSeq()) {
                ordSeq = orderList.get(0).getOrderGSeq();
            }
            
        }
        
        // 결제취소 실패인 경우에는 앞의 내용을 추가해준다.
        if("61".equals(gu)) {
            questionContent = "제휴사의 결제취소 요청이 실패하였습니다. - 결제취소 실패사유 : " + svo.getChangeContent();
        }
        
        // 주문번호가 있는 경우에는 주문을 한 상태이거나 고객번호가 생성된 고객이므로 고객번호를 찾는다.
        if(StringUtil.isEmpty(svo.getCstId()) && !StringUtil.isEmpty(ordId)) {
            cst_id = orderMapper.getCustNoForOrderNo(ordId);
            svo.setCstId(cst_id);
        } else {
            cst_id = CodeConstants.CODE_ALLIANCE_COUNSEL_CUSTNO;
            svo.setCstId(cst_id);
        }
        
        if(null != svo.getChangeContent()) {
            // SR의 크기가 초과하여 정상입력이 안되는 경우가 있어서 컬럼크기보다 클 경우 문구변경.            
            if(questionContent.length()>=4000 || StringUtil.byteCheck(questionContent)>=4000){
                questionContent = "[K쇼핑 SR 글자수 제한으로 인해 문의 내용은 제휴사에서 확인하여 주시기 바랍니다.]\n" + svo.getChangeContent();
                questionContent = StringUtil.byteCut(questionContent,4000);
            }
        }
        
        // gu 값에 따라서 CS 요청 코드값을 세팅해주며 gu값이 없거나 코드값이 없을 경우에는 기본값으로 세팅한다.
        if(!CommonUtil.nvl(gu).contentEquals("")) {
            Map<String, Object> codeMap = new HashMap<String, Object>();
            codeMap = StringUtil.srCodeInf(gu);

            if(null != codeMap && 0 < codeMap.size()) {
                srLclsId = String.valueOf(codeMap.get("codeLgroup"));
                srMclsId = String.valueOf(codeMap.get("codeMgroup"));
                srSclsId = String.valueOf(codeMap.get("codeSgroup"));
            } else {
                srLclsId = CodeConstants.CODE_SR_LCODE;
                srMclsId = CodeConstants.CODE_SR_MCODE;
                srSclsId = CodeConstants.CODE_SR_SCODE;
            }
        } else {
            srLclsId = CodeConstants.CODE_SR_LCODE;
            srMclsId = CodeConstants.CODE_SR_MCODE;
            srSclsId = CodeConstants.CODE_SR_SCODE;
        }
        
        //쇼피 티몰 refund cs의 경우 TRSH_ACP_YN를 'Y'로 입력
        // 692는 배치에서 cs로 인입
        // 691은 반품 성공 후 sr생성시
        if(gu.equals("692") || gu.equals("691")) { 
        	svo.setTrshAcpYn("Y");
        }
        
        svo.setIpAddr(req.getRemoteAddr());
        svo.setPrdId(prdId);
        svo.setPrdUntId(prdUntId);
        svo.setAllCsNo(allCsNo);
        svo.setOrdId(ordId);
        svo.setOrdSeq(ordSeq);
        svo.setSrLclsId(srLclsId);
        svo.setSrMclsId(srMclsId);
        svo.setSrSclsId(srSclsId);
        svo.setSrPgsStsCd("100");
        if(null != svo.getPhoneNo1()) {
            svo.setCstTelno( svo.getPhoneNo1() + svo.getPhoneNo2() + svo.getPhoneNo3() );
        }
        svo.setEmailReqsYn("N");
        svo.setSmsReqsYn("N");
        svo.setStrgTpCd("0");//강성구분
        svo.setEmerYn("N");//긴급여부
        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
        svo.setMdfprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
        svo.setDlrTnrYn("N");//협력사이관여부
        svo.setOrdMdaTpCd(CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA);//주문매체구분코드
        svo.setSrHngSeq("100");//sr처리일련번호
        svo.setSrHngStsCd("10");
        svo.setDpYn("Y");
        svo.setDelYn("N");
        
        svo.setChangeContent(StringUtil.text2db(questionContent));
        svo.setReLdinYn("N");
        svo.setLdinTpCd("1");
        
        try {
            // 이미 반품/교환 신청했는지 체크
            String outSgroupCode = "";
            List<String> lists = csMapper.getCounselSgroupCode(svo);
            if(null != lists && 0 < lists.size()) {
                outSgroupCode = lists.get(0);
            } else {
                outSgroupCode = null;
            }
            if(null != outSgroupCode){
                rvo.setCode("200001");
                rvo.setMessage("이미 접수된 CS입니다.");
            } else{
            	String srId = null;
            	if(gu.equals("691")) { //refund의 경우에는 수량만큼 sr을 생성한다.
            		//주문번호, seq, 몰타입 정보를 가져와서 리스트 건수만큼 sr생성
            		List<AllianceOrderdtVO> allOrderList = orderMapper.selectRefundOrderList(ordId);

            		for(AllianceOrderdtVO allList:allOrderList) {
            			srId = csMapper.selectSequenceSrNo();
            			
            			svo.setSrId(srId);
                        svo.setOrdSeq(allList.getOrdSeq());
                        if("GL01".equals(allList.getMdaCd())) {
                        	svo.setChangeContent("티몰-Refund접수-손망실대상");
                        } else if("GL02".equals(allList.getMdaCd())){
                        	svo.setChangeContent("쇼피- Refund접수-손망실대상");
                        } else if("GL03".equals(allList.getMdaCd())){
                            svo.setChangeContent("쇼피 말레이시아- Refund접수-손망실대상");
                        } else if("GL04".equals(allList.getMdaCd())){
                            svo.setChangeContent("라자다 싱가폴- Refund접수-손망실대상");
                        } else if("GL05".equals(allList.getMdaCd())){
                            svo.setChangeContent("라자다 말레이시아- Refund접수-손망실대상");
                        } else if("GL06".equals(allList.getMdaCd())){
                            svo.setChangeContent("쇼피 대만- Refund접수-손망실대상");
                        }
                        
            			csMapper.insertCsInfoMaster(svo);
            			csMapper.insertCsInfoDetail(svo);
            		}
            	} else {
            		srId = csMapper.selectSequenceSrNo();
            		
            		svo.setSrId(srId);
            		
            		csMapper.insertCsInfoMaster(svo);
            		csMapper.insertCsInfoDetail(svo);
            	}
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("CS 신청완료 하였습니다.");
                rvo.setCounselSeq(srId);
                rvo.setCustNo(cst_id);
            }
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("CS 정보를 입력하는 과정에서 오류가 발생되었습니다. - " + e.toString());

            return rvo;
        }

        return rvo;
    }

    @Override
    public AllianceSrRVO getSrList(String srId) {
        AllianceSrRVO rvo = new AllianceSrRVO();

        List<AllianceSearchSrRVO> srList = csMapper.selectSrList(srId);
        if(null != srList && 0 < srList.size()) {
            for(AllianceSearchSrRVO sr : srList) {
                sr.setAnswer(sr.getAnswer().replaceAll("&amp;", "&")
                        .replaceAll("&lt;", "<")
                        .replaceAll("&gt;", ">")
                        .replaceAll("&quot;", "\"")
                        .replaceAll("&#39;", "'"));
            }
            rvo.setCode("200");
            rvo.setResult("success");
            rvo.setMessage("CS 정보 조회에 성공하였습니다.");
            rvo.setSrList(srList);
        } else {
            rvo.setCode("404");
            rvo.setResult("fail");
            rvo.setMessage("CS 정보 조회 결과가 없습니다.");
        }

        return rvo;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager", propagation = Propagation.REQUIRES_NEW)//SR은 트렌젝션 새로생성 기존 트렌젝션이랑 묶이면 같이 롤백됨(주문등록시)
    public AllianceSaveSrRVO createSrInfo(AllianceSaveSrSVO svo, HttpServletRequest request){
        AllianceSaveSrRVO rvo = new AllianceSaveSrRVO();

        String questionContent = svo.getContent();
        String srLclsId = CodeConstants.CODE_SR_LCODE;
        String srMclsId = CodeConstants.CODE_SR_MCODE;
        String srSclsId = CodeConstants.CODE_SR_SCODE;
        String prdId = "";
        String prdUntId = "";
        String cstId = svo.getCstId();
        String ordId = svo.getOrdId();
        String ordSeq = svo.getOrdSeq();
        List<AllianceSrOrderSVO> orderList = svo.getOrderList();

        if(orderList != null && 0 < orderList.size()) {
            if(orderList.get(0).getPrdId() != null) {
                prdId = orderList.get(0).getPrdId().trim(); /* 20210329 상품코드가 6자리 이상이 될수 있음 */
            }

            if(orderList.get(0).getUntPrdId() != null) {//시퀀스로 넘어올경우 단품코드로 합쳐서 보여줌(배치잡에서 동일하게 보내야됨)

                /* 20210329 상품이 7자리가 되면서 그냥 substring 하면 상품코드에 문제가 발생할수 있음*/
                /* case 1: 상품코드 + 옵션코드로 들어옴 (ex : 12345 + 001)
                 * case 2: 옵션코드로만 들어옴 (ex : 001)
                 * 위 두가지 케이스로 들어올수가 있어 상품코드를 무조건 제거 후 상품코드를 붙여준다. */
                if(prdId != null) {
                    prdUntId = orderList.get(0).getPrdId() + orderList.get(0).getUntPrdId().replace(prdId, "");
                } else {
                    prdUntId = orderList.get(0).getUntPrdId();
                }
            }

            if(null != orderList.get(0).getOrderSeq()) {
                ordSeq = orderList.get(0).getOrderSeq();
            }

        }

        // 주문번호가 있는 경우에는 주문을 한 상태이거나 고객번호가 생성된 고객이므로 고객번호를 찾는다.
        if(StringUtil.isEmpty(svo.getCstId()) && !StringUtil.isEmpty(ordId)) {
            cstId = orderMapper.getCustNoForOrderNo(ordId);
            svo.setCstId(cstId);
        } else {
            cstId = CodeConstants.CODE_ALLIANCE_COUNSEL_CUSTNO;
            svo.setCstId(cstId);
        }

        if(null != svo.getContent()) {
            // SR의 크기가 초과하여 정상입력이 안되는 경우가 있어서 컬럼크기보다 클 경우 문구변경.
            if(questionContent.length() >= 4000 || StringUtil.byteCheck(questionContent)>=4000){
                questionContent = "[K쇼핑 SR 글자수 제한으로 인해 문의 내용은 제휴사에서 확인하여 주시기 바랍니다.]\n" + svo.getContent();
                questionContent = StringUtil.byteCut(questionContent,4000);
            }
        }

        if(StringUtil.isNotEmpty(svo.getSrMclsId())) {
            srMclsId = svo.getSrMclsId();
        }
        if(StringUtil.isNotEmpty(svo.getSrSclsId())) {
            srSclsId = svo.getSrSclsId();
        }

        svo.setIpAddr(request.getRemoteAddr());
        svo.setPrdId(prdId);
        svo.setPrdUntId(prdUntId);
//        TODO 확인 필요 배치에서 allSrId 를 svo 에 설정하여 넘겨주면 됨
//        svo.setAllCsNo(allSrId);
        svo.setOrdId(ordId);
        svo.setOrdSeq(ordSeq);
        svo.setSrLclsId(srLclsId);
        svo.setSrMclsId(srMclsId);
        svo.setSrSclsId(srSclsId);
        svo.setSrPgsStsCd("100");
        if(null != svo.getPhoneNo1()) {
            svo.setCstTelno( svo.getPhoneNo1() + svo.getPhoneNo2() + svo.getPhoneNo3() );
        }
        svo.setEmailReqsYn("N");
        svo.setSmsReqsYn("N");
        svo.setStrgTpCd("0");//강성구분
        svo.setEmerYn("N");//긴급여부
        svo.setInstprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
        svo.setMdfprId(CodeConstants.CODE_CUSTOMER_MEDIATYPE);
        svo.setDlrTnrYn("N");//협력사이관여부
        svo.setOrdMdaTpCd(CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA);//주문매체구분코드
        svo.setSrHngSeq("100");//sr처리일련번호
        svo.setSrHngStsCd("10");
        svo.setDpYn("Y");
        svo.setDelYn("N");

        svo.setContent(StringUtil.text2db(questionContent));
        svo.setReLdinYn("N");
        svo.setLdinTpCd("1");

        try {
            // 이미 반품/교환 신청했는지 체크
            String outSgroupCode = "";
            List<String> lists = csMapper.selectCounselSgroupCodeList(svo);
            if(null != lists && 0 < lists.size()) {
                outSgroupCode = lists.get(0);
            } else {
                outSgroupCode = null;
            }
            if(null != outSgroupCode){
                rvo.setResult("fail");
                rvo.setCode("409");
                rvo.setMessage("이미 접수된 SR입니다.");
            } else{
                String srId = null;
                srId = csMapper.selectSequenceSrNo();

                svo.setSrId(srId);

                csMapper.insertSrMaster(svo);
                csMapper.insertSrDetail(svo);

                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("SR 신청완료 하였습니다.");
                rvo.setSrId(srId);
                rvo.setCstId(cstId);
            }
        } catch(Exception e) {
            e.printStackTrace();
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("500");
            rvo.setResult("fail");
            rvo.setMessage("SR 정보를 입력하는 과정에서 오류가 발생되었습니다. - " + e.toString());

            return rvo;
        }

        return rvo;
    }

}
