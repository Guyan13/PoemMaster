package com.poemaster.service.poetry.impl;

import com.poemaster.dto.poetry.*;
import com.poemaster.entity.poetry.FlowerCommandRoom;
import com.poemaster.entity.poetry.FlowerCommandRoomPlayer;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.poetry.FlowerCommandRoomMapper;
import com.poemaster.mapper.poetry.FlowerCommandRoomPlayerMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.util.RedisCacheHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlowerCommandRoomServiceImplTest {

    @Mock
    private FlowerCommandRoomMapper roomMapper;

    @Mock
    private FlowerCommandRoomPlayerMapper playerMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private RedisCacheHelper redisCacheHelper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private FlowerCommandRoomServiceImpl flowerCommandRoomService;

    @Test
    void createRoom_returnsResponse() {
        when(roomMapper.insert(any(FlowerCommandRoom.class))).thenAnswer(inv -> {
            FlowerCommandRoom r = inv.getArgument(0);
            r.setId(100L);
            return 1;
        });
        when(playerMapper.selectOne(any())).thenReturn(null);
        when(playerMapper.insert(any(FlowerCommandRoomPlayer.class))).thenReturn(1);
        when(roomMapper.selectById(100L)).thenReturn(buildRoom(100L, "waiting"));
        when(playerMapper.selectList(any())).thenReturn(List.of(buildPlayer(100L, 1L)));
        when(userMapper.selectById(1L)).thenReturn(buildUser(1L, "用户1"));

        RoomCreateRequest request = new RoomCreateRequest();
        request.setKeyword("春");
        RoomResponse response = flowerCommandRoomService.createRoom(1L, request);

        assertNotNull(response);
        assertEquals("春", response.getKeyword());
        assertEquals("matched", response.getStatus());
    }

    @Test
    void joinRoom_returnsResponse() {
        when(roomMapper.selectById(100L)).thenReturn(buildRoom(100L, "waiting"));
        when(playerMapper.selectCount(any())).thenReturn(1L);
        when(playerMapper.selectOne(any())).thenReturn(null);
        when(playerMapper.insert(any(FlowerCommandRoomPlayer.class))).thenReturn(1);
        when(playerMapper.selectList(any())).thenReturn(List.of(buildPlayer(100L, 1L), buildPlayer(100L, 2L)));
        when(userMapper.selectById(any())).thenReturn(buildUser(1L, "用户1"));

        RoomResponse response = flowerCommandRoomService.joinRoom(2L, 100L);

        assertNotNull(response);
    }

    @Test
    void readyRoom_returnsResponse() {
        when(roomMapper.selectById(100L)).thenReturn(buildRoom(100L, "waiting"));
        when(playerMapper.selectOne(any())).thenReturn(buildPlayer(100L, 1L));
        when(playerMapper.updateById(any(FlowerCommandRoomPlayer.class))).thenReturn(1);
        when(playerMapper.selectList(any())).thenReturn(List.of(buildPlayer(100L, 1L)));
        when(userMapper.selectById(1L)).thenReturn(buildUser(1L, "用户1"));

        RoomResponse response = flowerCommandRoomService.readyRoom(1L, 100L);

        assertNotNull(response);
    }

    @Test
    void submitPoem_valid_updatesScore() {
        FlowerCommandRoom room = buildRoom(100L, "playing");
        room.setKeyword("春");
        when(roomMapper.selectById(100L)).thenReturn(room);
        FlowerCommandRoomPlayer player = buildPlayer(100L, 1L);
        when(playerMapper.selectOne(any())).thenReturn(player);
        when(playerMapper.updateById(any(FlowerCommandRoomPlayer.class))).thenReturn(1);
        when(playerMapper.selectList(any())).thenReturn(List.of(player));
        when(userMapper.selectById(1L)).thenReturn(buildUser(1L, "用户1"));

        RoomSubmitRequest request = new RoomSubmitRequest();
        request.setContent("春眠不觉晓");
        RoomResponse response = flowerCommandRoomService.submitPoem(1L, 100L, request);

        assertNotNull(response);
        assertEquals(10, response.getPlayers().get(0).getScore());
    }

    @Test
    void forfeitRoom_returnsResponse() {
        FlowerCommandRoom room = buildRoom(100L, "playing");
        when(roomMapper.selectById(100L)).thenReturn(room);
        FlowerCommandRoomPlayer player = buildPlayer(100L, 1L);
        when(playerMapper.selectOne(any())).thenReturn(player);
        when(playerMapper.updateById(any(FlowerCommandRoomPlayer.class))).thenReturn(1);
        when(playerMapper.selectCount(any())).thenReturn(1L);
        when(roomMapper.updateById(any(FlowerCommandRoom.class))).thenReturn(1);
        when(playerMapper.selectList(any())).thenReturn(List.of(player));
        when(userMapper.selectById(1L)).thenReturn(buildUser(1L, "用户1"));

        RoomResponse response = flowerCommandRoomService.forfeitRoom(1L, 100L);

        assertNotNull(response);
    }

    @Test
    void getResult_returnsResponse() {
        when(roomMapper.selectById(100L)).thenReturn(buildRoom(100L, "finished"));
        when(playerMapper.selectList(any())).thenReturn(List.of(buildPlayer(100L, 1L)));

        RoomResultResponse response = flowerCommandRoomService.getResult(1L, 100L);

        assertNotNull(response);
        assertEquals("finished", response.getStatus());
    }

    private FlowerCommandRoom buildRoom(Long id, String status) {
        FlowerCommandRoom room = new FlowerCommandRoom();
        room.setId(id);
        room.setKeyword("春");
        room.setMode("duel");
        room.setHostId(1L);
        room.setStatus(status);
        room.setMaxPlayers(10);
        room.setDeleted(0);
        return room;
    }

    private FlowerCommandRoomPlayer buildPlayer(Long roomId, Long userId) {
        FlowerCommandRoomPlayer p = new FlowerCommandRoomPlayer();
        p.setRoomId(roomId);
        p.setUserId(userId);
        p.setIsReady(false);
        p.setScore(0);
        p.setEliminated(false);
        p.setForfeited(false);
        p.setDeleted(0);
        return p;
    }

    private User buildUser(Long id, String nickname) {
        User user = new User();
        user.setId(id);
        user.setNickname(nickname);
        return user;
    }
}
