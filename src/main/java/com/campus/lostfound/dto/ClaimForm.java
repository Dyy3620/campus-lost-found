package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 认领申请表单。
 */
public class ClaimForm {

    @NotBlank(message = "请填写认领说明")
    @Size(max = 300, message = "认领说明不能超过 300 个字")
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
