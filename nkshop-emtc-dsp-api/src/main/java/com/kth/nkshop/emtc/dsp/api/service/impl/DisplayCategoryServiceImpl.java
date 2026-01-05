package com.kth.nkshop.emtc.dsp.api.service.impl;

import com.kth.nkshop.emc.common.util.CommonUtil;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategoryRVO;
import com.kth.nkshop.emtc.domain.dsp.category.DisplayCategorySVO;
import com.kth.nkshop.emtc.dsp.api.dao.dspdb.DisplayCategoryDspDbMapper;
import com.kth.nkshop.emtc.dsp.api.service.DisplayCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.ListIterator;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisplayCategoryServiceImpl implements DisplayCategoryService {

    final DisplayCategoryDspDbMapper displayCategoryDspDbMapper;

    /**
     * 전시 카테고리 정보 조회
     * @param ctgrCdId 조회하려는 카테고리ID, null 인 경우 전체 조회
     * @return 조회된 카테고리 목록
     */
    @Override
    public List<DisplayCategoryRVO> getDisplayCategoryList(String ctgrCdId) {
        List<DisplayCategoryRVO> data = displayCategoryDspDbMapper.getDisplayCategoryList(ctgrCdId);

        // 정상 노출 가능한 카테고리에 순번 부여
        int num = 1;
        ListIterator<DisplayCategoryRVO> it = data.listIterator();
        while(it.hasNext()){
            DisplayCategoryRVO rvo = it.next();
            boolean valid = !StringUtils.isEmpty(rvo.getCtgrCdId()) && CommonUtil.checkDate(rvo.getDpBgnDtm(), rvo.getDpClDtm()) && "Y".equals(rvo.getDpYn());
            if(valid)
                rvo.setNum( String.valueOf(num++));
        }
        return data;
    }

    @Override
    public List<DisplayCategoryRVO> getMenuDisplayCategoryList(String expoMdaTpCd) {
        assert !StringUtils.isEmpty(expoMdaTpCd);
        assert  "004".equals(expoMdaTpCd) || "005".equals(expoMdaTpCd);

        DisplayCategorySVO displayCategorySVO = new DisplayCategorySVO();
        displayCategorySVO.setStoreClsfCd("002");   // 비정형 매장
        displayCategorySVO.setExpoMdaTpCd(expoMdaTpCd);   // 004:EC, 005:MC

        return displayCategoryDspDbMapper.getMenuDisplayCategoryList(displayCategorySVO);
    }
}
