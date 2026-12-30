package com.ciniticket.dto;

import com.ciniticket.enums.RoleName;
import com.ciniticket.enums.VendorStatus;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSessionDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String fullName;
    private String email;
    private RoleName role;
    private String selectedCity;
    
    // Vendor specific session state
    private Long vendorId;
    private String businessName;
    private VendorStatus vendorStatus;

    public boolean isAdmin() {
        return RoleName.ROLE_ADMIN.equals(this.role);
    }

    public boolean isVendor() {
        return RoleName.ROLE_VENDOR.equals(this.role);
    }

    public boolean isCustomer() {
        return RoleName.ROLE_USER.equals(this.role);
    }

    public boolean isApprovedVendor() {
        return isVendor() && VendorStatus.APPROVED.equals(this.vendorStatus);
    }
}
