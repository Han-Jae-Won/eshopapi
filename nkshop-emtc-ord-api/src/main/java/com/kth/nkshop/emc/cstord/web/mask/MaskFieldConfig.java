package com.kth.nkshop.emc.cstord.web.mask;

import org.springframework.stereotype.Component;

import com.kth.nkshop.emc.cstord.web.mask.MaskFieldConfig.MaskType;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
public class MaskFieldConfig {

    public enum MaskType {
        NAME,
        TEL,
        TEL_MIDDLE,
        TEL_LAST,
        EMAIL,
        WEB_MMR_ID,
        ADDRESS,
        ADDRESS_DETAIL,
        NAME_ADDRESS,
        BIRTHDAY,
        ACCOUNT,
        CARD,
        FULL,
        CUSTOMS_CODE
    }

    private static final Map<String, MaskType> FIELD_MASK_MAPPING = new HashMap<>();

    static {
        FIELD_MASK_MAPPING.put("acchNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("acprNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("cngNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("cstNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("custNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("ecpnRcvrNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("name", MaskType.NAME);
        FIELD_MASK_MAPPING.put("ownNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("rcvrNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("sndrNm", MaskType.NAME);
        FIELD_MASK_MAPPING.put("senderName", MaskType.NAME);
        FIELD_MASK_MAPPING.put("addrbkDtlNm", MaskType.NAME);
        
        FIELD_MASK_MAPPING.put("buyerTel", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cngEchTelno", MaskType.TEL_LAST);
        FIELD_MASK_MAPPING.put("cngMblEchTelNo", MaskType.TEL_LAST);
        FIELD_MASK_MAPPING.put("cngMblTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cngMblTelofTelNo", MaskType.TEL_MIDDLE);
        FIELD_MASK_MAPPING.put("cngTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cngTelofTelno", MaskType.TEL_MIDDLE);
        FIELD_MASK_MAPPING.put("crtfTelNo", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cstPhone", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cstPhoneNo", MaskType.TEL);
        FIELD_MASK_MAPPING.put("custInfoTelNo", MaskType.TEL);
        FIELD_MASK_MAPPING.put("ecpnCnselTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("ecpnMblTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("giftCngTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("phoneNo", MaskType.TEL);
        FIELD_MASK_MAPPING.put("payMnsIdNo", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cnselEchTelno", MaskType.TEL_LAST);
        FIELD_MASK_MAPPING.put("cnselTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cnselTelofTelno", MaskType.TEL_MIDDLE);
        FIELD_MASK_MAPPING.put("receiverCtn", MaskType.TEL);
        FIELD_MASK_MAPPING.put("senderCtn", MaskType.TEL);
        FIELD_MASK_MAPPING.put("mblTelno", MaskType.TEL);
        FIELD_MASK_MAPPING.put("cstTelno", MaskType.TEL);

        FIELD_MASK_MAPPING.put("buyerEmail", MaskType.EMAIL);
        FIELD_MASK_MAPPING.put("cstEmail", MaskType.EMAIL);
        FIELD_MASK_MAPPING.put("email", MaskType.EMAIL);
        FIELD_MASK_MAPPING.put("emailAddr", MaskType.EMAIL);
        FIELD_MASK_MAPPING.put("sctEmail", MaskType.EMAIL);

        FIELD_MASK_MAPPING.put("cstWebId", MaskType.WEB_MMR_ID);
        FIELD_MASK_MAPPING.put("webMmrId", MaskType.WEB_MMR_ID);

        FIELD_MASK_MAPPING.put("birDate", MaskType.BIRTHDAY);
        FIELD_MASK_MAPPING.put("birthday", MaskType.BIRTHDAY);

        FIELD_MASK_MAPPING.put("cstDlvAddrInfo", MaskType.NAME_ADDRESS);
        FIELD_MASK_MAPPING.put("dlvBscAddr", MaskType.ADDRESS);
        FIELD_MASK_MAPPING.put("inputBscAddr", MaskType.ADDRESS);
        FIELD_MASK_MAPPING.put("lnmBscAddr", MaskType.ADDRESS);
        FIELD_MASK_MAPPING.put("rnmBscAddr", MaskType.ADDRESS);
        FIELD_MASK_MAPPING.put("rtnCstDlvAddrInfo", MaskType.NAME_ADDRESS);
        FIELD_MASK_MAPPING.put("whlAddr", MaskType.ADDRESS);

        FIELD_MASK_MAPPING.put("dlvDtlAddr", MaskType.ADDRESS_DETAIL);
        FIELD_MASK_MAPPING.put("inputDtlAddr", MaskType.ADDRESS_DETAIL);
        FIELD_MASK_MAPPING.put("lnmDtlAddr", MaskType.ADDRESS_DETAIL);
        FIELD_MASK_MAPPING.put("rnmDtlAddr", MaskType.ADDRESS_DETAIL);

        FIELD_MASK_MAPPING.put("acnNo", MaskType.ACCOUNT);
        FIELD_MASK_MAPPING.put("rfnAcnNo", MaskType.ACCOUNT);

        FIELD_MASK_MAPPING.put("indvIhrtCuclMark", MaskType.CUSTOMS_CODE);
        
    }

    public boolean isMaskField(String fieldName) {
        return FIELD_MASK_MAPPING.containsKey(fieldName);
    }

    public MaskType getMaskType(String fieldName) {
        return FIELD_MASK_MAPPING.get(fieldName);
    }

    public Set<String> getMaskFields() {
        return FIELD_MASK_MAPPING.keySet();
    }

    public String mask(String fieldName, String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        MaskType maskType = FIELD_MASK_MAPPING.get(fieldName);
        if (maskType == null) {
            return value;
        }

        switch (maskType) {
            case NAME:
                return MaskRules.maskName(value);
            case TEL:
                return MaskRules.maskTel(value);
            case TEL_MIDDLE:
                return MaskRules.maskTelMiddle(value);
            case TEL_LAST:
                return MaskRules.maskTelLast(value);
            case EMAIL:
                return MaskRules.maskEmail(value);
            case WEB_MMR_ID:
                return MaskRules.maskWebMmrId(value);
            case ADDRESS:
                return MaskRules.maskAddress(value);
            case ADDRESS_DETAIL:
                return MaskRules.maskAddressDetail(value);
            case NAME_ADDRESS:
                return MaskRules.maskNameAddress(value);
            case BIRTHDAY:
                return MaskRules.maskBirthday(value);
            case ACCOUNT:
                return MaskRules.maskAccount(value);
            case CARD:
                return MaskRules.maskCard(value);
            case FULL:
                return MaskRules.maskFull(value);
            case CUSTOMS_CODE:
                return MaskRules.maskCustomsCode(value);
            default:
                return value;
        }
    }
}
