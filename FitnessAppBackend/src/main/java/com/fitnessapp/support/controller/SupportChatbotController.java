package com.fitnessapp.support.controller;

import com.fitnessapp.screenContent.model.AppScreenContentClientResponseDto;
import com.fitnessapp.screenContent.service.AppScreenContentService;
import com.fitnessapp.support.models.chatBotModel.dto.request.*;
import com.fitnessapp.support.models.chatBotModel.dto.response.*;
import com.fitnessapp.support.service.supportChatBot.ChatbotConversationService;
import com.fitnessapp.support.service.supportChatBot.ChatbotMessagePersistenceService;
import com.fitnessapp.support.service.supportChatBot.ChatbotMessageService;
import com.fitnessapp.support.service.supportChatBot.ChatbotTicketEscalationService;
import com.fitnessapp.utils.appUtil.AppScreenContentKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.fitnessapp.utils.appUtil.AppEndpoint.APP_SUPPORT_ENDPOINT;

@RestController
@RequestMapping(APP_SUPPORT_ENDPOINT + "/chat")
@RequiredArgsConstructor
@Validated
@Slf4j
public class SupportChatbotController {

    private final ChatbotConversationService conversationService;
    private final ChatbotMessageService messageService;
    private final ChatbotMessagePersistenceService persistenceService;
    private final ChatbotTicketEscalationService ticketEscalationService;
    private final AppScreenContentService appScreenContentService;

    @GetMapping("/home")
    public ResponseEntity<ChatbotHomeResponse> getHome() {

        log.info("REST request to get chatbot home content");

        AppScreenContentClientResponseDto screenContent =
                appScreenContentService.getScreenContent(
                        AppScreenContentKey.SUPPORT_CHATBOT.name()
                );

        ChatbotHomeResponse response = new ChatbotHomeResponse(
                screenContent.title() != null && !screenContent.title().isEmpty()
                        ? screenContent.title()
                        : "Fitness Support",

                screenContent.subTitle() != null && !screenContent.subTitle().isEmpty()
                        ? screenContent.subTitle()
                        : "Your personal assistant for app-related questions",

                screenContent.description() != null && !screenContent.description().isEmpty()
                        ? screenContent.description()
                        : "Hi! I'm your fitness app support assistant. How can I help you today?",

                List.of(
                        "I need help with my account",
                        "How do I use the BMI calculator?",
                        "I'm having trouble with my workout",
                        "How can I contact support?"
                )
        );

        log.debug("Chatbot home content retrieved successfully");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/conversations")
    public ResponseEntity<ChatConversationResponse> createConversation(
            @RequestBody(required = false)
            @Valid CreateChatConversationRequest request) {

        log.info("REST request to create chatbot conversation");

        ChatConversationResponse response =
                conversationService.createConversation(request);

        log.info("Chatbot conversation created successfully");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/conversations")
    public ResponseEntity<ChatPageResponse<ChatConversationResponse>> getConversationsList(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {

        log.info("REST request to get chatbot conversation list: page={}, size={}",
                page, size);

        ChatPageResponse<ChatConversationResponse> response =
                conversationService.getConversationsList(page, size);

        log.debug("Chatbot conversation list retrieved successfully: page={}, size={}",
                page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ChatConversationResponse> getConversation(
            @PathVariable UUID conversationId) {

        log.info("REST request to get chatbot conversation: conversationId={}",
                conversationId);

        ChatConversationResponse response =
                conversationService.getConversation(conversationId);

        log.debug("Chatbot conversation retrieved successfully: conversationId={}",
                conversationId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/conversations/{conversationId}")
    public ResponseEntity<ChatConversationResponse> updateConversationStatus(
            @PathVariable UUID conversationId, @Valid @RequestBody UpdateConversationStatusRequestDTO dto) {

        log.info("REST request to change chatbot conversation status to {}: conversationId={}", dto.getStatus(),
                conversationId);

        ChatConversationResponse response =
                conversationService.changeConversationStatus(conversationId,dto);

        log.debug("Chatbot conversation status change successfully to {}: conversationId={}", dto.getStatus(),
                conversationId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ChatPageResponse<ChatMessageResponse>> getMessages(
            @PathVariable UUID conversationId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "30") @Min(1) @Max(100) int size) {

        log.info("REST request to get chatbot messages: conversationId={}, page={}, size={}",
                conversationId, page, size);

        ChatPageResponse<ChatMessageResponse> response =
                conversationService.getMessages(conversationId, page, size);

        log.debug("Chatbot messages retrieved successfully: conversationId={}, page={}",
                conversationId, page);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<SendChatMessageResponse> sendMessage(
            @PathVariable UUID conversationId,
            @Valid @RequestBody SendChatMessageRequest request) {

        log.info("REST request to send chatbot message: conversationId={}",
                conversationId);

        SendChatMessageResponse response =
                messageService.sendMessage(conversationId, request);

        log.info("Chatbot message processed successfully: conversationId={}",
                conversationId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/messages/{messageId}/feedback")
    public ResponseEntity<Void> submitFeedback(
            @PathVariable UUID messageId,
            @Valid @RequestBody SubmitChatFeedbackRequest request) {

        log.info("REST request to submit chatbot feedback: messageId={}",
                messageId);

        persistenceService.submitFeedback(
                messageId,
                request.rating(),
                request.feedbackText()
        );

        log.info("Chatbot feedback submitted successfully: messageId={}",
                messageId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/conversations/{conversationId}/escalate")
    public ResponseEntity<ChatTicketResponse> escalateConversation(
            @PathVariable UUID conversationId,
            @Valid @RequestBody EscalateChatRequest request) {

        log.info("REST request to escalate chatbot conversation: conversationId={}",
                conversationId);

        ChatTicketResponse response =
                ticketEscalationService.escalate(
                        conversationId,
                        request
                );

        log.info("Chatbot conversation escalated successfully: conversationId={}",
                conversationId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }


    @GetMapping("/conversations/{conversationId}/ticket")
    public ResponseEntity<ChatTicketResponse> getLinkedTicket(
            @PathVariable UUID conversationId) {

        log.info("REST request to get linked ticket for chatbot conversation: conversationId={}",
                conversationId);

        ChatTicketResponse response =
                ticketEscalationService.getLinkedTicket(conversationId);

        log.debug("Linked ticket retrieved successfully: conversationId={}",
                conversationId);

        return ResponseEntity.ok(response);
    }


}