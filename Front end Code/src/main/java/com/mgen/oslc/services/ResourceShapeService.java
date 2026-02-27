package com.mgen.oslc.services;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.util.Set;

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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.UriInfo;

import org.eclipse.lyo.oslc4j.application.OslcResourceShapeResource;
import org.eclipse.lyo.oslc4j.core.exception.OslcCoreApplicationException;
import org.eclipse.lyo.oslc4j.core.model.OslcConstants;
import org.eclipse.lyo.oslc4j.core.model.OslcMediaType;
import org.eclipse.lyo.oslc4j.core.model.ResourceShape;

import com.mgen.oslc.servlets.MgenApplication;

@Path(OslcConstants.PATH_RESOURCE_SHAPES)
public class ResourceShapeService {
    @Context
    private HttpServletRequest httpServletRequest;
    @Context
    private HttpServletResponse httpServletResponse;
    @Context
    private UriInfo uriInfo;
    @Context
    private javax.ws.rs.core.Application jaxrsApplication;

//    private static final Logger log = LoggerFactory.getLogger(ResourceShapeService.class.getName());
    private OslcResourceShapeResource oslcResourceShapeResource = null;

    public ResourceShapeService() {
        super();
    }

    private OslcResourceShapeResource getOslcResourceShapeResource() {
        if (oslcResourceShapeResource != null) {
            return oslcResourceShapeResource;
        }
        MgenApplication oslcApplication = (MgenApplication) jaxrsApplication;
        Set<Object> resourceInstances = oslcApplication.getInstances();
        for (Object resourceInstance : resourceInstances) {
            if (resourceInstance instanceof OslcResourceShapeResource) {
                oslcResourceShapeResource = (OslcResourceShapeResource) resourceInstance;
                break;
            }
        }
        return oslcResourceShapeResource;
    }

    @GET
    @Path("{resourceShapePath}")
    @Produces({ OslcMediaType.APPLICATION_RDF_XML, OslcMediaType.APPLICATION_XML, OslcMediaType.TEXT_XML,
            OslcMediaType.APPLICATION_JSON, OslcMediaType.TEXT_TURTLE })
    public ResourceShape getResourceShape(@Context final HttpServletRequest httpServletRequest,
            @PathParam("resourceShapePath") final String resourceShapePath)
            throws OslcCoreApplicationException, URISyntaxException {
        return getOslcResourceShapeResource().getResourceShape(httpServletRequest, resourceShapePath);
    }

    @GET
    @Path("{resourceShapePath}")
    @Produces({ MediaType.TEXT_HTML })
    public Response getResourceShapeAsHtml(@PathParam("resourceShapePath") final String resourceShapePath)
            throws ServletException, IOException, URISyntaxException, OslcCoreApplicationException,
            IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException,
            SecurityException {
        final Class<?> resourceClass = MgenApplication.getResourceShapePathToResourceClassMap().get(resourceShapePath);
        ResourceShape aResourceShape = null;

        if (resourceClass != null) {
            aResourceShape = (ResourceShape) resourceClass.getMethod("createResourceShape").invoke(null);
            httpServletRequest.setAttribute("aResourceShape", aResourceShape);

            RequestDispatcher rd = httpServletRequest.getRequestDispatcher("/com.mgen.rm/resourceshape.jsp");
            rd.forward(httpServletRequest, httpServletResponse);
        }
        throw new WebApplicationException(Status.NOT_FOUND);
    }
}
