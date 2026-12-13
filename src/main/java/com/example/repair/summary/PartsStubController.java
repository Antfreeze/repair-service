package com.example.repair.summary;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo")
public class PartsStubController {

    @GetMapping("/stubs/parts")
    public PartsInfo parts(@RequestParam(defaultValue = "") String deviceName) {
        boolean available = !deviceName.contains("iPhone");
        if (available) {
            return new PartsInfo(true, "Parts are available in the local warehouse");
        }
        return new PartsInfo(false, "Parts must be ordered from the supplier");
    }
}
