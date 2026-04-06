package com.example.learningcheckin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.learningcheckin.entity.Checkin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface CheckinMapper extends BaseMapper<Checkin> {

    @Select("SELECT user_id, COUNT(*) as checkin_count FROM sys_checkin " +
            "WHERE checkin_date >= #{startDate} AND checkin_date <= #{endDate} " +
            "GROUP BY user_id ORDER BY checkin_count DESC LIMIT 100")
    List<Map<String, Object>> getCheckinCountByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
