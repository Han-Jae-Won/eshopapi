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
package com.kth.nkshop.emtc.cstord.api.config.logback;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;

/**
 * <p>logback 로그 필터: jdbc 관련 로그 필터링</p>
 *
 * @author removealot
 * @since 2019. 5. 31.
 *
 * <pre>
 * << 개정이력(Modification Information) >>
 * 수정일                      수정자               수정내용
 * -------------  ----------  -------------------
 * 2019. 5. 31.   removealot  최초 생성
 * </pre>
 */
public class JdbcFilter extends Filter<ILoggingEvent> {

	/**
	 * <p><b>만약 타당한 이유 없이 생략되는 로그가 있다면 이 메서드 전체를 try-catch 해서 볼 것</b></p>
	 *
	 * @author removealot
	 * @since 2019. 6. 25.
	 * @param event
	 * @return
	 */
	@Override
	public FilterReply decide(ILoggingEvent event) {
		// 이 필터는 log4j2 출력에만 작동함. 나머지는 무조건 통과
		if (!event.getLoggerName().equals("log4jdbc.log4j2")) {
			return FilterReply.NEUTRAL;
		}
		String logMessage = event.getMessage();
		int secondDotIndex = logMessage.indexOf(".", 4);
		if (secondDotIndex < 0 || secondDotIndex > 30) { // 두 번째 온점이 없거나 첫 번째에서 너무 멀면 그냥 통과
			return FilterReply.NEUTRAL;
		}
		String messageHead = logMessage.substring(logMessage.indexOf(".") + 2, secondDotIndex);
		switch (messageHead) {
			case "ResultSet":
			case "PreparedStatement":
			case "Connection":
				return FilterReply.DENY;
			default:
				return FilterReply.NEUTRAL;
		}
	}
}
