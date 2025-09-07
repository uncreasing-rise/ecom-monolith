// dto/customer/CreateAddressRequest.java
package com.example.ecommercecore.dto.customer.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAddressRequest {
    private String label;
    @NotBlank private String receiverName;
    @NotBlank private String phone;
    private String countryCode = "VN";
    @NotBlank private String province;
    @NotBlank private String district;
    private String ward;
    @NotBlank private String line1;
    private String line2;
    private String postalCode;
    private boolean isDefault;
}
