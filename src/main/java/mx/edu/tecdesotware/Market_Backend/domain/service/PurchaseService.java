package mx.edu.tecdesotware.Market_Backend.domain.service;

import mx.edu.tecdesotware.Market_Backend.domain.Purchase;
import mx.edu.tecdesotware.Market_Backend.domain.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PurchaseService {

    @Autowired
    private PurchaseRepository purchaseRepository;

    public List<Purchase> getAll() {
        return purchaseRepository.getAll();
    }

    public Optional<List<Purchase>> getByClient(String clientId) {
        return purchaseRepository.getByClient(clientId);
    }

    public Purchase save(Purchase purchase) {
        // The database generates the ID. A client-supplied one would overwrite that purchase.
        purchase.setPurchaseId(0);
        return purchaseRepository.save(purchase);
    }
}