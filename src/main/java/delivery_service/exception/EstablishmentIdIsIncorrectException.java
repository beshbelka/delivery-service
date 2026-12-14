package delivery_service.exception;

public class EstablishmentIdIsIncorrectException extends BaseException {
    private static final int DEFAULT_ERROR_CODE = 400;
    private static final String DEFAULT_MESSAGE = "Заведение не указано или указано с ошибкой";

    public EstablishmentIdIsIncorrectException() {
        super(DEFAULT_MESSAGE, DEFAULT_ERROR_CODE);
    }
}
