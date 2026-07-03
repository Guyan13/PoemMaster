package com.poemaster.service.poetry.impl;

import com.poemaster.dto.poetry.FlowerCommandResponse;
import com.poemaster.dto.poetry.FlowerCommandSubmitRequest;
import com.poemaster.entity.poetry.Poetry;
import com.poemaster.mapper.poetry.FlowerCommandMapper;
import com.poemaster.mapper.poetry.PoetryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PoetryGameServiceImplTest {

    @Mock
    private FlowerCommandMapper flowerCommandMapper;
    @Mock
    private PoetryMapper poetryMapper;

    @InjectMocks
    private PoetryGameServiceImpl poetryGameService;

    @Test
    void getRandomKeyword_returnsValidKeyword() {
        String keyword = poetryGameService.getRandomKeyword();
        assertNotNull(keyword);
        assertFalse(keyword.isEmpty());
    }

    @Test
    void submitFlowerCommand_noKeywordInInput_returnsInvalid() {
        FlowerCommandSubmitRequest request = new FlowerCommandSubmitRequest();
        request.setKeyword("花");
        request.setInputPoetry("床前明月光");

        FlowerCommandResponse response = poetryGameService.submitFlowerCommand(1L, request);

        assertFalse(response.getIsValid());
        assertEquals(0, response.getScore());
        verify(flowerCommandMapper).insert(any());
    }

    @Test
    void submitFlowerCommand_matchPoetry_returnsValid() {
        FlowerCommandSubmitRequest request = new FlowerCommandSubmitRequest();
        request.setKeyword("花");
        request.setInputPoetry("感时花溅泪");

        Poetry poetry = new Poetry();
        poetry.setId(1L);
        poetry.setTitle("春望");
        poetry.setAuthor("杜甫");
        poetry.setContent("国破山河在，城春草木深。感时花溅泪，恨别鸟惊心。");

        when(poetryMapper.selectList(any())).thenReturn(List.of(poetry));

        FlowerCommandResponse response = poetryGameService.submitFlowerCommand(1L, request);

        assertTrue(response.getIsValid());
        assertEquals(10, response.getScore());
        assertNotNull(response.getMatchedPoetry());
        verify(flowerCommandMapper).insert(any());
    }

    @Test
    void submitFlowerCommand_noMatch_returnsInvalid() {
        FlowerCommandSubmitRequest request = new FlowerCommandSubmitRequest();
        request.setKeyword("花");
        request.setInputPoetry("这是一句自编诗 containing 花");

        when(poetryMapper.selectList(any())).thenReturn(Collections.emptyList());

        FlowerCommandResponse response = poetryGameService.submitFlowerCommand(1L, request);

        assertFalse(response.getIsValid());
        assertEquals(0, response.getScore());
    }
}
