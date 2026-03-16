package com.checkinmap.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Attraction {
    private Long id;
    private String name;
    private String category;
    private String district;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String description;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
