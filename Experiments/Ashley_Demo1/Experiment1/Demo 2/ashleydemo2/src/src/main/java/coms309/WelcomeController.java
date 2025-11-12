package src.main.java.coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@RestController
class WelcomeController {

    @GetMapping(path = "")
    public String welcome() {
        return "Hello and welcome to COMS 309!";
    }

    @GetMapping(path = "/{name}")
    public String welcome(@PathVariable String name) {
        if (!name.isBlank())
            return "Hello " + name;
        else
            return "No name specified";
    }

   /* // does this work???
    @GetMapping("/{task}")
    public String welcomeTask(@PathVariable String task){
        return task + " added to tasks list!";
    }*/
}
