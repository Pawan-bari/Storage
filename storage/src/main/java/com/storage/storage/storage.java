package com.storage.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class storage extends Application {
    private static final String BUCKET_ID = "login-signup-971fe.firebasestorage.app";
    private static final String STORGE_PATH = "images/demo.png";
    private static final String LOCAL_PATH = "C:/Users/pawan/OneDrive/Pictures/Smart Game Booster/downloaded_demo.png";

    private ImageView iv = new ImageView();

    @Override
    public void start(Stage stage) throws Exception {

        Button uplodButton = new Button("upload");
        uplodButton.setOnAction(evt -> {
            uploadImage(stage);
        });

        Button getButton = new Button("Get");
        getButton.setOnAction(evt -> {
            getImage();

        });

        Button delButton = new Button("Delete");
        delButton.setOnAction(evt -> {
            delete();
        });
        iv.setFitWidth(400);
        iv.setPreserveRatio(true);
        HBox hb = new HBox(10, uplodButton, getButton, delButton);
        hb.setAlignment(Pos.CENTER);
        VBox vb = new VBox(100, iv, hb);
        vb.setPadding(new Insets(50, 50, 50, 50));
        Scene sc = new Scene(vb, 1000, 800);
        stage.setScene(sc);
        stage.show();

    }

    private void uploadImage(Stage stage) {
        FileChooser upload = new FileChooser();
        upload.setTitle("choose file ");
        upload.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = upload.showOpenDialog(stage);
        if (file == null)
        return ;
        
        try {
            
            String url = "https://firebasestorage.googleapis.com/v0/b/"+BUCKET_ID+"/o?uploadType=media&name=" + URLEncoder.encode(STORGE_PATH, "UTF-8");

            HttpURLConnection conn = (HttpURLConnection)new URL(url).openConnection();
            conn.setDoOutput(true);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "image/png");


            try(OutputStream os = conn.getOutputStream(); FileInputStream fis = new FileInputStream(file)){
                byte [] buff   = new byte[4096];
                int byteread;
                while ((byteread = fis.read(buff)) != -1) os.write(buff, 0, byteread);


            }
            System.out.println("Upload response " + conn.getResponseCode());
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }



    }
    private void getImage(){
        try{
            String path = STORGE_PATH.replace("/", "%2F");
             String url = "https://firebasestorage.googleapis.com/v0/b/"+BUCKET_ID+"/o/"+ path +"?alt=media";
             try (InputStream in = new URL(url).openStream();
                  FileOutputStream out = new FileOutputStream(LOCAL_PATH)) {
                 byte[] buff = new byte[4096];
                 int n;
                 while ((n = in.read(buff)) != -1) out.write(buff, 0, n);
             }
             iv.setImage(new Image(new FileInputStream(LOCAL_PATH)));
             System.out.println("Image downloaded");
        }catch(Exception w){
            w.printStackTrace();
        }
    }
    private void delete(){
        try {
              String path = STORGE_PATH.replace("/", "%2F");
             String url = "https://firebasestorage.googleapis.com/v0/b/"+BUCKET_ID+"/o/d"+ path;
             HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
             conn.setRequestMethod("DELETE");
             System.out.println("delete response" + conn.getResponseCode());
             conn.disconnect();
             iv.setImage(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
