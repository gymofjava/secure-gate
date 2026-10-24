package ir.rostamkhani.hamed.userservice.controller;

import ir.rostamkhani.hamed.userservice.dto.LoginRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        // Mock authentication
        if(request.getUsername().equals("admin") && request.getPassword().equals("admin"))
            return ResponseEntity.ok()
                    .header("X-Auth-Result", "SUCCESS")
                    .body(generateMockJwt("ADMIN"));
        else if (request.getUsername().equals("user") && request.getPassword().equals("user"))
            return ResponseEntity.ok()
                    .header("X-Auth-Result", "SUCCESS")
                    .body(generateMockJwt("USER"));

        return ResponseEntity.status(401)
                .header("X-Auth-Result", "FAILED")
                .body("INVALID_CREDENTIALS");
    }

    private String generateMockJwt(String role) {
        // Just for the prototype (Gateway validates this)
        return "MOCK_JWT_ROLE_" + role;
    }
}
