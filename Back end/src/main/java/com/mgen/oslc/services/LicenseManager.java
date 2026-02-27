package com.mgen.oslc.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.security.cert.X509Certificate;
import java.util.Properties;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@MultipartConfig // Enables file upload
public class LicenseManager extends HttpServlet {

	private static final long serialVersionUID = 1174356443430558295L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		final RequestDispatcher rd = request.getRequestDispatcher("/com.mgen.rm/license-manager.jsp");
		rd.forward(request, response);
		response.flushBuffer();
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		Part filePart = request.getPart("licenseFile");
		String cbHost = request.getParameter("cbHost");

        try {
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		try {
			HttpURLConnection connection = (HttpURLConnection) new URI(cbHost+"/rest/version").toURL().openConnection();
			connection.setRequestMethod("GET");

			int responseCode = connection.getResponseCode();
			if(responseCode != 401) {
				request.setAttribute("message", "Not a valid CodeBeamer URL.");
				request.setAttribute("color", "red");
				doGet(request, response);
				return;
			}
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("message", e.getMessage());
			request.setAttribute("color", "red");
			doGet(request, response);
			return;
		}
		Properties props = new Properties();
		try {
			File configFile = new File("config.properties");
			props.load(new FileInputStream(configFile));
			OutputStream output = new FileOutputStream("config.properties");
			props.setProperty("cbHost", cbHost);
			props.store(output, "Updated properties");
		} catch (Exception e) {
			e.printStackTrace();
		}

		if (filePart != null && filePart.getSize() > 0) {
			String fileName = "License.dat";

			// Save in the project root directory (where the app runs)
			String projectRoot = new File(".").getCanonicalPath();
			File targetFile = new File(projectRoot, fileName);

			try (InputStream inputStream = filePart.getInputStream();
					FileOutputStream outputStream = new FileOutputStream(targetFile)) {
				byte[] buffer = new byte[4096];
				int bytesRead;
				while ((bytesRead = inputStream.read(buffer)) != -1) {
					outputStream.write(buffer, 0, bytesRead);
				}
				request.setAttribute("message", "License file uploaded successfully.");
				request.setAttribute("color", "green");
			} catch (IOException e) {
				e.printStackTrace();
				request.setAttribute("message", "Failed to upload license: " + e.getMessage());
				request.setAttribute("color", "red");
			}
		} else {
			request.setAttribute("message", "No file selected or file is empty.");
			request.setAttribute("color", "red");
		}

		doGet(request, response);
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
