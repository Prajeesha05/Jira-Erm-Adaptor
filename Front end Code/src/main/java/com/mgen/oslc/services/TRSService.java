package com.mgen.oslc.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.mgen.oslc.manager.AdapterManager;

import jakarta.ws.rs.Produces;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Context;
@Path("rm")
public class TRSService {
	
	private static final String JIRA_HOST;
	private static final String JAZZ_HOST;
	private static final String BASE_URL;
	private static final String JIRA_CREDENTIAL;
	private static String LAST_MODIFIED;
	private static String LAST_INDEX;

	static Properties props = new Properties();
	
	@Context
    private HttpServletRequest request;
    
    @Context
    private HttpServletResponse response;
    
    
	static {
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			JIRA_HOST = props.getProperty("jiraHost");
			JAZZ_HOST = props.getProperty("jazzHost");
			BASE_URL = props.getProperty("baseUrl");
			JIRA_CREDENTIAL = props.getProperty("jiraCredentials");
			LAST_MODIFIED=props.getProperty("lastModified");
			LAST_INDEX=props.getProperty("lastIndex");
		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}
	
	int index = safeParseInt(LAST_INDEX, 0);

    
    

	
	@GET
	@Path("/trs/base")
	@Produces("application/rdf+xml")
	public void getBase() throws IOException, ServletException {

	    File trsFile = new File("trs.xml");
	    String baseUrl = AdapterManager.getContextUrl(request);

	    Set<String> members = new LinkedHashSet<>();

	    String cutoffEvent = null;

	    if (trsFile.exists()) {
	        try {
	            DocumentBuilderFactory factory =
	                    DocumentBuilderFactory.newInstance();
	            factory.setNamespaceAware(true);

	            DocumentBuilder builder = factory.newDocumentBuilder();
	            Document doc = builder.parse(trsFile);

	            NodeList descriptions =
	                    doc.getElementsByTagName("rdf:Description");

	            for (int i = 0; i < descriptions.getLength(); i++) {
	                Element desc = (Element) descriptions.item(i);

	             
	                if ("A0".equals(desc.getAttribute("rdf:nodeID"))) {
	                    NodeList changes =
	                            desc.getElementsByTagName("trs:change");

	                    if (changes.getLength() > 0) {
	                        Element last =
	                                (Element) changes.item(changes.getLength() - 1);
	                        cutoffEvent = last.getAttribute("rdf:resource");
	                    }
	                }

	               
	                NodeList changed =
	                        desc.getElementsByTagName("trs:changed");

	                if (changed.getLength() > 0) {
	                    Element ch = (Element) changed.item(0);
	                    members.add(ch.getAttribute("rdf:resource"));
	                }
	            }

	        } catch (Exception e) {
	            throw new ServletException("Failed to parse trs.xml", e);
	        }
	    }

	    
	    StringBuilder rdf = new StringBuilder();

	    rdf.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
	       .append("<rdf:RDF\n")
	       .append(" xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n")
	       .append(" xmlns:rdfs=\"http://www.w3.org/2000/01/rdf-schema#\"\n")
	       .append(" xmlns:trs=\"http://open-services.net/ns/core/trs#\"\n")
	       .append(" xmlns:ldp=\"http://www.w3.org/ns/ldp#\">\n");

	    rdf.append(" <rdf:Description rdf:about=\"")
	       .append(baseUrl).append("/services/rm/trs/base\">\n");

	    for (String member : members) {
	        rdf.append("  <rdfs:member rdf:resource=\"")
	           .append(member).append("\"/>\n");
	    }

	    rdf.append("  <rdf:type rdf:resource=\"")
	       .append("http://www.w3.org/ns/ldp#Container\"/>\n");

	    if (cutoffEvent != null) {
	        rdf.append("  <trs:cutoffEvent rdf:resource=\"")
	           .append(cutoffEvent).append("\"/>\n");
	    }

	    rdf.append(" </rdf:Description>\n");
	    rdf.append("</rdf:RDF>");

	   
	    response.setContentType("application/rdf+xml");
	    response.setCharacterEncoding("UTF-8");
	    response.getWriter().write(rdf.toString());
	    response.getWriter().flush();
	}

	
	@GET
	@Path("/trs")
	@Produces("application/rdf+xml")
	public void getAllRMProjects() throws JSONException, IOException, ServletException, ParserConfigurationException, SAXException, TransformerException {
	    File f = new File("trs.xml");
	    String baseUrl = AdapterManager.getContextUrl(request);

	    // 1. Initialize the XML Document
	    if (!f.exists()) {
	    	   String data = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\r\n"
	    	   		+ "<rdf:RDF\r\n"
	    	   		+ "    xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\r\n"
	    	   		+ "    xmlns:dcterms=\"http://purl.org/dc/terms/\"\r\n"
	    	   		+ "    xmlns:oslc=\"http://open-services.net/ns/core#\"\r\n"
	    	   		+ "    xmlns:ldp=\"http://www.w3.org/ns/ldp#\"\r\n"
	    	   		+ "    xmlns:trs=\"http://open-services.net/ns/core/trs#\"\r\n"
	    	   		+ "    xmlns:rdfs=\"http://www.w3.org/2000/01/rdf-schema#\"\r\n"
	    	   		+ "    xmlns:xsd=\"http://www.w3.org/2001/XMLSchema#\" >\r\n"
	    	   		+ "\r\n"
	    	   		+ "    <rdf:Description rdf:about=\""+baseUrl+"/services/rm/trs\">\r\n"
	    	   		+ "        <trs:changeLog rdf:nodeID=\"A0\"/>\r\n"
	    	   		+ "        <trs:base rdf:resource=\""+baseUrl+"/services/rm/trs/base\"/>\r\n"
	    	   		+ "        <rdf:type rdf:resource=\"http://open-services.net/ns/core/trs#TrackedResourceSet\"/>\r\n"
	    	   		+ "    </rdf:Description>\r\n"
	    	   		+ " \r\n"
	    	   		+ "    <rdf:Description rdf:nodeID=\"A0\">\r\n"
	    	   		+ "    </rdf:Description>\r\n"
	    	   		+ "        \r\n"
	    	   		+ "  \r\n"
	    	   		+ "</rdf:RDF>";
	        Files.write(Paths.get("trs.xml"), data.getBytes());
	    }

	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	    factory.setNamespaceAware(true);
	    DocumentBuilder builder = factory.newDocumentBuilder();
	    Document doc = builder.parse(f);
	    doc.getDocumentElement().normalize();
	    removeWhitespaceNodes(doc.getDocumentElement());
	    Element root = doc.getDocumentElement();
	    removeWhitespaceNodes(root);



	    
	    Element A0element = null;
	    NodeList descriptionNodes = doc.getElementsByTagName("rdf:Description");

	    for (int i = 0; i < descriptionNodes.getLength(); i++) {
	        Node node = descriptionNodes.item(i);

	        if (node.getNodeType() == Node.ELEMENT_NODE) {
	        	A0element = (Element) node;

	            if (A0element.hasAttribute("rdf:nodeID") &&
	                "A0".equals(A0element.getAttribute("rdf:nodeID"))) {
	            }
	        }
	    }
	    List<String> projects = getProjectIds();
	    JSONObject issuesResult = getAllIssues(projects);
	    List<JSONObject> allChanges = new ArrayList<>();

	    if (issuesResult.has("issues")) {
	        JSONArray issueList = issuesResult.getJSONArray("issues");
	        for (int i = 0; i < issueList.size(); i++) {
	            JSONObject issue = issueList.getJSONObject(i);
	            String key = issue.getString("key");
	            String projectId=issue.getJSONObject("fields").getJSONObject("project").get("id").toString();
	            JSONObject changelog = issue.optJSONObject("changelog");

	            if (changelog != null && changelog.has("histories")) {
	                JSONArray histories = changelog.getJSONArray("histories");
	                for (int j = 0; j < histories.size(); j++) {
	                    JSONObject history = histories.getJSONObject(j);
	                    JSONObject changeEntry = new JSONObject();
	                    
	                    String created = history.getString("created");
	                    
	                    System.out.println(created);
	                    System.out.println(LAST_MODIFIED);

	                    if (isCreatedAfterLastModified(created, LAST_MODIFIED)) {
                            System.out.println("condition satisfied");
	                        changeEntry.put("key", key);
	                        changeEntry.put("timestamp", created);
	                        changeEntry.put("projectId", projectId);

	                        allChanges.add(changeEntry);
	                    } 
	                   
	                }
	            }
	        }
	    }

	   
	    allChanges.sort((a, b) -> {
	        try {
	            return b.getString("timestamp").compareTo(a.getString("timestamp"));
	        } catch (JSONException e) {
	            return 0;
	        }
	    });

	  
        int temp=0;
	    for (int i = 0; i < allChanges.size(); i++) {
	        JSONObject change = allChanges.get(i);
	        String key = change.getString("key");
	        String projectId=change.getString("projectId");
	  
	        String created = change.getString("timestamp");
	        System.out.println(created);
	        long eventTime = toEpochMillis(created);
	        String eventId = eventTime + "_" + i;
	        System.out.println(eventId);
	       // String timestamp = change.getString("timestamp");

	        Element eventDesc = doc.createElement("rdf:Description");
	        eventDesc.setAttribute("rdf:about", baseUrl + "/services/cm/serviceProviders/"+projectId+"/resources/" + key + "#" + eventId);
	        
	        Element typeAttr = doc.createElement("rdf:type");
	        typeAttr.setAttribute("rdf:resource", "http://open-services.net/ns/core/trs#Modification");
	        
	        Element changedAttr = doc.createElement("trs:changed");
	        changedAttr.setAttribute("rdf:resource", baseUrl + "/services/cm/serviceProviders/"+projectId+"/resources/" + key);
	        
	        Element orderAttr = doc.createElement("trs:order");
	        orderAttr.setAttribute("rdf:datatype", "http://www.w3.org/2001/XMLSchema#integer");
	        orderAttr.setTextContent(String.valueOf(i+index)); 

	        eventDesc.appendChild(typeAttr);
	        eventDesc.appendChild(changedAttr);
	        eventDesc.appendChild(orderAttr);
	        root.appendChild(eventDesc);
	        removeWhitespaceNodes(eventDesc);

	    
	        Element changeRef = doc.createElement("trs:change");
	        changeRef.setAttribute("rdf:resource", baseUrl + "/services/cm/serviceProviders/"+projectId+"/resources/" + key + "#" + eventId);
	        A0element.appendChild(changeRef);
	        removeWhitespaceNodes(A0element);
	        temp=i;
	    }
	    
	    int newIndex = index + temp + 1;
	    props.setProperty("lastIndex", String.valueOf(newIndex));
	    saveProperties();
	    LAST_INDEX = String.valueOf(newIndex);
	    
	    
	    //pdate the last modified date
	    DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String NEW_LAST_MODIFIED = LocalDateTime.now().format(formatter);
        System.out.println("latestDate"+NEW_LAST_MODIFIED);
        props.setProperty("lastModified", NEW_LAST_MODIFIED);
        saveProperties();
        LAST_MODIFIED = NEW_LAST_MODIFIED; // keep in sync

	    removeWhitespaceNodes(root);
	    TransformerFactory tf = TransformerFactory.newInstance();
	    Transformer transformer = tf.newTransformer();
	    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
	    transformer.transform(new DOMSource(doc), new StreamResult(f));

	    response.setContentType("application/rdf+xml");
	    response.setCharacterEncoding("UTF-8");

	    try (FileInputStream fis = new FileInputStream(f)) {
	        byte[] buffer = new byte[8192];
	        int len;
	        while ((len = fis.read(buffer)) != -1) {
	            response.getOutputStream().write(buffer, 0, len);
	        }
	    }

	    response.getOutputStream().flush();
	}

    
//    private static void removeWhitespaceNodes(Element element) {
//        NodeList children = element.getChildNodes();
//        for (int i = children.getLength() - 1; i >= 0; i--) {
//            if (children.item(i).getNodeType() == Node.TEXT_NODE &&
//                children.item(i).getTextContent().trim().isEmpty()) {
//                element.removeChild(children.item(i));
//            }
//        }
//    }
	
