package bank.management.controller;

import bank.management.model.User;
import bank.management.service.BankService;
import bank.management.SessionLogin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private BankService bankService;

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String cardNumber,
                              @RequestParam String pin,
                              HttpSession session,
                              HttpServletRequest request,
                              HttpServletResponse response,
                              Model model) {
        Optional<User> user = bankService.login(cardNumber, pin);
        if (user.isPresent()) {
            SessionLogin.signIn(user.get().getCardNumber(), "USER", request, response);
            session.setAttribute("pin", user.get().getPin());
            session.setAttribute("cardNumber", user.get().getCardNumber());
            session.setAttribute("formno", user.get().getFormno());
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid Card Number or PIN");
        return "login";
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        String pin = (String) session.getAttribute("pin");
        if (pin == null) return "redirect:/login";
        String card = (String) session.getAttribute("cardNumber");
        // Mask card: show first 4 and last 4 digits only
        String masked = card.substring(0, 4) + "-XXXX-XXXX-" + card.substring(card.length() - 4);
        model.addAttribute("maskedCard", masked);
        model.addAttribute("balance", bankService.getBalance(pin));
        return "dashboard";
    }

    // ── LOGOUT ────────────────────────────────────────────────────────────────

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
