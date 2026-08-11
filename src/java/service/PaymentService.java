package service;

import entity.Payment;
import java.util.List;
import repository.PaymentRepository;

public class PaymentService {

    private final PaymentRepository repository
            = new PaymentRepository();

    public List<Payment> all() {
        return repository.findAllDetailed();
    }

    public Payment get(int id) {
        return repository.find(id);
    }

    public void save(Payment payment) {
        if (payment.getPaymentID() == null) {
            repository.create(payment);
        } else {
            repository.save(payment);
        }
    }

    public void delete(int id) {
        repository.delete(id);
    }
}
