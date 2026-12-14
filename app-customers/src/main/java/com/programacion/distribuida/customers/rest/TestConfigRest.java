package com.programacion.distribuida.customers.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Optional;

@Path("/config")
public class TestConfigRest {

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8090")
    Integer port;

    @Inject
    @ConfigProperty(name = "app.name")
    String appName;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String test() {
        Config config = ConfigProvider.getConfig();
        config.getConfigSources().forEach(source ->
                System.out.printf("[%5d] %s%n", source.getOrdinal(), source.getName())
        );

        Optional<String> appTitle = config.getOptionalValue("app.title", String.class);
        String resolvedName = config.getValue("app.name", String.class);

        System.out.println("-------------------------------");
        System.out.println("app.name: " + resolvedName);
        System.out.println("quarkus.http.port: " + port);
        System.out.println("app.title: " + appTitle.orElse("No encontrado"));

        return String.format("app.name=%s, port=%d, app.title=%s",
                appName, port, appTitle.orElse("No encontrado"));
    }
}
