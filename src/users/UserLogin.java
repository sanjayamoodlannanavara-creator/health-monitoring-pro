package users;

import database.Table;

public class UserLogin {
    public static final Table TABLE = new Table("UserLogin", "login_id",
            "user_id:ref=UserRegistration",
            "username:text",
            "password:password",
            "login_type:text");
}
