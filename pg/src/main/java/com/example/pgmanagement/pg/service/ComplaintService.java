package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.ComplaintRequestDto;
import com.example.pgmanagement.pg.dto.ComplaintResolveDto;
import com.example.pgmanagement.pg.dto.ComplaintResponseDto;
import com.example.pgmanagement.pg.enums.ComplaintStatus;
import org.springframework.data.domain.Page;

public interface ComplaintService {

    ComplaintResponseDto lodgeComplaint(String username, ComplaintRequestDto requestDto);

    Page<ComplaintResponseDto> getCustomerComplaints(String username, int page, int size, String sortBy, String sortDir);

    Page<ComplaintResponseDto> getAllComplaints(ComplaintStatus status, String category, String search, int page, int size, String sortBy, String sortDir);

    ComplaintResponseDto resolveComplaint(Long complaintId, ComplaintResolveDto resolveDto);

    ComplaintResponseDto updateComplaintStatus(Long complaintId, ComplaintStatus status);

    ComplaintResponseDto getComplaintById(Long complaintId);
}
