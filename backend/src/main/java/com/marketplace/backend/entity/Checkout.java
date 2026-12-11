package com.marketplace.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "checkouts")
public class Checkout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "shipping_cep", nullable = false, length = 15)
    private String shippingCep;

    @Column(name = "shipping_estado", nullable = false, length = 50)
    private String shippingEstado;

    @Column(name = "shipping_cidade", nullable = false, length = 100)
    private String shippingCidade;

    @Column(name = "shipping_bairro", nullable = false, length = 100)
    private String shippingBairro;

    @Column(name = "shipping_rua", nullable = false, length = 150)
    private String shippingRua;

    @Column(name = "shipping_numero", nullable = false, length = 30)
    private String shippingNumero;

    @Column(name = "shipping_complemento", length = 120)
    private String shippingComplemento;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getShippingCep() {
        return shippingCep;
    }

    public void setShippingCep(String shippingCep) {
        this.shippingCep = shippingCep;
    }

    public String getShippingEstado() {
        return shippingEstado;
    }

    public void setShippingEstado(String shippingEstado) {
        this.shippingEstado = shippingEstado;
    }

    public String getShippingCidade() {
        return shippingCidade;
    }

    public void setShippingCidade(String shippingCidade) {
        this.shippingCidade = shippingCidade;
    }

    public String getShippingBairro() {
        return shippingBairro;
    }

    public void setShippingBairro(String shippingBairro) {
        this.shippingBairro = shippingBairro;
    }

    public String getShippingRua() {
        return shippingRua;
    }

    public void setShippingRua(String shippingRua) {
        this.shippingRua = shippingRua;
    }

    public String getShippingNumero() {
        return shippingNumero;
    }

    public void setShippingNumero(String shippingNumero) {
        this.shippingNumero = shippingNumero;
    }

    public String getShippingComplemento() {
        return shippingComplemento;
    }

    public void setShippingComplemento(String shippingComplemento) {
        this.shippingComplemento = shippingComplemento;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
