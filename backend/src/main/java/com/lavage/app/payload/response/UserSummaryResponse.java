package com.lavage.app.payload.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class UserSummaryResponse {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private List<String> roles;
    private boolean enabled;
    private Integer loyaltyPoints;
    private List<String> associatedCities;
    private List<String> associatedCarWashes;
}
