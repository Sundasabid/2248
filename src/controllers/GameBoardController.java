package controllers;

import Model.FileHandling;
import Model.GameContext;
import Model.Repository;
import Model.Tile;
import Model.powerups.ShuffleAllPowerUp;
import Model.powerups.UndoPowerUp;
import app.AppContext;
import app.AppContextAware;
import controllers.game.*;
import controllers.ui.DialogManager;
import controllers.ui.TileRenderer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

public class GameBoardController implements AppContextAware {

    @FXML private Label diamondsLabel;
    @FXML
    private Label bestTileButton;
    @FXML private GridPane gameGrid;

    private AppContext ctx;
    private GameContext gameContext;
    private Repository repository;
    private ShuffleAllPowerUp shuffleAllPowerUp;
    private UndoPowerUp undoPowerUp;

    private TileInputHandler inputHandler;
    private MergeHandler mergeHandler;
    private ShuffleTwoHandler shuffleTwoHandler;
    private AnimationController animationController;
    private TileRenderer tileRenderer;

    private StackPane[][] tileNodes;

    @FXML
    private void initialize() {
        if (gameGrid != null) {
            gameGrid.setOnMouseReleased(e -> {
                if (inputHandler != null &&
                        inputHandler.getInputMode() == InputMode.MERGE &&
                        inputHandler.isDragging()) {
                    finishDragAndMerge();
                    e.consume();
                }
            });
        }
    }

    @Override
    public void setAppContext(AppContext ctx) {
        this.ctx = ctx;
        this.repository = ctx.repository;
        this.shuffleAllPowerUp = ctx.shuffleAllPowerUp;
        this.gameContext = ctx.gameContext;
        this.undoPowerUp = ctx.undoPowerUp;

        this.inputHandler = new TileInputHandler(gameContext, ctx.mergeValidator);
        this.mergeHandler = new MergeHandler(repository, ctx.mergeLogic, ctx.gameEnd);
        this.shuffleTwoHandler = new ShuffleTwoHandler(repository, ctx.shuffleTwoPowerUp, gameContext);
        this.animationController = new AnimationController();
        this.tileRenderer = new TileRenderer();

        renderUI();
    }


    @FXML
    private void handlePauseButton(ActionEvent event) {
        loadScreenWithInjection(event, "/view/pause.fxml", null);
    }

    @FXML
    private void handleSettingsButton(ActionEvent event) {
        loadScreenWithInjection(event, "/view/settings.fxml", controller -> {
            if (controller instanceof SettingsController sc) {
                sc.setGameBoardController(this, gameContext);
                sc.setPreviousScreen("/view/gameboard.fxml");
            }
        });
    }

    @FXML
    private void handleUndoButton(ActionEvent event) {
        if (undoPowerUp.activate()) {
            renderUI();
        } else {
            DialogManager.showStyledDialog("Undo Not Available",
                    "No undo available or not enough diamonds.",
                    gameGrid.getScene().getWindow());
        }
    }

    @FXML
    private void handleShuffleTwoButton(ActionEvent event) {
        if (!shuffleTwoHandler.canActivate()) {
            DialogManager.showStyledDialog("Not Enough Diamonds",
                    "You need more diamonds to use Shuffle Two.",
                    gameGrid.getScene().getWindow());
            return;
        }

        inputHandler.setInputMode(InputMode.SHUFFLE_TWO);
        shuffleTwoHandler.clear();
        DialogManager.showStyledDialog("Shuffle Two",
                "Click TWO tiles to swap them.",
                gameGrid.getScene().getWindow());
    }

    @FXML
    private void handleShuffleAllButton(ActionEvent event) {
        if (shuffleAllPowerUp.activate()) {
            repository.captureSnapshot();
            renderUI();
        } else {
            DialogManager.showStyledDialog("Not Enough Diamonds",
                    "You need more diamonds to use Shuffle All.",
                    gameGrid.getScene().getWindow());
        }
    }

    void renderUI() {
        if (gameGrid == null || gameContext == null) return;

        tileNodes = tileRenderer.renderTiles(gameContext, gameGrid);
        setupTileEventHandlers();
        FileHandling fh = new FileHandling();
        fh.saveGame(gameContext);
        bestTileButton.setText(String.valueOf(gameContext.player().getBestTile()));
        diamondsLabel.setText(String.valueOf(gameContext.player().getDiamonds()));
    }

    private void setupTileEventHandlers() {
        Tile[][] grid = gameContext.gameBoard().getGrid();

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                final int r = row;
                final int c = col;
                StackPane tile = tileNodes[r][c];

                tile.setOnMouseClicked(e -> {
                    if (inputHandler.getInputMode() == InputMode.SHUFFLE_TWO) {
                        onTileClicked(r, c);
                        e.consume();
                    }
                });

                tile.setOnMousePressed(e -> {
                    if (inputHandler.getInputMode() == InputMode.MERGE) {
                        onTilePressed(r, c);
                        e.consume();
                    }
                });

                tile.setOnDragDetected(e -> {
                    if (inputHandler.getInputMode() == InputMode.MERGE) {
                        inputHandler.startDragging();
                        tile.startFullDrag();
                        e.consume();
                    }
                });

                tile.setOnMouseDragEntered(e -> {
                    if (inputHandler.getInputMode() == InputMode.MERGE && inputHandler.isDragging()) {
                        tryAddCellWhileDragging(r, c);
                        e.consume();
                    }
                });

                tile.setOnMouseReleased(e -> {
                    if (inputHandler.getInputMode() == InputMode.MERGE && inputHandler.isDragging()) {
                        finishDragAndMerge();
                        e.consume();
                    }
                });
            }
        }
    }

    private void onTileClicked(int row, int col) {
        boolean completed = shuffleTwoHandler.onTileClicked(row, col);
        if (completed) {
            renderUI();
            inputHandler.setInputMode(InputMode.MERGE);
        }
    }

    private void onTilePressed(int row, int col) {
        inputHandler.onTilePressed(
                row, col,
                () -> tileRenderer.clearHighlights(),
                () -> tileRenderer.highlightCell(row, col)
        );
    }

    private void tryAddCellWhileDragging(int row, int col) {
        inputHandler.tryAddCellWhileDragging(
                row, col,
                () -> tileRenderer.highlightCell(row, col)
        );
    }

    private void finishDragAndMerge() {
        inputHandler.finishDragging();

        ArrayList<int[]> path = inputHandler.getSelectedCells();
        if (path.size() < 2) {
            cleanup();
            return;
        }

        animationController.playMergeAnimation(path, tileNodes, () -> {
            mergeHandler.performMerge(
                    path,
                    this::renderUI,
                    () -> DialogManager.showStyledDialog("Game Over",
                            "No more moves left!",
                            gameGrid.getScene().getWindow())
            );
        });

        cleanup();
    }

    private void cleanup() {
        tileRenderer.clearHighlights();
        inputHandler.clearSelection();
    }

    private interface ControllerConfigurer {
        void configure(Object controller);
    }

    private void loadScreenWithInjection(ActionEvent event, String fxmlPath,
                                         ControllerConfigurer configurer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof AppContextAware aware && ctx != null) {
                aware.setAppContext(ctx);
            }
            if (configurer != null) {
                configurer.configure(controller);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}