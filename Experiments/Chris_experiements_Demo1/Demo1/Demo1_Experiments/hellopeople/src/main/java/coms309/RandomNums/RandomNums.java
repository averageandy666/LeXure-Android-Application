package coms309.RandomNums;

public class RandomNums {
    private int num;
    private boolean use;

    public RandomNums(){

    }

    public RandomNums(int num){
        this.num = num;
        this.use = true; //Use by defualt
    }
    public RandomNums(int num, boolean use){
        this.num = num;
        this.use = use;

    }



    public int getNum() {
        return this.num;
    }

    public void setNum(int num) {
        this.num = num;
    }
    public boolean getUse() {
        return this.use;
    }

    public void setUse(boolean use) {
        this.use = use;
    }






    @Override
    public String toString() {
        return num + ": " + use;
    }


}