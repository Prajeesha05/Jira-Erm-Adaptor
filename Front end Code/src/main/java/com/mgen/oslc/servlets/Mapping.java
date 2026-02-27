package com.mgen.oslc.servlets;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import org.json.JSONObject;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mgen.oslc.utils.Encryptor;
import com.mgen.oslc.utils.LicenseModel;

public class Mapping {
	private static final ObjectMapper mapper = new ObjectMapper();
	private static final File storage = new File("JirauserMapping.json");

	private static MappingData load() {
	    try {
	        if (!storage.exists() || storage.length() == 0) {
	            return new MappingData();
	        }
	        return mapper.readValue(storage, MappingData.class);
	    } catch (IOException e) {
	        return new MappingData();
	    }
	}
	
	private static void save(MappingData data) throws IOException {
		mapper.writerWithDefaultPrettyPrinter().writeValue(storage, data);
	}
	
	// --------------------- API Methods -----------------
	
//	public static String getJiraURL() {
//		MappingData data = load();
//		return data.getJiraUrl();
//	}
//	
//	public static void setJiraURL(String jiraUrl) throws IOException {
//		MappingData data = load();
//		data.setJiraUrl(jiraUrl);
//		save(data);
//	}
	
	public static void addUser(String ibmUser, String jiraToken) throws IOException {
		MappingData data = load();
		data.getUserMap().put(ibmUser, jiraToken);
		save(data);
	}
	
	public static String getUserToken(String ibmUser) throws IOException {
		MappingData data = load();
		return data.getUserMap().get(ibmUser);
	}
	
	public static void removeUserToken(String ibmUser) throws IOException {
		MappingData data = load();
		data.getUserMap().remove(ibmUser);
		save(data);
	}
	
//	public static void addMapping(String key,Map<String,Object> mapping) throws IOException {
//		MappingData data = load();
//		data.getAttributeMapping().put(key, mapping.get(key));
//		save(data);
//	}
//	
//	public static Object getMapping(String key) throws IOException {
//		MappingData data = load();
//		return data.getAttributeMapping().get(key);
//	}
//	
//	public static void addProjectMapping(String key,String value) throws IOException {
//		MappingData data = load();
//		data.getProjectMapping().put(key, value);
//		save(data);
//	}
//	
//	public static String getProjectMapping(String key) throws IOException {
//		MappingData data = load();
//		return data.getProjectMapping().get(key);
//	}
//	
//	public static Map<String, String> getProjectMapping() throws IOException {
//		MappingData data = load();
//		return data.getProjectMapping();
//	}
//
//	public static Map<String, Object> getAllMapping() {
//		MappingData data = load();
//		return data.getAttributeMapping();
//	}
//
//	public static void deleteMapping(String key) throws IOException {
//		MappingData data = load();
//		data.getAttributeMapping().remove(key);
//		data.getProjectMapping().remove(key);
//		save(data);
//	}
	
	public static List<String> getLicensedUsers() throws IOException, InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		MappingData data = load();
		List<String> encryptedUsers = data.getLicensedUsers();
		List<String> licensedUsers = new ArrayList<String>();
		for(String user : encryptedUsers) {
			licensedUsers.add(Encryptor.decrypt(user));
		}
		return licensedUsers;
	}
	
	public static boolean checkUserLicense(String ibmUser) throws Exception {
		MappingData data = load();
		List<String> encryptedUsers = data.getLicensedUsers();
		List<String> licensedUsers = new ArrayList<String>();
		for(String user : encryptedUsers) {
			licensedUsers.add(Encryptor.decrypt(user));
		}
		return licensedUsers.contains(ibmUser);
	}
	
	public static boolean saveLicense(List<String> ibmUsers) throws Exception {
		MappingData data = load();
		List<String> encryptedUsers = data.getLicensedUsers();
		List<String> licensedUsers = new ArrayList<String>();
		for(String user : encryptedUsers) {
			licensedUsers.add(Encryptor.decrypt(user));
		}
		encryptedUsers = new ArrayList<String>();
		for(String user : ibmUsers) {
			encryptedUsers.add(Encryptor.encrypt(user));
		}
		data.setLicensedUsers(encryptedUsers);
		save(data);
		return true;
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

		}
		return null;
	}
}