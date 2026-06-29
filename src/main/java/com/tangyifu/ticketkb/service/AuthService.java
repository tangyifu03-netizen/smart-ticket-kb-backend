package com.tangyifu.ticketkb.service;

import com.tangyifu.ticketkb.dto.CaptchaResponse;
import com.tangyifu.ticketkb.dto.LoginRequest;
import com.tangyifu.ticketkb.dto.LoginResponse;
import com.tangyifu.ticketkb.dto.RegisterRequest;

public interface AuthService {
    CaptchaResponse captcha();

    LoginResponse login(LoginRequest request);

    Long register(RegisterRequest request);
}
