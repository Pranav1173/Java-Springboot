class Animal {
    void sound() {
        System.out.println("Animal makes a sound");
    }
}

class Cat extends Animal {
    int age;
    Cat(int age) {
        this.age = age;
    }

    void tellAge() {
        System.out.println("Age of Cat is " + age);
    }

    @Override
    // method overriding aka runtime polymorphism
    void sound() {
        System.out.println("Cat meows");
    }
}

class Dog extends Animal {
    private int age;

    Dog(int age) {
        this.age = age;
    }
    @Override
    void sound() {
        System.out.println("Dog barks");
    }

    void tellAge() {
        System.out.println("Dog tells age " + age);
    }
}

class Calculator {
    int add(int a, int b) {
        return a + b;
    }
    // method overloading -> same class, same function different signature
    double add(double a, double b) {
        return a + b;
    }
}

class MathConstants{
    public static double pi = (double) 22 /7;
}

class Circle {
    double radius;
    Circle(double radius) {
        this.radius = radius;
    }
    double circumference() {
        return MathConstants.pi * this.radius;
    }
    double area() {
        return this.radius * this.radius * MathConstants.pi;
    }
}

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.print("Hello and welcome!\n");

        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            System.out.println("i = " + i);
        }
        System.out.print("\n");
        Cat cat = new Cat(13);
        cat.tellAge();
        cat.sound();

        System.out.print("\n");
        Dog dog = new Dog(23);
        dog.sound();
        dog.tellAge();

        System.out.print("\n");
        Circle circle = new Circle(7);
        double circumference = circle.circumference();
        double area = circle.area();
        System.out.print("Area of circle is " + area + " & Circumference is " + circumference);
    }
}