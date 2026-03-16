package com.checkinmap.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Checkin {
    private Long id;
    private Long userId;
    private Long attractionId;
    private LocalDateTime checkedAt;
}
