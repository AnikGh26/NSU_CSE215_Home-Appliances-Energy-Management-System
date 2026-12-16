import java.util.ArrayList;

public class ElectricityBillCalculator {
    private double rateOfUnit;

    public ElectricityBillCalculator(double rateOfUnit) throws InvalidRateException {
        setRateOfUnit(rateOfUnit);
    }

    public void setRateOfUnit(double rateOfUnit) throws InvalidRateException {
        if (rateOfUnit <= 0) {
            throw new InvalidRateException("Rate of per unit must be greater than 0");
        }
        this.rateOfUnit = rateOfUnit;
    }

    public double getRateOfUnit() {
        return rateOfUnit;
    }

    public double getRoomBill(ArrayList<Appliances> list, String room) {
        double total = 0.0;
        for (int i = 0; i < list.size(); i++) {
            Appliances a = list.get(i);
            if (a != null && room != null && room.equals(a.getRoom())) {
                total = total + a.getBill(rateOfUnit);
            }
        }
        return total;
    }

    public double getTotalBill(ArrayList<Appliances> list) {
        double total = 0.0;
        for (int i = 0; i < list.size(); i++) {
            Appliances a = list.get(i);
            if (a != null) {
                total = total + a.getBill(rateOfUnit);
            }
        }
        return total;
    }
}
