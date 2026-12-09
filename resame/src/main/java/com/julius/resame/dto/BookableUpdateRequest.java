package com.julius.resame.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookableUpdateRequest {
    @Size(max=100) private String name;

    @Size(max=255) private String description;

    @Min(0) private Integer quantity;

    private Long groupId;
}
