package com.muse.commoncore.config;

import com.muse.commonbase.handle.RestAccessDeniedHandler;
import com.muse.commonbase.handle.RestAuthenticationEntryPoint;
import com.muse.commoncore.filter.TokenAuthenticationFilter;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class ResourceServerConfig {

    @Resource
    private TokenAuthenticationFilter tokenAuthenticationFilter;

    @Resource
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Resource
    private RestAccessDeniedHandler restAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth->auth
                        .requestMatchers("/user/test","/user/register","/error","/user/sendRegCode","/user/sendResetCode","/user/resetPassword").permitAll()
                        .anyRequest().authenticated())

                .formLogin(AbstractHttpConfigurer::disable)//禁用表单登录

                .csrf(AbstractHttpConfigurer::disable)//禁用csrf

                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)


                // 配置认证入口点和访问拒绝处理器
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler));
        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
