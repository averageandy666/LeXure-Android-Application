package coms309;

/**
 * Controller used to showcase what happens when an exception is thrown
 *
 * @author Vivek Bengre
 */

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ExceptionController {

    @RequestMapping(method = RequestMethod.GET, path = "/oops")
    public String triggerException() {
        throw new RuntimeException("Runtime exception thrown. - Chris Hausner");
    }

    @RequestMapping(method = RequestMethod.GET, path = "/oops2")
    public String triggerException2() {
        throw new RuntimeException("Runtime exception thrown added for /error. - Chris Hausner");
    }

}
