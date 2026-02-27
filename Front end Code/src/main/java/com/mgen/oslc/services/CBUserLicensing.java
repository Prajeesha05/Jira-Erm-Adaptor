package com.mgen.oslc.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Properties;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Response;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestBody;

import com.mgen.oslc.utils.Encryptor;

@Path("/license-mapping")
public class CBUserLicensing {

	private static final Logger log = LoggerFactory.getLogger(CBUserLicensing.class);

	public static String getCbHost() {
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			return props.getProperty("cbHost");
		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to load configuration properties: " + e.getMessage());
		}
	}
	
	@POST
	@Path("/login")
	public Response login(@RequestBody String body) throws Exception {
		JSONObject credentials = new JSONObject(body);
		String username = credentials.getString("user");
		String password = credentials.getString("password");
		String encryptedCredentials = Encryptor.encrypt(username + ":" + password);
		Object response = makeHttpGetCall(getCbHost() + "/rest/project/schema", null, encryptedCredentials);
		if (response == null) {
			return Response.status(401).entity("Invalid Credentials.").build();
		}
		return Response.ok(encryptedCredentials).build();
	}
	

	@GET
	@Path("/get-all-users")
	public Response getUserDetails(@QueryParam("cbCredentials") String credentials) {
		String endpoint = getCbHost() + "/rest/users";
		JSONArray response = (JSONArray) makeHttpGetCall(endpoint, null, credentials);
		return Response.ok(response.toString()).build();
	}

	public static Object makeHttpGetCall(String endpoint, String nestedKey, String credentials) {
		try {

			String AUTH = Encryptor.decrypt(credentials);
			String AUTH_HEADER = "Basic " + Base64.getEncoder().encodeToString(AUTH.getBytes(StandardCharsets.UTF_8));

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());

			HttpURLConnection connection = (HttpURLConnection) new URI(endpoint).toURL().openConnection();
			connection.setRequestMethod("GET");

			connection.setRequestProperty("Authorization", AUTH_HEADER);

			int responseCode = connection.getResponseCode();

			if (responseCode == 200) {
				String response = readResponse(connection);
				connection.disconnect();
				if (response.trim().startsWith("{")) {
					JSONObject responseObject = new JSONObject(response);
					return nestedKey != null ? responseObject.getJSONArray(nestedKey) : responseObject;
				} else {
					JSONArray responseArray = new JSONArray(response);
					return responseArray;
				}

			}

			connection.disconnect();
		} catch (Exception e) {
			log.error("Error during HTTP GET call", e);
		}
		return null;
	}

	private static String readResponse(HttpURLConnection connection) throws IOException {
		try (BufferedReader in = new BufferedReader(
				new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
			StringBuilder content = new StringBuilder();
			String line;
			while ((line = in.readLine()) != null) {
				content.append(line);
			}
			return content.toString();
		}
	}

	private static HostnameVerifier allHostsValid() throws Exception {
		TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
			@Override
			public X509Certificate[] getAcceptedIssuers() {
				return null;
			}

			@Override
			public void checkClientTrusted(X509Certificate[] certs, String authType) {
			}

			@Override
			public void checkServerTrusted(X509Certificate[] certs, String authType) {
			}
		} };

		SSLContext sc = SSLContext.getInstance("TLSv1.2");
		sc.init(null, trustAllCerts, new java.security.SecureRandom());
		HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

		return (hostname, session) -> true;
	}
}
