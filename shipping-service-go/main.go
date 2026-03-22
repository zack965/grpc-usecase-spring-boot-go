package main

import (
	"context"
	"fmt"
	"log"
	"net"
	pb "shipping-service-go/shipping-service-go/shippingpb"

	"google.golang.org/grpc"
)

type shippingServer struct {
	pb.UnimplementedShippingServiceServer
}

func (s *shippingServer) GetShippingOptions(ctx context.Context, req *pb.ShippingRequest) (*pb.ShippingResponse, error) {
	country := req.GetCountry()
	companies := []string{
		country + " - FastShip",
		country + " - QuickDeliver",
		country + " - ExpressPost",
	}
	return &pb.ShippingResponse{Companies: companies}, nil
}

func main() {
	// 3. Open a TCP port
	lis, err := net.Listen("tcp", ":50051")
	if err != nil {
		log.Fatalf("failed to listen: %v", err)
	}

	// 4. Create gRPC server, register implementation, start serving
	s := grpc.NewServer()
	pb.RegisterShippingServiceServer(s, &shippingServer{})

	fmt.Println("Shipping gRPC server listening on :50051")
	if err := s.Serve(lis); err != nil {
		log.Fatalf("failed to serve: %v", err)
	}
}
