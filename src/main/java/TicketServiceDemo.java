import thirdparty.paymentgateway.TicketPaymentServiceImpl;
import thirdparty.seatbooking.SeatReservationServiceImpl;
import uk.gov.dwp.uc.pairtest.TicketServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

/**
 * Demonstrates the TicketService with a range of valid and invalid
 * purchase scenarios to show the business rules in action.
 *
 * Called from Main — no business logic lives here.
 */
public class TicketServiceDemo {

    private final TicketServiceImpl ticketService;

    public TicketServiceDemo() {
        this.ticketService = new TicketServiceImpl(
                new TicketPaymentServiceImpl(),
                new SeatReservationServiceImpl()
        );
    }

    public void run() {

        System.out.println("==============================================");
        System.out.println("        CINEMA TICKET SERVICE - DEMO          ");
        System.out.println("==============================================\n");

        // --- Valid purchase scenarios ---

        purchase("2 Adults only", 1L,
                new TicketTypeRequest(Type.ADULT, 2));

        purchase("1 Adult + 2 Children", 2L,
                new TicketTypeRequest(Type.ADULT, 1),
                new TicketTypeRequest(Type.CHILD, 2));

        purchase("2 Adults + 3 Children + 1 Infant", 3L,
                new TicketTypeRequest(Type.ADULT, 2),
                new TicketTypeRequest(Type.CHILD, 3),
                new TicketTypeRequest(Type.INFANT, 1));

        purchase("25 Adults - maximum allowed", 4L,
                new TicketTypeRequest(Type.ADULT, 25));

        // --- Invalid purchase scenarios ---

        purchase("Child only - no Adult present (INVALID)", 5L,
                new TicketTypeRequest(Type.CHILD, 1));

        purchase("Infant only - no Adult present (INVALID)", 6L,
                new TicketTypeRequest(Type.INFANT, 1));

        purchase("26 tickets - exceeds maximum limit (INVALID)", 7L,
                new TicketTypeRequest(Type.ADULT, 26));

        purchase("Account ID zero - invalid account (INVALID)", 0L,
                new TicketTypeRequest(Type.ADULT, 1));

        purchase("2 Infants 1 Adult - not enough laps (INVALID)", 8L,
                new TicketTypeRequest(Type.ADULT, 1),
                new TicketTypeRequest(Type.INFANT, 2));

        System.out.println("==============================================");
        System.out.println("                DEMO COMPLETE                 ");
        System.out.println("==============================================");
    }

    // Runs a purchase scenario and prints whether it succeeded or was rejected
    private void purchase(String scenarioName,
                          Long accountId,
                          TicketTypeRequest... requests) {
        System.out.println("Scenario : " + scenarioName);
        System.out.println("Account  : " + accountId);
        try {
            ticketService.purchaseTickets(accountId, requests);
            System.out.println("Result   : SUCCESS");
        } catch (InvalidPurchaseException e) {
            System.out.println("Result   : REJECTED - " + e.getMessage());
        }
        System.out.println("----------------------------------------------\n");
    }
}
