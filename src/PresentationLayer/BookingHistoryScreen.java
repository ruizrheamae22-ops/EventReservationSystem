package PresentationLayer;

import BusinessLogicLayer.ReportService;
import Models.Booking;
import Utilities.ConsoleHelper;
import Utilities.InputValidator;
import java.util.List;

public class BookingHistoryScreen extends BaseScreen {
    private final ReportService reports;

    public BookingHistoryScreen(ReportService reports) {
        this.reports = reports;
    }

    @Override
    public void show() {
        String filter = null;
        while (true) {
            ConsoleHelper.header("BOOKING HISTORY");
            System.out.println("Showing: " + (filter == null ? "ALL" : filter) + "\n");
            list(filter);
            System.out.println("\n[1] All   [2] Reserved   [3] Pending   [0] Back");
            switch (InputValidator.readInt("Choose: ")) {
                case 1: filter = null; break;
                case 2: filter = Booking.RESERVED; break;
                case 3: filter = Booking.PENDING; break;
                case 0: return;
                default:
                    System.out.println("Invalid choice.");
                    ConsoleHelper.pause();
            }
        }
    }

    private void list(String filter) {
        List<Booking> history = reports.getHistory(filter);
        if (history.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        System.out.printf("%-4s %-16s %-16s %-11s %-9s %s%n",
            "ID", "Customer", "Event", "Date", "Status", "Amount");
        double total = 0;
        for (Booking b : history) {
            double amount = reports.getAmount(b);
            if (b.isReserved()) total += amount;
            System.out.printf("%-4d %-16s %-16s %-11s %-9s PHP %,.2f%n", b.getId(),
                reports.getCustomerName(b), reports.getEventName(b),
                b.getDate(), b.getStatus(), amount);
        }
        System.out.println("----------------------------------");
        System.out.printf("Bookings: %d   Reserved income: PHP %,.2f%n", history.size(), total);
    }
}

