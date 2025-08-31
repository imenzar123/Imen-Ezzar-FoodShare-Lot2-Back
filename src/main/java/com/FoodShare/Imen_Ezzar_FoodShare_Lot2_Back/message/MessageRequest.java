package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.message;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageRequest {

    private String content;
    private Integer senderId;
    private Integer receiverId;
    private MessageType type;
    private String chatId;
}