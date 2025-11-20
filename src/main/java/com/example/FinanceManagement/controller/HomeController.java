package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.HomeResponse;
import com.example.FinanceManagement.service.AccountService;
import com.example.FinanceManagement.service.HomeService;
import com.example.FinanceManagement.service.StatisticService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/home")
public class HomeController {
    private final HomeService homeService;

    @Operation(
            summary = "API summary lại data gửi lên /home",
            description = "Tổng hợp data cần cho trang /home"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về danh sách thành công",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping
    public ResponseEntity<HomeResponse> getHomeController(){
        return ResponseEntity.ok(homeService.getHomePage());
    }
}
