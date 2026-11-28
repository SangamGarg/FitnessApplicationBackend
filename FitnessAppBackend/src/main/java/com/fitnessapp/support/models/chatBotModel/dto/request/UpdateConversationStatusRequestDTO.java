package com.fitnessapp.support.models.chatBotModel.dto.request;

import com.fitnessapp.support.models.chatBotModel.enums.ChatConversationStatus;
import com.fitnessapp.support.models.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateConversationStatusRequestDTO {
    @NotNull(message = "Status is required")
    private ChatConversationStatus status;
}