package com.example.email_writer.app;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@AllArgsConstructor
public class EmailGeneratorController {

    private final EmailGeneratorService emailGeneratorService;
    @PostMapping("/generate")
    public String generateEmail(@RequestBody EmailRequest email){
        String response=emailGeneratorService.generateEmailRequest(email);
        return response;
    }

}
