package uk.gov.dwp.uc.pairtest.service;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

/**
 * Handles all business logic for ticket purchase requests.
 *
 * Separating this logic from TicketServiceImpl keeps the entry point clean
 * and makes the business rules easier to test independently.
 *
 * Responsibilities:
 *   - Validate the account ID and all ticket requests
 *   - Calculate the correct total amount to charge
 *   - Calculate the correct number of seats to reserve
 *
 * Business rules applied:
 *   - Account ID must be greater than zero
 *   - At least one ticket must be requested
 *   - No more than 25 tickets per transaction
 *   - Child and Infant tickets require at least one Adult ticket
 *   - Infants cannot outnumber Adults (each Infant sits on an Adult's lap)
 *   - Infants are not charged and are not allocated a seat
 */
public class TicketValidationService {

    // Prices as defined in the business requirements
    static final int ADULT_PRICE = 25;
    static final int CHILD_PRICE = 15;
    static final int MAX_TICKETS = 25;

    /**
     * Validates the purchase request against all business rules.
     * Throws InvalidPurchaseException immediately if any rule is violated,
     * ensuring payment and seat reservation are never called on invalid requests.
     *
     * @param accountId  the account ID making the purchase
     * @param requests   the array of ticket requests to validate
     * @throws InvalidPurchaseException if the request is invalid for any reason
     */
    public void validate(Long accountId, TicketTypeRequest[] requests) {

        // Account ID must be a positive integer as per the business assumptions
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException(
                    "Account ID must be greater than 0. Received: " + accountId);
        }

        // At least one ticket request must be present
        if (requests == null || requests.length == 0) {
            throw new InvalidPurchaseException(
                    "At least one ticket request must be provided");
        }

        // Individual requests must not be null and quantities must not be negative
        for (TicketTypeRequest request : requests) {
            if (request == null) {
                throw new InvalidPurchaseException(
                        "Ticket request cannot be null");
            }
            if (request.getNoOfTickets() < 0) {
                throw new InvalidPurchaseException(
                        "Ticket quantity cannot be negative");
            }
        }

        int adults   = countByType(requests, Type.ADULT);
        int children = countByType(requests, Type.CHILD);
        int infants  = countByType(requests, Type.INFANT);
        int total    = adults + children + infants;

        // At least one ticket must be purchased
        if (total == 0) {
            throw new InvalidPurchaseException(
                    "At least one ticket must be purchased");
        }

        // Maximum of 25 tickets allowed per transaction
        if (total > MAX_TICKETS) {
            throw new InvalidPurchaseException(
                    "A maximum of " + MAX_TICKETS + " tickets can be purchased at a time. "
                    + "Requested: " + total);
        }

        // Child and Infant tickets cannot be purchased without at least one Adult
        if (adults == 0 && (children > 0 || infants > 0)) {
            throw new InvalidPurchaseException(
                    "Child and Infant tickets cannot be purchased without at least one Adult ticket");
        }

        // Each Infant must sit on an Adult's lap, so Infants cannot exceed Adults
        if (infants > adults) {
            throw new InvalidPurchaseException(
                    "Number of Infants (" + infants + ") cannot exceed number of Adults ("
                    + adults + "). Each Infant requires an Adult's lap to sit on");
        }
    }

    /**
     * Calculates the total cost of the purchase.
     * Adults are charged £25, Children £15, and Infants are free.
     *
     * @param requests  the validated ticket requests
     * @return total amount in pounds to charge
     */
    public int calculateTotalCost(TicketTypeRequest[] requests) {
        int adults   = countByType(requests, Type.ADULT);
        int children = countByType(requests, Type.CHILD);
        return (adults * ADULT_PRICE) + (children * CHILD_PRICE);
    }

    /**
     * Calculates the total number of seats to reserve.
     * Infants are not allocated a seat as they sit on an Adult's lap.
     *
     * @param requests  the validated ticket requests
     * @return total number of seats to reserve
     */
    public int calculateTotalSeats(TicketTypeRequest[] requests) {
        int adults   = countByType(requests, Type.ADULT);
        int children = countByType(requests, Type.CHILD);
        return adults + children;
    }

    // Counts the total number of tickets for a specific ticket type
    private int countByType(TicketTypeRequest[] requests, Type type) {
        int count = 0;
        for (TicketTypeRequest request : requests) {
            if (request.getTicketType() == type) {
                count += request.getNoOfTickets();
            }
        }
        return count;
    }
}
