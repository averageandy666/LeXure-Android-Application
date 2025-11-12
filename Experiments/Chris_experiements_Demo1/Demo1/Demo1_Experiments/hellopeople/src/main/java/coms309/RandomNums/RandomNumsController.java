package coms309.RandomNums;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class RandomNumsController {

    HashMap<Integer, RandomNums> numberList = new  HashMap<>();


    @GetMapping("/number")
    public  HashMap<Integer,RandomNums> getAllRandomNums() {
        return numberList;
    }


    @PostMapping("/number/add")
    public  String createNumber(@RequestBody RandomNums number) {
        System.out.println(number);
        numberList.put(number.getNum(), number);
        return "New number added: "+ number.getNum() + " use: " + number.getUse();
    }

    @GetMapping("/number/find/{number}")
    public RandomNums getNumber(@PathVariable Integer number) {
        RandomNums n = numberList.get(number);

        if (n == null){
            throw new NoSuchElementException("No Number found.");
        }
        return n;
    }


    @PutMapping("/number/update/{number}")
    public RandomNums updateNumber(@PathVariable Integer number, @RequestBody RandomNums n) {
        numberList.remove(number);
        numberList.put(n.getNum(), n);
        return numberList.get(number);
    }


    @DeleteMapping("/number/delete/{number}")
    public HashMap<Integer, RandomNums> deleteNumber(@PathVariable Integer number) {
        numberList.remove(number);
        return numberList;
    }



//TODO

    @GetMapping("/number/random")
    public  RandomNums getARandomNums() {

        if (numberList.isEmpty()) {
            throw new NoSuchElementException("No numbers useable.");
        }
        List<RandomNums> values = new ArrayList<>(numberList.values());
        Random rand = new Random();

        int randomIndex = rand.nextInt(values.size());

        while (values.get(randomIndex).getUse() == false){
            randomIndex = rand.nextInt(values.size());
        }

        return values.get(randomIndex);

    }


}
