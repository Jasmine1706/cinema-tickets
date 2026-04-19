package thirdparty.paymentgateway;

public class TicketPaymentServiceImpl implements TicketPaymentService {
    @Override
    public void makePayment(long accountId, int totalAmountToPay) {
        System.out.println("  [PaymentService]     £" + totalAmountToPay
                + " charged to account " + accountId);
    }
}
