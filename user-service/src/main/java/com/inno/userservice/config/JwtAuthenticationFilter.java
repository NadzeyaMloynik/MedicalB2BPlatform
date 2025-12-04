package com.inno.userservice.config;

import com.inno.userservice.exception.auth.FailedLoadPublicKeyException;
import com.inno.userservice.exception.auth.JwtExpireException;
import com.inno.userservice.exception.handlers.JwtAuthExceptionHandler;
import com.inno.userservice.exception.users.UserIsBlockedException;
import com.inno.userservice.provider.JwtProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final JwtAuthExceptionHandler exceptionHandler;

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        final String jwt = authHeader.substring(7);

        try {
            final UsernamePasswordAuthenticationToken authentication = jwtProvider.getUsernamePasswordAuthenticationToken(jwt);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);
        }
        catch (JwtExpireException exception) {
            exceptionHandler.handleJwtExpireException(exception, response, HttpServletResponse.SC_UNAUTHORIZED);
        }
        catch (UserIsBlockedException exception) {
            exceptionHandler.handleUserIsBlockedException(exception, response, HttpServletResponse.SC_FORBIDDEN);
        }
        catch (IllegalArgumentException exception) {
            exceptionHandler.handleIllegalArgumentException(exception, response, HttpServletResponse.SC_BAD_REQUEST);
        }
        catch (FailedLoadPublicKeyException exception) {
            exceptionHandler.handleIFailedLoadPublicKeyException(exception, response, HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
