package com.checkinmap.controller;

import com.checkinmap.entity.Attraction;
import com.checkinmap.service.AttractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attractions")
@CrossOrigin(origins = "*")
public class AttractionController {
    
    @Autowired
    private AttractionService attractionService;
    
    /**
     * 获取所有景点
     */
    @GetMapping
    public ResponseEntity<List<Attraction>> getAllAttractions() {
        return ResponseEntity.ok(attractionService.getAllAttractions());
    }
    
    /**
     * 根据ID获取景点
     */
    @GetMapping("/{id}")
    public ResponseEntity<Attraction> getAttractionById(@PathVariable Long id) {
        Attraction attraction = attractionService.getAttractionById(id);
        if (attraction == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(attraction);
    }
    
    /**
     * 根据区域获取景点
     */
    @GetMapping("/district/{district}")
    public ResponseEntity<List<Attraction>> getAttractionsByDistrict(@PathVariable String district) {
        return ResponseEntity.ok(attractionService.getAttractionsByDistrict(district));
    }
    
    /**
     * 获取所有区域
     */
    @GetMapping("/districts")
    public ResponseEntity<List<String>> getAllDistricts() {
        return ResponseEntity.ok(attractionService.getAllDistricts());
    }
    
    /**
     * 获取景点分类
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, List<String>>> getCategories() {
        List<Attraction> attractions = attractionService.getAllAttractions();
        Map<String, List<String>> result = new HashMap<>();
        result.put("districts", attractionService.getAllDistricts());
        return ResponseEntity.ok(result);
    }
}
