package com.mgen.oslc.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.SSLContext;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.auth.InvalidCredentialsException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JTSAuth {

	private static final Logger log = LoggerFactory.getLogger(JTSAuth.class);

	private static final String FORM_AUTH_HEADER = "X-com-ibm-team-repository-web-auth-msg";
	private static final String FORM_AUTH_REQUIRED_MSG = "authrequired";
	private static final String FORM_AUTH_FAILED_MSG = "authfailed";
	private static final String FORM_AUTH_FAILED_URI = "/auth/authfailed";
//	public static BasicCookieStore cookieStore = new BasicCookieStore();

	private static CloseableHttpClient httpClient = null;

	public static HttpClient getHttpClient() throws IOException {
		if (httpClient == null) {
			httpClient = createHttpClient();
		}
		return httpClient;
	}

	private static CloseableHttpClient createHttpClient() throws IOException {
		try {
			SSLContext sslContext = new SSLContextBuilder()
					.loadTrustMaterial(null, (TrustStrategy) (chain, authType) -> true).build();

			SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(sslContext,
					NoopHostnameVerifier.INSTANCE);

			return HttpClients.custom().setSSLSocketFactory(sslSocketFactory).build();
		} catch (NoSuchAlgorithmException | KeyManagementException | KeyStoreException e) {
			throw new IOException("Failed to create HTTP client with SSL support", e);
		}
	}

	public static void printResponseBody(HttpResponse response) throws IOException {
		HttpEntity entity = response.getEntity();
		if (entity == null) {
			return;
		}

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(entity.getContent()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				System.out.println(line);
			}
		}
	}

	public static void printResponseHeaders(HttpResponse response) {
		Header[] headers = response.getAllHeaders();
		for (Header header : headers) {
			System.out.println("\t- " + header.getName() + ": " + header.getValue());
		}
	}

	public static HttpResponse sendGetForSecureDocument(String serverURI, HttpGet request, String login,
			String password, HttpClient httpClient, String jtsURI, RequestConfig config)
			throws IOException, InvalidCredentialsException {

		HttpResponse documentResponse = httpClient.execute(request);
		boolean loginWasRequired = doRRCOAuth(documentResponse, login, password, httpClient, jtsURI, config);

		if (loginWasRequired) {
			try {
				HttpGet documentGet2 = (HttpGet) request.clone();
				return httpClient.execute(documentGet2);
			} catch (CloneNotSupportedException e) {
				throw new IOException("Failed to clone request", e);
			}
		}
		return documentResponse;
	}

//	public static HttpResponse sendPostForSecureDocument(String serverURI, HttpPost post, String login, String password,
//			HttpClient httpClient, String jtsURI, RequestConfig config) throws InvalidCredentialsException, IOException {
//		return sendPostForSecureDocument(serverURI, post, login, password, httpClient, 200, jtsURI, config);
//	}

	public static HttpResponse sendPostForSecureDocument(String serverURI, HttpPost post, String login, String password,
			HttpClient httpClient, String jtsURI, RequestConfig config) throws InvalidCredentialsException, IOException {

		HttpResponse documentResponse = httpClient.execute(post);
		boolean loginWasRequired = doRRCOAuth(documentResponse, login, password, httpClient, jtsURI, config);

		if (loginWasRequired) {
			try {
				HttpPost documentGet2 = (HttpPost) post.clone();
				return httpClient.execute(documentGet2);
			} catch (CloneNotSupportedException e) {
				throw new IOException("Failed to clone request", e);
			}
		}
		return documentResponse;
	}

