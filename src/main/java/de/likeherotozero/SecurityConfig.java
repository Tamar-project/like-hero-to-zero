package de.likeherotozero;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService userDetailsService(ResearcherRepository users){
  return name -> { Researcher r=users.findById(name).orElseThrow(()->new UsernameNotFoundException("Unbekannt"));
   return User.withUsername(r.getUsername()).password(r.getPasswordHash()).roles("SCIENTIST").build(); };
 }
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a->a.requestMatchers("/","/login","/style.css","/error").permitAll()
   .requestMatchers("/admin/**").hasRole("SCIENTIST").anyRequest().denyAll())
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/admin",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/")) .build();
 }
}
