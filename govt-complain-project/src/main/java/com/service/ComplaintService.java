package com.service;

import java.util.List;

import com.dao.ComplaintDAO;
import com.dto.ComplaintDTO;
import com.dto.UserDTO;

public class ComplaintService {
	private ComplaintDAO complaintDAO;
	private UserService userService;
	private DistrictService districtService;

	public ComplaintService() {
		complaintDAO = new ComplaintDAO();
		userService = new UserService();
		districtService = new DistrictService();
	}

	public boolean registerComplaint(ComplaintDTO cdto) {
		if (!districtService.isDistrictValid(cdto.getDistrictName())) {
			System.out.println("Invalid District! " + cdto.getDistrictName());
			return false;
		}
		UserDTO user = userService.getUserById(cdto.getUserId());
		if (user == null) {
			System.out.println("user not found for id " + cdto.getUserId());
			return false;
		}
		cdto.setUsername(user.getUserName());
		cdto.setComplaintNumber(generateComplaintNumber());
		return complaintDAO.registerComplaint(cdto);
	}

	public List<ComplaintDTO> getComplaintsByUserId(int userId) {
		return complaintDAO.getComplaintByUserId(userId);
	}

	public ComplaintDTO getComplaintByNumber(String complaintNumber) {

	    System.out.println("DEBUG: Searching complaint number = " + complaintNumber);

	    if (complaintNumber == null || complaintNumber.isEmpty()) {
	        return null;
	    }

	    ComplaintDTO complaint = complaintDAO.getComplaintByNumber(complaintNumber);

	    if (complaint == null) {
	        System.out.println("DEBUG: Complaint NOT FOUND in DB");
	    } else {
	        System.out.println("DEBUG: Complaint FOUND in DB");
	    }

	    return complaint;
	}


	public boolean updateComplaintStatus(String complaintNumber, String status) {
		if (complaintNumber == null || complaintNumber.isEmpty() || status == null || status.isEmpty()) {
			return false;
		}
		if (!status.equals("Pending") && !status.equals("Resolved")) {
			return false; // invalid status
		}
		return complaintDAO.updateComplaintStatus(complaintNumber, status);
	}

	private String generateComplaintNumber() {
		String prefix = "UP";
		int year = java.time.Year.now().getValue();
		String lastNumber = complaintDAO.getLastComplaintNumber();
		int nextSeq = 1;
		if (lastNumber != null && !lastNumber.isEmpty()) {
			String[] parts = lastNumber.split("-");
			if (parts.length == 2) {
				try {
					nextSeq = Integer.parseInt(parts[1]) + 1;
				} catch (NumberFormatException e) {
					nextSeq = 1; // fallback
				}
			}
		}
		String seqFormatted = String.format("%05d", nextSeq);

		return prefix + year + "-" + seqFormatted;
	}
}
