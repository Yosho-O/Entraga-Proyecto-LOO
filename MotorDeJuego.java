package pvz;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Clase principal que gestiona el bucle del juego (game loop), la lógica, 
 * las entidades y la interfaz gráfica.
 */
public class MotorDeJuego extends Canvas implements Runnable, MouseListener {
    
    private Thread juegoHilo;
    private boolean corriendo = false;
    
    private Image bufferImagen;
    private Graphics bufferGraficos;

    
    // Colecciones de Entidades activas en el juego
    private final ArrayList<Planta> plantas = new ArrayList<>();
    private final ArrayList<Zombie> zombies = new ArrayList<>();
    private final ArrayList<Proyectil> proyectiles = new ArrayList<>();
    
    // Configuración del tablero (Dimensiones basadas en el fondo)
    private final int ORIGEN_X = 160;
    private final int ORIGEN_Y = 246;
    private final int CELDA_ANCHO = 64;
    private final int CELDA_ALTO = 64;
    private final int COLS = 9;
    private final int FILAS = 5;
    
    /** Coordenadas Y de la esquina superior izquierda de los 5 carriles. */
    private final int[] CARRILES_Y = {246, 310, 374, 438, 502}; 
    
    // Imágenes de Entidades
    private Image zombieImg, guisanteImg, girasolImg, fondoImg, tableroImg, nuezImg; 
    // Imágenes de la Interfaz de Usuario (UI) para selección
    private Image uiLanzaguisantes, uiGirasol, uiNuez; 
    
    // Lógica Juego
    private final Random random = new Random();
    private long tiempoJuego = 0;
    private long ultimoZombie = 0;
    private final long TIEMPO_BASE_ZOMBIE = 10000; // Frecuencia base de aparición (en ms)
    private int soles = 100;
    private int plantaSeleccionada = 1; // 1: Lanzaguisantes, 2: Girasol, 3: Nuez
    /** Matriz para rastrear qué celdas del tablero están ocupadas por una planta. */
    private final boolean[][] ocupado = new boolean[FILAS][COLS];

    /**
     * Constructor de MotorDeJuego. 
     * Configura el listener del ratón y carga los recursos de imagen.
     */
    public MotorDeJuego() {
        addMouseListener(this);
        cargarRecursos();
    }
    
    /**
     * Carga todas las imágenes necesarias para el juego desde el classpath.
     */
    private void cargarRecursos() {
        try {
            zombieImg = ImageIO.read(getClass().getResourceAsStream("/pvz/zombie.png"));
            guisanteImg = ImageIO.read(getClass().getResourceAsStream("/pvz/lanzaguisantes.png"));
            girasolImg = ImageIO.read(getClass().getResourceAsStream("/pvz/girasol.gif"));
            fondoImg = ImageIO.read(getClass().getResourceAsStream("/pvz/fondo.png"));
            tableroImg = ImageIO.read(getClass().getResourceAsStream("/pvz/tablero.png"));
            nuezImg = ImageIO.read(getClass().getResourceAsStream("/pvz/nuez.png")); 
          
            uiLanzaguisantes = ImageIO.read(getClass().getResourceAsStream("/pvz/ui_lanzaguisantes.png"));
            uiGirasol = ImageIO.read(getClass().getResourceAsStream("/pvz/ui_girasol.png"));
            uiNuez = ImageIO.read(getClass().getResourceAsStream("/pvz/ui_nuez.png"));
            
            
            
        } catch (IOException | NullPointerException e) {
            System.out.println("Error: No se pudieron cargar los recursos de imagen. " + 
                               "Asegúrate de que los archivos estén en la carpeta 'pvz' del proyecto.");
        }
    }

    /**
     * Inicializa y comienza el hilo principal del juego.
     */
    public synchronized void iniciar() {
        juegoHilo = new Thread(this);
        corriendo = true;
        juegoHilo.start();
    }

    /**
     * Detiene el hilo del juego.
     */
    public synchronized void detener() {
        corriendo = false;
        try { juegoHilo.join(); } catch (InterruptedException e) {}
    }
    
    /**
     * Sobreescribe el método update para forzar un repintado que usa doble buffering.
     * @param g Objeto Graphics.
     */
    @Override
    public void update(Graphics g) {
        paint(g); 
    }
    
    /**
     * El bucle principal del juego. 
     * Implementa un bucle de juego basado en un tiempo fijo de 60 FPS (aproximadamente).
     */
    @Override
    public void run() {
        long ultimo = System.nanoTime();
        double ns = 1000000000 / 60.0;
        double delta = 0;

        while (corriendo) {
            long ahora = System.nanoTime();
            delta += (ahora - ultimo) / ns;
            ultimo = ahora;
            while (delta >= 1) {
                tick();
                delta--;
            }
            repaint(); // Llama a paint()
            try { Thread.sleep(2); } catch (Exception e) {}
        }
    }

