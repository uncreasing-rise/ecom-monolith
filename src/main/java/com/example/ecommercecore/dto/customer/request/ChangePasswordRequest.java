// dto/customer/ChangePasswordRequest.java
package com.example.ecommercecore.dto.customer.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordRequest {
    @NotBlank private String oldPassword;
    @NotBlank private String newPassword; // đã check min 6 khi validate request
}
