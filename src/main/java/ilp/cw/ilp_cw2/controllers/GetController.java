package ilp.cw.ilp_cw2.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GetController {
    
    @GetMapping("api/v1/uid")
    public String StudentId(){
        return "s2487794";
    }
}
