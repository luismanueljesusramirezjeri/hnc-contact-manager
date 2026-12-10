
package pe.hnc.contact_manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.SecurityFilterChain;
import pe.hnc.contact_manager.repository.UserRepository;
import pe.hnc.contact_manager.security.EnabledAccountSessionFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository userRepository)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/error",
                                "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/contacts/*/delete").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/contacts/new", "/contacts/*/edit").authenticated()
                        .requestMatchers(HttpMethod.POST, "/contacts", "/contacts/*").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureHandler((request, response, exception) -> {
                            String target = exception instanceof DisabledException
                                    ? "/login?disabled"
                                    : "/login?error";
                            response.sendRedirect(request.getContextPath() + target);
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .addFilterBefore(new EnabledAccountSessionFilter(userRepository), AuthorizationFilter.class);

        return http.build();
    }
}
