package be.kdg.pro3.helpinghands.presentation.controller;

import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.Organization;
import be.kdg.pro3.helpinghands.presentation.web.UserSessionHistory;
import be.kdg.pro3.helpinghands.service.EventService;
import be.kdg.pro3.helpinghands.service.OrganizationService;
import be.kdg.pro3.helpinghands.presentation.web.OrganizationForm;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/organizations")
public class OrganizationController {
    private static final Logger logger = LoggerFactory.getLogger(OrganizationController.class);

    private final OrganizationService organizationService;
    private final EventService eventService;
    private final UserSessionHistory sessionHistory;

    public OrganizationController(OrganizationService organizationService, EventService eventService, UserSessionHistory sessionHistory) {
        this.organizationService = organizationService;
        this.eventService = eventService;
        this.sessionHistory = sessionHistory;
    }

    @GetMapping
    public String showAllOrganizations(Model model) {
        sessionHistory.addVisit("Organizations Overview");
        model.addAttribute("organizations", organizationService.getAllOrganizations());
        return "organizations";
    }

    @GetMapping("/add")
    public String showOrganizationForm(Model model) {
        sessionHistory.addVisit("Add Organization");
        model.addAttribute("organizationForm", new OrganizationForm());
        return "add-organizations";
    }

    @PostMapping("/add")
    public String submitOrganizationForm(@Valid @ModelAttribute("organizationForm") OrganizationForm organizationForm,
                                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getAllErrors().forEach(error -> logger.warn("Validation error on organization form: {}", error));
            return "add-organizations";
        }

        logger.info("Adding organization: {}", organizationForm.getName());
        Organization newOrganization = new Organization(
                organizationForm.getName(),
                organizationForm.getFoundedDate(),
                organizationForm.getAverageRating(),
                organizationForm.isVerified(),
                organizationForm.getLogoUrl(),
                null
        );
        organizationService.addOrganization(newOrganization);
        logger.info("Organization '{}' added successfully", organizationForm.getName());
        return "redirect:/organizations";
    }

    @GetMapping("/{id}")
    public String showOrganizationDetail(@PathVariable("id") Long id, Model model) {
        sessionHistory.addVisit("Organization Details");
        Organization organization = organizationService.getOrganizationById(id);
        List<Event> eventList = eventService.getEventsByOrg(id);

        model.addAttribute("organization", organization);
        model.addAttribute("events", eventList);

        return "organization-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrganization(@PathVariable("id") Long id) {
        logger.info("Deleting organization with id {}", id);
        organizationService.deleteOrganization(id);
        return "redirect:/events";
    }
}