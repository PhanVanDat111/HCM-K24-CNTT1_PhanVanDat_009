package com.banking.models.constant;

import com.banking.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

public enum SpendingCategory {
    GROCERY,
    TRAVEL,
    OTHER;

    public static SpendingCategory parseCategory(String categoryStr) {
        if (categoryStr == null || categoryStr.trim().isEmpty()) {
            throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY.value(), "Danh mục chi tiêu không được để trống");
        }
        String normalized = categoryStr.trim().toUpperCase();
        switch (normalized) {
            case "GROCERY":
            case "GROCERIES":
            case "SIÊU THỊ":
            case "SIEU THI":
                return GROCERY;
            case "TRAVEL":
            case "DU LỊCH":
            case "DU LICH":
                return TRAVEL;
            case "OTHER":
            case "OTHERS":
            case "KHÁC":
            case "KHAC":
                return OTHER;
            default:
                throw new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                        "Danh mục chi tiêu không hợp lệ: " + categoryStr);
        }
    }
}
