package com.checkinmap.service;

import com.checkinmap.entity.Attraction;
import com.checkinmap.mapper.AttractionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AttractionService {
    
    @Autowired
    private AttractionMapper attractionMapper;
    
    /**
     * 获取所有景点
     */
    public List<Attraction> getAllAttractions() {
        return attractionMapper.findAll();
    }
    
    /**
     * 根据ID获取景点
     */
    public Attraction getAttractionById(Long id) {
        return attractionMapper.findById(id);
    }
    
    /**
     * 根据区域获取景点
     */
    public List<Attraction> getAttractionsByDistrict(String district) {
        return attractionMapper.findByDistrict(district);
    }
    
    /**
     * 获取所有区域
     */
    public List<String> getAllDistricts() {
        return attractionMapper.findAllDistricts();
    }
}
