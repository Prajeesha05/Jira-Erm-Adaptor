<!DOCTYPE html>

<%@page import="com.mgen.oslc.resources.Requirement"%>
<%@page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider"%>
<%@page import="java.util.List" %>
<%@ page import="org.eclipse.lyo.oslc4j.core.OSLC4JUtils" %>

<%@ page contentType="text/html" language="java" pageEncoding="UTF-8" %>

<%
  String creatorUri = (String) request.getAttribute("creatorUri");
  String serviceProviderId = (String) request.getAttribute("serviceProviderId");
%>

<html>
  <head>
    <meta http-equiv="Content-Type" content="text/html;charset=utf-8">
    <title>Change Request Creation Dialog</title>
		<script src="//code.jquery.com/jquery-1.10.2.js"></script>
		<script src="//code.jquery.com/ui/1.11.4/jquery-ui.js"></script>
		<link rel="stylesheet" href="//code.jquery.com/ui/1.11.4/themes/smoothness/jquery-ui.css"> 
		<script>
		  $(function() {
		    $( "#closeDate" ).datepicker();
			$( "#modified" ).datepicker();
			$( "#created" ).datepicker();
		  });
		  </script>
		
		<%-- 
End of user code
    --%>
    <script type="text/javascript"
            src="<%= OSLC4JUtils.getPublicURI() %>/delegatedUI.js"></script>
  </head>
  <body style="padding: 10px;">
    <div id="bugzilla-body">
    <form id="Create" method="POST" class="enter_bug_form">
    <%--
Start of user code (RECOMMENDED) formStuff 
		--%>
		<%-- 
End of user code
    --%>
        <table style="clear: both;">
          <tr>
            <td><%= Requirement.titleToHtmlForCreation(request)%></td>
          </tr>
          <tr>
            <td><%= Requirement.priorityToHtmlForCreation(request)%></td>
          </tr>
          <tr>
            <td><%= Requirement.descriptionToHtmlForCreation(request)%></td>
          </tr>
        
          
        </table>
        <div style="margin-top: 5px;">
			<input style="float: right;" type="button" value="Submit" onclick="javascript: create( '<%= creatorUri %>' )">
            <input style="float: right;" type="reset">
		</div>
      </form>
      <div style="clear: both;"></div>
    </div>
  </body>
</html>
