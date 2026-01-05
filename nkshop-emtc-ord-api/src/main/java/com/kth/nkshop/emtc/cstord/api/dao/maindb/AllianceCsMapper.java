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

package com.kth.nkshop.emtc.cstord.api.dao.maindb;

import java.util.List;

import com.kth.nkshop.emtc.domain.alliance.AllianceSaveSrSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchSrRVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import com.kth.nkshop.emtc.domain.alliance.AllianceSaveCsSVO;
import com.kth.nkshop.emtc.domain.alliance.AllianceSearchCsRVO;

/**
 * [class 설명] 
 *
 * @author seo9093
 * @since 2019. 5. 3.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 5. 3.    seo9093        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface AllianceCsMapper {
    
    String getCustNoForOrderNo(String ordId);
    
    List<AllianceSearchCsRVO> getCsInfo(@Param("cstId") String cstId, @Param("prdId") String prdId, @Param("allCsNo") String allCsNo, @Param("srId") String srId);
    
    String selectSequenceSrNo();
    
    List<String> getCounselSgroupCode(AllianceSaveCsSVO svo);
    
    int insertCsInfoMaster(AllianceSaveCsSVO svo);
    
    int insertCsInfoDetail(AllianceSaveCsSVO svo);
    
    String getOrderGseq(@Param("ordId") String ordId, @Param("ordSeq") String ordSeq, @Param("prdId") String prdId, @Param("prdUntId") String prdUntId);

    List<AllianceSearchSrRVO> selectSrList(@Param("srId") String srId);

    List<String> selectCounselSgroupCodeList(AllianceSaveSrSVO svo);

    int insertSrMaster(AllianceSaveSrSVO svo);

    int insertSrDetail(AllianceSaveSrSVO svo);
}
