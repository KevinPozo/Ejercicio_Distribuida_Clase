package com.programacion.distribuida.authors;
//1) Recompilar aplicacion
//Generar la imagen
//Desplegar la app
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;

@ApplicationScoped
public class AuthorLifecycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8070")
    Integer appPort;

    @Inject
    @ConfigProperty(name = "app.name")
    String appName;

    private String serviceID;

    public void init(@Observes StartupEvent event, Vertx vertx) {
        System.out.println("AuthorLifecycle.init() called");
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);

            ConsulClient client = ConsulClient.create(vertx, options);
            String ipAddress = getLocalIpAddress();

            this.serviceID = "%s-%s:%d".formatted(appName, ipAddress, appPort);
            var checkURL = "http://%s:%d/ping".formatted(ipAddress,appPort);
            var checkOptiones = new CheckOptions()
                    .setHttp(checkURL)
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            var tags = List.of(
                    "traefik.enable=true",
                    "traefik.http.routers.router-app-authors.rule=PathPrefix(`/authors`)"
            );

            ServiceOptions serviceOptions = new ServiceOptions()
                    .setName(appName)
                    .setId(serviceID)
                    .setAddress(ipAddress)
                    .setPort(appPort)
                    .setTags(tags)
                    .setCheckOptions(checkOptiones);

            client.registerService(serviceOptions)
                    .onSuccess(it -> System.out.println("Service registered with consul: " + serviceID))
                    .onFailure(it -> System.out.println("Service registration failed: " + it.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void destroy(@Observes ShutdownEvent event, Vertx vertx) {
        System.out.println("AuthorLifecycle.destroy() called");
        try {
            ConsulClientOptions options = new ConsulClientOptions()
                    .setHost(consulHost)
                    .setPort(consulPort);

            ConsulClient client = ConsulClient.create(vertx, options);

            client.deregisterService(serviceID)
                    .onSuccess(it -> System.out.println("Service deregistered from consul: " + serviceID))
                    .onFailure(it -> System.out.println("Service deregistration failed: " + it.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getLocalIpAddress() throws Exception {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        }
    }
}
