package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notificationMission;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "NotificationMission")
public class NotificationMissionController {
    private final NotificationMissionService notificationService;
    private final NotificationMissionRepository notificationRepository;

    @GetMapping("/user/{userId}")

    public ResponseEntity<List<NotificationMission>> getAllNotifications(@PathVariable Integer userId) {
        List<NotificationMission> notifications = notificationService.getUserNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/user/{userId}/unread")

    public ResponseEntity<List<NotificationMission>> getUnreadNotifications(@PathVariable Integer userId) {
        List<NotificationMission> notifications = notificationService.getUnreadNotifications(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count/{userId}")

    public ResponseEntity<Long> getUnreadCount(@PathVariable Integer userId) {
        Long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }

    @PostMapping("/read/{id}")

    public ResponseEntity<Void> markAsRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/read-all/{userId}")

    public ResponseEntity<Void> markAllAsRead(@PathVariable Integer userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")

    public ResponseEntity<Void> deleteNotification(@PathVariable Integer id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteAllUserNotifications(@PathVariable Integer userId) {
        List<NotificationMission> notifications = notificationRepository.findByUserIdOrderByCreationDateDesc(userId);
        notificationRepository.deleteAll(notifications);
        return ResponseEntity.ok().build();
    }
}
