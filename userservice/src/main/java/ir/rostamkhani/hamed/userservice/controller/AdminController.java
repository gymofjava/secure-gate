package ir.rostamkhani.hamed.userservice.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping
    public String adminEndpoint() {
        return "ADMIN dashboard – only admins can see this.";
    }
}