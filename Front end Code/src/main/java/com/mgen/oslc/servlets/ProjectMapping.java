package com.mgen.oslc.servlets;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.Set;

import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;

import com.mgen.oslc.services.JiraService;

public class ProjectMapping {

	public static void addProjectMapping(String ibmProject, String cbProject) throws IOException, JSONException {

		JSONObject jsonContent = new JSONObject();
		JSONObject mappings = new JSONObject();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			jsonContent = new JSONObject(content);
			mappings = jsonContent.getJSONObject("projectMapping");
		}

		JSONArray mappedProjects = new JSONArray();

		try {
			mappedProjects = mappings.getJSONArray(cbProject);
		} catch (Exception e) {

		}

		mappedProjects.put(ibmProject);
		mappings.put(cbProject, mappedProjects);

		jsonContent.put("projectMapping", mappings);

		try (FileWriter writer = new FileWriter(file)) {
			writer.write(mappings.toString(4));
		}

	}
	
	public static void addProjectMapping(JSONObject ibmProject, String cbProject) throws IOException, JSONException {
		JSONObject ibmOSLCConf = new JSONObject(
				"{" + "      \"referenceId\": " + Integer.MAX_VALUE + "," + "      \"typeId\": 10,"
						+ "      \"position\": " + Integer.MAX_VALUE + "," + "      \"label\": \"IBM OSLC Resources\","
						+ "      \"hidden\": true," + "      \"permission\": {" + "        \"type\": \"UNRESTRICTED\""
						+ "      }," + "      \"computedFieldReferences\": []" + "    }");

		JSONObject jsonContent = new JSONObject();
		JSONObject mappings = new JSONObject();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			jsonContent = new JSONObject(content);
			mappings = jsonContent.getJSONObject("projectMapping");
		}

		JSONArray mappedProjects = new JSONArray();

		try {
			mappedProjects = mappings.getJSONArray(cbProject);
		} catch (Exception e) {

		}

		mappedProjects.put(ibmProject);

//		JSONArray allTrackers = (JSONArray) JiraService
//				.makeHttpGetCall(JIRA_HOST + "/api/v3/projects/" + cbProject + "/trackers", null);
//
//		for (int i = 0; i < allTrackers.size(); i++) {
//			JSONObject trackerConfiguration = (JSONObject) JiraService.makeHttpGetCall(
//					JIRA_HOST + "/api/v3/tracker/" + allTrackers.getJSONObject(i).getString("id") + "/configuration",
//					null);
//			JSONArray fieldsArray = trackerConfiguration.getJSONArray("fields");
//			
//			
//			fieldsArray.add(ibmOSLCConf);
//
//			trackerConfiguration.put("fields", fieldsArray);
//
//			JiraService.makeHttpPostCall(JIRA_HOST + "/api/v3/tracker/configuration", trackerConfiguration);
//		}

		mappings.put(cbProject, mappedProjects);

		jsonContent.put("projectMapping", mappings);

		try (FileWriter writer = new FileWriter(file)) {
			writer.write(jsonContent.toString(4));
		}

	}

	public static void deleteProjectMapping(String ibmProject, String cbProject, String application, String type)
			throws IOException, JSONException {

		JSONObject jsonContent = new JSONObject();
		JSONObject mappings = new JSONObject();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			jsonContent = new JSONObject(content);
			mappings = jsonContent.getJSONObject("projectMapping");
		}

		JSONArray mappedProjects = new JSONArray();

		try {
			mappedProjects = mappings.getJSONArray(cbProject);
		} catch (Exception e) {

		}

		for (int i = 0; i < mappedProjects.length(); i++) {
			String projectUrl = mappedProjects.getJSONObject(i).getString("serviceProviderId");
			String linkType = mappedProjects.getJSONObject(i).getString("link-type");
			if (projectUrl.equals(ibmProject) && linkType.equals(type)) {
				mappedProjects.remove(i);
				break;
			}
		}

		if (mappedProjects.length() > 0) {
			mappings.put(cbProject, mappedProjects);
		} else {
			mappings.remove(cbProject);
		}

		jsonContent.put("projectMapping", mappings);

		try (FileWriter writer = new FileWriter(file)) {
			writer.write(jsonContent.toString(4));
		}
	}

	public static JSONObject getProjectLinkTypes(String jiraProject, String ibmProject)
			throws IOException, JSONException {
		JSONArray mappings = new JSONArray();
		JSONObject linkTypes = new JSONObject();
		JSONArray projectLinkTypes = new JSONArray();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			JSONObject data = new JSONObject(content);
			linkTypes = data.getJSONObject("link-types");
			mappings = data.getJSONObject("projectMapping").getJSONArray(jiraProject);
		}
		for (int i = 0; i < mappings.length(); i++) {
			String project = mappings.getJSONObject(i).getString("serviceProviderId");
			String linkType = mappings.getJSONObject(i).getString("link-type");
			if (project.equals(ibmProject)) {
				projectLinkTypes.put(linkTypes.getJSONObject(linkType));
			}
		}
		JSONObject simplifiedJSON = new JSONObject();
		for (int i = 0; i < projectLinkTypes.length(); i++) {
			JSONObject obj = projectLinkTypes.getJSONObject(i);
			Set<String> keys = obj.keySet();
			for (String key : keys) {
				simplifiedJSON.put(key, obj.getString(key));
			}
		}

		return simplifiedJSON;
	}

	public static String getIBMProjectId(String cbProject, String ibmProjectName, String applicationType)
			throws IOException, JSONException {
		JSONArray mappings = new JSONArray();
		JSONArray projects = new JSONArray();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			JSONObject data = new JSONObject(content);
			mappings = data.getJSONObject("projectMapping").getJSONArray(cbProject);
		}
		for (int i = 0; i < mappings.length(); i++) {
			JSONObject project = mappings.getJSONObject(i);
			if (ibmProjectName.equals(project.getString("name")) && applicationType.equals(project.getString("type"))) {
				String projectLink = project.getString("serviceProviderId");
				return projectLink.substring(projectLink.lastIndexOf("/") + 1);
			}
		}

		return null;
	}

	public static JSONObject getLinkTypes(String link) throws IOException, JSONException {
		JSONObject linkTypes = new JSONObject();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			JSONObject jsonContent = new JSONObject(content);
			linkTypes = jsonContent.getJSONObject("link-types").getJSONObject(link);
		}
		return linkTypes;
	}
}
