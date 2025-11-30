package models;

public class Service {
    private int serviceId;
    private String name;
    private double price;

    public Service(int serviceId, String name, double price) {
        this.serviceId = serviceId;
        this.name = name;
        this.price = price;
    }

    public int getServiceId() { return serviceId; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return "Service{id=" + serviceId + ", name='" + name + "', price=" + price + "}";
    }
}
