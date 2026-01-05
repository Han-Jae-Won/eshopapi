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

import com.kth.nkshop.emtc.domain.common.TransactionSVO;

/**
 * [class 설명] 
 *
 * @author minsung.lee
 * @since 2021. 11. 02.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2021. 11. 02.    minsung.lee        최초작성
 *      </pre>
 */

public interface TransactionMapper {

    int insertTrst(TransactionSVO svo);
    int deleteTrst(TransactionSVO svo);

}
