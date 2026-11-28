package com.fitnessapp.support.service.supportChatBot;

import com.fitnessapp.support.chatbot.exception.ChatConversationNotFoundException;
import com.fitnessapp.support.models.chatBotModel.dto.request.CreateChatConversationRequest;
import com.fitnessapp.support.models.chatBotModel.dto.request.UpdateConversationStatusRequestDTO;
import com.fitnessapp.support.models.chatBotModel.dto.response.ChatConversationResponse;
import com.fitnessapp.support.models.chatBotModel.dto.response.ChatMessageResponse;
import com.fitnessapp.support.models.chatBotModel.dto.response.ChatPageResponse;
import com.fitnessapp.support.models.chatBotModel.entity.ChatConversationEntity;
import com.fitnessapp.support.models.chatBotModel.enums.ChatConversationStatus;
import com.fitnessapp.support.repo.ChatConversationRepository;
import com.fitnessapp.support.repo.ChatMessageRepository;
import com.fitnessapp.utils.appUtil.AppCurrentUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatbotConversationService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;

    @Transactional
    public ChatConversationResponse createConversation(
            CreateChatConversationRequest request) {
        String userId = AppCurrentUser.getUserId();

        String title = request == null ? null : normalizeTitle(request.title());

        ChatConversationEntity conversation = ChatConversationEntity.builder()
                .userId(userId)
                .title(title)
                .build();

        return ChatConversationResponse.from(conversationRepository.save(conversation));
    }

    @Transactional(readOnly = true)
    public ChatPageResponse<ChatConversationResponse> getConversationsList(
            int page, int size) {
        String userId = AppCurrentUser.getUserId();

        Page<ChatConversationResponse> result = conversationRepository
                .findByUserIdOrderByLastMessageAtDesc(
                        userId,
                        PageRequest.of(page, size)
                )
                .map(ChatConversationResponse::from);

        return ChatPageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ChatConversationResponse getConversation(UUID conversationId) {
        return ChatConversationResponse.from(getOwnedConversation(conversationId));
    }

    @Transactional(readOnly = true)
    public ChatPageResponse<ChatMessageResponse> getMessages(
            UUID conversationId, int page, int size) {

        getOwnedConversation(conversationId);

        Page<ChatMessageResponse> result = messageRepository
                .findByConversation_IdOrderByCreatedAtDesc(
                        conversationId,
                        PageRequest.of(page, size)
                )
                .map(ChatMessageResponse::from);

        // The repository returns newest-first. Reverse this page for chat display.
        var chronological = new java.util.ArrayList<>(result.getContent());
        Collections.reverse(chronological);

        Page<ChatMessageResponse> chronologicalPage =
                new org.springframework.data.domain.PageImpl<>(
                        chronological, result.getPageable(), result.getTotalElements());

        return ChatPageResponse.from(chronologicalPage);
    }

    ChatConversationEntity getOwnedConversation(UUID conversationId) {
        String userId = AppCurrentUser.getUserId();
        return conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(ChatConversationNotFoundException::new);
    }

    private String normalizeTitle(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        return title.trim();
    }

    @Transactional
    public ChatConversationResponse changeConversationStatus(            UUID conversationId,            UpdateConversationStatusRequestDTO dto) {
        String userId = AppCurrentUser.getUserId();

        ChatConversationEntity conversation = conversationRepository                .findByIdAndUserId(conversationId, userId)                .orElseThrow(ChatConversationNotFoundException::new);

        ChatConversationStatus currentStatus = conversation.getStatus();
        ChatConversationStatus newStatus = getChatConversationStatus(dto, currentStatus);

        conversation.setStatus(newStatus);

        return ChatConversationResponse.from(
                conversationRepository.save(conversation));
    }

    private static @NonNull ChatConversationStatus getChatConversationStatus(UpdateConversationStatusRequestDTO dto, ChatConversationStatus currentStatus) {
        ChatConversationStatus newStatus = dto.getStatus();

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Conversation status cannot be null");
        }

        if (currentStatus == newStatus) {
            throw new IllegalStateException(
                    "Conversation is already in the desired state");
        }

        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Invalid conversation status transition: "
                            + currentStatus + " -> " + newStatus);
        }
        return newStatus;
    }
}
