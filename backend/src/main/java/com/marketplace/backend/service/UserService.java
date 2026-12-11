package com.marketplace.backend.service;

import com.marketplace.backend.dto.*;
import com.marketplace.backend.entity.Address;
import com.marketplace.backend.entity.Store;
import com.marketplace.backend.entity.User;
import com.marketplace.backend.exception.BusinessException;
import com.marketplace.backend.repository.AddressRepository;
import com.marketplace.backend.repository.StoreRepository;
import com.marketplace.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final AddressRepository addressRepository;

    public UserService(
            UserRepository userRepository,
            StoreRepository storeRepository,
            AddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado.", HttpStatus.NOT_FOUND));

        Store store = storeRepository.findByUserId(userId).orElse(null);
        Address address = addressRepository.findByUserId(userId).orElse(null);

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                StoreResponse.from(store),
                AddressRequest.toResponse(address)
        );
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(Long userId) {
        Address address = addressRepository.findByUserId(userId).orElse(null);
        return AddressRequest.toResponse(address);
    }

    @Transactional
    public AddressResponse saveOrUpdateAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado.", HttpStatus.NOT_FOUND));

        Address address = addressRepository.findByUserId(userId).orElseGet(() -> {
            Address a = new Address();
            a.setUser(user);
            return a;
        });

        address.setCep(request.cep().trim());
        address.setEstado(request.estado().trim());
        address.setCidade(request.cidade().trim());
        address.setBairro(request.bairro().trim());
        address.setRua(request.rua().trim());
        address.setNumero(request.numero().trim());
        address.setComplemento(request.complemento() != null ? request.complemento().trim() : "");

        address = addressRepository.save(address);
        return AddressRequest.toResponse(address);
    }
}
