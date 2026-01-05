package com.kth.nkshop.emc.cstord.web.service.impl;

import com.kth.nkshop.emc.common.util.DeviceUtil;
import com.kth.nkshop.emc.common.util.SessionUtil;
import com.kth.nkshop.emc.common.util.StringUtil;
import com.kth.nkshop.emc.cstord.web.service.MypageGiftCardMessageService;
import com.kth.nkshop.emtc.cstord.api.dao.maindb.MypageGiftCardMessageMapper;
import com.kth.nkshop.emtc.domain.ord.giftCard.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.xml.ws.Response;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MypageGiftMessageServiceImpl implements MypageGiftCardMessageService {


    private final MypageGiftCardMessageMapper mypageGiftCardMessageMapper;

    @Override
    public List<GiftThmMessageRVO> giftCardMessageList(GiftCardMessageSVO giftCardMessageSVO) {

        List<GiftCardMessageRVO> giftAllData = mypageGiftCardMessageMapper.giftCardMessageList(giftCardMessageSVO);

        Map<String, GiftThmMessageRVO> thmMap = new LinkedHashMap<>();

        for (GiftCardMessageRVO row : giftAllData) {
            GiftThmMessageRVO thm = thmMap.computeIfAbsent(row.getGiftThmId(), k -> {
                GiftThmMessageRVO t = new GiftThmMessageRVO();
                t.setGiftThmId(row.getGiftThmId());
                t.setGiftThmNm(row.getGiftThmNm());
                t.setGiftThmClsfCd(row.getGiftThmClsfCd());
                t.setDpPrfrRnThm(row.getDpPrfrRnThm());
                t.setDpYnThm(row.getDpYnThm());
                t.setCardInfo(new ArrayList<>());
                return t;
            });

            if (row.getGiftThmCardId() != null) {
                thm.getCardInfo().add(row);
            }
        }

        List<GiftThmMessageRVO> result = new ArrayList<>(thmMap.values());

        return result;
    }

    @Override
    public List<GiftCardMessageRVO> giftCardMessageDetail(GiftCstGiftMessageSVO giftCstGiftMessageSVO) {
        giftCstGiftMessageSVO.setCstId(SessionUtil.getCstId());
        GiftCstGiftMessageRVO giftCstgiftMessageDetailInfo = mypageGiftCardMessageMapper.giftCardMessageDetail(giftCstGiftMessageSVO);

        List<GiftCardMessageRVO> giftCardMessageInfoList = new ArrayList<>();

        List<String> idList = Stream.of(
                giftCstgiftMessageDetailInfo != null ? giftCstgiftMessageDetailInfo.getGiftThmCardBnrId() : null,
                giftCstgiftMessageDetailInfo != null ? giftCstgiftMessageDetailInfo.getGiftThmCardId() : null
        ).filter(Objects::nonNull).collect(Collectors.toList());

        if(giftCstgiftMessageDetailInfo != null){
            GiftCardMessageSVO searchParam = new GiftCardMessageSVO();
            searchParam.setGiftCardImgIdList(idList);
            searchParam.setSaveFlag(giftCstGiftMessageSVO.getSaveFlag());

            giftCardMessageInfoList = mypageGiftCardMessageMapper.giftCardMessageList(searchParam);
        }

        if(giftCardMessageInfoList.isEmpty()){
            giftCardMessageInfoList.add(new GiftCardMessageRVO());
        }

        return giftCardMessageInfoList;

    }

    @Override
    public void addGiftCardMessage(GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request) {
        giftCstGiftMessageSVO.setCstId(SessionUtil.getCstId());
        String deviceType = DeviceUtil.getDeviceDetail(request);
        giftCstGiftMessageSVO.setInstprId(StringUtil.equals("EC", deviceType) ? "EC" : "MC");
        giftCstGiftMessageSVO.setMdfprId(StringUtil.equals("EC", deviceType) ? "EC" : "MC");
        mypageGiftCardMessageMapper.addGiftCardMessage(giftCstGiftMessageSVO);
    }

    @Override
    public void updateGiftCardMessage(GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request) {
        giftCstGiftMessageSVO.setCstId(SessionUtil.getCstId());
        String deviceType = DeviceUtil.getDeviceDetail(request);
        giftCstGiftMessageSVO.setMdfprId(StringUtil.equals("EC", deviceType) ? "EC" : "MC");
        mypageGiftCardMessageMapper.updateGiftCardMessage(giftCstGiftMessageSVO);
    }

    @Override
    public List<GiftThmMessageRVO> selectGiftCardMessageDefaultImg(GiftCardMessageSVO giftCardMessageSVO) {

        List<GiftCardMessageRVO> giftDefaultData = mypageGiftCardMessageMapper.selectGiftCardMessageDefaultImg(giftCardMessageSVO);

        Map<String, GiftThmMessageRVO> thmMap = new LinkedHashMap<>();

        for (GiftCardMessageRVO row : giftDefaultData) {
            GiftThmMessageRVO thm = thmMap.computeIfAbsent(row.getGiftThmId(), k -> {
                GiftThmMessageRVO t = new GiftThmMessageRVO();
                t.setGiftThmId(row.getGiftThmId());
                t.setGiftThmNm(row.getGiftThmNm());
                t.setGiftThmClsfCd(row.getGiftThmClsfCd());
                t.setDpPrfrRnThm(row.getDpPrfrRnThm());
                t.setDpYnThm(row.getDpYnThm());
                t.setCardInfo(new ArrayList<>());
                return t;
            });

                thm.getCardInfo().add(row);
        }

        List<GiftThmMessageRVO> result = new ArrayList<>(thmMap.values());

        return result;

    }

    @Override
    public int giftCardMessageCount(GiftCstGiftMessageSVO giftCstGiftMessageSVO) {
        giftCstGiftMessageSVO.setCstId(SessionUtil.getCstId());
        return mypageGiftCardMessageMapper.giftCardMessageCount(giftCstGiftMessageSVO);
    }
}
