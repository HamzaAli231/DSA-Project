package src;

import com.cafegaming.backend.model.Customer;

public class CostumerManagement {

    String CostumerName;
    int CostumerID;
    String CostumerPhone;

    int count = 0;
    CostumerManagement[] customers = new CostumerManagement[1000];

    public void setCostumerManagement(String name, int id, String phone) {
        CostumerName = name;
        CostumerID = id;
        CostumerPhone = phone;
    }

    // Copy database records into the DSA array.
    public void loadCustomers(Customer[] records) {
        count = 0;
        if (records == null) return;

        for (int i = 0; i < records.length && count < customers.length; i++) {
            Customer record = records[i];
            if (record == null || record.getCustomerId() == null) continue;

            CostumerManagement customer = new CostumerManagement();
            customer.setCostumerManagement(
                record.getCustomerName(),
                record.getCustomerId().intValue(),
                record.getCustomerPhone()
            );
            customers[count] = customer;
            count++;
        }
        sortCustomersByID();
    }

    // Bubble Sort: arrange customers by ID.
    public void sortCustomersByID() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (customers[j].CostumerID > customers[j + 1].CostumerID) {
                    CostumerManagement temp = customers[j];
                    customers[j] = customers[j + 1];
                    customers[j + 1] = temp;
                }
            }
        }
    }

    // Binary Search: array must be sorted first.
    public CostumerManagement searchCustomers(int id) {
        int start = 0;
        int end = count - 1;

        while (start <= end) {
            int mid = (start + end) / 2;
            if (customers[mid].CostumerID == id) return customers[mid];
            if (customers[mid].CostumerID > id) end = mid - 1;
            else start = mid + 1;
        }
        return null;
    }

    public CostumerManagement[] DisplayCustumers() {
        CostumerManagement[] result = new CostumerManagement[count];
        for (int i = 0; i < count; i++) result[i] = customers[i];
        return result;
    }

    public String getCostumerName() { return CostumerName; }
    public int getCostumerID() { return CostumerID; }
    public String getCostumerPhone() { return CostumerPhone; }
    public int getCustomerCount() { return count; }
}
