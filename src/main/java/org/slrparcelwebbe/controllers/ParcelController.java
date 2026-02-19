package org.slrparcelwebbe.controllers;

import lombok.AllArgsConstructor;
import org.slrparcelwebbe.service.ParcelService;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/api/parcel")
public class ParcelController {
    private final ParcelService parcelService;
} 