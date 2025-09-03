package com.magnum.fipe.gateway.security;
import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.web.SecurityFilterChain;
@Configuration @Profile("dev")
public class SecurityConfigDev {
  @Bean SecurityFilterChain filterChainDev(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable()).authorizeHttpRequests(reg -> reg.anyRequest().permitAll()); return http.build();
  }
}
