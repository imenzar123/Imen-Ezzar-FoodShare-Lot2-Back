package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionRepository extends JpaRepository<Mission,Integer> {
    Page<Mission> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    @Query("SELECT m FROM Mission m WHERE m.user.id = :userId AND m.status = :status")
    Page<Mission> findPendingMissionsByUser(@Param("userId") Integer userId,@Param("status")MissionType status, Pageable pageable);


    @Query("SELECT m FROM Mission m WHERE m.user.id = :userId AND (m.status = :status1 OR m.status = :status2)")
    Page<Mission> findInProgressOrCompletedMissionsByUser(@Param("userId") Integer Integer,@Param("status1")MissionType status1,@Param("status2")MissionType status2, Pageable pageable);

    long countByStatus(MissionType status);


    long countByUserIdAndStatus(Integer userId, MissionType status);
}
