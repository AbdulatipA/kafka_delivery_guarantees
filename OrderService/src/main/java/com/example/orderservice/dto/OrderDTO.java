package com.example.orderservice.dto;

import lombok.Data;

@Data
public class OrderDTO {
    private String customerName;
    private Double amount;
}
