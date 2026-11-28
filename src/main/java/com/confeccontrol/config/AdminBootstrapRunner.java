package com.confeccontrol.config;

import com.confeccontrol.service.AdminBootstrapService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "confeccontrol.bootstrap-admin", havingValue = "true")
public class AdminBootstrapRunner implements ApplicationRunner {
    private final AdminBootstrapService bootstrap;
    private final Environment environment;
    public AdminBootstrapRunner(AdminBootstrapService bootstrap, Environment environment) {
        this.bootstrap = bootstrap; this.environment = environment;
    }
    @Override public void run(ApplicationArguments args) {
        if (!"none".equalsIgnoreCase(environment.getProperty("spring.main.web-application-type")))
            throw new IllegalStateException("Bootstrap exige spring.main.web-application-type=none.");
        bootstrap.criar(environment.getProperty("CONFEC_BOOTSTRAP_NOME"),
                environment.getProperty("CONFEC_BOOTSTRAP_LOGIN"), environment.getProperty("CONFEC_BOOTSTRAP_SENHA"));
    }
}
