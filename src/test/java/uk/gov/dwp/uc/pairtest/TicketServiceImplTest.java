package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TicketServiceImpl.
 *
 * The external payment and seat reservation services are mocked using Mockito
 * so tests focus purely on the business logic without making real service calls.
 *
 * Tests are grouped by concern using nested classes for readability.
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

    @Mock
    private TicketPaymentService paymentService;

    @Mock
    private SeatReservationService reservationService;

    private TicketServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TicketServiceImpl(paymentService, reservationService);
    }

    // -------------------------------------------------------------------------
    // Account ID validation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Account ID validation")
    class AccountIdValidation {

        @Test
        @DisplayName("Rejects a null account ID")
        void rejectsNullAccountId() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(null,
                            new TicketTypeRequest(Type.ADULT, 1)));
        }

        @Test
        @DisplayName("Rejects account ID of zero")
        void rejectsZeroAccountId() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(0L,
                            new TicketTypeRequest(Type.ADULT, 1)));
        }

        @Test
        @DisplayName("Rejects a negative account ID")
        void rejectsNegativeAccountId() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(-1L,
                            new TicketTypeRequest(Type.ADULT, 1)));
        }

        @Test
        @DisplayName("Accepts any account ID greater than zero")
        void acceptsValidAccountId() {
            assertDoesNotThrow(() ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 1)));
        }
    }

    // -------------------------------------------------------------------------
    // Ticket quantity validation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Ticket quantity validation")
    class TicketQuantityValidation {

        @Test
        @DisplayName("Rejects a purchase of more than 25 tickets")
        void rejectsMoreThanMaxTickets() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 26)));
        }

        @Test
        @DisplayName("Accepts a purchase of exactly 25 tickets")
        void acceptsExactlyMaxTickets() {
            assertDoesNotThrow(() ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 25)));
        }

        @Test
        @DisplayName("Rejects a purchase where the total ticket count is zero")
        void rejectsZeroTotalTickets() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 0)));
        }

        @Test
        @DisplayName("Rejects a negative ticket quantity")
        void rejectsNegativeQuantity() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, -1)));
        }

        @Test
        @DisplayName("Rejects more than 25 tickets spread across multiple types")
        void rejectsExcessTicketsAcrossTypes() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 20),
                            new TicketTypeRequest(Type.CHILD, 6)));
        }
    }

    // -------------------------------------------------------------------------
    // Adult presence rules
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Adult presence rules")
    class AdultPresenceRules {

        @Test
        @DisplayName("Rejects a Child ticket purchased without an Adult")
        void rejectsChildWithoutAdult() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.CHILD, 1)));
        }

        @Test
        @DisplayName("Rejects an Infant ticket purchased without an Adult")
        void rejectsInfantWithoutAdult() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.INFANT, 1)));
        }

        @Test
        @DisplayName("Rejects Child and Infant tickets with no Adult present")
        void rejectsChildAndInfantWithoutAdult() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.CHILD, 2),
                            new TicketTypeRequest(Type.INFANT, 1)));
        }

        @Test
        @DisplayName("Accepts a Child ticket when at least one Adult is present")
        void acceptsChildWithAdult() {
            assertDoesNotThrow(() ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 1),
                            new TicketTypeRequest(Type.CHILD, 1)));
        }

        @Test
        @DisplayName("Accepts an Infant ticket when at least one Adult is present")
        void acceptsInfantWithAdult() {
            assertDoesNotThrow(() ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 1),
                            new TicketTypeRequest(Type.INFANT, 1)));
        }
    }

    // -------------------------------------------------------------------------
    // Infant lap rule
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Infant lap rule")
    class InfantLapRule {

        @Test
        @DisplayName("Rejects more Infants than Adults - not enough laps")
        void rejectsMoreInfantsThanAdults() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 1),
                            new TicketTypeRequest(Type.INFANT, 2)));
        }

        @Test
        @DisplayName("Accepts an equal number of Infants and Adults")
        void acceptsEqualInfantsAndAdults() {
            assertDoesNotThrow(() ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.ADULT, 2),
                            new TicketTypeRequest(Type.INFANT, 2)));
        }
    }

    // -------------------------------------------------------------------------
    // Payment calculation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Payment calculations")
    class PaymentCalculations {

        @Test
        @DisplayName("1 Adult = £25")
        void oneAdultCosts25() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1));
            verify(paymentService).makePayment(1L, 25);
        }

        @Test
        @DisplayName("1 Child = £15 when purchased with 1 Adult")
        void oneChildCosts15() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1),
                    new TicketTypeRequest(Type.CHILD, 1));
            verify(paymentService).makePayment(1L, 40);
        }

        @Test
        @DisplayName("Infants are free - 1 Adult + 1 Infant = £25")
        void infantsAreFree() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1),
                    new TicketTypeRequest(Type.INFANT, 1));
            verify(paymentService).makePayment(1L, 25);
        }

        @Test
        @DisplayName("2 Adults + 3 Children + 1 Infant = £95")
        void mixedPurchaseCalculatedCorrectly() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 2),
                    new TicketTypeRequest(Type.CHILD, 3),
                    new TicketTypeRequest(Type.INFANT, 1));
            // 2 x £25 = £50, 3 x £15 = £45, 1 Infant = £0. Total = £95
            verify(paymentService).makePayment(1L, 95);
        }

        @Test
        @DisplayName("25 Adults = £625")
        void maxAdultsPurchase() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 25));
            verify(paymentService).makePayment(1L, 625);
        }
    }

    // -------------------------------------------------------------------------
    // Seat reservation calculation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Seat reservation calculations")
    class SeatReservationCalculations {

        @Test
        @DisplayName("1 Adult is allocated 1 seat")
        void oneAdultGetsOneSeat() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1));
            verify(reservationService).reserveSeat(1L, 1);
        }

        @Test
        @DisplayName("Infants are not allocated a seat")
        void infantsNotAllocatedSeat() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1),
                    new TicketTypeRequest(Type.INFANT, 1));
            verify(reservationService).reserveSeat(1L, 1);
        }

        @Test
        @DisplayName("2 Adults + 3 Children + 1 Infant = 5 seats")
        void mixedPurchaseSeatsCalculatedCorrectly() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 2),
                    new TicketTypeRequest(Type.CHILD, 3),
                    new TicketTypeRequest(Type.INFANT, 1));
            verify(reservationService).reserveSeat(1L, 5);
        }
    }

    // -------------------------------------------------------------------------
    // Service delegation
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Service delegation")
    class ServiceDelegation {

        @Test
        @DisplayName("Neither service is called when the purchase request is invalid")
        void noServicesCalledOnInvalidRequest() {
            assertThrows(InvalidPurchaseException.class, () ->
                    service.purchaseTickets(1L,
                            new TicketTypeRequest(Type.CHILD, 1)));
            verifyNoInteractions(paymentService, reservationService);
        }

        @Test
        @DisplayName("Both services are called exactly once on a valid purchase")
        void bothServicesCalledOnceOnValidPurchase() {
            service.purchaseTickets(1L,
                    new TicketTypeRequest(Type.ADULT, 1));
            verify(paymentService, times(1)).makePayment(anyLong(), anyInt());
            verify(reservationService, times(1)).reserveSeat(anyLong(), anyInt());
        }

        @Test
        @DisplayName("The correct account ID is passed to both services")
        void correctAccountIdPassedToBothServices() {
            service.purchaseTickets(42L,
                    new TicketTypeRequest(Type.ADULT, 1));
            verify(paymentService).makePayment(eq(42L), anyInt());
            verify(reservationService).reserveSeat(eq(42L), anyInt());
        }
    }
}
