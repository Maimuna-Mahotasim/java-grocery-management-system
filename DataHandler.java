package GroceryManagement;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DataHandler {

    public List<Item> loadFromFile(String filename) {
        List<Item> items = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return items;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String category = parts[2];
                    double quantity = Double.parseDouble(parts[3]);
                    String unit = parts[4];
                    LocalDate expiryDate = LocalDate.parse(parts[5]);
                    items.add(new Item(id, name, category, quantity, unit, expiryDate));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
        return items;
    }
    public void saveToFile(List<Item> items, String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Item item : items) {
                bw.write(item.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
}