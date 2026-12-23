package com.MEALONE.KIYUM.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,@Value("${APP_PASSWORD}")String key) throws Exception {
        http.authorizeHttpRequests( a ->a.requestMatchers("/css/**", "/icons/**", "/manifest.json", "/sw.js").permitAll().anyRequest().authenticated());
        http.formLogin(Customizer.withDefaults());
        http.rememberMe(r -> r.key(key).alwaysRemember(true).tokenValiditySeconds(60 * 60 * 24 * 90));

        return http.build();
    }
}

