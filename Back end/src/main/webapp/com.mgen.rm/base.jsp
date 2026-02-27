<%@ page contentType="application/rdf+xml; charset=UTF-8" trimDirectiveWhitespaces="true"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<?xml version="1.0" encoding="UTF-8"?>

<rdf:RDF
    xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#"
    xmlns:trs="http://open-services.net/ns/core/trs#"
    xmlns:ldp="http://www.w3.org/ns/ldp#">

    <rdf:Description rdf:about="${baseUrl}/services/rm/trs/base">
        <rdf:type rdf:resource="http://www.w3.org/ns/ldp#Container"/>
        
        <c:if test="${not empty cutoffEvent}">
            <trs:cutoffEvent rdf:resource="${cutoffEvent}" />
        </c:if>

        <c:forEach var="key" items="${members}">
            <rdfs:member
                rdf:resource="${pageContext.request.contextPath}/issue/${key}" />
        </c:forEach>
    </rdf:Description>

</rdf:RDF>