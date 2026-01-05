/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */
package com.kth.nkshop.emtc.dsp.api.config.logback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JdbcFilter 테스트 유닛
 *
 * @author removealot
 * @since 2019. 6. 25.
 * @version 
 * @see
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 *
 * 수정일                      수정자          수정내용
 * -------------  -------  -------------------
 * 2019. 6. 25.  removealot  최초 생성
 * </pre>
 */
public class JdbcFilterTest {
	private static final Logger LOG = LoggerFactory.getLogger(JdbcFilterTest.class);
	
	public static void main(String[] args) {
		final String a = "5. SELECT /*ProductMapper|getGoodsAssessmentListTotalCnt*/ COUNT(A.GDAS_NO) AS totalCnt FROM EMC_GDAS_S A JOIN ORD_CST_D C ON A.CST_ID = C.CST_ID JOIN PRD_PRD_M M ON A.PRD_ID = M.PRD_ID JOIN ORD_ORD_BSC_D D ON A.ORD_ID = D.ORD_ID AND A.ORD_SEQ = D.ORD_SEQ LEFT JOIN PRD_PRD_IMG_D IMG ON (IMG.PRD_ID = D.PRD_ID /*EC*/ AND IMG.IMG_CLSF_CD = 'BASE' AND IMG.IMG_SZ_CLSF_CD = '199') WHERE 1=1 AND A.PRD_ID = '238962' AND A.DP_YN = 'Y' AND A.DEL_YN = 'N'  {executed in 4 ms}";
		final String b = "6. UPDATE EMC_GDAS_S /*ProductMapper|removeGoodsAssessment*/ SET MDFPR_ID = 'MC' , MDF_DTM = SYSDATE , DEL_YN = 'Y' WHERE GDAS_NO = '2' AND CST_ID = '201904165034' AND PRD_ID = '238962'  {executed in 10 ms}";
		final String c = "6. UPDATE EMC_PRD_EVAL_SCR_S /*ProductMapper|removeProductEvaluationScore*/ SET GDAS_CUNT = GDAS_CUNT - 1 , GDAS_SUM_SCR = GDAS_SUM_SCR - 0 , MDFPR_ID = 'MC' , MDF_DTM = SYSDATE WHERE PRD_ID = '238962'  {executed in 17 ms}";
		
		checkIndexOf(a);
		checkIndexOf(b);
		checkIndexOf(c);
	}
	
	private static void checkIndexOf(String logMessage) {
		LOG.debug("first dot index: {}, second dot index: {}", logMessage.indexOf("."), logMessage.indexOf(".", 4));
		if (logMessage.indexOf(".", 4) < 0) {
			LOG.debug("second dot is missing.");
			LOG.debug(logMessage);
			return;
		}
		if (logMessage.indexOf(".", 4) > 30) {
			LOG.debug("second dot is too far.");
			LOG.debug(logMessage);
			return;
		}
		// 위 둘의 경우는 그냥 출력하는게 맞음.
		String messageHead = logMessage.substring(logMessage.indexOf(".") + 2, logMessage.indexOf(".", 4));
		LOG.debug(messageHead);
	}
}
