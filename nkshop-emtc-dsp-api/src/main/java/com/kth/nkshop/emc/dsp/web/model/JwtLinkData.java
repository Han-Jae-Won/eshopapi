package com.kth.nkshop.emc.dsp.web.model;

import lombok.Data;

@Data
public class JwtLinkData {
    JwtLinkTokenVerifyResultEnum result;
    String issuer;
    String allCoId;
}
