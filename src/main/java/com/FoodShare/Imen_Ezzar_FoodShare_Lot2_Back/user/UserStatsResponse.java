package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class UserStatsResponse {
    private Integer points;
    private Double hoursWorked;
    private Integer missionsCompleted;
    private String currentBadge;
    private String nextBadge;
    private Integer pointsToNextBadge;
    private Integer progressPercentage;

    public static UserStatsResponse fromUser(User user) {
        // Gérer les valeurs null
        Integer userPoints = user.getPoint() != null ? user.getPoint() : 0;
        Double userHours = user.getHourEffected() != null ? user.getHourEffected() : 0.0;
        Integer userMissions = user.getMissionCompleted() != null ? user.getMissionCompleted() : 0;

        // Utiliser NOVICE comme badge par défaut si null
        Badge currentBadge = user.getBadge() != null ? user.getBadge() : Badge.NOVICE;
        Badge nextBadge = getNextBadge(currentBadge);
        int pointsToNext = getPointsToNextBadge(userPoints, nextBadge);
        int progress = calculateProgress(userPoints, currentBadge, nextBadge);

        return UserStatsResponse.builder()
                .points(userPoints)
                .hoursWorked(userHours)
                .missionsCompleted(userMissions)
                .currentBadge(currentBadge.getDisplayName())
                .nextBadge(nextBadge != null ? nextBadge.getDisplayName() : "Max")
                .pointsToNextBadge(pointsToNext)
                .progressPercentage(progress)
                .build();
    }

    private static Badge getNextBadge(Badge current) {
        if (current == null) {
            current = Badge.NOVICE; // Fallback si current est null
        }

        Badge[] badges = Badge.values();
        int currentIndex = current.ordinal();
        return (currentIndex < badges.length - 1) ? badges[currentIndex + 1] : null;
    }

    private static int getPointsToNextBadge(Integer currentPoints, Badge nextBadge) {
        if (nextBadge == null) return 0;
        if (currentPoints == null) currentPoints = 0;

        int[] pointsRequired = {0, 50, 100, 200, 500};
        int nextPoints = pointsRequired[nextBadge.ordinal()];
        return Math.max(0, nextPoints - currentPoints);
    }

    private static int calculateProgress(Integer currentPoints, Badge currentBadge, Badge nextBadge) {
        if (nextBadge == null) return 100;
        if (currentPoints == null) currentPoints = 0;
        if (currentBadge == null) currentBadge = Badge.NOVICE;

        int[] pointsRequired = {0, 50, 100, 200, 500};
        int currentLevelPoints = pointsRequired[currentBadge.ordinal()];
        int nextLevelPoints = pointsRequired[nextBadge.ordinal()];

        int pointsInLevel = currentPoints - currentLevelPoints;
        int totalPointsInLevel = nextLevelPoints - currentLevelPoints;

        if (totalPointsInLevel <= 0) return 100; // Éviter la division par zéro

        return (int) ((pointsInLevel / (double) totalPointsInLevel) * 100);
    }
}