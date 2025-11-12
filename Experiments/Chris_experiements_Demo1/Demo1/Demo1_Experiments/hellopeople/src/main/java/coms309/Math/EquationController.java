package coms309.Math;

import coms309.Math.Equation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
public class EquationController {



    HashMap<String, Equation> equationList = new  HashMap<>();


    @GetMapping("/equation")
    public  HashMap<String,Equation> getAllEquations() {
        return equationList;
    }



    @PostMapping("/equation/add")
    public  String createEquation(@RequestBody Equation e) {
        e.compute();
        equationList.put(e.getName(), e);
        return "New equation "+ e.getName() + " Saved";
    }


    @GetMapping("/equation/{name}")
    public Equation getEquation(@PathVariable String name) {
        Equation e = equationList.get(name);
        return e;
    }


    @PutMapping("/equation/edit/{name}")
    public Equation updateEquation(@PathVariable String name, @RequestBody Equation e) {
        equationList.replace(name, e);
        return equationList.get(name);
    }


    @DeleteMapping("/equation/delete/{name}")
    public HashMap<String, Equation> deleteEquation(@PathVariable String name) {
        equationList.remove(name);
        return equationList;
    }




}
