package com.programacion.distribuida.customers.rest;

import com.programacion.distribuida.customers.dtos.CustomerDto;
import com.programacion.distribuida.customers.dtos.PurchaseOrderDto;
import com.programacion.distribuida.customers.services.interfaces.CustomerService;
import com.programacion.distribuida.customers.services.interfaces.PurchaseOrderService;
import io.smallrye.stork.Stork;
import io.smallrye.stork.api.Service;
import io.smallrye.stork.api.ServiceInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerRest {

    private final CustomerService customerService;
    private final PurchaseOrderService purchaseOrderService;

    @Inject
    public CustomerRest(CustomerService customerService, PurchaseOrderService purchaseOrderService) {
        this.customerService = customerService;
        this.purchaseOrderService = purchaseOrderService;
    }

    @GET
    public List<CustomerDto> findAll() {
        return customerService.findAll();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        return customerService.findById(id)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @POST
    public Response create(CustomerDto dto) {
        CustomerDto created = customerService.create(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, CustomerDto dto) {
        return customerService.update(id, dto)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (customerService.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/{id}/orders")
    public List<PurchaseOrderDto> findOrdersByCustomer(@PathParam("id") Long id) {
        return purchaseOrderService.findByCustomer(id);
    }

    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String test() {
        Stork stork = Stork.getInstance();
        Map<String, Service> services = stork.getServices();
        services.forEach((name, service) -> {
            System.out.println("-------------------------------------");
            System.out.println("Service name: " + name);
            service.getInstances().subscribe()
                    .with(list -> {
                        for (var it : list) {
                            System.out.println("Instancia: " + it.getHost() + ":" + it.getPort());
                        }
                    });
        });

        Service service = stork.getService("books-api");
        List<ServiceInstance> instances = service.getInstances().await().indefinitely();
        ServiceInstance selected = service.getLoadBalancer().selectServiceInstance(instances);

        System.out.println("-------------------------------------");
        System.out.println("Selected instance: " + selected.getHost() + ":" + selected.getPort());
        return String.format("Selected instance: %s:%d", selected.getHost(), selected.getPort());
    }
}
