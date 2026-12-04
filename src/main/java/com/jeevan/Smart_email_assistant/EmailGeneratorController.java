package com.jeevan.Smart_email_assistant;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@AllArgsConstructor
@CrossOrigin(origins = "*")
public class EmailGeneratorController {
    private final EmailGeneratorService emailGeneratorService;


    //REPLY TO AN EMAIL
    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest) {
        String response = emailGeneratorService.generateEmailReply(emailRequest);
        return ResponseEntity.ok(response);
    }

    //WRITE EMAIL
    @PostMapping("/compose")
    public ResponseEntity<String> composeEmail(@RequestBody ComposeRequest composeRequest) {
        String response = emailGeneratorService.composeEmail(composeRequest);
        return ResponseEntity.ok(response);
    }
}
