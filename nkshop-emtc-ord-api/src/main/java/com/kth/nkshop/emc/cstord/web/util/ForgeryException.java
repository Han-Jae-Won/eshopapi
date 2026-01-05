package com.kth.nkshop.emc.cstord.web.util;

/**
 * 위조가 발생하였을 경우에 발생되는 Exception
 * 
 * @author <a href="mailto:ky.son@kt.com"><b>손근양</b></a>
 * @since 2013. 4. 25.
 * @version 1.0.0
 * @see Exception
 * @linkplain JDK 6.0
 */
public class ForgeryException extends Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7629068588175626170L;

	public ForgeryException() {
		super();
	}

	public ForgeryException(String message) {
		super(message);
	}

	public ForgeryException(String message, Throwable cause) {
		super(message, cause);
	}

	public ForgeryException(Throwable cause) {
		super(cause);
	}

}
