package com.mgen.oslc.services;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mgen.oslc.utils.URLUtil;

public class ApplicationAboutService extends HttpServlet {

	/**
	 *
	 */
	private static final long serialVersionUID = 3811632582735100962L;

	final static String APPLICATION = "Mgen";
	final static String DESCRIPTION = "This application provides the capabilities for continuous and consistent testing process of Total vehicle, Components and validation of Digital Modelpass";
	final static String VERSION = "20.04.30.1500";

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String requestURL = request.getRequestURL().toString();
        String baseUri = URLUtil.getSecureBaseURI(requestURL,"/application-about");

        request.setAttribute("baseUri", baseUri);
        request.setAttribute("requestURI", requestURL);
		request.setAttribute("applicationTitle", APPLICATION);
		request.setAttribute("description", DESCRIPTION);
		request.setAttribute("version", VERSION);
		request.setAttribute("iconURI", "/images/oslc.png");

		final RequestDispatcher rd = request.getRequestDispatcher("/com.mgen.rm/application_rdfxml.jsp");
		rd.forward(request, response);
		response.flushBuffer();
	}

}
