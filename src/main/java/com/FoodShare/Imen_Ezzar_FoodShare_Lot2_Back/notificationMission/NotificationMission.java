package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notificationMission;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common.BaseEntity;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
public class NotificationMission extends BaseEntity {
    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private boolean isRead = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType1 type;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
