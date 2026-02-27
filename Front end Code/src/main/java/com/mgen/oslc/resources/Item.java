package com.mgen.oslc.resources;

public class Item {

	private String id;
	private String name;
	private String key;
	private String status;
	private String type;

	public Item(String id, String name,String key ,String status,String type) {
		this.id = id;
		this.name = name;
		this.key = key;
		this.status= status;
		this.type=type;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}


	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
