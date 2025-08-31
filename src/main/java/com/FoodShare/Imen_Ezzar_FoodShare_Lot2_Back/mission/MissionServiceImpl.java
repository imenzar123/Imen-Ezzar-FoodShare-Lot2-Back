package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.Exception.OperationNotPermitedException;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common.PageResponse;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notificationMission.NotificationMissionService;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.Skill;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
@AllArgsConstructor
@Service
public class MissionServiceImpl implements MissionService{
     MissionRepository missionRepository;
     MissionMapper missionMapper;
     UserRepository userRepository;

     NotificationMissionService notificationMissionService;

    @Override
    public MissionResponse create(MissionRequest request) {
        Mission mission = missionMapper.toMission(request);
        mission.setStatus(MissionType.PENDING);
        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public MissionResponse update(Integer id, MissionRequest request) {
        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));
        missionMapper.updateMission(mission, request);

        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public void delete(Integer id) {
        missionRepository.deleteById(id);
    }

    @Override
    public MissionResponse getById(Integer id) {
        Mission mission = missionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));
        return MissionMapper.toMissionResponse(mission);
    }

    @Override
    public PageResponse<MissionResponse> findAllMissionByTitle(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());


        Page<Mission> missions;


        if (title == null || title.isEmpty()) {

            missions = missionRepository.findAll(pageable);
        } else {

            missions = missionRepository.findByTitleContainingIgnoreCase(title, pageable);
        }



        List<MissionResponse> missionResponses = missions.stream()
                .map(MissionMapper::toMissionResponse)
                .toList();

        return new PageResponse<>(
                missionResponses,
                missions.getNumber(),
                missions.getSize(),
                missions.getTotalElements(),
                missions.getTotalPages(),
                missions.isFirst(),
                missions.isLast()
        );
    }


    @Override
    public List<MissionResponse> findAll() {
        List<Mission> missions = missionRepository.findAll();


        return missions.stream()
                .map(MissionMapper::toMissionResponse)
                .toList();
    }

    @Override
    public MissionResponse completeMission(Integer missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        mission.setStatus(MissionType.COMPLETED);
        if (mission.getUser() != null) {
            User user = mission.getUser();


            int points = calculatePointsBasedOnSkill(mission.getRequiredSkill());
            user.addPoints(points);


            double hours = calculateHoursBasedOnSkill(mission.getRequiredSkill());
            user.addHours(hours);


            user.incrementMissionsCompleted();

            userRepository.save(user);
        }

        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public MissionResponse accepteMission(Integer missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        mission.setStatus(MissionType.IN_PROGRESS);
        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public MissionResponse assignUser(Integer missionId, Integer userId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
              if(!user.getSkill().equals(mission.getRequiredSkill())){
                  throw new OperationNotPermitedException("you can not asssign to" + user.FullName()+ "they havent same skills ");
              }
              mission.setIsAsseigned(true);
        mission.setUser(user);

         notificationMissionService.notifyUserAssignMission(user, mission.getTitle());
        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public MissionResponse unassignUser(Integer missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        mission.setUser(null);
        mission.setIsAsseigned(false);
        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }

    @Override
    public PageResponse<MissionResponse> getPendingMissions(Integer userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        Page<Mission> missions= missionRepository.findPendingMissionsByUser(user.getId(),MissionType.PENDING,pageable);
        List<MissionResponse> missionResponses = missions.stream()
                .map(MissionMapper::toMissionResponse)
                .toList();

        return new PageResponse<>(
                missionResponses,
                missions.getNumber(),
                missions.getSize(),
                missions.getTotalElements(),
                missions.getTotalPages(),
                missions.isFirst(),
                missions.isLast()
        );
    }

    @Override
    public PageResponse<MissionResponse> getInProgressOrCompletedMissions(Integer userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("creationDate").descending());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        Page<Mission> missions= missionRepository.findInProgressOrCompletedMissionsByUser(user.getId(),MissionType.IN_PROGRESS,MissionType.COMPLETED,pageable);

        List<MissionResponse> missionResponses = missions.stream()
                .map(MissionMapper::toMissionResponse)
                .toList();

        return new PageResponse<>(
                missionResponses,
                missions.getNumber(),
                missions.getSize(),
                missions.getTotalElements(),
                missions.getTotalPages(),
                missions.isFirst(),
                missions.isLast()
        );
    }

    @Override
    public MissionResponse desaccepteMission(Integer missionId) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission not found"));

        mission.setStatus(MissionType.IN_PROGRESS);
        return MissionMapper.toMissionResponse(missionRepository.save(mission));
    }
    private int calculatePointsBasedOnSkill(Skill skill) {
        return switch (skill) {
            case COMMUNICATION, ORGANIZATION -> 15;
            case TEACHING, FIRST_AID -> 25;
            case LOGISTICS, PSYCHOLOGICAL_SUPPORT -> 35;
            case IT, LEADERSHIP -> 50;
            default -> 20;
        };
    }

    private double calculateHoursBasedOnSkill(Skill skill) {
        return switch (skill) {
            case COMMUNICATION, ORGANIZATION -> 3.0;
            case TEACHING, FIRST_AID -> 5.0;
            case LOGISTICS, PSYCHOLOGICAL_SUPPORT -> 7.0;
            case IT, LEADERSHIP -> 10.0;
            default -> 4.0;
        };
    }

}
