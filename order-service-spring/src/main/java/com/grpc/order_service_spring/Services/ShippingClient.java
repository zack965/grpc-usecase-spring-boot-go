package com.grpc.order_service_spring.Services;

import org.springframework.stereotype.Service;
import shipping.Shipping.ShippingRequest;
import shipping.Shipping.ShippingResponse;
import shipping.ShippingServiceGrpc;

import java.util.List;
@Service
public class ShippingClient {
    private final ShippingServiceGrpc.ShippingServiceBlockingStub stub;

    public ShippingClient(ShippingServiceGrpc.ShippingServiceBlockingStub stub) {
        this.stub = stub;
    }

    public List<String> getCompaniesForCountry(String country) {
        ShippingRequest request = ShippingRequest.newBuilder()
                .setCountry(country)
                .build();

        ShippingResponse response = stub.getShippingOptions(request); // blocking call
        return response.getCompaniesList();
    }
}
