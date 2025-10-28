package com.elakkiya.jobportal.auth.repository;

import com.elakkiya.jobportal.auth.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken,String> {

}
