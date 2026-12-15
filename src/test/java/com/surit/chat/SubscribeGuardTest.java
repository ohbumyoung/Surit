package com.surit.chat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;

import com.surit.chat.config.WebSocketConfig;
import com.surit.chat.controller.ChatController;
import com.surit.chat.service.ChatService;

class SubscribeGuardTest {

	private Message<byte[]> subscribe(String dest, Long userNo) {
		StompHeaderAccessor acc = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
		acc.setDestination(dest);
		Map<String, Object> attrs = new HashMap<>();
		if (userNo != null) attrs.put(ChatController.CHAT_USER_NO, userNo);
		acc.setSessionAttributes(attrs);
		return MessageBuilder.createMessage(new byte[0], acc.getMessageHeaders());
	}

	private Message<byte[]> send(String dest) {
		StompHeaderAccessor acc = StompHeaderAccessor.create(StompCommand.SEND);
		acc.setDestination(dest);
		return MessageBuilder.createMessage(new byte[0], acc.getMessageHeaders());
	}

	private ChannelInterceptor guard(ChatService svc) {
		ChannelRegistration reg = mock(ChannelRegistration.class);
		new WebSocketConfig(svc).configureClientInboundChannel(reg);
		ArgumentCaptor<ChannelInterceptor> cap = ArgumentCaptor.forClass(ChannelInterceptor.class);
		verify(reg).interceptors(cap.capture());
		return cap.getValue();
	}

	@Test
	void 구독_경로로_직접_보낼_수_없다() {
		ChannelInterceptor g = guard(mock(ChatService.class));

		assertNotNull(g.preSend(send("/pub/chat/1"), null));
		assertThrows(IllegalArgumentException.class, () -> g.preSend(send("/sub/chat/room/1"), null));
	}

	@Test
	void 내_방만_구독할_수_있다() {
		ChatService svc = mock(ChatService.class);
		when(svc.canAccess(1L, 10L)).thenReturn(true);
		ChannelInterceptor g = guard(svc);

		assertNotNull(g.preSend(subscribe("/sub/chat/room/1", 10L), null));
		assertThrows(IllegalArgumentException.class, () -> g.preSend(subscribe("/sub/chat/room/2", 10L), null));
		assertThrows(IllegalArgumentException.class, () -> g.preSend(subscribe("/sub/chat/room/1", null), null));
		assertThrows(IllegalArgumentException.class, () -> g.preSend(subscribe("/sub/chat/room/abc", 10L), null));
	}
}
