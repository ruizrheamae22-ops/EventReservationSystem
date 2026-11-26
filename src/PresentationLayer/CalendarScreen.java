package PresentationLayer;

import BusinessLogicLayer.ReportService;
import Models.Booking;
import Utilities.ConsoleHelper;
import Utilities.InputValidator;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarScreen extends BaseScreen {
    private final ReportService reports;

    public CalendarScreen(ReportService reports) {
        this.reports = reports;
    }

    @Override
    public void show() {
        YearMonth month = YearMonth.now();
        while (true) {
            ConsoleHelper.header("BOOKING CALENDAR");
            draw(month);
            System.out.println("\n[N] Next  [P] Previous  [T] This Month  [0] Back");
            String choice = InputValidator.readString("Choose: ").toUpperCase();
            switch (choice) {
                case "N": month = month.plusMonths(1); break;
                case "P": month = month.minusMonths(1); break;
                case "T": month = YearMonth.now(); break;
                case "0": return;
                default:
                    System.out.println("Invalid choice.");
                    ConsoleHelper.pause();
            }
        }
    }

    private void draw(YearMonth month) {
        List<Booking> monthBookings = reports.getByMonth(month);

        // R = reserved, P = pending (R wins if the day has both)
        Map<Integer, String> marks = new HashMap<>();
        for (Booking b : monthBookings) {
            int day = b.getDate().getDayOfMonth();
            if (b.isReserved()) marks.put(day, "R");
            else marks.putIfAbsent(day, "P");
        }

        System.out.println("      " + month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
            + " " + month.getYear());
        System.out.println(" Su  Mo  Tu  We  Th  Fr  Sa");

        int offset = month.atDay(1).getDayOfWeek().getValue() % 7; // Sunday = 0
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < offset; i++) row.append("    ");
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            row.append(String.format("%2d%s ", day, marks.getOrDefault(day, " ")));
            if ((offset + day) % 7 == 0) {
                System.out.println(row);
                row.setLength(0);
            }
        }
        if (row.length() > 0) System.out.println(row);

        System.out.println("\nR = Reserved   P = Pending");
        System.out.println("----------------------------------");
        if (monthBookings.isEmpty()) {
            System.out.println("No bookings this month.");
            return;
        }
        System.out.printf("%-4s %-11s %-16s %-16s %s%n", "ID", "Date", "Customer", "Event", "Status");
        for (Booking b : monthBookings) {
            LocalDate d = b.getDate();
            System.out.printf("%-4d %-11s %-16s %-16s %s%n", b.getId(), d,
                reports.getCustomerName(b), reports.getEventName(b), b.getStatus());
        }
    }
}
