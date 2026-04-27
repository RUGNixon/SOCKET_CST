package com.ur.socketcst.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DepartmentCatalog {
    private static final Map<Integer, String> DEPARTMENT_NAMES = new LinkedHashMap<>();

    static {
        DEPARTMENT_NAMES.put(1, "Network Engineering");
        DEPARTMENT_NAMES.put(2, "Information Systems");
        DEPARTMENT_NAMES.put(3, "Computer Science");
        DEPARTMENT_NAMES.put(4, "Software Engineering");
    }

    private DepartmentCatalog() {
    }

    public static List<Integer> departmentNumbers() {
        return List.copyOf(DEPARTMENT_NAMES.keySet());
    }

    public static String departmentName(int departmentNumber) {
        return DEPARTMENT_NAMES.getOrDefault(departmentNumber, "Unknown Department");
    }

    public static String departmentLabel(int departmentNumber) {
        if (DEPARTMENT_NAMES.containsKey(departmentNumber)) {
            return "Dept " + departmentNumber + " - " + departmentName(departmentNumber);
        }
        return "Dept " + departmentNumber;
    }
}
