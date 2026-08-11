package service;

import entity.Cart;
import entity.User;
import java.time.LocalDateTime;
import java.util.List;
import repository.CartRepository;
import repository.UserRepository;

public class CartAdminService {

    private final CartRepository cartRepository
            = new CartRepository();
    private final UserRepository userRepository
            = new UserRepository();

    public List<Cart> all() {
        return cartRepository.findAllDetailed();
    }

    public Cart get(int cartID) {
        return cartRepository.findDetailed(cartID);
    }

    public void save(Integer cartID, int userID) {
        User user = userRepository.find(userID);
        if (user == null) {
            throw new IllegalArgumentException(
                    "Selected user does not exist."
            );
        }

        Cart existingForUser = cartRepository.findByUser(userID);
        if (existingForUser != null
                && (cartID == null
                || !existingForUser.getCartID().equals(cartID))) {

            throw new IllegalArgumentException(
                    "The selected user already has a cart."
            );
        }

        if (cartID == null) {
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setCreatedAt(LocalDateTime.now());
            cartRepository.create(cart);
            return;
        }

        Cart cart = cartRepository.find(cartID);
        if (cart == null) {
            throw new IllegalArgumentException(
                    "Cart does not exist."
            );
        }

        cart.setUser(user);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    public void delete(int cartID) {
        Cart cart = cartRepository.find(cartID);
        if (cart == null) {
            throw new IllegalArgumentException(
                    "Cart does not exist."
            );
        }

        cartRepository.deleteWithItems(cartID);
    }
}
