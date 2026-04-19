package util;

import DTOs.ReservationDTO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import model.Reservation;
import model.ReservationStatus;
import org.hibernate.internal.util.collections.Stack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class CalendarGridPane extends GridPane {
    private static final Logger logger = LoggerFactory.getLogger(CalendarGridPane.class);
    public interface DayClickHandler{
        void onDayClicked(LocalDate date);
    }
    private DayClickHandler  dayClickHandler;
    private YearMonth currentMonth;
    private List<ReservationDTO> reservations;

    public CalendarGridPane() {
        this.currentMonth = YearMonth.now();
        setupGrid();
        build();
    }

    public CalendarGridPane(YearMonth month) {
        this.currentMonth = month;
        setupGrid();
        build();
    }
    private void build() {
        getChildren().clear();
        getColumnConstraints().clear();
        getRowConstraints().clear();

        addDayHeaders();
        addDayCells();
    }

    private void setupGrid(){
        setHeight(3);
        setVgap(8);
        setPadding(new Insets(8));
        getStyleClass().add("calendar-card");
    }

    private void addDayHeaders() {
        String[] headers = { "Mo", "Tu", "We", "Th", "Fr", "Sa", "Su" };
        for (int col = 0; col < 7; col++) {
            Label label = new Label(headers[col]);
            label.getStyleClass().add("cal-day-label");
            label.setMinWidth(28);
            label.setMaxWidth(28);
            label.setAlignment(Pos.CENTER);
            add(label, col, 0);
        }
    }

    private void addDayCells(){
        LocalDate firstDay = currentMonth.atDay(1);
        int startCol = firstDay.getDayOfWeek().getValue() -1;
        int daysInMonth = currentMonth.lengthOfMonth();

        int col = startCol;
        int row =1;
        for(int day=1;day<=daysInMonth;day++){
            LocalDate date = currentMonth.atDay(day);
            StackPane cell = buildCell(date);
            add(cell, col, row);
            col++;
            if(col>6){
                col =0;
                row++;
            }
        }
    }
    private StackPane buildCell(LocalDate date){
        StackPane cell = new StackPane();
        cell.setMinSize(28,24);
        cell.setMaxSize(28,24);
        Label dayLabel = new Label(String.valueOf(date.getDayOfMonth()));
        dayLabel.setStyle("-fx-font-size:11px;");
        cell.getChildren().add(dayLabel);
        String styleClass = getStyleForDate(date);
        cell.getStyleClass().addAll("cal-cell", styleClass);
        cell.setOnMouseClicked(e->{
            logger.debug("Calendar day clicked:{}", date);
            if(dayClickHandler !=null){
                dayClickHandler.onDayClicked(date);
            }
        });
        if(reservations!=null){
            reservations.stream().filter(r->isDateInReservation(date,r)).findFirst().ifPresent(r->{
                javafx.scene.control.Tooltip tip = new javafx.scene.control.Tooltip(
                        (r.guestName() != null ? r.guestName() : "Guest") +
                                "\nRoom " + (r.number() != null ? r.number() : "") +
                                "\n" + r.checkIn() + " → " + r.checkOut()
                );
                javafx.scene.control.Tooltip.install(cell,tip);
            });

        }
        return cell;
    }

    private String getStyleForDate(LocalDate date){
        LocalDate today = LocalDate.now();
        if(date.equals(today)){
            return "cal-cell-today";
        }
        if(reservations!=null){
            boolean isOccupied = reservations.stream().anyMatch(r->r.status()!=ReservationStatus.CANCELLED && isDateInReservation(date,r));
            if(isOccupied){
                return "cal-cell-occupied";
            }
        }
        return "cal-cell-available";
    }
    private boolean isDateInReservation(LocalDate date, ReservationDTO r) {
        return r.checkIn() != null &&
                r.checkOut() != null &&
                !date.isBefore(r.checkIn()) &&
                date.isBefore(r.checkOut());
    }

    public void refresh(List<ReservationDTO> reservations) {
        this.reservations = reservations;
        build();
        logger.debug("Calendar refreshed for {}", currentMonth);
    }

    public void nextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        build();
    }


    public void prevMonth() {
        currentMonth = currentMonth.minusMonths(1);
        build();
    }


    public void goToMonth(YearMonth month) {
        this.currentMonth = month;
        build();
    }


    public String getMonthTitle() {
        return currentMonth.getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                + " " + currentMonth.getYear();
    }

    public YearMonth getCurrentMonth() {
        return currentMonth;
    }

    public void setDayClickHandler(DayClickHandler handler) {
        this.dayClickHandler = handler;
    }
}
