package com.poemaster.service.map.impl;

import com.poemaster.dto.map.*;
import com.poemaster.entity.map.CityPoetry;
import com.poemaster.entity.map.MapChallenge;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.CityPoetryMapper;
import com.poemaster.mapper.map.MapChallengeMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapChallengeServiceImplTest {

    @Mock
    private MapChallengeMapper mapChallengeMapper;

    @Mock
    private CityPoetryMapper cityPoetryMapper;

    @Mock
    private PoetryMapper poetryMapper;

    @InjectMocks
    private MapChallengeServiceImpl mapChallengeService;

    @Test
    void startChallenge_returnsResponse() {
        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");
        city.setDeleted(0);

        Poetry p1 = new Poetry();
        p1.setId(1L);
        p1.setTitle("静夜思");
        p1.setContent("床前明月光");
        p1.setDeleted(0);

        when(cityPoetryMapper.selectById(1L)).thenReturn(city);
        when(poetryMapper.selectList(any())).thenReturn(new java.util.ArrayList<>(List.of(p1)));
        when(mapChallengeMapper.insert(any(MapChallenge.class))).thenAnswer(inv -> {
            MapChallenge c = inv.getArgument(0);
            c.setId(100L);
            return 1;
        });

        ChallengeStartResponse response = mapChallengeService.startChallenge(1L, 1L);

        assertNotNull(response);
        assertEquals(100L, response.getChallengeId());
        assertNotNull(response.getQuestions());
    }

    @Test
    void submitAnswer_correct_updatesScore() {
        MapChallenge challenge = new MapChallenge();
        challenge.setId(1L);
        challenge.setUserId(1L);
        challenge.setStatus("in_progress");
        challenge.setTotalQuestions(5);
        challenge.setCorrectCount(0);
        challenge.setScore(0);
        challenge.setDeleted(0);

        Poetry poetry = new Poetry();
        poetry.setId(1L);
        poetry.setTitle("静夜思");

        when(mapChallengeMapper.selectById(1L)).thenReturn(challenge);
        when(poetryMapper.selectById(1L)).thenReturn(poetry);

        ChallengeSubmitRequest request = new ChallengeSubmitRequest();
        request.setChallengeId(1L);
        request.setQuestionId(1L);
        request.setAnswer("静夜思");

        ChallengeSubmitResponse response = mapChallengeService.submitAnswer(1L, request);

        assertTrue(response.getCorrect());
        assertEquals(20, response.getCurrentScore());
        verify(mapChallengeMapper).updateById(any(MapChallenge.class));
    }

    @Test
    void finishChallenge_returnsResult() {
        MapChallenge challenge = new MapChallenge();
        challenge.setId(1L);
        challenge.setUserId(1L);
        challenge.setCityId(1L);
        challenge.setStatus("in_progress");
        challenge.setTotalQuestions(5);
        challenge.setCorrectCount(3);
        challenge.setScore(60);
        challenge.setDeleted(0);

        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");

        when(mapChallengeMapper.selectById(1L)).thenReturn(challenge);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);

        ChallengeResultResponse response = mapChallengeService.finishChallenge(1L, 1L);

        assertNotNull(response);
        assertEquals(3, response.getCorrectCount());
        assertEquals("长安", response.getCityName());
        assertTrue(response.getCityUnlocked());
        verify(mapChallengeMapper).updateById(any(MapChallenge.class));
    }

    @Test
    void getResult_returnsResult() {
        MapChallenge challenge = new MapChallenge();
        challenge.setId(1L);
        challenge.setUserId(1L);
        challenge.setCityId(1L);
        challenge.setStatus("finished");
        challenge.setTotalQuestions(5);
        challenge.setCorrectCount(2);
        challenge.setScore(40);
        challenge.setDeleted(0);

        CityPoetry city = new CityPoetry();
        city.setId(1L);
        city.setCityName("长安");

        when(mapChallengeMapper.selectById(1L)).thenReturn(challenge);
        when(cityPoetryMapper.selectById(1L)).thenReturn(city);

        ChallengeResultResponse response = mapChallengeService.getResult(1L, 1L);

        assertNotNull(response);
        assertEquals(2, response.getCorrectCount());
        assertFalse(response.getCityUnlocked());
    }
}
