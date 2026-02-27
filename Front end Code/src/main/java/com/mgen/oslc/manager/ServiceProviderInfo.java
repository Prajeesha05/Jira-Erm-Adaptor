package com.mgen.oslc.manager;

public class ServiceProviderInfo {
	public String name;
	public String serviceProviderId;

	public ServiceProviderInfo(String name, String serviceProviderId) {
		this.name = name;
		this.serviceProviderId = serviceProviderId;
	}

	public ServiceProviderInfo() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getServiceProviderId() {
		return serviceProviderId;
	}

	public void setServiceProviderId(String serviceProviderId) {
		this.serviceProviderId = serviceProviderId;
	}

}
