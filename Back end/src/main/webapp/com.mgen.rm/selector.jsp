<%@ page language="java" contentType="text/html"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<%@ page pageEncoding="UTF-8"%>
<%@ page import="java.net.*"%>
<%@ page import="java.util.*"%>
<%@page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%@page import="org.eclipse.lyo.oslc4j.core.model.AbstractResource"%>
<%@page import="org.eclipse.lyo.oslc4j.core.OSLC4JUtils"%>
<%@page import="javax.ws.rs.core.UriBuilder"%>
<%@page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%@page import="com.google.gson.JsonArray"%>

<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%-- //<%@ page contentType="text/html" language="java" pageEncoding="UTF-8" %> --%>

<%
String cbProject = (String) request.getAttribute("jiraProjects");
String cbHost = (String) request.getAttribute("jiraHost");
String selectionUri = (String) request.getAttribute("selectionUri");
%>

<html lang="en">
<head>


<meta name="viewport" content="width=device-width, user-scalable=no"></meta>
<meta http-equiv="Content-Security-Policy"
	content="upgrade-insecure-requests"></meta>
<meta http-equiv="X-UA-Compatible" content="IE=edge"></meta>

<title>PARAMETER SERVICE</title>
<link href="<c:url value="/static/css/bootstrap-4.0.0-beta.min.css"/>"
	rel="stylesheet">
<link href="<c:url value="/static/css/adaptor.css"/>" rel="stylesheet">
<script src="<c:url value="/static/js/jquery-3.2.1.min.js"/>"></script>
<script src="<c:url value="/static/js/popper-1.11.0.min.js"/>"></script>
<script src="<c:url value="/static/js/bootstrap-4.0.0-beta.min.js"/>"></script>
<script src="<c:url value="/static/js/delegatedUI.js"/>"></script>

<style>
.table td, .table th {
	padding: 1.5% !important;
    vertical-align: middle !important;
    border-top: 1px solid #e9ecef;
}

#calm-dialog-newOrExisting {
	display: none !important;
}
</style>
</head>
<body
	style="width: 100%; height: 95%; overflow: auto; justify-self: center">
	<div id="cbBody">
		<div class="mainSection">
			<!--  <div>
				<img class="header_image"
					src="https://wac-cdn.atlassian.com/misc-assets/adg4-nav/AtlassianHeaderLogo.svg"
					alt="Logo" style="margin-right: 20px; height:25px">
			</div> -->

			<div class="sub-heading-section">
				<!--  <img
					src="https://codebeamer.com/cb/urlversioned/202502092036/images/newskin/header/trackers-l.png"
					alt="Logo" style="height: 20px; margin-right: 5px;"> -->
				
			</div>  
			<div class="tracker-section">

			<!-- 	<div class="sidebar" id="sidebar">
					<c:forEach var="entry" items="${resources}">
						<div id="item-${entry.id}" class="tracker-item"
							data-id="${entry.id}" onclick="handleClick('${entry.id}')">
						<!-- <img id="icon-${entry.id}"
								src="https://thumb.ac-illust.com/b1/b170870007dfa419295d949814474ab2_t.jpeg" /> -->	
							${entry.name}
						</div>
					</c:forEach>
				</div>  -->

				<div class="main-content">

					<div class="search-bar" style="margin-bottom: 15px;">
                        <img src="${pageContext.request.contextPath}/images/MG-Logo.png" alt="MG Logo" width="100"
                        height="30" style={"margin-left": "30%"} />
 
                        <input type="text" id="search-bar" placeholder="Search..."
                            class="form-control" />
                    </div>

				<div class="table-container">
    <table class="table table-bordered">
        <thead>
            <tr>
                <th><input type="checkbox" id="select-all" onchange="selectAll()"></th>
                <th>Key</th>
                <th>Summary</th>
                 <th>Issue type</th>
                <th>Status</th>
            </tr>
        </thead>
        <tbody id="tracker-table-body"></tbody>
    </table>
</div>

				</div>
			</div>

			<div class="footer-section">
				<button id="cancel-button" type="button" class="leftButton"
					onclick="cancel()">Cancel</button>
				<button id="ok-button" type="button" class="rightButton"
					onclick="addLink('<%=selectionUri%>');">OK</button>
					
			</div>
		</div>
	</div>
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
</body>
<script>
const jiraProjectId = "<%= request.getAttribute("JiraProject") %>";
const gcConf = "<%=request.getAttribute("gcConf")%>";
const contextPath = "<%=request.getAttribute("contextPath")%>";
</script>
</html>