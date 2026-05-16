package com.example.news.config;

import com.example.news.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(@Lazy UserService userService) {
        this.userService = userService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/register", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                .anyRequest().authenticated()
                .and()
            .formLogin()
                .loginPage("/login")
                .successHandler((request, response, authentication) -> {
                    userService.loginSucceeded(authentication.getName());
                    response.sendRedirect("/news");
                })
                .failureHandler((request, response, exception) -> {
                    String username = request.getParameter("username");
                    String errorMsg = "用户名或密码错误";

                    if (exception instanceof org.springframework.security.authentication.LockedException) {
                        errorMsg = "账户已被锁定，请30分钟后再试";
                    } else if (username != null) {
                         // This runs AFTER provider throws exception, so loginFailed has already been called if we hook it here?
                         // Wait, provider auth happens, throws exception. We catch it here.
                         // We must call logic here if not called elsewhere. 
                         // But bad credentials means we need to increment count.
                         // Let's rely on explicit calls here for safe increment.
                         // NOTE: previous code called loginFailed here.
                         userService.loginFailed(username);
                         
                         // Check lock status AFTER increment
                         Integer remaining = userService.getRemainingAttempts(username);
                         if (remaining == null) {
                             errorMsg = "用户名或密码错误";
                         } else if (remaining <= 0) {
                             errorMsg = "账户已被锁定，请30分钟后再试";
                         } else {
                             errorMsg = "用户名或密码错误，还剩 " + remaining + " 次尝试机会";
                         }
                    } else {
                        errorMsg = exception.getMessage();
                    }

                    request.getSession().setAttribute("error", errorMsg);
                    response.sendRedirect("/login?error=true"); 
                })
                .permitAll()
                .and()
            .logout()
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
                .and()
            .rememberMe()
                .tokenValiditySeconds(604800) // 7 days
                .key("uniqueAndSecret");
        
        return http.build();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
