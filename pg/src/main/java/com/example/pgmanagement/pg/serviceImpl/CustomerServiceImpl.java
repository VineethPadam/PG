package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.CustomerProfileEditDto;
import com.example.pgmanagement.pg.dto.CustomerRequestDto;
import com.example.pgmanagement.pg.dto.CustomerResponseDto;
import com.example.pgmanagement.pg.entity.Customer;
import com.example.pgmanagement.pg.entity.User;
import com.example.pgmanagement.pg.enums.CustomerStatus;
import com.example.pgmanagement.pg.exception.DuplicateResourceException;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.CustomerRepository;
import com.example.pgmanagement.pg.repository.UserRepository;
import com.example.pgmanagement.pg.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.pgmanagement.pg.dto.CustomerProfileResponseDto;
import com.example.pgmanagement.pg.service.EmailService;
import com.example.pgmanagement.pg.entity.Allocation;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import com.example.pgmanagement.pg.repository.AllocationRepository;
import com.example.pgmanagement.pg.repository.PaymentRepository;
import com.example.pgmanagement.pg.repository.ComplaintRepository;

/**
 * Service implementation for Customer Management.
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final AllocationRepository allocationRepository;
    private final PaymentRepository paymentRepository;
    private final ComplaintRepository complaintRepository;
    private final EmailService emailService;

    // Constructor Injection
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               UserRepository userRepository,
                               PasswordEncoder passwordEncoder,
                               ModelMapper modelMapper,
                               AllocationRepository allocationRepository,
                               PaymentRepository paymentRepository,
                               ComplaintRepository complaintRepository,
                               EmailService emailService) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
        this.allocationRepository = allocationRepository;
        this.paymentRepository = paymentRepository;
        this.complaintRepository = complaintRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public CustomerResponseDto createCustomer(CustomerRequestDto customerRequestDto) {
        // 1. Validation checks
        if (customerRepository.existsByEmail(customerRequestDto.getEmail())) {
            throw new DuplicateResourceException("Email '" + customerRequestDto.getEmail() + "' is already registered");
        }

        if (userRepository.existsByUsername(customerRequestDto.getUsername())) {
            throw new DuplicateResourceException("Username '" + customerRequestDto.getUsername() + "' is already taken");
        }

        if (customerRequestDto.getPassword() == null || customerRequestDto.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required for new customer registration");
        }

        // 2. Create login account (User entity)
        User user = new User();
        user.setUsername(customerRequestDto.getUsername());
        user.setPassword(passwordEncoder.encode(customerRequestDto.getPassword()));
        user.setRole("CUSTOMER");
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        // 3. Create customer profile
        Customer customer = new Customer();
        customer.setFullName(customerRequestDto.getFullName());
        customer.setPhone(customerRequestDto.getPhone());
        customer.setEmail(customerRequestDto.getEmail());
        customer.setAddress(customerRequestDto.getAddress());
        customer.setJoinDate(customerRequestDto.getJoinDate());
        customer.setStatus(customerRequestDto.getStatus());
        customer.setUser(savedUser);
        Customer savedCustomer = customerRepository.save(customer);

        return convertToResponseDto(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponseDto updateCustomer(Long customerId, CustomerRequestDto customerRequestDto) {
        // 1. Fetch existing customer or throw 404
        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        User associatedUser = existingCustomer.getUser();

        // 2. Check duplicate email if it has changed
        if (!existingCustomer.getEmail().equalsIgnoreCase(customerRequestDto.getEmail())
                && customerRepository.existsByEmail(customerRequestDto.getEmail())) {
            throw new DuplicateResourceException("Email '" + customerRequestDto.getEmail() + "' is already registered");
        }

        // 3. Check duplicate username if it has changed
        if (!associatedUser.getUsername().equalsIgnoreCase(customerRequestDto.getUsername())
                && userRepository.existsByUsername(customerRequestDto.getUsername())) {
            throw new DuplicateResourceException("Username '" + customerRequestDto.getUsername() + "' is already taken");
        }

        // 4. Update User info
        associatedUser.setUsername(customerRequestDto.getUsername());
        if (customerRequestDto.getPassword() != null && !customerRequestDto.getPassword().trim().isEmpty()) {
            associatedUser.setPassword(passwordEncoder.encode(customerRequestDto.getPassword()));
        }
        userRepository.save(associatedUser);

        // 5. Update Customer profile info
        existingCustomer.setFullName(customerRequestDto.getFullName());
        existingCustomer.setPhone(customerRequestDto.getPhone());
        existingCustomer.setEmail(customerRequestDto.getEmail());
        existingCustomer.setAddress(customerRequestDto.getAddress());
        existingCustomer.setJoinDate(customerRequestDto.getJoinDate());
        existingCustomer.setStatus(customerRequestDto.getStatus());
        Customer updatedCustomer = customerRepository.save(existingCustomer);

        return convertToResponseDto(updatedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDto getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        return convertToResponseDto(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponseDto> getCustomers(CustomerStatus status,
                                                 String search,
                                                 int page,
                                                 int size,
                                                 String sortBy,
                                                 String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Customer> customerPage = customerRepository.findByFilters(status, search, pageable);

        return customerPage.map(this::convertToResponseDto);
    }

    @Override
    @Transactional
    public CustomerResponseDto updateCustomerStatus(Long customerId, CustomerStatus status) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        customer.setStatus(status);
        
        // If checking out, we can also disable the user login to prevent login.
        if (status == CustomerStatus.CHECKED_OUT) {
            customer.getUser().setEnabled(false);
            userRepository.save(customer.getUser());
        } else if (status == CustomerStatus.ACTIVE) {
            customer.getUser().setEnabled(true);
            userRepository.save(customer.getUser());
        }

        Customer updatedCustomer = customerRepository.save(customer);
        return convertToResponseDto(updatedCustomer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        // Step 1: Delete all complaints by this customer
        complaintRepository.deleteAll(
            complaintRepository.findByCustomerCustomerId(customerId,
                org.springframework.data.domain.Pageable.unpaged()).getContent()
        );

        // Step 2: Delete all payments by this customer
        paymentRepository.deleteAll(
            paymentRepository.findByCustomerCustomerId(customerId,
                org.springframework.data.domain.Pageable.unpaged()).getContent()
        );

        // Step 3: Delete all allocations by this customer
        allocationRepository.deleteAll(
            allocationRepository.findByCustomerCustomerId(customerId,
                org.springframework.data.domain.Pageable.unpaged()).getContent()
        );

        // Step 4: Delete customer and associated User account
        User user = customer.getUser();
        customerRepository.delete(customer);
        userRepository.delete(user);
    }

    // ───────────────────────── Helper Methods ─────────────────────────

    private CustomerResponseDto convertToResponseDto(Customer customer) {
        CustomerResponseDto dto = modelMapper.map(customer, CustomerResponseDto.class);
        if (customer.getUser() != null) {
            dto.setUserId(customer.getUser().getUserId());
            dto.setUsername(customer.getUser().getUsername());
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponseDto getCustomerProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + username));

        CustomerProfileResponseDto dto = new CustomerProfileResponseDto();
        dto.setCustomerId(customer.getCustomerId());
        dto.setFullName(customer.getFullName());
        dto.setPhone(customer.getPhone());
        dto.setEmail(customer.getEmail());
        dto.setAddress(customer.getAddress());
        dto.setJoinDate(customer.getJoinDate());
        dto.setStatus(customer.getStatus());
        if (customer.getUser() != null) {
            dto.setUsername(customer.getUser().getUsername());
        }

        // Find active allocation to populate room info
        allocationRepository.findByCustomerCustomerIdAndAllocationStatus(customer.getCustomerId(), AllocationStatus.ACTIVE)
                .ifPresent(alloc -> {
                    dto.setRoomId(alloc.getRoom().getRoomId());
                    dto.setRoomNumber(alloc.getRoom().getRoomNumber());
                    dto.setSharingType(alloc.getRoom().getSharingType());
                    dto.setFloor(alloc.getRoom().getFloor());
                    dto.setAgreedRent(alloc.getAgreedRent());
                    dto.setDepositAmount(alloc.getDepositAmount());
                    dto.setCheckInDate(alloc.getCheckInDate());
                    dto.setRoomImageUrl(alloc.getRoom().getImageUrl());
                });

        return dto;
    }

    @Override
    @Transactional
    public CustomerResponseDto updateOwnProfile(String username, CustomerProfileEditDto profileEditDto) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + username));

        customer.setFullName(profileEditDto.getFullName());
        customer.setPhone(profileEditDto.getPhone());
        customer.setAddress(profileEditDto.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);
        return convertToResponseDto(updatedCustomer);
    }

    @Override
    @Transactional
    public void sendForgotPasswordOtp(String email, String appUrl) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));

        User user = customer.getUser();
        
        // Generate a 6-digit random OTP code
        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));
        
        user.setResetOtp(otp);
        user.setResetOtpExpiry(java.time.LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        // Build the reset link
        String resetLink = appUrl + "?email=" + java.net.URLEncoder.encode(email, java.nio.charset.StandardCharsets.UTF_8) + "&otp=" + otp;
        
        emailService.sendOtpEmail(email, customer.getFullName(), otp, resetLink);
    }

    @Override
    @Transactional
    public void resetPasswordWithOtp(String email, String otp, String newPassword) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with email: " + email));

        User user = customer.getUser();

        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP code");
        }

        if (user.getResetOtpExpiry() == null || user.getResetOtpExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP code has expired");
        }

        // Hash and save new password
        user.setPassword(passwordEncoder.encode(newPassword));
        
        // Clear OTP fields
        user.setResetOtp(null);
        user.setResetOtpExpiry(null);
        userRepository.save(user);
    }
}
