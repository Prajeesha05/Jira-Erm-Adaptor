package com.mgen.oslc.services;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HEAD;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.core.Response.Status;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.wink.json4j.JSONObject;
import org.eclipse.lyo.oslc4j.core.model.Dialog;
import org.eclipse.lyo.oslc4j.core.model.OslcMediaType;
import org.eclipse.lyo.oslc4j.core.model.Service;
import org.eclipse.lyo.oslc4j.core.model.ServiceProvider;
import org.springframework.web.bind.annotation.RequestBody;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.resources.Oslc_rmDomainConstants;
import com.mgen.oslc.servlets.ProjectMapping;

@Path("{application}/serviceProviders")
public class ServiceProviderService {
	@Context
	private HttpServletRequest httpServletRequest;
	@Context
	private HttpServletResponse httpServletResponse;

//	@GET
//	@Path("{serviceProviderId}")
//	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_JSON,
//			OslcMediaType.TEXT_TURTLE })
//	public void getServiceProvider(@PathParam("application") final String application,
//			@PathParam("serviceProviderId") final String serviceProviderId) {
//		try {
//			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(httpServletRequest,
//					serviceProviderId);
//			String baseUrl = AdapterManager.getContextUrl(httpServletRequest);
//			httpServletResponse.addHeader("Oslc-Core-Version", "2.0");
//			httpServletRequest.setAttribute("serviceProvider", serviceProvider);
//			httpServletRequest.setAttribute("baseUrl", baseUrl);
//			httpServletRequest.setAttribute("application", application);
//			switch (application) {
//			case "qm":
//				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.TEST_NAMESPACE);
//				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.TEST_LOCALNAME);
//				break;
//			case "rm":
//				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.REQUIREMENT_NAMESPACE);
//				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.REQUIREMENT_LOCALNAME);
//				break;
//			case "ccm":
//				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.ITEM_NAMESPACE);
//				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.ITEM_LOCALNAME);
//				break;
//			default:
//				throw new WebApplicationException(Status.NOT_FOUND);
//			}
//			final RequestDispatcher rd = httpServletRequest
//					.getRequestDispatcher("/com.mgen.rm/serviceProvider_rdf.jsp");
//			rd.forward(httpServletRequest, httpServletResponse);
//			httpServletResponse.flushBuffer();
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw new WebApplicationException(Status.NOT_FOUND);
//		}
//	}

//	@GET
//	@Path("{serviceProviderId}")
//	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_JSON,
//			OslcMediaType.TEXT_TURTLE })
//	public Object getServiceProvider2(@PathParam("application") final String application,
//			@PathParam("serviceProviderId") final String serviceProviderId) {
//		httpServletResponse.addHeader("Oslc-Core-Version", "2.0");
//		try {
//			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(httpServletRequest,
//					serviceProviderId);
//			String baseUrl = AdapterManager.getRequestUrl(httpServletRequest);
//			String domain = "";
//			String[] resourceType = {};
//			String path = "";
//			String prefix = "";
//			switch (application) {
//			case "qm":
//				domain = Oslc_rmDomainConstants.TEST_NAMESPACE;
//				resourceType = Oslc_rmDomainConstants.TEST_LOCALNAME;
//				path = Oslc_rmDomainConstants.TEST_PATH;
//				break;
//			case "rm":
//				domain = Oslc_rmDomainConstants.REQUIREMENT_NAMESPACE;
//				resourceType = Oslc_rmDomainConstants.REQUIREMENT_LOCALNAME;
//				path = Oslc_rmDomainConstants.REQUIREMENT_PATH;
//				break;
//			case "cm":
//				domain = Oslc_rmDomainConstants.ITEM_NAMESPACE;
//				resourceType = Oslc_rmDomainConstants.ITEM_LOCALNAME;
//				path = Oslc_rmDomainConstants.ITEM_PATH;
//				break;
//			default:
//				domain = Oslc_rmDomainConstants.ITEM_NAMESPACE;
//				resourceType = Oslc_rmDomainConstants.ITEM_LOCALNAME;
//				path = Oslc_rmDomainConstants.ITEM_PATH;
//				break;
//			}
//			Service srvc = new Service();
//			URI[] details = { new URI(baseUrl) };
//			for (String t : resourceType) {
//				Dialog dialog = new Dialog();
//				if (application.equals("cm")) {
//					dialog.addResourceType(new URI(domain + resourceType[0]));
//				} else {
//					dialog.addResourceType(new URI(domain + t));
//				}
//				dialog.setHintHeight("500px");
//				dialog.setHintWidth("800px");
//				dialog.setLabel("Selection Page");
//				dialog.setDialog(new URI(baseUrl + "/resources/" + path + "s/selector?type=" + t));
//				dialog.setTitle("Selection Page");
//				URI[] usages = { new URI(domain + t) };
//				dialog.setUsages(usages);
//				srvc.addSelectionDialog(dialog);
//			}
//			srvc.setDomain(new URI(domain));
//			serviceProvider.setDetails(details);
//			serviceProvider.setAbout(new URI(baseUrl));
//
//			serviceProvider.addService(srvc);
//
//			final QName jfsProc_globalConfigurationAware = new QName("http://jazz.net/xmlns/prod/jazz/process/1.0/",
//					"globalConfigurationAware", "jfs_proc");
//
//			final QName jfs_supportLinkDiscoveryViaOSLCQueries = new QName(
//					"http://jazz.net/xmlns/prod/jazz/process/1.0/", "supportLinkDiscoveryViaOSLCQueries", "jfs_proc");
//
//			final QName jfs_supportContributionsToLinkIndexProvider = new QName(
//					"http://jazz.net/xmlns/prod/jazz/process/1.0/", "supportContributionsToLinkIndexProvider",
//					"jfs_proc");
//
//			final QName jfs_supportLinkDiscoveryViaLinkIndexProvider = new QName(
//					"http://jazz.net/xmlns/prod/jazz/process/1.0/", "supportLinkDiscoveryViaLinkIndexProvider",
//					"jfs_proc");
//			
//			final QName accessContext = new QName(
//					"http://open-services.net/ns/core/acc#", "accessContext",
//					"acc");
//			
//			String contexturl=AdapterManager.getContextUrl(httpServletRequest);
//			String acclist =contexturl+"/services/process/acclist";
//
//			serviceProvider.getExtendedProperties().put(accessContext, new URI(acclist));
//			
//			serviceProvider.getExtendedProperties().put(jfsProc_globalConfigurationAware, "compatible");
//
//			serviceProvider.getExtendedProperties().put(jfs_supportLinkDiscoveryViaOSLCQueries, true);
//
//			serviceProvider.getExtendedProperties().put(jfs_supportContributionsToLinkIndexProvider, true);
//
//			serviceProvider.getExtendedProperties().put(jfs_supportLinkDiscoveryViaLinkIndexProvider, true);
//			
//			
//			return serviceProvider;
//		} catch (Exception e) {
//			e.printStackTrace();
//			throw new WebApplicationException(Status.NOT_FOUND);
//		}
//	}

