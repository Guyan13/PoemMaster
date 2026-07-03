package com.poemaster.controller.map;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.FreeTicketSubmitRequest;
import com.poemaster.dto.map.ScenicSpotResponse;
import com.poemaster.service.map.FreeTicketService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 免票专栏控制器。
 */
@RestController
@RequestMapping("/api/v1/map/free-tickets")
@RequiredArgsConstructor
public class FreeTicketController {

    private final FreeTicketService freeTicketService;

    @GetMapping
    public Result<PageResult<ScenicSpotResponse>> listSpots(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String cityName) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        if (size > 100) {
            size = 100;
        }
        return Result.success(freeTicketService.listSpots(page, size, cityName));
    }

    @GetMapping("/{spotId}")
    public Result<ScenicSpotResponse> getSpotDetail(@PathVariable Long spotId) {
        SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(freeTicketService.getSpotDetail(spotId));
    }

    @PostMapping("/{spotId}/claim")
    public Result<Void> claimTicket(@PathVariable Long spotId, @RequestBody String answer) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        freeTicketService.claimTicket(userId, spotId, answer);
        return Result.success(null);
    }

    @PostMapping("/{spotId}/submit")
    public Result<Boolean> submitFreeTicketTask(@PathVariable Long spotId,
                                                 @Valid @RequestBody FreeTicketSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        Boolean passed = freeTicketService.submitTask(userId, spotId, request);
        return Result.success(passed);
    }
}
