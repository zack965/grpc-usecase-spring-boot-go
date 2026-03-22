package com.grpc.order_service_spring;

import io.grpc.Channel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;
import shipping.ShippingServiceGrpc;

@Configuration
public class GrpcClientConfig {
    @Bean
    public ShippingServiceGrpc.ShippingServiceBlockingStub shippingStub(GrpcChannelFactory channels) {
        Channel channel = channels.createChannel("shipping");
        return ShippingServiceGrpc.newBlockingStub(channel);
    }

}