	@GET
	@Path("{serviceProviderId}")
	@Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_JSON,
			OslcMediaType.TEXT_TURTLE })
	public Object getServiceProvider2(@PathParam("application") final String application,
			@PathParam("serviceProviderId") final String serviceProviderId) {
		httpServletResponse.addHeader("Oslc-Core-Version", "2.0");
		try {
			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(httpServletRequest,
					serviceProviderId);

			// Attributes
			String contexturl = AdapterManager.getContextUrl(httpServletRequest);
			String acclist = contexturl + "/services/process/acclist#" + serviceProviderId;
			String serviceProviderUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId;
			String processUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId + "/process";
			String projectName = serviceProvider.getTitle();

			// Read the file
			String fileName = "serviceProvider.xml";
			StringBuilder content = new StringBuilder();

			try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
				String line;
				while ((line = reader.readLine()) != null) {
					content.append(line).append(System.lineSeparator());
				}
			}

			String fileContent = content.toString();
			fileContent = fileContent.replace("{serviceProviderUrl}", serviceProviderUrl);
			fileContent = fileContent.replace("{processUrl}", processUrl);
			fileContent = fileContent.replace("{ProjectName}", projectName);
			fileContent = fileContent.replace("{accList}", acclist);
			fileContent = fileContent.replace("{projectId}", serviceProviderId);
			fileContent = fileContent.replace("{baseUrl}", contexturl);

			return fileContent;
		} catch (Exception e) {
			e.printStackTrace();
			throw new WebApplicationException(Status.NOT_FOUND);
		}
	}
	
	//Get request for the types
	
	@GET
    @Path("{serviceProviderId}/task")
    @Produces("application/rdf+xml")
    public void processWITaskType(
            @PathParam("serviceProviderId") String serviceProviderId,
            @Context HttpServletRequest httpServletRequest,
            @Context HttpServletResponse response) throws IOException {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/rdf+xml");

        String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

        String rdf =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<rdf:RDF\n" +
            "    xmlns:dcterms=\"http://purl.org/dc/terms/\"\n" +
            "    xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n" +
            "    xmlns:rtc_cm=\"http://jazz.net/xmlns/prod/jazz/rtc/cm/1.0/\" >\n" +
            "\n" +
            "  <rdf:Description rdf:about=\"" + baseUrl +
            "/services/jira/serviceProviders/" + serviceProviderId + "/task\">\n" +
            "    <rdf:type rdf:resource=\"http://jazz.net/xmlns/prod/jazz/rtc/cm/1.0/Type\"/>\n" +
            "    <rtc_cm:projectArea rdf:resource=\"" + baseUrl +
            "/services/jira/serviceProviders/" + serviceProviderId + "\"/>\n" +
            "    <rtc_cm:category rdf:datatype=\"http://www.w3.org/2001/XMLSchema#string\">" +
            "com.ibm.team.workitem.workItemType.task</rtc_cm:category>\n" +
            "    <rtc_cm:iconUrl rdf:resource=\"https://devalm:9443/ccm/service/" +
            "com.ibm.team.workitem.common.internal.model.IImageContentService/" +
            "processattachment/_miUkEQVgEfCBlvVu3SQ7FQ/workitemtype/task.gif\"/>\n" +
            "    <dcterms:title rdf:datatype=\"http://www.w3.org/2001/XMLSchema#string\">Task</dcterms:title>\n" +
            "    <dcterms:identifier rdf:datatype=\"http://www.w3.org/2001/XMLSchema#string\">task</dcterms:identifier>\n" +
            "  </rdf:Description>\n" +
            "\n" +
            "</rdf:RDF>";

        response.getWriter().write(rdf);
        response.getWriter().flush();
    }
	
	
	@GET
	@Path("{serviceProviderId}")
	public ServiceProvider getServiceProvider1(@PathParam("serviceProviderId") final String serviceProviderId) {
		httpServletResponse.addHeader("Oslc-Core-Version", "2.0");
		ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(httpServletRequest,
				serviceProviderId);
		return serviceProvider;
	}

	@GET
	@Path("{serviceProviderId}")
	@Produces(MediaType.TEXT_HTML)
	public void getHtmlServiceProvider(@PathParam("serviceProviderId") final String serviceProviderId) {
		ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(httpServletRequest,
				serviceProviderId);
		Service[] services = serviceProvider.getServices();
		httpServletRequest.setAttribute("serviceProvider", serviceProvider);
		httpServletRequest.setAttribute("services", services);
		RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/serviceprovider.jsp");
		try {
			rd.forward(httpServletRequest, httpServletResponse);
		} catch (Exception e) {
			e.printStackTrace();
			throw new WebApplicationException(e);
		}
	}

	// Process Log

