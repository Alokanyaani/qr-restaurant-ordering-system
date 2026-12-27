package com.qrrestaurant.controller;

import com.qrrestaurant.dto.PublicDtos.*;
import com.qrrestaurant.service.PublicMenuService;
import com.qrrestaurant.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final PublicMenuService menu;
    private final SessionService sessions;
    public PublicController(PublicMenuService menu, SessionService sessions) { this.menu = menu; this.sessions = sessions; }

    @GetMapping("/{slug}/menu")
    public PublicMenu menu(@PathVariable String slug) { return menu.menuFor(slug); }

    /** Creates a NEW session per scan; pass X-Session-Token to recover your own session in the same browser. */
    @PostMapping("/sessions")
    public SessionResponse start(@Valid @RequestBody CreateSessionRequest r,
                                 @RequestHeader(value = "X-Session-Token", required = false) String token) {
        return sessions.startOrRecover(r.slug(), r.tableQr(), token);
    }

    @GetMapping("/sessions/{sessionId}")
    public SessionResponse get(@PathVariable Long sessionId, @RequestHeader("X-Session-Token") String token) {
        return sessions.describe(sessionId, token);
    }
}
