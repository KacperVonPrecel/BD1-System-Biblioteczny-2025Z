package pl.bd1.project;

import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController
{
    @GetMapping("/")
    public @NonNull String home(@NonNull Model model)
    {
        model.addAttribute("name", "World");
        return "home"; // maps to home.html
    }
}
