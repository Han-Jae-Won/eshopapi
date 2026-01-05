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
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.kth.nkshop.emc.common.alliance.util.CodeConstants;
import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.AllianceCancelMapper;
import com.kth.nkshop.emtc.cstord.api.service.AllianceCancelService;
import com.kth.nkshop.emtc.domain.alliance.AllianceCancelWithdrawalRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceClaimRVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceCsOrderSVO;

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
public class AllianceCancelServiceImpl implements AllianceCancelService {
    
    private static final Logger logger = LoggerFactory.getLogger(AllianceCancelService.class);
    
    @Autowired
    private AllianceCancelMapper cancelMapper;
    
    @Override
    @Transactional(rollbackFor = Throwable.class, isolation = Isolation.DEFAULT, transactionManager = "mainTxManager")
    public AllianceCancelWithdrawalRVO allianceReturnWithdrawal(String ordId, String gu, String allCoOrdNo, List<AllianceCsOrderSVO> orderList) {
        AllianceCancelWithdrawalRVO rvo = new AllianceCancelWithdrawalRVO();
        
        String insertId = CodeConstants.CODE_CUSTOMER_MEDIATYPE;
        if(CommonUtil.nvl(ordId).contentEquals("")) {
            logger.error("=================전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("전달인자를 확인해 주세요. 전달인자는 모두 필수 입니다.");
            
            return rvo;
        }
        
        if(null != orderList && 0 < orderList.size()) {
            // 반품 철회에 필요한 정보가 모두 확인된 경우 반품 철회 절차를 시작한다.
            List<AllianceClaimRVO> selectClaimList = new ArrayList<AllianceClaimRVO>();
            List<AllianceClaimRVO> updateClaimList = new ArrayList<AllianceClaimRVO>();
            List<AllianceClaimRVO> updateClaimGiftList = new ArrayList<AllianceClaimRVO>();
            
            for(int i=0; i < orderList.size(); i++) {
                
                /* 주문유형코드 ORD_ORD_BSC_D.ORD_CLSF_CD
                 *  10  일반주문
                    30  일반반품
                    40  교환주문
                    45  교환반품
                    70  출고전취소
                 */
                /* 
                 * ORD_CLSF_CD 가 30 이고 철회되지 않은 반품건만 가져온다 목록이 없으면 이미 반품철회신청되었다는말임.
                 * 그렇게 가져온 목록에서 ORD_STS_CD 가 10 이 아닌거 있으면 반품진행중. 철회불가.
                 */
                // 반품/교환 철회 대상이 조회된 경우 해당 값으로 새로 입력할 철회 데이터 및 기존 데이터 수정을 위한 값을 생성한다.
                selectClaimList = cancelMapper.selectClaimdtListForWithdrawal(ordId, orderList.get(i).getOrderGSeq(), allCoOrdNo);
                
                if(null != selectClaimList && 0 < selectClaimList.size()) {
                    for(int j=0; j < selectClaimList.size(); j++) {
                        
                        if(!selectClaimList.get(j).getOrdStsCd().equals("10")){//접수
                            rvo.setCode("999");
                            rvo.setResult("fail");
                            rvo.setMessage("반품 진행중. 철회 불가.");
                            return rvo;
                        }
                        
                        if(selectClaimList.get(j).getGfYn().equals("Y")) {
                            updateClaimGiftList.add(selectClaimList.get(j));
                        }else {
                            updateClaimList.add(selectClaimList.get(j));
                        }
                    }
                }else{
                    // 반품철회 가능한 반품 신청내역이 존재하지 않음 
                    rvo.setCode("998");
                    rvo.setResult("fail");
                    rvo.setMessage("반품 신청 내역이 존재하지 않습니다.");
                    
                    return rvo;
                }
            }
            
            // 값 세팅이 완료되면 철회 처리를 진행한다.
            try {
                String instprId = "";
                if(null != updateClaimList && 0 < updateClaimList.size()) {
                    for(AllianceClaimRVO rqst : updateClaimList) {
                        cancelMapper.updateReturnClaimdt(rqst);//클레임주문번호 취소상태변경 20191115
                        cancelMapper.updateReturnOrgClaimdt(rqst);//원주문 반품수량 원복 20191115
                        cancelMapper.updateOrdergoodsClaimCanQty(rqst);//주문상품상세 반품취소수량 +1 20191115
                        
                        //배송비 (반품취소31)로 등록
                        cancelMapper.insertOrderRtnCnlDlvfDetail(rqst.getOrdId(), rqst.getOrdSeq(), insertId);
                    }
                }
                if(null != updateClaimGiftList && 0 < updateClaimGiftList.size()) {
                    for(AllianceClaimRVO rqst : updateClaimList) {
                        cancelMapper.updateReturnClaimdt(rqst);
                        cancelMapper.updateReturnOrgClaimdt(rqst);
                        cancelMapper.updateOrdergoodsClaimCanQty(rqst);
                    }
                }
                
            } catch(Exception e) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                rvo.setCode("999");
                rvo.setResult("fail");
                rvo.setMessage("반품 철회 처리 과정에서 오류가 발생되었습니다. - " + e.toString());
                
                return rvo;
            }
            
            rvo.setCode("200");
            rvo.setResult("success");
            rvo.setMessage("반품 철회 처리에 성공하였습니다.");
            
        } else {
            logger.error("=================== 반품 철회에 필요한 상품정보가 없습니다.");
            rvo.setCode("999");
            rvo.setResult("fail");
            rvo.setMessage("반품 철회에 필요한 상품정보가 없습니다.");
            
            return rvo;
        }

        return rvo;
    }
    
}
