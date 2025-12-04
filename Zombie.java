package pvz;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

/**
 * Representa la entidad enemiga principal del juego.
 */
public class Zombie implements Entidad {
    private double x, y; // Usamos double para movimiento suave
    private final int ancho = 48; // Ancho del área de colisión/sprite visible
    private final int alto = 64; // Alto del área de colisión/sprite visible
    private int salud = 100;
    private final double velocidad = 0.4; 
    private boolean comiendo = false; // Indica si el zombi está atacando una planta
    
    // Animación
    private final Image spriteSheet;
    private int frameActual = 0;
    private final int totalFrames = 10; 
    private final int frameAncho = 64; // El ancho de un frame en el spritesheet de 64x64
    private final long frameDuration = 100; 
    private long tiempoUltimoFrame = System.currentTimeMillis();
    
    /**
     * Constructor de Zombie.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     * @param zombieSheet Imagen del spritesheet para la animación.
     */
    public Zombie(int x, int y, Image zombieSheet) {
        this.x = x;
        this.y = y;
        this.spriteSheet = zombieSheet;
    }

    /**
     * Actualiza el estado del zombi: movimiento (si no está comiendo) y animación.
     */
    @Override
    public void actualizar() {
        if (salud > 0) {
            // Moverse solo si no está comiendo
            if (!comiendo) {
                x -= velocidad;
            }
            
            // Lógica de avance de frame de animación
            if (System.currentTimeMillis() - tiempoUltimoFrame > frameDuration) {
                frameActual = (frameActual + 1) % totalFrames;
                tiempoUltimoFrame = System.currentTimeMillis();
            }
        }
    }

    /**
     * Dibuja el frame de animación actual del zombi y su barra de vida.
     * @param g Objeto Graphics para dibujar.
     */
    @Override
    public void dibujar(Graphics g) {
        // Offset para centrar el sprite de 48px de ancho dentro de una celda de 64px
        int offsetX = (64 - ancho) / 2; // (64 - 48) / 2 = 8
        
        int destX = (int)x + offsetX;
        int destY = (int)y; 

        if (spriteSheet != null) {
            int srcX = frameActual * frameAncho;
            
            g.drawImage(spriteSheet, 
                        destX, destY,              // Destino X, Y
                        destX + ancho, destY + alto, // Destino Ancho, Alto (48x64)
                        srcX, 0,                   // Origen X, Y
                        srcX + frameAncho, alto,   // Origen Ancho, Alto (64x64)
                        null);
        } else {
            g.setColor(Color.RED);
            g.fillRect(destX, destY, ancho, alto);
        }
        
        // Barra de vida (arriba del zombi)
        g.setColor(Color.RED);
        g.fillRect(destX, destY - 8, (int)(ancho * (salud / 100.0)), 4);
    }
    
    /**
     * Establece si el zombi debe detenerse para "comer" una planta.
     * @param comiendo true si está colisionando con una planta.
     */
    public void setComiendo(boolean comiendo) { this.comiendo = comiendo; }
    
    /**
     * Reduce la salud del zombi.
     * @param dano La cantidad de daño recibido.
     */
    public void recibirDano(int dano) { salud -= dano; }
    
    /**
     * Verifica si el zombi ha sido derrotado.
     * @return true si la salud es menor o igual a cero.
     */
    public boolean estaMuerto() { return salud <= 0; }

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
               getY() + otra.getAlto() > otra.getY();
    }
}