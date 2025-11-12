package coms309.Math;

public class Equation {
    private String name;
    private int num1, num2, result;
    private String op;

    public Equation(){

    }

    public Equation(String name, int num1, int num2, String op){
        this.name = name;
        this.num1 = num1;
        this.num2 = num2;
        this.op = op;

    }

public void compute(){
    if (op.equals("+")) {
        result = num1+num2;
    }
    else if (op.equals("-")) {
        result = num1-num2;
    }
    else if (op.equals("*")) {
        result = num1*num2;
    }
    else if (op.equals("/")) {
        result = num1/num2;
    }
    else{
        result = 0;
    }
}

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
    public int getNum1() {
        return this.num1;
    }

    public void setNum1(int num1) {
        this.num1 = num1;
    }

    public int getNum2() {
        return this.num2;
    }

    public void setNum2(int num2) {
        this.num2 = num2;
    }

    public String getOp() {
        return this.op;
    }

    public void setOp(String op) {
        this.op = op;
    }

    public int getResult() {
        return this.result;
    }





    @Override
    public String toString() {
        return name + ": " + num1 + " " + op + " "
                + num2 + " = " + result;
    }


}
