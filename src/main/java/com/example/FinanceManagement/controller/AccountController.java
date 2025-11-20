package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.AccountRequest;
import com.example.FinanceManagement.DTO.AccountResponse;
import com.example.FinanceManagement.model.Account;
import com.example.FinanceManagement.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.Parameter;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    @Operation(summary = "Tạo tài khoản mới",
            description = "Nhận dữ liệu từ AccountRequest để tạo tài khoản và trả về AccountResponse")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo tài khoản thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    })
    @PostMapping
    public ResponseEntity<AccountResponse> createAccountController(@Valid
            @RequestBody(description = "Thông tin tài khoản mới", required = true,
                    content = @Content(schema = @Schema(implementation = AccountRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody AccountRequest accountRequest){
        return ResponseEntity.ok(accountService.createAccount(accountRequest));
    }

    @Operation(summary = "Lấy danh sách tất cả tài khoản")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Danh sách tài khoản",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Account.class)))
    })
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAccountController(){
        return ResponseEntity.ok(accountService.getAccountList());
    }

    @Operation(summary = "Xóa tài khoản theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID của tài khoản cần xóa", required = true)
            @PathVariable Integer id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Cập nhật tài khoản theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AccountResponse.class))),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy tài khoản")
    })
    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> update(
            @Parameter(description = "ID của tài khoản cần cập nhật", required = true)
            @PathVariable Integer id, @Valid
            @RequestBody(description = "Thông tin tài khoản cập nhật", required = true,
                    content = @Content(schema = @Schema(implementation = AccountRequest.class)))
            @org.springframework.web.bind.annotation.RequestBody AccountRequest accountRequest){
        return ResponseEntity.ok(accountService.updateAccount(id, accountRequest));
    }
}

