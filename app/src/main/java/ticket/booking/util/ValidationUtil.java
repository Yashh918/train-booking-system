package ticket.booking.util;

public class ValidationUtil {
    public static String validateNotBlank(String value, String fieldName){
        if(value == null || value.trim().isEmpty()){
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
        return value.trim();
    }

    public static <T> T validateNotNull(T value, String fieldName) {
        if(value == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        return value;
    }
}
