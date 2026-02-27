package com.mgen.oslc.services;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mgen.oslc.utils.LinkModel;

public class LinksService {

	private static final ObjectMapper mapper = new ObjectMapper();
	private static final File storage = new File("jiraLinks.json");

	private static List<LinkModel> load() {
	    try {
	        if (!storage.exists() || storage.length() == 0) {
	            return new ArrayList<>();
	        }

	        String json = java.nio.file.Files.readString(storage.toPath());

	        JsonNode node = mapper.readTree(json);

	        return mapper.convertValue(
	            node,
	            mapper.getTypeFactory().constructCollectionType(List.class, LinkModel.class)
	        );

	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ArrayList<>();
	    }
	}


	private static void save(List<LinkModel> data) throws IOException {
		mapper.writerWithDefaultPrettyPrinter().writeValue(storage, data);
	}

	public static List<LinkModel> getAllLinks() {
		return load();
	}

	public static List<String> getSourceLinks(String target, String type, String oslcConfig, String component) {
		List<LinkModel> list = load();

		if (list.isEmpty()) {
			return Collections.emptyList();
		}

		return list.stream()
				.filter(link -> Objects.equals(link.getTarget(), target)
						&& Objects.equals(link.getOslcConfig(), oslcConfig)
						&& Objects.equals(link.getType(), type))
				.map(LinkModel::getSource).collect(Collectors.toList());
	}

	public static boolean addLink(String source, String target, String type, String oslcConfig, String component) {
       
		try {
			List<LinkModel> list = load();

			LinkModel newLink = new LinkModel(source, target, type, oslcConfig, component);

			if (!list.contains(newLink)) {
				list.add(newLink);
				save(list);
				return true;
			}else {
				return false;
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
		return false;
	}
	
	public static boolean removeLink(String source, String target, String type, String oslcConfig, String component) {
		try {
			List<LinkModel> list = load();

			List<LinkModel> updatedLinks = list.stream()
			.filter(link -> Objects.equals(link.getSource(), source) && Objects.equals(link.getTarget(), target)
					&& Objects.equals(link.getOslcConfig(), oslcConfig)
					&& Objects.equals(link.getType(), type)).collect(Collectors.toList());
			
			list.removeAll(updatedLinks);
			save(list);

		} catch (IOException e) {
			e.printStackTrace();
		}
		return false;
	}
}
