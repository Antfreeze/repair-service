package com.example.repair.summary;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("demo")
public class DeliveryStubController {

    @GetMapping("/stubs/delivery")
    public DeliveryInfo delivery(@RequestParam(defaultValue = "") String deviceName,
                                 @RequestParam(defaultValue = "0") long delayMs) throws InterruptedException {
        if (delayMs > 0) {
            Thread.sleep(delayMs);
        }
        return new DeliveryInfo(3, "Standard delivery takes three days");
    }
}
