package application;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private TextField minField;
    private TextField maxField;
    private TextField quantityField;
    private TextArea resultArea;
    private Button generateButton;
    private Label statusLabel;

    private SecureRandom random = new SecureRandom();
    private LottoDao lottoDao = new LottoDao();
    private int runCount = 0;
    private final int MAX_RUNS = 5;

    @Override
    public void start(Stage primaryStage) {
        Label titleLabel = new Label("Lotto Number Generator");
        Label minLabel = new Label("Minimum Number:");
        minField = new TextField("0");
        Label maxLabel = new Label("Maximum Number:");
        maxField = new TextField("100");
        Label quantityLabel = new Label("Quantity of Balls:");
        quantityField = new TextField("6");
        generateButton = new Button("Generate Lotto Numbers");
        statusLabel = new Label("Status: Ready");
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(200);

        generateButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                generateLotto();
            }
        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                titleLabel,
                minLabel,
                minField,
                maxLabel,
                maxField,
                quantityLabel,
                quantityField,
                generateButton,
                statusLabel,
                resultArea
        );

        Scene scene = new Scene(root, 400, 500);
        primaryStage.setTitle("Lotto Generator");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

	// Generate Lotto Numbers
	private void generateLotto() {
		if (runCount >= MAX_RUNS) {
			statusLabel.setText("Status: Maximum 5 runs reached.");
			return;
		}

		try {
			int min = Integer.parseInt(minField.getText());
			int max = Integer.parseInt(maxField.getText());
			int quantity = Integer.parseInt(quantityField.getText());

			// Check number range
			if (min < 0 || max > 100 || min > max) {
				statusLabel.setText("Error: Numbers must be between 0 and 100.");
				return;
			}

			// Check quantity
			if (quantity <= 0) {
				statusLabel.setText("Error: Quantity must be greater than 0.");
				return;
			}

			// Check available unique numbers
			if (quantity > (max - min + 1)) {
				statusLabel.setText("Error: Not enough unique numbers in this range.");
				return;
			}

			runCount++;
			final int currentRun = runCount;
			generateButton.setDisable(true);
			statusLabel.setText("Status: Generating...");

			// Create Thread
			Thread lottoThread = new Thread(new Runnable() {
				@Override
				public void run() {
					try {
						// Generate numbers
						List<Integer> numbers = generateNumbers(min, max, quantity);

						// Create Lotto object
						Lotto lotto = new Lotto();
						lotto.setNumbers(numbers);

						// Save to database
						int savedId = lottoDao.saveLotto(lotto);

						// Display result
						Platform.runLater(new Runnable() {
							@Override
							public void run() {
								if (savedId != 0) {
									resultArea.appendText("Run " + currentRun + " - Lotto Numbers: " + numbers
											+ " (ID: " + savedId + ")" + "\n");
									statusLabel.setText("Status: Lotto numbers saved successfully.");
								} else {
									resultArea.appendText("Database saving failed.\n");
									statusLabel.setText("Status: Database saving failed.");
									runCount--;
								}

								// Check maximum runs
								if (runCount >= MAX_RUNS) {
									generateButton.setDisable(true);
									generateButton.setText("Maximum Runs Reached");
									statusLabel.setText("Status: Maximum 5 runs reached.");
								} else {
									generateButton.setDisable(false);
								}
							}
						});
					} catch (Exception exception) {
						Platform.runLater(new Runnable() {
							@Override
							public void run() {
								statusLabel.setText("Status: Error - " + exception.getMessage());
								runCount--;
								generateButton.setDisable(false);
							}
						});
					}
				}
			});

			lottoThread.start();
		} catch (NumberFormatException exception) {
			statusLabel.setText("Error: Please enter valid numbers.");
		}
	}

    // Generate unique numbers using SecureRandom and Hashtable
    private List<Integer> generateNumbers(int min, int max, int quantity) {
        Hashtable<Integer, Boolean> numberTable = new Hashtable<Integer, Boolean>();

        while (numberTable.size() < quantity) {
            int number = random.nextInt(max - min + 1) + min;
            if (!numberTable.containsKey(number)) {
                numberTable.put(number, true);
            }
        }

        // Convert Hashtable to ArrayList
        List<Integer> numbers = new ArrayList<Integer>(numberTable.keySet());
        Collections.sort(numbers);
        return numbers;
    }

    public static void main(String[] args) {
        launch(args);
    }
}