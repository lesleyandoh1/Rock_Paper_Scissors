import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class RockPaperScissorsFrame extends JFrame {

    JPanel mainPnl, statsPnl, controlPnl, resultsPnl;
    JButton rockBtn, paperBtn, scissorsBtn, quitBtn;
    JTextArea resultsArea;
    JScrollPane scroller;
    JLabel playerWinsLbl, computerWinsLbl, tiesLbl;
    JTextField playerWinsFld, computerWinsFld, tiesFld;

    int playerWins = 0;
    int computerWins = 0;
    int ties = 0;
    Random rnd = new Random();

    ArrayList<String> playerMoves = new ArrayList<>();
    Strategy randomStrategy = new RandomStrategy();
    Strategy cheatStrategy = new CheatStrategy();
    Strategy lastUsedStrategy = new LastUsedStrategy();
    Strategy mostUsedStrategy = new MostUsedStrategy();
    Strategy leastUsedStrategy = new LeastUsedStrategy();

    public RockPaperScissorsFrame() {
        setTitle("Rock Paper Scissors Game!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int screenHeight = screenSize.height;
        int screenWidth = screenSize.width;
        setSize(screenWidth * 3 / 4, screenHeight * 3 / 4);
        setLocation(screenWidth / 8, screenHeight / 8);


        mainPnl = new JPanel();
        mainPnl.setLayout(new BorderLayout());

        createStatsPanel();
        mainPnl.add(statsPnl, BorderLayout.NORTH);

        createResultsPanel();
        mainPnl.add(resultsPnl, BorderLayout.CENTER);

        createControlPanel();
        mainPnl.add(controlPnl, BorderLayout.SOUTH);

        add(mainPnl);
    }

    private void createStatsPanel() {
        statsPnl = new JPanel();
        statsPnl.setLayout(new GridLayout(1, 3));
        statsPnl.setBorder(new TitledBorder("Game Stats"));

        playerWinsLbl = new JLabel("Player Wins:");
        computerWinsLbl = new JLabel("Computer Wins:");
        tiesLbl = new JLabel("Ties:");

        playerWinsFld = new JTextField("0", 5);
        computerWinsFld = new JTextField("0", 5);
        tiesFld = new JTextField("0", 5);

        playerWinsFld.setEditable(false);
        computerWinsFld.setEditable(false);
        tiesFld.setEditable(false);

        statsPnl.add(playerWinsLbl);
        statsPnl.add(playerWinsFld);
        statsPnl.add(computerWinsLbl);
        statsPnl.add(computerWinsFld);
        statsPnl.add(tiesLbl);
        statsPnl.add(tiesFld);

    }

    private void createResultsPanel() {
        resultsPnl = new JPanel();
        resultsArea = new JTextArea(20, 50);
        resultsArea.setEditable(false);
        scroller = new JScrollPane(resultsArea);
        resultsPnl.add(scroller);
    }

    private void createControlPanel() {
        controlPnl = new JPanel();
        controlPnl.setBorder(new TitledBorder("Controls"));
        ActionListener gameListener = (ActionEvent e) -> {
            String playerMove = e.getActionCommand();
            playRound(playerMove);
        };

        rockBtn = new JButton("Rock");
        rockBtn.setIcon(new ImageIcon(getClass().getResource("rock.png")));
        rockBtn.setActionCommand("R");
        rockBtn.addActionListener(gameListener);

        paperBtn = new JButton("Paper");
        paperBtn.setIcon(new ImageIcon(getClass().getResource("paper.png")));
        paperBtn.setActionCommand("P");
        paperBtn.addActionListener(gameListener);

        scissorsBtn = new JButton("Scissors");
        scissorsBtn.setIcon(new ImageIcon(getClass().getResource("scissors.png")));
        scissorsBtn.setActionCommand("S");
        scissorsBtn.addActionListener(gameListener);

        quitBtn = new JButton("Quit");
        quitBtn.setIcon(new ImageIcon(getClass().getResource("quit.png")));
        quitBtn.addActionListener(e -> System.exit(0));

        controlPnl.add(rockBtn);
        controlPnl.add(paperBtn);
        controlPnl.add(scissorsBtn);
        controlPnl.add(quitBtn);
    }

    private void playRound(String playerMove) {
        playerMoves.add(playerMove);
        int strategyRoll = rnd.nextInt(100) + 1;
        String computerMove;
        String strategyName;

        Strategy currentStrategy;
        if (strategyRoll <= 10) {
            currentStrategy = cheatStrategy;
            strategyName = "Cheat";
        } else if (strategyRoll <= 30) {
            currentStrategy = leastUsedStrategy;
            strategyName = "Least Used";
        } else if (strategyRoll <= 50) {
            currentStrategy = mostUsedStrategy;
            strategyName = "Most Used";
        } else if (strategyRoll <= 70) {
            currentStrategy = lastUsedStrategy;
            strategyName = "Last Used";
        } else {
            currentStrategy = randomStrategy;
            strategyName = "Random";
        }

        computerMove = currentStrategy.getMove(playerMove);
        String result;
        if (playerMove.equals(computerMove)) {
            ties++;
            result = "It's a tie!";
        } else if ((playerMove.equals("R") && computerMove.equals("S")) || (playerMove.equals("P") && computerMove.equals("R")) ||
                (playerMove.equals("S") && computerMove.equals("P"))) {
            playerWins++;
            result = getWinString(playerMove, computerMove) + " (Player Wins!)";
        } else {
            computerWins++;
            result = getWinString(computerMove, playerMove) + " (Computer Wins!)";
        }
        resultsArea.append(result + " [Computer used: " + strategyName + "]\n");
        updateStats();
    }

    private String getWinString(String winningMove, String losingMove) {
        if (winningMove.equals("R") && losingMove.equals("S")) return "Rock breaks Scissors";
        if (winningMove.equals("P") && losingMove.equals("R")) return "Paper covers Rock";
        if (winningMove.equals("S") && losingMove.equals("P")) return "Scissors cuts Paper";
        return ""; // Should not happen
    }

    private void updateStats() {
        playerWinsFld.setText(String.valueOf(playerWins));
        computerWinsFld.setText(String.valueOf(computerWins));
        tiesFld.setText(String.valueOf(ties));
    }

    private class LeastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (playerMoves.size() < 3) return new RandomStrategy().getMove(playerMove);

            int rCount = Collections.frequency(playerMoves, "R");
            int pCount = Collections.frequency(playerMoves, "P");
            int sCount = Collections.frequency(playerMoves, "S");

            String leastUsed;
            if (rCount <= pCount && rCount <= sCount) {
                leastUsed = "R";
            } else if (pCount <= rCount && pCount <= sCount) {
                leastUsed = "P";
            } else {
                leastUsed = "S";
            }
            return new CheatStrategy().getMove(leastUsed);

        }
    }

    private class MostUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (playerMoves.isEmpty()) return new RandomStrategy().getMove(playerMove);

            int rCount = Collections.frequency(playerMoves, "R");
            int pCount = Collections.frequency(playerMoves, "P");
            int sCount = Collections.frequency(playerMoves, "S");

            String mostUsed;
            if (rCount >= pCount && rCount >= sCount) {
                mostUsed = "R";
            } else if (pCount >= rCount && pCount >= sCount) {
                mostUsed = "P";
            } else {
                mostUsed = "S";
            }
            return new CheatStrategy().getMove(mostUsed);
        }
    }

    private class LastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (playerMoves.size() <= 1) {
                return new RandomStrategy().getMove(playerMove);
            }
            String lastMove = playerMoves.get(playerMoves.size() - 2);
            return new CheatStrategy().getMove(lastMove);
        }
    }
}