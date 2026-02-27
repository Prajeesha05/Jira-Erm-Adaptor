<%@ page language="java" contentType="application/rdf+xml; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<?xml version="1.0" encoding="UTF-8"?>
<rdf:RDF
    xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    xmlns:dcterms="http://purl.org/dc/terms/"
    xmlns:oslc="http://open-services.net/ns/core#"
    xmlns:ldp="http://www.w3.org/ns/ldp#"
    xmlns:trs="http://open-services.net/ns/core/trs#"
    xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#"
    xmlns:xsd="http://www.w3.org/2001/XMLSchema#">

    <rdf:Description rdf:about="${baseUrl}/services/rm/trs">
        <trs:changeLog rdf:nodeID="A0"/>
        <trs:base rdf:resource="${baseUrl}/services/rm/trs/base"/>
        <rdf:type rdf:resource="http://open-services.net/ns/core/trs#TrackedResourceSet"/>
    </rdf:Description>

    <c:forEach items="${trsList}" var="change" varStatus="loop">
        <rdf:Description rdf:about="${baseUrl}/issue/${change.key}#${change.timestamp}_${loop.index}">
            <trs:changed rdf:resource="${baseUrl}/browse/${change.key}"/>
            <trs:order rdf:datatype="http://www.w3.org/2001/XMLSchema#integer">${loop.index + 1}</trs:order>
            <rdf:type rdf:resource="http://open-services.net/ns/core/trs#${change.type}"/>
        </rdf:Description>
    </c:forEach>

    <rdf:Description rdf:nodeID="A0">
        <rdf:type rdf:resource="http://open-services.net/ns/core/trs#ChangeLog"/>
        <c:forEach items="${trsList}" var="change" varStatus="loop">
            <trs:change rdf:resource="${baseUrl}/issue/${change.key}#${change.timestamp}_${loop.index}"/>
        </c:forEach>
    </rdf:Description>

</rdf:RDF>