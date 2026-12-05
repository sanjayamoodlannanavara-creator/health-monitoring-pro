package users;

import database.Table;

public class UserRegistration {
    public static final Table TABLE = new Table("UserRegistration", "user_id",
            "name:text",
            "email:email",
            "password:password",
            "phone:text",
            "city:text",
            "address:text",
            "date_of_birth:date",
            "gender:text",
            "profile_photo:text?",
            "role:text");
}
