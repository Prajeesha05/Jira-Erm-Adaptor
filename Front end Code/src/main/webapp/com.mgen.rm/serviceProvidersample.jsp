<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="org.eclipse.lyo.oslc4j.core.model.ServiceProvider" %>

<%
    ServiceProvider sp =
            (ServiceProvider) request.getAttribute("serviceProvider");
%>

<html>
<head>
    <title>Service Provider</title>
</head>
<body>

<h2>Service Provider</h2>

<p><b>Title:</b> <%= sp.getTitle() %></p>
<p><b>Identifier:</b> <%= sp.getIdentifier() %></p>
<p><b>About:</b> <%= sp.getAbout() %></p>

<h3>Services</h3>
<ul>
<%
    if (sp.getServices() != null) {
        for (org.eclipse.lyo.oslc4j.core.model.Service s : sp.getServices()) {
%>
    <li>Domain: <%= s.getDomain() %></li>
<%
        }
    }
%>
</ul>

</body>
</html>
