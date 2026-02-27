<%@ page language="java" contentType="text/html"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<%@ page pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>

<%
String cbHost = (String) request.getAttribute("cbHost");
%>
<html lang="en">
<head>


<meta name="viewport" content="width=device-width, user-scalable=no"></meta>
<meta http-equiv="Content-Security-Policy"
	content="upgrade-insecure-requests"></meta>
<meta http-equiv="X-UA-Compatible" content="IE=edge"></meta>

<title>Provision SERVICE</title>
<link href="<c:url value="/static/css/bootstrap-4.0.0-beta.min.css"/>"
	rel="stylesheet">
<link href="<c:url value="/static/css/adaptor.css"/>" rel="stylesheet">
<script src="<c:url value="/static/js/jquery-3.2.1.min.js"/>"></script>
<script src="<c:url value="/static/js/popper-1.11.0.min.js"/>"></script>
<script src="<c:url value="/static/js/bootstrap-4.0.0-beta.min.js"/>"></script>
<script src="<c:url value="/static/js/provision.js"/>"></script>

<style>
.table td, .table th {
	padding: 0px !important;
	vertical-align: middle !important;
	border-top: 1px solid #e9ecef;
}

#calm-dialog-newOrExisting {
	display: none !important;
}
</style>
<script>
const contextPath = "<%=request.getAttribute("contextPath")%>";
const jazzHost = "<%=request.getAttribute("jazzHost")%>";
const cbHost = "<%=request.getAttribute("cbHost")%>";
</script>
</head>
<body
	style="width: 100%; height: 95%; overflow: auto; justify-self: center">
	<div id="cbBody" style="display: none;">
		<h1>The application has been registered as friend.</h1>
	</div>
	<div id="cbLogin" style="display: block;">
		<div class="login-box">
			<form onsubmit="jiraLogin(event)">
				<div class="box_header_grey">Login</div>
				<div class="login_text">
					<div class="infoMessages">
						<div id="cbError" title="Error">
						</div>
					</div>
					
					<p class="fieldLabel">Jira Address:</p>
					<p>
						<input id="address" name="address" tabindex="0" type="text" value="">
					</p>

					<p class="fieldLabel">Account name:</p>
					<p>
						<input id="user" name="user" tabindex="0" type="text" value="">
					</p>
					<p class="fieldLabel">Password:</p>
					<p>
						<input id="password" name="password" type="password" value=""
							autocomplete="off">
					</p>
					<input class="login_button" title="SSL-Login" type="submit"
						value="Login"> </span>
				</div>
			</form>
		</div>
		
	</div>
</body>
</html>