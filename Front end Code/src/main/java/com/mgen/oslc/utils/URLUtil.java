package com.mgen.oslc.utils;

public class URLUtil {

	public static String getHost(String requestURL, String contextPath) {
		return requestURL.split(contextPath)[0];
	}

	public static String getBaseURI(String requestURL, String contextPath) {
		String baseURI = requestURL.split(contextPath)[0];

		return baseURI;
	}

	public static String getSecureBaseURI(String requestURL,String context) {
		String baseUri = requestURL.split(context)[0];
		baseUri = baseUri.replaceAll("http:", "https:");
		 return baseUri;
	}

	public static String getSecureURI(String url) {
		return url.replaceAll("http:", "https:");
	}
}
