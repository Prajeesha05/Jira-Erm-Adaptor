package com.mgen.oslc.utils;

public class LinkModel {
	private String source;
	private String target;
	private String type;
	private String oslcConfig;
	private String component;
	
	public LinkModel() {
    }

	public LinkModel(String source, String target, String type, String oslcConfig, String component) {
		this.source = source;
		this.target = target;
		this.type = type;
		this.oslcConfig = oslcConfig;
		this.component = component;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getTarget() {
		return target;
	}

	public void setTarget(String target) {
		this.target = target;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getOslcConfig() {
		return oslcConfig;
	}

	public void setOslcConfig(String oslcConfig) {
		this.oslcConfig = oslcConfig;
	}

	public String getComponent() {
		return component;
	}

	public void setComponent(String component) {
		this.component = component;
	}

}
