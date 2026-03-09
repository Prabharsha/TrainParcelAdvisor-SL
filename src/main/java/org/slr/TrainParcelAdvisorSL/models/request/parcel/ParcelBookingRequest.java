package org.slr.TrainParcelAdvisorSL.models.request.parcel;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParcelBookingRequest {
    @NotBlank(message = "Sender's name is required")
    private String senderName;

    @NotBlank(message = "Sender's address is required")
    private String senderAddress;

    @NotBlank(message = "Sender's NIC is required")
    private String senderNic;

    @NotBlank(message = "Sender's mobile number is required")
    private String senderMobile;

    @NotBlank(message = "Sender's email is required")
    @Email(message = "Invalid sender email format")
    private String senderEmail;

    @NotBlank(message = "Starting destination is required")
    private String startingDestination;

    @NotBlank(message = "Destination is required")
    private String destination;

    @NotBlank(message = "Receiver's name is required")
    private String receiverName;

    @NotBlank(message = "Receiver's address is required")
    private String receiverAddress;

    @NotBlank(message = "Receiver's email is required")
    @Email(message = "Invalid receiver email format")
    private String receiverEmail;

    @NotBlank(message = "Parcel type is required")
    private String parcelType;

    @NotNull(message = "Number of parcels is required")
    @Min(value = 1, message = "Number of parcels must be at least 1")
    private Integer numberOfParcels;

    @NotNull(message = "Date is required")
    @Future(message = "Date must be in the future")
    private LocalDate date;

    @NotNull(message = "Weight is required")
    @Min(value = 0, message = "Weight must be greater than 0")
    private Double weightInKg;

    @NotBlank(message = "Train number is required")
    private String trainNumber;
}
