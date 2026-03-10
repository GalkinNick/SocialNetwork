package ru.skillbox.socialnetwork.dialog.configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;
import ru.skillbox.socialnetwork.dialog.configuration.security.TokenValidator;

import java.security.Principal;

@Slf4j
@Component
@RequiredArgsConstructor
class TopicSubscriptionInterceptor implements ChannelInterceptor {

    private final TokenValidator tokenValidator;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            StompCommand command = accessor.getCommand();

            if (StompCommand.CONNECT.equals(command)) {
                // Проверить токен при подключении
                String token = accessor.getFirstNativeHeader("Authorization");
                if (token != null && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                    if (tokenValidator.validate(token)) {
                        // Установить Principal
                        Principal principal = () -> "user";  // Извлечь username из токена
                        accessor.setUser(principal);
                    }
                }
            }

            // Логирование для отладки
            log.debug("WebSocket command: {}, destination: {}, user: {}",
                    command, accessor.getDestination(), accessor.getUser());
        }

        return message;
    }
}