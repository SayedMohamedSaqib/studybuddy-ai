package com.studybuddy.auth;

import com.studybuddy.shared.config.AppProperties;
import com.studybuddy.shared.security.Role;
import com.studybuddy.user.User;
import com.studybuddy.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** On startup: if the school has no admin yet, create one from ADMIN_EMAIL / ADMIN_PASSWORD. */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AppProperties props;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder, AppProperties props) {
        this.users = users;
        this.encoder = encoder;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        AppProperties.Admin admin = props.admin();
        if (admin == null || isBlank(admin.email()) || isBlank(admin.password())) {
            log.warn("No admin account exists. Set ADMIN_EMAIL and ADMIN_PASSWORD and restart to create one.");
            return;
        }
        PasswordPolicy.check(admin.password(), admin.email());
        String name = isBlank(admin.fullName()) ? "School Admin" : admin.fullName();
        users.save(User.create(props.defaultSchoolId(), admin.email(), encoder.encode(admin.password()),
                name, Role.ADMIN, false));
        log.info("Created the first admin account: {}", User.normaliseEmail(admin.email()));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
