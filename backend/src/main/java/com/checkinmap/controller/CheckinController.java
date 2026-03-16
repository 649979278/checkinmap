package com.checkinmap.controller;

import com.checkinmap.entity.Checkin;
import com.checkinmap.entity.DistrictStatistics;
import com.checkinmap.service.CheckinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkins")
@CrossOrigin(origins = "*")
public class CheckinController {
    
    @Autowired
    private CheckinService checkinService;
    
    /**
     * 获取所有打卡记录
     */
    @GetMapping
    public ResponseEntity<List<Checkin>> getAllCheckins() {
        return ResponseEntity.ok(checkinService.getAllCheckins());
    }
    
    /**
     * 获取已打卡的景点ID列表
     */
    @GetMapping("/attractions")
    public ResponseEntity<List<Long>> getCheckedAttractionIds() {
        return ResponseEntity.ok(checkinService.getCheckedAttractionIds());
    }
    
    /**
     * 打卡
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> checkin(@RequestBody Map<String, Long> request) {
        Long attractionId = request.get("attractionId");
        boolean success = checkinService.checkin(attractionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "打卡成功" : "该景点已打卡");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 取消打卡
     */
    @DeleteMapping("/{attractionId}")
    public ResponseEntity<Map<String, Object>> cancelCheckin(@PathVariable Long attractionId) {
        boolean success = checkinService.cancelCheckin(attractionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "取消打卡成功" : "取消打卡失败");
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取区域统计数据
     */
    @GetMapping("/statistics")
    public ResponseEntity<List<DistrictStatistics>> getStatistics() {
        return ResponseEntity.ok(checkinService.getDistrictStatistics());
    }
    
    /**
     * 检查景点是否已打卡
     */
    @GetMapping("/check/{attractionId}")
    public ResponseEntity<Map<String, Boolean>> isChecked(@PathVariable Long attractionId) {
        boolean checked = checkinService.isChecked(attractionId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("checked", checked);
        return ResponseEntity.ok(result);
    }
}
