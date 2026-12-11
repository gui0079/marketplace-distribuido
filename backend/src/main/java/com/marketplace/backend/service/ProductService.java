package com.marketplace.backend.service;

import com.marketplace.backend.dto.*;
import com.marketplace.backend.entity.*;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ProductService {

    private static final int MAX_IMAGES = 4;

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final FileStorageService fileStorageService;

    public ProductService(
            ProductRepository productRepository,
            ProductImageRepository productImageRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            StoreRepository storeRepository,
            FileStorageService fileStorageService) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> searchCatalog(
            String search,
            Long categoryId,
            String sortParam,
            int page,
            int size) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);

        Sort sort = switch (sortParam == null ? "recent" : sortParam) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };

        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<ProductResponse> result = productRepository
                .searchPublicCatalog(normalizedSearch, categoryId, pageable)
                .map(ProductResponse::from);

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ProductResponse getPublicProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Produto não encontrado.", HttpStatus.NOT_FOUND));

        if (product.getStatus() != ProductStatus.ATIVO) {
            throw new BusinessException("Este anúncio não está disponível.", HttpStatus.NOT_FOUND);
        }

        return ProductResponse.from(product);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getStorePublicProducts(Long storeId, int page, int size) {
        if (!storeRepository.existsById(storeId)) {
            throw new BusinessException("Loja não encontrada.", HttpStatus.NOT_FOUND);
        }
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 50),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<ProductResponse> result = productRepository
                .findByStoreIdAndStatus(storeId, ProductStatus.ATIVO, pageable)
                .map(ProductResponse::from);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listSellerProducts(Long sellerId) {
        return productRepository.findBySellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getSellerProduct(Long sellerId, Long productId) {
        Product product = findOwnedProduct(sellerId, productId);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse createProduct(Long sellerId, ProductRequest request) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new BusinessException("Vendedor não encontrado.", HttpStatus.NOT_FOUND));
        Store store = storeRepository.findByUserId(sellerId)
                .orElseThrow(() -> new BusinessException("Loja do vendedor não encontrada.", HttpStatus.NOT_FOUND));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException("Categoria inválida.", HttpStatus.BAD_REQUEST));

        Product product = new Product();
        product.setSeller(seller);
        product.setStore(store);
        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setConditionType(request.conditionType());
        product.setStatus(ProductStatus.ATIVO);

        product = productRepository.save(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long sellerId, Long productId, ProductRequest request) {
        Product product = findOwnedProduct(sellerId, productId);
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BusinessException("Categoria inválida.", HttpStatus.BAD_REQUEST));

        product.setCategory(category);
        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setConditionType(request.conditionType());

        product = productRepository.save(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateStatus(Long sellerId, Long productId, ProductStatus status) {
        Product product = findOwnedProduct(sellerId, productId);
        product.setStatus(status);
        product = productRepository.save(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateStock(Long sellerId, Long productId, Integer stockQuantity) {
        if (stockQuantity == null || stockQuantity < 0) {
            throw new BusinessException("Estoque não pode ser negativo.");
        }
        Product product = findOwnedProduct(sellerId, productId);
        product.setStockQuantity(stockQuantity);
        product = productRepository.save(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse uploadImages(Long sellerId, Long productId, List<MultipartFile> files) {
        Product product = findOwnedProduct(sellerId, productId);

        if (files == null || files.isEmpty()) {
            throw new BusinessException("Selecione pelo menos uma imagem para enviar.");
        }

        int currentCount = product.getImages().size();
        if (currentCount + files.size() > MAX_IMAGES) {
            throw new BusinessException("Cada anúncio pode ter no máximo " + MAX_IMAGES + " imagens.");
        }

        int nextOrder = currentCount + 1;
        for (MultipartFile file : files) {
            String storedPath = fileStorageService.storeImage(file);
            ProductImage image = new ProductImage();
            image.setProduct(product);
            image.setFilePath(storedPath);
            image.setDisplayOrder(nextOrder++);
            product.getImages().add(image);
        }

        product = productRepository.save(product);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse deleteImage(Long sellerId, Long productId, Long imageId) {
        Product product = findOwnedProduct(sellerId, productId);

        ProductImage target = product.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Imagem não encontrada neste anúncio.", HttpStatus.NOT_FOUND));

        String filePath = target.getFilePath();
        product.getImages().remove(target);

        int order = 1;
        for (ProductImage img : product.getImages()) {
            img.setDisplayOrder(order++);
        }

        product = productRepository.saveAndFlush(product);
        if (productImageRepository.countByFilePath(filePath) == 0) {
            fileStorageService.deleteImage(filePath);
        }
        return ProductResponse.from(product);
    }

    private Product findOwnedProduct(Long sellerId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Produto não encontrado.", HttpStatus.NOT_FOUND));

        if (!product.getSeller().getId().equals(sellerId)) {
            throw new BusinessException("Você não tem permissão para alterar anúncios de outro vendedor.", HttpStatus.FORBIDDEN);
        }
        return product;
    }
}
