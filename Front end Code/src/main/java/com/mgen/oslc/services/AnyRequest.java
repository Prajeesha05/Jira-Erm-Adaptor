package com.mgen.oslc.services;

import javax.ws.rs.GET;
import javax.ws.rs.HEAD;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Path("{any: .*}")
public class AnyRequest {

	private static final Logger log = LoggerFactory.getLogger(AnyRequest.class);

	@GET
	public Response handleUnknownRequests(@PathParam("any") String path) {
		log.info("This is get call");
		return Response.status(Response.Status.OK).entity("Get Endpoint '" + path + "' not found.").build();
	}

	@HEAD
	public Response handleUnknownHeadRequests(@PathParam("any") String path) {
		log.info("This is HEAD call");
		return Response.status(Response.Status.OK).entity("Get Endpoint '" + path + "' not found.").build();
	}

	@POST
	public Response handleUnknownPostRequests(@PathParam("any") String path) {
		log.info("This is POST call");
		return Response.status(Response.Status.OK).entity("Post Endpoint '" + path + "' not found.").build();
	}

	@PUT
	public Response handleUnknownPutRequests(@PathParam("any") String path) {
		log.info("This is PUT call");
		return Response.status(Response.Status.OK).entity("Put Endpoint '" + path + "' not found.").build();
	}

}
