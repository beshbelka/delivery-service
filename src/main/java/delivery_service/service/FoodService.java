package delivery_service.service;

import delivery_service.DTO.request.CreateItemRequest;
import delivery_service.DTO.request.EditItemRequest;
import delivery_service.entity.Establishment;
import delivery_service.entity.Food;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.exception.ItemNotFoundException;
import delivery_service.exception.NoItemsException;
import delivery_service.repository.BaseItemRepository;
import delivery_service.repository.FoodRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public BaseItemRepository<Food> getRepository() {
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
    @Transactional
    public void edit(EditItemRequest request, Long establishmentId) {
        Food food = foodRepository.findBySku(request.sku()).orElseThrow(ItemNotFoundException::new);
        food = editBase(food, request, establishmentId);
        if (request.vegetarian() != null) food.setVegetarian(request.vegetarian());
        if (request.calories() != null) food.setCalories(request.calories());
        if (request.weight() != null) food.setWeight(request.weight());
        foodRepository.save(food);
    }

    @Override
    @Transactional
    public void create(@Valid CreateItemRequest request, Establishment establishment) {
        Food food = new Food();
        accessControlService.check(food.getEstablishment().getId(), establishment.getId());
        createBase(request, food, establishment);
        food.setVegetarian(request.vegetarian());
        food.setCalories(request.calories());
        food.setWeight(request.weight());
        foodRepository.save(food);
    }

    @Override
    public void check(Long itemEstId, Long estId) {
        accessControlService.check(itemEstId, estId);
    }
}
