package Thread;

import model.TicketPool;
import service.BookingService;

public class BookingTask implements Runnable {
    private final BookingService bookingService;
    private final TicketPool pool1;
    private final TicketPool pool2;
    private final String counterName;
    private final boolean isTestingDeadlock;

    public BookingTask(BookingService service, TicketPool p1, TicketPool p2, String name, boolean isTestingDeadlock) {
        this.bookingService = service;
        this.pool1 = p1;
        this.pool2 = p2;
        this.counterName = name;
        this.isTestingDeadlock = isTestingDeadlock;
    }

    @Override
    public void run() {
        if (isTestingDeadlock) {
            bookingService.sellComboDeadlock(pool1, pool2, counterName);
        } else {
            bookingService.sellComboSafe(pool1, pool2, counterName);
        }
    }
}