package com.MEALONE.KIYUM.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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
    // Fixed single user. Spring's default user re-hashes a plain password at login,
// which breaks the remember-me cookie after every restart.
    @Bean
    public UserDetailsService users(@Value("${spring.security.user.name}") String name,
                                    @Value("${spring.security.user.password}") String password) {
        // {noop} marks plain text; a value like {bcrypt}... is used as it is
        String stored = password.startsWith("{") ? password : "{noop}" + password;
        return username -> {
            if (!username.equals(name)) throw new UsernameNotFoundException(username);
            // build a new object each time, because Spring clears the password after login
            return User.withUsername(name).password(stored).roles("USER").build();
        };
    }
}

