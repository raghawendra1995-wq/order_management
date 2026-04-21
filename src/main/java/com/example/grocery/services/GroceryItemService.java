package com.example.grocery.services;

import com.example.grocery.entities.GroceryItem;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repositories.GroceryItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;

    public GroceryItemService(GroceryItemRepository groceryItemRepository) {
        this.groceryItemRepository = groceryItemRepository;
    }

    @Transactional(readOnly = true)
    public List<GroceryItem> findAll() {
        return groceryItemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public GroceryItem findById(Long id) {
        return groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grocery item not found with id: " + id));
    }

    @Transactional
    public GroceryItem create(GroceryItem item) {
        item.setId(null);
        return groceryItemRepository.save(item);
    }

    @Transactional
    public GroceryItem update(Long id, GroceryItem details) {
        GroceryItem existing = findById(id);
        existing.setName(details.getName());
        existing.setCategory(details.getCategory());
        existing.setPrice(details.getPrice());
        existing.setQuantity(details.getQuantity());
        return groceryItemRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!groceryItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Grocery item not found with id: " + id);
        }
        groceryItemRepository.deleteById(id);
    }
}
