package com.confeccontrol.config;
import java.util.List;
import com.confeccontrol.repository.UsuarioRepository;
import com.confeccontrol.security.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.*;
import org.springframework.security.web.context.*;
import org.springframework.security.web.csrf.*;
import org.springframework.web.cors.CorsConfigurationSource;
@Configuration
public class SecurityConfig {
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationManager authenticationManager(UsuarioAuthenticationProvider provider) { return new ProviderManager(provider); }
    @Bean public SecurityContextRepository securityContextRepository() {
        return new DelegatingSecurityContextRepository(new RequestAttributeSecurityContextRepository(), new HttpSessionSecurityContextRepository());
    }
    @Bean public HttpSessionCsrfTokenRepository csrfTokenRepository() { return new HttpSessionCsrfTokenRepository(); }
    @Bean public SessionAuthenticationStrategy sessionAuthenticationStrategy(HttpSessionCsrfTokenRepository csrf) {
        return new CompositeSessionAuthenticationStrategy(List.of(new ChangeSessionIdAuthenticationStrategy(), new CsrfAuthenticationStrategy(csrf)));
    }
    @Bean @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @org.springframework.beans.factory.annotation.Qualifier("corsConfigurationSource") CorsConfigurationSource cors,
            SecurityContextRepository contexts, HttpSessionCsrfTokenRepository csrf,
            SessionAuthenticationStrategy sessions, SecurityJsonErrors errors, UsuarioRepository usuarios) throws Exception {
        http.cors(c -> c.configurationSource(cors))
            .csrf(c -> c.csrfTokenRepository(csrf))
            .securityContext(c -> c.securityContextRepository(contexts).requireExplicitSave(true))
            .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED).sessionAuthenticationStrategy(sessions))
            .requestCache(c -> c.disable()).formLogin(c -> c.disable()).httpBasic(c -> c.disable())
            .exceptionHandling(c -> c.authenticationEntryPoint((req,res,ex) -> errors.write(req,res,401,"Autenticação necessária."))
                .accessDeniedHandler((req,res,ex) -> errors.write(req,res,403,ex instanceof CsrfException ? "Token CSRF ausente ou inválido." : "Acesso não permitido.")))
            .authorizeHttpRequests(c -> c.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET,"/csrf").permitAll().requestMatchers(HttpMethod.POST,"/login").permitAll()
                .requestMatchers(HttpMethod.GET,"/me").authenticated().requestMatchers(HttpMethod.POST,"/logout").authenticated()
                .requestMatchers(HttpMethod.POST,"/producao-servicos/{id}/iniciar", "/producao-servicos/{id}/concluir")
                    .hasAnyRole("ADMINISTRADOR", "ENCARREGADO")
                .requestMatchers(HttpMethod.GET,"/meu-setor/producoes", "/meu-setor/etapas/{id}")
                    .hasAnyRole("ADMINISTRADOR", "ENCARREGADO")
                .anyRequest().hasRole("ADMINISTRADOR"))
            .logout(c -> c.logoutUrl("/logout").invalidateHttpSession(true).clearAuthentication(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req,res,auth) -> { if(auth == null) errors.write(req,res,401,"Autenticação necessária."); else res.setStatus(204); }))
            .addFilterAfter(new SessionRevalidationFilter(usuarios,errors,contexts), org.springframework.web.filter.CorsFilter.class);
        return http.build();
    }
}
