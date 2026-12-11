package com.marketplace.backend.service;

import com.marketplace.backend.dto.CheckoutResponse;
import com.marketplace.backend.dto.OrderResponse;
import com.marketplace.backend.entity.*;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CheckoutService {

    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CheckoutRepository checkoutRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    public CheckoutService(
            CartItemRepository cartItemRepository,
            AddressRepository addressRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CheckoutRepository checkoutRepository,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            NotificationService notificationService) {
        this.cartItemRepository = cartItemRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.checkoutRepository = checkoutRepository;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public CheckoutResponse createCheckout(Long buyerId) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado.", HttpStatus.NOT_FOUND));

        Address address = addressRepository.findByUserId(buyerId)
                .orElseThrow(() -> new BusinessException(
                        "Cadastre seu endereço no perfil antes de finalizar a compra.", HttpStatus.BAD_REQUEST));

        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByIdAsc(buyerId);
        if (cartItems.isEmpty()) {
            throw new BusinessException("Seu carrinho está vazio.");
        }

        // Bloqueia produtos em ordem crescente de ID para evitar deadlocks em compras concorrentes
        List<Long> sortedProductIds = cartItems.stream()
                .map(ci -> ci.getProduct().getId())
                .distinct()
                .sorted()
                .toList();

        Map<Long, Product> lockedProducts = new HashMap<>();
        for (Long productId : sortedProductIds) {
            Product locked = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new BusinessException("Um dos produtos do carrinho não existe mais.", HttpStatus.NOT_FOUND));
            lockedProducts.put(productId, locked);
        }

        // Valida disponibilidade e estoque de todos os itens usando preço atual do anúncio
        Map<Long, List<CartItem>> itemsBySeller = new LinkedHashMap<>();
        BigDecimal checkoutTotal = BigDecimal.ZERO;

        for (CartItem ci : cartItems) {
            Product product = lockedProducts.get(ci.getProduct().getId());
            if (product.getStatus() != ProductStatus.ATIVO) {
                throw new BusinessException("O produto \"" + product.getName() + "\" está inativo e impede o checkout.");
            }
            if (product.getStockQuantity() <= 0) {
                throw new BusinessException("O produto \"" + product.getName() + "\" está sem estoque.");
            }
            if (ci.getQuantity() > product.getStockQuantity()) {
                throw new BusinessException(
                        "Estoque insuficiente para \"" + product.getName() + "\". Disponível: " + product.getStockQuantity() + "."
                );
            }

            BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            checkoutTotal = checkoutTotal.add(itemSubtotal);
            itemsBySeller.computeIfAbsent(product.getSeller().getId(), k -> new ArrayList<>()).add(ci);
        }

        // Desconta estoque de forma segura e notifica vendedor se estoque zerar
        for (CartItem ci : cartItems) {
            Product product = lockedProducts.get(ci.getProduct().getId());
            int newStock = product.getStockQuantity() - ci.getQuantity();
            if (newStock < 0) {
                throw new BusinessException("Estoque insuficiente para \"" + product.getName() + "\".");
            }
            product.setStockQuantity(newStock);
            productRepository.save(product);

            if (newStock == 0) {
                notificationService.notify(
                        product.getSeller(),
                        NotificationType.ESTOQUE_ZERADO,
                        "Produto sem estoque",
                        "O estoque do anúncio \"" + product.getName() + "\" chegou a zero. Reabasteça ou desative o produto.",
                        null,
                        product.getId()
                );
            }
        }

        // Cria o Checkout com snapshot do endereço
        Checkout checkout = new Checkout();
        checkout.setBuyer(buyer);
        checkout.setTotalAmount(checkoutTotal);
        checkout.setShippingCep(address.getCep());
        checkout.setShippingEstado(address.getEstado());
        checkout.setShippingCidade(address.getCidade());
        checkout.setShippingBairro(address.getBairro());
        checkout.setShippingRua(address.getRua());
        checkout.setShippingNumero(address.getNumero());
        checkout.setShippingComplemento(address.getComplemento());
        checkout = checkoutRepository.save(checkout);

        // Cria o Pagamento único vinculado ao Checkout
        Payment payment = new Payment();
        payment.setCheckout(checkout);
        payment.setStatus(PaymentStatus.PENDENTE);
        payment.setOriginalAmount(checkoutTotal);
        payment.setRefundedAmount(BigDecimal.ZERO);
        payment.setNetAmount(checkoutTotal);
        payment = paymentRepository.save(payment);

        // Cria 1 pedido independente por vendedor
        List<Order> createdOrders = new ArrayList<>();
        for (Map.Entry<Long, List<CartItem>> entry : itemsBySeller.entrySet()) {
            List<CartItem> sellerItems = entry.getValue();
            Product firstProduct = lockedProducts.get(sellerItems.get(0).getProduct().getId());

            Order order = new Order();
            order.setCheckout(checkout);
            order.setBuyer(buyer);
            order.setSeller(firstProduct.getSeller());
            order.setStore(firstProduct.getStore());
            order.setStatus(OrderStatus.AGUARDANDO_PAGAMENTO);
            order.setStockDeducted(true);
            order.setStockRestored(false);

            BigDecimal orderTotal = BigDecimal.ZERO;
            for (CartItem ci : sellerItems) {
                Product product = lockedProducts.get(ci.getProduct().getId());
                BigDecimal unitPrice = product.getPrice();
                BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));
                orderTotal = orderTotal.add(subtotal);

                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProduct(product);
                orderItem.setProductName(product.getName());
                orderItem.setUnitPrice(unitPrice);
                orderItem.setQuantity(ci.getQuantity());
                orderItem.setSubtotal(subtotal);
                order.getItems().add(orderItem);
            }

            order.setTotalAmount(orderTotal);
            Order savedOrder = orderRepository.save(order);
            createdOrders.add(savedOrder);

            notificationService.notify(
                    savedOrder.getSeller(),
                    NotificationType.NOVO_PEDIDO,
                    "Novo pedido recebido",
                    String.format("Você recebeu o pedido #%d no valor de R$ %.2f (comprador: %s).",
                            savedOrder.getId(), savedOrder.getTotalAmount(), buyer.getName()),
                    savedOrder.getId(),
                    null
            );
        }

        // Limpa o carrinho após gerar os pedidos
        cartItemRepository.deleteByUserId(buyerId);

        return buildCheckoutResponse(checkout, payment, createdOrders);
    }

    @Transactional(readOnly = true)
    public CheckoutResponse getCheckout(Long buyerId, Long checkoutId) {
        Checkout checkout = checkoutRepository.findById(checkoutId)
                .orElseThrow(() -> new BusinessException("Checkout não encontrado.", HttpStatus.NOT_FOUND));

        if (!checkout.getBuyer().getId().equals(buyerId)) {
            throw new BusinessException("Você não tem acesso a este checkout.", HttpStatus.FORBIDDEN);
        }

        Payment payment = paymentRepository.findByCheckoutId(checkoutId)
                .orElseThrow(() -> new BusinessException("Pagamento não encontrado.", HttpStatus.NOT_FOUND));
        List<Order> orders = orderRepository.findByCheckoutIdOrderByIdAsc(checkoutId);
        return buildCheckoutResponse(checkout, payment, orders);
    }

    private CheckoutResponse buildCheckoutResponse(Checkout checkout, Payment payment, List<Order> orders) {
        OrderResponse.ShippingAddressSnapshot addr = new OrderResponse.ShippingAddressSnapshot(
                checkout.getShippingCep(),
                checkout.getShippingEstado(),
                checkout.getShippingCidade(),
                checkout.getShippingBairro(),
                checkout.getShippingRua(),
                checkout.getShippingNumero(),
                checkout.getShippingComplemento()
        );

        List<OrderResponse> orderResponses = orders.stream()
                .map(o -> OrderResponse.from(o, payment))
                .toList();

        return new CheckoutResponse(
                checkout.getId(),
                checkout.getTotalAmount(),
                OrderResponse.PaymentSummary.from(payment),
                addr,
                orderResponses,
                checkout.getCreatedAt()
        );
    }
}
