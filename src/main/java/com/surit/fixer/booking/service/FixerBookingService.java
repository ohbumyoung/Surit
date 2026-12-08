package com.surit.fixer.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.surit.fixer.booking.mapper.FixerBookingMapper;
import com.surit.fixer.booking.model.dto.BookingDetailDTO;

@Service
@RequiredArgsConstructor
public class FixerBookingService {

    private final FixerBookingMapper bookingMapper;

    public BookingDetailDTO getBookingDetail(Long fixerNo, Long requestId) {
        BookingDetailDTO booking = bookingMapper.selectBookingDetail(fixerNo, requestId);
        if (booking == null) {
            throw new IllegalStateException("내 예약이 아닙니다.");
        }
        return booking;
    }

    @Transactional
    public void updateBookingStatus(Long fixerNo, Long requestId, String status) {
        int result = bookingMapper.updateRequestStatus(fixerNo, requestId, status);
        if (result == 0) {
            throw new IllegalStateException("예약 상태 변경에 실패했습니다. 내 예약이 아니거나 이미 처리된 건입니다.");
        }

        // TODO: (선택) 취소일 경우 "고객에게 알림이 갑니다" 설계에 맞춰 알림(Notification) DB 저장 로직 추가 가능
    }
}
