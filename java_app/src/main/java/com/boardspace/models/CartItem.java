
package com.boardspace.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

public final class CartItem {

    private final int gameId;

    private final String title;

    private final BigDecimal unitPrice;

    private final int availableStock;

    private int quantity;


    public CartItem(
            SellableProduct game,
            int quantity
    ) {

        Objects.requireNonNull(game);

        this.gameId = game.id();

        this.title = game.title();

        this.unitPrice = game.price();

        this.availableStock = game.stock();

        setQuantity(quantity);
    }


    public int getGameId() {
        return gameId;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Количество должно быть больше нуля."
            );
        }

        if (quantity > availableStock) {

            throw new IllegalArgumentException(
                    "Недостаточно товара на складе. "
                    + "Доступно: " + availableStock
            );
        }

        this.quantity = quantity;
    }

    public void increaseQuantity(int amount) {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Количество должно быть больше нуля."
            );
        }

        setQuantity(
                Math.addExact(quantity, amount)
        );
    }

    public BigDecimal getSubtotal() {

        return unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        ).setScale(2, RoundingMode.HALF_UP);
    }

    public Map<String, Object> toRequestData() {

        return Map.of(
                "game_id", gameId,
                "quantity", quantity,
                "unit_price", unitPrice
        );
    }

    @Override
    public String toString() {

        return title + " × " + quantity;
    }
}
