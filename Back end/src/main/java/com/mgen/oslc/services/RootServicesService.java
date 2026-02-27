
package com.mgen.oslc.services;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.utils.URLHelper;

public class RootServicesService extends HttpServlet {

	private static final long serialVersionUID = 1174356443430558295L;
//	private static final Logger log = LoggerFactory.getLogger(RootServicesService.class);

    @Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {

    	request.setAttribute("TYPE", AdapterManager.IAPP_TYPE);
    	request.setAttribute("REALM", AdapterManager.REALM);
    	request.setAttribute("NAME", AdapterManager.IAPP_NAME);
        String baseURI= URLHelper.getBaseURL(request);
		request.setAttribute("baseUri", baseURI);
        request.setAttribute("oauthDomain", baseURI+"/");

        request.setAttribute("catalogUri", baseURI+"/services/catalog/singleton");

        final RequestDispatcher rd = request.getRequestDispatcher("/com.mgen.rm/rootservices_rdfxml.jsp");
        rd.forward(request, response);
        response.flushBuffer();
    }
}






//package com.mgen.oslc.services;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//
//import javax.servlet.ServletException;
//import javax.servlet.http.HttpServlet;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
//import com.mgen.oslc.manager.AdapterManager;
//import com.mgen.oslc.utils.URLHelper;
//
//public class RootServicesService extends HttpServlet {
//
//    private static final long serialVersionUID = 1174356443430558295L;
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//    	
//    	
//    	System.out.println("Rootservice Class triggered");
//        String REALM = AdapterManager.REALM;
//        String NAME = AdapterManager.IAPP_NAME;
//
//        String baseUri = URLHelper.getBaseURL(request);
//
//        response.setCharacterEncoding("UTF-8");
//        response.setContentType("application/rdf+xml");
//
//        PrintWriter out = response.getWriter();
//
//        out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
//        out.println("<rdf:RDF");
//        out.println(" xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"");
//        out.println(" xmlns:dcterms=\"http://purl.org/dc/terms/\"");
//        out.println(" xmlns:trs=\"http://open-services.net/ns/core/trs#\"");
//        out.println(" xmlns:oslc=\"http://open-services.net/ns/core#\"");
//        out.println(" xmlns:jfs=\"http://jazz.net/xmlns/prod/jazz/jfs/1.0/\"");
//        out.println(" xmlns:oslc_rm=\"http://open-services.net/xmlns/rm/1.0/\"");
//        out.println(" xmlns:oslc_cm=\"http://open-services.net/xmlns/cm/1.0/\"");
//        out.println(" xmlns:oslc_qm=\"http://open-services.net/xmlns/qm/1.0/\">");
//
//        out.println("<rdf:Description rdf:about=\"" + baseUri + "/rootservices\">");
//
//        // ---- Existing Root Services data (UNCHANGED) ----
//        out.println("  <dcterms:title>" + NAME + "</dcterms:title>");
//        
//        
//        // ---- Existing Service Providers (UNCHANGED) ----
//        out.println("  <oslc_rm:rmServiceProviders rdf:resource=\""
//                + baseUri + "/services/rm/catalog/singleton\"/>");
//
//        out.println("  <oslc_cm:cmServiceProviders rdf:resource=\""
//                + baseUri + "/services/cm/catalog/singleton\"/>");
//
//        out.println("  <oslc_qm:qmServiceProviders rdf:resource=\""
//                + baseUri + "/services/qm/catalog/singleton\"/>");
//       
//
//      
//
//      
//        // ---- OAuth (UNCHANGED) ----
//        out.println("  <jfs:oauthRealmName>" + REALM + "</jfs:oauthRealmName>");
//        out.println("  <jfs:oauthDomain>" + baseUri + "</jfs:oauthDomain>");
//
//        out.println("  <jfs:oauthRequestTokenUrl rdf:resource=\""
//                + baseUri + "/services/oauth/oauth-request-token\"/>");
//
//        out.println("  <jfs:oauthUserAuthorizationUrl rdf:resource=\""
//                + baseUri + "/services/oauth/oauth-authorize\"/>");
//
//        out.println("  <jfs:oauthAccessTokenUrl rdf:resource=\""
//                + baseUri + "/services/oauth/oauth-access-token\"/>");
//
//        out.println("</rdf:Description>");
//        out.println("</rdf:RDF>");
//
//        out.flush();
//    
//    
//    }
//}