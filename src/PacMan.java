import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Objects;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    class Block{
        int x;
        int y;
        int width;
        int height;
        Image image;

        int startX;
        int startY;
        char direction = 'U';
        int velocityX = 0;
        int velocityY = 0;

        Block(int x, int y, int width, int height, Image image){
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.image = image;
            this.startX = x;
            this.startY = y;
        }

        void updateDirection(char direction){
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();
            this.x += velocityX;
            this.y += velocityY;
            for(Block wall : walls){
                if(collision(this, wall)){
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }

        }

        void updateVelocity(){
            switch (direction){
                case 'U':
                    velocityY = -tileSize/4;
                    velocityX = 0;
                    break;
                case 'D':
                    velocityY = tileSize/4;
                    velocityX = 0;
                    break;
                case 'L':
                    velocityY = 0;
                    velocityX = -tileSize/4;
                    break;
                case 'R':
                    velocityY = 0;
                    velocityX = tileSize/4;
                    break;
            }
        }

    }
    private final int rowCount = 21;
    private final int colCount = 19;
    private final int tileSize = 32;
    private int boardWidth = colCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image redGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;

    private Image pacManUpImage;
    private Image pacManDownImage;
    private Image pacManRightImage;
    private Image pacManLeftImage;

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block pacMan;

    Timer gameLoop;


    PacMan(){
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        //load images
        wallImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("wall.png"))).getImage();
        blueGhostImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("blueGhost.png"))).getImage();
        redGhostImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("redGhost.png"))).getImage();
        orangeGhostImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("orangeGhost.png"))).getImage();
        pinkGhostImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("pinkGhost.png"))).getImage();
        pacManUpImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("pacManUp.png"))).getImage();
        pacManDownImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("pacManDown.png"))).getImage();
        pacManRightImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("pacManRight.png"))).getImage();
        pacManLeftImage = new ImageIcon(Objects.requireNonNull(getClass().getResource("pacManLeft.png"))).getImage();

        loadMap();
        gameLoop = new Timer(50, this);
        gameLoop.start();
    }

    //X = wall, O = skip, P = pac man, ' ' = food
    //Ghosts: b = blue, o = orange, p = pink, r = red
    private String[] tileMap = {
            "XXXXXXXXXXXXXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "O       bpo       O",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X     P     X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
    };

    public void loadMap(){
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < colCount; j++) {
                String row = tileMap[i];
                char tileMapChar = row.charAt(j);
                int x = j * tileSize;
                int y = i * tileSize;
                if (tileMapChar == 'X') {
                    walls.add(new Block(x, y, tileSize, tileSize, wallImage));
                }
                else if (tileMapChar == 'p') {
                    ghosts.add(new Block(x, y, tileSize, tileSize, pinkGhostImage));
                }
                else if (tileMapChar == 'o') {
                    ghosts.add(new Block(x, y, tileSize, tileSize, orangeGhostImage));
                }
                else if (tileMapChar == 'r') {
                    ghosts.add(new Block(x, y, tileSize, tileSize, redGhostImage));
                }
                else if (tileMapChar == 'b') {
                    ghosts.add(new Block(x, y, tileSize, tileSize, blueGhostImage));
                }
                else if (tileMapChar == ' ') {
                    foods.add(new Block(x+14,y+14,4,4, null));
                }
                else if (tileMapChar == 'P') {
                    pacMan = new Block(x, y, tileSize, tileSize, pacManRightImage);
                }
            }
        }
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
        g.drawImage(pacMan.image,pacMan.x, pacMan.y, pacMan.width, pacMan.height,null);

        for(Block wall : walls){
            g.drawImage(wall.image,wall.x, wall.y, wall.width, wall.height,null);
        }
        for(Block ghost : ghosts){
            g.drawImage(ghost.image,ghost.x, ghost.y, ghost.width, ghost.height,null);
        }
        g.setColor(Color.WHITE);
        for(Block food : foods){
            g.fillRect(food.x, food.y, food.width, food.height);
        }
    }

    public void move(){
        pacMan.x += pacMan.velocityX;
        pacMan.y += pacMan.velocityY;

        for (Block wall : walls) {
            if (collision(pacMan, wall)) {
                pacMan.x -= pacMan.velocityX;
                pacMan.y -= pacMan.velocityY;
                break;
            }
        }
    }

    public boolean collision(Block a, Block b){
        return a.x < b.x + b.width && a.x + a.width > b.x && a.y < b.y + b.height && a.y + a.height > b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_LEFT){
            pacMan.updateDirection('L');
        }
        else if(e.getKeyCode() == KeyEvent.VK_RIGHT){
            pacMan.updateDirection('R');
        }
        else if(e.getKeyCode() == KeyEvent.VK_UP){
            pacMan.updateDirection('U');
        }
        else if(e.getKeyCode() == KeyEvent.VK_DOWN){
            pacMan.updateDirection('D');
        }
    }
}
