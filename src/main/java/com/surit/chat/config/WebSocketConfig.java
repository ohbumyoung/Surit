package com.surit.chat.config;

import java.util.Map;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.messaging.simp.config.ChannelRegistration;
import com.surit.chat.controller.ChatController;
import com.surit.chat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	private static final String ROOM_PREFIX = "/sub/chat/room/";

	private final ChatService chatService;

	/** 전송은 /pub 로만, 구독은 방 참여자만 허용한다. 아니면 연결이 끊긴다. */
	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(new ChannelInterceptor() {
			@Override
			public Message<?> preSend(Message<?> message, MessageChannel channel) {
				StompHeaderAccessor acc = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
				if (acc == null) {
					return message;
				}
				String dest = acc.getDestination();
				// SimpleBroker 는 /sub 로 직접 보낸 것도 뿌리므로, 컨트롤러를 건너뛰는 위조 전송을 여기서 막는다.
				if (StompCommand.SEND.equals(acc.getCommand()) && (dest == null || !dest.startsWith("/pub/"))) {
					throw new IllegalArgumentException("전송할 수 없습니다.");
				}
				if (!StompCommand.SUBSCRIBE.equals(acc.getCommand())) {
					return message;
				}
				Map<String, Object> attrs = acc.getSessionAttributes();
				Object me = attrs == null ? null : attrs.get(ChatController.CHAT_USER_NO);
				if (dest == null || !dest.startsWith(ROOM_PREFIX) || !(me instanceof Number)) {
					throw new IllegalArgumentException("구독할 수 없습니다.");
				}
				try {
					Long roomId = Long.valueOf(dest.substring(ROOM_PREFIX.length()));
					if (chatService.canAccess(roomId, ((Number) me).longValue())) {
						return message;
					}
				} catch (NumberFormatException ignore) {
					// 방 번호가 숫자가 아니면 아래에서 거부
				}
				throw new IllegalArgumentException("구독할 수 없습니다.");
			}
		});
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry config) {
		// 서버 -> 브라우저 (구독 경로)
		config.enableSimpleBroker("/sub");
		// 브라우저 -> 서버 (전송 경로)
		config.setApplicationDestinationPrefixes("/pub");
	}

	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		registry.addEndpoint("/ws-chat")
				// ★ 로그인 세션을 WebSocket 쪽으로 넘겨준다.
				//   없으면 "누가 보냈는지"를 브라우저 말만 믿게 되어 위조가 가능해진다.
				.addInterceptors(new HttpSessionHandshakeInterceptor())
				// 허용 출처를 따로 지정하지 않으면 같은 출처(우리 사이트)에서 온 접속만 받는다.
				.withSockJS();
	}
}