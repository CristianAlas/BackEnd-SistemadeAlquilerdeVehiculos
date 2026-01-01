package com.carrental.application.dto.response;

import com.carrental.domain.entity.enums.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalResponse {
    private Long id;
    private UserResponse user;
    private VehicleResponse vehicle;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal pricePerDay;
    private Integer rentalDays;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal taxes;
    private BigDecimal totalCost;
    private RentalStatus status;
    private String notes;
    private LocalDate actualReturnDate;
    private BigDecimal lateFee;
    private LocalDateTime createdAt;
}
