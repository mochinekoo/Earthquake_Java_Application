package mochineko.java.earthquake_application.controller.window;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import mochineko.java.earthquake_application.Main;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FontSelectWindowController {

    public List<Font> fontList = new ArrayList<>();
    private final List<Font> japanFontList = new ArrayList<>();

    @FXML public TextField FontNameField;
    @FXML public ListView<String> FontListView;
    @FXML public CheckBox JapanFontCheckBox;

    @FXML
    public void initialize() {
        loadFont();
    }

    public void onListClick(MouseEvent mouseEvent) {
        var source = mouseEvent.getSource();
        if (source == null) return;
        if (!(source instanceof ListView<?>)) return;
        FontNameField.setText(FontListView.getSelectionModel().getSelectedItem());
    }

    public void onCheckBoxClick(MouseEvent mouseEvent) {
        var source = mouseEvent.getSource();
        if (source == null) return;
        if (!(source instanceof CheckBox checkBox)) return;

        FontListView.getItems().clear();
        if (checkBox.isSelected()) {
            for (var font : japanFontList) {
                FontListView.getItems().add(font.getName());
            }
        }
        else {
            for (var font : fontList) {
                FontListView.getItems().add(font.getName());
            }
        }
    }

    public void loadFont() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        fontList.clear();
        fontList = Arrays.asList(ge.getAllFonts());
        for (var font : fontList) {
            FontListView.getItems().add(font.getName());
        }
        japanFontList.clear();
        for (var font : fontList) {
            boolean canShowJP = font.canDisplay('あ') && font.canDisplay('ア') && font.canDisplay('亜');
            if (canShowJP) {
                japanFontList.add(font);
            }
        }
        Main.APP_LOGGER.info("全フォント数：" + fontList.size());
        Main.APP_LOGGER.info("日本語フォント数：" + japanFontList.size());
    }

    public void onType(KeyEvent keyEvent) {
        var source = keyEvent.getSource();
        if (source == null) return;
        if (!(source instanceof TextField field)) return;
        var text = field.getText();

        FontListView.getItems().clear();
        if (text.isEmpty()) {
            fontList.forEach(font -> FontListView.getItems().add(font.getName()));
            return;
        }
        var filterFont = fontList.stream().filter(font -> font.getName().contains(text)).toList();
        filterFont.forEach(font -> FontListView.getItems().add(font.getName()));
    }
}
