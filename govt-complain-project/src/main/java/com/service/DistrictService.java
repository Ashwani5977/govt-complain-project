package com.service;

import java.util.List;

import com.dao.DistrictDAO;

public class DistrictService {
	private DistrictDAO districtDAO;

    public DistrictService() {
        districtDAO = new DistrictDAO();
    }
    public boolean isDistrictValid(String districtName) {
    	return districtDAO.isDistrictValid(districtName);
    }
    public List<String> getAllDistricts() {
    	return districtDAO.getAllDistrictNames(); 
    }
}
