package GroceryManagement;

import java.util.Scanner;

public class MenuHandler {

    public static void showMenu() {
        System.out.println("\n===== Smart Grocery Inventory Manager =====");
        System.out.println("1. Add Item"); 
        System.out.println("2. View All Items"); 
        System.out.println("3. Remove Item"); 
        System.out.println("4. View Low Stock"); 
        System.out.println("5. View Expiring Soon"); 
        System.out.println("6. Search Item"); 
        System.out.println("7. View Expired Items"); 
        System.out.println("8. Save & Exit"); 
        System.out.println("9. Update Item"); 
        System.out.println("=========================================");
        System.out.print("Enter choice (1-9): "); 
    }
    public static int getUserChoice(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 9) {
                    return choice;
                } else {
                    System.out.print("Invalid choice. Enter a number between 1 and 9: ");
                }
            } 
            catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number between 1 and 9: ");
            }
        }
    }
}