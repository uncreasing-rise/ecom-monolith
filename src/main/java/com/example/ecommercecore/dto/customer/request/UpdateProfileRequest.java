// dto/customer/UpdateProfileRequest.java
package com.example.ecommercecore.dto.customer.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    @Size(max = 255) private String fullName;
    @Size(max = 20)  private String phone;
    private String avatarUrl;
    private String gender;
    private String bio;
    private String dateOfBirth;
}
