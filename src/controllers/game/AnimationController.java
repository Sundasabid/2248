package controllers.game;

import javafx.animation.*;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import java.util.ArrayList;

public class AnimationController {

    public void playMergeAnimation(ArrayList<int[]> path,
                                   StackPane[][] tileNodes,
                                   Runnable onComplete) {
        if (tileNodes == null || path.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        ParallelTransition disappear = new ParallelTransition();
        for (int i = 0; i < path.size() - 1; i++) {
            int r = path.get(i)[0];
            int c = path.get(i)[1];
            StackPane node = tileNodes[r][c];
            if (node == null) continue;

            FadeTransition fade = new FadeTransition(Duration.millis(140), node);
            fade.setToValue(0);

            ScaleTransition scale = new ScaleTransition(Duration.millis(140), node);
            scale.setToX(0.6);
            scale.setToY(0.6);

            disappear.getChildren().add(new ParallelTransition(fade, scale));
        }

        int[] last = path.get(path.size() - 1);
        StackPane lastNode = tileNodes[last[0]][last[1]];

        ScaleTransition pop = new ScaleTransition(Duration.millis(160), lastNode);
        pop.setToX(1.12);
        pop.setToY(1.12);
        pop.setAutoReverse(true);
        pop.setCycleCount(2);

        SequentialTransition sequence = new SequentialTransition(disappear, pop);
        sequence.setOnFinished(e -> {
            if (onComplete != null) onComplete.run();
        });
        sequence.play();
    }
}
