package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.AuthenticationResponse;
import com.example.FinanceManagement.DTO.RefreshTokenRequest;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.model.RefreshToken;
import com.example.FinanceManagement.repository.RefreshTokenRepository;
import com.example.FinanceManagement.service.JwtService;
import com.example.FinanceManagement.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class RefreshTokenController {

    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @PostMapping("/refresh-token")
    public AuthenticationResponse refreshAccessToken(@RequestBody RefreshTokenRequest request) {

        RefreshToken refreshToken = refreshTokenService.findRefreshTokenByToken(request.getToken());

        refreshTokenService.verifyExpiration(refreshToken);

        var user = refreshToken.getUser();
        String newAccessToken = jwtService.generateToken(user);

         var newRefreshToken = refreshTokenService.rotateRefreshToken(user);

        return AuthenticationResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .build();
    }

}
