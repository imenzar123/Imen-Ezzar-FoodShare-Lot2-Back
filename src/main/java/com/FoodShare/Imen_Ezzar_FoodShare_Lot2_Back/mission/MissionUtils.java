package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import java.time.Duration;
import java.time.LocalDateTime;

public class MissionUtils {

    public static long calculateDurationInHours(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        Duration duration = Duration.between(start, end);
        return duration.toHours(); // renvoie un long, pas de virgule
    }
}
