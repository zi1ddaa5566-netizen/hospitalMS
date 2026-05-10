package hospital.model;

public class staff extends person {
    private String role;
    private String department;
    private double salary;
    private String shift;

    public staff() { super(); }

    public staff(String name, int age, String gender, String phone, String email,
                 String address, String role, String department, double salary, String shift) {
        super(name, age, gender, phone, email, address);
        this.role = role; this.department = department; this.salary = salary; this.shift = shift;
    }

    public staff(int id, String name, int age, String gender, String phone, String email,
                 String address, String role, String department, double salary, String shift) {
        super(id, name, age, gender, phone, email, address);
        this.role = role; this.department = department; this.salary = salary; this.shift = shift;
    }

    @Override public String getPersonType() { return "Staff"; }

    @Override
    public String getDisplayInfo() {
        return String.format("Staff: %s | Role: %s | Dept: %s | Shift: %s", name, role, department, shift);
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDepartment() { return department; }
    public void setDepartment(String d) { this.department = d; }
    public double getSalary() { return salary; }
    public void setSalary(double s) { this.salary = s; }
    public String getShift() { return shift; }
    public void setShift(String s) { this.shift = s; }
}
