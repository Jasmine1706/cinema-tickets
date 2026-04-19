package uk.gov.dwp.uc.pairtest.domain;

/**
 * Immutable value object representing a request for a specific number
 * of tickets of a given type.
 *
 * Immutability is enforced by:
 *   - Declaring the class as final (cannot be subclassed)
 *   - All fields are private and final (set once at construction)
 *   - No setter methods are provided
 *
 * This satisfies the constraint that TicketTypeRequest SHOULD be immutable.
 */
public final class TicketTypeRequest {

    private final Type ticketType;
    private final int noOfTickets;

    public TicketTypeRequest(Type ticketType, int noOfTickets) {
        if (ticketType == null) {
            throw new IllegalArgumentException("Ticket type must not be null");
        }
        this.ticketType = ticketType;
        this.noOfTickets = noOfTickets;
    }

    public Type getTicketType() {
        return ticketType;
    }

    public int getNoOfTickets() {
        return noOfTickets;
    }

    /**
     * The three supported ticket types and their pricing rules:
     *
     * ADULT  = £25 per ticket, allocated a seat
     * CHILD  = £15 per ticket, allocated a seat, must be with an Adult
     * INFANT = £0  per ticket, no seat — sits on an Adult's lap
     */
    public enum Type {
        ADULT, CHILD, INFANT
    }
}
