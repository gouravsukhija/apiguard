package com.apiguard;

import com.apiguard.cli.ApiguardCliRunner;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;

@SpringBootApplication
public class ApiGuardApplication {

    public static void main(String[] args) {
        if (args.length > 0 && "analyze".equals(args[0])) {
            runCli(args);
        } else {
            SpringApplication.run(ApiGuardApplication.class, args);
        }
    }

    private static void runCli(String[] args) {
        SpringApplication app = new SpringApplication(ApiGuardApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.setBannerMode(Banner.Mode.OFF);
        app.setDefaultProperties(Map.of(
                "logging.level.root", "WARN",
                "logging.level.com.apiguard", "WARN"
        ));
        // Keep ambient DEBUG/TRACE settings out of machine-readable CLI output.
        // Only CliArgs should interpret user-supplied paths and options.
        try (ConfigurableApplicationContext ctx = app.run("--debug=false", "--trace=false")) {
            int exitCode = ctx.getBean(ApiguardCliRunner.class).run(args);
            System.exit(exitCode);
        }
    }
}
