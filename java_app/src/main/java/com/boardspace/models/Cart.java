
package com.boardspace.models;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Cart {

    private final Map<Integer, CartItem> items =
            new LinkedHashMap<>();


    public void addGame(SellableProduct game) {

        addGame(game, 1);
    }

    public void addGame(
            SellableProduct game,
            int quantity
    ) {

        Objects.requireNonNull(game);

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                    "Количество должно быть больше нуля."
            );
        }

        CartItem existingItem =
                items.get(game.id());

        if (existingItem != null) {

            int newQuantity = Math.addExact(
                    existingItem.getQuantity(),
                    quantity
            );

            CartItem updatedItem =
                    new CartItem(game, newQuantity);

            items.put(game.id(), updatedItem);

        } else {

            items.put(
                    game.id(),
                    new CartItem(game, quantity)
            );
        }
    }


    public void updateQuantity(
            int gameId,
            int quantity
    ) {

        CartItem item = requireItem(gameId);

        if (quantity == 0) {

            removeGame(gameId);

            return;
        }

        item.setQuantity(quantity);
    }

    public void increaseQuantity(int gameId) {

        requireItem(gameId)
                .increaseQuantity(1);
    }

    public void decreaseQuantity(int gameId) {

        CartItem item = requireItem(gameId);

        updateQuantity(
                gameId,
                item.getQuantity() - 1
        );
    }

    public void removeGame(int gameId) {

        items.remove(gameId);
    }

    public void clear() {

        items.clear();
    }

    public boolean isEmpty() {

        return items.isEmpty();
    }

    public boolean containsGame(int gameId) {

        return items.containsKey(gameId);
    }

    public CartItem getItem(int gameId) {

        return items.get(gameId);
    }

    public List<CartItem> getItems() {

        return List.copyOf(items.values());
    }

    public int getItemsCount() {

        return items.size();
    }

    public int getTotalQuantity() {

        return items.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getTotalAmount() {

        return items.values()
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                )
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public List<Map<String, Object>>
            toRequestItems() {

        return items.values()
                .stream()
                .map(CartItem::toRequestData)
                .toList();
    }

    private CartItem requireItem(int gameId) {

        CartItem item = items.get(gameId);

        if (item == null) {

            throw new IllegalArgumentException(
                    "Товар не найден в корзине."
            );
        }

        return item;
    }
}
