// Counts down and sends the user back to the login page when the session is
// not authorised (the cockpit page then shows only the "Redirecting" form).
window.addEventListener("load", function () {
  var count = document.getElementById("count");
  if (!count) {
    return;
  }
  var seconds = 3;
  function tick() {
    if (seconds > 0) {
      count.textContent = seconds--;
      setTimeout(tick, 1000);
    } else {
      location.href = "login.jsf?faces-redirect=true";
    }
  }
  tick();
});
