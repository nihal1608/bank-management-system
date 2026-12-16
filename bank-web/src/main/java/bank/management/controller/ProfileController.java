package bank.management.controller;

import bank.management.model.*;
import bank.management.service.BankService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    @Autowired
    private BankService bankService;

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        String pin    = (String) session.getAttribute("pin");
        String formno = (String) session.getAttribute("formno");
        if (pin == null) return "redirect:/login";

        Signup      s1 = bankService.getSignupByFormno(formno);
        SignupTwo   s2 = bankService.getSignupTwoByFormno(formno);
        SignupThree s3 = bankService.getSignupThreeByFormno(formno);
        User        u  = bankService.getUserByPin(pin);

        model.addAttribute("s1", s1);
        model.addAttribute("s2", s2);
        model.addAttribute("s3", s3);
        model.addAttribute("cardNumber", u != null ? u.getCardNumber() : "N/A");
        model.addAttribute("balance", bankService.getBalance(pin));
        return "profile";
    }
}
