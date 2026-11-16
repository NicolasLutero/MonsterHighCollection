package collection.servidor.presentation;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginControllerTest {

    private final LoginController controller = new LoginController();

    @Test
    void acceptsOnlyAdminCredentialsAndStoresAuthenticationInSession() {
        MockHttpServletRequest request = new MockHttpServletRequest();

        String view = controller.autenticar(
                "admin", "admin", request, new ExtendedModelMap());

        assertEquals("redirect:/crud/boneca", view);
        assertTrue(Boolean.TRUE.equals(
                request.getSession(false).getAttribute(LoginController.SESSION_ATTRIBUTE)));
    }

    @Test
    void rejectsWrongCredentialsWithoutCreatingSession() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.autenticar("admin", "wrong", request, model);

        assertEquals("login", view);
        assertEquals("Usuário ou senha inválidos.", model.get("erro"));
        assertNull(request.getSession(false));
    }

    @Test
    void loginRedirectsAuthenticatedUsersAndLogoutInvalidatesSession() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(LoginController.SESSION_ATTRIBUTE, true);

        assertEquals("redirect:/crud/boneca", controller.paginaLogin(session));
        assertEquals("redirect:/login", controller.logout(session));
        assertTrue(session.isInvalid());
    }

    @Test
    void interceptorRequiresAuthenticatedSessionForCrudRoutes() throws Exception {
        CrudAuthenticationInterceptor interceptor = new CrudAuthenticationInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals("/login", response.getRedirectedUrl());

        HttpSession session = request.getSession(true);
        session.setAttribute(LoginController.SESSION_ATTRIBUTE, true);
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }
}
