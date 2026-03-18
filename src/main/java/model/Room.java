package model;

import java.util.ArrayList;
import java.util.List;

public record Room (int id, String number, String type, int capacity, double pricePerNight, List<RoomPhoto> photoList){ }
