package com.survey.security;

import cn.hutool.json.JSONUtil;
import com.survey.common.Constants;
import com.survey.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 不需要token也能访问的路径（匿名提交答卷等）
     */
    private static final String[] OPTIONAL_TOKEN_PATHS = {
            "/api/answer/submit"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String bearerToken = request.getHeader(Constants.TOKEN_HEADER);
        String token = jwtUtils.extractToken(bearerToken);

        // 没有token的情况：检查是否允许匿名访问
        if (token == null) {
            if (isOptionalTokenPath(request.getRequestURI())) {
                return true;  // 匿名访问放行，Controller中userId为null
            }
            sendError(response, Constants.CODE_UNAUTHORIZED, Constants.MSG_UNAUTHORIZED);
            return false;
        }

        // 有token但已过期
        if (jwtUtils.isTokenExpired(token)) {
            sendError(response, Constants.CODE_UNAUTHORIZED, Constants.MSG_UNAUTHORIZED);
            return false;
        }

        // 解析token并存入request属性
        try {
            Long userId = jwtUtils.getUserIdFromToken(token);
            String username = jwtUtils.getUsernameFromToken(token);
            String role = jwtUtils.getRoleFromToken(token);
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("role", role);

            // 游客权限校验：仅允许访问特定接口
            if (Constants.ROLE_GUEST.equals(role)) {
                String uri = request.getRequestURI();
                if (!isGuestAllowed(uri)) {
                    sendError(response, Constants.CODE_FORBIDDEN, "游客无权访问此功能");
                    return false;
                }
            }
        } catch (Exception e) {
            sendError(response, Constants.CODE_UNAUTHORIZED, Constants.MSG_UNAUTHORIZED);
            return false;
        }

        return true;
    }

    /**
     * 判断路径是否允许无token访问（匿名提交）
     */
    private boolean isOptionalTokenPath(String uri) {
        for (String path : OPTIONAL_TOKEN_PATHS) {
            if (path.equals(uri)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断URI是否为游客允许访问的路径
     */
    private boolean isGuestAllowed(String uri) {
        return uri.startsWith("/api/survey/public/")
                || uri.startsWith("/api/survey/all")
                || uri.equals("/api/answer/submit")
                || uri.equals("/api/question/list")
                || uri.startsWith("/api/question/survey/");
    }

    private void sendError(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code == Constants.CODE_FORBIDDEN ? HttpServletResponse.SC_FORBIDDEN : HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSONUtil.toJsonStr(
                Result.error(code, msg)
        ));
    }
}
