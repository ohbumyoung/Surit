package com.surit.fixer.booking.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.surit.fixer.booking.model.dto.BookingDetailDTO;

@Mapper
public interface FixerBookingMapper {
    // 예약 상세 정보 조회 (내 견적이 선택된 접수만)
    BookingDetailDTO selectBookingDetail(@Param("fixerNo") Long fixerNo, @Param("requestId") Long requestId);

    // 예약 상태 업데이트 (확정 or 취소) — 내 접수가 아니면 0건
    int updateRequestStatus(@Param("fixerNo") Long fixerNo, @Param("requestId") Long requestId, @Param("status") String status);
}