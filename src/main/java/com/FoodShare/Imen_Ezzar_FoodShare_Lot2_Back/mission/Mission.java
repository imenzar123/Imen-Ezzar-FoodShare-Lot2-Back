package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common.BaseEntity;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.Skill;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
public class Mission extends BaseEntity {
private String title;
private String description;
private LocalDate startDate;
private LocalDate endDate;
private Skill requiredSkill;
private MissionType status;
    @Builder.Default
    private Boolean isAsseigned = false;
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = true)
    private User user;
}
