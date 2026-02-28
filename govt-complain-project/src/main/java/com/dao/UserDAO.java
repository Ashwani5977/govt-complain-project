package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

import com.dto.UserDTO;
import com.util.ConnectionFactory;

public class UserDAO {
	public boolean registerUser(UserDTO user) {
		Connection connection = null;
		PreparedStatement ps = null;
		try {
			String sql = "insert into users(username,name,password,security_answer) values(?,?,?,?)";
			connection = ConnectionFactory.getConnection();
			ps = connection.prepareStatement(sql);
			ps.setString(1, user.getUserName());
			ps.setString(2, user.getName());
			ps.setString(3, user.getPassword());
			ps.setString(4, user.getSecurityAnswer());
			int isRegistered = ps.executeUpdate();
			return isRegistered > 0;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			ConnectionFactory.close(ps);
			ConnectionFactory.close(connection);
		}
		return false;
	}
	
	public UserDTO getUserById(int userId) {
	    Connection connection = null;
	    PreparedStatement ps = null;
	    ResultSet rs = null;
	    UserDTO user = null;

	    try {
	        String sql = "SELECT * FROM users WHERE user_id=?";
	        connection = ConnectionFactory.getConnection();
	        ps = connection.prepareStatement(sql);
	        ps.setInt(1, userId);
	        rs = ps.executeQuery();

	        if (rs.next()) {
	            user = new UserDTO();
	            user.setUserId(rs.getInt("user_id"));
	            user.setUserName(rs.getString("username"));
	            user.setName(rs.getString("name"));
	            user.setPassword(rs.getString("password"));
	            user.setSecurityAnswer(rs.getString("security_answer"));
	            user.setCreatedAt(rs.getTimestamp("created_at"));
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        ConnectionFactory.close(rs);
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
	    }

	    return user;
	}

	
	public UserDTO loginUser(String userName, String password) {
	    Connection connection = null;
	    PreparedStatement ps = null;
	    ResultSet resultSet = null;
	    try {
	        // Trim input to avoid extra spaces
	        userName = userName.trim();
	        password = password.trim();

	        System.out.println("DEBUG: Attempting login with username='" + userName + "' password='" + password + "'");

	        String sql = "SELECT * FROM users WHERE username=? AND password=?";
	        connection = ConnectionFactory.getConnection();
	        ps = connection.prepareStatement(sql);
	        ps.setString(1, userName);
	        ps.setString(2, password);

	        resultSet = ps.executeQuery();

	        // Print all rows from the DB for diagnostics
	        System.out.println("DEBUG: Checking all DB rows for comparison:");
	        PreparedStatement psAll = connection.prepareStatement("SELECT username, password FROM users");
	        ResultSet rsAll = psAll.executeQuery();
	        while(rsAll.next()) {
	            System.out.println("DEBUG: DB row -> username='" + rsAll.getString("username") + 
	                               "' password='" + rsAll.getString("password") + "'");
	        }
	        rsAll.close();
	        psAll.close();

	        if (resultSet.next()) {
	            // Successfully found user
	            UserDTO udt = new UserDTO();
	            udt.setUserId(resultSet.getInt("user_id"));
	            udt.setUserName(resultSet.getString("username"));
	            udt.setName(resultSet.getString("name"));
	            udt.setPassword(resultSet.getString("password"));
	            udt.setSecurityAnswer(resultSet.getString("security_answer"));
	            udt.setCreatedAt(resultSet.getTimestamp("created_at"));

	            System.out.println("DEBUG: Login successful for username='" + userName + "'");
	            return udt;
	        } else {
	            System.out.println("DEBUG: No matching user found for username='" + userName + "'");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        ConnectionFactory.close(resultSet);
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
	    }
	    return null;
	}


	public boolean resetPassword(UserDTO user) {
	    Connection connection = null;
	    PreparedStatement ps = null;
	    try {
	        String sql = "UPDATE users SET password=? WHERE username=? AND security_answer=?";
	        connection = ConnectionFactory.getConnection();
	        ps = connection.prepareStatement(sql);

	        ps.setString(1, user.getPassword());
	        ps.setString(2, user.getUserName());
	        ps.setString(3, user.getSecurityAnswer());

	        int updatedRows = ps.executeUpdate();
	        System.out.println("DEBUG: resetPassword -> SQL executed, affected rows: " + updatedRows);

	        if (updatedRows > 0) {
	            System.out.println("DEBUG: Password reset successfully for user: " + user.getUserName());
	        } else {
	            System.out.println("DEBUG: Password reset failed - invalid username or security answer");
	        }

	        return updatedRows > 0;

	    } catch (Exception e) {
	        System.out.println("ERROR: Exception in resetPassword:");
	        e.printStackTrace();
	    } finally {
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
	    }
	    return false;
	}


	public boolean isUserNameExists(String userName) {
		Connection connection = null;
		PreparedStatement ps = null;
		ResultSet resultSet = null;
		try {
			String sql = "select 1 from users where username=?";
			connection = ConnectionFactory.getConnection();
			ps = connection.prepareStatement(sql);
			ps.setString(1, userName);
			resultSet = ps.executeQuery();
			if (resultSet.next()) {
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			ConnectionFactory.close(resultSet);
			ConnectionFactory.close(ps);
			ConnectionFactory.close(connection);
		}
		return false;
	}
	
	public UserDTO getUserByUsernameAndSecurityAnswer(String userName, String securityAnswer) {
	    Connection connection = null;
	    PreparedStatement ps = null;
	    ResultSet rs = null;
	    UserDTO user = null;

	    try {
	        String sql = "SELECT * FROM users WHERE username=? AND security_answer=?";
	        connection = ConnectionFactory.getConnection();
	        ps = connection.prepareStatement(sql);
	        ps.setString(1, userName);
	        ps.setString(2, securityAnswer);
	        rs = ps.executeQuery();

	        if (rs.next()) {
	            user = new UserDTO();
	            user.setUserId(rs.getInt("user_id"));
	            user.setUserName(rs.getString("username"));
	            user.setName(rs.getString("name"));
	            user.setPassword(rs.getString("password"));
	            user.setSecurityAnswer(rs.getString("security_answer"));
	            user.setCreatedAt(rs.getTimestamp("created_at"));
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        ConnectionFactory.close(rs);
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
	    }

	    return user;
	}

}
