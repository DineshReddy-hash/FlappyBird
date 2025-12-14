import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.nio.channels.Pipe;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;


public class FlappyBird extends JPanel implements ActionListener, KeyListener {


    int boardWidth=360;
    int boardHeight=640;
    //images
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottom;

    //Bird
    int birdx = boardWidth/8;
    int birdv = boardHeight/2;
    int birdWidth = 34;
    int birdHeight =24;

    class Bird{
        int x=birdx;
        int y = birdv;
        int width = birdWidth;
        int height = birdHeight;
        Image img ;

        Bird(Image img)
        {
            this.img=img;
        }

    }
    //pipes
    int pipeX =boardWidth;
    int pipeY = 0;
    int pipeWidth =64;
    int pipeHeight=512;

    class Pipe{
        int x=pipeX;
        int y=pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;
        Pipe(Image img)
        {
            this.img=img;
        }
    }

    //game logic
    Bird bird;
    int velocityX=-4;//move pipe to the left speed (simulates bird moving right)
    int velocityY=0;//move bird up and down
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameLoop;
    Timer placePipesTimer;

    boolean gameOver= false;

    double score=0;

    FlappyBird()
    {
        setPreferredSize(new Dimension(boardWidth,boardHeight));
       // setBackground(Color.blue);
        setFocusable(true);
        addKeyListener(this);

        //Load Image
        backgroundImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("./FlappyBackGround.png"))).getImage();
        birdImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("./FlappyBird.png"))).getImage();
        topPipeImg = new ImageIcon(Objects.requireNonNull(getClass().getResource("FlappyPipe.png"))).getImage();
        bottom = new ImageIcon(Objects.requireNonNull(getClass().getResource("FlappyPipe1.png"))).getImage();
        //bird
        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        //place pipes timer
        placePipesTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
        placePipesTimer.start();

        //game timer
        gameLoop = new Timer(1000/60,this);//1000/60=16.6
        gameLoop.start();
    }

    public void placePipes()
    {
        //(0-1)*pipeHeight/2->(0,256)
        //128
        //0-128-(0-256)-->pipeHeight/4->3/4pipeHeight

        int randomPipeY=(int)(pipeY-pipeHeight/4-Math.random()*(pipeHeight/2));
        int openingSpace = boardHeight/4;//->
        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y=randomPipeY;
        pipes.add(topPipe);

        //for bottom pipe
        Pipe bottomPipe = new Pipe(bottom);
        bottomPipe.y= topPipe.y+pipeHeight+openingSpace;
        pipes.add(bottomPipe);
    }

    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        draw(g);
    }
    public void draw(Graphics g)
    {
       // System.out.println("draw");//if you wont keep the timer the draw will print two times

        g.drawImage(backgroundImg,0,0,boardWidth,boardHeight,null);
        //bird
        g.drawImage(bird.img,bird.x,bird.y,bird.width,bird.height,null);

        //pipes
        for(int i=0;i<pipes.size();i++)
        {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img,pipe.x,pipe.y,pipe.width,pipe.height,null);
        }

        //score
        g.setColor(Color.white);
        g.setFont(new Font("Arial",Font.PLAIN,32));
        if(gameOver)
        {
            g.drawString("Game Over:"+String.valueOf((int) score),10,35);
        }
        else {
            g.drawString(String.valueOf((int) score),10,35);
        }

    }

    public void move()
    {
        //bird
        velocityY+=gravity;
        bird.y+=velocityY;
        bird.y = Math.max(bird.y,0);

        //pipes
        for (int i=0;i<pipes.size();i++)
        {
            Pipe pipe = pipes.get(i);
            pipe.x+=velocityX;

            if(!pipe.passed && bird.x > pipe.x + pipe.width)
            {
                pipe.passed = true;
                score+=0.5;
            }

            if(collision(bird,pipe))
            {
                gameOver=true;
            }
        }
        //game
        if(bird.y>boardHeight)
        {
            gameOver=true;
        }

    }

    public boolean collision(Bird a,Pipe b)
    {
        return a.x<b.x + b.width &&     // a's top left corner does not reach b's top right corner
                a.x+a.width > b.x &&    //a's top right corner passes b's top left corner
                a.y<b.y + b.height &&   //a's top left corner doesn't reach b's bottom left corner
                a.y + a.height > b.y ;  //a's bottom left corner passes b's top left corner
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();;
        repaint();
        if(gameOver)
        {
            placePipesTimer.stop();
            gameLoop.stop();
        }
    }


    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode()==KeyEvent.VK_SPACE)
        {
            velocityY+=-9;
            if(gameOver)
            {
                //restart the game by resetting the conditions
                bird.y=birdv;
                velocityY=0;
                pipes.clear();
                score =0;
                gameOver=false;
                gameLoop.start();
                placePipesTimer.start();
            }
        }
    }
    @Override
    public void keyTyped(KeyEvent e) {
    }
    @Override
    public void keyReleased(KeyEvent e) {
    }
}
