import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Objects;
import java.util.Random;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    public class Block{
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

        void reset(){
            this.x = this.startX;
            this.y = this.startY;
            updateDirection(direction);
        }

    }
    private final int rowCount = 21;
    private final int colCount = 19;
    private final int tileSize = 32;
    private int boardWidth = colCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private final Image wallImage;
    private final Image blueGhostImage;
    private final Image redGhostImage;
    private final Image orangeGhostImage;
    private final Image pinkGhostImage;

    private final Image pacManUpImage;
    private final Image pacManDownImage;
    private final Image pacManRightImage;
    private final Image pacManLeftImage;

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block pacMan;

    Timer gameLoop;
    private final char[] directions = {'U', 'D', 'L', 'R'};
    private final Random random = new Random();
    int score = 0;
    int lives = 3;
    boolean gameOver = false;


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
    private final String[] tileMap = {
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
                else if (tileMapChar == 'p' || tileMapChar == 'o' || tileMapChar == 'r' || tileMapChar == 'b') {
                    Image ghostImg;
                    if (tileMapChar == 'p') ghostImg = pinkGhostImage;
                    else if (tileMapChar == 'o') ghostImg = orangeGhostImage;
                    else if (tileMapChar == 'r') ghostImg = redGhostImage;
                    else ghostImg = blueGhostImage;

                    Block ghost = new Block(x, y, tileSize, tileSize, ghostImg);

                    char startDir = directions[random.nextInt(4)];
                    ghost.updateDirection(startDir);

                    ghosts.add(ghost);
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
        //score
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        if(gameOver){
            g.drawString("Game Over: "+ score, tileSize/2, tileSize/2);
        }else{
            g.drawString("x "+ lives +"Score: "+ score, tileSize/2, tileSize/2);
        }
    }

    public void move(){
        // --- PacMan Movement ---
        pacMan.x += pacMan.velocityX;
        pacMan.y += pacMan.velocityY;

        for (Block wall : walls) {
            if (collision(pacMan, wall)) {
                pacMan.x -= pacMan.velocityX;
                pacMan.y -= pacMan.velocityY;
                break;
            }
        }
        for (Block ghost : ghosts) {
            if(collision(pacMan, ghost)){
                lives--;
                if(lives == 0){
                    gameOver = true;
                    return;
                }
                resetPositions();
            }
            if(ghost.y == tileSize*9 && ghost.direction != 'U' && ghost.direction != 'D'){
                ghost.updateDirection('U');
            }
            ghost.x+=ghost.velocityX;
            ghost.y+=ghost.velocityY;
            for (Block wall : walls) {
                if (collision(ghost, wall) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth || ghost.y <= 0 || ghost.y + ghost.height >= boardHeight) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                    break;
                }
            }
        }

        Block foodEaten = null;
        for(Block f : foods){
            if(collision(pacMan, f)){
                foodEaten = f;
                score += 10;
                break;
            }
        }
        foods.remove(foodEaten);
    }

    public boolean collision(Block a, Block b){
        return a.x < b.x + b.width && a.x + a.width > b.x && a.y < b.y + b.height && a.y + a.height > b.y;
    }

    public void resetPositions(){
        pacMan.reset();
        pacMan.velocityX = 0;
        pacMan.velocityY = 0;

        for(Block ghost : ghosts){
            ghost.reset();

            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();

        if(gameOver){
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {
        if(gameOver){
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            gameOver = false;
            gameLoop.start();
        }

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

        if(pacMan.direction == 'U'){
            pacMan.image = pacManUpImage;
        }
        else if(pacMan.direction == 'D'){
            pacMan.image = pacManDownImage;
        }
        else if(pacMan.direction == 'L'){
            pacMan.image = pacManLeftImage;
        }
        else if(pacMan.direction == 'R'){
            pacMan.image = pacManRightImage;
        }
    }
}
