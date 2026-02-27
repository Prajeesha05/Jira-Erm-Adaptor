//package com.mgen.oslc.consumer.services;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.net.HttpURLConnection;
//import java.net.URI;
//import java.net.URL;
//import java.util.Properties;
//
//import javax.servlet.RequestDispatcher;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import javax.servlet.http.HttpSession;
//import javax.ws.rs.GET;
//import javax.ws.rs.Path;
//import javax.ws.rs.QueryParam;
//import javax.ws.rs.core.Context;
//import javax.ws.rs.core.Response;
//
//import org.apache.http.client.HttpClient;
//import org.eclipse.lyo.oslc4j.core.OSLC4JUtils;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import com.mgen.oslc.manager.AdapterManager;
//
//import oauth.signpost.OAuthConsumer;
//import oauth.signpost.OAuthProvider;
//import oauth.signpost.basic.DefaultOAuthConsumer;
//import oauth.signpost.basic.DefaultOAuthProvider;
//import oauth.signpost.http.HttpParameters;
//
//@Path("/login")
//public class OAuthAuthentication {
//	private final Logger log = LoggerFactory.getLogger(OAuthAuthentication.class);
//
//	@Context private HttpServletRequest req;
//	@Context private HttpServletResponse res;
//
//	private String redircetURL = null;
//	private static String jazzHost = null;
//	private static String oauth_consumer_key = null;
//	private static String oauth_consumer_secret = null;
//	static HttpClient httpClient = null;
//	Properties props = new Properties();
//
//	 public OAuthAuthentication() {
//	 	try {
//	 		props.load(AdapterManager.class.getResourceAsStream("/config.properties"));
//             jazzHost = props.getProperty("jazzHost");
////             oauth_consumer_key = props.getProperty("oauth_consumer_key");
////             oauth_consumer_secret = props.getProperty("oauth_consumer_secret");
//             redircetURL = OSLC4JUtils.getServletURI()+"login/redirectURL";
//	 	}catch(Exception e) {
//	 		log.error(e.getLocalizedMessage());
//	 	}
//	 }
//
//	/**
//	 * This path is begins the three-legged OAuth flow
//	 * It retrieves the OAuth request token and secret
//	 * and redirect to get the accessToken
//	 *
//	 */
//	@GET
//	@Path("/oauth")
//	public Response login() {
//		try {
//			String oauthRequestToken = jazzHost+"/jts/oauth-request-token";
//			String oauthAccessToken = jazzHost+"/jts/oauth-access-token";
//			String oauthAuthorize = jazzHost+"/jts/oauth-authorize";
//			HttpSession session= req.getSession();
////			JTSAuth.setupLazySSLSupport();
//			OAuthProvider provider = new DefaultOAuthProvider(oauthRequestToken, oauthAccessToken, oauthAuthorize);
//			OAuthConsumer oauthconsumer = new DefaultOAuthConsumer(oauth_consumer_key, oauth_consumer_secret);
//			String authUrl = provider.retrieveRequestToken(oauthconsumer, redircetURL);
//			session.setAttribute("oauthConsumer",oauthconsumer);
//			URI uri = new URI(authUrl);
//            return Response.temporaryRedirect(uri).build();
//		}catch(Exception e) {
//			log.error(e.getLocalizedMessage());
//			return Response.status(Response.Status.OK).entity(e.getMessage()).build();
//		}
//	}
//
//	/**
//	 * This path verify the oauth_verifier to get the accessToken token and accessTokenSecret
//	 *
//	 * @param uriInfo
//	 * @param req
//	 * @param res
//	 * @param oauth_verifier
//	 */
//	@GET
//	@Path("/redirectURL")
//	public void RedirectOAuth(@QueryParam("oauth_verifier") String oauth_verifier) {
//		try {
//			String oauthAccessToken = jazzHost+"/jts/oauth-access-token";
//			HttpSession session = req.getSession();
//			OAuthConsumer oauthconsumer = (OAuthConsumer) session.getAttribute("oauthConsumer");
//			HttpParameters additionalParams = new HttpParameters();
//			additionalParams.put("oauth_verifier", oauth_verifier);
//			oauthconsumer.setAdditionalParameters(additionalParams);
//			String signedURL = oauthconsumer.sign(oauthAccessToken);
//			URL url = new URL(signedURL);
//			HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
//			urlConnection.setRequestMethod("GET");
//			String accesstokenresponse = "";
//			if (urlConnection != null) {
//				BufferedReader rd = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
//				StringBuffer sb = new StringBuffer();
//				String line;
//				while ((line = rd.readLine()) != null) {
//					sb.append(line);
//				}
//				rd.close();
//				accesstokenresponse = sb.toString();
//			}
//			if (accesstokenresponse != null) {
//				String[] responseElements = accesstokenresponse.split("&");
//				if (responseElements.length > 1) {
//					session.setAttribute("accessToken", responseElements[0].split("=")[1]);
//					session.setAttribute("accessTokenSecret", responseElements[1].split("=")[1]);
//				}
//			}
//            RequestDispatcher rd = req.getRequestDispatcher("/com.mgen.rm/closeWindow.jsp");
//			rd.forward(req, res);
//
//		}catch(Exception e) {
//			log.error(e.getLocalizedMessage());
//		}
//	}
//}
