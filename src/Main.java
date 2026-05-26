import javax.management.BadAttributeValueExpException;
import javax.swing.*;

public class Main {


    public static void main(String[] args) {
        int filas = 16;
        int columnas = 16;
        int tilesize = 32;
        int AlturaPantalla = tilesize * columnas;
        int LarguraPantalla = tilesize * filas;

        JFrame frame = new JFrame("Space Invaders");
        frame.setVisible(true);
        frame.setSize(LarguraPantalla,  AlturaPantalla);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        SpaceInvaders spaceInvaders = new SpaceInvaders();
        frame.add(spaceInvaders);
        frame.pack();
        spaceInvaders.requestFocus();
        frame.setVisible(true);
    }
}