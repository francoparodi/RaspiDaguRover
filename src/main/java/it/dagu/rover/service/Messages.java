package it.dagu.rover.service;

import java.io.Serializable;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Named;

/** Notifications shown to the user by the PrimeFaces growl component. */
@Named
@SessionScoped
public class Messages implements Serializable {

    private static final long serialVersionUID = 1L;

    public void cockpitIsLocked() {
        send("Cockpit locked by another user, try later or unlock it as admin.");
    }

    public void userPasswordNotValid() {
        send("User or password not valid.");
    }

    public void userLoggedOut() {
        send("User logged out.");
    }

    public void adminForcedUnlock() {
        send("The administrator took over the cockpit.");
    }

    public void enginesOffTimeout() {
        send("No response from the cockpit, probably signal lost: engines stopped.");
    }

    private void send(String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("", text));
    }
}
