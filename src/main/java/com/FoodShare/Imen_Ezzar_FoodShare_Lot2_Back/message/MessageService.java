package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.message;



import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.chat.Chat;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.chat.ChatRepository;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.file.FileService;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.file.FileUtils;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notification.Notification;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notification.NotificationService;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.notification.NotificationType;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final MessageMapper mapper;
    private final NotificationService notificationService;
    private final FileService fileService;

    public void saveMessage(MessageRequest messageRequest) {
        Chat chat = chatRepository.findById(messageRequest.getChatId())
                .orElseThrow(() -> new EntityNotFoundException("Chat not found"));

        Message message = new Message();
        message.setContent(messageRequest.getContent());
        message.setChat(chat);
        message.setSenderId(messageRequest.getSenderId());
        message.setReceiverId(messageRequest.getReceiverId());
        message.setType(messageRequest.getType());
        message.setState(MessageState.SENT);

        messageRepository.save(message);

        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .messageType(messageRequest.getType())
                .content(messageRequest.getContent())
                .senderId(messageRequest.getSenderId())
                .receiverId(messageRequest.getReceiverId())
                .type(NotificationType.MESSAGE)
                .chatName(chat.getTargetChatName(message.getSenderId()))
                .build();

        notificationService.sendNotification(messageRequest.getReceiverId(), notification);
    }

    public List<MessageResponse> findChatMessages(String chatId) {
        return messageRepository.findMessagesByChatId(chatId)
                .stream()
                .map(mapper::toMessageResponse)
                .toList();
    }

    @Transactional
    public void setMessagesToSeen(String chatId, Authentication authentication) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new RuntimeException("Chat not found"));
        final Integer recipientId = getRecipientId(chat, authentication);

        messageRepository.setMessagesToSeenByChatId(chatId, MessageState.SEEN);

        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .type(NotificationType.SEEN)
                .receiverId(recipientId)
                .senderId(getSenderId(chat, authentication))
                .build();

        notificationService.sendNotification(recipientId, notification);
    }

    public void uploadMediaMessage(String chatId, MultipartFile file, Authentication authentication) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new RuntimeException("Chat not found"));

        final Integer senderId = getSenderId(chat, authentication);
        final Integer receiverId = getRecipientId(chat, authentication);

        final String filePath = fileService.saveFile(file, senderId);
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setSenderId(senderId);
        message.setState(MessageState.SENT);
        message.setType(MessageType.IMAGE);
        message.setMediaFilePath(filePath);
        message.setChat(chat);
        messageRepository.save(message);

        Notification notification = Notification.builder()
                .chatId(chat.getId())
                .type(NotificationType.IMAGE)
                .senderId(senderId)
                .receiverId(receiverId)
                .messageType(MessageType.IMAGE)
                .media(FileUtils.readFileFromLocation(filePath))
                .build();

        notificationService.sendNotification(receiverId, notification);
    }

    private Integer getSenderId(Chat chat, Authentication authentication) {
        User user = ((User) authentication.getPrincipal());
        if (chat.getSender().getId().equals(user.getId())) {
            return chat.getSender().getId();
        }
        return chat.getRecipient().getId();
    }

    private Integer getRecipientId(Chat chat, Authentication authentication) {
        User user = ((User) authentication.getPrincipal());
        if (chat.getSender().getId().equals(user.getId())) {
            return chat.getRecipient().getId();
        }
        return chat.getSender().getId();
    }
}