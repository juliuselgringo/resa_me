package com.julius.resame.dto;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GroupUpdateRequest {
    @Size(max=100) private String name;
    @Size(max=255) private String description;
}
