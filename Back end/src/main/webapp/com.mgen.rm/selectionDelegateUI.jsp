<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ page import="java.net.URI" %>
<%@ page import="java.net.URLEncoder" %>

<%
String selectionUI = (String)request.getAttribute("selectionUI");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Insert title here</title>
</head>
<body>
<h3>Selection DelegatedUI</h3>
<a href="<%= request.getContextPath() %>/com.mgen.rm/creationdialogsampleclient.jsp?creationUri=<%= URLEncoder.encode(selectionUI.toString(), "UTF-8") %>">sample client</a>
</body>
</html>