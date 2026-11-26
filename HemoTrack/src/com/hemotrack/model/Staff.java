package com.hemotrack.model;

/**
 * Represents a blood bank staff member. Inherits from Person.
 */
public class Staff extends Person {
    private String staffRole;
    private String department;

    public Staff(String id, String fullName, int age, String gender,
                 String phoneNumber, String address,
                 String staffRole, String department) throws HemoTrackException {
        super(id, fullName, age, gender, phoneNumber, address);
        setStaffRole(staffRole);
        setDepartment(department);
    }

    public String getStaffRole() {
        return staffRole;
    }

    public void setStaffRole(String staffRole) throws HemoTrackException {
        if (staffRole == null || staffRole.trim().isEmpty()) {
            throw new HemoTrackException("Staff role cannot be empty.");
        }
        this.staffRole = staffRole.trim();
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) throws HemoTrackException {
        if (department == null || department.trim().isEmpty()) {
            throw new HemoTrackException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    @Override
    public String getRoleDescription() {
        return "Staff - " + staffRole + " (" + department + ")";
    }
}
