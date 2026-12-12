package it.dagu.rover.model;

import java.io.Serializable;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

/** The user of the current HTTP session; the password is never kept in the session. */
@Named
@SessionScoped
public class UserLogged implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ADMIN = "admin";

    private String name = "";
    private boolean authorized;

    public void signIn(String name) {
        this.name = name;
        this.authorized = true;
    }

    public void signOut() {
        this.name = "";
        this.authorized = false;
    }

    public boolean isAdmin() {
        return authorized && ADMIN.equals(name);
    }

    public String getName() {
        return name;
    }

    public boolean getAuthorized() {
        return authorized;
    }
}
