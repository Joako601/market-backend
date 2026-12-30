package mx.edu.tecdesotware.Market_Backend.domain;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class PurchaseItem {

    private int productId;
    @Positive
    private int quantity;
    @PositiveOrZero
    private double total;
    private boolean active;

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