	private static void removeWhitespaceNodes(Node node) {
	    NodeList children = node.getChildNodes();
	    for (int i = children.getLength() - 1; i >= 0; i--) {
	        Node child = children.item(i);

	        if (child.getNodeType() == Node.TEXT_NODE &&
	            child.getTextContent().trim().isEmpty()) {
	            node.removeChild(child);
	        } else if (child.getNodeType() == Node.ELEMENT_NODE) {
	            removeWhitespaceNodes(child);
	        }
	    }
	}
    
    private static OffsetDateTime parseCreated(String created) {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXX");
        return OffsetDateTime.parse(created, formatter);
    }
    private static LocalDateTime parseLastModified(String lastModified) {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return LocalDateTime.parse(lastModified, formatter);
    }
    
    private static boolean isCreatedAfterLastModified(
            String created, String lastModified) {

        LocalDateTime last =
                parseLastModified(lastModified);
        
        System.out.println(last);

        OffsetDateTime createdTime =
                parseCreated(created);
        System.out.println(createdTime);

        return createdTime.toInstant()
                .isAfter(last.atZone(createdTime.getOffset()).toInstant());
    }

	JSONObject getAllIssues(List<String> projects) {
	    try {
	        if (projects == null || projects.isEmpty()) {
	            return new JSONObject();
	        }
	        
	        String projectIds = String.join(",", projects);

	        String baseUrl = JIRA_HOST+"/rest/api/3/search/jql";
	        String fields = "fields=project";
	        String expand = "expand=changelog";
	        if (LAST_MODIFIED == null) {
	            DateTimeFormatter formatter =
	                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	            LAST_MODIFIED = LocalDateTime.now().format(formatter);
	        }
	        System.out.println("LM"+LAST_MODIFIED);
	        
	        String jqlQuery = "project IN ("+projectIds+") AND DNGResources != null AND updated > \""+LAST_MODIFIED+"\"";

	        String encodedJql = URLEncoder.encode(jqlQuery, StandardCharsets.UTF_8.toString());

	        String requestUrl = baseUrl + "?" + fields + "&" + expand + "&jql=" + encodedJql;
	        
	        
	       
            

	        JSONObject data = (JSONObject) JiraService.makeHttpGetCall(requestUrl, null);
	        System.out.println(data);
	        return data;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return new JSONObject();
	    }
	}



    
    List<String> getProjectIds() throws JSONException, IOException {
    	JSONObject mappings = new JSONObject();
		File file = new File("JiraProjectMapping.json");
		if (file.exists()) {
			String content = new String(Files.readAllBytes(Paths.get("JiraProjectMapping.json")));
			mappings = new JSONObject(content);
		}
        List<String> ids = new ArrayList<>();

        JSONObject root = new JSONObject(mappings);

        if (root.has("projectMapping")) {
            JSONObject mapping = root.getJSONObject("projectMapping");

            Iterator<?> keys = mapping.keys();
            while (keys.hasNext()) {
                ids.add(keys.next().toString());
            }
        }

        return ids;
    } 
    private static synchronized void saveProperties() throws IOException {
        try (FileWriter writer = new FileWriter("config.properties")) {
            props.store(writer, "Updated lastModified");
        }
    }
    private static long toEpochMillis(String jiraCreated) {
      
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXX");

        OffsetDateTime odt =
                OffsetDateTime.parse(jiraCreated, formatter);

        return odt.toInstant().toEpochMilli();
    }
    
    private static int safeParseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }


}
