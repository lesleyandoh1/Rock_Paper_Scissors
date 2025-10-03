import java.util.Random;

public class RandomStrategy implements Strategy {
    private Random rnd = new Random();


    @Override
    public String getMove(String playerMove) {
        int move = rnd.nextInt(3);
        switch (move) {
            case 0:
                return "R";
            case 1:
                return "P";
            default:
                return "S";
        }
    }
}
