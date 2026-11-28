package com.confeccontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ConfeccontrolApplication {

	public static void main(String[] args) {
		var app = new SpringApplication(ConfeccontrolApplication.class);
		app.addInitializers(context -> {
			if (context.getEnvironment().getProperty("confeccontrol.bootstrap-admin", Boolean.class, false)
					&& context instanceof org.springframework.boot.web.server.context.WebServerApplicationContext) {
				throw new IllegalStateException("Bootstrap exige --spring.main.web-application-type=none; servidor HTTP não iniciado.");
			}
		});
		var context = app.run(args);
		if (context.getEnvironment().getProperty("confeccontrol.bootstrap-admin", Boolean.class, false)) {
			context.close();
		}
	}

}
