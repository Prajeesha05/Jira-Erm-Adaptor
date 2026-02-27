package com.mgen.oslc.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.mgen.oslc.services.ERMApiService;
import com.mgen.oslc.services.LinksService;

public class AppScheduler {

	private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

	private static final Properties props = new Properties();
	private static final String JAZZ_HOST;
	private static final String IBM_CRED;

	static {
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			JAZZ_HOST = props.getProperty("jazzHost");
			IBM_CRED = props.getProperty("ibmCredentials");
		} catch (IOException e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}

	public static void start() {
		scheduler.scheduleAtFixedRate(() -> {
			try {
				runTask();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}, 0, 2, TimeUnit.MINUTES);
	}

	private static void runTask() {
		System.out.println("Background task running");
		List<LinkModel> allLinks = LinksService.getAllLinks();
		System.out.println("All Links are");
		System.out.println(allLinks);
		for (LinkModel link : allLinks) {
			System.out.println(link);
			System.out.println(link.getType());
			System.out.println(link.getComponent());
			System.out.println(link.getOslcConfig());
			String ibmCredentails = IBM_CRED;
			try {
				System.out.println("Schedular try block..");
				String url = JAZZ_HOST + "/rm/linksCache?sourceURL=" + link.getSource() + "&targetURL=" + link.getTarget()
				+ "&typeURL=" + URLEncoder.encode(link.getType(),"UTF-8") + "&action=create";
				ERMApiService.postRequest(url, "", ibmCredentails, link.getComponent(), link.getOslcConfig());
			} catch (Exception e) {
				System.out.println(e.getMessage());
				e.printStackTrace();
			}
		}
	}

	public static void stop() {
		scheduler.shutdown();
	}
}
