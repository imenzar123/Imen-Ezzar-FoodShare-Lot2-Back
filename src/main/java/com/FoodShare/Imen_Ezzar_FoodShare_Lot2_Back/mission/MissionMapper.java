package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;


import org.springframework.stereotype.Service;

@Service
public class MissionMapper {
    public Mission toMission(MissionRequest request) {
        if (request == null) return null;
        return Mission.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .requiredSkill(request.getRequiredSkill())

                .build();
    }

    public void updateMission(Mission mission, MissionRequest request) {
        mission.setTitle(request.getTitle());
        mission.setDescription(request.getDescription());
        mission.setStartDate(request.getStartDate());
        mission.setEndDate(request.getEndDate());
        mission.setRequiredSkill(request.getRequiredSkill());

    }

    public static MissionResponse toMissionResponse(Mission mission) {
        if (mission == null) return null;
        return MissionResponse.builder()
                .id(mission.getId())
                .title(mission.getTitle())
                .description(mission.getDescription())
                .startDate(mission.getStartDate())
                .endDate(mission.getEndDate())
                .requiredSkill(mission.getRequiredSkill())
                .status(mission.getStatus())
                .isAsseigned(mission.getIsAsseigned())
                
                .creationDate(mission.getCreationDate())
                .lastModifiedDate(mission.getLastModifiedDate())
                .build();
    }
}
