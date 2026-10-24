package ir.rostamkhani.hamed.security_logger.controller;

import ir.rostamkhani.hamed.security_logger.model.SecurityLog;
import ir.rostamkhani.hamed.security_logger.service.LogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class LogController {

    private final LogService service;

    public LogController(LogService service) {
        this.service = service;
    }

    @PostMapping("/logs")
    public ResponseEntity<String> receive(@RequestBody SecurityLog log) {
        service.saveLog(log);
        return ResponseEntity.ok("Logged");
    }

    @GetMapping("/logs")
    public ResponseEntity<List<SecurityLog>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Integer>> alerts() {
        return ResponseEntity.ok(service.getAlerts());
    }
}