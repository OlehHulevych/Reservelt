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
    private static final String PHOTOS_DIR = System.getProperty("user.dir") + "/photos/rooms/";

    public PhotoService() {
        new File(PHOTOS_DIR).mkdirs();
    }

    public boolean savePhotos(List<File> photos, int roomId) {
        if (photos == null || photos.isEmpty()) {
            return true;
        }

        for (int i = 0; i < photos.size(); i++) {
            File photo = photos.get(i);
            boolean isMain = (i == 0);

            try {
                String extension  = getExtension(photo.getName());
                String fileName   = "room_" + roomId + "_" + System.currentTimeMillis() + "." + extension;
                String targetPath = PHOTOS_DIR + fileName;
                Files.copy(photo.toPath(), Path.of(targetPath), StandardCopyOption.REPLACE_EXISTING);
                logger.debug("{} -> {}", photo.getAbsolutePath(), targetPath);


                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction tr = session.beginTransaction();
                    Room room = session.get(Room.class, roomId);
                    if(room==null){
                        logger.error("Room with id {} not found - cannot found save photos", roomId);
                        tr.rollback();
                        return false;
                    }
                    RoomPhoto photoRoom = new RoomPhoto();
                    photoRoom.setRoom(room);
                    photoRoom.setPath(targetPath);
                    photoRoom.setMain(isMain);
                    session.persist(photoRoom);
                    tr.commit();
                    logger.debug("Saved RoomPhoto for room {}",roomId);
                }

            } catch (Exception e) {

                logger.error("Failed to save photo {}", photo.getName(), e);
                return false;
            }
        }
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