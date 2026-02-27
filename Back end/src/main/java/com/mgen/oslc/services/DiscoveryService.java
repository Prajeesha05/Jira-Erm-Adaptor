package com.mgen.oslc.services;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mgen.oslc.utils.URLUtil;

public class DiscoveryService extends HttpServlet {

	private static final long serialVersionUID = 1174356443430558295L;
//	private static final Logger log = LoggerFactory.getLogger(DiscoveryService.class);

    @Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {

    	String requestURL = request.getRequestURL().toString();
        String baseUri = URLUtil.getBaseURI(requestURL,"src");

        request.setAttribute("baseUri", baseUri);
		request.setAttribute("rootservicesURL", baseUri+"rootservices");
		request.setAttribute("applicationAbout", baseUri+"application-about");
		request.setAttribute("catalogURL", baseUri+"services/catalog/singleton");

        final RequestDispatcher rd = request.getRequestDispatcher("/com.mgen.rm/src_rdf.jsp");
        rd.forward(request, response);
        response.flushBuffer();
    }
}