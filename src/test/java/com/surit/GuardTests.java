package com.surit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.surit.fixer.payment.mapper.FixerPaymentMapper;
import com.surit.fixer.payment.model.dto.PaymentDTO;
import com.surit.fixer.payment.service.FixerPaymentService;
import com.surit.user.mapper.UserAddressMapper;
import com.surit.user.mapper.UserMapper;
import com.surit.user.model.dto.UserDTO;
import com.surit.user.service.UserServiceImpl;

class GuardTests {

	@Test
	void suspendedUserCannotLogin() {
		UserMapper mapper = mock(UserMapper.class);
		PasswordEncoder encoder = mock(PasswordEncoder.class);
		UserDTO user = new UserDTO();
		user.setStatus("SUSPEND");
		when(mapper.selectByUserId("a")).thenReturn(user);
		when(encoder.matches(any(), any())).thenReturn(true);
		var service = new UserServiceImpl(mapper, encoder, mock(UserAddressMapper.class));

		assertThrows(IllegalStateException.class, () -> service.login("a", "pw"));
		user.setStatus("ACTIVE");
		assertSame(user, service.login("a", "pw"));
	}

	@Test
	void cannotCompleteSomeoneElsesJob() {
		// mock 의 기본 반환값 0 = 조건에 맞는 내 작업이 없음
		var service = new FixerPaymentService(mock(FixerPaymentMapper.class));

		assertThrows(IllegalStateException.class,
				() -> service.processPaymentAndCompleteJob(new PaymentDTO()));
	}
}
