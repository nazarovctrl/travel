package com.example.travelproject.core.report;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.model.Booking;
import java.io.IOException;
import java.time.LocalDate;

public class FinanceReport extends Report {

    private double totalSales = 0; //how much sales did we make? (sum of all checks)
    private double totalCost = 0; //what was the price of all checks? (sum of all costs)
    private double grossProfit = 0; // sales - cost
    private double operatingExpenses = 8000; // in $; Operations, Sales managers constant expenses (rent, cleaning and so on)
    private double taxPaid = 0; // total tax paid for all checks
    private double netProfit = 0; // sales - cost - expenses
    private double[] checkAmounts = {0, 0, 0}; // statistics of checks: 1 - highest, 2 - average, 3 - lowest
    // static array: a year always has 12 months, index 0 = January
    private final double[] monthlyRevenue = new double[12];
    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    //TAX_RATE is a standard static variable

    public FinanceReport() throws IOException {
        calculateStatistics();
    }

    public double getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(double totalSales) {
        this.totalSales = totalSales;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public double getGrossProfit() {
        return grossProfit;
    }

    public void setGrossProfit(double grossProfit) {
        this.grossProfit = grossProfit;
    }

    public double getOperatingExpenses() {
        return operatingExpenses;
    }

    public void setOperatingExpenses(double operatingExpenses) {
        this.operatingExpenses = operatingExpenses;
    }

    public double getTaxPaid() {
        return taxPaid;
    }

    public void setTaxPaid(double taxPaid) {
        this.taxPaid = taxPaid;
    }

    public double getNetProfit() {
        return netProfit;
    }

    public void setNetProfit(double netProfit) {
        this.netProfit = netProfit;
    }

    public double[] getCheckAmounts() {
        return checkAmounts;
    }

    public void setCheckAmounts(double[] checkAmounts) {
        this.checkAmounts = checkAmounts;
    }

    // O(n), n = number of bookings
    @Override
    public void calculateStatistics() throws IOException {
        double currentTotalSales = 0;
        double currentTotalCost = 0;
        double currentGrossProfit = 0;
        double currentTaxPaid = 0;
        double highest = 0;
        double lowest = Double.MAX_VALUE;
        double sum = 0;
        int count = 0;
        for (int i = 0; i < 12; i++) monthlyRevenue[i] = 0;

        for (Booking booking : DataManager.getBookingsList()) { // n times, everything inside is O(1)
            double check = booking.calculateCheck();
            double cost = booking.calculateCost();
            double taxPaid = booking.calculateTax();
            double profit = booking.calculateProfit();

            currentTotalSales += check;
            currentTotalCost += cost;
            currentGrossProfit += profit;
            currentTaxPaid += taxPaid;

            // Track check statistics
            if (check > highest) highest = check;
            if (check < lowest) lowest = check;
            sum += check;
            count++;

            // revenue goes to the month the booking was made in, O(1)
            if (booking.getDateOfBook() != null) {
                monthlyRevenue[booking.getDateOfBook().getMonthValue() - 1] += check;
            }
        }

        // Now set all the fields at once
        setTotalSales(currentTotalSales);
        setTotalCost(currentTotalCost);
        setGrossProfit(currentGrossProfit);
        setTaxPaid(currentTaxPaid);
        setNetProfit(currentGrossProfit - operatingExpenses - currentTaxPaid);

        setCheckAmounts(new double[]{
                count > 0 ? Math.round(highest) : 0,
                count > 0 ? Math.round(sum / count) : 0,
                count > 0 ? Math.round(lowest) : 0
        });
        this.setDate(LocalDate.now());
    }

    // month 1-12, O(1)
    public double revenueForMonth(int month) {
        return monthlyRevenue[month - 1];
    }

    // index of the month with the most revenue, O(12)
    public int bestMonth() {
        int best = 0;
        for (int i = 1; i < 12; i++) {
            if (monthlyRevenue[i] > monthlyRevenue[best]) best = i;
        }
        return best + 1;
    }

    // O(12)
    public double averageMonthlyRevenue() {
        double sum = 0;
        for (double revenue : monthlyRevenue) sum += revenue;
        return Math.round(sum / 12);
    }

    public static String monthName(int month) {
        return MONTHS[month - 1];
    }

    @Override
    public String toString() {
        return "Total Sales: " + getTotalSales() + "\n" +
                "Total Cost: " + getTotalCost() + "\n" +
                "Gross Profit: " + getGrossProfit() + "\n" +
                "Operating expenses: " + getOperatingExpenses() + "\n" +
                "Tax Rate (%): " + DataManager.TAX_RATE + "\n" +
                "Tax Paid: " + getTaxPaid() + "\n" +
                "Net Profit: " + getNetProfit() + "\n" +
                "Highest Check: " + getCheckAmounts()[0] + "\n" +
                "Average Check: " + getCheckAmounts()[1] + "\n" +
                "Lowest Check: " + getCheckAmounts()[2] + "\n" +
                "Best Month: " + monthName(bestMonth()) + " (" + revenueForMonth(bestMonth()) + ")\n" +
                "Average per Month: " + averageMonthlyRevenue();
    }

    public void generateFinanceReportPDF(String path) throws IOException {
        FinanceReport financeReport = new FinanceReport();
        generatePDF("Finance Report", financeReport.toString(), path, LocalDate.now());
    }

    public void generateFinanceReportXLS(String path) throws IOException {
        FinanceReport financeReport = new FinanceReport();
        generateXLS("Finance Report", financeReport.toString(), path, LocalDate.now());
    }

    /*
    TIME COMPLEXITY
    n = number of bookings
    - getters, setters, toString: O(1)
    - calculateStatistics: O(n). one loop over all bookings, and calculateCheck, calculateCost,
      calculateTax, calculateProfit are O(1) (they just multiply by number of clients).
      highest, lowest and sum are found in the same loop so we don't need sorting
    - constructor: O(n)
    - generateFinanceReportPDF/XLS: O(n), they create new FinanceReport

    SPACE COMPLEXITY
    - calculateStatistics: O(1), only some double variables. we don't store all checks in a list,
      we just keep highest, lowest and sum
    - checkAmounts is an array of 3 so O(1)
    - everything else O(1)
    */
}
