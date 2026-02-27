package com.mgen.oslc.servlets;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.apache.wink.json4j.JSONArray;
import org.apache.wink.json4j.JSONException;
import org.apache.wink.json4j.JSONObject;
import org.eclipse.lyo.oslc4j.core.OSLC4JUtils;
import org.eclipse.lyo.server.oauth.consumerstore.FileSystemConsumerStore;
import org.eclipse.lyo.server.oauth.core.Application;
import org.eclipse.lyo.server.oauth.core.AuthenticationException;
import org.eclipse.lyo.server.oauth.core.OAuthConfiguration;
import org.eclipse.lyo.server.oauth.core.OAuthRequest;
import org.eclipse.lyo.server.oauth.core.token.LRUCache;
import org.eclipse.lyo.server.oauth.core.token.SimpleTokenStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.mgen.oslc.manager.AdapterManager;
import com.mgen.oslc.resources.Credentials;
import com.mgen.oslc.services.ERMApiService;
import com.mgen.oslc.utils.Encryptor;
import com.mgen.oslc.utils.LicenseModel;

import net.oauth.OAuthProblemException;

public class CredentialsFilter implements Filter {
	private final Logger log = LoggerFactory.getLogger(CredentialsFilter.class);
	public static final String CREDENTIALS_ATTRIBUTE = "com.mgen.rm.manager.Credentials";
	private static LRUCache<String, Credentials> keyToConnectorCache = new LRUCache<>(200);
	private final String NAME = "MgenCredentialsFilter";

	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
			throws IOException, ServletException {
//		try {
//			LicenseModel license = getLicenseModel();
//			String licenseMac = license.getMac().toUpperCase().replace("-", ":");
//
//			if (!validateMac(licenseMac)) {
//				respondWithError(servletResponse, "Invalid license. Please contact your administrator.");
//				return;
//			}
//
//			if (LocalDate.now().isAfter(license.getLocalDate())) {
//				respondWithError(servletResponse, "License expired. Please contact your administrator.");
//				return;
//			}
//
//			List<String> encryptedLicensedUsers = Mapping.getLicensedUsers();
//			Set<String> licensedUsers = new HashSet<>();
//			for (int i = 0; i < encryptedLicensedUsers.size(); i++) {
//				licensedUsers.add(encryptedLicensedUsers.get(i));
//			}
//			String ibmUserId = servletRequest.getParameter("ibmUser");
//			String encryptedCredentials = servletRequest.getParameter("credentials");
//			if (encryptedCredentials != null) {
//				JSONObject credentials = new JSONObject(Encryptor.decrypt(encryptedCredentials));
//				String userId = credentials.getString("username");
//				try {
//					HttpResponse userDetails = ERMApiService.getDetails(
//							getProperty("jazzHost") + "/jts/users/" + userId, encryptedCredentials, null, null);
//					String response = EntityUtils.toString(userDetails.getEntity());
//					DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
//					factory.setNamespaceAware(true);
//					DocumentBuilder builder = factory.newDocumentBuilder();
//					Document doc = builder.parse(new ByteArrayInputStream(response.getBytes()));
//					ibmUserId = doc.getElementsByTagNameNS("http://xmlns.com/foaf/0.1/", "name").item(0).getTextContent();
//				} catch (Exception e) {
//					ibmUserId = userId;
//				}
//			}
//
//			if (ibmUserId != null) {
//				boolean check = licensedUsers.contains(ibmUserId);
//				if (!check) {
//					respondWithError(servletResponse, "User doesnot have license. Please contact your administrator.");
//					return;
//				}
//			}
//
//		} catch (Exception e) {
//			System.out.println("Exception in Licensing.");
//			e.printStackTrace();
//			respondWithError(servletResponse, "License not found. Please contact your administrator.");
//			return;
//		}

		chain.doFilter(servletRequest, servletResponse);
	}

	private void respondWithError(ServletResponse response, String message) throws IOException {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"error\": \"" + message + "\"}");
		((javax.servlet.http.HttpServletResponse) response).setStatus(401);
	}

	private boolean isUserLicensed(int userId, JSONArray licensedUsers) {
		for (int i = 0; i < licensedUsers.length(); i++) {
			try {
				if (licensedUsers.getInt(i) == userId) {
					return true;
				}
			} catch (JSONException e) {

			}
		}
		return false;
	}

	public static boolean validateMac(String licenseMac) {
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

			while (interfaces.hasMoreElements()) {
				NetworkInterface ni = interfaces.nextElement();

				if (ni == null || !ni.isUp() || ni.isLoopback()) {
					continue;
				}

				byte[] mac = ni.getHardwareAddress();
				if (mac != null) {
					StringBuilder sb = new StringBuilder();
					for (int i = 0; i < mac.length; i++) {
						sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
					}
					String macId = sb.toString();
					if(macId.equals(licenseMac)) {
						return true;
					}
				}
			}
		} catch (Exception e) {
			LoggerFactory.getLogger(CredentialsFilter.class).error("Error retrieving MAC address", e);
		}

		return false;
	}

	public static LicenseModel getLicenseModel() {
		try {
			String content = new String(Files.readAllBytes(Paths.get("License.dat")));
			String decryptedContent = Encryptor.decrypt(content);
			JSONObject jsonContent = new JSONObject(decryptedContent);
			LocalDate date = LocalDate.parse(jsonContent.getString("Date"));
			String mac = jsonContent.getString("mac");
			int number = Integer.parseInt(jsonContent.getString("number"));
			return new LicenseModel(date, mac, number);
		} catch (Exception e) {
			LoggerFactory.getLogger(CredentialsFilter.class).error("Failed to read license file", e);
		}
		return null;
	}

	private static String getProperty(String propName) {
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			return props.getProperty(propName);
		} catch (IOException e) {
			return null;
		}
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		OAuthConfiguration config = OAuthConfiguration.getInstance();

		config.setApplication(new Application() {
			@Override
			public void login(HttpServletRequest request, String id, String password) throws AuthenticationException {
				log.info("login(): ID: {} Password: {}", id, password);
			}

			@Override
			public String getName() {
				return NAME;
			}

			@Override
			public boolean isAdminSession(HttpServletRequest request) {
				return true;
			}

			@Override
			public String getRealm(HttpServletRequest request) {
				log.info("AdapterConstants.REALM::{}", AdapterManager.REALM);
				return AdapterManager.REALM;
			}

			@Override
			public boolean isAuthenticated(HttpServletRequest request) {
				return true;
			}
		});

		config.setTokenStrategy(new SimpleTokenStrategy() {
			@Override
			public void markRequestTokenAuthorized(HttpServletRequest httpRequest, String requestToken)
					throws OAuthProblemException {
				keyToConnectorCache.put(requestToken, (Credentials) httpRequest.getAttribute(CREDENTIALS_ATTRIBUTE));
				super.markRequestTokenAuthorized(httpRequest, requestToken);
			}

			@Override
			public void generateAccessToken(OAuthRequest oAuthRequest) throws OAuthProblemException, IOException {
				String requestToken = oAuthRequest.getMessage().getToken();
				Credentials bc = keyToConnectorCache.remove(requestToken);
				super.generateAccessToken(oAuthRequest);
				keyToConnectorCache.put(oAuthRequest.getAccessor().accessToken, bc);
			}
		});

		try {
			FileSystemConsumerStore consumerStore = new FileSystemConsumerStore("MgenOAuthStore.xml");
			log.info("OAuth Consumer Store initialized");
			config.setConsumerStore(consumerStore);
		} catch (Throwable t) {
			log.error("Error initializing the OAuth consumer store", t);
		}
	}
}
