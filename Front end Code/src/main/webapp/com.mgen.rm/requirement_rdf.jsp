<rdf:RDF xmlns:rqm_auto="http://jazz.net/ns/auto/rqm#"
	xmlns:acp="http://jazz.net/ns/acp#"
	xmlns:calm="http://jazz.net/xmlns/prod/jazz/calm/1.0/"
	xmlns:acc="http://open-services.net/ns/core/acc#"
	xmlns:process="http://jazz.net/ns/process#"
	xmlns:dcterms="http://purl.org/dc/terms/"
	xmlns:skos="http://www.w3.org/2004/02/skos/core#"
	xmlns:jrs="http://jazz.net/ns/jrs#"
	xmlns:oslc_auto="http://open-services.net/ns/auto#"
	xmlns:xsd="http://www.w3.org/2001/XMLSchema#"
	xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
	xmlns:bp="http://open-services.net/ns/basicProfile#"
	xmlns:cmx="http://open-services.net/ns/cm-x#"
	xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#"
	xmlns:rqm_lm="http://jazz.net/ns/qm/rqm/labmanagement#"
	xmlns:oslc="http://open-services.net/ns/core#"
	xmlns:owl="http://www.w3.org/2002/07/owl#"
	xmlns:rqm_process="http://jazz.net/xmlns/prod/jazz/rqm/process/1.0/"
	xmlns:jazz="http://jazz.net/ns/jazz#"
	xmlns:oslc_config="http://open-services.net/ns/config#"
	xmlns:oslc_cm="http://open-services.net/ns/cm#"
	xmlns:rqm_qm="http://jazz.net/ns/qm/rqm#"
	xmlns:oslc_qm="http://open-services.net/ns/qm#"
	xmlns:oslc_rm="http://open-services.net/ns/rm#"
	xmlns:foaf="http://xmlns.com/foaf/0.1/">
	<%@ page contentType="application/rdf+xml" language="java"
		pageEncoding="UTF-8"%>
	<%@ page import="org.apache.wink.json4j.JSONObject"%>
	<%@ page import="org.apache.wink.json4j.JSONArray"%>
	<%
	String itemURI = (String) request.getAttribute("itemURI");
	String itemID = (String) request.getAttribute("itemID");
	String title = (String) request.getAttribute("title");
	String project = (String) request.getAttribute("project");
	String oslc = (String) request.getAttribute("oslc-config");
	JSONArray links = (JSONArray) request.getAttribute("links");
	String baseUrl = (String) request.getAttribute("baseUrl");
	String oslcTag = "";
	if (oslc != null && !oslc.isEmpty()) {
		oslcTag = "<dcterms:relation rdf:resource=\"" + itemURI + oslc + "\"/>";
	}
	%>
	<rdf:Description rdf:about="<%=itemURI%>">
		<dcterms:identifier
			rdf:datatype="http://www.w3.org/2001/XMLSchema#string"><%=itemID%></dcterms:identifier>
		<rdf:type rdf:resource="http://open-services.net/ns/cm#ChangeRequest" />
		<oslc_config:component rdf:resource="<%=project%>" />
		<dcterms:title><%=title%></dcterms:title>
		<%=oslcTag%>
		<%
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject entry = links.getJSONObject(i);

				String linkType = entry.optString("link_type", "");
				String url = entry.optString("url", "");

				if (linkType.isEmpty() || url.isEmpty())
			continue;
				if (linkType.contains("references"))
			continue;

				if (linkType.contains("validatedBy")) {
			String target = url;
			if (target.contains("?oslc")) {
				target = url.split("\\?")[0];
			}
		%>
		<oslc_qm:validatesRequirement rdf:resource="<%=target%>" />
		<%
		}
		}
		}
		%>
		<%
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject entry = links.getJSONObject(i);

				String linkType = entry.optString("link_type", "");
				String url = entry.optString("url", "");

				if (linkType.isEmpty() || url.isEmpty())
			continue;
				if (linkType.contains("references"))
			continue;

				if (linkType.contains("implementedBy")) {
			String target = url;
			if (target.contains("?oslc")) {
				target = url.split("\\?")[0];
			}
		%>
		<oslc_cm:implementsRequirement rdf:resource="<%=target%>" />
		<%
		}
		}
		}
		%>
		<%
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject entry = links.getJSONObject(i);

				String linkType = entry.optString("link_type", "");
				String url = entry.optString("url", "");

				if (linkType.isEmpty() || url.isEmpty())
			continue;
				if (linkType.contains("references"))
			continue;

				if (linkType.contains("trackedBy")) {
			String target = url;
			if (target.contains("?oslc")) {
				target = url.split("\\?")[0];
			}
		%>
		<oslc_cm:tracksRequirement rdf:resource="<%=target%>" />
		<%
		}
		}
		}
		%>
		<%
		if (links != null) {
			for (int i = 0; i < links.length(); i++) {
				JSONObject entry = links.getJSONObject(i);

				String linkType = entry.optString("link_type", "");
				String url = entry.optString("url", "");

				if (linkType.isEmpty() || url.isEmpty())
			continue;
				if (linkType.contains("references"))
			continue;

				if (linkType.contains("affectedBy")) {
			String target = url;
			if (target.contains("?oslc")) {
				target = url.split("\\?")[0];
			}
		%>
		<oslc_cm:affectsRequirement rdf:resource="<%=target%>" />
		<%
		}
		}
		}
		%>
		<process:projectArea
			rdf:resource="<%=baseUrl + "/services/jira/serviceProviders/" + project + "/process"%>" />

		<oslc:serviceProvider
			rdf:resource="<%=baseUrl + "/services/jira/serviceProviders/" + project%>" />

		<oslc:shortId><%=itemID%></oslc:shortId>

		<acc:accessContext
			rdf:resource="<%=baseUrl + "/services/process/acclist#" + itemID%>" />

	</rdf:Description>
	<%
	if (links != null) {
		for (int i = 0; i < links.length(); i++) {
			JSONObject entry = links.getJSONObject(i);
			String resourceURL = entry.optString("url", "");
			String linkType = entry.optString("link_type", "");
			if (linkType.contains("references")) {
	%>
	<rdf:Description rdf:nodeID="A<%=i%>">
		<rdf:subject rdf:resource="<%=resourceURL%>" />
		<rdf:predicate rdf:resource="http://purl.org/dc/terms/references" />
		<rdf:object rdf:resource="<%=itemURI%>" />
		<rdf:type
			rdf:resource="http://www.w3.org/1999/02/22-rdf-syntax-ns#Statement" />
		<dcterms:title><%=title%></dcterms:title>

	</rdf:Description>
	<%
	}
	}
	}
	%>


</rdf:RDF>