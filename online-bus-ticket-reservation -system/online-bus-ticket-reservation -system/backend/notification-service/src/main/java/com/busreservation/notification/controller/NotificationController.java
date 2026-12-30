// ==========================================================================
// NOTIFICATION REST CONTROLLER
// ==========================================================================
package com.busreservation.notification.controller;

import com.busreservation.notification.model.Notification;
import com.busreservation.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Kafka-driven Passenger Notification Log")
public class NotificationController {

    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @Operation(summary = "List all notifications (Admin/Monitoring)")
    public ResponseEntity<Map<String, Object>> getAll() {
        return buildResponse(200, "Notifications fetched", repository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/user/{email}")
    @Operation(summary = "Get notifications for a specific passenger email")
    public ResponseEntity<Map<String, Object>> getByUser(@PathVariable String email) {
        List<Notification> list = repository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(email);
        return buildResponse(200, "User notifications fetched", list);
    }

    @GetMapping("/my")
    @Operation(summary = "Get notifications for current authenticated user")
    public ResponseEntity<Map<String, Object>> getMine(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(required = false) String fallbackEmail
    ) {
        String lookup = (email != null && !email.isBlank()) ? email : fallbackEmail;
        if (lookup == null || lookup.isBlank()) {
            return buildResponse(400, "User email is required", null);
        }
        return buildResponse(200, "Notifications fetched",
                repository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(lookup));
    }

    @PostMapping("/dispatch")
    @Operation(summary = "Direct fallback notification dispatch when Kafka broker is disabled")
    public ResponseEntity<Map<String, Object>> dispatch(@RequestBody Notification notification) {
        if (notification.getStatus() == null || notification.getStatus().isBlank()) {
            notification.setStatus("DELIVERED");
        }
        if (notification.getTopic() == null || notification.getTopic().isBlank()) {
            notification.setTopic("direct-dispatch");
        }
        Notification saved = repository.save(notification);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createMap(201, "Notification dispatched", saved));
    }

    private ResponseEntity<Map<String, Object>> buildResponse(int status, String message, Object data) {
        return ResponseEntity.status(status).body(createMap(status, message, data));
    }

    private Map<String, Object> createMap(int status, String message, Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("status", status);
        map.put("message", message);
        map.put("data", data);
        return map;
    }
}
