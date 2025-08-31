package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.dashboard;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission.MissionRepository;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission.MissionType;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final MissionRepository missionRepository;
    private final UserRepository userRepository;

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalUsers(userRepository.count());
        stats.setTotalMissions(missionRepository.count());
        stats.setPendingMissions(missionRepository.countByStatus(MissionType.PENDING));
        stats.setInProgressMissions(missionRepository.countByStatus(MissionType.IN_PROGRESS));
        stats.setCompletedMissions(missionRepository.countByStatus(MissionType.COMPLETED));
        stats.setCancelledMissions(missionRepository.countByStatus(MissionType.CANCELLATION));

        // Missions par compétence
        Map<String, Long> bySkill = missionRepository.findAll().stream()
                .collect(Collectors.groupingBy(m -> m.getRequiredSkill().name(), Collectors.counting()));
        stats.setMissionsBySkill(bySkill);

        // Missions par utilisateur (top 5)
        Map<String, Long> byUser = missionRepository.findAll().stream()
                .filter(m -> m.getUser() != null)
                .collect(Collectors.groupingBy(m -> m.getUser().FullName(), Collectors.counting()));
        stats.setMissionsByUser(byUser);

        // Missions complétées par mois
        Map<String, Long> byMonth = missionRepository.findAll().stream()
                .filter(m -> m.getStatus() == MissionType.COMPLETED && m.getEndDate() != null)
                .collect(Collectors.groupingBy(
                        m -> m.getEndDate().getMonth().toString() + " " + m.getEndDate().getYear(),
                        Collectors.counting()));
        stats.setMissionsByMonth(byMonth);

        return stats;
    }
}
