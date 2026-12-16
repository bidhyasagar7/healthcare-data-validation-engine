package com.portfolio.health;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
@Configuration public class Security {
 @Bean BCryptPasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(@Value("${ADMIN_PASSWORD}") String admin,@Value("${VIEWER_PASSWORD}") String viewer){var enc=new BCryptPasswordEncoder();return new InMemoryUserDetailsManager(User.withUsername("admin").password(enc.encode(admin)).roles("ADMIN").build(),User.withUsername("viewer").password(enc.encode(viewer)).roles("VIEWER").build());}
 @Bean SecurityFilterChain chain(HttpSecurity h)throws Exception{return h.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/actuator/health").permitAll().requestMatchers(HttpMethod.POST,"/api/**").hasRole("ADMIN").requestMatchers(HttpMethod.PUT,"/api/**").hasRole("ADMIN").anyRequest().authenticated()).httpBasic(b->{}).build();}
}
