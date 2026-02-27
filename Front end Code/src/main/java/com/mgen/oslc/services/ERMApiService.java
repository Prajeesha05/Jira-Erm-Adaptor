package com.mgen.oslc.services;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.net.ssl.SSLContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.xml.namespace.NamespaceContext;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.auth.InvalidCredentialsException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.rdf.model.Resource;
import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.eclipse.lyo.oslc4j.core.OSLC4JUtils;
import org.eclipse.lyo.oslc4j.core.model.OslcMediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.utils.Encryptor;
import com.mgen.oslc.utils.JTSAuth;

@Path("erm")
public class ERMApiService {

	@Context
	private HttpServletRequest httpServletRequest;
	@Context
	private HttpServletResponse httpServletResponse;

	private static final Properties props = new Properties();
	private static final String JAZZ_HOST;
	private static JSONObject jazzAuth;
	private static final String BASE_URL;
	private static final String req_base_path = "/services/jira/serviceProviders/";

	private static final String FORM_AUTH_HEADER = "X-com-ibm-team-repository-web-auth-msg";
	private static final String FORM_AUTH_FAILED_MSG = "authfailed";
	private static final String FORM_AUTH_FAILED_URI = "/auth/authfailed";

	static {
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			// props.load(AdapterManager.class.getResourceAsStream("/config.properties"));
			BASE_URL = props.getProperty("baseUrl");
			JAZZ_HOST = props.getProperty("jazzHost");
			try {
				jazzAuth = new JSONObject();
				jazzAuth.put("username", props.getProperty("j_username"));
				jazzAuth.put("password", props.getProperty("j_password"));
			} catch (JSONException e) {
				e.printStackTrace();
			}
		} catch (IOException e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

	private static HttpResponse executeHttpRequest(HttpClient httpClient, HttpGet request, String authContext,
			String credentials) throws InvalidCredentialsException, IOException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));
		HttpResponse response = JTSAuth.sendGetForSecureDocument("", request, auth.getString("username"),
				auth.getString("password"), httpClient, authContext, null);
		if (response.getStatusLine().getStatusCode() == 200) {
			return response;
		} else {
			throw new InvalidCredentialsException();
		}
	}

	private static String executeHttpPost(HttpClient httpClient, HttpPost request, String authContext,
			String credentials) throws InvalidCredentialsException, IOException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));
		HttpResponse response = JTSAuth.sendPostForSecureDocument("", request, auth.getString("username"),
				auth.getString("password"), httpClient, authContext, null);
		int responseStatus = response.getStatusLine().getStatusCode();
		if (responseStatus == 403) {
			throw new InvalidCredentialsException(EntityUtils.toString(response.getEntity()));
		} else if (responseStatus != 200 && responseStatus != 201 && responseStatus != 403) {
			throw new BadPaddingException(EntityUtils.toString(response.getEntity()));
		} else {
			return EntityUtils.toString(response.getEntity());
		}
	}

	private static String executeHttpPut(HttpClient httpClient, HttpPut request, String authContext, String credentials)
			throws InvalidCredentialsException, IOException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));
		auth.getString("username");
		HttpResponse response = JTSAuth.sendPutForSecureDocument("", request, auth.getString("username"),
				auth.getString("password"), httpClient, authContext, null);
		int responseStatus = response.getStatusLine().getStatusCode();
		if (responseStatus == 403) {
			throw new InvalidCredentialsException();
		} else if (responseStatus != 200 && responseStatus != 403) {
			throw new BadPaddingException(EntityUtils.toString(response.getEntity()));
		} else {
			return EntityUtils.toString(response.getEntity());
		}
	}

	private static String executeHttpDelete(HttpClient httpClient, HttpDelete request, String authContext,
			String credentials) throws JSONException, InvalidKeyException, NoSuchAlgorithmException,
			NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, InvalidCredentialsException,
			ClientProtocolException, IOException {
		JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));
		HttpResponse response = JTSAuth.sendDeleteForSecureDocument("", request, auth.getString("username"),
				auth.getString("password"), httpClient, authContext, null);
		if (response.getStatusLine().getStatusCode() == 200) {
			return EntityUtils.toString(response.getEntity());
		} else {
			throw new InvalidCredentialsException();
		}
	}

	@GET
	@Path("/resource-preview")
	public Response getResources(@QueryParam("url") String url, @QueryParam("credentials") String credentials)
			throws JSONException, Exception {
		HttpClient httpClient = getHttpClient();
		HttpGet request = new HttpGet(url);
		request.addHeader("Accept", "application/x-oslc-compact+xml");
		request.addHeader("OSLC-Core-Version", "2.0");
		request.addHeader("doorsrp-request-type", "private");

		try {
			HttpResponse httpResponse = executeHttpRequest(httpClient, request, JAZZ_HOST, credentials);
			String response = EntityUtils.toString(httpResponse.getEntity());
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new ByteArrayInputStream(response.getBytes()));

			NodeList nodeList = doc.getElementsByTagNameNS("http://open-services.net/ns/core#", "document");
			if (nodeList.getLength() > 0) {
				Element documentElement = (Element) nodeList.item(0);
				String rdfResource = documentElement.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#",
						"resource");
				return Response.ok(rdfResource).build();
			} else {
				System.out.println("No <oslc:document> element found!");
			}

		} catch (InvalidCredentialsException e) {
			e.printStackTrace();
			return Response.status(403).entity(e.getMessage()).build();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Response.ok().entity(BASE_URL + "/blank.html").build();
	}

	public static String getDctermsTitleFromDng(String url, String username, String password) {
		try {
			// Call API
			HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/rdf+xml");
			conn.setRequestProperty("Authorization", "Basic "
					+ Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8)));

			if (conn.getResponseCode() != 200)
				return null;

			String xml = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

			// Prepare XML document
			DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
			f.setNamespaceAware(true);
			Document doc = f.newDocumentBuilder().parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

			// XPath evaluation
			XPath xpath = XPathFactory.newInstance().newXPath();
			xpath.setNamespaceContext(new NamespaceContext() {
				public String getNamespaceURI(String prefix) {
					if ("rdf".equals(prefix)) {
						return "http://www.w3.org/1999/02/22-rdf-syntax-ns#";
					} else if ("dcterms".equals(prefix)) {
						return "http://purl.org/dc/terms/";
					}
					return null;
				}

				public String getPrefix(String uri) {
					return null;
				}

				public Iterator getPrefixes(String uri) {
					return null;
				}
			});

			Node titleNode = (Node) xpath.evaluate("//rdf:Description[@rdf:about]/dcterms:title", doc,
					XPathConstants.NODE);

			return titleNode != null ? titleNode.getTextContent().trim() : null;

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	@GET
	@Path("/get-info")
	@Produces({ OslcMediaType.APPLICATION_JSON, OslcMediaType.APPLICATION_XML })
	public Response getInfo(@QueryParam("url") String url, @QueryParam("credentials") String cred,
			@QueryParam("project") String project) throws Exception {
		HttpClient httpClient = getHttpClient();
		HttpGet get = new HttpGet(url);
		get.addHeader("Accept", "application/rdf+xml");
		get.addHeader("OSLC-Core-Version", "2.0");
		get.addHeader("doorsrp-request-type", "private");
		if (project != null) {
			get.addHeader("net.jazz.jfs.owning-context", project);
		}
		String configuration = getOslcConfiguration(url);
		if (configuration != null) {
			get.addHeader("oslc.configuration", configuration);
		}
		String response;
		try {
			HttpResponse httpResponse = executeHttpRequest(httpClient, get, JAZZ_HOST, cred);
			response = EntityUtils.toString(httpResponse.getEntity());
			Response.ResponseBuilder builder = Response.ok(response);

			Header[] elmHeaders = httpResponse.getAllHeaders();
			for (Header header : elmHeaders) {
				builder.header(header.getName(), header.getValue());
			}
			return builder.build();
		} catch (InvalidCredentialsException e) {
			return Response.status(401).entity(e.getMessage()).build();
		} catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException | IllegalBlockSizeException
				| BadPaddingException | IOException | JSONException e) {
			return Response.status(500).entity(e.getStackTrace()).build();
		}
	}

	@POST
	@Path("/post-info")
	@Produces("*/*")
	@Consumes("*/*")
	public Response postInfo(@QueryParam("url") String url, @QueryParam("targetUrl") String targetUrl,
			@QueryParam("credentials") String credentials, @QueryParam("project") String project,
			@RequestBody String requestBody) throws IOException {
		HttpClient httpClient = getHttpClient();
		HttpPost post = new HttpPost(url);
		post.addHeader("Accept", "application/rdf+xml");
		post.addHeader("OSLC-Core-Version", "2.0");
		post.addHeader("doorsrp-request-type", "private");
		if (project != null) {
			post.addHeader("net.jazz.jfs.owning-context", project);
		}
		if (targetUrl != null) {
			String configuration = getOslcConfiguration(targetUrl);
			if (configuration != null) {
				post.addHeader("oslc.configuration", configuration);
			}
		}
		try {
			JSONObject jsonObject = new JSONObject(requestBody);
			List<NameValuePair> formParams = new ArrayList<>();
			Iterator<String> keys = jsonObject.keys();
			while (keys.hasNext()) {
				String key = keys.next();
				Object value = jsonObject.get(key);
				formParams.add(new BasicNameValuePair(key, value.toString()));
			}
			post.setEntity(new UrlEncodedFormEntity(formParams));
		} catch (Exception e) {
			e.printStackTrace();
		}
		String response;
		try {
			response = executeHttpPost(httpClient, post, JAZZ_HOST, credentials);
			return Response.ok(response).build();
		} catch (InvalidCredentialsException e) {
			return Response.status(401).entity(e.getMessage()).build();
		} catch (Exception e) {
			return Response.status(500).entity(e.getMessage()).build();
		}
	}

	@PUT
	@Path("/put-info")
	public Response putInfo(@QueryParam("url") String url, @QueryParam("targetUrl") String targetUrl,
			@QueryParam("credentials") String credentials, @QueryParam("project") String project,
			@RequestBody String requestBody) throws IOException {
		HttpClient httpClient = getHttpClient();
		HttpPut put = new HttpPut(url);
		put.addHeader("Accept", "application/rdf+xml");
		put.addHeader("OSLC-Core-Version", "2.0");
		put.addHeader("doorsrp-request-type", "private");
		Enumeration<String> requestHeaders = httpServletRequest.getHeaderNames();
		while (requestHeaders.hasMoreElements()) {
			String headerName = requestHeaders.nextElement();
			if (!put.containsHeader(headerName) && !"Content-Length".equalsIgnoreCase(headerName)) {
				put.addHeader(headerName, httpServletRequest.getHeader(headerName));
			}
		}
		if (project != null) {
			put.addHeader("net.jazz.jfs.owning-context", project);
		}
		if (targetUrl != null) {
			String configuration = getOslcConfiguration(targetUrl);
			if (configuration != null) {
				put.addHeader("oslc.configuration", configuration);
			}
		}

		put.setEntity(new StringEntity(requestBody, StandardCharsets.UTF_8));
		put.addHeader("Content-Type", "application/rdf+xml");
		String response;
		try {
			response = executeHttpPut(httpClient, put, JAZZ_HOST, credentials);
			return Response.ok(response).build();
		} catch (InvalidCredentialsException e) {
			return Response.status(401).entity(e.getMessage()).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(500).entity(e.getMessage()).build();
		}
	}

	@GET
	@Path("/get-links")
	@Produces({ OslcMediaType.APPLICATION_JSON, OslcMediaType.APPLICATION_XML })
	public Response getLinks(@QueryParam("url") String url, @QueryParam("credentials") String credentials,
			@QueryParam("project") String project, @QueryParam("configuratoin") String configuration)
			throws IOException {
		HttpClient httpClient = getHttpClient();
		HttpGet get = new HttpGet(url);
		get.addHeader("Accept", "application/rdf+xml");
		get.addHeader("OSLC-Core-Version", "2.0");
		get.addHeader("doorsrp-request-type", "private");
		get.addHeader("net.jazz.jfs.owning-context", project);
		if (configuration != null) {
			get.addHeader("oslc.configuration", configuration);
		}

		String response;
		try {
			HttpResponse httpResponse = executeHttpRequest(httpClient, get, JAZZ_HOST, credentials);
			response = EntityUtils.toString(httpResponse.getEntity());
			return Response.ok(response).build();
		} catch (InvalidCredentialsException e) {
			return Response.status(401).entity(e.getMessage()).build();
		} catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException | IllegalBlockSizeException
				| BadPaddingException | IOException | JSONException e) {
			return Response.status(500).entity(e.getStackTrace()).build();
		}
	}

	@GET
	@Path("/project-modules")
	public String getModules(@QueryParam("projectUri") String projectUri, @QueryParam("credentials") String credentials)
			throws InvalidCredentialsException, IOException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		String api = JAZZ_HOST + "/rm/publish/modules?projectURI=" + projectUri;
		String encrptedCredentials = Encryptor.decrypt(credentials);
		JSONObject auth = new JSONObject(encrptedCredentials);
		String username = auth.getString("username");
		String password = auth.getString("password");
		HttpGet request = new HttpGet(api);
		HttpClient httpClient = getHttpClient();
		HttpResponse response = JTSAuth.sendGetForSecureDocument(" ", request, username, password, httpClient,
				JAZZ_HOST, null);
		if (response.getStatusLine().getStatusCode() == 200) {
			return EntityUtils.toString(response.getEntity());
		} else {
			throw new InvalidCredentialsException();
		}

	}

	@DELETE
	@Path("/delete")
	@Consumes("*/*")
	@Produces("*/*")
	public Response deleteLink(@QueryParam("id") String id, @QueryParam("projectId") String projectId,
			@QueryParam("url") String url, @QueryParam("credentials") String credentials,
			@QueryParam("ibmProjectId") String ibmProjectId) throws Exception {
		HttpClient httpClient = getHttpClient();
		HttpGet getLinksRequest = new HttpGet(JAZZ_HOST + "/rm/links?target="
				+ AdapterManager.getContextUrl(httpServletRequest) + "/services/cb/serviceProviders/" + projectId
				+ "/resources/" + id + "&source=" + url.split("\\?")[0]);
		getLinksRequest.addHeader("Accept", "application/rdf+xml");
		getLinksRequest.addHeader("OSLC-Core-Version", "2.0");
		getLinksRequest.addHeader("doorsrp-request-type", "private");
		getLinksRequest.addHeader("net.jazz.jfs.owning-context", ibmProjectId);
		String gcConf = getOslcConfiguration(url);
		if (gcConf != null) {
			getLinksRequest.addHeader("oslc.configuration", gcConf);
		}
		HttpResponse httpResponse = executeHttpRequest(httpClient, getLinksRequest, JAZZ_HOST, credentials);
		String links = EntityUtils.toString(httpResponse.getEntity());
		Model model = ModelFactory.createDefaultModel();
		model.read(new StringReader(links), null);
		ResIterator resources = model.listSubjects();

		while (resources.hasNext()) {
			Resource resource = resources.next();
			if (resource.isURIResource()) {
				HttpDelete request = new HttpDelete(resource.getURI());
				request.addHeader("OSLC-Core-Version", "2.0");
				request.addHeader("doorsrp-request-type", "private");
				executeHttpDelete(httpClient, request, JAZZ_HOST, credentials);
			}
		}
		return Response.ok().build();
	}

	@POST
	@Path("/post-link")
	@Produces({ OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_RDF_XML })
	public Response addCBLink(@QueryParam("url") String url, @QueryParam("credentials") String credentials,
			@QueryParam("ibmProjectId") String ibmProjectId, @QueryParam("oslc.configuration") String configuration,
			@RequestBody String requestBody) throws IOException {
		try {
			return Response.ok(postRequest(url, requestBody, credentials, ibmProjectId, configuration)).build();
		} catch (InvalidCredentialsException e) {
			e.printStackTrace();
			return Response.status(403).entity(e.getMessage()).build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(500).entity(e.getMessage()).build();
		}

	}

	@GET
	@Path("/module-requirement")
	public String getModuleRequirement(@QueryParam("url") String url, @QueryParam("credentials") String credentials)
			throws InvalidCredentialsException, IOException, InvalidKeyException, NoSuchAlgorithmException,
			NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JSONException {

		String encrptedCredentials = Encryptor.decrypt(credentials);
		JSONObject auth = new JSONObject(encrptedCredentials);
		String username = auth.getString("username");
		String password = auth.getString("password");
		String requestUrl = JAZZ_HOST + "/rm/publish/resources?moduleURI=" + url;
		HttpGet request = new HttpGet(requestUrl);
		HttpClient httpClient = getHttpClient();
		HttpResponse response = JTSAuth.sendGetForSecureDocument(" ", request, username, password, httpClient,
				JAZZ_HOST, null);
		if (response.getStatusLine().getStatusCode() == 200) {
			return EntityUtils.toString(response.getEntity());
		} else {
			throw new InvalidCredentialsException();
		}

	}

	@POST
	@Path("/check-link")
	public Response checkLink(@QueryParam("cbProjectId") String cbProjectId,
			@QueryParam("credentials") String credentials, @RequestBody JSONObject link) {
		try {
//			String response = getRMLinks(JAZZ_HOST + "/rm/links?sourceOrTarget=" + link.getString("cbItem"),
//					cbProjectId, credentials, link.getString("ibmProjectId"));
//			if (response.contains(link.getString("rmResource")))

			HttpClient httpClient = getHttpClient();
			String rmResourceURL = link.getString("rmResource");
			try {
				rmResourceURL = link.getString("rmResource").split("?")[0];
			} catch (Exception e) {

			}
			HttpGet getLinksRequest = new HttpGet(
					JAZZ_HOST + "/rm/links?target=" + link.getString("cbItem") + "&source=" + rmResourceURL);
			getLinksRequest.addHeader("Accept", "application/rdf+xml");
			getLinksRequest.addHeader("OSLC-Core-Version", "2.0");
			getLinksRequest.addHeader("doorsrp-request-type", "private");
			getLinksRequest.addHeader("net.jazz.jfs.owning-context", link.getString("ibmProjectId"));
			String gcConf = getOslcConfiguration(rmResourceURL);
			if (gcConf != null) {
				getLinksRequest.addHeader("oslc.configuration", gcConf);
			}
			HttpResponse httpResponse = executeHttpRequest(httpClient, getLinksRequest, JAZZ_HOST, credentials);
			String response = EntityUtils.toString(httpResponse.getEntity());
			InputStream inputStream = new ByteArrayInputStream(response.getBytes());

			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder builder = factory.newDocumentBuilder();

			Document document = builder.parse(inputStream);

			NodeList links = document.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#",
					"Description");
			if (links.getLength() > 0) {
				return Response.ok(response).build();
			} else {
				return Response.status(410).build();
			}
		} catch (InvalidCredentialsException e) {
			return Response.status(403).build();
		} catch (Exception e) {
			return Response.status(500).build();
		}
	}

	@GET
	@Path("/get-artifact-revisions")
	public Response getArtifactRevisions(@QueryParam("artifactURI") String artifactURI,
			@QueryParam("credentials") String credentials) {
		try {
			return Response.ok(String.valueOf(getArtifactHistory(artifactURI, credentials))).build();
		} catch (IOException e) {
			e.printStackTrace();
			return Response.status(410).build();
		} catch (InvalidCredentialsException e) {
			return Response.status(403).build();
		} catch (Exception e) {
			return Response.status(500).build();
		}
	}
	
	@GET
	@Path("/encrypted-credentials")
	public Response getEncryptedCredentials(@QueryParam("username") String username,@QueryParam("password") String password) {
		try {
			HttpClient httpClient = getHttpClient();
			performAuthentication(username, password, httpClient, JAZZ_HOST, null);
			String data = "{\"username\" : \"" + username + "\",\"password\" : \"" + password + "\"}";
			return Response.ok(Encryptor.encrypt(data)).build();
		} catch (Exception e) {
			return Response.noContent().build();
		}
	}

	@POST
	@Path("/login")
	public Response getData(@RequestBody JSONObject credentials) {
		try {
			String username = credentials.getString("username");
			String password = credentials.getString("password");
			HttpClient httpClient = getHttpClient();
			performAuthentication(username, password, httpClient, JAZZ_HOST, null);
			URI uri = new URI(JAZZ_HOST + "/rm/admin");
			HttpGet getRequest = new HttpGet(uri);
			HttpResponse documentResponse = httpClient.execute(getRequest);

			String data = "{\"username\" : \"" + username + "\",\"password\" : \"" + password + "\"}";

			int statusCode = documentResponse.getStatusLine().getStatusCode();
			ResponseBuilder responseBuilder = Response.status(statusCode).entity(Encryptor.encrypt(data));

			for (Header header : documentResponse.getAllHeaders()) {
				responseBuilder.header(header.getName(), header.getValue());
			}
			documentResponse.getEntity().getContent().close();
			return responseBuilder.build();
		} catch (IOException | URISyntaxException io) {
			return Response.status(500).entity(io.getMessage()).build();
		} catch (InvalidCredentialsException | JSONException e) {
			return Response.status(401).entity("Invalid Credentials").build();
		} catch (Exception e) {
			return Response.status(500).entity(e.getMessage()).build();
		}
	}

	public static Response checkJiraLink(String jiraProjectId, String jiraItemId, String credentials, JSONObject link) {

		try {
//			String response = getRMLinks(JAZZ_HOST + "/rm/links?sourceOrTarget=" + link.getString("cbItem"),
//					cbProjectId, credentials, link.getString("ibmProjectId"));
//			if (response.contains(link.getString("rmResource")))

			HttpClient httpClient = getHttpClient();
			String rmResourceURL = link.getString("url");
			try {
				rmResourceURL = link.getString("url").split("?")[0];
			} catch (Exception e) {

			}

			Object entity = JiraApiService.getIBMProject(jiraProjectId).getEntity();

			String ibmProjectId = extractIbmProjectIdWithOrgJson(entity);

			HttpGet getLinksRequest = new HttpGet(JAZZ_HOST + "/rm/links?target=" + BASE_URL
					+ req_base_path + jiraProjectId + "/resources/" + jiraItemId + "&source="
					+ link.getString("url").split("\\?")[0]);
			getLinksRequest.addHeader("Accept", "application/rdf+xml");
			getLinksRequest.addHeader("OSLC-Core-Version", "2.0");
			getLinksRequest.addHeader("doorsrp-request-type", "private");
			getLinksRequest.addHeader("net.jazz.jfs.owning-context", ibmProjectId);
			String gcConf = getOslcConfiguration(rmResourceURL);
			if (gcConf != null) {
				getLinksRequest.addHeader("oslc.configuration", gcConf);
			}
			HttpResponse httpResponse = executeHttpRequest(httpClient, getLinksRequest, JAZZ_HOST, credentials);
			String response = EntityUtils.toString(httpResponse.getEntity());
			InputStream inputStream = new ByteArrayInputStream(response.getBytes());

			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder builder = factory.newDocumentBuilder();

			Document document = builder.parse(inputStream);

			NodeList links = document.getElementsByTagNameNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#",
					"Description");

			if (links.getLength() > 0) {
				return Response.ok(response).build();
			} else {
				return Response.status(410).build();
			}
		} catch (InvalidCredentialsException e) {
			return Response.status(403).build();
		} catch (Exception e) {
			return Response.status(500).build();
		}
	}

	public static HttpResponse getDetails(String url, String credentials, String ibmProject, String ibmConfig)
			throws Exception {

		HttpClient httpClient = getHttpClient();
		HttpGet get = new HttpGet(url);
		get.addHeader("Accept", "application/rdf+xml");
		get.addHeader("OSLC-Core-Version", "2.0");
		get.addHeader("doorsrp-request-type", "private");
		get.addHeader("Content-Type", "application/rdf+xml");
		if (ibmProject != null) {
//			get.addHeader("net.jazz.jfs.owning-context",
//					ibmProject.startsWith(JAZZ_HOST) ? JAZZ_HOST + "/rm/process/project-areas/" + ibmProject
//							: ibmProject);
			get.addHeader("net.jazz.jfs.owning-context", JAZZ_HOST + "/rm/process/project-areas/" + ibmProject);
		}
		if (ibmConfig != null) {
			get.addHeader("oslc.configuration", ibmConfig);
		}

		HttpResponse httpResponse = executeHttpRequest(httpClient, get, JAZZ_HOST, credentials);
		return httpResponse;
	}

	public static String deleteJiraLink(String url, String credentials, String ibmProject, String ibmConfig)
			throws Exception {

		HttpClient httpClient = getHttpClient();
		HttpDelete delete = new HttpDelete(url);
		delete.addHeader("Accept", "application/rdf+xml");
		delete.addHeader("OSLC-Core-Version", "2.0");
		delete.addHeader("doorsrp-request-type", "private");
		delete.addHeader("Content-Type", "application/rdf+xml");
		if (ibmProject != null) {
//			delete.addHeader("net.jazz.jfs.owning-context",
//					ibmProject.startsWith(JAZZ_HOST) ? JAZZ_HOST + "/rm/process/project-areas/" + ibmProject
//							: ibmProject);
			delete.addHeader("net.jazz.jfs.owning-context", JAZZ_HOST + "/rm/process/project-areas/" + ibmProject);
		}
		if (ibmConfig != null) {
			delete.addHeader("oslc.configuration", ibmConfig);
		}

		String httpResponse = executeHttpDelete(httpClient, delete, JAZZ_HOST, credentials);
		return httpResponse;
	}

	public static Response putDetails(String url, String ETag, String credentials, String requestBody)
			throws Exception {
		HttpClient httpClient = getHttpClient();
		HttpPut put = new HttpPut(url);
		put.addHeader("Accept", "application/rdf+xml");
		put.addHeader("If-Match", ETag);

		put.setEntity(new StringEntity(requestBody, StandardCharsets.UTF_8));
		put.addHeader("Content-Type", "application/rdf+xml");
		String response = executeHttpPut(httpClient, put, JAZZ_HOST, credentials);
		return Response.ok(response).build();
	}

