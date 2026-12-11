package com.marketplace.backend.service;

import com.marketplace.backend.dto.CartResponse;
import com.marketplace.backend.entity.CartItem;
import com.marketplace.backend.entity.Product;
import com.marketplace.backend.entity.ProductStatus;
import com.marketplace.backend.entity.User;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.CartItemRepository;
import com.marketplace.backend.repository.ProductRepository;
import com.marketplace.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByIdAsc(userId);
        return buildCartResponse(items);
    }

    @Transactional
    public CartResponse addItem(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado.", HttpStatus.NOT_FOUND));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Produto não encontrado.", HttpStatus.NOT_FOUND));

        if (product.getStatus() != ProductStatus.ATIVO) {
            throw new BusinessException("Este produto está inativo e não pode ser adicionado ao carrinho.");
        }
        if (product.getStockQuantity() <= 0) {
            throw new BusinessException("Este produto está sem estoque no momento.");
        }

        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId)
                .orElseGet(() -> {
                    CartItem item = new CartItem();
                    item.setUser(user);
                    item.setProduct(product);
                    item.setQuantity(0);
                    return item;
                });

        int newQty = cartItem.getQuantity() + quantity;
        if (newQty > product.getStockQuantity()) {
            throw new BusinessException(
                    "Quantidade solicitada (" + newQty + ") excede o estoque disponível (" + product.getStockQuantity() + ")."
            );
        }

        cartItem.setQuantity(newQty);
        cartItemRepository.save(cartItem);
        return getCart(userId);
    }

    @Transactional
    public CartResponse updateItem(Long userId, Long itemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException("Item do carrinho não encontrado.", HttpStatus.NOT_FOUND));

        if (!cartItem.getUser().getId().equals(userId)) {
            throw new BusinessException("Você não tem permissão para alterar este item.", HttpStatus.FORBIDDEN);
        }

        Product product = cartItem.getProduct();
        if (product.getStatus() != ProductStatus.ATIVO) {
            throw new BusinessException("Este produto está inativo. Remova-o do carrinho.");
        }
        if (quantity > product.getStockQuantity()) {
            throw new BusinessException(
                    "Estoque insuficiente para \"" + product.getName() + "\". Disponível: " + product.getStockQuantity() + "."
            );
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        return getCart(userId);
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        CartItem cartItem = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException("Item do carrinho não encontrado.", HttpStatus.NOT_FOUND));

        if (!cartItem.getUser().getId().equals(userId)) {
            throw new BusinessException("Você não tem permissão para remover este item.", HttpStatus.FORBIDDEN);
        }

        cartItemRepository.delete(cartItem);
        return getCart(userId);
    }

    private CartResponse buildCartResponse(List<CartItem> cartItems) {
        Map<Long, List<CartItem>> grouped = new LinkedHashMap<>();
        for (CartItem item : cartItems) {
            Long sellerId = item.getProduct().getSeller().getId();
            grouped.computeIfAbsent(sellerId, k -> new ArrayList<>()).add(item);
        }

        List<CartResponse.SellerGroup> sellerGroups = new ArrayList<>();
        List<String> issues = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalItems = 0;

        for (Map.Entry<Long, List<CartItem>> entry : grouped.entrySet()) {
            List<CartItem> groupItems = entry.getValue();
            Product firstProd = groupItems.get(0).getProduct();
            Long sellerId = firstProd.getSeller().getId();
            Long storeId = firstProd.getStore().getId();
            String storeName = firstProd.getStore().getName();

            BigDecimal groupSubtotal = BigDecimal.ZERO;
            List<CartResponse.Item> itemDtos = new ArrayList<>();

            for (CartItem ci : groupItems) {
                Product p = ci.getProduct();
                BigDecimal unitPrice = p.getPrice();
                BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));
                groupSubtotal = groupSubtotal.add(subtotal);
                grandTotal = grandTotal.add(subtotal);
                totalItems += ci.getQuantity();

                String issue = null;
                if (p.getStatus() != ProductStatus.ATIVO) {
                    issue = "Produto inativo no momento.";
                } else if (p.getStockQuantity() <= 0) {
                    issue = "Produto sem estoque.";
                } else if (ci.getQuantity() > p.getStockQuantity()) {
                    issue = "Estoque insuficiente (disponível: " + p.getStockQuantity() + ").";
                }

                if (issue != null) {
                    issues.add(p.getName() + ": " + issue);
                }

                String imagePath = p.getImages().isEmpty() ? null : p.getImages().get(0).getFilePath();
                itemDtos.add(new CartResponse.Item(
                        ci.getId(),
                        p.getId(),
                        p.getName(),
                        imagePath,
                        unitPrice,
                        ci.getQuantity(),
                        subtotal,
                        p.getStockQuantity(),
                        issue == null,
                        issue
                ));
            }

            sellerGroups.add(new CartResponse.SellerGroup(
                    sellerId,
                    storeId,
                    storeName,
                    groupSubtotal,
                    itemDtos
            ));
        }

        boolean canCheckout = !cartItems.isEmpty() && issues.isEmpty();
        return new CartResponse(sellerGroups, grandTotal, totalItems, canCheckout, issues);
    }
}
