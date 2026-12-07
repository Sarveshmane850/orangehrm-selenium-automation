package com.sarveshmane.orangehrm.models;

/** Test data for a PIM employee record. */
public record Employee(String firstName, String middleName, String lastName, String employeeId) {

    /** Name as OrangeHRM shows it in the profile header: "First Last". */
    public String displayName() {
        return firstName + " " + lastName;
    }

    public Employee withEmployeeId(String newId) {
        return new Employee(firstName, middleName, lastName, newId);
    }
}