//	private static String getRMLinks(String url, String cbProjectId, String credentials)
//			throws IOException, InvalidCredentialsException, InvalidKeyException, NoSuchAlgorithmException,
//			NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JSONException {
//		HttpClient httpClient = getHttpClient();
//
//		HttpGet request = new HttpGet(url);
//		request.addHeader("Accept", "application/rdf+xml");
//		request.addHeader("OSLC-Core-Version", "2.0");
//		request.addHeader("doorsrp-request-type", "private");
//
//		Object entity = JiraApiService.getIBMProject(cbProjectId).getEntity();
//
//		String ibmProjectId = extractIbmProjectIdWithOrgJson(entity);
//
//		request.addHeader("net.jazz.jfs.owning-context", JAZZ_HOST + "/rm/process/project-areas/" + ibmProjectId);
//		HttpGet request2 = new HttpGet(JAZZ_HOST + "/rm/process/project-areas/" + ibmProjectId);
//		executeHttpRequest(httpClient, request2, JAZZ_HOST, credentials);
//		return executeHttpGetRequest(httpClient, request, JAZZ_HOST, credentials);
//	}

	private static String executeHttpGetRequest(HttpClient httpClient, HttpGet request, String authContext,
			String credentials) throws InvalidCredentialsException, IOException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		JSONObject auth = new JSONObject(Encryptor.decrypt(credentials));

		HttpResponse response = JTSAuth.sendGetForSecureDocument("", request, auth.getString("username"),
				auth.getString("password"), httpClient, authContext, null);

		if (response.getStatusLine().getStatusCode() == 200) {
			return EntityUtils.toString(response.getEntity());
		} else {
			throw new InvalidCredentialsException();
		}
	}

	private static String extractIbmProjectIdWithOrgJson(Object entity) throws JSONException {
		final JSONArray arr = entity instanceof String ? new JSONArray((String) entity) : (JSONArray) entity;

		if (arr.isEmpty()) {
			throw new IllegalArgumentException("Expected a non-empty JSON array");
		}

		for (int idx = 0; idx < arr.length(); idx++) {
			JSONObject o = arr.getJSONObject(idx);

			String sp = o.optString("serviceProviderId", null);
			if (sp != null && !sp.isEmpty()) {
				int i = sp.lastIndexOf('/');
				if (i >= 0 && i < sp.length() - 1) {
					return sp.substring(i + 1);
				}
			}
		}

		throw new IllegalStateException("serviceProviderId not found in any array element");
	}

	public static Response deleteArtifact(String id, String projectId, String url, String credentials)
			throws Exception {

		HttpClient httpClient = getHttpClient();

		return Response.ok().build();
	}

	public static Integer getArtifactHistory(String artifactURI, String auth) throws IOException,
			ParserConfigurationException, SAXException, InvalidCredentialsException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		HttpClient httpClient = getHttpClient();
		HttpGet request = new HttpGet(JAZZ_HOST + "/rm/vvcrevisions?url=" + artifactURI.replace("?", "&"));
		request.addHeader("Accept", "application/rdf+xml");
		request.addHeader("OSLC-Core-Version", "2.0");
		request.addHeader("doorsrp-request-type", "private");
		HttpResponse httpResponse = executeHttpRequest(httpClient, request, JAZZ_HOST, auth);
		String response = EntityUtils.toString(httpResponse.getEntity());

		InputStream inputStream = new ByteArrayInputStream(response.getBytes());

		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		DocumentBuilder builder = factory.newDocumentBuilder();

		Document document = builder.parse(inputStream);

		NodeList revisions = document.getElementsByTagName("entry");

		return revisions.getLength();
	}

	public static String getArtifactDetails(String artifactURI, String auth) throws Exception {

		HttpClient httpClient = getHttpClient();
		HttpGet request = new HttpGet(artifactURI);

		request.addHeader("Accept", "application/rdf+xml");
		request.addHeader("OSLC-Core-Version", "2.0");
		request.addHeader("doorsrp-request-type", "private");

		HttpResponse httpResponse = executeHttpRequest(httpClient, request, JAZZ_HOST, auth);

		String response = EntityUtils.toString(httpResponse.getEntity());

		String xml = response;
		String primaryText = extractPrimaryTextPlain(xml);

		if (!response.trim().startsWith("<")) {
			System.out.println("Not XML response → authentication/config error.");
			return null;
		}

		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		DocumentBuilder builder = factory.newDocumentBuilder();

		Document document = builder.parse(new ByteArrayInputStream(response.getBytes(StandardCharsets.UTF_8)));
		return primaryText;
	}

	public static String extractPrimaryTextPlain(String xml) {
		try {
			// Parse XML
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

			// XPath
			XPath xpath = XPathFactory.newInstance().newXPath();
			xpath.setNamespaceContext(new NamespaceContext() {
				public String getNamespaceURI(String prefix) {
					if ("jazz_rm".equals(prefix))
						return "http://jazz.net/ns/rm#";
					return null;
				}

				public String getPrefix(String uri) {
					return null;
				}

				public Iterator getPrefixes(String uri) {
					return null;
				}
			});

			Node node = (Node) xpath.evaluate("//jazz_rm:primaryText", doc, XPathConstants.NODE);

			if (node == null)
				return null;

			// Extract inner XML
			Node inner = node.getFirstChild();
			if (inner == null)
				return null;

			StringWriter writer = new StringWriter();
			Transformer transformer = TransformerFactory.newInstance().newTransformer();
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			transformer.transform(new DOMSource(inner), new StreamResult(writer));

			String html = writer.toString();

			// Convert XHTML → plain text
			return html.replaceAll("<[^>]+>", "").trim();

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

//	private static String getRMLinks(String url, String cbProjectId, String credentials, String ibmProjectId)
//			throws IOException, InvalidCredentialsException, InvalidKeyException, NoSuchAlgorithmException,
//			NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException, JSONException {
//		HttpClient httpClient = getHttpClient();
//		HttpGet request = new HttpGet(url);
//		request.addHeader("Accept", "application/rdf+xml");
//		request.addHeader("OSLC-Core-Version", "2.0");
//		request.addHeader("doorsrp-request-type", "private");
//		request.addHeader("net.jazz.jfs.owning-context", ibmProjectId);
//		return executeHttpRequest(httpClient, request, JAZZ_HOST, credentials);
//	}

	public static String postRequest(String url, String body, String credentials, String ibmProjectId,
			String ibmConfiguration)
			throws IOException, InvalidCredentialsException, JSONException, InvalidKeyException,
			NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		HttpClient httpClient = getHttpClient();
		HttpPost request = new HttpPost(url);
		request.addHeader("OSLC-Core-Version", "2.0");
		request.addHeader("doorsrp-request-type", "private");
		request.addHeader("Content-Type", "application/rdf+xml");

		if (ibmProjectId != null) {
			String projectUrl = "";
			if(ibmProjectId.startsWith(JAZZ_HOST)) {
				projectUrl = ibmProjectId;
			}else {
				projectUrl = JAZZ_HOST + "/rm/process/project-areas/" + ibmProjectId;
			}
			request.addHeader("net.jazz.jfs.owning-context", projectUrl);
		}
		if (ibmConfiguration != null) {
			request.addHeader("oslc.configuration", ibmConfiguration);
		}
		request.setEntity(new StringEntity(body, "UTF-8"));
		return executeHttpPost(httpClient, request, JAZZ_HOST, credentials);
	}

	private static HttpResponse performAuthentication(String login, String password, HttpClient httpClient,
			String jtsURI, RequestConfig config) throws IOException, InvalidCredentialsException {
		HttpPost formPost = new HttpPost(jtsURI + "/jts/j_security_check");
		List<NameValuePair> nvps = new ArrayList<>();
		nvps.add(new BasicNameValuePair("j_username", login));
		nvps.add(new BasicNameValuePair("j_password", password));
		formPost.setEntity(new UrlEncodedFormEntity(nvps));
		formPost.setConfig(config);

		HttpResponse formResponse = httpClient.execute(formPost);
		formResponse.getEntity().getContent().close();

		int formSc = formResponse.getStatusLine().getStatusCode();
		if (formSc == 200 || formSc == 302) {
			Header header = formResponse.getFirstHeader(FORM_AUTH_HEADER);
			String redirectURI = formResponse.getFirstHeader("Location").getValue();
			if ((header != null) && (header.getValue().equals(FORM_AUTH_FAILED_MSG))) {
				throw new InvalidCredentialsException("Authentication failed");
			} else if (formSc == 302 && redirectURI.contains(FORM_AUTH_FAILED_URI)) {
				throw new InvalidCredentialsException("Authentication failed");
			} else {
				try {
					formPost.setURI(new URI(redirectURI));
					formResponse = httpClient.execute(formPost);
				} catch (URISyntaxException e) {
					e.printStackTrace();
				}
				formResponse.getEntity().getContent().close();
				return null;
			}
		} else {
			throw new InvalidCredentialsException("Authentication failed");
		}
	}

	private static HttpClient getHttpClient() throws IOException {
		try {
			SSLContext sslContext = new SSLContextBuilder()
					.loadTrustMaterial(null, (TrustStrategy) (chain, authType) -> true).build();

			SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext,
					NoopHostnameVerifier.INSTANCE);

			return HttpClients.custom().setSSLSocketFactory(sslSocketFactory).build();
		} catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
			throw new IOException("Failed to create HTTP client with SSL support", e);
		}
	}

	public static String getOslcConfiguration(String url) {
		try {
			URI uri = new URI(url);
			String query = uri.getQuery();

			if (query != null) {
				String[] params = query.split("&");
				for (String param : params) {
					if (param.startsWith("oslc.configuration=")) {
						return param.substring("oslc.configuration=".length());
					} else if (param.startsWith("oslc_config.context=")) {
						return param.substring("oslc_config.context=".length());
					}
				}
			}
		} catch (URISyntaxException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static String getBaseURL(String url) {
		URI uri = URI.create(url);
		return uri.getScheme() + "://" + uri.getAuthority() + uri.getPath();
	}
}
