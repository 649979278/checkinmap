package com.checkinmap.service;

import com.checkinmap.entity.Checkin;
import com.checkinmap.entity.DistrictStatistics;
import com.checkinmap.mapper.CheckinMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckinService {
    
    @Autowired
    private CheckinMapper checkinMapper;
    
    /**
     * 获取所有打卡记录
     */
    public List<Checkin> getAllCheckins() {
        return checkinMapper.findAll();
    }
    
    /**
     * 打卡
     */
    public boolean checkin(Long attractionId) {
        // 检查是否已打卡
        Checkin existing = checkinMapper.findByAttractionId(attractionId);
        if (existing != null) {
            return false; // 已打卡
        }
        
        Checkin checkin = new Checkin();
        checkin.setUserId(1L); // 暂时硬编码为用户1
        checkin.setAttractionId(attractionId);
        checkin.setCheckedAt(LocalDateTime.now());
        
        return checkinMapper.insert(checkin) > 0;
    }
    
    /**
     * 取消打卡
     */
    public boolean cancelCheckin(Long attractionId) {
        return checkinMapper.deleteByAttractionId(attractionId) > 0;
    }
    
    /**
     * 获取区域统计数据
     */
    public List<DistrictStatistics> getDistrictStatistics() {
        return checkinMapper.getDistrictStatistics();
    }
    
    /**
     * 获取已打卡的景点ID列表
     */
    public List<Long> getCheckedAttractionIds() {
        return checkinMapper.findCheckedAttractionIds();
    }
    
    /**
     * 检查景点是否已打卡
     */
    public boolean isChecked(Long attractionId) {
        return checkinMapper.findByAttractionId(attractionId) != null;
    }
}
