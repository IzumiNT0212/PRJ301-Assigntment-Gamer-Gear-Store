package service;

import entity.OrderDetail;
import java.util.List;
import repository.OrderDetailRepository;

public class OrderDetailService {

    private final OrderDetailRepository repository
            = new OrderDetailRepository();

    public List<OrderDetail> all() {
        return repository.findAllDetailed();
    }

    public OrderDetail get(int id) {
        return repository.findDetailed(id);
    }

    public void save(OrderDetail detail) {
        Integer previousOrderID = null;

        if (detail.getOrderDetailID() != null) {
            OrderDetail stored = repository.findDetailed(
                    detail.getOrderDetailID()
            );

            if (stored != null && stored.getOrder() != null) {
                previousOrderID = stored.getOrder().getOrderID();
            }

            repository.save(detail);
        } else {
            repository.create(detail);
        }

        int currentOrderID = detail.getOrder().getOrderID();
        repository.recalculateOrder(currentOrderID);

        if (previousOrderID != null
                && previousOrderID.intValue() != currentOrderID) {
            repository.recalculateOrder(previousOrderID);
        }
    }

    public void delete(int id) {
        OrderDetail detail = repository.findDetailed(id);
        if (detail == null) {
            throw new IllegalArgumentException(
                    "Order detail does not exist."
            );
        }

        int orderID = detail.getOrder().getOrderID();
        repository.delete(id);
        repository.recalculateOrder(orderID);
    }
}
