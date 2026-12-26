package bank.management.controller;

import bank.management.service.BankService;
import bank.management.SessionLogin;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BankService bankService;

    @Value("${admin.pin}")
    private String adminPin;

    // ── ADMIN LOGIN ───────────────────────────────────────────

    @GetMapping("/login")
    public String adminLoginPage(HttpSession session) {
        if (Boolean.TRUE.equals(session.getAttribute("isAdmin")))
            return "redirect:/admin";
        return "admin-login";
    }

    @PostMapping("/login")
    public String adminLoginSubmit(@RequestParam String pin,
                                   HttpSession session,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   Model model) {
        if (pin.equals(adminPin)) {
            SessionLogin.signIn("admin", "ADMIN", request, response);
            session.setAttribute("isAdmin", true);
            return "redirect:/admin";
        }
        model.addAttribute("error", "Invalid Admin PIN!");
        return "admin-login";
    }

    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    // ── ADMIN DASHBOARD ───────────────────────────────────────

    @GetMapping
    public String adminDashboard(HttpSession session, Model model) {
        // Block if not admin
        if (!Boolean.TRUE.equals(session.getAttribute("isAdmin")))
            return "redirect:/admin/login";

        model.addAttribute("totalUsers",        bankService.getTotalUsers());
        model.addAttribute("totalTransactions", bankService.getTotalTransactions());
        model.addAttribute("totalDeposits",     bankService.getTotalDeposits());
        model.addAttribute("totalWithdrawals",  bankService.getTotalWithdrawals());
        model.addAttribute("users",             bankService.getAllUsers());
        model.addAttribute("transactions",      bankService.getAllTransactions());
        return "admin";
    }
}