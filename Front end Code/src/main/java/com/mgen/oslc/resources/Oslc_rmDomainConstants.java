package com.mgen.oslc.resources;

public interface Oslc_rmDomainConstants {
    public static String REQUIREMENTS_MANAGEMENT_DOMAIN = "http://open-services.net/ns/rm#";
    public static String REQUIREMENTS_MANAGEMENT_NAMSPACE = "http://open-services.net/ns/rm#";
    public static String REQUIREMENTS_MANAGEMENT_NAMSPACE_PREFIX = "oslc_rm";
    public static String REQUIREMENTS_MANAGEMENT_LINK_VALIDITY = "http://open-services.net/ns/link-validity#";

    public static String ITEMS_MANAGEMENT_NAMSPACE_PREFIX = "oslc_cm";

    public static String TESTS_MANAGEMENT_NAMSPACE_PREFIX = "oslc_qm";


    public static String REQUIREMENT_PATH = "requirement";
    public static String REQUIREMENT_NAMESPACE = REQUIREMENTS_MANAGEMENT_NAMSPACE;
    public static String[] REQUIREMENT_LOCALNAME = {"Requirement"};
    public static String TEST_NAMESPACE = "http://open-services.net/ns/qm#";
    public static String[] TEST_LOCALNAME = {"TestCase","TestExecutionRecord","TestPlan","TestResult","TestScript"};
    public static String ITEM_NAMESPACE = "http://open-services.net/ns/cm#";
    public static String[] ITEM_LOCALNAME = {"ChangeRequest","defect","task","planItem"};
    public static String REQUIREMENT_TYPE = REQUIREMENT_NAMESPACE + REQUIREMENT_LOCALNAME;
    public static String TEST_TYPE = TEST_NAMESPACE + TEST_LOCALNAME;
    public static String ITEM_TYPE = ITEM_NAMESPACE + ITEM_LOCALNAME;

    public static String TEST_PATH = "test";
    public static String ITEM_PATH = "item";

}