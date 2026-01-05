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

package com.kth.nkshop.emtc.dsp.api.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodReqSVO;
import com.kth.nkshop.emtc.domain.dsp.product.ProductVodSVO;
import com.kth.nkshop.emtc.dsp.api.dao.maindb.VodMainDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.VodService;

/**
 * [class 설명] 
 *
 * @author pecman
 * @since 2019. 2. 7.
 * @version 1.0.0
 * @see
 *
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2019. 2. 7.    pecman        최초작성
 *      </pre>
 */
@Service
public class VodServiceImpl implements VodService {

    @Autowired
    VodMainDbMapper vodMainDbMapper;
     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.VodService#insertGoodsVodReq(com.kth.nkshop.emtc.domain.dsp.product.ProductVodRVO)
     */
    @Override
    public void insertGoodsVodReq(ProductVodReqSVO req) throws RestException {
        // TODO Auto-generated method stub
        vodMainDbMapper.insertGoodsVodReq(req);
    }

     /** 
     * [메소드 설명]
     * [params 설명]
     * [return 설명]
     * [throws 설명]
     * @see com.kth.nkshop.emtc.dsp.api.service.VodService#insertGoodsVod(java.util.List)
     */
    @Override
    public void insertGoodsVod(List<ProductVodSVO> list) throws RestException {

        for(ProductVodSVO productVodSVO : list) {
            if(productVodSVO.getOrdMdaTpCd().equals("46")) {
                vodMainDbMapper.insertGoodsVodTV(productVodSVO);
            } else {
                vodMainDbMapper.insertGoodsVod(productVodSVO);
            }
        }
    }

    @Override
    public int checkUploadFile(ProductVodSVO productVodSVO) throws RestException {

        int cnt = 0;
        if(productVodSVO.getOrdMdaTpCd().equals("46")) {
            cnt =  vodMainDbMapper.checkUploadFile(productVodSVO);
        } else {
            cnt =  vodMainDbMapper.checkUploadFile(productVodSVO);
        }
        return cnt;
    }
}
