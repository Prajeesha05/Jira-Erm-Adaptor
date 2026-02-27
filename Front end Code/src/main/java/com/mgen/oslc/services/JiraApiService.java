package com.mgen.oslc.services;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.auth.InvalidCredentialsException;
import org.apache.http.util.EntityUtils;
import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestBody;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.resources.Item;
import com.mgen.oslc.servlets.Mapping;
import com.mgen.oslc.servlets.ProjectMapping;
import com.mgen.oslc.utils.Encryptor;
import com.mgen.oslc.utils.LinkModel;

@Path("jira")
public class JiraApiService {

	private static final String JIRA_HOST;
	private static final String JAZZ_HOST;
	private static final String BASE_URL;
	private static final String JIRA_CREDENTIAL;
	private static final String req_base_path = "/services/jira/serviceProviders/";

	static Properties props = new Properties();

	@Context
	private HttpServletRequest httpServletRequest;
	@Context
	private HttpServletResponse httpServletResponse;

	static {
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			JIRA_HOST = props.getProperty("jiraHost");
			JAZZ_HOST = props.getProperty("jazzHost");
			BASE_URL = props.getProperty("baseUrl");
			JIRA_CREDENTIAL = props.getProperty("jiraCredentials");
		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

	@GET
	@Path("/test")
	public String test() throws IOException, ServletException {
		return "test/ works";
	}

	public static String getJiraCredentials(String username) {
		try {
			Mapping.getUserToken(username);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return "";
	}
	
	//Not used

	@POST
	@Path("/jiraLogin")
	public Response login(@RequestBody JSONObject credentials) throws Exception {
		String username = credentials.getString("user");
		String password = credentials.getString("password");
		String encryptedCredentials = Encryptor.encrypt(username + ":" + password);
		Object response = JiraService.makeHttpGetCall(JIRA_HOST + "/rest/api/3/myself", null, encryptedCredentials);
		if (response == null) {
			return Response.status(401).entity("Invalid Credentials.").build();
		}
		return Response.ok(encryptedCredentials).build();
	}

	@POST
	@Path("/login")
	public Response login(@RequestBody JSONObject credentials, @QueryParam("ibmUser") String rmUser) throws Exception {
		String username = credentials.getString("user");
		String password = credentials.getString("password");
		String basicAuthToken = Base64.getEncoder()
				.encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
		String encryptedToken = Encryptor.encrypt(basicAuthToken);
		String response = JiraService.makeHttpGetCall(JIRA_HOST + "/rest/auth/1/session", null, encryptedToken)
				.toString();
		if (response != null && response != "") {
			Mapping.addUser(rmUser, encryptedToken);
			return Response.ok(encryptedToken).build();
		} else {
			return Response.status(400).entity("Invalid Token.").build();
		}
	}
	
	//not used in delegated UI

	@GET
	@Path("/details")
	public Response getDetails(@QueryParam("uri") String uri, @QueryParam("cbCredentials") String credentials) {
		org.apache.wink.json4j.JSONObject result = JiraService.getDetails(uri);
		return Response.ok(result.toString()).build();
	}
	
	
	//Not used

	@GET
	@Path("/run-query")
	public Response runQuery(@QueryParam("uri") String uri, @QueryParam("cbCredentials") String credentials,
			@QueryParam("page") String page) {
		org.apache.wink.json4j.JSONObject result = JiraService.runQuery(uri, credentials, page);
		return Response.ok(result.toString()).build();
	}

	@GET
	@Path("/item-details")
	public Response getItemDetails(@QueryParam("issueId") String issueId, @QueryParam("ibmUser") String ibmUser)
			throws IOException {

		org.apache.wink.json4j.JSONObject result = JiraService.getBasicIssueDetails(issueId,
				Mapping.getUserToken(ibmUser));
		return Response.ok(result.toString()).build();
	}
//not used
	@POST
	@Path("/add-link")
	public Response updateTrackerItem(@QueryParam("issueId") String issueId, @QueryParam("ibmUser") String ibmUser,
			@RequestBody org.apache.wink.json4j.JSONObject artifact) {
		try {
			String jiraCredentials = Mapping.getUserToken(ibmUser);
			JSONArray customAttributeDetails = JiraService.getCustomAttributeDetails(issueId,JIRA_CREDENTIAL);
			JiraService.updateCustomfield(issueId, customAttributeDetails, jiraCredentials);
			return Response.ok().build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.serverError().build();
		}
	}

	@GET
	@Path("/get-ibm-project")
	public Response getIBMProjects(@QueryParam("jiraProjectid") String jiraProject)
			throws InvalidCredentialsException, IOException {

		Response project = getIBMProject(jiraProject);
		String jsonString = project.getEntity().toString().replace("\\", "").trim();

		JSONArray projectsArray = new JSONArray();

		try {
			JSONArray rmProjects;

			if (jsonString.startsWith("[")) {
				rmProjects = new JSONArray(jsonString);
			} else if (jsonString.startsWith("{")) {
				JSONObject root = new JSONObject(jsonString);

				if (!root.has("projectMapping") || !root.getJSONObject("projectMapping").has(jiraProject)) {
					return Response.ok("{}").build();
				}

				rmProjects = root.getJSONObject("projectMapping").getJSONArray(jiraProject);
			} else {
				throw new JSONException("Invalid JSON response");
			}

			for (int i = 0; i < rmProjects.length(); i++) {
				JSONObject obj = rmProjects.getJSONObject(i);

				JSONObject projectObj = new JSONObject();
				projectObj.put("name", obj.optString("name"));
				projectObj.put("url", obj.optString("serviceProviderId"));
				projectObj.put("type", obj.optString("type"));
				projectObj.put("linkType", obj.optString("link-type"));

				projectsArray.add(projectObj);
			}

		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(500).entity("{\"error\":\"Invalid JSON format\"}").build();
		}

		return Response.ok(projectsArray.toString()).build();
	}

	@GET
	@Path("/get-ibm-project-links")
	public Response getIBMProjectLinks(@QueryParam("jiraProject") String jiraProject,
			@QueryParam("ibmProject") String ibmProject) throws IOException, JSONException {
		JSONObject ibmProjectLinks = ProjectMapping.getProjectLinkTypes(jiraProject, ibmProject);
		return Response.ok(ibmProjectLinks.toString()).build();
	}

	@GET
	@Path("/get-ibm-project-id")
	public Response getIBMProjectId(@QueryParam("cbProject") String cbProject,
			@QueryParam("ibmProject") String ibmProject, @QueryParam("type") String type)
			throws IOException, JSONException {
		String ibmProjectId = ProjectMapping.getIBMProjectId(cbProject, ibmProject, type);
		return Response.ok(ibmProjectId).build();
	}

	@GET
	@Path("/mapped-user")
	public Response getUserDetails(@QueryParam("ibmUser") String username) {
		try {
			String userToken = Mapping.getUserToken(username);
			if (userToken != null && username != "") {
				Object response = JiraService.makeHttpGetCall(JIRA_HOST + "/rest/api/3/myself", null, userToken);
				if (response != null) {
					return Response.ok().build();
				}
			}
		} catch (Exception e) {

		}
		return Response.status(204).build();
	}

	
	//not used
	@POST
	@Path("/auth-check")
	public JSONObject checkAuth(@RequestBody JSONObject credentials) {
		JSONObject result = JiraService.basicAuthentication(credentials);
		return result;
	}

	@GET
	@Path("/get-remoteJiraLink")
	public Response getRemoteLink(@QueryParam("credentials") String credentials,
			@QueryParam("jiraIssueId") String issueId, @QueryParam("jiraProjectId") String jiraProjectId) throws JSONException {

		JSONArray updatedArray = new JSONArray();

		JSONArray data = JiraService.getCustomAttributeDetails(issueId,JIRA_CREDENTIAL);
		
		if (data.length() > 0) {

		    JSONObject firstObj = data.getJSONObject(0);

		    // If it contains status → it's an error response
		    if (firstObj.has("status")) {

		        int status = firstObj.getInt("status");
		        String message = firstObj.optString("message", "Unknown error");

		        return Response.status(status)
		                .entity(firstObj.toString())
		                .build();
		    }
		}
		
		System.out.println(data);
		if (data == null || data.length() == 0) {
			return Response.ok(updatedArray.toString()).build();
		}

		String jiraIssueUrl = BASE_URL + req_base_path + jiraProjectId + "/resources/" + issueId;

		List<LinkModel> cachedLinks = LinksService.getAllLinks();

		try {
			for (int i = 0; i < data.length(); i++) {
				JSONObject item = data.getJSONObject(i);

				String ArtifactURL = item.getString("url");
				String fullArtifactURL=JAZZ_HOST+"/rm/resources/"+ArtifactURL;
				String artifactBaseURL = ERMApiService.getBaseURL(fullArtifactURL);
				String oslcConfig = ERMApiService.getOslcConfiguration(fullArtifactURL);
				String ProjectId = item.getString("Project");
				String component=item.getString("componenet");
				String ibmProjectId=JAZZ_HOST+"/rm/rm-projects/"+ProjectId+"/components/"+component;
				String revision = item.getString("revision");
				String title = item.getString("title");

				if (ibmProjectId.contains("rm-projects")) {
					ibmProjectId = ibmProjectId.split("/rm-projects/")[1].split("/")[0];
				}

				boolean found = false;

				try {

					HttpResponse artifactData = ERMApiService.getDetails(
							JAZZ_HOST + "/rm/links?source=" + artifactBaseURL, credentials, ibmProjectId, oslcConfig);

					String artifactResponse = EntityUtils.toString(artifactData.getEntity());


					Element linkValue = getTagResourceValue(artifactResponse, item.getString("type"),
							jiraIssueUrl);

					String url = item.getString("url");
					Integer latestRevision = ERMApiService.getArtifactHistory(fullArtifactURL, credentials);
					String updatedTitle = ERMApiService.getArtifactDetails(fullArtifactURL, credentials);

					if (linkValue != null) {
						found = true;
						if (latestRevision > Integer.parseInt(revision)) {
							item.put("Validity", "Suspect");
							revision = latestRevision.toString();
						}
						String id = "";
						try {
							id = Integer.parseInt(title.split(":")[0].trim()) + " : ";
						} catch (Exception e) {

						}
						item.put("title", id + updatedTitle);
					}
				} catch (Exception e) {
					found = true;
				}

				for (LinkModel link : cachedLinks) {
					if (jiraIssueUrl.equals(link.getTarget()) && item.getString("type").equals(link.getType())) {
						found = true;
						break;
					}
				}

				if (found) {
					updatedArray.put(item);
				}
			}

			JSONObject ibmCredentials = new JSONObject(Encryptor.decrypt(credentials));
			String jiraAuth = Mapping.getUserToken(ibmCredentials.getString("username"));

			JiraService.updateCustomfield(issueId, updatedArray, jiraAuth);
			return Response.ok(updatedArray.toString()).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(400).build();
		}

	}

	@GET
	@Path("/jira-Validity")
	public Response setJiraLinkValidity(@QueryParam("validity") String validity, @QueryParam("issueId") String issueId,
			@QueryParam("credentials") String credentials, @QueryParam("artifact") String artifactUri) {

		JSONArray data = JiraService.getCustomAttributeDetails(issueId,JIRA_CREDENTIAL);
		ERMApiService ermApiService = new ERMApiService();
		Integer latestrevision = 0;

		try {
			latestrevision = ermApiService.getArtifactHistory(artifactUri, credentials);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		for (int i = 0; i < data.length(); i++) {
			JSONObject obj;
			try {
				obj = data.getJSONObject(i);
				String url = obj.getString("url");
				if (url.equals(artifactUri)) {
					obj.put("Validity", validity);
					obj.put("revision", latestrevision);
				}

			} catch (JSONException e) {

				e.printStackTrace();
			}

		}
		JiraService.updateCustomfield(issueId, data, null);
		return Response.ok(data.toString()).build();
	}

	@POST
	@Path("/add-artifact")
	public Response addArtifact(@RequestBody JSONObject body, @QueryParam("credentials") String credentials) {

		try {
			JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));
			String jiraIssueKey = body.getString("jiraIssueKey");
			String jiraProjectId = body.getString("projectId");
			String fullArtifactURL = body.getString("id");
			String artifact_id=extractResourceId(fullArtifactURL);
			
		
			String ibmProjectId = body.getString("ibmProjectId");
			 String project="";
			    String component="";
			    
			    URI uri = new URI(ibmProjectId);
		        String path = uri.getPath();
		        String[] parts = path.split("/");
		        for (int i = 0; i < parts.length; i++) {
		            if ("rm-projects".equals(parts[i]) && i + 1 < parts.length) {
		            	project = parts[i + 1];
		            }
		            if ("components".equals(parts[i]) && i + 1 < parts.length) {
		            	component = parts[i + 1];
		            }
		        }
			    
			
			String linkFormat = body.getString("linkType");
			String title = "Text";

			String jiraIssueUrl = BASE_URL + req_base_path + jiraProjectId + "/resources/" + jiraIssueKey;

			String artifactBaseURL = ERMApiService.getBaseURL(fullArtifactURL);
			String oslcConfig = ERMApiService.getOslcConfiguration(fullArtifactURL);

			if (requiresDirectRdfLink(linkFormat, oslcConfig)) {
				createRdfLinkIfAbsent(artifactBaseURL, jiraIssueUrl, linkFormat, credentials, ibmProjectId, oslcConfig,
						jiraIssueKey);
			} else {
				createCachedLink(artifactBaseURL, jiraIssueUrl, linkFormat, credentials, ibmProjectId, oslcConfig);
			}

			updateJiraCustomField(auth.getString("username"), jiraIssueKey, artifact_id, title, linkFormat,
					project,component);

			return Response.ok("Link Created").build();

		} catch (Exception e) {
			return Response.status(400).entity(e.getMessage()).build();
		}
	}

	private String resolveLinkTypeFromConfig(String linkTypeKey, JSONObject configJson) throws JSONException {

		if (linkTypeKey == null || linkTypeKey.isBlank()) {
			throw new IllegalArgumentException("linkTypeKey is null or empty");
		}

		if (!configJson.has("link-types")) {
			throw new IllegalArgumentException("Invalid configuration: missing 'link-types' section");
		}

		JSONObject linkTypes = configJson.getJSONObject("link-types");

		if (!linkTypes.has(linkTypeKey)) {
			throw new IllegalArgumentException("Unsupported linkType: " + linkTypeKey);
		}

		JSONObject block = linkTypes.getJSONObject(linkTypeKey);

		// Hard rule: implements → Implements
		if ("implements".equalsIgnoreCase(linkTypeKey)) {
			if (!block.has("Implements")) {
				throw new IllegalArgumentException("Missing 'Implements' mapping for link-type: implements");
			}
			return block.getString("Implements");
		}

		// All other link types → first (and only) mapping
		Iterator<String> keys = block.keys();
		if (!keys.hasNext()) {
			throw new IllegalArgumentException("No mappings defined for linkType: " + linkTypeKey);
		}

		String label = keys.next();
		return block.getString(label);
	}

	private boolean requiresDirectRdfLink(String linkType, String oslcConfig) {
		return linkType.contains("references") || oslcConfig == null; // not null before
	}

	private void createRdfLinkIfAbsent(String artifactBaseURL, String jiraIssueUrl, String linkType, String credentials,
			String ibmProjectId, String oslcConfig, String jiraIssueKey) throws Exception {

		HttpResponse response = ERMApiService.getDetails(JAZZ_HOST + "/rm/links?source=" + artifactBaseURL, credentials,
				ibmProjectId, oslcConfig);

		String rdf = EntityUtils.toString(response.getEntity());
		Element existing = getTagResourceValue(rdf, linkType, jiraIssueUrl);

		if (existing != null) {
			throw new IllegalStateException("Link Exists");
		}

		String rdfBody = buildRdfLinkBody(artifactBaseURL, jiraIssueUrl, linkType, jiraIssueKey);


		ERMApiService.postRequest(JAZZ_HOST + "/rm/links", rdfBody, credentials, ibmProjectId, oslcConfig);
	}

	private void createCachedLink(String artifactBaseURL, String jiraIssueUrl, String linkType, String credentials,
			String ibmProjectId, String oslcConfig) throws Exception {

		String url = JAZZ_HOST + "/rm/linksCache" + "?sourceURL=" + artifactBaseURL + "&targetURL=" + jiraIssueUrl
				+ "&typeURL=" + URLEncoder.encode(linkType, "UTF-8") + "&action=create";

		ERMApiService.postRequest(url, "", credentials, ibmProjectId, oslcConfig);
		LinksService.addLink(artifactBaseURL, jiraIssueUrl, linkType, oslcConfig, ibmProjectId);
	}

	private String buildRdfLinkBody(String source, String target, String predicate, String jiraIssueKey) {

		return new StringBuilder().append("<rdf:RDF xmlns:rm=\"http://www.ibm.com/xmlns/rdm/rdf/\" ")
				.append("xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\">").append("<rm:Link rdf:about=\"\">")
				.append("<rdf:subject rdf:resource=\"").append(source).append("\"/>")
				.append("<rdf:object rdf:resource=\"").append(target).append("\"/>")
				.append("<rdf:predicate rdf:resource=\"").append(predicate).append("\"/>")
				.append("<rm:suspectSubjectCleared/>").append("<rm:suspectObjectCleared/>")
				.append("<rdf:type rdf:resource=\"http://www.ibm.com/xmlns/rdm/rdf/Link\"/>")
				.append("<rm:hasAttrVal rdf:parseType=\"Resource\">")
				.append("<rm:hasAttrDef rdf:resource=\"http://purl.org/dc/terms/title\"/>").append("<rdf:value>")
				.append(jiraIssueKey).append("</rdf:value>").append("</rm:hasAttrVal>").append("</rm:Link>")
				.append("</rdf:RDF>").toString();
	}

	private void updateJiraCustomField(String username, String jiraIssueKey, String artifactUrl, String title,
			String linkType, String ibmProjectId,String component) throws Exception {

		getJiraCredentials(username);

		JSONArray data = JiraService.getCustomAttributeDetails(jiraIssueKey,JIRA_CREDENTIAL);
		if (data == null) {
			data = new JSONArray();
		}

		if (!containsArtifact(data, artifactUrl, linkType)) {
			JSONObject obj = new JSONObject();
			obj.put("url", artifactUrl);
			obj.put("title", title);
			obj.put("revision", 0);
			obj.put("Validity", "Suspect");
			obj.put("link_type", linkType);
			obj.put("Project", ibmProjectId);
			obj.put("componenet", component);
			data.put(obj);
		}

		JiraService.updateCustomfield(jiraIssueKey, data, null);
	}

	private boolean containsArtifact(JSONArray data, String artifactUrl, String linkType) {
		for (int i = 0; i < data.length(); i++) {
			try {
				JSONObject obj = data.getJSONObject(i);
				if (obj != null && artifactUrl.equals(obj.optString("url"))
						&& linkType.equals(obj.optString("link_type"))) {
					return true;
				}
			} catch (JSONException e) {
			}
		}
		return false;
	}

	// extract the ETag
	private String extractETag(HttpResponse response) {
		Header etagHeader = response.getFirstHeader("ETag");
		if (etagHeader == null) {
			etagHeader = response.getFirstHeader("Etag");
		}
		if (etagHeader == null) {
			throw new RuntimeException("ETag not found in response headers");
		}
		return etagHeader.getValue();
	}

	private String appendRdfLink(String xmldata, String linkTag, String jiraIssueUrl, String artifactUrl, boolean add)
			throws Exception {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		String artfact_uri = artifactUrl.split("\\?")[0];

		DocumentBuilder builder = factory.newDocumentBuilder();
		Document document = builder.parse(new ByteArrayInputStream(xmldata.getBytes(StandardCharsets.UTF_8)));

		// Fetch elements using namespace-aware API
		NodeList nodes = document.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "Description");

		for (int i = 0; i < nodes.getLength(); i++) {
			Element element = (Element) nodes.item(i);

			// Correct way to read rdf:resource
			String about = element.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "about");
			if (artfact_uri.equals(about)) {
				if (add) {
					Element newLink = document.createElement(linkTag);
					newLink.setAttribute("rdf:resource", jiraIssueUrl);
					element.appendChild(newLink);
					break;
				} else {
					NodeList links = document.getElementsByTagName(linkTag);
					for (int j = 0; j < links.getLength(); j++) {
						Element link = (Element) links.item(j);
						String issue = link.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "resource");
						if (issue.equals(jiraIssueUrl)) {
							element.removeChild(link);
						}
						break;
					}
				}
				break;
			}

		}
		Transformer transformer = TransformerFactory.newInstance().newTransformer();
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");

		StringWriter writer = new StringWriter();
		transformer.transform(new DOMSource(document), new StreamResult(writer));

		return writer.toString();

	}

	// getting value of specified link type.
	public Element getTagResourceValue(String xml, String linkType, String url) throws Exception {

		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);

		DocumentBuilder builder = factory.newDocumentBuilder();
		Document document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

		// Fetch elements using namespace-aware API
		NodeList nodes = document.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "Description");

		for (int i = 0; i < nodes.getLength(); i++) {
			Element element = (Element) nodes.item(i);

			String type = ((Element) element
					.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "predicate").item(0))
					.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "resource");
			String jiraUrl = ((Element) element
					.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "object").item(0))
					.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "resource");

			if (url.equals(jiraUrl) && type.equals(linkType)) {
				return element;
			}
		}

		return null;
	}

	@GET
	@Path("type-issues")
	public Response getTrackerItems(@QueryParam("typeId") String typeId, @QueryParam("ibmUser") String ibmUser,
			@QueryParam("projectId") String projectId) throws Exception {
		List<Item> trackerItems = JiraService.getSpecificIssues(typeId, Mapping.getUserToken(ibmUser), projectId);

		JSONArray allItems = new JSONArray();

		for (int i = 0; i < trackerItems.size(); i++) {

			Item item = trackerItems.get(i);
			JSONObject tracker = new JSONObject();

			tracker.put("id", item.getId());
			tracker.put("name", item.getName());
			tracker.put("key", item.getKey());
			tracker.put("status", item.getStatus());
			tracker.put("type", item.getType());
			allItems.put(tracker);
		}

		return Response.ok(allItems).build();
	}

	@POST
	@Path("/post-issue")
	public String addJiraIssue(@QueryParam("jiraProjectId") String jiraProjectId, @QueryParam("issueId") String issueId,
			@QueryParam("ibmUser") String ibmUser, @RequestBody() JSONObject artifactInfo) throws Exception {
       
        
		String Jiracredentials = Mapping.getUserToken(ibmUser);

		JSONArray data = JiraService.getCustomAttributeDetails(issueId,JIRA_CREDENTIAL);
		if (data == null) {
			data = new org.apache.wink.json4j.JSONArray();
		}

		Integer latestRevision = 0;
		boolean exists = false;

		for (int i = 0; i < data.length(); i++) {
			try {
				JSONObject obj = data.getJSONObject(i);
				String url = obj.getString("url");
				String type = obj.getString("link_type");
				if (url.equals(artifactInfo.getString("artifactURI")) && type.equals(artifactInfo.getString("type"))) {
					exists = true;
				}

			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		if (!exists) {
			JSONObject newObj = new JSONObject();
			try {
				String artifactUri = artifactInfo.getString("artifactURI");
				String title = artifactInfo.getJSONObject("name").getString("title");
				String type = artifactInfo.getString("type");
				String componentURI = artifactInfo.getString("project");
//				newObj.put("url", artifactUri);
//				newObj.put("title", title);
//				newObj.put("revision", latestRevision);
//				newObj.put("Validity", "Valid");
//				newObj.put("link_type", type);
//				newObj.put("ibmProject", componentURI);
				
				//new method to make the custom field less
			
				String link_type=type.split("#")[0];
				String artifact_url=extractResourceId(artifactUri);
			    String project="";
			    String component="";
			    
			    URI uri = new URI(componentURI);
		        String path = uri.getPath();
		        String[] parts = path.split("/");
		        for (int i = 0; i < parts.length; i++) {
		            if ("rm-projects".equals(parts[i]) && i + 1 < parts.length) {
		            	project = parts[i + 1];
		            }
		            if ("components".equals(parts[i]) && i + 1 < parts.length) {
		            	component = parts[i + 1];
		            }
		        }
			    
			    newObj.put("url", artifact_url);
			    newObj.put("title", "text");
			    newObj.put("revision", latestRevision);
			    newObj.put("type", link_type);
			    newObj.put("Project", project);
			    newObj.put("componenet", component);
			    
				
				if (!artifactInfo.getString("type").contains("references")) {
					String oslcConf = ERMApiService.getOslcConfiguration(artifactUri);
					String baseArtUri = ERMApiService.getBaseURL(artifactUri);
					String jiraUrl = AdapterManager.getContextUrl(httpServletRequest) + req_base_path + jiraProjectId
							+ "/resources/" + issueId;
					LinksService.addLink(baseArtUri, jiraUrl, type, oslcConf, componentURI);

				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
            System.out.println(newObj);
			data.put(newObj);
		}
		return JiraService.updateCustomfield(issueId, data, Jiracredentials);

	}
	public static String extractResourceId(String url) {
	    String[] parts = url.split("/rm/resources/");
	    if (parts.length > 1) {
	        return parts[1].split("\\?")[0];
	    }
	    return null;
	}

	@GET
	@Path("/delete-artifact")
	public String deleteArtifact(@QueryParam("issueId") String issueId, @QueryParam("link-type") String linkType,
			@QueryParam("url") String artifactUri, @QueryParam("credentials") String credentials,
			@QueryParam("projectId") String JiraprojectId) throws Exception {

		JSONArray data = JiraService.getCustomAttributeDetails(issueId,JIRA_CREDENTIAL);

		if (data == null) {
			return "No data found";
		}
		JSONArray updatedArray = new JSONArray();
		JSONObject selectedObj = null;
		boolean deleted = false;
		for (int i = 0; i < data.length(); i++) {
			JSONObject obj = data.getJSONObject(i);
			String url = obj.optString("url");
			String link_type = obj.optString("link_type");
			if (url.equals(artifactUri) && link_type.equals(linkType)) {
				deleted = true;
				selectedObj = obj;
			} else {
				updatedArray.put(obj);
			}
		}

		if (!deleted) {
			return "Artifact not found";
		}

		String fullArtifactURL = selectedObj.getString("url");
		String artifactBaseURL = ERMApiService.getBaseURL(fullArtifactURL);
		String oslcConfig = ERMApiService.getOslcConfiguration(fullArtifactURL);
		String ibmProjectId = selectedObj.getString("ibmProject");
		if (ibmProjectId.contains("rm-projects")) {
			ibmProjectId = ibmProjectId.split("/rm-projects/")[1].split("/")[0];

		}

		String jiraIssueUrl = BASE_URL + req_base_path + JiraprojectId + "/resources/" + issueId;

		HttpResponse artfiact_data = ERMApiService.getDetails(JAZZ_HOST + "/rm/links?source=" + artifactBaseURL,
				credentials, ibmProjectId, oslcConfig);
		String artifact_response = EntityUtils.toString(artfiact_data.getEntity());
		Element linkValue = getTagResourceValue(artifact_response, selectedObj.getString("link_type"), jiraIssueUrl);

		if (linkValue != null) {
			ERMApiService.deleteJiraLink(
					linkValue.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#", "about"), credentials,
					ibmProjectId, oslcConfig);
		}

		try {
			LinksService.removeLink(artifactBaseURL, jiraIssueUrl, linkType, oslcConfig, ibmProjectId);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}

//		JSONObject ibmCred = new JSONObject(Encryptor.decrypt(credentials));
//		String jiraCredentials = Mapping.getUserToken(ibmCred.getString("username"));
		JiraService.updateCustomfield(issueId, updatedArray, null);
		return "Deleted successfully";
	}

	public static Response getIBMProject(String cbProject) {
		try {
			JSONObject mappings = new JSONObject();
			File file = new File("JiraProjectMapping.json");
			if (file.exists()) {
				String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
				mappings = new JSONObject(content);
			}
			JSONObject projectMapping = mappings.getJSONObject("projectMapping");
			Object result = projectMapping.get(cbProject);
			JSONArray arr = new JSONArray(result.toString());
			JSONObject linktypes = mappings.getJSONObject("link-types");

			for (int i = 0; i < arr.length(); i++) {
				JSONObject obj = arr.getJSONObject(i);
				String linkType = obj.getString("link-type");
				JSONObject rmLinkType = linktypes.getJSONObject(linkType);
				obj.put("rmLinkTypes", rmLinkType);
			}
			return Response.ok(arr.toString()).build();
		} catch (JSONException e) {
			e.printStackTrace();
			return Response.noContent().build();
		} catch (IOException e) {
			e.printStackTrace();
			return Response.serverError().build();
		}
	}

}