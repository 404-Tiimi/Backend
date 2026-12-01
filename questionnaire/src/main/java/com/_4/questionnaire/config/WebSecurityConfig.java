package com._4.questionnaire.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration 
@EnableMethodSecurity(securedEnabled = true)
public class WebSecurityConfig {
    // Create a BCrypt encoder to encrypt passwords.
    @Bean 
    public BCryptPasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    // Defines page access permissions and login functionality.
    @Bean 
	public SecurityFilterChain configure(HttpSecurity http) throws Exception {
		http
			.cors(Customizer.withDefaults())
			.csrf(csrf -> csrf
            .ignoringRequestMatchers("/rest/**"))

			.authorizeHttpRequests( authorize -> authorize 
                // The registry and static files are public.
                .requestMatchers("/auth/login").permitAll() // Public signup and static assets.
                .requestMatchers("/rest/**").permitAll()
				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // All other pages require you to log in.
				.anyRequest().authenticated()                 // All other paths must be authenticated.
			)      

			.headers(headers -> headers
    		.frameOptions(frame -> frame.sameOrigin())
) 
			
			// If you don't give loginPage
        // Specifies the login page and the page displayed after a successful login.
		.formLogin( formlogin -> formlogin                    // your application will use the
			.loginPage("/auth/login")                          // spring boot default login page.
			.loginProcessingUrl("/auth/login")
			.failureUrl("/auth/login?error")
			.defaultSuccessUrl("/", true)      // <-- Tells where to go after
			.permitAll()                                  // successful login.
		)
        // Defines the logout process.
		.logout( logout -> logout
			.invalidateHttpSession(true)
            .logoutSuccessUrl("/auth/login?logout")
			.permitAll()
		);
		return http.build();
	}

	// Specifies which frontend can send REST requests.
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(List.of("http://localhost:5173","https://404-Tiimi.github.io"));
		configuration.setAllowedMethods(List.of(
				"GET", "POST", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("Content-Type"));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source =
				new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

}
