package com.kth.nkshop.emtc.cstord.api.service;

import com.kth.nkshop.emc.common.exception.RestException;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerRVO;
import com.kth.nkshop.emtc.domain.giftishow.GiftiShowPOSBalanceCheckerSVO;


/**
 * [class 설명]
 *
 * @author taeyong
 * @version 1.0.0
 * @see <pre>
 * << 개정이력(Modification information) >>
 *
 *    수정일        수정자        수정내용
 * -------------    ---------      ------------
 * 2025.06.24.    taeyong        최초작성
 *      </pre>
 * @since 2025.06.24.
 */
public interface GiftishowPosService {
	/**
	 * 금액권잔액확인
	 * @param svo
	 * @return List<GSPointListVo>
	 * @throws RestException
	 */
	public GiftiShowPOSBalanceCheckerRVO getGiftishowposBlanceChecker(GiftiShowPOSBalanceCheckerSVO svo) throws RestException;
}
