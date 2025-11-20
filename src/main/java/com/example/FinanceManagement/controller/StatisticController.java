package com.example.FinanceManagement.controller;

import com.example.FinanceManagement.service.StatisticService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Statistic Controller", description = "API thống kê chi tiêu, cân bằng ngân sách và cảnh báo tài chính")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/statistics")
public class StatisticController {

    private final StatisticService statisticService;

    // ---------------------- DAILY SPEND ----------------------
    @Operation(
            summary = "Dự đoán balance với mức chi tiêu hiện tại ",
            description = "Tính toán Ddự đoán balance với mức chi tiêu hiện tại trong tháng hiện tại."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về dự đoán balance với mức chi tiêu hiện tại",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{ \"futureBalance\": 120000.0 }")))
    })
    @GetMapping("/futureBalance")
    public ResponseEntity<Map<String, Double>> futureBalance() {
        Double result = statisticService.forecastFutureBalance();
        return ResponseEntity.ok(Map.of("futureBalance", result));
    }

    // ---------------------- EXPENSE ALERT ----------------------
    @Operation(
            summary = "Cảnh báo chi tiêu theo danh mục",
            description = "Kiểm tra chi tiêu của người dùng trong một danh mục cụ thể (category) và cảnh báo nếu vượt quá hạn mức."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về cảnh báo chi tiêu thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{ \"expenseAlert\": \"Chi tiêu trong danh mục Ăn uống vượt quá 20% ngân sách!\" }"))),
            @ApiResponse(responseCode = "400", description = "Thiếu hoặc sai tên danh mục", content = @Content)
    })
    @GetMapping("/expenseAlert")
    public ResponseEntity<Map<String, String>> getExpenseAlertController() {

        String result = statisticService.alertExpense();
        return ResponseEntity.ok(Map.of("expenseAlert", result));
    }

    // ---------------------- REBALANCING BUDGET ----------------------
    @Operation(
            summary = "Gợi ý cân bằng ngân sách",
            description = "Phân tích ngân sách của người dùng và gợi ý cách điều chỉnh từ các danh mục dương sang danh mục âm."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về gợi ý cân bằng ngân sách thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{ \"Ăn uống\": \"Dương 200000\", \"Giải trí\": \"Âm 100000\" }")))
    })
    @GetMapping("/rebalances")
    public ResponseEntity<Map<String, String>> getRebalancingBudgetController() {
        return ResponseEntity.ok(statisticService.getRebalancingBudget());
    }

    // ---------------------- TARGET ALERT ----------------------
    @Operation(
            summary = "Cảnh báo tiến độ đạt mục tiêu",
            description = "Đưa ra cảnh báo nếu người dùng đang chậm tiến độ so với mục tiêu tài chính đã đặt."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về cảnh báo tiến độ mục tiêu thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{ \"targetAlert\": \"Bạn đang chậm 10% so với tiến độ đạt mục tiêu tiết kiệm!\" }")))
    })
    @GetMapping("/targetAlert")
    public ResponseEntity<Map<String, String>> getAlertTargetController() {
        return ResponseEntity.ok(Map.of("targetAlert", statisticService.alertTarget()));
    }

    // ---------------------- TARGET RANK ALERT ----------------------
    @Operation(
            summary = "Cảnh báo tiến độ đạt mục tiêu theo xếp hạng",
            description = "Đưa ra cảnh báo nếu người dùng đang chậm tiến độ hoặc đã hoàn thành bảng mục tiêu tài chính đã đặt."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trả về cảnh báo tiến độ mục tiêu thành công",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(example = "{ \"targetReach\": \"Đã đạt đến target A\" }")))
    })
    @GetMapping("/targetRankAlert")
    public ResponseEntity<Map<String, String>> gettargetRankAlertController(){
        return ResponseEntity.ok(statisticService.targetRankAlert());
    }
}
