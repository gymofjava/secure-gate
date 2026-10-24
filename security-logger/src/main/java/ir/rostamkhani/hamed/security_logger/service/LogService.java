package ir.rostamkhani.hamed.security_logger.service;

import ir.rostamkhani.hamed.security_logger.model.SecurityLog;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LogService {

    private static final String BASE_DIR = "logs/security";
    private static final String LOG_FILE = BASE_DIR + "/security-logs.json";

    private final ObjectMapper mapper = new ObjectMapper();

    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();

    public LogService() {
        try {
            Files.createDirectories(Paths.get(BASE_DIR));
            Files.createFile(Path.of(LOG_FILE));
        } catch (Exception ignored) {}
    }

    public synchronized void saveLog(SecurityLog log) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(mapper.writeValueAsString(log));
        } catch (IOException e) {
            e.printStackTrace();
        }

        if ("LOGIN_FAILED".equalsIgnoreCase(log.getStatus())) {
            failedAttempts.merge(log.getIp(), 1, Integer::sum);
        }
    }

    public List<SecurityLog> getAll() {
        List<SecurityLog> logs = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                logs.add(mapper.readValue(line, SecurityLog.class));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return logs;
    }

    public Map<String, Integer> getAlerts() {
        Map<String, Integer> res = new HashMap<>();
        failedAttempts.forEach((ip, count) -> {
            if (count >= 3) res.put(ip, count);
        });
        return res;
    }
}