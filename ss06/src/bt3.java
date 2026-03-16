class TicketPoolEx2 {
    private String roomName;
    private int availableTickets;
    private int ticketCounter;

    public TicketPoolEx2(String roomName, int initialTickets) {
        this.roomName = roomName;
        this.availableTickets = initialTickets;
        this.ticketCounter = 0;
    }

    public synchronized String sellTicket() {
        if (availableTickets > 0) {
            availableTickets--;
            ticketCounter++;
            return String.format("%s-%03d", roomName, ticketCounter);
        }
        return null;
    }

    public synchronized void addTickets(int count) {
        availableTickets += count;
    }

    public int getAvailableTickets() {
        return availableTickets;
    }

    public String getRoomName() {
        return roomName;
    }
}

class BookingCounterEx2 implements Runnable {
    private TicketPoolEx2 pool;
    private String counterName;
    private int ticketsSold;
    private volatile boolean isRunning = true;

    public BookingCounterEx2(TicketPoolEx2 pool, String counterName) {
        this.pool = pool;
        this.counterName = counterName;
        this.ticketsSold = 0;
    }

    public void stop() {
        isRunning = false;
    }

    public int getTicketsSold() {
        return ticketsSold;
    }

    @Override
    public void run() {
        while (isRunning) {
            String ticket = pool.sellTicket();
            if (ticket != null) {
                System.out.println(counterName + " đã bán vé " + ticket);
                ticketsSold++;
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class TicketSupplierEx2 implements Runnable {
    private TicketPoolEx2 roomA;
    private TicketPoolEx2 roomB;
    private int supplyCount;
    private int interval;
    private int rounds;

    public TicketSupplierEx2(TicketPoolEx2 roomA, TicketPoolEx2 roomB, int supplyCount, int interval, int rounds) {
        this.roomA = roomA;
        this.roomB = roomB;
        this.supplyCount = supplyCount;
        this.interval = interval;
        this.rounds = rounds;
    }

    @Override
    public void run() {
        for (int i = 0; i < rounds; i++) {
            try {
                Thread.sleep(interval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            roomA.addTickets(supplyCount);
            roomB.addTickets(supplyCount);
            System.out.println("Nhà cung cấp: Đã thêm " + supplyCount + " vé vào phòng " + roomA.getRoomName());
            System.out.println("Nhà cung cấp: Đã thêm " + supplyCount + " vé vào phòng " + roomB.getRoomName());
        }
    }
}

public class bt3 {
    public static void main(String[] args) {
        TicketPoolEx2 roomA = new TicketPoolEx2("A", 5);
        TicketPoolEx2 roomB = new TicketPoolEx2("B", 5);

        BookingCounterEx2 counter1 = new BookingCounterEx2(roomA, "Quầy 1");
        BookingCounterEx2 counter2 = new BookingCounterEx2(roomB, "Quầy 2");
        TicketSupplierEx2 supplier = new TicketSupplierEx2(roomA, roomB, 3, 3000, 3);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);
        Thread tSupplier = new Thread(supplier);

        t1.start();
        t2.start();
        tSupplier.start();

        try {
            tSupplier.join();
            Thread.sleep(1000);
            counter1.stop();
            counter2.stop();
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Kết thúc chương trình");
        System.out.println("Quầy 1 bán được: " + counter1.getTicketsSold() + " vé");
        System.out.println("Quầy 2 bán được: " + counter2.getTicketsSold() + " vé");
        System.out.println("Vé còn lại phòng A: " + roomA.getAvailableTickets());
        System.out.println("Vé còn lại phòng B: " + roomB.getAvailableTickets());
    }
}