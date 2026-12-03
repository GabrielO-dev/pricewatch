package pl.pricewatch.store;


import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import pl.pricewatch.store.dto.CreateStoreRequest;
import pl.pricewatch.store.dto.StoreResponse;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;

    public StoreService(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Transactional
    public StoreResponse create(CreateStoreRequest request) {
        if (storeRepository.existsByNameIgnoreCase(request.name())) {
            throw new StoreAlreadyExistsException(request.name());
        }

        Store store = storeRepository.save( new Store(request.name(), request.baseUrl()));
        return StoreResponse.from(store);
    }

    public List<StoreResponse> findAll() {
        return storeRepository.findAll().stream()
                .map(StoreResponse::from)
                .toList();
    }

    public StoreResponse findById(Long id) {
        return storeRepository.findById(id)
                .map(StoreResponse::from)
                .orElseThrow(() -> new StoreNotFoundException(id));
    }
}