    /**
     * Lógica de actualización de todos los elementos del juego (un "tick").
     * Contiene la generación de enemigos, la actualización de entidades, colisiones y limpieza.
     */
    private void tick() {
        tiempoJuego++;
        
        // 1. Genera Zombies (la frecuencia aumenta a medida que avanza el juego)
        long frecuencia = Math.max(1000, TIEMPO_BASE_ZOMBIE - (tiempoJuego / 5));
        if (System.currentTimeMillis() - ultimoZombie > frecuencia) {
            int carril = random.nextInt(FILAS);
            
            zombies.add(new Zombie(800, CARRILES_Y[carril], zombieImg)); 
            ultimoZombie = System.currentTimeMillis();
        }
        
        // 2. Actualizar Entidades
        for(Zombie z : zombies) z.actualizar();
        for(Planta p : plantas) p.actualizar();
        for(Proyectil pr : proyectiles) pr.actualizar();
        
        // 3. Lógica Plantas (ataque y generación de soles)
        for(Planta p : plantas) {
            Proyectil bala = p.atacar(); 
            if (bala != null) proyectiles.add(bala);
             
            // Generación de soles para Girasoles
            if (p instanceof Girasol) {
                // Se utiliza tiempoUltimoAtaque e INTERVALO_ATAQUE como temporizador de generación
                if (System.currentTimeMillis() - p.tiempoUltimoAtaque > p.INTERVALO_ATAQUE) {
                    soles += 25;
                    p.tiempoUltimoAtaque = System.currentTimeMillis();
                }
            }
        }
        
        // 4. Colisiones Proyectiles vs Zombies
        Iterator<Proyectil> itP = proyectiles.iterator();
        while(itP.hasNext()) {
            Proyectil bala = itP.next();
            Iterator<Zombie> itZ = zombies.iterator();
            boolean impacto = false;
            while(itZ.hasNext()) {
                Zombie z = itZ.next();
                if (bala.colisionaCon(z)) {
                    z.recibirDano(bala.getDano());
                    impacto = true;
                    break;
                }
            }
            if(impacto) itP.remove(); // Elimina el proyectil después del impacto
        }
        
        // 5. Daño a plantas y Lógica de Game Over
        for(Zombie z : zombies) {
            // Game Over si un zombi llega al borde izquierdo
            if (z.getX() < 20) {
                System.out.println("GAME OVER");
                System.exit(0);
            }
            // Colisión y ataque con plantas
            boolean estaComiendo = false;
            for(Planta p : plantas) {
                if(z.colisionaCon(p)) {
                    p.recibirDano(1); // Daño constante a la planta
                    estaComiendo = true;
                }
            }
            z.setComiendo(estaComiendo); // Detiene el zombi si está comiendo
        }
        
        // 6. Limpieza de Entidades Muertas/Inactivas
        zombies.removeIf(Zombie::estaMuerto);
        proyectiles.removeIf(p -> !p.estaActivo() || p.getX() > 800);
        
        // Limpieza de Plantas Muertas y liberación de la celda ocupada
        Iterator<Planta> itPl = plantas.iterator();
        while(itPl.hasNext()) {
            Planta p = itPl.next();
            if(p.estaMuerta()) {
                // Cálculo para liberar el espacio de la cuadrícula
                int offsetX = (CELDA_ANCHO - p.getAncho()) / 2;
                int offsetY = (CELDA_ALTO - p.getAlto()) / 2;
                
                int col = (p.getX() - offsetX - ORIGEN_X) / CELDA_ANCHO;
                int fil = (p.getY() - offsetY - ORIGEN_Y) / CELDA_ALTO;
                
                if (col >= 0 && col < COLS && fil >= 0 && fil < FILAS) ocupado[fil][col] = false;
                itPl.remove();
            }
        }
    }

