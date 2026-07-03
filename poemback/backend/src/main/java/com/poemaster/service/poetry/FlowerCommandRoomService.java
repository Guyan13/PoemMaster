package com.poemaster.service.poetry;

import com.poemaster.dto.poetry.*;

public interface FlowerCommandRoomService {

    RoomResponse createRoom(Long userId, RoomCreateRequest request);

    RoomResponse joinRoom(Long userId, Long roomId);

    RoomResponse readyRoom(Long userId, Long roomId);

    RoomResponse submitPoem(Long userId, Long roomId, RoomSubmitRequest request);

    RoomResponse forfeitRoom(Long userId, Long roomId);

    RoomResultResponse getResult(Long userId, Long roomId);

    RoomResponse getRoomState(Long userId, Long roomId);
}
