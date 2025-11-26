package com.example.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
public class OrderEntity {
    private Long id;
    private String type;
    private String status;
    private boolean emailSent;
    private boolean pdfCreated;
}
