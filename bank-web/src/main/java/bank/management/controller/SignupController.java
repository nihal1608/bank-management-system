package bank.management.controller;

import bank.management.model.*;
import bank.management.service.BankService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/signup")
public class SignupController {

    @Autowired
    private BankService bankService;

    // ── PAGE 1 ────────────────────────────────────────────────────────────────

    @GetMapping
    public String signupPage(Model model) {
        model.addAttribute("signup", new Signup());
        return "signup1";
    }

    @PostMapping("/step1")
    public String signupStep1(@ModelAttribute Signup signup,
                              HttpSession session) {
        String formno = bankService.saveSignup(signup);
        session.setAttribute("formno", formno);
        return "redirect:/signup/step2";
    }

    // ── PAGE 2 ────────────────────────────────────────────────────────────────

    @GetMapping("/step2")
    public String signupStep2Page(HttpSession session, Model model) {
        if (session.getAttribute("formno") == null) return "redirect:/signup";
        model.addAttribute("signupTwo", new SignupTwo());
        return "signup2";
    }

    @PostMapping("/step2")
    public String signupStep2(@ModelAttribute SignupTwo signupTwo,
                              HttpSession session) {
        String formno = (String) session.getAttribute("formno");
        signupTwo.setFormno(formno);
        bankService.saveSignupTwo(signupTwo);
        return "redirect:/signup/step3";
    }

    // ── PAGE 3 ────────────────────────────────────────────────────────────────

    @GetMapping("/step3")
    public String signupStep3Page(HttpSession session, Model model) {
        if (session.getAttribute("formno") == null) return "redirect:/signup";
        model.addAttribute("signupThree", new SignupThree());
        return "signup3";
    }

    @PostMapping("/step3")
    public String signupStep3(@ModelAttribute SignupThree signupThree,
                              HttpSession session,
                              RedirectAttributes ra) {
        String formno = (String) session.getAttribute("formno");
        String result = bankService.saveSignupThree(signupThree, formno);
        String[] parts = result.split("\\|");
        ra.addFlashAttribute("cardNumber", parts[0]);
        ra.addFlashAttribute("generatedPin", parts[1]);
        session.removeAttribute("formno");
        return "redirect:/signup/success";
    }

    @GetMapping("/success")
    public String signupSuccess() {
        return "signup-success";
    }
}
