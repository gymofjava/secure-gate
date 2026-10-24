package ir.rostamkhani.hamed.security_logger.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SecurityLog {
    private long timestamp;
    private String ip;
    private String method;
    private String path;
    private String role;
    private String status; // ALLOWED / UNAUTHORIZED / etc.
}