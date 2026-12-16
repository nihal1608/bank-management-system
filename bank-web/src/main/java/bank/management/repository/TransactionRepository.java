package bank.management.repository;

import bank.management.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByPin(String pin);
    List<Transaction> findTop5ByPinOrderByIdDesc(String pin);
}
