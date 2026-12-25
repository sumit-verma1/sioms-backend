package com.sioms.auth.service.impl;

import com.sioms.auth.dto.request.CustomerRegisterRequest;
import com.sioms.auth.dto.response.CustomerRegisterResponse;
import com.sioms.auth.service.AuthService;
import com.sioms.customer.entity.Customer;
import com.sioms.customer.repository.CustomerRepository;
import com.sioms.shared.exception.DuplicateResourceException;
import com.sioms.shared.exception.InvalidRequestException;
import com.sioms.user.entity.User;
import com.sioms.user.enums.Role;
import com.sioms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;



    @Override
    @Transactional
    public CustomerRegisterResponse registerCustomer(CustomerRegisterRequest request) {

        String name = request.getName().strip();
        String phoneNumber = request.getPhoneNumber().strip();
        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)){
            throw new DuplicateResourceException("Email is already registered");
        }
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException(
                    "Phone number is already registered"
            );
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length>72){
            throw new InvalidRequestException(
                    "Password cannot exceed 72 bytes");
        }
        String username = "CUS_" + UUID.randomUUID();

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = User.builder()
                .name(name)
                .username(username)
                .email(email)
                .phoneNumber(phoneNumber)
                .passwordHash(passwordHash)
                .role(Role.CUSTOMER)
                .active(true)
                .build();
        User savedUser = userRepository.saveAndFlush(user);
        Customer customer = Customer.builder()
                .user(savedUser)
                .address(request.getAddress())
                .build();
        Customer savedCustomer =
                customerRepository.saveAndFlush(customer);

        return CustomerRegisterResponse.builder()
                .userId(savedUser.getId())
                .customerId(savedCustomer.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .phoneNumber(savedUser.getPhoneNumber())
                .role(savedUser.getRole())
                .active(savedUser.getActive())
                .address(savedCustomer.getAddress())
                .createdAt(savedUser.getCreatedAt())
                .build();
    }
}
