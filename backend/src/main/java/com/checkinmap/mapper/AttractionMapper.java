package com.checkinmap.mapper;

import com.checkinmap.entity.Attraction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AttractionMapper {
    /**
     * 获取所有景点
     */
    List<Attraction> findAll();
    
    /**
     * 根据ID获取景点
     */
    Attraction findById(@Param("id") Long id);
    
    /**
     * 根据区域获取景点
     */
    List<Attraction> findByDistrict(@Param("district") String district);
    
    /**
     * 获取所有区域
     */
    List<String> findAllDistricts();
}
