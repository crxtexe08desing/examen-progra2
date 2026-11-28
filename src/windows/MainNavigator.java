package windows;

import javax.swing.JFrame;

public class MainNavigator {

    private JFrame currentWindow;

    public MainNavigator() {
        showLogin();
    }

    public void showLogin() {
        JFrame next = new LoginWindow(this);
        closeCurrentWindow();
        currentWindow = next;
    }

    public void showGrades() {
        JFrame next = new GradesWindow();
        closeCurrentWindow();
        currentWindow = next;
    }

    public void setAction(String actionRoute) {
        // POR QUE NO SE USA == PARA COMPARAR STRING:
        // En Java, == compara REFERENCIAS (si ambos son el MISMO objeto en
        // memoria), no el CONTENIDO del texto. Dos String con las mismas letras
        // pueden ser objetos distintos (por ejemplo, si vienen de un getText(),
        // de una concatenacion o de new String(...)), y entonces
        // actionRoute == "grades" da false aunque el texto sea igual.
        // Con literales a veces "funciona" gracias al string pool, lo que lo
        // vuelve un error intermitente y dificil de detectar.
        // equals() compara el contenido. Ademas, poner el literal primero
        // ("grades".equals(x)) evita un NullPointerException si x es null.
        if ("login".equals(actionRoute)) {
            showLogin();
        } else if ("grades".equals(actionRoute)) {
            showGrades();
        }
    }

    /** Cierra la ventana anterior para no dejar ventanas abiertas al navegar. */
    private void closeCurrentWindow() {
        if (currentWindow != null) {
            currentWindow.dispose();
        }
    }
}
