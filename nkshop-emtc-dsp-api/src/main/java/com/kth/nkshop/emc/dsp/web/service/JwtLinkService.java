package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emc.dsp.web.model.JwtLinkData;

public interface JwtLinkService {
    public JwtLinkData parse(String token);
}
