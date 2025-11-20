package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.TargetRequest;
import com.example.FinanceManagement.DTO.TargetResponse;
import com.example.FinanceManagement.model.Target;
import com.example.FinanceManagement.service.TargetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/targets")
public class TargetController {

    private final TargetService targetService;

    // ---------------------- GET ----------------------
    @Operation(
            summary = "Lấy danh sách mục tiêu tài chính",
            description = "Trả về danh sách tất cả các mục tiêu (Target) của người dùng hiện tại."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Target.class)))
    })
    @GetMapping
    public ResponseEntity<List<Target>> getTargetsController() {
        return ResponseEntity.ok(targetService.getTargets());
    }

    // ---------------------- POST ----------------------
    @Operation(
            summary = "Tạo mới mục tiêu tài chính",
            description = "Thêm mới một mục tiêu tài chính cho người dùng. Bao gồm tên mục tiêu, số tiền cần đạt, và hạn đạt được."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo mục tiêu thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TargetResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ hoặc mục tiêu trùng tên",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<TargetResponse> createTargetController(@Valid @RequestBody TargetRequest request) {
        return ResponseEntity.ok(targetService.createTarget(request));
    }

    // ---------------------- PUT ----------------------
    @Operation(
            summary = "Cập nhật mục tiêu tài chính",
            description = "Cập nhật thông tin của mục tiêu theo ID, bao gồm tên, số tiền, và thời hạn."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TargetResponse.class))),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy mục tiêu cần cập nhật",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<TargetResponse> updateTargetController(
            @PathVariable Integer id, @Valid
            @RequestBody TargetRequest request) {
        return ResponseEntity.ok(targetService.updateTarget(id, request));
    }

    // ---------------------- DELETE ----------------------
    @Operation(
            summary = "Xóa mục tiêu tài chính",
            description = "Xóa một mục tiêu theo ID. Nếu mục tiêu không tồn tại, trả về lỗi 404."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa mục tiêu thành công", content = @Content),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy mục tiêu cần xóa", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTargetController(@PathVariable Integer id) {
        targetService.deleteTarget(id);
        return ResponseEntity.noContent().build();
    }
}
