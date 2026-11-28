package delivery_service.service;

import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Food;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.FoodRepository;
import delivery_service.repository.ServicesInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FoodServices implements ServicesInterface {

    private final FoodRepository foodRepository;

    @Override
    public List<Food> getAll() {
        List<Food> foods = foodRepository.findAll();
        if (foods.isEmpty()) {
            throw new NoItemsException();
        }
        return foods;
    }

    @Override
    public String getType() {
        return "food";
    }

    @Override
    public Optional<Food> findBySku(String sku) {
        return foodRepository.findBySku(sku);
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Food food = foodRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        food = editBase(food, request, establishmentId);
        if (request.vegetarian() != null) food.setVegetarian(request.vegetarian());
        if (request.calories() != null) food.setCalories(request.calories());
        if (request.weight() != null) food.setWeight(request.weight());
        foodRepository.save(food);
    }
}
