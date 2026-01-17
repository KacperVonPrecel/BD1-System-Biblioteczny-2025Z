package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.bd1.project.entity.Address;
import pl.bd1.project.entity.Publisher;
import pl.bd1.project.repository.AddressRepository;
import pl.bd1.project.repository.PublisherRepository;

@Controller
@RequestMapping("/publishers")
public class PublishersController
{

    private final @NonNull PublisherRepository publisherRepository;
    private final @NonNull AddressRepository addressRepository;

    public PublishersController(@NonNull PublisherRepository publisherRepository,
                               @NonNull AddressRepository addressRepository) {
        this.publisherRepository = publisherRepository;
        this.addressRepository = addressRepository;
    }

    @GetMapping("/new")
    public String showCreateForm(@NonNull Model model) {
        model.addAttribute("publisher", new Publisher());
        model.addAttribute("addresses", addressRepository.findAll());
        return "create-publisher";
    }

    @PostMapping("/new")
    public String createPublisher(@ModelAttribute Publisher publisher) {
        final Address fullAddress = addressRepository.findById(publisher.getAddress().getId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Address ID"));
        publisher.setAddress(fullAddress);

        publisherRepository.save(publisher);
        return "redirect:/publishers/list";
    }

    @GetMapping("/list")
    public String showPublisherList(@NonNull Model model) {
        model.addAttribute("publishers", publisherRepository.findAll());
        return "list-publishers";
    }
}
