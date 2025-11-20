package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.model.Target;
import com.example.FinanceManagement.service.ExternalCRUDService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/functions")
public class ExternalCRUDController {
    private final ExternalCRUDService externalCRUDService;

    @Operation(
            summary = "Tạo thứ tự mục tiêu tài chính",
            description = "Tạo thứ tự mục tiêu tài chính và trả về Map với thứ tự và tên label"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo danh sách thành công",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/targetArrangement")
    public ResponseEntity<Map<String, Integer>> createScheduledTarget(@RequestBody List<Integer> newOrder){
        return ResponseEntity.ok(externalCRUDService.createScheduledTarget(newOrder));
    }

    @Operation(
            summary = "Hiển thị thứ tự mục tiêu tài chính",
            description = "Hiển thị thứ tự mục tiêu tài chính và trả về Map với thứ tự và tên label"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách thành công",
                    content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/targetArrangement")
    public ResponseEntity<Map<String, Integer>> getScheduledTarget(){
        return ResponseEntity.ok(externalCRUDService.getTargetRank());
    }
}
