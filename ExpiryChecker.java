package GroceryManagement;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpiryChecker {

    public List<Item> getExpiringSoonItems(List<Item> items, int days) {
        List<Item> expiringSoon = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(days);

        for (Item item : items) {
            if (!item.getExpiryDate().isBefore(today) && !item.getExpiryDate().isAfter(limit)) {
                expiringSoon.add(item);
            }
        }
        return expiringSoon;
    }
}