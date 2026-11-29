package com.fitnessapp.notification.controller;

import com.fitnessapp.notification.dto.response.MarkAllNotificationsReadResponseDto;
import com.fitnessapp.notification.dto.response.UnreadNotificationCountResponseDto;
import com.fitnessapp.notification.dto.response.UserNotificationResponseDto;
import com.fitnessapp.notification.service.UserNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.fitnessapp.utils.appUtil.AppEndpoint.APP_NOTIFICATIONS_ENDPOINT;

@RestController
@RequestMapping(APP_NOTIFICATIONS_ENDPOINT)
@RequiredArgsConstructor
@Slf4j
public class AppNotificationController {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserNotificationService userNotificationService;

    @GetMapping
    public ResponseEntity<Page<UserNotificationResponseDto>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {

        log.debug("Request received to fetch notifications. page={}, size={}, unreadOnly={}",
                page, size, unreadOnly);

        if (page < 0) {
            log.warn("Invalid notification pagination request: page={}", page);
            throw new IllegalArgumentException("page must be zero or greater");
        }

        if (size < 1) {
            log.warn("Invalid notification pagination request: size={}", size);
            throw new IllegalArgumentException("size must be at least 1");
        }

        int effectiveSize = Math.min(size, MAX_PAGE_SIZE);

        Pageable pageable = PageRequest.of(
                page,
                effectiveSize,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        log.debug("Fetching notifications using pagination. page={}, effectiveSize={}, unreadOnly={}",
                page, effectiveSize, unreadOnly);

        ResponseEntity<Page<UserNotificationResponseDto>> response =
                ResponseEntity.ok(userNotificationService.getMyNotifications(unreadOnly, pageable));

        log.debug("Notifications fetched successfully. page={}, effectiveSize={}, unreadOnly={}",
                page, effectiveSize, unreadOnly);

        return response;
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadNotificationCountResponseDto> getUnreadCount() {

        log.debug("Request received to fetch unread notification count.");

        ResponseEntity<UnreadNotificationCountResponseDto> response =
                ResponseEntity.ok(userNotificationService.getMyUnreadCount());

        log.debug("Unread notification count fetched successfully.");

        return response;
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID notificationId) {

        log.debug("Request received to mark notification as read. notificationId={}",
                notificationId);

        userNotificationService.markMyNotificationAsRead(notificationId);

        log.debug("Notification marked as read successfully. notificationId={}",
                notificationId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<MarkAllNotificationsReadResponseDto> markAllAsRead() {

        log.debug("Request received to mark all notifications as read.");

        MarkAllNotificationsReadResponseDto response =
                userNotificationService.markAllMyNotificationsAsRead();

        log.debug("All notifications marked as read successfully.");

        return ResponseEntity.ok(response);
    }
}