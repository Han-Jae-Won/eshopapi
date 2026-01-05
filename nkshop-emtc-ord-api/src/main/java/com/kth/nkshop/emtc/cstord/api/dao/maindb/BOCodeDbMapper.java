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

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.commInfo.CommInfoRVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.CommCodeVO;
import com.kth.nkshop.emtc.domain.ord.orderPay.DspCommCodeVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * [class 설명] 
 *
 * @author mslee
 * @since 2021. 3. 24.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 3. 24.    mslee        최초작성
 *      </pre>
 */
@Mapper
@Repository
public interface BOCodeDbMapper {
    
    List<CommCodeVO> getBOCodeInfo(CommCodeVO commCodeVO);

    //b2c
    List<DspCommCodeVO> selectDspCommInfoList(Map<String, Object> paramMap);

    //b2c
    CommInfoRVO commInfoDetail(String clsCdId, String cdGrpId, String cdVal) throws RestException;

}
