package com.mgen.oslc.resources;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConnectionHelper {

    private static final Logger log = LoggerFactory.getLogger(ConnectionHelper.class);
    private static final ThreadLocal<StringBuilder> tokenCookies = new ThreadLocal<>();

    private static final ThreadLocal<Long> timeStamp = new ThreadLocal<>();

//    private static final ThreadLocal<Credentials> credentials = new ThreadLocal<Credentials>();

    private static final int FIFTEEN_MINUTES = 15 * 60 * 1000;

    public static final String QUERY_REQUIREMENTS = "";


    public static final String SELECTOR_REQUIREMENTS = "";


    public static final String COMPOSITEKEY_URI_REQUIREMENTS = "";



    private ConnectionHelper() {

    }

    public static long getTimeStamp() {
        long timeStampTemp = 0;
        if (timeStamp.get() != null) {
            timeStampTemp = timeStamp.get().longValue();
        }
        return timeStampTemp;
    }

    public static void setTimeStamp(long timestamp) {
        timeStamp.set(Long.valueOf(timestamp));
    }

    /**
     * getting the source connection
     *
     * @return sourceConnection Connection
     */
    public static StringBuilder getTokenCookies() {

        return tokenCookies.get();
    }

    public static void setTokenCookies(StringBuilder cookies) {
        tokenCookies.set(cookies);
        setTimeStamp(System.currentTimeMillis());
    }

    /**
     * if searchTimestamp less than 15 min means we need to reconnect for fetching the Cookies Information
     *
     * @param searchTimestamp
     *            long
     * @return timestampCheck boolean
     */
    public static boolean validateTimestamp(long searchTimestamp) {
        long fifteenAgo = System.currentTimeMillis() - FIFTEEN_MINUTES;
        boolean timestampCheck = true;
        if (searchTimestamp < fifteenAgo) {
            log.info("searchTimestamp is older than 15 minutes");
            timestampCheck = false;
        }
        return timestampCheck;
    }

}
