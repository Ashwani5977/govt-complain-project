package com.dto;

import java.sql.Timestamp;

public class UserDTO {
	private int userId;
	private String userName;
	private String name;
	private String password;
	private String securityAnswer;
	private Timestamp createdAt;

	public UserDTO() {
		super();
	}

	public UserDTO(String userName, String name, String password, String securityAnswer) {
		super();
		this.userName = userName;
		this.name = name;
		this.password = password;
		this.securityAnswer = securityAnswer;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getSecurityAnswer() {
		return securityAnswer;
	}

	public void setSecurityAnswer(String securityAnswer) {
		this.securityAnswer = securityAnswer;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

}
