package edu.campus.rooms.account;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class AccountController {

    private final AppUserRepository users;

    AccountController(AppUserRepository users) {
        this.users = users;
    }

    record AccountView(String username, String displayName, Role role) {
    }

    @GetMapping("/api/me")
    AccountView me(Principal principal) {
        AppUser user = users.findById(principal.getName()).orElseThrow();
        return new AccountView(user.getUsername(), user.getDisplayName(), user.getRole());
    }
}
