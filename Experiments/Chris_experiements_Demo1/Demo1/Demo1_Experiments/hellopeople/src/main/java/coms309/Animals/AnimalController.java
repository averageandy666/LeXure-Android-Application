package coms309.Animals;

import coms309.Animals.Animal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.NoSuchElementException;

@RestController
public class AnimalController {

    HashMap<String, Animal> animalList = new  HashMap<>();

    @GetMapping("/animal")
    public  HashMap<String,Animal> getAllanimals() {
        return animalList;
    }


    @PostMapping("/animal/add")
    public  String createAnimal(@RequestBody Animal animal) {
        System.out.println(animal);
        animalList.put(animal.getName(), animal);
        return "New animal named: "+ animal.getName() + " age: " + animal.getAge() + " Saved.";
    }

    @GetMapping("/animal/find/{name}")
    public Animal getAnimal(@PathVariable String name) {
        Animal a = animalList.get(name);

        if (a == null){
            throw new NoSuchElementException("No animal found with this name.");
        }
        return a;
    }







    @PutMapping("/animal/update/{name}")
    public Animal updateAnimal(@PathVariable String name, @RequestBody Animal a) {
        animalList.remove(name);
        animalList.put(a.getName(), a);
        return animalList.get(name);
    }


    @DeleteMapping("/animal/delete/{name}")
    public HashMap<String, Animal> deleteAnimal(@PathVariable String name) {
        animalList.remove(name);
        return animalList;
    }


@PatchMapping("/animal/update/{name}")
public Animal patchAnimal(@PathVariable String name, @RequestBody HashMap<String, Object> updates) {
    Animal existingAnimal = animalList.get(name);
    if (existingAnimal == null) {
        throw new NoSuchElementException("No animal found with this name.");
    }
    if (updates.containsKey("name")) {
        String updatedName = (String) updates.get("name");
        //Remove the old entry and reinsert with the new key
        animalList.remove(name);
        existingAnimal.setName(updatedName);
        animalList.put(updatedName, existingAnimal);
    }
    if (updates.containsKey("age")) {
        existingAnimal.setAge((Integer) updates.get("age"));
    }
    System.out.println(updates);
    return existingAnimal;
}






}
