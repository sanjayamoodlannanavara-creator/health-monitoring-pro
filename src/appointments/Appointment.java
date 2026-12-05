package appointments;

import database.Table;

public class Appointment {
    public static final Table TABLE = new Table("Appointment", "appointment_id",
            "patient_id:ref=PatientProfile",
            "doctor_id:ref=Doctor",
            "appointment_date:date",
            "appointment_time:time",
            "mode:text",
            "status:text",
            "notes:text?");
}
