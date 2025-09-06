// test/java/com/hospital/config/WithMockJwtSecurityContextFactory.java
package com.hospital.config;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.util.List;

public class WithMockJwtSecurityContextFactory implements WithSecurityContextFactory<WithMockJwt> {
  @Override
  public org.springframework.security.core.context.SecurityContext createSecurityContext(WithMockJwt annotation) {
    var context = SecurityContextHolder.createEmptyContext();
    var auth = new UsernamePasswordAuthenticationToken(
        annotation.username(), "N/A",
        List.of(new SimpleGrantedAuthority("ROLE_" + annotation.role()))
    );
    context.setAuthentication(auth);
    return context;
  }
}
