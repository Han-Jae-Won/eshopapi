package com.kth.nkshop.emtc.cstord.api.errorCode.promotion;

import com.kth.nkshop.emc.common.exception.errorCode.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProvideCouponErrorCode implements ErrorCode {
    EVENT_NOT_AVAILABLE("PRVD_CPN_001", "이벤트 참여기간이 아닙니다."),
    EMPLOYEE_NOT_ALLOWED("PRVD_CPN_002", "임직원 참여가 제한된 이벤트입니다."),
    NOT_ALLOWED("PRVD_CPN_003", "해당 이벤트의 참여 대상이 아닙니다."),
    COUPON_NOT_FOUND("PRVD_CPN_004", "쿠폰정보가 존재하지 않습니다."),
    COUPON_SOLD_OUT("PRVD_CPN_005", "쿠폰이 모두 소진되었습니다."),
    COUPON_ALREADY_DOWNLOADED("PRVD_CPN_006", "쿠폰을 이미 다운받으셨습니다."),
    ALL_COUPON_ALREADY_DOWNLOADED("PRVD_CPN_007", "모든 쿠폰을 다운받으셨습니다."),

    // 11: 신규회원가입
    NOT_NEW_CUSTOMER("PRVD_CPN_008", "이벤트 기간 내 가입하신 회원만 참여 가능합니다."),
    HAS_PURCHASE_HISTORY("PRVD_CPN_009", "구매 이력이 있으시네요. 구매하셨던 회원님은 쿠폰 혜택을 받으실 수 없어요."),

    // 19: 첫구매
    NOT_FIRST_BUYER("PRVD_CPN_010", "이벤트 기간 내 첫구매하신 회원만 참여 가능합니다."),

    // 22: 광고성 SMS 동의
    NOT_AGREE_SMS("PRVD_CPN_011", "SMS 수신동의하신 회원만 참여 가능합니다."),

    // 33: 비밀번호 변경
    NOT_CHANGED_PASSWORD("PRVD_CPN_012", "비밀번호 변경 완료한 회원만 참여 가능합니다."),

    // 37: 맞춤형 상품 혜택 안내 동의
    NOT_AGREE_RECOMMEND("PRVD_CPN_013", "수신 동의하신 회원님만 참여 가능합니다. 맞춤형 상품 혜택 안내 수신동의 하시겠어요 ?"),

    EVENT_NOT_FOUND("PRVD_CPN_014", "이벤트 정보가 존재하지 않습니다."),
    COUPON_PROVIDE_FAIL("PRVD_CPN_015", "쿠폰 발급에 실패하였습니다. 잠시 후 다시 시도해 주세요."),
    NOT_GRADE_TARGET("PRVD_CPN_016", "통합회원만 응모 가능합니다.\n마이쇼핑 상단에서 '통합회원 전환'을 클릭 해주세요."),
    ;



    private final String code;
    private final String message;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

}
