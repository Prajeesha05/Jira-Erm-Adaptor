//package com.mgen.oslc.servlets;
//
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//import java.util.Collection;
//import java.util.List;
//import java.util.Map;
//
//import javax.ws.rs.Consumes;
//import javax.ws.rs.GET;
//import javax.ws.rs.POST;
//import javax.ws.rs.Path;
//import javax.ws.rs.Produces;
//import javax.ws.rs.QueryParam;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.mgen.oslc.services.JiraApiService;
//import com.mgen.oslc.services.JiraService;
//import com.mgen.oslc.utils.Encryptor;
//import com.mgen.oslc.utils.LicenseModel;
//
//@Path("/api")
//public class IssueCreationService {
//	@Path("/test")
//	@GET
//	@Produces(MediaType.TEXT_PLAIN)
//	public String getIt() {
//		return "Got it!";
//	}
//
//	@Path("/check-user-license")
//	@GET
//	public Response checkUserLicense(@QueryParam("ibmUser") String ibmUserId) throws Exception {
//		boolean check = Mapping.checkUserLicense(ibmUserId);
//		if (check) {
//			return Response.ok().build();
//		}
//		return Response.status(400).entity("User doesnot have license. Please check with the administrator.").build();
//	}
//
//	@Path("/license-count")
//	@GET
//	public Response licenseCount() throws Exception {
//		LicenseModel license = Mapping.getLicenseModel();
//		return Response.ok(license.getNumber() + "").build();
//	}
//
//	@Path("/get-licensed-users")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getLicensedUsers() throws Exception {
//		List<String> licensedUsers = Mapping.getLicensedUsers();
//		return Response.ok((new JSONArray(licensedUsers)).toString()).build();
//	}
//
//	@Path("/save-licensing")
//	@POST
//	@Consumes(MediaType.APPLICATION_JSON)
//	public Response saveLicenses(String body) throws Exception {
//		List<String> ibmUsers = new ObjectMapper().readValue(body, new TypeReference<List<String>>() {
//		});
//		Mapping.saveLicense(ibmUsers);
//		return Response.ok().build();
//	}
//
//	@Path("/create-jira-issue")
//	@POST
//	@Consumes(MediaType.APPLICATION_JSON)
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response createJiraIssue(String jsonBody, @QueryParam("ibmUser") String ibmUserId) throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpPostCall(Mapping.getJiraURL() + "/rest/api/2/issue", jsonBody, userToken);
//		if (response == null) {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/get-jira-ins")
//	@GET
//	public Response getJiraInstance() throws IOException {
//		String jiraURL = Mapping.getJiraURL();
//		if (jiraURL == null || jiraURL.isEmpty()) {
//			return Response.noContent().build();
//		}
//		return Response.ok(jiraURL).build();
//	}
//
//	@Path("/get-jira-projects")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getJiraProjects(@QueryParam("ibmUser") String ibmUserId) throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpGetCall(Mapping.getJiraURL() + "/rest/api/2/project", null, userToken)
//				.toString();
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/get-project-info")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getProjectInfo(@QueryParam("ibmUser") String ibmUserId, @QueryParam("projectKey") String projectKey)
//			throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService
//				.makeHttpGetCall(Mapping.getJiraURL() + "/rest/api/2/project/" + projectKey, null, userToken)
//				.toString();
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/get-info")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getIssueInfo(@QueryParam("url") String url, @QueryParam("ibmUser") String ibmUserId)
//			throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpGetCall(Mapping.getJiraURL() + url, null, userToken).toString();
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/post-info")
//	@POST
//	@Consumes(MediaType.APPLICATION_JSON)
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response postInfo(@QueryParam("url") String url, @QueryParam("ibmUser") String ibmUserId, String jsonBody)
//			throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpPostCall(Mapping.getJiraURL() + url, jsonBody, userToken);
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/get-issue-types")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getIssueTypes(@QueryParam("projectId") String projectId, @QueryParam("ibmUser") String ibmUserId)
//			throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpGetCall(
//				Mapping.getJiraURL() + "/rest/api/2/issue/createmeta/" + projectId + "/issuetypes?maxResults=200", null,
//				userToken).toString();
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/get-issue-fields")
//	@GET
//	@Produces(MediaType.APPLICATION_JSON)
//	public Response getIssueFields(@QueryParam("projectId") String projectId, @QueryParam("issueId") String issueId,
//			@QueryParam("ibmUser") String ibmUserId) throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpGetCall(Mapping.getJiraURL() + "/rest/api/2/issue/createmeta/" + projectId
//				+ "/issuetypes/" + issueId + "?maxResults=200", null, userToken).toString();
//		if (response == null || response == "") {
//			return Response.serverError().build();
//		} else {
//			return Response.ok().entity(response).build();
//		}
//	}
//
//	@Path("/check-user")
//	@GET
//	public Response checkUser(@QueryParam("ibmUser") String ibmUserId) throws IOException {
//		String userToken = Mapping.getUserToken(ibmUserId);
//		String response = JiraService.makeHttpGetCall(Mapping.getJiraURL() + "/rest/auth/1/session", null, userToken)
//				.toString();
//		if (response != null && response != "") {
//			return Response.ok(Mapping.getJiraURL()).build();
//		}
//		return Response.status(400).build();
//	}
//
//	@Path("/add-token")
//	@GET
//	public Response addToken(@QueryParam("url") String url, @QueryParam("ibmUser") String ibmUserId,
//			@QueryParam("userToken") String userToken, @QueryParam("userId") String userId) throws Exception {
//		String basicAuthToken = Base64.getEncoder()
//				.encodeToString((userId + ":" + userToken).getBytes(StandardCharsets.UTF_8));
//		String encryptedToken = Encryptor.encrypt(basicAuthToken);
//		Mapping.setJiraURL("");
//		String response = JiraService.makeHttpGetCall(url + "/rest/auth/1/session", null, encryptedToken).toString();
//		if (response != null && response != "") {
//			Mapping.addUser(ibmUserId, encryptedToken);
//			Mapping.setJiraURL(url);
//			return Response.ok(url).build();
//		} else {
//			return Response.status(400).entity("Invalid Token.").build();
//		}
//	}
//
//	@Path("/add-mapping")
//	@POST
//	@Consumes(MediaType.APPLICATION_JSON)
//	public Response addMapping(@QueryParam("key") String key, String jsonBody, @QueryParam("jiraId") String jiraId)
//			throws IOException {
//		JSONObject json = new JSONObject(jsonBody);
//		Map<String, Object> body = json.toMap();
//		Mapping.addMapping(key, body);
//		Mapping.addProjectMapping(key, jiraId);
//		return Response.ok().build();
//	}
//
//	@Path("/delete-mapping")
//	@POST
//	@Consumes(MediaType.APPLICATION_JSON)
//	public Response deleteMapping(@QueryParam("key") String key) throws IOException {
//		Mapping.deleteMapping(key);
//		return Response.ok().build();
//	}
//
//	@Path("/get-mapping")
//	@GET
//	public Response getMapping(@QueryParam("key") String key) throws IOException {
//		Object mapping = Mapping.getMapping(key);
//		if (mapping != null) {
//			JSONArray jsonArray = new JSONArray((Collection<?>) mapping);
//			return Response.ok(jsonArray.toString()).build();
//		} else {
//			return Response.status(400).build();
//		}
//	}
//
//	@Path("/get-all-mapping")
//	@GET
//	public Response getAllMapping() throws IOException {
//		Map<String, Object> mapping = Mapping.getAllMapping();
//		JSONObject json = new JSONObject(mapping);
//		if (mapping != null) {
//			return Response.ok(json.toString()).build();
//		} else {
//			return Response.status(400).build();
//		}
//	}
//
//	@Path("/get-project-mapping")
//	@GET
//	public Response getProjectMapping(@QueryParam("key") String key) throws IOException {
//		String mapping = Mapping.getProjectMapping(key);
//		if (mapping != null) {
//			return Response.ok(mapping).build();
//		} else {
//			return Response.status(400).build();
//		}
//	}
//
//	@Path("/get-all-project-mapping")
//	@GET
//	public Response getAllProjectMapping() throws IOException {
//		Map<String, String> mapping = Mapping.getProjectMapping();
//		JSONObject json = new JSONObject(mapping);
//		if (mapping != null) {
//			return Response.ok(json.toString()).build();
//		} else {
//			return Response.status(400).build();
//		}
//	}
//}
