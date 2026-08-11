package dto;

/**
 * Result returned after processing a VNPay return/IPN callback.
 */
public final class VNPayCallbackResult {

    private final String responseCode;
    private final String message;
    private final boolean paymentSuccessful;
    private final boolean stateChanged;
    private final Integer orderID;
    private final String orderNumber;

    public VNPayCallbackResult(
            String responseCode,
            String message,
            boolean paymentSuccessful,
            boolean stateChanged,
            Integer orderID,
            String orderNumber) {

        this.responseCode = responseCode;
        this.message = message;
        this.paymentSuccessful = paymentSuccessful;
        this.stateChanged = stateChanged;
        this.orderID = orderID;
        this.orderNumber = orderNumber;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public String getMessage() {
        return message;
    }

    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    public boolean isStateChanged() {
        return stateChanged;
    }

    public Integer getOrderID() {
        return orderID;
    }

    public String getOrderNumber() {
        return orderNumber;
    }
}
