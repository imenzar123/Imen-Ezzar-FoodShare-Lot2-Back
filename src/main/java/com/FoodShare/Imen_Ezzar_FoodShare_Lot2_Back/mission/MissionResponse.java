package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.Skill;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MissionResponse {
    private Integer id;
    private String title;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Skill requiredSkill;
    private MissionType status;
    private Boolean isAsseigned;
    private LocalDateTime creationDate;
    private LocalDateTime lastModifiedDate;
}
