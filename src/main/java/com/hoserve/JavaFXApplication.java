package com.hoserve;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import java.net.URL;

public class JavaFXApplication extends Application {
    private ConfigurableApplicationContext springContext;

    @Override
    public void init() throws Exception {
        // Mematikan mode headless agar UI diizinkan muncul
        springContext = new SpringApplicationBuilder(HoServeApplication.class)
                .headless(false)
                .run();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/PatientDashboard.fxml");
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
        Parent root = fxmlLoader.load();
        
        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setTitle("HoServe - Sistem Manajemen Klinik");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        if (springContext != null) springContext.close();
        Platform.exit();
    }
}