package pvz;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

/**
 * Clase base abstracta para todas las Plantas del juego.
 * Implementa la interfaz Entidad y define propiedades y métodos comunes.
 */
public abstract class Planta implements Entidad {
    protected int x, y;
    protected int ancho = 64; 
    protected int alto = 64;
    protected int salud = 50;
    protected long tiempoUltimoAtaque = System.currentTimeMillis();
    /** Intervalo de tiempo mínimo (en milisegundos) entre ataques o acciones especiales. */
    protected final long INTERVALO_ATAQUE;

    /**
     * Constructor de la clase Planta.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     * @param intervaloAtaque El intervalo de ataque o acción especial en milisegundos.
     */
    public Planta(int x, int y, long intervaloAtaque) {
        this.x = x;
        this.y = y;
        this.INTERVALO_ATAQUE = intervaloAtaque;
    }
    
    /**
     * Genera un proyectil si ha pasado el tiempo suficiente desde el último ataque.
     * @return Un objeto Proyectil o null si no se debe atacar en este momento.
     */
    public abstract Proyectil atacar();
    
    /**
     * Dibuja la planta.
     * @param g Objeto Graphics para dibujar.
     */
    public abstract void dibujar(Graphics g);

    /**
     * Actualiza el estado interno de la planta. 
     * Por defecto, no hace nada, pero las subclases pueden implementar lógica de animación o estado.
     */
    @Override
    public void actualizar() { }
    
    /**
     * Reduce la salud de la planta.
     * @param dano La cantidad de daño recibido.
     */
    public void recibirDano(int dano) { salud -= dano; }
    
    /**
     * Verifica si la planta ha sido destruida.
     * @return true si la salud es menor o igual a cero.
     */
    public boolean estaMuerta() { return salud <= 0; }
    
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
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

// --- SUBCLASES ---

/**
 * Planta que dispara proyectiles (guisantes).
 */
class Lanzaguisantes extends Planta {
    private final Image spriteSheet;
    private int frameActual = 0;
    private final int totalFrames = 12;
    private final int frameAncho = 64; 
    private final long frameDuration = 100;
    private long tiempoUltimoFrame = System.currentTimeMillis();

    /**
     * Constructor de Lanzaguisantes.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     * @param sheet Imagen del spritesheet para la animación.
     */
    public Lanzaguisantes(int x, int y, Image sheet) {
        super(x, y, 1000); // Intervalo de ataque: 1000ms
        this.spriteSheet = sheet;
        this.ancho = 64; 
        this.alto = 64;
    }
    
    /**
     * Avanza el frame de animación basado en `frameDuration`.
     */
    @Override
    public void actualizar() {
        if (System.currentTimeMillis() - tiempoUltimoFrame > frameDuration) {
            frameActual = (frameActual + 1) % totalFrames;
            tiempoUltimoFrame = System.currentTimeMillis();
        }
    }

    /**
     * Crea y devuelve un nuevo Proyectil si ha pasado el `INTERVALO_ATAQUE`.
     * @return Proyectil si puede atacar, o null.
     */
    @Override
    public Proyectil atacar() {
        if (System.currentTimeMillis() - tiempoUltimoAtaque > INTERVALO_ATAQUE) {
            tiempoUltimoAtaque = System.currentTimeMillis();
            // Posición ajustada para que el proyectil (15x15) salga centrado verticalmente
            return new Proyectil(x + 40, y + 24); 
        }
        return null;
    }

    /**
     * Dibuja el frame de animación actual del Lanzaguisantes.
     * @param g Objeto Graphics para dibujar.
     */
    @Override
    public void dibujar(Graphics g) {
        if (spriteSheet != null) {
            int srcX = frameActual * frameAncho;
            g.drawImage(spriteSheet, x, y, x + ancho, y + alto, 
                        srcX, 0, srcX + frameAncho, 64, null);
        } else {
            g.setColor(Color.GREEN);
            g.fillRect(x, y, ancho, alto);
        }
    }
}

/**
 * Planta que genera soles (moneda del juego).
 */
class Girasol extends Planta {
    private final Image imagen;
    private double escalaTiempo = 0;
    private boolean mostrandoSol = false;
    private long tiempoInicioMuestraSol = 0;

