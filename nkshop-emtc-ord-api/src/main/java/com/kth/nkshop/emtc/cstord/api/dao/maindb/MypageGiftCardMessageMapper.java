package com.kth.nkshop.emtc.cstord.api.dao.maindb;


import com.kth.nkshop.emtc.domain.ord.giftCard.GiftCardMessageRVO;
import com.kth.nkshop.emtc.domain.ord.giftCard.GiftCardMessageSVO;
import com.kth.nkshop.emtc.domain.ord.giftCard.GiftCstGiftMessageRVO;
import com.kth.nkshop.emtc.domain.ord.giftCard.GiftCstGiftMessageSVO;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface MypageGiftCardMessageMapper {

    List<GiftCardMessageRVO> giftCardMessageList(GiftCardMessageSVO giftCardMessageSVO);
    GiftCstGiftMessageRVO giftCardMessageDetail(GiftCstGiftMessageSVO giftCstGiftMessageSVO);
    void addGiftCardMessage(GiftCstGiftMessageSVO giftCstGiftMessageSVO);
    void updateGiftCardMessage(GiftCstGiftMessageSVO giftCardMessageSVO);
    List<GiftCardMessageRVO> selectGiftCardMessageDefaultImg(GiftCardMessageSVO giftCardMessageSVO);
    int giftCardMessageCount(GiftCstGiftMessageSVO giftCstGiftMessageSVO);
}