//	@GET
//	@Path("{serviceProviderId}/process")
//	@Produces(OslcMediaType.APPLICATION_RDF_XML)
//	public void getprocessTRSinfo(
//	        @PathParam("serviceProviderId") String serviceProviderId,
//	        @Context HttpServletRequest request,
//	        @Context HttpServletResponse response) {
//
//	    try {
//	        ServiceProvider serviceProvider =
//	                ServiceProviderCatalogSingleton.getServiceProvider(
//	                        request, serviceProviderId);
//
//	        Service[] services = serviceProvider.getServices();
//
//	        request.setAttribute("serviceProvider", serviceProvider);
//	        request.setAttribute("services", services);
//	        request.setAttribute("baseUrl",
//	                AdapterManager.getContextUrl(request));
//
//	        RequestDispatcher rd =
//	                request.getRequestDispatcher(
//	                        "/com.mgen.rm/processInfo.jsp");
//
//	        rd.forward(request, response);
//
//	    } catch (Exception e) {
//	        throw new WebApplicationException(e);
//	    }
//	}

	@GET
	@Path("{serviceProviderId}/process")
	@Produces(OslcMediaType.APPLICATION_RDF_XML)
	public Object getprocessTRSinfo(@PathParam("serviceProviderId") String serviceProviderId,
			@Context HttpServletRequest request, @Context HttpServletResponse response) {

		try {
			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(request,
					serviceProviderId);

			// Attributes
			String contexturl = AdapterManager.getContextUrl(httpServletRequest);
			String acclist = contexturl + "/services/process/acclist#" + serviceProviderId;
			String serviceProviderUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId;
			String processUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId + "/process";
			String projectName = serviceProvider.getTitle();
			String projectId = serviceProviderId;

			// Read the file
			String fileName = "processInfo.xml";
			StringBuilder content = new StringBuilder();

			try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
				String line;
				while ((line = reader.readLine()) != null) {
					content.append(line).append(System.lineSeparator());
				}
			}

			String fileContent = content.toString();
			fileContent = fileContent.replace("{projectName}", projectName);
			fileContent = fileContent.replace("{projectId}", serviceProviderId);
			fileContent = fileContent.replace("{baseUrl}", contexturl);

			return fileContent;
		} catch (Exception e) {
			throw new WebApplicationException(e);
		}
	}
	
	@GET
	@Path("{serviceProviderId}/issue")
	@Produces(OslcMediaType.APPLICATION_RDF_XML)
	public Object getresourceShapeInfo(@PathParam("serviceProviderId") String serviceProviderId,
			@Context HttpServletRequest request, @Context HttpServletResponse response) {

		try {
			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(request,
					serviceProviderId);

			// Attributes
			String contexturl = AdapterManager.getContextUrl(httpServletRequest);
			String resourceShapeIssueUrl=contexturl+"/services/jira/serviceProviders/"+serviceProviderId+"/issue";

			String acclist = contexturl + "/services/process/acclist#" + serviceProviderId;
			String serviceProviderUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId;
			String processUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId + "/process";
			String projectName = serviceProvider.getTitle();
			String projectId = serviceProviderId;

			// Read the file
			String fileName = "resourceShape.xml";
			StringBuilder content = new StringBuilder();

			try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
				String line;
				while ((line = reader.readLine()) != null) {
					content.append(line).append(System.lineSeparator());
				}
			}

			String fileContent = content.toString();
			fileContent = fileContent.replace("resourceShapeIssueUrl", resourceShapeIssueUrl);
			fileContent = fileContent.replace("ServiceProviderUrl", serviceProviderUrl);
			fileContent = fileContent.replace("acclistUrl", acclist);
			fileContent=fileContent.replace("processAreaUrl", processUrl);

			return fileContent;
		} catch (Exception e) {
			throw new WebApplicationException(e);
		}
	}
	
	@GET
	@Path("{serviceProviderId}/testcase")
	@Produces(OslcMediaType.APPLICATION_RDF_XML)
	public Object getresourceShapeTestCaseInfo(@PathParam("serviceProviderId") String serviceProviderId,
			@Context HttpServletRequest request, @Context HttpServletResponse response) {

		try {
			ServiceProvider serviceProvider = ServiceProviderCatalogSingleton.getServiceProvider(request,
					serviceProviderId);

			// Attributes
			String contexturl = AdapterManager.getContextUrl(httpServletRequest);
			String resourceShapeIssueUrl=contexturl+"/services/jira/serviceProviders/"+serviceProviderId+"/testcase";

			String acclist = contexturl + "/services/process/acclist#" + serviceProviderId;
			String serviceProviderUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId;
			String processUrl = contexturl + "/services/jira/serviceProviders/" + serviceProviderId + "/process";
			String projectName = serviceProvider.getTitle();
			String projectId = serviceProviderId;

			// Read the file
			String fileName = "testcaseresourceShape.xml";
			StringBuilder content = new StringBuilder();

			try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
				String line;
				while ((line = reader.readLine()) != null) {
					content.append(line).append(System.lineSeparator());
				}
			}

			String fileContent = content.toString();
			fileContent = fileContent.replace("resourceShapeIssueUrl", resourceShapeIssueUrl);
			fileContent = fileContent.replace("ServiceProviderUrl", serviceProviderUrl);
			fileContent = fileContent.replace("acclistUrl", acclist);
			fileContent=fileContent.replace("processAreaUrl", processUrl);

			return fileContent;
		} catch (Exception e) {
			throw new WebApplicationException(e);
		}
	}

	@GET
	@Path("{serviceProviderId}/links")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response getLinks() {
		return Response.ok("Hey, This is links get.").build();
	}

	@GET
	@Path("{serviceProviderId}/links")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response getLinkswithSource(@QueryParam("sourceOrTarget") String sourceOrTarget,
			@QueryParam("source") String source, @QueryParam("target") String target) {
		return Response.ok("Hey, This is links get with Source.").build();
	}

	@POST
	@Path("{serviceProviderId}/links")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response createProjectLink(@PathParam("application") String application,
			@PathParam("serviceProviderId") String cbProjectId, @RequestBody String body) {
		try {
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setNamespaceAware(true);
			DocumentBuilder builder = factory.newDocumentBuilder();
			Document doc = builder.parse(new ByteArrayInputStream(body.getBytes()));

			NodeList nodeList = doc.getElementsByTagNameNS("http://open-services.net/xmlns/discovery/1.0/", "details");
			NodeList projectTitle = doc.getElementsByTagNameNS("http://purl.org/dc/terms/", "title");
			NodeList linkType = doc.getElementsByTagNameNS("http://jazz.net/xmlns/prod/jazz/process/1.0/", "link-type");
			if (nodeList.getLength() > 0) {
				Element documentElement = (Element) nodeList.item(0);
				String ibmProjectUrl = documentElement.getAttributeNS("http://www.w3.org/1999/02/22-rdf-syntax-ns#",
						"resource");
				URL projectUrl = new URI(ibmProjectUrl).toURL();
				String[] pathSegments = projectUrl.getPath().split("/");
				String applicationType = pathSegments.length > 1 ? pathSegments[1] : "";
				JSONObject ibmProject = new JSONObject();
				ibmProject.put("name", projectTitle.item(0).getTextContent());
				ibmProject.put("serviceProviderId", ibmProjectUrl);
				ibmProject.put("type", applicationType);
				ibmProject.put("link-type", linkType.item(0).getTextContent());
				ProjectMapping.addProjectMapping(ibmProject, cbProjectId);
			} else {
				System.out.println("No <oslc:document> element found!");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Response.ok().build();
	}

	@HEAD
	@Path("{serviceProviderId}/links")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response getLinkswithHead() {
		return Response.ok("Hey, This is links get.").build();
	}

	@DELETE
	@Path("{serviceProviderId}/links")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response deleteProjectLink(@PathParam("application") String application,
			@PathParam("serviceProviderId") String cbProjectId, @QueryParam("resource") String ibmProjectUrl,
			@QueryParam("type") String type) {
		try {
			ProjectMapping.deleteProjectMapping(ibmProjectUrl, cbProjectId, application, type);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Response.ok().build();
	}

	@GET
	@Path("/links/{any: .*}")
	@Produces({ OslcMediaType.TEXT_TURTLE, OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML,
			OslcMediaType.APPLICATION_JSON })
	public Response deleteProjectLink(@PathParam("any") String path) {
		return Response.ok().build();
	}

}
