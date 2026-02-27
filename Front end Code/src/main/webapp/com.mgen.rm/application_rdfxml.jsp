<?xml version="1.0" encoding="UTF-8"?>
<%@ page contentType="application/rdf+xml" language="java" pageEncoding="UTF-8" %>
<%
String baseUri = (String) request.getAttribute("baseUri");
String requestURI = (String) request.getAttribute("requestURI");
String applicationTitle = (String) request.getAttribute("applicationTitle");
String description = (String) request.getAttribute("description");
String version = (String) request.getAttribute("version");
String iconURI = (String) request.getAttribute("iconURI");
%>
<rdf:RDF 
xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" 
xmlns:jfs="http://jazz.net/xmlns/prod/jazz/jfs/1.0/" 
xmlns:dcterms="http://purl.org/dc/terms/" 
xmlns:oslc="http://open-services.net/ns/core#">

	<oslc:Publisher rdf:about="<%= requestURI %>">
	<dcterms:title><%= applicationTitle %></dcterms:title>
	<jfs:shortTitle><%= applicationTitle %></jfs:shortTitle>
	<jfs:nonLocalizedTitle><%= applicationTitle %></jfs:nonLocalizedTitle>
	<dcterms:description><%= description %></dcterms:description>
	<dcterms:identifier>http://jazz.net/application/qm</dcterms:identifier>
	<jfs:version><%= version %></jfs:version>
	<oslc:icon rdf:resource="<%= baseUri+iconURI %>"/>
	<jfs:instanceName>/mbseconnector</jfs:instanceName>
	</oslc:Publisher>


</rdf:RDF>