package ir.rostamkhani.hamed.userservice.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class ProfileController {

    @GetMapping("/profile")
    public String profile() {
        return "This is USER profile information.";
    }
}
