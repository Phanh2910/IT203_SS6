package model;

public class TicketPool {
    private final String roomName;
    private int availableTickets;
    private final int totalTickets;

    public TicketPool(String roomName, int availableTickets) {
        this.roomName = roomName;
        this.availableTickets = availableTickets;
        this.totalTickets = availableTickets;
    }

    public String getRoomName() {
        return roomName;
    }

    public String takeTicket() {
        if (availableTickets > 0) {
            int ticketId = totalTickets - availableTickets + 1;
            availableTickets--;
            return String.format("%s-%03d", roomName, ticketId);
        }
        return null;
    }

    public void returnTicket() {
        availableTickets++;
    }
}