package com.mgen.oslc.manager;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

import javax.servlet.ServletContextEvent;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//import com.mgen.oslc.resources.Requirement;
import com.mgen.oslc.services.JiraService;

/**
 *
 */
/**
 *
 */
public class AdapterManager {

	private static final Logger log = LoggerFactory.getLogger(AdapterManager.class);
	public static String REALM = null;
	public static String IAPP_BASE_URL = null;
	public static String IAPP_TYPE = null;
	public static String IAPP_NAME = null;
	private static String servletBase = null;
	private static String ServiceBase = null;
	private static Properties props;

	static {
		props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			// props.load(AdapterManager.class.getResourceAsStream("/config.properties"));
			IAPP_BASE_URL = props.getProperty("iAppBaseUrl");
			REALM = props.getProperty("realmName");
			IAPP_NAME = props.getProperty("iAppName");
			IAPP_TYPE = props.getProperty("iAppType");

			if (IAPP_NAME == "" || IAPP_NAME == null) {
				IAPP_NAME = AdapterConfigurations.IAPP_NAME;
			}
			if (IAPP_TYPE == "" || IAPP_TYPE == null) {
				IAPP_TYPE = AdapterConfigurations.IAPP_TYPE;
			}
			if (REALM == "" || REALM == null) {
				REALM = AdapterConfigurations.REALM;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// public AdapterManager() {
	// 	props = new Properties();
	// 	try {
	// 		File configFile = new File("config.properties");
	// 		props.load(new FileInputStream(configFile));
	// 		IAPP_BASE_URL = props.getProperty("iAppBaseUrl");
	// 		REALM = props.getProperty("realmName");
	// 		IAPP_NAME = props.getProperty("iAppName");
	// 		IAPP_TYPE = props.getProperty("iAppType");

	// 		if (IAPP_NAME == "" || IAPP_NAME == null) {
	// 			IAPP_NAME = AdapterConfigurations.IAPP_NAME;
	// 		}
	// 		if (IAPP_TYPE == "" || IAPP_TYPE == null) {
	// 			IAPP_TYPE = AdapterConfigurations.IAPP_TYPE;
	// 		}
	// 		if (REALM == "" || REALM == null) {
	// 			REALM = AdapterConfigurations.REALM;
	// 		}

	// 	} catch (IOException e) {
	// 		e.printStackTrace();
	// 		log.info("Error in Adapter Manger");
	// 	}
	// }

//	public static void contextInitializeServletListener(final ServletContextEvent servletContextEvent) {
//		String basePath = generateBasePath(servletContextEvent);
//		servletBase = basePath;
//		ServiceBase = basePath + SERVICE_PATH;
//		System.setProperty(SYSTEM_PROPERTY_NAME_REGISTRY_URI, basePath + SERVICE_PATH + "/catalog/singleton");
//		log.info("AdapterManager:contextInitializaeServletListener::baseService:::" + basePath + SERVICE_PATH
//				+ "/catalog/singleton");
//	}

	public static void contextDestroyServletListener(ServletContextEvent servletContextEvent) {
	}

	public static String getServletBase() {
		return servletBase;
	}

	public static String getAdapterServiceBase() {
		return ServiceBase;
	}

//	private static String generateBasePath(final ServletContextEvent servletContextEvent) {
//		String basePath = basePathUrl;
//		return basePath;
//	}

//	public static void createRequirement(Requirement aResource, String serviceProviderId) {
//
//	}

	public static List<ServiceProviderInfo> getServiceProviderInfos(HttpServletRequest httpServletRequest) {
		return JiraService.getProjects();
	}

//	public static Requirement getRequirement(HttpServletRequest httpServletRequest, final String requirementId,
//			String serviceProviderId) {
//		Requirement aResource = null;
//		String basePath = getContextUrl(httpServletRequest) + "/services";
//		try {
//			aResource = new Requirement(MgenResourceFactory.constructURIForRequirement(serviceProviderId, requirementId, basePath));
//
//		} catch (Exception e) {
//			log.info("Exception " + e);
//		}
//		return aResource;
//	}

	public static JsonArray getTenantItem() {
		// TODO Auto-generated method stub
		return null;
	}

	public static JsonObject getTenantAppItem(HttpServletRequest httpServletRequest, String requirementId, String v) {
		// TODO Auto-generated method stub
		return null;
	}

	public static JsonObject getTenantAppItem(String requirementId, String v) {
		// TODO Auto-generated method stub
		return null;
	}

	public static String getRequestUrl(HttpServletRequest httpServletRequest) {
		StringBuffer requestURL = httpServletRequest.getRequestURL();
	    String queryString = httpServletRequest.getQueryString();

	    if (queryString == null) {
	        return requestURL.toString();
	    } else {
	        return requestURL.append('?').append(queryString).toString();
	    }
	}

	public static String getContextUrl(HttpServletRequest httpServletRequest) {
		String scheme = httpServletRequest.getScheme();
		String serverName = httpServletRequest.getServerName();
		int serverPort = httpServletRequest.getServerPort();
		String contextPath = httpServletRequest.getContextPath();
		String baseUrl = scheme + "://" + serverName + ((serverPort == 80 || serverPort == 443) ? "" : ":" + serverPort)
				+ contextPath;
		return baseUrl;
	}

}
