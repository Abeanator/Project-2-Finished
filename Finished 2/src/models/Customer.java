package models;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String phone;
    private String email;

    public Customer(int customerId, String firstName, String lastName, String phone, String email) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
    }

    public int getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return customerId + " - " + firstName + " " + lastName +
               " (" + (phone != null ? phone : "no phone") +
               ", " + (email != null ? email : "no email") + ")";
    }
}
