package pl.bd1.project.controller;

import lombok.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.bd1.project.entity.Address;
import pl.bd1.project.entity.LibraryBranch;
import pl.bd1.project.repository.AddressRepository;
import pl.bd1.project.repository.LibraryBranchRepository;

@Controller
@RequestMapping("/library_branches")
public class LibraryBranchesController
{
    private final @NonNull LibraryBranchRepository branchRepository;
    private final @NonNull AddressRepository addressRepository;

    public LibraryBranchesController(@NonNull LibraryBranchRepository branchRepository,
                                     @NonNull AddressRepository addressRepository) {
        this.branchRepository = branchRepository;
        this.addressRepository = addressRepository;
    }

    @GetMapping("/new")
    public String showCreateForm(@NonNull Model model) {
        model.addAttribute("branch", new LibraryBranch());
        model.addAttribute("addresses", addressRepository.findAll());
        return "create-branch";
    }

    @PostMapping("/new")
    public String createBranch(@ModelAttribute @NonNull LibraryBranch branch) {
        // Fetch full Address from DB
        final Address fullAddress = addressRepository.findById(branch.getAddress().getId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Address ID"));
        branch.setAddress(fullAddress);

        branchRepository.save(branch);
        return "redirect:/library_branches/list";
    }

    @GetMapping("/list")
    public String showBranchList(Model model) {
        model.addAttribute("branches", branchRepository.findAll());
        return "list-branches";
    }
}
