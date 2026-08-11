package service;

import entity.Review;
import java.util.List;
import repository.ReviewRepository;

public class ReviewService {

    private final ReviewRepository repository
            = new ReviewRepository();

    public List<Review> all() {
        return repository.findAllDetailed();
    }

    public Review get(int reviewID) {
        return repository.find(reviewID);
    }

    public Review findByUserProductOrder(
            int userID,
            int productID,
            int orderID) {

        return repository.findByUserProductOrder(
                userID,
                productID,
                orderID
        );
    }

    public List<Review> byOrderAndUser(
            int orderID,
            int userID) {

        return repository.findByOrderAndUser(
                orderID,
                userID
        );
    }

    public void save(Review review) {
        if (review == null) {
            throw new IllegalArgumentException(
                    "Review data is required."
            );
        }

        if (review.getReviewID() == null) {
            repository.create(review);
        } else {
            repository.save(review);
        }
    }

    public void delete(int reviewID) {
        repository.delete(reviewID);
    }
}
