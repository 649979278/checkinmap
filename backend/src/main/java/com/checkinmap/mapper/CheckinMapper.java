package com.checkinmap.mapper;

import com.checkinmap.entity.Checkin;
import com.checkinmap.entity.DistrictStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CheckinMapper {
    /**
     * 获取所有打卡记录
     */
    List<Checkin> findAll();
    
    /**
     * 根据景点ID获取打卡记录
     */
    Checkin findByAttractionId(@Param("attractionId") Long attractionId);
    
    /**
     * 新增打卡记录
     */
    int insert(Checkin checkin);
    
    /**
     * 删除打卡记录
     */
    int deleteByAttractionId(@Param("attractionId") Long attractionId);
    
    /**
     * 获取区域统计数据
     */
    List<DistrictStatistics> getDistrictStatistics();
    
    /**
     * 获取用户已打卡的景点ID列表
     */
    List<Long> findCheckedAttractionIds();
}
