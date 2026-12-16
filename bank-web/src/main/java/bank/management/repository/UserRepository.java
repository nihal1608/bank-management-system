package bank.management.repository;

import bank.management.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByCardNumberAndPin(String cardNumber, String pin);
    Optional<User> findByPin(String pin);
    Optional<User> findByCardNumber(String cardNumber);
}