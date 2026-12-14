package delivery_service.repository;

import delivery_service.entity.BaseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BaseItemRepository<T extends BaseItem> extends JpaRepository<T, Long> {

    Optional<T> findBySku(String sku);

    default String generateSku(String prefix, String seqName) {
        return String.format("%s-%06d", prefix, getNextSeqValue(seqName));
    }

    @Query(value = "SELECT nextval(:seqName)", nativeQuery = true)
    Long getNextSeqValue(@Param("seqName") String seqName);

}
