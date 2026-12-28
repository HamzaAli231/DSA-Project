package src;

import com.cafegaming.backend.model.Payment;

public class BillingAndPayment {

    int billingId;
    int customerId;
    double hourlyRate;
    double hour;
    double totalAmount;
    long sessionId;
    String paymentMethod;
    String paymentStatus;

    int count = 0;
    BillingAndPayment[] bills = new BillingAndPayment[1000];

    public void Receipt(int billingId, int customerId, double hourlyRate,
                        double hour, double totalAmount) {
        this.billingId = billingId;
        this.customerId = customerId;
        this.hourlyRate = hourlyRate;
        this.hour = hour;
        this.totalAmount = totalAmount;
    }

    // Copy database payments into the DSA array.
    public void loadPayments(Payment[] records) {
        count = 0;
        if (records == null) return;

        for (int i = 0; i < records.length && count < bills.length; i++) {
            Payment payment = records[i];
            if (payment == null || payment.getPaymentId() == null
                    || payment.getSessionId() == null || payment.getAmount() == null) continue;

            BillingAndPayment bill = new BillingAndPayment();
            bill.billingId = payment.getPaymentId().intValue();
            bill.sessionId = payment.getSessionId();
            bill.totalAmount = payment.getAmount();
            bill.paymentMethod = payment.getPaymentMethod();
            bill.paymentStatus = payment.getPaymentStatus();
            bills[count] = bill;
            count++;
        }
    }

    // Bubble Sort by total amount.
    public void sortBillsByTotalAmount() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (bills[j].totalAmount > bills[j + 1].totalAmount) {
                    BillingAndPayment temp = bills[j];
                    bills[j] = bills[j + 1];
                    bills[j + 1] = temp;
                }
            }
        }
    }

    // Linear Search by payment ID.
    public BillingAndPayment searchPayment(int id) {
        for (int i = 0; i < count; i++) {
            if (bills[i].billingId == id) return bills[i];
        }
        return null;
    }

    public BillingAndPayment[] displayBills() {
        BillingAndPayment[] result = new BillingAndPayment[count];
        for (int i = 0; i < count; i++) result[i] = bills[i];
        return result;
    }

    public int getBillingId() { return billingId; }
    public int getCustomerId() { return customerId; }
    public double getHourlyRate() { return hourlyRate; }
    public double getHour() { return hour; }
    public double getTotalAmount() { return totalAmount; }
    public long getSessionId() { return sessionId; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public int getCount() { return count; }
}
