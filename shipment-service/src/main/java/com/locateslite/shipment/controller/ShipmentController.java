package com.locateslite.shipment.controller;

import com.locateslite.shipment.dto.CreateShipmentRequest;
import com.locateslite.shipment.dto.ShipmentResponse;
import com.locateslite.shipment.dto.UpdateShipmentStatusRequest;
import com.locateslite.shipment.service.ShipmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shipments")
@Tag(
    name = "Shipment Management",
    description = "APIs for creating, retrieving and managing shipments"
)
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @Operation(
        summary = "Create a new shipment",
        description = "Creates a shipment with a unique tracking number and initial CREATED status."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Shipment created successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid shipment request",
            content = @Content
        )
    })
    @PostMapping
    public ResponseEntity<ShipmentResponse> createShipment(
            @Valid @RequestBody CreateShipmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shipmentService.createShipment(request));
    }

    @Operation(
        summary = "Get all shipments",
        description = "Retrieves a list of all shipments stored in the database."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Shipments retrieved successfully"
    )
    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getAllShipments() {

        return ResponseEntity.ok(
                shipmentService.getAllShipments());
    }

    @Operation(
        summary = "Get shipment by tracking number",
        description = "Retrieves shipment details using its unique tracking number."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Shipment found successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Shipment not found",
            content = @Content
        )
    })
    @GetMapping("/{trackingNumber}")
    public ResponseEntity<ShipmentResponse> getShipmentByTrackingNumber(
            @Parameter(
                description = "Unique shipment tracking number",
                example = "LOC-148631138DC2"
            )
            @PathVariable String trackingNumber) {

        return ResponseEntity.ok(
                shipmentService.getShipmentByTrackingNumber(trackingNumber));
    }

    @Operation(
        summary = "Update shipment status",
        description = "Updates the shipment status while enforcing valid lifecycle transitions."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Shipment status updated successfully"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid status request",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Shipment not found",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Invalid shipment status transition",
            content = @Content
        )
    })
    @PatchMapping("/{trackingNumber}/status")
    public ResponseEntity<ShipmentResponse> updateShipmentStatus(
            @Parameter(
                description = "Unique shipment tracking number",
                example = "LOC-148631138DC2"
            )
            @PathVariable String trackingNumber,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {

        return ResponseEntity.ok(
                shipmentService.updateShipmentStatus(trackingNumber, request));
    }
}
