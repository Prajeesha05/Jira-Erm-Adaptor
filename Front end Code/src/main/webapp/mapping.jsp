<!DOCTYPE html>
<%@ page import="java.util.List"%>
<%@ page import="com.mgen.oslc.manager.ServiceProviderInfo"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ page import="org.json.JSONObject"%>
<%@ page import="java.util.Iterator"%>

<%-- Access the JSONObject passed from the servlet --%>
<%
JSONObject mappings = (JSONObject) request.getAttribute("mappings");
Iterator<String> keys = mappings.keys();
%>

<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta http-equiv="Content-Security-Policy"
	content="upgrade-insecure-requests">
<title>Project Mapping</title>
<style>
body {
	font-family: Arial, sans-serif;
	margin: 20px;
	padding: 10px;
	line-height: 1.6;
}

h1 {
	color: #333;
}

label {
	display: block;
	margin-bottom: 10px;
	font-weight: bold;
}

select, button {
	padding: 8px;
	font-size: 16px;
	margin-bottom: 20px;
}

button {
	background-color: #007bff;
	color: #fff;
	border: none;
	cursor: pointer;
}

button:hover {
	background-color: #0056b3;
}

#mapping-container {
	display: flex;
	flex-direction: row
}

#mapping {
	flex: 2
}

#displaying {
	flex: 1
}

td, th, tr {
	border: 1px solid black;
	padding: 5px;
}

table {
	border-collapse: collapse;
}
</style>
</head>
<body>
	<div id="mapping-container">
		<div id="mapping">
			<h1>Map Codebeamer Projects to IBM RM Projects</h1>
			<form action="mapProjects" method="post">
				<label for="cbProject">Codebeamer Project:</label> <select
					id="cbProject" name="cbProject" required>
					<c:forEach var="cbProject" items="${cbProjects}">
						<option value="${cbProject.serviceProviderId}">${cbProject.name}</option>
					</c:forEach>
				</select> <label for="ibmProject">IBM RM Project:</label> <select
					id="ibmProject" name="ibmProject" required>
					<c:forEach var="ibmProject" items="${ibmProjects}">
						<option value="${ibmProject.serviceProviderId}">${ibmProject.name}</option>
					</c:forEach>
				</select>

				<button type="submit">Submit</button>
			</form>
		</div>
		<div id="displaying">
			<h3>Mapped Projects</h3>
			<table>
				<tr>
					<th>CodeBeamer</th>
					<th>IBM ERM-DNG</th>
				</tr>
				<%
				while (keys.hasNext()) {
					String key = keys.next();
					String value = mappings.get(key).toString();
				%>
				<tr>
					<td><%=key%></td>
					<td><%=value%></td>
				</tr>
				<%
				}
				%>
			</table>
		</div>
	</div>
</body>
</html>