    /**
     * Método de pintado que utiliza doble buffering para evitar parpadeos.
     * @param g Objeto Graphics que se pasa al Canvas.
     */
    @Override
    public void paint(Graphics g) {
        // 1. Inicializar el Buffer
        if (bufferImagen == null) {
            bufferImagen = this.createImage(getWidth(), getHeight());
            if (bufferImagen == null) return;
            bufferGraficos = bufferImagen.getGraphics();
        }
        
        // Implementacion de 2D graphics
        Graphics2D g2d = (Graphics2D) bufferGraficos; 
        
        // 2. Dibujar todo en el Buffer (g2d)
        
        // 2.1 Fondo 
        if(fondoImg != null) g2d.drawImage(fondoImg, 0, 0, getWidth(), getHeight(), null);
        else { g2d.setColor(Color.BLACK); g2d.fillRect(0,0,getWidth(),getHeight()); }
        
        // 2.2 Tablero de Juego
        if(tableroImg != null) g2d.drawImage(tableroImg, ORIGEN_X, ORIGEN_Y, 576, 320, null);
        
        // 2.3 Entidades (Plantas, Zombies, Proyectiles)
        for(Planta p : plantas) p.dibujar(g2d);
        for(Zombie z : zombies) z.dibujar(g2d);
        for(Proyectil pr : proyectiles) pr.dibujar(g2d);
        
        // 2.4 UI
        
        final int ICON_W = 80;
        final int ICON_H = 64;
        final int UI_Y = 0; 
        
     // Posición de los iconos del ui
        int x1 = 150; 
        int x2 = x1 + ICON_W + 10; 
        int x3 = x2 + ICON_W + 10; 
        
        //Base del ui
        g2d.setColor(new Color(0,0,0,150));
        g2d.fillRect(0, 0, getWidth(), ICON_H); 
        
        // Dibujar los iconos de planta
        if (uiLanzaguisantes != null) g2d.drawImage(uiLanzaguisantes, x1, UI_Y, ICON_W, ICON_H, null);
        if (uiGirasol != null) g2d.drawImage(uiGirasol, x2, UI_Y, ICON_W, ICON_H, null);
        if (uiNuez != null) g2d.drawImage(uiNuez, x3, UI_Y, ICON_W, ICON_H, null);
        
        // Dibujar Contador Soles
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("SOLES: " + soles, 20, 28);
        

        // Resaltado de la selección actual
        g2d.setColor(Color.YELLOW);
        g2d.setStroke(new BasicStroke(3)); 
        int selX = (plantaSeleccionada == 1) ? x1 : (plantaSeleccionada == 2) ? x2 : x3;
        g2d.drawRect(selX, UI_Y, ICON_W, ICON_H); 
        g2d.setStroke(new BasicStroke(1)); 

        // 3. Copiar el Buffer completo a la pantalla (g)
        g.drawImage(bufferImagen, 0, 0, null);
    }

    /**
     * Maneja los clics del ratón para la selección de UI y la plantación de plantas.
     * @param e Evento del ratón.
     */
    @Override
    public void mouseClicked(MouseEvent e) {
        
        final int ICON_W = 80;
        final int ICON_H = 64;
        final int UI_Y = 0;
        
        int x1 = 150;
        int x2 = x1 + ICON_W + 10; 
        int x3 = x2 + ICON_W + 10;
        
        // 1. Seleccion de Planta en la UI
        if (e.getY() >= UI_Y && e.getY() < UI_Y + ICON_H) {
            
            if(e.getX() >= x1 && e.getX() < x1 + ICON_W) {
                plantaSeleccionada = 1; // Lanzaguisantes
                return;
            }
            if(e.getX() >= x2 && e.getX() < x2 + ICON_W) {
                plantaSeleccionada = 2; // Girasol
                return;
            }
            if(e.getX() >= x3 && e.getX() < x3 + ICON_W) {
                plantaSeleccionada = 3; // Nuez
                return;
            }
            return; 
        }
        
        // 2. Plantar en la cuadrícula
        int col = (e.getX() - ORIGEN_X) / CELDA_ANCHO;
        int fila = (e.getY() - ORIGEN_Y) / CELDA_ALTO;
        
        // Verificar límites y si la celda está vacía
        if (col >= 0 && col < COLS && fila >= 0 && fila < FILAS && !ocupado[fila][col]) {
            
            int celdaX = ORIGEN_X + col * CELDA_ANCHO; 
            int celdaY = ORIGEN_Y + fila * CELDA_ALTO;
            
            Planta p = null;
            int costo = 0;
            
            if (plantaSeleccionada == 1 && soles >= 100) {
                p = new Lanzaguisantes(celdaX, celdaY, guisanteImg);
                costo = 100;
            } else if (plantaSeleccionada == 2 && soles >= 50) {
                p = new Girasol(celdaX, celdaY, girasolImg);
                costo = 50;
            } else if (plantaSeleccionada == 3 && soles >= 50) {
                p = new Nuez(celdaX, celdaY, nuezImg);
                costo = 50;
            }
            
            if (p != null) {
                //Pone el sprite donde se supone que va (esto fue una coreccion)
                int offsetX = (CELDA_ANCHO - p.getAncho()) / 2;
                int offsetY = (CELDA_ALTO - p.getAlto()) / 2;
                
                p.x += offsetX;
                p.y += offsetY;
                
                plantas.add(p);
                soles -= costo;
                ocupado[fila][col] = true;
            }
        }
    }
    
    @Override public void mousePressed(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}