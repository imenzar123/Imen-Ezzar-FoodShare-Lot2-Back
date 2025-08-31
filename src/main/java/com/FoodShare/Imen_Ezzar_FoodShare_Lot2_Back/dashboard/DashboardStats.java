package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.dashboard;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private long totalUsers;
    private long totalMissions;

    private long pendingMissions;
    private long inProgressMissions;
    private long completedMissions;
    private long cancelledMissions;

    private Map<String, Long> missionsBySkill; // ex: {"COMMUNICATION": 5, "IT": 10}
    private Map<String, Long> missionsByUser;  // top users: missions assignées
    private Map<String, Long> missionsByMonth; // missions complétées par mois
}
