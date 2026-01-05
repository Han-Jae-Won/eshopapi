package com.kth.nkshop.emc.cstord.web.service;

import com.kth.nkshop.emtc.domain.ord.giftCard.*;

import javax.servlet.http.HttpServletRequest;
import javax.xml.ws.Response;
import java.util.List;

public interface MypageGiftCardMessageService {

    List<GiftThmMessageRVO> giftCardMessageList(GiftCardMessageSVO giftCardMessageSVO);
    List<GiftCardMessageRVO> giftCardMessageDetail(GiftCstGiftMessageSVO giftCstGiftMessageSVO);
    void addGiftCardMessage(GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request);
    void updateGiftCardMessage(GiftCstGiftMessageSVO giftCstGiftMessageSVO, HttpServletRequest request);
    List<GiftThmMessageRVO> selectGiftCardMessageDefaultImg(GiftCardMessageSVO giftCardMessageSVO);
    int giftCardMessageCount(GiftCstGiftMessageSVO giftCstGiftMessageSVO);
}
