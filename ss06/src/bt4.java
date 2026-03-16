import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class TicketEx3 {
    private String ticketId;
    private String roomName;
    private boolean isSold;

    public TicketEx3(String ticketId, String roomName) {
        this.ticketId = ticketId;
        this.roomName = roomName;
        this.isSold = false;
    }

    public String getTicketId() {
        return ticketId;
    }

    public boolean isSold() {
        return isSold;
    }

    public void setSold(boolean sold) {
        this.isSold = sold;
    }
}

class TicketPoolEx3 {
    private String roomName;
    private List<TicketEx3> tickets;

    public TicketPoolEx3(String roomName, int count) {
        this.roomName = roomName;
        this.tickets = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String ticketId = String.format("%s-%03d", roomName, i);
            tickets.add(new TicketEx3(ticketId, roomName));
        }
    }

    public synchronized TicketEx3 sellTicket() {
        for (TicketEx3 ticket : tickets) {
            if (!ticket.isSold()) {
                ticket.setSold(true);
                return ticket;
            }
        }
        return null;
    }

    public synchronized boolean isEmpty() {
        for (TicketEx3 ticket : tickets) {
            if (!ticket.isSold()) {
                return false;
            }
        }
        return true;
    }

    public synchronized int getRemainingTickets() {
        int count = 0;
        for (TicketEx3 ticket : tickets) {
            if (!ticket.isSold()) {
                count++;
            }
        }
        return count;
    }
}

class BookingCounterEx3 implements Runnable {
    private String counterName;
    private TicketPoolEx3 roomA;
    private TicketPoolEx3 roomB;
    private int soldCount;
    private Random random;

    public BookingCounterEx3(String counterName, TicketPoolEx3 roomA, TicketPoolEx3 roomB) {
        this.counterName = counterName;
        this.roomA = roomA;
        this.roomB = roomB;
        this.soldCount = 0;
        this.random = new Random();
    }

    public int getSoldCount() {
        return soldCount;
    }

    @Override
    public void run() {
        while (!roomA.isEmpty() || !roomB.isEmpty()) {
            TicketPoolEx3 selectedPool;

            if (roomA.isEmpty()) {
                selectedPool = roomB;
            } else if (roomB.isEmpty()) {
                selectedPool = roomA;
            } else {
                selectedPool = random.nextBoolean() ? roomA : roomB;
            }

            TicketEx3 ticket = selectedPool.sellTicket();

            if (ticket != null) {
                System.out.println(counterName + " đã bán vé " + ticket.getTicketId());
                soldCount++;
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

public class bt4 {
    public static void main(String[] args) {
        TicketPoolEx3 roomA = new TicketPoolEx3("A", 10);
        TicketPoolEx3 roomB = new TicketPoolEx3("B", 10);

        BookingCounterEx3 counter1 = new BookingCounterEx3("Quầy 1", roomA, roomB);
        BookingCounterEx3 counter2 = new BookingCounterEx3("Quầy 2", roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Kết thúc chương trình");
        System.out.println("Quầy 1 bán được: " + counter1.getSoldCount() + " vé");
        System.out.println("Quầy 2 bán được: " + counter2.getSoldCount() + " vé");
        System.out.println("Vé còn lại phòng A: " + roomA.getRemainingTickets());
        System.out.println("Vé còn lại phòng B: " + roomB.getRemainingTickets());
    }
}