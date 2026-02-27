package com.mgen.oslc.services;

import java.util.List;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.json.JSONArray;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mgen.oslc.servlets.Mapping;
import com.mgen.oslc.utils.LicenseModel;

@Path("/api")
public class Licensing {
	
	@Path("/license-count")
	@GET
	public Response licenseCount() throws Exception {
		LicenseModel license = Mapping.getLicenseModel();
		return Response.ok(license.getNumber() + "").build();
	}

	@Path("/get-licensed-users")
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Response getLicensedUsers() throws Exception {
		List<String> licensedUsers = Mapping.getLicensedUsers();
		return Response.ok((new JSONArray(licensedUsers)).toString()).build();
	}

	@Path("/save-licensing")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	public Response saveLicenses(String body) throws Exception {
		List<String> ibmUsers = new ObjectMapper().readValue(body, new TypeReference<List<String>>() {
		});
		Mapping.saveLicense(ibmUsers);
		return Response.ok().build();
	}
}
