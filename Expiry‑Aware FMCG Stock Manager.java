import java.util.*;

class ProductBatch {
    String name;
    int quantity;
    LocalDate expiryDate;

    ProductBatch(String name, int quantity, LocalDate expiryDate) {
        this.name = name;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    @Override
    public String toString() {
        return name + " | Qty: " + quantity + " | Exp: " + expiryDate;
    }
}

public class ExpiryAwareStockManager {
    PriorityQueue<ProductBatch> minHeap;
    Map<String, List<ProductBatch>> productMap;

    ExpiryAwareStockManager() {
        minHeap = new PriorityQueue<>(Comparator.comparing(b -> b.expiryDate));
        productMap = new HashMap<>();
    }

    void addProduct(String name, int qty, LocalDate expiry) {
        ProductBatch batch = new ProductBatch(name, qty, expiry);
        minHeap.offer(batch);
        productMap.computeIfAbsent(name, k -> new ArrayList<>()).add(batch);
    }

    void showNextToSell() {
        if (!minHeap.isEmpty())
            System.out.println("Next to sell: " + minHeap.peek());
        else
            System.out.println("No products in stock.");
    }

    void alertExpiringSoon(int days) {
        System.out.println("Products expiring in next " + days + " days:");
        LocalDate today = LocalDate.now();
        for (ProductBatch batch : minHeap) {
            if (!batch.expiryDate.isBefore(today) &&
                batch.expiryDate.isBefore(today.plusDays(days))) {
                System.out.println(batch);
            }
        }
    }

    void removeExpired() {
        LocalDate today = LocalDate.now();
        while (!minHeap.isEmpty() && minHeap.peek().expiryDate.isBefore(today)) {
            ProductBatch expired = minHeap.poll();
            productMap.get(expired.name).remove(expired);
            System.out.println("Removed expired: " + expired);
        }
    }

    public static void main(String[] args) {
        ExpiryAwareStockManager manager = new ExpiryAwareStockManager();
        manager.addProduct("Dabur Honey", 50, LocalDate.of(2025, 8, 10));
        manager.addProduct("Dabur Juice", 30, LocalDate.of(2025, 8, 8));
        manager.addProduct("Chyawanprash", 20, LocalDate.of(2025, 12, 1));

        manager.showNextToSell();
        manager.alertExpiringSoon(5);
        manager.removeExpired();
    }
}