package delivery_service.service;

import delivery_service.exception.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AccessControlService {

    public void check(Long estObj, Long estUsr) {
        if (estUsr != null) {
            if (!Objects.equals(estObj, estUsr)) throw new AccessDeniedException();
        }
    }
}
