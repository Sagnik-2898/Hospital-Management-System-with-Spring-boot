// test/java/com/hospital/config/WithMockJwt.java
package com.hospital.config;

import org.springframework.security.test.context.support.WithSecurityContext;
import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithMockJwtSecurityContextFactory.class)
public @interface WithMockJwt {
  String username() default "admin";
  String role() default "ADMIN"; // ADMIN/DOCTOR/NURSE/PATIENT
}
