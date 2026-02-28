package com.dto;

import java.sql.Timestamp;

public class ComplaintDTO {
	private int complaintId;

	private String complaintNumber;

	private int userId;

	private String username;

	private String districtName;

	private String complaintType;

	private String complaintText;

	private String status;

	private Timestamp createdAt;

	public ComplaintDTO() {
		super();
	}

	public ComplaintDTO(int userId, String districtName, String complaintType, String complaintText) {
		super();
		this.userId = userId;
		this.districtName = districtName;
		this.complaintType = complaintType;
		this.complaintText = complaintText;
	}

	public int getComplaintId() {
		return complaintId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setComplaintId(int complaintId) {
		this.complaintId = complaintId;
	}

	public String getComplaintNumber() {
		return complaintNumber;
	}

	public void setComplaintNumber(String complaintNumber) {
		this.complaintNumber = complaintNumber;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getDistrictName() {
		return districtName;
	}

	public void setDistrictName(String districtName) {
		this.districtName = districtName;
	}

	public String getComplaintType() {
		return complaintType;
	}

	public void setComplaintType(String complaintType) {
		this.complaintType = complaintType;
	}

	public String getComplaintText() {
		return complaintText;
	}

	public void setComplaintText(String complaintText) {
		this.complaintText = complaintText;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

}
