package main;

public class Main {
    public static void main(String[] args) {
        System.out.println("Choose Interface:");
        System.out.println("1. GUI");
        System.out.println("2. Text-Based Interface");
        int choice = new java.util.Scanner(System.in).nextInt();

        if (choice == 1) {
            new LibraryGUI().setVisible(true);
        } else {
            src.main.TextBasedInterface.run();
        }
    }
}