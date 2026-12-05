package monitoring;

import database.Table;

public class VitalSigns {
    public static final Table TABLE = new Table("VitalSigns", "vitals_id",
            "patient_id:ref=PatientProfile",
            "device_id:ref=HealthDevice",
            "heart_rate:number",
            "blood_pressure_systolic:number",
            "blood_pressure_diastolic:number",
            "body_temperature:number",
            "oxygen_level:number",
            "blood_sugar:number",
            "recorded_at:datetime-local");
}
