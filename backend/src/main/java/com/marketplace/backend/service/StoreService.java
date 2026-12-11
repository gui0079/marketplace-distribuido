package com.marketplace.backend.service;

import com.marketplace.backend.dto.StoreRequest;
import com.marketplace.backend.dto.StoreResponse;
import com.marketplace.backend.entity.Store;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.StoreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreService {

    private final StoreRepository storeRepository;

    public StoreService(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Transactional(readOnly = true)
    public StoreResponse getMyStore(Long userId) {
        Store store = storeRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Loja não encontrada para este vendedor.", HttpStatus.NOT_FOUND));
        return StoreResponse.from(store);
    }

    @Transactional
    public StoreResponse updateMyStore(Long userId, StoreRequest request) {
        Store store = storeRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Loja não encontrada para este vendedor.", HttpStatus.NOT_FOUND));

        store.setName(request.name().trim());
        store.setDescription(request.description() != null ? request.description().trim() : "");
        store = storeRepository.save(store);
        return StoreResponse.from(store);
    }

    @Transactional(readOnly = true)
    public StoreResponse getPublicStore(Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new BusinessException("Loja não encontrada.", HttpStatus.NOT_FOUND));
        return StoreResponse.from(store);
    }
}
