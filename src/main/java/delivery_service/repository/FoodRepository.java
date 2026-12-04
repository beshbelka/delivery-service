package delivery_service.repository;

import delivery_service.entity.Food;
import delivery_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {
    Optional<Food> findBySku(String sku);

    List<Food> findByActiveTrue();
}
