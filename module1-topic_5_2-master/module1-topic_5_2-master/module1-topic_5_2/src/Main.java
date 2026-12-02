import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Random;
import java.util.Scanner;
public class Main {
    private static int sizeBoard = 5;
    private static int step = 0;
    private static Person person;
    private static int castleX;
    private static int castleY;
    private static String[][] board;
    private static Monster[] monsters;
    private static int kitX;
    private static int kitY;
    private static boolean isKitPickedUp = false; // Подобрана ли аптечка
    private static final String FIRST_AID_KIT = "💊"; // Иконка аптечки
    private static int personX;
    private static int personY;
    private static int personLives;
    private static volatile int lastKeyCode = -1;
    public static void main(String[] args) {
        String castle = "\uD83C\uDFF0"; // 🏰
        person = new Person(sizeBoard);
        personX = person.getX();
        personY = person.getY();
        Random random = new Random();
        castleX = 1 + random.nextInt(sizeBoard);
        castleY = 1;
        if (castleX == personX && castleY == personY) {
            castleX = (castleX % sizeBoard) + 1;
        }
        board = new String[sizeBoard][sizeBoard];
        for (int y = 1; y <= sizeBoard; y++) {
            for (int x = 1; x <= sizeBoard; x++) {
                board[y - 1][x - 1] = "  ";
            }
        }
        int countMonster = sizeBoard * sizeBoard - sizeBoard - 1;
        monsters = new Monster[countMonster];
        int count = 0;
        while (count < countMonster) {
            Monster monster;
            if (random.nextBoolean()) {
                monster = new Monster(sizeBoard);
            } else {
                monster = new BigMonster(sizeBoard);
            }
            int row = monster.getY() - 1;
            int column = monster.getX() - 1;
            boolean isCastle = (monster.getX() == castleX && monster.getY() == castleY);
            boolean isPlayer = (monster.getX() == personX && monster.getY() == personY);
            if (board[row][column].equals("  ") && !isCastle && !isPlayer) {
                board[row][column] = monster.getImage();
                monsters[count] = monster;
                count++;
            }
        }
        while (true) {
            kitX = 1 + random.nextInt(sizeBoard);
            kitY = 1 + random.nextInt(sizeBoard);
            boolean isCastle = (kitX == castleX && kitY == castleY);
            boolean isPlayer = (kitX == personX && kitY == personY);

            if (board[kitY - 1][kitX - 1].equals("  ") && !isCastle && !isPlayer) {
                board[kitY - 1][kitX - 1] = FIRST_AID_KIT;
                break;
            }
        }
        board[castleY - 1][castleX - 1] = castle;
        System.out.println("Привет! Ты готов начать играть в игру? (Напиши: ДА или НЕТ)");
        Scanner scanner = new Scanner(System.in);
        String answer = scanner.nextLine().trim().toUpperCase();
        System.out.println("Ваш ответ:\t" + answer);
        switch (answer) {
            case "ДА":
                System.out.println("Выбери сложность игры (от 1 до 5):");
                int difficultGame = scanner.nextInt();
                System.out.println("Выбранная сложность:\t" + difficultGame);
                personLives = 10 - difficultGame;
                initKeyWindow();
                System.out.println("\nℹ️ УПРАВЛЕНИЕ: Используйте английские клавиши W, A, S, D на клавиатуре.");
                System.out.println("⚠️ ВАЖНО: Кликните мышкой на маленькое появившееся окошко \"Контроллер\", чтобы клавиши срабатывали!\n");
                while (true) {
                    String standingOn = board[personY - 1][personX - 1];
                    board[personY - 1][personX - 1] = person.getImage();
                    outputBoard(board, personLives, step);
                    if (personLives <= 0) {
                        System.out.println("💀 Игра окончена! Вы погибли.");
                        break;
                    }
                    if (personX == castleX && personY == castleY) {
                        System.out.println("🏆 Ура! Вы успешно добрались до замка за " + step + " шагов!");
                        break;
                    }
                    while (lastKeyCode == -1) {
                        try {
                            Thread.sleep(50);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    int currentKey = lastKeyCode;
                    lastKeyCode = -1;
                    if (personX == castleX && personY == castleY) {
                        board[personY - 1][personX - 1] = castle;
                    } else if (personX == kitX && personY == kitY && !isKitPickedUp) {
                        board[personY - 1][personX - 1] = "  ";
                    } else {
                        board[personY - 1][personX - 1] = standingOn;
                    }
                    boolean validMove = false;
                    if (currentKey == KeyEvent.VK_W && personY > 1) {
                        personY--;
                        validMove = true;
                    } else if (currentKey == KeyEvent.VK_S && personY < sizeBoard) {
                        personY++;
                        validMove = true;
                    } else if (currentKey == KeyEvent.VK_A && personX > 1) {
                        personX--;
                        validMove = true;
                    } else if (currentKey == KeyEvent.VK_D && personX < sizeBoard) {
                        personX++;
                        validMove = true;
                    }
                    if (validMove) {
                        step++;
                        if (!isKitPickedUp && personX == kitX && personY == kitY) {
                            personLives += 2;
                            isKitPickedUp = true;
                            System.out.println("\n💊 Ура! Вы подобрали аптечку и восстановили +2 жизни!");
                        }
                        for (int i = 0; i < monsters.length; i++) {
                            if (monsters[i] != null && personX == monsters[i].getX() && personY == monsters[i].getY()) {
                                int damage = 1;
                                if (monsters[i].getImage().contains("👹")) {
                                    damage = 2;
                                }
                                personLives -= damage;
                                System.out.println("\n💥 Бам! Нападение монстра " + monsters[i].getImage() + "! Потеряно жизней: " + damage);
                                board[monsters[i].getY() - 1][monsters[i].getX() - 1] = "  ";
                                monsters[i] = null;
                                break;
                            }
                        }
                    }
                }
                break;
            case "НЕТ":
                System.out.println("Жаль, возвращайся позже!");
                break;

            default:
                System.out.println("Неизвестная команда. Перезапустите игру.");
                break;
        }
        scanner.close();
        System.exit(0);
    }
    private static void initKeyWindow() {
        JFrame frame = new JFrame("Контроллер");
        frame.setSize(200, 100);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JLabel label = new JLabel(" Нажимайте WASD здесь", SwingConstants.CENTER);
        frame.add(label);
        frame.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            @Override
            public void keyPressed(KeyEvent e) {
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_A ||
                        keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_D) {
                    lastKeyCode = keyCode;
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {}
        });
        frame.setVisible(true);
        frame.requestFocus();
    }
    public static void outputBoard(String[][] board, int lives, int steps) {
        System.out.println("\n=======================");
        System.out.print("Жизни: ");
        if (lives > 5) {
            System.out.print("❤️ x" + lives);
        } else {
            for (int i = 0; i < lives; i++) System.out.print("❤️ ");
        }
        if (lives <= 0) System.out.print("💀");
        System.out.println(" | Шаги: " + steps);
        System.out.println("-----------------------");

        for (int y = 0; y < board.length; y++) {
            System.out.print("| ");
            for (int x = 0; x < board[y].length; x++) {
                System.out.print(board[y][x] + " | ");
            }
            System.out.println("\n-----------------------");
        }
    }
}