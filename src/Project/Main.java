package Project;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        int selection;
        Scanner sc = new Scanner(System.in);
        do{
            System.out.println("\n====Select Your Requirement=====");
            System.out.println("1. Student Management");
            System.out.println("2. Course Catalogue");
            System.out.println("3. Course Registration");
            System.out.println("4. Student Academic Summary");
            System.out.println("Press 0 For Exit");
            System.out.println("Enter your Requirement : ");

            selection = Integer.parseInt(sc.nextLine().trim());
            switch (selection) {
                case 1:
                    StudentMain.run(sc);
                    break;

                case 2:
                    CatalogueMain.run(sc);
                    break;
                case 3:
                    RegistrationMain.run(sc);
                    break;
                case 4:
                    SummaryMain.run(sc);
                    break;
                case 0:
                    System.out.println("Exiting program...");
                    break;

                default:
                    System.out.println("Invalid Selection");
                    break;

            }


        }while(selection != 0);
        sc.close();
    }
}

class RegistrationException extends Exception {

    public RegistrationException(String message) {
        super(message);
    }
}