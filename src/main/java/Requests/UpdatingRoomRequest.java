package Requests;

import model.RoomPhoto;

import java.io.File;
import java.util.List;

public record UpdatingRoomRequest(String number, String type, List<File> newPhotos, double price, int capacity, int roomId) { }