package delivery_service.security;

public class Path {

    public static final String[] ANONYMOUS = {
            "/auth/login",
            "/auth/register"
    };

    public static final String[] PERMIT_ALL = {
            "/services/data/**"
    };

    public static final String[] MANAGER = {
            "/api/manager/**"
    };
}