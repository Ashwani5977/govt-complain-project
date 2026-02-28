package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.dto.ComplaintDTO;
import com.util.ConnectionFactory;

public class ComplaintDAO {
	public boolean registerComplaint(ComplaintDTO dto) {
		Connection connection=null;
		PreparedStatement ps=null;
		try {
			String sql="insert into complaints(complaint_number,user_id,username,district_name,complaint_type,complaint_text) values(?,?,?,?,?,?)";
			connection=ConnectionFactory.getConnection();
			ps=connection.prepareStatement(sql);
			ps.setString(1, dto.getComplaintNumber());
			ps.setInt(2, dto.getUserId());
			ps.setString(3, dto.getUsername());
			ps.setString(4, dto.getDistrictName());
			ps.setString(5, dto.getComplaintType());
			ps.setString(6, dto.getComplaintText());
			int isRegistered = ps.executeUpdate();
			return isRegistered>0;
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(ps);
			ConnectionFactory.close(connection);
		}
		return false;
	}
	public List<ComplaintDTO> getComplaintByUserId(int userId) {
		List<ComplaintDTO> complaints = new ArrayList<>();
		Connection connection=null;
		PreparedStatement ps=null;
		ResultSet resultSet=null;
		try {
			String sql="select * from complaints where user_id=? order by created_at desc";
			connection=ConnectionFactory.getConnection();
			ps=connection.prepareStatement(sql);
			ps.setInt(1, userId);
			resultSet=ps.executeQuery();
			while (resultSet.next()) {
	            ComplaintDTO dto = new ComplaintDTO();
	            dto.setComplaintId(resultSet.getInt("complaint_id"));
	            dto.setComplaintNumber(resultSet.getString("complaint_number"));
	            dto.setUserId(resultSet.getInt("user_id"));
	            dto.setUsername(resultSet.getString("username"));// now present in DTO
	            dto.setDistrictName(resultSet.getString("district_name"));
	            dto.setComplaintType(resultSet.getString("complaint_type"));
	            dto.setComplaintText(resultSet.getString("complaint_text"));
	            dto.setStatus(resultSet.getString("status"));
	            dto.setCreatedAt(resultSet.getTimestamp("created_at"));
	            complaints.add(dto);
	        }
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(resultSet);
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
		}
		return complaints;
	}
	public ComplaintDTO getComplaintByNumber(String complaintNumber) {
		Connection connection=null;
		PreparedStatement ps=null;
		ResultSet resultSet=null;
		ComplaintDTO cdto=null;
		try {
			String sql="select * from complaints where complaint_number=?";
			connection=ConnectionFactory.getConnection();
			ps=connection.prepareStatement(sql);
			ps.setString(1, complaintNumber);
			resultSet=ps.executeQuery();
			if(resultSet.next()) {
				cdto=new ComplaintDTO();
				cdto.setComplaintId(resultSet.getInt("complaint_id"));
				cdto.setComplaintNumber(resultSet.getString("complaint_number"));
				cdto.setUserId(resultSet.getInt("user_id"));
				cdto.setUsername(resultSet.getString("username"));      // now present in DTO
				cdto.setDistrictName(resultSet.getString("district_name"));
				cdto.setComplaintType(resultSet.getString("complaint_type"));
				cdto.setComplaintText(resultSet.getString("complaint_text"));
				cdto.setStatus(resultSet.getString("status"));
				cdto.setCreatedAt(resultSet.getTimestamp("created_at"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(resultSet);
			ConnectionFactory.close(ps);
			ConnectionFactory.close(connection);
		}
		return cdto;
	}
	public boolean updateComplaintStatus(String complaintNumber,String status) {
		Connection connection=null;
		PreparedStatement ps=null;
		try {
			String sql="update complaints set status=? where complaint_number=?";
			connection=ConnectionFactory.getConnection();
			ps=connection.prepareStatement(sql);
			ps.setString(1, status);
			ps.setString(2, complaintNumber);
			int isUpdated = ps.executeUpdate();
			return isUpdated>0;
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(ps);
			ConnectionFactory.close(connection);
		}
		return false;
	}
	
	public String getLastComplaintNumber() {
	    Connection connection = null;
	    PreparedStatement ps = null;
	    ResultSet rs = null;
	    String lastNumber = null;

	    try {
	        String sql = "SELECT complaint_number FROM complaints ORDER BY complaint_id DESC LIMIT 1";
	        connection = ConnectionFactory.getConnection();
	        ps = connection.prepareStatement(sql);
	        rs = ps.executeQuery();

	        if (rs.next()) {
	            lastNumber = rs.getString("complaint_number");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        ConnectionFactory.close(rs);
	        ConnectionFactory.close(ps);
	        ConnectionFactory.close(connection);
	    }

	    return lastNumber;
	}

	
}
