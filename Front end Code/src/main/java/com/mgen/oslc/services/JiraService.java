package com.mgen.oslc.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Properties;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgen.oslc.manager.ServiceProviderInfo;
import com.mgen.oslc.resources.Item;
import com.mgen.oslc.servlets.Mapping;
import com.mgen.oslc.utils.Encryptor;

public class JiraService {

	private static final Logger log = LoggerFactory.getLogger(JiraService.class);

	private static String AUTH;
	private static String E_AUTH;
	private static String AUTH_HEADER;
	private static String JIRA_HOST;
	private static String JIRA_CUSTOM_FIELD;

	static {
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			JIRA_HOST = props.getProperty("jiraHost");
			JIRA_CUSTOM_FIELD = props.getProperty("jiraCustomField");
			E_AUTH = props.getProperty("jiraCredentials");
			AUTH = Encryptor.decrypt(props.getProperty("jiraCredentials"));
			AUTH_HEADER = "Basic " + Base64.getEncoder().encodeToString(AUTH.getBytes(StandardCharsets.UTF_8));
		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

	public static List<ServiceProviderInfo> getProjects() {
		String endpoint = JIRA_HOST + "/rest/api/3/project";
		return parseServiceProviderInfo((JSONArray) makeHttpGetCall(endpoint));
	}

	public static JSONObject getDetails(String uri) {
		String endpoint = JIRA_HOST + "/rest/api/3/issue/" + uri;
		return (JSONObject) makeHttpGetCall(endpoint, null);
	}

	public static String updateCustomfield(String issueId, JSONArray contents, String auth) {
		if (contents == null) {
			contents = new JSONArray();
		}
		String endpoint = JIRA_HOST + "/rest/api/3/issue/" + issueId;
		try {
			String jsonString = contents.toString();
			JSONObject textContent = new JSONObject();
			textContent.put("type", "text");
			textContent.put("text", jsonString);
			JSONArray paragraphContentArray = new JSONArray();
			paragraphContentArray.put(textContent);

			JSONObject paragraphObj = new JSONObject();
			paragraphObj.put("type", "paragraph");
			paragraphObj.put("content", paragraphContentArray);

			JSONArray contentArray = new JSONArray();
			contentArray.put(paragraphObj);

			JSONObject customFieldObj = new JSONObject();
			customFieldObj.put("type", "doc");
			customFieldObj.put("version", 1);
			customFieldObj.put("content", contentArray);

			JSONObject fieldsObj = new JSONObject();
			fieldsObj.put(JIRA_CUSTOM_FIELD, customFieldObj);

			JSONObject finalPayload = new JSONObject();
			finalPayload.put("fields", fieldsObj);

			if (auth != null)
				makeHttpPutCall(endpoint, finalPayload, auth);
			else
				makeHttpPutCall(endpoint, finalPayload);

			return "Updated";

		} catch (Exception e) {
			e.printStackTrace();
			return "Error updating custom field: " + e.getMessage();
		}
	}

//	public static JSONObject getDetails(String uri, String credentials) {
//		String endpoint = CB_HOST + "/rest" + uri;
//		return (JSONObject) makeHttpGetCall(endpoint, null, credentials);
//	}

	public static JSONArray getUserDetails(String uri, String credentials) {
		String endpoint = JIRA_HOST + "/rest/users";
		return (JSONArray) makeHttpGetCall(endpoint, null, credentials);
	}

	public static JSONObject runQuery(String uri, String credentials, String page) {
		String encodedUrl = uri;
		try {
			encodedUrl = URLEncoder.encode(uri, StandardCharsets.UTF_8.toString());
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		String endpoint = JIRA_HOST + "/rest/query/page/" + page + "?queryString=" + encodedUrl + "&pagesize=500";
		return (JSONObject) makeHttpGetCall(endpoint, null, credentials);
	}

	public static JSONObject getBasicIssueDetails(String issueId, String credentials) {
		String endpoint = JIRA_HOST + "/rest/api/3/issue/" + issueId;
		return (JSONObject) makeHttpGetCall(endpoint, null, credentials);
	}

	public static JSONObject getCompleteIssueDetails(String issueId) {
		String endpoint = JIRA_HOST + "/rest/api/3/issue/" + issueId;

		return (JSONObject) makeHttpGetCall(endpoint, null);
	}
	public static JSONArray getCustomAttributeDetails(String issueId, String credentials) {

	    JSONArray jsonArray = new JSONArray();
	    String endpoint = JIRA_HOST + "/rest/api/3/issue/" + issueId + "?fields=" + JIRA_CUSTOM_FIELD;

	    Object response = makeHttpGetCall(endpoint, null, credentials);

	    if (response == null) {
	        System.err.println("ERROR: HTTP GET call returned null");
	        return jsonArray;
	    }

	    if (!(response instanceof JSONObject)) {
	        System.err.println("Unexpected response type");
	        return jsonArray;
	    }

	    JSONObject data = (JSONObject) response;

	    try {

	        // ✅ Check if this is an error wrapper (status present)
	        if (data.has("status") && data.getInt("status") != 200) {

	            int status = data.getInt("status");
	            JSONObject body = data.optJSONObject("body");

	            String errorMessage = "Unknown error";

	            if (body != null && body.has("errorMessages")) {
	                JSONArray errors = body.getJSONArray("errorMessages");
	                if (errors.length() > 0) {
	                    errorMessage = errors.getString(0);
	                }
	            }

	            System.err.println("Jira API Error (" + status + "): " + errorMessage);

	            // ✅ Send error as response array (structured)
	            JSONObject errorObj = new JSONObject();
	            errorObj.put("status", status);
	            errorObj.put("message", errorMessage);

	            jsonArray.put(errorObj);
	            return jsonArray;
	        }

	        // ✅ Normal Success Flow
	        JSONObject fields = data.getJSONObject("fields");

	        if (!fields.has(JIRA_CUSTOM_FIELD) || fields.isNull(JIRA_CUSTOM_FIELD)) {
	            return jsonArray;
	        }

	        JSONObject cf = fields.getJSONObject(JIRA_CUSTOM_FIELD);
	        JSONArray contentArr = cf.getJSONArray("content");

	        if (contentArr.length() == 0) {
	            return jsonArray;
	        }

	        JSONObject paragraph = contentArr.getJSONObject(0);
	        JSONArray innerContent = paragraph.getJSONArray("content");

	        if (innerContent.length() == 0) {
	            return jsonArray;
	        }

	        JSONObject textObj = innerContent.getJSONObject(0);
	        String text = textObj.getString("text").trim();

	        if (text.startsWith("[")) {
	            jsonArray = new JSONArray(text);
	        }

	    } catch (JSONException e) {
	        System.err.println("JSON Parsing Error: " + e.getMessage());
	        e.printStackTrace();
	    }

	    return jsonArray;
	}

//	public static JSONArray getCustomAttributeDetails(String issueId, String credentials) {
//		JSONObject fields;
//		JSONArray jsonArray = new JSONArray();
//		String endpoint = JIRA_HOST + "/rest/api/3/issue/" + issueId + "?fields=" + JIRA_CUSTOM_FIELD;
//		// JSONObject data = (JSONObject) makeHttpGetCall(endpoint, null);
//		JSONObject data = (JSONObject) makeHttpGetCall(endpoint, null, credentials);
//
//		if (data == null) {
//			System.err.println("ERROR: HTTP GET call returned null data for issue: " + issueId);
//			return jsonArray;
//		}
//		try {
//			fields = data.getJSONObject("fields");
//			if (!fields.has(JIRA_CUSTOM_FIELD) || fields.isNull(JIRA_CUSTOM_FIELD)) {
//				return jsonArray;
//			}
//			JSONObject cf = fields.getJSONObject(JIRA_CUSTOM_FIELD);
//			JSONArray contentArr = cf.getJSONArray("content");
//			if (contentArr == null || contentArr.length() == 0) {
//				return jsonArray;
//			}
//			JSONObject paragraph = contentArr.getJSONObject(0);
//
//			// 6. Safely get the inner 'content' array
//			JSONArray innerContent = paragraph.getJSONArray("content");
//			if (innerContent == null || innerContent.length() == 0) {
//				return jsonArray;
//			}
//
//			JSONObject textObj = innerContent.getJSONObject(0);
//
//			String text = textObj.getString("text");
//
//			jsonArray = new JSONArray(text);
//
//		} catch (JSONException e) {
//
//			System.err.println("JSON Parsing Error during extraction: " + e.getMessage());
//			e.printStackTrace();
//		} catch (Exception e) {
//			System.err.println("An unexpected error occurred: " + e.getMessage());
//			e.printStackTrace();
//		}
//
//		return jsonArray;
//	}

	public static int getItemHistory(String id) throws JSONException {
		Object response = makeHttpGetCall(JIRA_HOST + "/rest/api/3/issue/" + id + "/changelog", null);
		int history_count = 0;

		history_count = ((JSONObject) response).optInt("total", 0);
		return history_count;
	}

	public static void updateTrackerItem(String itemId, JSONObject artifact, String credentials, String baseUrl) {
		String endpoint = JIRA_HOST + "/rest/item";
		JSONObject response = (JSONObject) makeHttpGetCall(endpoint + "/" + itemId, null, credentials);
		JSONObject jsonData = new JSONObject();
		try {
			jsonData.put("id", itemId);
			JSONObject resource = new JSONObject();
			resource.put("title", artifact.getJSONObject("name"));
			resource.put("resourceURL", artifact.getString("artifactURI"));
			resource.put("revision", artifact.getString("revision"));
			resource.put("project", artifact.getString("project"));
			resource.put("preview", artifact.getString("preview"));
			resource.put("type", artifact.getString("type"));
			if (artifact.getString("preview") == null) {
				resource.put("preview", baseUrl + "blank.html");
			}
			resource.put("status", 1);
			JSONArray resources = new JSONArray();
			if (response.containsKey("iBMOSLCResources")) {
				resources = new JSONArray(response.getString("iBMOSLCResources"));
			}
			boolean exists = false;
			for (int i = 0; i < resources.length(); i++) {
				JSONObject obj = resources.getJSONObject(i);
				if (obj.getString("resourceURL").equals(artifact.getString("artifactURI"))) {
					exists = true;
					break;
				}
			}
			if (!exists) {
				resources.add(resource);
			}
			jsonData.put("iBMOSLCResources", resources.toString());
		} catch (Exception e) {
			log.error("Error creating JSON payload", e);
		}
		makeHttpPutCall(endpoint, jsonData, credentials);
	}

	public static JSONArray getAllItems() {
		return (JSONArray) makeHttpGetCall(
				JIRA_HOST + "/api/v3/items/query?page=1&pageSize=500&queryString=summary%20LIKE%20%27%25%25%27",
				"items");
	}

//	public static JSONArray getItemHistory(String id) {
//		return (JSONArray) makeHttpGetCall(CB_HOST + "/api/v3/items/" + id + "/history", "versions");
//	}

	private static Object makeHttpGetCall(String endpoint) {
		return makeHttpGetCall(endpoint, null);
	}

//	public static Object makeHttpGetCall(String endpoint, String nestedKey, String credentials) {
//		System.out.println("Get is executiong");
//		try {
//
//			String AUTH = Encryptor.decrypt(credentials);
//			String AUTH_HEADER = "Basic " + AUTH;
//
//			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());
//
//			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
//			connection.setRequestMethod("GET");
//
//			connection.setRequestProperty("Authorization", AUTH_HEADER);
//
//			int responseCode = connection.getResponseCode();
//
//			if (responseCode == 200) {
//				String response = readResponse(connection);
//				connection.disconnect();
//				if (response.trim().startsWith("{")) {
//					JSONObject responseObject = new JSONObject(response);
//					return nestedKey != null ? responseObject.getJSONArray(nestedKey) : responseObject;
//				} else {
//					JSONArray responseArray = new JSONArray(response);
//					return responseArray;
//				}
//
//			}
//			else if(responseCode == 403) {
//				System.out.println("Access Denied");
//			}
//
//
//			connection.disconnect();
//		} catch (Exception e) {
//			log.error("Error during HTTP GET call", e);
//		}
//		return "";
//	}
	public static Object makeHttpGetCall(String endpoint, String nestedKey, String credentials) {

		try {
			String AUTH = Encryptor.decrypt(credentials);
			System.out.println(AUTH);

			String encoded = Base64.getEncoder().encodeToString(AUTH.getBytes(StandardCharsets.UTF_8));

			String AUTH_HEADER = "Basic " + encoded;
			// String AUTH_HEADER = "Basic " + AUTH;

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();

			connection.setRequestMethod("GET");
			connection.setRequestProperty("Authorization", AUTH_HEADER);

			
			int responseCode = connection.getResponseCode();

			if (responseCode == HttpURLConnection.HTTP_OK) {

				String response = readResponse(connection);
				connection.disconnect();

				if (response.trim().startsWith("{")) {
					JSONObject responseObject = new JSONObject(response);
					return nestedKey != null ? responseObject.optJSONArray(nestedKey) : responseObject;
				} else {
					return new JSONArray(response);
				}

			} else {

				// 🔹 Read error stream for 400/401/403/404
				InputStream errorStream = connection.getErrorStream();
				String errorResponse = "";

				if (errorStream != null) {
					BufferedReader reader = new BufferedReader(
							new InputStreamReader(errorStream, StandardCharsets.UTF_8));

					StringBuilder sb = new StringBuilder();
					String line;

					while ((line = reader.readLine()) != null) {
						sb.append(line);
					}

					reader.close();
					errorResponse = sb.toString();
				}

				connection.disconnect();

				System.out.println("HTTP Error Code: " + responseCode);
				System.out.println("Error Response: " + errorResponse);

				JSONObject errorJson = new JSONObject();
				errorJson.put("status", responseCode);

				if (errorResponse != null && errorResponse.trim().startsWith("{")) {
					errorJson.put("body", new JSONObject(errorResponse));
				} else {
					errorJson.put("body", errorResponse);
				}

				return errorJson;
			}

		} catch (Exception e) {
			log.error("Error during HTTP GET call", e);
			return null;
		}
	}

	public static Object makeHttpGetCall(String endpoint, String nestedKey) {
		try {
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Authorization", AUTH_HEADER);

			int responseCode = connection.getResponseCode();

			if (responseCode == 200) {
				String response = readResponse(connection);
				connection.disconnect();
				if (response.trim().startsWith("{")) {
					JSONObject responseObject = new JSONObject(response);
					return nestedKey != null ? responseObject.getJSONArray(nestedKey) : responseObject;
				} else {
					JSONArray responseArray = new JSONArray(response);
					return responseArray;
				}

			}

			connection.disconnect();
		} catch (Exception e) {
			log.error("Error during HTTP GET call", e);
		}
		return null;
	}

	public static String makeHttpPostCall(String endpoint, String jsonData, String token) {
		try {
			String userToken = Encryptor.decrypt(token);

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Authorization", "Basic " + userToken);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setDoOutput(true);

			try (OutputStream os = connection.getOutputStream()) {
				os.write(jsonData.getBytes(StandardCharsets.UTF_8));
				os.flush();
			}

			int responseCode = connection.getResponseCode();

			if (responseCode != 201 && responseCode != 200) {
				System.out.println("POST {} failed with response code {}" + responseCode);
			} else {
				String response = readResponse(connection);
				return response;
			}

			connection.disconnect();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	public static void makeHttpPostCall(String endpoint, JSONObject jsonData) {
		try {

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Authorization", AUTH_HEADER);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setDoOutput(true);

			try (OutputStream os = connection.getOutputStream()) {
				os.write(jsonData.toString().getBytes(StandardCharsets.UTF_8));
				os.flush();
			}

			int responseCode = connection.getResponseCode();

			if (responseCode != 200) {
				log.error("PUT {} failed with response code {}", endpoint, responseCode);
			}

			connection.disconnect();
		} catch (Exception e) {
			log.error("Error during HTTP PUT call", e);
		}
	}

	private static void makeHttpPutCall(String endpoint, JSONObject jsonData, String credentials) {
		try {

			String AUTH = Encryptor.decrypt(credentials);
			String AUTH_HEADER = "Basic " + AUTH;

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("PUT");
			connection.setRequestProperty("Authorization", AUTH_HEADER);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setDoOutput(true);

			try (OutputStream os = connection.getOutputStream()) {
				os.write(jsonData.toString().getBytes(StandardCharsets.UTF_8));
				os.flush();
			}

			int responseCode = connection.getResponseCode();

			if (responseCode != 200) {
				log.error("PUT {} failed with response code {}", endpoint, responseCode);
			}

			connection.disconnect();
		} catch (Exception e) {
			log.error("Error during HTTP PUT call", e);
		}
	}

	public static void makeHttpPutCall(String endpoint, JSONObject jsonData) {
		try {

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("PUT");
			connection.setRequestProperty("Authorization", AUTH_HEADER);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setDoOutput(true);

			try (OutputStream os = connection.getOutputStream()) {
				os.write(jsonData.toString().getBytes(StandardCharsets.UTF_8));
				os.flush();
			}

			int responseCode = connection.getResponseCode();

			if (responseCode != 200) {
				log.error("PUT {} failed with response code {}", endpoint, responseCode);
			}

			connection.disconnect();
		} catch (Exception e) {
			log.error("Error during HTTP PUT call", e);
		}
	}

	private static String readResponse(HttpURLConnection connection) throws IOException {
		try (BufferedReader in = new BufferedReader(
				new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
			StringBuilder content = new StringBuilder();
			String line;
			while ((line = in.readLine()) != null) {
				content.append(line);
			}
			return content.toString();
		}
	}

	private static List<ServiceProviderInfo> parseServiceProviderInfo(JSONArray responseArray) {
		List<ServiceProviderInfo> projects = new ArrayList<>();
		try {
			for (int i = 0; i < responseArray.length(); i++) {
				JSONObject project = responseArray.getJSONObject(i);
				String name = project.getString("name");
				String projectUri = project.getString("self");
				String id = projectUri.substring(projectUri.lastIndexOf('/') + 1);
				projects.add(new ServiceProviderInfo(name, id));
			}
		} catch (JSONException e) {
			log.error("Error parsing project response", e);
		}
		return projects;
	}

//	private static List<Item> parseItems(JSONArray responseArray) {
//		List<Item> items = new ArrayList<>();
//		try {
//			for (int i = 0; i < responseArray.length(); i++) {
//				JSONObject item = responseArray.getJSONObject(i);
//				String name = item.getString("name");
//				String id = "";
//				if (!item.has("id")) {
//					String trackerUri = item.getString("uri");
//					String trackerId = trackerUri.substring(trackerUri.lastIndexOf('/') + 1);
//					id = trackerId;
//				} else {
//					id = item.getString("id");
//				}
//				items.add(new Item(id, name));
//			}
//		} catch (JSONException e) {
//			log.error("Error parsing item response", e);
//		}
//		return items;
//	}
	private static List<Item> parseItems(JSONArray responseArray) {

		List<Item> items = new ArrayList<>();

		try {
			for (int i = 0; i < responseArray.length(); i++) {
				JSONObject item = responseArray.getJSONObject(i);

				String id = item.optString("id", "");
				String key = item.optString("key", "");
				JSONObject fields = item.optJSONObject("fields");

				String name = item.optString("name");
				String status = fields.optJSONObject("statusCategory").optString("name");
				String type = fields.optJSONObject("issuetype").optString("name");

				if (fields != null) {
					name = fields.optString("summary", ""); // or another field like "fields.status.name"
				}

				items.add(new Item(id, name, key, status, type));
			}
		} catch (JSONException e) {
			log.error("Error parsing item response", e);
		}
		return items;
	}

	private static HostnameVerifier allHostsValid() throws Exception {
		TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
			@Override
			public X509Certificate[] getAcceptedIssuers() {
				return null;
			}

			@Override
			public void checkClientTrusted(X509Certificate[] certs, String authType) {
			}

			@Override
			public void checkServerTrusted(X509Certificate[] certs, String authType) {
			}
		} };

		SSLContext sc = SSLContext.getInstance("TLSv1.2");
		sc.init(null, trustAllCerts, new java.security.SecureRandom());
		HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

		return (hostname, session) -> true;
	}

	public static List<Item> getSpecificIssues(String typeId, String credentials, String projectId) {
		String endpoint = JIRA_HOST + "/rest/api/3/search/jql?jql=project=" + projectId + "&fields=*all";

		return parseItems((JSONArray) makeHttpGetCall(endpoint, "issues", credentials));
	}

	public static JSONObject basicAuthentication(JSONObject credentials) {
		try {
			String username = credentials.getString("user");
			String password = credentials.getString("password");

			String authString = username + ":" + password;
			String encoded = Encryptor.encrypt(authString);

			String endpoint = JIRA_HOST + "/rest/api/3/myself";
			Object response = makeHttpGetCall(endpoint, null, encoded);
			JSONObject res = (JSONObject) response;

			return res;

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
