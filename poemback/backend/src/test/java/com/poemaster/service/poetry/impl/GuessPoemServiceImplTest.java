package com.poemaster.service.poetry.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.poetry.*;
import com.poemaster.entity.poetry.GuessPoemHistory;
import com.poemaster.entity.poetry.GuessPoemWrongBook;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.poetry.GuessPoemHistoryMapper;
import com.poemaster.mapper.poetry.GuessPoemWrongBookMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import com.poemaster.service.poetry.support.AiProviderClient;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuessPoemServiceImplTest {

    @Mock
    private PoetryMapper poetryMapper;

    @Mock
    private GuessPoemWrongBookMapper wrongBookMapper;

    @Mock
    private GuessPoemHistoryMapper historyMapper;

    @Mock
    private RedisCacheHelper redisCacheHelper;

    @Mock
    private AiProviderClient aiProviderClient;

    @InjectMocks
    private GuessPoemServiceImpl guessPoemService;

    @Test
    void getQuestion_returnsQuestionWithOptions() {
        Poetry poetry = new Poetry();
        poetry.setId(1L);
        poetry.setTitle("静夜思");
        poetry.setContent("床前明月光，疑是地上霜。");
        poetry.setImageUrl("http://example.com/img.png");
        poetry.setTags("思乡,月亮");
        poetry.setDeleted(0);

        when(poetryMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(poetry));
        when(redisCacheHelper.increment(anyString(), eq(1L))).thenReturn(42L);

        GuessPoemQuestionResponse response = guessPoemService.getQuestion();

        assertNotNull(response);
        assertEquals(42L, response.getQuestionId());
        assertEquals("http://example.com/img.png", response.getImageUrl());
        assertNotNull(response.getOptions());
        assertTrue(response.getOptions().contains("静夜思"));
        verify(redisCacheHelper).set(eq("guess:question:42"), eq("1"), anyLong(), any());
    }

    @Test
    void getQuestion_emptyDatabase_throwsException() {
        when(poetryMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of());

        assertThrows(BusinessException.class, () -> guessPoemService.getQuestion());
    }

    @Test
    void submitAnswer_correct_returnsTrue() {
        Poetry poetry = new Poetry();
        poetry.setId(1L);
        poetry.setTitle("静夜思");

        when(redisCacheHelper.get("guess:question:42")).thenReturn("1");
        when(poetryMapper.selectById(1L)).thenReturn(poetry);

        GuessPoemAnswerRequest request = new GuessPoemAnswerRequest();
        request.setAnswer("静夜思");

        Boolean result = guessPoemService.submitAnswer(42L, request);

        assertTrue(result);
    }

    @Test
    void submitAnswer_wrong_returnsFalse() {
        Poetry poetry = new Poetry();
        poetry.setId(1L);
        poetry.setTitle("静夜思");

        when(redisCacheHelper.get("guess:question:42")).thenReturn("1");
        when(poetryMapper.selectById(1L)).thenReturn(poetry);

        GuessPoemAnswerRequest request = new GuessPoemAnswerRequest();
        request.setAnswer("春晓");

        Boolean result = guessPoemService.submitAnswer(42L, request);

        assertFalse(result);
    }

    @Test
    void submitAnswer_expiredQuestion_throwsException() {
        when(redisCacheHelper.get("guess:question:42")).thenReturn(null);

        GuessPoemAnswerRequest request = new GuessPoemAnswerRequest();
        request.setAnswer("静夜思");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> guessPoemService.submitAnswer(42L, request));
        assertEquals("题目已过期或不存在", ex.getMessage());
    }

    @Test
    void getQuestions_returnsList() {
        Poetry p1 = new Poetry();
        p1.setId(1L);
        p1.setTitle("静夜思");
        p1.setDeleted(0);
        Poetry p2 = new Poetry();
        p2.setId(2L);
        p2.setTitle("春晓");
        p2.setDeleted(0);

        when(poetryMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(new java.util.ArrayList<>(List.of(p1, p2)));
        when(redisCacheHelper.increment(anyString(), eq(1L))).thenReturn(1L, 2L);

        List<GuessPoemQuestionResponse> result = guessPoemService.getQuestions();

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void startSession_returnsSessionWithQuestions() {
        Poetry p1 = new Poetry();
        p1.setId(1L);
        p1.setTitle("静夜思");
        p1.setDeleted(0);

        when(poetryMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(p1));
        when(redisCacheHelper.increment(anyString(), eq(1L))).thenReturn(1L);

        GuessPoemSessionStartResponse response = guessPoemService.startSession(1L);

        assertNotNull(response);
        assertNotNull(response.getSessionId());
        assertNotNull(response.getQuestions());
        verify(redisCacheHelper).setObject(anyString(), any(Map.class), anyLong(), any());
    }

    @Test
    void finishSession_calculatesScoreAndSaves() {
        Poetry p1 = new Poetry();
        p1.setId(1L);
        p1.setTitle("静夜思");

        when(redisCacheHelper.getObject(anyString(), any(Class.class)))
                .thenReturn(Map.of("poetryIds", List.of(1L), "startedAt", System.currentTimeMillis()));
        when(poetryMapper.selectById(1L)).thenReturn(p1);
        when(wrongBookMapper.insert(any(GuessPoemWrongBook.class))).thenReturn(1);
        when(historyMapper.insert(any(GuessPoemHistory.class))).thenReturn(1);

        GuessPoemSessionFinishRequest request = new GuessPoemSessionFinishRequest();
        request.setSessionId("test-session");
        GuessPoemSessionFinishRequest.AnswerItem answer = new GuessPoemSessionFinishRequest.AnswerItem();
        answer.setQuestionId(1L);
        answer.setAnswer("春晓");
        answer.setCorrect(false);
        request.setAnswers(List.of(answer));

        GuessPoemSessionFinishResponse response = guessPoemService.finishSession(1L, request);

        assertNotNull(response);
        assertEquals(0, response.getCorrectCount());
        assertEquals(0, response.getScore());
        verify(wrongBookMapper).insert(any(GuessPoemWrongBook.class));
        verify(historyMapper).insert(any(GuessPoemHistory.class));
        verify(redisCacheHelper).delete(anyString());
    }

    @Test
    void getWrongBook_returnsList() {
        GuessPoemWrongBook wrong = new GuessPoemWrongBook();
        wrong.setId(1L);
        wrong.setUserId(1L);
        wrong.setPoetryTitle("静夜思");

        when(wrongBookMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(wrong));

        List<GuessPoemWrongBookResponse> result = guessPoemService.getWrongBook(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("静夜思", result.get(0).getPoetryTitle());
    }

    @Test
    void getHistory_returnsPageResult() {
        when(historyMapper.selectPage(any(), any(LambdaQueryWrapper.class)))
                .thenReturn(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 20, 0));

        PageResult<GuessPoemHistoryResponse> result = guessPoemService.getHistory(1L, 1, 20);

        assertNotNull(result);
        assertNotNull(result.getList());
    }

    @Test
    void generateImages_returnsResponse() {
        GuessPoemImageRequest request = new GuessPoemImageRequest();
        request.setQuestionId(1L);
        request.setTitle("静夜思");
        GuessPoemImageRequest.Scene scene = new GuessPoemImageRequest.Scene();
        scene.setId("scene-1");
        scene.setTitle("月下思乡");
        scene.setClue("月光与故乡");
        request.setScenes(List.of(scene));
        when(aiProviderClient.generateImage(anyString(), anyString())).thenReturn("http://example.com/ai.png");
        when(aiProviderClient.imageMeta(eq(1), eq(1))).thenReturn(Map.of("source", "ai"));

        GuessPoemImageResponse response = guessPoemService.generateImages(1L, request);

        assertNotNull(response);
        assertEquals("http://example.com/ai.png", response.getImageUrl());
        assertEquals("ai", response.getMeta().get("source"));
    }
}
