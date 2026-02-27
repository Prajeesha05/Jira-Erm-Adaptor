package com.mgen.oslc.services;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response.Status;

import org.eclipse.lyo.oslc4j.core.model.Publisher;
import org.eclipse.lyo.oslc4j.core.model.ServiceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.manager.ServiceProviderInfo;

public class ServiceProviderCatalogSingleton {
	private static final Logger log = LoggerFactory.getLogger(AdapterManager.class);

	private ServiceProviderCatalogSingleton() {
		super();
	}

	public static ServiceProvider getServiceProvider(HttpServletRequest httpServletRequest,
			final String serviceProviderId) {

		String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);

		List<ServiceProviderInfo> serviceProviderInfos = AdapterManager.getServiceProviderInfos(httpServletRequest);
		ServiceProviderInfo serviceProviderInfo = null;

		for (ServiceProviderInfo element : serviceProviderInfos) {
			if (element.getServiceProviderId().equals(serviceProviderId)) {
				serviceProviderInfo = element;
			}
		}

		String serviceProviderName = serviceProviderInfo.name;
		String title = String.format(serviceProviderName);
		String description = String.format("%s (id: %s; kind: %s)", "", serviceProviderId, "Service Provider");
		Publisher publisher = null;
		Map<String, Object> parameterMap = new HashMap<>();
		parameterMap.put("serviceProviderId", serviceProviderInfo.serviceProviderId);
		try {
			ServiceProvider aServiceProvider = new ServiceProvider();
			aServiceProvider.setAbout(new URI(baseUrl));
//			aServiceProvider.setIdentifier("/" + serviceProviderId);
			aServiceProvider.setIdentifier(serviceProviderId);
			aServiceProvider.setTitle(title);
			aServiceProvider.setDescription(description);
			aServiceProvider.setPublisher(publisher);
			return aServiceProvider;
		} catch (URISyntaxException e) {
			e.printStackTrace();
		}
		throw new WebApplicationException(Status.NOT_FOUND);
	}

}
