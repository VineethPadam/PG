package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.ComplaintRequestDto;
import com.example.pgmanagement.pg.dto.ComplaintResolveDto;
import com.example.pgmanagement.pg.dto.ComplaintResponseDto;
import com.example.pgmanagement.pg.entity.Complaint;
import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.enums.ComplaintStatus;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.ComplaintRepository;
import com.example.pgmanagement.pg.repository.CustomerRepository;
import com.example.pgmanagement.pg.service.ComplaintService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public ComplaintServiceImpl(ComplaintRepository complaintRepository,
                                CustomerRepository customerRepository,
                                ModelMapper modelMapper) {
        this.complaintRepository = complaintRepository;
        this.customerRepository = customerRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public ComplaintResponseDto lodgeComplaint(String username, ComplaintRequestDto requestDto) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + username));

        Complaint complaint = new Complaint();
        complaint.setCustomer(customer);
        complaint.setCategory(requestDto.getCategory());
        complaint.setDescription(requestDto.getDescription());
        complaint.setCreatedDate(LocalDate.now());
        complaint.setStatus(ComplaintStatus.PENDING);

        Complaint savedComplaint = complaintRepository.save(complaint);
        return convertToResponseDto(savedComplaint);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintResponseDto> getCustomerComplaints(String username, int page, int size, String sortBy, String sortDir) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + username));

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Complaint> complaintPage = complaintRepository.findByCustomerCustomerId(customer.getCustomerId(), pageable);
        return complaintPage.map(this::convertToResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ComplaintResponseDto> getAllComplaints(ComplaintStatus status, String category, String search, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Complaint> complaintPage = complaintRepository.findByFilters(status, category, null, search, pageable);
        return complaintPage.map(this::convertToResponseDto);
    }

    @Override
    @Transactional
    public ComplaintResponseDto resolveComplaint(Long complaintId, ComplaintResolveDto resolveDto) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + complaintId));

        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setResolutionNotes(resolveDto.getResolutionNotes());
        complaint.setResolvedDate(LocalDate.now());

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return convertToResponseDto(updatedComplaint);
    }

    @Override
    @Transactional
    public ComplaintResponseDto updateComplaintStatus(Long complaintId, ComplaintStatus status) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + complaintId));

        complaint.setStatus(status);
        if (status == ComplaintStatus.RESOLVED) {
            complaint.setResolvedDate(LocalDate.now());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return convertToResponseDto(updatedComplaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponseDto getComplaintById(Long complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + complaintId));
        return convertToResponseDto(complaint);
    }

    private ComplaintResponseDto convertToResponseDto(Complaint complaint) {
        ComplaintResponseDto dto = modelMapper.map(complaint, ComplaintResponseDto.class);
        if (complaint.getCustomer() != null) {
            dto.setCustomerId(complaint.getCustomer().getCustomerId());
            dto.setCustomerName(complaint.getCustomer().getFullName());
        }
        return dto;
    }
}
