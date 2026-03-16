package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.PreparedStatement;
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


                String sql = "INSERT INTO roomPhotos (room_id, path, is_main) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sql)) {
                    stmt.setInt(1, roomId);
                    stmt.setString(2, targetPath);
                    stmt.setInt(3, isMain ? 1 : 0);
                    int affectedRows = stmt.executeUpdate();

                    if (affectedRows < 1) {
                        logger.error("Insert returned 0 rows for photo {}", photo.getName());
                        return false;
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                logger.error("Failed to save photo {}", photo.getName(), e);
                return false;
            }
        }
        return true;
    }

    private static String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "jpg";
    }
}