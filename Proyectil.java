package pvz;

import java.awt.Color;
import java.awt.Graphics;

/**
 * Representa un proyectil disparado por una Planta (ej. Guisante).
 */
public class Proyectil implements Entidad {
    private double x, y;
    private final int ancho = 15;
    private final int alto = 15;
    private final int dano = 20;
    private final double velocidad = 6.0;
    private boolean activo = true;
    
    /**
     * Constructor de Proyectil.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     */
    public Proyectil(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Mueve el proyectil hacia la derecha. Se desactiva si sale de la pantalla.
     */
    @Override
    public void actualizar() {
        if (activo) {
            x += velocidad;
            if (x > 800) activo = false; // El proyectil sale por el borde derecho
        }
    }

    /**
     * Dibuja el proyectil (como un círculo cian).
     * @param g Objeto Graphics para dibujar.
     */
    @Override
    public void dibujar(Graphics g) {
        if (activo) {
            g.setColor(Color.CYAN); 
            g.fillOval((int)x, (int)y, ancho, alto);
            g.setColor(Color.WHITE);
            g.drawOval((int)x, (int)y, ancho, alto);
        }
    }
    
    /**
     * Obtiene la cantidad de daño que inflige el proyectil.
     * @return El daño.
     */
    public int getDano() { return dano; }
    
    /**
     * Verifica si el proyectil está activo y debe ser procesado.
     * @return true si está activo.
     */
    public boolean estaActivo() { return activo; }
    
    /**
     * Desactiva el proyectil, generalmente después de una colisión.
     */
    public void desactivar() { activo = false; }

    @Override public int getX() { return (int)x; }
    @Override public int getY() { return (int)y; }
    @Override public int getAncho() { return ancho; }
    @Override public int getAlto() { return alto; }
    
    /**
     * Implementación de la detección de colisión rectangular.
     * @param otra La entidad con la que se verifica la colisión.
     * @return true si hay solapamiento de áreas.
     */
    @Override
    public boolean colisionaCon(Entidad otra) {
        return getX() < otra.getX() + otra.getAncho() &&
               getX() + getAncho() > otra.getX() &&
               getY() < otra.getY() + otra.getAlto() &&
               getY() + getAlto() > otra.getY();
    }
}