// dto/customer/AddressResponse.java
package com.example.ecommercecore.dto.customer.response;

import lombok.Builder;
import lombok.Value;
import java.util.UUID;

@Value
@Builder
public class AddressResponse {
    UUID id;
    String label;
    String receiverName;
    String phone;
    String countryCode;
    String province;
    String district;
    String ward;
    String line1;
    String line2;
    String postalCode;
    boolean isDefault;
}
