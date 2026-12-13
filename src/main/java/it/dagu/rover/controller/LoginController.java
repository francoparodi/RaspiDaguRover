package it.dagu.rover.controller;

import it.dagu.rover.model.UserLogged;
import it.dagu.rover.service.CockpitLock;
import it.dagu.rover.service.Configuration;
import it.dagu.rover.service.Messages;
import java.io.Serializable;
import java.util.logging.Logger;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

/** Backing bean of the login page. */
@Named
@SessionScoped
public class LoginController implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(LoginController.class.getName());

    private static final String COCKPIT_PAGE = "dagu?faces-redirect=true";
    private static final String LOGIN_PAGE = "login";

    @Inject private Configuration configuration;
    @Inject private CockpitLock cockpitLock;
    @Inject private Messages messages;
    @Inject private UserLogged userLogged;

    private String user;
    private String password;

    /**
     * Logs the user in if the credentials are valid and nobody else is driving. The administrator
     * can always enter, and take over the cockpit from the menu.
     *
     * @return the cockpit page, or {@code null} to stay on the login view (and show the message)
     */
    public String login() {
        String name = user == null ? "" : user.trim();
        boolean valid = configuration.authenticate(name, password);
        password = null;
        if (!valid) {
            LOG.info(() -> "failed login for '" + name + "'");
            messages.userPasswordNotValid();
            return null;
        }
        boolean admin = UserLogged.ADMIN.equals(name);
        if (!cockpitLock.acquire(name, false) && !admin) {
            messages.cockpitIsLocked();
            return null;
        }
        userLogged.signIn(name);
        LOG.info(() -> name + " logged in");
        return COCKPIT_PAGE;
    }

    public String logout() {
        cockpitLock.release(userLogged.getName());
        LOG.info(() -> userLogged.getName() + " logged out");
        userLogged.signOut();
        user = null;
        messages.userLoggedOut();
        return LOGIN_PAGE;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
