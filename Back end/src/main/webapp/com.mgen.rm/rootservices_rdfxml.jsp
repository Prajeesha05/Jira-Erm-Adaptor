<?xml version="1.0"?>
<%@ page contentType="application/rdf+xml" language="java"
	pageEncoding="UTF-8"%>
<%
String TYPE = (String) request.getAttribute("TYPE");
String REALM = (String) request.getAttribute("REALM");
String NAME = (String) request.getAttribute("NAME");
String baseUri = (String) request.getAttribute("baseUri");
String catalogUri = (String) request.getAttribute("catalogUri");
String oauthDomain = (String) request.getAttribute("oauthDomain");
%>
<!-- Jazz Root Services, see:
	https://jazz.net/wiki/bin/view/Main/RootServicesSpec
	https://jazz.net/wiki/bin/view/Main/RootServicesSpecAddendum2
 -->
<rdf:Description rdf:about="<%=baseUri + "/rootservices"%>"
	xmlns:oslc_rm="http://open-services.net/xmlns/rm/1.0/"
	xmlns:oslc_cm="http://open-services.net/xmlns/cm/1.0/"
	xmlns:oslc_qm="http://open-services.net/xmlns/qm/1.0/"
	xmlns:dcterms="http://purl.org/dc/terms/"
	xmlns:jfs="http://jazz.net/xmlns/prod/jazz/jfs/1.0/"
	xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
	xmlns:trs="http://open-services.net/ns/core/trs#"
	xmlns:oslc="http://open-services.net/ns/core#">

	<dcterms:title><%=NAME%></dcterms:title>
	
	<trs:trackedResourceSetProvider>
		<trs:TrackedResourceSet>
			<rdf:type rdf:resource="http://jazz.net/ns/process#" />
			<oslc:domain rdf:resource="http://jazz.net/ns/process#" />
			<dcterms:description
				rdf:datatype="http://www.w3.org/2001/XMLSchema#string">
        Contains change events about Process resources updated.
      </dcterms:description>
			<trs:trackedResourceSet
				rdf:resource="<%=baseUri + "/services/process/trs"%>" />
		</trs:TrackedResourceSet>
	</trs:trackedResourceSetProvider>
	<trs:trackedResourceSetProvider>
		<trs:TrackedResourceSet>
			<rdf:type rdf:resource="http://open-services.net/ns/cm#" />
			<oslc:domain rdf:resource="http://open-services.net/ns/rm#" />
			<dcterms:description
				rdf:datatype="http://www.w3.org/2001/XMLSchema#string">
        Contains change events about RM resources.
      </dcterms:description>
			<trs:trackedResourceSet
				rdf:resource="<%=baseUri + "/services/rm/trs"%>" />
		</trs:TrackedResourceSet>
	</trs:trackedResourceSetProvider>
	<oslc_rm:rmServiceProviders
		rdf:resource="<%=baseUri + "/services/rm/catalog/singleton"%>" />
	<oslc_qm:qmServiceProviders
		rdf:resource="<%=baseUri + "/services/qm/catalog/singleton"%>" />
	<oslc_cm:cmServiceProviders
		rdf:resource="<%=baseUri + "/services/cm/catalog/singleton"%>" />

	<jfs:oauthRealmName><%=REALM%></jfs:oauthRealmName>
	<jfs:oauthDomain><%=baseUri%></jfs:oauthDomain>
	<jfs:oauthRequestConsumerKeyUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-request-consumer"%>" />
	<jfs:oauthApprovalModuleUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-approve-key"%>" />
	<jfs:oauthRequestTokenUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-request-token"%>" />
	<jfs:oauthUserAuthorizationUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-authorize"%>" />
	<jfs:oauthAccessTokenUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-access-token"%>" />
	<jfs:oauthApprovalModuleUrl
		rdf:resource="<%=baseUri + "/services/oauth/oauth-provision-access"%>" />

</rdf:Description>