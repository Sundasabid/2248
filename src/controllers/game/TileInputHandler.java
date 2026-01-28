package controllers.game;

import Model.*;
import controllers.SoundManager;

import java.util.ArrayList;

public class TileInputHandler {
    private final GameContext gameContext;
    private final MergeValidator mergeValidator;
    private final ArrayList<int[]> selectedCells = new ArrayList<>();
    private boolean isDragging = false;
    private InputMode inputMode = InputMode.MERGE;

    public TileInputHandler(GameContext gameContext, MergeValidator mergeValidator) {
        this.gameContext = gameContext;
        this.mergeValidator = mergeValidator;
    }

    public void onTilePressed(int row, int col, Runnable clearHighlights,
                              Runnable highlightCell) {
        selectedCells.clear();
        clearHighlights.run();
        SoundManager.click();
        selectedCells.add(new int[]{row, col});
        highlightCell.run();
    }

    public void startDragging() {
        isDragging = true;
    }

    public boolean tryAddCellWhileDragging(int row, int col,
                                           Runnable highlightCell) {
        if (!isDragging) return false;


        if (mergeValidator.canAddCell(selectedCells, row, col)) {
            SoundManager.select();
            selectedCells.add(new int[]{row, col});
            highlightCell.run();
            return true;
        }
        return false;
    }

    public void finishDragging() {
        isDragging = false;
    }

    public boolean isDragging() {
        return isDragging;
    }

    public ArrayList<int[]> getSelectedCells() {
        return new ArrayList<>(selectedCells);
    }

    public void clearSelection() {
        selectedCells.clear();
    }

    public InputMode getInputMode() {
        return inputMode;
    }

    public void setInputMode(InputMode mode) {
        this.inputMode = mode;
    }
}
