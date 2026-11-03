package com.example.travelproject.core;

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

        for (Booking booking : DataManager.getBookingsList()) {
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
                "Lowest Check: " + getCheckAmounts()[2];
    }

    public void generateFinanceReportPDF(String path) throws IOException {
        FinanceReport financeReport = new FinanceReport();
        generatePDF("Finance Report", financeReport.toString(), path, LocalDate.now());
    }

    public void generateFinanceReportXLS(String path) throws IOException {
        FinanceReport financeReport = new FinanceReport();
        generateXLS("Finance Report", financeReport.toString(), path, LocalDate.now());
    }
}
