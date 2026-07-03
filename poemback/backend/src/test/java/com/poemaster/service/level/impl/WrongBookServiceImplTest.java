package com.poemaster.service.level.impl;

import com.poemaster.entity.level.WrongBook;
import com.poemaster.mapper.level.WrongBookMapper;
import com.poemaster.service.level.WrongBookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WrongBookServiceImplTest {

    @Mock
    private WrongBookMapper wrongBookMapper;

    @InjectMocks
    private WrongBookServiceImpl wrongBookService;

    @Test
    void addWrongBook_success() {
        wrongBookService.addWrongBook(1L, 100L, "题目内容", "A", "B");

        ArgumentCaptor<WrongBook> captor = ArgumentCaptor.forClass(WrongBook.class);
        verify(wrongBookMapper).insert(captor.capture());

        WrongBook saved = captor.getValue();
        assertEquals(1L, saved.getUserId());
        assertEquals(100L, saved.getQuestionId());
        assertEquals("题目内容", saved.getQuestionContent());
        assertEquals("A", saved.getCorrectAnswer());
        assertEquals("B", saved.getUserAnswer());
    }
}
