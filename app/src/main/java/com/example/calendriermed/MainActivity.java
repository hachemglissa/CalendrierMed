package com.example.calendriermed;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.graphics.Color;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private ListView listView;
    private Button btnAdd;
    private SQLiteHelper db;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new SQLiteHelper(this);

        calendarView = findViewById(R.id.calendarView);
        listView = findViewById(R.id.listViewAppointments);
        btnAdd = findViewById(R.id.btnAddAppointment);

        Calendar calendar = Calendar.getInstance();
        selectedDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(calendar.getTime());

        loadAppointments(selectedDate);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = String.format(Locale.getDefault(), "%02d-%02d-%04d", dayOfMonth, month + 1, year);
            loadAppointments(selectedDate);
        });

        btnAdd.setOnClickListener(v -> showAddAppointmentDialog());
    }

    // Charger les rendez-vous pour la date sélectionnée
    public void loadAppointments(String date) {
        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT * FROM appointments WHERE date=? ORDER BY time",
                new String[]{date}
        );

        List<Appointment> appointmentList = new ArrayList<>();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            appointmentList.add(new Appointment(id, name, time));
        }
        cursor.close();

        // Adapter personnalisé avec icônes Edit/Delete
        AppointmentAdapter adapter = new AppointmentAdapter(this, appointmentList, db, date);
        listView.setAdapter(adapter);

        // Changer couleur Calendar si rendez-vous existants
        if (!appointmentList.isEmpty()) {
            calendarView.setBackgroundColor(Color.parseColor("#FFEBEE"));
        } else {
            calendarView.setBackgroundColor(Color.WHITE);
        }
    }

    // Dialogue pour ajouter un rendez-vous
    private void showAddAppointmentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter un rendez-vous");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_appointment, null);
        EditText input = dialogView.findViewById(R.id.inputAppointment);
        TimePicker timePicker = dialogView.findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);
        timePicker.setHour(8);

        builder.setView(dialogView);

        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String text = input.getText().toString().trim();
            String time = String.format(Locale.getDefault(), "%02d:%02d", timePicker.getHour(), timePicker.getMinute());

            if (!text.isEmpty()) {
                db.addAppointment(selectedDate, time, text);
                loadAppointments(selectedDate);
                Toast.makeText(MainActivity.this, "Rendez-vous ajouté", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "Le rendez-vous est vide", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Dialogue pour modifier un rendez-vous (appelé depuis AppointmentAdapter)
    public void showEditDialog(int appointmentId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier Rendez-vous");

        Cursor cursor = db.getReadableDatabase().rawQuery(
                "SELECT * FROM appointments WHERE id=?",
                new String[]{String.valueOf(appointmentId)}
        );

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_appointment, null);
        EditText input = dialogView.findViewById(R.id.inputAppointment);
        TimePicker timePicker = dialogView.findViewById(R.id.timePicker);
        timePicker.setIs24HourView(true);

        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
            input.setText(name);
            String[] hm = time.split(":");
            timePicker.setHour(Integer.parseInt(hm[0]));
            timePicker.setMinute(Integer.parseInt(hm[1]));
        }
        cursor.close();

        builder.setView(dialogView);

        builder.setPositiveButton("Modifier", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            String newTime = String.format(Locale.getDefault(), "%02d:%02d",
                    timePicker.getHour(), timePicker.getMinute());

            db.updateAppointment(appointmentId, selectedDate, newTime, newName);
            loadAppointments(selectedDate);
            Toast.makeText(MainActivity.this, "Rendez-vous modifié", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
