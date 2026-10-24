package ir.rostamkhani.hamed.gateway.filters;

import ir.rostamkhani.hamed.gateway.model.SecurityLog;
import ir.rostamkhani.hamed.gateway.utility.LogClient;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter extends AbstractGatewayFilterFactory<JwtAuthFilter.Config> {

    public JwtAuthFilter() {
        super(Config.class);
    }

    public static class Config {}

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            // 1) Extract Authorization header
            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange, "MISSING_TOKEN");
            }

            String token = authHeader.substring(7);

            // 2) Validate fake JWT (Mock logic!)
            if (!token.startsWith("MOCK_JWT_ROLE_")) {
                return unauthorized(exchange, "INVALID_TOKEN");
            }

            // 3) Extract role
            String role = token.replace("MOCK_JWT_ROLE_", "");

            // 4) Check permissions based on path
            String path = exchange.getRequest().getURI().getPath();

            if (path.startsWith("/admin") && !role.equals("ADMIN")) {
                return unauthorized(exchange, "NOT_ADMIN");
            }

            // Everything OK → continue
            String ip = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            String method = exchange.getRequest().getMethod().name();
            LogClient.sendLog(new SecurityLog(
                    System.currentTimeMillis(),
                    ip,
                    method,
                    path,
                    role,          // extracted earlier
                    "ALLOWED"
            ));
            return chain.filter(exchange);
        };
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {

        String ip = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        LogClient.sendLog(new SecurityLog(
                System.currentTimeMillis(),
                ip,
                method,
                path,
                "UNKNOWN",
                "UNAUTHORIZED"
        ));

        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("X-Error-Message", message);

        return exchange.getResponse().setComplete();
    }
}