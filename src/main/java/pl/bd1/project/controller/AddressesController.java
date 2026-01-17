package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.bd1.project.entity.Address;
import pl.bd1.project.repository.AddressRepository;

@Controller
@RequestMapping("/addresses")
public class AddressesController
{
    private final @NonNull AddressRepository addressRepository;

    public AddressesController(@NonNull AddressRepository addressRepository)
    {
        this.addressRepository = addressRepository;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model)
    {
        model.addAttribute("address", new Address());
        return "create-address";
    }

    @PostMapping("/new")
    public String createAddress(@ModelAttribute Address address)
    {
        addressRepository.save(address);
        return "redirect:/addresses/list";
    }

    @GetMapping("/list")
    public String showAddressList(Model model)
    {
        model.addAttribute("addresses", addressRepository.findAll());
        return "list-addresses";
    }
}
