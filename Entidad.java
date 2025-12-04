package pvz;

import java.awt.Graphics;

/**
 * Interfaz fundamental para cualquier objeto dentro del juego (Plantas, Zombis, Proyectiles).
 * Define el comportamiento esencial de las entidades, como su ciclo de vida y propiedades físicas.
 */
public interface Entidad {
    
    /**
     * Actualiza el estado de la entidad en cada ciclo del juego (tick).
     */
    void actualizar();
    
    /**
     * Dibuja la representación gráfica de la entidad.
     * @param g Objeto Graphics donde se debe dibujar la entidad.
     */
    void dibujar(Graphics g);
    
    /**
     * Obtiene la coordenada X de la esquina superior izquierda de la entidad.
     * @return Coordenada X.
     */
    int getX();
    
    /**
     * Obtiene la coordenada Y de la esquina superior izquierda de la entidad.
     * @return Coordenada Y.
     */
    int getY();
    
    /**
     * Obtiene el ancho del área de colisión de la entidad.
     * @return Ancho en píxeles.
     */
    int getAncho();
    
    /**
     * Obtiene el alto del área de colisión de la entidad.
     * @return Alto en píxeles.
     */
    int getAlto();
    
    /**
     * Verifica si esta entidad está colisionando con otra entidad (detección de colisión rectangular).
     * @param otra La otra entidad con la que se verifica la colisión.
     * @return true si hay colisión, false en caso contrario.
     */
    boolean colisionaCon(Entidad otra);
}