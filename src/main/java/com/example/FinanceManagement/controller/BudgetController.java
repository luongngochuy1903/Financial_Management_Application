package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.BudgetRequest;
import com.example.FinanceManagement.DTO.BudgetResponse;
import com.example.FinanceManagement.model.Budget;
import com.example.FinanceManagement.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    // ---------------------- GET ----------------------
    @Operation(summary = "Lấy danh sách ngân sách",
            description = "Trả về danh sách tất cả ngân sách của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách ngân sách thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Budget.class)))
    })
    @GetMapping
    public ResponseEntity<List<Budget>> getBudgetsController() {
        return ResponseEntity.ok(budgetService.getBudgets());
    }

    // ---------------------- POST ----------------------
    @Operation(summary = "Tạo ngân sách mới",
            description = "Tạo mới một ngân sách (Budget) cho danh mục và tài khoản cụ thể. "
                    + "Nếu hạn mức vượt quá số dư tài khoản, trả về lỗi 400.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo ngân sách thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = BudgetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ngân sách vượt quá số dư tài khoản",
                    content = @Content(mediaType = "application/json"))
    })
    @PostMapping
    public ResponseEntity<?> createBudgetController(@Valid @RequestBody BudgetRequest budgetRequest) {
        BudgetResponse response = budgetService.createBudget(budgetRequest);

        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Tạo thất bại vì số tiền vượt quá tài khoản"));
        }

        return ResponseEntity.ok(response);
    }

    // ---------------------- PUT ----------------------
    @Operation(summary = "Cập nhật ngân sách",
            description = "Cập nhật thông tin ngân sách theo ID. "
                    + "Nếu hạn mức vượt quá số dư tài khoản, trả về lỗi 400.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật ngân sách thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = BudgetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ngân sách vượt quá số dư tài khoản",
                    content = @Content(mediaType = "application/json"))
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBudgetController(
            @PathVariable Integer id, @Valid
            @RequestBody BudgetRequest budgetRequest) {
        BudgetResponse response = budgetService.updateBudget(id, budgetRequest);

        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Tạo thất bại vì số tiền vượt quá tài khoản"));
        }

        return ResponseEntity.ok(response);
    }

    // ---------------------- DELETE ----------------------
    @Operation(summary = "Xóa ngân sách",
            description = "Xóa ngân sách dựa trên ID. Trả về 204 nếu thành công.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa ngân sách thành công",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy ngân sách cần xóa",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudgetController(@PathVariable Integer id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.noContent().build();
    }
}
