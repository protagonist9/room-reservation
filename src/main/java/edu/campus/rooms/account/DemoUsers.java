package edu.campus.rooms.account;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Synthetic accounts for demos and tests. Switch off with app.demo-users=false. */
@Component
@ConditionalOnProperty(name = "app.demo-users", havingValue = "true", matchIfMissing = true)
class DemoUsers implements ApplicationRunner {

    static final String PASSWORD = "demo-pass";

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    DemoUsers(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        add("student1", "Student One", Role.STUDENT);
        add("student2", "Student Two", Role.STUDENT);
        add("admin", "Library Administrator", Role.ADMIN);
    }

    private void add(String username, String displayName, Role role) {
        if (!users.existsById(username)) {
            users.save(new AppUser(username, displayName, encoder.encode(PASSWORD), role));
        }
    }
}
