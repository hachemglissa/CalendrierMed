package com.example.calendriermed;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.List;
public class AppointmentAdapter extends ArrayAdapter<Appointment> {

    private Context context;
    private List<Appointment> appointments;
    private SQLiteHelper db;
    private String selectedDate;

    public AppointmentAdapter(Context context, List<Appointment> appointments, SQLiteHelper db, String selectedDate) {
        super(context, 0, appointments);
        this.context = context;
        this.appointments = appointments;
        this.db = db;
        this.selectedDate = selectedDate;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_appointment, parent, false);
        }

        Appointment appointment = appointments.get(position);

        TextView tvAppointment = convertView.findViewById(R.id.tvAppointment);
        ImageButton btnEdit = convertView.findViewById(R.id.btnEdit);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);

        tvAppointment.setText(appointment.getTime() + " - " + appointment.getName());

        btnEdit.setOnClickListener(v -> ((MainActivity) context).showEditDialog(appointment.getId()));
        btnDelete.setOnClickListener(v -> {
            db.deleteAppointment(appointment.getId());
            ((MainActivity) context).loadAppointments(selectedDate);
            Toast.makeText(context, "Rendez-vous supprimé", Toast.LENGTH_SHORT).show();
        });


        return convertView;
    }

}

