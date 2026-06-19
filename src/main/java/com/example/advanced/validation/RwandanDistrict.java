package com.example.advanced.validation;

public enum RwandanDistrict {
    BURERA,
    GAKENKE,
    GICUMBI,
    MUSANZE,
    RULINDO,
    GISAGARA,
    HUYE,
    KAMONYI,
    MUHANGA,
    NYAMAGABE,
    NYANZA,
    NYARUGURU,
    RUHANGO,
    BUGESERA,
    GASABO,
    KICUKIRO,
    NYARUGENGE,
    KARONGI,
    NGORORERO,
    NYABIHU,
    RUBAVU,
    RUTSIRO,
    KAYONZA,
    KIREHE,
    NGOMA,
    NYAGATARE,
    RWAMAGANA,
    GATSIBO,
    NYAMASHEKE,
    RUSIZI;

    public static boolean isValid(String district) {
        if (district == null || district.isBlank()) {
            return false;
        }
        try {
            valueOf(district.trim().toUpperCase().replace(' ', '_'));
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public static String normalize(String district) {
        return valueOf(district.trim().toUpperCase().replace(' ', '_')).name();
    }
}
