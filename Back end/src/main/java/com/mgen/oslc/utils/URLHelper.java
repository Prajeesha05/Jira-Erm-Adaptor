package com.mgen.oslc.utils;

import javax.servlet.http.HttpServletRequest;

public class URLHelper {

	public static String getBaseURL(HttpServletRequest request) {
		String full = request.getRequestURL().toString();
		String context = request.getServletPath();
		return full.substring(0, full.length() - context.length());
	}

}
