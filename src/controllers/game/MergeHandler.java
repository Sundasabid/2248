package controllers.game;

import Model.*;
import controllers.SoundManager;
import java.util.ArrayList;

public class MergeHandler {
    private final Repository repository;
    private final MergeLogic mergeLogic;
    private final GameEnd gameEnd;

    public MergeHandler(Repository repository, MergeLogic mergeLogic, GameEnd gameEnd) {
        this.repository = repository;
        this.mergeLogic = mergeLogic;
        this.gameEnd = gameEnd;
    }

    public void performMerge(ArrayList<int[]> path, Runnable onComplete, Runnable onGameOver) {
        if (path.size() < 2) {
            return;
        }

        repository.captureSnapshot();
        mergeLogic.activate(path);
        SoundManager.merge();

        if (onComplete != null) {
            onComplete.run();
        }

        if (gameEnd.activate()) {
            if (onGameOver != null) {
                onGameOver.run();
            }
        }
    }
}