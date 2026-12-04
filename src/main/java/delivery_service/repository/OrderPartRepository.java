package delivery_service.repository;

import delivery_service.entity.OrderPart;
import delivery_service.enums.ITEM_TYPE;
import delivery_service.enums.ORDER_STATUS;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderPartRepository extends JpaRepository<OrderPart, Long> {
    List<OrderPart> findByStatusAndType(ORDER_STATUS orderStatus, ITEM_TYPE type);
}
