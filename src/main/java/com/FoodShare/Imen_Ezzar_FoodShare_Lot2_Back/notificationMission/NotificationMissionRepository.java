package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notificationMission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationMissionRepository extends JpaRepository<NotificationMission,Integer> {
    List<NotificationMission> findByUserIdOrderByCreationDateDesc(Integer userId);
    List<NotificationMission> findByUserIdAndIsReadIsFalseOrderByCreationDateDesc(Integer userId);
    Long countByUserIdAndIsReadIsFalse(Integer userId);
}
