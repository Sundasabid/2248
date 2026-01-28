package Model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class FileHandling {

    public static void saveGame(GameContext context) {

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter("2048.txt"))) {

            writer.println("Diamonds: " + context.player().getDiamonds());
            writer.println("Best Tile: " + context.player().getBestTile());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
