package com.fitnessapp.support.models.chatBotModel.enums;

import java.util.EnumSet;
import java.util.Set;

public enum ChatConversationStatus {

    ACTIVE,
    RESOLVED,
    ESCALATED,
    CLOSED;

    private Set<ChatConversationStatus> allowedTransitions;

    static {
        ACTIVE.allowedTransitions = EnumSet.of(RESOLVED, ESCALATED, CLOSED);

        RESOLVED.allowedTransitions = EnumSet.of(ACTIVE, CLOSED);

        ESCALATED.allowedTransitions = EnumSet.of(ACTIVE, RESOLVED, CLOSED);

        CLOSED.allowedTransitions = EnumSet.noneOf(ChatConversationStatus.class);
    }

    public boolean canTransitionTo(ChatConversationStatus targetStatus) {
        return targetStatus != null && allowedTransitions.contains(targetStatus);
    }

    public Set<ChatConversationStatus> getAllowedTransitions() {
        return Set.copyOf(allowedTransitions);
    }
}