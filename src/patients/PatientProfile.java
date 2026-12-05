package patients;

import database.Table;

public class PatientProfile {
    public static final Table TABLE = new Table("PatientProfile", "patient_id",
            "user_id:ref=UserRegistration",
            "blood_group:text",
            "height:number",
            "weight:number",
            "allergies:text",
            "existing_conditions:text",
            "emergency_contact_name:text",
            "emergency_contact_phone:text");
}
