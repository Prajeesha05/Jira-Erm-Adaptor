<?xml version="1.0" encoding="UTF-8"?>
<%@ page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%
ServiceProvider serviceProvider = (ServiceProvider) request.getAttribute("serviceProvider");
String applicationType = (String) request.getAttribute("application");
String baseUrl = (String) request.getAttribute("baseUrl");
String domain = (String) request.getAttribute("domain");
String resourceType = (String) request.getAttribute("resourceType");
%>
<rdf:RDF xmlns:dcterms="http://purl.org/dc/terms/"
	xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
	xmlns:oslc="http://open-services.net/ns/core#"
	xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#"
	xmlns:j.0="http://jazz.net/xmlns/prod/jazz/process/1.0/">
	<oslc:ServiceProvider rdf:about="<%=baseUrl %>/services/<%=applicationType %>/serviceProviders/<%=serviceProvider.getIdentifier()%>">
		<j.0:supportLinkDiscoveryViaLinkIndexProvider rdf:datatype="http://www.w3.org/2001/XMLSchema#boolean">true</j.0:supportLinkDiscoveryViaLinkIndexProvider>
		<j.0:supportContributionsToLinkIndexProvider rdf:datatype="http://www.w3.org/2001/XMLSchema#boolean">true</j.0:supportContributionsToLinkIndexProvider>
		<dcterms:identifier><%=serviceProvider.getIdentifier()%></dcterms:identifier>
		<oslc:details
			rdf:resource="<%=baseUrl %>/services/<%=applicationType %>/serviceProviders/<%=serviceProvider.getIdentifier()%>" />
		<j.0:supportLinkDiscoveryViaOSLCQueries
			rdf:datatype="http://www.w3.org/2001/XMLSchema#boolean">true</j.0:supportLinkDiscoveryViaOSLCQueries>
		<dcterms:title rdf:parseType="Literal"><%=serviceProvider.getTitle()%></dcterms:title>
		<oslc:service>
			<oslc:Service>
				<oslc:selectionDialog>
					<oslc:Dialog>
						<oslc:hintWidth>800px</oslc:hintWidth>
						<oslc:dialog
							rdf:resource="<%=baseUrl %>/services/<%=applicationType %>/serviceProviders/<%=serviceProvider.getIdentifier()%>/resources/<%=resourceType.toLowerCase()%>s/selector" />
						<oslc:hintHeight>500px</oslc:hintHeight>
						<oslc:resourceType rdf:resource="<%=domain %><%=resourceType %>" />
						<oslc:label><%=resourceType %>s Selection Dialog</oslc:label>
						<dcterms:title rdf:parseType="Literal"><%=resourceType %>s Selection Dialog</dcterms:title>
					</oslc:Dialog>
				</oslc:selectionDialog>
				<oslc:domain rdf:resource="<%=domain %>" />
			</oslc:Service>
		</oslc:service>
		<dcterms:description rdf:parseType="Literal"><%=serviceProvider.getDescription()%></dcterms:description>
		<!-- <j.0:globalConfigurationAware>compatible</j.0:globalConfigurationAware> -->
	</oslc:ServiceProvider>
</rdf:RDF>