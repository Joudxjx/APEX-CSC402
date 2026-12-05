
package com.example.apex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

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
}
