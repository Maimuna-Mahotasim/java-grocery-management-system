package GroceryManagement;

import java.util.ArrayList;
import java.util.List;

public class InventoryManager {
    private List<Item> items;

    public InventoryManager() {
        this.items = new ArrayList<>();
    }
    public void addItem(Item item) {
        items.add(item);
    }
    public boolean removeItem(int id) {
        return items.removeIf(item -> item.getId() == id);
    }
    public List<Item> getAllItems() {
        return items;
    }
    public List<Item> getLowStockItems(double threshold) {
        List<Item> lowStock = new ArrayList<>();
        for (Item item : items) {
            if (item.getQuantity() < threshold) {
                lowStock.add(item);
            }
        }
        return lowStock;
    }
    public Item getItemById(int id) {
        for (Item item : items) {
            if (item.getId() == id) return item;
        }
        return null;
    }
}