package util;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableRow;
import javafx.scene.layout.HBox;

import java.util.function.BiConsumer;
import java.util.function.Function;

public class TableFactory {


    public static <T, S> TableCell<T, S> darkCell(
            Function<S, String> formatter,
            String style) {

        return new TableCell<>() {
            @Override
            protected void updateItem(S item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(formatter.apply(item));
                    setStyle(style + " -fx-background-color: transparent;");
                }
            }
        };
    }


    public static <T> TableCell<T, Void> actionCell(
            BiConsumer<T, Integer> onEdit,
            BiConsumer<T, Integer> onDelete) {

        return new TableCell<>() {
            private final Button editBtn   = new Button("✎");
            private final Button deleteBtn = new Button("✕");
            private final HBox   box       = new HBox(6, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("btn-icon");
                deleteBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                box.setAlignment(Pos.CENTER_LEFT);

                editBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    onEdit.accept(getTableView().getItems().get(index), index);
                });

                deleteBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    onDelete.accept(getTableView().getItems().get(index), index);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent;");
                setGraphic(empty ? null : box);
            }
        };
    }



    public static <T> TableCell<T, Void> deleteCell(
            BiConsumer<T, Integer> onDelete) {

        return new TableCell<>() {
            private final Button deleteBtn = new Button("✕");

            {
                deleteBtn.getStyleClass().addAll("btn-icon", "btn-icon-delete");
                deleteBtn.setOnAction(e -> {
                    int index = getIndex();
                    if (index < 0 || index >= getTableView().getItems().size()) return;
                    onDelete.accept(getTableView().getItems().get(index), index);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setStyle("-fx-background-color: transparent;");
                setGraphic(empty ? null : deleteBtn);
            }
        };
    }


    public static <T> TableRow<T> darkRow() {
        TableRow<T> row = new TableRow<>();
        row.selectedProperty().addListener((obs, was, isSelected) ->
                row.setStyle(isSelected
                        ? "-fx-background-color: rgba(201,168,76,0.08);"
                        : "-fx-background-color: #181818;")
        );
        return row;
    }
}