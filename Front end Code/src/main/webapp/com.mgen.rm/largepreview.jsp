
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<%@page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%@page import="java.util.List"%>
<%@page import="com.google.gson.JsonObject"%>
<%@ page import="org.apache.wink.json4j.JSONObject"%>
<%@ page import="org.apache.wink.json4j.JSONArray"%>
<%@ page contentType="text/html" language="java" pageEncoding="UTF-8"%>
<%@ page import="java.util.Iterator"%>
<%@ page import="java.time.LocalDateTime"%>
<%@ page import="java.time.format.DateTimeFormatter"%>
<%@ page import="java.util.*"%>
<%@ page import="java.text.SimpleDateFormat"%>
<%@ page import="java.util.Date"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>CodeBeamer ALM - Test Requirement</title>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
<script src="<c:url value="/static/js/largePreview.js"/>"></script>
<style>
.header {
	background-color: #f8f9fa;
	padding: 10px;
	border-bottom: 2px solid #ddd;
}

.data-container {
	display: flex;
	flex-wrap: wrap;
	gap: 5px;
	color:#42526E;
	font-family: Arial, sans-serif;
	font-size: 14px;
}

.data-item {
	flex: 1 1 calc(33.33% - 10px);
	color:#42526E;
	border-radius: 5px;
	max-width: 50%;
	color:#42526E;
	font-family: Arial, sans-serif;
	font-size: 14px;
}

.title-section {
	/*background: #4f4b4a;*/
	color: blue;
	text-align: justify;
	padding: 5px;
}
</style>
<script>
		const itemId = "<%=request.getAttribute("itemId")%>";
		const jiraHost = "<%=request.getAttribute("jiraHost")%>";
		const credentials="<%=request.getAttribute("jiraCreds")%>"
		const contextPath = "<%=request.getAttribute("contextPath")%>";
</script>
</head>
<body>
	<div>
	
		<div >
			<div id="cbLogin">
		<div class="login-box">
			<form onsubmit="jiraLogin(event)">
				<div class="box_header_grey">Login</div>
				<div class="login_text">
					<div class="infoMessages">
						<div id="cbError" title="Error">
						</div>
					</div>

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
		</div> 
		<div>
		
			<p class="title-section" id="title-section"></p>
			<div id="project-container"></div>
			<div class="data-container" id="data-container"></div>
			<div class="description-container" id="description-container"></div>
		</div>
	</div>
</body>
</html>
