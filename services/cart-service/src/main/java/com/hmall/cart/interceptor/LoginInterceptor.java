package com.hmall.cart.interceptor;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmall.common.domain.R;
import com.hmall.common.exception.UnauthorizedException;
import com.hmall.common.utils.UserContext;
import com.hmall.cart.utils.JwtTool;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.HandlerInterceptor;
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final JwtTool jwtTool;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 优先使用网关传递的用户信息，避免被后续逻辑覆盖
        String userInfo = request.getHeader("user-info");
        if (StrUtil.isNotBlank(userInfo)) {
            UserContext.setUser(Long.valueOf(userInfo));
            return true;
        }
        String token = request.getHeader("authorization");
        if (token != null && !token.isBlank()) {
            try {
                UserContext.setUser(jwtTool.parseToken(token));
            } catch (UnauthorizedException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(objectMapper.writeValueAsString(R.error(401, e.getMessage())));
                return false;
            }
        } else {
            // 服务间 Feign 调用暂无 token，暂时写死用户 id
            UserContext.setUser(1L);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理用户
        UserContext.removeUser();
    }
}
