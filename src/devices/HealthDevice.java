package devices;

import database.Table;

public class HealthDevice {
    public static final Table TABLE = new Table("HealthDevice", "device_id",
            "patient_id:ref=PatientProfile",
            "device_name:text",
            "device_type:text",
            "manufacturer:text",
            "serial_number:text",
            "connection_status:text",
            "last_synced:datetime-local?",
            "battery_level:number");
}
