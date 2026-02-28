package com.service;

import com.dao.UserDAO;
import com.dto.UserDTO;

public class UserService {
	private UserDAO userDAO;
	public UserService() {
		userDAO=new UserDAO();
	}
	public boolean registerUser(UserDTO udto) {
		boolean result=isUserNameExists(udto.getUserName());
		if(result) {
			return false;
		}
		return userDAO.registerUser(udto);
	}
	
	public String getPasswordBySecurityAnswer(String userName, String securityAnswer) {
	    UserDTO user = userDAO.getUserByUsernameAndSecurityAnswer(userName, securityAnswer);
	    return (user != null) ? user.getPassword() : null;
	}

	
	public UserDTO loginUser(String userName,String password) {
		return userDAO.loginUser(userName, password);
	}
	public boolean resetPassword(String userName, String securityAnswer, String newPassword) {
	    System.out.println("DEBUG: Attempting password reset for username='" + userName + "' with securityAnswer='" + securityAnswer + "'");

	    if (!isUserNameExists(userName)) {
	        System.out.println("DEBUG: Username '" + userName + "' does not exist");
	        return false;
	    }

	    UserDTO user = new UserDTO();
	    user.setUserName(userName);
	    user.setSecurityAnswer(securityAnswer);
	    user.setPassword(newPassword);

	    boolean isReset = userDAO.resetPassword(user);

	    if (isReset) {
	        System.out.println("DEBUG: Password reset successful for username='" + userName + "'");
	    } else {
	        System.out.println("DEBUG: Password reset failed for username='" + userName + "' - invalid security answer");
	    }

	    return isReset;
	}

	public boolean isUserNameExists(String userName) {
		return userDAO.isUserNameExists(userName);
	}
	
	public UserDTO getUserById(int userId) {
	    return userDAO.getUserById(userId);
	}

}
