import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;
import javax.swing.*;


public class SpaceInvaders extends JPanel implements ActionListener, KeyListener {

    class Block {
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean vivo = true;
        boolean uso = false;


        Block(int x, int y, int width, int height, Image img) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    int tileSize = 32;
    int filas = 16;
    int columnas = 16;
    int AlturaPantalla = tileSize * columnas;
    int LarguraPantalla = tileSize * filas;
    int score = 0;
    boolean GameOver =  false;

    Image nave;
    Image alienVerde;
    Image alienRosa;
    Image alienAzul;
    ArrayList<Image> alienImgArray;

    int naveWidth = tileSize * 2;
    int naveHeight = tileSize;
    int naveX = tileSize * columnas / 2 - tileSize;
    int naveY = LarguraPantalla - tileSize * 2;

    int shipVelocityX = 5;

    Block ship;

    ArrayList<Block> alienArray;
    int alienWidth = (int) (tileSize * 1.2);
    int alienHeight = (int) (tileSize * 1.2);
    int alienX = tileSize * 2;
    int alienY = tileSize * 2;
    int alienVelocityX = 1;

    int alienRows = 5;
    int alienCols = 8;
    int alienCount = 0;


    // balas
    ArrayList<Block> ArrayBalas;
    int balaWidth = tileSize / 8;
    int balaHeight = tileSize / 2;
    int balaVelocityY = -10;


    Timer GameLoop;

    SpaceInvaders() {
        setPreferredSize(new Dimension(AlturaPantalla, LarguraPantalla));
        setBackground(Color.decode("#0A0E14"));


        nave = new ImageIcon(Objects.requireNonNull(getClass().getResource("/ProyectoSI/naveBlanca.png"))).getImage();
        alienVerde = new ImageIcon(Objects.requireNonNull(getClass().getResource("/ProyectoSI/AlienVerdeNeon.png"))).getImage();
        alienRosa = new ImageIcon(Objects.requireNonNull(getClass().getResource("/ProyectoSI/alienrosa.png"))).getImage();
        alienAzul = new ImageIcon(Objects.requireNonNull(getClass().getResource("/ProyectoSI/AlienAzulClaro.png"))).getImage();

        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienVerde);
        alienImgArray.add(alienRosa);
        alienImgArray.add(alienAzul);


        ship = new Block(naveX, naveY, naveWidth, naveHeight, nave);
        alienArray = new ArrayList<Block>();
        ArrayBalas = new ArrayList<Block>();

        crearAliens();

        GameLoop = new Timer(1000 / 60, this);
        GameLoop.start();

        addKeyListener(this);
        setFocusable(true);
        requestFocusInWindow();
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);

        for (int i = 0; i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.vivo) {
                g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
            }
        }

        // Bala
        g.setColor(Color.white);
        for (int i = 0; i < ArrayBalas.size(); i++) {
            Block bala = ArrayBalas.get(i);
            if (!bala.uso) {
                g.fillRect(bala.x, bala.y, bala.width, bala.height);
            }
        }

        // Letras
        g.setColor(Color.WHITE);
        g.setFont(new Font("Press Start 2P", Font.BOLD, 16));
        if (GameOver) {
            g.drawString("GAME OVER " + String.valueOf(score), 20, 20);
        }
        else {
            g.drawString(String.valueOf(score), 20, 20);
        }
    }

    // Método para los movimientos
    public void move() {
        for (int i = 0; i < alienArray.size(); i++) {
            Block alien = alienArray.get(i);
            if (alien.vivo) {
                alien.x += alienVelocityX;


            // Para que el alien rebote al llegar al borde
                if (alien.x + alien.width >= LarguraPantalla || alien.x <= 0) {
                    alienVelocityX *= -1;
                    alien.x += alienVelocityX * 2;

                    // Para que el alien baje
                    for (int j = 0; j < alienArray.size(); j++) {
                        alienArray.get(j).y += alienHeight;
                    }
                }

                if (alien.y >= ship.y) {
                    GameOver = true;
                    GameLoop.stop();

                    String nombre = JOptionPane.showInputDialog(
                            this,
                            "GAME OVER\nTu puntuación: " + score + " puntos.\n\nIntroduce tu nombre:"
                    );

                    if (nombre == null || nombre.trim().isEmpty()) {
                        nombre = "Anónimo";
                    }

                    BaseDatos.guardarPuntuacion(nombre.trim(), score);

                    return;

                }
            }
        }

        // Movimiento balas
        for (int i = 0; i < ArrayBalas.size(); i++) {
            Block bala = ArrayBalas.get(i);
            bala.y += balaVelocityY;

            // Cuando disparan al alien
            for (int j= 0; j < alienArray.size(); j++) {
                Block alien = alienArray.get(j);
                if (!bala.uso && alien.vivo && detectCollision(bala, alien)) {
                    bala.uso = true;
                    alien.vivo = false;
                    alienCount--;
                    score += 100;
                }
            }
        }

        // Uso de balas y su desaparición
        while (ArrayBalas.size() > 0 && (ArrayBalas.get(0).uso || ArrayBalas.get(0).y < 0)) {
            ArrayBalas.remove(0);
        }

        // Subida de nivel
        if (alienCount == 0) {
            score += alienCols * alienRows * 100;
            alienCols = Math.min(alienCols + 1, columnas/2 - 2);
            alienRows = Math.min(alienRows + 1, filas - 6);
            alienArray.clear();
            ArrayBalas.clear();
            crearAliens();
        }
    }

    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (GameOver) {
            GameLoop.stop();
        }
    }

    public void crearAliens() {
        Random random = new Random();
        for (int r = 0; r < alienRows; r++) {
            for (int c = 0; c < alienCols; c++) {
                int randomImgIndex = random.nextInt(alienImgArray.size());
                Block alien =  new Block(
                        alienX + c*alienWidth,
                        alienY + r*alienHeight,
                        alienWidth,
                        alienHeight,
                        alienImgArray.get(randomImgIndex)
                );
                alienArray.add(alien);
            }
        }
        alienCount = alienArray.size();
    }

public boolean detectCollision(Block a, Block b) {
         return a.x < b.x + b.width && // El extremo superior izquierdo de 'a' no alcanza el extremo superior derecho de 'b'
                 a.x + a.width > b.x && // El extremo superior derecho de 'a' pasa el extremo superior izquierdo de 'b'
                 a.y < b.y + b.height && // El extremo superior izquierdo de 'a' no alcanza el extremo inferior izquierdo de 'b'
                 a.y + a.height > b.y; // El extremo inferior izquierdo de 'a' pasa el extremo superior izquierdo de 'b'
    }

    @Override
    public void keyTyped(KeyEvent e) {


    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT && ship.x - shipVelocityX >= 0) {
        ship.x -= shipVelocityX;
    }
    else if (e.getKeyCode() == KeyEvent.VK_RIGHT && ship.x+ ship.width + shipVelocityX <= LarguraPantalla) {
        ship.x += shipVelocityX;
    }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            Block bala = new Block(ship.x + ship.width*15/32, ship.y, balaWidth, balaHeight, null);

            ArrayBalas.add(bala);
        }
    }

}
