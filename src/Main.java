import database.*;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Table> tables = List.of(
                users.UserRegistration.TABLE,
                users.UserLogin.TABLE,
                patients.PatientProfile.TABLE,
                doctors.Doctor.TABLE,
                devices.HealthDevice.TABLE,
                monitoring.VitalSigns.TABLE,
                monitoring.HealthAlert.TABLE,
                appointments.Appointment.TABLE,
                prescriptions.Prescription.TABLE,
                reports.MedicalReport.TABLE,
                appointments.Payment.TABLE,
                reminders.MedicationReminder.TABLE,
                patients.HealthHistory.TABLE,
                notifications.Notification.TABLE,
                feedback.Feedback.TABLE);
        new WebServer(new Database(tables)).start(8080);
    }
}
