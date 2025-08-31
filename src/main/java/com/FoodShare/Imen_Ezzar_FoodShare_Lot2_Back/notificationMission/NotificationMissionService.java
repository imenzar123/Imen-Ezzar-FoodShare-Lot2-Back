package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notificationMission;


import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationMissionService {
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationMissionRepository notificationRepository;
    private final UserRepository userRepository;


    @Transactional
    public void notifyUserAssignMission(User user, String missionTitle) {
        NotificationMission notification = NotificationMission.builder()
                .title("Mission Assignée")
                .message("Vous avez été assigné à la mission : " + missionTitle)
                .isRead(false)
                .type(NotificationType1.MISSION_ASSIGNED)
                .user(user)
                .build();

        NotificationMission savedNotification = notificationRepository.save(notification);
        sendRealTimeNotification(user.getId(), savedNotification);
    }


    @Transactional
    public void notifyMissionCreated(User user, String missionTitle) {
        NotificationMission notification = NotificationMission.builder()
                .title("Nouvelle Mission")
                .message("Une nouvelle mission a été créée : " + missionTitle)
                .isRead(false)
                .type(NotificationType1.MISSION_CREATED)
                .user(user)
                .build();

        NotificationMission savedNotification = notificationRepository.save(notification);
        sendRealTimeNotification(user.getId(), savedNotification);
    }


    @Transactional
    public void notifyMissionUpdated(User user, String missionTitle) {
        NotificationMission notification = NotificationMission.builder()
                .title("Mission Mise à Jour")
                .message("La mission a été mise à jour : " + missionTitle)
                .isRead(false)
                .type(NotificationType1.MISSION_UPDATED)
                .user(user)
                .build();

        NotificationMission savedNotification = notificationRepository.save(notification);
        sendRealTimeNotification(user.getId(), savedNotification);
    }


    @Transactional
    public void notifyMissionCompleted(User user, String missionTitle) {
        NotificationMission notification = NotificationMission.builder()
                .title("Mission Complétée")
                .message("La mission a été complétée : " + missionTitle)
                .isRead(false)
                .type(NotificationType1.MISSION_COMPLETED)
                .user(user)
                .build();

        NotificationMission savedNotification = notificationRepository.save(notification);
        sendRealTimeNotification(user.getId(), savedNotification);
    }

    // Envoyer une notification en temps réel
    private void sendRealTimeNotification(Integer userId, NotificationMission notification) {
        log.info("Envoi notification WS à l'utilisateur {}: {}", userId, notification);

        // Envoyer la notification
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications",
                notification
        );


        sendUnreadCount(userId);
    }


    private void sendUnreadCount(Integer userId) {
        Long unreadCount = notificationRepository.countByUserIdAndIsReadIsFalse(userId);
        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications/count",
                unreadCount
        );
    }


    @Transactional
    public void markAsRead(Integer notificationId) {
        NotificationMission notif = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification non trouvée"));

        if (!notif.isRead()) {
            notif.setRead(true);
            notificationRepository.save(notif);


            sendUnreadCount(notif.getUser().getId());
        }
    }


    @Transactional
    public void markAllAsRead(Integer userId) {
        List<NotificationMission> unreadNotifications =
                notificationRepository.findByUserIdAndIsReadIsFalseOrderByCreationDateDesc(userId);

        for (NotificationMission notification : unreadNotifications) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }


        sendUnreadCount(userId);
    }


    public List<NotificationMission> getUserNotifications(Integer userId) {
        return notificationRepository.findByUserIdOrderByCreationDateDesc(userId);
    }


    public List<NotificationMission> getUnreadNotifications(Integer userId) {
        return notificationRepository.findByUserIdAndIsReadIsFalseOrderByCreationDateDesc(userId);
    }


    public Long getUnreadCount(Integer userId) {
        return notificationRepository.countByUserIdAndIsReadIsFalse(userId);
    }

}
