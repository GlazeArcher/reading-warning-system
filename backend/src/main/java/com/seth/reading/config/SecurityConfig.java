package com.seth.reading.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.seth.reading.common.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/login", "/error", "/uploads/**").permitAll()

                        // 学生只读取本人信息，名单和管理接口仅供管理员、教师使用
                        .requestMatchers("/student/me").hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                        // 管理类模块
                        .requestMatchers("/student/**", "/book/**", "/borrowRecord/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        // 导入导出包含批量学生数据，禁止学生角色访问
                        .requestMatchers("/import/**", "/export/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        // 画像汇总仅供管理员、教师；画像详情由控制器继续校验学生归属
                        .requestMatchers("/profile/list", "/profile/distribution")
                        .hasAnyRole("ADMIN", "TEACHER")
                        .requestMatchers("/profile/**")
                        .hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                        // 分析 / 预警 / 首页 / Python 流水线
                        .requestMatchers("/dashboard/**", "/analysis/**", "/warning/**", "/pipeline/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        // 推荐页：登录即可访问，学生也可看
                        .requestMatchers("/recommend/**")
                        .hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(
                                    objectMapper.writeValueAsString(Result.error("未登录或登录已失效"))
                            );
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(
                                    objectMapper.writeValueAsString(Result.error("无权限访问"))
                            );
                        })
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
