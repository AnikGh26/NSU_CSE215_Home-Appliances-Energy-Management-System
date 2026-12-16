public interface Billable {
    double getUnits();

    double getBill(double rateOfUnit);
}
