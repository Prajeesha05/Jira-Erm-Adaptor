package com.mgen.oslc.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Properties;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.eclipse.lyo.oslc4j.core.annotation.OslcDialog;
import org.eclipse.lyo.oslc4j.core.annotation.OslcQueryCapability;
import org.eclipse.lyo.oslc4j.core.annotation.OslcService;
import org.eclipse.lyo.oslc4j.core.model.OslcConstants;
import org.eclipse.lyo.oslc4j.core.model.OslcMediaType;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.manager.ServiceProviderInfo;
import com.mgen.oslc.resources.OSLCConstants;
import com.mgen.oslc.resources.Oslc_rmDomainConstants;

@OslcService(OslcConstants.OSLC_CORE_DOMAIN)
@Path("{application}/catalog")
public class ServiceProviderCatalogService {
	

    @Context
    private HttpServletRequest httpServletRequest;
    @Context
    private HttpServletResponse httpServletResponse;
    @Context
    private UriInfo uriInfo;

//    private static final String baseUrl;

	static {
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			props.getProperty("jiraHost");
		} catch (IOException e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

    @OslcDialog(
    		title = "Service Provider Catalog Selection Dialog",
    		label = "Service Provider Catalog Selection Dialog",
    		uri = "/catalog",
    		hintWidth = "2000px",
    		hintHeight = "1200px",
    		resourceTypes = { OslcConstants.TYPE_SERVICE_PROVIDER_CATALOG },
    		usages = { OslcConstants.OSLC_USAGE_DEFAULT })
    @OslcQueryCapability(
    		title = "Service Provider Catalog Query Capability",
    		label = "Service Provider Catalog Query",
    		resourceShape = OslcConstants.PATH_RESOURCE_SHAPES + "/" + OslcConstants.PATH_SERVICE_PROVIDER_CATALOG,
    		resourceTypes = { OslcConstants.TYPE_SERVICE_PROVIDER_CATALOG },
    		usages = { OslcConstants.OSLC_USAGE_DEFAULT })
    @GET
    public Response getServiceProviderCatalogs() throws IOException, URISyntaxException {
        String forwardUri = uriInfo.getAbsolutePath() + "/singleton";
        httpServletResponse.sendRedirect(forwardUri);
        return Response.seeOther(new URI(forwardUri)).build();
    }

    @GET
    @Path("{serviceProviderCatalogId}")
    @Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.APPLICATION_JSON,
            OslcMediaType.TEXT_TURTLE })
    public void getServiceProviderCatalog(@PathParam("application") String application) throws ServletException, IOException {
        List<ServiceProviderInfo> jiraProjects = JiraService.getProjects();
    	System.out.println("Serviceprovider Triggered");
       
        String baseUrl = AdapterManager.getContextUrl(httpServletRequest);

        if (jiraProjects != null) {
            httpServletResponse.addHeader(OSLCConstants.HDR_OSLC_VERSION, "2.0");
            httpServletRequest.setAttribute("jiraProjects", jiraProjects);
            httpServletRequest.setAttribute("baseUri", baseUrl);
            httpServletRequest.setAttribute("application", application);
            switch (application) {
			case "qm":
				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.TEST_NAMESPACE);
				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.TEST_LOCALNAME);
				break;
			case "rm":
				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.REQUIREMENT_NAMESPACE);
				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.REQUIREMENT_LOCALNAME);
				break;
			case "cm":
				httpServletRequest.setAttribute("domain", Oslc_rmDomainConstants.ITEM_NAMESPACE);
				httpServletRequest.setAttribute("resourceType", Oslc_rmDomainConstants.ITEM_LOCALNAME);
				break;
			default:
				throw new WebApplicationException(Status.NOT_FOUND);
			}
            final RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/catalog_rdf.jsp");
            rd.forward(httpServletRequest, httpServletResponse);
            httpServletResponse.flushBuffer();
        }
        throw new WebApplicationException(Status.NOT_FOUND);
    }

}
