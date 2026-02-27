package com.mgen.oslc.servlets;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import com.mgen.oslc.manager.AdapterManager;

public class MgenServletContextListener implements ServletContextListener {

//    private static final String DEFAULT_BASE = "http://localhost:78978987";
//    private static String PROPERTY_BASE = "";
    // private static String basePathContextUrl = "";
    // private static final Logger logger = Logger.getLogger(MgenServletContextListener.class.getName());

    // private static String servletName = "JAX-RS Servlet";

    public MgenServletContextListener() {
        super();
    }

    // static {
    //     Properties props = new Properties();
    //     try {
    //         props.load(AdapterManager.class.getResourceAsStream("/config.properties"));
    //        basePathContextUrl= props.getProperty("basePathUrl");
    //     } catch (IOException e) {
    //         e.printStackTrace();
    //     }
    // }

    @Override
    public void contextInitialized(final ServletContextEvent servletContextEvent) {
//        logger.info("ServletListener:contextInitialized::");
//        String baseUrl = basePathContextUrl;
//        String servletUrlPattern = "services/";
//        try {
//            servletUrlPattern = getServletUrlPattern(servletContextEvent);
//        } catch (Exception e1) {
//            logger.log(Level.SEVERE, "servletListner encountered problems identifying the servlet URL pattern." + e1);
//        }
//        try {
//            OSLC4JUtils.setPublicURI(baseUrl);
//            OSLC4JUtils.setServletPath(servletUrlPattern);
//        } catch (MalformedURLException e) {
//            logger.log(Level.SEVERE, "servletListner encountered MalformedURLException.", e);
//        } catch (IllegalArgumentException e) {
//            logger.log(Level.SEVERE, "servletListner encountered IllegalArgumentException.", e);
//        }
//        logger.log(Level.INFO, "servletListner contextInitialized.");
//        logger.info("ServletListener::contextInitialized::" + baseUrl + " :servletUrlPattern:: " + servletUrlPattern);
//        AdapterManager.contextInitializeServletListener(servletContextEvent);
    }

    @Override
    public void contextDestroyed(ServletContextEvent servletContextEvent) {
        AdapterManager.contextDestroyServletListener(servletContextEvent);
    }

//    private static String servletContextParameterName(String parameter) {
//        return String.format("%s.%s", MgenServletContextListener.class.getPackage().getName(), parameter);
//    }
    /**
     * generate base path from baseurl of paacs.properties file (PROPERTY_BASE,
     * DEFAULT_BASE)
     *
     * @param servletContextEvent
     * @return
     */
//    private static String generateBasePath(final ServletContextEvent servletContextEvent) {
//        final ServletContext servletContext = servletContextEvent.getServletContext();
//        String base = getInitParameterOrDefault(servletContext, PROPERTY_BASE, DEFAULT_BASE);
//        return base + servletContext.getContextPath();
//    }
//    private static String getInitParameterOrDefault(ServletContext context, String propertyName, String defaultValue) {
//        String base = context.getInitParameter(propertyName);
//        logger.info("ServletListener:getInitParameterOrDefault::" + base);
//        if (base == null || base.trim().isEmpty()) {
//            base = defaultValue;
//        }
//        return base;
//    }
    /**
     * finding the servlet mapping for the JAX-RS Servlet
     *
     * @param servletContextEvent ServletContextEvent
     * @return
     * @throws Exception
     */
//    private static String getServletUrlPattern(final ServletContextEvent servletContextEvent) throws Exception {
//        final ServletContext servletContext = servletContextEvent.getServletContext();
//
//        ServletRegistration servletRegistration = servletContext.getServletRegistration(servletName);
//        if (servletRegistration == null) {
//            throw new NoSuchElementException("no servlet with name \"" + servletName + "\" is found.");
//        }
//        java.util.Collection<java.lang.String> mappings = servletRegistration.getMappings();
//        if (mappings.size() != 1) {
//            throw new NoSuchElementException(
//                    "unable to identify servlet mappings for servlet with name \"" + servletName + "\".");
//        }
//
//        String mapping = (String) mappings.toArray()[0];
//        logger.info("Servlet Listener: Mapping:::" + mapping);
//        if (mapping.endsWith("*")) {
//            mapping = mapping.substring(0, mapping.length() - 1);
//        }
//        return mapping;
//    }

}
