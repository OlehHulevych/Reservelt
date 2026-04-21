package util;

import model.Room;
import model.RoomPhoto;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class PhotoService {

    private static final Logger logger = LoggerFactory.getLogger(PhotoService.class);
    private static final String PHOTOS_DIR = "photos/";

    public PhotoService() {
        new File(PHOTOS_DIR).mkdirs();
    }

    public boolean savePhotos(List<File> photos, int roomId) {
        System.out.println("=== savePhotos START ===");
        System.out.println("roomId: " + roomId);
        System.out.println("photos count: " + photos.size());
        System.out.println("PHOTOS_DIR: " + PHOTOS_DIR);

        if (photos == null || photos.isEmpty()) {
            System.out.println("No photos to save");
            return true;
        }

        try {
            Files.createDirectories(Path.of(PHOTOS_DIR));
            System.out.println("Directory ready: " + new File(PHOTOS_DIR).getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Failed to create directory: " + e.getMessage());
            return false;
        }

        for (int i = 0; i < photos.size(); i++) {
            File photo = photos.get(i);
            System.out.println("--- Photo " + i + " ---");
            System.out.println("File: " + photo.getAbsolutePath());
            System.out.println("Exists: " + photo.exists());
            System.out.println("isMain: " + (i == 0));

            boolean isMain = (i == 0);

            try {
                String extension  = getExtension(photo.getName());
                // ✅ index i makes filename unique even if millis are same
                String fileName   = "room_" + roomId + "_" + i + "_" +
                        System.currentTimeMillis() + "." + extension;
                String targetPath = PHOTOS_DIR + fileName;

                System.out.println("Copying to: " + targetPath);
                Files.copy(photo.toPath(), Path.of(targetPath),
                        StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Copy SUCCESS");

                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction tr = session.beginTransaction();

                    System.out.println("Looking for room with id: " + roomId);
                    Room room = session.get(Room.class, roomId);
                    System.out.println("Room found: " + (room != null));

                    if (room == null) {
                        System.err.println("Room " + roomId + " not found in DB!");
                        tr.rollback();
                        return false;
                    }

                    RoomPhoto roomPhoto = new RoomPhoto();
                    roomPhoto.setRoom(room);
                    roomPhoto.setPath(targetPath);
                    roomPhoto.setMain(isMain);

                    session.persist(roomPhoto);
                    tr.commit();
                    System.out.println("RoomPhoto saved for room " + roomId);
                }

            } catch (Exception e) {
                System.err.println("FAILED on photo " + i + ": " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }

        System.out.println("=== savePhotos END — all saved ===");
        return true;
    }
    public boolean deletePhoto(RoomPhoto photo) {
        if(photo.id()==0){
            return false;
        }
        try{
            boolean fileDeleted = Files.deleteIfExists(Path.of(photo.path()));
            if(fileDeleted){
                logger.debug("Deleted file {}", photo.path());
            }else{
                logger.warn("File not found on disk: {}", photo.path());
            }
            return true;

        }
        catch (Exception e){
            System.out.println(e.getMessage());
            return false;
        }

    }

    private static String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "jpg";
    }
}