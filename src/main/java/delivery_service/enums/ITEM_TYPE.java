package delivery_service.enums;

import delivery_service.exception.IllegalSkuTypeException;

public enum ITEM_TYPE {
    FOOD,
    FLOWER,
    PRODUCT,
    MEDICINE,
    FREIGHT,
    PACKAGE;

    public static ITEM_TYPE getType(String type) {
        if (type == null) {
            throw new IllegalSkuTypeException();
        }
        return ITEM_TYPE.valueOf(type.trim().toUpperCase());
    }
}
