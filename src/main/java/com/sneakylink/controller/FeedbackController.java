package com.sneakylink.controller;

import com.sneakylink.dto.FeedbackCreateRequest;
import com.sneakylink.dto.FeedbackReplyRequest;
import com.sneakylink.model.FeedbackPost;
import com.sneakylink.service.AuthService;
import com.sneakylink.service.FeedbackService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final AuthService authService;

    public FeedbackController(FeedbackService feedbackService, AuthService authService) {
        this.feedbackService = feedbackService;
        this.authService = authService;
    }

    @GetMapping
    public List<FeedbackPost> list(@RequestParam(required = false) String type) {
        return feedbackService.listPosts(type);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackPost create(@Valid @RequestBody FeedbackCreateRequest req) {
        return feedbackService.createPost(req);
    }

    @PatchMapping("/{id}/reply")
    public FeedbackPost reply(@PathVariable Long id,
                              @Valid @RequestBody FeedbackReplyRequest req,
                              HttpSession session) {
        if (!authService.isManager(session)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Manager access required to post official replies.");
        }
        return feedbackService.addManagerReply(id, req);
    }
}
