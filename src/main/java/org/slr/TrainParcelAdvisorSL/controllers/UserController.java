package org.slr.TrainParcelAdvisorSL.controllers;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.models.request.login.UserLoginCredentialsRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.service.DestinationService;
import org.slr.TrainParcelAdvisorSL.service.ParcelService;
import org.slr.TrainParcelAdvisorSL.service.TrainService;
import org.slr.TrainParcelAdvisorSL.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
public class UserController {

    private final UserService userService;
    private final TrainService trainService;
    private final DestinationService destinationService;
    private final ParcelService parcelService;

    @PostMapping("/login")
    public DefaultResponse login(@RequestBody UserLoginCredentialsRequest request) {
        return userService.login(request);
    }

    @GetMapping("/trains")
    public DefaultResponse getTrains() {
        return DefaultResponse.success(trainService.getTrainList());
    }

    @GetMapping("/destinations")
    public DefaultResponse getDestinations() {
        return DefaultResponse.success(destinationService.getDestinationList());
    }

    @GetMapping("/parcel-types")
    public DefaultResponse getParcelTypes() {
        return DefaultResponse.success(parcelService.getParcelTypeDetails());
    }
}
