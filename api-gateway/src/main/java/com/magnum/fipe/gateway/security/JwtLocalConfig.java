package com.magnum.fipe.gateway.security;
import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.JwtDecoder; import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import javax.crypto.spec.SecretKeySpec;
@Configuration @Profile("local-jwt")
public class JwtLocalConfig {
  @Bean JwtDecoder jwtDecoder(@Value("${app.jwt.secret:change_me_change_me_change_me_32b}") String secret){
    var key = new SecretKeySpec(secret.getBytes(), "HmacSHA256"); return NimbusJwtDecoder.withSecretKey(key).build();
  }
}
