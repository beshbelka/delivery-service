package delivery_service.service;

import delivery_service.DTO.request.DeleteItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Food;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.FoodRepository;
import delivery_service.repository.ServicesInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FoodService implements ServicesInterface<Food> {

    private final FoodRepository foodRepository;
    private final AccessControlService accessControlService;

    @Override
    public JpaRepository<Food, Long> getRepository() {
        return foodRepository;
    }

    @Override
    public List<Food> getAll() {
        List<Food> foods = foodRepository.findAll();
        if (foods.isEmpty()) {
            throw new NoItemsException();
        }
        return foods;
    }

    @Override
    public ITEM_TYPE getType() {
        return ITEM_TYPE.FOOD;
    }

    @Override
    public Optional<Food> findBySku(String sku) {
        return foodRepository.findBySku(sku);
    }

    @Override
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Food food = foodRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        accessControlService.check(food.getEstablishment().getId(), establishmentId);
        food = editBase(food, request, establishmentId);
        if (request.vegetarian() != null) food.setVegetarian(request.vegetarian());
        if (request.calories() != null) food.setCalories(request.calories());
        if (request.weight() != null) food.setWeight(request.weight());
        foodRepository.save(food);
    }
}
