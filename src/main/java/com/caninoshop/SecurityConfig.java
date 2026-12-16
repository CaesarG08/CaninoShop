
package com.caninoshop;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HU05: autorizacion por rol, usando los usuarios y roles persistidos en MySQL.
 * Mantiene los perfiles ADMIN, ENCARGADO y CLIENTE propios de CaninoShop.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(requests -> requests

                // Paginas publicas, recursos e inicio de sesion.
                .requestMatchers("/", "/login", "/registro/**", "/acceso_denegado",
                        "/webjars/**", "/js/**", "/css/**", "/fav/**").permitAll()

                // HU04: solo ADMIN puede gestionar roles de otros usuarios.
                .requestMatchers("/usuario/**").hasRole("ADMIN")

                // HU03: los usuarios identificados pueden actualizar SU propio perfil.
                .requestMatchers("/perfil", "/perfil/**").authenticated()

                // Usuarios internos gestionan pedidos.
                .requestMatchers("/pedido/**").hasAnyRole("ADMIN", "ENCARGADO")

                // Reportes administrativos.
                .requestMatchers("/reporte/**").hasRole("ADMIN")

                // Solo CLIENTE compra, consulta sus pedidos y notificaciones.
                .requestMatchers("/carrito/**", "/mispedidos/**",
                        "/notificaciones/**").hasRole("CLIENTE")

                // ENCARGADO consulta el panel de productos, pero no los modifica.
                .requestMatchers(HttpMethod.GET, "/producto/administrar")
                .hasAnyRole("ADMIN", "ENCARGADO")

                // Todos pueden consultar el catalogo, nunca modificarlo de forma anonima.
                .requestMatchers(HttpMethod.GET, "/producto/listado", "/producto/buscar",
                        "/producto/destacados", "/producto/detalle/**").permitAll()

                // Administracion de catalogo: restringida a ADMIN.
                .requestMatchers("/categoria/**", "/producto/**").hasRole("ADMIN")

                .anyRequest().authenticated()

        ).formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()

        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()

        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")

        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
