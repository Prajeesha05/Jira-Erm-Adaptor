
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
<%
String cbHost = (String) request.getAttribute("cbHost");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>License Mapping</title>
<link rel="stylesheet"
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
<link href="<c:url value="/static/css/adaptor.css"/>" rel="stylesheet">
<script src="<c:url value="/static/js/mapping.js"/>"></script>
<style>
.header {
	background-color: #f8f9fa;
	border-bottom: 2px solid #ddd;
}

.header>#logo {
	height: 35px;
}

label {
	display: flex;
	font-size: large
}

input[type="checkbox"] {
	cursor: pointer;
	height: 25px;
	width: 35px;
}

.title-section {
	background: #4f4b4a;
	color: #f5f2f2;
	text-align: justify;
	padding: 5px;
	font-size: 20px;
}

#cbLogin {
	display: none;
}

button {
    width: 150px;
    height: 30px;
    color: white;
    background: #007bff;
    border: 1px;
    margin-left: 1%;
    font-size: large;
}
</style>
<script>
const cbHost = "<%=request.getAttribute("cbHost")%>";
const contextPath = "<%=request.getAttribute("contextPath")%>";
const licenseNumber = parseInt("<%=request.getAttribute("licenses")%>");
const mappedUsers = JSON.parse("<%=request.getAttribute("mappedUsers")%>");
</script>
</head>
<body>
	<div id="details-container">
		<div class="header d-flex justify-content-between align-items-center">
			<img src='<%=cbHost%>/images/newskin/login_page/cb_logo.png'
				id="logo" alt="Logo">
		</div>
		<div>
			<h4 class="title-section" id="title-section">License Mapping <p>Available Licenses : <span id="avalLic"></span></p></h4>
			<div id="checkbox-container"></div>
		</div>
		<button title="SAVE" onclick="saveLicenses()">SAVE</button>
	</div>
	<div id="cbLogin">
		<div class="login-box">
			<form onsubmit="cbLogin(event)">
				<div class="box_header_grey"
					style="background: #5f5f5f url('<%=cbHost%>/images/newskin/login_page/icon_user.png') no-repeat 10px 10px; ">Login</div>
				<div class="login_text">
					<div class="infoMessages">
						<div id="cbError" title="Error"></div>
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
		<div class="middle column">
			<h1
				style="background: url('<%=cbHost%>/images/newskin/login_page/cb_logo.png') no-repeat;background-size: 308px 61px;"></h1>
			<h2>Develop better software, faster.</h2>
			<h4>
				Welcome to codebeamer, the integrated Application Lifecycle
				Management platform from <a href="https://intland.com/"
					target="_blank">Intland Software</a>
			</h4>
		</div>
	</div>
</body>
</html>
