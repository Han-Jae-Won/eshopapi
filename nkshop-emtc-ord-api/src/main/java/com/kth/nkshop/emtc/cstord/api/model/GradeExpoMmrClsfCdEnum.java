package com.kth.nkshop.emtc.cstord.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.logstash.logback.encoder.org.apache.commons.lang3.StringUtils;

@Getter
@RequiredArgsConstructor
public enum GradeExpoMmrClsfCdEnum {
    WALL("001", "240", "001"),
    WEM("002", "240", "002"),
    W15("003", "240", "003"),
    WEM15("099", "240", "099"),

    SAll("101", "230", "001"),
    SEM("102", "230", "002"),
    S15("103", "230", "003"),
    SEM15("199", "230", "099"),

    GAll("201", "220", "001"),
    GEM("202", "220", "002"),
    G15("203", "220", "003"),
    GEM15("299", "220", "099"),

    VAll("301", "210", "001"),
    VEM("302", "210", "002"),
    V15("303", "210", "003"),
    VEM15("399", "210", "099"),

    VVAll("401", "200", "001"),
    VVEM("402", "200", "002"),
    VV15("403", "200", "003"),
    VVEM15("499", "200", "099");

    private final String code;
    private final String cstGdTpCd;
    private final String expoMmrClsfCd;

    public static GradeExpoMmrClsfCdEnum toEnum(String cstGdTpCd, String expoMmrClsfCd) {
        if (StringUtils.isAnyEmpty(cstGdTpCd, expoMmrClsfCd)) {
            return WALL;
        }

        for (GradeExpoMmrClsfCdEnum e : values()) {
            if (e.cstGdTpCd.equals(cstGdTpCd) && e.expoMmrClsfCd.equals(expoMmrClsfCd)) {
                return e;
            }
        }
        return WALL;
    }
}
