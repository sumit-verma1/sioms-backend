package com.sioms.auth.service;

import com.sioms.auth.dto.request.CustomerRegisterRequest;
import com.sioms.auth.dto.response.CustomerRegisterResponse;

public interface AuthService {

    CustomerRegisterResponse registerCustomer(CustomerRegisterRequest request);

}
