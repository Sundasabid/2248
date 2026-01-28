package controllers.game;

import Model.*;
import Model.powerups.ShuffleTwoPowerUp;
import controllers.SoundManager;
import java.util.ArrayList;
import java.util.List;

public class ShuffleTwoHandler {
    private final Repository repository;
    private final ShuffleTwoPowerUp shuffleTwoPowerUp;
    private final GameContext gameContext;
    private final List<int[]> selectedTiles = new ArrayList<>(2);

    public ShuffleTwoHandler(Repository repository,
                             ShuffleTwoPowerUp shuffleTwoPowerUp,
                             GameContext gameContext) {
        this.repository = repository;
        this.shuffleTwoPowerUp = shuffleTwoPowerUp;
        this.gameContext = gameContext;
    }

    public boolean onTileClicked(int row, int col) {
        SoundManager.click();

        Tile[][] grid = gameContext.gameBoard().getGrid();
        if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) {
            return false;
        }

        // Check if already selected
        for (int[] pos : selectedTiles) {
            if (pos[0] == row && pos[1] == col) return false;
        }

        selectedTiles.add(new int[]{row, col});

        // If 2 tiles selected, perform swap
        if (selectedTiles.size() == 2) {
            performSwap();
            return true;
        }
        return false;
    }

    private void performSwap() {
        int[][] positions = new int[2][2];
        positions[0] = selectedTiles.get(0);
        positions[1] = selectedTiles.get(1);

        repository.captureSnapshot();
        shuffleTwoPowerUp.activate(positions);
        clear();
    }

    public void clear() {
        selectedTiles.clear();
    }

    public boolean canActivate() {
        return shuffleTwoPowerUp.canActivate();
    }
}