package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.TransactionRequest;
import com.example.FinanceManagement.DTO.TransactionResponse;
import com.example.FinanceManagement.model.Transaction;
import com.example.FinanceManagement.service.TransactionService;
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

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    // ---------------------- GET ----------------------
    @Operation(
            summary = "Lấy danh sách giao dịch",
            description = "Trả về toàn bộ danh sách giao dịch (Transaction) của người dùng hiện tại."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách giao dịch thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Transaction.class)))
    })
    @GetMapping
    public ResponseEntity<List<Transaction>> getTransactionController() {
        return ResponseEntity.ok(transactionService.getTransaction());
    }

    // ---------------------- POST ----------------------
    @Operation(
            summary = "Tạo mới giao dịch",
            description = "Tạo một giao dịch mới. Nếu số tiền vượt quá số dư tài khoản, hệ thống sẽ báo lỗi."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo giao dịch thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Số tiền vượt quá tài khoản hoặc dữ liệu không hợp lệ",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<?> createTransactionController(@Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse response = transactionService.createTransaction(transactionRequest);

        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Tạo thất bại vì số tiền vượt quá tài khoản"));
        }

        return ResponseEntity.ok(response);
    }

    // ---------------------- PUT ----------------------
    @Operation(
            summary = "Cập nhật giao dịch",
            description = "Cập nhật thông tin của một giao dịch dựa trên ID. Nếu số tiền vượt quá tài khoản, hệ thống sẽ báo lỗi."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật giao dịch thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Số tiền vượt quá tài khoản hoặc dữ liệu không hợp lệ",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy giao dịch cần cập nhật",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransactionController(
            @PathVariable Integer id, @Valid
            @RequestBody TransactionRequest transactionRequest) {

        TransactionResponse response = transactionService.updateTransaction(id, transactionRequest);

        if (response == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Tạo thất bại vì số tiền vượt quá tài khoản"));
        }

        return ResponseEntity.ok(response);
    }

    // ---------------------- DELETE ----------------------
    @Operation(
            summary = "Xóa giao dịch",
            description = "Xóa một giao dịch dựa trên ID. Nếu giao dịch không tồn tại, trả về lỗi 404."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa giao dịch thành công", content = @Content),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy giao dịch cần xóa", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransactionController(@PathVariable Integer id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