//	public static HttpResponse sendDeleteForSecureDocument(String serverURI, HttpDelete delete, String login,
//			String password, HttpClient httpClient, String jtsURI, RequestConfig config) {
//		return sendDeleteForSecureDocument(serverURI, delete, login, password, httpClient, 200, jtsURI, config);
//	}

	public static HttpResponse sendDeleteForSecureDocument(String serverURI, HttpDelete delete, String login,
			String password, HttpClient httpClient, String jtsURI, RequestConfig config) throws ClientProtocolException, IOException, InvalidCredentialsException
			 {

		HttpResponse documentResponse = httpClient.execute(delete);
		boolean loginWasRequired = doRRCOAuth(documentResponse, login, password, httpClient, jtsURI, config);

		if (loginWasRequired) {
			try {
				HttpDelete documentGet2 = (HttpDelete) delete.clone();
				return httpClient.execute(documentGet2);
			} catch (CloneNotSupportedException e) {
				throw new IOException("Failed to clone request", e);
			}
		}
		return documentResponse;
	}

	public static HttpResponse sendPutForSecureDocument(String serverURI, HttpPut put, String login, String password,
			HttpClient httpClient, String jtsURI, RequestConfig config) throws ClientProtocolException, IOException, InvalidCredentialsException {

		HttpResponse documentResponse = httpClient.execute(put);
		boolean loginWasRequired = doRRCOAuth(documentResponse, login, password, httpClient, jtsURI, config);

		if (loginWasRequired) {
			try {
				HttpPut documentGet2 = (HttpPut) put.clone();
				return httpClient.execute(documentGet2);
			} catch (CloneNotSupportedException e) {
				throw new IOException("Failed to clone request", e);
			}
		}
		return documentResponse;
	}

	private static boolean doRRCOAuth(HttpResponse documentResponse, String login, String password,
			HttpClient httpClient, String jtsURI, RequestConfig config)
			throws IOException, InvalidCredentialsException {
		int statusCode = documentResponse.getStatusLine().getStatusCode();
		if (statusCode == 200 || statusCode == 401 || statusCode == 302) {
			Header header = documentResponse.getFirstHeader(FORM_AUTH_HEADER);

			if (header != null && header.getValue().equals(FORM_AUTH_REQUIRED_MSG)) {
				documentResponse.getEntity().getContent().close();
				return performAuthentication(login, password, httpClient, jtsURI, config);
			} else if (statusCode == 401) {
				documentResponse.getEntity().getContent().close();
				return performAuthentication(login, password, httpClient, jtsURI, config);
			}
		} else if (statusCode == 403) {
			throw new InvalidCredentialsException();
		}
		return false;
	}

	private static boolean performAuthentication(String login, String password, HttpClient httpClient, String jtsURI,
			RequestConfig config) throws IOException, InvalidCredentialsException {
		HttpPost formPost = new HttpPost(jtsURI + "/jts/j_security_check");
		List<NameValuePair> nvps = new ArrayList<>();
		nvps.add(new BasicNameValuePair("j_username", login));
		nvps.add(new BasicNameValuePair("j_password", password));
		formPost.setEntity(new UrlEncodedFormEntity(nvps));
		formPost.setConfig(config);

		HttpResponse formResponse = httpClient.execute(formPost);
		formResponse.getEntity().getContent().close();

		int formSc = formResponse.getStatusLine().getStatusCode();
		if (formSc == 200 || formSc == 302) {
			Header header = formResponse.getFirstHeader(FORM_AUTH_HEADER);
			String redirectURI = formResponse.getFirstHeader("Location").getValue();
			if ((header != null) && (header.getValue().equals(FORM_AUTH_FAILED_MSG))) {
				throw new InvalidCredentialsException("Authentication failed");
			} else if (formSc == 302 && redirectURI.contains(FORM_AUTH_FAILED_URI)) {
				throw new InvalidCredentialsException("Authentication failed");
			} else {
				try {
					formPost.setURI(new URI(redirectURI));
					formResponse = httpClient.execute(formPost);
				} catch (URISyntaxException e) {
					log.error("URISyntaxException: " + e);
				}
				formResponse.getEntity().getContent().close();
				return true; // REDO YOUR REQUEST
			}
		} else {
			throw new InvalidCredentialsException("Authentication failed");
		}
	}


}