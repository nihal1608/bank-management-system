package bank.management.controller;

import bank.management.service.BankService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class TransactionController {

    @Autowired
    private BankService bankService;

    private String getPin(HttpSession session) {
        return (String) session.getAttribute("pin");
    }

    // ── DEPOSIT ───────────────────────────────────────────────────────────────

    @GetMapping("/deposit")
    public String depositPage(HttpSession session) {
        if (getPin(session) == null) return "redirect:/login";
        return "deposit";
    }

    @PostMapping("/deposit")
    public String depositSubmit(@RequestParam int amount, HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        bankService.deposit(pin, amount);
        String card = (String) session.getAttribute("cardNumber");
        model.addAttribute("type",    "Deposit");
        model.addAttribute("amount",  amount);
        model.addAttribute("balance", bankService.getBalance(pin));
        model.addAttribute("card",    card);
        return "receipt";
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────────

    @GetMapping("/withdraw")
    public String withdrawPage(HttpSession session, Model model) {
        if (getPin(session) == null) return "redirect:/login";
        model.addAttribute("balance", bankService.getBalance(getPin(session)));
        return "withdraw";
    }

    @PostMapping("/withdraw")
    public String withdrawSubmit(@RequestParam int amount, HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        boolean success = bankService.withdraw(pin, amount);
        if (!success) {
            model.addAttribute("error",   "Insufficient balance!");
            model.addAttribute("balance", bankService.getBalance(pin));
            return "withdraw";
        }
        String card = (String) session.getAttribute("cardNumber");
        model.addAttribute("type",    "Withdrawal");
        model.addAttribute("amount",  amount);
        model.addAttribute("balance", bankService.getBalance(pin));
        model.addAttribute("card",    card);
        return "receipt";
    }

    // ── FAST CASH ─────────────────────────────────────────────────────────────

    @GetMapping("/fastcash")
    public String fastCashPage(HttpSession session, Model model) {
        if (getPin(session) == null) return "redirect:/login";
        model.addAttribute("balance", bankService.getBalance(getPin(session)));
        return "fastcash";
    }

    @PostMapping("/fastcash")
    public String fastCashSubmit(@RequestParam int amount, HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        boolean success = bankService.withdraw(pin, amount);
        if (!success) {
            model.addAttribute("error",   "Insufficient balance!");
            model.addAttribute("balance", bankService.getBalance(pin));
            return "fastcash";
        }
        String card = (String) session.getAttribute("cardNumber");
        model.addAttribute("type",    "Fast Cash Withdrawal");
        model.addAttribute("amount",  amount);
        model.addAttribute("balance", bankService.getBalance(pin));
        model.addAttribute("card",    card);
        return "receipt";
    }

    // ── BALANCE ───────────────────────────────────────────────────────────────

    @GetMapping("/balance")
    public String balancePage(HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        model.addAttribute("balance", bankService.getBalance(pin));
        return "balance";
    }

    // ── MINI STATEMENT ────────────────────────────────────────────────────────

    @GetMapping("/mini-statement")
    public String miniStatementPage(HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        model.addAttribute("transactions", bankService.getMiniStatement(pin));
        model.addAttribute("balance",      bankService.getBalance(pin));
        return "mini-statement";
    }

    // ── ALL TRANSACTIONS ──────────────────────────────────────────────────────

    @GetMapping("/transactions")
    public String allTransactions(HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        model.addAttribute("transactions", bankService.getAllTransactions(pin));
        model.addAttribute("balance",      bankService.getBalance(pin));
        return "transactions";
    }

    // ── PIN CHANGE ────────────────────────────────────────────────────────────

    @GetMapping("/change-pin")
    public String changePinPage(HttpSession session) {
        if (getPin(session) == null) return "redirect:/login";
        return "change-pin";
    }

    @PostMapping("/change-pin")
    public String changePinSubmit(@RequestParam String newPin,
                                  @RequestParam String confirmPin,
                                  HttpSession session, Model model) {
        String pin = getPin(session);
        if (pin == null) return "redirect:/login";
        if (!newPin.equals(confirmPin)) {
            model.addAttribute("error", "PINs do not match!");
            return "change-pin";
        }
        bankService.changePin(pin, newPin);
        session.setAttribute("pin", newPin);
        model.addAttribute("success", "PIN changed successfully!");
        return "change-pin";
    }
}
