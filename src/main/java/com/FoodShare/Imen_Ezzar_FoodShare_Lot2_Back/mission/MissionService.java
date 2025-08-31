package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common.PageResponse;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface MissionService {
    MissionResponse create(MissionRequest request);
    MissionResponse update(Integer id, MissionRequest request);
    void delete(Integer id);
    MissionResponse getById(Integer id);
    PageResponse<MissionResponse> findAllMissionByTitle(String title,int page, int size);
    List<MissionResponse> findAll();
    MissionResponse completeMission(Integer missionId);
    MissionResponse accepteMission(Integer missionId);
    MissionResponse assignUser(Integer missionId, Integer userId);
    MissionResponse unassignUser(Integer missionId) ;

    PageResponse<MissionResponse> getPendingMissions(Integer userId, int page, int size);
    PageResponse<MissionResponse> getInProgressOrCompletedMissions(Integer userId, int page, int size);
    MissionResponse desaccepteMission(Integer missionId);
}
