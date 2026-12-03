package com.motoshop.controller.web;

import com.motoshop.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

/**
 * Controller xem thong bao cua nguoi dung dang dang nhap.
 */
@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String listNotifications(Principal principal, Model model) {
        model.addAttribute("notifications", notificationService.getNotificationsForUser(principal.getName()));
        return "web/notifications";
    }
}
