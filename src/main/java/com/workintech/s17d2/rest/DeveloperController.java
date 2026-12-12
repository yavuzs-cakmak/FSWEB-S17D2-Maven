package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.model.JuniorDeveloper;
import com.workintech.s17d2.model.MidDeveloper;
import com.workintech.s17d2.model.SeniorDeveloper;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/developers")
public class DeveloperController {

    public Map<Integer, Developer> developers;
    private final Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public Developer getDeveloperById(@PathVariable int id) {
        return developers.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer addDeveloper(@RequestBody Developer developer) {
        Developer createdDeveloper = createDeveloperWithTax(developer);
        if (createdDeveloper != null) {
            developers.put(createdDeveloper.getId(), createdDeveloper);
        }
        return createdDeveloper;
    }

    @PutMapping("/{id}")
    public Developer updateDeveloper(@PathVariable int id, @RequestBody Developer developer) {
        developer.setId(id);
        developers.put(id, developer);
        return developers.get(id);
    }

    @DeleteMapping("/{id}")
    public Developer deleteDeveloper(@PathVariable int id) {
        return developers.remove(id);
    }

    private Developer createDeveloperWithTax(Developer developer) {
        double netSalary;
        switch (developer.getExperience()) {
            case JUNIOR:
                netSalary = developer.getSalary() - (developer.getSalary() * taxable.getSimpleTaxRate() / 100);
                return new JuniorDeveloper(developer.getId(), developer.getName(), netSalary);
            case MID:
                netSalary = developer.getSalary() - (developer.getSalary() * taxable.getMiddleTaxRate() / 100);
                return new MidDeveloper(developer.getId(), developer.getName(), netSalary);
            case SENIOR:
                netSalary = developer.getSalary() - (developer.getSalary() * taxable.getUpperTaxRate() / 100);
                return new SeniorDeveloper(developer.getId(), developer.getName(), netSalary);
            default:
                return null;
        }
    }
}
