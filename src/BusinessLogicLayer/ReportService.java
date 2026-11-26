package BusinessLogicLayer;

import DataAccessLayer.IRepository;
import Models.Booking;
import Models.Customer;
import Models.Event;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Booking history, calendar data and income computations. Income counts RESERVED bookings only. */
public class ReportService {
    private final IRepository<Booking> bookings;
    private final IRepository<Customer> customers;
    private final IRepository<Event> events;

    public ReportService(IRepository<Booking> bookings, IRepository<Customer> customers, IRepository<Event> events) {
        this.bookings = bookings;
        this.customers = customers;
        this.events = events;
    }

    // ---------- lookups ----------
    public String getCustomerName(Booking b) {
        Customer c = customers.getById(b.getCustomerId());
        return c == null ? "(deleted)" : c.getName();
    }

    public String getEventName(Booking b) {
        Event e = events.getById(b.getEventId());
        return e == null ? "(deleted)" : e.getName();
    }

    public double getAmount(Booking b) {
        Event e = events.getById(b.getEventId());
        return e == null ? 0 : e.getPrice();
    }

    // ---------- history ----------
    /** status = Booking.RESERVED, Booking.PENDING, or null for all. Newest event date first. */
    public List<Booking> getHistory(String status) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.getAll()) {
            if (status == null || status.equals(b.getStatus())) result.add(b);
        }
        result.sort(Comparator.comparing(Booking::getDate).reversed().thenComparing(Booking::getId));
        return result;
    }

    // ---------- calendar ----------
    public List<Booking> getByMonth(YearMonth month) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.getAll()) {
            if (YearMonth.from(b.getDate()).equals(month)) result.add(b);
        }
        result.sort(Comparator.comparing(Booking::getDate).thenComparing(Booking::getId));
        return result;
    }

    // ---------- income ----------
    public double totalIncome() {
        double total = 0;
        for (Booking b : bookings.getAll()) if (b.isReserved()) total += getAmount(b);
        return total;
    }

    public double pendingValue() {
        double total = 0;
        for (Booking b : bookings.getAll()) if (!b.isReserved()) total += getAmount(b);
        return total;
    }

    public int count(String status) {
        int n = 0;
        for (Booking b : bookings.getAll()) if (status.equals(b.getStatus())) n++;
        return n;
    }

    public Map<String, Double> incomeByEvent() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Booking b : bookings.getAll()) {
            if (b.isReserved()) map.merge(getEventName(b), getAmount(b), Double::sum);
        }
        return map;
    }

    public Map<YearMonth, Double> incomeByMonth() {
        Map<YearMonth, Double> map = new TreeMap<>();
        for (Booking b : bookings.getAll()) {
            if (b.isReserved()) map.merge(YearMonth.from(b.getDate()), getAmount(b), Double::sum);
        }
        return map;
    }
}
