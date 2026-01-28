package controllers.ui;

import Model.GameContext;
import Model.Tile;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class TileRenderer {

    private StackPane[][] tileNodes;

    public StackPane[][] renderTiles(GameContext gameContext, GridPane gameGrid) {
        gameGrid.getChildren().clear();

        Tile[][] grid = gameContext.gameBoard().getGrid();
        tileNodes = new StackPane[grid.length][grid[0].length];

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                int value = grid[row][col].getValue();

                StackPane tile = createTileNode(value);
                tileNodes[row][col] = tile;
                gameGrid.add(tile, col, row);
            }
        }

        return tileNodes;
    }

    private StackPane createTileNode(int value) {
        StackPane tile = new StackPane();
        tile.setPickOnBounds(true);
        tile.setMinSize(54, 54);
        tile.setPrefSize(54, 54);
        tile.setMaxSize(54, 54);

        tile.getStyleClass().add(value == 0 ? "tile-0" : "tile-" + value);

        Label label = new Label(value == 0 ? "" : String.valueOf(value));
        label.setFont(new Font(22));
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-weight: bold;");
        label.setMouseTransparent(true);
        tile.getChildren().add(label);

        return tile;
    }

    public void highlightCell(int row, int col) {
        if (tileNodes == null) return;
        StackPane node = tileNodes[row][col];
        if (node != null && !node.getStyleClass().contains("tile-selected")) {
            node.getStyleClass().add("tile-selected");
        }
    }

    public void clearHighlights() {
        if (tileNodes == null) return;
        for (int r = 0; r < tileNodes.length; r++) {
            for (int c = 0; c < tileNodes[r].length; c++) {
                StackPane node = tileNodes[r][c];
                if (node != null) {
                    node.getStyleClass().remove("tile-selected");
                }
            }
        }
    }


}
