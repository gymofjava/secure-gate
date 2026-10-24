package ir.rostamkhani.hamed.gateway.filters;

import ir.rostamkhani.hamed.gateway.model.SecurityLog;
import ir.rostamkhani.hamed.gateway.utility.LogClient;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class ResponseLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {

            Integer status = exchange.getResponse().getStatusCode() != null
                    ? exchange.getResponse().getStatusCode().value()
                    : 0;

            String authHeader = exchange.getResponse()
                    .getHeaders()
                    .getFirst("X-Auth-Result");

            if ("FAILED".equals(authHeader)) {
                SecurityLog log = new SecurityLog(
                        System.currentTimeMillis(),
                        exchange.getRequest().getRemoteAddress().getHostString(),
                        exchange.getRequest().getMethod().name(),
                        exchange.getRequest().getURI().getPath(),
                        "UNKNOWN",
                        "LOGIN_FAILED"
                );
                LogClient.sendLog(log);
            }
        }));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
