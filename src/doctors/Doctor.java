package doctors;

import database.Table;

public class Doctor {
    public static final Table TABLE = new Table("Doctor", "doctor_id",
            "user_id:ref=UserRegistration",
            "specialization:text",
            "qualification:text",
            "hospital_name:text",
            "experience_years:number",
            "license_number:text",
            "consultation_fee:number",
            "availability_status:text",
            "photo:text?");
}
