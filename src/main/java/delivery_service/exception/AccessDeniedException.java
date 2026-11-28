package delivery_service.exception;

public class AccessDeniedException extends BaseException {
    private static final int DEFAULT_ERROR_CODE = 403;
    private static final String DEFAULT_MESSAGE = "Доступ запрещён";
    public AccessDeniedException() {
        super(DEFAULT_MESSAGE, DEFAULT_ERROR_CODE);
    }
}
