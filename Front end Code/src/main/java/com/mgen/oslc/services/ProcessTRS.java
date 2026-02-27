package com.mgen.oslc.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
import javax.ws.rs.Path;
import javax.ws.rs.core.Context;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.mgen.oslc.manager.AdapterManager;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;

@Path("process")
public class ProcessTRS {


	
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
			LAST_MODIFIED=props.getProperty("PTRSlastModified");
			LAST_INDEX=props.getProperty("PTRSlastIndex");
		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}
	
	int index = safeParseInt(LAST_INDEX, 0);

    
    

	@GET
	@Path("/trs/base")
	@Produces("application/rdf+xml")
	public void getBase() throws IOException, JSONException {

	    String baseUrl = AdapterManager.getContextUrl(request);
	    List<String> projectIds = getProjectIds();

	    
	    String cutoffEvent =
	    		baseUrl+"/services/process/acclist";

	    StringBuilder rdf = new StringBuilder();
	
	 
	    rdf.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
	       .append("<rdf:RDF\n")
	       .append(" xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n")
	       .append(" xmlns:rdfs=\"http://www.w3.org/2000/01/rdf-schema#\"\n")
	       .append(" xmlns:trs=\"http://open-services.net/ns/core/trs#\"\n")
	       .append(" xmlns:ldp=\"http://www.w3.org/ns/ldp#\">\n");

	    rdf.append(" <rdf:Description rdf:about=\"")
	       .append(baseUrl).append("/services/process/trs/base\">\n");
	
	    
	    for (String projectId : projectIds) {
	        rdf.append("  <rdfs:member rdf:resource=\"")
	           .append(baseUrl)
	           .append("/services/jira/serviceProviders/")
	           .append(projectId)
	           .append("/process")
	           .append("\"/>\n");
	    }

	    
	    rdf.append("  <rdfs:member rdf:resource=\"")
	    .append(cutoffEvent)
	    .append("\"/>\n");
	  
	  
	    rdf.append("  <rdf:type rdf:resource=\"http://www.w3.org/ns/ldp#Container\"/>\n");

	    rdf.append("  <trs:cutoffEvent rdf:resource=\"")
	       .append(cutoffEvent+"#10001").append("\"/>\n");

	    rdf.append(" </rdf:Description>\n")
	       .append("</rdf:RDF>");

	    response.setContentType("application/rdf+xml");
	    response.setCharacterEncoding("UTF-8");
	    response.getWriter().write(rdf.toString());
	    response.getWriter().flush();
	}


	@GET
	@Path("/trs")
	@Produces("application/rdf+xml")
	public void getAllRMProjects()
	        throws JSONException, IOException, ServletException,
	               ParserConfigurationException, SAXException, TransformerException {

	    String baseUrl = AdapterManager.getContextUrl(request);
	    List<String> projects = getProjectIds();

	    // 1. Create DOM (in memory)
	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	    factory.setNamespaceAware(true);
	    DocumentBuilder builder = factory.newDocumentBuilder();
	    Document doc = builder.newDocument();

	    // 2. Root rdf:RDF
	    Element rdfRoot = doc.createElementNS(
	            "http://www.w3.org/1999/02/22-rdf-syntax-ns#",
	            "rdf:RDF"
	    );
	    doc.appendChild(rdfRoot);

	    // Namespaces
	    rdfRoot.setAttribute("xmlns:rdf", "http://www.w3.org/1999/02/22-rdf-syntax-ns#");
	    rdfRoot.setAttribute("xmlns:dcterms", "http://purl.org/dc/terms/");
	    rdfRoot.setAttribute("xmlns:oslc", "http://open-services.net/ns/core#");
	    rdfRoot.setAttribute("xmlns:ldp", "http://www.w3.org/ns/ldp#");
	    rdfRoot.setAttribute("xmlns:trs", "http://open-services.net/ns/core/trs#");
	    rdfRoot.setAttribute("xmlns:rdfs", "http://www.w3.org/2000/01/rdf-schema#");
	    rdfRoot.setAttribute("xmlns:xsd", "http://www.w3.org/2001/XMLSchema#");

	    // 3. TRS Description
	    Element trsDesc = doc.createElement("rdf:Description");
	    trsDesc.setAttribute("rdf:about", baseUrl + "/services/process/trs");

	    Element changeLogRef = doc.createElement("trs:changeLog");
	    changeLogRef.setAttribute("rdf:nodeID", "A0");

	    Element baseRef = doc.createElement("trs:base");
	    baseRef.setAttribute("rdf:resource", baseUrl + "/services/process/trs/base");

	    Element trsType = doc.createElement("rdf:type");
	    trsType.setAttribute("rdf:resource",
	            "http://open-services.net/ns/core/trs#TrackedResourceSet");

	    trsDesc.appendChild(changeLogRef);
	    trsDesc.appendChild(baseRef);
	    trsDesc.appendChild(trsType);
	    rdfRoot.appendChild(trsDesc);
	    
	    //. TRS Modification
	    Element ModtrsDesc = doc.createElement("rdf:Description");
	    ModtrsDesc.setAttribute("rdf:about", baseUrl+"/services/process/acclist#10001");

	  

	    Element ModbaseRef = doc.createElement("trs:changed");
	    ModbaseRef.setAttribute("rdf:resource", baseUrl+"/services/process/acclist");

	    Element ModtrsType = doc.createElement("rdf:type");
	    ModtrsType.setAttribute("rdf:resource",
	            "http://open-services.net/ns/core/trs#Modification");
	    
	    Element Modtrsoder = doc.createElement("trs:order");
	    Modtrsoder.setAttribute("rdf:datatype",
	            "http://www.w3.org/2001/XMLSchema#integer");
	    Modtrsoder.setTextContent("1");

	 
	    ModtrsDesc.appendChild(ModbaseRef);
	    ModtrsDesc.appendChild(Modtrsoder);
	    ModtrsDesc.appendChild(ModtrsType);
	    rdfRoot.appendChild(ModtrsDesc);
	 

	    // 4. ChangeLog (A0)
	    Element changeLogDesc = doc.createElement("rdf:Description");
	    changeLogDesc.setAttribute("rdf:nodeID", "A0");

	    Element changeLogType = doc.createElement("rdf:type");
	    changeLogType.setAttribute("rdf:resource",
	            "http://open-services.net/ns/core/trs#ChangeLog");

	    changeLogDesc.appendChild(changeLogType);
	    rdfRoot.appendChild(changeLogDesc);
	    
	    //Changelog for Modification
	   
	    Element ModchangeLogType = doc.createElement("trs:change");
	    ModchangeLogType.setAttribute("rdf:resource", baseUrl+"/services/process/acclist#10001");
	    changeLogDesc.appendChild(ModchangeLogType);
	  

	    // 5. TRS change events
	    for (int i = 0; i < projects.size(); i++) {
	        String project = projects.get(i);
	        String eventUri = baseUrl + "/services/jira/serviceProviders/"+project+"/process#" + project;

	        
	        //{applicationType}/serviceProviders/{serviceProviderId}/resources
	        
	        // trs:change reference
	        Element change = doc.createElement("trs:change");
	        change.setAttribute("rdf:resource",  baseUrl + "/services/jira/serviceProviders/"+project+"/process#" + project);
	        changeLogDesc.appendChild(change);
	        

	        // Event description
	        Element eventDesc = doc.createElement("rdf:Description");
	        eventDesc.setAttribute("rdf:about", eventUri);

	        Element eventType = doc.createElement("rdf:type");
	        eventType.setAttribute("rdf:resource",
	                "http://open-services.net/ns/core/trs#Creation");

	        Element changed = doc.createElement("trs:changed");
	        changed.setAttribute("rdf:resource",
	        		baseUrl + "/services/jira/serviceProviders/"+project+"/process");

	        Element order = doc.createElement("trs:order");
	        order.setAttribute("rdf:datatype",
	                "http://www.w3.org/2001/XMLSchema#integer");
	        order.setTextContent(String.valueOf(i));

	        eventDesc.appendChild(eventType);
	        eventDesc.appendChild(changed);
	        eventDesc.appendChild(order);

	        rdfRoot.appendChild(eventDesc);
	    }

	    // 6. Write directly to response
	    response.setContentType("application/rdf+xml");
	    response.setCharacterEncoding("UTF-8");

	    TransformerFactory tf = TransformerFactory.newInstance();
	    Transformer transformer = tf.newTransformer();
	    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
	    transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

	    transformer.transform(
	            new DOMSource(doc),
	            new StreamResult(response.getOutputStream())
	    );

	    response.getOutputStream().flush();
	}


	@GET
	@Path("/acclist")
	@Produces("application/rdf+xml")
	public void getAccessContextList() throws IOException, JSONException {

	    String baseUrl = AdapterManager.getContextUrl(request);

	
	    List<String> projectIds = getProjectIds();

	    StringBuilder rdf = new StringBuilder();

	    rdf.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
	       .append("<rdf:RDF\n")
	       .append(" xmlns:rdf=\"http://www.w3.org/1999/02/22-rdf-syntax-ns#\"\n")
	       .append(" xmlns:dcterms=\"http://purl.org/dc/terms/\"\n")
	       .append(" xmlns:ldp=\"http://www.w3.org/ns/ldp#\"\n")
	       .append(" xmlns:rdfs=\"http://www.w3.org/2000/01/rdf-schema#\"\n")
	       .append(" xmlns:foaf=\"http://xmlns.com/foaf/0.1/\"\n")
	       .append(" xmlns:acc=\"http://open-services.net/ns/core/acc#\">\n");


	    for (String projectId : projectIds) {
	        rdf.append("  <rdf:Description rdf:about=\"")
	           .append(baseUrl).append("/services/process/acclist#")
	           .append(projectId).append("\">\n")
	           .append("    <dcterms:description rdf:parseType=\"Literal\"></dcterms:description>\n")
	           .append("    <dcterms:title rdf:parseType=\"Literal\">")
	           .append("Project ").append(projectId)
	           .append("</dcterms:title>\n")
	           .append("    <rdf:type rdf:resource=\"http://open-services.net/ns/core/acc#AccessContext\"/>\n")
	           .append("  </rdf:Description>\n");
	    }

	 
	    rdf.append("  <rdf:Description rdf:about=\"")
	       .append(baseUrl).append("/services/process/acclist\">\n")
	       .append("    <rdf:type rdf:resource=\"http://www.w3.org/ns/ldp#Container\"/>\n");

	    for (String projectId : projectIds) {
	        rdf.append("    <ldp:member rdf:resource=\"")
	           .append(baseUrl).append("/services/process/acclist#")
	           .append(projectId).append("\"/>\n");
	    }

	    rdf.append("    <rdf:type rdf:resource=\"http://open-services.net/ns/core/acc#AccessContextList\"/>\n")
	       .append("  </rdf:Description>\n")
	       .append("</rdf:RDF>");

	    response.setContentType("application/rdf+xml");
	    response.setCharacterEncoding("UTF-8");
	    response.getWriter().write(rdf.toString());
	    response.getWriter().flush();
	}


	
	
	
    
    private static void removeWhitespaceNodes(Element element) {
        NodeList children = element.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            if (children.item(i).getNodeType() == Node.TEXT_NODE &&
                children.item(i).getTextContent().trim().isEmpty()) {
                element.removeChild(children.item(i));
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
