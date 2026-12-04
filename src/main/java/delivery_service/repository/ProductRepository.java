package delivery_service.repository;

import delivery_service.entity.BaseItem;
import delivery_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBysku(String sku);

    List<Product> findByActiveTrue();
}
