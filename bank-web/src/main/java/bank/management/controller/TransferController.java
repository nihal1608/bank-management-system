package bank.management.controller;

import bank.management.service.BankService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransferController {

    @Autowired
    private BankService bankService;

    @GetMapping("/transfer")
    public String transferPage(HttpSession session, Model model) {
        String pin = (String) session.getAttribute("pin");
        if (pin == null) return "redirect:/login";
        model.addAttribute("balance", bankService.getBalance(pin));
        return "transfer";
    }

    @PostMapping("/transfer")
    public String transferSubmit(@RequestParam String receiverCard,
                                 @RequestParam int amount,
                                 HttpSession session,
                                 RedirectAttributes ra) {
        String pin = (String) session.getAttribute("pin");
        if (pin == null) return "redirect:/login";

        String result = bankService.transferMoney(pin, receiverCard, amount);

        switch (result) {
            case "SUCCESS" ->
                ra.addFlashAttribute("success", "₹" + amount + " transferred to card " + receiverCard + " successfully!");
            case "INSUFFICIENT_BALANCE" ->
                ra.addFlashAttribute("error", "Insufficient balance!");
            case "RECEIVER_NOT_FOUND" ->
                ra.addFlashAttribute("error", "Receiver card number not found!");
            case "SELF_TRANSFER" ->
                ra.addFlashAttribute("error", "Cannot transfer to your own account!");
        }
        return "redirect:/transfer";
    }
}
