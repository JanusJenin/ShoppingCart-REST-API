package com.example.shoppingcart;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ShoppingCartController {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final Map<Long, Integer> cart = new LinkedHashMap<>();
    private long nextProductId = 1;

    public record ProductRequest(@NotBlank String name, @NotNull @Positive BigDecimal price) {}
    public record CartRequest(@NotNull Long productId, @Min(1) int quantity) {}
    public record CartResponse(List<CartItem> items, BigDecimal grandTotal) {}
    public record CheckoutResponse(String message, List<CartItem> purchasedItems, BigDecimal totalAmount) {}

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody ProductRequest request) {
        Product product = new Product(nextProductId++, request.name(), request.price());
        products.put(product.id(), product);
        return product;
    }

    @GetMapping("/products")
    public Collection<Product> getProducts() {
        return products.values();
    }

    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        if (!products.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        Product product = new Product(id, request.name(), request.price());
        products.put(id, product);
        return product;
    }

    @PostMapping("/cart/items")
    public CartItem addToCart(@Valid @RequestBody CartRequest request) {
        Product product = getProductOrThrow(request.productId());
        cart.merge(product.id(), request.quantity(), Integer::sum);
        return toCartItem(product, cart.get(product.id()));
    }

    @GetMapping("/cart")
    public CartResponse viewCart() {
        List<CartItem> items = getCartItems();
        return new CartResponse(items, calculateTotal(items));
    }

    @PutMapping("/cart/items/{productId}")
    public CartItem updateCartQuantity(@PathVariable Long productId, @Valid @RequestBody QuantityRequest request) {
        Product product = getProductOrThrow(productId);
        if (!cart.containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product is not in cart");
        }
        cart.put(productId, request.quantity());
        return toCartItem(product, request.quantity());
    }

    public record QuantityRequest(@Min(1) int quantity) {}

    @DeleteMapping("/cart/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromCart(@PathVariable Long productId) {
        if (cart.remove(productId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product is not in cart");
        }
    }

    @PostMapping("/cart/checkout")
    public CheckoutResponse checkout() {
        List<CartItem> items = getCartItems();
        if (items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }
        BigDecimal total = calculateTotal(items);
        cart.clear();
        return new CheckoutResponse("Checkout successful", items, total);
    }

    private Product getProductOrThrow(Long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        return product;
    }

    private CartItem toCartItem(Product product, int quantity) {
        return new CartItem(product.id(), product.name(), product.price(), quantity,
                product.price().multiply(BigDecimal.valueOf(quantity)));
    }

    private List<CartItem> getCartItems() {
        List<CartItem> items = new ArrayList<>();
        cart.forEach((id, quantity) -> items.add(toCartItem(getProductOrThrow(id), quantity)));
        return items;
    }

    private BigDecimal calculateTotal(List<CartItem> items) {
        return items.stream().map(CartItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}