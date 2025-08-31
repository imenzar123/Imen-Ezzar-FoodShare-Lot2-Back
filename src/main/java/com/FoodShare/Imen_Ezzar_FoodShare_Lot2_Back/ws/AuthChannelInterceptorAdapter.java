package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.ws;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuthChannelInterceptorAdapter implements ChannelInterceptor {

    private final JwtService jwtService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    // Extraire le username
                    String username = jwtService.extractUsername(token);

                    // Extraire les autorités depuis les claims
                    Claims claims = jwtService.extractAllClaims(token);
                    List<String> authoritiesList = claims.get("authorities", List.class);

                    List<SimpleGrantedAuthority> authorities = authoritiesList.stream()
                            .map(SimpleGrantedAuthority::new)
                            .toList();

                    // Créer l'authentication
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            username, null, authorities
                    );

                    accessor.setUser(authentication);

                } catch (Exception e) {
                    throw new AuthenticationCredentialsNotFoundException("Invalid token: " + e.getMessage());
                }
            } else {
                throw new AuthenticationCredentialsNotFoundException("Authorization header missing or invalid");
            }
        }
        return message;
    }
}