
package com.example.apex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ApexCinema.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // USER TABLE
        db.execSQL("CREATE TABLE User (" +
                "userId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL, " +
                "phone TEXT)");

        // MOVIE TABLE
        db.execSQL("CREATE TABLE Movie (" +
                "movieId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "duration INTEGER, " +
                "genre TEXT, " +
                "rating REAL, " +
                "posterImage TEXT, " +
                "description TEXT)");

        // THEATER TABLE
        db.execSQL("CREATE TABLE Theater (" +
                "theaterId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "location TEXT, " +
                "address TEXT, " +
                "totalSeats INTEGER)");

        // SHOWTIME TABLE
        db.execSQL("CREATE TABLE Showtime (" +
                "showtimeId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "movieId INTEGER, " +
                "theaterId INTEGER, " +
                "date TEXT, " +
                "time TEXT, " +
                "availableSeats INTEGER, " +
                "FOREIGN KEY(movieId) REFERENCES Movie(movieId), " +
                "FOREIGN KEY(theaterId) REFERENCES Theater(theaterId))");

        // SEAT TABLE
        db.execSQL("CREATE TABLE Seat (" +
                "seatId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "theaterId INTEGER, " +
                "seatNumber TEXT, " +
                "\"row\" TEXT, " +
                "\"column\" TEXT, " +
                "seatType TEXT, " +
                "status TEXT, " +
                "UNIQUE(theaterId, seatNumber), " +
                "FOREIGN KEY(theaterId) REFERENCES Theater(theaterId))");

        // BOOKING TABLE
        db.execSQL("CREATE TABLE Booking (" +
                "bookingId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "showtimeId INTEGER, " +
                "bookingDate TEXT, " +
                "totalPrice REAL, " +
                "status TEXT, " +
                "FOREIGN KEY(userId) REFERENCES User(userId), " +
                "FOREIGN KEY(showtimeId) REFERENCES Showtime(showtimeId))");

        // TICKET TABLE
        db.execSQL("CREATE TABLE Ticket (" +
                "ticketId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "bookingId INTEGER, " +
                "seatId INTEGER, " +
                "price REAL, " +
                "qrCode TEXT, " +
                "FOREIGN KEY(bookingId) REFERENCES Booking(bookingId), " +
                "FOREIGN KEY(seatId) REFERENCES Seat(seatId))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS Ticket");
        db.execSQL("DROP TABLE IF EXISTS Booking");
        db.execSQL("DROP TABLE IF EXISTS Seat");
        db.execSQL("DROP TABLE IF EXISTS Showtime");
        db.execSQL("DROP TABLE IF EXISTS Theater");
        db.execSQL("DROP TABLE IF EXISTS Movie");
        db.execSQL("DROP TABLE IF EXISTS User");

        onCreate(db);
    }

    // REGISTER USER

    // REGISTER USER
    public boolean registerUser(String name, String email,
                                String password, String phone) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", name.trim());
        values.put("email", email.trim().toLowerCase());
        values.put("password", password);
        values.put("phone", phone.trim());

        long result = db.insert("User", null, values);

        return result != -1;
    }


    // LOGIN USER

    // LOGIN USER
    public boolean loginUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT userId FROM User " +
                        "WHERE LOWER(TRIM(email)) = LOWER(?) " +
                        "AND password = ?",
                new String[]{
                        email.trim(),
                        password
                }
        );

        boolean result = cursor.moveToFirst();

        cursor.close();

        return result;
    }
    public long insertMovie(String title, int duration, String genre,
                            double rating, String posterImage, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title.trim());
        values.put("duration", duration);
        values.put("genre", genre.trim());
        values.put("rating", rating);
        values.put("posterImage", posterImage);
        values.put("description", description.trim());

        return db.insert("Movie", null, values);
    }

    public java.util.List<Movie> getAllMovies() {
        java.util.List<Movie> movies = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT movieId, title, duration, genre, rating, posterImage, description " +
                        "FROM Movie ORDER BY movieId DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                movies.add(new Movie(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return movies;
    }

    public java.util.List<Movie> searchMovies(String query, String genreFilter) {
        java.util.List<Movie> movies = new java.util.ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT movieId, title, duration, genre, rating, posterImage, description " +
                        "FROM Movie WHERE 1=1 "
        );
        java.util.List<String> args = new java.util.ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append("AND LOWER(title) LIKE ? ");
            args.add("%" + query.trim().toLowerCase() + "%");
        }

        if (genreFilter != null && !genreFilter.trim().isEmpty() && !genreFilter.equalsIgnoreCase("All")) {
            sql.append("AND LOWER(genre) = LOWER(?) ");
            args.add(genreFilter.trim());
        }

        sql.append("ORDER BY title ASC");

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                movies.add(new Movie(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getString(3),
                        cursor.getDouble(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return movies;
    }
    private Movie mapCursorToMovie(Cursor cursor) {
        return new Movie(
                cursor.getInt(0),
                cursor.getString(1),
                cursor.getInt(2),
                cursor.getString(3),
                cursor.getDouble(4),
                cursor.getString(5),
                cursor.getString(6)
        );
    }

    // INSERT SEAT
    public long insertSeat(int theaterId, String seatNumber,
                           String row, String column,
                           String seatType, String status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("theaterId", theaterId);
        values.put("seatNumber", seatNumber);
        values.put("row", row);
        values.put("column", column);
        values.put("seatType", seatType);
        values.put("status", status);

        return db.insert("Seat", null, values);
    }


    // GET SEATS BY THEATER
    public Cursor getSeatsByTheater(int theaterId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT seatId, seatNumber, seatType, status " +
                        "FROM Seat WHERE theaterId = ? ORDER BY seatNumber ASC",
                new String[]{String.valueOf(theaterId)}
        );
    }


    // UPDATE SEAT STATUS
    public int updateSeatStatus(int seatId, String status) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", status);

        return db.update(
                "Seat",
                values,
                "seatId = ?",
                new String[]{String.valueOf(seatId)}
        );
    }


    // CHECK IF SEAT IS BOOKED
    public boolean isSeatBooked(int seatId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT status FROM Seat WHERE seatId = ?",
                new String[]{String.valueOf(seatId)}
        );

        boolean isBooked = false;

        if (cursor.moveToFirst()) {
            isBooked = cursor.getString(0).equalsIgnoreCase("Booked");
        }

        cursor.close();

        return isBooked;
    }
    // INITIALIZE DEMO SEATS
    public int initializeDemoSeats() {

        SQLiteDatabase db = this.getWritableDatabase();

        int theaterId = -1;

        // Check if a theater already exists
        Cursor theaterCursor = db.rawQuery(
                "SELECT theaterId FROM Theater LIMIT 1",
                null
        );

        if (theaterCursor.moveToFirst()) {
            theaterId = theaterCursor.getInt(0);
        } else {

            // Create a demo theater
            ContentValues theaterValues = new ContentValues();
            theaterValues.put("name", "Demo Theater");
            theaterValues.put("location", "Main Branch");
            theaterValues.put("address", "Cinema Hall");
            theaterValues.put("totalSeats", 36);

            long result = db.insert("Theater", null, theaterValues);

            if (result != -1) {
                theaterId = (int) result;
            }
        }

        theaterCursor.close();


        if (theaterId == -1) {
            return -1;
        }

        // Create 36 demo seats
        for (char row = 'A'; row <= 'F'; row++) {

            for (int column = 1; column <= 6; column++) {

                String seatNumber = row + String.valueOf(column);

                String seatType = (row == 'E' || row == 'F')
                        ? "Premium" : "Standard";

                ContentValues seatValues = new ContentValues();
                seatValues.put("theaterId", theaterId);
                seatValues.put("seatNumber", seatNumber);
                seatValues.put("row", String.valueOf(row));
                seatValues.put("column", String.valueOf(column));
                seatValues.put("seatType", seatType);
                seatValues.put("status", "Available");

                db.insertWithOnConflict(
                        "Seat",
                        null,
                        seatValues,
                        SQLiteDatabase.CONFLICT_IGNORE
                );
            }
        }

        return theaterId;
    }
    // CREATE BOOKING AND TICKETS
    public long createBookingWithTickets(
            int userId,
            int showtimeId,
            int theaterId,
            java.util.ArrayList<String> selectedSeats) {

        SQLiteDatabase db = this.getWritableDatabase();

        long bookingId = -1;

        db.beginTransaction();

        try {

            // Calculate total price
            double totalPrice = 0;

            for (String seatNumber : selectedSeats) {

                Cursor seatCursor = db.rawQuery(
                        "SELECT seatType, status FROM Seat " +
                                "WHERE seatNumber = ? AND theaterId = ?",
                        new String[]{
                                seatNumber,
                                String.valueOf(theaterId)
                        }
                );

                if (!seatCursor.moveToFirst()) {
                    seatCursor.close();
                    return -1;
                }

                String seatType = seatCursor.getString(0);
                String status = seatCursor.getString(1);

                seatCursor.close();

                if (!"Available".equalsIgnoreCase(status)) {
                    return -1;
                }

                totalPrice += "Premium".equalsIgnoreCase(seatType)
                        ? 30.00 : 24.00;
            }

            // Insert booking
            ContentValues bookingValues = new ContentValues();

            bookingValues.put("userId", userId);
            bookingValues.put("showtimeId", showtimeId);
            bookingValues.put(
                    "bookingDate",
                    new java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            java.util.Locale.getDefault()
                    ).format(new java.util.Date())
            );
            bookingValues.put("totalPrice", totalPrice);
            bookingValues.put("status", "Confirmed");

            bookingId = db.insert("Booking", null, bookingValues);

            if (bookingId == -1) {
                return -1;
            }

            // Create a ticket for every selected seat
            for (String seatNumber : selectedSeats) {

                Cursor cursor = db.rawQuery(
                        "SELECT seatId, seatType FROM Seat " +
                                "WHERE seatNumber = ? AND theaterId = ? " +
                                "AND status = 'Available'",
                        new String[]{
                                seatNumber,
                                String.valueOf(theaterId)
                        }
                );

                if (!cursor.moveToFirst()) {
                    cursor.close();
                    return -1;
                }

                int seatId = cursor.getInt(0);
                String seatType = cursor.getString(1);

                cursor.close();

                double price = "Premium".equalsIgnoreCase(seatType)
                        ? 30.00 : 24.00;

                ContentValues ticketValues = new ContentValues();

                ticketValues.put("bookingId", bookingId);
                ticketValues.put("seatId", seatId);
                ticketValues.put("price", price);

                // QR code will be handled by the QR feature
                ticketValues.putNull("qrCode");

                long ticketResult = db.insert(
                        "Ticket",
                        null,
                        ticketValues
                );

                if (ticketResult == -1) {
                    return -1;
                }

                // Update seat status
                ContentValues seatValues = new ContentValues();
                seatValues.put("status", "Booked");

                int updated = db.update(
                        "Seat",
                        seatValues,
                        "seatId = ? AND status = 'Available'",
                        new String[]{String.valueOf(seatId)}
                );

                if (updated != 1) {
                    return -1;
                }
            }

            db.setTransactionSuccessful();

        } catch (Exception e) {

            e.printStackTrace();
            return -1;

        } finally {

            db.endTransaction();
        }

        return bookingId;
    }
    public int authenticateUser(String email, String password) {

        if (InputValidator.validateLogin(email, password) != null) {
            return -1;
        }

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT userId FROM User " +
                        "WHERE LOWER(TRIM(email)) = LOWER(?) " +
                        "AND password = ?",
                new String[]{email.trim(), password}
        )) {

            if (cursor.moveToFirst()) {
                return cursor.getInt(
                        cursor.getColumnIndexOrThrow("userId")
                );
            }
        }

        return -1;
    }
    public boolean emailExists(String email) {

        if (InputValidator.isEmpty(email)) {
            return false;
        }

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(

                "SELECT userId FROM User " +
                        "WHERE LOWER(TRIM(email)) = LOWER(?)",

                new String[]{email.trim()}

        )) {

            return cursor.moveToFirst();
        }
    }
    public Cursor getMovieById(int movieId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(

                "SELECT * FROM Movie WHERE movieId = ?",

                new String[]{String.valueOf(movieId)}
        );
    }
    public Cursor getShowtimesByMovieId(int movieId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(

                "SELECT Showtime.showtimeId, " +
                        "Showtime.theaterId, " +
                        "Showtime.date, " +
                        "Showtime.time, " +
                        "Showtime.availableSeats, " +
                        "Theater.name AS theaterName " +

                        "FROM Showtime " +

                        "INNER JOIN Theater " +
                        "ON Showtime.theaterId = Theater.theaterId " +

                        "WHERE Showtime.movieId = ? " +
                        "AND Showtime.availableSeats > 0 " +

                        "ORDER BY Showtime.date, Showtime.time",

                new String[]{String.valueOf(movieId)}
        );
    }
    public static void seedTheatersAndShowtimesIfEmpty(Context context) {
        DatabaseHelper helper = new DatabaseHelper(context.getApplicationContext());
        SQLiteDatabase db = helper.getWritableDatabase();

        long theater1Id = -1;
        long theater2Id = -1;

        try (Cursor tCursor = db.rawQuery("SELECT theaterId FROM Theater ORDER BY theaterId ASC", null)) {
            if (tCursor.moveToFirst()) {
                theater1Id = tCursor.getInt(0);
                if (tCursor.moveToNext()) {
                    theater2Id = tCursor.getInt(0);
                }
            }
        }

        if (theater1Id == -1) {
            ContentValues t1 = new ContentValues();
            t1.put("name", "Apex Hall 1");
            t1.put("location", "Al Khobar");
            t1.put("address", "Corniche Road");
            t1.put("totalSeats", 36);
            theater1Id = db.insert("Theater", null, t1);
        }

        if (theater2Id == -1) {
            ContentValues t2 = new ContentValues();
            t2.put("name", "Apex VIP 2");
            t2.put("location", "Al Khobar");
            t2.put("address", "King Fahd Rd");
            t2.put("totalSeats", 36);
            theater2Id = db.insert("Theater", null, t2);
        }

        try (Cursor movieCursor = db.rawQuery("SELECT movieId FROM Movie", null)) {
            if (movieCursor.moveToFirst()) {
                do {
                    int mId = movieCursor.getInt(0);

                    int existingCount = 0;
                    try (Cursor countCursor = db.rawQuery(
                            "SELECT COUNT(*) FROM Showtime WHERE movieId = ?",
                            new String[]{String.valueOf(mId)}
                    )) {
                        if (countCursor.moveToFirst()) {
                            existingCount = countCursor.getInt(0);
                        }
                    }

                    if (existingCount == 0 && theater1Id != -1) {
                        ContentValues s1 = new ContentValues();
                        s1.put("movieId", mId);
                        s1.put("theaterId", theater1Id);
                        s1.put("date", "2026-12-06");
                        s1.put("time", "18:30");
                        s1.put("availableSeats", 36);
                        db.insert("Showtime", null, s1);

                        if (theater2Id != -1) {
                            ContentValues s2 = new ContentValues();
                            s2.put("movieId", mId);
                            s2.put("theaterId", theater2Id);
                            s2.put("date", "2026-12-06");
                            s2.put("time", "21:15");
                            s2.put("availableSeats", 36);
                            db.insert("Showtime", null, s2);
                        }
                    }
                } while (movieCursor.moveToNext());
            }
        }
    }
    public String getBookingSummaryById(long bookingId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.bookingId, b.totalPrice, b.status, " +
                "m.title, t.name AS theaterName, s.date, s.time " +
                "FROM Booking b " +
                "INNER JOIN Showtime s ON b.showtimeId = s.showtimeId " +
                "INNER JOIN Movie m ON s.movieId = m.movieId " +
                "INNER JOIN Theater t ON s.theaterId = t.theaterId " +
                "WHERE b.bookingId = ?";

        String title = "Unknown Movie";
        String theaterName = "N/A";
        String date = "";
        String time = "";
        String status = "CONFIRMED";
        double totalPrice = 0.0;

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(bookingId)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            theaterName = cursor.getString(cursor.getColumnIndexOrThrow("theaterName"));
            date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
            totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("totalPrice"));
        }

        List<String> seats = new ArrayList<>();
        try (Cursor seatCursor = db.rawQuery(
                "SELECT seatNumber FROM Ticket WHERE bookingId = ?",
                new String[]{String.valueOf(bookingId)}
        )) {
            while (seatCursor.moveToNext()) {
                seats.add(seatCursor.getString(0));
            }
        }

        String seatsText = seats.isEmpty() ? "None" : String.join(", ", seats);

        return "APEX CINEMA TICKET\n" +
                "Booking ID: " + bookingId + "\n" +
                "Movie: " + title + "\n" +
                "Theater: " + theaterName + "\n" +
                "Showtime: " + date + " " + time + "\n" +
                "Seats: " + seatsText + "\n" +
                String.format("Total: $%.2f\n", totalPrice) +
                "Status: " + status;
    }
    public static class BookingTicketInfo {
        public final long bookingId;
        public final String movieTitle;
        public final String genre;
        public final int durationMinutes;
        public final String date;
        public final String time;
        public final String theaterName;
        public final String seatsText;
        public final double totalPrice;
        public final String status;

        public BookingTicketInfo(
                long bookingId,
                String movieTitle,
                String genre,
                int durationMinutes,
                String date,
                String time,
                String theaterName,
                String seatsText,
                double totalPrice,
                String status
        ) {
            this.bookingId = bookingId;
            this.movieTitle = movieTitle;
            this.genre = genre;
            this.durationMinutes = durationMinutes;
            this.date = date;
            this.time = time;
            this.theaterName = theaterName;
            this.seatsText = seatsText;
            this.totalPrice = totalPrice;
            this.status = status;
        }

        public String toQrPayload() {
            return "APEX CINEMA TICKET\n" +
                    "Booking ID: " + bookingId + "\n" +
                    "Movie: " + movieTitle + "\n" +
                    "Theater: " + theaterName + "\n" +
                    "Showtime: " + date + " " + time + "\n" +
                    "Seats: " + seatsText + "\n" +
                    String.format("Total: $%.2f\n", totalPrice) +
                    "Status: " + status;
        }
    }

    public BookingTicketInfo getBookingTicketInfo(long bookingId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.bookingId, b.totalPrice, b.status, " +
                "m.title, m.genre, m.duration, " +
                "t.name AS theaterName, s.date, s.time " +
                "FROM Booking b " +
                "INNER JOIN Showtime s ON b.showtimeId = s.showtimeId " +
                "INNER JOIN Movie m ON s.movieId = m.movieId " +
                "INNER JOIN Theater t ON s.theaterId = t.theaterId " +
                "WHERE b.bookingId = ?";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(bookingId)})) {
            if (!cursor.moveToFirst()) {
                return null;
            }

            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String genre = cursor.getString(cursor.getColumnIndexOrThrow("genre"));
            int duration = cursor.getInt(cursor.getColumnIndexOrThrow("duration"));
            String theaterName = cursor.getString(cursor.getColumnIndexOrThrow("theaterName"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
            double totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("totalPrice"));

            List<String> seats = new ArrayList<>();
            try (Cursor seatCursor = db.rawQuery(
                    "SELECT se.seatNumber FROM Ticket tk " +
                            "INNER JOIN Seat se ON tk.seatId = se.seatId " +
                            "WHERE tk.bookingId = ? ORDER BY se.seatNumber ASC",
                    new String[]{String.valueOf(bookingId)}
            )) {
                while (seatCursor.moveToNext()) {
                    seats.add(seatCursor.getString(0));
                }
            }

            String seatsText = seats.isEmpty() ? "None" : String.join(", ", seats);

            return new BookingTicketInfo(
                    bookingId,
                    title != null ? title : "Unknown Movie",
                    genre != null ? genre : "Cinema",
                    duration,
                    date != null ? date : "",
                    time != null ? time : "",
                    theaterName != null ? theaterName : "N/A",
                    seatsText,
                    totalPrice,
                    status != null ? status : "Confirmed"
            );
        }
    }
    public static class UserProfileInfo {
        public final int userId;
        public final String name;
        public final String email;
        public final String phone;
        public final int bookingCount;

        public UserProfileInfo(int userId, String name, String email, String phone, int bookingCount) {
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.bookingCount = bookingCount;
        }
    }

    public UserProfileInfo getUserProfile(int userId) {
        if (userId <= 0) {
            return null;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        String name = "";
        String email = "";
        String phone = "";

        try (Cursor cursor = db.rawQuery(
                "SELECT name, email, phone FROM User WHERE userId = ?",
                new String[]{String.valueOf(userId)}
        )) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            name = cursor.getString(0);
            email = cursor.getString(1);
            phone = cursor.getString(2);
        }

        int bookingCount = 0;
        try (Cursor countCursor = db.rawQuery(
                "SELECT COUNT(*) FROM Booking WHERE userId = ?",
                new String[]{String.valueOf(userId)}
        )) {
            if (countCursor.moveToFirst()) {
                bookingCount = countCursor.getInt(0);
            }
        }

        return new UserProfileInfo(
                userId,
                name != null ? name : "Member",
                email != null ? email : "",
                phone != null && !phone.trim().isEmpty() ? phone : "Not provided",
                bookingCount
        );
    }


}
