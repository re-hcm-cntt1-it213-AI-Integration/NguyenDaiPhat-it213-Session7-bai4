package com.example.ai.complaint;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/analyze")
    public ComplaintExtraction analyzeComplaint(@RequestBody String rawText) {
        return complaintService.parseComplaint(rawText);
    }
}