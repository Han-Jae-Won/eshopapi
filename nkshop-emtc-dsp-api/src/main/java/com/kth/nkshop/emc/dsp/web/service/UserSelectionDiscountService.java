package com.kth.nkshop.emc.dsp.web.service;

import com.kth.nkshop.emtc.domain.dsp.product.DiscountSelectionResult;
import com.kth.nkshop.emtc.domain.dsp.product.UserDiscountSelectionRequest;

public interface UserSelectionDiscountService {
    DiscountSelectionResult calculateDiscountByUserSelection(UserDiscountSelectionRequest request);
}
