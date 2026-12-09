package com.julius.resame.dto;

import java.time.LocalDateTime;

import com.julius.resame.model.Group;

import lombok.Getter;

@Getter
public class GroupResponse {
    private Long groupId;
    private String name;
    private String description;
    private LocalDateTime createdAt;

    public GroupResponse(Group group){
        this.groupId = group.getGroupId();
        this.name = group.getName();
        this.description = group.getDescription();
        this.createdAt = group.getCreatedAt();

    }
}
