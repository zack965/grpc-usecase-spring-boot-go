package com.grpc.order_service_spring.Controllers;


import com.grpc.order_service_spring.Services.ShippingClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final ShippingClient shippingClient;

    public OrderController(ShippingClient shippingClient) {
        this.shippingClient = shippingClient;
    }

    @GetMapping("/shipping")
    public List<String> getShipping(@RequestParam String country) {
        return shippingClient.getCompaniesForCountry(country);
    }
}
