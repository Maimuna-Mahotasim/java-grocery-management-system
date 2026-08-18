package GroceryManagement;

import java.util.List;
import java.util.stream.Collectors;

public class ShoppingListGenerator {

    public List<Item> generateLowStockList(List<Item> items, double threshold) {
        return items.stream()
                .filter(i -> i.getQuantity() < threshold)
                .collect(Collectors.toList());
    }
}