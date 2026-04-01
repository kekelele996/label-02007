package com.smart.accounting.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Size(max = 50, message = "昵称最长50个字符")
    private String nickname;
    
    @Size(max = 255, message = "头像URL过长")
    private String avatar;
}
