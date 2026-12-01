package vn.ninhkieupharma.pharmacy.domain.sales;

public record SaleAgeWarning(String productName, int minimumAge, Status status) {
    public enum Status {
        UNDERAGE, UNVERIFIED
    }
}
