package com.hmall.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Order(1)
@Component
public class MyGlobalFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 0、request：客户端请求封装对象
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        // 1、获取前端提交的参数
        String city = request.getQueryParams().getFirst("city");

        // 2、获取请求头信息
        request.getHeaders().getFirst("host");

        // 3、封装头信息 -> 转发给微服务 -> 微服务可以获取头信息
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("userId", "123456789")
                .build();

        if ("usa".equals(city)) {
            // 拦截
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            DataBuffer buffer = response.bufferFactory().wrap(
                    "{\"msg\":\"不支持美国人访问!\"}".getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }

        // 当前过滤器执行完成，放行执行下一个过滤器
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }
}
