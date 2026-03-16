class TicketPool {
    private final String roomName;
    private int availableTickets;
    private int ticketCounter;

    public TicketPool(String roomName, int initialTickets, int startCounter) {
        this.roomName = roomName;
        this.availableTickets = initialTickets;
        this.ticketCounter = startCounter;
    }

    public synchronized String sellTicket(String counterName) throws InterruptedException {
        while (availableTickets <= 0) {
            System.out.println(counterName + ": Hết vé phòng " + roomName + ", đang chờ...");
            wait();
        }
        availableTickets--;
        ticketCounter++;
        return String.format("%s-%03d", roomName, ticketCounter);
    }

    public synchronized void addTickets(int amount) {
        availableTickets += amount;
        System.out.println("Nhà cung cấp: Đã thêm " + amount + " vé vào phòng " + roomName);
        notifyAll();
    }
}

class BookingCounter implements Runnable {
    private final TicketPool1 pool;
    private final String counterName;
    private final int ticketsToSell;

    public BookingCounter(TicketPool1 pool, String counterName, int ticketsToSell) {
        this.pool = pool;
        this.counterName = counterName;
        this.ticketsToSell = ticketsToSell;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < ticketsToSell; i++) {
                String ticket = pool.sellTicket(counterName);
                System.out.println(counterName + " bán vé " + ticket);
                Thread.sleep(500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class Supplier implements Runnable {
    private final TicketPool1 poolA;

    public Supplier(TicketPool1 poolA) {
        this.poolA = poolA;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000);
            poolA.addTickets(3);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

public class Ex2 {
    public static void main(String[] args) {
        TicketPool1 roomA = new TicketPool1("A", 1, 0);
        TicketPool1 roomB = new TicketPool1("B", 5, 0);

        Thread quay1 = new Thread(new bookingCounter(roomA, "Quầy 1", 4));
        Thread quay2 = new Thread(new bookingCounter(roomB, "Quầy 2", 5));
        Thread nhaCungCap = new Thread(new Supplier(roomA));

        quay1.start();
        quay2.start();
        nhaCungCap.start();
    }
}
