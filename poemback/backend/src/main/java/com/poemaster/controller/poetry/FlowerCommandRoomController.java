package com.poemaster.controller.poetry;

import com.poemaster.dto.Result;
import com.poemaster.dto.poetry.*;
import com.poemaster.service.poetry.FlowerCommandMatchService;
import com.poemaster.service.poetry.FlowerCommandRoomService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/poetry-games/flower-command")
@RequiredArgsConstructor
public class FlowerCommandRoomController {

    private final FlowerCommandRoomService flowerCommandRoomService;
    private final FlowerCommandMatchService flowerCommandMatchService;

    @PostMapping("/rooms/match")
    public Result<MatchResponse> startMatch(@RequestBody @Valid MatchRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        try {
            return Result.success(flowerCommandMatchService.startMatch(userId, request.getKeyword(), request.getMode()));
        } catch (Exception e) {
            log.error("startMatch failed: userId={}, keyword={}, mode={}", userId, request.getKeyword(), request.getMode(), e);
            throw e;
        }
    }

    @GetMapping("/rooms/match/{matchId}")
    public Result<MatchResponse> getMatchStatus(@PathVariable String matchId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandMatchService.getMatchStatus(userId, matchId));
    }

    @PostMapping("/rooms/match/{matchId}/cancel")
    public Result<Void> cancelMatch(@PathVariable String matchId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        flowerCommandMatchService.cancelMatch(userId, matchId);
        return Result.success(null);
    }

    @PostMapping("/rooms")
    public Result<RoomResponse> createRoom(@Valid @RequestBody RoomCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.createRoom(userId, request));
    }

    @PostMapping("/rooms/{roomId}/join")
    public Result<RoomResponse> joinRoom(@PathVariable Long roomId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.joinRoom(userId, roomId));
    }

    @PostMapping("/rooms/{roomId}/ready")
    public Result<RoomResponse> readyRoom(@PathVariable Long roomId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.readyRoom(userId, roomId));
    }

    @PostMapping("/rooms/{roomId}/submit")
    public Result<RoomResponse> submitRoomPoem(@PathVariable Long roomId,
                                                @Valid @RequestBody RoomSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.submitPoem(userId, roomId, request));
    }

    @PostMapping("/rooms/{roomId}/forfeit")
    public Result<RoomResponse> forfeitRoom(@PathVariable Long roomId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.forfeitRoom(userId, roomId));
    }

    @GetMapping("/rooms/{roomId}/result")
    public Result<RoomResultResponse> getRoomResult(@PathVariable Long roomId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.getResult(userId, roomId));
    }

    @GetMapping("/rooms/{roomId}")
    public Result<RoomResponse> getRoomState(@PathVariable Long roomId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(flowerCommandRoomService.getRoomState(userId, roomId));
    }
}
