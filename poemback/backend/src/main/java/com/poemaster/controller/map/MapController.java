package com.poemaster.controller.map;

import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.map.*;
import com.poemaster.service.map.MapChallengeService;
import com.poemaster.service.map.MapRoomService;
import com.poemaster.service.map.MapService;
import com.poemaster.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;
    private final MapChallengeService mapChallengeService;
    private final MapRoomService mapRoomService;

    @GetMapping("/cities")
    public Result<List<CityResponse>> listCities() {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(mapService.listCities(userId));
    }

    @GetMapping("/cities/{cityId}")
    public Result<CityResponse> getCity(@PathVariable Long cityId) {
        Long userId = SecurityUtil.getCurrentUserId();
        return Result.success(mapService.getCityDetail(userId, cityId));
    }

    @PostMapping("/cities/{cityId}/unlock")
    public Result<Void> unlockCity(@PathVariable Long cityId,
                                    @Valid @RequestBody UnlockRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        mapService.unlockCity(userId, cityId, request);
        return Result.success(null);
    }

    @GetMapping("/rankings")
    public Result<PageResult<RankingResponse>> getRankings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(mapService.getPersonalRanking(page, size));
    }

    @GetMapping("/rankings/city-heat")
    public Result<PageResult<CityHeatRankingResponse>> getCityHeatRanking(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(mapService.getCityHeatRanking(page, size));
    }

    @GetMapping("/rankings/team-occupation")
    public Result<PageResult<TeamOccupationRankingResponse>> getTeamOccupationRanking(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(mapService.getTeamOccupationRanking(page, size));
    }

    @PostMapping("/cities/{cityId}/challenge/start")
    public Result<ChallengeStartResponse> startChallenge(@PathVariable Long cityId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapChallengeService.startChallenge(userId, cityId));
    }

    @PostMapping("/challenge/submit")
    public Result<ChallengeSubmitResponse> submitChallenge(
            @Valid @RequestBody ChallengeSubmitRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapChallengeService.submitAnswer(userId, request));
    }

    @PostMapping("/challenge/{challengeId}/finish")
    public Result<ChallengeResultResponse> finishChallenge(@PathVariable Long challengeId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapChallengeService.finishChallenge(userId, challengeId));
    }

    @GetMapping("/challenge/{challengeId}/result")
    public Result<ChallengeResultResponse> getChallengeResult(@PathVariable Long challengeId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapChallengeService.getResult(userId, challengeId));
    }

    @PostMapping("/rooms")
    public Result<Map<String, Object>> createMapRoom(@Valid @RequestBody MapRoomCreateRequest request) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapRoomService.createRoom(userId, request));
    }

    @GetMapping("/rooms/my")
    public Result<Map<String, Object>> getMyRoom() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        Map<String, Object> room = mapRoomService.getMyRoom(userId);
        return Result.success(room);
    }

    @PostMapping("/rooms/ready")
    public Result<Map<String, Object>> readyRoom() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(mapRoomService.readyRoom(userId));
    }
}
