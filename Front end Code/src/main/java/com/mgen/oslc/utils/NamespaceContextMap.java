package com.mgen.oslc.utils;

import java.util.HashMap;
import java.util.Iterator;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;

public class NamespaceContextMap implements NamespaceContext {
	HashMap<String, String> prefixMap;

	public NamespaceContextMap() {
		super();
		this.prefixMap = new HashMap<>();
	}
	public NamespaceContextMap(String[] args) {
		this();
		if (args != null) {
			setMap(args);
		}
	}
	public void setMap(String[] args) {
		int len = args.length;
		int i = 0;
		while (i+1 < len) {
			prefixMap.put(args[i++], args[i++]);
		}
	}
	@Override
	public String getNamespaceURI(String prefix) {
		if (prefix == null) {
			throw new NullPointerException("Null prefix");
		}
		String uri = prefixMap.get(prefix);
		return (uri != null)?uri:XMLConstants.DEFAULT_NS_PREFIX;
	}

	@Override
	public String getPrefix(String namespaceURI) {
		// Unused
		return null;
	}

	@Override
	public Iterator<String> getPrefixes(String namespaceURI) {
		// Unused
		return null;
	}

}
