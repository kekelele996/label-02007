package com.smart.accounting.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RecordQueryRequest {
    private Integer current = 1;
    private Integer size = 10;
    private Integer type;
    private Long categoryId;
    private LocalDate startDate;
    private LocalDate endDate;
}
