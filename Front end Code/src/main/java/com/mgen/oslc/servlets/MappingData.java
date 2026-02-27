package com.mgen.oslc.servlets;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MappingData {

	private Map<String, String> userMap = new HashMap<>();
	private List<String> licensedUsers = new ArrayList<>();

	public Map<String, String> getUserMap() {
		return userMap;
	}

	public void setUserMap(Map<String, String> userMap) {
		this.userMap = userMap;
	}

	public List<String> getLicensedUsers() {
		return licensedUsers;
	}

	public void setLicensedUsers(List<String> licensedUsers) {
		this.licensedUsers = licensedUsers;
	}

}
