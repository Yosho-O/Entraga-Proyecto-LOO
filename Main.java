package pvz;

import java.awt.Frame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.BorderLayout;

/**
 * Clase principal que inicializa la ventana del juego y el bucle de juego.
 */
public class Main {
    
    /**
     * Punto de entrada de la aplicación.
     * @param args Argumentos de la línea de comandos (no se utilizan).
     */
    public static void main(String[] args) {
        Frame ventana = new Frame("ProyectoLoo");
        MotorDeJuego juego = new MotorDeJuego();

        ventana.setLayout(new BorderLayout());
        ventana.add(juego, BorderLayout.CENTER);
        
        // Tamaño ajustado de la ventana
        ventana.setSize(800, 630);
        ventana.setResizable(false);
        ventana.setVisible(true);
        
        // Listener para detener el hilo del juego al cerrar la ventana
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                juego.detener();
                System.exit(0);
            }
        });
        
        juego.iniciar();
    }
}