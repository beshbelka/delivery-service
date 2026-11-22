package delivery_service.DTO.response;

import delivery_service.entity.Establishment;
import delivery_service.entity.User;

public record AuthResponse(
        boolean authenticated,
        String role,
        EstablishmentDto establishment
) {
    public record EstablishmentDto(
            Long id,
            String name,
            String type
    ) {
        public static EstablishmentDto from(Establishment est) {
            if (est == null) return null;
            return new EstablishmentDto(
                    est.getId(),
                    est.getName(),
                    est.getType().name()
            );
        }
    }
    public static AuthResponse from(User user) {
        return new AuthResponse(
                user.isActive(),
                user.getFormattedRole(),
                EstablishmentDto.from(user.getEstablishment())
        );
    }
}
