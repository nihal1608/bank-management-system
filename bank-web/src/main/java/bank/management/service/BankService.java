package bank.management.service;

import bank.management.model.*;
import bank.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class BankService {

    @Autowired private UserRepository userRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private SignupRepository signupRepository;
    @Autowired private SignupTwoRepository signupTwoRepository;
    @Autowired private SignupThreeRepository signupThreeRepository;

    // ── AUTH ──────────────────────────────────────────────────────────────────

    public Optional<User> login(String cardNumber, String pin) {
        return userRepository.findByCardNumberAndPin(cardNumber, pin);
    }

    // ── BALANCE ───────────────────────────────────────────────────────────────

    public int getBalance(String pin) {
        List<Transaction> transactions = transactionRepository.findByPin(pin);
        int balance = 0;
        for (Transaction t : transactions) {
            if ("Deposit".equalsIgnoreCase(t.getType())) {
                balance += Integer.parseInt(t.getAmount());
            } else {
                balance -= Integer.parseInt(t.getAmount());
            }
        }
        return balance;
    }

    // ── DEPOSIT ───────────────────────────────────────────────────────────────

    public void deposit(String pin, int amount) {
        requirePositive(amount);
        Transaction t = new Transaction();
        t.setPin(pin);
        t.setDate(currentDate());
        t.setType("Deposit");
        t.setAmount(String.valueOf(amount));
        transactionRepository.save(t);
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────────

    public boolean withdraw(String pin, int amount) {
        requirePositive(amount);
        if (getBalance(pin) < amount) return false;
        Transaction t = new Transaction();
        t.setPin(pin);
        t.setDate(currentDate());
        t.setType("Withdrawl");
        t.setAmount(String.valueOf(amount));
        transactionRepository.save(t);
        return true;
    }

    // ── MINI STATEMENT ────────────────────────────────────────────────────────

    public List<Transaction> getMiniStatement(String pin) {
        return transactionRepository.findTop5ByPinOrderByIdDesc(pin);
    }

    public List<Transaction> getAllTransactions(String pin) {
        return transactionRepository.findByPin(pin);
    }

    // ── PIN CHANGE ────────────────────────────────────────────────────────────

    @Transactional
    public void changePin(String oldPin, String newPin) {
        // Update login table
        userRepository.findByPin(oldPin).ifPresent(u -> {
            u.setPin(newPin);
            userRepository.save(u);
        });
        // Update bank transactions
        List<Transaction> txns = transactionRepository.findByPin(oldPin);
        txns.forEach(t -> {
            t.setPin(newPin);
            transactionRepository.save(t);
        });
        // Update signupthree
        signupThreeRepository.findAll().stream()
                .filter(s -> oldPin.equals(s.getPin()))
                .forEach(s -> {
                    s.setPin(newPin);
                    signupThreeRepository.save(s);
                });
    }

    // ── SIGNUP ────────────────────────────────────────────────────────────────

    public String saveSignup(Signup signup) {
        Random ran = new Random();
        long num = Math.abs((ran.nextLong() % 9000L) + 1000L);
        String formno = " " + num;
        signup.setFormno(formno);
        signupRepository.save(signup);
        return formno;
    }

    public void saveSignupTwo(SignupTwo signupTwo) {
        signupTwoRepository.save(signupTwo);
    }

    public String saveSignupThree(SignupThree signupThree, String formno) {
        Random ran = new Random();
        String cardno = String.valueOf(Math.abs((ran.nextLong() % 90000000L) + 1409963000000000L));
        String pin = String.valueOf(Math.abs((ran.nextLong() % 9000L) + 1000L));

        signupThree.setFormno(formno);
        signupThree.setCardno(cardno);
        signupThree.setPin(pin);
        signupThreeRepository.save(signupThree);

        // Create login record
        User user = new User();
        user.setFormno(formno);
        user.setCardNumber(cardno);
        user.setPin(pin);
        userRepository.save(user);

        return cardno + "|" + pin;
    }

    // ── PROFILE ───────────────────────────────────────────────────────────────

    public Signup getSignupByFormno(String formno) {
        return signupRepository.findById(formno).orElse(null);
    }

    public SignupTwo getSignupTwoByFormno(String formno) {
        return signupTwoRepository.findById(formno).orElse(null);
    }

    public SignupThree getSignupThreeByFormno(String formno) {
        return signupThreeRepository.findById(formno).orElse(null);
    }

    public User getUserByPin(String pin) {
        return userRepository.findByPin(pin).orElse(null);
    }

    // ── TRANSFER ──────────────────────────────────────────────────────────────

    @Transactional
    public String transferMoney(String senderPin, String receiverCard, int amount) {
        requirePositive(amount);
        // Check sender balance
        if (getBalance(senderPin) < amount) return "INSUFFICIENT_BALANCE";

        // Find receiver
        Optional<User> receiver = userRepository.findByCardNumber(receiverCard);
        if (receiver.isEmpty()) return "RECEIVER_NOT_FOUND";

        // Check not sending to self
        User sender = userRepository.findByPin(senderPin).orElse(null);
        if (sender != null && sender.getCardNumber().equals(receiverCard)) return "SELF_TRANSFER";

        String date = currentDate();

        // Debit sender
        Transaction debit = new Transaction();
        debit.setPin(senderPin);
        debit.setDate(date);
        debit.setType("Transfer Out");
        debit.setAmount(String.valueOf(amount));
        transactionRepository.save(debit);

        // Credit receiver
        Transaction credit = new Transaction();
        credit.setPin(receiver.get().getPin());
        credit.setDate(date);
        credit.setType("Transfer In");
        credit.setAmount(String.valueOf(amount));
        transactionRepository.save(credit);

        return "SUCCESS";
    }

    // ── ADMIN ─────────────────────────────────────────────────────────────────

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public int getTotalDeposits() {
        return transactionRepository.findAll().stream()
                .filter(t -> "Deposit".equalsIgnoreCase(t.getType()) || "Transfer In".equalsIgnoreCase(t.getType()))
                .mapToInt(t -> Integer.parseInt(t.getAmount()))
                .sum();
    }

    public int getTotalWithdrawals() {
        return transactionRepository.findAll().stream()
                .filter(t -> "Withdrawl".equalsIgnoreCase(t.getType()) || "Transfer Out".equalsIgnoreCase(t.getType()))
                .mapToInt(t -> Integer.parseInt(t.getAmount()))
                .sum();
    }

    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getTotalTransactions() {
        return transactionRepository.count();
    }

    // ── HELPER ────────────────────────────────────────────────────────────────

    private void requirePositive(int amount) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be more than zero");
        }
    }

    private String currentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
