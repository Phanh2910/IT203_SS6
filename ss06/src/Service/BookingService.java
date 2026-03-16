package Service;

import model.TicketPool;

public class BookingService {

    public void sellComboDeadlock(TicketPool lock1, TicketPool lock2, String counterName) {
        synchronized (lock1) {
            System.out.println(counterName + ": Đã lấy khóa " + lock1.getRoomName() + " (Đang chờ khóa kia...)");
            try { Thread.sleep(100); } catch (InterruptedException e) {}

            System.out.println(counterName + ": Đang chờ khóa " + lock2.getRoomName() + "...");
            synchronized (lock2) {
                processComboTransaction(lock1, lock2, counterName);
            }
        }
    }

    public void sellComboSafe(TicketPool pool1, TicketPool pool2, String counterName) {
        TicketPool firstLock = (pool1.getRoomName().compareTo(pool2.getRoomName()) < 0) ? pool1 : pool2;
        TicketPool secondLock = (firstLock == pool1) ? pool2 : pool1;

        synchronized (firstLock) {
            System.out.println(counterName + ": Đã lấy khóa " + firstLock.getRoomName());
            try { Thread.sleep(100); } catch (InterruptedException e) {}

            synchronized (secondLock) {
                System.out.println(counterName + ": Đã lấy khóa " + secondLock.getRoomName());
                processComboTransaction(pool1, pool2, counterName);
            }
        }
    }

    private void processComboTransaction(TicketPool pool1, TicketPool pool2, String counterName) {
        String ticket1 = pool1.takeTicket();
        if (ticket1 != null) {
            String ticket2 = pool2.takeTicket();
            if (ticket2 != null) {
                System.out.println(counterName + " bán combo thành công: " + ticket1 + " & " + ticket2);
            } else {
                pool1.returnTicket();
                System.out.println(counterName + ": Hết vé phòng " + pool2.getRoomName() + ", trả lại " + ticket1 + ", thất bại");
            }
        } else {
            System.out.println(counterName + ": Hết vé phòng " + pool1.getRoomName() + ", thất bại");
        }
    }
}