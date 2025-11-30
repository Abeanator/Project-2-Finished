package models;

public class Payment {
    private int paymentId;
    private int reservationId;
    private double amount;
    private String paymentDate;
    private String method;
    private String status;

    public Payment(int paymentId, int reservationId, double amount,
                   String paymentDate, String method, String status) {
        this.paymentId = paymentId;
        this.reservationId = reservationId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.method = method;
        this.status = status;
    }

    public int getPaymentId() { return paymentId; }
    public int getReservationId() { return reservationId; }
    public double getAmount() { return amount; }
    public String getPaymentDate() { return paymentDate; }
    public String getMethod() { return method; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", reservationId=" + reservationId +
                ", amount=" + amount +
                ", date='" + paymentDate + '\'' +
                ", method='" + method + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
