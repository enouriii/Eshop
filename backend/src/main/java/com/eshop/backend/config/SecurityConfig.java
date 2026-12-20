package com.eshop.backend.config;

import com.eshop.backend.security.JwtAuthenticationFilter;
import com.eshop.backend.security.JwtService;
import com.eshop.backend.security.ReponsesSecurite;
import com.eshop.backend.security.UtilisateurDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filtresDeSecurite(HttpSecurity http,
                                                 JwtService jwtService,
                                                 UtilisateurDetailsService detailsService,
                                                 ReponsesSecurite reponsesSecurite) throws Exception {

        JwtAuthenticationFilter filtreJwt = new JwtAuthenticationFilter(jwtService, detailsService);

        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erreurs -> erreurs
                        .authenticationEntryPoint(reponsesSecurite)
                        .accessDeniedHandler(reponsesSecurite))
                .authorizeHttpRequests(acces -> acces
                        // Toujours accessibles
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Catalogue : lecture publique
                        .requestMatchers(HttpMethod.GET, "/api/produits/**", "/api/categories/**").permitAll()

                        // Espaces réservés à un rôle
                        .requestMatchers("/api/commandes/**").hasRole("CLIENT")
                        .requestMatchers("/api/livraisons/**").hasRole("LIVREUR")

                        // Écriture sur le catalogue et administration : ADMIN uniquement
                        .requestMatchers("/api/produits/**", "/api/categories/**", "/api/admin/**")
                        .hasRole("ADMIN")

                        // Tout le reste : il faut être connecté
                        .anyRequest().authenticated())
                .addFilterBefore(filtreJwt, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}