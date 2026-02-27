<rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
	xmlns:jfs="http://jazz.net/xmlns/foundation/1.0/"
	xmlns:rrm="http://www.ibm.com/xmlns/rrm/1.0/"
	xmlns:rrmNav="http://com.ibm.rdm/navigation#"
	xmlns:pref="http://jazz.net/xmlns/alm/rm/Preference/"
	xmlns:rmTypes="http://www.ibm.com/xmlns/rdm/types/"
	xmlns:rmWorkflow="http://www.ibm.com/xmlns/rdm/workflow/"
	xmlns:dcterms="http://purl.org/dc/terms/"
	xmlns:dc="http://purl.org/dc/elements/1.1/"
	xmlns:h="http://www.w3.org/TR/REC-html40"
	xmlns:rmReqIF="http://www.ibm.com/xmlns/rdm/reqif/"
	xmlns:xs="http://schema.w3.org/xs/"
	xmlns:oslc="http://open-services.net/ns/core#"
	xmlns:jazzDisc="http://jazz.net/ns/discovery#"
	xmlns:rrmMulti="http://com.ibm.rdm/multi-request#"
	xmlns:rm="http://www.ibm.com/xmlns/rdm/rdf/"
	xmlns:jp="http://jazz.net/xmlns/prod/jazz/process/1.0/">
	<%@ page contentType="application/rdf+xml" language="java"
		pageEncoding="UTF-8"%>
	<%@page import="java.util.List"%>
	<%@page import="com.mgen.oslc.manager.ServiceProviderInfo"%>
	<%
	List<ServiceProviderInfo> cbProjects = (List<ServiceProviderInfo>) request.getAttribute("jiraProjects");
	String baseUri = (String) request.getAttribute("baseUri");
	String applicationType = (String) request.getAttribute("application");
	String domain = (String) request.getAttribute("domain");
	%>
	<oslc:ServiceProviderCatalog rdf:about="<%=baseUri%>/services/<%=applicationType%>/catalog/singleton">
		<%
		if (cbProjects != null) {
			for (int i = 0; i < cbProjects.size(); i++) {
				ServiceProviderInfo project = cbProjects.get(i);
		%>
		<oslc:serviceProvider>
			<oslc:ServiceProvider
				rdf:about="<%=baseUri%>/services/<%=applicationType%>/serviceProviders/<%=project.getServiceProviderId()%>">
				<oslc:details
					rdf:resource="<%=baseUri%>/services/<%=applicationType%>/serviceProviders/<%=project.getServiceProviderId()%>" />
				<jp:consumerRegistry
					rdf:resource="<%=baseUri%>/services/<%=applicationType%>/serviceProviders/<%=project.getServiceProviderId()%>/links" />
				<jazzDisc:messageReceiver rdf:resource="<%=baseUri%>/blank.html" />
				<dcterms:title rdf:parseType="Literal"><%=project.getName()%></dcterms:title>
			</oslc:ServiceProvider>
		</oslc:serviceProvider>
		<%
		}
		}
		%>
		<oslc:domain rdf:resource="<%=domain%>" />
		<dcterms:publisher rdf:resource="<%=baseUri + "/application-about"%>" />
		<dcterms:title rdf:parseType="Literal">Adaptor RMCatalog</dcterms:title>
	</oslc:ServiceProviderCatalog>
</rdf:RDF>
