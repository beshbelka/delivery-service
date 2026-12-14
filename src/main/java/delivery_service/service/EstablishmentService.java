package delivery_service.service;

import delivery_service.entity.Establishment;
import delivery_service.exception.EstablishmentIdIsIncorrectException;
import delivery_service.repository.EstablishmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EstablishmentService {

    private final EstablishmentRepository establishmentRepository;

    public Establishment findById(Long id) {
        return establishmentRepository.findById(id).orElseThrow(EstablishmentIdIsIncorrectException::new);
    }
}
