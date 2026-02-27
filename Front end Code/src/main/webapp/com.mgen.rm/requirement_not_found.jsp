<!DOCTYPE html>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>

<%@page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%@page import="java.util.List"%>

<%@ page contentType="text/html" language="java" pageEncoding="UTF-8"%>

<html lang="en">
<head>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta http-equiv="Content-Security-Policy"
	content="upgrade-insecure-requests">

<title>Not found</title>

<link href="<c:url value="/static/css/bootstrap-4.0.0-beta.min.css"/>"
	rel="stylesheet">
<link href="<c:url value="/static/css/adaptor.css"/>" rel="stylesheet">

<script src="<c:url value="/static/js/jquery-3.2.1.min.js"/>"></script>
<script src="<c:url value="/static/js/popper-1.11.0.min.js"/>"></script>
<script src="<c:url value="/static/js/bootstrap-4.0.0-beta.min.js"/>"></script>
</head>

<body>

	<!-- Begin page content -->
	
	<div class="media text-muted pt-3">
			<img class="mr-3" src="<c:url value="/images/duke.png"/>" alt=""
				width="100" height="40">
			<p class="media-body pb-3  border-bottom border-gray">
				<strong class="text-gray-dark">TestMetaData does not exist</strong>
			</p>
	</div>
</body>
</html>
<%--End of user code--%>
