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
import java.util.List;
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
import com.kth.nkshop.emc.common.alliance.util.StringUtil;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceCsMapper;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceOrderMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceChangeService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCsOrderSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;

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
public class AllianceChangeServiceImpl implements AllianceChangeService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllianceChangeService.class);
    
    @Autowired
    private AllianceCsMapper csMapper;
    
    @Autowired
    private AllianceOrderMapper orderMapper;
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceSaveCsRVO insertChange(String ordId, String alliance, List<AllianceCsOrderSVO> orderList, AllianceSaveCsSVO svo, HttpServletRequest req){
        AllianceSaveCsRVO rvo = new AllianceSaveCsRVO();
        
        String prdId = orderList.get(0).getGoodsCode();
        String prdUntId = orderList.get(0).getGoodsdtCode();
        String cstId = "";
        String ordSeq = "";
        String srLclsId = "";
        String srMclsId = "";
        String srSclsId = "";
        String emailYn = "N";
        String smsYn = "N";
        String instprId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
        String mdfprId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
        String questionContent = svo.getChangeContent();
        String ipAddr = req.getRemoteAddr();
        String orderMedia = CodeConstants.CODE_CUSTOMER_ALLIANCE_ORDERMEDIA;//주문매체구분코드
        String cstHp = svo.getPhoneNo1() + svo.getPhoneNo2() + svo.getPhoneNo3();
        String addr = (svo.getAddr1()==null)?"":svo.getAddr1();
        
        // 교환 관련 내용 생성
        StringBuilder contentSb = new StringBuilder();
        contentSb.append("[응대 불필요]");
        contentSb.append("[주문번호]").append(ordId);
        contentSb.append("[수거 정보] : ").append(addr);
        contentSb.append("[교환 사유] : ").append(questionContent);
        
        if(alliance.equals("COUPANG")){ // 쿠팡은 교환 시 옵션 변경이 가능하므로 상담원에게 주지시키기 위하여 아래 내용 추가  
            contentSb.append("[쿠팡 교환은 교환 수량 확인하시고, 옵션 변경하시면 안됩니다.]");
        }
        
        if(CommonUtil.nvl(ordId).contentEquals("") || CommonUtil.nvl(prdId).contentEquals("") ||CommonUtil.nvl(prdUntId).contentEquals("")) {
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("필수 입력값이 없습니다.");
            return rvo;
        }
        
        // ordSeq 값 가져오기
        try {
            ordSeq = csMapper.getOrderGseq(ordId, null, prdId, prdUntId);
            
            if(CommonUtil.nvl(ordSeq).contentEquals("")) {
                rvo.setCode("204");
                rvo.setResult("fail");
                rvo.setMessage("ordSeq 값이 없습니다.");
                
                return rvo;
            }
        } catch(Exception e) {
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("ordSeq 값을 가져오는 과정에서 오류가 발생되었습니다. - " + e.toString());
            
            return rvo;
        }
        
        cstId = orderMapper.getCustNoForOrderNo(ordId);
        if(CommonUtil.nvl(cstId).contentEquals("")) {
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("교환 신청에 필요한 고객번호가 없습니다.");
            return rvo;
        }
        
        String gu = "";
        if(alliance.equals("GMARKET")){
            gu = "97";
        } else if(alliance.equals("11ST")){
            gu = "197";
        } else if(alliance.equals("AUCTION")){
            gu = "297";
        } else if(alliance.equals("COUPANG")){ // 쿠팡은 번호 맞추는거 깜빡했다 다시 정의하기는 뭐해서 보기싫어도 그냥둠 
            gu = "393";
        } else if(alliance.equals("WMP")){
        	gu = "493";
        } else if(alliance.equals("LOTTEON")){
        	gu = "597"; // 교환
        } else if(alliance.equals("CAFE24")){
        	gu = "697";
        } else if(alliance.equals("INTERPARK")){
        	gu = "797";
        } else if(alliance.equals("KDEAL")){
            gu = "1195"; // 교환
        } else if(alliance.equals("TMON")){
            gu = "830"; //교환
        } else if(alliance.equals("SSG")){
            gu = "997"; //교환
        } else if(alliance.equals("QUEENIT_API")){
            gu = "1095"; //교환
        } else if(alliance.equals("FSPLUS")){
            gu = "1295"; //교환
        } else if(alliance.equals("HALFCLUB")){
            gu = "1395"; //교환
        }else if(alliance.equals("NAVER_DIR")){
            gu = "1495"; //교환
        }else if(alliance.equals("MADLAN")){
            gu = "1595"; // 교환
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
        
        // SR 코드 정상 유무 확인 - 값이 없을 경우 기본값 세팅 / gu값이 없을 경우도 기본값 세팅
        if(CommonUtil.nvl(srLclsId).contentEquals("")) {
            srLclsId = CodeConstants.CODE_SR_LCODE;
        }
        if(CommonUtil.nvl(srMclsId).contentEquals("")) {
            srMclsId = CodeConstants.CODE_SR_MCODE;
        }
        if(CommonUtil.nvl(srSclsId).contentEquals("")) {
            srSclsId = CodeConstants.CODE_SR_SCODE;
        }
        
        svo.setIpAddr(ipAddr);
        svo.setCstId(cstId);
        svo.setPrdId(prdId);
        svo.setPrdUntId(prdUntId);
        svo.setOrdId(ordId);
        svo.setOrdSeq(ordSeq);
        svo.setSrLclsId(srLclsId);
        svo.setSrMclsId(srMclsId);
        svo.setSrSclsId(srSclsId);
        svo.setSrPgsStsCd("100");
        svo.setCstTelno(cstHp);
        svo.setEmailReqsYn("N");
        svo.setSmsReqsYn(smsYn);
        svo.setStrgTpCd("0");//강성구분
        svo.setEmerYn(emailYn);//긴급여부
        svo.setInstprId(instprId);
        svo.setMdfprId(mdfprId);
        svo.setDlrTnrYn("N");//협력사이관여부
        svo.setOrdMdaTpCd(orderMedia);//주문매체구분코드
        svo.setSrHngSeq("100");//sr처리일련번호
        svo.setSrHngStsCd("10");
        svo.setDpYn("Y");
        svo.setDelYn("N");
        svo.setChangeContent(StringUtil.text2db(contentSb.toString()));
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
                String srId = csMapper.selectSequenceSrNo();
                
                svo.setSrId(srId);
                
                csMapper.insertCsInfoMaster(svo);
                csMapper.insertCsInfoDetail(svo);
                rvo.setCode("200");
                rvo.setResult("success");
                rvo.setMessage("교환 신청완료 하였습니다.");
                rvo.setSeqNo(srId);
                rvo.setCustNo(cstId);
            }
        } catch(Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("교환 정보를 입력하는 과정에서 오류가 발생되었습니다. - " + e.toString());

            return rvo;
        }

        return rvo;
    }
    
}
