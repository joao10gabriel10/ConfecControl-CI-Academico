package com.confeccontrol.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.confeccontrol.dto.request.LoginRequestDTO;
import com.confeccontrol.dto.response.LoginResponseDTO;
import com.confeccontrol.service.LoginService;

import jakarta.validation.Valid;

@RestController
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(
            @Valid @RequestBody LoginRequestDTO dto, jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {

        return loginService.login(dto, request, response);
    }
}