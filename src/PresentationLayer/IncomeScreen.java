package PresentationLayer;

import BusinessLogicLayer.ReportService;
import Models.Booking;
import Utilities.ConsoleHelper;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

public class IncomeScreen extends BaseScreen {
    private final ReportService reports;

    public IncomeScreen(ReportService reports) {
        this.reports = reports;
    }

    @Override
    public void show() {
        ConsoleHelper.header("INCOME REPORT");
        System.out.println("(Income counts RESERVED bookings only)\n");
        System.out.printf("Total Income      : PHP %,.2f%n", reports.totalIncome());
        System.out.printf("Reserved Bookings : %d%n", reports.count(Booking.RESERVED));
        System.out.printf("Pending Bookings  : %d (PHP %,.2f not yet counted)%n",
            reports.count(Booking.PENDING), reports.pendingValue());

        System.out.println("\nIncome per Event");
        System.out.println("----------------------------------");
        Map<String, Double> byEvent = reports.incomeByEvent();
        if (byEvent.isEmpty()) System.out.println("No reserved bookings yet.");
        for (Map.Entry<String, Double> e : byEvent.entrySet()) {
            System.out.printf("%-22s PHP %,.2f%n", e.getKey(), e.getValue());
        }

        System.out.println("\nIncome per Month");
        System.out.println("----------------------------------");
        Map<YearMonth, Double> byMonth = reports.incomeByMonth();
        if (byMonth.isEmpty()) System.out.println("No reserved bookings yet.");
        for (Map.Entry<YearMonth, Double> e : byMonth.entrySet()) {
            String label = e.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " " + e.getKey().getYear();
            System.out.printf("%-22s PHP %,.2f%n", label, e.getValue());
        }
        ConsoleHelper.pause();
    }
}
