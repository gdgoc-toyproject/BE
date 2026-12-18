package com.gdgoc.project.global.config;

import com.gdgoc.project.global.jwt.JwtAuthenticationFilter;
import com.gdgoc.project.global.jwt.JwtTokenProvider;
import com.gdgoc.project.service.auth.LoginSessionService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import jakarta.servlet.DispatcherType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import com.gdgoc.project.global.oauth.OAuth2SuccessHandler;
import com.gdgoc.project.global.oauth.OAuth2FailureHandler;
import com.gdgoc.project.global.oauth.SocialAuthorizationRequestRepository;
import org.springframework.http.HttpMethod;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final OAuth2FailureHandler oAuth2FailureHandler;
    private final SocialAuthorizationRequestRepository socialAuthorizationRequestRepository;

    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    // 비밀번호 암호화
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // OAuth 토큰 관리
    @Bean
    public OAuth2AuthorizedClientService auth2AuthorizedClientService(
            ClientRegistrationRepository clientRegistrationRepository
    ) {
        return new InMemoryOAuth2AuthorizedClientService(clientRegistrationRepository);
    }

    // Spring Security 설정
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, LoginSessionService loginSessionService,
                                           OAuth2AuthorizedClientService auth2AuthorizedClientService)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .authorizeHttpRequests(auth -> auth
                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/webhooks/kakao/unlink",
                                        "/api/v1/auth/signup",
                                        "/api/v1/auth/login",
                                        "/api/v1/auth/social/exchange",
                                        "/api/v1/auth/refresh",
                                        "/api/v1/auth/logout",
                                        "/api/v1/auth/email/send",
                                        "/api/v1/auth/email/verify",
                                        "/api/v1/auth/password/reset"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/oauth2/authorization/**",
                                        "/login/oauth2/code/**",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/v3/api-docs",
                                        "/v3/api-docs/**"
                                ).permitAll()

                                .anyRequest().authenticated()
                        //.anyRequest().permitAll()
                )

                // 소셜 로그인 설정
                .oauth2Login(oauth2 -> oauth2
                        .authorizedClientService(auth2AuthorizedClientService)
                        .authorizationEndpoint(endpoint -> endpoint
                        .authorizationRequestRepository(socialAuthorizationRequestRepository))
                        .successHandler(oAuth2SuccessHandler)
                        .failureHandler(oAuth2FailureHandler));
        http.addFilterBefore(
                new JwtAuthenticationFilter(jwtTokenProvider, loginSessionService),
                UsernamePasswordAuthenticationFilter.class
        );

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint((request, response, e) -> response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)));

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}