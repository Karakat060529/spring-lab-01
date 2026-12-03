
package kz.iitu.springlab.web;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final JdbcTemplate jdbc;

    public AdminController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        var users = jdbc.queryForList(
                "SELECT id, username, enabled FROM app_user"
        );

        model.addAttribute("users", users);
        return "admin/index";
    }
}

