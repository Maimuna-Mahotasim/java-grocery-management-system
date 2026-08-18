package GroceryManagement;

	import java.time.LocalDate;
	import java.time.format.DateTimeParseException;
	import java.util.List;
	import java.util.Scanner;


	public class GroceryManagerApp {


	    // Constants
	    private static final String DATA_FILE = "inventory.txt";
	    private static final double LOW_STOCK_THRESHOLD = 5.0;

	    // Core components
	    private InventoryManager inventoryManager;
	    private DataHandler dataHandler;
	    private ExpiryChecker expiryChecker;
	    private ShoppingListGenerator shoppingListGenerator;
	    private Scanner scanner;

	    // Auto-increm
	    int nextId = 1;
	    
	    public GroceryManagerApp() {
	        this.inventoryManager = new InventoryManager();
	        this.dataHandler = new DataHandler();
	        this.expiryChecker = new ExpiryChecker();
	        this.shoppingListGenerator = new ShoppingListGenerator();
	        this.scanner = new Scanner(System.in);

	        List<Item> loadedItems = dataHandler.loadFromFile(DATA_FILE);


	        // Add all items safely (no duplicates allowed)
	        for (Item item : loadedItems) {

	            // If this ID already exists, give a new one
	            while (inventoryManager.getItemById(item.getId()) != null) {
	                item.setId(nextId);
	                nextId++;
	            }

	            // Also keep nextId ahead of all IDs
	            if (item.getId() >= nextId) {
	                nextId = item.getId() + 1;
	            }

	            inventoryManager.addItem(item);
	        }
	    }

	    // Main loop
	    public void run() {
	        boolean running = true;
	        System.out.println("Welcome to the Smart Grocery Inventory Manager!");

	        while (running) {

	            MenuHandler.showMenu();
	            int choice = MenuHandler.getUserChoice(scanner);

	            switch (choice) {

	                case 1 -> addItem();
	                case 2 -> viewAllItems();
	                case 3 -> removeItem();
	                case 4 -> viewLowStock();
	                case 5 -> viewExpiringSoon();
	                case 6 -> searchItem();
	                case 7 -> viewExpiredItems();	                
	                case 8 -> updateItem();
	                case 9 -> {
	                    saveAndExit();
	                    running = false;
	                }
	                case -1 -> { /* invalid input handled */ }
	            }
	        }
	        scanner.close();
	    }

	    // --- Menu Actions ---

	    private void addItem() {

	        System.out.println("\n--- Add New Item ---");
	        System.out.print("Enter item name: ");
	        String name = scanner.nextLine();


	        System.out.print("Enter category (e.g., Produce, Dairy): ");
	        String category = scanner.nextLine();
	        double quantity = getValidDoubleInput("Enter quantity: ");

	        System.out.print("Enter unit (e.g., kg, pieces): ");
	        String unit = scanner.nextLine();
	        LocalDate expiryDate = getValidDateInput("Enter expiry date (YYYY-MM-DD): ");

	        Item newItem = new Item(nextId++, name, category, quantity, unit, expiryDate);
	        inventoryManager.addItem(newItem);

	        System.out.println("\nItem added successfully: " + newItem.getName());
	    }

	    private void viewAllItems() {
	        System.out.println("\n--- All Inventory Items ---");
	        List<Item> allItems = inventoryManager.getAllItems();
	        displayItemList(allItems);
	    }

	    private void removeItem() {

	        System.out.println("\n--- Remove Item ---");
	        int id = getValidIntInput("Enter ID of item to remove: ");

	        if (inventoryManager.removeItem(id)) {
	            System.out.println(" Item with ID " + id + " removed.");
	        } else {
	            System.out.println(" Item with ID " + id + " not found.");
	        }
	    }

	    private void viewLowStock() {

	        System.out.printf("\n--- Low Stock Items (Threshold: %.1f) ---\n", LOW_STOCK_THRESHOLD);
	        List<Item> lowStock = inventoryManager.getLowStockItems(LOW_STOCK_THRESHOLD);
	        displayItemList(lowStock);
	    }

	    private void viewExpiringSoon() {

	        System.out.println("\n--- Expiring Soon ---");
	        List<Item> allItems = inventoryManager.getAllItems();
	        int days = getValidIntInput("Enter number of days to check for expiry: ");

	        List<Item> expiringSoon = expiryChecker.getExpiringSoonItems(allItems, days);
	        displayItemList(expiringSoon);
	    }


	    private void searchItem() {

	        System.out.println("\n--- Search Item ---");
	        System.out.print("Enter item name or category to search: ");
	        String keyword = scanner.nextLine().trim().toLowerCase();

	        List<Item> allItems = inventoryManager.getAllItems();
	        List<Item> foundItems = allItems.stream()
	                .filter(item -> item.getName().toLowerCase().contains(keyword) ||
	                        item.getCategory().toLowerCase().contains(keyword))
	                .toList();


	        if (foundItems.isEmpty()) {
	            System.out.println(" No items found matching \"" + keyword + "\".");
	        } else {
	            displayItemList(foundItems);
	        }
	    }

	    private void viewExpiredItems() {

	        System.out.println("\n--- Expired Items ---");
	        List<Item> allItems = inventoryManager.getAllItems();
	        LocalDate today = LocalDate.now();

	        List<Item> expiredItems = allItems.stream()
	                .filter(item -> !item.getExpiryDate().isAfter(today))
	                .toList();
	        displayItemList(expiredItems);
	    }



	    private void updateItem() {
	        System.out.println("\n--- Update Item ---");
	        int id = getValidIntInput("Enter ID of item to update: ");

	        Item item = inventoryManager.getItemById(id);
	        if (item == null) {
	            System.out.println(" Item with ID " + id + " not found.");
	            return;
	        }


	        System.out.println("Updating Item: " + item.getName());

	        System.out.print("Enter new name (" + item.getName() + "): ");
	        String name = scanner.nextLine().trim();
	        if (!name.isEmpty()) item.setName(name);

	        System.out.print("Enter new category (" + item.getCategory() + "): ");
	        String category = scanner.nextLine().trim();
	        if (!category.isEmpty()) item.setCategory(category);

	        System.out.print("Enter new quantity (" + item.getQuantity() + "): ");
	        String qtyInput = scanner.nextLine().trim();

	        if (!qtyInput.isEmpty()) {
	            try {

	                double quantity = Double.parseDouble(qtyInput);
	                item.setQuantity(quantity);
	            } catch (NumberFormatException e) {
	                System.out.println("Invalid quantity input. Keeping previous value.");
	            }
	        }


	        System.out.print("Enter new unit (" + item.getUnit() + "): ");
	        String unit = scanner.nextLine().trim();
	        if (!unit.isEmpty()) item.setUnit(unit);

	        System.out.print("Enter new expiry date (" + item.getExpiryDate() + ", YYYY-MM-DD): ");
	        String dateInput = scanner.nextLine().trim();
	        if (!dateInput.isEmpty()) {

	            try {
	                LocalDate expiryDate = LocalDate.parse(dateInput);
	                item.setExpiryDate(expiryDate);
	            } catch (Exception e) {

	                System.out.println("Invalid date format. Keeping previous value.");
	            }
	        }

	        System.out.println(" Item updated successfully.");
	    }

	    private void saveAndExit() {
	        System.out.println("\n--- Saving and Exiting ---");
	        dataHandler.saveToFile(inventoryManager.getAllItems(), DATA_FILE);
	        System.out.println("Goodbye!");
	    }

	    // --- Utility Methods ---
	    private int getValidIntInput(String prompt) {

	        while (true) {
	            System.out.print(prompt);
	            String input = scanner.nextLine().trim();
	            try {
	                return Integer.parseInt(input);
	            } catch (NumberFormatException e) {
	                System.out.println("Invalid input. Please enter a whole number.");
	            }
	        }
	    }

	    private double getValidDoubleInput(String prompt) {

	        while (true) {
	            System.out.print(prompt);
	            String input = scanner.nextLine().trim();
	            try {
	                return Double.parseDouble(input);
	            } catch (NumberFormatException e) {
	                System.out.println("Invalid input. Please enter a number (e.g., 2.5).");
	            }
	        }
	    }

	    private LocalDate getValidDateInput(String prompt) {

	        while (true) {
	            System.out.print(prompt);
	            String dateString = scanner.nextLine().trim();
	            try {
	                return LocalDate.parse(dateString);
	            } catch (DateTimeParseException e) {
	                System.out.println("Invalid date format. Please use YYYY-MM-DD (e.g., 2025-12-31).");
	            }
	        }
	    }


	    private void displayItemList(List<Item> items) {
	        if (items.isEmpty()) {
	            System.out.println(" (List is empty)");
	            return;
	        }


	        System.out.printf("%-5s | %-20s | %-12s | %-10s | %s\n",
	                "ID", "Name", "Category", "Quantity", "Expiry Date");
	        System.out.println("--------------------------------------------------------------------");


	        for (Item item : items) {
	            System.out.printf("%-5d | %-20s | %-12s | %-5.1f %-4s | %s\n",
	                    item.getId(),
	                    item.getName(),
	                    item.getCategory(),
	                    item.getQuantity(),
	                    item.getUnit(),
	                    item.getExpiryDate());

	        }

	    }

	    // --- Main Method ---
	    public static void main(String[] args) {
	        GroceryManagerApp app = new GroceryManagerApp();
	        app.run();

	    }

	}