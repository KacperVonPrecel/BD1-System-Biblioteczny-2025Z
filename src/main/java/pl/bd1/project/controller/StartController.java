package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.bd1.project.entity.Reader;

@Controller
public class StartController
{
    @GetMapping("/")
    public String showAddForm(@NonNull Model model)
    {
        return "start";
    }

}
