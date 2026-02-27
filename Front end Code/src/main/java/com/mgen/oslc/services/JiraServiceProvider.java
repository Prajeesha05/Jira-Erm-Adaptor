package com.mgen.oslc.services;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HEAD;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.eclipse.lyo.oslc4j.core.model.Compact;
import org.eclipse.lyo.oslc4j.core.model.OslcMediaType;
import org.eclipse.lyo.oslc4j.core.model.Preview;
import org.springframework.web.bind.annotation.RequestBody;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.resources.OSLCConstants;
import com.mgen.oslc.utils.AppScheduler;
import com.mgen.oslc.utils.LinkModel;
//import com.mgen.oslc.resources.Requirement;

@Path("{applicationType}/serviceProviders/{serviceProviderId}/resources")
public class JiraServiceProvider {

	@Context
	private HttpServletRequest httpServletRequest;
	@Context
	private HttpServletResponse httpServletResponse;
	@Context
	private UriInfo uriInfo;

	private static final String JIRA_HOST;
	private static final String fieldId;
	private static final String Jira_credentials;

	static {
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			JIRA_HOST = props.getProperty("jiraHost");
			fieldId = props.getProperty("jiraCustomField");
			Jira_credentials=props.getProperty("jiraCredentials");
			AppScheduler.start();
		} catch (IOException e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

	public JiraServiceProvider() {
		super();
	}

	@GET
	@Path("/{resourceType}/selector")
	@Consumes({ MediaType.TEXT_HTML, MediaType.WILDCARD })
	public void RequirementSelector(@PathParam("resourceType") final String resourceType,
			@PathParam("serviceProviderId") final String serviceProviderId,
			@QueryParam("oslc_config.context") String gcConf, @Context UriInfo uriInfo, @QueryParam("type") String type)
			throws ServletException, IOException {
		try {
			String baseUrl = AdapterManager.getContextUrl(httpServletRequest);
			httpServletRequest.setAttribute("selectionUri", baseUrl);
			httpServletRequest.setAttribute("JiraProject", serviceProviderId);
			httpServletRequest.setAttribute("jiraHost", JIRA_HOST);
			httpServletRequest.setAttribute("contextPath", httpServletRequest.getContextPath());
			httpServletRequest.setAttribute("gcConf", gcConf);
			httpServletRequest.setAttribute("resourceType", resourceType);
			httpServletRequest.setAttribute("type", type);
			RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/selector.jsp");
			rd.forward(httpServletRequest, httpServletResponse);
		} catch (Exception e) {
			e.printStackTrace();
			throw new WebApplicationException(e);
		}
	}

//	@GET
//	@Path("/{requirementId}")
//	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML })
//	public void getRequirementAsRDF(@PathParam("requirementId") final String requirementId,
//			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
//			throws IOException, ServletException, URISyntaxException, JSONException {
//		String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
//
//		URI uri = new URI(baseUrl);
//
//		String path = uri.getPath();
//		String trimmedPath = path.substring(0, path.indexOf("/resources"));
//		String projectUrl = uri.getScheme() + "://" + uri.getAuthority() + trimmedPath;
//		String itemUrl = uri.getScheme() + "://" + uri.getAuthority() + path;
//		String oslcConf = httpServletRequest.getHeader("Configuration-Context");
//		if (oslcConf != null) {
//			httpServletRequest.setAttribute("oslc-config", "?oslc_config.context=" + oslcConf);
//		}
//
//		httpServletRequest.setAttribute("itemURI", itemUrl);
//		httpServletRequest.setAttribute("itemID", requirementId);
//		httpServletRequest.setAttribute("project", projectUrl);
//		JSONObject itemDetails = JiraService.getDetails(requirementId);
//		JSONObject itemFields = itemDetails.getJSONObject("fields");
//
//		httpServletRequest.setAttribute("title", itemFields.getString("summary"));
//		httpServletRequest.setAttribute("links", getLinksFromJira(requirementId));
//
//		httpServletResponse.addHeader("OSLC-Core-Version", "2.0");
//		httpServletResponse.addHeader("ETag", "sdfghjk");
//		httpServletResponse.addHeader("Vary", "Accept,OSLC-Core-Version");
//		
//		final RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/requirement_rdf.jsp");
//		rd.forward(httpServletRequest, httpServletResponse);
//
//	}
//	

	@GET
	@Path("/{requirementId}")
	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML })
	public Response getRequirementAsRDF(@PathParam("requirementId") String requirementId,
			@PathParam("serviceProviderId") String serviceProviderId, @Context UriInfo uriInfo) throws Exception {

//	    String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
		String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

		URI uri = uriInfo.getRequestUri();
		String path = uri.getPath();
		String trimmedPath = path.substring(0, path.indexOf("/resources"));

		String projectUrl = serviceProviderId;
		String itemUrl = uri.toString();

		JSONObject itemDetails = JiraService.getDetails(requirementId);
		JSONObject fields = itemDetails.getJSONObject("fields");
		String title = fields.getString("summary");
		String itemStatus=fields.getJSONObject("status").getString("name");

		JSONArray links = getLinksFromJira(requirementId);
		String oslcConf = httpServletRequest.getHeader("Configuration-Context");
		System.out.println("oslc");
		System.out.println(oslcConf);

		String rdfXml = buildExactRdfXml(itemUrl, requirementId, title, projectUrl, baseUrl, oslcConf, links,itemStatus);

		return Response.ok(rdfXml).type("application/rdf+xml; charset=UTF-8").header("OSLC-Core-Version", "2.0")
				.header("Vary", "Accept,OSLC-Core-Version").build();
	}

	private String buildExactRdfXml(String itemURI, String itemID, String title, String project, String baseUrl,
			String oslcConfig, JSONArray links,String status) throws JSONException {

		StringBuilder rdf = new StringBuilder();

		rdf.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		rdf.append("<rdf:RDF\n").append(" xmlns:rqm_auto=\"http://jazz.net/ns/auto/rqm#\"\n")
				.append(" xmlns:acp=\"http://jazz.net/ns/acp#\"\n")
				.append(" xmlns:calm=\"http://jazz.net/xmlns/prod/jazz/calm/1.0/\"\n")
				.append(" xmlns:acc=\"http://open-services.net/ns/core/acc#\"\n")
				.append(" xmlns:process=\"http://jazz.net/ns/process#\"\n")
				.append(" xmlns:dcterms=\"http://purl.org/dc/terms/\"\n")
				.append(" xmlns:skos=\"http://www.w3.org/2004/02/skos/core#\"\n")
				.append(" xmlns:jrs=\"http://jazz.net/ns/jrs#\"\n")
				.append(" xmlns:oslc_auto=\"http://open-services.net/ns/auto#\"\n")
				.append(" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema#\"\n")
				.append(" xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n")
				.append(" xmlns:bp=\"http://open-services.net/ns/basicProfile#\"\n")
				.append(" xmlns:cmx=\"http://open-services.net/ns/cm-x#\"\n")
				.append(" xmlns:rdfs=\"http://www.w3.org/2000/01/rdf-schema#\"\n")
				.append(" xmlns:rqm_lm=\"http://jazz.net/ns/qm/rqm/labmanagement#\"\n")
				.append(" xmlns:oslc=\"http://open-services.net/ns/core#\"\n")
				.append(" xmlns:owl=\"http://www.w3.org/2002/07/owl#\"\n")
				.append(" xmlns:rqm_process=\"http://jazz.net/xmlns/prod/jazz/rqm/process/1.0/\"\n")
				.append(" xmlns:jazz=\"http://jazz.net/ns/jazz#\"\n")
				.append(" xmlns:oslc_config=\"http://open-services.net/ns/config#\"\n")
				.append(" xmlns:oslc_cm=\"http://open-services.net/ns/cm#\"\n")
				.append(" xmlns:rqm_qm=\"http://jazz.net/ns/qm/rqm#\"\n")
				.append(" xmlns:oslc_qm=\"http://open-services.net/ns/qm#\"\n")
				.append(" xmlns:oslc_rm=\"http://open-services.net/ns/rm#\"\n")
				.append(" xmlns:foaf=\"http://xmlns.com/foaf/0.1/\"\n")
				.append(" xmlns:rqm_merged=\"http://jazz.net/ns/lqe/merge/gensym/qm/\"\n")
				.append(" xmlns:rtc_cm=\"http://jazz.net/xmlns/prod/jazz/rtc/cm/1.0/\">\n");

		rdf.append("<rdf:Description rdf:about=\"").append(itemURI).append("\">\n");
        rdf.append("<dcterms:identifier rdf:datatype=\"http://www.w3.org/2001/XMLSchema#string\">").append(itemID)
				.append("</dcterms:identifier>\n");
		
		//check for the application type and define the rdf type:QM or CCM

	    rdf.append("<rdf:type rdf:resource=\"http://open-services.net/ns/qm#TestCase\"/>\n");
		rdf.append("<rdf:type rdf:resource=\"http://open-services.net/ns/cm#ChangeRequest\"/>\n");
//		rdf.append("<rtc_cm:type rdf:resource=\"https://devalm:9443/ccm/oslc/types/_miUkEQVgEfCBlvVu3SQ7FQ/task\"/>\n");
		rdf.append("<rtc_cm:type rdf:resource=\"https://devalm:9443/dev-oslc/services/jira/serviceProviders/"+project+"/task\"/>\n");
		rdf.append("<rqm_qm:category_n-UA9wVgEfCX8aIek7eE9g rdf:resource=\"https://devalm:9443/qm/service/com.ibm.rqm.integration.service.IIntegrationService/resources/JKE+Life+%28QM%29/category/urn:com.ibm.rqm:category:_n-VPEgVgEfCX8aIek7eE9g#\"/>");
		rdf.append("<rqm_qm:category_n_cpZAVgEfCX8aIek7eE9g rdf:resource=\"https://devalm:9443/qm/service/com.ibm.rqm.integration.service.IIntegrationService/resources/JKE+Life+%28QM%29/category/urn:com.ibm.rqm:category:_n_fFoAVgEfCX8aIek7eE9g#\"/>");
		rdf.append("<rqm_qm:category rdf:resource=\"https://devalm:9443/qm/service/com.ibm.rqm.integration.service.IIntegrationService/resources/JKE+Life+%28QM%29/category/urn:com.ibm.rqm:category:_n-VPEgVgEfCX8aIek7eE9g\"/>");
	    rdf.append("<dcterms:title>").append(escapeXml(itemID+":"+title)).append("</dcterms:title>\n");

		if (oslcConfig != null && !oslcConfig.isEmpty()) {
			rdf.append("<dcterms:relation rdf:resource=\"").append(itemURI).append(oslcConfig).append("\"/>\n");

			rdf.append("<oslc_config:component rdf:resource=\"").append(oslcConfig).append("\"/>\n");
		}

		// OSLC links
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject e = links.getJSONObject(i);
				String type = e.optString("link_type");
				String url = e.optString("url");

				if (type.isEmpty() || url.isEmpty() || type.contains("references")) {
					continue;
				}

				if (url.contains("?oslc")) {
					url = url.split("\\?")[0];
				}

				if (type.contains("validatedBy")) {
					rdf.append("<oslc_qm:validatesRequirement rdf:resource=\"").append(url).append("\"/>\n");
				
				} else if (type.contains("implementedBy")) {
					rdf.append("<oslc_cm:implementsRequirement rdf:resource=\"").append(url).append("\"/>\n");
					
				} else if (type.contains("trackedBy")) {
					rdf.append("<oslc_cm:tracksRequirement rdf:resource=\"").append(url).append("\"/>\n");
					
				} else if (type.contains("affectedBy")) {
					rdf.append("<oslc_cm:affectsRequirement rdf:resource=\"").append(url).append("\"/>\n");
					
				}
			}
		}

		rdf.append("<process:projectArea rdf:resource=\"").append(baseUrl).append("/services/jira/serviceProviders/")
				.append(project).append("/process\"/>\n");
		rdf.append(" <oslc:instanceShape rdf:resource=\"https://devalm:9443/qm/oslc_qm/contexts/_nkJNcQVgEfCX8aIek7eE9g/shape/resource/com.ibm.rqm.planning.VersionedTestCase\"/>;")
		//rdf.append("<oslc:instanceShape rdf:resource=\"").append(baseUrl).append("/services/jira/serviceProviders/"+project+"/testcase")
		   .append("\"/>\n");
