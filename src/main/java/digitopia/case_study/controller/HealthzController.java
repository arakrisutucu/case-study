package digitopia.case_study.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/healtz")
public class HealthzController {

    @GetMapping
    public String ok() {
        return "ok";
    }
}
