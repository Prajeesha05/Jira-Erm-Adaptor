package com.mgen.oslc.utils;

import java.time.LocalDate;

public class LicenseModel {
	private LocalDate localDate;
	private String mac;
	private int number;

	public LicenseModel(LocalDate localDate, String mac, int number) {
		this.localDate = localDate;
		this.mac = mac;
		this.number = number;
	}

	public LocalDate getLocalDate() {
		return localDate;
	}

	public void setLocalDate(LocalDate localDate) {
		this.localDate = localDate;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

}
