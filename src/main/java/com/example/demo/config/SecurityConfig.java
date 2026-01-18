package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@EnableWebSecurity
@Configuration
public class SecurityConfig {
	
	@Autowired
	private UserDetailsService myuserdetailsservice;
	
	@Bean
	SecurityFilterChain securityfilterchain(HttpSecurity http) throws Exception {
		return http
				   .csrf(csrf->csrf.disable())
				   .authorizeHttpRequests(auth->auth
						   .requestMatchers("/login").permitAll()
						   .requestMatchers("/signup").permitAll()
						   .requestMatchers("/registerUser").permitAll()
						   .requestMatchers("/home").permitAll()
						   .requestMatchers("/admin/home").permitAll()
						   .anyRequest().authenticated()
						   )
				   .formLogin(form -> form
			                .loginPage("/login")
			                .defaultSuccessUrl("/home", true)
			                .permitAll()
			            )
				   .logout(logout -> logout
				            .logoutSuccessUrl("/login?logout")
				        )
				   //.sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				   .build();
		
	}
	
	@Bean
    AuthenticationProvider authenticationProvider() {
	   DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
	   provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
	   provider.setUserDetailsService(myuserdetailsservice);
	   return provider;   
   }

}
