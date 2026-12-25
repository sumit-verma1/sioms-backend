package com.sioms.auth.dto.response;

import com.sioms.user.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerRegisterResponse {

    private Long userId;

    private Long customerId;

    private String name;

    private String email;

    private String phoneNumber;

    private Role role;

    private Boolean active;

    private String address;

    private LocalDateTime createdAt;


}