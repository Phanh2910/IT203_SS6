import model.TicketPool;
import service.BookingService;
import thread.BookingTask;

import java.util.Scanner;

public class bt1 {
    public static void main(String[] args) {
        TicketPool roomA = new TicketPool("A", 2);
        TicketPool roomB = new TicketPool("B", 2);

        BookingService bookingService = new BookingService();

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== CHỌN CHẾ ĐỘ CHẠY ===");
        System.out.println("1. Chế độ gây DEADLOCK (Chương trình sẽ bị treo)");
        System.out.println("2. Chế độ AN TOÀN (Tránh Deadlock thành công)");
        System.out.print("Nhập lựa chọn (1 hoặc 2): ");

        String choice = scanner.nextLine().trim();
        boolean isTestingDeadlock = choice.equals("1");

        if (isTestingDeadlock) {
            System.out.println("\n>>> BẠN ĐANG CHẠY CHẾ ĐỘ DEADLOCK <<<");
        } else {
            System.out.println("\n>>> BẠN ĐANG CHẠY CHẾ ĐỘ AN TOÀN <<<");
        }

        Thread quay1 = new Thread(new BookingTask(bookingService, roomA, roomB, "Quầy 1", isTestingDeadlock));
        Thread quay2 = new Thread(new BookingTask(bookingService, roomB, roomA, "Quầy 2", isTestingDeadlock));

        quay1.start();
        quay2.start();

        scanner.close();
    }
}