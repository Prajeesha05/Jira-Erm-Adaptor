package com.mgen.oslc.manager;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import javax.ws.rs.core.UriBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MgenResourceFactory {
	private static final Logger log = LoggerFactory.getLogger(MgenResourceFactory.class);

	public static URI constructURIForRequirement(final String serviceProviderId, final String requirementId,final String basePath) {
		Map<String, Object> pathParameters = new HashMap<>();
		pathParameters.put("serviceProviderId", serviceProviderId);
		pathParameters.put("requirementId", requirementId);
		String instanceURI = "serviceProviders/{serviceProviderId}/resources/requirements/{requirementId}";
		final UriBuilder builder = UriBuilder.fromUri(basePath);
		URI buildFromMap = builder.path(instanceURI).buildFromMap(pathParameters);
		return buildFromMap;
	}

	/**
	 * method to constructLinkForRequirement-Test
	 *
	 * @param requirementId
	 * @param label
	 * @return
	 */
//	private static Link constructLinkForRequirement(final String serviceProviderId, final String requirementId,
//			final String label) {
//		return new Link(constructURIForRequirement(serviceProviderId, requirementId), label);
//	}
//
//	/**
//	 * method to constructLinkForRequirement-Test
//	 *
//	 * @param requirementId
//	 * @return
//	 */
//	private static Link constructLinkForRequirement(final String serviceProviderId, final String requirementId) {
//		return new Link(constructURIForRequirement(serviceProviderId, requirementId));
//	}

}
