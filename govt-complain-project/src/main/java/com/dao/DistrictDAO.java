package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.util.ConnectionFactory;

public class DistrictDAO {
	public boolean isDistrictValid(String districtName) {
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		ResultSet resultSet=null;
		try {
			String sql="select 1 from districts where lower(district_name)=lower(?)";
			connection=ConnectionFactory.getConnection();
			preparedStatement= connection.prepareStatement(sql);
			preparedStatement.setString(1, districtName);
			resultSet= preparedStatement.executeQuery();
			if(resultSet.next()) {
				return true;
			}
			else {
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(resultSet);
			ConnectionFactory.close(preparedStatement);
			ConnectionFactory.close(connection);
		}
		return false;
	}
	public List<String> getAllDistrictNames() {
		List<String> districtNames=new ArrayList<>();
		Connection connection=null;
		PreparedStatement preparedStatement=null;
		ResultSet resultSet=null;
		try {
			String sql="select district_name from districts order by district_name asc";
			connection=ConnectionFactory.getConnection();
			preparedStatement= connection.prepareStatement(sql);
			resultSet= preparedStatement.executeQuery();
			while(resultSet.next()) {
				districtNames.add(resultSet.getString("district_name"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		finally {
			ConnectionFactory.close(resultSet);
			ConnectionFactory.close(preparedStatement);
			ConnectionFactory.close(connection);
		}
		return districtNames;
	}
}
