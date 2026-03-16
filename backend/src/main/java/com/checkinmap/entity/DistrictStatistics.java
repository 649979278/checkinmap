package com.checkinmap.entity;

import lombok.Data;

@Data
public class DistrictStatistics {
    private String district;
    private Integer totalAttractions;
    private Integer checkedCount;
    private Double progress;
}
