package thirdparty.seatbooking;

public class SeatReservationServiceImpl implements SeatReservationService {
    @Override
    public void reserveSeat(long accountId, int totalSeatsToAllocate) {
        System.out.println("  [ReservationService] " + totalSeatsToAllocate
                + " seat(s) reserved for account " + accountId);
    }
}
