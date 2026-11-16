package collection.servidor.presentation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    public static final String SESSION_ATTRIBUTE = "crudAuthenticated";

    @GetMapping("/login")
    public String paginaLogin(HttpSession session) {
        return estaAutenticado(session) ? "redirect:/crud/boneca" : "login";
    }

    @PostMapping("/login")
    public String autenticar(
            @RequestParam String usuario,
            @RequestParam String senha,
            HttpServletRequest request,
            Model model) {
        if (!"admin".equals(usuario) || !"admin".equals(senha)) {
            model.addAttribute("erro", "Usuário ou senha inválidos.");
            return "login";
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        request.getSession(true).setAttribute(SESSION_ATTRIBUTE, true);
        return "redirect:/crud/boneca";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }

    private boolean estaAutenticado(HttpSession session) {
        return session != null && Boolean.TRUE.equals(session.getAttribute(SESSION_ATTRIBUTE));
    }
}
