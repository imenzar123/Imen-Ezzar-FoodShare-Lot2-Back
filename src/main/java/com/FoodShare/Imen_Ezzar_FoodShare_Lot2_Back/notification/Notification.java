package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notification;



import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.message.MessageType;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Notification {

    private String chatId;
    private String content;
    private Integer senderId;
    private Integer receiverId;
    private String chatName;
    private MessageType messageType;
    private NotificationType type;
    private byte[] media;
}
