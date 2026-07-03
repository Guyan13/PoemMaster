package com.poemaster.service.map;

import com.poemaster.dto.map.MapRoomCreateRequest;

import java.util.Map;

public interface MapRoomService {

    Map<String, Object> createRoom(Long userId, MapRoomCreateRequest request);

    Map<String, Object> getMyRoom(Long userId);

    Map<String, Object> readyRoom(Long userId);
}
