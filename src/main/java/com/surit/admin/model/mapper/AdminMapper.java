
package com.surit.admin.model.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.surit.admin.model.dto.AdminDTO;

@Mapper
public interface AdminMapper {

    AdminDTO selectByAdminId(@Param("adminId") String adminId);
}
