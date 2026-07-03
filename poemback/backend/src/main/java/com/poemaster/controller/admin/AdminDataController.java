package com.poemaster.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.Result;
import com.poemaster.dto.common.PageResult;
import com.poemaster.entity.achievement.UserAchievement;
import com.poemaster.entity.feedback.Feedback;
import com.poemaster.entity.map.City;
import com.poemaster.entity.map.CityPoetry;
import com.poemaster.entity.map.ScenicSpot;
import com.poemaster.entity.point.PointTask;
import com.poemaster.mapper.achievement.UserAchievementMapper;
import com.poemaster.mapper.feedback.FeedbackMapper;
import com.poemaster.mapper.map.CityMapper;
import com.poemaster.mapper.map.CityPoetryMapper;
import com.poemaster.mapper.map.ScenicSpotMapper;
import com.poemaster.mapper.point.PointTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理后台 — 通用数据管理控制器。
 * 统一管理 Feedback / PointTask / City / CityPoetry / ScenicSpot 的 CRUD。
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminDataController {

    private final FeedbackMapper feedbackMapper;
    private final PointTaskMapper pointTaskMapper;
    private final CityMapper cityMapper;
    private final CityPoetryMapper cityPoetryMapper;
    private final ScenicSpotMapper scenicSpotMapper;
    private final UserAchievementMapper userAchievementMapper;

    // ==================== Feedback ====================

    @GetMapping("/feedbacks")
    public Result<IPage<Feedback>> listFeedbacks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(feedbackMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Feedback>()
                        .orderByDesc(Feedback::getCreatedAt)));
    }

    @GetMapping("/feedbacks/{id}")
    public Result<Feedback> getFeedback(@PathVariable Long id) {
        return Result.success(feedbackMapper.selectById(id));
    }

    @PutMapping("/feedbacks/{id}")
    public Result<Void> updateFeedback(@PathVariable Long id, @RequestBody Feedback feedback) {
        feedback.setId(id);
        feedbackMapper.updateById(feedback);
        return Result.success(null);
    }

    @DeleteMapping("/feedbacks/{id}")
    public Result<Void> deleteFeedback(@PathVariable Long id) {
        feedbackMapper.deleteById(id);
        return Result.success(null);
    }

    // ==================== PointTask ====================

    @GetMapping("/point-tasks")
    public Result<IPage<PointTask>> listPointTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(pointTaskMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<PointTask>()
                        .orderByAsc(PointTask::getSortOrder)));
    }

    @GetMapping("/point-tasks/{id}")
    public Result<PointTask> getPointTask(@PathVariable Long id) {
        return Result.success(pointTaskMapper.selectById(id));
    }

    @PostMapping("/point-tasks")
    public Result<Void> createPointTask(@RequestBody PointTask task) {
        pointTaskMapper.insert(task);
        return Result.success(null);
    }

    @PutMapping("/point-tasks/{id}")
    public Result<Void> updatePointTask(@PathVariable Long id, @RequestBody PointTask task) {
        task.setId(id);
        pointTaskMapper.updateById(task);
        return Result.success(null);
    }

    @DeleteMapping("/point-tasks/{id}")
    public Result<Void> deletePointTask(@PathVariable Long id) {
        pointTaskMapper.deleteById(id);
        return Result.success(null);
    }

    // ==================== City ====================

    @GetMapping("/cities")
    public Result<IPage<City>> listCities(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(cityMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<City>()
                        .orderByAsc(City::getId)));
    }

    @GetMapping("/cities/{id}")
    public Result<City> getCity(@PathVariable Long id) {
        return Result.success(cityMapper.selectById(id));
    }

    @PostMapping("/cities")
    public Result<Void> createCity(@RequestBody City city) {
        cityMapper.insert(city);
        return Result.success(null);
    }

    @PutMapping("/cities/{id}")
    public Result<Void> updateCity(@PathVariable Long id, @RequestBody City city) {
        city.setId(id);
        cityMapper.updateById(city);
        return Result.success(null);
    }

    @DeleteMapping("/cities/{id}")
    public Result<Void> deleteCity(@PathVariable Long id) {
        cityMapper.deleteById(id);
        return Result.success(null);
    }

    // ==================== CityPoetry ====================

    @GetMapping("/city-poetries")
    public Result<IPage<CityPoetry>> listCityPoetries(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String cityCode) {
        LambdaQueryWrapper<CityPoetry> wrapper = new LambdaQueryWrapper<CityPoetry>()
                .orderByAsc(CityPoetry::getId);
        if (cityCode != null && !cityCode.isBlank()) {
            wrapper.eq(CityPoetry::getCityCode, cityCode);
        }
        return Result.success(cityPoetryMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/city-poetries/{id}")
    public Result<CityPoetry> getCityPoetry(@PathVariable Long id) {
        return Result.success(cityPoetryMapper.selectById(id));
    }

    @PostMapping("/city-poetries")
    public Result<Void> createCityPoetry(@RequestBody CityPoetry cityPoetry) {
        cityPoetryMapper.insert(cityPoetry);
        return Result.success(null);
    }

    @PutMapping("/city-poetries/{id}")
    public Result<Void> updateCityPoetry(@PathVariable Long id, @RequestBody CityPoetry cityPoetry) {
        cityPoetry.setId(id);
        cityPoetryMapper.updateById(cityPoetry);
        return Result.success(null);
    }

    @DeleteMapping("/city-poetries/{id}")
    public Result<Void> deleteCityPoetry(@PathVariable Long id) {
        cityPoetryMapper.deleteById(id);
        return Result.success(null);
    }

    // ==================== ScenicSpot ====================

    @GetMapping("/scenic-spots")
    public Result<IPage<ScenicSpot>> listScenicSpots(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(scenicSpotMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ScenicSpot>()
                        .orderByAsc(ScenicSpot::getId)));
    }

    @GetMapping("/scenic-spots/{id}")
    public Result<ScenicSpot> getScenicSpot(@PathVariable Long id) {
        return Result.success(scenicSpotMapper.selectById(id));
    }

    @PostMapping("/scenic-spots")
    public Result<Void> createScenicSpot(@RequestBody ScenicSpot spot) {
        scenicSpotMapper.insert(spot);
        return Result.success(null);
    }

    @PutMapping("/scenic-spots/{id}")
    public Result<Void> updateScenicSpot(@PathVariable Long id, @RequestBody ScenicSpot spot) {
        spot.setId(id);
        scenicSpotMapper.updateById(spot);
        return Result.success(null);
    }

    @DeleteMapping("/scenic-spots/{id}")
    public Result<Void> deleteScenicSpot(@PathVariable Long id) {
        scenicSpotMapper.deleteById(id);
        return Result.success(null);
    }

    // ==================== UserAchievement (成就管理) ====================

    @GetMapping("/achievements")
    public Result<IPage<UserAchievement>> listAchievements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(userAchievementMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<UserAchievement>()
                        .orderByDesc(UserAchievement::getGrantedAt)));
    }

    @GetMapping("/achievements/{id}")
    public Result<UserAchievement> getAchievement(@PathVariable Long id) {
        return Result.success(userAchievementMapper.selectById(id));
    }

    @PutMapping("/achievements/{id}")
    public Result<Void> updateAchievement(@PathVariable Long id, @RequestBody UserAchievement achievement) {
        achievement.setId(id);
        userAchievementMapper.updateById(achievement);
        return Result.success(null);
    }

    @DeleteMapping("/achievements/{id}")
    public Result<Void> deleteAchievement(@PathVariable Long id) {
        userAchievementMapper.deleteById(id);
        return Result.success(null);
    }
}
