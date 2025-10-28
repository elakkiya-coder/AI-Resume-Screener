package com.elakkiya.jobportal.auth.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyRequest {
    private String email;
    private String token;//OTP entered by the user
}