    /**
     * Constructor de Girasol.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     * @param img Imagen estática del Girasol.
     */
    public Girasol(int x, int y, Image img) {
        super(x, y, 5000); // Genera soles cada 5000ms
        this.imagen = img;
    }

    /**
     * Actualiza la animación de "pulsación" y maneja el estado visual de la generación de sol.
     */
    @Override
    public void actualizar() {
        escalaTiempo += 0.1;
        
        // La lógica de la generación del sol (aumento de soles) está en MotorDeJuego.tick()
        if (System.currentTimeMillis() - tiempoUltimoAtaque > INTERVALO_ATAQUE) {
            mostrandoSol = true;
            tiempoInicioMuestraSol = System.currentTimeMillis();
        }
        // Ocultar el indicador visual del sol después de 1 segundo
        if (mostrandoSol && System.currentTimeMillis() - tiempoInicioMuestraSol > 1000) {
            mostrandoSol = false;
        }
    }

    /**
     * El Girasol no dispara proyectiles, su acción es la generación de soles.
     * @return siempre null.
     */
    @Override
    public Proyectil atacar() { return null; } 

    /**
     * Dibuja el Girasol con una ligera animación de escala y, si corresponde, el sol generado.
     * @param g Objeto Graphics para dibujar.
     */
    @Override
    public void dibujar(Graphics g) {
        int variacion = (int)(Math.sin(escalaTiempo) * 3);
        int anchoD = ancho + variacion;
        int altoD = alto - variacion;
        
        if (imagen != null) {
            // Dibuja la imagen escalada y centrada
            g.drawImage(imagen, x + (ancho-anchoD)/2, y + (alto-altoD), anchoD, altoD, null);
        } else {
            g.setColor(Color.YELLOW);
            g.fillOval(x, y, ancho, alto);
        }
        
        if (mostrandoSol) {
            g.setColor(Color.YELLOW);
            g.fillOval(x + 10, y - 20, 30, 30);
        }
    }
}

/**
 * Planta con alta salud que actúa como barrera defensiva.
 */
class Nuez extends Planta {
    private final Image spriteSheet; 
    private int frameActual = 0;
    private final int totalFrames = 10; 
    private final int frameAncho = 64; 
    private final long frameDuration = 200; 
    private long tiempoUltimoFrame = System.currentTimeMillis();

    /**
     * Constructor de Nuez.
     * @param x Coordenada X inicial.
     * @param y Coordenada Y inicial.
     * @param sheet Imagen del spritesheet para la animación.
     */
    public Nuez(int x, int y, Image sheet) {
        super(x, y, 0); 
        this.salud = 700; // Alta salud
        this.spriteSheet = sheet;
    }
    
    /**
     * Lógica para avanzar el frame de animación de la Nuez.
     */
    @Override 
    public void actualizar() { 
        if (System.currentTimeMillis() - tiempoUltimoFrame > frameDuration) {
            frameActual = (frameActual + 1) % totalFrames;
            tiempoUltimoFrame = System.currentTimeMillis();
        }
    }

    /**
     * La Nuez es una planta defensiva, no ataca.
     * @return siempre null.
     */
    @Override public Proyectil atacar() { return null; }
    
    /**
     * Dibuja el frame de animación actual de la Nuez.
     * @param g Objeto Graphics para dibujar.
     */
    @Override
    public void dibujar(Graphics g) {
        if (spriteSheet != null) {
            int srcX = frameActual * frameAncho;
            g.drawImage(spriteSheet, x, y, x + ancho, y + alto, 
                        srcX, 0, srcX + frameAncho, alto, null);
        } else {
            // Fallback: Dibujar un óvalo si no carga la imagen
            g.setColor(new Color(139, 69, 19));
            g.fillOval(x, y, ancho, alto);
            g.setColor(Color.WHITE);
            g.drawOval(x, y, ancho, alto);
        }
    }
}