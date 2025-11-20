package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.DTO.CategoryRequest;
import com.example.FinanceManagement.DTO.CategoryResponse;
import com.example.FinanceManagement.model.Category;
import com.example.FinanceManagement.service.CategoryService;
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
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // ---------------------- POST ----------------------
    @Operation(summary = "Tạo danh mục chi tiêu mới",
            description = "Thêm mới một danh mục chi tiêu (Category) cho người dùng.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo danh mục thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoryResponse.class))),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategoryController(@Valid @RequestBody CategoryRequest categoryRequest) {
        return ResponseEntity.ok(categoryService.createCategory(categoryRequest));
    }

    // ---------------------- GET ----------------------
    @Operation(summary = "Lấy danh sách danh mục chi tiêu",
            description = "Trả về tất cả danh mục chi tiêu mà người dùng đã tạo.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách danh mục thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Category.class)))
    })
    @GetMapping
    public ResponseEntity<List<Category>> getCategoryController() {
        return ResponseEntity.ok(categoryService.getCategoryList());
    }

    // ---------------------- DELETE ----------------------
    @Operation(summary = "Xóa danh mục chi tiêu",
            description = "Xóa danh mục chi tiêu theo ID. Nếu danh mục đang được dùng trong ngân sách hoặc giao dịch, có thể trả lỗi phù hợp.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa danh mục thành công",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục cần xóa",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // ---------------------- PUT ----------------------
    @Operation(summary = "Cập nhật danh mục chi tiêu",
            description = "Cập nhật thông tin của danh mục chi tiêu theo ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật danh mục thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CategoryResponse.class))),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy danh mục cần cập nhật",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(
            @PathVariable Integer id, @Valid
            @RequestBody CategoryRequest categoryRequest) {
        return ResponseEntity.ok(categoryService.updateCategory(id, categoryRequest));
    }
}