//		rdf.append("<oslc:instanceShape rdf:resource=\"").append(baseUrl).append("/services/jira/serviceProviders/"+project+"/issue")
//		   .append("\"/>\n");
		
		rdf.append(" <rqm_qm:scriptStepCount rdf:datatype=\"http://www.w3.org/2001/XMLSchema#long\">0</rqm_qm:scriptStepCount>");

		rdf.append("<oslc:serviceProvider rdf:resource=\"").append(baseUrl).append("/services/jira/serviceProviders/")
				.append(project).append("\"/>\n");

		rdf.append("<oslc:shortId>").append(itemID).append("</oslc:shortId>\n");
		rdf.append("<rqm_qm:shortIdentifier rdf:datatype=\"http://www.w3.org/2001/XMLSchema#string\">")
		   .append(itemID)
		   .append("</rqm_qm:shortIdentifier>\n");

	
		rdf.append("<oslc_cm:status>").append(status).append("</oslc_cm:status>\n");

		rdf.append("<acc:accessContext rdf:resource=\"").append(baseUrl).append("/services/process/acclist#")
				.append(project).append("\"/>\n");

		rdf.append("</rdf:Description>\n");

		// references reification
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject e = links.getJSONObject(i);
				if (e.optString("link_type").contains("references")) {

					rdf.append("<rdf:Description rdf:nodeID=\"A").append(i).append("\">\n")
							.append("<rdf:subject rdf:resource=\"").append(e.optString("url")).append("\"/>\n")
							.append("<rdf:predicate rdf:resource=\"http://purl.org/dc/terms/references\"/>\n")
							.append("<rdf:object rdf:resource=\"").append(itemURI).append("\"/>\n")
							.append("<rdf:type rdf:resource=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#Statement\"/>\n")
							.append("<dcterms:title>").append(escapeXml(title)).append("</dcterms:title>\n")
							.append("</rdf:Description>\n");
				}
			}
		}

		rdf.append("</rdf:RDF>");
		return rdf.toString();
	}

	private String escapeXml(String value) {
		return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
				.replace("'", "&apos;");
	}
	
	   

	@HEAD
	@Path("/{requirementId}")
	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_JSON,
			OslcMediaType.TEXT_TURTLE })
	public Response requirementUpdated(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
			throws IOException, ServletException, URISyntaxException, JSONException {
		URI resourceUri = uriInfo.getRequestUri();

		int itemHistory = JiraService.getItemHistory(requirementId.toString());
		Map<String, String> headers = new HashMap<>();
		headers.put("Location", resourceUri.toString());
		headers.put("Content-Location", resourceUri.toString() + "?revision=" + itemHistory);
		headers.put("ETag", itemHistory + "");
		headers.put("Content-Length", "0");
		Response.ResponseBuilder responseBuilder = Response.ok();
		headers.forEach(responseBuilder::header);
		return responseBuilder.build();
	}

	@HEAD
	@Path("/{requirementId}")
	@Produces({ "application/x-oslc-qm-resource+xml", "application/x-oslc-qm-testcase-1.0+xml" })
	public Response requirementasQM(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
			throws IOException, ServletException, URISyntaxException, JSONException {

//		final RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/requirement_rdf.jsp");
//		rd.forward(httpServletRequest, httpServletResponse);
//		httpServletResponse.flushBuffer();

//	    String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
		String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

		URI uri = uriInfo.getRequestUri();
		String path = uri.getPath();
		String trimmedPath = path.substring(0, path.indexOf("/resources"));

		String projectUrl = serviceProviderId;
		String itemUrl = uri.toString();

		JSONObject itemDetails = JiraService.getDetails(requirementId);
		JSONObject fields = itemDetails.getJSONObject("fields");
		String title = fields.getString("summary");
		String itemStatus=fields.getJSONObject("status").getString("name");

		JSONArray links = getLinksFromJira(requirementId);
		String oslcConf = httpServletRequest.getHeader("Configuration-Context");

		String rdfXml = buildExactRdfXml(itemUrl, requirementId, title, projectUrl, baseUrl, oslcConf, links,itemStatus);

		return Response.ok(rdfXml).type("application/rdf+xml; charset=UTF-8").header("OSLC-Core-Version", "2.0")
				.header("Vary", "Accept,OSLC-Core-Version").build();

	}

	@GET
	@Path("/{requirementId}")
	@Produces({ MediaType.TEXT_HTML })
	public Response getRequirementasHTMLwithRevision(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @QueryParam("revision") String revision)
			throws ServletException, IOException, URISyntaxException, JSONException {
		URI uri = new URI(JIRA_HOST + "/browse/" + requirementId);
		return Response.status(Status.MOVED_PERMANENTLY).location(uri).build();
	}

	@GET
	@Path("/{requirementId}")
	@Produces({ MediaType.TEXT_HTML })
	public Response getRequirementAsHtml(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId)
			throws ServletException, IOException, URISyntaxException {
		URI uri = new URI(JIRA_HOST + "/browse/" + requirementId);
		return Response.status(Status.MOVED_PERMANENTLY).location(uri).build();
	}

	@GET
	@Path("/{requirementId}")
	@Produces({ OslcMediaType.APPLICATION_X_OSLC_COMPACT_XML })
	public Compact getRequirementCompact(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId)
			throws ServletException, IOException, URISyntaxException {
		String iconUri = "";
		String title = "";

		String about = "";

		try {
//			JSONObject responsedetails = JiraService.getCompleteIssueDetails(requirementId);
			JSONObject cbItemdetails = JiraService.getCompleteIssueDetails(requirementId).getJSONObject("fields");
//			JSONObject cbItem = cbItemdetails.getJSONObject("issuetype");
			String contextUrl = AdapterManager.getContextUrl(httpServletRequest);
			URL url = new URI(contextUrl + "/images/jira-icon.png").toURL();
			BufferedImage originalImage = ImageIO.read(url);

			if (originalImage == null) {
				originalImage = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
				Graphics2D g2 = originalImage.createGraphics();
				g2.setColor(Color.WHITE);
				g2.fillRect(0, 0, 32, 32);
				g2.setColor(Color.WHITE);
				g2.drawRect(0, 0, 31, 31);
				g2.drawString("N/A", 6, 20); // Static text placeholder
				g2.dispose();
			}

			BufferedImage newImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(),
					BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = newImage.createGraphics();

			Color color = Color.WHITE;

			// Fill the new image with the background color
			graphics.setColor(color);
			graphics.fillRect(0, 0, newImage.getWidth(), newImage.getHeight());

			// Draw the original image on top of the background
			graphics.drawImage(originalImage, 0, 0, null);
			graphics.dispose();

			// Convert the new image to a base64 string
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(newImage, "PNG", baos);
			byte[] newImageBytes = baos.toByteArray();
			iconUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(newImageBytes);
			title = (String) cbItemdetails.get("summary");

			about = (String) cbItemdetails.get("summary");
		} catch (Exception e) {
		}
		String smallPreviewHintHeight = "10em";
		String smallPreviewHintWidth = "45em";
		String largePreviewHintHeight = "20em";
		String largePreviewHintWidth = "45em";
		String request = AdapterManager.getRequestUrl(httpServletRequest);
		final Compact compact = new Compact();
		compact.setShortTitle(title);
		compact.setTitle(title);
		compact.setIcon(new URI(iconUri));
		final Preview smallPreview = new Preview();
		smallPreview.setHintHeight(smallPreviewHintHeight);
		smallPreview.setHintWidth(smallPreviewHintWidth);
		smallPreview.setDocument(UriBuilder.fromUri(request).path("smallPreview").build());
		compact.setSmallPreview(smallPreview);
		final Preview largePreview = new Preview();
		largePreview.setHintHeight(largePreviewHintHeight);
		largePreview.setHintWidth(largePreviewHintWidth);
		largePreview.setDocument(UriBuilder.fromUri(request).path("largePreview").build());
		compact.setLargePreview(largePreview);
		httpServletResponse.addHeader(OSLCConstants.HDR_OSLC_VERSION, OSLCConstants.OSLC_VERSION_V2);
		return compact;
	}

	@GET
	@Path("/{requirementId}/smallPreview")
	public void getRequirementAsHtmlSmallPreview(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId)
			throws ServletException, IOException, URISyntaxException {
		httpServletRequest.setAttribute("itemId", requirementId);
		httpServletRequest.setAttribute("jiraHost", JIRA_HOST);
		httpServletRequest.setAttribute("contextPath", httpServletRequest.getContextPath());
		RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/smallpreview.jsp");
		httpServletResponse.addHeader(OSLCConstants.HDR_OSLC_VERSION, OSLCConstants.OSLC_VERSION_V2);
		rd.forward(httpServletRequest, httpServletResponse);
	}

	@GET
	@Path("/{requirementId}/largePreview")
	@Produces({ MediaType.TEXT_HTML })
	public void getRequirementAsHtmlLargePreview(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId)
			throws ServletException, IOException, URISyntaxException {
		httpServletRequest.setAttribute("itemId", requirementId);
		httpServletRequest.setAttribute("jiraHost", JIRA_HOST);
		httpServletRequest.setAttribute("contextPath", httpServletRequest.getContextPath());
		RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/largepreview.jsp");
		httpServletResponse.addHeader(OSLCConstants.HDR_OSLC_VERSION, OSLCConstants.OSLC_VERSION_V2);
		rd.forward(httpServletRequest, httpServletResponse);
	}

	// returnRdf
	@GET
	@Path("/{requirementId}")
	@Produces({ "application/x-oslc-qm-resource+xml", "application/x-oslc-qm-testcase-1.0+xml" })
	public Response getRequirementAsQm(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
			throws IOException, ServletException, URISyntaxException, JSONException {
//		final RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/requirement_rdf.jsp");
//		rd.forward(httpServletRequest, httpServletResponse);
//		httpServletResponse.flushBuffer();

//	    String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
		String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

		URI uri = uriInfo.getRequestUri();
		String path = uri.getPath();
		String trimmedPath = path.substring(0, path.indexOf("/resources"));

		String projectUrl = serviceProviderId;
		String itemUrl = uri.toString();

		JSONObject itemDetails = JiraService.getDetails(requirementId);
		JSONObject fields = itemDetails.getJSONObject("fields");
		String title = fields.getString("summary");
		String itemStatus=fields.getJSONObject("status").getString("name");

		JSONArray links = getLinksFromJira(requirementId);
		String oslcConf = httpServletRequest.getHeader("Configuration-Context");

		String rdfXml = buildExactRdfXml(itemUrl, requirementId, title, projectUrl, baseUrl, oslcConf, links,itemStatus);

		return Response.ok(rdfXml).type("application/rdf+xml; charset=UTF-8").header("OSLC-Core-Version", "2.0")
				.header("Vary", "Accept,OSLC-Core-Version").build();
	}

	@GET
	@Path("/{requirementId}")
	@Produces({ "application/x-oslc-cm-change-request+json" })
	public Response getRequirement(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
			throws IOException, ServletException, URISyntaxException, JSONException {
		JSONObject links = new JSONObject();

		MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();

		if (!queryParams.isEmpty()) {
			String firstParamName = queryParams.keySet().iterator().next();
			String firstParamValue = queryParams.getFirst(firstParamName);
			links.put(firstParamValue, new JSONArray());
			return Response.ok(links.toString()).build();
		} else {

//		    String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
			String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

			URI uri = uriInfo.getRequestUri();
			String path = uri.getPath();
			String trimmedPath = path.substring(0, path.indexOf("/resources"));

			String projectUrl = serviceProviderId;
			String itemUrl = uri.toString();

			JSONObject itemDetails = JiraService.getDetails(requirementId);
			JSONObject fields = itemDetails.getJSONObject("fields");
			String title = fields.getString("summary");
			String itemStatus=fields.getJSONObject("status").getString("name");

			JSONArray itemlinks = getLinksFromJira(requirementId);
			String oslcConf = httpServletRequest.getHeader("Configuration-Context");

			String rdfXml = buildExactRdfXml(itemUrl, requirementId, title, projectUrl, baseUrl, oslcConf, itemlinks,itemStatus);

			return Response.ok(rdfXml).type("application/rdf+xml; charset=UTF-8").header("OSLC-Core-Version", "2.0")
					.header("Vary", "Accept,OSLC-Core-Version").build();

//			links.put("calm:testedByTestCase", new JSONArray());
//			return Response.ok(links.toString()).build();
//			  return Response.ok().build();
		}
	}

	@GET
	@Path("/{requirementId}")
	@Produces({ "application/json" })
	public Response getRequirementQM(@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @Context UriInfo uriInfo)
			throws IOException, ServletException, URISyntaxException, JSONException {
		JSONObject links = new JSONObject();

		MultivaluedMap<String, String> queryParams = uriInfo.getQueryParameters();

		if (!queryParams.isEmpty()) {
			String firstParamName = queryParams.keySet().iterator().next();
			String firstParamValue = queryParams.getFirst(firstParamName);
			JSONArray ibmLinks = new JSONArray();
			try {
				JSONArray allIBMLinks = new JSONArray(JiraService.getCompleteIssueDetails(requirementId)
						.getJSONObject("item").getString("iBMOSLCResources"));
				for (int i = 0; i < allIBMLinks.length(); i++) {
					JSONObject ibmLink = allIBMLinks.getJSONObject(i);
					String linkType = firstParamValue.replace("cm", "qm");
					if (ibmLink.getString("type").equals(linkType)) {
						JSONObject link = new JSONObject();
						link.put("rdf:resource", ibmLink.getString("resourceURL"));
						link.put("dcterms:title", ibmLink.getJSONObject("title").getString("title"));
						ibmLinks.add(link);
					}
				}
			} catch (Exception e) {

			}
			links.put(firstParamValue, ibmLinks);
			return Response.ok(links.toString()).build();
		} else {
			links.put("calm:testedByTestCase", new JSONArray());
			return Response.ok(links).build();
		}
	}

	@PUT
	@Path("/{requirementId}")
	@Produces("application/x-oslc-cm-change-request+json")
	public Response updateRequirement(@PathParam("applicationType") String applicationType,
			@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @QueryParam("revision") String revision,
			@RequestBody String body) throws ServletException, IOException, URISyntaxException, JSONException {
		JSONObject jsonBody = new JSONObject(body);

		Set<String> keys = jsonBody.keySet();
		for (String key : keys) {
			JSONArray itemsArray = jsonBody.getJSONArray(key);
			String type = "oslc_cm:" + key.split(":")[1];
			for (int i = 0; i < itemsArray.length(); i++) {
				JSONObject item = itemsArray.getJSONObject(i);
				JiraService.updateCustomfield(requirementId, itemsArray, null);
			}
		}

		return Response.ok().build();
	}

	@PUT
	@Path("/{requirementId}")
	@Produces("application/json")
	public Response updateRequirementAsQM(@PathParam("applicationType") String applicationType,
			@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @QueryParam("revision") String revision,
			@RequestBody String body, @QueryParam("oslc.properties") String linkType,
			@QueryParam("oslc_config.context") String configuration)
			throws ServletException, IOException, URISyntaxException, JSONException {
		JSONObject jsonBody = new JSONObject(body);
		JSONArray itemsArray = jsonBody.getJSONArray(linkType);
		String modifiedType = "oslc_qm:" + linkType.split(":")[1];

		try {
			JSONArray allIBMLinks = new JSONArray(JiraService.getCompleteIssueDetails(requirementId)
					.getJSONObject("item").getString("iBMOSLCResources"));

			Set<String> validTestCaseResources = new HashSet<>();
			for (int i = 0; i < itemsArray.length(); i++) {
				String ibmLink = itemsArray.getJSONObject(i).getString("rdf:resource");
				if (!ibmLink.contains("oslc_config.context") && configuration != null) {
					ibmLink = ibmLink + "?oslc_config.context=" + configuration;
				}
				validTestCaseResources.add(ibmLink);
			}

			JSONArray filteredReferences = new JSONArray();
			for (int i = 0; i < allIBMLinks.length(); i++) {
				JSONObject ref = allIBMLinks.getJSONObject(i);
				String type = ref.optString("type");
				String resourceURL = ref.optString("resourceURL");

				if (!modifiedType.equals(type) || validTestCaseResources.contains(resourceURL)) {
					if (type.equals("")) {
						ref.put("type", modifiedType);
					}
					filteredReferences.put(ref);
				}
			}

			JSONObject jsonData = new JSONObject();
			jsonData.put("id", requirementId);
			jsonData.put("iBMOSLCResources", filteredReferences.toString());

			JiraService.makeHttpPutCall(JIRA_HOST + "/rest/item", jsonData);
		} catch (Exception e) {

		}
		jsonBody.put("rdf:about", AdapterManager.getRequestUrl(httpServletRequest));
		return Response.ok(jsonBody).build();
	}

	@PUT
	@Path("/{requirementId}")
	@Consumes("application/x-oslc-qm-testcase-1.0+xml")
	public Response updateRequirementAsQMwithRDFType(@PathParam("applicationType") String applicationType,
			@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @QueryParam("revision") String revision,
			@RequestBody String body, @QueryParam("oslc.properties") String linkType)
			throws ServletException, IOException, URISyntaxException, JSONException {
		Response.ResponseBuilder responseBuilder = Response.ok();
		String requestUrl = AdapterManager.getRequestUrl(httpServletRequest);
		String trimmedUrl = ERMApiService.getBaseURL(requestUrl);
		String oslcConf = httpServletRequest.getHeader("oslc.configuration");
		if (oslcConf != null) {
			JSONArray linksFromJira = getLinksFromJira(requirementId);
			List<String> allLinks = new ArrayList<>();
			for (int i = 0; i < linksFromJira.length(); i++) {
				JSONObject linkData = linksFromJira.getJSONObject(i);
				if (linkData.getString("link_type").contains("#validatedBy")
						&& linkData.getString("url").contains(oslcConf)) {
					allLinks.add(linkData.getString("url").split("\\?")[0]);
				}
			}

			List<String> linksInRDF = getLinksFromRDF(body, "calm:validatesRequirement");
			List<String> removedLinks = allLinks.stream().filter(link -> !linksInRDF.contains(link))
					.collect(Collectors.toList());
			for (String link : removedLinks) {
				LinksService.removeLink(link, trimmedUrl, "http://open-services.net/ns/rm#validatedBy", oslcConf, null);
				JSONArray data = JiraService.getCustomAttributeDetails(requirementId,Jira_credentials);
				JSONArray updatedArray = new JSONArray();
				for (int i = 0; i < data.length(); i++) {
					String artifactUrl = link + "?oslc_config.context=" + oslcConf;
					String jiraArtLink = data.getJSONObject(i).getString("url");
					if (!jiraArtLink.equals(artifactUrl)) {
						updatedArray.put(data.getJSONObject(i));
					}
				}
				JiraService.updateCustomfield(requirementId, updatedArray, null);
			}
		}
		responseBuilder.header("OSLC-Core-Version", "2.0");
		return responseBuilder.build();
	}

	@PUT
	@Path("/{requirementId}")
	public Response updateRequirementAsQMwithoutType(@PathParam("applicationType") String applicationType,
			@PathParam("requirementId") final String requirementId,
			@PathParam("serviceProviderId") final String serviceProviderId, @QueryParam("revision") String revision,
			@RequestBody String body, @QueryParam("oslc.properties") String linkType)
			throws ServletException, IOException, URISyntaxException, JSONException {

		Response.ResponseBuilder responseBuilder = Response.ok();
		String requestUrl = AdapterManager.getRequestUrl(httpServletRequest);
		String issueUrl = ERMApiService.getBaseURL(requestUrl);
		String oslcConf = httpServletRequest.getHeader("oslc.configuration");
		if (oslcConf != null) {
			JSONArray linksFromJira = getLinksFromJira(requirementId);
			List<LinkModel> allLinks = new ArrayList<>();
			for (int i = 0; i < linksFromJira.length(); i++) {
				JSONObject linkData = linksFromJira.getJSONObject(i);
				if (!linkData.getString("link_type").contains("references")
						&& linkData.getString("url").contains(oslcConf)) {
					String fullUrl = linkData.getString("url");
					String baseURL = ERMApiService.getBaseURL(fullUrl);
					String oslcURL = ERMApiService.getOslcConfiguration(fullUrl);
					LinkModel tempModel = new LinkModel(baseURL, null, linkData.getString("link_type"), oslcURL, null);
					allLinks.add(tempModel);
				}
			}

			List<String> validatesLinksInRDF = getLinksFromRDF(body, "oslc_qm:validatesRequirement");
			List<String> implementslinksInRDF = getLinksFromRDF(body, "oslc_cm:implementsRequirement");
			List<String> trackslinksInRDF = getLinksFromRDF(body, "oslc_cm:tracksRequirement");
			List<String> affectslinksInRDF = getLinksFromRDF(body, "oslc_cm:affectsRequirement");

			String VALIDATED_BY = "http://open-services.net/ns/rm#validatedBy";

			String IMPLEMENTED_BY = "http://open-services.net/ns/rm#implementedBy";

			String TRACKED_BY = "http://open-services.net/ns/rm#trackedBy";

			String AFFECTED_BY = "http://open-services.net/ns/rm#affectedBy";

			List<LinkModel> removedLinks = allLinks.stream().filter(link -> {
				String source = link.getSource();
				String type = link.getType();

				if (VALIDATED_BY.equals(type)) {
					return !validatesLinksInRDF.contains(source);
				}

				if (IMPLEMENTED_BY.equals(type)) {
					return !implementslinksInRDF.contains(source);
				}

				if (TRACKED_BY.equals(type)) {
					return !trackslinksInRDF.contains(source);
				}

				if (AFFECTED_BY.equals(type)) {
					return !affectslinksInRDF.contains(source);
				}

				return true;
			}).collect(Collectors.toList());

			for (LinkModel link : removedLinks) {

				LinksService.removeLink(link.getSource(), issueUrl, link.getType(), oslcConf, null);
				JSONArray data = JiraService.getCustomAttributeDetails(requirementId,Jira_credentials);
				JSONArray updatedArray = new JSONArray();
				for (int i = 0; i < data.length(); i++) {
					String artifactUrl = link.getSource() + "?oslc_config.context=" + oslcConf;
					String jiraArtLink = data.getJSONObject(i).getString("url");
					String rmlinkType = data.getJSONObject(i).getString("link_type");

					if (!jiraArtLink.equals(artifactUrl)) {
						updatedArray.put(data.getJSONObject(i));
					} else if (jiraArtLink.equals(artifactUrl) && !rmlinkType.equals(link.getType())) {
						updatedArray.put(data.getJSONObject(i));
					}
				}
				JiraService.updateCustomfield(requirementId, updatedArray, null);

			}

		}
		responseBuilder.header("OSLC-Core-Version", "2.0");
		return responseBuilder.build();
	}

	private static void displayHeaders(HttpServletRequest request) {
		System.out.println(request.getContextPath());
		System.out.println("-------------------------");
		Enumeration<String> headers = request.getHeaderNames();
		while (headers.hasMoreElements()) {
			String headerName = headers.nextElement();
			System.out.println(headerName + " : " + request.getHeader(headerName));
		}
		System.out.println("-------------------------");
	}

	private static JSONArray getLinksFromJira(String itemId) {
		try {
			JSONObject itemDetails = JiraService.getDetails(itemId);
			JSONObject itemFields = itemDetails.getJSONObject("fields");
			JSONObject customField = itemFields.getJSONObject(fieldId);

			JSONArray links = new JSONArray(customField.getJSONArray("content").getJSONObject(0).getJSONArray("content")
					.getJSONObject(0).getString("text"));
			if (links != null && !links.isEmpty()) {
				return links;
			}

		} catch (Exception e) {

		}
		return new JSONArray();
	}

	private static List<String> getLinksFromRDF(String rdfString, String tagName) {
		List<String> links = new ArrayList<>();
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);

			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new InputSource(new StringReader(rdfString)));

			Element root = doc.getDocumentElement();

			NodeList linksByTagName = root.getElementsByTagName(tagName);

			for (int i = 0; i < linksByTagName.getLength(); i++) {
				Element link = (Element) linksByTagName.item(i);
				String linkAddress = link.getAttribute("rdf:resource");
				links.add(linkAddress);
			}

		} catch (Exception e) {

		}
		return links;
	}

}
