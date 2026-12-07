package com.sarveshmane.orangehrm.utils;

import com.sarveshmane.orangehrm.models.Employee;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Generates unique data so tests never collide with each other on the shared demo site. */
public final class RandomData {

    private static final List<String> FIRST_NAMES = List.of("Aarav", "Ishita", "Rohan", "Meera", "Kabir", "Ananya", "Vihaan", "Diya");
    private static final List<String> LAST_NAMES = List.of("Kulkarni", "Deshpande", "Patil", "Joshi", "Iyer", "Shah", "Rao", "Menon");

    private RandomData() {
    }

    /** OrangeHRM employee IDs allow up to 10 characters; this returns 9 digits. */
    public static String employeeId() {
        String millis = String.valueOf(System.currentTimeMillis());
        return millis.substring(millis.length() - 7) + ThreadLocalRandom.current().nextInt(10, 100);
    }

    public static String username() {
        return "qa_user_" + System.nanoTime();
    }

    public static Employee employee() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String first = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
        String last = LAST_NAMES.get(random.nextInt(LAST_NAMES.size())) + random.nextInt(100, 999);
        return new Employee(first, "QA", last, employeeId());
    }
}
