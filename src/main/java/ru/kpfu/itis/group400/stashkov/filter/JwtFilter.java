//package ru.kpfu.itis.group400.stashkov.filter;
//
//import io.jsonwebtoken.Claims;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.ServletRequest;
//import jakarta.servlet.ServletResponse;
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.GenericFilterBean;
//import ru.kpfu.itis.group400.stashkov.entity.Role;
//
//import java.io.IOException;
//import java.util.Collection;
//import java.util.Collections;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class JwtFilter extends GenericFilterBean {
//
//    public static final String AUTHORIZATION_HEADER = "Authorization";
//    public static final String BEARER_PREFIX = "Bearer ";
//
//    private final JwtProvider jwtProvider;
//
//    @Override
//    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
//        String token = getToken((HttpServletRequest) request);
//        if (token != null) {
//            if (jwtProvider.validateAccessToken(token)) {
//                Claims claims = jwtProvider.getAccessClaims(token);
//                JwtAuthentication jwtAuthentication = generate(claims);
//                jwtAuthentication.setAuthenticated(true);
//                SecurityContextHolder.getContext().setAuthentication(jwtAuthentication);
//                log.debug("Authenticated user: {}", claims.getSubject());
//            } else {
//                log.warn("Invalid or expired JWT token");
//            }
//        }
//        chain.doFilter(request, response);
//    }
//
//    private JwtAuthentication generate(Claims claims) {
//        JwtAuthentication jwtAuthentication = new JwtAuthentication();
//        jwtAuthentication.setRoles(getRoles(claims));
//        jwtAuthentication.setEmail(claims.getSubject());
//        return jwtAuthentication;
//    }
//
//    private Set<Role> getRoles(Claims claims) {
//        String roleStr = claims.get("role", String.class);
//        if (roleStr == null) {
//            return Collections.emptySet();
//        }
//        return Collections.singleton(Role.valueOf(roleStr));
//    }
//
//    private String getToken(HttpServletRequest request) {
//        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
//        if (bearerToken != null && bearerToken.startsWith(BEARER_PREFIX)) {
//            return bearerToken.substring(BEARER_PREFIX.length());
//        }
//        return null;
//    }
//}