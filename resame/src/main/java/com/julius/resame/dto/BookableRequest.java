package com.julius.resame.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BookableRequest {
    @NotNull @Size(max=100) private String name;
    @NotNull @Size(max=255) private String description;
    @NotNull @Min(0) private Integer quantity;
    @NotNull private Long groupId;
}
