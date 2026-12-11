package ilp.cw.ilp_cw2.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GetController {

    // Requirement 1: The uid endpoint should just return the student ID
    @GetMapping("/uid")
    public String studentId() {
        return "s2487794";
    }

    @GetMapping("/actuator/health")
    public String health() {
        return "{\"status\": \"UP\"}";
    }
}