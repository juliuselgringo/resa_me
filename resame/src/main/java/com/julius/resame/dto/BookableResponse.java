package com.julius.resame.dto;

import com.julius.resame.model.Bookable;


import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class BookableResponse {
    private Long bookableId;
    private String name;
    private String description;
    private Integer quantity;
    private LocalDateTime createdAt;
    private Long groupId;
    private String groupName;

    public BookableResponse(Bookable bookable){
        this.bookableId = bookable.getBookableId();
        this.name = bookable.getName();
        this.description = bookable.getDescription();
        this.quantity = bookable.getQuantity();
        this.createdAt = bookable.getCreatedAt();
        this.groupId = bookable.getGroup().getGroupId();
        this.groupName = bookable.getGroup().getName();
    }

}
