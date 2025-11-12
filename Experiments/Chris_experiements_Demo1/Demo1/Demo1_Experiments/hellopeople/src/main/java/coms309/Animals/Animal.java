package coms309.Animals;
//Added by Chris Hausner
public class Animal {

    private String name;
    private int age;

    public Animal(){

    }

    public Animal(String name, int age){
        this.name = name;
        this.age = age;

    }


    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return this.age;
    }

    public void setAge(int age) {
        this.age = age;
    }






    @Override
    public String toString() {
        return name + " "
                + age;
    }
}
