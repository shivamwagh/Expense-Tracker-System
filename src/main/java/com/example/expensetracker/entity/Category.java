package com.example.expensetracker.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Category {
    FOOD, TRANSPORT, ENTERTAINMENT, SALARY, BILLS, OTHER;

    @JsonCreator
    public static Category fromString(String value) {
        if (value == null) {
            return null;
        }
        return Category.valueOf(value.toUpperCase());
    }

    @JsonValue
    public String toJson() {
        return this.name();
    }
}
