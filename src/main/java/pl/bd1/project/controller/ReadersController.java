package pl.bd1.project.controller;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.bd1.project.entity.BookInfo;
import pl.bd1.project.entity.Reader;
import pl.bd1.project.repository.BookRepository;
import pl.bd1.project.repository.ReadersRepository;

@RequestMapping("/readers")
@Controller
public class ReadersController {
    private final @NonNull ReadersRepository readersRepository;

    public ReadersController(@NonNull ReadersRepository readersRepository){
        this.readersRepository = readersRepository;
    }

    @GetMapping("/add")
    public String showAddForm(@NonNull Model model)
    {
        model.addAttribute("reader", new Reader());
        return "add-reader";
    }

    @PostMapping("/readers/add")
    public String addReader(@ModelAttribute Reader reader)
    {
        readersRepository.save(reader);
        return "redirect:/readers/add";
    }

    @GetMapping("/list")
    public String showReadersList(@lombok.NonNull Model model) {
        model.addAttribute("readers", readersRepository.findAll());
        return "list-readers";
    }

    @GetMapping("/choose-reader")
    public String showChooseForm(Model model) {
        model.addAttribute("readers", readersRepository.findAll());
        return "choose-reader";
    }
}
