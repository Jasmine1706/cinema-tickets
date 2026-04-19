package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import uk.gov.dwp.uc.pairtest.service.TicketValidationService;

/**
 * Implementation of the TicketService interface.
 *
 * This class acts as the entry point for all ticket purchase requests.
 * All business logic and validation is handled by TicketValidationService,
 * keeping this class focused solely on orchestrating the purchase flow.
 *
 * The purchase flow is:
 *   1. Validate the request — throws InvalidPurchaseException if invalid
 *   2. Calculate the correct total cost to charge
 *   3. Calculate the correct number of seats to reserve
 *   4. Call TicketPaymentService to take payment
 *   5. Call SeatReservationService to allocate seats
 *
 * Payment and seat reservation are only called once validation has passed.
 */
public class TicketServiceImpl implements TicketService {

    private final TicketValidationService validationService;
    private final TicketPaymentService paymentService;
    private final SeatReservationService reservationService;

    public TicketServiceImpl(TicketPaymentService paymentService,
                             SeatReservationService reservationService) {
        if (paymentService == null || reservationService == null) {
            throw new IllegalArgumentException("Payment and reservation services must not be null");
        }
        this.validationService = new TicketValidationService();
        this.paymentService = paymentService;
        this.reservationService = reservationService;
    }

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests)
            throws InvalidPurchaseException {

        // Validate all business rules before proceeding — throws if invalid
        validationService.validate(accountId, ticketTypeRequests);

        // Calculate total cost — Infants are free so only Adults and Children are charged
        int totalCost = validationService.calculateTotalCost(ticketTypeRequests);

        // Calculate seats — Infants are not allocated a seat as they sit on an Adult's lap
        int totalSeats = validationService.calculateTotalSeats(ticketTypeRequests);

        // Process payment via the external payment provider
        paymentService.makePayment(accountId, totalCost);

        // Reserve seats via the external seat reservation provider
        reservationService.reserveSeat(accountId, totalSeats);
    }
}
