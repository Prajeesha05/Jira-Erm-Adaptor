<%@ page contentType="application/rdf+xml; charset=UTF-8" %>
<%@ page trimDirectiveWhitespaces="true" %>
<%@ page contentType="application/rdf+xml; charset=UTF-8" %>
<%@ page trimDirectiveWhitespaces="true" %>

<%@ page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider" %>

<?xml version="1.0" encoding="UTF-8"?>
<rdf:RDF
    xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:oslc="http://open-services.net/ns/core#"
    xmlns:jp="http://jazz.net/xmlns/prod/jazz/process/1.0/"
    xmlns:acc="http://open-services.net/ns/core/acc#"
    xmlns:process="http://jazz.net/ns/process#">

<%
    String baseUrl = (String) request.getAttribute("baseUrl");
    ServiceProvider sp=(ServiceProvider) request.getAttribute("serviceProvider");

    String id = sp.getIdentifier();
%>

    <rdf:Description rdf:about="<%= baseUrl %>/services/jira/serviceProviders<%= id %>">
        <oslc:service rdf:nodeID="A0"/>
      
        <dcterms:description rdf:parseType="Literal"></dcterms:description>
        <oslc:details rdf:resource="<%= baseUrl %>/services/jira/serviceProviders<%= id %>/process"/>
        <dcterms:title rdf:parseType="Literal"><%= sp.getTitle() %></dcterms:title>
        <dcterms:identifier><%= id %></dcterms:identifier>
        <rdf:type rdf:resource="http://open-services.net/ns/core#ServiceProvider"/>
    </rdf:Description>

    <rdf:Description rdf:nodeID="A0">
        <oslc:domain rdf:resource="http://open-services.net/ns/cm#"/>
        <rdf:type rdf:resource="http://open-services.net/ns/core#Service"/>
    </rdf:Description>

    <rdf:Description  rdf:about="<%= baseUrl %>/services/jira/serviceProviders<%= id %>/process">
        <dcterms:description rdf:parseType="Literal"></dcterms:description>
        <dcterms:title rdf:parseType="Literal"><%= sp.getTitle() %></dcterms:title>
        <oslc:archived rdf:datatype="http://www.w3.org/2001/XMLSchema#boolean">false</oslc:archived>
        <oslc:serviceProvider rdf:resource="<%= baseUrl %>/services/jira/serviceProviders<%= id %>"/>
        <acc:accessContext rdf:resource="<%= baseUrl %>/services/process/acclist#<%= id %>"/>
        <rdf:type rdf:resource="http://jazz.net/ns/process#ProjectArea"/>
    </rdf:Description>

</rdf:RDF>
