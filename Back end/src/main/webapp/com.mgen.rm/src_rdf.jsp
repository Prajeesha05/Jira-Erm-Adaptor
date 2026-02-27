<?xml version="1.0" encoding="UTF-8"?>
<%@ page contentType="application/rdf+xml" language="java" pageEncoding="UTF-8" %>
<%
String baseUri = (String) request.getAttribute("baseUri");
String rootservicesURL = (String) request.getAttribute("rootservicesURL");
String catalogURL = (String) request.getAttribute("catalogURL");
String applicationAbout = (String) request.getAttribute("applicationAbout");
%>

<rdf:RDF
     xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
     xmlns:dc="http://purl.org/dc/terms/"
     xmlns:jfs="http://jazz.net/xmlns/foundation/1.0/" 
     xmlns:jd="http://jazz.net/xmlns/prod/jazz/discovery/1.0/"
     xmlns:oslc="http://open-services.net/ns/core#"
     xmlns:oslc_qm="http://open-services.net/xmlns/qm/1.0/"
     >

  <!-- Specification is available at https://jazz.net/wiki/bin/view/Main/SCRAndDSRSpec -->
  
  <!-- Application properties -->
  <jd:Application>
    <jd:contextRoot><%= baseUri %></jd:contextRoot>
    <jd:rootServices rdf:resource="<%= rootservicesURL %>"/>
    <oslc:publisher rdf:resource="<%= applicationAbout %>"/>
    <jd:domain rdf:parseType="Resource">
    	<dc:identifier>http://open-services.net/ns/qm#</dc:identifier>
    </jd:domain>
  </jd:Application> 

  
  <!-- Catalog of Requirements Management Service Providers on this server -->
  <oslc_qm:QmServiceProviders>
	<jd:service rdf:resource="<%= catalogURL %>" />
  </oslc_qm:QmServiceProviders>

    
</rdf:RDF>