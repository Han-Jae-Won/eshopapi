package com.kth.nkshop.emtc.dsp.api.model;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum DspCrnEnum {
    PRD_VRT_ONE_COL("0001", "상품세로1단"),
    PRD_VRT_TWO_COL_STD("0002", "상품세로2단일반"),
    PRD_VRT_TWO_COL_SMY("0003", "상품세로2단요약"),
    PRD_VRT_TWO_HALF_COL("0004", "상품세로2.5단"),
    PRD_WDTH_BIG("0005", "상품 - 가로(대)"),
    PRD_WDTH_MEDIUM("0006", "상품 - 가로(중)"),
    PRD_WDTH_SMALL("0007", "상품 - 가로(소)"),
    IMG_WDTH_CMN("0008", "이미지 - 가로(일반)"),
    IMG_WDTH_EXPLORER("0009", "이미지 - 가로(탐색)"),
    IMG_AND_PRD_SET("0010", "이미지/상품 SET"),
    ICON_BNR("0011", "아이콘 배너"),
    SHORT_FORM_LIST("0012", "숏폼 (List)"),
    SHORT_FORM_FULL("0013", "숏폼 (Full)"),
    CPN("0014", "쿠폰"),
    HERO_A("0015", "Hero A (동영상/상품)"),
    HERO_B("0016", "Hero B (동영상/포토카드)"),
    HERO_C("0017", "Hero C (상품/카드슬라이드)"),
    HERO_D("0018", "Hero D (상품/원형슬라이드)"),
    HERO_E("0019", "Hero E (상품/카드덱)"),
    DYNAMIC_A("0020", "Dynamic A (밀어서 펼치기)"),
    DYNAMIC_B("0021", "Dynamic B (옆에서 나오기)"),
    DYNAMIC_C("0022", "Dynamic C (아래로 펼쳐지기)"),
    HTML("0023", "HTML"),
    ON_AIR_CMN("0024", "On Air (일반)"),
    ON_AIR_DISC("0025", "On Air (탐색)"),
    DISCOUNT_HOME("0026", "특가(홈)"),
    DISCOUNT_SPDP("0027", "특가(기획전)"),
    PGM("0028", "PGM"),
    RANK("0029", "랭킹"),
    RMD_RCNT_PRD("0030", "추천-최근 본 상품"),
    RMD_RCNT_SRWR("0031", "추천-최근 검색어"),
    SHARE("0032", "공유하기"),
    PGM_GRP("0033", "기획 PGM - 그룹"),
    PGM_TAB("0034", "기획 PGM - 목록 TAB"),
    PGM_RVW("0035", "기획 PGM - 기대평"),
    PGM_PRD_GRP("0036", "기획 PGM - 상품그룹"),
    PAYBOOC_MIDDLE_BUTTON_CAUTION("0037", "페이북 - 중간 Button/유의사항"),
    PAYBOOC_PRD_VRT_ONE("0038", "상품 - 세로 1단 (페이북 전용)"),
    PAYBOOC_DISCOUNT_SPDP("0039", "특가 - 기획전 (페이북 전용)"),
    SPDP_CAUTION("0040", "기획전 - 유의사항"),
    RECOMMEND_TV_ONAIR("0041", "추천_TV 온에어"),
    RECOMMEND_TV_PLUS("0042", "추천_TV 플러스"),
    RECOMMEND_TV_HOMESHOPPING("0043", "추천_TV 홈쇼핑"),
    KTMEMBERSHIP_BUTTON_HTML("0044", "KT멤버십 - Button / HTML"),
    COMMENT("0045", "참여형(댓글)")
    ;

    private final String dpCrnNo;
    private final String dpCrnNm;

    DspCrnEnum(String dpCrnNo, String dpCrnNm) {
        this.dpCrnNo = dpCrnNo;
        this.dpCrnNm = dpCrnNm;
    }

    public static DspCrnEnum lookup(String dpCrnNo) {
        return Arrays.stream(DspCrnEnum.values())
                .filter(v -> v.getDpCrnNo().equals(dpCrnNo))
                .findFirst()
                .orElse(null);
    }
}
