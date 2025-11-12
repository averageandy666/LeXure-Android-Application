package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple Hello World Controller to display the string returned
 *
 * @author Vivek Bengre
 */

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309: This version of the tutorial was changed by Chris Hausner. ";
    }
    @GetMapping("/chris")
    public String chris() {
        return "Added a mapping by Chris Hausner. ";
    }


}
