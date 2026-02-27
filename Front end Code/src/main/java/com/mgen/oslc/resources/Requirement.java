//package com.mgen.oslc.resources;
//
//import java.net.URI;
//import java.net.URISyntaxException;
//import java.util.HashMap;
//import java.util.Map;
//
//import javax.servlet.http.HttpServletRequest;
//import javax.ws.rs.core.UriBuilder;
//
//import org.eclipse.lyo.oslc4j.core.OSLC4JUtils;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcName;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcNamespace;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcOccurs;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcPropertyDefinition;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcReadOnly;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcResourceShape;
//import org.eclipse.lyo.oslc4j.core.annotation.OslcValueType;
//import org.eclipse.lyo.oslc4j.core.exception.OslcCoreApplicationException;
//import org.eclipse.lyo.oslc4j.core.model.AbstractResource;
//import org.eclipse.lyo.oslc4j.core.model.Link;
//import org.eclipse.lyo.oslc4j.core.model.Occurs;
//import org.eclipse.lyo.oslc4j.core.model.OslcConstants;
//import org.eclipse.lyo.oslc4j.core.model.ResourceShape;
//import org.eclipse.lyo.oslc4j.core.model.ResourceShapeFactory;
//import org.eclipse.lyo.oslc4j.core.model.ValueType;
//
//@OslcNamespace(Oslc_rmDomainConstants.REQUIREMENT_NAMESPACE)
//@OslcName(Oslc_rmDomainConstants.REQUIREMENT_LOCALNAME)
//@OslcResourceShape(title = "Requirement Shape", describes = Oslc_rmDomainConstants.REQUIREMENT_TYPE)
//public class Requirement extends AbstractResource implements IRequirement {
//    private String title;
//    private String description;
//    private String priority;
//
//    public Requirement() throws URISyntaxException {
//        super();
//    }
//
//    public Requirement(final URI about) throws URISyntaxException {
//        super(about);
//    }
//
//    /**
//     * @deprecated Use the methods in class {@link com.daimler.rm.RMToolResourcesFactory} instead.
//     */
//    @Deprecated
//    public Requirement(final String requirementId) throws URISyntaxException {
//        this(constructURI(requirementId));
//    }
//
//    /**
//     * @deprecated Use the methods in class {@link com.daimler.rm.RMToolResourcesFactory} instead.
//     */
//    @Deprecated
//    public static URI constructURI(final String requirementId) {
//        String basePath = OSLC4JUtils.getServletURI();
//        Map<String, Object> pathParameters = new HashMap<String, Object>();
//        pathParameters.put("requirementId", requirementId);
//        String instanceURI = "requirements/{requirementId}";
//        final UriBuilder builder = UriBuilder.fromUri(basePath);
//        return builder.path(instanceURI).buildFromMap(pathParameters);
//    }
//
//    /**
//     * @deprecated Use the methods in class {@link com.daimler.rm.RMToolResourcesFactory} instead.
//     */
//    @Deprecated
//    public static Link constructLink(final String requirementId, final String label) {
//        return new Link(constructURI(requirementId), label);
//    }
//
//    /**
//     * @deprecated Use the methods in class {@link com.daimler.rm.RMToolResourcesFactory} instead.
//     */
//    @Deprecated
//    public static Link constructLink(final String requirementId) {
//        return new Link(constructURI(requirementId));
//    }
//
//    public static ResourceShape createResourceShape() throws OslcCoreApplicationException, URISyntaxException {
//        return ResourceShapeFactory.createResourceShape(OSLC4JUtils.getServletURI(), OslcConstants.PATH_RESOURCE_SHAPES,
//                Oslc_rmDomainConstants.REQUIREMENT_PATH, Requirement.class);
//    }
//
//    public String toString() {
//        return toString(false);
//    }
//
//    public String toString(boolean asLocalResource) {
//        String result = "";
//        if (asLocalResource) {
//            result = result
//                    + "{a Local Requirement Resource} - update Requirement.toString() to present resource as desired.";
//        } else {
//            result = getAbout().toString();
//        }
//        return result;
//    }
//
//    public String toHtml() {
//        return toHtml(false);
//    }
//
//    public String toHtml(boolean asLocalResource) {
//        String result = "";
//        if (asLocalResource) {
//            result = toString(true);
//        } else {
//            result = "<a href=\"" + getAbout() + "\" class=\"oslc-resource-link\">" + toString() + "</a>";
//        }
//        return result;
//    }
//
//    @OslcName("title")
//    @OslcPropertyDefinition(DctermsDomainConstants.DUBLIN_CORE_NAMSPACE + "title")
//    @OslcOccurs(Occurs.ExactlyOne)
//    @OslcValueType(ValueType.String)
//    @OslcReadOnly(false)
//    public String getTitle() {
//        return title;
//    }
//
//    @OslcName("description")
//    @OslcPropertyDefinition(DctermsDomainConstants.DUBLIN_CORE_NAMSPACE + "description")
//    @OslcOccurs(Occurs.ExactlyOne)
//    @OslcValueType(ValueType.String)
//    @OslcReadOnly(false)
//    public String getDescription() {
//        return description;
//    }
//
//    @OslcName("priority")
//    @OslcPropertyDefinition(DctermsDomainConstants.DUBLIN_CORE_NAMSPACE + "priority")
//    @OslcOccurs(Occurs.ExactlyOne)
//    @OslcValueType(ValueType.String)
//    @OslcReadOnly(false)
//    public String getPriority() {
//        return priority;
//    }
//
//    public void setTitle(final String title) {
//        this.title = title;
//    }
//
//    public void setDescription(final String description) {
//        this.description = description;
//    }
//
//    public void setPriority(final String priority) {
//        this.priority = priority;
//    }
//
//    static public String titleToHtmlForCreation(final HttpServletRequest httpServletRequest) {
//        String s = "";
//        s = s + "<label style=\"float:left; width:100px \" for=\"title\">Title: </LABEL>";
//        s = s + "<input style=\"float:left\" name=\"title\" type=\"text\" style=\"width: 400px\" id=\"title\" >";
//        return s;
//    }
//
//    static public String descriptionToHtmlForCreation(final HttpServletRequest httpServletRequest) {
//        String s = "";
//        s = s + "<label style=\"float:left; width:100px\" for=\"description\">Description: </LABEL>";
//        s = s + "<input style=\"float:left\" name=\"description\" type=\"text\" style=\"width: 400px\" id=\"description\" >";
//        return s;
//    }
//
//    static public String priorityToHtmlForCreation(final HttpServletRequest httpServletRequest) {
//        String s = "";
//        s = s + "<label style=\"float:left; width:100px\" for=\"priority\">Priority: </LABEL>";
//        s = s + "<input style=\"float:left\" name=\"priority\" type=\"text\" style=\"width: 400px\" id=\"priority\" >";
//        return s;
//    }
//
//    public String titleToHtml() {
//        String s = "";
//        try {
//            if (title == null) {
//                s = s + "<em>null</em>";
//            } else {
//                s = s + title.toString();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return s;
//    }
//
//    public String descriptionToHtml() {
//        String s = "";
//        try {
//            if (description == null) {
//                s = s + "<em>null</em>";
//            } else {
//                s = s + description.toString();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return s;
//    }
//
//    public String priorityToHtml() {
//        String s = "";
//        try {
//            if (priority == null) {
//                s = s + "<em>null</em>";
//            } else {
//                s = s + priority.toString();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return s;
//    }
//
//	@Override
//	public String getIdentifier() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	@Override
//	public void setIdentifier(String identifier) {
//		// TODO Auto-generated method stub
//
//	}
//
//}
