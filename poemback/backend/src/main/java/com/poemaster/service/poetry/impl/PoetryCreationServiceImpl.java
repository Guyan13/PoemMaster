package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.poetry.*;
import com.poemaster.entity.poetry.PoetryCreation;
import com.poemaster.entity.user.User;
import com.poemaster.enums.ContentStatus;
import com.poemaster.enums.ContentType;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.poetry.PoetryCreationMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.poetry.AiReviewService;
import com.poemaster.service.poetry.PoetryCreationService;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.service.review.ContentReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PoetryCreationServiceImpl implements PoetryCreationService {

    private static final List<String> THEMES = List.of(
            "春", "夏", "秋", "冬", "花", "月", "山水", "送别", "思乡", "咏史"
    );

    private final PoetryCreationMapper poetryCreationMapper;
    private final ContentReviewService contentReviewService;
    private final AiReviewService aiReviewService;
    private final UserMapper userMapper;
    private final AiProviderClient aiProviderClient;

    @Override
    public List<String> getThemes() {
        return THEMES;
    }

    @Override
    public AiCreationGenerateResponse generateCreation(Long userId, AiCreationGenerateRequest request) {
        AiCreationGenerateResponse response = new AiCreationGenerateResponse();
        String theme = request.getTheme();
        response.setInspiration("以\"" + theme + "\"为题，可借鉴古人借景抒情之法，起笔写景，中篇转入情思，末句留白。");
        response.setSuggestedTitle(theme + "吟");
        response.setSuggestedOpening("" + theme + "何处不风流，");

        if (request.getMode() != null) {
            try {
                String templateHint = buildTemplateHint(request.getTemplateName());
                String system = "你是中文古诗词创作助手，根据主题和体裁创作一首古诗。尽量保证格式与经典作品一致。只返回 JSON：{\"poem\":\"诗句\",\"words\":[\"炼字1\"],\"tip\":\"炼字建议\"}。";
                String userPrompt = "主题：" + theme
                        + "，体裁：" + request.getMode()
                        + (request.getTemplateName() != null && !request.getTemplateName().isBlank()
                                ? "（" + request.getTemplateName() + "）" : "")
                        + templateHint;
                com.fasterxml.jackson.databind.JsonNode data = aiProviderClient.completeJson(
                        system, userPrompt, 0.72, 800);
                String poem = aiProviderClient.text(data, "poem", "content");
                if (poem.isBlank()) {
                    poem = aiProviderClient.text(data, "title", "text", "result", "output");
                }
                if (!poem.isBlank()) {
                    response.setPoem(poem);
                }
                response.setAiMeta(aiProviderClient.textMeta());
            } catch (Exception e) {
                log.warn("AI generateCreation failed, fallback to empty poem: {}", e.getMessage());
            }
        }
        return response;
    }

    private String buildTemplateHint(String templateName) {
        if (templateName == null || templateName.isBlank()) return "";
        return switch (templateName) {
            case "七言绝句" -> "\n格式要求：四句，每句七字，押韵（一、二、四句押同韵）。";
            case "五言律诗" -> "\n格式要求：八句，每句五字，中间两联对仗，押平声韵。";
            case "满江红" -> "\n格式要求：双调九十三字，上阕四仄韵，下阕五仄韵，多用入声韵。";
            case "水调歌头" -> "\n格式要求：双调九十五字，上阕九句四平韵，下阕十句四平韵。";
            case "雨霖铃" -> "\n格式要求：双调一百三字，上阕十句六仄韵，下阕九句四仄韵。";
            case "自由体" -> "\n格式要求：不限制字数、行数和格律，自由发挥。";
            default -> "\n请按照" + templateName + "的格律格式创作。";
        };
    }

    @Override
    public AiReviewResult reviewCreation(Long userId, AiCreationReviewRequest request) {
        return aiReviewService.review(request.getTheme(), request.getContent());
    }

    @Override
    public CreationResponse create(Long userId, CreationRequest request) {
        log.info("[创作] 创建请求 userId={} theme={} title={} contentLen={}", 
            userId, request.getTheme(), request.getTitle(), 
            request.getContent() != null ? request.getContent().length() : 0);
        try {
            PoetryCreation creation = new PoetryCreation();
            creation.setUserId(userId);
            creation.setTitle(request.getTitle() != null && !request.getTitle().isBlank() ? request.getTitle() : null);
            creation.setTheme(request.getTheme());
            creation.setContent(request.getContent());
            creation.setIsPublished(false);
            creation.setStatus(ContentStatus.SUBMITTED.getCode());
            poetryCreationMapper.insert(creation);
            log.info("[创作] 入库成功 id={}", creation.getId());
            try {
                contentReviewService.submit(ContentType.POETRY_CREATION, creation.getId(), userId, creation.getContent());
            } catch (Exception e) {
                log.warn("[创作] 提交审核异常 id={} msg={}", creation.getId(), e.getMessage(), e);
            }
            try {
                aiReviewService.reviewAsync(creation.getId(), creation.getTheme(), creation.getContent());
            } catch (Exception e) {
                log.warn("[创作] 发起AI评审异常 id={} msg={}", creation.getId(), e.getMessage(), e);
            }
            return convertToResponse(creation);
        } catch (Exception e) {
            log.error("[创作] 创建异常", e);
            throw e;
        }
    }

    @Override
    public CreationResponse getById(Long id) {
        PoetryCreation creation = poetryCreationMapper.selectById(id);
        if (creation == null || creation.getDeleted() == 1) {
            throw new BusinessException("创作不存在");
        }
        return convertToResponse(creation);
    }

    @Override
    public void publish(Long userId, Long id) {
        log.info("[创作] 发布请求 userId={} id={}", userId, id);
        PoetryCreation creation = poetryCreationMapper.selectById(id);
        if (creation == null || creation.getDeleted() == 1) {
            log.warn("[创作] 发布失败-创作不存在 userId={} id={}", userId, id);
            throw new BusinessException("创作不存在");
        }
        if (!creation.getUserId().equals(userId)) {
            log.warn("[创作] 发布失败-无权操作 userId={} id={} owner={}", userId, id, creation.getUserId());
            throw new BusinessException(403, "无权操作");
        }
        creation.setIsPublished(true);
        poetryCreationMapper.updateById(creation);
        log.info("[创作] 发布成功 id={}", id);
    }

    @Override
    public void triggerAiReview(Long userId, Long creationId) {
        PoetryCreation creation = poetryCreationMapper.selectById(creationId);
        if (creation == null || creation.getDeleted() == 1) {
            throw new BusinessException("创作不存在");
        }
        if (!creation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        aiReviewService.reviewAsync(creationId, creation.getTheme(), creation.getContent());
    }

    @Override
    public List<CreationResponse> listByUser(Long userId) {
        List<PoetryCreation> list = poetryCreationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PoetryCreation>()
                        .eq(PoetryCreation::getUserId, userId)
                        .eq(PoetryCreation::getDeleted, 0)
                        .orderByDesc(PoetryCreation::getCreatedAt));
        return list.stream().map(this::convertToResponse).toList();
    }

    private CreationResponse convertToResponse(PoetryCreation creation) {
        CreationResponse response = new CreationResponse();
        BeanUtils.copyProperties(creation, response);
        return response;
    }

    @Override
    public List<CreationRankingResponse> getRankings() {
        LambdaQueryWrapper<PoetryCreation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PoetryCreation::getIsPublished, true)
               .eq(PoetryCreation::getDeleted, 0)
               .orderByDesc(PoetryCreation::getAiScore)
               .last("LIMIT 20");
        List<PoetryCreation> list = poetryCreationMapper.selectList(wrapper);
        return list.stream().map(c -> {
            CreationRankingResponse resp = new CreationRankingResponse();
            resp.setId(c.getId());
            resp.setTitle(c.getTitle() != null && !c.getTitle().isBlank() ? c.getTitle() : c.getTheme());
            User user = userMapper.selectById(c.getUserId());
            resp.setAuthor(user != null ? user.getNickname() : "匿名用户");
            resp.setScore(c.getAiScore());
            resp.setLikeCount(c.getLikeCount());
            return resp;
        }).toList();
    }

    @Override
    public CreationResponse updateCreation(Long userId, Long id, CreationUpdateRequest request) {
        PoetryCreation creation = poetryCreationMapper.selectById(id);
        if (creation == null || creation.getDeleted() == 1) {
            throw new BusinessException("创作不存在");
        }
        if (!creation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (request.getTitle() != null) {
            creation.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            creation.setContent(request.getContent());
        }
        if (request.getTheme() != null) {
            creation.setTheme(request.getTheme());
        }
        poetryCreationMapper.updateById(creation);
        return convertToResponse(creation);
    }

    @Override
    public void deleteCreation(Long userId, Long id) {
        PoetryCreation creation = poetryCreationMapper.selectById(id);
        if (creation == null || creation.getDeleted() == 1) {
            throw new BusinessException("创作不存在");
        }
        if (!creation.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        poetryCreationMapper.deleteById(id);
    }
}
